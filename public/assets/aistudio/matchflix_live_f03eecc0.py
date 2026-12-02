#!/usr/bin/env python3
"""
matchflix_live.py — 提取 matchflix.live 直播频道(alwan 等 topic)的 HLS 播放列表

用法:
  python3 matchflix_live.py --topic alwan                 # 整个分类
  python3 matchflix_live.py --url "https://matchflix.live/en/channels/?topic=alwan"
  python3 matchflix_live.py --channel live_tv_panel_xxx   # 单个频道 id
  python3 matchflix_live.py --topic alwan --m3u alwan.m3u # 顺手导出 IPTV 播放列表
  python3 matchflix_live.py --topic alwan --json out.json

链路:
  1) /api-session.php 取短时 token
  2) api.php?action=live_topics  -> 分类 id
  3) api.php?action=channels&topic=<id> -> 频道列表
  4) api.php?action=resolve_live&id=<channel>&index=0 -> 加密播放页
     li0.highperformanceconnect.shop/player/v3/player.html#U2FsdGVkX1...(AES blob)
  5) 用真实浏览器跑该播放页,抓它自己发出的请求,找出正文以 #EXTM3U 开头的那条
     -> 就是直播 m3u8(伪装成 /index.html,.js 分片,内容是真 MPEG-TS)

注意:
  · 播放列表本身是真 HLS,但扩展名是 index.html、content-type 是 text/html,
    所以 ffmpeg/VLC 这类按扩展名识别的工具要强制 HLS:ffmpeg -f hls -i <url>
  · 分片地址随直播滚动(MEDIA-SEQUENCE 会变),别缓存旧 playlist
"""
import argparse
import asyncio
import json
import urllib.parse
import urllib.request

BASE = "https://matchflix.live"
UA = ("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
      "(KHTML, like Gecko) Chrome/120.0 Safari/537.36")
CDN_NOISE = ("jsdelivr", "gstatic", "cloudflareinsights", "cdnjs", "googleapis", "fonts")

_op = urllib.request.build_opener(urllib.request.HTTPCookieProcessor())
_token = None


def raw(url, headers=None, timeout=25):
    h = {"User-Agent": UA, "Accept": "*/*", "Accept-Language": "en-US,en;q=0.9"}
    if headers:
        h.update(headers)
    req = urllib.request.Request(url, headers=h)
    with _op.open(req, timeout=timeout) as r:
        return r.read()


def token():
    global _token
    if not _token:
        b = raw(BASE + "/api-session.php",
                {"Accept": "application/json", "Referer": BASE + "/en/"})
        _token = json.loads(b)["token"]
    return _token


def api(action, **params):
    q = urllib.parse.urlencode({"action": action, "lang": "en", **params})
    b = raw(f"{BASE}/api.php?{q}", {"X-MF-Token": token(),
                                    "Accept": "application/json",
                                    "Referer": BASE + "/en/channels/"})
    body = json.loads(b)
    if not body.get("ok"):
        raise RuntimeError(f"{action}: {body.get('code') or ''} {body.get('error')}".strip())
    return body["data"]


def is_playlist(url):
    try:
        return raw(url, timeout=15)[:7].startswith(b"#EXTM3U")
    except Exception:
        return False


async def sniff_player(browser, player_url, wait=9.0):
    """跑加密播放页,返回它请求到的第一条 HLS 播放列表。"""
    ctx = await browser.new_context(user_agent=UA, viewport={"width": 1280, "height": 720})
    page = await ctx.new_page()
    try:
        await page.goto(player_url, wait_until="domcontentloaded", timeout=40000)
    except Exception:
        pass
    await asyncio.sleep(wait)
    try:
        urls = await page.evaluate(
            "()=>performance.getEntriesByType('resource').map(e=>e.name)")
    except Exception:
        urls = []
    await ctx.close()
    seen = []
    for u in urls:
        if not u.startswith("http") or any(c in u for c in CDN_NOISE):
            continue
        if u in seen:
            continue
        seen.append(u)
        if is_playlist(u):
            return u
    return None


async def collect(channels, wait):
    from playwright.async_api import async_playwright
    out = []
    async with async_playwright() as p:
        browser = await p.chromium.launch(
            executable_path="/usr/local/bin/chromium",
            args=["--no-sandbox", "--autoplay-policy=no-user-gesture-required", "--mute-audio"])
        for i, ch in enumerate(channels, 1):
            try:
                d = api("resolve_live", id=ch["id"], index=0)
                player = d["url"]
                hls = await sniff_player(browser, player, wait)
            except Exception as e:
                player, hls = None, None
                print(f"[{i}/{len(channels)}] {ch['name']}  FAIL {e!r}"[:160], flush=True)
                out.append({"name": ch["name"], "id": ch["id"], "player": player, "hls": None})
                continue
            out.append({"name": ch["name"], "id": ch["id"], "player": player, "hls": hls})
            print(f"[{i}/{len(channels)}] {ch['name']} -> {hls}", flush=True)
        await browser.close()
    return out


def write_m3u(rows, path, group="Live"):
    lines = ["#EXTM3U"]
    for r in rows:
        if not r.get("hls"):
            continue
        lines.append(f'#EXTINF:-1 group-title="{group}",{r["name"]}')
        lines.append(r["hls"])
    with open(path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--topic", help="分类 id,如 alwan / shahid / arabic_sport")
    ap.add_argument("--url", help="频道页 url,自动从 ?topic= 里取分类")
    ap.add_argument("--channel", help="频道 id(live_tv_panel_...)")
    ap.add_argument("--wait", type=float, default=9.0, help="播放页等待秒数")
    ap.add_argument("--m3u")
    ap.add_argument("--json")
    a = ap.parse_args()

    if a.url and not a.topic:
        a.topic = (urllib.parse.parse_qs(urllib.parse.urlparse(a.url).query)
                   .get("topic") or [None])[0]

    if a.channel:
        channels = [{"id": a.channel, "name": a.channel}]
    else:
        if not a.topic:
            print("topics:", ", ".join(t["id"] for t in api("live_topics")))
            ap.error("需要 --topic / --url / --channel 之一")
        channels = api("channels", topic=a.topic)

    rows = asyncio.run(collect(channels, a.wait))
    ok = sum(1 for r in rows if r["hls"])
    print(f"\n{ok}/{len(rows)} 个频道拿到播放列表")
    if a.m3u:
        write_m3u(rows, a.m3u, group=a.topic or "Live")
        print("m3u ->", a.m3u)
    if a.json:
        json.dump(rows, open(a.json, "w"), ensure_ascii=False, indent=1)
        print("json ->", a.json)


if __name__ == "__main__":
    main()

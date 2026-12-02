#!/usr/bin/env python3
"""
matchflix_m3u8.py — 从 matchflix.live 提取 HLS(m3u8) 播放地址

用法:
  python3 matchflix_m3u8.py --url https://matchflix.live/en/title.php?id=Laroza/203221bd5
  python3 matchflix_m3u8.py --title Laroza/203221bd5 [--episode Laroza/4bce2967f] [--index 0]
  python3 matchflix_m3u8.py --channel cd1bd4ac15f1a9b1b8bac453f   # 直播频道

流程:
  1) /api-session.php 取短时 token
  2) action=ent_episodes  -> 剧集列表
  3) action=ent_sources   -> 该集的镜像源
  4) action=resolve_ent   -> 外链播放页(嵌套 player)
  5) 从播放页 HTML/JS 里抠出 master.m3u8

注意:m3u8 带一次性 token(t/s/e),e 为有效秒数,过期需重新跑一次。
"""
import argparse
import json
import re
import sys
import urllib.parse
import urllib.request

BASE = "https://matchflix.live"
UA = ("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
      "(KHTML, like Gecko) Chrome/120.0 Safari/537.36")

_opener = urllib.request.build_opener(urllib.request.HTTPCookieProcessor())


def http(url, headers=None, data=None, timeout=30):
    h = {"User-Agent": UA, "Accept": "*/*", "Accept-Language": "en-US,en;q=0.9"}
    if headers:
        h.update(headers)
    req = urllib.request.Request(url, headers=h, data=data)
    with _opener.open(req, timeout=timeout) as r:
        return r.read(), r.status, r.geturl()


def session_token():
    raw, _, _ = http(BASE + "/api-session.php",
                     {"Accept": "application/json",
                      "Referer": BASE + "/en/"})
    return json.loads(raw)["token"]


def api(action, token, **params):
    q = urllib.parse.urlencode({"action": action, "lang": "en", **params})
    raw, _, _ = http(f"{BASE}/api.php?{q}",
                     {"X-MF-Token": token,
                      "Accept": "application/json",
                      "Referer": BASE + "/en/"})
    body = json.loads(raw)
    if not body.get("ok"):
        raise RuntimeError(f"{action}: {body.get('code') or ''} {body.get('error')}".strip())
    return body.get("data")


M3U8_RE = re.compile(r"https?://[^\"'<>\s\\]+?\.m3u8[^\"'<>\s\\]*")
UNESC_RE = re.compile(r"https?://[^\"'<>\s\\]+?\.m3u8(?:%3F[^\"'<>\s\\]*)?")


def unwrap(url):
    """拆 player 套娃:...?url=https://a/player?url=https://b/embed.html -> 最内层"""
    seen = []
    cur = url
    for _ in range(6):
        seen.append(cur)
        qs = urllib.parse.parse_qs(urllib.parse.urlparse(cur).query)
        nxt = (qs.get("url") or [None])[0]
        if not nxt or nxt in seen:
            break
        cur = nxt
    return cur, seen


def extract_m3u8(embed_url):
    """从外部播放页里抠出 master m3u8(先把 player 套娃拆到最内层)。"""
    inner, chain = unwrap(embed_url)
    try:
        raw, status, final = http(inner, {"Referer": BASE + "/"})
    except Exception as e:
        return [], f"fetch_fail: {e!r}"
    html = raw.decode("utf-8", "ignore")
    html = urllib.parse.unquote(html)          # 处理 url=...%3F... 这种嵌套编码
    found = []
    # 直接出现的 m3u8
    for m in M3U8_RE.findall(html):
        if "master" in m or "index" in m or "/hls" in m:
            found.append(m)
    # 存在 "sources"/"file" 数组里的
    for m in re.findall(r"""(?:file|src|url)\s*[:=]\s*["']([^"']+\.m3u8[^"']*)["']""", html):
        found.append(m)
    # 去重保序
    out, seen = [], set()
    for m in found:
        m = m.strip().strip('\\').rstrip('.,;')
        if m not in seen:
            seen.add(m)
            out.append(m)
    return out, None


def check(url, timeout=15):
    try:
        raw, status, _ = http(url, {"Range": "bytes=0-300"}, timeout=timeout)
        head = raw.decode("utf-8", "ignore")
        return status, head.startswith("#EXTM3U")
    except Exception as e:
        return None, repr(e)[:80]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--url")
    ap.add_argument("--title")
    ap.add_argument("--episode")
    ap.add_argument("--channel")
    ap.add_argument("--index", type=int, default=None)
    ap.add_argument("--all", action="store_true", help="试所有镜像源")
    a = ap.parse_args()

    if a.url:
        qs = urllib.parse.parse_qs(urllib.parse.urlparse(a.url).query)
        a.title = a.title or (qs.get("id") or [None])[0]
        a.episode = a.episode or (qs.get("episode") or [None])[0]
    if not (a.title or a.channel):
        ap.error("需要 --url / --title / --channel 之一")

    token = session_token()

    if a.channel:
        sources = api("live_sources", token, id=a.channel)
        idxs = range(len(sources)) if a.all else [a.index or 0]
        for i in idxs:
            try:
                d = api("resolve_live", token, id=a.channel, index=i)
            except Exception as e:
                print(f"[{i}] resolve_fail: {e}")
                continue
            print(f"[{i}] {sources[i].get('label')} -> {d['url']}")
            if d.get("type") == "hls":
                print("   m3u8:", d["url"])
                continue
            for m in extract_m3u8(d["url"])[0]:
                st, ok = check(m)
                print(f"   m3u8 [{st}{' OK' if ok else ''}]: {m}")
        return

    eps = api("ent_episodes", token, id=a.title)
    if not eps:
        print("no episodes, treating title id as playable", file=sys.stderr)
        ep_id = a.title
    else:
        ep_id = a.episode or eps[0]["id"]
        name = next((e["name"] for e in eps if e["id"] == ep_id), "?")
        print(f"episode: {ep_id}  ({name})")

    sources = api("ent_sources", token, id=ep_id)
    idxs = range(len(sources)) if a.all else [a.index or 0]
    for i in idxs:
        try:
            d = api("resolve_ent", token, id=ep_id, index=i)
        except Exception as e:
            print(f"[{i}] resolve_fail: {e}")
            continue
        url = d.get("url")
        print(f"[{i}] {sources[i].get('label')} -> {url}")
        if d.get("type") == "hls" or ".m3u8" in (url or ""):
            print("   m3u8:", url)
            continue
        found, err = extract_m3u8(url)
        if err:
            print("   ", err)
        for m in found:
            st, ok = check(m)
            flag = "OK" if ok else "!"
            print(f"   m3u8 [{st} {flag}]: {m}")


if __name__ == "__main__":
    main()

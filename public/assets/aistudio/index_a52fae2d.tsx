import { createFileRoute, Link } from "@tanstack/react-router";
import { useCallback, useEffect, useMemo, useState, type CSSProperties } from "react";
import { useServerFn } from "@tanstack/react-start";
import { useMutation } from "@tanstack/react-query";
import { ArrowLeft, Languages, Film, Menu, Sparkles, ListVideo, LogOut, Plus, Radio, Search, Trash2, Tv, UserRound, X } from "lucide-react";
import { aiOrganize, loadM3U, xtreamCatalog, xtreamEpisodes, xtreamLogin, type Item } from "@/lib/iptv.functions";
import { installSpatialNav } from "@/lib/spatial-nav";
import { Player } from "@/components/iptv/Player";
import { IraqFlag, KurdishFlag, TurkishFlag, UKFlag } from "@/components/iptv/Flag";
import { LANGS, useT, type FlagKey, type Lang } from "@/lib/i18n";
import wallpaper from "@/assets/babla-room-wallpaper.jpg.asset.json";
import { useWebMCP } from "use-webmcp-tool";
import { runWebMCPTool } from "@/lib/webmcp-telemetry";
import { useLanguage } from "@/lib/language";
import { useAuth } from "@/lib/auth";
import { Button } from "@/components/ui/button";

export const Route = createFileRoute("/")({
  head: () => ({
    meta: [
      { title: "BABLA TV — IPTV player for Android TV" },
      { name: "description", content: "Watch your M3U8 playlists and Xtream portals on the big screen with BABLA TV." },
      { property: "og:title", content: "BABLA TV" },
      { property: "og:description", content: "Watch your M3U8 playlists and Xtream portals on the big screen." },
      { property: "og:type", content: "website" },
      { name: "twitter:card", content: "summary_large_image" },
    ],
  }),
  component: Index,
});

type Source =
  | { id: string; type: "m3u"; name: string; url: string; extra?: Item[] }
  | { id: string; type: "xtream"; name: string; server: string; username: string; password: string };
type Kind = "live" | "movie" | "series";
const KEY = "babla-sources";
const BUILT_IN: Source[] = [{ id: "builtin-sanaz", type: "xtream", name: "SANAZ", server: "http://188.72.5.30:8080", username: "ALSARD", password: "555666" },
  {
    id: "builtin-kurdish",
    type: "m3u",
    name: "Kurdish TV",
    url: "https://iptv-org.github.io/iptv/languages/kur.m3u",
    extra: [{ id: "rudaw", name: "Rudaw TV", logo: "https://i.imgur.com/Zo3IWOn.png", group: "My channels", url: "https://live.rudaw.net/hls/rudaw-tv/master.m3u8", kind: "live" }],
  },
];

function Logo({ size = "md" }: { size?: "big" | "md" | "sm" }) {
  const text = size === "big" ? "text-7xl" : size === "sm" ? "text-xl" : "text-3xl";
  const pad = size === "sm" ? "px-2 py-0.5" : "px-3 py-1";
  const gap = size === "sm" ? "gap-2" : "gap-3";
  return (
    <div dir="ltr" className={`flex items-center font-display ${gap} ${text}`}>
      <span className={`rounded-lg bg-primary ${pad} text-primary-foreground`}>BABLA</span>
      <span>TV</span>
    </div>
  );
}

function Index() {
  const [sources, setSources] = useState<Source[]>([]);
  const [active, setActive] = useState<Source | null>(null);
  useEffect(() => {
    try { setSources(JSON.parse(localStorage.getItem(KEY) ?? "[]") as Source[]); } catch { /* ignore */ }
    return installSpatialNav();
  }, []);
  const { lang, setLang, rtl } = useLanguage();
  const save = (list: Source[]) => { setSources(list); localStorage.setItem(KEY, JSON.stringify(list)); };
  return (
    <main dir={rtl ? "rtl" : "ltr"} lang={lang} className="min-h-screen bg-background text-foreground tv-bg" style={{ "--wallpaper": `url(${wallpaper.url})` } as CSSProperties}>
      {active ? <Browser source={active} onExit={() => setActive(null)} /> : (
        <Setup sources={[...BUILT_IN, ...sources]} onOpen={setActive} onAdd={(s) => { save([...sources, s]); setActive(s); }} onRemove={(id) => save(sources.filter((s) => s.id !== id))} />
      )}
      <LangPicker lang={lang} onPick={setLang} />
    </main>
  );
}

const FLAGS: Record<FlagKey, (p: { className?: string }) => React.ReactElement> = {
  uk: UKFlag, kurdish: KurdishFlag, turkish: TurkishFlag, arab: IraqFlag,
};

function LangPicker({ lang, onPick }: { lang: Lang; onPick: (l: Lang) => void }) {
  const t = useT();
  const [open, setOpen] = useState(false);
  const cur = LANGS.find((l) => l.code === lang) ?? LANGS[0];
  const Cur = FLAGS[cur.flag];
  useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === "Escape" || e.key === "Backspace") { e.stopPropagation(); setOpen(false); }
    };
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [open]);
  if (!open) {
    return (
      <button data-nav onClick={() => setOpen(true)} aria-label={t.language} aria-expanded={false} className="tv-focus fixed bottom-4 end-4 z-40 flex items-center gap-1.5 rounded-xl bg-card/80 p-1.5 backdrop-blur">
        <Cur className="h-5 w-7 rounded-sm ring-1 ring-white/20" />
        <Languages className="h-4 w-4 text-muted-foreground" />
      </button>
    );
  }
  return (
    <div className="fixed bottom-4 end-4 z-40 flex items-center gap-1 rounded-xl bg-card/80 p-1 backdrop-blur" aria-label={t.language}>
      <button data-nav onClick={() => setOpen(false)} aria-label={t.back} className="tv-focus rounded-lg p-1.5"><X className="h-4 w-4" /></button>
      {LANGS.map((l) => {
        const F = FLAGS[l.flag];
        return (
          <button data-nav key={l.code} onClick={() => { onPick(l.code); setOpen(false); }} aria-pressed={lang === l.code} className={`tv-focus flex items-center gap-2 rounded-lg px-3 py-1.5 text-sm font-semibold ${lang === l.code ? "bg-primary text-primary-foreground" : ""}`}>
            <F className="h-4 w-6 shrink-0 rounded-sm ring-1 ring-black/20" />
            {l.label}
          </button>
        );
      })}
    </div>
  );
}

const input = "tv-focus w-full rounded-xl border-2 border-input bg-card px-5 py-4 text-xl outline-hidden placeholder:text-muted-foreground";
const btn = "tv-focus inline-flex items-center justify-center gap-2 rounded-xl px-6 py-4 text-xl font-semibold";

function Setup({ sources, onOpen, onAdd, onRemove }: { sources: Source[]; onOpen: (s: Source) => void; onAdd: (s: Source) => void; onRemove: (id: string) => void }) {
  const t = useT();
  const { user, loading: authLoading } = useAuth();
  const { lang } = useLanguage();
  const language = LANGS.find(item => item.code === lang) ?? LANGS[0];
  const AccountFlag = FLAGS[language.flag];
  const [tab, setTab] = useState<"xtream" | "m3u">("xtream");
  const [formOpen, setFormOpen] = useState(false);
  const [f, setF] = useState({ name: "", url: "", server: "", username: "", password: "" });
  const [error, setError] = useState("");
  const login = useServerFn(xtreamLogin);
  const m = useMutation({
    mutationFn: async () => {
      setError("");
      const id = Date.now().toString(36);
      if (tab === "m3u") {
        if (!/^https?:\/\//.test(f.url)) throw new Error("Enter a playlist link starting with http");
        onAdd({ id, type: "m3u", name: f.name || "My playlist", url: f.url.trim() });
        return;
      }
      const server = f.server.trim().replace(/\/$/, "");
      const r = await login({ data: { server, username: f.username.trim(), password: f.password } });
      if (!r.ok) throw new Error(r.error ?? "Sign in failed");
      onAdd({ id, type: "xtream", name: f.name || new URL(server).hostname, server, username: f.username.trim(), password: f.password });
    },
    onError: (e) => setError(e instanceof Error ? e.message : "Something went wrong"),
  });
  const set = (k: keyof typeof f) => (e: React.ChangeEvent<HTMLInputElement>) => setF({ ...f, [k]: e.target.value });
  useWebMCP({
    name: "list_visible_sources",
    description: "List the saved playlist names and types shown on this TV's start screen, without links or credentials.",
    inputSchema: { type: "object", properties: {}, additionalProperties: false },
    annotations: { readOnlyHint: true, untrustedContentHint: true },
    execute: () => runWebMCPTool("list_visible_sources", () => sources.length ? sources.map(s => `${s.id}: ${s.name} (${s.type})`).join("\n") : "No saved playlists shown."),
  });
  return (
    <div className={`mx-auto grid max-w-6xl gap-12 px-10 py-16 ${formOpen ? "lg:grid-cols-2" : ""}`}>
      <div>
        <div className="mb-6 flex justify-end">
          <Button asChild variant="secondary" className="tv-focus h-auto max-w-full gap-3 px-4 py-3 text-base">
            <Link data-nav to="/auth" search={{ next: "/" }} aria-label={user ? t.account : t.signIn}>
              <UserRound className="h-5 w-5 shrink-0" />
              <span>{authLoading ? t.loading : user ? t.account : t.signIn}</span>
              <span className="flex items-center gap-2 border-s border-border ps-3 text-sm text-muted-foreground"><AccountFlag className="h-4 w-6 shrink-0" />{language.label}</span>
            </Link>
          </Button>
        </div>
        <button data-nav onClick={() => setFormOpen((v) => !v)} aria-expanded={formOpen} aria-label={formOpen ? "Hide the add-playlist form" : "Open the add-playlist form"} className="tv-focus rounded-xl px-2 py-1 text-left">
          <Logo size="big" />
        </button>
        <p className="mt-6 text-2xl text-muted-foreground">{t.tagline}</p>
        {!formOpen && <p className="mt-2 text-lg text-primary">{t.touchLogo}</p>}
        <h2 className="mt-12 mb-4 text-lg uppercase tracking-widest text-muted-foreground">{t.saved}</h2>
        {sources.length === 0 && <p className="text-xl text-muted-foreground">{t.nothingSaved}</p>}
        <div className="space-y-3">
          {sources.map((s) => (
            <div key={s.id} className="flex gap-3">
              <button data-nav onClick={() => onOpen(s)} className={`${btn} min-w-0 flex-1 justify-start text-start bg-card`}>
                {s.type === "xtream" ? <Tv className="h-6 w-6 shrink-0 text-primary" /> : <ListVideo className="h-6 w-6 shrink-0 text-primary" />}
                <span className="truncate">{s.name}</span>
                <span className="ml-auto text-sm uppercase text-muted-foreground">{s.type === "xtream" ? "Xtream" : "M3U"}</span>
              </button>
              {!s.id.startsWith("builtin-") && <button data-nav onClick={() => onRemove(s.id)} aria-label={`Remove ${s.name}`} className={`${btn} bg-card text-destructive`}><Trash2 className="h-6 w-6" /></button>}
            </div>
          ))}
        </div>
      </div>
      {formOpen && <form onSubmit={(e) => { e.preventDefault(); m.mutate(); }} className="space-y-4 rounded-3xl border border-border bg-card/60 p-8 h-fit">
        <div className="mb-4 flex w-fit gap-1 rounded-lg bg-secondary p-1">
          {(["xtream", "m3u"] as const).map((t) => (
            <button type="button" data-nav key={t} onClick={() => setTab(t)} aria-label={t === "xtream" ? "Xtream portal" : "M3U8 playlist"} title={t === "xtream" ? "Xtream portal" : "M3U8 playlist"} className={`tv-focus flex items-center gap-1.5 rounded-md px-3 py-1.5 text-sm font-semibold ${tab === t ? "bg-primary text-primary-foreground" : ""}`}>
              {t === "xtream" ? <Tv className="h-4 w-4" /> : <ListVideo className="h-4 w-4" />}{t === "xtream" ? "Xtream" : "M3U"}
            </button>
          ))}
        </div>
        <input data-nav className={input} placeholder={t.name} value={f.name} onChange={set("name")} />
        {tab === "m3u" ? (
          <input data-nav className={input} placeholder={t.playlistLink} value={f.url} onChange={set("url")} />
        ) : (
          <>
            <input data-nav className={input} placeholder={t.server} value={f.server} onChange={set("server")} />
            <input data-nav className={input} placeholder={t.username} value={f.username} onChange={set("username")} />
            <input data-nav className={input} type="password" placeholder={t.password} value={f.password} onChange={set("password")} />
          </>
        )}
        {error && <p className="text-lg text-destructive">{error}</p>}
        <button data-nav type="submit" disabled={m.isPending} className={`${btn} w-full bg-primary text-primary-foreground`}>
          <Plus className="h-6 w-6" /> {m.isPending ? t.connecting : t.addWatch}
        </button>
      </form>}
    </div>
  );
}

function Browser({ source, onExit }: { source: Source; onExit: () => void }) {
  const t = useT();
  const [kind, setKind] = useState<Kind>("live");
  const [items, setItems] = useState<Item[]>([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [group, setGroup] = useState("All");
  const [q, setQ] = useState("");
  const [series, setSeries] = useState<{ name: string; items: Item[] } | null>(null);
  const [playing, setPlaying] = useState<Item | null>(null);
  const [menu, setMenu] = useState(false);
  const m3u = useServerFn(loadM3U);
  const catalog = useServerFn(xtreamCatalog);
  const episodes = useServerFn(xtreamEpisodes);
  const organize = useServerFn(aiOrganize);
  const [aiMap, setAiMap] = useState<Map<string, string> | null>(null);
  const ai = useMutation({
    mutationFn: async (names: string[]) => {
      const r = await organize({ data: { names } });
      if (r.error) throw new Error(r.error);
      return new Map(names.map((n, i) => [n, r.categories[i] ?? "Other"]));
    },
    onSuccess: (m) => { setAiMap(m); setGroup("All"); },
  });

  useEffect(() => {
    let off = false;
    setLoading(true); setError(""); setGroup("All"); setSeries(null); setAiMap(null);
    const p = source.type === "m3u" ? m3u({ data: { url: source.url } }) : catalog({ data: { server: source.server, username: source.username, password: source.password, kind } });
    p.then((r) => { if (!off) { setItems(source.type === "m3u" && source.extra ? [...source.extra, ...r.items] : r.items); setError(r.error ?? ""); } })
      .catch(() => !off && setError("Could not load"))
      .finally(() => !off && setLoading(false));
    return () => { off = true; };
  }, [source, kind, m3u, catalog]);

  const basePool = useMemo(() => (series ? series.items : source.type === "m3u" ? items.filter((i) => i.kind === kind) : items), [items, kind, series, source.type]);
  const pool = useMemo(() => (aiMap && !series ? basePool.map((i) => ({ ...i, group: aiMap.get(i.name) ?? "Other" })) : basePool), [basePool, aiMap, series]);
  const runAi = () => ai.mutate(Array.from(new Set(basePool.map((i) => i.name))).slice(0, 400));
  const groups = useMemo(() => ["All", ...Array.from(new Set(pool.map((i) => i.group)))], [pool]);
  const shown = useMemo(() => pool.filter((i) => (group === "All" || i.group === group) && i.name.toLowerCase().includes(q.toLowerCase())).slice(0, 300), [pool, group, q]);
  const close = useCallback(() => setPlaying(null), []);

  function changeSearch(query: string) {
    if (typeof query !== "string") throw new Error("Search query must be text.");
    if (playing) throw new Error("Close playback before filtering channels.");
    setQ(query);
  }
  function changeGroup(category: string) {
    if (typeof category !== "string" || !groups.includes(category)) throw new Error("Category is not in the current view.");
    if (playing) throw new Error("Close playback before filtering channels.");
    setGroup(category);
  }
  useWebMCP({
    name: "list_visible_channels",
    description: "Read the current visible channel view and available categories, or the playing title; never return stream links.",
    inputSchema: { type: "object", properties: {}, additionalProperties: false },
    annotations: { readOnlyHint: true, untrustedContentHint: true },
    execute: () => runWebMCPTool("list_visible_channels", () => {
      if (playing) return `Playing: ${playing.name}`;
      if (loading) return "Channels are loading.";
      if (error) throw new Error("Channels could not be loaded.");
      return `Source: ${source.name}\nCategories: ${groups.join(", ")}\n${shown.length ? shown.map(i => `${i.kind}:${i.id}: ${i.name}`).join("\n") : "No channels shown."}`;
    }),
  });
  useWebMCP({
    name: "search_channels",
    description: "Set the channel search text in the current view and open the search bar; use empty text to clear it.",
    inputSchema: { type: "object", properties: { query: { type: "string", description: "Channel name text to search for." } }, required: ["query"], additionalProperties: false },
    execute: ({ query }: { query: string }) => runWebMCPTool("search_channels", () => {
      if (loading) throw new Error("Wait for channels to load.");
      if (error) throw new Error("Channels could not be loaded.");
      changeSearch(query); setMenu(true); return "Search updated.";
    }),
  });
  useWebMCP({
    name: "filter_channel_category",
    description: "Show a category from the current channel view; use All to show every category.",
    inputSchema: { type: "object", properties: { category: { type: "string", description: "Exact category from list_visible_channels, or All." } }, required: ["category"], additionalProperties: false },
    execute: ({ category }: { category: string }) => runWebMCPTool("filter_channel_category", () => {
      if (loading) throw new Error("Wait for channels to load.");
      if (error) throw new Error("Channels could not be loaded.");
      changeGroup(category); return "Category updated.";
    }),
  });

  // Back: leave a series first, otherwise return to the playlist list.
  const goBack = () => {
    if (series) { setSeries(null); setGroup("All"); setQ(""); }
    else onExit();
  };

  useEffect(() => {
    if (!menu || playing) return;
    const h = (e: KeyboardEvent) => {
      if (e.key === "Escape" || e.key === "Backspace") { e.preventDefault(); setMenu(false); }
    };
    window.addEventListener("keydown", h, true);
    return () => window.removeEventListener("keydown", h, true);
  }, [menu, playing]);

  const open = async (i: Item) => {
    if (i.kind === "series" && source.type === "xtream") {
      setLoading(true);
      const r = await episodes({ data: { server: source.server, username: source.username, password: source.password, seriesId: i.id } });
      setSeries({ name: i.name, items: r.items }); setGroup("All"); setLoading(false);
    } else setPlaying(i);
  };

  const tabs: { k: Kind; label: string; icon: typeof Radio }[] = [
    { k: "live", label: t.live, icon: Radio },
    { k: "movie", label: t.movies, icon: Film },
    { k: "series", label: t.series, icon: ListVideo },
  ];

  return (
    <div className="flex h-screen flex-col">
      <header className={`flex items-center gap-4 border-b border-border px-6 ${menu ? "py-4" : "py-2"}`}>
        <button data-nav onClick={() => setMenu((v) => !v)} aria-expanded={menu} aria-label={menu ? "Close menu" : "Open menu"} className="tv-focus flex shrink-0 items-center gap-2 rounded-lg px-2 py-1">
          <Logo size="sm" />
          {menu ? <X className="h-5 w-5 text-muted-foreground" /> : <Menu className="h-5 w-5 text-muted-foreground" />}
        </button>
        <button data-nav onClick={goBack} aria-label={t.back} className="tv-focus shrink-0 rounded-lg bg-secondary p-3"><ArrowLeft className="h-5 w-5 rtl:rotate-180" /></button>
        {menu ? (
          <>
            <nav className="flex gap-2">
              {tabs.map(({ k, label, icon: I }) => (
                <button data-nav key={k} onClick={() => setKind(k)} className={`${btn} py-3 ${kind === k && !series ? "bg-primary text-primary-foreground" : "bg-secondary"}`}><I className="h-5 w-5" />{label}</button>
              ))}
            </nav>
            <label className="relative ml-auto w-80">
              <Search className="absolute top-1/2 start-4 h-5 w-5 -translate-y-1/2 text-muted-foreground" />
              <input data-nav aria-label={t.search} className={`${input} py-3 ps-12`} placeholder={t.search} value={q} onChange={(e) => changeSearch(e.target.value)} />
            </label>
            <button data-nav onClick={onExit} className={`${btn} bg-secondary py-3`} aria-label="Change playlist"><LogOut className="h-5 w-5" /></button>
          </>
        ) : (
          <span className="ml-auto truncate text-lg text-muted-foreground">{source.name}{series ? ` · ${series.name}` : ""}</span>
        )}
      </header>
      <div className="flex min-h-0 flex-1">
        <aside className="w-[5cm] shrink-0 space-y-1 overflow-y-auto border-r border-border p-4">
          {series && (
            <button data-nav onClick={() => setSeries(null)} className="tv-focus mb-3 flex w-full items-center gap-2 rounded-lg bg-secondary px-3 py-2 text-sm"><ArrowLeft className="h-4 w-4" />{t.backSeries}</button>
          )}
          {!series && (
            <button data-nav onClick={() => (aiMap ? setAiMap(null) : runAi())} disabled={ai.isPending || basePool.length === 0} className="tv-focus mb-3 flex w-full items-center gap-2 rounded-lg bg-primary px-3 py-2 text-sm font-semibold text-primary-foreground">
              <Sparkles className="h-4 w-4" />{ai.isPending ? t.sorting : aiMap ? t.original : t.smart}
            </button>
          )}
          {ai.error && <p className="mb-3 px-1 text-xs text-destructive">{ai.error.message}</p>}
          {aiMap && !series && basePool.length > 400 && <p className="mb-3 px-1 text-xs text-muted-foreground">{t.first400}</p>}
          {groups.map((g) => (
            <button data-nav key={g} onClick={() => changeGroup(g)} className={`tv-focus block w-full truncate rounded-lg px-3 py-2 text-start text-sm ${group === g ? "bg-accent text-accent-foreground" : "text-muted-foreground"}`}>{g === "All" ? t.all : g}</button>
          ))}
        </aside>
        <section className="min-w-0 flex-1 overflow-y-auto p-8">
          {series && <h2 className="mb-6 font-display text-4xl">{series.name}</h2>}
          {loading ? <p className="text-2xl text-muted-foreground">{t.loading}</p> : error ? <p className="text-2xl text-destructive">{error}</p> : shown.length === 0 ? <p className="text-2xl text-muted-foreground">{t.nothing}</p> : (
            <div className={`grid gap-5 ${kind === "live" && !series ? "grid-cols-[repeat(auto-fill,minmax(200px,1fr))]" : "grid-cols-[repeat(auto-fill,minmax(170px,1fr))]"}`}>
              {shown.map((i) => (
                <button data-nav key={i.kind + i.id + i.url} onClick={() => open(i)} className="tv-focus group overflow-hidden rounded-2xl bg-card text-start">
                  <div className={`flex items-center justify-center bg-secondary ${kind === "live" && !series ? "aspect-video p-4" : "aspect-[2/3]"}`}>
                    {i.logo ? <img src={i.logo} alt="" loading="lazy" className={`h-full w-full ${kind === "live" && !series ? "object-contain" : "object-cover"}`} onError={(e) => (e.currentTarget.style.display = "none")} /> : <Tv className="h-12 w-12 text-muted-foreground" />}
                  </div>
                  <p className="truncate px-4 py-3 text-lg font-medium">{i.name}</p>
                </button>
              ))}
            </div>
          )}
        </section>
      </div>
      {playing && <Player item={playing} onClose={close} />}
    </div>
  );
}

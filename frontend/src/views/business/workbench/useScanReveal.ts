import { nextTick, ref, type Ref } from 'vue';

/** 一处命中：key 与原文渲染片段一一对应，start/end 为整段文本内的字符偏移 */
export interface ScanHit {
  key: string;
  start: number;
  end: number;
  word: string;
  severity: string;
  rule?: string;
  source?: string;
  pack?: string;
}

interface LineBox { left: number; top: number; width: number; height: number; }
interface Phase { t0: number; t1: number; d0: number; d1: number; ease: boolean; }
interface Pause { at: number; t: number; hit: ScanHit; fired: boolean; }
interface TextNodeRef { node: Text; start: number; end: number; }

const PAUSE_MS = 360;
const MIN_MS = 2000;
const MAX_MS = 3600;
const WINDOW_MS = 10 * 60 * 1000;

/* 只活在当前页面内存里：刷新、退出重登、换标签页都会自然清空 */
const played = new Map<string, number>();

export function scanFingerprint(text: string) {
  const norm = (text || '').replace(/[\u200B-\u200D\uFEFF]/g, '').replace(/\s+/g, ' ').trim();
  let h = 2166136261;
  for (let i = 0; i < norm.length; i++) {
    h ^= norm.charCodeAt(i);
    h = Math.imul(h, 16777619);
  }
  return `${norm.length}:${(h >>> 0).toString(36)}`;
}

/* session 用登录令牌尾段：退出重登令牌变化，自然视为新会话重新播放 */
export function playedRecently(text: string, session = '') {
  const t = played.get(`${scanFingerprint(text)}|${session}`);
  return !!t && Date.now() - t < WINDOW_MS;
}

export function markPlayed(text: string, session = '') {
  played.set(`${scanFingerprint(text)}|${session}`, Date.now());
}

function easeInOut(t: number) {
  return t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
}
function easeOut(t: number) {
  return 1 - Math.pow(1 - t, 3);
}

/**
 * 扫描可视化：沿真实命中坐标推进光刃，命中处停顿并回调捕获。
 * 只负责时序与几何，业务状态由调用方维护。
 */
export function useScanReveal(opts: {
  viewport: Ref<HTMLElement | null>;
  inner: Ref<HTMLElement | null>;
  content: Ref<HTMLElement | null>;
  head: Ref<HTMLElement | null>;
  trail: Ref<HTMLElement | null>;
  hits: () => ScanHit[];
  onCapture?: (hit: ScanHit) => void;
  onProgress?: (chars: number, total: number) => void;
  onDone?: () => void;
}) {
  const active = ref(false);
  const pct = ref(0);
  const chars = ref(0);
  const total = ref(0);
  const durationMs = ref(0);

  let raf = 0;
  let startedAt = 0;
  let finished = true;
  let lastTick = 0;
  let lines: LineBox[] = [];
  let lineStarts: number[] = [];
  let pathW = 0;
  let originLeft = 0;
  let originTop = 0;
  let totalChars = 0;
  let nodes: TextNodeRef[] = [];
  let phases: Phase[] = [];
  let pauses: Pause[] = [];

  function collectNodes(content: HTMLElement) {
    const walker = document.createTreeWalker(content, NodeFilter.SHOW_TEXT);
    const list: TextNodeRef[] = [];
    let pos = 0;
    let cur = walker.nextNode();
    while (cur) {
      const t = cur as Text;
      const len = t.data.length;
      if (len) {
        list.push({ node: t, start: pos, end: pos + len });
        pos += len;
      }
      cur = walker.nextNode();
    }
    return { list, count: pos };
  }

  function measure() {
    const content = opts.content.value;
    const inner = opts.inner.value;
    if (!content || !inner) return false;

    const innerRect = inner.getBoundingClientRect();
    const range = document.createRange();
    range.selectNodeContents(content);
    const rects = Array.from(range.getClientRects()).filter((r) => r.width > 0.5 && r.height > 0.5);

    // Range 在多段内联节点上会按 span 切碎，按行顶坐标合并
    const merged: { top: number; left: number; right: number; height: number }[] = [];
    for (const r of rects) {
      const top = r.top - innerRect.top;
      const left = r.left - innerRect.left;
      const right = r.right - innerRect.left;
      const hit = merged.find((l) => Math.abs(l.top - top) < 4);
      if (hit) {
        hit.left = Math.min(hit.left, left);
        hit.right = Math.max(hit.right, right);
        hit.height = Math.max(hit.height, r.height);
      } else {
        merged.push({ top, left, right, height: r.height });
      }
    }
    merged.sort((a, b) => a.top - b.top);
    lines = merged.map((l) => ({ left: l.left, top: l.top, width: Math.max(1, l.right - l.left), height: l.height }));
    lineStarts = [];
    let acc = 0;
    for (const l of lines) { lineStarts.push(acc); acc += l.width; }
    pathW = acc;
    if (!pathW) return false;
    originLeft = innerRect.left;
    originTop = innerRect.top;

    const col = collectNodes(content);
    nodes = col.list;
    totalChars = col.count;
    return true;
  }

  /** 字符偏移在扫描路径上的精确距离：用单字 Range 取起点，避免多段内联节点重复计宽 */
  function distanceAt(k: number) {
    if (k <= 0 || !nodes.length || !lines.length) return 0;
    const item = nodes.find((n) => k >= n.start && k < n.end) || nodes[nodes.length - 1];
    const local = Math.max(0, Math.min(item.end - item.start - 1, k - item.start));
    const r = document.createRange();
    r.setStart(item.node, local);
    r.setEnd(item.node, Math.min(item.end - item.start, local + 1));
    const rect = r.getClientRects()[0];
    if (!rect) return 0;
    const top = rect.top - originTop;
    let idx = 0;
    for (let i = 0; i < lines.length; i++) {
      if (top >= lines[i].top - 3 && top <= lines[i].top + lines[i].height + 3) { idx = i; break; }
      if (top > lines[i].top) idx = i;
    }
    const l = lines[idx];
    const dx = Math.max(0, Math.min(l.width, rect.left - originLeft - l.left));
    return Math.max(0, Math.min(pathW, lineStarts[idx] + dx));
  }

  function posAt(d: number) {
    let acc = 0;
    for (const l of lines) {
      if (d <= acc + l.width) return { x: l.left + Math.max(0, d - acc), y: l.top, h: l.height };
      acc += l.width;
    }
    const last = lines[lines.length - 1] || { left: 0, top: 0, width: 0, height: 18 };
    return { x: last.left + last.width, y: last.top, h: last.height };
  }

  function build() {
    const list = (opts.hits() || []).slice().sort((a, b) => a.start - b.start);
    pauses = list.map((h) => ({
      at: Math.max(0, Math.min(pathW, distanceAt(h.start))),
      t: 0,
      hit: h,
      fired: false,
    }));

    const pauseTotal = pauses.length * PAUSE_MS;
    const minMove = Math.max(520, MIN_MS - pauseTotal);
    const maxMove = Math.max(minMove, MAX_MS - pauseTotal);
    const moveMs = Math.max(minMove, Math.min(maxMove, totalChars * 11));
    const v = pathW / moveMs;

    phases = [];
    let t = 0;
    let d = 0;
    for (const p of pauses) {
      const dist = Math.max(0, p.at - d);
      const dur = dist / v;
      phases.push({ t0: t, t1: t + dur, d0: d, d1: p.at, ease: true });
      t += dur;
      d = p.at;
      phases.push({ t0: t, t1: t + PAUSE_MS, d0: d, d1: d, ease: false });
      p.t = t;
      t += PAUSE_MS;
    }
    const dist = Math.max(0, pathW - d);
    const dur = dist / v;
    phases.push({ t0: t, t1: t + dur, d0: d, d1: pathW, ease: false });
    if (!phases.length) phases.push({ t0: 0, t1: 1, d0: 0, d1: pathW, ease: false });
  }

  function updateHead(pos: { x: number; y: number; h: number }) {
    const head = opts.head.value;
    if (head) {
      head.style.transform = `translate3d(${pos.x}px, ${pos.y}px, 0)`;
      head.style.height = `${Math.max(10, pos.h)}px`;
    }
    const trail = opts.trail.value;
    if (trail) {
      trail.style.transform = `translate3d(${Math.max(-70, pos.x - 68)}px, ${pos.y}px, 0)`;
      trail.style.height = `${Math.max(10, pos.h)}px`;
    }
    const vp = opts.viewport.value;
    if (vp) {
      if (pos.y < vp.scrollTop + 6 || pos.y > vp.scrollTop + vp.clientHeight - 24) {
        const max = Math.max(0, vp.scrollHeight - vp.clientHeight);
        vp.scrollTop = Math.max(0, Math.min(max, pos.y - vp.clientHeight * 0.42));
      }
    }
  }

  function pingHead() {
    const head = opts.head.value;
    if (!head) return;
    head.classList.remove('ping');
    // 强制重排以便连续命中也能重播动画
    void head.offsetWidth;
    head.classList.add('ping');
    setTimeout(() => head.classList.remove('ping'), 280);
  }

  function finish() {
    if (finished) return;
    finished = true;
    cancelAnimationFrame(raf);
    active.value = false;
    pct.value = 100;
    chars.value = totalChars;
    durationMs.value = Math.round(performance.now() - startedAt);
    const vp = opts.viewport.value;
    if (vp && vp.scrollTop > 0) vp.scrollTo({ top: 0, behavior: 'smooth' });
    opts.onDone?.();
  }

  function frame(now: number) {
    if (!active.value) return;
    const t = now - startedAt;
    const last = phases[phases.length - 1];
    let d = pathW;
    if (t < last.t1) {
      let ph = phases[0];
      for (const p of phases) {
        if (t >= p.t0 && t <= p.t1) { ph = p; break; }
      }
      const local = ph.t1 <= ph.t0 ? 1 : Math.max(0, Math.min(1, (t - ph.t0) / (ph.t1 - ph.t0)));
      const k = ph.ease ? easeInOut(local) : easeOut(local);
      d = ph.d0 + (ph.d1 - ph.d0) * k;
    }

    updateHead(posAt(d));

    if (now - lastTick > 55) {
      lastTick = now;
      const p = pathW > 0 ? Math.min(1, d / pathW) : 1;
      pct.value = Math.round(p * 100);
      chars.value = Math.round(p * totalChars);
      opts.onProgress?.(chars.value, totalChars);
    }

    for (const p of pauses) {
      if (!p.fired && t >= p.t) {
        p.fired = true;
        // 停顿瞬间先把读数对齐到真实命中位置，避免捕获时数字滞后
        const sp = pathW > 0 ? Math.min(1, p.at / pathW) : 1;
        pct.value = Math.round(sp * 100);
        chars.value = Math.min(totalChars, Math.max(0, p.hit.start));
        lastTick = now;
        opts.onProgress?.(chars.value, totalChars);
        pingHead();
        opts.onCapture?.(p.hit);
      }
    }

    if (t >= last.t1) {
      finish();
      return;
    }
    raf = requestAnimationFrame(frame);
  }

  async function play() {
    stop();
    finished = false;
    startedAt = performance.now();
    active.value = true;
    pct.value = 0;
    chars.value = 0;
    durationMs.value = 0;
    await nextTick();
    if (!measure()) {
      finish();
      return;
    }
    await nextTick();
    build();
    lastTick = 0;
    const start = posAt(0);
    updateHead(start);
    raf = requestAnimationFrame(frame);
  }

  function stop() {
    cancelAnimationFrame(raf);
    active.value = false;
    finished = true;
    pct.value = 0;
    chars.value = 0;
  }

  function skip() {
    if (!active.value) return;
    finish();
  }

  return { active, pct, chars, total, durationMs, play, stop, skip };
}

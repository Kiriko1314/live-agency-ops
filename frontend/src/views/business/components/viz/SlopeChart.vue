<template>
  <div class="sl">
    <div class="sl-head"><span>{{ fromLabel }}</span><span>{{ toLabel }}</span></div>
    <svg :viewBox="`0 0 340 ${H}`" preserveAspectRatio="xMidYMid meet" class="sl-svg">
      <line :x1="X1" :y1="6" :x2="X1" :y2="H - 12" class="sl-guide" />
      <line :x1="X2" :y1="6" :x2="X2" :y2="H - 12" class="sl-guide" />
      <g v-for="(r, i) in list" :key="r.name" @click="$emit('select', r)" class="sl-row">
        <title>{{ r.name }}：{{ fromText(r) }} → {{ toText(r) }}</title>
        <text x="2" :y="(nameYs[i] ?? 0) + 3" class="sl-name">{{ short(r.name) }}</text>
        <line :x1="X1" :y1="yOf(r.prev)" :x2="X2" :y2="yOf(r.current)" :stroke="tone(r)" stroke-width="2" stroke-linecap="round" opacity=".8" />
        <circle :cx="X1" :cy="yOf(r.prev)" r="3" class="sl-dot-prev" />
        <circle :cx="X2" :cy="yOf(r.current)" r="4" :fill="tone(r)" />
        <text :x="X2 + 8" :y="yOf(r.current) + 3.5" class="sl-val" :style="{ fill: tone(r) }">{{ toText(r) }}</text>
        <text v-if="rank" x="330" :y="yOf(r.current) + 3.5" class="sl-move" :style="{ fill: tone(r) }">{{ moveText(r) }}</text>
      </g>
      <text v-if="!list.length" x="170" y="110" text-anchor="middle" class="sl-empty">暂无可对比场次</text>
    </svg>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

interface Row { name: string; prev: number; current: number }
const props = withDefaults(
  defineProps<{
    rows: Row[];
    limit?: number;
    rank?: boolean;
    fromLabel?: string;
    toLabel?: string;
    formatter?: (v: number) => string;
  }>(),
  { limit: 8, rank: false, fromLabel: '上一场', toLabel: '本场' }
);
defineEmits<{ (e: 'select', row: Row): void }>();

const H = 216;
const X1 = 96;
const X2 = 244;

const list = computed(() => (props.rows || []).filter((r) => r.prev > 0).slice(0, props.limit));
const max = computed(() => Math.max(1, ...list.value.map((r) => Math.max(r.prev, r.current))));

function yOf(v: number) {
  if (props.rank) {
    const span = Math.max(2, max.value - 1);
    return 12 + ((Number(v) - 1) / span) * (H - 40);
  }
  return H - 20 - (Number(v) / max.value) * (H - 44);
}

/** 左侧人名按上一场名次落位，做最小间距避让，避免人名叠字 */
const nameYs = computed(() => {
  if (!props.rank) return list.value.map((_, i) => 24 + i * 24);
  const arr = list.value.map((r, i) => ({ i, y: yOf(r.prev) })).sort((a, b) => a.y - b.y);
  let last = -Infinity;
  const out: number[] = [];
  arr.forEach((s) => {
    const y = Math.max(s.y, last + 12);
    out[s.i] = y;
    last = y;
  });
  return out;
});

const tone = (r: Row) => {
  const up = 'var(--emerald, #34d399)';
  const down = 'var(--rose, #fb7185)';
  return props.rank ? (r.current <= r.prev ? up : down) : r.current >= r.prev ? up : down;
};
const short = (s: string) => (s.length > 5 ? s.slice(0, 5) : s);
const fmt = (v: number) => (props.formatter ? props.formatter(v) : v >= 10000 ? (v / 10000).toFixed(1) + '万' : Math.round(v).toLocaleString());
const fromText = (r: Row) => (props.rank ? '#' + Math.round(r.prev) : fmt(r.prev));
const toText = (r: Row) => (props.rank ? '#' + Math.round(r.current) : fmt(r.current));
const moveText = (r: Row) => {
  const d = Math.round(r.prev) - Math.round(r.current);
  return d === 0 ? '—' : d > 0 ? '↑' + d : '↓' + Math.abs(d);
};
</script>

<style scoped>
.sl { width: 100%; height: 100%; display: flex; flex-direction: column; }
.sl-head { display: flex; justify-content: space-between; padding: 0 30px 2px 78px; font-size: 10px; color: var(--faint); }
.sl-svg { flex: 1; width: 100%; min-height: 0; }
.sl-guide { stroke: var(--line-soft, rgba(148, 163, 184, 0.2)); stroke-dasharray: 2 4; }
.sl-row { cursor: pointer; }
.sl-row:hover .sl-name { fill: var(--accent-t, var(--accent)); }
.sl-row:hover line { opacity: 1; }
.sl-name { font-size: 10.5px; fill: var(--mut); }
.sl-dot-prev { fill: rgba(148, 163, 184, 0.85); }
.sl-val { font-size: 10px; font-weight: 600; }
.sl-move { font-size: 9px; opacity: 0.9; }
.sl-empty { font-size: 11px; fill: var(--faint); }
</style>

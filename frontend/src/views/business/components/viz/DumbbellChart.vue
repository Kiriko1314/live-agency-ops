<template>
  <div class="db">
    <div v-for="r in rows" :key="r.name" class="db-row" :title="`${r.name}：${prevLabel} ${fmt(r.prev)} → ${fmt(r.current)}`" @click="$emit('select', r)">
      <span class="db-name">{{ r.name }}</span>
      <div class="db-track">
        <i class="db-mark prev" :style="{ left: pctOf(r, r.prev) + '%' }"></i>
        <i class="db-link" :style="{ left: pctOf(r, Math.min(r.prev, r.current)) + '%', width: Math.abs(pctOf(r, r.current) - pctOf(r, r.prev)) + '%', background: better(r) ? 'color-mix(in srgb, var(--emerald, #34d399) 45%, transparent)' : 'color-mix(in srgb, var(--rose, #fb7185) 45%, transparent)' }"></i>
        <i class="db-mark curr" :style="{ left: pctOf(r, r.current) + '%', background: better(r) ? 'var(--emerald, #34d399)' : 'var(--rose, #fb7185)' }"></i>
        <i v-if="normalize === 'shared' && lo < 0" class="db-zero" :style="{ left: pctOf(r, 0) + '%' }"></i>
      </div>
      <span class="db-val">{{ fmt(r.current) }}</span>
      <span class="db-delta" :style="{ color: better(r) ? 'var(--emerald, #34d399)' : 'var(--rose, #fb7185)' }">
        {{ Math.abs(r.prev) > 0.0001 ? deltaText(r) : '—' }}
      </span>
    </div>
    <div v-if="!rows.length" class="db-empty">暂无对比数据</div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

interface Row { name: string; prev: number; current: number }
const props = withDefaults(
  defineProps<{
    rows: Row[];
    prevLabel?: string;
    deltaMode?: 'pct' | 'diff';
    normalize?: 'shared' | 'row';
    formatter?: (v: number) => string;
    diffFormatter?: (v: number) => string;
  }>(),
  { prevLabel: '基准', deltaMode: 'pct', normalize: 'shared' }
);
defineEmits<{ (e: 'select', row: Row): void }>();

const lo = computed(() => Math.min(0, ...props.rows.flatMap((r) => [Number(r.prev), Number(r.current)])));
const hi = computed(() => Math.max(1, ...props.rows.flatMap((r) => [Number(r.prev), Number(r.current)])));
const span = computed(() => hi.value - lo.value || 1);
const clamp = (v: number) => Math.min(100, Math.max(0, v));
const pctOf = (r: Row, v: number) => {
  if (props.normalize === 'row') {
    const m = Math.max(1, Number(r.prev), Number(r.current)) * 1.06;
    return clamp((Number(v) / m) * 100);
  }
  return clamp(((Number(v) - lo.value) / span.value) * 100);
};
const delta = (r: Row) => (Math.abs(r.prev) > 0.0001 ? ((r.current - r.prev) / Math.abs(r.prev)) * 100 : 0);
const better = (r: Row) => r.current >= r.prev;
const fmt = (v: number) => (props.formatter ? props.formatter(v) : v >= 10000 ? (v / 10000).toFixed(1) + '万' : Math.round(v).toLocaleString());
function deltaText(r: Row) {
  const arrow = better(r) ? '▲' : '▼';
  if (props.deltaMode === 'diff') {
    const d = r.current - r.prev;
    const body = props.diffFormatter ? props.diffFormatter(d) : (d > 0 ? '+' : '') + fmt(Math.abs(d));
    return arrow + ' ' + body;
  }
  return arrow + ' ' + Math.abs(delta(r)).toFixed(1) + '%';
}
</script>

<style scoped>
.db { display: flex; flex-direction: column; gap: 9px; padding: 4px 0; }
.db-row { display: grid; grid-template-columns: 66px minmax(0, 1fr) 58px 56px; gap: 8px; align-items: center; cursor: pointer; }
.db-row:hover .db-name { color: var(--accent-t, var(--accent)); }
.db-name { font-size: 11.5px; color: var(--sub); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.db-track { position: relative; height: 8px; background: var(--input-bg); border-radius: 999px; }
.db-mark { position: absolute; top: 50%; width: 9px; height: 9px; border-radius: 50%; transform: translate(-50%, -50%); }
.db-mark.prev { background: rgba(148, 163, 184, 0.8); }
.db-zero { position: absolute; top: 50%; width: 1px; height: 16px; transform: translate(-50%, -50%); background: var(--line, rgba(148, 163, 184, 0.4)); }
.db-link { position: absolute; top: 50%; height: 3px; transform: translateY(-50%); border-radius: 999px; }
.db-val { font-size: 11px; text-align: right; color: var(--text); font-variant-numeric: tabular-nums; }
.db-delta { font-size: 10px; text-align: right; font-variant-numeric: tabular-nums; }
.db-empty { padding: 24px 0; text-align: center; color: var(--faint); font-size: 12px; }
</style>

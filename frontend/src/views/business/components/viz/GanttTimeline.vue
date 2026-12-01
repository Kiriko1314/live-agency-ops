<template>
  <div class="gt">
    <div class="gt-axis">
      <span v-for="t in ticks" :key="t.offset" :style="{ left: t.pct + '%' }">{{ t.label }}</span>
    </div>
    <div v-for="lane in lanes" :key="lane.kind" class="gt-lane">
      <span class="gt-lane-name">{{ lane.kind }}</span>
      <div class="gt-track">
        <i v-for="t in ticks" :key="t.offset" class="gt-grid" :style="{ left: t.pct + '%' }"></i>
        <i v-if="minOffset < 0" class="gt-today" :style="{ left: pos(0) + '%' }"></i>
        <span
          v-for="(it, i) in lane.items"
          :key="i"
          class="gt-dot"
          :class="levelClass(it.offset)"
          :style="{ left: pos(it.offset) + '%' }"
          :title="`${it.name} · ${it.date} · ${it.label || ''}`"
          @click="$emit('select', it)"
        ></span>
      </div>
    </div>
    <div class="gt-legend">
      <span><i class="lg today"></i>今天</span>
      <span><i class="lg warn"></i>60 天内</span>
      <span><i class="lg bad"></i>已过期</span>
      <span><i class="lg ok"></i>正常</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

interface Item { name: string; kind: string; date: string; offset: number; label?: string }
const props = withDefaults(defineProps<{ items: Item[]; days?: number; minOffset?: number }>(), { days: 90, minOffset: 0 });
defineEmits<{ (e: 'select', item: Item): void }>();

const ticks = computed(() => {
  const t = new Date();
  const offsets = [...new Set([props.minOffset, 0, 30, 60, 90].filter((d) => d >= props.minOffset && d <= props.days))];
  return offsets.map((d) => {
    const dt = new Date(t.getTime() + d * 86400000);
    return { offset: d, pct: ((d - props.minOffset) / (props.days - props.minOffset)) * 100, label: `${String(dt.getMonth() + 1).padStart(2, '0')}-${String(dt.getDate()).padStart(2, '0')}` };
  });
});
const lanes = computed(() => {
  const groups = new Map<string, Item[]>();
  (props.items || []).forEach((it) => {
    const kind = it.kind || '其他';
    if (!groups.has(kind)) groups.set(kind, []);
    groups.get(kind)!.push(it);
  });
  return [...groups.entries()].map(([kind, items]) => ({ kind, items }));
});
const pos = (off: number) => Math.max(0.6, Math.min(99.4, ((Number(off) - props.minOffset) / (props.days - props.minOffset)) * 100));
function levelClass(off: number) {
  if (off < 0) return 'bad';
  if (off <= 60) return 'warn';
  return 'ok';
}
</script>

<style scoped>
.gt { display: flex; flex-direction: column; gap: 10px; padding: 2px 0; }
.gt-axis { position: relative; height: 14px; margin-left: 46px; font-size: 9.5px; color: var(--faint); }
.gt-axis span { position: absolute; transform: translateX(-50%); top: 0; }
.gt-lane { display: flex; align-items: center; gap: 8px; }
.gt-lane-name { flex: 0 0 38px; font-size: 10.5px; color: var(--mut); }
.gt-track { position: relative; flex: 1; height: 24px; }
.gt-grid { position: absolute; top: 2px; bottom: 2px; width: 1px; background: var(--line-soft, rgba(148, 163, 184, .18)); }
.gt-today { position: absolute; top: -2px; bottom: -2px; width: 2px; border-radius: 1px; background: var(--accent); opacity: .7; }
.gt-dot { position: absolute; top: 50%; width: 9px; height: 9px; border-radius: 50%; transform: translate(-50%, -50%); cursor: pointer; border: 1.5px solid var(--panel); transition: transform .12s; }
.gt-dot:hover { transform: translate(-50%, -50%) scale(1.5); }
.gt-dot.warn { background: var(--gold, #e7b93c); box-shadow: 0 0 7px color-mix(in srgb, var(--gold, #e7b93c) 55%, transparent); }
.gt-dot.bad { background: var(--rose, #fb7185); box-shadow: 0 0 8px color-mix(in srgb, var(--rose, #fb7185) 60%, transparent); }
.gt-dot.ok { background: var(--emerald, #34d399); box-shadow: 0 0 6px color-mix(in srgb, var(--emerald, #34d399) 45%, transparent); }
.gt-legend { display: flex; gap: 12px; font-size: 9.5px; color: var(--faint); padding-left: 46px; }
.gt-legend .lg { display: inline-block; width: 7px; height: 7px; border-radius: 50%; margin-right: 4px; }
.lg.today { background: var(--accent); }
.lg.warn { background: var(--gold, #e7b93c); }
.lg.bad { background: var(--rose, #fb7185); }
.lg.ok { background: var(--emerald, #34d399); }
</style>
<template>
  <div class="ms">
    <div class="ms-track" :style="{ height: height + 'px' }">
      <div
        v-for="(r, i) in rows"
        :key="r.name"
        class="ms-cell"
        :style="{ width: share(r) + '%', background: colorAt(i), height: blockH(r) + '%' }"
        :title="`${r.name} · ${Number(r.value).toLocaleString()}${r.rate != null ? ' · ' + r.rate + '%' : ''}`"
        @click="$emit('select', r)"
      >
        <span v-if="share(r) > 8 && blockH(r) > 26" class="ms-name">{{ r.name }}</span>
        <b v-if="share(r) > 8 && blockH(r) > 26" class="ms-val">{{ short(r.value) }}</b>
        <span v-if="r.rate != null && share(r) > 8 && blockH(r) > 26" class="ms-rate">{{ r.rate }}%</span>
      </div>
    </div>
    <div class="ms-legend">
      <span v-for="(r, i) in rows" :key="r.name"><i :style="{ background: colorAt(i) }"></i>{{ r.name }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

interface Row { name: string; value: number; rate?: number }
const props = withDefaults(defineProps<{ rows: Row[]; height?: number }>(), { height: 150 });
defineEmits<{ (e: 'select', row: Row): void }>();

const total = computed(() => Math.max(1, props.rows.reduce((s, r) => s + Number(r.value), 0)));
const share = (r: Row) => Math.max(3, (Number(r.value) / total.value) * 100);
const blockH = (r: Row) => {
  if (r.rate == null) return 100;
  const v = Number(r.rate);
  if (v <= 0) return 6;
  return Math.max(22, Math.min(100, v));
};
const short = (v: any) => (Number(v) >= 10000 ? (Number(v) / 10000).toFixed(1) + '万' : Number(v).toLocaleString());
function colorAt(i: number) {
  const vars = ['var(--accent)', 'var(--blue, #3b82f6)', 'var(--purple, #a78bfa)', 'var(--emerald, #34d399)', 'var(--gold, #e7b93c)', 'var(--rose, #fb7185)', 'var(--orange, #f97316)'];
  return `color-mix(in srgb, ${vars[i % vars.length]} 72%, transparent)`;
}
</script>

<style scoped>
.ms { display: flex; flex-direction: column; gap: 8px; }
.ms-track { display: flex; align-items: flex-end; gap: 2px; border-radius: 8px; overflow: hidden; background: var(--input-bg); }
.ms-cell { display: flex; flex-direction: column; align-items: flex-start; justify-content: flex-end; gap: 1px; border-radius: 4px 4px 0 0; padding: 6px 7px; cursor: pointer; transition: filter .15s, transform .15s; min-width: 0; }
.ms-cell:hover { filter: brightness(1.18); transform: translateY(-1px); }
.ms-name { font-size: 10px; color: rgba(255, 255, 255, .9); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 100%; }
.ms-val { font-size: 12px; color: #fff; }
.ms-rate { font-size: 9px; color: rgba(255, 255, 255, .75); }
.ms-legend { display: flex; flex-wrap: wrap; gap: 8px; font-size: 10px; color: var(--faint); }
.ms-legend i { display: inline-block; width: 7px; height: 7px; border-radius: 2px; margin-right: 4px; }
</style>
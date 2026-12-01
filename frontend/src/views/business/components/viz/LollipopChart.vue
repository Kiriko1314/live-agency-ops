<template>
  <div class="lp">
    <div v-for="r in rows" :key="r.name" class="lp-row" @click="$emit('select', r)">
      <span class="lp-name">{{ r.name }}</span>
      <div class="lp-track">
        <i class="lp-line" :style="{ width: pct(r.value) + '%' }"></i>
        <i class="lp-dot" :style="{ left: pct(r.value) + '%' }"></i>
      </div>
      <b class="lp-val">{{ r.value }}</b>
    </div>
    <div v-if="!rows.length" class="lp-empty">暂无数据</div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

const props = defineProps<{ rows: { name: string; value: number }[] }>();
const max = computed(() => Math.max(1, ...props.rows.map((r) => Number(r.value))));
const pct = (v: number) => Math.max(2, Math.round((Number(v) / max.value) * 100));
defineEmits<{ (e: 'select', row: any): void }>();
</script>

<style scoped>
.lp { display: flex; flex-direction: column; gap: 9px; padding: 2px 0; }
.lp-row { display: grid; grid-template-columns: 66px minmax(0, 1fr) 36px; gap: 8px; align-items: center; cursor: pointer; }
.lp-row:hover .lp-name { color: var(--accent-t, var(--accent)); }
.lp-name { font-size: 11.5px; color: var(--sub); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.lp-track { position: relative; height: 2px; background: var(--line-soft, rgba(148, 163, 184, .2)); border-radius: 999px; }
.lp-line { position: absolute; left: 0; top: 0; height: 2px; border-radius: 999px; background: color-mix(in srgb, var(--accent) 55%, transparent); }
.lp-dot { position: absolute; top: 50%; width: 8px; height: 8px; border-radius: 50%; transform: translate(-50%, -50%); background: var(--accent); box-shadow: 0 0 8px color-mix(in srgb, var(--accent) 45%, transparent); }
.lp-val { font-size: 11px; text-align: right; color: var(--text); }
.lp-empty { padding: 24px 0; text-align: center; color: var(--faint); font-size: 12px; }
</style>
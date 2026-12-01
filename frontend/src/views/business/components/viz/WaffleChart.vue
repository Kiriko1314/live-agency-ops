<template>
  <div class="wf" :style="{ '--c': color }">
    <div class="wf-grid" :style="{ gridTemplateColumns: `repeat(10, 1fr)` }">
      <i v-for="i in 100" :key="i" :class="{ on: i <= filled }" :title="`${i <= filled ? '已完成' : '未完成'} · ${i}%`"></i>
    </div>
    <div class="wf-meta">
      <b>{{ display }}<small>%</small></b>
      <span>{{ label }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

// 后端聚合值经 JSON 可能是字符串（如 "55.6"），内部本就有 Number() 兜底，签名放宽避免 Vue 类型告警（2026-11-20 大排查）
const props = withDefaults(defineProps<{ value: number | string; label?: string; color?: string }>(), {
  label: '',
  color: 'var(--emerald, #34d399)'
});
const filled = computed(() => Math.max(0, Math.min(100, Math.round(Number(props.value) || 0))));
const display = computed(() => (Number.isInteger(Number(props.value)) ? Number(props.value) : Number(props.value).toFixed(1)));
</script>

<style scoped>
.wf { display: flex; align-items: center; gap: 16px; height: 100%; padding: 4px 2px; }
.wf-grid { flex: 0 0 54%; height: 100%; display: grid; grid-template-rows: repeat(10, 1fr); gap: 3px; }
.wf-grid i {
  width: 100%;
  height: 100%;
  border-radius: 3px;
  background: color-mix(in srgb, var(--c) 12%, transparent);
  border: 1px solid color-mix(in srgb, var(--c) 16%, transparent);
  transition: transform .12s, background .2s;
}
.wf-grid i.on {
  background: var(--c);
  border-color: var(--c);
  box-shadow: 0 0 6px color-mix(in srgb, var(--c) 35%, transparent);
}
.wf-grid i:hover { transform: scale(1.15); }
.wf-meta { display: flex; flex-direction: column; gap: 2px; }
.wf-meta b { font-size: 26px; color: var(--c); font-variant-numeric: tabular-nums; }
.wf-meta b small { font-size: 12px; color: var(--faint); margin-left: 2px; }
.wf-meta span { font-size: 10.5px; color: var(--faint); }
</style>
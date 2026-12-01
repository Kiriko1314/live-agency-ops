<template>
  <div class="bl">
    <div class="bl-head">
      <span class="bl-label">{{ label }}</span>
      <b class="bl-num" :style="{ color }">{{ display }}<small>%</small></b>
    </div>
    <div class="bl-track">
      <i class="bl-zone z1" :style="{ width: (target * 0.7) + '%' }"></i>
      <i class="bl-zone z2" :style="{ left: (target * 0.7) + '%', width: (target * 0.3) + '%' }"></i>
      <i class="bl-bar" :style="{ width: Math.min(100, value) + '%', background: color }"></i>
      <i class="bl-target" :style="{ left: target + '%' }"></i>
    </div>
    <div class="bl-foot">
      <span>0</span>
      <span>目标 {{ target }}%</span>
      <span>100%</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

const props = withDefaults(defineProps<{ value: number; target?: number; max?: number; label?: string; color?: string }>(), {
  target: 80,
  max: 100,
  label: 'SLA',
  color: 'var(--emerald, #34d399)'
});
const display = computed(() => (Number.isInteger(Number(props.value)) ? Number(props.value) : Number(props.value).toFixed(1)));
</script>

<style scoped>
.bl { display: flex; flex-direction: column; gap: 8px; padding: 2px 0; }
.bl-head { display: flex; justify-content: space-between; align-items: baseline; }
.bl-label { font-size: 11.5px; color: var(--mut); }
.bl-num { font-size: 24px; font-weight: 800; font-variant-numeric: tabular-nums; }
.bl-num small { font-size: 11px; color: var(--faint); margin-left: 2px; }
.bl-track { position: relative; height: 14px; border-radius: 4px; overflow: hidden; background: var(--input-bg); }
.bl-zone { position: absolute; top: 0; bottom: 0; }
.bl-zone.z1 { left: 0; background: rgba(148, 163, 184, .08); }
.bl-zone.z2 { background: rgba(148, 163, 184, .16); }
.bl-bar { position: absolute; left: 0; top: 0; bottom: 0; border-radius: 4px; opacity: .9; }
.bl-target { position: absolute; top: -3px; bottom: -3px; width: 2px; background: var(--text); opacity: .7; }
.bl-foot { display: flex; justify-content: space-between; font-size: 9.5px; color: var(--faint); }
</style>
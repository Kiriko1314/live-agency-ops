<template>
  <div class="hs-wrap">
    <div ref="el" class="hs" :style="{ height: (height - 20) + 'px' }"></div>
    <div class="hs-dates">
      <span v-for="d in dateLabels" :key="d">{{ d }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount, watch, nextTick } from 'vue';
import * as echarts from 'echarts';
import { heatStripOption } from './chartKit';

const props = withDefaults(defineProps<{ days: { date: string; value: number }[]; dark?: boolean; height?: number }>(), {
  dark: false,
  height: 96
});
const dateLabels = computed(() => (props.days || []).filter((_, i) => i % 2 === 0).map((d) => String(d.date).slice(-5)));

const el = ref<HTMLElement>();
let chart: echarts.ECharts | null = null;

function render() {
  if (!el.value) return;
  chart?.dispose();
  chart = echarts.init(el.value);
  chart.setOption(heatStripOption(props.days || [], props.dark));
}
const onResize = () => chart?.resize();

onMounted(() => {
  nextTick(render);
  window.addEventListener('resize', onResize);
});
watch(() => [props.days, props.dark], () => nextTick(render), { deep: true });
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize);
  chart?.dispose();
});
</script>

<style scoped>
.hs-wrap { width: 100%; display: flex; flex-direction: column; }
.hs { width: 100%; }
.hs-dates { display: flex; justify-content: space-between; padding: 2px 8px 0; font-size: 9.5px; color: var(--faint); }
</style>
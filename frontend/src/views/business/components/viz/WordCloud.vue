<template>
  <div ref="box" class="wc">
    <span
      v-for="w in placed"
      :key="w.name"
      class="wc-word"
      :style="{ left: w.x + 'px', top: w.y + 'px', fontSize: w.size + 'px', color: w.color, opacity: w.opacity }"
      :title="`${w.name} · ${w.value}`"
      @click="$emit('select', w)"
    >{{ w.name }}</span>
    <span v-if="!placed.length" class="wc-empty">暂无词频数据</span>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, watch, nextTick } from 'vue';
import { vizPalette } from './chartKit';

const props = withDefaults(defineProps<{ words: { name: string; value: number }[]; dark?: boolean }>(), { dark: false });
const emit = defineEmits<{ (e: 'select', w: any): void }>();
const box = ref<HTMLElement>();
const placed = ref<{ name: string; value: number; size: number; x: number; y: number; color: string; opacity: number }[]>([]);

function layout() {
  const el = box.value;
  if (!el) return;
  const W = el.clientWidth || 420;
  const H = el.clientHeight || 220;
  const list = (props.words || []).slice(0, 18);
  if (!list.length) {
    placed.value = [];
    return;
  }
  const max = Math.max(1, ...list.map((w) => Number(w.value)));
  const canvas = document.createElement('canvas');
  const ctx = canvas.getContext('2d');
  const c = vizPalette();
  const colors = [c.accentT, c.gold, c.rose, c.emerald, c.blue, c.purple, c.orange];
  const out: typeof placed.value = [];
  const bboxes: { x1: number; y1: number; x2: number; y2: number }[] = [];
  list.forEach((w, i) => {
    const size = 11 + Math.sqrt(Number(w.value) / max) * 22;
    ctx!.font = `600 ${size}px -apple-system, "Microsoft YaHei", sans-serif`;
    const tw = ctx!.measureText(w.name).width;
    const th = size * 1.15;
    let ok = false;
    for (let step = 0; step < 320 && !ok; step++) {
      const angle = step * 0.55;
      const radius = 4 + step * 2.4;
      const cx = W / 2 + Math.cos(angle) * radius * 1.35;
      const cy = H / 2 + Math.sin(angle) * radius * 0.8;
      const b = { x1: cx - tw / 2, x2: cx + tw / 2, y1: cy - th / 2, y2: cy + th / 2 };
      if (b.x1 < 2 || b.x2 > W - 2 || b.y1 < 2 || b.y2 > H - 2) continue;
      const hit = bboxes.some((o) => !(b.x2 < o.x1 || b.x1 > o.x2 || b.y2 < o.y1 || b.y1 > o.y2));
      if (hit) continue;
      bboxes.push(b);
      out.push({ name: w.name, value: w.value, size: Math.round(size * 10) / 10, x: Math.round(cx), y: Math.round(cy), color: colors[i % colors.length], opacity: 0.92 - i * 0.02 });
      ok = true;
    }
  });
  placed.value = out;
}

const onResize = () => layout();
onMounted(() => {
  nextTick(layout);
  window.addEventListener('resize', onResize);
});
watch(() => props.words, () => nextTick(layout), { deep: true });
onBeforeUnmount(() => window.removeEventListener('resize', onResize));
</script>

<style scoped>
.wc { position: relative; width: 100%; height: 100%; overflow: hidden; }
.wc-word {
  position: absolute;
  transform: translate(-50%, -50%);
  font-weight: 600;
  line-height: 1;
  white-space: nowrap;
  cursor: pointer;
  transition: transform .15s ease, opacity .15s;
  letter-spacing: 0.01em;
}
.wc-word:hover { transform: translate(-50%, -50%) scale(1.18); opacity: 1 !important; text-shadow: 0 0 14px currentColor; }
.wc-empty { position: absolute; inset: 0; display: flex; align-items: center; justify-content: center; color: var(--faint); font-size: 12px; }
</style>
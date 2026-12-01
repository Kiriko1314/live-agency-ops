<template>
  <div class="ap" :class="[mode, { dark }]">
    <div class="ap-anchor" :class="{ active: anchorActive }" :style="{ '--clr': anchorColor }">
      <span class="ap-pulse"></span>
      <span class="ap-anchor-txt">{{ anchorLabel }}</span>
    </div>
    <template v-for="(s, i) in stageList" :key="s.key">
      <div class="ap-link">
        <i class="ap-line"></i>
        <i class="ap-flow" :style="{ animationDelay: i * 0.28 + 's' }"></i>
        <span class="ap-arrow"></span>
      </div>
      <div class="ap-stage" :class="{ hot: s.count > 0 }" :style="{ '--clr': s.color || 'var(--accent)' }" @click="select(s)">
        <span class="ap-node" :title="s.desc">
          <b>{{ s.count != null ? s.count : '0' + (i + 1) }}</b>
        </span>
        <span class="ap-name">{{ s.name }}</span>
        <span class="ap-desc">{{ s.short }}</span>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

const props = withDefaults(defineProps<{
  trace?: { name: string; count: number }[] | null;
  mode?: 'full' | 'compact';
  dark?: boolean;
  anchorLabel?: string;
  anchorActive?: boolean;
  anchorColor?: string;
}>(), {
  trace: null,
  mode: 'full',
  dark: false,
  anchorLabel: '素材入库',
  anchorActive: true,
  anchorColor: 'var(--accent, #22d3ee)'
});

const emit = defineEmits<{ (e: 'select', stage: any): void }>();

const DEF = [
  { key: 'ac', name: 'AC 自动机', step: 'AC自动机', short: '直接命中', desc: '多模式串一次扫描：累计直接命中敏感词数', color: 'var(--accent, #22d3ee)' },
  { key: 'variant', name: '变体还原', step: '变体还原', short: '变体命中', desc: '谐音/形近/拆字归一后复扫：累计命中数', color: 'var(--blue, #3b82f6)' },
  { key: 'simhash', name: 'SimHash', step: 'SimHash', short: '近重复', desc: '64 位指纹比对：累计识别出的近重复/洗稿条数', color: 'var(--purple, #a78bfa)' },
  { key: 'bm25', name: 'BM25', step: 'BM25', short: '相关性命中', desc: '命中词与文本相关性评分：累计相关性命中条数', color: 'var(--gold, #e7b93c)' },
  { key: 'score', name: '加权评分', step: '加权评分', short: '高风险定级', desc: '多因子汇总：累计判定为高风险的审查任务数', color: 'var(--emerald, #34d399)' }
];

const stageList = computed(() => {
  const map = new Map<string, number>();
  (props.trace || []).forEach((t) => map.set(t.name, Number((t as any).cnt ?? (t as any).count ?? 0)));
  const hasTrace = Array.isArray(props.trace) && props.trace.length > 0;
  return DEF.map((s) => ({ ...s, count: hasTrace ? map.get(s.step) ?? 0 : null }));
});

function select(s: any) {
  emit('select', s);
}
</script>

<style scoped>
.ap {
  display: flex;
  align-items: center;
  width: 100%;
  padding: 18px 4px 12px;
}
.ap-anchor {
  flex: 0 0 auto;
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 999px;
  border: 1px dashed color-mix(in srgb, var(--clr) 65%, transparent);
  color: var(--clr);
  font-size: 11px;
  white-space: nowrap;
}
.ap-pulse {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--clr);
  box-shadow: 0 0 0 0 color-mix(in srgb, var(--clr) 45%, transparent);
  animation: ap-pulse 1.8s infinite;
}
.ap-link {
  position: relative;
  flex: 1 1 40px;
  min-width: 26px;
  height: 2px;
}
.ap-line {
  position: absolute;
  inset: 0;
  background: repeating-linear-gradient(90deg, var(--line-soft, rgba(148,163,184,.25)) 0 6px, transparent 6px 12px);
}
.ap-flow {
  position: absolute;
  top: -2px;
  left: 0;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--accent-t, var(--accent));
  box-shadow: 0 0 10px 2px color-mix(in srgb, var(--accent) 55%, transparent);
  animation: ap-flow 2.6s linear infinite;
}
.ap-arrow {
  position: absolute;
  right: -2px;
  top: -3px;
  width: 0;
  height: 0;
  border-left: 5px solid var(--line-soft, rgba(148,163,184,.4));
  border-top: 4px solid transparent;
  border-bottom: 4px solid transparent;
}
.ap-stage {
  flex: 0 0 auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  cursor: pointer;
  transition: transform .18s;
}
.ap-stage:hover { transform: translateY(-2px); }
.ap-node {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 1px solid color-mix(in srgb, var(--clr) 55%, transparent);
  background: radial-gradient(circle at 30% 25%, color-mix(in srgb, var(--clr) 26%, transparent), transparent 70%);
  box-shadow: 0 0 16px color-mix(in srgb, var(--clr) 18%, transparent);
  color: var(--clr);
  font-size: 15px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}
.ap-stage.hot .ap-node { animation: ap-glow 2.4s ease-in-out infinite; }
.ap-name { font-size: 11.5px; color: var(--text); }
.ap-desc { font-size: 9.5px; color: var(--faint); }
.ap.compact .ap-node { width: 40px; height: 40px; font-size: 13px; }
.ap.compact .ap-name { font-size: 10.5px; }
.ap.compact .ap-desc { display: none; }
.ap.compact { padding: 10px 2px 6px; }
.ap.dark .ap-name { color: var(--text); }
.ap.dark .ap-desc { color: var(--faint); }
.ap.dark .ap-line { background: repeating-linear-gradient(90deg, var(--line-soft) 0 6px, transparent 6px 12px); }

@keyframes ap-flow {
  0% { transform: translateX(0); opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { transform: translateX(calc(100% - 6px)); opacity: 0; }
}
@keyframes ap-pulse {
  0% { box-shadow: 0 0 0 0 color-mix(in srgb, var(--clr) 45%, transparent); }
  70% { box-shadow: 0 0 0 9px transparent; }
  100% { box-shadow: 0 0 0 0 transparent; }
}
@keyframes ap-glow {
  0%, 100% { box-shadow: 0 0 14px color-mix(in srgb, var(--clr) 16%, transparent); }
  50% { box-shadow: 0 0 24px color-mix(in srgb, var(--clr) 36%, transparent); }
}

@media (max-width: 900px) {
  .ap { flex-wrap: wrap; row-gap: 10px; }
  .ap-link { flex-basis: 20px; }
}
</style>
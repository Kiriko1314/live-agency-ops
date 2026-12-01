<template>
  <div class="db-page" v-loading="loading">
    <div class="db-title">
      <div>
        <div class="eyebrow">COMPLIANCE REPORT</div>
        <h1>合规报告看板</h1>
        <p>审查任务节奏、违规来源与高频命中的一页速读，面向周会与导师汇报。</p>
      </div>
      <div class="head-act">
        <span class="stamp">生成于 {{ generatedAt }}</span>
        <el-button size="small" type="primary" @click="openKpi()">违规与整改分析</el-button>
      </div>
    </div>

    <div class="db-kpis">
      <div v-for="k in kpis" :key="k.label" class="db-kpi" :style="{ '--c': k.color }" @click="openKpi(k)">
        <div class="lbl">{{ k.label }}</div>
        <div class="val">{{ k.value }}<small>{{ k.unit }}</small></div>
        <div class="foot">{{ k.foot }}</div>
      </div>
    </div>

    <div class="db-grid">
      <div class="db-panel p-heat">
        <div class="db-head"><span class="t">近 14 日审查热力</span><span class="s">格子=当日审查任务数 · 深色为高峰</span></div>
        <heat-strip :days="heatDays" :height="108" />
        <div class="peak-row">
          <span class="peak-tag">峰值日</span>
          <span v-for="d in topDays" :key="d.date" class="peak-chip">{{ d.date.slice(5) }} · {{ d.value }} 个</span>
          <span class="ph-note" style="margin: 0 0 0 auto">共 {{ trendTotal }} 个审查任务</span>
        </div>
      </div>

      <div class="db-panel p-risk">
        <div class="db-head"><span class="t">高风险暴露</span><span class="s">高 + 严重 占总违规</span></div>
        <bullet-chart :value="highPct" :target="20" label="高风险占比" :color="highPct > 20 ? 'var(--rose)' : 'var(--emerald, #34d399)'" />
        <div class="sev-rows">
          <div v-for="s in sevRows" :key="s.name" class="sev-row">
            <i :style="{ background: s.color }"></i>
            <span>{{ s.name }}</span>
            <div class="sev-track"><b :style="{ width: s.pct + '%', background: s.color }"></b></div>
            <b class="sev-num">{{ s.value }}</b>
          </div>
        </div>
        <div class="ph-note">目标线 20% · 超过即触发合规专题复盘</div>
      </div>

      <div class="db-panel p-type">
        <div class="db-head"><span class="t">违规来源体量</span><span class="s">面积=命中条数 · 点块看明细</span></div>
        <div ref="typeRef" class="db-chart type"></div>
      </div>

      <div class="db-panel p-word">
        <div class="db-head"><span class="t">高频违规词云</span><span class="s">字号=命中次数 · 点词看明细</span></div>
        <div class="wc-box">
          <word-cloud :words="words" @select="openKpi" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue';
import * as echarts from 'echarts';
import request from '@/utils/request';
import { useRouter } from 'vue-router';
import HeatStrip from '@/views/business/components/viz/HeatStrip.vue';
import WordCloud from '@/views/business/components/viz/WordCloud.vue';
import BulletChart from '@/views/business/components/viz/BulletChart.vue';
import { treemapOption } from '@/views/business/components/viz/chartKit';
import { safePush } from '@/utils/navigation';

const router = useRouter();
const loading = ref(false);
const data = ref<any>({});
const generatedAt = ref(new Date().toTimeString().slice(0, 5));
const typeRef = ref<HTMLElement>();
let charts: echarts.ECharts[] = [];

const byType = computed<Record<string, number>>(() => data.value.byType || {});
const bySeverity = computed<Record<string, number>>(() => data.value.bySeverity || {});
const totalViol = computed(() => Object.values(byType.value).reduce((s: number, n: any) => s + Number(n), 0));
const high = computed(() => Number(bySeverity.value['高'] || 0) + Number(bySeverity.value['严重'] || 0));
const highPct = computed(() => (totalViol.value ? Math.round((high.value * 100) / totalViol.value) : 0));

const words = computed(() => (data.value.topWords || []).map((w: any) => ({ name: String(w.word), value: Number(w.count) })));
const heatDays = computed(() => {
  const trend = data.value.taskTrend || {};
  const out: { date: string; value: number }[] = [];
  const today = new Date();
  for (let i = 13; i >= 0; i--) {
    const d = new Date(today.getTime() - i * 86400000);
    const key = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
    out.push({ date: key, value: Number(trend[key] || 0) });
  }
  return out;
});
const trendTotal = computed(() => heatDays.value.reduce((s, d) => s + d.value, 0));
const topDays = computed(() =>
  heatDays.value
    .filter((d) => d.value > 0)
    .slice()
    .sort((a, b) => b.value - a.value)
    .slice(0, 3)
);

const sevRows = computed(() =>
  ['严重', '高', '中', '低']
    .filter((name) => bySeverity.value[name] != null)
    .map((name) => ({
      name,
      value: Number(bySeverity.value[name] || 0),
      pct: totalViol.value ? Math.max(3, Math.round((Number(bySeverity.value[name] || 0) * 100) / totalViol.value)) : 0,
      color: name === '严重' || name === '高' ? 'var(--rose)' : name === '中' ? 'var(--gold)' : 'var(--emerald, #34d399)'
    }))
);

const kpis = computed(() => [
  { label: '累计违规项', value: totalViol.value, unit: '项', foot: `算法来源 ${Object.keys(byType.value).length} 路`, color: 'var(--rose)' },
  { label: '高风险项', value: high.value, unit: '项', foot: '高 + 严重', color: 'var(--orange)' },
  { label: '高频词种类', value: words.value.length, unit: '种', foot: '词云展示', color: 'var(--gold)' },
  { label: '活跃审查日', value: Object.keys(data.value.taskTrend || {}).length, unit: '天', foot: '近 14 日窗口', color: 'var(--emerald, #34d399)' }
]);

function openKpi() {
  safePush(router, '/complianceCenter/violationAnalysis');
}

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/stats/dashboard', method: 'get' });
    data.value = res.data || {};
    generatedAt.value = new Date().toTimeString().slice(0, 5);
    await nextTick();
    renderAll();
  } finally {
    loading.value = false;
  }
}

function renderAll() {
  charts.forEach((c) => c.dispose());
  charts = [];
  if (!typeRef.value) return;
  const rows = Object.entries(byType.value)
    .map(([name, value]) => ({ name, value: Number(value) }))
    .sort((a, b) => b.value - a.value);
  const ch = echarts.init(typeRef.value);
  charts.push(ch);
  ch.setOption(treemapOption(rows, false, { extraLabel: '命中' }));
  ch.on('click', (p: any) => {
    if (p?.name && p.name !== 'root') openKpi();
  });
}

const onResize = () => charts.forEach((c) => c.resize());
onMounted(() => {
  window.addEventListener('resize', onResize);
  load();
});
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize);
  charts.forEach((c) => c.dispose());
  charts = [];
});
</script>

<style lang="scss" scoped>
.db-page { padding: 16px 18px 24px; color: var(--text); }
.db-title { display: flex; justify-content: space-between; align-items: flex-end; gap: 14px; margin-bottom: 12px; flex-wrap: wrap; }
.eyebrow { font-size: 10px; letter-spacing: .2em; color: var(--accent-t, var(--accent)); opacity: .85; }
.db-title h1 { margin: 4px 0; font-size: 22px; }
.db-title p { margin: 0; font-size: 12px; color: var(--mut); }
.head-act { display: flex; align-items: center; gap: 8px; }
.stamp { font-size: 11px; color: var(--faint); margin-right: 4px; }

.db-kpis { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 14px; margin-bottom: 14px; }
.db-kpi { border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel); padding: 14px 18px; border-top: 2px solid var(--c); cursor: pointer; transition: transform .16s, box-shadow .16s; }
.db-kpi:hover { transform: translateY(2px); box-shadow: inset 0 2px 10px rgba(0, 0, 0, .1); }
.db-kpi .lbl { font-size: 12.5px; color: var(--mut); }
.db-kpi .val { font-size: 28px; font-weight: 800; color: var(--text); margin-top: 4px; font-variant-numeric: tabular-nums; }
.db-kpi .val small { font-size: 12px; font-weight: 400; color: var(--faint); margin-left: 3px; }
.db-kpi .foot { font-size: 11.5px; color: var(--faint); margin-top: 6px; }

.db-grid { display: grid; grid-template-columns: repeat(12, minmax(0, 1fr)); gap: 14px; }
.db-panel { min-width: 0; border-radius: 12px; border: 1px solid var(--line-soft); background: linear-gradient(170deg, var(--panel2), var(--panel)); padding: 14px 16px; }
.db-head { display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 8px; gap: 8px; flex-wrap: wrap; }
.db-head .t { font-size: 14px; font-weight: 700; color: var(--text); }
.db-head .s { font-size: 11.5px; color: var(--faint); }
.db-chart { width: 100%; }
.type { height: 196px; }
.ph-note { margin-top: 8px; font-size: 10.5px; color: var(--faint); }
.peak-row { display: flex; align-items: center; gap: 8px; margin-top: 10px; flex-wrap: wrap; }
.peak-tag { font-size: 10.5px; color: var(--faint); }
.peak-chip { font-size: 10.5px; color: var(--text); padding: 3px 9px; border-radius: 999px; border: 1px solid var(--line-soft); background: var(--input-bg); }
.p-heat { grid-column: span 7; }
.p-risk { grid-column: span 5; }
.p-type { grid-column: span 5; }
.p-word { grid-column: span 7; }
.wc-box { height: 214px; }

.sev-rows { display: flex; flex-direction: column; gap: 6px; margin-top: 12px; }
.sev-row { display: grid; grid-template-columns: 8px 34px minmax(0, 1fr) 34px; gap: 8px; align-items: center; font-size: 10.5px; color: var(--mut); }
.sev-row i { width: 7px; height: 7px; border-radius: 50%; }
.sev-track { height: 6px; border-radius: 999px; background: var(--input-bg); overflow: hidden; }
.sev-track b { display: block; height: 100%; border-radius: 999px; }
.sev-num { text-align: right; color: var(--text); font-variant-numeric: tabular-nums; }

@media (max-width: 1280px) {
  .db-kpis { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .p-heat, .p-risk, .p-type, .p-word { grid-column: span 6; }
}
@media (max-width: 900px) {
  .p-heat, .p-risk, .p-type, .p-word { grid-column: span 12; }
}
</style>

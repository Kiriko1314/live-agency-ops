<template>
  <div class="va" v-loading="loading">
    <div class="va-head">
      <div>
        <div class="eyebrow">COMPLIANCE ANALYTICS</div>
        <h1>违规与整改分析</h1>
        <p>违规从哪来、谁在反复命中、整改卡在哪一步，一张页看清。</p>
      </div>
      <div class="head-act">
        <span class="stamp">数据截至 {{ generatedAt }}</span>
        <button v-if="canCockpit" @click="go('/complianceCenter/cockpit')">合规驾驶舱</button>
        <button v-if="canWorkbench" @click="go('/complianceCenter/workbench')">审查工作台</button>
      </div>
    </div>

    <div class="kpis">
      <div v-for="k in kpiCards" :key="k.label" class="kpi" :style="{ '--c': k.color }" @click="k.onClick && k.onClick()">
        <div class="k-label">{{ k.label }}</div>
        <div class="k-val">{{ k.value }}<small>{{ k.unit }}</small></div>
        <div class="k-foot">{{ k.foot }}</div>
      </div>
    </div>

    <div class="grid">
      <div class="panel p-trend">
        <div class="ph"><span class="t">近 14 天违规潮汐</span><span class="s">主题河流 · 面积=条数</span></div>
        <div ref="trendRef" class="chart trend"></div>
      </div>

      <div class="panel p-sev">
        <div class="ph"><span class="t">严重级 × 规则</span><span class="s">内环严重级 · 外环规则</span></div>
        <div ref="sevRef" class="chart sev"></div>
      </div>

      <div class="panel p-type">
        <div class="ph"><span class="t">违规来源</span><span class="s">玫瑰图 · 面积=命中量</span></div>
        <div ref="typeRef" class="chart type"></div>
      </div>

      <div class="panel p-anchor">
        <div class="ph"><span class="t">主播 × 合规</span><span class="s">气泡=场次 · 点看主播</span></div>
        <div ref="anchorRef" class="chart anchor"></div>
      </div>

      <div class="panel p-gauge">
        <div class="ph"><span class="t">整改 SLA</span><span class="s">目标 80%</span></div>
        <bullet-chart :value="kpis.rectifyRate || 0" :target="80" label="及时率" color="var(--emerald)" />
        <div class="gauge-foot">
          <span>已完成 <b>{{ kpis.rectifyDone || 0 }}</b></span>
          <span>逾期 <b class="rose">{{ kpis.overdue || 0 }}</b></span>
          <span>待复审 <b class="gold">{{ kpis.recheckPending || 0 }}</b></span>
        </div>
      </div>

      <div class="panel p-rectify">
        <div class="ph">
          <span class="t">整改任务 <i class="cnt">{{ filteredRectifies.length }} / {{ rectifies.length }}</i></span>
          <div class="filters">
            <button v-for="f in rectifyFilters" :key="f" class="fchip" :class="{ on: rectifyFilter === f }" @click="rectifyFilter = f">{{ f }}</button>
          </div>
        </div>
        <el-table :data="filteredRectifies" size="small" class="va-table" max-height="320" @row-click="goRectify">
          <el-table-column prop="snippet" label="违规片段" min-width="200" show-overflow-tooltip />
          <el-table-column label="严重级" width="80">
            <template #default="{ row }"><i class="sev-tag" :data-s="row.severity">{{ row.severity || '-' }}</i></template>
          </el-table-column>
          <el-table-column prop="ownerName" label="责任人" width="100" />
          <el-table-column label="状态" width="88">
            <template #default="{ row }"><i class="st-tag" :data-s="row.status">{{ row.status }}</i></template>
          </el-table-column>
          <el-table-column label="截止" width="106">
            <template #default="{ row }">{{ row.due }}</template>
          </el-table-column>
          <el-table-column label="逾期" width="80">
            <template #default="{ row }">
              <b v-if="row.overdueDays > 0 && !['已完成', '已销项'].includes(row.status)" class="rose">+{{ row.overdueDays }} 天</b>
              <span v-else class="faint">—</span>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="panel p-vio">
        <div class="ph">
          <span class="t">违规明细 <i class="cnt">{{ filteredViolations.length }} / {{ violations.length }}</i></span>
          <div class="filters">
            <button v-for="f in severityFilters" :key="f" class="fchip" :class="{ on: severityFilter === f }" @click="severityFilter = f">{{ f }}</button>
          </div>
        </div>
        <el-table :data="filteredViolations" size="small" class="va-table" max-height="380" @row-click="goViolation">
          <el-table-column prop="snippet" label="片段" min-width="220" show-overflow-tooltip />
          <el-table-column prop="type" label="来源" width="100" />
          <el-table-column label="严重级" width="80">
            <template #default="{ row }"><i class="sev-tag" :data-s="row.severity">{{ row.severity || '-' }}</i></template>
          </el-table-column>
          <el-table-column prop="anchorName" label="主播" width="100" />
          <el-table-column prop="ruleName" label="命中规则" width="130" show-overflow-tooltip />
          <el-table-column prop="created" label="时间" width="110" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import * as echarts from 'echarts';
import request from '@/utils/request';
import BulletChart from '@/views/business/components/viz/BulletChart.vue';
import { themeRiverOption, roseOption, quadrantOption } from '@/views/business/components/viz/chartKit';
import { compliancePath, safePush, canOpen } from '@/utils/navigation';

const router = useRouter();
const canCockpit = computed(() => canOpen(router, '/complianceCenter/cockpit'));
const canWorkbench = computed(() => canOpen(router, '/complianceCenter/workbench'));
const loading = ref(false);
const data = ref<any>({});
const generatedAt = ref(new Date().toTimeString().slice(0, 5));
const severityFilter = ref('全部');
const rectifyFilter = ref('全部');
const kpis = computed(() => data.value.kpis || {});
const rectifies = computed<any[]>(() => data.value.rectifies || []);
const violations = computed<any[]>(() => data.value.violations || []);

const trendRef = ref<HTMLElement>();
const sevRef = ref<HTMLElement>();
const typeRef = ref<HTMLElement>();
const anchorRef = ref<HTMLElement>();
let charts: echarts.ECharts[] = [];

const severityFilters = ['全部', '高', '中', '低'];
const rectifyFilters = ['全部', '整改中', '待复审', '已逾期', '已完成'];

const kpiCards = computed(() => [
  { label: '累计违规', value: kpis.value.total ?? 0, unit: '项', foot: `近 14 天新增 ${trendSum.value}`, color: 'var(--rose)', onClick: () => (severityFilter.value = '全部') },
  { label: '高风险', value: kpis.value.high ?? 0, unit: '项', foot: `占比 ${kpis.value.highRate || 0}%`, color: 'var(--gold)', onClick: () => (severityFilter.value = '高') },
  { label: '整改及时率', value: kpis.value.rectifyRate ?? 0, unit: '%', foot: `已完成 ${kpis.value.rectifyDone || 0} / ${kpis.value.rectifyTotal || 0}`, color: 'var(--emerald)', onClick: scrollToRectify },
  { label: '逾期整改', value: kpis.value.overdue ?? 0, unit: '项', foot: '需当天处理', color: 'var(--rose)', onClick: () => { rectifyFilter.value = '已逾期'; scrollToRectify(); } },
  { label: '待复审', value: kpis.value.recheckPending ?? 0, unit: '项', foot: '整改完成待复核', color: 'var(--accent-t)', onClick: () => { rectifyFilter.value = '待复审'; scrollToRectify(); } }
]);
const trendSum = computed(() => (data.value.trend || []).reduce((s: number, x: any) => s + Number(x.a || 0), 0));

function scrollToRectify() {
  nextTick(() => document.querySelector('.p-rectify')?.scrollIntoView({ behavior: 'smooth', block: 'center' }));
}

const filteredRectifies = computed(() => {
  return rectifies.value.filter((r) => {
    if (rectifyFilter.value === '全部') return true;
    if (rectifyFilter.value === '已逾期') return Number(r.overdueDays || 0) > 0 && !['已完成', '已销项'].includes(r.status);
    if (rectifyFilter.value === '已完成') return ['已完成', '已销项'].includes(r.status);
    return r.status === rectifyFilter.value;
  });
});
const filteredViolations = computed(() =>
  violations.value.filter((v) => severityFilter.value === '全部' || v.severity === severityFilter.value));

function go(path: string) {
  if (!path) return;
  safePush(router, compliancePath(router, path));
}
function goRectify() { go('/complianceCenter/rectify'); }
function goViolation() { go('/complianceCenter/violation'); }

const cssVar = (n: string, fb: string) => getComputedStyle(document.documentElement).getPropertyValue(n).trim() || fb;

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/stats/violationAnalysis', method: 'get' });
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
  const c = {
    accent: cssVar('--ops-accent', '#22d3ee'),
    accentT: cssVar('--ops-accent-t', '#67e8f9'),
    gold: cssVar('--ops-gold', '#f5b942'),
    rose: cssVar('--ops-rose', '#fb7185'),
    emerald: cssVar('--ops-emerald', '#34d399'),
    purple: '#a78bfa',
    blue: '#60a5fa'
  };
  const text = cssVar('--mut', '#94a3b8');

  // 趋势：主题河流（违规新增 / 整改完成）
  if (trendRef.value) {
    const ch = echarts.init(trendRef.value);
    charts.push(ch);
    const t = data.value.trend || [];
    ch.setOption({
      ...themeRiverOption(
        t.map((x: any) => x.date),
        [
          { name: '违规新增', values: t.map((x: any) => x.a), color: c.rose },
          { name: '整改完成', values: t.map((x: any) => x.b), color: c.emerald }
        ],
        false
      )
    });
  }

  // 严重级 × 规则：旭日图
  if (sevRef.value) {
    const ch = echarts.init(sevRef.value);
    charts.push(ch);
    const sevColors: Record<string, string> = { 高: c.rose, 严重: c.rose, 中: c.gold, 低: c.emerald };
    const sev = data.value.bySeverity || [];
    const rules = data.value.topRules || [];
    const root = sev.map((s: any) => {
      const children = rules
        .filter((r: any) => r.severity === s.name)
        .map((r: any) => ({ name: r.name, value: Number(r.cnt || 0), itemStyle: { color: (sevColors[s.name] || c.accent) + 'cc' } }));
      return children.length
        ? { name: s.name, itemStyle: { color: sevColors[s.name] || c.accent }, children }
        : { name: s.name, value: Number(s.cnt || 0), itemStyle: { color: sevColors[s.name] || c.accent } };
    });
    ch.setOption({
      tooltip: { backgroundColor: 'rgba(10,16,32,.94)', borderColor: 'rgba(255,255,255,.14)', textStyle: { color: '#e6edf7' } },
      series: [{
        type: 'sunburst',
        radius: ['16%', '86%'],
        center: ['50%', '50%'],
        data: root,
        sort: (a: any, b: any) => Number(b.getValue()) - Number(a.getValue()),
        label: { color: '#fff', fontSize: 9.5, rotate: 'radial', minAngle: 6 },
        itemStyle: { borderColor: 'rgba(10,16,32,.85)', borderWidth: 1.5 },
        emphasis: { focus: 'ancestor' },
        levels: [{}, { r0: '16%', r: '46%', label: { fontSize: 10 } }, { r0: '48%', r: '86%', label: { fontSize: 9 } }]
      }]
    });
    ch.on('click', (p: any) => {
      if (['高', '中', '低'].includes(p.name)) severityFilter.value = p.name;
    });
  }

  // 来源：南丁格尔玫瑰
  if (typeRef.value) {
    const ch = echarts.init(typeRef.value);
    charts.push(ch);
    const rows = (data.value.byType || []).map((x: any) => ({ name: x.name, value: Number(x.cnt || 0) }));
    ch.setOption(roseOption(rows, false));
  }

  // 主播 × 合规：四象限散点
  if (anchorRef.value) {
    const ch = echarts.init(anchorRef.value);
    charts.push(ch);
    const rows = (data.value.topAnchors || []).map((a: any) => ({
      name: a.name,
      x: Number(a.cnt || 0),
      y: Number(a.riskScore || 0),
      size: Number(a.sessions || 0)
    }));
    ch.setOption(quadrantOption(rows, { xName: '违规数', yName: '合规分', dark: false }));
    ch.on('click', () => go('/talent/anchors'));
  }
}

const onResize = () => charts.forEach((c) => c.resize());
onMounted(() => {
  load();
  window.addEventListener('resize', onResize);
});
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize);
  charts.forEach((c) => c.dispose());
  charts = [];
});
</script>

<style scoped>
.va {
  --accent: var(--ops-accent, #22d3ee);
  --accent-t: var(--ops-accent-t, #67e8f9);
  --gold: var(--ops-gold, #f5b942);
  --rose: var(--ops-rose, #fb7185);
  --emerald: var(--ops-emerald, #34d399);
  min-height: calc(100vh - 84px);
  padding: 18px 20px 26px;
  background:
    radial-gradient(900px 420px at 8% -8%, color-mix(in srgb, var(--rose) 12%, transparent), transparent 62%),
    radial-gradient(760px 360px at 94% 0%, color-mix(in srgb, var(--accent) 16%, transparent), transparent 60%),
    linear-gradient(165deg, var(--ops-bg, #0b1020), var(--ops-bg2, #131a2e));
  color: var(--text);
}
.va-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; margin-bottom: 14px; flex-wrap: wrap; }
.eyebrow { font-size: 10px; letter-spacing: .2em; color: var(--accent-t); opacity: .85; }
.va-head h1 { margin: 4px 0; font-size: 24px; }
.va-head p { margin: 0; font-size: 12.5px; color: var(--mut); }
.head-act { display: flex; align-items: center; gap: 8px; }
.stamp { font-size: 10.5px; color: var(--mut); margin-right: 4px; }
.head-act button { border: 1px solid color-mix(in srgb, var(--accent) 40%, transparent); background: color-mix(in srgb, var(--accent) 14%, transparent); color: var(--accent-t); padding: 7px 13px; border-radius: 8px; font-size: 12px; cursor: pointer; }

.kpis { display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: 10px; margin-bottom: 12px; }
.kpi { min-width: 0; padding: 12px 15px; border-radius: 13px; background: var(--panel); border: 1px solid var(--line-soft); border-left: 3px solid var(--c); cursor: pointer; transition: transform .16s, background .16s; }
.kpi:hover { transform: translateY(2px); background: var(--chip-bg); }
.k-label { font-size: 12px; color: var(--mut); }
.k-val { margin-top: 4px; font-size: 24px; font-weight: 800; color: var(--c); font-variant-numeric: tabular-nums; }
.k-val small { font-size: 11px; font-weight: 400; color: var(--mut); margin-left: 3px; }
.k-foot { margin-top: 2px; font-size: 10.5px; color: var(--mut); }

.grid { display: grid; grid-template-columns: repeat(12, minmax(0, 1fr)); gap: 12px; }
.panel { min-width: 0; border-radius: 15px; padding: 13px 15px; background: var(--panel); border: 1px solid var(--line-soft); }
.ph { display: flex; justify-content: space-between; align-items: baseline; gap: 8px; margin-bottom: 6px; flex-wrap: wrap; }
.ph .t { font-size: 14px; font-weight: 600; }
.ph .s { font-size: 10.5px; color: var(--mut); }
.cnt { font-style: normal; font-size: 10.5px; font-weight: 400; color: var(--mut); margin-left: 4px; }
.chart { width: 100%; }
.trend { height: 230px; }
.sev { height: 250px; }
.type { height: 200px; }
.anchor { height: 230px; }
.p-trend { grid-column: span 7; }
.p-sev { grid-column: span 5; }
.p-type { grid-column: span 4; }
.p-anchor { grid-column: span 4; }
.p-gauge { grid-column: span 4; }
.p-rectify, .p-vio { grid-column: span 12; }

.gauge-foot { display: flex; justify-content: space-around; font-size: 11px; color: var(--mut); padding-bottom: 4px; }
.gauge-foot b { font-size: 13px; color: var(--text); }
.gauge-foot .rose { color: var(--rose); }
.gauge-foot .gold { color: var(--gold); }

.filters { display: flex; gap: 6px; flex-wrap: wrap; }
.fchip { padding: 3px 10px; border-radius: 999px; border: 1px solid var(--line-soft); background: var(--panel); color: var(--mut); font-size: 11px; cursor: pointer; }
.fchip.on { border-color: color-mix(in srgb, var(--accent) 55%, transparent); background: color-mix(in srgb, var(--accent) 16%, transparent); color: var(--text); }

.va-table { width: 100%; background: transparent; }
.va-table :deep(.el-table__header th) { background: var(--panel); color: var(--mut); font-weight: 500; border-bottom-color: var(--line-soft); }
.va-table :deep(.el-table__row) { background: transparent; color: var(--sub); cursor: pointer; }
.va-table :deep(.el-table__row:hover > td) { background: rgba(34,211,238,.07) !important; }
.va-table :deep(td) { border-bottom-color: var(--line-soft); }
.va-table :deep(.el-table__inner-wrapper::before) { display: none; }
.va-table :deep(.el-table__body-wrapper) { background: transparent; }
.va-table :deep(.el-scrollbar__view) { background: transparent; }
.sev-tag { font-style: normal; font-size: 10px; padding: 1px 7px; border-radius: 999px; background: rgba(148,163,184,.16); color: var(--mut); }
.sev-tag[data-s='高'] { background: rgba(251,113,133,.18); color: var(--rose); }
.sev-tag[data-s='中'] { background: rgba(245,185,66,.16); color: var(--gold); }
.sev-tag[data-s='低'] { background: rgba(52,211,153,.16); color: var(--emerald); }
.st-tag { font-style: normal; font-size: 10px; padding: 1px 7px; border-radius: 999px; background: rgba(148,163,184,.15); color: var(--mut); }
.st-tag[data-s='整改中'] { background: rgba(245,185,66,.16); color: var(--gold); }
.st-tag[data-s='待复审'] { background: rgba(34,211,238,.14); color: var(--accent-t); }
.st-tag[data-s='已完成'], .st-tag[data-s='已销项'] { background: rgba(52,211,153,.16); color: var(--emerald); }
.rose { color: var(--rose); }
.gold { color: var(--gold); }
.faint { color: var(--mut); }

@media (max-width: 1280px) {
  .kpis { grid-template-columns: repeat(3, minmax(0, 1fr)); }
  .p-trend, .p-sev, .p-type, .p-anchor, .p-gauge { grid-column: span 6; }
}
@media (max-width: 900px) {
  .kpis { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .p-trend, .p-sev, .p-type, .p-anchor, .p-gauge { grid-column: span 12; }
}
</style>
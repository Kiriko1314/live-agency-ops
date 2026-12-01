<template>
  <div class="cc" v-loading="loading">
    <div class="cc-head">
      <div>
        <div class="eyebrow">COMPLIANCE COCKPIT</div>
        <h1>合规驾驶舱</h1>
        <p>从素材送审到整改闭环，任务流向、卡点与风险一眼看清。</p>
      </div>
      <div class="stamp">数据截至 {{ generatedAt }}</div>
    </div>

    <div class="kpis">
      <div v-for="k in kpiCards" :key="k.label" class="kpi" :style="{ '--c': k.color }" @click="openKpi(k)">
        <div class="k-label">{{ k.label }}</div>
        <div class="k-val">{{ k.value }}<small>{{ k.unit }}</small></div>
        <div class="k-foot">{{ k.foot }}</div>
      </div>
    </div>

    <div class="grid">
      <div class="panel p-engine">
        <div class="ph"><span class="t">审查引擎 · 五路算法</span><span class="s">累计命中 / 高风险定级 · 点算法段看留痕</span></div>
        <algo-pipeline :trace="trace" mode="compact" dark @select="go('/complianceCenter/dashboard')" />
      </div>

      <div class="panel p-flow">
        <div class="ph"><span class="t">合规任务流</span><span class="s">点节点看明细 · 边宽 = 任务量</span></div>
        <div ref="flowRef" class="chart flow"></div>
        <div class="legend">
          <span><i class="st-wait"></i>待处理</span><span><i class="st-warn"></i>临期/整改</span>
          <span><i class="st-bad"></i>违规/逾期</span><span><i class="st-ok"></i>已闭环</span>
        </div>
      </div>

      <div class="panel p-heat">
        <div class="ph"><span class="t">主播 × 命中来源</span><span class="s">颜色越深命中越多</span></div>
        <div ref="heatRef" class="chart heat"></div>
      </div>

      <div class="panel p-trend">
        <div class="ph"><span class="t">近 14 日违规密度</span><span class="s">整改完成 {{ kpis.rectifyDone || 0 }} 项</span></div>
        <heat-strip :days="trendDays" dark :height="132" />
        <div class="heat-note">颜色越深当天新增违规越多 · 悬停看日期与条数</div>
      </div>

      <div class="panel p-rules">
        <div class="ph"><span class="t">规则命中 TOP</span><span class="s">按命中次数</span></div>
        <div ref="ruleRef" class="chart rules"></div>
      </div>

      <div class="panel p-donut">
        <div class="ph"><span class="t">整改闭环</span><span class="s">一格 = 1%</span></div>
        <waffle-chart :value="kpis.rectifyRate || 0" label="闭环率" color="var(--emerald)" />
      </div>

      <div class="panel p-todos">
        <div class="ph"><span class="t">今天要处理</span><span class="s">点一项去对应页面</span></div>
        <div class="todos">
          <div v-for="t in todoItems" :key="t.label" class="todo" :class="t.level" @click="go(t.path)">
            <span class="t-name">{{ t.label }}</span>
            <b class="t-num">{{ t.value }}</b>
            <span class="t-go">去处理 →</span>
          </div>
        </div>
      </div>
    </div>

    <el-drawer v-model="detail.visible" :with-header="false" :close-on-click-modal="true" size="390px" class="cc-drawer" append-to-body>
      <div class="dw">
        <div class="dw-kind">{{ detail.kind }}</div>
        <h3>{{ detail.title }}</h3>
        <p class="dw-sub">{{ detail.sub }}</p>
        <div class="dw-rows">
          <div v-for="row in detail.rows" :key="row.k" class="dw-row"><span>{{ row.k }}</span><b>{{ row.v }}</b></div>
        </div>
        <div class="dw-actions">
          <button v-for="a in detail.actions" :key="a.path + a.label" @click="go(a.path)">{{ a.label }} →</button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import * as echarts from 'echarts';
import request from '@/utils/request';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import AlgoPipeline from '@/views/business/components/viz/AlgoPipeline.vue';
import WaffleChart from '@/views/business/components/viz/WaffleChart.vue';
import HeatStrip from '@/views/business/components/viz/HeatStrip.vue';
import { polarBarOption } from '@/views/business/components/viz/chartKit';
import { compliancePath, safePush, availableActions } from '@/utils/navigation';

const router = useRouter();
const loading = ref(false);
const data = ref<any>({});
const generatedAt = ref(new Date().toTimeString().slice(0, 5));
const kpis = computed(() => data.value.kpis || {});
const detail = reactive({ visible: false, kind: '', title: '', sub: '', rows: [] as { k: string; v: string }[], actions: [] as { label: string; path: string }[] });
useOverlayDismiss(detail);

const flowRef = ref<HTMLElement>();
const heatRef = ref<HTMLElement>();
const ruleRef = ref<HTMLElement>();
let charts: echarts.ECharts[] = [];
const trace = ref<{ name: string; count: number }[] | null>(null);
const trendDays = computed(() => (data.value.trend || []).map((r: any) => ({ date: r.date, value: r.violations })));

const kpiCards = computed(() => [
  { label: '平均合规分', value: kpis.value.avgScore ?? '-', unit: '分', foot: '签约主播均值', color: 'var(--accent)' },
  { label: '累计违规项', value: kpis.value.violationTotal || 0, unit: '项', foot: `待复核 ${kpis.value.pendingTasks || 0} 项`, color: 'var(--rose)' },
  { label: '整改闭环率', value: kpis.value.rectifyRate || 0, unit: '%', foot: `${kpis.value.rectifyDone || 0} / ${kpis.value.rectifyTotal || 0} 项`, color: 'var(--emerald)' },
  { label: '逾期整改', value: kpis.value.overdue || 0, unit: '项', foot: '需当天处理', color: 'var(--gold)' }
]);

const todoItems = computed(() => {
  const t = data.value.todos || {};
  return [
    { label: '待复核任务', value: t['待复核'] || 0, path: '/complianceCenter/workbench', level: 'warn' },
    { label: '整改待复审', value: t['待复审'] || 0, path: '/complianceCenter/rectify', level: 'warn' },
    { label: '证照临期', value: t['证照临期'] || 0, path: '/talent/anchors', level: 'bad' },
    { label: '合同临期', value: t['合同临期'] || 0, path: '/talent/anchors', level: 'warn' },
    { label: '规则待发布', value: t['规则待发布'] || 0, path: '/complianceCenter/rule', level: 'wait' }
  ];
});

const cssVar = (n: string, fb: string) => {
  const v = getComputedStyle(document.documentElement).getPropertyValue(n).trim();
  return v || fb;
};

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/cockpit/compliance', method: 'get' });
    data.value = res.data || {};
    try {
      const tr: any = await request({ url: '/business/stats/engineTrace', method: 'get' });
      trace.value = tr.data || [];
    } catch {
      trace.value = [];
    }
    generatedAt.value = new Date().toTimeString().slice(0, 5);
    await nextTick();
    renderAll();
  } finally {
    loading.value = false;
  }
}

function statusColor(s: string, c: any) {
  if (s === 'ok') return c.emerald;
  if (s === 'bad') return c.rose;
  if (s === 'warn') return c.gold;
  return c.accentT;
}

function renderAll() {
  charts.forEach((c) => c.dispose());
  charts = [];
  const c = {
    accent: cssVar('--ops-accent', cssVar('--accent', '#22d3ee')),
    accentT: cssVar('--ops-accent-t', cssVar('--accent-t', '#67e8f9')),
    gold: cssVar('--ops-gold', '#f5b942'),
    rose: cssVar('--ops-rose', '#fb7185'),
    emerald: cssVar('--ops-emerald', '#34d399')
  };
  const text = cssVar('--mut', '#94a3b8');
  const line = cssVar('--line-soft', 'rgba(148,163,184,.25)');

  // 任务流
  if (flowRef.value) {
    const ch = echarts.init(flowRef.value); charts.push(ch);
    const nodes = data.value.flow?.nodes || [];
    const links = data.value.flow?.links || [];
    ch.setOption({
      animationDuration: 700,
      tooltip: { backgroundColor: 'rgba(10,16,32,.94)', borderColor: 'rgba(255,255,255,.14)', textStyle: { color: '#e6edf7' } },
      series: [{
        type: 'graph',
        layout: 'none',
        roam: false,
        edgeSymbol: ['none', 'arrow'],
        edgeSymbolSize: 7,
        data: nodes.map((n: any, i: number) => ({
          name: n.name,
          x: 70 + i * 168,
          y: 140,
          value: n.value,
          status: n.status,
          path: n.path,
          symbolSize: 42 + Math.min(46, Math.sqrt(Number(n.value || 0)) * 5),
          itemStyle: { color: statusColor(n.status, c), shadowBlur: 16, shadowColor: statusColor(n.status, c) + '66' },
          label: { show: true, color: '#fff', fontSize: 11, lineHeight: 15, formatter: `{b}\n${n.value}` }
        })),
        links: links.map((l: any) => ({
          source: l.source,
          target: l.target,
          lineStyle: { width: Math.min(9, 2 + Math.log(Number(l.value || 1) + 1)), color: 'rgba(255,255,255,.32)', curveness: 0.08 }
        })),
        emphasis: { focus: 'adjacency', lineStyle: { color: c.accent } }
      }]
    });
    ch.on('click', (p: any) => {
      if (p.dataType !== 'node') return;
      const n = p.data;
      openDetail('任务流节点', n.name, '节点数量为该环节当前在办或累计任务量。', [
        { k: '数量', v: String(n.value) }, { k: '状态', v: n.status === 'bad' ? '风险' : n.status === 'warn' ? '需关注' : n.status === 'ok' ? '正常' : '待处理' }
      ], n.path ? [{ label: '去处理', path: n.path }] : []);
    });
  }

  // 热力
  if (heatRef.value) {
    const ch = echarts.init(heatRef.value); charts.push(ch);
    const rows = data.value.heat || [];
    const anchors = [...new Set(rows.map((r: any) => r.anchorName))];
    const types = [...new Set(rows.map((r: any) => r.type))];
    const max = Math.max(1, ...rows.map((r: any) => Number(r.cnt || 0)));
    ch.setOption({
      grid: { left: 74, right: 18, top: 24, bottom: 42 },
      tooltip: { backgroundColor: 'rgba(10,16,32,.94)', borderColor: 'rgba(255,255,255,.14)', textStyle: { color: '#e6edf7' }, formatter: (p: any) => `${anchors[p.value[1]]} · ${types[p.value[0]]}<br/>命中 <b>${p.value[2]}</b> 次` },
      xAxis: { type: 'category', data: types, ...axis(text, line), splitArea: { show: false } },
      yAxis: { type: 'category', data: anchors, ...axis(text, line) },
      visualMap: { min: 0, max, show: false, inRange: { color: ['rgba(52,211,153,.12)', 'rgba(245,185,66,.55)', 'rgba(251,113,133,.9)'] } },
      series: [{
        type: 'heatmap',
        data: rows.map((r: any) => [types.indexOf(r.type), anchors.indexOf(r.anchorName), Number(r.cnt || 0)]),
        label: { show: true, color: '#fff', fontSize: 10 },
        itemStyle: { borderColor: 'rgba(10,16,32,.8)', borderWidth: 2, borderRadius: 4 },
        emphasis: { itemStyle: { shadowBlur: 10, shadowColor: c.rose } }
      }]
    });
  }

  // 规则 TOP（极坐标放射条）
  if (ruleRef.value) {
    const ch = echarts.init(ruleRef.value); charts.push(ch);
    const rows = (data.value.topRules || []).slice(0, 8).map((r: any) => ({ name: r.name, value: Number(r.cnt || 0) }));
    ch.setOption(polarBarOption(rows, false));
    ch.on('click', (p: any) => {
      const r = rows[p.dataIndex];
      if (!r) return;
      openDetail('规则命中', r.name, '该规则在历史审查中的命中次数。', [
        { k: '命中次数', v: String(r.cnt) }, { k: '严重级', v: r.severity || '-' }
      ], [{ label: '去规则库', path: '/complianceCenter/rule' }]);
    });
  }
}

function axis(text: string, line: string) {
  return { axisLine: { lineStyle: { color: line } }, axisTick: { show: false }, axisLabel: { color: text, fontSize: 10.5 }, splitLine: { lineStyle: { color: line } } };
}

function openKpi(k: any) {
  const tips: Record<string, string> = {
    平均合规分: '签约主播合规画像总分的平均值，低于 60 需要重点辅导。',
    累计违规项: '所有审查任务命中的违规项总数，按词去重。',
    整改闭环率: '已完成 / 已销项的整改任务占全部整改任务的比例。',
    逾期整改: '已过截止日期但仍未完成或销项的整改任务。'
  };
  openDetail('合规指标', k.label, tips[k.label] || '', [{ k: '当前值', v: `${k.value}${k.unit}` }], [{ label: '去审查工作台', path: '/complianceCenter/workbench' }]);
}

function openDetail(kind: string, title: string, sub: string, rows: { k: string; v: string }[], actions: { label: string; path: string }[]) {
  Object.assign(detail, { visible: true, kind, title, sub, rows, actions: availableActions(router, actions) });
}
function go(path: string) {
  detail.visible = false;
  if (path) safePush(router, compliancePath(router, path));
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
.cc {
  --accent: var(--ops-accent, #22d3ee);
  --accent-t: var(--ops-accent-t, #67e8f9);
  --gold: var(--ops-gold, #f5b942);
  --rose: var(--ops-rose, #fb7185);
  --emerald: var(--ops-emerald, #34d399);
  min-height: calc(100vh - 84px);
  padding: 18px 20px 26px;
  background:
    radial-gradient(900px 420px at 10% -8%, color-mix(in srgb, var(--rose) 14%, transparent), transparent 62%),
    radial-gradient(760px 360px at 94% 0%, color-mix(in srgb, var(--accent) 18%, transparent), transparent 60%),
    linear-gradient(165deg, var(--ops-bg, #0b1020), var(--ops-bg2, #131a2e));
  color: var(--text);
}
.cc-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; margin-bottom: 14px; }
.eyebrow { font-size: 10px; letter-spacing: .2em; color: var(--accent-t); opacity: .85; }
.cc-head h1 { margin: 4px 0; font-size: 26px; }
.cc-head p { margin: 0; font-size: 12.5px; color: var(--mut); }
.stamp { font-size: 11px; color: var(--mut); }

.kpis { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 12px; }
.kpi { min-width: 0; padding: 13px 15px; border-radius: 14px; background: var(--panel); border: 1px solid var(--line-soft); cursor: pointer; transition: transform .18s, background .18s, box-shadow .18s; }
.kpi:hover { transform: translateY(2px); background: var(--chip-bg); box-shadow: var(--app-shadow-sm); }
.k-label { font-size: 12px; color: var(--mut); }
.k-val { margin-top: 6px; font-size: 26px; font-weight: 700; color: var(--c); }
.k-val small { font-size: 11px; color: var(--mut); margin-left: 3px; }
.k-foot { margin-top: 3px; font-size: 11px; color: var(--mut); }

.grid { display: grid; grid-template-columns: repeat(12, minmax(0, 1fr)); gap: 12px; margin-top: 12px; }
.panel { min-width: 0; border-radius: 15px; padding: 13px 15px 11px; background: var(--panel); border: 1px solid var(--line-soft); transition: transform .18s, box-shadow .18s; }
.panel:hover { transform: translateY(2px); box-shadow: var(--app-shadow-sm); }
.ph { display: flex; justify-content: space-between; align-items: baseline; gap: 8px; margin-bottom: 6px; }
.ph .t { font-size: 14px; font-weight: 600; }
.ph .s { font-size: 10.5px; color: var(--mut); }
.chart { width: 100%; }
.flow { height: 320px; }
.heat { height: 320px; }
.rules { height: 200px; }
.p-engine { grid-column: span 12; }
.p-flow { grid-column: span 8; }
.p-heat { grid-column: span 4; }
.p-trend { grid-column: span 5; }
.p-rules { grid-column: span 4; }
.p-donut { grid-column: span 3; }
.p-todos { grid-column: span 12; }
.heat-note { font-size: 10px; color: var(--mut); padding: 4px 2px 0; }
.p-donut :deep(.wf) { height: 150px; }
.legend { display: flex; gap: 14px; font-size: 10.5px; color: var(--mut); padding-left: 4px; }
.legend i { display: inline-block; width: 7px; height: 7px; border-radius: 2px; margin-right: 5px; }
.st-wait { background: var(--accent-t); }
.st-warn { background: var(--gold); }
.st-bad { background: var(--rose); }
.st-ok { background: var(--emerald); }

.todos { display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: 10px; }
.todo { padding: 11px 13px; border-radius: 11px; background: var(--panel); border: 1px solid var(--line-soft); border-left: 3px solid var(--accent-t); cursor: pointer; transition: transform .16s, background .16s; }
.todo:hover { transform: translateY(2px); background: var(--chip-bg); }
.todo.warn { border-left-color: var(--gold); }
.todo.bad { border-left-color: var(--rose); }
.todo.wait { border-left-color: var(--accent-t); }
.t-name { font-size: 12px; color: var(--mut); }
.t-num { display: block; font-size: 24px; margin: 2px 0; }
.todo.warn .t-num { color: var(--gold); }
.todo.bad .t-num { color: var(--rose); }
.todo.wait .t-num { color: var(--accent-t); }
.t-go { font-size: 10.5px; color: var(--mut); }

@media (max-width: 1280px) {
  .kpis { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .p-engine, .p-flow, .p-heat, .p-trend, .p-rules, .p-donut { grid-column: span 12; }
  .todos { grid-template-columns: repeat(3, minmax(0, 1fr)); }
}
</style>

<style>
.cc-drawer { background: var(--panel) !important; z-index: 2001 !important; }
.cc-drawer .el-drawer__body { padding: 0; background: var(--panel2); }
.cc-drawer .dw { padding: 26px 24px; color: var(--text); }
.cc-drawer .dw-kind { font-size: 10px; letter-spacing: .18em; color: var(--ops-accent-t, #67e8f9); }
.cc-drawer .dw h3 { margin: 8px 0 6px; font-size: 21px; }
.cc-drawer .dw-sub { margin: 0 0 18px; font-size: 12.5px; line-height: 1.7; color: var(--mut); }
.cc-drawer .dw-rows { border-top: 1px solid var(--line-soft); }
.cc-drawer .dw-row { display: flex; justify-content: space-between; gap: 14px; padding: 10px 0; border-bottom: 1px dashed var(--line); font-size: 13px; }
.cc-drawer .dw-row span { color: var(--mut); flex: 0 0 64px; }
.cc-drawer .dw-row b { text-align: right; }
.cc-drawer .dw-actions { display: flex; gap: 10px; margin-top: 20px; flex-wrap: wrap; }
.cc-drawer .dw-actions button { border: 1px solid color-mix(in srgb, var(--ops-accent) 40%, transparent); background: color-mix(in srgb, var(--ops-accent) 14%, transparent); color: var(--ops-accent-t, #67e8f9); padding: 8px 14px; border-radius: 9px; font-size: 12.5px; cursor: pointer; }
</style>

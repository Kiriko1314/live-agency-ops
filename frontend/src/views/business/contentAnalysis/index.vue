<template>
  <div class="ca" v-loading="loading">
    <div class="ca-head">
      <div>
        <div class="eyebrow">CONTENT PIPELINE</div>
        <h1>内容生产分析</h1>
        <p>素材从入库到归档的全链路：哪一步积压、谁在拖、驳回落点在哪里。</p>
      </div>
      <div class="head-act">
        <span class="stamp">数据截至 {{ generatedAt }}</span>
        <el-button v-if="canMaterials" size="small" @click="go('/liveOps/materials')">内容素材</el-button>
        <el-button v-if="canWorkbench" size="small" type="primary" @click="go('/complianceCenter/workbench')">审查工作台</el-button>
      </div>
    </div>

    <div class="kpis">
      <div v-for="k in kpiCards" :key="k.label" class="kpi" :class="{ on: filterStatus === k.status }" :style="{ '--c': k.color }" @click="pickStatus(k.status)">
        <div class="k-label">{{ k.label }}</div>
        <div class="k-val">{{ k.value }}<small>{{ k.unit }}</small></div>
        <div class="k-foot">{{ k.foot }}</div>
      </div>
    </div>

    <div class="grid">
      <div class="panel p-pipe">
        <div class="ph"><span class="t">生产链路</span><span class="s">条宽 = 素材量 · 点阶段看清单</span></div>
        <div class="pipe">
          <div v-for="s in stages" :key="s.name" class="pipe-row" @click="pickStatus(s.status)">
            <span class="p-name">{{ s.name }}</span>
            <div class="p-track"><i :style="{ width: s.pct + '%', background: s.color }"></i></div>
            <b class="p-num">{{ s.value }}</b>
            <span class="p-rate">{{ s.rate }}</span>
          </div>
        </div>
        <div class="pipe-note">驳回率 {{ kpis.rejectRate || 0 }}% · 待处理平均停留 {{ kpis.avgPendingDays || 0 }} 天</div>
      </div>

      <div class="panel p-donut">
        <div class="ph"><span class="t">状态构成</span><span class="s">宽度=素材量 · 点块筛清单</span></div>
        <mosaic-chart :rows="statusMosaic" :height="150" @select="(r) => pickStatus(r.name)" />
      </div>

      <div class="panel p-trend">
        <div class="ph"><span class="t">近 14 天生产潮汐</span><span class="s">主题河流 · 面积=条数</span></div>
        <div ref="trendRef" class="chart trend"></div>
      </div>

      <div class="panel p-type">
        <div class="ph"><span class="t">类型分布</span><span class="s">棒棒糖 · 点行筛清单</span></div>
        <lollipop-chart :rows="typeRows" @select="pickType" />
      </div>

      <div class="panel p-owner">
        <div class="ph"><span class="t">积压主播 TOP</span><span class="s">极坐标 · 点环点筛主播</span></div>
        <div ref="ownerRef" class="chart owner"></div>
      </div>

      <div class="panel p-age">
        <div class="ph"><span class="t">待处理时长</span><span class="s">未归档素材停留天数</span></div>
        <div ref="ageRef" class="chart age"></div>
      </div>

      <div class="panel p-table">
        <div class="ph">
          <span class="t">待处理素材 <i class="cnt">{{ filteredRows.length }} / {{ rows.length }}</i></span>
          <div class="filters">
            <button v-for="f in statusFilters" :key="f" class="fchip" :class="{ on: filterStatus === f }" @click="pickStatus(f)">{{ f }}</button>
            <el-input v-model="keyword" size="small" placeholder="搜素材/主播/内容" clearable style="width: 180px" />
            <el-select v-model="filterOwner" size="small" placeholder="主播" clearable style="width: 110px">
              <el-option v-for="o in owners" :key="o" :label="o" :value="o" />
            </el-select>
          </div>
        </div>
        <el-table :data="filteredRows" size="small" class="ca-table" max-height="420" @row-click="openRow">
          <el-table-column label="素材" min-width="250">
            <template #default="{ row }">
              <span class="m-type">{{ row.type }} #{{ row.materialId }}</span>
              <span class="m-snippet">{{ row.snippet }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="ownerName" label="主播" width="110" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }"><i class="s-tag" :data-s="row.status">{{ row.status }}</i></template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建" width="100" />
          <el-table-column label="停留" width="80">
            <template #default="{ row }">
              <b :class="{ hot: row.ageDays >= 3 && row.status !== '已归档' }">{{ row.status === '已归档' ? '—' : row.ageDays + ' 天' }}</b>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="86">
            <template #default="{ row }">
              <span class="row-go" @click.stop="go('/liveOps/materials')">去处理 →</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import * as echarts from 'echarts';
import request from '@/utils/request';
import MosaicChart from '@/views/business/components/viz/MosaicChart.vue';
import LollipopChart from '@/views/business/components/viz/LollipopChart.vue';
import { themeRiverOption, polarBarOption } from '@/views/business/components/viz/chartKit';
import { compliancePath, materialBoardPath, safePush, canOpen } from '@/utils/navigation';

const route = useRoute();
const router = useRouter();
const canWorkbench = computed(() => canOpen(router, '/complianceCenter/workbench'));
const canMaterials = computed(() => !!materialBoardPath(router));
const loading = ref(false);
const data = ref<any>({});
const generatedAt = ref(new Date().toTimeString().slice(0, 5));
const filterStatus = ref('全部');
const filterOwner = ref('');
const keyword = ref('');
const kpis = computed(() => data.value.kpis || {});
const rows = computed<any[]>(() => data.value.rows || []);
const topOwners = computed<any[]>(() => data.value.topOwners || []);

const trendRef = ref<HTMLElement>();
const ageRef = ref<HTMLElement>();
const ownerRef = ref<HTMLElement>();
let charts: echarts.ECharts[] = [];

const statusFilters = ['全部', '未提交', '审查中', '待复核', '已驳回', '已归档'];
const owners = computed(() => [...new Set(rows.value.map((r) => r.ownerName))]);
const statusMosaic = computed(() => (data.value.statusDist || []).map((s: any) => ({ name: s.name, value: Number(s.value || 0) })));
const typeRows = computed(() => (data.value.typeDist || []).map((t: any) => ({ name: t.name, value: Number(t.value || 0) })).sort((a: any, b: any) => b.value - a.value));

const kpiCards = computed(() => [
  { label: '素材总量', value: kpis.value.total ?? 0, unit: '条', foot: `已归档 ${kpis.value.archived ?? 0} 条`, status: '全部', color: 'var(--accent)' },
  { label: '待提交', value: kpis.value.unsubmitted ?? 0, unit: '条', foot: '自检后送审', status: '未提交', color: 'var(--gold, #e7b93c)' },
  { label: '审查中', value: kpis.value.reviewing ?? 0, unit: '条', foot: '算法审查队列', status: '审查中', color: 'var(--blue, #3b82f6)' },
  { label: '待复核', value: kpis.value.pendingRecheck ?? 0, unit: '条', foot: '需人工复核', status: '待复核', color: 'var(--rose, #fb7185)' },
  { label: '驳回率', value: kpis.value.rejectRate ?? 0, unit: '%', foot: `驳回 ${kpis.value.rejected ?? 0} 条`, status: '已驳回', color: 'var(--orange, #f97316)' }
]);

const stages = computed(() => {
  const k = kpis.value;
  const total = Math.max(1, Number(k.total || 0));
  const list = [
    { name: '素材入库', value: Number(k.total || 0), status: '全部', color: 'var(--accent)', rate: '100%' },
    { name: '已送审', value: Number(k.total || 0) - Number(k.unsubmitted || 0), status: '审查中', color: 'var(--blue, #3b82f6)', rate: '' },
    { name: '审查中', value: Number(k.reviewing || 0), status: '审查中', color: 'var(--gold, #e7b93c)', rate: '' },
    { name: '待复核', value: Number(k.pendingRecheck || 0), status: '待复核', color: 'var(--rose, #fb7185)', rate: '' },
    { name: '已归档', value: Number(k.archived || 0), status: '已归档', color: 'var(--emerald, #34d399)', rate: '' }
  ];
  return list.map((s) => ({ ...s, pct: Math.round((s.value * 100) / total), rate: s.name === '素材入库' ? '100%' : Math.round((s.value * 100) / total) + '%' }));
});

const aging = computed(() => {
  const buckets = [0, 0, 0, 0];
  rows.value.forEach((r) => {
    if (r.status === '已归档') return;
    const d = Number(r.ageDays || 0);
    if (d <= 1) buckets[0]++;
    else if (d <= 3) buckets[1]++;
    else if (d <= 7) buckets[2]++;
    else buckets[3]++;
  });
  return ['0-1 天', '2-3 天', '4-7 天', '7 天以上'].map((name, i) => ({ name, value: buckets[i] }));
});

const filteredRows = computed(() => {
  const kw = keyword.value.trim();
  return rows.value
    .filter((r) => (filterStatus.value === '全部' || r.status === filterStatus.value))
    .filter((r) => (!filterOwner.value || r.ownerName === filterOwner.value))
    .filter((r) => !kw || `${r.type}${r.ownerName}${r.snippet}${r.materialId}`.includes(kw))
    .sort((a, b) => (b.ageDays || 0) - (a.ageDays || 0));
});

function pickType(r: any) {
  keyword.value = r.name;
}
function pickStatus(s: string) {
  filterStatus.value = filterStatus.value === s ? '全部' : s;
}
function ownerPct(o: any) {
  const max = Math.max(1, ...topOwners.value.map((x) => Number(x.pending || 0)));
  return Math.max(6, Math.round((Number(o.pending || 0) * 100) / max));
}
function go(path: string) {
  if (!path) return;
  const target = path === '/liveOps/materials' ? materialBoardPath(router) : compliancePath(router, path);
  safePush(router, target);
}
function openRow(row: any) {
  go('/liveOps/materials');
}

const cssVar = (n: string, fb: string) => getComputedStyle(document.documentElement).getPropertyValue(n).trim() || fb;

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/stats/contentAnalysis', method: 'get' });
    data.value = res.data || {};
    const q = String(route.query.status || '');
    if (q && statusFilters.includes(q)) filterStatus.value = q;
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
  const accent = cssVar('--accent', '#22d3ee');
  const accentT = cssVar('--accent-t', '#67e8f9');
  const gold = cssVar('--gold', '#e7b93c');
  const rose = cssVar('--rose', '#fb7185');
  const emerald = cssVar('--emerald', '#34d399');
  const blue = cssVar('--blue', '#3b82f6');
  const purple = '#a78bfa';
  const text = cssVar('--mut', '#94a3b8');
  const line = 'rgba(148,163,184,.16)';
  const axis = { axisLine: { lineStyle: { color: line } }, axisTick: { show: false }, axisLabel: { color: text, fontSize: 10.5 }, splitLine: { lineStyle: { color: line } } };

  // 趋势：主题河流
  if (trendRef.value) {
    const ch = echarts.init(trendRef.value);
    charts.push(ch);
    const t = data.value.trend || [];
    ch.setOption(themeRiverOption(
      t.map((x: any) => x.date),
      [
        { name: '入库', values: t.map((x: any) => x.a), color: accent },
        { name: '送审', values: t.map((x: any) => x.b), color: gold },
        { name: '驳回', values: t.map((x: any) => x.c), color: rose }
      ]
    ));
  }

  // 积压主播：极坐标放射条
  if (ownerRef.value) {
    const ch = echarts.init(ownerRef.value);
    charts.push(ch);
    const rows = (data.value.topOwners || []).map((o: any) => ({ name: o.name, value: Number(o.pending || 0) }));
    ch.setOption(polarBarOption(rows));
    ch.on('click', (p: any) => {
      if (p.name) filterOwner.value = p.name;
    });
  }

  // 待处理时长
  if (ageRef.value) {
    const ch = echarts.init(ageRef.value);
    charts.push(ch);
    const ag = aging.value;
    ch.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(15,23,42,.94)', borderColor: 'rgba(148,163,184,.3)', textStyle: { color: '#e2e8f0' } },
      grid: { left: 34, right: 12, top: 14, bottom: 24 },
      xAxis: { type: 'category', data: ag.map((x) => x.name), ...axis, splitLine: { show: false } },
      yAxis: { type: 'value', ...axis, name: '条', nameTextStyle: { color: text, fontSize: 10 } },
      series: [{
        type: 'bar', barWidth: 22,
        itemStyle: {
          borderRadius: [4, 4, 0, 0],
          color: (p: any) => [emerald, accent, gold, rose][p.dataIndex]
        },
        label: { show: true, position: 'top', color: text, fontSize: 10.5 },
        data: ag.map((x) => x.value)
      }]
    });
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
.ca { padding: 16px 18px 24px; color: var(--text); }
.ca-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 14px; margin-bottom: 12px; flex-wrap: wrap; }
.eyebrow { font-size: 10px; letter-spacing: .2em; color: var(--accent-t, var(--accent)); opacity: .85; }
.ca-head h1 { margin: 4px 0; font-size: 22px; }
.ca-head p { margin: 0; font-size: 12px; color: var(--mut); }
.head-act { display: flex; align-items: center; gap: 8px; }
.stamp { font-size: 11px; color: var(--faint); margin-right: 4px; }

.kpis { display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: 10px; margin-bottom: 12px; }
.kpi { min-width: 0; padding: 12px 15px; border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel); border-left: 3px solid var(--c); cursor: pointer; transition: transform .16s, box-shadow .16s; }
.kpi:hover { transform: translateY(2px); box-shadow: inset 0 2px 10px rgba(0, 0, 0, .1); }
.kpi.on { border-color: var(--accent); background: color-mix(in srgb, var(--accent) 8%, var(--panel)); }
.k-label { font-size: 12px; color: var(--mut); }
.k-val { margin-top: 4px; font-size: 24px; font-weight: 800; color: var(--c); font-variant-numeric: tabular-nums; }
.k-val small { font-size: 11px; font-weight: 400; color: var(--faint); margin-left: 3px; }
.k-foot { margin-top: 2px; font-size: 11px; color: var(--faint); }

.grid { display: grid; grid-template-columns: repeat(12, minmax(0, 1fr)); gap: 12px; }
.panel { min-width: 0; border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel); padding: 13px 15px; }
.ph { display: flex; justify-content: space-between; align-items: baseline; gap: 8px; margin-bottom: 8px; }
.ph .t { font-size: 14px; font-weight: 700; }
.ph .s { font-size: 10.5px; color: var(--faint); }
.cnt { font-style: normal; font-size: 11px; font-weight: 400; color: var(--faint); margin-left: 4px; }
.chart { width: 100%; }
.trend { height: 220px; }
.age { height: 190px; }
.owner { height: 200px; }
.p-owner :deep(.wf) { height: 100%; }
.p-pipe { grid-column: span 5; }
.p-donut { grid-column: span 3; }
.p-trend { grid-column: span 4; }
.p-type { grid-column: span 4; }
.p-owner { grid-column: span 4; }
.p-age { grid-column: span 4; }
.p-table { grid-column: span 12; }

.pipe { display: flex; flex-direction: column; gap: 9px; padding: 4px 0 2px; }
.pipe-row { display: grid; grid-template-columns: 74px minmax(0, 1fr) 40px 40px; gap: 8px; align-items: center; cursor: pointer; }
.pipe-row:hover .p-name { color: var(--accent-t, var(--accent)); }
.p-name { font-size: 12px; color: var(--sub); }
.p-track { height: 9px; border-radius: 999px; background: var(--input-bg); overflow: hidden; }
.p-track i { display: block; height: 100%; border-radius: 999px; opacity: .85; }
.p-num { font-size: 13px; text-align: right; font-variant-numeric: tabular-nums; }
.p-rate { font-size: 10.5px; color: var(--faint); text-align: right; }
.pipe-note { margin-top: 6px; font-size: 10.5px; color: var(--faint); }

.own { display: grid; grid-template-columns: 18px 62px minmax(0, 1fr) 30px 44px; gap: 7px; align-items: center; cursor: pointer; }
.own:hover .o-name { color: var(--accent-t, var(--accent)); }
.o-rank { font-size: 11px; color: var(--faint); }
.o-name { font-size: 12px; color: var(--sub); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.o-track { height: 7px; border-radius: 999px; background: var(--input-bg); overflow: hidden; }
.o-track i { display: block; height: 100%; border-radius: 999px; background: linear-gradient(90deg, color-mix(in srgb, var(--accent) 50%, transparent), var(--accent)); }
.o-num { font-size: 12px; text-align: right; }
.o-days { font-size: 10px; color: var(--faint); text-align: right; }
.empty-inline { padding: 18px 0; text-align: center; color: var(--faint); font-size: 12px; }

.filters { display: flex; gap: 6px; align-items: center; flex-wrap: wrap; }
.fchip { padding: 4px 11px; border-radius: 999px; border: 1px solid var(--line); background: var(--input-bg); color: var(--sub); font-size: 11.5px; cursor: pointer; }
.fchip.on { border-color: var(--accent); color: var(--accent-t, var(--accent)); background: color-mix(in srgb, var(--accent) 10%, transparent); font-weight: 600; }
.ca-table { width: 100%; }
.m-type { font-size: 11px; color: var(--faint); margin-right: 6px; }
.m-snippet { font-size: 12.5px; color: var(--text); }
.s-tag { font-style: normal; font-size: 10.5px; padding: 2px 8px; border-radius: 999px; background: rgba(148, 163, 184, .15); color: var(--sub); }
.s-tag[data-s='未提交'] { background: rgba(231, 185, 60, .16); color: #b45309; }
.s-tag[data-s='审查中'] { background: rgba(34, 211, 238, .14); color: var(--accent-t, var(--accent)); }
.s-tag[data-s='待复核'] { background: rgba(251, 113, 133, .16); color: #e11d48; }
.s-tag[data-s='已驳回'] { background: rgba(249, 115, 22, .16); color: #c2410c; }
.s-tag[data-s='已归档'] { background: rgba(52, 211, 153, .16); color: #059669; }
.hot { color: #e11d48; }
.row-go { font-size: 11px; color: var(--accent-t, var(--accent)); cursor: pointer; }

@media (max-width: 1280px) {
  .kpis { grid-template-columns: repeat(3, minmax(0, 1fr)); }
  .p-pipe, .p-donut, .p-trend, .p-type, .p-owner, .p-age { grid-column: span 6; }
}
@media (max-width: 900px) {
  .kpis { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .p-pipe, .p-donut, .p-trend, .p-type, .p-owner, .p-age { grid-column: span 12; }
}
</style>
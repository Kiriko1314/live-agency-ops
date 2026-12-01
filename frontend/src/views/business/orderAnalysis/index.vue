<template>
  <div class="oa" v-loading="loading">
    <div class="oa-head">
      <div>
        <div class="eyebrow">ORDER ANALYTICS</div>
        <h1>商单经营分析</h1>
        <p>商单从评审到完播的节奏、客户与品类的贡献结构，以及预检与档期的卡点。</p>
      </div>
      <div class="head-act">
        <span class="stamp">数据截至 {{ generatedAt }}</span>
        <el-button size="small" @click="go('/operationManage/order')">商单看板</el-button>
        <el-button size="small" type="primary" @click="go('/liveOps/schedule')">直播排期</el-button>
      </div>
    </div>

    <div class="kpis">
      <div v-for="k in kpiCards" :key="k.label" class="kpi" :class="{ on: k.active() }" :style="{ '--c': k.color }" @click="k.onClick()">
        <div class="k-label">{{ k.label }}</div>
        <div class="k-val">{{ k.value }}<small>{{ k.unit }}</small></div>
        <div class="k-foot">{{ k.foot }}</div>
      </div>
    </div>

    <div class="grid">
      <div class="panel p-stages">
        <div class="ph"><span class="t">商单状态阶段</span><span class="s">条宽 = 单量 · 点阶段筛明细</span></div>
        <div class="stages">
          <div v-for="s in stages" :key="s.name" class="stage" @click="pickStatus(s.name)">
            <span class="s-name">{{ s.name }}</span>
            <div class="s-track"><i :class="stageCls(s.name)" :style="{ width: s.pct + '%' }"></i></div>
            <b class="s-num">{{ s.count }}</b>
            <span class="s-amt">{{ money(s.amount) }}</span>
          </div>
        </div>
        <div class="stage-note">合同额 {{ money(kpis.amount) }} · 毛利 {{ money(kpis.gross) }}（{{ kpis.marginRate || 0 }}%）</div>
      </div>

      <div class="panel p-amount">
        <div class="ph"><span class="t">合同额马赛克</span><span class="s">每格 = 合同额 1% · 点色块筛状态</span></div>
        <div class="money-grid">
          <i v-for="(c, i) in moneyCells" :key="i" :style="{ background: c.color }" :title="`${c.name} · 合同额第 ${i + 1}%`" @click="pickStatus(c.name)"></i>
        </div>
        <div class="money-legend">
          <span v-for="s in amountLegend" :key="s.name"><i :style="{ background: s.color }"></i>{{ s.name }}<b>{{ money(s.amount) }}</b><em>{{ s.pct }}%</em></span>
        </div>
      </div>

      <div class="panel p-client">
        <div class="ph"><span class="t">客户贡献体量</span><span class="s">面积=合同额 · 色=毛利率 · 点块看客户</span></div>
        <div ref="clientRef" class="chart client"></div>
      </div>

      <div class="panel p-cat">
        <div class="ph"><span class="t">品类金额玫瑰</span><span class="s">单位：万元 · 点扇区筛品类</span></div>
        <div ref="catRef" class="chart cat"></div>
      </div>

      <div class="panel p-fail">
        <div class="ph"><span class="t">预检不合格</span><span class="s">禁止进入排期</span></div>
        <div class="fails">
          <div v-for="f in precheckFails" :key="f.id" class="fail" @click="go('/operationManage/order')">
            <div class="f-top"><span class="f-no">{{ f.orderNo }}</span><i class="f-amt">{{ money(f.amount) }}</i></div>
            <div class="f-goods">{{ f.clientName }} · {{ f.goods }}</div>
            <span class="f-go">去处理 →</span>
          </div>
          <div v-if="!precheckFails.length" class="empty-inline">暂无预检不合格商单</div>
        </div>
      </div>

      <div class="panel p-week">
        <div class="ph"><span class="t">本周档期</span><span class="s">含冲突标记</span></div>
        <div class="weeks">
          <div v-for="s in schedules" :key="s.id" class="week-row" :class="{ cf: Number(s.conflictFlag) === 1 }" @click="go('/liveOps/schedule')">
            <span class="w-date">{{ (s.slotDate || '').slice(5) }}</span>
            <span class="w-time">{{ s.slotTime }}-{{ s.slotEnd }}</span>
            <span class="w-anchor">{{ s.anchorName }}</span>
            <span class="w-studio">{{ s.studioName }}</span>
            <i v-if="Number(s.conflictFlag) === 1" class="w-cf">冲突</i>
          </div>
          <div v-if="!schedules.length" class="empty-inline">未来一周暂无排期</div>
        </div>
      </div>

      <div class="panel p-list">
        <div class="ph">
          <span class="t">商单明细 <i class="cnt">{{ filteredRows.length }} / {{ rows.length }}</i></span>
          <div class="filters">
            <span v-if="filterCategory" class="af">{{ filterCategory }}<i @click="filterCategory = ''">×</i></span>
            <button v-for="f in statusChips" :key="f" class="fchip" :class="{ on: statusFilter === f && !filterClient }" @click="pickStatus(f)">{{ f }}</button>
            <el-select v-model="filterClient" size="small" placeholder="客户" clearable style="width: 130px">
              <el-option v-for="c in clients" :key="c" :label="c" :value="c" />
            </el-select>
            <el-input v-model="keyword" size="small" placeholder="搜商单/客户/主播" clearable style="width: 170px" />
          </div>
        </div>
        <el-table :data="filteredRows" size="small" class="oa-table" max-height="440" @row-click="openOrder">
          <el-table-column prop="orderNo" label="商单" width="120" />
          <el-table-column prop="clientName" label="客户" min-width="110" show-overflow-tooltip />
          <el-table-column prop="category" label="品类" width="100" />
          <el-table-column label="金额" width="90">
            <template #default="{ row }">{{ money(row.amount) }}</template>
          </el-table-column>
          <el-table-column label="毛利" width="90">
            <template #default="{ row }"><b :class="{ rose: Number(row.gross) < 0 }">{{ money(row.gross) }}</b></template>
          </el-table-column>
          <el-table-column prop="anchorName" label="主播" width="100" />
          <el-table-column prop="expectStart" label="期望档期" width="100" />
          <el-table-column label="状态" width="96">
            <template #default="{ row }"><i class="s-tag" :data-s="row.status">{{ row.status }}</i></template>
          </el-table-column>
          <el-table-column label="操作" width="86">
            <template #default="{ row }"><span class="row-go" @click.stop="go('/operationManage/order')">查看 →</span></template>
          </el-table-column>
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
import { treemapOption, roseOption } from '@/views/business/components/viz/chartKit';
import { safePush } from '@/utils/navigation';

const router = useRouter();
const loading = ref(false);
const data = ref<any>({});
const generatedAt = ref(new Date().toTimeString().slice(0, 5));
const statusFilter = ref('全部');
const filterClient = ref('');
const filterCategory = ref('');
const keyword = ref('');
const kpis = computed(() => data.value.kpis || {});
const stages = computed<any[]>(() => data.value.stages || []);
const byClient = computed<any[]>(() => data.value.byClient || []);
const byCategory = computed<any[]>(() => data.value.byCategory || []);
const precheckFails = computed<any[]>(() => data.value.precheckFails || []);
const schedules = computed<any[]>(() => data.value.schedules || []);
const rows = computed<any[]>(() => data.value.rows || []);
const clients = computed(() => [...new Set(rows.value.map((r) => r.clientName))]);
const clientRef = ref<HTMLElement>();
const catRef = ref<HTMLElement>();
let charts: echarts.ECharts[] = [];

const money = (v: any) => {
  const n = Number(v || 0);
  return n >= 10000 ? (n / 10000).toFixed(1) + '万' : n.toLocaleString();
};
const margin = (c: any) => (Number(c.amount) > 0 ? Math.round((Number(c.gross) * 1000) / Number(c.amount)) / 10 : 0);
const statusChips = ['全部', '待评审', '预检中', '预检通过', '预检不通过', '已排期', '已完播', '已驳回'];
const STATUS_COLORS: Record<string, string> = {
  待评审: 'var(--gold, #e7b93c)', 预检中: 'var(--accent)', 预检通过: 'var(--blue, #3b82f6)',
  已排期: 'var(--purple, #a78bfa)', 已完播: 'var(--emerald, #34d399)', 已驳回: 'var(--rose, #fb7185)'
};
const statusColor = (n: string) => STATUS_COLORS[n] || 'var(--accent)';

/** 100 格 = 合同额 100%，按状态着色 */
const moneyCells = computed(() => {
  const list = stages.value.filter((x) => Number(x.amount) > 0);
  if (!list.length) return [];
  const total = list.reduce((a, x) => a + Number(x.amount), 0) || 1;
  const shares = list.map((x) => ({ name: x.name, share: (Number(x.amount) * 100) / total }));
  const counts = shares.map((r) => Math.floor(r.share));
  let used = counts.reduce((a, b) => a + b, 0);
  const order = shares.map((r, i) => ({ i, rem: r.share - Math.floor(r.share) })).sort((a, b) => b.rem - a.rem);
  for (let k = 0; used < 100; k++) { counts[order[k % order.length].i]++; used++; }
  const cells: { name: string; color: string }[] = [];
  shares.forEach((r, i) => {
    for (let j = 0; j < counts[i]; j++) cells.push({ name: r.name, color: statusColor(r.name) });
  });
  return cells;
});
const amountLegend = computed(() =>
  stages.value
    .filter((x) => Number(x.amount) > 0)
    .map((x) => ({ name: x.name, amount: x.amount, pct: Math.round((Number(x.amount) * 100) / Math.max(1, Number(kpis.value.amount || 0))), color: statusColor(x.name) }))
);
const clientTreemap = computed(() =>
  byClient.value.slice(0, 12).map((c) => ({ name: c.name, value: Number(c.amount), extra: margin(c) }))
);
const catRose = computed(() =>
  byCategory.value.slice().sort((a, b) => Number(b.amount) - Number(a.amount)).map((c) => ({ name: c.name, value: Math.max(1, Math.round(Number(c.amount) / 10000)) }))
);

const kpiCards = computed(() => [
  { label: '商单总量', value: kpis.value.total ?? 0, unit: '单', foot: `本月目标 210 万`, color: 'var(--accent)', active: () => statusFilter.value === '全部' && !filterClient.value, onClick: () => resetFilters() },
  { label: '合同额', value: money(kpis.value.amount), unit: '', foot: `毛利 ${money(kpis.value.gross)}`, color: 'var(--blue, #3b82f6)', active: () => false, onClick: () => scrollTo('.p-client') },
  { label: '毛利率', value: kpis.value.marginRate ?? 0, unit: '%', foot: '毛利 / 合同额', color: 'var(--emerald, #34d399)', active: () => false, onClick: () => scrollTo('.p-cat') },
  { label: '预检通过率', value: kpis.value.precheckPassRate ?? 0, unit: '%', foot: `不合格 ${precheckFails.value.length} 单`, color: 'var(--gold, #e7b93c)', active: () => false, onClick: () => { statusFilter.value = '预检不通过'; filterClient.value = ''; filterCategory.value = ''; } },
  { label: '本周档期', value: kpis.value.weekSchedule ?? 0, unit: '场', foot: `冲突 ${kpis.value.conflicts ?? 0} 处`, color: 'var(--rose, #fb7185)', active: () => false, onClick: () => scrollTo('.p-week') }
]);

const filteredRows = computed(() => {
  const kw = keyword.value.trim();
  return rows.value
    .filter((r) => statusFilter.value === '全部' || r.status === statusFilter.value)
    .filter((r) => !filterClient.value || r.clientName === filterClient.value)
    .filter((r) => !filterCategory.value || r.category === filterCategory.value)
    .filter((r) => !kw || `${r.orderNo}${r.clientName}${r.anchorName}${r.category}`.includes(kw));
});

function resetFilters() {
  statusFilter.value = '全部';
  filterClient.value = '';
  filterCategory.value = '';
  keyword.value = '';
}
function pickStatus(s: string) {
  statusFilter.value = statusFilter.value === s ? '全部' : s;
  filterClient.value = '';
  filterCategory.value = '';
}
function pickCategory(name: string) {
  filterCategory.value = filterCategory.value === name ? '' : name;
}
function stageCls(name: string) {
  const map: Record<string, string> = { 待评审: 's-wait', 预检中: 's-run', 预检通过: 's-ok', 已排期: 's-plan', 已完播: 's-done', 已驳回: 's-bad' };
  return map[name] || '';
}
function scrollTo(sel: string) {
  nextTick(() => document.querySelector(sel)?.scrollIntoView({ behavior: 'smooth', block: 'center' }));
}
function openOrder() {
  go('/operationManage/order');
}
function go(path: string) {
  if (!path) return;
  safePush(router, path);
}

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/stats/orderAnalysis', method: 'get' });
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
  if (clientRef.value) {
    const ch = echarts.init(clientRef.value);
    charts.push(ch);
    ch.setOption(treemapOption(clientTreemap.value, false, { extraLabel: '毛利率 %', colorMode: 'margin' }));
    ch.on('click', (p: any) => {
      if (p?.name && p.name !== 'root') {
        filterClient.value = filterClient.value === p.name ? '' : p.name;
        filterCategory.value = '';
      }
    });
  }
  if (catRef.value) {
    const ch = echarts.init(catRef.value);
    charts.push(ch);
    ch.setOption(roseOption(catRose.value, false, { legend: false }));
    ch.on('click', (p: any) => {
      if (p?.name) pickCategory(p.name);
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
.oa { padding: 16px 18px 24px; color: var(--text); }
.oa-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 14px; margin-bottom: 12px; flex-wrap: wrap; }
.eyebrow { font-size: 10px; letter-spacing: .2em; color: var(--accent-t, var(--accent)); opacity: .85; }
.oa-head h1 { margin: 4px 0; font-size: 22px; }
.oa-head p { margin: 0; font-size: 12px; color: var(--mut); }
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
.ph { display: flex; justify-content: space-between; align-items: baseline; gap: 8px; margin-bottom: 8px; flex-wrap: wrap; }
.ph .t { font-size: 14px; font-weight: 700; }
.ph .s { font-size: 10.5px; color: var(--faint); }
.cnt { font-style: normal; font-size: 11px; font-weight: 400; color: var(--faint); margin-left: 4px; }
.chart { width: 100%; }
.client { height: 218px; }
.cat { height: 218px; }
.p-stages { grid-column: span 5; }
.p-amount { grid-column: span 7; }
.p-client { grid-column: span 7; }
.p-cat { grid-column: span 5; }
.p-fail { grid-column: span 5; }
.p-week { grid-column: span 7; }
.p-list { grid-column: span 12; }

.money-grid { display: grid; grid-template-columns: repeat(20, minmax(0, 1fr)); gap: 3px; max-width: 640px; }
.money-grid i { aspect-ratio: 1; border-radius: 2px; cursor: pointer; opacity: .88; transition: transform .12s, opacity .12s; }
.money-grid i:hover { transform: scale(1.25); opacity: 1; }
.money-legend { display: flex; flex-wrap: wrap; gap: 5px 12px; margin-top: 10px; font-size: 10.5px; color: var(--mut); }
.money-legend i { display: inline-block; width: 8px; height: 8px; border-radius: 2px; margin-right: 4px; }
.money-legend b { color: var(--text); margin-left: 4px; font-variant-numeric: tabular-nums; }
.money-legend em { font-style: normal; color: var(--faint); margin-left: 3px; }

.stages { display: flex; flex-direction: column; gap: 9px; padding: 2px 0; }
.stage { display: grid; grid-template-columns: 64px minmax(0, 1fr) 32px 64px; gap: 8px; align-items: center; cursor: pointer; }
.stage:hover .s-name { color: var(--accent-t, var(--accent)); }
.s-name { font-size: 12px; color: var(--sub); }
.s-track { height: 9px; border-radius: 999px; background: var(--input-bg); overflow: hidden; }
.s-track i { display: block; height: 100%; border-radius: 999px; opacity: .85; }
.s-wait { background: #f59e0b; }
.s-run { background: #22d3ee; }
.s-ok { background: #60a5fa; }
.s-plan { background: #a78bfa; }
.s-done { background: #34d399; }
.s-bad { background: #fb7185; }
.s-num { font-size: 13px; text-align: right; }
.s-amt { font-size: 10.5px; color: var(--faint); text-align: right; }
.stage-note { margin-top: 8px; font-size: 10.5px; color: var(--faint); }


.fails { display: flex; flex-direction: column; gap: 7px; max-height: 220px; overflow-y: auto; }
.fail { border-radius: 9px; border: 1px solid rgba(251,113,133,.25); background: rgba(251,113,133,.06); padding: 8px 10px; cursor: pointer; }
.fail:hover { border-color: #fb7185; }
.f-top { display: flex; justify-content: space-between; font-size: 11.5px; }
.f-no { font-weight: 600; }
.f-amt { font-style: normal; color: #e11d48; }
.f-goods { font-size: 10.5px; color: var(--mut); margin: 3px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.f-go { font-size: 10px; color: #e11d48; }
.empty-inline { padding: 18px 0; text-align: center; color: var(--faint); font-size: 12px; }

.weeks { display: flex; flex-direction: column; gap: 6px; max-height: 220px; overflow-y: auto; }
.week-row { display: grid; grid-template-columns: 40px 84px minmax(0, 1fr) 66px auto; gap: 6px; align-items: center; font-size: 11px; color: var(--sub); padding: 6px 8px; border-radius: 8px; background: var(--input-bg); cursor: pointer; }
.week-row:hover { color: var(--text); }
.week-row.cf { border-left: 2px solid #fb7185; }
.w-date { color: var(--faint); }
.w-anchor { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.w-studio { font-size: 10px; color: var(--faint); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.w-cf { font-style: normal; font-size: 9.5px; padding: 1px 6px; border-radius: 999px; background: rgba(251,113,133,.16); color: #e11d48; }

.filters { display: flex; gap: 6px; align-items: center; flex-wrap: wrap; }
.af { display: inline-flex; align-items: center; gap: 4px; padding: 3px 9px; border-radius: 999px; border: 1px dashed var(--accent); color: var(--accent-t, var(--accent)); font-size: 11px; }
.af i { font-style: normal; cursor: pointer; opacity: .75; }
.af i:hover { opacity: 1; }
.fchip { padding: 4px 11px; border-radius: 999px; border: 1px solid var(--line); background: var(--input-bg); color: var(--sub); font-size: 11.5px; cursor: pointer; }
.fchip.on { border-color: var(--accent); color: var(--accent-t, var(--accent)); background: color-mix(in srgb, var(--accent) 10%, transparent); font-weight: 600; }
.oa-table { width: 100%; }
.s-tag { font-style: normal; font-size: 10.5px; padding: 2px 8px; border-radius: 999px; background: rgba(148,163,184,.15); color: var(--sub); }
.s-tag[data-s='待评审'] { background: rgba(231,185,60,.16); color: #b45309; }
.s-tag[data-s='预检中'] { background: rgba(34,211,238,.14); color: var(--accent-t, var(--accent)); }
.s-tag[data-s='预检通过'] { background: rgba(96,165,250,.16); color: #2563eb; }
.s-tag[data-s='已排期'] { background: rgba(167,139,250,.16); color: #7c3aed; }
.s-tag[data-s='已完播'] { background: rgba(52,211,153,.16); color: #059669; }
.s-tag[data-s='预检不通过'], .s-tag[data-s='已驳回'] { background: rgba(251,113,133,.16); color: #e11d48; }
.rose { color: #e11d48; }
.row-go { font-size: 11px; color: var(--accent-t, var(--accent)); cursor: pointer; }

@media (max-width: 1280px) {
  .kpis { grid-template-columns: repeat(3, minmax(0, 1fr)); }
  .p-stages, .p-amount, .p-client, .p-cat, .p-fail, .p-week { grid-column: span 6; }
}
@media (max-width: 900px) {
  .kpis { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .p-stages, .p-amount, .p-client, .p-cat, .p-fail, .p-week { grid-column: span 12; }
}
</style>
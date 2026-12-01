<template>
  <div class="rd" v-loading="loading">
    <div class="rd-head">
      <div>
        <div class="eyebrow">TALENT READINESS</div>
        <h1>主播与履约</h1>
        <p>在约主播的证照与合同到期节奏：90 天内谁要续、哪里已过期、平台和品类各压了多少。</p>
      </div>
      <div class="head-act">
        <span class="stamp">数据截至 {{ generatedAt }}</span>
        <el-button size="small" @click="go('/talent/anchors')">主播中心</el-button>
        <el-button v-if="canSchedule" size="small" type="primary" @click="go('/liveOps/schedule')">直播排期</el-button>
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
      <div class="panel p-timeline">
        <div class="ph"><span class="t">90 天到期时间轴</span><span class="s">圆点=到期日 · 点圆点筛清单</span></div>
        <div class="buckets">
          <button v-for="b in timeline" :key="b.name" class="bchip" :class="{ on: bucketFilter === b.name }" @click="pickBucket(b.name)">
            {{ b.name }} <b>{{ b.count }}</b>
          </button>
          <button class="bchip" :class="{ on: statusFilter === '已过期' }" @click="pickExpired">已过期 <b>{{ kpis.expired || 0 }}</b></button>
        </div>
        <gantt-timeline :items="ganttItems" :min-offset="-15" @select="onGantt" />
        <div class="ph-note">已过期 {{ kpis.expired || 0 }} 项需优先补办 · 60 天内到期会进入预警中心与经理待办</div>
      </div>

      <div class="panel p-health">
        <div class="ph"><span class="t">履约健康度</span><span class="s">证照 + 合同 {{ healthTotal }} 项</span></div>
        <waffle-chart :value="healthPct" label="60 天窗口外占比" />
        <div class="h-rows">
          <div><i class="ok"></i><span>正常</span><b>{{ health.valid || 0 }}</b></div>
          <div><i class="warn"></i><span>60 天内</span><b>{{ health.near || 0 }}</b></div>
          <div><i class="bad"></i><span>已过期</span><b>{{ health.expired || 0 }}</b></div>
        </div>
      </div>

      <div class="panel p-platform">
        <div class="ph"><span class="t">平台承诺天际线</span><span class="s">列宽=在约人数 · 列高=材料齐备率</span></div>
        <mosaic-chart :rows="platRows" :height="140" @select="pickPlatform" />
        <div class="ph-note">点平台筛清单 · 齐备率 = 无 60 天内到期项的在约主播占比</div>
      </div>

      <div class="panel p-cat">
        <div class="ph"><span class="t">品类在约体量</span><span class="s">面积=在约人数 · 色深=临期占比</span></div>
        <div ref="catRef" class="chart cat"></div>
      </div>

      <div class="panel p-list">
        <div class="ph">
          <span class="t">到期清单 <i class="cnt">{{ filteredRows.length }} / {{ rows.length }}</i></span>
          <div class="filters">
            <span v-if="platformFilter" class="af">{{ platformFilter }}<i @click="platformFilter = ''">×</i></span>
            <span v-if="catFilter" class="af">{{ catFilter }}<i @click="catFilter = ''">×</i></span>
            <div class="seg">
              <button v-for="t in ['证照', '合同']" :key="t" class="seg-btn" :class="{ on: tab === t }" @click="tab = t">{{ t }}</button>
            </div>
            <button v-for="f in ['全部', '临期', '已过期']" :key="f" class="fchip" :class="{ on: statusFilter === f }" @click="statusFilter = f">{{ f }}</button>
            <el-input v-model="keyword" size="small" placeholder="搜主播/编号" clearable style="width: 160px" />
          </div>
        </div>
        <el-table :data="filteredRows" size="small" class="rd-table" max-height="420" @row-click="openAnchor">
          <el-table-column prop="anchorName" label="主播" width="110" />
          <el-table-column prop="type" label="类型" width="100" />
          <el-table-column prop="no" label="证照号 / 合同号" min-width="150" show-overflow-tooltip />
          <el-table-column prop="due" label="到期日" width="110" />
          <el-table-column label="剩余" width="90">
            <template #default="{ row }">
              <b :class="{ rose: row.days < 0, gold: row.days >= 0 && row.days <= 60 }">
                {{ row.days < 0 ? '逾期 ' + Math.abs(row.days) + ' 天' : row.days + ' 天' }}
              </b>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="86">
            <template #default="{ row }"><i class="s-tag" :data-s="row.status">{{ row.status }}</i></template>
          </el-table-column>
          <el-table-column label="操作" width="92">
            <template #default="{ row }"><span class="row-go" @click.stop="go('/talent/anchors')">去续办 →</span></template>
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
import GanttTimeline from '@/views/business/components/viz/GanttTimeline.vue';
import WaffleChart from '@/views/business/components/viz/WaffleChart.vue';
import MosaicChart from '@/views/business/components/viz/MosaicChart.vue';
import { treemapOption } from '@/views/business/components/viz/chartKit';
import { safePush, canOpen } from '@/utils/navigation';

const router = useRouter();
const canSchedule = computed(() => canOpen(router, '/liveOps/schedule'));
const loading = ref(false);
const data = ref<any>({});
const generatedAt = ref(new Date().toTimeString().slice(0, 5));
const tab = ref('证照');
const statusFilter = ref('全部');
const keyword = ref('');
const bucketFilter = ref('');
const platformFilter = ref('');
const catFilter = ref('');
const kpis = computed(() => data.value.kpis || {});
const health = computed(() => data.value.health || {});
const rows = computed<any[]>(() => data.value.rows || []);
const timeline = computed<any[]>(() => data.value.timeline || []);
const catRef = ref<HTMLElement>();
let charts: echarts.ECharts[] = [];

const anchorMap = computed(() => {
  const m = new Map<number, any>();
  (data.value.anchors || []).forEach((a: any) => m.set(Number(a.id), a));
  return m;
});

const kpiCards = computed(() => [
  { label: '在约主播', value: kpis.value.signed ?? 0, unit: '名', foot: `履约中合同 ${kpis.value.contractActive ?? 0} 份`, color: 'var(--accent)', active: () => false, onClick: () => { tab.value = '证照'; statusFilter.value = '全部'; bucketFilter.value = ''; } },
  { label: '履约中合同', value: kpis.value.contractActive ?? 0, unit: '份', foot: '生效中的签约合同', color: 'var(--emerald, #34d399)', active: () => tab.value === '合同' && statusFilter.value === '全部', onClick: () => { tab.value = '合同'; statusFilter.value = '全部'; } },
  { label: '证照临期', value: kpis.value.certDue ?? 0, unit: '项', foot: '60 天内到期', color: 'var(--gold, #e7b93c)', active: () => tab.value === '证照' && statusFilter.value === '临期', onClick: () => { tab.value = '证照'; statusFilter.value = '临期'; } },
  { label: '合同临期', value: kpis.value.contractDue ?? 0, unit: '项', foot: '60 天内到期', color: 'var(--orange, #f97316)', active: () => tab.value === '合同' && statusFilter.value === '临期', onClick: () => { tab.value = '合同'; statusFilter.value = '临期'; } },
  { label: '已过期', value: kpis.value.expired ?? 0, unit: '项', foot: '需当天补办', color: 'var(--rose, #fb7185)', active: () => statusFilter.value === '已过期', onClick: () => { statusFilter.value = '已过期'; } }
]);

const healthTotal = computed(() => {
  const h = health.value;
  return Number(h.valid || 0) + Number(h.near || 0) + Number(h.expired || 0);
});
const healthPct = computed(() => (healthTotal.value ? (Number(health.value.valid || 0) * 100) / healthTotal.value : 100));

const ganttItems = computed(() =>
  rows.value
    .filter((r) => Number(r.days) >= -15 && Number(r.days) <= 90)
    .map((r) => ({ name: `${r.anchorName} · ${r.no}`, kind: r.kind, date: String(r.due), offset: Number(r.days), label: r.status }))
);

const platRows = computed(() =>
  (data.value.byPlatform || []).map((p: any) => ({
    name: p.name,
    value: Number(p.signed),
    rate: Math.round(((Number(p.signed) - Number(p.due)) * 100) / Math.max(1, Number(p.signed)))
  }))
);

const catDue = computed(() => {
  const m = new Map<string, Set<number>>();
  rows.value
    .filter((r) => Number(r.days) <= 60)
    .forEach((r) => {
      const a = anchorMap.value.get(Number(r.anchorId));
      if (!a) return;
      const key = String(a.category);
      if (!m.has(key)) m.set(key, new Set());
      m.get(key)!.add(Number(r.anchorId));
    });
  return m;
});
const catTreemap = computed(() =>
  (data.value.byCategory || []).map((c: any) => ({
    name: c.name,
    value: Number(c.signed),
    extra: Math.round(((catDue.value.get(c.name)?.size || 0) * 100) / Math.max(1, Number(c.signed)))
  }))
);

const filteredRows = computed(() => {
  const kw = keyword.value.trim();
  return rows.value
    .filter((r) => r.kind === tab.value)
    .filter((r) => statusFilter.value === '全部' || r.status === statusFilter.value)
    .filter((r) => {
      if (!bucketFilter.value) return true;
      const d = Number(r.days);
      if (bucketFilter.value === '7 天内') return d >= 0 && d <= 7;
      if (bucketFilter.value === '8-30 天') return d >= 8 && d <= 30;
      if (bucketFilter.value === '31-60 天') return d >= 31 && d <= 60;
      if (bucketFilter.value === '61-90 天') return d >= 61 && d <= 90;
      return true;
    })
    .filter((r) => {
      const a = anchorMap.value.get(Number(r.anchorId));
      if (platformFilter.value && a?.platform !== platformFilter.value) return false;
      if (catFilter.value && a?.category !== catFilter.value) return false;
      return true;
    })
    .filter((r) => !kw || `${r.anchorName}${r.no}${r.type}`.includes(kw))
    .sort((a, b) => Number(a.days) - Number(b.days));
});

function bucketOf(days: number) {
  if (days < 0) return '';
  if (days <= 7) return '7 天内';
  if (days <= 30) return '8-30 天';
  if (days <= 60) return '31-60 天';
  if (days <= 90) return '61-90 天';
  return '';
}
function onGantt(it: any) {
  tab.value = it.kind;
  bucketFilter.value = bucketOf(Number(it.offset));
  statusFilter.value = '全部';
  document.querySelector('.p-list')?.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}
function pickBucket(name: string) {
  bucketFilter.value = bucketFilter.value === name ? '' : name;
  statusFilter.value = '全部';
}
function pickExpired() {
  statusFilter.value = statusFilter.value === '已过期' ? '全部' : '已过期';
  bucketFilter.value = '';
}
function pickPlatform(row: any) {
  platformFilter.value = platformFilter.value === row.name ? '' : row.name;
  bucketFilter.value = '';
  statusFilter.value = '全部';
}
function pickCat(name: string) {
  catFilter.value = catFilter.value === name ? '' : name;
  bucketFilter.value = '';
  statusFilter.value = '全部';
}
function openAnchor() {
  go('/talent/anchors');
}
function go(path: string) {
  if (!path) return;
  safePush(router, path);
}

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/stats/anchorReadiness', method: 'get' });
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
  if (catRef.value) {
    const ch = echarts.init(catRef.value);
    charts.push(ch);
    ch.setOption(treemapOption(catTreemap.value, false, { extraLabel: '临期占比 %', colorMode: 'heat' }));
    ch.on('click', (p: any) => {
      if (p?.name && p.name !== 'root') pickCat(p.name);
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
.rd { padding: 16px 18px 24px; color: var(--text); }
.rd-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 14px; margin-bottom: 12px; flex-wrap: wrap; }
.eyebrow { font-size: 10px; letter-spacing: .2em; color: var(--accent-t, var(--accent)); opacity: .85; }
.rd-head h1 { margin: 4px 0; font-size: 22px; }
.rd-head p { margin: 0; font-size: 12px; color: var(--mut); }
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
.cat { height: 192px; }
.p-timeline { grid-column: span 7; }
.p-health { grid-column: span 5; }
.p-platform { grid-column: span 6; }
.p-cat { grid-column: span 6; }
.p-list { grid-column: span 12; }
.ph-note { margin-top: 8px; font-size: 10.5px; color: var(--faint); }

.buckets { display: flex; gap: 6px; flex-wrap: wrap; margin-bottom: 10px; }
.bchip { padding: 4px 11px; border-radius: 999px; border: 1px solid var(--line-soft); background: var(--input-bg); color: var(--sub); font-size: 11px; cursor: pointer; }
.bchip b { margin-left: 3px; color: var(--accent-t, var(--accent)); font-variant-numeric: tabular-nums; }
.bchip.on { border-color: var(--accent); color: var(--accent-t, var(--accent)); background: color-mix(in srgb, var(--accent) 10%, transparent); font-weight: 600; }

.p-health :deep(.wf) { height: 128px; }
.h-rows { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 8px; margin-top: 10px; }
.h-rows > div { display: flex; align-items: center; gap: 5px; font-size: 10.5px; color: var(--mut); padding: 6px 8px; border-radius: 8px; background: var(--input-bg); }
.h-rows b { margin-left: auto; color: var(--text); font-size: 12px; }
.h-rows i { width: 7px; height: 7px; border-radius: 50%; flex: 0 0 auto; }
.h-rows i.ok { background: var(--emerald, #34d399); }
.h-rows i.warn { background: var(--gold, #e7b93c); }
.h-rows i.bad { background: var(--rose, #fb7185); }

.filters { display: flex; gap: 6px; align-items: center; flex-wrap: wrap; }
.af { display: inline-flex; align-items: center; gap: 4px; padding: 3px 9px; border-radius: 999px; border: 1px dashed var(--accent); color: var(--accent-t, var(--accent)); font-size: 11px; }
.af i { font-style: normal; cursor: pointer; opacity: .75; }
.af i:hover { opacity: 1; }
.seg { display: inline-flex; border: 1px solid var(--line); border-radius: 8px; overflow: hidden; }
.seg-btn { border: none; background: var(--input-bg); color: var(--sub); font-size: 11.5px; padding: 4px 12px; cursor: pointer; }
.seg-btn.on { background: color-mix(in srgb, var(--accent) 14%, transparent); color: var(--accent-t, var(--accent)); font-weight: 600; }
.fchip { padding: 4px 11px; border-radius: 999px; border: 1px solid var(--line); background: var(--input-bg); color: var(--sub); font-size: 11.5px; cursor: pointer; }
.fchip.on { border-color: var(--accent); color: var(--accent-t, var(--accent)); background: color-mix(in srgb, var(--accent) 10%, transparent); font-weight: 600; }
.rd-table { width: 100%; }
.s-tag { font-style: normal; font-size: 10.5px; padding: 2px 8px; border-radius: 999px; background: rgba(148,163,184,.15); color: var(--sub); }
.s-tag[data-s='正常'] { background: rgba(52,211,153,.16); color: #059669; }
.s-tag[data-s='临期'] { background: rgba(231,185,60,.16); color: #b45309; }
.s-tag[data-s='已过期'] { background: rgba(251,113,133,.16); color: #e11d48; }
.rose { color: #e11d48; }
.gold { color: #b45309; }
.row-go { font-size: 11px; color: var(--accent-t, var(--accent)); cursor: pointer; }

@media (max-width: 1280px) {
  .kpis { grid-template-columns: repeat(3, minmax(0, 1fr)); }
  .p-timeline, .p-health, .p-platform, .p-cat { grid-column: span 6; }
}
@media (max-width: 900px) {
  .kpis { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .p-timeline, .p-health, .p-platform, .p-cat { grid-column: span 12; }
}
</style>

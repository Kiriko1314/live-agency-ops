<template>
  <div class="ck" v-loading="loading">
    <div class="ck-head">
      <div>
        <div class="eyebrow">OPERATION COCKPIT</div>
        <h1>经营驾驶舱</h1>
        <p>客户 → 商单 → 场次 → 主播 → 结算，一眼看清钱从哪来、堵在哪。</p>
      </div>
      <div class="head-right">
        <span class="stamp">数据截至 {{ generatedAt }}</span>
      </div>
    </div>

    <div class="kpis">
      <div v-for="k in kpiCards" :key="k.label" class="kpi clickable" :style="{ '--c': k.color }" @click="onKpi(k)">
        <div class="k-top">
          <span class="k-label">{{ k.label }}</span>
          <span class="k-dot"></span>
        </div>
        <div class="k-val">{{ k.value }}<small>{{ k.unit }}</small></div>
        <div class="k-foot">{{ k.foot }}</div>
        <div class="k-extra">{{ k.extra }}</div>
      </div>
    </div>

    <div class="grid">
      <div class="panel p-sankey">
        <div class="ph">
          <span class="t">经营链路</span>
          <span class="s">线宽 = 金额 · 点节点可看明细</span>
        </div>
        <div ref="sankeyRef" class="chart chart-sankey"></div>
        <div class="flow-legend">
          <span><i class="c1"></i>客户</span>
          <span><i class="c2"></i>主播</span>
          <span><i class="c3"></i>待排期</span>
          <span><i class="c4"></i>结算</span>
        </div>
      </div>

      <div class="panel p-gauge">
        <div class="ph"><span class="t">本月目标</span><span class="s">GMV</span></div>
        <div ref="gaugeRef" class="chart chart-gauge"></div>
        <div class="gauge-foot">
          <div><b>{{ money(kpis.gmv) }}</b><span>已完成</span></div>
          <div><b>{{ money(kpis.target) }}</b><span>目标</span></div>
        </div>
      </div>

      <div class="panel p-trend">
        <div class="ph">
          <span class="t">近 6 场直播</span>
          <div class="seg mini">
            <button v-for="m in metricDefs" :key="m.k" :class="{ on: metric === m.k }" @click="metric = m.k">{{ m.label }}</button>
          </div>
        </div>
        <div class="chart-hint">上方切换指标 · 点柱子/折线看这一场明细</div>
        <div ref="trendRef" class="chart chart-trend"></div>
      </div>

      <div class="panel p-clients">
        <div class="ph"><span class="t">客户贡献</span><span class="s">TOP 5</span></div>
        <div ref="clientRef" class="chart chart-bar"></div>
      </div>

      <div class="panel p-anchors">
        <div class="ph"><span class="t">主播产能</span><span class="s">TOP 8 · 合同额</span></div>
        <div ref="anchorRef" class="chart chart-bar"></div>
      </div>

      <div class="panel p-cat">
        <div class="ph"><span class="t">品类结构</span><span class="s">按合同额</span></div>
        <div ref="catRef" class="chart chart-donut"></div>
      </div>

      <div class="panel p-prov">
        <div class="ph"><span class="t">客户地域</span><span class="s">合同额</span></div>
        <div ref="provRef" class="chart chart-bar"></div>
      </div>

      <div class="panel p-risk">
        <div class="ph"><span class="t">风险雷达</span><span class="s">需要今天处理</span></div>
        <div class="risk-list">
          <div v-for="r in riskItems" :key="r.key" class="risk" :style="{ '--c': r.color }" @click="openRisk(r)">
            <div class="r-name">{{ r.name }}</div>
            <div class="r-num">{{ r.value }}</div>
            <div class="r-desc">{{ r.desc }}</div>
          </div>
        </div>
      </div>
    </div>

    <el-drawer v-model="detail.visible" :with-header="false" :modal="true" :close-on-click-modal="true" size="390px" class="ck-drawer" append-to-body>
      <div class="dw">
        <div class="dw-kind">{{ detail.kind }}</div>
        <h3>{{ detail.title }}</h3>
        <p class="dw-sub">{{ detail.sub }}</p>
        <div class="dw-rows">
          <div v-for="row in detail.rows" :key="row.k" class="dw-row">
            <span>{{ row.k }}</span><b>{{ row.v }}</b>
          </div>
        </div>
        <div class="dw-actions">
          <button v-for="a in detail.actions" :key="a.path + a.label" @click="go(a.path)">{{ a.label }} →</button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted, onBeforeUnmount, nextTick, watch } from 'vue';
import { useRouter } from 'vue-router';
import * as echarts from 'echarts';
import request from '@/utils/request';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import { hasRoute, safePush, availableActions } from '@/utils/navigation';

const router = useRouter();
const loading = ref(false);
const data = ref<any>({});
const generatedAt = ref('-');
const detail = reactive({
  visible: false,
  kind: '',
  title: '',
  sub: '',
  rows: [] as { k: string; v: string }[],
  actions: [] as { label: string; path: string }[]
});
useOverlayDismiss(detail);
const metric = ref<'gmv' | 'viewers' | 'violations'>('gmv');
const metricDefs = [
  { k: 'gmv', label: '成交额' },
  { k: 'viewers', label: '观看' },
  { k: 'violations', label: '违规' }
] as const;

const sankeyRef = ref<HTMLElement>();
const gaugeRef = ref<HTMLElement>();
const trendRef = ref<HTMLElement>();
const clientRef = ref<HTMLElement>();
const anchorRef = ref<HTMLElement>();
const catRef = ref<HTMLElement>();
const provRef = ref<HTMLElement>();
let charts: echarts.ECharts[] = [];

const cssVar = (n: string, fb: string) => {
  const v = getComputedStyle(document.documentElement).getPropertyValue(n).trim();
  return v || fb;
};
const money = (n: any) => {
  const v = Number(n || 0);
  return v >= 10000 ? (v / 10000).toFixed(1) + ' 万' : v.toFixed(0);
};

const kpis = computed(() => data.value.kpis || {});
const kpiCards = computed(() => {
  const k = kpis.value;
  return [
    { label: '商单合同额', value: money(k.gmv), unit: '元', foot: `${k.orderCount || 0} 个商单`, extra: '累计合同金额', color: 'var(--accent)', path: '/operationManage/analysis' },
    { label: '毛利', value: money(k.gross), unit: '元', foot: `毛利率 ${k.marginRate || 0}%`, extra: '合同额 - 执行成本', color: 'var(--emerald, #34d399)', path: '/operationManage/analysis' },
    { label: '目标达成', value: k.achievement || 0, unit: '%', foot: `目标 ${money(k.target)}`, extra: '本月 GMV 目标', color: 'var(--gold)' },
    { label: '直播场次', value: k.sessionCount || 0, unit: '场', foot: `覆盖 ${k.anchorCount || 0} 位签约主播`, extra: '含已归档与直播中', color: 'var(--accent-t, #67e8f9)' },
    { label: '人均产出', value: money(k.avgPerAnchor), unit: '元', foot: '按签约主播计', extra: '合同额 / 签约主播', color: 'var(--blue, #60a5fa)', path: '/talent/rank' },
    { label: '已排期占比', value: k.scheduleRate || 0, unit: '%', foot: `已排 ${money(k.scheduledAmount)}`, extra: '未排期商单需尽快落场', color: (k.scheduleRate || 0) < 50 ? 'var(--rose)' : 'var(--emerald, #34d399)', path: '/liveOps/schedule' }
  ];
});

const riskItems = computed(() => {
  const r = data.value.risks || {};
  return [
    { key: 'precheck', name: '预检不通过', value: r.precheckFail || 0, desc: '商单不能开播', color: 'var(--rose)' },
    { key: 'settle', name: '结算逾期', value: r.settleOverdue || 0, desc: '影响现金流', color: 'var(--gold)' },
    { key: 'contract', name: '合同临期', value: r.contractDue || 0, desc: '60 天内到期', color: 'var(--accent)' },
    { key: 'cert', name: '证照临期', value: r.certDue || 0, desc: '60 天内到期', color: 'var(--accent-t, #67e8f9)' },
    { key: 'alert', name: '待分诊预警', value: r.alertOpen || 0, desc: '尚未指派', color: 'var(--rose)' }
  ];
});

function openDetail(kind: string, title: string, sub: string, rows: { k: string; v: string }[], actions: { label: string; path: string }[]) {
  detail.kind = kind;
  detail.title = title;
  detail.sub = sub;
  detail.rows = rows;
  detail.actions = availableActions(router, actions);
  detail.visible = true;
}

function go(path: string) {
  detail.visible = false;
  if (path) safePush(router, path);
}

function onKpi(k: any) {
  if (k.path && hasRoute(router, k.path)) {
    router.push(k.path);
    return;
  }
  openKpi(k);
}

function openKpi(k: any) {
  const v = kpis.value;
  const cost = Number(v.gmv || 0) - Number(v.gross || 0);
  const gap = Math.max(0, Number(v.target || 0) - Number(v.gmv || 0));
  const unsch = Math.max(0, Number(v.gmv || 0) - Number(v.scheduledAmount || 0));
  const map: Record<string, { sub: string; rows: { k: string; v: string }[]; path: string }> = {
    商单合同额: {
      sub: '本月全部商单的合同金额，含已排期与未排期。',
      rows: [
        { k: '商单数', v: `${v.orderCount || 0} 个` },
        { k: '覆盖客户', v: `${(data.value.clients || []).length} 个` },
        { k: '已排期', v: `${money(v.scheduledAmount)} 元` },
        { k: '未排期', v: `${money(unsch)} 元` }
      ],
      path: '/operationManage/order'
    },
    毛利: {
      sub: '合同额扣除执行成本后的毛利，不含平台费与主播分成。',
      rows: [
        { k: '合同额', v: `${money(v.gmv)} 元` },
        { k: '执行成本', v: `${money(cost)} 元` },
        { k: '毛利率', v: `${v.marginRate || 0}%` },
        { k: '单均毛利', v: `${money(Number(v.gross || 0) / Math.max(1, Number(v.orderCount || 1)))} 元` }
      ],
      path: '/operationManage/order'
    },
    目标达成: {
      sub: '本月 GMV 目标 120 万，按已签商单合同额计算达成率。',
      rows: [
        { k: '目标', v: `${money(v.target)} 元` },
        { k: '已完成', v: `${money(v.gmv)} 元` },
        { k: '差额', v: `${money(gap)} 元` },
        { k: '达成率', v: `${v.achievement || 0}%` }
      ],
      path: '/operationManage/order'
    },
    直播场次: {
      sub: '近 6 场直播已全部建档，含 1 场直播中与 5 场已归档。',
      rows: [
        { k: '场次总数', v: `${v.sessionCount || 0} 场` },
        { k: '签约主播', v: `${v.anchorCount || 0} 人` },
        { k: '场均成交', v: `${money(Number(v.gmv || 0) / Math.max(1, Number(v.sessionCount || 1)))} 元` },
        { k: '场均违规', v: `${(data.value.trend || []).reduce((s: number, i: any) => s + Number(i.violations || 0), 0)} 次` }
      ],
      path: '/liveOps/room'
    },
    人均产出: {
      sub: '合同额除以已签约主播人数，用于看团队产能。',
      rows: [
        { k: '合同额', v: `${money(v.gmv)} 元` },
        { k: '签约主播', v: `${v.anchorCount || 0} 人` },
        { k: '人均产出', v: `${money(v.avgPerAnchor)} 元` }
      ],
      path: '/talent/anchors'
    },
    已排期占比: {
      sub: '已落到直播排期的商单金额占合同额的比例。未排期需尽快落场。',
      rows: [
        { k: '已排期', v: `${money(v.scheduledAmount)} 元` },
        { k: '未排期', v: `${money(unsch)} 元` },
        { k: '占比', v: `${v.scheduleRate || 0}%` }
      ],
      path: '/liveOps/schedule'
    }
  };
  const cfg = map[k.label];
  if (cfg) openDetail('指标口径', k.label, cfg.sub, cfg.rows, [{ label: '去处理', path: cfg.path }]);
}

function openRisk(r: any) {
  const cfg: Record<string, { sub: string; path: string; label: string }> = {
    precheck: { sub: '商品合规预检未通过的商单不能开播，需先整改商品或话术。', path: '/operationManage/order', label: '去商单看板' },
    settle: { sub: '已过结算日仍未结算的商单，直接影响现金流。', path: '/operationManage/order', label: '去核对商单' },
    contract: { sub: '60 天内到期的合同，需提前续约或安排下架。', path: '/talent/anchors', label: '去主播中心' },
    cert: { sub: '60 天内到期的证照，未续期将影响开播与合规评分。', path: '/talent/anchors', label: '去主播中心' },
    alert: { sub: '尚未分诊指派的预警，需要经理当天处理。', path: '/liveOps/alerts', label: '去预警中心' }
  };
  const c = cfg[r.key];
  if (!c) return;
  openDetail('风险处置', r.name, c.sub, [{ k: '数量', v: `${r.value} 项` }, { k: '影响', v: r.desc }], [{ label: c.label, path: c.path }]);
}

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/cockpit/manager', method: 'get' });
    data.value = res.data || {};
    generatedAt.value = data.value.generatedAt || '-';
    await nextTick();
    renderAll();
  } finally {
    loading.value = false;
  }
}

function baseAxis() {
  return {
    axisLine: { lineStyle: { color: 'rgba(255,255,255,.12)' } },
    axisLabel: { color: 'rgba(203,213,225,.72)', fontSize: 11 },
    splitLine: { lineStyle: { color: 'rgba(255,255,255,.06)' } }
  };
}

function renderAll() {
  charts.forEach((c) => c.dispose());
  charts = [];
  const accent = cssVar('--ops-accent', cssVar('--accent', '#22d3ee'));
  const accentT = cssVar('--ops-accent-t', cssVar('--accent-t', '#67e8f9'));
  const gold = cssVar('--ops-gold', '#f5b942');
  const rose = cssVar('--ops-rose', '#fb7185');
  const emerald = cssVar('--ops-emerald', '#34d399');
  const blue = cssVar('--blue', '#60a5fa');
  const text = 'rgba(203,213,225,.78)';
  const d = data.value;

  // 1. 桑基
  if (sankeyRef.value && d.sankey) {
    const c = echarts.init(sankeyRef.value);
    charts.push(c);
    const colorOf = (t: string) => (t === 'client' ? accent : t === 'anchor' ? emerald : t === 'pending' ? gold : rose);
    const nodeName = (n: any) => n.name.replace('结算·回款', '回款').replace(/^[^·]+·/, '');
    c.setOption({
      tooltip: {
        trigger: 'item',
        backgroundColor: 'rgba(10,16,32,.94)',
        borderColor: 'rgba(255,255,255,.14)',
        textStyle: { color: '#e6edf7', fontSize: 12 },
        formatter: (p: any) => {
          if (p.dataType === 'edge') return `${nodeName({ name: p.data.source })} → ${nodeName({ name: p.data.target })}<br/>金额 <b>${money(p.data.value)} 元</b>`;
          const v = Number(p.value || 0);
          return `${nodeName(p.data)}<br/>合计 <b>${money(v)} 元</b>`;
        }
      },
      series: [{
        type: 'sankey',
        left: 84, right: 92, top: 10, bottom: 10,
        nodeWidth: 13,
        nodeGap: 12,
        layoutIterations: 0,
        draggable: false,
        emphasis: { focus: 'adjacency' },
        label: {
          color: 'rgba(230,237,247,.9)', fontSize: 11,
          formatter: (p: any) => nodeName(p)
        },
        lineStyle: { color: 'gradient', curveness: 0.5, opacity: 0.22 },
        itemStyle: { borderWidth: 0, borderRadius: 3 },
        data: (d.sankey.nodes || []).map((n: any) => ({
          name: n.name,
          type: n.type,
          itemStyle: { color: colorOf(n.type) }
        })),
        links: d.sankey.links || []
      }]
    });
    c.on('click', (p: any) => {
      if (p.dataType !== 'node') return;
      const n = p.data || {};
      const t = n.type;
      const label = String(n.name || '').replace(/^[^·]+·/, '');
      const typeName = t === 'client' ? '客户' : t === 'anchor' ? '主播' : t === 'pending' ? '待排期' : '结算';
      const actions = t === 'client' ? [{ label: '查看客户档案', path: '/operationManage/client' }]
        : t === 'anchor' ? [{ label: '查看主播', path: '/talent/anchors' }]
        : t === 'pending' ? [{ label: '去排期', path: '/liveOps/schedule' }] : [];
      openDetail('经营链路 · ' + typeName, label,
        t === 'pending' ? '这些商单还没落到直播场次，需尽快排期。' : '节点金额为流经该节点的合同额。',
        [{ k: '金额', v: money(p.value || 0) + ' 元' }], actions);
    });
  }

  // 2. 目标仪表
  if (gaugeRef.value) {
    const c = echarts.init(gaugeRef.value);
    charts.push(c);
    c.setOption({
      series: [{
        type: 'gauge',
        startAngle: 215, endAngle: -35, min: 0, max: 100,
        radius: '92%', center: ['50%', '58%'],
        progress: { show: true, width: 13, itemStyle: { color: accent } },
        axisLine: { lineStyle: { width: 13, color: [[1, 'rgba(255,255,255,.08)']] } },
        pointer: { show: false },
        axisTick: { show: false },
        splitLine: { show: false },
        axisLabel: { show: false },
        anchor: { show: false },
        title: { show: false },
        detail: {
          valueAnimation: true,
          formatter: `{value}%`,
          color: '#fff',
          fontSize: 34,
          fontWeight: 700,
          offsetCenter: [0, '2%']
        },
        data: [{ value: Number(kpis.value.achievement || 0) }]
      }]
    });
  }

  // 3. 近 6 场趋势（可切换指标）
  if (trendRef.value) {
    const c = echarts.init(trendRef.value);
    charts.push(c);
    const t = d.trend || [];
    const mode = metric.value;
    const isGmv = mode === 'gmv';
    const isView = mode === 'viewers';
    const vals = t.map((i: any) => Number(i[mode] || 0));
    const color = isGmv ? accent : isView ? accentT : rose;
    const series: any[] = isGmv
      ? [{
          name: '成交额', type: 'bar', barWidth: 20,
          itemStyle: { borderRadius: [5, 5, 0, 0], color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: accent }, { offset: 1, color: 'rgba(34,211,238,.12)' }]) },
          data: vals
        }]
      : isView
      ? [{
          name: '观看', type: 'line', smooth: true, symbol: 'circle', symbolSize: 7,
          lineStyle: { width: 2.6, color: accentT }, itemStyle: { color: accentT },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(103,232,249,.28)' }, { offset: 1, color: 'rgba(103,232,249,0)' }]) },
          data: vals
        }]
      : [{
          name: '违规', type: 'bar', barWidth: 22,
          itemStyle: { borderRadius: [5, 5, 0, 0], color: rose },
          label: { show: true, position: 'top', color: rose, fontSize: 11 },
          data: vals
        }];
    c.setOption({
      grid: { left: 58, right: 24, top: 30, bottom: 26 },
      tooltip: { trigger: 'axis', backgroundColor: 'rgba(10,16,32,.94)', borderColor: 'rgba(255,255,255,.14)', textStyle: { color: '#e6edf7' } },
      legend: { show: false },
      xAxis: { type: 'category', data: t.map((i: any) => i.name), ...baseAxis(), splitLine: { show: false } },
      yAxis: {
        type: 'value', ...baseAxis(),
        axisLabel: { ...baseAxis().axisLabel, formatter: (v: number) => (isView ? (v / 10000).toFixed(0) + 'w' : isGmv ? money(v) : String(v)) }
      },
      series
    });
    c.on('click', (p: any) => {
      const t = (d.trend || [])[p.dataIndex];
      if (!t) return;
      openDetail('直播场次', `${t.name} · ${t.anchorName || ''}`, '进入作战室可回看这一场的分钟曲线与事件。', [
        { k: '成交额', v: money(t.gmv) + ' 元' },
        { k: '累计观看', v: Number(t.viewers || 0).toLocaleString() },
        { k: '违规', v: `${t.violations || 0} 次` },
        { k: '场次', v: String(t.sessionId || '-') }
      ], [{ label: '打开作战室', path: `/liveOps/room?sessionId=${t.sessionId}` }]);
    });
  }

  // 4/5/7. 横向条（客户 / 主播 / 地域）
  const hBar = (el: HTMLElement | undefined, rows: any[] = [], nameKey = 'name', valKey = 'amount', color = accent, kind = 'client') => {
    if (!el) return;
    const c = echarts.init(el);
    charts.push(c);
    const list = rows.slice().reverse();
    c.setOption({
      grid: { left: 78, right: 52, top: 8, bottom: 8 },
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(10,16,32,.94)', borderColor: 'rgba(255,255,255,.14)', textStyle: { color: '#e6edf7' }, formatter: (ps: any) => `${ps[0].name}<br/>合同额 <b>${money(ps[0].value)} 元</b>` },
      xAxis: { type: 'value', show: false },
      yAxis: { type: 'category', data: list.map((r) => String(r[nameKey] || '')), ...baseAxis(), axisLabel: { color: 'rgba(203,213,225,.82)', fontSize: 11 } },
      series: [{
        type: 'bar', barWidth: 12,
        itemStyle: { borderRadius: [0, 6, 6, 0], color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [{ offset: 0, color: color + '55' }, { offset: 1, color }]) },
        label: { show: true, position: 'right', color: 'rgba(230,237,247,.9)', fontSize: 11, formatter: (p: any) => money(p.value) },
        data: list.map((r) => Number(r[valKey] || 0))
      }]
    });
    c.on('click', (p: any) => {
      const r = list[p.dataIndex] || {};
      if (kind === 'anchor') {
        openDetail('主播', r.name, '该主播承接商单的合同额与产能。', [
          { k: '合同额', v: money(r.gmv) + ' 元' },
          { k: '毛利', v: money(r.gross) + ' 元' },
          { k: '商单数', v: `${r.orders || 0} 个` },
          { k: '直播场次', v: `${r.sessions || 0} 场` }
        ], [{ label: '查看主播', path: '/talent/anchors' }]);
      } else if (kind === 'province') {
        openDetail('客户地域', r.province, '该省份客户的合同额与商单数。', [
          { k: '合同额', v: money(r.amount) + ' 元' },
          { k: '商单数', v: `${r.orders || 0} 个` }
        ], [{ label: '查看客户', path: '/operationManage/client' }]);
      } else {
        openDetail('客户', r.name, '该客户的合同额、毛利与商单数。', [
          { k: '合同额', v: money(r.amount) + ' 元' },
          { k: '毛利', v: money(r.gross) + ' 元' },
          { k: '商单数', v: `${r.orders || 0} 个` }
        ], [{ label: '查看客户档案', path: '/operationManage/client' }]);
      }
    });
  };
  hBar(clientRef.value, d.clients || [], 'name', 'amount', accent, 'client');
  hBar(anchorRef.value, d.anchors || [], 'name', 'gmv', emerald, 'anchor');
  hBar(provRef.value, d.provinces || [], 'province', 'amount', blue, 'province');

  // 6. 品类环形
  if (catRef.value) {
    const c = echarts.init(catRef.value);
    charts.push(c);
    const rows = d.categories || [];
    const palette = [accent, emerald, gold, rose, blue, accentT, '#a78bfa', '#f472b6'];
    c.setOption({
      tooltip: { trigger: 'item', backgroundColor: 'rgba(10,16,32,.94)', borderColor: 'rgba(255,255,255,.14)', textStyle: { color: '#e6edf7' }, formatter: (p: any) => `${p.name}<br/><b>${money(p.value)} 元</b> · ${p.percent}%` },
      series: [{
        type: 'pie', radius: ['48%', '72%'], center: ['50%', '52%'],
        itemStyle: { borderColor: 'rgba(10,16,32,.9)', borderWidth: 2, borderRadius: 4 },
        label: { color: 'rgba(203,213,225,.8)', fontSize: 10, formatter: '{b}' },
        labelLine: { lineStyle: { color: 'rgba(255,255,255,.18)' } },
        data: rows.map((r: any, i: number) => ({ name: r.name, value: Number(r.amount || 0), itemStyle: { color: palette[i % palette.length] } }))
      }]
    });
    c.on('click', (p: any) => {
      const r = rows.find((x: any) => x.name === p.name);
      if (!r) return;
      openDetail('品类', r.name, '该品类下全部商单的合同额与毛利。', [
        { k: '合同额', v: money(r.amount) + ' 元' },
        { k: '毛利', v: money(r.gross) + ' 元' },
        { k: '商单数', v: `${r.orders || 0} 个` }
      ], [{ label: '去商单看板', path: '/operationManage/order' }]);
    });
  }
}

function onResize() {
  charts.forEach((c) => c.resize());
}


watch(metric, () => nextTick(() => renderAll()));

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
.ck {
  --accent: var(--ops-accent, #22d3ee);
  --accent-t: var(--ops-accent-t, #67e8f9);
  --gold: var(--ops-gold, #f5b942);
  --rose: var(--ops-rose, #fb7185);
  --emerald: var(--ops-emerald, #34d399);
  min-height: calc(100vh - 84px);
  padding: 20px 22px 28px;
  background:
    radial-gradient(900px 420px at 12% -8%, color-mix(in srgb, var(--accent) 22%, transparent), transparent 62%),
    radial-gradient(800px 380px at 92% 0%, color-mix(in srgb, var(--accent-t, #67e8f9) 16%, transparent), transparent 58%),
    linear-gradient(165deg, var(--ops-bg, #0b1020), var(--ops-bg2, #131a2e));
  color: var(--text);
}
.ck-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 20px; margin-bottom: 16px; }
.eyebrow { font-size: 10px; letter-spacing: .2em; color: var(--accent-t, #67e8f9); opacity: .85; }
.ck-head h1 { margin: 4px 0 2px; font-size: 26px; letter-spacing: .02em; }
.ck-head p { margin: 0; font-size: 12.5px; color: var(--mut); }
.head-right { display: flex; align-items: center; gap: 12px; }
.stamp { font-size: 11px; color: var(--mut); }
.seg { display: flex; padding: 3px; border-radius: 10px; background: var(--chip-bg); border: 1px solid var(--line-soft); }
.seg button { border: 0; background: transparent; color: var(--mut); font-size: 12px; padding: 5px 10px; border-radius: 8px; cursor: pointer; }
.seg.mini button { padding: 3px 8px; font-size: 11px; }
.chart-hint { margin: -2px 0 4px; font-size: 10.5px; color: var(--mut); }
.seg button.on { background: color-mix(in srgb, var(--accent) 26%, transparent); color: var(--text); box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--accent) 45%, transparent); }

.kpis { display: grid; grid-template-columns: repeat(6, 1fr); gap: 12px; }
.kpi {
  position: relative; padding: 14px 16px; border-radius: 14px;
  background: var(--panel); border: 1px solid var(--line-soft);
  transition: transform .18s ease, box-shadow .18s ease, border-color .18s ease, background .18s ease;
}
.kpi.clickable, .risk { cursor: pointer; }
.kpi:hover, .panel:hover {
  transform: translateY(2px);
  box-shadow: var(--app-shadow-sm), 0 0 0 1px var(--line-soft);
  border-color: var(--line-soft);
  background: var(--panel2);
}
.k-top { display: flex; justify-content: space-between; align-items: center; }
.k-label { font-size: 12px; color: var(--mut); }
.k-dot { width: 7px; height: 7px; border-radius: 50%; background: var(--c); box-shadow: 0 0 10px var(--c); }
.k-val { margin-top: 8px; font-size: 26px; font-weight: 700; letter-spacing: -.01em; }
.k-val small { font-size: 11px; font-weight: 500; margin-left: 4px; color: var(--mut); }
.k-foot { margin-top: 4px; font-size: 11.5px; color: var(--mut); }
.k-extra { max-height: 0; opacity: 0; overflow: hidden; font-size: 11px; color: var(--c); transition: max-height .2s ease, opacity .2s ease, margin .2s ease; }
.kpi:hover .k-extra { max-height: 22px; opacity: .95; margin-top: 5px; }

.grid { display: grid; grid-template-columns: repeat(12, 1fr); gap: 12px; margin-top: 12px; }
.panel {
  border-radius: 16px; padding: 14px 16px 12px;
  background: var(--panel); border: 1px solid var(--line-soft);
  transition: transform .18s ease, box-shadow .18s ease, border-color .18s ease, background .18s ease;
  min-width: 0;
}
.ph { display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 6px; }
.ph .t { font-size: 14px; font-weight: 600; }
.ph .s { font-size: 11px; color: var(--mut); }
.chart { width: 100%; }
.chart-sankey { height: 330px; }
.chart-gauge { height: 210px; }
.chart-trend { height: 230px; }
.chart-bar { height: 200px; }
.chart-donut { height: 200px; }
.p-sankey { grid-column: span 8; }
.p-gauge { grid-column: span 4; }
.p-trend { grid-column: span 8; }
.p-clients { grid-column: span 4; }
.p-anchors { grid-column: span 4; }
.p-cat { grid-column: span 4; }
.p-prov { grid-column: span 4; }
.p-risk { grid-column: span 12; }
.flow-legend { display: flex; gap: 14px; font-size: 11px; color: var(--mut); padding-left: 4px; }
.flow-legend i { display: inline-block; width: 8px; height: 8px; border-radius: 2px; margin-right: 5px; }
.flow-legend .c1 { background: var(--accent); }
.flow-legend .c2 { background: var(--emerald, #34d399); }
.flow-legend .c3 { background: var(--gold); }
.flow-legend .c4 { background: var(--rose); }
.gauge-foot { display: flex; justify-content: space-around; border-top: 1px dashed var(--line-soft); padding-top: 8px; }
.gauge-foot b { display: block; font-size: 16px; }
.gauge-foot span { font-size: 11px; color: var(--mut); }
.risk-list { display: grid; grid-template-columns: repeat(5, 1fr); gap: 10px; }
.risk {
  padding: 12px 14px; border-radius: 12px; background: var(--panel);
  border: 1px solid var(--line-soft); border-left: 3px solid var(--c);
  transition: transform .18s ease, background .18s ease;
}
.risk:hover { transform: translateY(2px); background: var(--chip-bg); }
.r-name { font-size: 12px; color: var(--mut); }
.r-num { font-size: 24px; font-weight: 700; color: var(--c); margin: 2px 0; }
.r-desc { font-size: 11px; color: var(--mut); }

@media (max-width: 1280px) {
  .kpis { grid-template-columns: repeat(3, 1fr); }
  .p-sankey, .p-trend { grid-column: span 12; }
  .p-gauge, .p-clients, .p-anchors, .p-cat, .p-prov { grid-column: span 6; }
  .risk-list { grid-template-columns: repeat(3, 1fr); }
}
@media (max-width: 800px) {
  .kpis { grid-template-columns: repeat(2, 1fr); }
  .p-gauge, .p-clients, .p-anchors, .p-cat, .p-prov { grid-column: span 12; }
  .risk-list { grid-template-columns: 1fr; }
}
</style>


<style>
.ck-drawer { background: var(--panel) !important; z-index: 2001 !important; }
.ck-drawer .el-drawer__body { padding: 0; background: var(--panel2); }
.ck-drawer .dw { padding: 26px 24px; color: var(--text); font-family: inherit; }
.ck-drawer .dw-kind { font-size: 10px; letter-spacing: .18em; color: var(--ops-accent-t, #67e8f9); opacity: .9; }
.ck-drawer .dw h3 { margin: 8px 0 6px; font-size: 22px; letter-spacing: .01em; }
.ck-drawer .dw-sub { margin: 0 0 18px; font-size: 12.5px; line-height: 1.7; color: var(--mut); }
.ck-drawer .dw-rows { border-top: 1px solid var(--line-soft); }
.ck-drawer .dw-row { display: flex; justify-content: space-between; align-items: baseline; padding: 10px 0; border-bottom: 1px dashed var(--line); font-size: 13px; }
.ck-drawer .dw-row span { color: var(--mut); }
.ck-drawer .dw-row b { font-size: 15px; }
.ck-drawer .dw-actions { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 20px; }
.ck-drawer .dw-actions button { border: 1px solid color-mix(in srgb, var(--ops-accent) 40%, transparent); background: color-mix(in srgb, var(--ops-accent) 14%, transparent); color: var(--ops-accent-t, #67e8f9); padding: 8px 14px; border-radius: 9px; font-size: 12.5px; cursor: pointer; transition: all .18s; }
.ck-drawer .dw-actions button:hover { transform: translateY(1px); background: color-mix(in srgb, var(--ops-accent) 24%, transparent); }
</style>

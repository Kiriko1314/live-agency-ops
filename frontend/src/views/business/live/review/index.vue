<template>
  <div class="rv" v-loading="loading">
    <div class="rv-head">
      <div>
        <div class="eyebrow">SESSION REVIEW</div>
        <h1>场次复盘</h1>
        <p>一场直播结束后的体检报告：流量、转化、内容、合规四维打分，问题落到分钟。</p>
      </div>
      <div class="rv-tools">
        <el-select v-model="sessionId" size="small" style="width: 280px" @change="load">
          <el-option v-for="s in sessions" :key="s.sessionId" :value="s.sessionId"
            :label="`${fmt(s.startTime)} · ${s.anchorName} · ${s.archiveStatus}`" />
        </el-select>
        <button class="ghost" @click="exportReport">导出复盘报告</button>
      </div>
    </div>

    <div class="grid">
      <div class="panel p-score">
        <div class="ph"><span class="t">综合评分</span><span class="s">流量25% · 转化35% · 内容15% · 合规25%</span></div>
        <div class="ring-wrap">
          <svg viewBox="0 0 240 148" class="semi-ring">
            <path class="semi-bg" d="M32 120 A88 88 0 0 1 208 120" />
            <path class="semi-fg" d="M32 120 A88 88 0 0 1 208 120" :style="{ stroke: scoreColor, strokeDasharray: ringDash }" />
          </svg>
          <div class="ring-center">
            <b :style="{ color: scoreColor }">{{ scores.total || 0 }}</b>
            <span class="ring-lv" :style="{ color: scoreColor, borderColor: scoreColor }">{{ scores.level || '-' }}</span>
          </div>
          <span class="ring-end l">0</span>
          <span class="ring-end r">100</span>
        </div>
        <div class="score-bars">
          <div v-for="d in dims" :key="d.key" class="sb">
            <span class="sb-label">{{ d.label }}</span>
            <div class="sb-track"><i :style="{ width: (scores[d.key] || 0) + '%', background: d.color }"></i></div>
            <b>{{ scores[d.key] || 0 }}</b>
          </div>
        </div>
      </div>

      <div class="panel p-funnel">
        <div class="ph"><span class="t">转化漏斗</span><span class="s">进入 → 点击 → 成交单（估）</span></div>
        <div ref="funnelRef" class="chart funnel"></div>
        <div class="tiny">成交按 8.2% 点击转化估算，仅用于节奏参考</div>
      </div>

      <div class="panel p-compare">
        <div class="ph"><span class="t">本场对比</span><span class="s">灰点=上一场 · 点行看明细</span></div>
        <div class="cmp-body">
          <dumbbell-chart :rows="cmpRows" :formatter="money" prev-label="上一场" normalize="row" @select="openCompare" />
        </div>
        <div class="cmp-line">
          <span>本场 {{ money(gmv) }}</span>
          <span>上一场 {{ money(compare.prevGmv) }}<i :class="deltaCls">{{ deltaText(compare.gmvDelta) }}</i></span>
          <span>团队均值 {{ money(compare.teamGmv) }}</span>
        </div>
      </div>

      <div class="panel p-online">
        <div class="ph"><span class="t">在线与成交曲线</span><span class="s">红色标记为违规分钟</span></div>
        <div ref="onlineRef" class="chart online"></div>
      </div>

      <div class="panel p-products">
        <div class="ph"><span class="t">商品贡献</span><span class="s">面积=估算成交 · 点块看商品</span></div>
        <div ref="productRef" class="chart products"></div>
      </div>

      <div class="panel p-lanes">
        <div class="ph"><span class="t">事件时间轴</span><span class="s">讲解 · 上架 · 预警 · 违规</span></div>
        <div class="lanes">
          <div v-for="lane in lanes" :key="lane.key" class="lane">
            <div class="lane-name" :style="{ color: lane.color }">{{ lane.key }}</div>
            <div class="lane-track">
              <i v-for="(e, i) in lane.items" :key="i" class="ev" :style="{ left: e.pct + '%', background: lane.color }" @click="openEvent(e)"></i>
            </div>
          </div>
          <div class="lane-axis">
            <span v-for="t in ticks" :key="t.label" :style="{ left: t.pct + '%' }">{{ t.label }}</span>
          </div>
        </div>
      </div>

      <div class="panel p-events">
        <div class="ph"><span class="t">合规事件</span><span class="s">本场 {{ events.length }} 条</span></div>
        <div class="events">
          <div v-for="(e, i) in events" :key="i" class="event" :class="e.type === '违规' ? 'bad' : 'warn'" @click="openEvent({ ...e, type: e.type, label: e.label, pct: 0 })">
            <span class="e-time">{{ e.time }}</span>
            <span class="e-type">{{ e.type }}</span>
            <span class="e-label">{{ e.label }}</span>
          </div>
          <div v-if="!events.length" class="empty">本场未命中违规或预警</div>
        </div>
      </div>

      <div class="panel p-mats">
        <div class="ph">
          <span class="t">本场已审文案</span>
          <span class="s">{{ usedMaterials.length ? `上播批准绑定 ${usedMaterials.length} 条` : '未绑定文案' }}</span>
        </div>
        <div class="mats">
          <div v-for="m in usedMaterials" :key="m.materialId" class="mat">
            <span class="m-type">{{ m.type }}</span>
            <span class="m-text">{{ String(m.content || '').slice(0, 52) }}{{ (m.content || '').length > 52 ? '…' : '' }}</span>
            <span class="m-meta">{{ m.boundByName || '经理' }} 批准 · v{{ m.version }}</span>
          </div>
          <div v-if="!usedMaterials.length" class="empty">本场没有经上播申请批准绑定的文案，合规口径无法回溯到具体话术。</div>
        </div>
      </div>

      <div class="panel p-conclusions">
        <div class="ph"><span class="t">复盘结论</span><span class="s">可导出到报告</span></div>
        <div class="conclusions">
          <div v-for="(c, i) in conclusions" :key="i" class="conclusion" :class="c.level" @click="openConclusion(c)">
            <div class="c-title">{{ c.title }}</div>
            <div class="c-text">{{ c.text }}</div>
          </div>
        </div>
      </div>
    </div>

    <el-drawer v-model="detail.visible" :with-header="false" :close-on-click-modal="true" size="390px" class="rv-drawer" append-to-body>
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
import { ElMessage } from 'element-plus';
import request from '@/utils/request';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import { rectifyEntry } from '@/utils/complianceEntry';
import { availableActions, canOpen } from '@/utils/navigation';
import DumbbellChart from '@/views/business/components/viz/DumbbellChart.vue';
import { treemapOption } from '@/views/business/components/viz/chartKit';

const router = useRouter();
const loading = ref(false);
const sessions = ref<any[]>([]);
const sessionId = ref<number>();
const data = ref<any>({});
const scores = computed(() => data.value.scores || {});
const compare = computed(() => data.value.compare || {});
const gmv = computed(() => data.value.gmv || 0);
const events = computed(() => data.value.events || []);
const conclusions = computed(() => data.value.conclusions || []);
const detail = reactive({ visible: false, kind: '', title: '', sub: '', rows: [] as { k: string; v: string }[], actions: [] as { label: string; path: string }[] });
useOverlayDismiss(detail);

const funnelRef = ref<HTMLElement>();
const onlineRef = ref<HTMLElement>();
const productRef = ref<HTMLElement>();
let charts: echarts.ECharts[] = [];

const dims = [
  { key: 'flow', label: '流量', color: 'var(--accent)' },
  { key: 'conversion', label: '转化', color: 'var(--gold)' },
  { key: 'content', label: '内容', color: 'var(--emerald)' },
  { key: 'compliance', label: '合规', color: 'var(--rose)' }
];

const cssVar = (n: string, fb: string) => {
  const v = getComputedStyle(document.documentElement).getPropertyValue(n).trim();
  return v || fb;
};
const money = (n: any) => {
  const v = Number(n || 0);
  return v >= 10000 ? (v / 10000).toFixed(1) + ' 万' : v.toFixed(0);
};
const fmt = (s: string) => (s || '').slice(5, 16);
const deltaText = (v: any) => (Number(v) >= 0 ? '+' : '') + Number(v || 0) + '%';
const deltaCls = computed(() => (Number(compare.value.gmvDelta || 0) >= 0 ? 'up' : 'down'));

const products = computed<any[]>(() => data.value.products || []);
/** 上播申请批准后绑进本场档期的已归档文案——复盘要能回溯「念的到底是哪几版」 */
const usedMaterials = computed<any[]>(() => data.value.materials || []);
const scoreColor = computed(() => {
  const t = Number(scores.value.total || 0);
  return t >= 85 ? 'var(--emerald, #34d399)' : t >= 70 ? 'var(--accent)' : t >= 55 ? 'var(--gold, #e7b93c)' : 'var(--rose, #fb7185)';
});
const ringDash = computed(() => {
  const len = Math.PI * 88;
  return `${((Math.max(0, Math.min(100, Number(scores.value.total || 0))) / 100) * len).toFixed(1)} ${len.toFixed(1)}`;
});
const cmpRows = computed(() => [
  { name: '成交 GMV', prev: Number(compare.value.prevGmv || 0), current: Number(gmv.value || 0) },
  { name: '场观', prev: Number(compare.value.prevViewers || 0), current: Number(data.value.viewers || 0) }
]);

const metrics = computed<any[]>(() => data.value.metrics || []);
const timeRange = computed(() => {
  const m = metrics.value;
  if (!m.length) return { a: 0, b: 1 };
  return { a: new Date(m[0].statTime).getTime(), b: new Date(m[m.length - 1].statTime).getTime() || 1 };
});
const pctOf = (t: string) => {
  const x = new Date(t).getTime();
  return Math.max(0, Math.min(100, ((x - timeRange.value.a) / (timeRange.value.b - timeRange.value.a)) * 100));
};
const laneDefs = [
  { key: '讲解', color: 'var(--accent)' },
  { key: '上架', color: 'var(--emerald)' },
  { key: '预警', color: 'var(--gold)' },
  { key: '违规', color: 'var(--rose)' }
];
const lanes = computed(() => laneDefs.map((l) => ({
  ...l,
  items: metrics.value.filter((m) => m.eventType === l.key).map((m) => ({
    pct: pctOf(m.statTime), time: (m.statTime || '').slice(11, 16), label: m.eventLabel || l.key, type: l.key, refId: m.eventRefId
  }))
})));
const ticks = computed(() => {
  const m = metrics.value;
  if (!m.length) return [];
  const step = Math.max(1, Math.floor(m.length / 6));
  return m.filter((_, i) => i % step === 0).slice(0, 7).map((x) => ({ pct: pctOf(x.statTime), label: (x.statTime || '').slice(11, 16) }));
});

async function loadSessions() {
  const res: any = await request({ url: '/business/live/sessions', method: 'get' });
  sessions.value = res.data || [];
  // 默认看最近一场已归档且已结束的场次（直播中/未来场次留给下拉手动切换）
  const now = Date.now();
  const archived = sessions.value.filter((s: any) => String(s.archiveStatus || '').includes('归档'));
  const ended = archived.filter((s: any) => s.endTime && new Date(s.endTime).getTime() <= now);
  const pool = ended.length ? ended : archived;
  const last = pool.length ? pool[pool.length - 1] : sessions.value[sessions.value.length - 1];
  sessionId.value = last?.sessionId;
}

async function load() {
  if (!sessionId.value) return;
  loading.value = true;
  try {
    const res: any = await request({ url: `/business/live/review/${sessionId.value}`, method: 'get' });
    data.value = res.data || {};
    await nextTick();
    renderAll();
  } finally {
    loading.value = false;
  }
}

function baseAxis() {
  const line = cssVar('--line-soft', 'rgba(148,163,184,.2)');
  const mut = cssVar('--mut', '#94a3b8');
  return {
    axisLine: { lineStyle: { color: line } },
    axisLabel: { color: mut, fontSize: 11 },
    splitLine: { lineStyle: { color: line } }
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

  if (funnelRef.value) {
    const c = echarts.init(funnelRef.value); charts.push(c);
    const colors = [accent, accentT, gold, emerald];
    c.setOption({
      tooltip: { trigger: 'item', backgroundColor: 'rgba(10,16,32,.94)', borderColor: 'rgba(255,255,255,.14)', textStyle: { color: '#e6edf7' } },
      series: [{
        type: 'funnel', left: 8, right: 8, top: 12, bottom: 12, minSize: '38%', gap: 4,
        label: { position: 'inside', color: 'rgba(10,16,32,.86)', fontSize: 10, fontWeight: 600, formatter: (p: any) => `${p.name} ${Number(p.value) >= 10000 ? (Number(p.value) / 10000).toFixed(1) + 'w' : p.value}` },
        labelLine: { show: false },
        data: (data.value.funnel || []).map((d: any, i: number) => ({ ...d, name: d.name === '成交(估)' ? '成交单(估)' : d.name, itemStyle: { color: colors[i] } }))
      }]
    });
  }

  if (onlineRef.value) {
    const c = echarts.init(onlineRef.value); charts.push(c);
    const m = metrics.value;
    const times = m.map((x) => (x.statTime || '').slice(11, 16));
    c.setOption({
      grid: { left: 52, right: 56, top: 28, bottom: 26 },
      tooltip: { trigger: 'axis', backgroundColor: 'rgba(10,16,32,.94)', borderColor: 'rgba(255,255,255,.14)', textStyle: { color: '#e6edf7' } },
      xAxis: { type: 'category', data: times, ...baseAxis(), splitLine: { show: false }, axisLabel: { ...baseAxis().axisLabel, interval: Math.max(0, Math.floor(times.length / 8)) } },
      yAxis: [
        { type: 'value', name: '在线', nameTextStyle: { color: cssVar('--faint', '#64748b'), fontSize: 11 }, ...baseAxis() },
        { type: 'value', name: '成交额', nameTextStyle: { color: cssVar('--faint', '#64748b'), fontSize: 11 }, ...baseAxis(), splitLine: { show: false }, axisLabel: { ...baseAxis().axisLabel, formatter: (v: number) => money(v) } }
      ],
      series: [
        { name: '在线', type: 'line', smooth: true, symbol: 'none', lineStyle: { width: 2, color: accentT }, areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(103,232,249,.3)' }, { offset: 1, color: 'rgba(103,232,249,0)' }]) }, data: m.map((x) => x.online) },
        { name: '成交额', type: 'line', yAxisIndex: 1, smooth: true, symbol: 'none', lineStyle: { width: 2.2, color: gold }, data: m.map((x) => Number(x.gmv || 0)) },
        { name: '违规', type: 'scatter', yAxisIndex: 1, symbolSize: 9, itemStyle: { color: rose, shadowBlur: 10, shadowColor: rose }, data: m.map((x) => (x.eventType === '违规' ? Number(x.gmv || 0) : null)) }
      ]
    });
  }

  if (productRef.value) {
    const c = echarts.init(productRef.value); charts.push(c);
    const rows = products.value.map((p: any) => ({ name: String(p.productName || ''), value: Number(p.amount || 0) }));
    c.setOption(treemapOption(rows, false, { extraLabel: '估算贡献' }));
    c.on('click', (p: any) => {
      if (p?.name && p.name !== 'root') openProduct(p.name);
    });
  }
}

function openCompare(r: any) {
  const prev = Number(r.prev || 0);
  const cur = Number(r.current || 0);
  const pct = prev > 0 ? ((cur - prev) * 100) / prev : 0;
  openDetail('本场对比', r.name, `${compare.value.prevName ? '对比 ' + compare.value.prevName : '首场，无可比上一场'}。`, [
    { k: '本场', v: money(cur) },
    { k: '上一场', v: prev ? money(prev) : '无' },
    { k: '增减', v: prev ? (pct >= 0 ? '+' : '') + pct.toFixed(1) + '%' : '—' },
    { k: '团队均值', v: r.name === '场观' ? String(compare.value.teamViewers ?? '—') : money(compare.value.teamGmv) }
  ], []);
}
function openProduct(name: string) {
  const p = products.value.find((x: any) => String(x.productName) === name);
  openDetail('商品贡献', name, '按价格 × 讲解时长估算本场贡献，仅作排品参考。', [
    { k: '品类', v: String(p?.category ?? '—') },
    { k: '单价', v: p ? money(p.price) + ' 元' : '—' },
    { k: '贡献占比', v: p ? String(p.share) + '%' : '—' },
    { k: '估算成交', v: p ? money(p.amount) + ' 元' : '—' },
    { k: '风险等级', v: String(p?.riskLevel ?? '—') }
  ], [{ label: '去选品分析', path: '/supply/selection' }]);
}

function openEvent(e: any) {
  const entry = e.type === '违规'
    ? rectifyEntry()
    : { label: '去预警中心', path: '/liveOps/alerts' };
  openDetail('本场事件 · ' + e.type, e.label || '事件', `${e.time || ''} 发生在该场直播中。`, [
    { k: '时间', v: e.time || '-' }, { k: '类型', v: e.type || '-' }, { k: '说明', v: e.label || '-' }, { k: '关联', v: e.refId ? String(e.refId) : '—' }
  ], [entry]);
}

function openConclusion(c: any) {
  openDetail('复盘结论', c.title, c.text, [{ k: '级别', v: c.level === 'bad' ? '高风险' : c.level === 'warn' ? '需关注' : '正常' }], []);
}

function openDetail(kind: string, title: string, sub: string, rows: { k: string; v: string }[], actions: { label: string; path: string }[]) {
  Object.assign(detail, { visible: true, kind, title, sub, rows, actions: availableActions(router, actions) });
}
function go(path: string) {
  detail.visible = false;
  if (!path) return;
  if (!canOpen(router, path)) {
    ElMessage.warning('当前角色暂无该入口权限，请到对应角色的合规入口查看');
    return;
  }
  router.push(path);
}

function exportReport() {
  const s = data.value.session || {};
  const rows = (data.value.conclusions || []).map((c: any) => `<li><b>${c.title}</b>：${c.text}</li>`).join('');
  const prods = (data.value.products || []).map((p: any) => `<tr><td>${p.productName}</td><td>${p.share}%</td><td>${p.amount} 元</td></tr>`).join('');
  const html = `<html><head><meta charset="utf-8"><style>body{font-family:"Microsoft YaHei";padding:32px;line-height:1.8}h1{font-size:22px}table{border-collapse:collapse;width:100%}td,th{border:1px solid #ccc;padding:6px;font-size:13px}</style></head><body>
  <h1>直播场次复盘报告</h1>
  <p>场次：${s.startTime || ''} · ${s.anchorName || ''} · ${s.studioName || ''}</p>
  <p>综合评分：${scores.value.total || 0} 分（${scores.value.level || '-'}）；成交 ${money(gmv.value)} 元；违规 ${data.value.violations || 0} 次。</p>
  <h3>复盘结论</h3><ul>${rows}</ul>
  <h3>商品贡献（估算）</h3><table><tr><th>商品</th><th>占比</th><th>金额</th></tr>${prods}</table>
  </body></html>`;
  const blob = new Blob(['\ufeff', html], { type: 'application/msword' });
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob);
  a.download = `场次复盘-${(s.startTime || '').slice(0, 10)}.doc`;
  a.click();
  URL.revokeObjectURL(a.href);
}

const onResize = () => charts.forEach((c) => c.resize());

onMounted(async () => {
  await loadSessions();
  await load();
  window.addEventListener('resize', onResize);
});
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize);
  charts.forEach((c) => c.dispose());
  charts = [];
});
</script>

<style scoped>
.rv {
  min-height: calc(100vh - 84px);
  padding: 18px 20px 26px;
  background:
    radial-gradient(900px 420px at 10% -8%, color-mix(in srgb, var(--accent) 10%, transparent), transparent 62%),
    radial-gradient(760px 360px at 94% 0%, color-mix(in srgb, var(--gold) 8%, transparent), transparent 60%),
    var(--bg);
  color: var(--text);
}
.rv-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; margin-bottom: 14px; }
.eyebrow { font-size: 10px; letter-spacing: .2em; color: var(--accent-t); opacity: .85; }
.rv-head h1 { margin: 4px 0 4px; font-size: 26px; }
.rv-head p { margin: 0; font-size: 12.5px; color: var(--mut); }
.rv-tools { display: flex; align-items: center; gap: 10px; }
.rv-tools :deep(.el-select__wrapper) { background: var(--input-bg); box-shadow: 0 0 0 1px var(--line-soft) inset; }
.rv-tools :deep(.el-select__selected-item) { color: var(--text); }
.ghost { border: 1px solid var(--line-soft); background: var(--input-bg); color: var(--text); border-radius: 9px; padding: 7px 12px; font-size: 12px; cursor: pointer; }
.ghost:hover { background: var(--chip-bg); }

.grid { display: grid; grid-template-columns: minmax(0, 4fr) minmax(0, 4fr) minmax(0, 4fr); gap: 12px; }
.panel { min-width: 0; border-radius: 15px; padding: 13px 15px 11px; background: var(--panel); border: 1px solid var(--line-soft); transition: transform .18s, box-shadow .18s; }
.panel:hover { transform: translateY(2px); box-shadow: inset 0 2px 12px rgba(0,0,0,.38); }
.ph { display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 6px; gap: 8px; }
.ph .t { font-size: 14px; font-weight: 600; }
.ph .s { font-size: 10.5px; color: var(--faint); }
.chart { width: 100%; }
.funnel { height: 190px; }
.online { height: 240px; }
.products { height: 240px; }
.p-online { grid-column: span 2; }
.p-lanes { grid-column: span 3; }
.p-events { grid-column: span 1; }
.p-conclusions { grid-column: span 2; }

.ring-wrap { position: relative; height: 130px; margin: 2px 0 4px; }
.semi-ring { width: 100%; height: 130px; display: block; box-shadow: none; }
.semi-bg { fill: none; stroke: var(--input-bg); stroke-width: 14; stroke-linecap: round; }
.semi-fg { fill: none; stroke-width: 14; stroke-linecap: round; transition: stroke-dasharray .6s ease, stroke .3s; }
.ring-center { position: absolute; left: 50%; top: 70px; transform: translateX(-50%); display: flex; flex-direction: column; align-items: center; }
.ring-center b { font-size: 34px; font-weight: 800; line-height: 1; font-variant-numeric: tabular-nums; }
.ring-lv { display: inline-block; margin-top: 6px; font-size: 10.5px; padding: 1px 8px; border-radius: 999px; border: 1px solid currentColor; }
.ring-end { position: absolute; bottom: 0; font-size: 9.5px; color: var(--faint); }
.ring-end.l { left: 4px; }
.ring-end.r { right: 4px; }
.cmp-body { height: 84px; display: flex; align-items: center; }
.cmp-body > * { width: 100%; }

.score-bars { display: flex; flex-direction: column; gap: 7px; margin-top: 2px; }
.sb { display: grid; grid-template-columns: 34px 1fr 30px; align-items: center; gap: 8px; font-size: 11.5px; color: var(--mut); }
.sb-track { height: 7px; border-radius: 4px; background: var(--input-bg); overflow: hidden; }
.sb-track i { display: block; height: 100%; border-radius: 4px; transition: width .5s; }
.sb b { text-align: right; font-variant-numeric: tabular-nums; color: var(--text); }
.cmp-line { display: flex; flex-wrap: wrap; gap: 8px 12px; font-size: 11px; color: var(--mut); margin-top: 4px; }
.cmp-line i { font-style: normal; margin-left: 4px; }
.cmp-line i.up { color: var(--emerald); }
.cmp-line i.down { color: var(--rose); }
.tiny { font-size: 10px; color: var(--faint); margin-top: 2px; }

.lanes { padding-top: 6px; }
.lane { display: flex; align-items: center; height: 30px; }
.lane-name { width: 42px; flex: 0 0 42px; font-size: 11px; }
.lane-track { position: relative; flex: 1; height: 8px; background: var(--input-bg); border-radius: 4px; }
.ev { position: absolute; top: -4px; width: 10px; height: 16px; border-radius: 4px; transform: translateX(-5px); cursor: pointer; box-shadow: 0 0 8px currentColor; }
.ev:hover { transform: translateX(-5px) scale(1.3); }
.lane-axis { position: relative; height: 18px; margin-left: 42px; margin-top: 4px; }
.lane-axis span { position: absolute; font-size: 10px; color: var(--faint); transform: translateX(-50%); }

.events { display: flex; flex-direction: column; gap: 7px; max-height: 300px; overflow: auto; }
.event { display: grid; grid-template-columns: 44px 40px 1fr; gap: 8px; align-items: center; padding: 7px 9px; border-radius: 8px; background: var(--input-bg); border-left: 3px solid var(--gold); font-size: 11.5px; cursor: pointer; }
.event.bad { border-left-color: var(--rose); }
.event:hover { background: var(--chip-bg); }
.e-time { color: var(--mut); font-variant-numeric: tabular-nums; }
.e-type { color: var(--gold); }
.event.bad .e-type { color: var(--rose); }
.e-label { color: var(--text); overflow: hidden; white-space: nowrap; text-overflow: ellipsis; }
.empty { font-size: 12px; color: var(--faint); padding: 10px 2px; }

.mats { display: flex; flex-direction: column; gap: 7px; max-height: 190px; overflow: auto; padding-right: 4px; }
.mat { display: grid; grid-template-columns: 74px 1fr auto; gap: 9px; align-items: baseline; padding: 8px 10px; border-radius: 10px; border: 1px solid var(--line-soft, rgba(148,163,184,.22)); background: rgba(148,163,184,.06); }
.m-type { color: var(--accent, #22d3ee); font-size: 11.5px; }
.m-text { color: var(--text, #e6edf7); line-height: 1.5; }
.m-meta { color: var(--muted, #93a4bb); font-size: 11px; white-space: nowrap; }
.conclusions { display: grid; grid-template-columns: 1fr 1fr; gap: 9px; }
.conclusion { padding: 10px 12px; border-radius: 10px; background: var(--input-bg); border-left: 3px solid var(--accent); cursor: pointer; transition: transform .16s, background .16s; }
.conclusion:hover { transform: translateY(2px); background: var(--chip-bg); }
.conclusion.warn { border-left-color: var(--gold); }
.conclusion.bad { border-left-color: var(--rose); }
.c-title { font-size: 12px; color: var(--mut); }
.c-text { margin-top: 3px; font-size: 12.5px; line-height: 1.6; color: var(--text); }

@media (max-width: 1280px) {
  .grid { grid-template-columns: minmax(0, 1fr) minmax(0, 1fr); }
  .p-online, .p-lanes, .p-events, .p-conclusions { grid-column: span 2; }
}
@media (max-width: 900px) {
  .grid { grid-template-columns: minmax(0, 1fr); }
  .p-online, .p-lanes, .p-events, .p-conclusions { grid-column: span 1; }
}
</style>

<style>
.rv-drawer { background: var(--panel) !important; z-index: 2001 !important; }
.rv-drawer .el-drawer__body { padding: 0; background: var(--panel2); }
.rv-drawer .dw { padding: 26px 24px; color: var(--text); }
.rv-drawer .dw-kind { font-size: 10px; letter-spacing: .18em; color: var(--accent-t); }
.rv-drawer .dw h3 { margin: 8px 0 6px; font-size: 21px; }
.rv-drawer .dw-sub { margin: 0 0 18px; font-size: 12.5px; line-height: 1.7; color: var(--mut); }
.rv-drawer .dw-rows { border-top: 1px solid var(--line-soft); }
.rv-drawer .dw-row { display: flex; justify-content: space-between; gap: 14px; padding: 10px 0; border-bottom: 1px dashed var(--line-soft); font-size: 13px; }
.rv-drawer .dw-row span { color: var(--mut); flex: 0 0 64px; }
.rv-drawer .dw-row b { text-align: right; line-height: 1.5; }
.rv-drawer .dw-actions { display: flex; gap: 10px; margin-top: 20px; flex-wrap: wrap; }
.rv-drawer .dw-actions button { border: 1px solid var(--a40); background: var(--a10); color: var(--accent-t); padding: 8px 14px; border-radius: 9px; font-size: 12.5px; cursor: pointer; }
</style>

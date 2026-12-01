<template>
  <div ref="rootRef" class="room" v-loading="loading">
    <div class="room-head">
      <div class="rh-left">
        <div class="eyebrow">LIVE CONTROL ROOM</div>
        <h1>直播作战室</h1>
        <div class="session">
          <el-select v-model="sessionId" size="small" style="width: 260px" @change="loadRoom">
            <el-option v-for="s in sessions" :key="s.sessionId" :value="s.sessionId"
              :label="`${fmtDate(s.startTime)} · ${s.anchorName} · ${s.archiveStatus}`" />
          </el-select>
          <span class="live" :class="{ on: isLive }">{{ isLive ? '直播中' : '回放' }}</span>
          <span class="meta">{{ session.anchorName }} · {{ session.studioName || '未分配直播间' }} · {{ session.orderNo || '无关联商单' }}</span>
        </div>
      </div>
      <div class="rh-right">
        <div class="clock">
          <span>已播</span><b>{{ elapsedLabel }}</b>
        </div>
        <button class="ghost" @click="toggleFull">
          <el-icon><FullScreen /></el-icon>{{ isFull ? '退出全屏' : '全屏' }}
        </button>
      </div>
    </div>

    <div class="kpis">
      <div v-for="k in kpiCards" :key="k.label" class="kpi clickable" :style="{ '--c': k.color }" @click="openKpi(k)">
        <div class="k-label">{{ k.label }}</div>
        <div class="k-val">{{ k.value }}<small>{{ k.unit }}</small></div>
        <div class="k-foot">{{ k.foot }}</div>
      </div>
    </div>

    <div class="body-grid">
      <div class="main-col">
        <div class="panel">
          <div class="ph"><span class="t">实时曲线</span><span class="s">在线 / 累计观看 / 成交</span></div>
          <div ref="trendRef" class="chart trend"></div>
        </div>

        <div class="panel">
          <div class="ph"><span class="t">事件时间轴</span><span class="s">讲解 · 上架 · 预警 · 违规，全部对齐同一分钟</span></div>
          <div class="lanes">
            <div v-for="lane in lanes" :key="lane.key" class="lane">
              <div class="lane-name" :style="{ color: lane.color }">{{ lane.key }}</div>
              <div class="lane-track">
                <i v-for="(e, i) in lane.items" :key="i" class="ev"
                   :style="{ left: e.pct + '%', background: lane.color }"
                   :title="`${e.time} ${e.label}`"
                   @click="openEvent(e)"></i>
              </div>
            </div>
            <div class="lane-axis">
              <span v-for="t in axisTicks" :key="t.label" :style="{ left: t.pct + '%' }">{{ t.label }}</span>
            </div>
          </div>
        </div>

        <div class="panel">
          <div class="ph"><span class="t">讲品节奏</span><span class="s">当前第 {{ currentIdx + 1 }} / {{ plan.length }} 件</span></div>
          <div class="plan">
            <div class="plan-now">
              <div class="pn-tag">正在讲</div>
              <div class="pn-name">{{ currentProduct.productName || '暂无排品' }}</div>
              <div class="pn-meta">
                <span>{{ currentProduct.category || '-' }}</span>
                <span>¥{{ currentProduct.price || 0 }}</span>
                <span :class="['risk', (currentProduct.riskLevel || '低') === '低' ? 'ok' : (currentProduct.riskLevel === '中' ? 'mid' : 'high')]">
                  风险 {{ currentProduct.riskLevel || '低' }}
                </span>
              </div>
              <div class="pn-script">{{ currentProduct.scriptText || '未配置讲解脚本' }}</div>
              <div class="pn-progress"><i :style="{ width: slotPct + '%' }"></i></div>
              <div class="pn-foot">本件已讲 {{ slotMin }} 分钟 · 计划 {{ currentProduct.slotMinutes || 12 }} 分钟</div>
            </div>
            <div class="plan-list">
              <div v-for="(p, i) in plan" :key="p.productId" class="pl-item clickable" :class="{ done: i < currentIdx, now: i === currentIdx }" @click="openProduct(p, i)">
                <span class="seq">{{ String(i + 1).padStart(2, '0') }}</span>
                <span class="name">{{ p.productName }}</span>
                <span class="price">¥{{ p.price }}</span>
                <span class="st">{{ i < currentIdx ? '已讲' : i === currentIdx ? '讲解中' : '待讲' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="side-col">
        <div class="panel">
          <div class="ph"><span class="t">合规提醒</span><span class="s">本场命中 {{ alerts.length }} 条</span></div>
          <div class="alerts">
            <div v-for="(a, i) in alerts" :key="i" class="alert clickable" :class="a.eventType === '违规' ? 'bad' : 'warn'" @click="openAlert(a)">
              <div class="a-top">
                <span class="a-time">{{ a.time }}</span>
                <span class="a-type">{{ a.eventType }}</span>
              </div>
              <div class="a-label">{{ a.label }}</div>
              <div class="a-act">点击查看详情 →</div>
            </div>
            <div v-if="!alerts.length" class="empty">本场暂无合规提醒</div>
          </div>
        </div>

        <div class="panel">
          <div class="ph">
            <span class="t">本场已审文案</span>
            <span class="s">{{ materials.length ? `批准绑定 ${materials.length} 条` : '未绑定' }}</span>
          </div>
          <div class="mats">
            <div v-for="m in materials" :key="m.materialId" class="mat clickable" @click="openMaterial(m)">
              <div class="a-top">
                <span class="a-type">{{ m.type }}</span>
                <span class="a-time">v{{ m.version }} · {{ fmtBound(m.boundAt) }}</span>
              </div>
              <div class="mat-text">{{ String(m.content || '').slice(0, 46) }}{{ (m.content || '').length > 46 ? '…' : '' }}</div>
              <div class="a-act">{{ m.boundByName || '经理' }} 批准 · 点击查看全文 →</div>
            </div>
            <div v-if="!materials.length" class="empty">
              {{ sessionHasSlot ? '本场档期还没有批准绑定的文案' : '本场未关联档期，无法承接上播批准的文案' }}
            </div>
          </div>
        </div>

        <div class="panel">
          <div class="ph"><span class="t">实时评论</span><span class="s">模拟流</span></div>
          <div class="comments">
            <div v-for="(c, i) in comments" :key="i" class="cm">
              <span class="c-time">{{ c.time }}</span>
              <span class="c-user">{{ c.user }}</span>
              <span class="c-text">{{ c.text }}</span>
            </div>
          </div>
        </div>

        <div class="panel">
          <div class="ph"><span class="t">转化漏斗</span><span class="s">按本场均值估算</span></div>
          <div ref="funnelRef" class="chart funnel clickable" @click="openFunnel"></div>
        </div>
      </div>
    </div>

    <el-drawer v-model="detail.visible" :with-header="false" :modal="true" :close-on-click-modal="true" size="390px" class="room-drawer" append-to-body>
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
import { ref, computed, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import * as echarts from 'echarts';
import screenfull from 'screenfull';
import { FullScreen } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import request from '@/utils/request';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import { rectifyEntry } from '@/utils/complianceEntry';
import { availableActions, canOpen } from '@/utils/navigation';

const router = useRouter();
const route = useRoute();
const rootRef = ref<HTMLElement>();
const trendRef = ref<HTMLElement>();
const funnelRef = ref<HTMLElement>();
let charts: echarts.ECharts[] = [];

const loading = ref(false);
const sessions = ref<any[]>([]);
const sessionId = ref<number>();
const room = ref<any>({});
const metrics = ref<any[]>([]);
const plan = ref<any[]>([]);
/** 上播申请批准后绑进本场档期的已归档文案（审查链的下游消费方） */
const materials = ref<any[]>([]);
const isFull = ref(false);
const detail = reactive({
  visible: false,
  kind: '',
  title: '',
  sub: '',
  rows: [] as { k: string; v: string }[],
  actions: [] as { label: string; path: string }[]
});
useOverlayDismiss(detail);

const session = computed(() => room.value.session || {});
const isLive = computed(() => session.value.archiveStatus === '直播中');


const cssVar = (n: string, fb: string) => {
  const v = getComputedStyle(document.documentElement).getPropertyValue(n).trim();
  return v || fb;
};
const money = (n: any) => {
  const v = Number(n || 0);
  return v >= 10000 ? (v / 10000).toFixed(1) + ' 万' : v.toFixed(0);
};
const fmtDate = (s: string) => (s || '').slice(5, 16).replace('T', ' ');
const hhmm = (s: string) => (s || '').slice(11, 16);

const last = computed(() => metrics.value[metrics.value.length - 1] || {});
const first = computed(() => metrics.value[0] || {});

const elapsedMin = computed(() => {
  if (!first.value.statTime || !last.value.statTime) return 0;
  return Math.max(0, Math.round((new Date(last.value.statTime).getTime() - new Date(first.value.statTime).getTime()) / 60000));
});
const elapsedLabel = computed(() => `${Math.floor(elapsedMin.value / 60)}h ${elapsedMin.value % 60}m`);

const violations = computed(() => metrics.value.filter((m) => m.eventType === '违规'));
const warns = computed(() => metrics.value.filter((m) => m.eventType === '预警'));

const avgEnter = computed(() => {
  if (!metrics.value.length) return 0;
  return (metrics.value.reduce((s, m) => s + Number(m.enterRate || 0), 0) / metrics.value.length).toFixed(1);
});
const avgClick = computed(() => {
  if (!metrics.value.length) return 0;
  return (metrics.value.reduce((s, m) => s + Number(m.clickRate || 0), 0) / metrics.value.length).toFixed(1);
});
const interactionRate = computed(() => {
  const v = Number(last.value.online || 0);
  if (!v) return 0;
  return (((Number(last.value.comments || 0) + Number(last.value.likes || 0)) / v) * 100).toFixed(1);
});

const kpiCards = computed(() => [
  { label: '实时在线', value: last.value.online || 0, unit: '人', foot: `峰值 ${session.value.peakOnline || 0}`, color: 'var(--accent)' },
  { label: '累计观看', value: (Number(last.value.viewers || 0) / 1000).toFixed(1), unit: 'k', foot: `进入率 ${avgEnter.value}%`, color: 'var(--accent-t, #67e8f9)' },
  { label: '成交金额', value: money(last.value.gmv), unit: '元', foot: `点击率 ${avgClick.value}%`, color: 'var(--gold)' },
  { label: '互动率', value: interactionRate.value, unit: '%', foot: `评论 ${last.value.comments || 0} · 赞 ${last.value.likes || 0}`, color: 'var(--emerald, #34d399)' },
  { label: '违规命中', value: violations.value.length, unit: '次', foot: '本场累计', color: 'var(--rose)' },
  { label: '待处理预警', value: warns.value.length, unit: '条', foot: '需当场处置', color: 'var(--gold)' },
  { label: '排品进度', value: `${currentIdx.value + 1}/${plan.value.length || 0}`, unit: '', foot: '按讲解时长推进', color: 'var(--accent)' },
  { label: '主播', value: session.value.anchorName || '-', unit: '', foot: session.value.anchorLevel || '', color: 'var(--accent-t, #67e8f9)' }
]);

const currentIdx = computed(() => {
  if (!plan.value.length) return 0;
  return Math.min(plan.value.length - 1, Math.floor(elapsedMin.value / 12));
});
const currentProduct = computed(() => plan.value[currentIdx.value] || {});
const slotMin = computed(() => Math.min(12, elapsedMin.value % 12));
const slotPct = computed(() => Math.min(100, (slotMin.value / Number(currentProduct.value.slotMinutes || 12)) * 100));

const timeRange = computed(() => {
  const a = first.value.statTime ? new Date(first.value.statTime).getTime() : 0;
  const b = last.value.statTime ? new Date(last.value.statTime).getTime() : 0;
  return { a, b: Math.max(b, a + 60000) };
});
const pctOf = (t: string) => {
  const x = new Date(t).getTime();
  return Math.max(0, Math.min(100, ((x - timeRange.value.a) / (timeRange.value.b - timeRange.value.a)) * 100));
};

const laneDefs = [
  { key: '讲解', color: 'var(--accent)' },
  { key: '上架', color: 'var(--emerald, #34d399)' },
  { key: '预警', color: 'var(--gold)' },
  { key: '违规', color: 'var(--rose)' }
];
const lanes = computed(() =>
  laneDefs.map((l) => ({
    ...l,
    items: metrics.value
      .filter((m) => m.eventType === l.key)
      .map((m) => ({ pct: pctOf(m.statTime), time: hhmm(m.statTime), label: m.eventLabel || l.key, type: l.key, refId: m.eventRefId, fullTime: m.statTime }))
  }))
);
const axisTicks = computed(() => {
  if (!metrics.value.length) return [];
  const step = Math.max(1, Math.floor(metrics.value.length / 6));
  return metrics.value
    .filter((_, i) => i % step === 0)
    .slice(0, 7)
    .map((m) => ({ pct: pctOf(m.statTime), label: hhmm(m.statTime) }));
});

const funnelData = computed(() => {
  const enter = Number(last.value.viewers || 0);
  const click = enter * (Number(avgClick.value) || 0) / 100;
  const deal = click * 0.082;
  const visible = enter * 100 / Math.max(1, Number(avgEnter.value));
  return [
    { name: '曝光', value: Math.round(visible) },
    { name: '进入', value: Math.round(enter) },
    { name: '点击', value: Math.round(click) },
    { name: '成交(估)', value: Math.round(deal) }
  ];
});

const alerts = computed(() =>
  metrics.value
    .filter((m) => m.eventType === '预警' || m.eventType === '违规')
    .slice(-6)
    .reverse()
    .map((m) => ({ time: hhmm(m.statTime), eventType: m.eventType, label: m.eventLabel || '', refId: m.eventRefId }))
);

const COMMENT_POOL = [
  ['小鹿乱撞', '这个精华敏感肌能用吗？'],
  ['阿May', '刚拍了两套，期待发货'],
  ['橘子汽水', '主播声音好好听'],
  ['大熊', '有没有优惠券？'],
  ['Lily', '上次买的很好用，回购'],
  ['小满的粉', '这个价格是直播间专属吗'],
  ['南风', '油皮适合吗'],
  ['一颗糖', '链接在哪里'],
  ['周末不加班', '买赠到几号结束'],
  ['木木', '可以看看质地吗'],
  ['小鱼', '已经下单啦'],
  ['阿哲', '对比上一代有什么升级']
];
const comments = computed(() => {
  const rows = metrics.value.slice(-14);
  return rows
    .filter((m) => Number(m.comments || 0) > 0)
    .slice(-9)
    .reverse()
    .map((m, i) => {
      const c = COMMENT_POOL[(i + elapsedMin.value) % COMMENT_POOL.length];
      return { time: hhmm(m.statTime), user: c[0], text: c[1] };
    });
});

async function loadSessions() {
  const res: any = await request({ url: '/business/live/sessions', method: 'get' });
  sessions.value = res.data || [];
  const q = Number(route.query.sessionId || 0);
  const picked = q ? sessions.value.find((s) => Number(s.sessionId) === q) : null;
  const live = sessions.value.find((s) => s.archiveStatus === '直播中');
  sessionId.value = picked ? picked.sessionId : live ? live.sessionId : sessions.value[sessions.value.length - 1]?.sessionId;
}

async function loadRoom() {
  if (!sessionId.value) return;
  loading.value = true;
  try {
    const res: any = await request({ url: `/business/live/room/${sessionId.value}`, method: 'get' });
    room.value = res.data || {};
    metrics.value = room.value.metrics || [];
    plan.value = room.value.plan || [];
    materials.value = room.value.materials || [];
    await nextTick();
    renderCharts();
  } finally {
    loading.value = false;
  }
}

function baseAxis() {
  return {
    axisLine: { lineStyle: { color: cssVar('--line-soft', 'rgba(148,163,184,.25)') } },
    axisLabel: { color: cssVar('--mut', '#94a3b8'), fontSize: 11 },
    splitLine: { lineStyle: { color: cssVar('--line-soft', 'rgba(148,163,184,.18)') } }
  };
}

function renderCharts() {
  charts.forEach((c) => c.dispose());
  charts = [];
  const accent = cssVar('--ops-accent', cssVar('--accent', '#22d3ee'));
  const accentT = cssVar('--ops-accent-t', cssVar('--accent-t', '#67e8f9'));
  const gold = cssVar('--ops-gold', '#f5b942');
  const rose = cssVar('--ops-rose', '#fb7185');
  const emerald = cssVar('--ops-emerald', '#34d399');
  const times = metrics.value.map((m) => hhmm(m.statTime));

  if (trendRef.value) {
    const c = echarts.init(trendRef.value);
    charts.push(c);
    c.setOption({
      grid: { left: 52, right: 56, top: 34, bottom: 28 },
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(10,16,32,.94)',
        borderColor: 'rgba(255,255,255,.14)',
        textStyle: { color: '#e6edf7' }
      },
      legend: { show: false },
      xAxis: { type: 'category', data: times, ...baseAxis(), splitLine: { show: false }, axisLabel: { ...baseAxis().axisLabel, interval: Math.max(0, Math.floor(times.length / 8)) } },
      yAxis: [
        { type: 'value', name: '在线', nameTextStyle: { color: cssVar('--faint', '#94a3b8'), fontSize: 11 }, ...baseAxis() },
        { type: 'value', name: '成交', nameTextStyle: { color: cssVar('--faint', '#94a3b8'), fontSize: 11 }, ...baseAxis(), splitLine: { show: false }, axisLabel: { ...baseAxis().axisLabel, formatter: (v: number) => money(v) } }
      ],
      series: [
        {
          name: '在线', type: 'line', smooth: true, symbol: 'none',
          lineStyle: { width: 2, color: accentT },
          areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(103,232,249,.32)' }, { offset: 1, color: 'rgba(103,232,249,0)' }]) },
          data: metrics.value.map((m) => m.online)
        },
        {
          name: '成交', type: 'line', yAxisIndex: 1, smooth: true, symbol: 'none',
          lineStyle: { width: 2.4, color: gold },
          data: metrics.value.map((m) => Number(m.gmv || 0))
        },
        {
          name: '违规', type: 'scatter', yAxisIndex: 1, symbolSize: 9,
          itemStyle: { color: rose, shadowBlur: 10, shadowColor: rose },
          data: metrics.value.map((m) => (m.eventType === '违规' ? Number(m.gmv || 0) : null))
        }
      ]
    });
  }

  if (funnelRef.value) {
    const c = echarts.init(funnelRef.value);
    charts.push(c);
    const colors = [accent, accentT, gold, emerald];
    const data = funnelData.value.map((d, i) => ({ ...d, color: colors[i] }));
    c.setOption({
      tooltip: { trigger: 'item', backgroundColor: 'rgba(10,16,32,.94)', borderColor: 'rgba(255,255,255,.14)', textStyle: { color: '#e6edf7' } },
      series: [{
        type: 'funnel', left: 8, right: 8, top: 14, bottom: 14, minSize: '38%', gap: 4,
        label: { position: 'inside', color: 'rgba(10,16,32,.86)', fontSize: 10, fontWeight: 600, formatter: (p: any) => `${p.name} ${Number(p.value) >= 10000 ? (Number(p.value) / 10000).toFixed(1) + 'w' : p.value}` }, labelLine: { show: false },
        itemStyle: { borderWidth: 0 },
        data: data.map((d) => ({ name: d.name, value: d.value, itemStyle: { color: d.color } }))
      }]
    });
  }
}

function openDetail(kind: string, title: string, sub: string, rows: { k: string; v: string }[], actions: { label: string; path: string }[]) {
  detail.kind = kind;
  detail.title = title;
  detail.sub = sub;
  detail.rows = rows;
  detail.actions = availableActions(router, actions);
  detail.visible = true;
}

const sessionHasSlot = computed(() => !!room.value?.session?.scheduleId);
const fmtBound = (t: any) => (t ? String(t).slice(5, 16).replace('T', ' ') : '-');

/** 点开一条已审文案：全文 + 谁批准的 + 来自哪张上播申请单 */
function openMaterial(m: any) {
  openDetail('已审文案 · ' + (m.type || ''), `#${m.materialId} ${m.type || ''}`, String(m.content || ''), [
    { k: '审核状态', v: m.reviewStatus || '-' },
    { k: '当前版本', v: 'v' + (m.version ?? '-') },
    { k: '归属主播', v: m.ownerName || '未归属' },
    { k: '批准人', v: m.boundByName || '-' },
    { k: '绑定时间', v: fmtBound(m.boundAt) },
    { k: '来源流程单', v: m.requestId ? '#' + m.requestId : '-' }
  ], [
    { label: '看这条素材的审查过程', path: '/complianceCenter/workbench' },
    { label: '回到流程中心', path: '/mine/workflow' }
  ]);
}

function go(path: string) {  detail.visible = false;
  if (!path) return;
  if (!canOpen(router, path)) {
    ElMessage.warning('当前角色暂无该入口权限，请到对应角色的合规入口查看');
    return;
  }
  router.push(path);
}

function openKpi(k: any) {
  const avgOnline = Math.round(metrics.value.reduce((s, m) => s + Number(m.online || 0), 0) / Math.max(1, metrics.value.length));
  const map: Record<string, { sub: string; rows: { k: string; v: string }[]; actions: { label: string; path: string }[] }> = {
    实时在线: { sub: '当前分钟在线人数，来自本场分钟级数据。', rows: [{ k: '当前', v: `${last.value.online || 0} 人` }, { k: '峰值', v: `${session.value.peakOnline || 0} 人` }, { k: '均值', v: `${avgOnline} 人` }], actions: [] },
    累计观看: { sub: '从开播到当前进入过直播间的累计人数。', rows: [{ k: '累计观看', v: `${Number(last.value.viewers || 0).toLocaleString()} 人` }, { k: '平均进入率', v: `${avgEnter.value}%` }], actions: [] },
    成交金额: { sub: '本场累计成交金额（分钟级累加）。', rows: [{ k: '成交金额', v: `${money(last.value.gmv)} 元` }, { k: '平均点击率', v: `${avgClick.value}%` }], actions: [] },
    互动率: { sub: '互动率 =（评论 + 点赞）/ 实时在线，反映当前气氛。', rows: [{ k: '评论', v: `${last.value.comments || 0} 条` }, { k: '点赞', v: `${last.value.likes || 0} 次` }, { k: '互动率', v: `${interactionRate.value}%` }], actions: [] },
    违规命中: { sub: '本场分钟事件中标记为违规的次数。', rows: [{ k: '违规次数', v: `${violations.value.length} 次` }, { k: '最近一次', v: violations.value.length ? hhmm(violations.value[violations.value.length - 1].statTime) : '无' }], actions: [rectifyEntry()] },
    待处理预警: { sub: '本场分钟事件中标记为预警、尚未处置的条数。', rows: [{ k: '预警条数', v: `${warns.value.length} 条` }], actions: [{ label: '去预警中心', path: '/liveOps/alerts' }] },
    排品进度: { sub: '按讲解时长推算的本场排品进度。', rows: [{ k: '当前', v: `第 ${currentIdx.value + 1} 件` }, { k: '总数', v: `${plan.value.length} 件` }, { k: '当前商品', v: currentProduct.value.productName || '-' }], actions: [] },
    主播: { sub: '本场主播档案与合规分。', rows: [{ k: '主播', v: session.value.anchorName || '-' }, { k: '等级', v: session.value.anchorLevel || '-' }, { k: '品类', v: session.value.anchorCategory || '-' }], actions: [{ label: '查看主播', path: '/talent/anchors' }] }
  };
  const cfg = map[k.label];
  if (cfg) openDetail('本场指标', k.label, cfg.sub, cfg.rows, cfg.actions);
}

function openEvent(e: any) {
  const actions = e.type === '违规' ? [rectifyEntry()]
    : e.type === '预警' ? [{ label: '去预警中心', path: '/liveOps/alerts' }] : [];
  openDetail('直播事件 · ' + e.type, e.label, `${e.time} 发生在本场时间轴上。`, [
    { k: '时间', v: e.time },
    { k: '类型', v: e.type },
    { k: '说明', v: e.label },
    { k: '关联记录', v: e.refId ? String(e.refId) : '—' }
  ], actions);
}

function openAlert(a: any) {
  const entry = a.eventType === '违规'
    ? rectifyEntry()
    : { label: '去预警中心', path: '/liveOps/alerts' };
  openDetail('合规提醒 · ' + a.eventType, a.label, '本场实时命中的合规提醒，可当场处置或转整改。', [
    { k: '时间', v: a.time },
    { k: '类型', v: a.eventType },
    { k: '参与记录', v: a.refId ? String(a.refId) : '—' }
  ], [entry]);
}

function openProduct(p: any, i: number) {
  openDetail('排品', p.productName || '商品', `本场第 ${i + 1} 件，计划讲解 ${p.slotMinutes || 12} 分钟。`, [
    { k: '价格', v: `¥${p.price || 0}` },
    { k: '品类', v: p.category || '-' },
    { k: '风险', v: p.riskLevel || '低' },
    { k: '状态', v: i < currentIdx.value ? '已讲' : i === currentIdx.value ? '讲解中' : '待讲' },
    { k: '脚本', v: p.scriptText || '未配置' }
  ], []);
}

function openFunnel() {
  openDetail('转化漏斗', '本场转化估算', '按本场平均进入率、点击率与 8.2% 成交转化估算，仅用于场内节奏参考。',
    funnelData.value.map((d) => ({ k: d.name, v: Number(d.value).toLocaleString() })), []);
}

async function toggleFull() {
  if (!screenfull.isEnabled || !rootRef.value) return;
  await screenfull.toggle(rootRef.value);
}

const onFullChange = () => {
  isFull.value = screenfull.isFullscreen;
};
const onResize = () => charts.forEach((c) => c.resize());


onMounted(async () => {
  await loadSessions();
  await loadRoom();
  window.addEventListener('resize', onResize);
  if (screenfull.isEnabled) screenfull.on('change', onFullChange);
});
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize);
  if (screenfull.isEnabled) screenfull.off('change', onFullChange);
  charts.forEach((c) => c.dispose());
  charts = [];
});
</script>

<style scoped>
.room {
  --accent: var(--ops-accent, #22d3ee);
  --accent-t: var(--ops-accent-t, #67e8f9);
  --gold: var(--ops-gold, #f5b942);
  --rose: var(--ops-rose, #fb7185);
  --emerald: var(--ops-emerald, #34d399);
  min-height: calc(100vh - 84px);
  padding: 18px 20px 26px;
  background:
    radial-gradient(900px 420px at 8% -8%, color-mix(in srgb, var(--accent) 24%, transparent), transparent 62%),
    radial-gradient(760px 360px at 95% 0%, color-mix(in srgb, var(--gold) 12%, transparent), transparent 60%),
    linear-gradient(165deg, var(--ops-bg, #0b1020), var(--ops-bg2, #131a2e));
  color: var(--text);
}
.room:fullscreen { padding: 26px 30px; overflow: auto; }
.room-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; margin-bottom: 14px; }
.eyebrow { font-size: 10px; letter-spacing: .2em; color: var(--accent-t, #67e8f9); opacity: .85; }
.room-head h1 { margin: 4px 0 8px; font-size: 26px; }
.session { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
.session :deep(.el-select__wrapper) { background: var(--chip-bg); box-shadow: 0 0 0 1px var(--line-soft) inset; }
.session :deep(.el-select__selected-item) { color: var(--text); }
.live { font-size: 11px; padding: 3px 9px; border-radius: 999px; background: var(--chip-bg); color: var(--mut); }
.live.on { background: rgba(251,113,133,.16); color: var(--rose-t); box-shadow: 0 0 0 1px rgba(251,113,133,.35) inset; }
.live.on::before { content: ''; display: inline-block; width: 6px; height: 6px; border-radius: 50%; background: var(--rose); margin-right: 6px; animation: pulse 1.4s infinite; }
@keyframes pulse { 0%,100% { opacity: 1 } 50% { opacity: .25 } }
.meta { font-size: 11.5px; color: var(--mut); }
.rh-right { display: flex; align-items: center; gap: 14px; }
.clock { text-align: right; font-size: 11px; color: var(--mut); }
.clock b { display: block; font-size: 18px; color: var(--text); }
.ghost { display: inline-flex; align-items: center; gap: 6px; border: 1px solid var(--line-soft); background: var(--panel); color: var(--text); border-radius: 9px; padding: 7px 12px; font-size: 12px; cursor: pointer; transition: all .18s; }
.ghost:hover { background: var(--chip-bg); transform: translateY(1px); }

.kpis { display: grid; grid-template-columns: repeat(8, 1fr); gap: 10px; }
.kpi.clickable, .alert.clickable, .pl-item.clickable { cursor: pointer; }
.kpi { padding: 11px 13px; border-radius: 13px; background: var(--panel); border: 1px solid var(--line-soft); transition: transform .18s, box-shadow .18s, background .18s; }
.kpi:hover { transform: translateY(2px); box-shadow: var(--app-shadow-sm); background: var(--chip-bg); }
.k-label { font-size: 11.5px; color: var(--mut); }
.k-val { margin-top: 5px; font-size: 21px; font-weight: 700; color: var(--c); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.k-val small { font-size: 10.5px; color: var(--mut); margin-left: 3px; font-weight: 500; }
.k-foot { margin-top: 3px; font-size: 10.5px; color: var(--mut); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.body-grid { display: grid; grid-template-columns: 1fr 360px; gap: 12px; margin-top: 12px; }
.main-col, .side-col { display: flex; flex-direction: column; gap: 12px; min-width: 0; }
.panel { border-radius: 15px; padding: 13px 15px 11px; background: var(--panel); border: 1px solid var(--line-soft); transition: transform .18s, box-shadow .18s; min-width: 0; }
.panel:hover { transform: translateY(2px); box-shadow: var(--app-shadow-sm); }
.ph { display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 6px; gap: 10px; }
.ph .t { font-size: 14px; font-weight: 600; }
.ph .s { font-size: 10.5px; color: var(--mut); text-align: right; }
.chart { width: 100%; }
.chart.trend { height: 238px; }
.chart.funnel { height: 190px; }

.lanes { padding-top: 4px; }
.lane { display: flex; align-items: center; height: 30px; }
.lane-name { width: 42px; flex: 0 0 42px; font-size: 11px; }
.lane-track { position: relative; flex: 1; height: 8px; background: var(--chip-bg); border-radius: 4px; }
.ev { position: absolute; top: -4px; width: 10px; height: 16px; border-radius: 4px; transform: translateX(-5px); cursor: pointer; box-shadow: 0 0 8px currentColor; transition: transform .15s; }
.ev:hover { transform: translateX(-5px) scale(1.35); z-index: 2; }
.lane-axis { position: relative; height: 18px; margin-left: 42px; margin-top: 4px; }
.lane-axis span { position: absolute; font-size: 10px; color: var(--mut); transform: translateX(-50%); }

.plan { display: grid; grid-template-columns: 300px 1fr; gap: 14px; }
.plan-now { padding: 12px 14px; border-radius: 12px; background: linear-gradient(150deg, color-mix(in srgb, var(--accent) 18%, transparent), rgba(255,255,255,.03)); border: 1px solid color-mix(in srgb, var(--accent) 26%, transparent); }
.pn-tag { display: inline-block; font-size: 10px; padding: 2px 7px; border-radius: 6px; background: color-mix(in srgb, var(--accent) 22%, transparent); color: var(--accent-t, #67e8f9); }
.pn-name { margin-top: 7px; font-size: 15px; font-weight: 700; }
.pn-meta { display: flex; gap: 10px; margin-top: 5px; font-size: 11px; color: var(--mut); }
.pn-meta .risk.ok { color: var(--emerald, #34d399); }
.pn-meta .risk.mid { color: var(--gold); }
.pn-meta .risk.high { color: var(--rose); }
.pn-script { margin-top: 8px; font-size: 11.5px; color: var(--mut); line-height: 1.6; min-height: 36px; }
.pn-progress { margin-top: 9px; height: 6px; border-radius: 4px; background: var(--chip-bg); overflow: hidden; }
.pn-progress i { display: block; height: 100%; background: linear-gradient(90deg, var(--accent), var(--accent-t, #67e8f9)); transition: width .4s; }
.pn-foot { margin-top: 6px; font-size: 10.5px; color: var(--mut); }
.plan-list { max-height: 200px; overflow: auto; padding-right: 4px; }
.mats { display: flex; flex-direction: column; gap: 8px; max-height: 210px; overflow: auto; padding-right: 4px; }
.mat { padding: 9px 10px; border-radius: 10px; border: 1px solid var(--line-soft, rgba(148,163,184,.22)); background: rgba(148,163,184,.06); }
.mat:hover { border-color: var(--accent, #22d3ee); }
.mat-text { margin: 5px 0 4px; line-height: 1.5; color: var(--text, #e6edf7); }
.pl-item { display: grid; grid-template-columns: 32px 1fr 64px 56px; align-items: center; gap: 8px; padding: 6px 8px; border-radius: 8px; font-size: 12px; color: var(--mut); border-bottom: 1px dashed var(--line); }
.pl-item.now { background: color-mix(in srgb, var(--accent) 12%, transparent); color: var(--text); }
.pl-item.done { opacity: .5; }
.pl-item .seq { color: var(--mut); font-variant-numeric: tabular-nums; }
.pl-item .name { overflow: hidden; white-space: nowrap; text-overflow: ellipsis; }
.pl-item .price { color: var(--gold); text-align: right; }
.pl-item .st { font-size: 10.5px; text-align: right; color: var(--mut); }
.pl-item.now .st { color: var(--accent-t, #67e8f9); }

.alerts { display: flex; flex-direction: column; gap: 8px; }
.alert { padding: 9px 11px; border-radius: 10px; background: var(--panel); border-left: 3px solid var(--gold); transition: transform .16s, background .16s; }
.alert.bad { border-left-color: var(--rose); }
.alert:hover { transform: translateY(2px); background: var(--chip-bg); }
.a-top { display: flex; justify-content: space-between; font-size: 10.5px; color: var(--mut); }
.a-type { color: var(--gold); }
.alert.bad .a-type { color: var(--rose); }
.a-label { margin-top: 3px; font-size: 12.5px; }
.a-act { margin-top: 5px; font-size: 11px; color: var(--accent-t, #67e8f9); cursor: pointer; }
.a-act:hover { text-decoration: underline; }
.empty { font-size: 12px; color: var(--mut); padding: 10px 2px; }

.comments { max-height: 210px; overflow: auto; display: flex; flex-direction: column; gap: 7px; }
.cm { font-size: 12px; line-height: 1.45; color: var(--mut); }
.c-time { color: var(--mut); margin-right: 6px; font-variant-numeric: tabular-nums; }
.c-user { color: var(--accent-t, #67e8f9); margin-right: 6px; }
.c-text { color: var(--sub); }

@media (max-width: 1360px) {
  .kpis { grid-template-columns: repeat(4, 1fr); }
  .body-grid { grid-template-columns: 1fr; }
  .side-col { display: grid; grid-template-columns: 1fr 1fr; }
}
@media (max-width: 900px) {
  .kpis { grid-template-columns: repeat(2, 1fr); }
  .plan { grid-template-columns: 1fr; }
  .side-col { grid-template-columns: 1fr; }
}
</style>


<style>
.room-drawer { background: var(--panel) !important; z-index: 2001 !important; }
.room-drawer .el-drawer__body { padding: 0; background: var(--panel2); }
.room-drawer .dw { padding: 26px 24px; color: var(--text); font-family: inherit; }
.room-drawer .dw-kind { font-size: 10px; letter-spacing: .18em; color: var(--ops-accent-t, #67e8f9); opacity: .9; }
.room-drawer .dw h3 { margin: 8px 0 6px; font-size: 22px; }
.room-drawer .dw-sub { margin: 0 0 18px; font-size: 12.5px; line-height: 1.7; color: var(--mut); }
.room-drawer .dw-rows { border-top: 1px solid var(--line-soft); }
.room-drawer .dw-row { display: flex; justify-content: space-between; align-items: baseline; gap: 14px; padding: 10px 0; border-bottom: 1px dashed var(--line); font-size: 13px; }
.room-drawer .dw-row span { color: var(--mut); flex: 0 0 64px; }
.room-drawer .dw-row b { font-size: 14px; text-align: right; line-height: 1.5; }
.room-drawer .dw-actions { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 20px; }
.room-drawer .dw-actions button { border: 1px solid color-mix(in srgb, var(--ops-accent) 40%, transparent); background: color-mix(in srgb, var(--ops-accent) 14%, transparent); color: var(--ops-accent-t, #67e8f9); padding: 8px 14px; border-radius: 9px; font-size: 12.5px; cursor: pointer; transition: all .18s; }
.room-drawer .dw-actions button:hover { transform: translateY(1px); background: color-mix(in srgb, var(--ops-accent) 24%, transparent); }

</style>

<template>
  <div class="rk" v-loading="loading">
    <div class="rk-head">
      <div>
        <div class="eyebrow">PERFORMANCE RANK</div>
        <h1>绩效排行榜</h1>
        <p>五榜切换 · 名次爬升与全站均值对比 · 点主播看明细或进成长页。</p>
      </div>
      <div class="head-act">
        <span class="stamp">{{ scopeText }}</span>
        <button class="export" @click="exportCsv">导出榜单 ↓</button>
      </div>
    </div>

    <div class="tabs">
      <button v-for="m in metrics" :key="m.key" class="tab" :class="{ on: metric === m.key }" @click="switchMetric(m.key)">{{ m.label }}</button>
      <span class="sep"></span>
      <button class="tab small" :class="{ on: platform === '' }" @click="switchPlatform('')">全部平台</button>
      <button v-for="p in platforms" :key="p" class="tab small" :class="{ on: platform === p }" @click="switchPlatform(p)">{{ p }}</button>
    </div>

    <div class="podium" v-if="rankedRows.length">
      <div v-for="i in [1, 0, 2]" :key="i" class="pod" :class="'p' + (i + 1)" v-show="rankedRows[i]" @click="rankedRows[i] && openRow(rankedRows[i])">
        <template v-if="rankedRows[i]">
          <div class="pod-top">
            <i class="crown">{{ i === 0 ? '♛' : i === 1 ? '♕' : '♖' }}</i>
            <span class="pod-move" :data-d="moveDir(rankedRows[i])">{{ moveText(rankedRows[i]) }}</span>
          </div>
          <div class="pod-name">{{ rankedRows[i].name }}</div>
          <div class="pod-lv">{{ rankedRows[i].level }} · {{ rankedRows[i].platform }}</div>
          <div class="pod-val">{{ fmt(rankedRows[i].value) }}</div>
          <div class="pod-trend">
            <div class="pod-bars" :data-d="sparkTone(rankedRows[i])" :title="`最近 ${(rankedRows[i].recent || []).length} 场 GMV`">
              <i v-for="(v, k) in rankedRows[i].recent || []" :key="k" :style="{ height: barH(rankedRows[i], v) + '%' }" :class="{ last: k === (rankedRows[i].recent || []).length - 1 }"></i>
            </div>
            <span v-if="(rankedRows[i].recent || []).length > 1">近 {{ rankedRows[i].recent.length }} 场</span>
          </div>
          <div class="pod-foot">
            <span>场均 {{ avgText(rankedRows[i]) }}</span>
            <span :data-d="deltaDir(rankedRows[i])">{{ deltaText(rankedRows[i]) }}</span>
          </div>
          <div class="pod-base"><b>{{ i + 1 }}</b></div>
        </template>
      </div>
    </div>

    <div class="sprint" v-if="sprinters.length">
      <span class="sp-tag">最近一场冲刺</span>
      <button v-for="r in sprinters" :key="r.anchorId" class="sp-chip" @click="openRow(r)">
        <b>{{ r.name }}</b>
        <i>▲ {{ r.delta.toFixed(1) }}%</i>
        <svg viewBox="0 0 44 14" preserveAspectRatio="none">
          <path :d="sparkSmall(r)" fill="none" stroke="currentColor" stroke-width="1.3" />
        </svg>
      </button>
      <span class="sp-tail">按最近一场 vs 上一场环比</span>
    </div>

    <div class="duo" v-if="rankedRows.length">
      <div class="panel p-slope">
        <div class="ph"><span class="t">GMV 名次爬升</span><span class="s">上一场 → 最近一场 · 点行看明细</span></div>
        <div class="p-body">
          <slope-chart :rows="slopeRows" rank :limit="8" from-label="上一场名次" to-label="最近一场名次" @select="onSlope" />
        </div>
        <div class="ph-note">
          <span class="lg up">↑ 爬升 {{ climbStats.up }}</span>
          <span class="lg down">↓ 下滑 {{ climbStats.down }}</span>
          <span class="lg flat">— 持稳 {{ climbStats.flat }}</span>
          <span class="lg flat" v-if="climbStats.none">· 首场 {{ climbStats.none }}</span>
        </div>
      </div>

      <div class="panel p-db">
        <div class="ph"><span class="t">{{ metricLabel }} · 个体 vs 全站均值</span><span class="s">灰点 = 全站均值 · 点行看明细</span></div>
        <div class="p-body">
          <dumbbell-chart :rows="benchRows" :formatter="fmtShort" :diff-formatter="fmtDiff" delta-mode="diff" prev-label="全站均值" @select="onBench" />
        </div>
        <div class="ph-note">
          全站均值 <b>{{ fmtShort(avgValue) }}</b> · 高于均值 {{ aboveCount }} 人 · 低于 {{ rankedRows.length - aboveCount }} 人
        </div>
      </div>
    </div>

    <div class="list-panel" v-if="rankedRows.length">
      <div class="list-head">
        <span>名次</span><span>主播</span><span>品类 · 平台</span><span>相对全站均值</span><span class="ta-r">当前值</span><span class="ta-r">环比</span>
      </div>
      <div class="list">
        <div v-for="r in rankedRows.slice(3)" :key="r.anchorId" class="row" @click="openRow(r)">
          <span class="r-no">{{ r.rank }}</span>
          <span class="r-name">{{ r.name }}<i class="r-lv" :data-lv="r.level">{{ r.level }}</i></span>
          <span class="r-cat">{{ r.category }} · {{ r.platform }}</span>
          <span class="r-bar">
            <i :style="{ width: barPct(r) + '%' }"></i>
            <em v-if="avgValue > 0 && metric !== 'progress'" :style="{ left: barPct({ value: avgValue }) + '%' }"></em>
          </span>
          <b class="r-val">{{ fmt(r.value) }}</b>
          <span class="r-delta" :data-d="deltaDir(r)">{{ deltaText(r) }}</span>
        </div>
      </div>
      <div class="list-foot">
        条宽 = 当前指标相对榜首 · 竖线 = 全站均值 · 环比口径：最近一场 vs 上一场（合规分榜不计算环比）
      </div>
    </div>
    <div v-if="!rankedRows.length" class="empty">该平台暂无可计入榜单的主播</div>

    <el-drawer v-model="detail.visible" :with-header="false" size="390px" class="rk-drawer" append-to-body>
      <div class="dw">
        <div class="dw-kind">主播绩效</div>
        <h3>{{ detail.title }}</h3>
        <p class="dw-sub">{{ detail.sub }}</p>
        <div class="dw-spark" v-if="detail.recent.length > 1">
          <div class="dw-spark-h">最近 {{ detail.recent.length }} 场 GMV</div>
          <svg viewBox="0 0 220 48" preserveAspectRatio="none">
            <path :d="bigSpark" fill="none" stroke="var(--accent)" stroke-width="2" stroke-linejoin="round" stroke-linecap="round" />
          </svg>
          <div class="dw-spark-l"><span>{{ fmtGmv(detail.recent[0]) }}</span><span>最近 {{ fmtGmv(detail.recent[detail.recent.length - 1]) }}</span></div>
        </div>
        <div class="dw-rows">
          <div v-for="row in detail.rows" :key="row.k" class="dw-row"><span>{{ row.k }}</span><b>{{ row.v }}</b></div>
        </div>
        <div class="dw-actions">
          <button @click="goGrowth">去成长页 →</button>
          <button @click="goRoom">看最近一场 →</button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/utils/request';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import { ElMessage } from 'element-plus';
import SlopeChart from '@/views/business/components/viz/SlopeChart.vue';
import DumbbellChart from '@/views/business/components/viz/DumbbellChart.vue';
import { sparklinePath } from '@/views/business/components/viz/chartKit';

const router = useRouter();
const loading = ref(false);
const metric = ref('gmv');
const platform = ref('');
const rows = ref<any[]>([]);
const platforms = ref<string[]>([]);
const detail = reactive({ visible: false, title: '', sub: '', rows: [] as any[], anchorId: 0, recent: [] as number[] });
useOverlayDismiss(detail);

const metrics = [
  { key: 'gmv', label: 'GMV' },
  { key: 'sessions', label: '场次' },
  { key: 'hours', label: '时长' },
  { key: 'compliance', label: '合规分' },
  { key: 'progress', label: '进步最快' }
];
const metricLabel = computed(() => metrics.find((m) => m.key === metric.value)?.label || '');
/** 无场次主播不计入产出类榜单（合规分看资质，保留全员） */
const rankedRows = computed(() => (metric.value === 'compliance' ? rows.value : rows.value.filter((r) => Number(r.sessions) > 0)));
const scopeText = computed(() => {
  const idle = rows.value.length - rankedRows.value.length;
  return idle > 0 ? `计入榜单 ${rankedRows.value.length} 位 · 暂无场次 ${idle} 位` : `当前 ${rankedRows.value.length} 位签约主播`;
});

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/rank', method: 'get', params: { metric: metric.value, platform: platform.value } });
    rows.value = res.data?.rows || [];
    platforms.value = res.data?.platforms || [];
  } finally {
    loading.value = false;
  }
}
function switchMetric(k: string) { metric.value = k; load(); }
function switchPlatform(p: string) { platform.value = p; load(); }

function fmt(v: number) {
  if (metric.value === 'gmv') return v >= 10000 ? (v / 10000).toFixed(1) + '万' : String(Math.round(v));
  if (metric.value === 'sessions') return Math.round(v) + ' 场';
  if (metric.value === 'hours') return v.toFixed(1) + ' h';
  if (metric.value === 'compliance') return Math.round(v) + ' 分';
  return (v > 0 ? '+' : '') + v.toFixed(1) + '%';
}
function fmtShort(v: number) {
  if (metric.value === 'gmv') return v >= 10000 ? (v / 10000).toFixed(1) + '万' : String(Math.round(v));
  if (metric.value === 'hours') return v.toFixed(1);
  if (metric.value === 'compliance') return String(Math.round(v));
  if (metric.value === 'progress') return (v > 0 ? '+' : '') + v.toFixed(1) + '%';
  return String(Math.round(v));
}
const fmtGmv = (v: number) => (v >= 10000 ? (v / 10000).toFixed(1) + '万' : Math.round(v).toLocaleString());
function fmtDiff(v: number) {
  const a = Math.abs(v);
  let body: string;
  if (metric.value === 'gmv') body = a >= 10000 ? (a / 10000).toFixed(1) + '万' : String(Math.round(a));
  else if (metric.value === 'hours') body = a.toFixed(1) + ' h';
  else if (metric.value === 'compliance') body = Math.round(a) + ' 分';
  else if (metric.value === 'progress') body = a.toFixed(1) + '%';
  else body = Math.round(a) + ' 场';
  return (v > 0 ? '+' : v < 0 ? '-' : '') + body;
}

function deltaDir(r: any) {
  if (!r.hasDelta) return 'flat';
  return r.delta > 0 ? 'up' : r.delta < 0 ? 'down' : 'flat';
}
function deltaText(r: any) {
  if (!Number(r.sessions)) return '无场次';
  if (!r.hasDelta) return '— 首场';
  if (r.delta === 0) return '→ 持平';
  return (r.delta > 0 ? '▲ +' : '▼ ') + r.delta.toFixed(1) + '%';
}
function moveDir(r: any) {
  if (!r.prevRank || !r.lastRank) return 'new';
  const d = r.prevRank - r.lastRank;
  return d > 0 ? 'up' : d < 0 ? 'down' : 'flat';
}
function moveText(r: any) {
  if (!r.prevRank || !r.lastRank) return '新晋';
  const d = r.prevRank - r.lastRank;
  return d === 0 ? '持稳' : d > 0 ? '↑ ' + d : '↓ ' + Math.abs(d);
}
function sparkTone(r: any) {
  const rec = r.recent || [];
  if (rec.length < 2) return 'flat';
  return rec[rec.length - 1] >= rec[0] ? 'up' : 'down';
}
function barH(r: any, v: number) {
  const max = Math.max(1, ...(r.recent || []));
  return Math.max(10, Math.round((Number(v) / max) * 100));
}
const sparkSmall = (r: any) => sparklinePath((r.recent || []).slice(-4), 44, 14);
const bigSpark = computed(() => sparklinePath(detail.recent, 220, 48));
const avgText = (r: any) => fmtGmv(r.gmv / Math.max(1, r.sessions));
function barPct(r: any) {
  const max = Math.max(...rankedRows.value.map((x) => Math.abs(x.value)), 1);
  return Math.max(3, Math.round(Math.abs(r.value) * 100 / max));
}

const slopeRows = computed(() =>
  rankedRows.value
    .filter((r) => r.prevRank > 0 && r.lastRank > 0)
    .slice()
    .sort((a, b) => a.lastRank - b.lastRank)
    .slice(0, 8)
    .map((r) => ({ name: r.name, prev: r.prevRank, current: r.lastRank }))
);
const climbStats = computed(() => {
  const s = { up: 0, down: 0, flat: 0, none: 0 };
  rows.value
    .filter((r) => Number(r.sessions) > 0)
    .forEach((r) => {
      if (!r.prevRank || !r.lastRank) s.none++;
      else if (r.prevRank > r.lastRank) s.up++;
      else if (r.prevRank < r.lastRank) s.down++;
      else s.flat++;
    });
  return s;
});

const avgValue = computed(() => {
  if (!rankedRows.value.length) return 0;
  return rankedRows.value.reduce((s, r) => s + Number(r.value || 0), 0) / rankedRows.value.length;
});
const aboveCount = computed(() => rankedRows.value.filter((r) => Number(r.value) >= avgValue.value).length);
const benchRows = computed(() => rankedRows.value.slice(0, 9).map((r) => ({ name: r.name, prev: avgValue.value, current: Number(r.value) })));

const sprinters = computed(() =>
  rankedRows.value.filter((r) => r.hasDelta && r.delta > 0).slice().sort((a, b) => b.delta - a.delta).slice(0, 5)
);

function onSlope(row: any) {
  const hit = rows.value.find((r) => r.name === row.name);
  if (hit) openRow(hit);
}
function onBench(row: any) {
  const hit = rows.value.find((r) => r.name === row.name);
  if (hit) openRow(hit);
}

function openRow(r: any) {
  Object.assign(detail, {
    visible: true, anchorId: r.anchorId, title: `${r.name} · 第 ${r.rank} 名`,
    sub: `${r.level} · ${r.category} · ${r.platform}。当前榜单：${metricLabel.value}。`,
    recent: r.recent || [],
    rows: [
      { k: '当前值', v: fmt(r.value) },
      { k: '环比', v: deltaText(r) },
      { k: '上期名次', v: r.prevRank ? '#' + r.prevRank : '首场' },
      { k: '最近一场名次', v: r.lastRank ? '#' + r.lastRank : '—' },
      { k: '累计GMV', v: fmtGmv(r.gmv) },
      { k: '场次 / 场均', v: `${r.sessions} 场 · ${fmtGmv(r.gmv / Math.max(1, r.sessions))}` },
      { k: '时长', v: r.hours + ' h' },
      { k: '合规分', v: String(r.riskScore) },
      { k: '最近一场', v: fmtGmv(r.lastGmv) },
      { k: '上一场', v: r.prevGmv ? fmtGmv(r.prevGmv) : '无' }
    ]
  });
}
function goGrowth() {
  detail.visible = false;
  router.push({ path: '/talent/growth', query: { anchorId: detail.anchorId } });
}
async function goRoom() {
  detail.visible = false;
  const res: any = await request({ url: '/business/live/sessions', method: 'get' });
  const mine = (res.data || []).filter((s: any) => s.anchorId === detail.anchorId);
  const last = mine[mine.length - 1];
  router.push({ path: '/liveOps/room', query: last ? { sessionId: last.sessionId } : {} });
}

function exportCsv() {
  const head = ['排名', '主播', '等级', '品类', '平台', metricLabel.value, '环比%', '累计GMV', '场次', '合规分'];
  const lines = rankedRows.value.map((r) => [r.rank, r.name, r.level, r.category, r.platform, r.value, r.hasDelta ? r.delta : '', r.gmv, r.sessions, r.riskScore].join(','));
  const blob = new Blob(['\ufeff' + [head.join(','), ...lines].join('\n')], { type: 'text/csv' });
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob);
  a.download = `绩效排行榜-${metricLabel.value}.csv`;
  a.click();
  URL.revokeObjectURL(a.href);
  ElMessage.success('榜单已导出');
}

onMounted(load);
</script>

<style scoped>
.rk {
  min-height: calc(100vh - 84px);
  padding: 18px 20px 26px;
  color: var(--text);
  background:
    radial-gradient(900px 420px at 12% -8%, color-mix(in srgb, var(--gold) 9%, transparent), transparent 62%),
    radial-gradient(760px 360px at 92% 0%, color-mix(in srgb, var(--accent) 10%, transparent), transparent 60%),
    var(--bg);
}
.rk-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; margin-bottom: 12px; flex-wrap: wrap; }
.eyebrow { font-size: 10px; letter-spacing: .2em; color: var(--accent-t); opacity: .85; }
.rk-head h1 { margin: 4px 0; font-size: 26px; }
.rk-head p { margin: 0; font-size: 12.5px; color: var(--mut); }
.head-act { display: flex; align-items: center; gap: 10px; }
.stamp { font-size: 11px; color: var(--faint); }
.export { border: 1px solid var(--a40); background: var(--a10); color: var(--accent-t); padding: 8px 14px; border-radius: 9px; font-size: 12.5px; cursor: pointer; }
.export:hover { background: var(--a25); }

.tabs { display: flex; gap: 8px; flex-wrap: wrap; align-items: center; margin-bottom: 14px; }
.tab { padding: 7px 16px; border-radius: 999px; border: 1px solid var(--line-soft); background: var(--chip-bg); color: var(--sub); font-size: 12.5px; cursor: pointer; transition: background .15s; }
.tab:hover { background: var(--side-hover); }
.tab.on { border-color: var(--accent); background: var(--a10); color: var(--accent-t); font-weight: 600; }
.tab.small { padding: 5px 12px; font-size: 11.5px; }
.sep { width: 1px; height: 18px; background: var(--line-soft); margin: 0 4px; }

.podium { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 12px; align-items: end; margin-bottom: 12px; }
.pod { min-width: 0; border-radius: 15px; padding: 14px 14px 0; text-align: center; background: var(--panel); border: 1px solid var(--line-soft); cursor: pointer; transition: transform .18s, box-shadow .18s; overflow: hidden; position: relative; }
.pod::after { content: ''; position: absolute; inset: 0 0 auto; height: 2px; background: linear-gradient(90deg, transparent, var(--accent), transparent); opacity: .5; }
.pod:hover { transform: translateY(2px); box-shadow: 0 10px 26px rgba(2, 6, 23, .18); }
.pod.p1 { border-color: color-mix(in srgb, var(--gold) 55%, transparent); background: linear-gradient(180deg, color-mix(in srgb, var(--gold) 10%, var(--panel)), var(--panel)); }
.pod.p1::after { background: linear-gradient(90deg, transparent, var(--gold), transparent); opacity: .9; height: 3px; }
.pod-top { display: flex; justify-content: space-between; align-items: center; }
.crown { font-style: normal; font-size: 21px; color: var(--gold); line-height: 1; }
.pod.p2 .crown { color: var(--mut); }
.pod.p3 .crown { color: var(--orange); }
.pod-move { font-size: 10.5px; padding: 2px 8px; border-radius: 999px; background: var(--chip-bg); color: var(--faint); }
.pod-move[data-d='up'] { color: var(--emerald); background: color-mix(in srgb, var(--emerald) 12%, transparent); }
.pod-move[data-d='down'] { color: var(--rose); background: color-mix(in srgb, var(--rose) 12%, transparent); }
.pod-name { font-size: 17px; font-weight: 700; margin-top: 6px; }
.pod-lv { font-size: 11px; color: var(--mut); margin: 2px 0 6px; }
.pod-val { font-size: 24px; font-weight: 800; color: var(--accent-t); font-variant-numeric: tabular-nums; }
.pod.p1 .pod-val { color: var(--gold); }
.pod-trend { display: flex; align-items: flex-end; justify-content: center; gap: 9px; margin: 8px 0 4px; }
.pod-trend > span { font-size: 9.5px; color: var(--faint); line-height: 1; padding-bottom: 1px; }
.pod-bars { display: flex; align-items: flex-end; justify-content: center; gap: 4px; height: 22px; color: var(--emerald); }
.pod-bars i { width: 14px; flex: 0 0 14px; min-height: 3px; background: currentColor; opacity: .38; border-radius: 2px 2px 0 0; }
.pod-bars i.last { opacity: 1; }
.pod-bars[data-d='down'] { color: var(--rose); }
.pod-bars[data-d='flat'] { color: var(--faint); }
.pod-foot { display: flex; justify-content: space-between; gap: 6px; font-size: 10.5px; color: var(--faint); padding-bottom: 10px; }
.pod-foot span[data-d='up'] { color: var(--emerald); }
.pod-foot span[data-d='down'] { color: var(--rose); }
.pod-base { margin: 0 -14px; padding: 7px 0; background: var(--chip-bg); font-size: 12px; color: var(--mut); }
.pod.p1 .pod-base { padding: 12px 0; background: color-mix(in srgb, var(--gold) 16%, transparent); }
.pod.p1 .pod-base b { font-size: 16px; color: var(--gold); }
.pod.p2 .pod-base { padding: 9px 0; }

.sprint { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; padding: 9px 12px; margin-bottom: 12px; border-radius: 12px; border: 1px dashed var(--line-soft); background: color-mix(in srgb, var(--accent) 4%, var(--panel)); }
.sp-tag { font-size: 11px; letter-spacing: .08em; color: var(--accent-t); padding-right: 8px; border-right: 1px solid var(--line-soft); }
.sp-chip { display: inline-flex; align-items: center; gap: 6px; padding: 4px 10px; border-radius: 999px; border: 1px solid var(--line-soft); background: var(--panel); color: var(--text); font-size: 11.5px; cursor: pointer; }
.sp-chip:hover { border-color: var(--accent); }
.sp-chip b { font-weight: 600; }
.sp-chip i { font-style: normal; color: var(--emerald); font-variant-numeric: tabular-nums; }
.sp-chip svg { width: 44px; height: 14px; color: var(--emerald); opacity: .8; }
.sp-tail { margin-left: auto; font-size: 10.5px; color: var(--faint); }

.duo { display: grid; grid-template-columns: minmax(0, 5fr) minmax(0, 7fr); gap: 12px; margin-bottom: 12px; }
.panel { min-width: 0; border-radius: 14px; border: 1px solid var(--line-soft); background: var(--panel); padding: 13px 16px 11px; display: flex; flex-direction: column; }
.ph { display: flex; justify-content: space-between; align-items: baseline; gap: 8px; margin-bottom: 8px; }
.ph .t { font-size: 14px; font-weight: 700; }
.ph .s { font-size: 10.5px; color: var(--faint); }
.p-body { flex: 1; min-height: 196px; display: flex; align-items: stretch; }
.p-body > * { width: 100%; }
.ph-note { margin-top: 8px; font-size: 10.5px; color: var(--faint); display: flex; gap: 12px; flex-wrap: wrap; }
.ph-note b { color: var(--text); }
.lg.up { color: var(--emerald); }
.lg.down { color: var(--rose); }

.list-panel { border-radius: 14px; border: 1px solid var(--line-soft); background: var(--panel); padding: 8px 10px 10px; }
.list-head { display: grid; grid-template-columns: 38px 150px 170px minmax(0, 1fr) 96px 96px; gap: 10px; padding: 6px 12px; font-size: 10.5px; letter-spacing: .06em; color: var(--faint); border-bottom: 1px solid var(--line-soft); }
.ta-r { text-align: right; }
.list { display: flex; flex-direction: column; gap: 6px; padding-top: 6px; }
.row { display: grid; grid-template-columns: 38px 150px 170px minmax(0, 1fr) 96px 96px; gap: 10px; align-items: center; padding: 9px 12px; border-radius: 10px; background: var(--panel2); border: 1px solid transparent; cursor: pointer; transition: background .15s, border-color .15s; }
.row:hover { border-color: var(--line-soft); background: color-mix(in srgb, var(--accent) 6%, var(--panel2)); }
.r-no { font-size: 14px; font-weight: 700; color: var(--faint); font-variant-numeric: tabular-nums; }
.r-name { font-size: 13px; color: var(--text); display: flex; align-items: center; gap: 7px; min-width: 0; }
.r-lv { font-style: normal; font-size: 10px; padding: 1px 7px; border-radius: 999px; background: var(--chip-bg); color: var(--mut); }
.r-lv[data-lv='金牌'] { background: var(--gold-bg); color: var(--gold); }
.r-cat { font-size: 11px; color: var(--mut); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.r-bar { position: relative; height: 7px; border-radius: 999px; background: var(--input-bg); overflow: visible; }
.r-bar i { display: block; height: 100%; border-radius: 999px; background: linear-gradient(90deg, var(--a40), var(--accent)); }
.r-bar em { position: absolute; top: -3px; width: 2px; height: 13px; border-radius: 1px; background: var(--faint); transform: translateX(-1px); opacity: .8; }
.r-val { font-size: 13.5px; text-align: right; color: var(--accent-t); font-variant-numeric: tabular-nums; }
.r-delta { font-size: 11px; text-align: right; color: var(--faint); font-variant-numeric: tabular-nums; }
.r-delta[data-d='up'] { color: var(--emerald); }
.r-delta[data-d='down'] { color: var(--rose); }
.list-foot { margin-top: 8px; padding: 0 12px; font-size: 10.5px; color: var(--faint); }
.empty { text-align: center; padding: 40px 0; color: var(--faint); font-size: 13px; }

@media (max-width: 1280px) {
  .list-head, .row { grid-template-columns: 32px 132px minmax(0, 1fr) 84px 84px; }
  .r-cat { display: none; }
  .list-head span:nth-child(3) { display: none; }
}
@media (max-width: 1100px) {
  .duo { grid-template-columns: minmax(0, 1fr); }
}
</style>

<style>
.rk-drawer { background: var(--panel) !important; z-index: 2001 !important; }
.rk-drawer .el-drawer__body { padding: 0; background: var(--panel2); }
.rk-drawer .dw { padding: 26px 24px; color: var(--text); }
.rk-drawer .dw-kind { font-size: 10px; letter-spacing: .18em; color: var(--accent-t); }
.rk-drawer .dw h3 { margin: 8px 0 6px; font-size: 21px; }
.rk-drawer .dw-sub { margin: 0 0 14px; font-size: 12.5px; line-height: 1.7; color: var(--mut); }
.rk-drawer .dw-spark { margin-bottom: 14px; padding: 10px 12px; border-radius: 10px; background: var(--chip-bg); }
.rk-drawer .dw-spark-h { font-size: 10.5px; color: var(--faint); margin-bottom: 4px; }
.rk-drawer .dw-spark svg { width: 100%; height: 48px; display: block; }
.rk-drawer .dw-spark-l { display: flex; justify-content: space-between; font-size: 10.5px; color: var(--mut); margin-top: 2px; }
.rk-drawer .dw-rows { border-top: 1px solid var(--line-soft); }
.rk-drawer .dw-row { display: flex; justify-content: space-between; gap: 14px; padding: 9px 0; border-bottom: 1px dashed var(--line-soft); font-size: 13px; }
.rk-drawer .dw-row span { color: var(--mut); flex: 0 0 84px; }
.rk-drawer .dw-row b { text-align: right; font-variant-numeric: tabular-nums; }
.rk-drawer .dw-actions { display: flex; gap: 10px; margin-top: 20px; flex-wrap: wrap; }
.rk-drawer .dw-actions button { border: 1px solid var(--a40); background: var(--a10); color: var(--accent-t); padding: 8px 14px; border-radius: 9px; font-size: 12.5px; cursor: pointer; }
</style>

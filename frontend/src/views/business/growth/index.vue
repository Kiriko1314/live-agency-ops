<template>
  <div class="gr" v-loading="loading">
    <div class="gr-head">
      <div>
        <div class="eyebrow">TALENT GROWTH</div>
        <h1>主播成长</h1>
        <p>等级进度、能力雷达、勋章墙与培训路径，一个主播一张成长档案。</p>
      </div>
      <div class="stamp">经验口径：GMV/2000 + 场次×25 + 培训×15 + 合规分/2</div>
    </div>

    <div class="chips">
      <button v-for="a in anchors" :key="a.anchorId" class="chip" :class="{ on: a.anchorId === current }" @click="pick(a.anchorId)">
        <span class="c-name">{{ a.name }}</span>
        <i class="c-lv" :data-lv="a.level">{{ a.level }}</i>
        <span class="c-exp">{{ a.exp }} exp</span>
      </button>
    </div>

    <div class="grid" v-if="data.anchor">
      <div class="panel p-level">
        <div class="ph"><span class="t">等级进度</span><span class="s">点查看晋升条件</span></div>
        <div class="lv-big" :data-lv="data.anchor.level">{{ data.anchor.level }}</div>
        <div class="lv-name">{{ data.anchor.name }} · {{ data.anchor.category }} · {{ data.anchor.platform }}</div>
        <div class="lv-exp"><b>{{ li.exp }}</b> exp <span v-if="li.nextLevel">/ 距{{ li.nextLevel }} {{ li.nextThreshold }}</span><span v-else>已达最高等级</span></div>
        <div class="bar"><i :style="{ width: li.pct + '%' }"></i></div>
        <div class="lv-stats">
          <div><b>{{ st.sessions }}</b><span>场次</span></div>
          <div><b>{{ wan(st.gmv) }}</b><span>GMV</span></div>
          <div><b>{{ wan(st.maxGmv) }}</b><span>最高单场</span></div>
          <div><b>{{ st.recentViolations }}</b><span>近30天违规</span></div>
        </div>
        <div class="spark" v-if="recent.length > 1">
          <div class="spark-head"><span>近 {{ recent.length }} 场 GMV 走势</span><b>{{ wan(recent[recent.length - 1]) }}</b></div>
          <svg viewBox="0 0 200 40" preserveAspectRatio="none">
            <path d="M0 38 H200" class="spark-base" />
            <path :d="sparkPath" fill="none" stroke="var(--accent)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
          <div class="spark-l"><span>{{ wan(recent[0]) }}</span><span>{{ wan(recent[recent.length - 1]) }}</span></div>
        </div>
        <button class="act" @click="openPromo">查看晋升条件 →</button>
      </div>

      <div class="panel p-radar">
        <div class="ph"><span class="t">能力雷达</span><span class="s">{{ data.hasLive ? '按直播数据计算' : '无场次按类目基线' }}</span></div>
        <div ref="radarRef" class="chart radar"></div>
      </div>

      <div class="panel p-medal">
        <div class="ph"><span class="t">勋章墙</span><span class="s">{{ earnedCount }} / {{ (data.medals || []).length }} 已点亮</span></div>
        <div class="medals">
          <div v-for="m in data.medals" :key="m.name" class="medal" :class="{ on: m.earned }" @click="openMedal(m)">
            <i class="m-ico">{{ m.earned ? '★' : '☆' }}</i>
            <span class="m-name">{{ m.name }}</span>
          </div>
        </div>
        <div class="medal-note" v-if="nextMedal">距离下一枚：<b>{{ nextMedal.name }}</b> · {{ nextMedal.desc }}</div>
        <div class="medal-note" v-else>全部勋章已点亮，保持即可</div>
      </div>

      <div class="panel p-path">
        <div class="ph"><span class="t">培训路径</span><span class="s">必修须全部合格方可晋升 · 点课程看明细</span></div>
        <div class="path">
          <div v-for="c in data.path" :key="c.courseId" class="course" @click="openCourse(c)">
            <i class="t-type" :class="{ req: c.type === '必修' }">{{ c.type }}</i>
            <div class="t-main">
              <span class="t-title">{{ c.title }}</span>
              <span class="t-meta">{{ c.durationMin }} 分钟 · 合格线 {{ c.passScore }} 分</span>
            </div>
            <span class="t-status" :data-s="c.status">{{ c.status }}<template v-if="c.score != null"> · {{ c.score }}分</template></span>
            <button v-if="canEdit && c.status === '未报名'" class="mini" @click.stop="enroll(c)">报名</button>
            <button v-else-if="canEdit && c.status !== '已完成'" class="mini gold" @click.stop="openExam(c)">记录考核</button>
            <span v-else class="t-result" :data-r="c.result">{{ c.result }}</span>
          </div>
        </div>
      </div>
    </div>

    <el-drawer v-model="detail.visible" :with-header="false" size="390px" class="gr-drawer" append-to-body>
      <div class="dw">
        <div class="dw-kind">{{ detail.kind }}</div>
        <h3>{{ detail.title }}</h3>
        <p class="dw-sub">{{ detail.sub }}</p>
        <div class="dw-rows">
          <div v-for="row in detail.rows" :key="row.k" class="dw-row"><span>{{ row.k }}</span><b :class="{ ok: row.ok === true, bad: row.ok === false }">{{ row.v }}</b></div>
        </div>
        <div class="dw-actions">
          <button v-for="a in detail.actions" :key="a.label" @click="doAction(a)">{{ a.label }} →</button>
        </div>
      </div>
    </el-drawer>

    <el-dialog v-model="exam.visible" title="记录考核分数" width="360px" class="gr-dialog" append-to-body>
      <p class="ex-tip">{{ exam.title }} · 合格线 {{ exam.passScore }} 分</p>
      <el-input-number v-model="exam.score" :min="0" :max="100" style="width: 100%" />
      <template #footer>
        <el-button @click="exam.visible = false">取消</el-button>
        <el-button type="primary" @click="submitExam">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue';
import { useRoute } from 'vue-router';
import * as echarts from 'echarts';
import request from '@/utils/request';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import { sparklinePath } from '@/views/business/components/viz/chartKit';
import { ElMessage } from 'element-plus';
import { checkPermi } from '@/utils/permission';

const canEdit = checkPermi(['business:growth:edit']);

const route = useRoute();
const loading = ref(false);
const anchors = ref<any[]>([]);
const allSessions = ref<any[]>([]);
const current = ref<number>(0);
const data = ref<any>({});
const li = computed(() => data.value.levelInfo || {});
const st = computed(() => data.value.stats || {});
const earnedCount = computed(() => (data.value.medals || []).filter((m: any) => m.earned).length);
const nextMedal = computed(() => (data.value.medals || []).find((m: any) => !m.earned) || null);
const detail = reactive({ visible: false, kind: '', title: '', sub: '', rows: [] as any[], actions: [] as any[] });
useOverlayDismiss(detail);
const exam = reactive({ visible: false, trainingId: 0, title: '', passScore: 60, score: 80 });

const radarRef = ref<HTMLElement>();
let chart: echarts.ECharts | null = null;

const recent = computed(() => {
  const list = allSessions.value
    .filter((x: any) => Number(x.anchorId) === Number(current.value) && x.startTime)
    .sort((a: any, b: any) => String(a.startTime).localeCompare(String(b.startTime)));
  return list.slice(-6).map((x: any) => Number(x.gmv || 0));
});
const sparkPath = computed(() => sparklinePath(recent.value, 200, 40));

const cssVar = (n: string, fb: string) => getComputedStyle(document.documentElement).getPropertyValue(n).trim() || fb;
const wan = (v: number) => (v >= 10000 ? (v / 10000).toFixed(1) + '万' : String(Math.round(v || 0)));

async function loadAnchors() {
  const [res, ses]: any[] = await Promise.all([
    request({ url: '/business/growth/anchors', method: 'get' }),
    request({ url: '/business/live/sessions', method: 'get' })
  ]);
  anchors.value = res.data || [];
  allSessions.value = ses.data || [];
  const q = Number(route.query.anchorId || 0);
  const first = q && anchors.value.some((a) => a.anchorId === q) ? q : anchors.value[0]?.anchorId;
  if (first) await pick(first);
}

async function pick(id: number) {
  current.value = id;
  loading.value = true;
  try {
    const res: any = await request({ url: `/business/growth/${id}`, method: 'get' });
    data.value = res.data || {};
    await nextTick();
    renderRadar();
  } finally {
    loading.value = false;
  }
}

function renderRadar() {
  if (!radarRef.value) return;
  chart?.dispose();
  chart = echarts.init(radarRef.value);
  const radar = data.value.radar || {};
  const keys = Object.keys(radar);
  const accent = cssVar('--accent', '#22d3ee');
  const accentT = cssVar('--accent-t', '#67e8f9');
  const mut = cssVar('--mut', '#94a3b8');
  const line = cssVar('--line-soft', 'rgba(148,163,184,.2)');
  chart.setOption({
    tooltip: { backgroundColor: 'rgba(10,16,32,.94)', borderColor: 'rgba(255,255,255,.14)', textStyle: { color: '#e6edf7' } },
    radar: {
      indicator: keys.map((k) => ({ name: k, max: 100 })),
      radius: '66%',
      center: ['50%', '52%'],
      axisName: { color: mut, fontSize: 11 },
      splitArea: { areaStyle: { color: ['transparent', 'rgba(148,163,184,.05)'] } },
      axisLine: { lineStyle: { color: line } },
      splitLine: { lineStyle: { color: line } }
    },
    series: [{
      type: 'radar',
      symbolSize: 5,
      data: [
        {
          value: keys.map(() => 70),
          name: '教练目标线',
          symbol: 'none',
          lineStyle: { color: mut, width: 1, type: 'dashed' },
          itemStyle: { color: 'transparent' },
          areaStyle: { color: 'transparent' },
          label: { show: false }
        },
        {
          value: keys.map((k) => radar[k]),
          name: data.value.anchor?.name,
          areaStyle: { color: accent + '30' },
          lineStyle: { color: accent, width: 2 },
          itemStyle: { color: accentT },
          label: { show: true, color: accentT, fontSize: 10, formatter: (p: any) => String(p.value) }
        }
      ]
    }]
  });
  chart.on('click', () => {
    openDetail('能力雷达', data.value.anchor?.name || '', '五维能力 0-100。内容力=进入率×3+点击率×4；转化力=UV价值×30；合规力=画像总分；稳定度=场次×18+20；协作度=培训完成率。',
      keys.map((k) => ({ k, v: String(radar[k]) })), []);
  });
}

function openPromo() {
  if (!li.value.nextLevel) {
    openDetail('晋升条件', '金牌 · 最高等级', '已达最高等级，保持合规分与零违规记录，年度评优优先。',
      [{ k: '等级', v: '金牌（最高）', ok: true }, { k: '经验值', v: String(li.value.exp) }], []);
    return;
  }
  const promo = data.value.promotion || [];
  openDetail('晋升条件', `${li.value.level} → ${li.value.nextLevel || '最高等级'}`, '全部满足后进入晋升评审，由运营经理在主播档案确认等级。',
    promo.map((p: any) => ({ k: p.label, v: p.detail, ok: p.ok })), []);
}
function openMedal(m: any) {
  openDetail('勋章', m.name, m.earned ? '已点亮，保持即可。' : '尚未点亮，达成条件后自动点亮。',
    [{ k: '条件', v: m.desc }, { k: '状态', v: m.earned ? '已点亮' : '未点亮', ok: m.earned }], []);
}
function openCourse(c: any) {
  openDetail('培训课程', c.title, `${c.type} · ${c.durationMin} 分钟 · 合格线 ${c.passScore} 分`,
    [{ k: '状态', v: c.status }, { k: '分数', v: c.score == null ? '-' : String(c.score) }, { k: '结果', v: c.result || '-' }],
    canEdit
      ? c.status === '未报名' ? [{ label: '报名该课程', fn: () => enroll(c) }] : c.status !== '已完成' ? [{ label: '记录考核', fn: () => openExam(c) }] : []
      : []);
}
function openDetail(kind: string, title: string, sub: string, rows: any[], actions: any[]) {
  Object.assign(detail, { visible: true, kind, title, sub, rows, actions });
}
function doAction(a: any) {
  detail.visible = false;
  a.fn?.();
}

async function enroll(c: any) {
  const res: any = await request({ url: '/business/growth/enroll', method: 'post', data: { anchorId: current.value, courseId: c.courseId } });
  if (res.code === 200) {
    ElMessage.success(`已报名「${c.title}」`);
    await pick(current.value);
  } else ElMessage.error(res.msg || '报名失败');
}
function openExam(c: any) {
  Object.assign(exam, { visible: true, trainingId: c.trainingId, title: c.title, passScore: c.passScore, score: 80 });
}
async function submitExam() {
  const res: any = await request({ url: '/business/growth/exam', method: 'post', data: { trainingId: exam.trainingId, score: exam.score } });
  if (res.code === 200) {
    ElMessage.success('考核已记录');
    exam.visible = false;
    await pick(current.value);
  } else ElMessage.error(res.msg || '提交失败');
}

const onResize = () => chart?.resize();
onMounted(() => {
  loadAnchors();
  window.addEventListener('resize', onResize);
});
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize);
  chart?.dispose();
});
</script>

<style scoped>
.gr {
  min-height: calc(100vh - 84px);
  padding: 18px 20px 26px;
  background:
    radial-gradient(900px 420px at 8% -8%, color-mix(in srgb, var(--gold) 8%, transparent), transparent 62%),
    radial-gradient(760px 360px at 94% 0%, color-mix(in srgb, var(--accent) 10%, transparent), transparent 60%),
    var(--bg);
  color: var(--text);
}
.gr-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; margin-bottom: 12px; }
.eyebrow { font-size: 10px; letter-spacing: .2em; color: var(--accent-t); opacity: .85; }
.gr-head h1 { margin: 4px 0; font-size: 26px; }
.gr-head p { margin: 0; font-size: 12.5px; color: var(--mut); }
.stamp { font-size: 10.5px; color: var(--faint); max-width: 300px; text-align: right; }

.chips { display: flex; gap: 8px; overflow-x: auto; padding-bottom: 6px; margin-bottom: 10px; }
.chip { flex: 0 0 auto; display: flex; align-items: center; gap: 7px; padding: 7px 12px; border-radius: 999px; border: 1px solid var(--line-soft); background: var(--chip-bg); color: var(--sub); cursor: pointer; font-size: 12.5px; transition: background .15s, transform .15s; }
.chip:hover { transform: translateY(1px); background: var(--side-hover); }
.chip.on { border-color: var(--accent); background: var(--a10); color: var(--accent-t); }
.c-lv { font-style: normal; font-size: 10px; padding: 1px 7px; border-radius: 999px; background: var(--chip-bg); }
.c-lv[data-lv='金牌'] { background: color-mix(in srgb, var(--gold) 25%, transparent); color: var(--gold); }
.c-lv[data-lv='银牌'] { background: rgba(148,163,184,.2); color: var(--sub); }
.c-lv[data-lv='铜牌'] { background: rgba(217,119,6,.25); color: #fbbf24; }
.c-exp { font-size: 10.5px; color: var(--faint); }

.grid { display: grid; grid-template-columns: repeat(12, minmax(0, 1fr)); gap: 12px; }
.panel { min-width: 0; border-radius: 15px; padding: 13px 15px; background: var(--panel); border: 1px solid var(--line-soft); transition: transform .18s, box-shadow .18s; }
.panel:hover { transform: translateY(2px); box-shadow: inset 0 2px 12px rgba(0,0,0,.38); }
.ph { display: flex; justify-content: space-between; align-items: baseline; gap: 8px; margin-bottom: 8px; }
.ph .t { font-size: 14px; font-weight: 600; }
.ph .s { font-size: 10.5px; color: var(--faint); }
.p-level { grid-column: span 4; }
.p-radar { grid-column: span 4; }
.p-medal { grid-column: span 4; }
.p-path { grid-column: span 12; }
.chart.radar { height: 260px; }

.lv-big { font-size: 34px; font-weight: 800; color: var(--gold); }
.lv-big[data-lv='银牌'] { color: #cbd5e1; }
.lv-big[data-lv='铜牌'] { color: #fbbf24; }
.lv-big[data-lv='普通'] { color: var(--mut); }
.lv-name { font-size: 12px; color: var(--mut); margin: 2px 0 10px; }
.lv-exp { font-size: 12px; color: var(--mut); }
.lv-exp b { font-size: 20px; color: var(--accent-t); margin-right: 4px; }
.bar { height: 8px; border-radius: 999px; background: var(--input-bg); margin: 8px 0 12px; overflow: hidden; }
.bar i { display: block; height: 100%; border-radius: 999px; background: linear-gradient(90deg, var(--accent), var(--accent-t)); transition: width .5s; }
.lv-stats { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 6px; margin-bottom: 12px; }
.lv-stats div { background: var(--input-bg); border-radius: 9px; padding: 7px 4px; text-align: center; }
.lv-stats b { display: block; font-size: 15px; color: var(--text); }
.lv-stats span { font-size: 10px; color: var(--faint); }
.act { border: 1px solid var(--a40); background: var(--a10); color: var(--accent-t); padding: 8px 14px; border-radius: 9px; font-size: 12.5px; cursor: pointer; }

.medals { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 8px; }
.medal { padding: 12px 6px; border-radius: 11px; text-align: center; background: var(--input-bg); border: 1px solid var(--line-soft); cursor: pointer; opacity: .45; transition: transform .15s, opacity .15s; }
.medal:hover { transform: translateY(2px); }
.medal.on { opacity: 1; border-color: color-mix(in srgb, var(--gold) 45%, transparent); background: color-mix(in srgb, var(--gold) 10%, transparent); }
.m-ico { display: block; font-style: normal; font-size: 20px; color: var(--gold); }
.m-name { font-size: 11px; color: var(--sub); }
.medal-note { margin-top: 10px; padding: 8px 10px; border-radius: 9px; background: var(--input-bg); font-size: 10.5px; color: var(--faint); }
.medal-note b { color: var(--gold); font-weight: 600; }

.path { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px; }
.course { display: flex; align-items: center; gap: 10px; padding: 10px 12px; border-radius: 11px; background: var(--input-bg); border: 1px solid var(--line-soft); cursor: pointer; transition: background .15s, transform .15s; }
.course:hover { background: var(--chip-bg); transform: translateY(1px); }
.t-type { font-style: normal; flex: 0 0 auto; font-size: 10px; padding: 2px 8px; border-radius: 999px; background: var(--chip-bg); color: var(--mut); }
.t-type.req { background: color-mix(in srgb, var(--rose) 20%, transparent); color: var(--rose); }
.t-main { flex: 1; min-width: 0; }
.t-title { display: block; font-size: 12.5px; color: var(--text); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.t-meta { font-size: 10.5px; color: var(--faint); }
.t-status { font-size: 11px; color: var(--mut); flex: 0 0 auto; }
.t-status[data-s='已完成'] { color: var(--emerald); }
.t-status[data-s='进行中'] { color: var(--gold); }
.t-result { font-size: 11px; color: var(--emerald); }
.t-result[data-r='补考'] { color: var(--rose); }
.mini { border: 1px solid color-mix(in srgb, var(--accent) 45%, transparent); background: color-mix(in srgb, var(--accent) 14%, transparent); color: var(--accent-t); font-size: 11px; padding: 4px 10px; border-radius: 7px; cursor: pointer; flex: 0 0 auto; }
.mini.gold { border-color: color-mix(in srgb, var(--gold) 45%, transparent); background: color-mix(in srgb, var(--gold) 14%, transparent); color: var(--gold); }

.spark { margin: 2px 0 12px; padding: 8px 10px; border-radius: 9px; background: var(--input-bg); }
.spark-head { display: flex; justify-content: space-between; font-size: 10.5px; color: var(--faint); }
.spark-head b { color: var(--accent-t); font-size: 11.5px; }
.spark svg { width: 100%; height: 40px; display: block; margin-top: 4px; }
.spark-base { stroke: var(--line-soft); stroke-width: 1; stroke-dasharray: 3 4; }
.spark-l { display: flex; justify-content: space-between; font-size: 9.5px; color: var(--faint); margin-top: 2px; }

@media (max-width: 1280px) {
  .p-level, .p-radar, .p-medal { grid-column: span 12; }
  .path { grid-template-columns: 1fr; }
}
</style>

<style>
.gr-drawer { background: var(--panel) !important; z-index: 2001 !important; }
.gr-drawer .el-drawer__body { padding: 0; background: var(--panel2); }
.gr-drawer .dw { padding: 26px 24px; color: var(--text); }
.gr-drawer .dw-kind { font-size: 10px; letter-spacing: .18em; color: var(--accent-t); }
.gr-drawer .dw h3 { margin: 8px 0 6px; font-size: 21px; }
.gr-drawer .dw-sub { margin: 0 0 18px; font-size: 12.5px; line-height: 1.7; color: var(--mut); }
.gr-drawer .dw-rows { border-top: 1px solid var(--line-soft); }
.gr-drawer .dw-row { display: flex; justify-content: space-between; gap: 14px; padding: 10px 0; border-bottom: 1px dashed var(--line-soft); font-size: 13px; }
.gr-drawer .dw-row span { color: var(--mut); flex: 0 0 84px; }
.gr-drawer .dw-row b { text-align: right; }
.gr-drawer .dw-row b.ok { color: #34d399; }
.gr-drawer .dw-row b.bad { color: #fb7185; }
.gr-drawer .dw-actions { display: flex; gap: 10px; margin-top: 20px; flex-wrap: wrap; }
.gr-drawer .dw-actions button { border: 1px solid var(--a40); background: var(--a10); color: var(--accent-t); padding: 8px 14px; border-radius: 9px; font-size: 12.5px; cursor: pointer; }
.gr-dialog { background: var(--panel) !important; border: 1px solid var(--line-soft); border-radius: 12px; }
.gr-dialog .el-dialog__title { color: var(--text); }
.gr-dialog .ex-tip { color: var(--mut); font-size: 12.5px; margin: 0 0 12px; }
</style>
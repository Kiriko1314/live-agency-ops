<template>
  <div class="mg-page" v-loading="loading">
    <section class="mg-head">
      <div class="hd-l">
        <div class="eyebrow">COMMAND DECK</div>
        <h2>经营作业台</h2>
        <span class="sub">今日时刻表 · 三条决策泳道，全部只有运营经理能拍板</span>
      </div>
      <div class="hd-r">
        <span class="pill rose" v-if="publishPending.length">上播待批 {{ publishPending.length }}</span>
        <span class="pill orange" v-if="conflictPairs.length">撞档待裁 {{ conflictPairs.length }}</span>
        <span class="pill acc" v-if="settlePending.length">待结算 {{ settlePending.length }}</span>
        <button class="btn primary" @click="refreshAll">刷新决策面</button>
      </div>
    </section>

    <!-- 今日作战时刻表 -->
    <section class="mg-timeline">
      <div class="tl-h">今日作战时刻表 <span class="tl-sub">{{ todayLabel }} · 08:00 - 24:00</span></div>
      <div class="tl-axis">
        <span v-for="h in hourTicks" :key="h" class="tick" :style="{ left: h.pct + '%' }">{{ h.label }}</span>
      </div>
      <div class="tl-track">
        <div class="now-line" v-if="nowPct !== null" :style="{ left: nowPct + '%' }"><i></i><em>现在</em></div>
        <div
          v-for="s in todaySessions"
          :key="String(s.sessionId)"
          class="tl-block"
          :class="s.archiveStatus === '直播中' ? 'live' : s.archiveStatus === '已归档' ? 'done' : 'todo'"
          :style="blockStyle(s)"
          :title="`${s.anchorName} · ${hhmm(s.startTime)}-${hhmm(s.endTime)} · ${s.archiveStatus}`"
          @click="watchSession(s)"
        >
          <b>{{ s.anchorName }}</b>
          <span>{{ hhmm(s.startTime) }}-{{ hhmm(s.endTime) }}</span>
        </div>
        <div v-if="!todaySessions.length" class="tl-empty">今天没有排播 —— 去「直播排期」把明天的档期定下来。</div>
      </div>
      <div class="tl-legend"><span><i class="d live"></i>直播中（点击进作战室）</span><span><i class="d todo"></i>未开播</span><span><i class="d done"></i>已播完（点击看复盘）</span></div>
    </section>

    <!-- 三条决策泳道 -->
    <section class="mg-lanes">
      <div class="lane">
        <div class="ln-h"><span class="no">1</span>上播申请审批<em>{{ publishPending.length }} 待办</em></div>
        <div class="ln-sub">运营提交的开播申请，只有你能批；批准后素材档案才允许上播。</div>
        <div class="ln-body">
          <div v-for="it in publishPending" :key="String(it.request_id)" class="card" :class="{ open: sel && String(sel.request_id) === String(it.request_id) }">
            <div class="card-top" @click="pick(it)">
              <span class="ttl">{{ it.title }}</span>
              <span class="from">{{ it.initiator_name || '内容操作员' }}</span>
            </div>
            <div v-if="sel && String(sel.request_id) === String(it.request_id)" class="card-open">
              <div class="pv" v-for="(v, k) in payloadRows" :key="k"><span>{{ k }}</span><b>{{ v }}</b></div>
              <textarea v-model="comment" rows="2" placeholder="审批意见（退回必填）…"></textarea>
              <div class="c-acts">
                <button class="act ret" :disabled="busy" @click="doReturn">退回</button>
                <button class="act app" :disabled="busy" @click="doApprove">批准上播</button>
              </div>
            </div>
          </div>
          <div v-if="!publishPending.length" class="ln-empty">没有待批的上播申请。</div>
        </div>
      </div>

      <div class="lane">
        <div class="ln-h"><span class="no">2</span>排期撞档裁决<em>{{ conflictPairs.length }} 待办</em></div>
        <div class="ln-sub">同主播/同场地时段重叠，冲突未裁决不得开播——体检盯这条红线。</div>
        <div class="ln-body">
          <div v-for="c in conflictPairs" :key="c.key" class="card pair">
            <div class="pair-row"><b>{{ anchorNm(c.a.anchorId) }}</b><span>{{ studioNm(c.a.studioId) }} {{ hhmm(c.a.slotStart) }}-{{ hhmm(c.a.slotEnd) }}</span></div>
            <div class="pair-vs">撞档</div>
            <div class="pair-row"><b>{{ anchorNm(c.b.anchorId) }}</b><span>{{ studioNm(c.b.studioId) }} {{ hhmm(c.b.slotStart) }}-{{ hhmm(c.b.slotEnd) }}</span></div>
            <div class="c-acts">
              <button class="app" :disabled="c._busy" @click="shiftAndResolve(c)">后者顺延 2h 裁决</button>
              <button class="ret" :disabled="c._busy" @click="resolvePair(c)">维持现状</button>
            </div>
          </div>
          <div v-if="!conflictPairs.length" class="ln-empty">档期干净，无冲突待裁。</div>
        </div>
      </div>

      <div class="lane">
        <div class="ln-h"><span class="no">3</span>结算确认<em>{{ settlePending.length }} 待结</em></div>
        <div class="ln-sub">完播商单的分账确认，标记后财务口径生效；逾期单优先处理。</div>
        <div class="ln-body">
          <div v-for="r in settlePending.slice(0, 8)" :key="String(r.id)" class="card row">
            <div class="pair-row">
              <b>{{ r.orderNo }} · {{ r.clientName }}<i v-if="r.lane === '已逾期'" class="late">逾期</i></b>
              <span class="amt">{{ money(r.settleAmount) }}</span>
            </div>
            <div class="pair-row sub"><span>应结 = 成交额 − 平台费 {{ money(r.platformFee) }} − 主播分成 {{ money(r.anchorShare) }}</span><button class="app" :disabled="r._busy" @click="settle(r)">标记结算</button></div>
          </div>
          <div v-if="!settlePending.length" class="ln-empty">没有待结算单。</div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup name="MgrStudio" lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import request from '@/utils/request';

const router = useRouter();
const loading = ref(false);
const sessions = ref<any[]>([]);
const schedules = ref<any[]>([]);
const settleRows = ref<any[]>([]);
const wfPending = ref<any[]>([]);
const sel = ref<any>(null);
const comment = ref('');
const busy = ref(false);
const anchorMap = ref<Record<string, string>>({});
const studioMap = ref<Record<string, string>>({});

const money = (n: any) => {
  const v = Number(n || 0);
  return v >= 10000 ? (v / 10000).toFixed(1) + ' 万' : v.toFixed(0) + ' 元';
};
const hhmm = (s: any) => String(s || '').replace('T', ' ').slice(11, 16);
const anchorNm = (id: any) => anchorMap.value[String(id)] || `主播#${id}`;
const studioNm = (id: any) => (id ? studioMap.value[String(id)] || '场地' : '');
const todayLabel = computed(() => new Date().toLocaleDateString('zh-CN', { month: 'numeric', day: 'numeric', weekday: 'short' }));

const publishPending = computed(() => wfPending.value.filter((x: any) => x.type === 'PUBLISH'));
const todaySessions = computed(() => {
  const today = new Date();
  const ymd = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;
  return sessions.value.filter((s: any) => String(s.startTime || '').startsWith(ymd));
});
const hourTicks = computed(() => Array.from({ length: 9 }, (_, i) => ({ label: `${8 + i * 2}:00`, pct: ((i * 2) / 16) * 100 })));
const nowPct = computed(() => {
  const d = new Date();
  const h = d.getHours() + d.getMinutes() / 60;
  if (h < 8 || h > 24) return null;
  return ((h - 8) / 16) * 100;
});
function toHour(v: any) {
  const s = String(v || '').replace('T', ' ');
  return Number(s.slice(11, 13)) + Number(s.slice(14, 16)) / 60;
}
function blockStyle(s: any) {
  const start = Math.max(8, Math.min(24, toHour(s.startTime)));
  const end = Math.max(start + 0.5, Math.min(24, toHour(s.endTime)));
  return { left: `${((start - 8) / 16) * 100}%`, width: `${((end - start) / 16) * 100}%` };
}

const conflictPairs = computed(() => {
  const out: any[] = [];
  const seen = new Set<string>();
  const cs = schedules.value.filter((s: any) => Number(s.conflictFlag) === 1);
  const dt = (v: any) => new Date(String(v).replace('T', ' ').replace(/-/g, '/')).getTime();
  for (const a of cs) {
    const b = schedules.value.find(
      (t: any) =>
        String(t.scheduleId) !== String(a.scheduleId) &&
        (t.anchorId === a.anchorId || (t.studioId && t.studioId === a.studioId)) &&
        dt(t.slotStart) < dt(a.slotEnd) && dt(a.slotStart) < dt(t.slotEnd)
    );
    if (!b) continue;
    const key = [String(a.scheduleId), String(b.scheduleId)].sort().join('-');
    if (seen.has(key)) continue;
    seen.add(key);
    out.push({ key, a, b, _busy: false });
  }
  return out;
});
const settlePending = computed(() => settleRows.value.filter((r: any) => r.status !== '已结算'));
const payloadRows = computed(() => {
  const p = sel.value?.payload;
  if (!p) return { 说明: '无附加内容' };
  let obj: any = p;
  if (typeof p === 'string') { try { obj = JSON.parse(p); } catch { return { 内容: p }; } }
  const map: any = { materialId: '关联素材', scheduleId: '关联排期', note: '备注' };
  const out: any = {};
  Object.keys(obj).forEach((k) => {
    const v = obj[k];
    if (v !== null && v !== undefined && v !== '') out[map[k] || k] = String(v);
  });
  return out;
});

async function loadAll() {
  loading.value = true;
  try {
    const [se, sc, wf, an, st, su] = await Promise.all([
      request({ url: '/business/live/sessions', method: 'get' }),
      request({ url: '/business/schedule/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }),
      request({ url: '/business/workflow/list', method: 'get', params: { box: 'pending' } }),
      request({ url: '/business/anchor/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }),
      request({ url: '/business/studio/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }),
      request({ url: '/business/settlement/list', method: 'get' })
    ]);
    sessions.value = (se as any).data || [];
    schedules.value = (sc as any).rows || [];
    wfPending.value = (wf as any).data?.items || [];
    anchorMap.value = Object.fromEntries(((an as any).rows || []).map((a: any) => [String(a.anchorId), a.name]));
    studioMap.value = Object.fromEntries(((st as any).rows || []).map((s: any) => [String(s.studioId), s.studioName]));
    settleRows.value = (su as any).data?.rows || [];
  } finally { loading.value = false; }
}
onMounted(loadAll);
function refreshAll() { sel.value = null; loadAll(); }

async function pick(it: any) {
  if (sel.value && String(sel.value.request_id) === String(it.request_id)) { sel.value = null; return; }
  try {
    const res: any = await request({ url: `/business/workflow/${it.request_id}`, method: 'get' });
    sel.value = res.data;
    comment.value = '';
  } catch (e: any) { ElMessage.error(e?.msg || '详情加载失败'); }
}
async function doApprove() {
  busy.value = true;
  try {
    const res: any = await request({ url: `/business/workflow/${sel.value.request_id}/approve`, method: 'post', data: { comment: comment.value } });
    ElMessage.success(res.msg || '已批准，素材档案可上播');
    sel.value = null;
    await loadAll();
  } catch (e: any) { ElMessage.error(e?.msg || '处理失败'); } finally { busy.value = false; }
}
async function doReturn() {
  if (!comment.value.trim()) { ElMessage.warning('退回必须写清原因'); return; }
  busy.value = true;
  try {
    await request({ url: `/business/workflow/${sel.value.request_id}/return`, method: 'post', data: { comment: comment.value } });
    ElMessage.success('已退回内容操作员');
    sel.value = null;
    await loadAll();
  } catch (e: any) { ElMessage.error(e?.msg || '退回失败'); } finally { busy.value = false; }
}
const addHours = (v: any, h: number) => {
  const d = new Date(String(v).replace('T', ' ').replace(/-/g, '/'));
  d.setHours(d.getHours() + h);
  const p = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}:00`;
};
async function shiftAndResolve(pair: any) {
  pair._busy = true;
  try {
    await request({ url: '/business/schedule', method: 'put', data: { ...pair.b, slotStart: addHours(pair.b.slotStart, 2), slotEnd: addHours(pair.b.slotEnd, 2), conflictFlag: 0 } });
    await request({ url: `/business/schedule/adjudicate/${pair.a.scheduleId}`, method: 'post' });
    ElMessage.success('后者已顺延 2 小时，双方裁决完成');
    await loadAll();
  } catch (e: any) { ElMessage.error(e?.msg || '裁决失败'); } finally { pair._busy = false; }
}
async function resolvePair(pair: any) {
  pair._busy = true;
  try {
    await request({ url: `/business/schedule/adjudicate/${pair.a.scheduleId}`, method: 'post' });
    await request({ url: `/business/schedule/adjudicate/${pair.b.scheduleId}`, method: 'post' });
    ElMessage.success('已维持现状并标记裁决');
    await loadAll();
  } catch (e: any) { ElMessage.error(e?.msg || '操作失败'); } finally { pair._busy = false; }
}
async function settle(r: any) {
  r._busy = true;
  try {
    await request({ url: `/business/settlement/settle/${r.id}`, method: 'post' });
    ElMessage.success(`${r.orderNo} 已标记结算`);
    await loadAll();
  } catch (e: any) { ElMessage.error(e?.msg || '结算失败'); } finally { r._busy = false; }
}
function watchSession(s: any) {
  if (s.archiveStatus === '已归档') router.push(`/liveOps/review?sessionId=${s.sessionId}`);
  else router.push(`/liveOps/room?sessionId=${s.sessionId}`);
}
</script>

<style lang="scss" scoped>
.mg-page { display: flex; flex-direction: column; gap: 14px; min-height: 100%; }
.mg-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 12px; flex-wrap: wrap; }
.hd-l .eyebrow { font-size: 10px; letter-spacing: 3px; color: var(--gold, #d4a017); }
.hd-l h2 { margin: 2px 0 4px; font-size: 21px; color: var(--text); }
.hd-l .sub { font-size: 12px; color: var(--mut); }
.hd-r { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.pill { font-size: 11px; border-radius: 20px; padding: 3px 10px; border: 1px solid var(--line-soft); color: var(--mut); }
.pill.rose { color: var(--rose, #e5484d); border-color: rgba(229, 72, 77, 0.35); background: rgba(229, 72, 77, 0.08); }
.pill.orange { color: var(--orange, #f59e0b); border-color: rgba(245, 158, 11, 0.35); background: rgba(245, 158, 11, 0.08); }
.pill.acc { color: var(--accent-t); border-color: var(--a40); background: var(--a10); }
.btn { border: 1px solid var(--line-soft); background: var(--panel); color: var(--text); border-radius: 8px; padding: 6px 14px; font-size: 12.5px; cursor: pointer; }
.btn.primary { background: var(--gold, #d4a017); border-color: var(--gold, #d4a017); color: #241a05; font-weight: 600; }

/* 时刻表 */
.mg-timeline { border: 1px solid var(--line-soft); border-radius: 14px; background: linear-gradient(170deg, var(--panel2), var(--panel)); padding: 14px 18px; }
.tl-h { font-size: 13.5px; font-weight: 600; color: var(--text); }
.tl-sub { font-size: 11px; color: var(--faint); font-weight: 400; margin-left: 8px; }
.tl-axis { position: relative; height: 16px; margin: 10px 0 2px; }
.tl-axis .tick { position: absolute; transform: translateX(-50%); font-size: 10px; color: var(--faint); }
.tl-track { position: relative; height: 74px; border: 1px dashed var(--line-soft); border-radius: 10px; background: var(--chip-bg); }
.now-line { position: absolute; top: 0; bottom: 0; width: 0; border-left: 1.5px solid var(--rose, #e5484d); z-index: 3; }
.now-line i { position: absolute; top: -4px; left: -3.5px; width: 7px; height: 7px; border-radius: 50%; background: var(--rose, #e5484d); }
.now-line em { position: absolute; top: -18px; left: -14px; font-style: normal; font-size: 10px; color: var(--rose, #e5484d); white-space: nowrap; }
.tl-block { position: absolute; top: 12px; height: 50px; border-radius: 9px; padding: 6px 9px; cursor: pointer; overflow: hidden; border: 1px solid; transition: transform 0.15s; }
.tl-block:hover { transform: translateY(-2px); }
.tl-block b { display: block; font-size: 12px; }
.tl-block span { font-size: 10.5px; opacity: 0.85; }
.tl-block.live { background: rgba(229, 72, 77, 0.18); border-color: rgba(229, 72, 77, 0.55); color: var(--text); animation: mgPulse 1.4s infinite; }
.tl-block.todo { background: rgba(212, 160, 23, 0.14); border-color: rgba(212, 160, 23, 0.45); color: var(--text); }
.tl-block.done { background: rgba(52, 211, 153, 0.13); border-color: rgba(52, 211, 153, 0.4); color: var(--text); }
@keyframes mgPulse { 50% { box-shadow: 0 0 0 5px rgba(229, 72, 77, 0.12); } }
.tl-empty { position: absolute; inset: 0; display: flex; align-items: center; justify-content: center; font-size: 12px; color: var(--mut); }
.tl-legend { display: flex; gap: 18px; margin-top: 8px; font-size: 10.5px; color: var(--faint); }
.tl-legend .d { display: inline-block; width: 9px; height: 9px; border-radius: 3px; margin-right: 5px; vertical-align: -1px; }
.d.live { background: rgba(229, 72, 77, 0.6); }
.d.todo { background: rgba(212, 160, 23, 0.6); }
.d.done { background: rgba(52, 211, 153, 0.6); }

/* 泳道 */
.mg-lanes { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 12px; align-items: start; }
@media (max-width: 1200px) { .mg-lanes { grid-template-columns: 1fr; } }
.lane { border: 1px solid var(--line-soft); border-radius: 14px; background: linear-gradient(170deg, var(--panel2), var(--panel)); padding: 12px 14px; }
.ln-h { display: flex; align-items: center; gap: 8px; font-size: 13.5px; font-weight: 600; color: var(--text); }
.ln-h .no { width: 18px; height: 18px; border-radius: 50%; background: var(--gold, #d4a017); color: #241a05; font-size: 11px; display: inline-flex; align-items: center; justify-content: center; }
.ln-h em { margin-left: auto; font-style: normal; font-size: 10.5px; color: var(--orange, #f59e0b); }
.ln-sub { font-size: 10.5px; color: var(--faint); margin: 4px 0 10px; line-height: 1.6; }
.ln-body { display: flex; flex-direction: column; gap: 8px; max-height: 46vh; overflow-y: auto; }
.card { border: 1px solid var(--line-soft); border-radius: 10px; padding: 8px 10px; background: var(--panel); }
.card.open { border-color: var(--a40); }
.card-top { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.card-top .ttl { flex: 1; font-size: 12px; color: var(--text); }
.card-top .from { font-size: 10.5px; color: var(--faint); flex: none; }
.card-open { margin-top: 8px; border-top: 1px dashed var(--line-soft); padding-top: 8px; }
.card-open .pv { display: flex; justify-content: space-between; font-size: 11.5px; padding: 2px 0; }
.card-open .pv span { color: var(--faint); }
.card-open .pv b { color: var(--text); font-weight: 500; max-width: 60%; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.card-open textarea { width: 100%; box-sizing: border-box; border: 1px solid var(--line-soft); background: var(--panel); border-radius: 8px; padding: 6px 9px; font-size: 12px; color: var(--text); outline: none; margin-top: 6px; resize: vertical; font-family: inherit; }
.c-acts { display: flex; justify-content: flex-end; gap: 7px; margin-top: 8px; }
.c-acts .act, .c-acts button { border-radius: 7px; padding: 4px 12px; font-size: 12px; cursor: pointer; border: 1px solid; background: transparent; }
.c-acts .app, button.app { border-color: var(--emerald, #34d399); color: var(--emerald, #34d399); }
.c-acts .ret, button.ret { border-color: var(--line-soft); color: var(--mut); }
.c-acts button:disabled { opacity: 0.45; cursor: not-allowed; }
.ln-empty { font-size: 11.5px; color: var(--mut); text-align: center; padding: 14px; border: 1px dashed var(--line-soft); border-radius: 10px; }
.card.row { padding: 9px 11px; }
.pair-row { display: flex; align-items: center; justify-content: space-between; gap: 8px; font-size: 12px; }
.pair-row b { color: var(--text); font-weight: 600; }
.pair-row span { color: var(--mut); font-size: 11px; }
.pair-row.sub { margin-top: 5px; }
.pair-vs { text-align: center; font-size: 10.5px; color: var(--rose, #e5484d); margin: 3px 0; }
.late { font-style: normal; font-size: 10px; color: var(--rose, #e5484d); border: 1px solid rgba(229, 72, 77, 0.4); border-radius: 4px; padding: 0 4px; margin-left: 6px; }
.amt { color: var(--text); font-variant-numeric: tabular-nums; }
</style>

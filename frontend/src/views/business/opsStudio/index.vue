<template>
  <div class="st-page" v-loading="loading">
    <!-- 头部：标题 + 生产链 -->
    <section class="st-head">
      <div class="hd-l">
        <h2><span class="spark">✦</span>素材作业台</h2>
        <span class="sub">写作 → 实时合规 → 自检 → 送审，一站闭环</span>
      </div>
      <div class="hd-r">
        <span class="pill rose" v-if="rejectedCount">驳回待改 {{ rejectedCount }}</span>
        <span class="pill acc" v-if="draftCount">草稿 {{ draftCount }}</span>
        <span class="pill orange" v-if="inFlightCount">在审 {{ inFlightCount }}</span>
        <button class="btn primary" @click="openAdd">＋ 新建草稿</button>
      </div>
    </section>

    <!-- 当前素材的生产链进度 -->
    <section class="st-chain" v-if="sel">
      <div v-for="(s, i) in chain" :key="s.key" class="ch-step" :class="[s.state, { first: i === 0 }]">
        <span class="dot">{{ s.state === 'done' ? '✓' : i + 1 }}</span>
        <span class="lb">{{ s.label }}</span>
        <span class="ln" v-if="i < chain.length - 1"></span>
      </div>
      <div class="ch-tip" v-if="sel.reviewStatus === '已驳回'">驳回回炉：改完文案后重新自检并送审</div>
    </section>

    <div class="st-main">
      <!-- 左：素材队列 -->
      <aside class="st-queue">
        <div class="q-head">
          <input class="q-search" v-model="keyword" placeholder="搜索内容关键词…" />
        </div>
        <div class="q-filters">
          <button v-for="f in statusFilters" :key="f" class="q-chip" :class="{ on: statusFilter === f }" @click="statusFilter = f">{{ f }}</button>
        </div>
        <div class="q-list">
          <div
            v-for="m in queue"
            :key="String(m.materialId)"
            class="q-item"
            :class="{ on: sel && String(sel.materialId) === String(m.materialId) }"
            @click="pick(m)"
          >
            <div class="qi-top">
              <span class="tg" :class="typeCls(m.type)">{{ m.type }}</span>
              <span class="st" :class="statusCls(m.reviewStatus)">{{ m.reviewStatus }}</span>
              <span class="owner">{{ anchorName(m.ownerId) }}</span>
            </div>
            <div class="qi-body">{{ (m.content || '').slice(0, 42) }}{{ (m.content || '').length > 42 ? '…' : '' }}</div>
            <div class="qi-foot">
              <span class="chk" :class="{ ok: !!m.selfCheckResult }">{{ m.selfCheckResult ? '已自检' : '未自检' }}</span>
              <span class="tm">{{ shortTime(m.updatedAt || m.createdAt) }}</span>
            </div>
          </div>
          <p v-if="!queue.length" class="q-empty">队列里暂时没有素材，点右上角「新建草稿」开写。</p>
        </div>
      </aside>

      <!-- 中：编辑器 -->
      <main class="st-editor">
        <template v-if="sel">
          <div class="ed-head">
            <select v-model="selType" class="ed-type" :disabled="locked">
              <option v-for="t in typeOptions" :key="t" :value="t">{{ t }}</option>
            </select>
            <span class="st" :class="statusCls(sel.reviewStatus)">{{ sel.reviewStatus }}</span>
            <span class="dirty-flag" v-if="dirty">未保存</span>
            <span class="flex-sp"></span>
            <span class="risk-mini" v-if="scan" :class="riskTone(scan.riskLevel)">雷达 {{ scan.riskScore }} 分 · {{ scan.riskLevel }}风险</span>
          </div>

          <div class="banner rose" v-if="sel.reviewStatus === '已驳回' && rejectNote">
            <b>复核意见</b><span>{{ rejectNote }}</span>
          </div>
          <div class="banner orange" v-else-if="locked">
            <b>只读</b><span>素材处于「{{ sel.reviewStatus }}」，已锁定不能修改；如需调整请联系合规复核员退回。</span>
          </div>

          <div class="ed-wrap" :class="{ locked }">
            <pre class="ed-backdrop" ref="backdropEl" aria-hidden="true"><template v-for="(seg, i) in highlighted" :key="i"><span v-if="seg.hit" class="mk" :class="seg.sev">{{ seg.text }}</span><template v-else>{{ seg.text }}</template></template><span class="tail"> </span></pre>
            <textarea
              ref="taEl"
              v-model="editContent"
              class="ed-ta"
              :readonly="locked"
              spellcheck="false"
              placeholder="在这里写你的带货口播… 边写边扫，右侧雷达实时给风险分。&#10;&#10;小提示：别用「最/第一/100%」这类绝对化词，功效承诺和站外导流也会被当场标红。"
              @scroll="syncScroll"
            ></textarea>
          </div>

          <div class="ed-foot">
            <span class="cnt">{{ editContent.length }} 字</span>
            <span class="hits-cnt" v-if="scan && scan.hits.length">命中 {{ scan.hits.length }} 处风险词</span>
            <span class="flex-sp"></span>
            <template v-if="!locked">
              <span class="why" v-if="!canSubmit">{{ submitHint }}</span>
              <button class="btn" :disabled="!dirty || saving" @click="save()">{{ saving ? '保存中…' : '保存' }}</button>
              <button class="btn" :disabled="checking" @click="doSelfCheck">{{ checking ? '自检中…' : (sel.selfCheckResult ? '重新自检' : '合规自检') }}</button>
              <button class="btn primary" :disabled="submitting || !canSubmit" :title="submitHint" @click="doSubmit">{{ submitting ? '送审中…' : '送审复核' }}</button>
            </template>
            <button v-else class="btn" @click="refreshOne(sel)">刷新状态</button>
          </div>
        </template>
        <div v-else class="ed-empty">
          <span class="spark">✦</span>
          <p>从左侧队列选一条素材开工，或「新建草稿」写一条新的。</p>
        </div>
      </main>

      <!-- 右：实时合规雷达 -->
      <aside class="st-radar">
        <div class="rd-head">
          <span class="t">实时合规雷达</span>
          <span class="st-scanning" :class="{ on: scanning }">{{ scanning ? '扫描中' : '空闲' }}</span>
          <button class="mini" @click="scanNow" :disabled="!sel">重扫</button>
        </div>

        <div v-if="!sel" class="rd-empty">选中素材后自动开启边写边扫。</div>
        <div v-else-if="scanError && !scan" class="rd-empty err">{{ scanError }}</div>
        <template v-else-if="scan">
          <!-- 表盘 -->
          <div class="gauge-row">
            <svg class="gauge" viewBox="0 0 120 120">
              <circle class="bg" cx="60" cy="60" r="50"></circle>
              <circle class="fg" :class="riskTone(scan.riskLevel)" cx="60" cy="60" r="50" :stroke-dasharray="`${(scan.riskScore / 100) * 314} 314`"></circle>
            </svg>
            <div class="gauge-num">
              <b :class="riskTone(scan.riskLevel)">{{ scan.riskScore }}</b>
              <span>{{ scan.riskLevel }}风险 · {{ scan.violationCount }} 处违规</span>
            </div>
          </div>

          <!-- 四路算法 -->
          <div class="rd-sec">
            <div class="rs-h">算法贡献拆解</div>
            <div v-for="(p, i) in pipelineData" :key="i" class="algo-row">
              <span class="an">{{ p.name }}</span>
              <span class="ab"><i :style="{ width: Math.min(100, p.count * 3) + '%' }"></i></span>
              <span class="av">{{ p.count }}</span>
            </div>
          </div>

          <!-- 命中明细 -->
          <div class="rd-sec">
            <div class="rs-h">命中词 <em>{{ scan.hits.length }}</em></div>
            <div v-for="(h, i) in scan.hits.slice(0, 8)" :key="i" class="hit-row" @click="jumpHit(h)">
              <span class="hw">{{ h.raw || h.word }}</span>
              <span class="sev" :class="sevCls(h.severity)">{{ h.severity }}</span>
              <span class="hr">{{ h.rule || h.pack || '风险词' }}</span>
            </div>
            <p v-if="!scan.hits.length" class="rs-empty">干净，没有命中风险词。</p>
          </div>

          <!-- 法条依据 -->
          <div class="rd-sec" v-if="scan.clauses.length">
            <div class="rs-h">法条依据</div>
            <div v-for="(c, i) in scan.clauses.slice(0, 3)" :key="i" class="law-row">
              <b>{{ c.lawName }} {{ c.articleNo }}</b>
              <span>{{ c.fullText }}</span>
            </div>
          </div>

          <!-- 洗稿对照 -->
          <div class="rd-sec" v-if="scan.similar && scan.similar.similarity !== undefined">
            <div class="rs-h">相似稿对照</div>
            <div class="sim-row">
              <span>与素材 #{{ scan.similar.materialId }} 相似度 {{ scan.similar.similarity }}（海明距离 {{ scan.similar.hamming }}）</span>
              <p class="sim-c">{{ (scan.similar.content || '').slice(0, 60) }}…</p>
            </div>
          </div>

          <!-- AI 多风格改写 -->
          <div class="rd-sec ai-sec">
            <div class="rs-h">AI 改写建议 <em v-if="!aiEnabled" class="off">AI 引擎未连接</em></div>
            <template v-if="!aiVariants.length">
              <button class="btn primary wide" :disabled="!aiEnabled || aiLoading || locked" @click="doPolish">
                {{ aiLoading ? 'AI 正在写几版口播…' : '出一版有感染力的合规改写' }}
              </button>
              <p class="ai-tip" v-if="aiEnabled">会给你 2~3 种风格的改写稿（种草 / 逼单 / 唠嗑），挑一版填回编辑器。</p>
            </template>
            <template v-else>
              <div class="ai-tabs">
                <button v-for="(v, i) in aiVariants" :key="i" class="ai-tab" :class="{ on: aiIdx === i }" @click="aiIdx = i">{{ v.style }}</button>
              </div>
              <p class="ai-text">{{ aiVariants[aiIdx].text }}</p>
              <div class="ai-acts">
                <button class="btn primary" :disabled="locked" @click="applyAi">填回编辑器</button>
                <button class="btn" @click="aiVariants = []; aiIdx = 0">放弃</button>
              </div>
            </template>
          </div>
        </template>
      </aside>
    </div>

    <!-- 新建草稿 -->
    <el-dialog v-model="add.visible" title="新建草稿" width="620px" append-to-body>
      <div class="ad-row">
        <span class="ad-lb">归属主播</span>
        <el-select v-model="add.form.ownerId" filterable placeholder="选择主播" style="width: 220px">
          <el-option v-for="a in anchors" :key="String(a.anchorId)" :label="a.name" :value="a.anchorId" />
        </el-select>
        <span class="ad-lb">类型</span>
        <el-select v-model="add.form.type" style="width: 140px">
          <el-option v-for="t in typeOptions" :key="t" :label="t" :value="t" />
        </el-select>
      </div>
      <el-input v-model="add.form.content" type="textarea" :rows="8" placeholder="贴入或现写一段带货口播，保存后左侧队列会出现它，右边雷达立刻开扫。" />
      <template #footer>
        <button class="btn" @click="add.visible = false">取消</button>
        <button class="btn primary" :disabled="!add.form.content.trim() || add.form.ownerId === undefined || add.loading" @click="doAdd">{{ add.loading ? '创建中…' : '创建并开始' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="OpsStudio" lang="ts">
import { ref, computed, watch, nextTick, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import request from '@/utils/request';

const typeOptions = ['口播脚本', '文案', '话术'];
const statusFilters = ['全部', '已驳回', '未提交', '审查中', '待复核', '已归档'];

const loading = ref(false);
const materials = ref<any[]>([]);
const anchors = ref<any[]>([]);
const keyword = ref('');
const statusFilter = ref('全部');

const sel = ref<any>(null);
const selType = ref('口播脚本');
const editContent = ref('');
const dirty = ref(false);
const saving = ref(false);
const checking = ref(false);
const submitting = ref(false);
const rejectNote = ref('');

const scan = ref<any>(null);
const scanning = ref(false);
const scanError = ref('');
let scanTimer: any = null;
let scanSeq = 0;

const aiEnabled = ref(false);
const aiLoading = ref(false);
const aiVariants = ref<{ style: string; text: string }[]>([]);
const aiIdx = ref(0);

const taEl = ref<any>(null);
const backdropEl = ref<any>(null);

/* ===== 数据加载 ===== */
const anchorMap = computed(() => Object.fromEntries(anchors.value.map((a: any) => [a.anchorId, a.name])));
const anchorName = (id: any) => anchorMap.value[id] || `#${id}`;

const order: Record<string, number> = { 已驳回: 0, 未提交: 1, 待初审: 1, 审查中: 2, 待复核: 2, 待审批: 2, 已归档: 3 };
const queue = computed(() => {
  const kw = keyword.value.trim();
  return materials.value
    .filter((m: any) => (statusFilter.value === '全部' || m.reviewStatus === statusFilter.value) && (!kw || (m.content || '').includes(kw)))
    .slice()
    .sort((a: any, b: any) => (order[a.reviewStatus] ?? 1) - (order[b.reviewStatus] ?? 1) || String(b.updatedAt || '').localeCompare(String(a.updatedAt || '')));
});
const rejectedCount = computed(() => materials.value.filter((m: any) => m.reviewStatus === '已驳回').length);
const draftCount = computed(() => materials.value.filter((m: any) => ['未提交', '待初审'].includes(m.reviewStatus)).length);
const inFlightCount = computed(() => materials.value.filter((m: any) => ['审查中', '待复核', '待审批'].includes(m.reviewStatus)).length);

async function load() {
  loading.value = true;
  try {
    const [m, a] = await Promise.all([
      request({ url: '/business/material/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }),
      request({ url: '/business/anchor/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }).catch(() => ({ rows: [] }))
    ]);
    materials.value = (m as any).rows || [];
    anchors.value = (a as any).rows || [];
    if (sel.value) {
      const found = materials.value.find((x: any) => String(x.materialId) === String(sel.value.materialId));
      if (found) bind(found, true);
      else sel.value = null;
    }
  } finally {
    loading.value = false;
  }
}
onMounted(async () => {
  load();
  request({ url: '/business/ai/status', method: 'get', params: { probe: 1 } })
    .then((res: any) => (aiEnabled.value = !!(res?.data?.enabled ?? res?.enabled)))
    .catch(() => (aiEnabled.value = false));
});

/* ===== 选中/绑定 ===== */
const locked = computed(() => !!sel.value && ['待复核', '审查中', '已归档', '待审批'].includes(sel.value.reviewStatus));
const canSubmit = computed(() => !dirty.value && !!sel.value?.selfCheckResult && ['未提交', '已驳回', '待初审'].includes(sel.value?.reviewStatus));
const submitHint = computed(() => {
  if (!sel.value?.selfCheckResult) return '先完成合规自检才能送审';
  if (dirty.value) return '内容有改动，先保存再送审';
  return '送合规复核员审查';
});

function bind(m: any, keepContent = false) {
  sel.value = m;
  binding = true;
  selType.value = m.type || '口播脚本';
  if (!keepContent || !dirty.value) {
    editContent.value = m.content || '';
    dirty.value = false;
  }
  nextTick(() => (binding = false));
  aiVariants.value = [];
  aiIdx.value = 0;
  scan.value = null;
  scanError.value = '';
  rejectNote.value = '';
  if (m.reviewStatus === '已驳回') {
    request({ url: '/business/material/lastReject/' + m.materialId, method: 'get' })
      .then((res: any) => {
        const d = res?.data || {};
        rejectNote.value = d.comment || '复核未通过，请根据提示修改后重新送审。';
      })
      .catch(() => (rejectNote.value = '复核未通过，请修改后重新送审。'));
  }
  scanNow();
}
function pick(m: any) {
  if (sel.value && String(sel.value.materialId) === String(m.materialId)) return;
  bind(m);
}
async function refreshOne(m: any) {
  const res: any = await request({ url: '/business/material/' + m.materialId, method: 'get' });
  const fresh = res?.data;
  if (fresh) {
    const idx = materials.value.findIndex((x: any) => String(x.materialId) === String(fresh.materialId));
    if (idx >= 0) materials.value[idx] = fresh;
    bind(fresh, true);
  }
}

/* ===== 生产链 ===== */
const chain = computed(() => {
  const st = sel.value?.reviewStatus || '';
  const checked = !!sel.value?.selfCheckResult;
  const stage = st === '已归档' ? 3 : ['待复核', '审查中', '待审批'].includes(st) ? 2 : checked ? 1 : 0;
  const labels = ['写作打磨', '合规自检', '送审复核', st === '已驳回' ? '回炉重改' : '归档上架'];
  return labels.map((label, i) => ({
    key: label,
    label,
    state: st === '已驳回' && i === 3 ? 'now reject' : i < stage ? 'done' : i === stage ? 'now' : ''
  }));
});

/* ===== 实时扫描（防抖 + 竞态防护，零写库） ===== */
let binding = false;
watch(editContent, () => {
  if (binding) return;
  dirty.value = true;
  clearTimeout(scanTimer);
  scanTimer = setTimeout(scanNow, 900);
});
watch(selType, () => {
  if (!binding) dirty.value = true;
});
async function scanNow() {
  if (!sel.value || !editContent.value.trim()) return;
  const seq = ++scanSeq;
  const text = editContent.value;
  scanning.value = true;
  scanError.value = '';
  try {
    const res: any = await request({
      url: '/business/engine/preview',
      method: 'post',
      data: { content: text, ownerId: sel.value.ownerId, materialId: sel.value.materialId }
    });
    if (seq !== scanSeq) return;
    const d = res?.data ?? res ?? {};
    const exp = d.explain || {};
    scan.value = {
      riskScore: Number(d.riskScore ?? 0),
      riskLevel: d.riskLevel || '低',
      violationCount: Number(d.violationCount ?? 0),
      traceSteps: d.traceSteps || [],
      hits: exp.hits || [],
      scoreParts: exp.scoreParts || [],
      clauses: exp.clauses || [],
      similar: exp.similar || null
    };
    if (editContent.value !== text) scanNow();
  } catch (e: any) {
    if (seq !== scanSeq) return;
    scan.value = null;
    scanError.value = '扫描服务暂不可用' + (e?.msg ? `：${e.msg}` : '，稍后再试或点「重扫」');
  } finally {
    if (seq === scanSeq) scanning.value = false;
  }
}
const pipelineData = computed(() => {
  const parts = scan.value?.scoreParts || [];
  if (parts.length) return parts.map((p: any) => ({ name: p.algo || p.name || '算法', count: Math.round(Number(p.value) || 0) }));
  return [];
});

/* ===== 命中高亮（textarea 垫层） ===== */
const highlighted = computed(() => {
  const text = editContent.value;
  const hits: any[] = scan.value?.hits || [];
  const marks = hits
    .filter((h) => Number.isFinite(h.start) && Number.isFinite(h.end) && h.end > h.start && h.end <= text.length)
    .sort((a, b) => a.start - b.start);
  const segs: { text: string; hit?: boolean; sev?: string }[] = [];
  let pos = 0;
  for (const h of marks) {
    if (h.start < pos) continue;
    if (h.start > pos) segs.push({ text: text.slice(pos, h.start) });
    segs.push({ text: text.slice(h.start, h.end), hit: true, sev: sevCls(h.severity) });
    pos = h.end;
  }
  if (pos < text.length) segs.push({ text: text.slice(pos) });
  return segs;
});
function syncScroll() {
  if (backdropEl.value && taEl.value) backdropEl.value.scrollTop = taEl.value.scrollTop;
}
function sevCls(sev: string) {
  return sev === '高' ? 'high' : sev === '中' ? 'mid' : 'low';
}
const riskTone = (lv: string) => (lv === '高' ? 'rose' : lv === '中' ? 'orange' : 'green');
function jumpHit(h: any) {
  const ta: any = taEl.value;
  if (!ta || !Number.isFinite(h.start)) return;
  ta.focus();
  ta.setSelectionRange(h.start, h.end);
  const lines = editContent.value.slice(0, h.start).split('\n').length;
  ta.scrollTop = Math.max(0, lines * 22 - ta.clientHeight / 3);
  syncScroll();
}

/* ===== 样式辅助 ===== */
const typeCls = (t: string) => (t === '口播脚本' ? 'gold' : t === '话术' ? 'acc' : 'blue');
const statusCls = (s: string) => {
  if (s === '已归档') return 'green';
  if (s === '已驳回') return 'rose';
  if (s === '审查中' || s === '待复核' || s === '待审批') return 'orange';
  return 'acc';
};
const shortTime = (t: any) => (t ? String(t).slice(5, 16) : '');

/* ===== 保存 / 自检 / 送审（后端硬顺序：先存再自检再送审） ===== */
async function save(silent = false) {
  if (!sel.value || locked.value) return false;
  saving.value = true;
  try {
    await request({ url: '/business/material', method: 'put', data: { ...sel.value, type: selType.value, content: editContent.value, selfCheckResult: '' } });
    sel.value.content = editContent.value;
    sel.value.type = selType.value;
    sel.value.selfCheckResult = '';
    const idx = materials.value.findIndex((x: any) => String(x.materialId) === String(sel.value.materialId));
    if (idx >= 0) {
      materials.value[idx] = { ...materials.value[idx], content: editContent.value, type: selType.value, selfCheckResult: '' };
    }
    dirty.value = false;
    if (!silent) ElMessage.success('已保存');
    return true;
  } catch {
    return false;
  } finally {
    saving.value = false;
  }
}
async function doSelfCheck() {
  if (!sel.value) return;
  checking.value = true;
  try {
    if (dirty.value && !(await save(true))) return;
    const res: any = await request({ url: '/business/material/selfCheck/' + sel.value.materialId, method: 'post' });
    const txt = res?.data || '自检完成';
    sel.value.selfCheckResult = txt;
    const idx = materials.value.findIndex((x: any) => String(x.materialId) === String(sel.value.materialId));
    if (idx >= 0) materials.value[idx] = { ...materials.value[idx], selfCheckResult: txt };
    ElMessage.success(txt);
  } finally {
    checking.value = false;
  }
}
async function doSubmit() {
  if (!sel.value) return;
  try {
    await ElMessageBox.confirm(
      scan.value && scan.value.riskScore >= 40
        ? `当前雷达 ${scan.value.riskScore} 分（${scan.value.riskLevel}风险），仍要送审吗？建议先按右侧命中词改干净。`
        : '确认送审？合规复核员将在审查工作台收到这条任务。',
      '送审确认',
      { confirmButtonText: '送审', cancelButtonText: '再改改', type: 'warning' }
    );
  } catch {
    return;
  }
  submitting.value = true;
  try {
    await request({ url: '/business/material/submit/' + sel.value.materialId, method: 'post' });
    ElMessage.success('已送审，素材进入复核队列');
    await load();
    const found = materials.value.find((x: any) => String(x.materialId) === String(sel.value.materialId));
    if (found) bind(found, true);
  } finally {
    submitting.value = false;
  }
}

/* ===== 新建草稿 ===== */
const add = ref<any>({ visible: false, loading: false, form: { type: '口播脚本', ownerId: undefined, content: '' } });
function openAdd() {
  add.value.form = { type: '口播脚本', ownerId: undefined, content: '' };
  add.value.visible = true;
}
async function doAdd() {
  add.value.loading = true;
  try {
    await request({ url: '/business/material', method: 'post', data: { type: add.value.form.type, ownerId: add.value.form.ownerId, content: add.value.form.content, reviewStatus: '未提交' } });
    add.value.visible = false;
    ElMessage.success('草稿已创建，开写吧');
    await load();
    const rows = materials.value.filter((x: any) => String(x.content || '').slice(0, 20) === add.value.form.content.slice(0, 20));
    if (rows.length) bind(rows[rows.length - 1]);
  } finally {
    add.value.loading = false;
  }
}

/* ===== AI 多风格改写 ===== */
async function doPolish() {
  aiLoading.value = true;
  try {
    const focus = (scan.value?.hits || []).slice(0, 5).map((h: any) => h.word || h.raw).join('、') || '';
    const res: any = await request({ url: '/business/ai/polish', method: 'post', timeout: 120000, data: { content: editContent.value, draft: editContent.value, focus } });
    const d = res?.data ?? res ?? {};
    const vs = d.variants && d.variants.length ? d.variants : d.text ? [{ style: '推荐版', text: d.text }] : [];
    if (!vs.length) {
      ElMessage.warning('AI 没有返回可用改写');
      return;
    }
    aiVariants.value = vs.map((v: any) => ({ style: v.style || '改写版', text: v.text || '' }));
    aiIdx.value = 0;
  } catch (e: any) {
    ElMessage.error(e?.msg || 'AI 服务暂不可用，可先按雷达命中词手动改');
  } finally {
    aiLoading.value = false;
  }
}
function applyAi() {
  const v = aiVariants.value[aiIdx.value];
  if (!v) return;
  editContent.value = v.text;
  aiVariants.value = [];
  ElMessage.success('已填回编辑器，记得保存并自检');
}
</script>

<style lang="scss" scoped>
.st-page { display: flex; flex-direction: column; gap: 12px; min-height: 100%; }

/* ===== 头部 ===== */
.st-head { display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap; }
.hd-l { display: flex; align-items: baseline; gap: 10px; }
.hd-l h2 { margin: 0; font-size: 19px; color: var(--text); }
.hd-l .spark { color: var(--gold, #d4a017); }
.hd-l .sub { font-size: 12px; color: var(--mut); }
.hd-r { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.pill { font-size: 11px; border-radius: 20px; padding: 3px 10px; border: 1px solid var(--line-soft); }
.pill.rose { color: var(--rose, #e5484d); border-color: rgba(229, 72, 77, 0.35); background: rgba(229, 72, 77, 0.08); }
.pill.acc { color: var(--accent-t); border-color: var(--a40); background: var(--a10); }
.pill.orange { color: var(--orange, #f59e0b); border-color: rgba(245, 158, 11, 0.35); background: rgba(245, 158, 11, 0.08); }

.btn { border: 1px solid var(--line-soft); background: var(--panel); color: var(--text); border-radius: 8px; padding: 6px 14px; font-size: 12.5px; cursor: pointer; transition: all 0.15s; }
.btn:hover:not(:disabled) { border-color: var(--a40); }
.btn.primary { background: var(--accent); border-color: var(--accent); color: #fff; }
.btn.primary:hover:not(:disabled) { filter: brightness(1.08); }
.btn:disabled { opacity: 0.45; cursor: not-allowed; }
.btn.wide { width: 100%; }

/* ===== 生产链 ===== */
.st-chain { display: flex; align-items: center; gap: 4px; flex-wrap: wrap; border: 1px solid var(--line-soft); background: linear-gradient(170deg, var(--panel2), var(--panel)); border-radius: 12px; padding: 10px 16px; }
.ch-step { display: flex; align-items: center; gap: 7px; font-size: 12px; color: var(--mut); }
.ch-step .dot { width: 20px; height: 20px; border-radius: 50%; display: inline-flex; align-items: center; justify-content: center; border: 1px solid var(--line-soft); font-size: 11px; background: var(--chip-bg); }
.ch-step.done .dot { background: var(--emerald, #34d399); border-color: var(--emerald, #34d399); color: #06281c; }
.ch-step.done { color: var(--sub); }
.ch-step.now .dot { background: var(--accent); border-color: var(--accent); color: #fff; box-shadow: 0 0 0 4px var(--a10); }
.ch-step.now { color: var(--accent-t); font-weight: 600; }
.ch-step.now.reject .dot { background: var(--rose, #e5484d); border-color: var(--rose, #e5484d); box-shadow: 0 0 0 4px rgba(229, 72, 77, 0.12); }
.ch-step .ln { width: 34px; height: 1px; background: var(--line-soft); margin: 0 8px; }
.ch-tip { margin-left: auto; font-size: 11.5px; color: var(--rose, #e5484d); background: rgba(229, 72, 77, 0.08); border-radius: 6px; padding: 3px 10px; }

/* ===== 三栏主区 ===== */
.st-main { display: grid; grid-template-columns: minmax(230px, 300px) minmax(0, 1fr) minmax(280px, 360px); gap: 12px; align-items: stretch; }
@media (max-width: 1280px) { .st-main { grid-template-columns: 1fr; } .st-queue { max-height: 320px; } }

/* 左栏队列 */
.st-queue { display: flex; flex-direction: column; border: 1px solid var(--line-soft); background: linear-gradient(170deg, var(--panel2), var(--panel)); border-radius: 12px; overflow: hidden; max-height: calc(100vh - 250px); }
.q-head { padding: 10px 12px 6px; }
.q-search { width: 100%; box-sizing: border-box; border: 1px solid var(--line-soft); background: var(--chip-bg); border-radius: 8px; padding: 6px 10px; font-size: 12px; color: var(--text); outline: none; }
.q-search:focus { border-color: var(--a40); }
.q-filters { display: flex; flex-wrap: wrap; gap: 5px; padding: 4px 12px 8px; border-bottom: 1px solid var(--line-soft); }
.q-chip { border: 1px solid var(--line-soft); background: transparent; color: var(--mut); border-radius: 7px; padding: 2px 8px; font-size: 11px; cursor: pointer; }
.q-chip.on { border-color: var(--accent); background: var(--a10); color: var(--accent-t); }
.q-list { overflow-y: auto; padding: 8px; display: flex; flex-direction: column; gap: 8px; }
.q-item { border: 1px solid var(--line-soft); border-radius: 10px; padding: 9px 11px; cursor: pointer; transition: border-color 0.15s, background 0.15s; background: var(--panel); }
.q-item:hover { border-color: var(--a40); }
.q-item.on { border-color: var(--accent); background: var(--a10); }
.qi-top { display: flex; align-items: center; gap: 6px; margin-bottom: 5px; }
.tg, .st { font-size: 10.5px; border-radius: 5px; padding: 1px 7px; border: 1px solid var(--line-soft); color: var(--mut); white-space: nowrap; }
.tg.gold { color: var(--gold, #d4a017); border-color: rgba(212, 160, 23, 0.4); }
.tg.acc { color: var(--accent-t); border-color: var(--a40); }
.tg.blue { color: #60a5fa; border-color: rgba(96, 165, 250, 0.4); }
.st.green { color: var(--emerald, #34d399); border-color: rgba(52, 211, 153, 0.4); }
.st.rose { color: var(--rose, #e5484d); border-color: rgba(229, 72, 77, 0.4); }
.st.orange { color: var(--orange, #f59e0b); border-color: rgba(245, 158, 11, 0.4); }
.st.acc { color: var(--accent-t); border-color: var(--a40); }
.qi-top .owner { margin-left: auto; font-size: 10.5px; color: var(--faint); }
.qi-body { font-size: 12px; color: var(--sub); line-height: 1.5; }
.qi-foot { display: flex; justify-content: space-between; margin-top: 6px; font-size: 10.5px; color: var(--faint); }
.qi-foot .chk.ok { color: var(--emerald, #34d399); }
.q-empty { font-size: 12px; color: var(--mut); text-align: center; padding: 18px 8px; }

/* 中栏编辑器 */
.st-editor { display: flex; flex-direction: column; border: 1px solid var(--line-soft); background: linear-gradient(170deg, var(--panel2), var(--panel)); border-radius: 12px; padding: 12px 14px; min-height: 420px; }
.ed-head { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.ed-type { border: 1px solid var(--line-soft); background: var(--chip-bg); color: var(--text); border-radius: 7px; padding: 3px 8px; font-size: 12px; outline: none; }
.dirty-flag { font-size: 11px; color: var(--orange, #f59e0b); }
.flex-sp { flex: 1; }
.risk-mini { font-size: 11px; }
.risk-mini.rose { color: var(--rose, #e5484d); }
.risk-mini.orange { color: var(--orange, #f59e0b); }
.risk-mini.green { color: var(--emerald, #34d399); }
.banner { display: flex; gap: 8px; align-items: flex-start; border-radius: 8px; padding: 8px 12px; font-size: 12px; margin-bottom: 8px; line-height: 1.55; }
.banner b { flex: none; font-size: 11px; border-radius: 5px; padding: 1px 7px; margin-top: 1px; }
.banner.rose { background: rgba(229, 72, 77, 0.08); border: 1px solid rgba(229, 72, 77, 0.3); color: var(--sub); }
.banner.rose b { background: var(--rose, #e5484d); color: #fff; }
.banner.orange { background: rgba(245, 158, 11, 0.08); border: 1px solid rgba(245, 158, 11, 0.3); color: var(--sub); }
.banner.orange b { background: var(--orange, #f59e0b); color: #3a2606; }

.ed-wrap { position: relative; flex: 1; min-height: 320px; border: 1px solid var(--line-soft); border-radius: 10px; overflow: hidden; background: var(--panel); }
.ed-wrap.locked { background: var(--chip-bg); }
.ed-backdrop, .ed-ta { position: absolute; inset: 0; margin: 0; padding: 14px 16px; font: 14px/22px ui-monospace, 'Cascadia Mono', Consolas, monospace; white-space: pre-wrap; word-wrap: break-word; overflow-wrap: break-word; border: 0; box-sizing: border-box; overflow-y: auto; }
.ed-backdrop { color: var(--text); pointer-events: none; background: transparent; }
.ed-ta { background: transparent; color: transparent; caret-color: var(--text); resize: none; outline: none; }
.ed-ta::placeholder { color: var(--faint); }
.mk { border-radius: 3px; font-weight: 600; }
.mk.high { background: rgba(229, 72, 77, 0.32); box-shadow: inset 0 -2px 0 var(--rose, #e5484d); }
.mk.mid { background: rgba(245, 158, 11, 0.28); box-shadow: inset 0 -2px 0 var(--orange, #f59e0b); }
.mk.low { background: rgba(96, 165, 250, 0.25); box-shadow: inset 0 -2px 0 #60a5fa; }
.algo-row { display: flex; align-items: center; gap: 8px; font-size: 11px; margin-bottom: 5px; }
.algo-row .an { width: 68px; color: var(--mut); flex: none; }
.algo-row .ab { flex: 1; height: 6px; border-radius: 3px; background: var(--chip-bg); overflow: hidden; }
.algo-row .ab i { display: block; height: 100%; background: linear-gradient(90deg, var(--accent), var(--blue, #60a5fa)); border-radius: 3px; transition: width 0.3s; }
.algo-row .av { width: 26px; text-align: right; color: var(--sub); font-variant-numeric: tabular-nums; }
.ed-foot { display: flex; align-items: center; gap: 8px; padding-top: 10px; }
.cnt, .hits-cnt { font-size: 11.5px; color: var(--faint); }
.why { font-size: 11.5px; color: var(--orange, #f59e0b); background: rgba(245, 158, 11, 0.1); border-radius: 6px; padding: 2px 9px; }
.hits-cnt { color: var(--rose, #e5484d); }
.ed-empty { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 8px; color: var(--mut); font-size: 13px; }
.ed-empty .spark { font-size: 22px; color: var(--gold, #d4a017); }

/* 右栏雷达 */
.st-radar { display: flex; flex-direction: column; gap: 10px; border: 1px solid var(--line-soft); background: linear-gradient(170deg, var(--panel2), var(--panel)); border-radius: 12px; padding: 12px 14px; max-height: calc(100vh - 250px); overflow-y: auto; }
.rd-head { display: flex; align-items: center; gap: 8px; }
.rd-head .t { font-size: 13.5px; font-weight: 600; color: var(--text); }
.st-scanning { font-size: 10.5px; color: var(--faint); border: 1px solid var(--line-soft); border-radius: 10px; padding: 1px 8px; }
.st-scanning.on { color: var(--emerald, #34d399); border-color: rgba(52, 211, 153, 0.4); animation: pulse 1s infinite; }
@keyframes pulse { 50% { opacity: 0.5; } }
.mini { margin-left: auto; font-size: 11px; border: 1px solid var(--line-soft); background: transparent; color: var(--mut); border-radius: 6px; padding: 2px 9px; cursor: pointer; }
.mini:hover:not(:disabled) { color: var(--accent-t); border-color: var(--a40); }
.rd-empty { font-size: 12px; color: var(--mut); padding: 16px 0; }
.rd-empty.err { color: var(--rose, #e5484d); }

.gauge-row { display: flex; align-items: center; gap: 14px; }
.gauge { width: 84px; height: 84px; transform: rotate(-90deg); }
.gauge .bg { fill: none; stroke: var(--chip-bg); stroke-width: 9; }
.gauge .fg { fill: none; stroke-width: 9; stroke-linecap: round; transition: stroke-dasharray 0.4s; }
.gauge .fg.green { stroke: var(--emerald, #34d399); }
.gauge .fg.orange { stroke: var(--orange, #f59e0b); }
.gauge .fg.rose { stroke: var(--rose, #e5484d); }
.gauge-num b { display: block; font-size: 28px; line-height: 1; font-variant-numeric: tabular-nums; }
.gauge-num b.green { color: var(--emerald, #34d399); }
.gauge-num b.orange { color: var(--orange, #f59e0b); }
.gauge-num b.rose { color: var(--rose, #e5484d); }
.gauge-num span { font-size: 11.5px; color: var(--mut); }

.rd-sec { border-top: 1px dashed var(--line-soft); padding-top: 9px; }
.rs-h { font-size: 12px; color: var(--sub); margin-bottom: 6px; }
.rs-h em { font-style: normal; color: var(--faint); margin-left: 4px; }
.rs-h .off { color: var(--rose, #e5484d); font-size: 10.5px; }
.rs-empty { font-size: 11.5px; color: var(--emerald, #34d399); }
.hit-row { display: flex; align-items: center; gap: 7px; font-size: 11.5px; padding: 4px 6px; border-radius: 6px; cursor: pointer; }
.hit-row:hover { background: var(--chip-bg); }
.hit-row .hw { color: var(--text); font-weight: 600; }
.hit-row .hr { color: var(--faint); margin-left: auto; max-width: 130px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.sev { font-size: 10px; border-radius: 4px; padding: 0 5px; flex: none; }
.sev.high { color: var(--rose, #e5484d); background: rgba(229, 72, 77, 0.12); }
.sev.mid { color: var(--orange, #f59e0b); background: rgba(245, 158, 11, 0.12); }
.sev.low { color: #60a5fa; background: rgba(96, 165, 250, 0.12); }
.law-row { font-size: 11.5px; margin-bottom: 6px; color: var(--mut); line-height: 1.5; }
.law-row b { display: block; color: var(--sub); font-weight: 600; }
.sim-row { font-size: 11.5px; color: var(--mut); }
.sim-c { margin: 4px 0 0; color: var(--faint); }
.ai-sec .ai-tip { font-size: 11px; color: var(--faint); margin: 6px 0 0; }
.ai-tabs { display: flex; gap: 6px; flex-wrap: wrap; margin-bottom: 6px; }
.ai-tab { font-size: 11px; border: 1px solid var(--line-soft); background: transparent; color: var(--mut); border-radius: 7px; padding: 2px 9px; cursor: pointer; }
.ai-tab.on { border-color: var(--accent); background: var(--a10); color: var(--accent-t); }
.ai-text { font-size: 12.5px; color: var(--sub); line-height: 1.65; background: var(--chip-bg); border: 1px dashed var(--line-soft); border-radius: 8px; padding: 10px 12px; white-space: pre-wrap; }
.ai-acts { display: flex; gap: 8px; margin-top: 8px; }

/* 新建弹窗 */
.ad-row { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; }
.ad-lb { font-size: 12px; color: var(--mut); }
</style>

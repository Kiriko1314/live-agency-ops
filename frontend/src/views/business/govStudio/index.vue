<template>
  <div class="gv-page" v-loading="loading">
    <!-- ═ 治理光墙：全平台唯一能看系统底牌的人 ═ -->
    <section class="gv-band">
      <div class="band-id">
        <div class="eyebrow">GOVERNANCE NEXUS</div>
        <h1>治理中枢</h1>
        <div class="who">规则从这里生效 · 流程在这里终审 · 全链由我体检</div>
      </div>
      <div class="band-wall">
        <div class="wall-h">
          <span>系统体检光墙</span>
          <button class="mini" :disabled="scanning" @click="runScan">{{ scanning ? '体检中…' : (scan ? '重新体检' : '开始体检') }}</button>
        </div>
        <div class="wall-grid">
          <div v-if="!scan && !scanning" class="wall-hint">点右上「开始体检」点亮 6 个节点：数据库 / 审查引擎 / 规则依据 / AI / 流程中心 / 业务数据，全平台健康度一眼看全。</div>
          <div v-for="h in healthItems" :key="h.key" class="wall-node" :class="h.status || 'idle'" @click="runScan">
            <span class="halo"></span>
            <b>{{ h.name }}</b>
            <span class="v">{{ h.value }}</span>
          </div>
        </div>
        <div class="wall-chains" v-if="scan">
          <div v-for="c in chainBars" :key="c.chain" class="cbar">
            <span class="cl">{{ c.chain }}</span>
            <span class="ct"><i :class="{ half: c.pass < c.total }" :style="{ width: (c.pass / c.total) * 100 + '%' }"></i></span>
            <span class="cn" :class="{ bad: c.pass < c.total }">{{ c.pass }}/{{ c.total }}</span>
          </div>
        </div>
      </div>
    </section>

    <div class="gv-body">
      <!-- ═ 规则矩阵：词库即火力网，点亮/熄灭直接改审查引擎 ═ -->
      <section class="gv-matrix">
        <div class="mx-head">
          <div><h2>规则矩阵</h2><span class="sub">点词条调等级/权重、发布/熄灭；新增点右上「＋ 新增词条」，全部实时进审查引擎并留痕</span></div>
          <div class="mx-tools">
            <input v-model="ruleKw" class="mx-search" placeholder="搜风险词…" />
            <span class="mx-stat"><b>{{ rules.filter(r => r.enabled === 1).length }}</b> 亮 / {{ rules.length }} 总</span>
            <button class="mini add" @click="openAdd">＋ 新增词条</button>
          </div>
        </div>
        <div class="mx-edit" v-if="editSel">
          <span class="me-word">{{ editSel.pattern }}</span>
          <select v-model="editSel.type" class="me-sel"><option v-for="t in typeOptions" :key="t" :value="t">{{ t }}</option></select>
          <select v-model="editSel.severity" class="me-sel sev-sel"><option value="高">高危</option><option value="中">中危</option><option value="低">低危</option></select>
          <input v-model.number="editSel.weight" class="me-num" type="number" min="1" max="100" title="加权权重" />
          <button class="act save" :disabled="busy" @click="saveEdit">保存修改</button>
          <button class="act app" v-if="editSel.enabled !== 1" :disabled="busy" @click="setRuleState(editSel, 1)">发布点亮</button>
          <button class="act ret" v-else :disabled="busy" @click="setRuleState(editSel, 0)">停用熄灭</button>
          <button class="act x" @click="editSel = null">收起</button>
        </div>
        <div class="mx-grid">
          <div v-for="g in ruleGroups" :key="g.name" class="mx-card">
            <div class="mx-card-h"><span class="dot"></span>{{ g.name }}<em>{{ g.on }}/{{ g.list.length }} 启用</em></div>
            <div class="chips">
              <button
                v-for="r in g.list"
                :key="String(r.ruleId)"
                class="chip"
                :class="[r.enabled === 1 ? 'lit' : 'dim', 'sev-' + (r.severity || '低'), { busy: r._busy }]"
                :title="r.enabled === 1 ? '点击调整或停用' : '点击调整或发布'"
                @click="selectChip(r)"
              >{{ r.pattern }}</button>
            </div>
          </div>
          <p v-if="!ruleGroups.length" class="mx-empty">没有匹配的规则词条。</p>
        </div>
      </section>

      <!-- ═ 审批卡片堆：一次一张，批完自动沉底 ═ -->
      <section class="gv-inbox">
        <div class="ib-head">
          <h2>终审收件箱<em v-if="pendings.length" class="badge">{{ pendings.length }}</em></h2>
          <span class="lk" @click="showAll = !showAll">{{ showAll ? '只看待办' : '全部流程单' }}</span>
        </div>
        <div class="ib-stack">
          <template v-if="!showAll">
            <div v-for="it in pendings" :key="String(it.request_id)" class="ib-card" :class="[{ open: sel && String(sel.request_id) === String(it.request_id) }, 't-' + it.type]">
              <div class="ib-top" @click="pick(it)">
                <span class="ribbon">{{ typeLabel[it.type] || it.type }}</span>
                <span class="ttl">{{ it.title }}</span>
                <span class="from">{{ it.initiator_name || roleLabel[it.initiator_role] || it.initiator_role }}</span>
              </div>
              <div v-if="sel && String(sel.request_id) === String(it.request_id)" class="ib-open">
                <div class="pv-row" v-for="(v, k) in payloadRows" :key="k"><span class="pk">{{ k }}</span><span class="pv">{{ v }}</span></div>
                <div class="ib-note">
                  <span class="tagline" v-if="sel.type === 'RULE_CHANGE'">批准后新词立即进审查引擎（v1 · 已发布），并通知经理与运营。</span>
                  <span class="tagline" v-else-if="sel.type === 'EXCEPTION'">提交回执后流转运营经理确认闭环。</span>
                  <textarea v-model="comment" rows="2" placeholder="审批意见（退回必填）…"></textarea>
                </div>
                <div class="ib-acts">
                  <button class="act ret" :disabled="busy" @click="doReturn">退回</button>
                  <button class="act app" :disabled="busy" @click="doApprove">{{ approveLabel }}</button>
                </div>
              </div>
            </div>
            <p v-if="!pendings.length" class="ib-empty">收件箱清空。当前没有需要你终审的流程单。</p>
          </template>
          <template v-else>
            <div v-for="it in allItems.slice(0, 30)" :key="'a' + it.request_id" class="ib-row" :class="'t-' + it.type" @click="pick(it)">
              <span class="ribbon">{{ typeLabel[it.type] || it.type }}</span>
              <span class="ttl">{{ it.title }}</span>
              <span class="stt" :class="stCls(it.status)">{{ statusLabel[it.status] || it.status }}</span>
            </div>
          </template>
        </div>
        <div class="ib-scan" v-if="scan && (scan.consistency.bad > 0 || badChains.length)">
          <div class="sc-h">待销项 · 点击直达处理页</div>
          <div v-for="(c, i) in badChains.concat(scan.consistency.items.filter(x => x.status === 'warn'))" :key="'x' + i" class="sc-row" @click="go(c.path)">
            <span class="sn">{{ c.rule || c.name }}</span><span class="sv">{{ c.count }} 项 →</span>
          </div>
        </div>
      </section>
    </div>

    <el-dialog v-model="addDlg" title="新增违禁词条（直接进审查引擎）" width="560px" append-to-body>
      <div class="ad-row"><span>风险词 *</span><input v-model="addForm.pattern" placeholder="如：无效退款" /></div>
      <div class="ad-row">
        <span>词包 *</span>
        <select v-model="addForm.packId"><option v-for="p in packs" :key="String(p.packId)" :value="p.packId">{{ p.packName }}</option></select>
        <span>违规类型 *</span>
        <select v-model="addForm.type"><option v-for="t in typeOptions" :key="t" :value="t">{{ t }}</option></select>
      </div>
      <div class="ad-row">
        <span>严重度 *</span>
        <select v-model="addForm.severity"><option value="高">高</option><option value="中">中</option><option value="低">低</option></select>
        <span>权重 *</span>
        <input v-model.number="addForm.weight" type="number" min="1" max="100" class="ad-num" />
        <label class="ad-pub"><input type="checkbox" v-model="addPub" />保存后立即发布</label>
      </div>
      <template #footer>
        <button class="act ret" @click="addDlg = false">取消</button>
        <button class="act app" :disabled="!addForm.pattern.trim() || !addForm.packId || adding" @click="doAdd">{{ adding ? '入库中…' : '确认入库' }}</button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="GovStudio" lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import request from '@/utils/request';
import { safePush } from '@/utils/navigation';

const router = useRouter();
const loading = ref(false);
const pendings = ref<any[]>([]);
const allItems = ref<any[]>([]);
const showAll = ref(false);
const sel = ref<any>(null);
const comment = ref('');
const busy = ref(false);
const rules = ref<any[]>([]);
const ruleKw = ref('');
const packs = ref<any[]>([]);
const editSel = ref<any>(null);
const addDlg = ref(false);
const adding = ref(false);
const addPub = ref(true);
const addForm = ref<any>({});
const typeOptions = computed(() => {
  const set = new Set<string>(rules.value.map((r: any) => r.type).filter(Boolean));
  ['敏感词', '绝对化用语', '医疗功效', '站外导流', '价格促销', '金融承诺'].forEach((t) => set.add(t));
  return [...set];
});
const scan = ref<any>(null);
const scanning = ref(false);

const typeLabel: any = { PUBLISH: '上播申请', RULE_CHANGE: '规则变更', EXCEPTION: '异常处置' };
const statusLabel: any = { PENDING_ADMIN: '待我终审', PENDING_MANAGER: '待经理', PENDING_HANDLER: '待处置', RETURNED: '已退回', APPROVED: '已通过', PUBLISHED: '已发布', COMPLETED: '已完成', CLOSED: '已闭环' };
const roleLabel: any = { admin: '管理员', manager: '运营经理', operator: '内容操作员', rechecker: '合规复核员' };

const healthItems = computed(() => scan.value?.health?.items || []);
const chainBars = computed(() => {
  const items = scan.value?.compliance?.items || [];
  const map: Record<string, { chain: string; pass: number; total: number }> = {};
  for (const it of items) {
    const g = (map[it.chain] = map[it.chain] || { chain: it.chain, pass: 0, total: 0 });
    g.total++;
    if (it.pass) g.pass++;
  }
  return Object.values(map);
});
const badChains = computed(() => (scan.value?.compliance?.items || []).filter((x: any) => !x.pass));
const approveLabel = computed(() => (sel.value?.type === 'RULE_CHANGE' ? '批准发布' : sel.value?.type === 'EXCEPTION' ? '提交回执' : '通过'));
const payloadRows = computed(() => {
  const p = sel.value?.payload;
  if (!p) return { 说明: '无附加内容' };
  let obj: any = p;
  if (typeof p === 'string') { try { obj = JSON.parse(p); } catch { return { 内容: p }; } }
  const map: any = { pattern: '新增风险词', ruleType: '规则类型', severity: '风险等级', reason: '变更理由', note: '备注说明', materialId: '关联素材', scheduleId: '关联排期', assigneeRole: '处置方', deadline: '期限', result: '处置结果' };
  const out: any = {};
  Object.keys(obj).forEach((k) => {
    const v = obj[k];
    if (v !== null && v !== undefined && v !== '') out[map[k] || k] = String(v);
  });
  return out;
});
const ruleGroups = computed(() => {
  const kw = ruleKw.value.trim();
  const map: Record<string, any[]> = {};
  for (const r of rules.value) {
    if (kw && !String(r.pattern || '').includes(kw) && !String(r.type || '').includes(kw)) continue;
    const g = (map[r.type || '未分类'] = map[r.type || '未分类'] || []);
    g.push(r);
  }
  return Object.entries(map)
    .map(([name, list]) => ({ name, list, on: list.filter((x: any) => x.enabled === 1).length }))
    .sort((a, b) => b.list.length - a.list.length)
    .slice(0, 12);
});

const stCls = (s: string) => (['PUBLISHED', 'COMPLETED', 'CLOSED', 'APPROVED'].includes(s) ? 'ok' : s === 'RETURNED' ? 'bad' : 'mid');

async function loadWf() {
  const [p, a] = await Promise.all([
    request({ url: '/business/workflow/list', method: 'get', params: { box: 'pending' } }),
    request({ url: '/business/workflow/list', method: 'get', params: { box: 'all' } })
  ]);
  pendings.value = (p as any).data?.items || [];
  allItems.value = (a as any).data?.items || [];
}
async function loadRules() {
  const res: any = await request({ url: '/business/rule/list', method: 'get', params: { pageNum: 1, pageSize: 999 } });
  rules.value = res.rows || [];
}
async function loadPacks() {
  try {
    const res: any = await request({ url: '/business/rulePack/list', method: 'get', params: { pageNum: 1, pageSize: 99 } });
    packs.value = (res.rows || []).filter((p: any) => p.enabled === 1);
  } catch { packs.value = []; }
}
async function refreshAll() {
  loading.value = true;
  try { await Promise.all([loadWf(), loadRules(), loadPacks()]); } finally { loading.value = false; }
}
onMounted(refreshAll);

async function pick(it: any) {
  if (sel.value && String(sel.value.request_id) === String(it.request_id)) { sel.value = null; return; }
  try {
    const res: any = await request({ url: `/business/workflow/${it.request_id}`, method: 'get' });
    sel.value = res.data;
    comment.value = '';
  } catch (e: any) { ElMessage.error(e?.msg || '流程详情加载失败'); }
}
async function doApprove() {
  if (!sel.value) return;
  busy.value = true;
  try {
    const res: any = await request({ url: `/business/workflow/${sel.value.request_id}/approve`, method: 'post', data: { comment: comment.value } });
    ElMessage.success(res.msg || '已处理');
    sel.value = null;
    await loadWf();
    await loadRules();
  } catch (e: any) { ElMessage.error(e?.msg || '处理失败'); } finally { busy.value = false; }
}
async function doReturn() {
  if (!sel.value) return;
  if (!comment.value.trim()) { ElMessage.warning('退回必须写清原因'); return; }
  busy.value = true;
  try {
    await request({ url: `/business/workflow/${sel.value.request_id}/return`, method: 'post', data: { comment: comment.value } });
    ElMessage.success('已退回发起人');
    sel.value = null;
    await loadWf();
  } catch (e: any) { ElMessage.error(e?.msg || '退回失败'); } finally { busy.value = false; }
}
async function toggleRule(r: any, next: number) {
  if (r._busy) return;
  r._busy = true;
  try {
    await request({ url: `/business/rule/${next === 1 ? 'publish' : 'retire'}/${r.ruleId}`, method: 'post' });
    ElMessage.success(next === 1 ? `「${r.pattern}」已发布，引擎即刻生效` : `「${r.pattern}」已停用，引擎不再命中`);
    r.enabled = next;
  } catch (e: any) { ElMessage.error(e?.msg || '操作失败'); } finally { r._busy = false; }
}
function selectChip(r: any) {
  editSel.value = editSel.value && String(editSel.value.ruleId) === String(r.ruleId) ? null : { ...r };
}
async function setRuleState(r: any, next: number) {
  await toggleRule(rules.value.find((x: any) => String(x.ruleId) === String(r.ruleId)) || r, next);
  if (editSel.value) editSel.value.enabled = next;
}
async function saveEdit() {
  const e = editSel.value;
  if (!e) return;
  busy.value = true;
  try {
    await request({ url: '/business/rule', method: 'put', data: { ruleId: e.ruleId, packId: e.packId, pattern: e.pattern, type: e.type, severity: e.severity, weight: e.weight, enabled: e.enabled } });
    ElMessage.success(`「${e.pattern}」已更新（类型/等级/权重即时生效）`);
    await loadRules();
    const fresh = rules.value.find((x: any) => String(x.ruleId) === String(e.ruleId));
    if (fresh) editSel.value = { ...fresh };
  } catch (err: any) { ElMessage.error(err?.msg || '保存失败'); } finally { busy.value = false; }
}
function openAdd() {
  addForm.value = { pattern: '', packId: packs.value[0]?.packId, type: typeOptions.value[0] || '敏感词', severity: '中', weight: 10 };
  addDlg.value = true;
}
async function doAdd() {
  adding.value = true;
  try {
    await request({ url: '/business/rule', method: 'post', data: { ...addForm.value, enabled: addPub.value ? 1 : 0 } });
    ElMessage.success(addPub.value ? `「${addForm.value.pattern}」已入库并发布进引擎` : `「${addForm.value.pattern}」已入库（未发布）`);
    addDlg.value = false;
    await loadRules();
  } catch (e: any) { ElMessage.error(e?.msg || '入库失败'); } finally { adding.value = false; }
}
async function runScan() {
  if (scanning.value) return;
  scanning.value = true;
  try {
    const res: any = await request({ url: '/business/diagnostics/selfCheck', method: 'get' });
    scan.value = res.data;
  } catch (e: any) { ElMessage.error(e?.msg || '体检失败'); } finally { scanning.value = false; }
}
function go(path: string) { if (path) safePush(router, path); }
</script>

<style lang="scss" scoped>
.gv-page { display: flex; flex-direction: column; gap: 14px; min-height: 100%; }

/* ═ 治理光墙 ═ */
.gv-band { display: grid; grid-template-columns: minmax(260px, 1fr) minmax(0, 2fr); gap: 18px; border: 1px solid var(--line-soft); border-radius: 16px; padding: 18px 22px; background: radial-gradient(120% 140% at 8% 0%, rgba(59, 130, 246, 0.14), transparent 55%), linear-gradient(170deg, var(--panel2), var(--panel)); }
.band-id .eyebrow { font-size: 10px; letter-spacing: 3px; color: var(--blue, #3b82f6); opacity: 0.85; }
.band-id h1 { margin: 4px 0 6px; font-size: 24px; color: var(--text); }
.band-id .who { font-size: 11.5px; color: var(--mut); line-height: 1.7; }
.band-wall { display: flex; flex-direction: column; gap: 10px; }
.wall-h { display: flex; justify-content: space-between; align-items: center; font-size: 12px; color: var(--sub); }
.mini { font-size: 11px; border: 1px solid var(--a40); color: var(--accent-t); background: transparent; border-radius: 6px; padding: 2px 10px; cursor: pointer; }
.mini:disabled { opacity: 0.5; }
.wall-grid { display: grid; grid-template-columns: repeat(6, 1fr); gap: 8px; }
.wall-hint { grid-column: 1/-1; font-size: 11.5px; color: var(--mut); border: 1px dashed var(--line-soft); border-radius: 10px; padding: 14px 16px; line-height: 1.7; }
@media (max-width: 1100px) { .gv-band { grid-template-columns: 1fr; } .wall-grid { grid-template-columns: repeat(3, 1fr); } }
.wall-node { position: relative; border: 1px solid var(--line-soft); border-radius: 10px; padding: 9px 8px 7px; display: flex; flex-direction: column; gap: 3px; cursor: pointer; overflow: hidden; background: var(--chip-bg); }
.wall-node b { font-size: 11.5px; color: var(--sub); }
.wall-node .v { font-size: 10.5px; color: var(--faint); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.wall-node .halo { position: absolute; top: 7px; right: 7px; width: 8px; height: 8px; border-radius: 50%; background: var(--faint); }
.wall-node.ok .halo { background: var(--emerald, #34d399); box-shadow: 0 0 8px var(--emerald, #34d399); }
.wall-node.warn .halo { background: var(--orange, #f59e0b); box-shadow: 0 0 8px var(--orange, #f59e0b); }
.wall-node.bad .halo { background: var(--rose, #e5484d); box-shadow: 0 0 8px var(--rose, #e5484d); }
.wall-node.ok { border-color: rgba(52, 211, 153, 0.35); }
.wall-chains { display: flex; flex-direction: column; gap: 5px; }
.cbar { display: flex; align-items: center; gap: 8px; font-size: 11px; }
.cbar .cl { width: 52px; color: var(--mut); flex: none; }
.cbar .ct { flex: 1; height: 5px; border-radius: 3px; background: var(--chip-bg); overflow: hidden; }
.cbar .ct i { display: block; height: 100%; background: var(--emerald, #34d399); border-radius: 3px; }
.cbar .ct i.half { background: var(--orange, #f59e0b); }
.cbar .cn { width: 34px; text-align: right; color: var(--emerald, #34d399); flex: none; }
.cbar .cn.bad { color: var(--orange, #f59e0b); }

/* ═ 主体两区 ═ */
.gv-body { display: grid; grid-template-columns: minmax(0, 1.5fr) minmax(320px, 1fr); gap: 14px; align-items: start; }
@media (max-width: 1200px) { .gv-body { grid-template-columns: 1fr; } }

.gv-matrix { border: 1px solid var(--line-soft); border-radius: 16px; padding: 16px 18px; background: linear-gradient(170deg, var(--panel2), var(--panel)); }
.mx-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 12px; flex-wrap: wrap; margin-bottom: 12px; }
.mx-head h2 { margin: 0; font-size: 16px; color: var(--text); }
.mx-head .sub { font-size: 11px; color: var(--mut); }
.mx-tools { display: flex; align-items: center; gap: 10px; }
.mx-search { border: 1px solid var(--line-soft); background: var(--chip-bg); border-radius: 8px; padding: 5px 10px; font-size: 12px; color: var(--text); outline: none; width: 150px; }
.mx-search:focus { border-color: var(--a40); }
.mx-stat { font-size: 11px; color: var(--faint); }
.mx-stat b { color: var(--emerald, #34d399); }
.mx-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 10px; max-height: 62vh; overflow-y: auto; }
.mx-card { border: 1px solid var(--line-soft); border-radius: 12px; padding: 10px 12px; background: var(--panel); }
.mx-card-h { font-size: 12.5px; color: var(--sub); display: flex; align-items: center; gap: 6px; margin-bottom: 8px; }
.mx-card-h .dot { width: 7px; height: 7px; border-radius: 50%; background: var(--blue, #3b82f6); box-shadow: 0 0 6px var(--blue, #3b82f6); }
.mx-card-h em { margin-left: auto; font-style: normal; font-size: 10.5px; color: var(--faint); }
.chips { display: flex; flex-wrap: wrap; gap: 6px; }
.chip { font-size: 11.5px; border-radius: 14px; padding: 3px 11px; cursor: pointer; border: 1px solid; transition: all 0.15s; }
.chip.lit { background: rgba(59, 130, 246, 0.16); border-color: rgba(59, 130, 246, 0.5); color: var(--blue, #60a5fa); }
.chip.lit.sev-高 { background: rgba(229, 72, 77, 0.14); border-color: rgba(229, 72, 77, 0.5); color: var(--rose, #f08085); }
.chip.lit.sev-中 { background: rgba(245, 158, 11, 0.13); border-color: rgba(245, 158, 11, 0.45); color: var(--orange, #f0b354); }
.chip.dim { background: transparent; border-color: var(--line-soft); color: var(--faint); text-decoration: line-through; }
.chip:hover { transform: translateY(-1px); }
.chip.busy { opacity: 0.4; pointer-events: none; }
.mx-empty { font-size: 12px; color: var(--mut); grid-column: 1/-1; }

.gv-inbox { display: flex; flex-direction: column; gap: 12px; }
.ib-head { display: flex; justify-content: space-between; align-items: center; padding: 0 2px; }
.ib-head h2 { margin: 0; font-size: 15px; color: var(--text); }
.ib-head .badge { font-style: normal; display: inline-block; margin-left: 8px; background: var(--rose, #e5484d); color: #fff; font-size: 11px; border-radius: 10px; padding: 0 8px; }
.ib-head .lk { font-size: 11.5px; color: var(--accent-t); cursor: pointer; }
.ib-stack { display: flex; flex-direction: column; gap: 9px; max-height: 56vh; overflow-y: auto; }
.ib-card { border: 1px solid var(--line-soft); border-left: 4px solid var(--blue, #3b82f6); border-radius: 12px; background: linear-gradient(170deg, var(--panel2), var(--panel)); overflow: hidden; }
.ib-card.t-RULE_CHANGE { border-left-color: var(--gold, #d4a017); }
.ib-card.t-EXCEPTION { border-left-color: var(--rose, #e5484d); }
.ib-card.open { border-color: var(--a40); }
.ib-top { display: flex; align-items: center; gap: 8px; padding: 10px 12px; cursor: pointer; }
.ib-top .ttl { flex: 1; font-size: 12.5px; color: var(--text); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.ib-top .from { font-size: 10.5px; color: var(--faint); flex: none; }
.ribbon { flex: none; font-size: 10.5px; border: 1px solid var(--line-soft); border-radius: 5px; padding: 1px 7px; color: var(--mut); }
.ib-open { padding: 4px 12px 12px; border-top: 1px dashed var(--line-soft); }
.pv-row { display: flex; gap: 10px; font-size: 12px; padding: 3px 0; }
.pv-row .pk { flex: none; width: 80px; color: var(--faint); }
.pv-row .pv { color: var(--text); word-break: break-all; }
.ib-note { margin-top: 8px; }
.tagline { display: block; font-size: 11px; color: var(--mut); background: var(--chip-bg); border-radius: 7px; padding: 5px 9px; margin-bottom: 7px; }
.ib-note textarea { width: 100%; box-sizing: border-box; border: 1px solid var(--line-soft); background: var(--panel); border-radius: 8px; padding: 7px 10px; font-size: 12px; color: var(--text); outline: none; resize: vertical; font-family: inherit; }
.ib-acts { display: flex; justify-content: flex-end; gap: 8px; margin-top: 9px; }
.act { border-radius: 8px; padding: 5px 16px; font-size: 12px; cursor: pointer; border: 1px solid; }
.act.ret { border-color: var(--line-soft); background: transparent; color: var(--mut); }
.act.app { border-color: var(--blue, #3b82f6); background: var(--blue, #3b82f6); color: #fff; }
.act:disabled { opacity: 0.5; }
.ib-empty { font-size: 12px; color: var(--mut); text-align: center; padding: 18px; border: 1px dashed var(--line-soft); border-radius: 12px; }
.ib-row { display: flex; align-items: center; gap: 8px; font-size: 11.5px; padding: 7px 10px; border: 1px solid var(--line-soft); border-left: 3px solid var(--blue, #3b82f6); border-radius: 9px; cursor: pointer; background: var(--panel); }
.ib-row.t-RULE_CHANGE { border-left-color: var(--gold, #d4a017); }
.ib-row.t-EXCEPTION { border-left-color: var(--rose, #e5484d); }
.ib-row .ttl { flex: 1; color: var(--sub); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.stt { flex: none; font-size: 10.5px; }
.stt.ok { color: var(--emerald, #34d399); }
.stt.mid { color: var(--orange, #f59e0b); }
.stt.bad { color: var(--rose, #e5484d); }
.ib-scan { border: 1px solid rgba(245, 158, 11, 0.35); background: rgba(245, 158, 11, 0.07); border-radius: 12px; padding: 10px 12px; }
.sc-h { font-size: 11.5px; color: var(--orange, #f59e0b); margin-bottom: 6px; }
.sc-row { display: flex; justify-content: space-between; font-size: 11.5px; padding: 3px 2px; cursor: pointer; border-radius: 6px; }
.sc-row:hover { background: rgba(245, 158, 11, 0.08); }
.sc-row .sn { color: var(--sub); }
.sc-row .sv { color: var(--orange, #f59e0b); }
.mini.add { border-color: var(--blue, #3b82f6); color: var(--blue, #60a5fa); }
.mx-edit { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; border: 1px solid var(--a40); background: rgba(59, 130, 246, 0.08); border-radius: 10px; padding: 8px 12px; margin-bottom: 10px; }
.me-word { font-size: 13px; font-weight: 700; color: var(--text); margin-right: 4px; }
.me-sel, .me-num { border: 1px solid var(--line-soft); background: var(--panel); color: var(--text); border-radius: 7px; padding: 3px 8px; font-size: 12px; outline: none; }
.me-num { width: 64px; }
.mx-edit .act { border-radius: 7px; padding: 4px 12px; font-size: 12px; cursor: pointer; border: 1px solid; background: transparent; }
.mx-edit .act.save { border-color: var(--a40); color: var(--accent-t); }
.mx-edit .act.app { border-color: var(--emerald, #34d399); color: var(--emerald, #34d399); }
.mx-edit .act.ret { border-color: var(--rose, #e5484d); color: var(--rose, #e5484d); }
.mx-edit .act.x { border-color: var(--line-soft); color: var(--faint); }
.mx-edit .act:disabled { opacity: 0.5; }
.ad-row { display: flex; align-items: center; gap: 10px; margin-bottom: 12px; flex-wrap: wrap; }
.ad-row > span { font-size: 12px; color: var(--mut); flex: none; }
.ad-row input, .ad-row select { flex: 1; min-width: 120px; border: 1px solid var(--line-soft); background: var(--panel); color: var(--text); border-radius: 8px; padding: 6px 10px; font-size: 12.5px; outline: none; }
.ad-num { max-width: 90px; flex: none !important; }
.ad-pub { font-size: 12px; color: var(--sub); display: flex; align-items: center; gap: 6px; flex: none !important; }
</style>

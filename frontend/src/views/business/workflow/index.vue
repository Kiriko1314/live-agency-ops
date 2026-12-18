<template>
  <div class="wf-page" v-loading="loading">
    <header class="wf-hero">
      <div>
        <div class="wf-eyebrow">WORKFLOW HUB</div>
        <h1>流程中心</h1>
        <p>上播申请、规则变更、异常处置在这里交接；每一单都有当前处理角色和完整时间线。</p>
        <div class="wf-meta"><i></i>数据已同步 · {{ roleLabel(role) }}视角</div>
      </div>
      <div class="wf-hero-side">
        <span class="wf-hero-k">待我处理</span>
        <b class="wf-hero-n">{{ pending }}</b>
        <span class="wf-hero-l">项流程</span>
        <button v-if="createType" class="wf-btn" @click="openCreate">发起{{ typeLabel(createType) }}</button>
      </div>
    </header>

    <div class="wf-bar">
      <div class="wf-tabs">
        <button v-for="b in boxes" :key="b.key" :class="{ on: box === b.key }" @click="box = b.key; load()">
          {{ b.label }}<em v-if="b.key === 'pending'">{{ pending }}</em><em v-else-if="b.key === 'initiated'">{{ initiated }}</em>
        </button>
      </div>
      <div class="wf-types">
        <button v-for="t in types" :key="t.key" :class="{ on: typeFilter === t.key }" @click="typeFilter = t.key; load()">{{ t.label }}</button>
      </div>
    </div>

    <div v-if="error" class="wf-error">{{ error }}</div>

    <div v-if="items.length" class="wf-list">
      <div v-for="it in items" :key="it.request_id" class="wf-card" @click="openDetail(it)">
        <div class="wf-card-top">
          <span class="wf-type" :data-type="it.type">{{ typeLabel(it.type) }}</span>
          <span class="wf-status" :data-status="it.status">{{ statusLabel(it.status) }}</span>
        </div>
        <h3>{{ it.title }}</h3>
        <div class="wf-line">
          <span>发起：{{ it.initiator_name }} · {{ roleLabel(it.initiator_role) }}</span>
          <span>当前：{{ it.current_role ? roleLabel(it.current_role) : '已结束' }}</span>
          <span>{{ fmt(it.updated_at) }}</span>
        </div>
        <p class="wf-note">{{ noteOf(it) }}</p>
        <div class="wf-card-foot">
          <span class="wf-id">#{{ it.request_id }}</span>
          <div class="wf-actions" @click.stop>
            <button v-if="canApprove(it)" class="wf-btn" @click="doApprove(it)">{{ approveLabel(it) }}</button>
            <button v-if="canReturn(it)" class="wf-btn ghost" @click="doReturn(it)">退回</button>
            <button v-if="canResubmit(it)" class="wf-btn" @click="doResubmit(it)">重新提交</button>
            <button v-if="canComplete(it)" class="wf-btn" @click="doComplete(it)">标记完成</button>
            <button class="wf-link" @click="openDetail(it)">详情 →</button>
          </div>
        </div>
      </div>
    </div>
    <div v-else-if="!loading" class="wf-empty">
      <b>{{ box === 'pending' ? '当前没有待你处理的流程。' : '还没有相关流程单。' }}</b>
      <span v-if="createType">可以点右上角发起{{ typeLabel(createType) }}。</span>
    </div>

    <el-drawer v-model="detail.visible" :with-header="false" size="520px" class="wf-drawer" append-to-body>
      <div v-if="detail.item" class="wf-detail">
        <div class="wf-eyebrow">{{ typeLabel(detail.item.type) }}</div>
        <h2>{{ detail.item.title }}</h2>
        <div class="wf-detail-meta">
          <span>{{ statusLabel(detail.item.status) }}</span>
          <span>当前 {{ detail.item.current_role ? roleLabel(detail.item.current_role) : '已结束' }}</span>
          <span>{{ detail.item.initiator_name }}</span>
        </div>
        <div class="wf-payload">
          <div v-for="(v, k) in payloadRows" :key="k"><span>{{ payloadLabel(k) }}</span><b>{{ v }}</b></div>
        </div>
        <div class="wf-timeline">
          <div v-for="a in detail.item.actions || []" :key="a.created_at + a.action" class="wf-act">
            <i></i>
            <div><b>{{ a.action }}</b><span>{{ a.actor_name }} · {{ fmt(a.created_at) }}</span><p v-if="a.comment">{{ a.comment }}</p></div>
          </div>
        </div>
      </div>
    </el-drawer>

    <el-drawer v-model="create.visible" :with-header="false" size="520px" class="wf-drawer" append-to-body>
      <div class="wf-detail">
        <div class="wf-eyebrow">NEW REQUEST</div>
        <h2>发起{{ typeLabel(createType) }}</h2>
        <el-form label-position="top">
          <el-form-item label="流程标题"><el-input v-model="create.title" placeholder="例如：11-18 美妆专场上播申请" /></el-form-item>
          <template v-if="createType === 'PUBLISH'">
            <el-form-item label="关联已审素材">
              <el-select v-model="create.materialId" filterable style="width: 100%" placeholder="选择已归档素材">
                <el-option v-for="m in materials" :key="m.materialId" :label="`#${m.materialId} ${String(m.content || '').slice(0, 24)}`" :value="m.materialId" />
              </el-select>
            </el-form-item>
            <el-form-item label="期望排期">
              <el-select v-model="create.scheduleId" filterable clearable style="width: 100%" placeholder="选择已有排期">
                <el-option v-for="s in schedules" :key="s.scheduleId" :label="`${s.anchorName || ''} ${fmt(s.slotStart)}`" :value="s.scheduleId" />
              </el-select>
            </el-form-item>
          </template>
          <template v-if="createType === 'RULE_CHANGE'">
            <el-form-item label="新增规则词 / 变体"><el-input v-model="create.pattern" placeholder="例如：全网最低" /></el-form-item>
            <el-form-item label="规则类型">
              <el-select v-model="create.ruleType" style="width: 100%">
                <el-option v-for="t in ['绝对化用语','医疗功效','站外导流','健康宣称','价格促销']" :key="t" :label="t" :value="t" />
              </el-select>
            </el-form-item>
            <el-form-item label="严重级">
              <el-select v-model="create.severity" style="width: 100%">
                <el-option v-for="s in ['高','中','低']" :key="s" :label="s" :value="s" />
              </el-select>
            </el-form-item>
          </template>
          <template v-if="createType === 'EXCEPTION'">
            <el-form-item label="处置角色">
              <el-select v-model="create.assigneeRole" style="width: 100%">
                <el-option label="内容操作员" value="operator" />
                <el-option label="合规复核员" value="rechecker" />
                <el-option label="超级管理员" value="admin" />
              </el-select>
            </el-form-item>
          </template>
          <el-form-item label="说明 / 退回意见">
            <el-input v-model="create.note" type="textarea" :rows="4" placeholder="写清背景、影响和期望处理方式…" />
          </el-form-item>
        </el-form>
        <div class="wf-create-bar">
          <button class="wf-btn ghost" @click="create.visible = false">取消</button>
          <button class="wf-btn" :disabled="creating" @click="submitCreate">{{ creating ? '提交中…' : '提交流程' }}</button>
        </div>
      </div>
    </el-drawer>

    <!-- 补定档期：批准或重提上播单时，素材与档期必须凑齐才能落库绑定；
         这里给当前处理人一个当场补齐的入口，而不是让单子卡在守卫报错上 -->
    <el-drawer v-model="slotDlg.visible" size="380px" append-to-body
               :title="slotDlg.mode === 'resubmit' ? '补选档期后重新提交' : '确认档期并批准上播'">
      <p class="mut">这张上播申请单还缺{{ !slotDlg.materialId ? '「关联已审素材」' : '' }}{{ !slotDlg.materialId && !slotDlg.scheduleId ? '和' : '' }}{{ !slotDlg.scheduleId ? '「上播档期」' : '' }}。补齐后批准，系统会把这条已归档文案真正绑进所选档期。</p>
      <el-form label-position="top" style="margin-top: 14px">
        <el-form-item label="关联已审素材">
          <el-select v-model="slotDlg.materialId" filterable style="width: 100%" placeholder="选择已归档素材">
            <el-option v-for="m in materials" :key="m.materialId"
                       :label="`#${m.materialId} ${String(m.content || '').slice(0, 24)}`" :value="m.materialId" />
          </el-select>
        </el-form-item>
        <el-form-item label="上播档期">
          <el-select v-model="slotDlg.scheduleId" filterable style="width: 100%" placeholder="选择档期">
            <el-option v-for="s in filteredSchedules" :key="s.scheduleId"
                       :label="`${s.anchorName || '未归属'} ${fmt(s.slotStart)}`" :value="s.scheduleId" />
          </el-select>
          <p v-if="slotDlg.materialId && filteredSchedules.length === 0" class="mut" style="margin:6px 0 0">
            该主播暂无可排档期，请先到周排期为其建档期；后端也会拦下归属不一致的绑定。
          </p>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="slotDlg.visible = false">取消</el-button>
        <el-button type="primary" :loading="slotDlg.saving" @click="submitSlot">
          {{ slotDlg.mode === 'resubmit' ? '重新一并提交' : '定档并批准' }}
        </el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue';
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useUserStore } from '@/store/modules/user';
import { useRoute } from 'vue-router';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';

const userStore = useUserStore();
const route = useRoute();
const roles = computed(() => userStore.roles || []);
const role = computed(() => roles.value.includes('superadmin') || roles.value.includes('admin') ? 'admin' : roles.value.includes('manager') ? 'manager' : roles.value.includes('rechecker') ? 'rechecker' : 'operator');
const roleLabel = (r: string) => ({ manager: '运营经理', operator: '内容操作员', rechecker: '合规复核员', admin: '超级管理员' }[r] || '未指定');
const createType = computed(() => role.value === 'operator' ? 'PUBLISH' : role.value === 'rechecker' ? 'RULE_CHANGE' : role.value === 'manager' ? 'EXCEPTION' : '');
const typeLabel = (t: string) => ({ PUBLISH: '上播申请', RULE_CHANGE: '规则变更', EXCEPTION: '异常处置' }[t] || t);
const statusLabel = (s: string) => ({
  PENDING_MANAGER: '待经理审批', PENDING_ADMIN: '待平台审核', PENDING_HANDLER: '待处置',
  RETURNED: '已退回', APPROVED: '已通过待执行', PUBLISHED: '已发布', COMPLETED: '已完成', CLOSED: '已闭环'
}[s] || s);
const payloadLabel = (k: string) => ({ note: '说明', materialId: '关联素材', scheduleId: '关联排期', desiredSlot: '期望档期', pattern: '规则词', ruleType: '规则类型', severity: '严重级', reason: '申请原因', assigneeRole: '处置角色', alertKind: '异常类型' }[k] || k);
const boxes = [{ key: 'pending', label: '待我处理' }, { key: 'initiated', label: '我发起的' }, { key: 'all', label: '全部相关' }];
const types = [{ key: '', label: '全部类型' }, { key: 'PUBLISH', label: '上播' }, { key: 'RULE_CHANGE', label: '规则' }, { key: 'EXCEPTION', label: '异常' }];
const loading = ref(false);
const error = ref('');
const box = ref('pending');
const typeFilter = ref('');
const items = ref<any[]>([]);
const pending = ref(0);
const initiated = ref(0);
const detail = reactive({ visible: false, item: null as any });
const create = reactive({ visible: false, title: '', materialId: null as any, scheduleId: null as any, pattern: '', ruleType: '绝对化用语', severity: '高', assigneeRole: 'operator', note: '' });
const creating = ref(false);
const materials = ref<any[]>([]);
const schedules = ref<any[]>([]);
useOverlayDismiss(detail);
useOverlayDismiss(create);

const payloadRows = computed(() => {
  const p = detail.item?.payload || {};
  return Object.fromEntries(Object.entries(p).filter(([, v]) => v !== null && v !== '' && v !== undefined));
});

const fmt = (v: any) => String(v || '').replace('T', ' ').slice(5, 16);
const noteOf = (it: any) => it.payload?.note || it.payload?.reason || '等待当前节点处理。';
const canApprove = (it: any) => it.current_role === role.value && ['PENDING_MANAGER', 'PENDING_ADMIN', 'PENDING_HANDLER'].includes(it.status);
const canReturn = (it: any) => it.current_role === role.value && ['PENDING_MANAGER', 'PENDING_ADMIN'].includes(it.status);
const canResubmit = (it: any) => it.status === 'RETURNED' && it.current_role === role.value;
const canComplete = (it: any) => it.type === 'PUBLISH' && it.status === 'APPROVED' && it.current_role === role.value;
function approveLabel(it: any) {
  if (it.type === 'RULE_CHANGE') return '审核并发布';
  if (it.type === 'EXCEPTION') return it.status === 'PENDING_HANDLER' ? '提交回执' : '确认闭环';
  return '通过上播';
}
function openCreate() {
  Object.assign(create, { visible: true, title: '', materialId: null, scheduleId: null, pattern: '', ruleType: '绝对化用语', severity: '高', assigneeRole: 'operator', note: '' });
  if (createType.value === 'PUBLISH') loadOptions();
}
async function loadOptions() {
  try {
    const [m, s] = await Promise.all([
      request({ url: '/business/material/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }),
      request({ url: '/business/schedule/list', method: 'get', params: { pageNum: 1, pageSize: 999 } })
    ]);
    materials.value = (m as any).rows?.filter((x: any) => x.reviewStatus === '已归档') || [];
    schedules.value = (s as any).rows || [];
  } catch { /* optional */ }
}
async function load() {
  loading.value = true;
  error.value = '';
  try {
    const res: any = await request({ url: '/business/workflow/list', method: 'get', params: { box: box.value, type: typeFilter.value || undefined } });
    items.value = res.data?.items || [];
    pending.value = res.data?.pending || 0;
    initiated.value = res.data?.initiated || 0;
  } catch (e: any) {
    error.value = e?.msg || '流程数据加载失败';
  } finally {
    loading.value = false;
  }
}
async function openDetail(it: any) {
  try {
    const res: any = await request({ url: `/business/workflow/${it.request_id}`, method: 'get' });
    detail.item = res.data;
    detail.visible = true;
  } catch (e: any) { ElMessage.error(e?.msg || '流程详情加载失败'); }
}
async function doApprove(it: any) {
  // 上播单缺素材/档期时，后端守卫必然拒批（历史上种子单只填了期望档期）。
  // 与其弹「处理失败」让经理卡在这张单上，不如当场把档期定下来——补选项会写回 payload 并真的绑定排期。
  if (it.type === 'PUBLISH') {
    const pl: any = it.payload || {};
    if (!pl.materialId || !pl.scheduleId) return openSlotDlg(it, 'approve');
  }
  try {
    const res: any = await request({ url: `/business/workflow/${it.request_id}/approve`, method: 'post', data: { comment: '' } });
    ElMessage.success(res.msg || '已处理');
    await load();
    if (detail.visible) detail.item = res.data;
  } catch (e: any) { ElMessage.error(e?.msg || '处理失败'); }
}
async function doReturn(it: any) {
  try {
    const { value } = await ElMessageBox.prompt('写清退回原因，发起人修改后会重新提交。', '退回流程', { inputType: 'textarea', inputPlaceholder: '例如：档期冲突，请调整后再提交' });
    const res: any = await request({ url: `/business/workflow/${it.request_id}/return`, method: 'post', data: { comment: value || '' } });
    ElMessage.success('已退回');
    await load();
    if (detail.visible) detail.item = res.data;
  } catch (e: any) { if (e !== 'cancel') ElMessage.error(e?.msg || '退回失败'); }
}
async function doResubmit(it: any) {
  // 重提原本是 data:{} 原样回传旧 payload —— 缺档期的单退回后重提还是缺，会二次撞守卫，等于永久卡死。
  // 所以缺项时同样走补选抽屉，把素材/档期一并带上（后端与旧 payload 合并，不会丢字段）。
  if (it.type === 'PUBLISH') {
    const pl: any = it.payload || {};
    if (!pl.materialId || !pl.scheduleId) return openSlotDlg(it, 'resubmit');
  }
  try {
    const res: any = await request({ url: `/business/workflow/${it.request_id}/resubmit`, method: 'post', data: {} });
    ElMessage.success('已重新提交');
    await load();
    if (detail.visible) detail.item = res.data;
  } catch (e: any) { ElMessage.error(e?.msg || '重新提交失败'); }
}

const slotDlg = reactive({
  visible: false,
  mode: 'approve' as 'approve' | 'resubmit',
  item: null as any,
  materialId: null as any,
  scheduleId: null as any,
  saving: false
});

/* 归属联动：选了素材后档期只列同一主播的，后端 bindScheduledMaterial 仍有同名守卫兜底 */
const filteredSchedules = computed(() => {
  const mid = slotDlg.materialId;
  if (!mid) return schedules.value;
  const mat = materials.value.find((m: any) => m.materialId === mid);
  if (!mat || mat.ownerId == null) return schedules.value;
  return schedules.value.filter((s: any) => s.anchorId == null || s.anchorId === mat.ownerId);
});
watch(() => slotDlg.materialId, () => {
  if (slotDlg.scheduleId && !filteredSchedules.value.some((s: any) => s.scheduleId === slotDlg.scheduleId)) {
    slotDlg.scheduleId = null;
  }
});

async function openSlotDlg(it: any, mode: 'approve' | 'resubmit') {
  if (!materials.value.length || !schedules.value.length) await loadOptions();
  const pl: any = it.payload || {};
  // 只预填「确实已归档」的素材：materials 已经是已归档筛过的列表，
  // 种子单里挂着的旧素材可能是待复核状态，预填进去就等于让经理一点批准就撞「未归档不能上播」。
  const archived = materials.value.map((m: any) => Number(m.materialId));
  slotDlg.item = it;
  slotDlg.mode = mode;
  slotDlg.materialId = pl.materialId && archived.includes(Number(pl.materialId)) ? Number(pl.materialId) : null;
  slotDlg.scheduleId = pl.scheduleId ? Number(pl.scheduleId) : null;
  slotDlg.visible = true;
}

async function submitSlot() {
  if (!slotDlg.materialId || !slotDlg.scheduleId) {
    return ElMessage.warning('必须同时选定素材与档期，否则批准后文案绑不进档期');
  }
  const it = slotDlg.item;
  slotDlg.saving = true;
  try {
    const url = slotDlg.mode === 'resubmit'
      ? `/business/workflow/${it.request_id}/resubmit`
      : `/business/workflow/${it.request_id}/approve`;
    // 后端：批准走顶层 scheduleId/materialId 合并回 payload；重提走 payload 合并
    const data = slotDlg.mode === 'resubmit'
      ? { payload: { materialId: slotDlg.materialId, scheduleId: slotDlg.scheduleId } }
      : { comment: '', materialId: slotDlg.materialId, scheduleId: slotDlg.scheduleId };
    const res: any = await request({ url, method: 'post', data });
    ElMessage.success(res.msg || (slotDlg.mode === 'resubmit' ? '已补选档期并重新提交' : '已通过上播，文案已绑进档期'));
    slotDlg.visible = false;
    await load();
    if (detail.visible) detail.item = res.data;
  } catch (e: any) {
    ElMessage.error(e?.msg || '处理失败');
  } finally {
    slotDlg.saving = false;
  }
}
async function doComplete(it: any) {
  try {
    const res: any = await request({ url: `/business/workflow/${it.request_id}/complete`, method: 'post' });
    ElMessage.success('已完成');
    await load();
    if (detail.visible) detail.item = res.data;
  } catch (e: any) { ElMessage.error(e?.msg || '操作失败'); }
}
async function submitCreate() {
  if (!create.title.trim()) return ElMessage.warning('请填写流程标题');
  // 后端批准时会校验这两项并真的写入排期-素材关联；这里先拦一道，免得填完一圈才被拒
  if (createType.value === 'PUBLISH' && (!create.materialId || !create.scheduleId)) {
    return ElMessage.warning('上播申请必须同时选「关联已审素材」和「期望排期」，否则批准后无法绑定档期');
  }
  if (createType.value === 'RULE_CHANGE' && !String(create.pattern || '').trim()) {
    return ElMessage.warning('请填写要新增的规则词，空词无法发布进词库');
  }
  creating.value = true;
  try {
    const payload: any = { note: create.note };
    if (createType.value === 'PUBLISH') { payload.materialId = create.materialId; payload.scheduleId = create.scheduleId; }
    if (createType.value === 'RULE_CHANGE') { payload.pattern = create.pattern; payload.ruleType = create.ruleType; payload.severity = create.severity; payload.reason = create.note; }
    if (createType.value === 'EXCEPTION') payload.assigneeRole = create.assigneeRole;
    await request({ url: '/business/workflow', method: 'post', data: { type: createType.value, title: create.title, payload } });
    ElMessage.success('流程已提交，已进入下一处理节点');
    create.visible = false;
    await load();
  } catch (e: any) { ElMessage.error(e?.msg || '提交失败'); }
  finally { creating.value = false; }
}
onMounted(() => {
  load();
  // 校准台引用跳转：?prefill=rule 时预填规则变更单（规则词/类型/引用依据）
  const q = route.query;
  if (q.prefill === 'rule') {
    openCreate();
    create.pattern = String(q.pattern || '');
    if (q.ruleType) create.ruleType = String(q.ruleType);
    create.note = String(q.reason || '');
  }
});
</script>

<style scoped>
.wf-page { min-height: calc(100vh - 84px); padding: 18px 20px 28px; color: var(--text); background: radial-gradient(800px 360px at 20% 0%, var(--c1t), transparent 62%); }
.wf-hero { display: flex; align-items: center; justify-content: space-between; gap: 24px; padding: 22px 24px; border-radius: 16px; border: 1px solid var(--hdr-border); background: linear-gradient(120deg, var(--hero1), var(--hero2)); }
.wf-eyebrow { font-size: 10px; letter-spacing: .22em; color: var(--accent-t); }
.wf-hero h1 { margin: 6px 0; font-size: 28px; }
.wf-hero p { margin: 0; font-size: 13px; color: var(--sub); line-height: 1.7; }
.wf-meta { display: flex; align-items: center; gap: 8px; margin-top: 10px; font-size: 11px; color: var(--faint); }
.wf-meta i { width: 7px; height: 7px; border-radius: 50%; background: var(--emerald); box-shadow: 0 0 0 4px var(--emerald-bg); }
.wf-hero-side { flex: 0 0 170px; display: flex; flex-direction: column; align-items: flex-end; gap: 2px; }
.wf-hero-k { font-size: 11px; color: var(--mut); }
.wf-hero-n { font-size: 38px; line-height: 1; color: var(--accent-t); }
.wf-hero-l { font-size: 11px; color: var(--faint); }
.wf-btn { border: 1px solid var(--a40); background: var(--a10); color: var(--accent-t); border-radius: 8px; padding: 7px 12px; font-size: 12px; cursor: pointer; transition: background .15s; }
.wf-btn:hover { background: var(--a25); }
.wf-btn:disabled { opacity: .5; cursor: default; }
.wf-btn.ghost { background: transparent; border-color: var(--line); color: var(--sub); }
.wf-btn.ghost:hover { border-color: var(--a40); color: var(--accent-t); background: var(--a10); }
.wf-link { border: 0; background: transparent; color: var(--accent-t); font-size: 11.5px; cursor: pointer; }
.wf-bar { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin: 12px 0; flex-wrap: wrap; }
.wf-tabs, .wf-types { display: flex; gap: 5px; flex-wrap: wrap; }
.wf-tabs button, .wf-types button { border: 1px solid var(--line); background: transparent; color: var(--mut); border-radius: 7px; padding: 6px 12px; font-size: 12px; cursor: pointer; }
.wf-tabs button em { font-style: normal; margin-left: 5px; color: var(--accent-t); }
.wf-tabs button.on, .wf-types button.on { border-color: var(--accent); color: var(--accent-t); background: var(--a10); }
.wf-list { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px; }
.wf-card { padding: 15px 16px; border: 1px solid var(--line); border-radius: 13px; background: linear-gradient(160deg, var(--panel2), var(--panel)); cursor: pointer; transition: border-color .16s, transform .16s; }
.wf-card:hover { border-color: var(--a40); transform: translateY(-2px); }
.wf-card-top { display: flex; justify-content: space-between; align-items: center; }
.wf-type { font-size: 10.5px; color: var(--accent-t); background: var(--a10); border: 1px solid var(--a25); border-radius: 5px; padding: 2px 7px; }
.wf-type[data-type="RULE_CHANGE"] { color: var(--gold-t); background: var(--gold-bg); border-color: color-mix(in srgb, var(--gold) 30%, transparent); }
.wf-type[data-type="EXCEPTION"] { color: var(--rose-t); background: var(--rose-bg); border-color: var(--rose-bd); }
.wf-status { font-size: 10.5px; color: var(--mut); }
.wf-status[data-status="RETURNED"] { color: var(--rose-t); }
.wf-status[data-status="PENDING_MANAGER"], .wf-status[data-status="PENDING_ADMIN"], .wf-status[data-status="PENDING_HANDLER"] { color: var(--gold-t); }
.wf-status[data-status="PUBLISHED"], .wf-status[data-status="CLOSED"], .wf-status[data-status="COMPLETED"] { color: var(--emerald-t); }
.wf-card h3 { margin: 9px 0 5px; font-size: 14px; }
.wf-line { display: flex; flex-wrap: wrap; gap: 5px 12px; font-size: 10.5px; color: var(--faint); }
.wf-note { margin: 8px 0 10px; min-height: 18px; font-size: 11.5px; color: var(--sub); line-height: 1.55; }
.wf-card-foot { display: flex; justify-content: space-between; align-items: center; gap: 8px; }
.wf-id { font-size: 10px; color: var(--faint); }
.wf-actions { display: flex; flex-wrap: wrap; justify-content: flex-end; gap: 6px; }
.wf-empty { padding: 48px 12px; border: 1px dashed var(--line); border-radius: 14px; text-align: center; color: var(--faint); font-size: 12px; background: color-mix(in srgb, var(--panel) 50%, transparent); }
.wf-empty b { display: block; color: var(--sub); font-size: 13px; margin-bottom: 5px; }
.wf-error { padding: 10px 12px; margin-bottom: 10px; border: 1px solid var(--rose-bd); background: var(--rose-bg); color: var(--rose-t); border-radius: 8px; font-size: 12px; }
.wf-detail { padding: 4px 2px 24px; }
.wf-detail h2 { margin: 7px 0 10px; font-size: 20px; }
.wf-detail-meta { display: flex; gap: 10px; flex-wrap: wrap; font-size: 11px; color: var(--faint); margin-bottom: 14px; }
.wf-payload { border: 1px solid var(--line); border-radius: 10px; padding: 10px 12px; margin-bottom: 14px; background: color-mix(in srgb, var(--panel2) 60%, transparent); }
.wf-payload > div { display: grid; grid-template-columns: 92px minmax(0, 1fr); gap: 8px; padding: 5px 0; font-size: 11.5px; }
.wf-payload span { color: var(--faint); }
.wf-payload b { color: var(--sub); font-weight: 500; word-break: break-all; }
.wf-timeline { display: flex; flex-direction: column; gap: 0; }
.wf-act { display: grid; grid-template-columns: 14px minmax(0, 1fr); gap: 8px; padding: 0 0 14px; position: relative; }
.wf-act::before { content: ""; position: absolute; left: 6px; top: 12px; bottom: -2px; width: 1px; background: var(--line); }
.wf-act:last-child::before { display: none; }
.wf-act i { width: 9px; height: 9px; border-radius: 50%; background: var(--accent); margin-top: 3px; box-shadow: 0 0 0 4px var(--a10); }
.wf-act b { font-size: 12px; color: var(--text); }
.wf-act span { display: block; margin-top: 2px; font-size: 10px; color: var(--faint); }
.wf-act p { margin: 4px 0 0; font-size: 11.5px; color: var(--sub); line-height: 1.5; }
.wf-create-bar { display: flex; justify-content: flex-end; gap: 8px; margin-top: 8px; }
@media (max-width: 1280px) { .wf-list { grid-template-columns: 1fr; } }
@media (max-width: 760px) { .wf-page { padding: 12px; } .wf-hero { flex-direction: column; align-items: flex-start; } .wf-hero-side { align-items: flex-start; } }
</style>
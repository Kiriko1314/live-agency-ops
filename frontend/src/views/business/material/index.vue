<template>
  <div class="mw-page" v-loading="loading">
    <div class="mw-head">
      <div class="mw-stats">
        <div class="mw-stat"><b>{{ materials.length }}</b><span>在库素材</span></div>
        <div class="mw-stat"><b class="warn">{{ pendingCount }}</b><span>待审/审查中</span></div>
        <div class="mw-stat"><b class="ok">{{ archivedCount }}</b><span>已归档</span></div>
      </div>
      <div class="mw-head-r">
        <span class="mw-lens">{{ lensLabel }}</span>
        <el-button v-if="canEdit" type="primary" plain icon="Plus" @click="openAdd">新增素材</el-button>
      </div>
    </div>

    <div class="mw-filters">
      <button v-for="s in statusOptions" :key="s" class="mw-chip" :class="{ on: statusFilter === s }" @click="statusFilter = s">{{ s }}</button>
    </div>

    <div class="mw-grid">
      <div v-for="m in filteredMaterials" :key="m.materialId" class="mw-card" @click="openEdit(m)">
        <div class="mw-top">
          <span class="tg" :class="typeCls(m.type)">{{ m.type || '文案' }}</span>
          <span class="tg" :class="statusCls(m.reviewStatus)">{{ m.reviewStatus || '未提交' }}</span>
        </div>
        <div class="mw-content">{{ m.content || '（无内容）' }}</div>
        <div v-if="m.selfCheckResult" class="mw-selfcheck" :class="{ warn: m.selfCheckResult.startsWith('自检提示') }">{{ m.selfCheckResult }}</div>
        <div class="mw-foot">
          <span class="mw-owner">归属主播 {{ anchorName(m.ownerId) }}</span>
          <span class="mw-ver">v{{ m.version || 1 }}</span>
        </div>
      </div>
      <div v-if="!filteredMaterials.length" class="mw-empty">暂无素材</div>
    </div>

    <el-drawer v-model="dlg.visible" :title="dlg.form.materialId ? '编辑素材' : '新增素材'" size="460px" append-to-body>
      <el-form :model="dlg.form" label-position="top">
        <el-form-item label="素材类型">
          <el-select v-model="dlg.form.type" style="width: 100%">
            <el-option v-for="t in ['口播脚本', '文案', '话术']" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="归属主播">
          <el-select v-model="dlg.form.ownerId" filterable placeholder="选择主播" style="width: 100%">
            <el-option v-for="a in anchors" :key="a.anchorId" :label="a.name" :value="a.anchorId" />
          </el-select>
        </el-form-item>
        <el-form-item label="素材内容">
          <el-input v-model="dlg.form.content" type="textarea" :rows="7" placeholder="粘贴营销文案 / 口播话术…" />
        </el-form-item>
      </el-form>
      <div v-if="dlg.form.selfCheckResult" class="mw-selfcheck drawer" :class="{ warn: dlg.form.selfCheckResult.startsWith('自检提示') }">{{ dlg.form.selfCheckResult }}</div>
      <template #footer>
        <el-button v-if="canEdit && dlg.form.materialId" type="danger" plain icon="Delete" @click="remove">删除</el-button>
        <el-button v-if="canEdit && dlg.form.materialId" type="success" plain icon="Checked" :loading="dlg.checking" @click="selfCheck">合规自检</el-button>
        <el-button v-if="canEdit && dlg.form.materialId" type="warning" plain icon="Promotion" :loading="dlg.submitting" @click="submitReview">送审</el-button>
        <el-button @click="dlg.visible = false">取 消</el-button>
        <el-button v-if="canEdit" type="primary" :loading="dlg.loading" @click="submit">保 存</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import request from '@/utils/request';
import { checkPermi } from '@/utils/permission';

const route = useRoute();
// 口径统一走权限串：material:edit 只发内容操作员/超管，与后端 @SaCheckPermission 同源，不再按角色名硬编码（2026-11-20 大排查）
const canEdit = computed(() => checkPermi(['business:material:edit']));
const lensLabel = computed(() => (canEdit.value ? '内容生产视角' : '只读上下文视角'));

const loading = ref(false);
const materials = ref<any[]>([]);
const anchors = ref<any[]>([]);
const statusFilter = ref('全部');
const statusOptions = ['全部', '未提交', '审查中', '待复核', '待审批', '已驳回', '已归档'];
const filteredMaterials = computed(() =>
  statusFilter.value === '全部' ? materials.value : materials.value.filter((m) => (m.reviewStatus || '未提交') === statusFilter.value)
);
const dlg = reactive({ visible: false, loading: false, submitting: false, checking: false, form: {} as any });
useOverlayDismiss(dlg);


const anchorMap = computed(() => Object.fromEntries(anchors.value.map((a) => [a.anchorId, a.name])));
const anchorName = (id: any) => anchorMap.value[id] || `#${id}`;
const pendingCount = computed(() => materials.value.filter((m) => ['未提交', '审查中', '待复核', '待审批'].includes(m.reviewStatus)).length);
const archivedCount = computed(() => materials.value.filter((m) => m.reviewStatus === '已归档').length);

const typeCls = (t: string) => (t === '口播脚本' ? 'gold' : t === '话术' ? 'acc' : 'blue');
const statusCls = (s: string) => {
  if (s === '已归档') return 'green';
  if (s === '已驳回') return 'rose';
  if (s === '审查中' || s === '待复核' || s === '待审批') return 'orange';
  return 'acc';
};

async function load() {
  loading.value = true;
  try {
    const [m, a] = await Promise.all([
      request({ url: '/business/material/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }),
      request({ url: '/business/anchor/list', method: 'get', params: { pageNum: 1, pageSize: 999 } })
    ]);
    materials.value = m.rows || [];
    anchors.value = a.rows || [];
  } finally {
    loading.value = false;
  }
}
onMounted(async () => {
  const st = String(route.query.status || '');
  if (st && statusOptions.includes(st)) statusFilter.value = st;
  await load();
  if (String(route.query.action || '') === 'new' && canEdit.value) openAdd();
});

function openAdd() {
  dlg.form = { type: '口播脚本', ownerId: undefined, content: '', reviewStatus: '未提交' };
  dlg.visible = true;
}
function openEdit(m: any) {
  dlg.form = { ...m };
  dlg.visible = true;
}
async function submit() {
  if (!dlg.form.content) return ElMessage.warning('请填写素材内容');
  dlg.loading = true;
  try {
    if (dlg.form.materialId) {
      await request({ url: '/business/material', method: 'put', data: dlg.form });
    } else {
      await request({ url: '/business/material', method: 'post', data: dlg.form });
    }
    ElMessage.success('已保存');
    dlg.visible = false;
    load();
  } finally {
    dlg.loading = false;
  }
}
async function selfCheck() {
  dlg.checking = true;
  try {
    const res = await request({ url: '/business/material/selfCheck/' + dlg.form.materialId, method: 'post' });
    dlg.form.selfCheckResult = res.data;
    ElMessage.success(res.data || '自检完成');
    load();
  } finally {
    dlg.checking = false;
  }
}
async function submitReview() {
  dlg.submitting = true;
  try {
    // 后端原子送审：校验已自检 → 置待复核 + 建审查任务（流转合规复核员）
    await request({ url: '/business/material/submit/' + dlg.form.materialId, method: 'post' });
    ElMessage.success('已送审，合规复核员可在审查工作台接单');
    dlg.visible = false;
    load();
  } finally {
    dlg.submitting = false;
  }
}
async function remove() {
  await ElMessageBox.confirm('确认删除该素材？', '提示', { type: 'warning' });
  await request({ url: '/business/material/' + dlg.form.materialId, method: 'delete' });
  ElMessage.success('已删除');
  dlg.visible = false;
  load();
}
</script>

<style lang="scss" scoped>
.mw-page { display: flex; flex-direction: column; gap: 14px; }
.mw-head { display: flex; align-items: center; justify-content: space-between; gap: 16px; flex-wrap: wrap; }
.mw-stats { display: flex; flex-wrap: wrap; gap: 10px; }
.mw-stat { display: flex; align-items: baseline; gap: 6px; border: 1px solid var(--line-soft); background: var(--panel); border-radius: 10px; padding: 8px 14px; white-space: nowrap; }
.mw-stat b { font-size: 18px; color: var(--text); font-variant-numeric: tabular-nums; }
.mw-stat b.warn { color: var(--orange); }
.mw-stat b.ok { color: var(--emerald, #34d399); }
.mw-stat span { font-size: 11.5px; color: var(--mut); }

.mw-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 14px; }
.mw-filters { display: flex; flex-wrap: wrap; gap: 6px; margin-top: -4px; }
.mw-chip { border: 1px solid var(--line-soft); background: transparent; color: var(--mut); border-radius: 7px; padding: 4px 10px; font-size: 11px; cursor: pointer; }
.mw-chip:hover { border-color: var(--a40); color: var(--accent-t); }
.mw-chip.on { border-color: var(--accent); background: var(--a10); color: var(--accent-t); }
.mw-card { border-radius: 12px; border: 1px solid var(--line-soft); background: linear-gradient(170deg, var(--panel2), var(--panel)); padding: 14px 16px; cursor: pointer; transition: border-color .15s, transform .15s; }
.mw-card:hover { border-color: var(--a40); transform: translateY(-2px); }
.mw-top { display: flex; gap: 6px; flex-wrap: wrap; }
.tg { font-size: 10.5px; border-radius: 5px; padding: 1px 8px; white-space: nowrap; }
.tg.gold { background: var(--gold-bg); color: var(--gold); }
.tg.acc { background: var(--a10); color: var(--accent-t); }
.tg.blue { background: var(--blue-bg); color: var(--blue-t); }
.tg.green { background: var(--emerald-bg); color: var(--emerald-t); }
.tg.rose { background: var(--rose-bg); color: var(--rose); }
.tg.orange { background: var(--orange-bg); color: var(--orange); }
.mw-content { margin-top: 10px; font-size: 13px; color: var(--sub); line-height: 1.6; display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden; }
.mw-foot { margin-top: 12px; display: flex; justify-content: space-between; font-size: 11px; color: var(--faint); }
.mw-empty { grid-column: 1 / -1; text-align: center; color: var(--faint); padding: 40px 0; }
.mw-head-r { display: flex; align-items: center; gap: 10px; }
.mw-lens {
  font-size: 11px; font-weight: 700; padding: 3px 12px; border-radius: 12px;
  color: var(--accent-t); background: var(--a10); border: 1px solid var(--accent);
}
.mw-selfcheck {
  margin-top: 8px; font-size: 11.5px; line-height: 1.5; padding: 6px 10px; border-radius: 8px;
  background: var(--emerald-bg); color: var(--emerald-t);
}
.mw-selfcheck.warn { background: var(--orange-bg); color: var(--orange); }
.mw-selfcheck.drawer { margin: 0 0 12px; }
</style>

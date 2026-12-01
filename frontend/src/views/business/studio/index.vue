<template>
  <div class="st-page" v-loading="loading">
    <div class="st-head">
      <div class="st-stats">
        <div class="st-stat"><b>{{ studios.length }}</b><span>直播间</span></div>
        <div class="st-stat"><b class="ok">{{ availableCount }}</b><span>可用</span></div>
        <div class="st-stat"><b class="warn">{{ busyCount }}</b><span>停用/维修</span></div>
      </div>
      <el-button type="primary" plain icon="Plus" @click="openAdd" v-hasPermi="['business:studio:add']">新增场地</el-button>
    </div>

    <div class="st-grid">
      <div v-for="s in studios" :key="s.studioId" class="st-card" :class="{ off: s.status !== '可用' }" @click="openEdit(s)">
        <div class="st-top">
          <span class="st-name">{{ s.studioName }}</span>
          <span class="tg" :class="s.status === '可用' ? 'green' : s.status === '维修' ? 'rose' : 'orange'">{{ s.status }}</span>
        </div>
        <div class="st-meta">{{ s.type || '直播间' }}</div>
        <div class="st-remark">{{ s.remark || '—' }}</div>
      </div>
      <div v-if="!studios.length" class="st-empty">暂无场地</div>
    </div>

    <el-drawer v-model="dlg.visible" :title="dlg.form.studioId ? '编辑场地' : '新增场地'" size="400px" append-to-body>
      <el-form :model="dlg.form" label-position="top">
        <el-form-item label="场地名称"><el-input v-model="dlg.form.studioName" placeholder="如 A厅 · 主直播间" /></el-form-item>
        <el-form-item label="场地类型">
          <el-select v-model="dlg.form.type" style="width: 100%">
            <el-option v-for="t in ['直播间', '演播厅', '外景']" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="dlg.form.status" style="width: 100%">
            <el-option v-for="t in ['可用', '停用', '维修']" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="dlg.form.remark" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button v-if="dlg.form.studioId" type="danger" plain icon="Delete" @click="remove" v-hasPermi="['business:studio:remove']">删除</el-button>
        <el-button @click="dlg.visible = false">取 消</el-button>
        <el-button type="primary" :loading="dlg.loading" @click="submit" v-hasPermi="['business:studio:add', 'business:studio:edit']">保 存</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import request from '@/utils/request';

const loading = ref(false);
const studios = ref<any[]>([]);
const dlg = reactive({ visible: false, loading: false, form: {} as any });
useOverlayDismiss(dlg);


const availableCount = computed(() => studios.value.filter((s) => s.status === '可用').length);
const busyCount = computed(() => studios.value.filter((s) => s.status !== '可用').length);

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/studio/list', method: 'get', params: { pageNum: 1, pageSize: 999 } });
    studios.value = res.rows || [];
  } finally {
    loading.value = false;
  }
}
onMounted(load);

function openAdd() {
  dlg.form = { studioName: '', type: '直播间', status: '可用', remark: '' };
  dlg.visible = true;
}
function openEdit(s: any) {
  dlg.form = { ...s };
  dlg.visible = true;
}
async function submit() {
  if (!dlg.form.studioName) return ElMessage.warning('请填写场地名称');
  dlg.loading = true;
  try {
    if (dlg.form.studioId) {
      await request({ url: '/business/studio', method: 'put', data: dlg.form });
    } else {
      await request({ url: '/business/studio', method: 'post', data: dlg.form });
    }
    ElMessage.success('已保存');
    dlg.visible = false;
    load();
  } finally {
    dlg.loading = false;
  }
}
async function remove() {
  await ElMessageBox.confirm(`确认删除场地「${dlg.form.studioName}」？`, '提示', { type: 'warning' });
  await request({ url: '/business/studio/' + dlg.form.studioId, method: 'delete' });
  ElMessage.success('已删除');
  dlg.visible = false;
  load();
}
</script>

<style lang="scss" scoped>
.st-page { display: flex; flex-direction: column; gap: 14px; }
.st-head { display: flex; align-items: center; justify-content: space-between; gap: 16px; flex-wrap: wrap; }
.st-stats { display: flex; flex-wrap: wrap; gap: 10px; }
.st-stat { display: flex; align-items: baseline; gap: 6px; border: 1px solid var(--line-soft); background: var(--panel); border-radius: 10px; padding: 8px 14px; white-space: nowrap; }
.st-stat b { font-size: 18px; color: var(--text); font-variant-numeric: tabular-nums; }
.st-stat b.ok { color: var(--emerald, #34d399); }
.st-stat b.warn { color: var(--orange); }
.st-stat span { font-size: 11.5px; color: var(--mut); }

.st-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(230px, 1fr)); gap: 14px; }
.st-card { border-radius: 12px; border: 1px solid var(--line-soft); background: linear-gradient(170deg, var(--panel2), var(--panel)); padding: 14px 16px; border-top: 2px solid var(--emerald, #34d399); cursor: pointer; transition: border-color .15s, transform .15s; }
.st-card:hover { transform: translateY(-2px); border-color: var(--a40); }
.st-card.off { border-top-color: var(--orange); opacity: .88; }
.st-top { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
.st-name { font-size: 15px; font-weight: 700; color: var(--text); }
.tg { font-size: 10.5px; border-radius: 5px; padding: 1px 8px; white-space: nowrap; }
.tg.green { background: var(--emerald-bg); color: var(--emerald-t); }
.tg.rose { background: var(--rose-bg); color: var(--rose); }
.tg.orange { background: var(--orange-bg); color: var(--orange); }
.st-meta { margin-top: 8px; font-size: 12px; color: var(--accent-t); }
.st-remark { margin-top: 6px; font-size: 12px; color: var(--mut); }
.st-empty { grid-column: 1 / -1; text-align: center; color: var(--faint); padding: 40px 0; }
</style>

<template>
  <div class="rc-page" v-loading="loading">
    <div class="rc-head">
      <div class="rc-stats">
        <div v-for="s in statList" :key="s.label" class="rc-stat" :style="{ '--c': s.color }">
          <b>{{ s.value }}</b><span>{{ s.label }}</span>
        </div>
      </div>
      <span class="rc-lens" v-if="!canEdit">经理视角 · 只读</span>
    </div>

    <div class="rc-board">
      <div v-for="col in columns" :key="col.key" class="rc-col" :style="{ '--c': col.color }">
        <div class="rc-col-head">
          <span class="dot"></span><span class="name">{{ col.key }}</span><span class="cnt">{{ col.items.length }}</span>
        </div>
        <div class="rc-col-body">
          <div v-for="it in col.items" :key="it.rectifyId" class="rc-card">
            <div class="rc-snippet">{{ snippetOf(it.violationId) }}</div>
            <div class="rc-meta">
              <span class="sev" :class="sevCls(it.violationId)">{{ severityOf(it.violationId) }}</span>
              <span class="deadline" :class="{ rose: overdue(it) }">{{ (it.deadline || '').slice(0, 10) }}</span>
            </div>
            <div class="rc-acts" v-if="canEdit">
              <el-button size="small" text type="primary" v-hasPermi="['business:rectify:edit']" @click="assign(it)">指派</el-button>
              <el-button v-if="it.status === '待复审'" size="small" text type="success" v-hasPermi="['business:rectify:edit']" @click="reReview(it, true)">复审通过</el-button>
              <el-button v-if="it.status === '待复审'" size="small" text type="warning" v-hasPermi="['business:rectify:edit']" @click="reReview(it, false)">复审驳回</el-button>
            </div>
          </div>
          <div v-if="!col.items.length" class="rc-empty">暂无</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import request from '@/utils/request';
import { useUserStore } from '@/store/modules/user';

const userStore = useUserStore();
const canEdit = computed(() => (userStore.permissions || []).includes('business:rectify:edit'));
const loading = ref(false);
const rectifies = ref<any[]>([]);
const violations = ref<any[]>([]);

const vioMap = computed(() => Object.fromEntries(violations.value.map((v) => [v.violationId, v])));
const snippetOf = (id: any) => vioMap.value[id]?.snippet || '—';
const severityOf = (id: any) => vioMap.value[id]?.severity || '—';
const sevCls = (id: any) => (severityOf(id) === '高' || severityOf(id) === '严重' ? 'hi' : severityOf(id) === '中' ? 'mid' : 'lo');
const overdue = (it: any) => {
  if (it.status === '已完成' || it.status === '已销项') return false;
  if (!it.deadline) return false;
  return new Date(String(it.deadline).slice(0, 10)).getTime() < Date.now();
};

const STATUS = ['整改中', '待复审', '已完成', '已销项'];
const COLORS: Record<string, string> = {
  整改中: 'var(--rose)',
  待复审: 'var(--orange)',
  已完成: 'var(--emerald, #34d399)',
  已销项: 'var(--accent)'
};
const columns = computed(() => {
  const g: Record<string, any[]> = {};
  STATUS.forEach((s) => (g[s] = []));
  rectifies.value.forEach((r) => ((g[r.status] = g[r.status] || []).push(r)));
  return STATUS.map((s) => ({ key: s, color: COLORS[s] || 'var(--accent)', items: g[s] || [] }));
});
const statList = computed(() =>
  STATUS.map((s) => ({ label: s, value: (columns.value.find((c) => c.key === s)?.items || []).length, color: COLORS[s] || 'var(--accent)' }))
);

async function load() {
  loading.value = true;
  try {
    const [r, v] = await Promise.all([
      request({ url: '/business/rectify/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }),
      request({ url: '/business/violation/list', method: 'get', params: { pageNum: 1, pageSize: 999 } })
    ]);
    rectifies.value = r.rows || [];
    violations.value = v.rows || [];
  } finally {
    loading.value = false;
  }
}
onMounted(load);

async function assign(it: any) {
  const { value } = await ElMessageBox.prompt('责任人用户ID（operator=5）', '整改指派', { inputValue: String(it.ownerId || 5), inputPattern: /^\d+$/, inputErrorMessage: '请输入数字ID' });
  await request({ url: '/business/rectify/assign/' + it.rectifyId, method: 'post', data: { ownerId: Number(value) } });
  ElMessage.success('已指派');
  load();
}
async function reReview(it: any, pass: boolean) {
  await ElMessageBox.confirm(pass ? '确认复审通过并销项？' : '确认复审驳回、退回整改？', '整改复审', { type: 'warning' });
  await request({ url: '/business/rectify/reReview/' + it.rectifyId, method: 'post', data: { pass } });
  ElMessage.success(pass ? '已销项' : '已退回整改');
  load();
}
</script>

<style lang="scss" scoped>
.rc-page { display: flex; flex-direction: column; gap: 14px; }
.rc-head { display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap; }
.rc-lens {
  font-size: 11px; font-weight: 700; padding: 3px 12px; border-radius: 12px;
  color: var(--mut); background: var(--chip-bg); border: 1px solid var(--line-soft);
}
.rc-stats { display: flex; flex-wrap: wrap; gap: 10px; }
.rc-stat { display: flex; align-items: baseline; gap: 6px; border: 1px solid var(--line-soft); background: var(--panel); border-radius: 10px; padding: 8px 14px; white-space: nowrap; }
.rc-stat b { font-size: 18px; color: var(--c); font-variant-numeric: tabular-nums; }
.rc-stat span { font-size: 11.5px; color: var(--mut); }

.rc-board { display: flex; gap: 12px; align-items: flex-start; overflow-x: auto; padding-bottom: 6px; }
.rc-col { flex: 1 0 220px; min-width: 220px; max-width: 280px; border-radius: 12px; background: var(--panel2, var(--panel)); border: 1px solid var(--line-soft); }
.rc-col-head { display: flex; align-items: center; gap: 8px; padding: 12px 14px; border-bottom: 1px solid var(--line-soft); }
.rc-col-head .dot { width: 8px; height: 8px; border-radius: 50%; background: var(--c); box-shadow: 0 0 8px var(--c); }
.rc-col-head .name { font-size: 13px; font-weight: 600; color: var(--text); white-space: nowrap; }
.rc-col-head .cnt { margin-left: auto; font-size: 11px; color: var(--faint); background: var(--chip-bg); border-radius: 999px; padding: 1px 8px; }
.rc-col-body { display: flex; flex-direction: column; gap: 10px; padding: 12px; min-height: 60px; }
.rc-card { border-radius: 10px; border: 1px solid var(--line-soft); background: var(--panel); padding: 11px 13px; }
.rc-snippet { font-size: 13px; color: var(--text); line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.rc-meta { margin-top: 8px; display: flex; align-items: center; justify-content: space-between; gap: 8px; }
.sev { font-size: 11px; font-weight: 700; }
.sev.hi { color: var(--rose); }
.sev.mid { color: var(--gold); }
.sev.lo { color: var(--emerald, #34d399); }
.deadline { font-size: 11px; color: var(--faint); font-variant-numeric: tabular-nums; }
.deadline.rose { color: var(--rose); font-weight: 700; }
.rc-empty { text-align: center; font-size: 12px; color: var(--faint); padding: 18px 0; }
.rc-acts { margin-top: 8px; display: flex; gap: 4px; flex-wrap: wrap; }
</style>

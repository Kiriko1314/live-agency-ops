<template>
  <div class="au-page">
    <div class="au-hero">
      <div>
        <div class="au-title">操作审计</div>
        <div class="au-sub">业务模块操作留痕：谁在什么时间改了哪条数据、结果如何</div>
      </div>
      <el-button size="small" text :loading="loading" @click="load">刷新</el-button>
    </div>

    <div class="au-kpis">
      <div v-for="k in kpis" :key="k.label" class="au-kpi" :style="{ '--kc': k.color }" @click="pickKpi(k.label)">
        <div class="k-num">{{ k.value }}</div>
        <div class="k-label">{{ k.label }}</div>
      </div>
    </div>

    <div class="au-toolbar">
      <div class="au-chips">
        <span v-for="c in chips" :key="c.key" class="chip" :class="{ on: typeFilter === c.key }" @click="typeFilter = c.key">{{ c.label }}</span>
      </div>
      <el-input v-model="keyword" class="au-search" placeholder="搜索操作人、模块或参数…" clearable />
    </div>

    <div v-loading="loading" class="au-timeline">
      <template v-for="g in grouped" :key="g.day">
        <div class="au-day">
          <span class="day-label">{{ g.day }}</span>
          <span class="day-count">{{ g.items.length }} 条</span>
        </div>
        <div v-for="it in g.items" :key="it.operId" class="au-row" :class="{ fail: it.status === 1 }">
          <div class="au-time">{{ (it.operTime || '').slice(11, 16) }}</div>
          <div class="au-dot" :class="typeCls(it.businessType)"></div>
          <div class="au-main">
            <div class="au-line1">
              <span class="au-op">{{ it.operName || '系统' }}</span>
              <span class="au-act" :class="typeCls(it.businessType)">{{ typeText(it.businessType) }}</span>
              <span class="au-title2">{{ it.title }}</span>
              <span v-if="it.status === 1" class="au-fail">失败</span>
            </div>
            <div class="au-line2">
              <span class="au-url">{{ it.requestMethod }} {{ it.operUrl }}</span>
              <span v-if="it.costTime != null" class="au-cost">{{ it.costTime }}ms</span>
            </div>
            <div v-if="it.errorMsg" class="au-err">{{ it.errorMsg }}</div>
            <div v-else-if="paramText(it.operParam)" class="au-param" :title="it.operParam">{{ paramText(it.operParam) }}</div>
          </div>
        </div>
      </template>
      <div v-if="!grouped.length && !loading" class="au-empty">{{ keyword || typeFilter !== 'all' ? '没有匹配的操作记录' : '暂无操作记录' }}</div>
    </div>

  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import request from '@/utils/request';
import { ElMessage } from 'element-plus';


interface LogItem {
  operId: number;
  title: string;
  businessType: number;
  operName: string;
  operUrl: string;
  requestMethod: string;
  operParam: string;
  status: number;
  errorMsg: string;
  operTime: string;
  costTime: number;
}

const loading = ref(false);
const items = ref<LogItem[]>([]);
const keyword = ref('');
const typeFilter = ref('all');

const chips = [
  { key: 'all', label: '全部' },
  { key: '1', label: '新增' },
  { key: '2', label: '修改' },
  { key: '3', label: '删除' },
  { key: 'fail', label: '失败' }
];

const TYPE_TEXT: Record<number, string> = { 1: '新增', 2: '修改', 3: '删除', 4: '授权', 5: '导出', 6: '导入', 7: '强退', 8: '生成代码', 9: '清空数据' };
const TYPE_CLS: Record<number, string> = { 1: 'ins', 2: 'upd', 3: 'del', 4: 'auth', 5: 'exp' };

function typeText(t: number) { return TYPE_TEXT[t] || '操作'; }
function typeCls(t: number) { return TYPE_CLS[t] || 'other'; }

function paramText(p: string) {
  if (!p) return '';
  return p.length > 90 ? p.slice(0, 90) + '…' : p;
}

const filtered = computed(() => {
  const kw = keyword.value.trim().toLowerCase();
  return items.value.filter((i) => {
    if (typeFilter.value === 'fail') {
      if (i.status !== 1) return false;
    } else if (typeFilter.value !== 'all' && String(i.businessType) !== typeFilter.value) {
      return false;
    }
    if (!kw) return true;
    return [i.operName, i.title, i.operParam, i.operUrl, i.errorMsg].some((v) => (v || '').toLowerCase().includes(kw));
  });
});

const grouped = computed(() => {
  const map: Record<string, LogItem[]> = {};
  filtered.value.forEach((i) => {
    const day = (i.operTime || '').slice(0, 10) || '未知日期';
    (map[day] = map[day] || []).push(i);
  });
  return Object.keys(map)
    .sort((a, b) => (a < b ? 1 : -1))
    .map((day) => ({ day, items: map[day] }));
});

const kpis = computed(() => {
  const all = items.value;
  return [
    { label: '操作总数', value: all.length, color: 'var(--accent)' },
    { label: '新增', value: all.filter((i) => i.businessType === 1).length, color: 'var(--emerald, #34d399)' },
    { label: '修改', value: all.filter((i) => i.businessType === 2).length, color: 'var(--blue)' },
    { label: '删除 / 失败', value: all.filter((i) => i.businessType === 3 || i.status === 1).length, color: 'var(--rose)' }
  ];
});

/** KPI 卡片 → 原地应用类型筛选，列表直接刷新 */
function pickKpi(label: string) {
  const map: Record<string, string> = { 操作总数: 'all', 新增: '1', 修改: '2', '删除 / 失败': '3' };
  typeFilter.value = map[label] || 'all';
}

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/stats/auditLogs', method: 'get' });
    items.value = res.data?.items || [];
  } catch (e: any) {
    ElMessage.error(e?.msg || '审计数据加载失败');
  } finally {
    loading.value = false;
  }
}

onMounted(load);
</script>

<style lang="scss" scoped>
.au-page { display: flex; flex-direction: column; gap: 14px; }

.au-hero {
  display: flex; align-items: center; justify-content: space-between; gap: 16px;
  padding: 16px 20px; border-radius: 12px; border: 1px solid var(--line-soft);
  background: linear-gradient(120deg, var(--c1t, rgba(34, 211, 238, .1)), transparent 60%), var(--panel);
}
.au-title { font-size: 17px; font-weight: 800; color: var(--text); letter-spacing: .5px; }
.au-sub { font-size: 12px; color: var(--faint); margin-top: 3px; }

.au-kpis { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; }
@media (max-width: 900px) { .au-kpis { grid-template-columns: repeat(2, 1fr); } }
.au-kpi { padding: 14px 16px; border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel); border-left: 3px solid var(--kc); cursor: pointer; transition: transform .16s, box-shadow .16s; }
.au-kpi:hover { transform: translateY(2px); box-shadow: inset 0 2px 10px rgba(0, 0, 0, .1); }
.k-num { font-size: 30px; font-weight: 800; color: var(--kc); line-height: 1.1; font-variant-numeric: tabular-nums; }
.k-label { font-size: 12px; color: var(--mut); margin-top: 4px; }

.au-toolbar { display: flex; align-items: center; justify-content: space-between; gap: 12px; flex-wrap: wrap; }
.au-chips { display: flex; gap: 6px; font-size: 12px; }
.chip { padding: 4px 12px; border-radius: 20px; cursor: pointer; color: var(--mut); border: 1px solid var(--line-soft); }
.chip.on { color: var(--accent-t); border-color: var(--accent); background: var(--a10, rgba(34, 211, 238, .1)); }
.au-search { width: 280px; }

.au-timeline { border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel); padding: 8px 16px 14px; }
.au-day { display: flex; align-items: baseline; gap: 10px; padding: 14px 0 6px; border-bottom: 1px dashed var(--line-soft); }
.day-label { font-size: 13px; font-weight: 700; color: var(--text); }
.day-count { font-size: 11.5px; color: var(--faint); }

.au-row { display: flex; align-items: flex-start; gap: 12px; padding: 10px 0; border-bottom: 1px solid var(--line-soft); }
.au-row:last-child { border-bottom: 0; }
.au-time { width: 44px; flex-shrink: 0; font-size: 12px; color: var(--faint); font-variant-numeric: tabular-nums; padding-top: 1px; }
.au-dot { width: 8px; height: 8px; border-radius: 50%; margin-top: 5px; flex-shrink: 0; background: var(--mut); }
.au-dot.ins { background: var(--emerald, #34d399); }
.au-dot.upd { background: var(--blue); }
.au-dot.del { background: var(--rose); }
.au-dot.exp { background: var(--gold); }

.au-main { flex: 1; min-width: 0; }
.au-line1 { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; font-size: 13px; }
.au-op { color: var(--accent-t); font-weight: 600; }
.au-act { font-size: 11px; padding: 1px 7px; border-radius: 9px; background: var(--input-bg, rgba(2, 6, 23, .4)); color: var(--mut); }
.au-act.ins { color: var(--emerald, #34d399); }
.au-act.upd { color: var(--blue); }
.au-act.del { color: var(--rose); }
.au-act.exp { color: var(--gold); }
.au-title2 { color: var(--text); font-weight: 600; }
.au-fail { font-size: 11px; color: var(--rose); border: 1px solid var(--rose); border-radius: 9px; padding: 0 7px; }
.au-line2 { display: flex; gap: 12px; margin-top: 3px; font-size: 11.5px; color: var(--faint); }
.au-url { font-family: Consolas, monospace; }
.au-cost { font-variant-numeric: tabular-nums; }
.au-err { margin-top: 4px; font-size: 11.5px; color: var(--rose); }
.au-param { margin-top: 4px; font-size: 11.5px; color: var(--mut); word-break: break-all; }

.au-empty { text-align: center; padding: 40px 0; color: var(--faint); font-size: 12.5px; }
</style>

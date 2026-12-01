<template>
  <div class="st">
    <div class="st-head">
      <div>
        <h1>结算中心</h1>
        <p>分账口径：平台费 6% · 主播分成 金20% / 银15% / 铜10% / 其他8% · 毛利 = 应结 − 平台费 − 分成 − 成本</p>
      </div>
      <div class="head-act">
        <el-button size="small" @click="exportCsv">导出对账表 ↓</el-button>
        <el-button v-if="canSettleBtn" size="small" type="primary" :loading="generating" @click="generate">生成结算单</el-button>
      </div>
    </div>

    <div class="kpis">
      <div v-for="k in kpiCards" :key="k.label" class="kpi" :style="{ '--c': k.color }" @click="openKpi(k)">
        <div class="k-label">{{ k.label }}</div>
        <div class="k-val">{{ k.value }}<small>{{ k.unit }}</small></div>
        <div class="k-foot">{{ k.foot }}</div>
      </div>
    </div>

    <div class="lanes">
      <div v-for="(lane, name) in lanes" :key="name" class="lane" :data-l="name">
        <div class="l-head"><span>{{ name }}</span><b>{{ lane.length }}</b></div>
        <div class="l-body">
          <div v-for="r in lane" :key="r.id" class="l-card" @click="openRow(r)">
            <div class="l-top"><span class="l-no">{{ r.orderNo }}</span><i class="l-amt">¥{{ wan(r.settleAmount) }}</i></div>
            <div class="l-mid">{{ r.clientName }} → {{ r.anchorName || '未指派' }}</div>
            <div class="l-due">到期 {{ fmtDate(r.dueDate) }}<template v-if="r.settledAt"> · 结于 {{ fmtDate(r.settledAt) }}</template></div>
          </div>
          <div v-if="!lane.length" class="l-empty">无</div>
        </div>
      </div>
    </div>

    <div class="panel">
      <div class="ph"><span class="t">分账明细</span><span class="s">点行看分账拆解 · 待结算/逾期可标记结算</span></div>
      <el-table :data="rows" size="small" class="st-table" @row-click="openRow">
        <el-table-column prop="orderNo" label="商单" width="120" />
        <el-table-column prop="clientName" label="客户" min-width="110" show-overflow-tooltip />
        <el-table-column prop="anchorName" label="主播" width="90" />
        <el-table-column label="应结" width="90">
          <template #default="{ row }">¥{{ wan(row.settleAmount) }}</template>
        </el-table-column>
        <el-table-column label="平台费" width="80">
          <template #default="{ row }">¥{{ wan(row.platformFee) }}</template>
        </el-table-column>
        <el-table-column label="主播分成" width="90">
          <template #default="{ row }">¥{{ wan(row.anchorShare) }}</template>
        </el-table-column>
        <el-table-column label="成本" width="80">
          <template #default="{ row }">¥{{ wan(row.cost) }}</template>
        </el-table-column>
        <el-table-column label="毛利" width="90">
          <template #default="{ row }"><b :class="{ neg: row.grossProfit < 0 }">¥{{ wan(row.grossProfit) }}</b></template>
        </el-table-column>
        <el-table-column prop="dueDate" label="到期" width="100">
          <template #default="{ row }">{{ fmtDate(row.dueDate) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }"><i class="s-tag" :data-s="row.status">{{ row.status }}</i></template>
        </el-table-column>
        <el-table-column label="操作" width="90">
          <template #default="{ row }">
            <el-button v-if="row.status !== '已结算' && canSettleBtn" link size="small" type="primary" @click.stop="settle(row)">标记结算</el-button>
            <span v-else class="done">已完成</span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-drawer v-model="detail.visible" :with-header="false" size="390px" class="st-drawer" append-to-body>
      <div class="dw">
        <div class="dw-kind">{{ detail.kind }}</div>
        <h3>{{ detail.title }}</h3>
        <p class="dw-sub">{{ detail.sub }}</p>
        <div class="dw-rows">
          <div v-for="row in detail.rows" :key="row.k" class="dw-row"><span>{{ row.k }}</span><b :class="{ neg: row.neg }">{{ row.v }}</b></div>
        </div>
        <div class="dw-actions">
          <button v-if="detail.canSettle" @click="settle(detail.row)">标记结算 ✓</button>
          <button @click="goOrder">去商单页 →</button>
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
import { ElMessage, ElMessageBox } from 'element-plus';
import { safePush } from '@/utils/navigation';
import { checkPermi } from '@/utils/permission';

const canSettleBtn = checkPermi(['business:settlement:settle']);

const router = useRouter();
const summary = ref<any>({});
const rows = ref<any[]>([]);
const lanes = ref<Record<string, any[]>>({});
const generating = ref(false);
const detail = reactive({ visible: false, kind: '', title: '', sub: '', rows: [] as any[], canSettle: false, row: null as any });
useOverlayDismiss(detail);

const wan = (v: any) => Number(v || 0) >= 10000 ? (Number(v) / 10000).toFixed(2) + '万' : Number(v || 0).toLocaleString();
const fmtDate = (s: any) => String(s || '').slice(0, 10);

const kpiCards = computed(() => [
  { label: '待结算', value: wan(summary.value.pending), unit: '', foot: `${summary.value.pendingCnt || 0} 笔在账期`, color: 'var(--accent)' },
  { label: '已结算', value: wan(summary.value.settled), unit: '', foot: `${summary.value.settledCnt || 0} 笔已打款`, color: '#059669' },
  { label: '逾期金额', value: wan(summary.value.overdue), unit: '', foot: `${summary.value.overdueCnt || 0} 笔需催收`, color: '#e11d48' },
  { label: '本月入账毛利', value: wan(summary.value.monthGross), unit: '', foot: '本月入账单毛利合计', color: '#b45309' }
]);

async function load() {
  const [s, l] = await Promise.all([
    request({ url: '/business/settlement/summary', method: 'get' }) as any,
    request({ url: '/business/settlement/list', method: 'get' }) as any
  ]);
  summary.value = s.data || {};
  rows.value = l.data?.rows || [];
  lanes.value = l.data?.lanes || {};
}

function openKpi(k: any) {
  const tips: Record<string, string> = {
    待结算: '状态为待结算的结算单应结金额合计，按到期日进入泳道。',
    已结算: '已标记结算并完成打款的金额合计。',
    逾期金额: '已过到期日仍未结算的金额，需优先催收或走争议流程。',
    本月入账毛利: '本月创建入账的结算单毛利合计（应结−平台费−分成−成本）。'
  };
  Object.assign(detail, {
    visible: true, kind: '结算汇总', title: k.label, sub: tips[k.label] || '', canSettle: false, row: null,
    rows: [{ k: '当前值', v: k.value }, { k: '笔数', v: k.foot }]
  });
}
function openRow(r: any) {
  if (!r || !r.id) return;
  Object.assign(detail, {
    visible: true, kind: '分账拆解', title: `${r.orderNo} · ${r.clientName}`, sub: `主播 ${r.anchorName || '未指派'}（${r.anchorLevel || '-'}）· 到期 ${fmtDate(r.dueDate)}`,
    canSettle: r.status !== '已结算' && canSettleBtn, row: r,
    rows: [
      { k: '应结金额', v: '¥' + Number(r.settleAmount).toLocaleString() },
      { k: '平台费 6%', v: '-¥' + Number(r.platformFee).toLocaleString() },
      { k: '主播分成', v: '-¥' + Number(r.anchorShare).toLocaleString() },
      { k: '执行成本', v: '-¥' + Number(r.cost).toLocaleString() },
      { k: '毛利', v: '¥' + Number(r.grossProfit).toLocaleString(), neg: Number(r.grossProfit) < 0 },
      { k: '状态', v: r.status },
      { k: '账期泳道', v: r.lane }
    ]
  });
}
async function settle(r: any) {
  if (!r) return;
  await ElMessageBox.confirm(`确认将 ${r.orderNo} 标记为已结算？`, '标记结算', { type: 'warning' });
  const res: any = await request({ url: `/business/settlement/settle/${r.id}`, method: 'post' });
  if (res.code === 200) {
    ElMessage.success('已标记结算');
    detail.visible = false;
    await load();
  } else ElMessage.error(res.msg || '操作失败');
}
async function generate() {
  generating.value = true;
  try {
    const res: any = await request({ url: '/business/settlement/generate', method: 'post' });
    if (res.code === 200) {
      const n = res.data?.generated || 0;
      if (n > 0) ElMessage.success(`已为 ${n} 个完播/在途商单生成结算单（账期 30 天）`);
      else ElMessage.info('没有待生成的商单，所有在途单已有结算单');
      await load();
    } else ElMessage.error(res.msg || '生成失败');
  } finally {
    generating.value = false;
  }
}
function goOrder() {
  detail.visible = false;
  safePush(router, '/operationManage/order');
}
function exportCsv() {
  const head = ['结算ID', '商单', '客户', '主播', '应结', '平台费', '主播分成', '成本', '毛利', '状态', '到期', '结算时间'];
  const lines = rows.value.map((r) => [r.id, r.orderNo, r.clientName, r.anchorName || '', r.settleAmount, r.platformFee, r.anchorShare, r.cost, r.grossProfit, r.status, fmtDate(r.dueDate), fmtDate(r.settledAt)].join(','));
  const blob = new Blob(['\ufeff' + [head.join(','), ...lines].join('\n')], { type: 'text/csv' });
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob);
  a.download = '结算对账表.csv';
  a.click();
  URL.revokeObjectURL(a.href);
  ElMessage.success('对账表已导出');
}

onMounted(load);
</script>

<style scoped>
.st { padding: 16px 18px 24px; color: var(--text); }
.st-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 14px; margin-bottom: 12px; flex-wrap: wrap; }
.st-head h1 { margin: 0 0 4px; font-size: 21px; }
.st-head p { margin: 0; font-size: 11.5px; color: var(--mut); }
.head-act { display: flex; gap: 8px; }

.kpis { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 12px; margin-bottom: 12px; }
.kpi { min-width: 0; padding: 12px 15px; border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel); cursor: pointer; border-left: 3px solid var(--c); transition: transform .16s, box-shadow .16s; }
.kpi:hover { transform: translateY(2px); box-shadow: inset 0 2px 10px rgba(0,0,0,.1); }
.k-label { font-size: 12px; color: var(--mut); }
.k-val { margin-top: 4px; font-size: 23px; font-weight: 800; color: var(--c); font-variant-numeric: tabular-nums; }
.k-val small { font-size: 11px; font-weight: 400; margin-left: 3px; color: var(--faint); }
.k-foot { margin-top: 2px; font-size: 11px; color: var(--faint); }

.lanes { display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: 10px; margin-bottom: 12px; }
.lane { min-width: 0; border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel); padding: 10px; }
.l-head { display: flex; justify-content: space-between; font-size: 12.5px; font-weight: 700; margin-bottom: 8px; }
.l-head b { color: var(--faint); }
.lane[data-l='已逾期'] .l-head { color: #e11d48; }
.lane[data-l='7天内'] .l-head { color: #b45309; }
.lane[data-l='已结算'] .l-head { color: #059669; }
.l-body { display: flex; flex-direction: column; gap: 7px; max-height: 240px; overflow-y: auto; }
.l-card { border-radius: 9px; border: 1px solid var(--line-soft); background: var(--panel2, var(--panel)); padding: 8px 10px; cursor: pointer; transition: transform .15s, box-shadow .15s; }
.l-card:hover { transform: translateY(2px); box-shadow: inset 0 2px 8px rgba(0,0,0,.1); }
.l-top { display: flex; justify-content: space-between; gap: 6px; font-size: 11.5px; }
.l-no { font-weight: 600; }
.l-amt { font-style: normal; color: var(--accent-t, var(--accent)); font-weight: 700; }
.l-mid { font-size: 10.5px; color: var(--mut); margin: 3px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.l-due { font-size: 10px; color: var(--faint); }
.l-empty { text-align: center; color: var(--faint); font-size: 11px; padding: 14px 0; }

.panel { border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel); padding: 14px 16px; }
.ph { display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 8px; }
.ph .t { font-size: 14.5px; font-weight: 700; }
.ph .s { font-size: 11px; color: var(--faint); }
.st-table { width: 100%; }
.s-tag { font-style: normal; font-size: 10.5px; padding: 2px 8px; border-radius: 999px; background: rgba(148,163,184,.15); color: var(--sub); }
.s-tag[data-s='待结算'] { background: rgba(34,211,238,.12); color: var(--accent-t, var(--accent)); }
.s-tag[data-s='逾期'] { background: rgba(251,113,133,.15); color: #e11d48; }
.s-tag[data-s='已结算'] { background: rgba(52,211,153,.15); color: #059669; }
.neg { color: #e11d48; }
.done { font-size: 11px; color: var(--faint); }

@media (max-width: 1280px) {
  .kpis { grid-template-columns: repeat(2, minmax(0, 1fr)); }
  .lanes { grid-template-columns: repeat(3, minmax(0, 1fr)); }
}
</style>

<style>
.st-drawer .dw { padding: 24px 22px; }
.st-drawer .dw-kind { font-size: 10px; letter-spacing: .18em; color: var(--accent-t, var(--accent)); }
.st-drawer .dw h3 { margin: 8px 0 6px; font-size: 19px; }
.st-drawer .dw-sub { margin: 0 0 16px; font-size: 12.5px; line-height: 1.7; color: var(--mut); }
.st-drawer .dw-rows { border-top: 1px solid var(--line-soft); }
.st-drawer .dw-row { display: flex; justify-content: space-between; gap: 14px; padding: 9px 0; border-bottom: 1px dashed var(--line-soft); font-size: 13px; }
.st-drawer .dw-row span { color: var(--mut); flex: 0 0 84px; }
.st-drawer .dw-row b.neg { color: #e11d48; }
.st-drawer .dw-actions { display: flex; gap: 10px; margin-top: 18px; flex-wrap: wrap; }
.st-drawer .dw-actions button { border: 1px solid var(--accent); background: color-mix(in srgb, var(--accent) 10%, transparent); color: var(--accent-t, var(--accent)); padding: 8px 14px; border-radius: 9px; font-size: 12.5px; cursor: pointer; }
</style>
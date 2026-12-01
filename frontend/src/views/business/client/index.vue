<template>
  <div class="cl-page" v-loading="loading">
    <div class="cl-head">
      <div class="cl-stats">
        <div class="cl-stat"><b>{{ clients.length }}</b><span>客户/品牌方</span></div>
        <div class="cl-stat"><b class="warn">{{ riskCount }}</b><span>信用风险</span></div>
        <div class="cl-stat"><b class="ok">{{ orderCount }}</b><span>关联商单</span></div>
      </div>
    </div>

    <div class="cl-grid">
      <div v-for="c in clients" :key="c.clientId" class="cl-card" @click="openDetail(c)">
        <div class="cl-top">
          <span class="cl-name">{{ c.clientName }}</span>
          <span class="tg" :class="lvlCls(c.level)">{{ c.level || '普通' }}</span>
        </div>
        <div class="cl-meta">{{ c.contact || '—' }} · {{ c.phone || '—' }}</div>
        <div class="cl-foot">
          <span class="tg" :class="creditCls(c.creditStatus)">{{ c.creditStatus || '待核实' }}</span>
          <span class="cl-orders">{{ ordersByClient[c.clientId]?.length || 0 }} 单</span>
        </div>
      </div>
      <div v-if="!clients.length" class="cl-empty">暂无客户</div>
    </div>

    <el-drawer v-model="detail.visible" :title="detail.row?.clientName || '客户详情'" size="440px" append-to-body>
      <template v-if="detail.row">
        <div class="d-sec"><div class="d-label">客户等级</div><div class="d-val">{{ detail.row.level || '普通' }}</div></div>
        <div class="d-sec"><div class="d-label">信用状态</div><div class="d-val" :class="{ rose: detail.row.creditStatus === '风险' }">{{ detail.row.creditStatus || '待核实' }}</div></div>
        <div class="d-sec"><div class="d-label">联系人</div><div class="d-val">{{ detail.row.contact || '—' }}</div></div>
        <div class="d-sec"><div class="d-label">联系电话</div><div class="d-val">{{ detail.row.phone || '—' }}</div></div>
        <div class="d-sec"><div class="d-label">关联商单</div>
          <div v-if="(ordersByClient[detail.row.clientId] || []).length" class="d-orders">
            <div v-for="o in ordersByClient[detail.row.clientId]" :key="o.orderId" class="d-order">{{ o.orderNo }} · {{ o.status }}</div>
          </div>
          <div v-else class="d-mut">暂无商单</div>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import request from '@/utils/request';

const loading = ref(false);
const clients = ref<any[]>([]);
const orders = ref<any[]>([]);
const detail = reactive({ visible: false, row: null as any });
useOverlayDismiss(detail);


const ordersByClient = computed(() => {
  const m: Record<string, any[]> = {};
  orders.value.forEach((o) => (m[o.clientId] = m[o.clientId] || []).push(o));
  return m;
});
const riskCount = computed(() => clients.value.filter((c) => c.creditStatus === '风险').length);
const orderCount = computed(() => orders.value.length);

const lvlCls = (l: string) => (l === '战略' ? 'rose' : l === '重点' ? 'gold' : 'acc');
const creditCls = (s: string) => (s === '风险' ? 'rose' : s === '良好' ? 'green' : 'orange');

async function load() {
  loading.value = true;
  try {
    const [c, o] = await Promise.all([
      request({ url: '/business/client/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }),
      request({ url: '/business/order/list', method: 'get', params: { pageNum: 1, pageSize: 999 } })
    ]);
    clients.value = c.rows || [];
    orders.value = o.rows || [];
  } finally {
    loading.value = false;
  }
}
onMounted(load);

function openDetail(c: any) {
  detail.row = c;
  detail.visible = true;
}
</script>

<style lang="scss" scoped>
.cl-page { display: flex; flex-direction: column; gap: 14px; }
.cl-stats { display: flex; flex-wrap: wrap; gap: 10px; }
.cl-stat { display: flex; align-items: baseline; gap: 6px; border: 1px solid var(--line-soft); background: var(--panel); border-radius: 10px; padding: 8px 14px; white-space: nowrap; }
.cl-stat b { font-size: 18px; color: var(--text); font-variant-numeric: tabular-nums; }
.cl-stat b.warn { color: var(--rose); }
.cl-stat b.ok { color: var(--accent-t); }
.cl-stat span { font-size: 11.5px; color: var(--mut); }

.cl-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(230px, 1fr)); gap: 14px; }
.cl-card { border-radius: 12px; border: 1px solid var(--line-soft); background: linear-gradient(170deg, var(--panel2), var(--panel)); padding: 14px 16px; cursor: pointer; transition: border-color .15s, transform .15s; }
.cl-card:hover { border-color: var(--a40); transform: translateY(-2px); }
.cl-top { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
.cl-name { font-size: 15px; font-weight: 700; color: var(--text); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.tg { font-size: 10.5px; border-radius: 5px; padding: 1px 8px; white-space: nowrap; }
.tg.rose { background: var(--rose-bg); color: var(--rose); }
.tg.gold { background: var(--gold-bg); color: var(--gold); }
.tg.acc { background: var(--a10); color: var(--accent-t); }
.tg.green { background: var(--emerald-bg); color: var(--emerald-t); }
.tg.orange { background: var(--orange-bg); color: var(--orange); }
.cl-meta { margin-top: 8px; font-size: 12px; color: var(--mut); }
.cl-foot { margin-top: 12px; display: flex; align-items: center; justify-content: space-between; }
.cl-orders { font-size: 12px; color: var(--accent-t); font-weight: 600; }
.cl-empty { grid-column: 1 / -1; text-align: center; color: var(--faint); padding: 40px 0; }

.d-sec { margin-bottom: 16px; }
.d-label { font-size: 12px; color: var(--mut); margin-bottom: 6px; }
.d-val { font-size: 14px; color: var(--text); }
.d-val.rose { color: var(--rose); font-weight: 700; }
.d-mut { font-size: 13px; color: var(--faint); }
.d-orders { display: flex; flex-direction: column; gap: 6px; }
.d-order { font-size: 13px; color: var(--sub); border: 1px solid var(--line-soft); border-radius: 8px; padding: 7px 10px; }
</style>

<template>
  <div class="ok-page" v-loading="loading">
    <!-- 顶栏：统计 + 操作 -->
    <div class="ok-head">
      <div class="ok-stats">
        <div v-for="s in statList" :key="s.label" class="ok-stat" :style="{ '--c': s.color }">
          <b>{{ s.value }}</b><span>{{ s.label }}</span>
        </div>
      </div>
      <div class="ok-actions">
        <el-button type="primary" plain icon="Plus" @click="openAdd">新建商单</el-button>
      </div>
    </div>

    <!-- 看板 -->
    <div class="ok-board">
      <div v-for="col in columns" :key="col.key" class="ok-col" :style="{ '--c': col.color }">
        <div class="ok-col-head">
          <span class="dot"></span>
          <span class="name">{{ col.key }}</span>
          <span class="cnt">{{ col.items.length }}</span>
        </div>
        <div class="ok-col-body">
          <div v-for="it in col.items" :key="it.orderId" class="ok-card" @click="openDetail(it)">
            <div class="c-top">
              <span class="c-no">{{ it.orderNo }}</span>
              <span class="c-status" :style="{ color: col.color }">{{ it.status }}</span>
            </div>
            <div class="c-client">{{ clientName(it.clientId) }}</div>
            <div class="c-goods">{{ goodsText(it.orderId) }}</div>
            <div class="c-foot">
              <span class="c-amount">¥{{ it.amount ?? '—' }}</span>
              <span class="c-margin" :class="{ neg: margin(it) < 0 }">毛利 ¥{{ margin(it) }}</span>
              <span class="c-date">{{ shortDate(it.expectStart) }}</span>
            </div>
          </div>
          <div v-if="!col.items.length" class="ok-empty">暂无商单</div>
        </div>
      </div>
    </div>

    <!-- 详情抽屉 -->
    <el-drawer v-model="detail.visible" :title="'商单详情 · ' + detail.row?.orderNo" size="440px" append-to-body>
      <template v-if="detail.row">
        <div class="d-sec">
          <div class="d-label">流程进度</div>
          <div class="flow">
            <div v-for="(s, i) in flowSteps" :key="s" class="flow-node" :class="{ done: i < flowIndex, cur: i === flowIndex }">
              <span class="flow-dot">{{ i < flowIndex ? '✓' : i + 1 }}</span>
              <span class="flow-name">{{ s }}</span>
            </div>
          </div>
          <div v-if="detail.row.status === '已驳回'" class="flow-reject">该商单已在合规预检环节被驳回</div>
        </div>
        <div class="d-sec">
          <div class="d-label">客户 / 品牌方</div>
          <div class="d-val">{{ clientName(detail.row.clientId) }}</div>
        </div>
        <div class="d-sec">
          <div class="d-label">商单品类</div>
          <div class="d-val">{{ detail.row.category || '—' }}</div>
        </div>
        <div class="d-sec">
          <div class="d-label">商品</div>
          <div class="d-val">
            <template v-if="goodsList(detail.row.orderId).length">
              <el-tag v-for="g in goodsList(detail.row.orderId)" :key="g" size="small" class="mr1">{{ g }}</el-tag>
            </template>
            <span v-else class="d-mut">未登记商品</span>
          </div>
        </div>
        <div class="d-sec">
          <div class="d-label">商单金额</div>
          <div class="d-val big">¥{{ detail.row.amount ?? '—' }}</div>
        </div>
        <div class="d-sec">
          <div class="d-label">成本 / 毛利</div>
          <div class="d-val">成本 ¥{{ detail.row.cost ?? '—' }} · 毛利 <b :style="{ color: margin(detail.row) < 0 ? 'var(--rose)' : 'var(--emerald, #34d399)' }">¥{{ margin(detail.row) }}</b>（毛利率 {{ marginRate(detail.row) }}%）</div>
        </div>
        <div class="d-sec">
          <div class="d-label">期望档期起</div>
          <div class="d-val">{{ detail.row.expectStart || '未指定' }}</div>
        </div>
        <div class="d-sec">
          <div class="d-label">评审状态</div>
          <div class="d-val">
            <el-select v-model="detail.status" style="width: 100%" @change="saveStatus">
              <el-option v-for="o in statusOptions" :key="o" :label="o" :value="o" />
            </el-select>
          </div>
        </div>
        <div class="d-actions">
          <el-button type="danger" plain icon="Delete" @click="removeOrder(detail.row)">删除商单</el-button>
        </div>
      </template>
    </el-drawer>

    <!-- 新建抽屉 -->
    <el-drawer v-model="add.visible" title="新建商单" size="440px" append-to-body>
      <el-form :model="add.form" label-position="top">
        <el-form-item label="商单编号">
          <el-input v-model="add.form.orderNo" placeholder="如 SO-2026-009" />
        </el-form-item>
        <el-form-item label="客户 / 品牌方">
          <el-select v-model="add.form.clientId" filterable placeholder="选择客户" style="width: 100%">
            <el-option v-for="c in clients" :key="c.clientId" :label="c.clientName" :value="c.clientId" />
          </el-select>
        </el-form-item>
        <el-form-item label="商单品类">
          <el-input v-model="add.form.category" placeholder="如 美妆 / 食品" />
        </el-form-item>
        <el-form-item label="商单金额">
          <el-input-number v-model="add.form.amount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="成本（毛利=金额-成本）">
          <el-input-number v-model="add.form.cost" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="期望档期起">
          <el-date-picker v-model="add.form.expectStart" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" placeholder="选择档期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="评审状态">
          <el-select v-model="add.form.status" placeholder="选择状态" style="width: 100%">
            <el-option v-for="o in statusOptions" :key="o" :label="o" :value="o" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="add.visible = false">取 消</el-button>
        <el-button type="primary" :loading="add.loading" @click="submitAdd">确 定</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import request from '@/utils/request';

const loading = ref(false);
const orders = ref<any[]>([]);
const clients = ref<any[]>([]);
const clientsMap = ref<Record<string, string>>({});
const goodsByOrder = ref<Record<string, string[]>>({});

// 按业务流转顺序排列：评审 → 合规预检（通过/不通过/驳回）→ 排期 → 直播 → 完播
const statusOptions = ['待评审', '预检通过', '预检不通过', '已驳回', '已排期', '进行中', '已完播'];
const COLUMN_COLOR: Record<string, string> = {
  待评审: 'var(--mut)',
  预检通过: 'var(--emerald, #34d399)',
  预检不通过: 'var(--rose)',
  已排期: 'var(--accent)',
  进行中: 'var(--blue)',
  已完播: 'var(--gold)',
  已驳回: 'var(--orange)'
};

const columns = computed(() => {
  const groups: Record<string, any[]> = {};
  statusOptions.forEach((s) => (groups[s] = []));
  orders.value.forEach((o) => {
    const s = o.status || '待评审';
    (groups[s] = groups[s] || []).push(o);
  });
  return statusOptions.map((s) => ({ key: s, color: COLUMN_COLOR[s] || 'var(--accent)', items: groups[s] || [] }));
});

const statList = computed(() =>
  statusOptions.map((s) => {
    const c = columns.value.find((x) => x.key === s);
    return { label: s, value: c ? c.items.length : 0, color: COLUMN_COLOR[s] || 'var(--accent)' };
  })
);

const detail = reactive({ visible: false, row: null as any, status: '' });
const add = reactive({ visible: false, loading: false, form: {} as any });
useOverlayDismiss(detail);
useOverlayDismiss(add);


const flowSteps = ['评审', '合规预检', '排期', '直播', '完播'];
const flowIndex = computed(() => {
  const map: Record<string, number> = { 待评审: 0, 预检通过: 1, 预检不通过: 1, 已驳回: 1, 已排期: 2, 进行中: 3, 已完播: 4 };
  return map[detail.status] ?? 0;
});

const clientName = (id: any) => clientsMap.value[id] || `客户 #${id}`;
const goodsList = (orderId: any) => goodsByOrder.value[orderId] || [];
const goodsText = (orderId: any) => {
  const g = goodsList(orderId);
  return g.length ? g.join(' · ') : '未登记商品';
};
const shortDate = (s: any) => (s ? String(s).slice(0, 10) : '');
const margin = (o: any) => Number(o?.amount ?? 0) - Number(o?.cost ?? 0);
const marginRate = (o: any) => {
  const a = Number(o?.amount ?? 0);
  return a ? Math.round((margin(o) / a) * 100) : 0;
};

async function load() {
  loading.value = true;
  try {
    const [o, c, g] = await Promise.all([
      request({ url: '/business/order/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }),
      request({ url: '/business/client/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }),
      request({ url: '/business/orderGoods/list', method: 'get', params: { pageNum: 1, pageSize: 999 } })
    ]);
    orders.value = o.rows || [];
    clients.value = c.rows || [];
    const cm: Record<string, string> = {};
    clients.value.forEach((x) => (cm[x.clientId] = x.clientName));
    clientsMap.value = cm;
    const gm: Record<string, string[]> = {};
    (g.rows || []).forEach((x: any) => {
      (gm[x.orderId] = gm[x.orderId] || []).push(x.goodsName);
    });
    goodsByOrder.value = gm;
  } finally {
    loading.value = false;
  }
}
onMounted(load);

function openAdd() {
  add.form = { orderNo: '', clientId: undefined, category: '', amount: 0, cost: 0, expectStart: undefined, status: '待评审' };
  add.visible = true;
}
async function submitAdd() {
  if (!add.form.orderNo) return ElMessage.warning('请填写商单编号');
  add.loading = true;
  try {
    await request({ url: '/business/order', method: 'post', data: add.form });
    ElMessage.success('已创建商单');
    add.visible = false;
    load();
  } finally {
    add.loading = false;
  }
}

function openDetail(row: any) {
  detail.row = row;
  detail.status = row.status;
  detail.visible = true;
}
async function saveStatus(newStatus: string) {
  if (!detail.row) return;
  const r = detail.row;
  await request({ url: '/business/order', method: 'put', data: { orderId: r.orderId, orderNo: r.orderNo, clientId: r.clientId, category: r.category, amount: r.amount, expectStart: r.expectStart, status: newStatus } });
  ElMessage.success('状态已更新');
  detail.row.status = newStatus;
  load();
}
async function removeOrder(row: any) {
  await ElMessageBox.confirm(`确认删除商单「${row.orderNo}」？`, '提示', { type: 'warning' });
  await request({ url: '/business/order/' + row.orderId, method: 'delete' });
  ElMessage.success('已删除');
  detail.visible = false;
  load();
}
</script>

<style lang="scss" scoped>
.ok-page { display: flex; flex-direction: column; gap: 14px; }
.ok-head { display: flex; align-items: center; justify-content: space-between; gap: 16px; }
.ok-stats { display: flex; flex-wrap: wrap; gap: 10px; }
.ok-stat {
  display: flex; align-items: baseline; gap: 6px;
  border: 1px solid var(--line-soft); background: var(--panel);
  border-radius: 10px; padding: 8px 14px; white-space: nowrap;
}
.ok-stat b { font-size: 18px; color: var(--c); font-variant-numeric: tabular-nums; }
.ok-stat span { font-size: 11.5px; color: var(--mut); }

.ok-board { display: flex; gap: 12px; overflow-x: auto; padding-bottom: 6px; align-items: flex-start; }
.ok-col { flex: 1 0 200px; min-width: 200px; max-width: 240px; border-radius: 12px; background: var(--panel2, var(--panel)); border: 1px solid var(--line-soft); }
.ok-col-head {
  display: flex; align-items: center; gap: 8px; padding: 12px 14px;
  border-bottom: 1px solid var(--line-soft);
}
.ok-col-head .dot { width: 8px; height: 8px; border-radius: 50%; background: var(--c); box-shadow: 0 0 8px var(--c); }
.ok-col-head .name { font-size: 13px; font-weight: 600; color: var(--text); white-space: nowrap; }
.ok-col-head .cnt { margin-left: auto; font-size: 11px; color: var(--faint); background: var(--chip-bg); border-radius: 999px; padding: 1px 8px; }
.ok-col-body { display: flex; flex-direction: column; gap: 10px; padding: 12px; min-height: 60px; }

.ok-card {
  border-radius: 10px; border: 1px solid var(--line-soft); background: var(--panel);
  padding: 12px 13px; cursor: pointer; transition: border-color .15s, transform .15s;
}
.ok-card:hover { border-color: var(--c); transform: translateY(-1px); }
.c-top { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
.c-no { font-size: 11px; color: var(--faint); font-variant-numeric: tabular-nums; }
.c-status { font-size: 11px; font-weight: 600; }
.c-client { margin-top: 8px; font-size: 14px; font-weight: 700; color: var(--text); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.c-goods { margin-top: 4px; font-size: 12px; color: var(--mut); line-height: 1.5; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.c-foot { margin-top: 10px; display: flex; align-items: center; justify-content: space-between; gap: 8px; }
.c-amount { font-size: 15px; font-weight: 700; color: var(--accent-t); font-variant-numeric: tabular-nums; }
.c-date { font-size: 11px; color: var(--faint); }
.c-margin { font-size: 11px; font-weight: 600; color: var(--emerald, #34d399); font-variant-numeric: tabular-nums; }
.c-margin.neg { color: var(--rose); }
.ok-empty { text-align: center; font-size: 12px; color: var(--faint); padding: 18px 0; }

.flow { display: flex; align-items: flex-start; }
.flow-node { flex: 1; display: flex; flex-direction: column; align-items: center; gap: 6px; position: relative; }
.flow-node::before { content: ''; position: absolute; top: 12px; left: 50%; width: 100%; height: 2px; background: var(--line-soft); z-index: 0; }
.flow-node:last-child::before { display: none; }
.flow-node.done::before { background: var(--a40, rgba(34,211,238,.4)); }
.flow-dot { width: 24px; height: 24px; border-radius: 50%; display: grid; place-items: center; font-size: 11px; font-weight: 700; background: var(--input-bg, rgba(2,6,23,.4)); border: 1px solid var(--line-soft); color: var(--mut); position: relative; z-index: 1; }
.flow-node.done .flow-dot { background: var(--a10); border-color: var(--a25); color: var(--accent-t); }
.flow-node.cur .flow-dot { background: var(--acc-grad); border-color: transparent; color: var(--on); box-shadow: 0 0 10px var(--glow); }
.flow-name { font-size: 11px; color: var(--mut); white-space: nowrap; }
.flow-node.cur .flow-name { color: var(--accent-t); font-weight: 700; }
.flow-reject { margin-top: 10px; font-size: 12px; color: var(--rose); }

.d-sec { margin-bottom: 16px; }
.d-label { font-size: 12px; color: var(--mut); margin-bottom: 6px; }
.d-val { font-size: 14px; color: var(--text); line-height: 1.6; }
.d-val.big { font-size: 22px; font-weight: 800; color: var(--accent-t); font-variant-numeric: tabular-nums; }
.d-mut { color: var(--faint); font-size: 13px; }
.mr1 { margin-right: 6px; }
.d-actions { margin-top: 22px; }
</style>

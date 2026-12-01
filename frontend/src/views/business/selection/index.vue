<template>
  <div class="sel">
    <div class="sel-head">
      <div>
        <h1>选品中心</h1>
        <p>商品库合规预检 + 场次排品会 · 预估 GMV 口径：单价 × 坑位分钟 × 6 件/分钟</p>
      </div>
      <div class="head-tip">预检复用审查引擎 AC 自动机，命中违禁词自动标高风险</div>
    </div>

    <div class="sel-grid">
      <div class="panel lib">
        <div class="ph">
          <span class="t">商品库 <i class="cnt">{{ filtered.length }}</i></span>
          <el-radio-group v-model="view" size="small">
            <el-radio-button value="card">卡片</el-radio-button>
            <el-radio-button value="table">表格</el-radio-button>
          </el-radio-group>
        </div>
        <div class="lib-bar">
          <el-input v-model="kw" placeholder="搜商品 / 供应商" size="small" clearable style="width: 170px" />
          <el-select v-model="cat" size="small" placeholder="品类" clearable style="width: 130px">
            <el-option v-for="c in cats" :key="c" :label="c" :value="c" />
          </el-select>
          <el-select v-model="risk" size="small" placeholder="风险" clearable style="width: 90px">
            <el-option v-for="r in ['低', '中', '高']" :key="r" :label="r" :value="r" />
          </el-select>
        </div>

        <div v-if="view === 'card'" class="goods">
          <div v-for="p in filtered" :key="p.id" class="good" @click="openProduct(p)">
            <div class="g-top">
              <span class="g-name">{{ p.productName }}</span>
              <i class="g-risk" :data-r="p.riskLevel">{{ p.riskLevel }}</i>
            </div>
            <div class="g-tags"><span>{{ p.category }}</span><span>{{ p.status }}</span><span>排品 {{ p.planCount }} 次</span></div>
            <div class="g-num">
              <b>¥{{ p.price }}</b>
              <span>佣金 {{ p.commissionRate }}%</span>
              <span>库存 {{ p.stock }}</span>
            </div>
            <div class="g-sup">{{ p.supplier }}</div>
            <div class="g-act">
              <button v-if="canEdit" class="mini" @click.stop="precheck(p)">合规预检</button>
              <button v-if="canEdit" class="mini pri" @click.stop="addProduct(p)">加入排品 +</button>
            </div>
          </div>
          <div v-if="!filtered.length" class="empty">没有匹配的商品</div>
        </div>

        <el-table v-else :data="filtered" size="small" height="430" class="lib-table">
          <el-table-column prop="productName" label="商品" min-width="150" show-overflow-tooltip />
          <el-table-column prop="category" label="品类" width="90" />
          <el-table-column prop="price" label="单价" width="70" />
          <el-table-column prop="commissionRate" label="佣金%" width="70" />
          <el-table-column prop="stock" label="库存" width="70" />
          <el-table-column label="风险" width="60">
            <template #default="{ row }"><i class="g-risk" :data-r="row.riskLevel">{{ row.riskLevel }}</i></template>
          </el-table-column>
          <el-table-column label="操作" width="130">
            <template #default="{ row }">
              <el-button v-if="canEdit" link size="small" @click="precheck(row)">预检</el-button>
              <el-button v-if="canEdit" link size="small" type="primary" @click="addProduct(row)">加入</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="panel meet">
        <div class="ph">
          <span class="t">选品会 · 排品表</span>
          <span class="s" v-if="dirty">● 有未保存修改</span>
        </div>
        <el-select v-model="sessionId" size="small" style="width: 100%" @change="loadPlan">
          <el-option v-for="s in sessions" :key="s.sessionId" :value="s.sessionId"
            :label="`${s.anchorName} · ${fmtDate(s.startTime)} · ${s.orderNo || '无商单'}`" />
        </el-select>

        <div class="plan">
          <div v-for="(it, i) in items" :key="it.productId + '-' + i" class="p-row">
            <span class="p-seq">{{ i + 1 }}</span>
            <div class="p-main">
              <span class="p-name">{{ it.productName }}<i class="g-risk" :data-r="it.riskLevel">{{ it.riskLevel }}</i></span>
              <span class="p-est">预估 ¥{{ est(it).toLocaleString() }}</span>
            </div>
            <el-input-number v-model="it.slotMinutes" :min="1" :max="60" size="small" controls-position="right" style="width: 86px" @change="dirty = true" />
            <span class="p-min">分钟</span>
            <el-select v-model="it.status" size="small" style="width: 78px" @change="dirty = true">
              <el-option v-for="s in ['待讲', '已讲', '跳过']" :key="s" :label="s" :value="s" />
            </el-select>
            <span class="p-ops">
              <button class="ico" :disabled="i === 0" @click="move(i, -1)">↑</button>
              <button class="ico" :disabled="i === items.length - 1" @click="move(i, 1)">↓</button>
              <button class="ico" @click="openScript(it)">✎</button>
              <button class="ico bad" @click="remove(i)">✕</button>
            </span>
          </div>
          <div v-if="!items.length" class="empty">本场暂无排品，从左侧商品库「加入排品」</div>
        </div>

        <div class="meet-foot">
          <div class="est-total">预估总 GMV <b>¥{{ estTotal.toLocaleString() }}</b><span>{{ items.length }} 个坑位 · {{ totalMin }} 分钟</span></div>
          <div class="foot-act">
            <el-button v-if="canEdit" size="small" @click="copyDlg = true">复制到下一场</el-button>
            <el-button v-if="canEdit" size="small" type="primary" :loading="saving" @click="save">保存排品</el-button>
          </div>
        </div>
      </div>
    </div>

    <el-drawer v-model="detail.visible" :with-header="false" size="390px" class="sel-drawer" append-to-body>
      <div class="dw">
        <div class="dw-kind">{{ detail.kind }}</div>
        <h3>{{ detail.title }}</h3>
        <p class="dw-sub">{{ detail.sub }}</p>
        <template v-if="detail.kind === '讲解脚本'">
          <el-input v-model="detail.script" type="textarea" :rows="7" placeholder="写讲解脚本：开场钩子 / 卖点 / 价格机制 / 上链接节奏" />
          <div class="dw-actions"><button v-if="canEdit" @click="saveScript">保存脚本</button></div>
        </template>
        <template v-else>
          <div class="dw-rows">
            <div v-for="row in detail.rows" :key="row.k" class="dw-row"><span>{{ row.k }}</span><b>{{ row.v }}</b></div>
          </div>
          <div class="dw-actions">
            <button v-if="canEdit" @click="precheck(detail.product)">合规预检</button>
            <button v-if="canEdit" @click="addProduct(detail.product)">加入排品 +</button>
          </div>
        </template>
      </div>
    </el-drawer>

    <el-dialog v-model="copyDlg" title="复制排品到目标场次" width="380px" append-to-body>
      <p class="copy-tip">目标场次的现有排品将被覆盖，复制后状态重置为「待讲」。</p>
      <el-select v-model="copyTo" style="width: 100%" placeholder="选择目标场次">
        <el-option v-for="s in sessions.filter((x) => x.sessionId !== sessionId)" :key="s.sessionId" :value="s.sessionId"
          :label="`${s.anchorName} · ${fmtDate(s.startTime)}`" />
      </el-select>
      <template #footer>
        <el-button @click="copyDlg = false">取消</el-button>
        <el-button type="primary" @click="doCopy">复制</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue';
import request from '@/utils/request';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import { ElMessage } from 'element-plus';
import { checkPermi } from '@/utils/permission';

const canEdit = checkPermi(['business:selection:edit']);

const view = ref('card');
const kw = ref('');
const cat = ref('');
const risk = ref('');
const products = ref<any[]>([]);
const sessions = ref<any[]>([]);
const sessionId = ref<number>(0);
const items = ref<any[]>([]);
const dirty = ref(false);
const saving = ref(false);
const copyDlg = ref(false);
const copyTo = ref<number>();
const detail = reactive({ visible: false, kind: '', title: '', sub: '', rows: [] as any[], script: '', product: null as any, target: null as any });
useOverlayDismiss(detail);

const cats = computed(() => [...new Set(products.value.map((p) => p.category))]);
const filtered = computed(() => products.value.filter((p) =>
  (!kw.value || (p.productName + p.supplier).includes(kw.value)) &&
  (!cat.value || p.category === cat.value) &&
  (!risk.value || p.riskLevel === risk.value)));
const est = (it: any) => Math.round(Number(it.price) * (it.slotMinutes || 0) * 6);
const estTotal = computed(() => items.value.reduce((s, it) => s + est(it), 0));
const totalMin = computed(() => items.value.reduce((s, it) => s + (it.slotMinutes || 0), 0));
const fmtDate = (s: string) => String(s || '').slice(5, 16).replace('T', ' ');

async function loadProducts() {
  const res: any = await request({ url: '/business/selection/products', method: 'get' });
  products.value = res.data || [];
}
async function loadSessions() {
  const res: any = await request({ url: '/business/selection/sessions', method: 'get' });
  sessions.value = res.data || [];
  if (!sessionId.value && sessions.value.length) {
    sessionId.value = sessions.value.find((s) => s.sessionId === 4)?.sessionId || sessions.value[0].sessionId;
  }
  await loadPlan();
}
async function loadPlan() {
  dirty.value = false;
  const res: any = await request({ url: `/business/selection/plan/${sessionId.value}`, method: 'get' });
  items.value = res.data?.items || [];
}

function addProduct(p: any) {
  if (!p) return;
  if (items.value.some((it) => it.productId === p.id)) {
    ElMessage.warning('该商品已在本场排品中');
    return;
  }
  items.value.push({ productId: p.id, productName: p.productName, price: p.price, riskLevel: p.riskLevel, slotMinutes: 5, scriptText: '', status: '待讲' });
  dirty.value = true;
  ElMessage.success(`已加入「${p.productName}」，记得保存排品`);
}
function move(i: number, dir: number) {
  const j = i + dir;
  [items.value[i], items.value[j]] = [items.value[j], items.value[i]];
  dirty.value = true;
}
function remove(i: number) {
  items.value.splice(i, 1);
  dirty.value = true;
}
async function save() {
  saving.value = true;
  try {
    const res: any = await request({
      url: `/business/selection/plan/${sessionId.value}`, method: 'post',
      data: { items: items.value.map((it) => ({ productId: it.productId, slotMinutes: it.slotMinutes, scriptText: it.scriptText, status: it.status })) }
    });
    if (res.code === 200) {
      ElMessage.success('排品已保存');
      await loadPlan();
      await loadProducts();
    } else ElMessage.error(res.msg || '保存失败');
  } finally {
    saving.value = false;
  }
}
async function doCopy() {
  if (!copyTo.value) return ElMessage.warning('先选目标场次');
  const res: any = await request({ url: '/business/selection/copy', method: 'post', data: { from: sessionId.value, to: copyTo.value } });
  if (res.code === 200) {
    ElMessage.success('排品已复制');
    copyDlg.value = false;
    if (copyTo.value === sessionId.value) await loadPlan();
  } else ElMessage.error(res.msg || '复制失败');
}
async function precheck(p: any) {
  if (!p) return;
  const res: any = await request({ url: `/business/selection/precheck/${p.id}`, method: 'post' });
  if (res.code === 200) {
    const d = res.data;
    if (d.passed) ElMessage.success(`「${p.productName}」预检通过，未命中违禁词`);
    else ElMessage.warning(`预检命中：${d.hits.join('、')}，已标高风险待预检`);
    await loadProducts();
    detail.visible = false;
  } else ElMessage.error(res.msg || '预检失败');
}

function openProduct(p: any) {
  Object.assign(detail, {
    visible: true, kind: '商品明细', title: p.productName, sub: `${p.category} · ${p.supplier} · ${p.status}`,
    product: p, target: null,
    rows: [
      { k: '单价', v: '¥' + p.price }, { k: '成本', v: '¥' + p.cost },
      { k: '佣金率', v: p.commissionRate + '%' }, { k: '库存', v: String(p.stock) },
      { k: '风险级', v: p.riskLevel }, { k: '排品次数', v: String(p.planCount) }
    ]
  });
}
function openScript(it: any) {
  Object.assign(detail, { visible: true, kind: '讲解脚本', title: it.productName, sub: '脚本会随排品一起保存，供主播开播前备课。', script: it.scriptText || '', target: it, product: null, rows: [] });
}
function saveScript() {
  if (detail.target) {
    detail.target.scriptText = detail.script;
    dirty.value = true;
  }
  detail.visible = false;
  ElMessage.success('脚本已更新，保存排品后落库');
}

onMounted(async () => {
  await loadProducts();
  await loadSessions();
});
</script>

<style scoped>
.sel { padding: 16px 18px 24px; color: var(--text); }
.sel-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 14px; margin-bottom: 12px; }
.sel-head h1 { margin: 0 0 4px; font-size: 21px; }
.sel-head p { margin: 0; font-size: 12px; color: var(--mut); }
.head-tip { font-size: 11px; color: var(--faint); max-width: 280px; text-align: right; }

.sel-grid { display: grid; grid-template-columns: minmax(0, 5fr) minmax(0, 6fr); gap: 14px; }
@media (max-width: 1100px) { .sel-grid { grid-template-columns: 1fr; } }
.panel { min-width: 0; border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel); padding: 14px 16px; }
.ph { display: flex; justify-content: space-between; align-items: center; gap: 10px; margin-bottom: 10px; }
.ph .t { font-size: 14.5px; font-weight: 700; }
.ph .s { font-size: 11px; color: var(--gold, #e7b93c); }
.cnt { font-style: normal; font-size: 11px; color: var(--faint); margin-left: 4px; }
.lib-bar { display: flex; gap: 8px; margin-bottom: 10px; flex-wrap: wrap; }

.goods { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 9px; max-height: 470px; overflow-y: auto; }
.good { min-width: 0; border-radius: 11px; border: 1px solid var(--line-soft); background: var(--panel2, var(--panel)); padding: 10px 12px; cursor: pointer; transition: transform .16s, box-shadow .16s; }
.good:hover { transform: translateY(2px); box-shadow: inset 0 2px 10px rgba(0,0,0,.12); }
.g-top { display: flex; justify-content: space-between; gap: 8px; align-items: center; }
.g-name { font-size: 12.5px; font-weight: 600; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.g-risk { font-style: normal; font-size: 10px; padding: 1px 7px; border-radius: 999px; background: rgba(52,211,153,.15); color: #059669; flex: 0 0 auto; }
.g-risk[data-r='中'] { background: rgba(231,185,60,.18); color: #b45309; }
.g-risk[data-r='高'] { background: rgba(251,113,133,.18); color: #e11d48; }
.g-tags { display: flex; gap: 6px; margin: 5px 0; font-size: 10.5px; color: var(--faint); }
.g-num { display: flex; gap: 10px; align-items: baseline; font-size: 11px; color: var(--mut); }
.g-num b { font-size: 15px; color: var(--accent-t, var(--accent)); }
.g-sup { font-size: 10.5px; color: var(--faint); margin: 3px 0 7px; }
.g-act { display: flex; gap: 6px; }
.mini { border: 1px solid var(--line); background: var(--input-bg); color: var(--sub); font-size: 11px; padding: 4px 9px; border-radius: 7px; cursor: pointer; }
.mini.pri { border-color: var(--accent); color: var(--accent-t, var(--accent)); background: color-mix(in srgb, var(--accent) 10%, transparent); }
.lib-table { width: 100%; }

.plan { display: flex; flex-direction: column; gap: 7px; margin: 10px 0; max-height: 430px; overflow-y: auto; }
.p-row { display: flex; align-items: center; gap: 8px; padding: 8px 10px; border-radius: 10px; border: 1px solid var(--line-soft); background: var(--panel2, var(--panel)); }
.p-seq { flex: 0 0 22px; height: 22px; border-radius: 7px; background: color-mix(in srgb, var(--accent) 14%, transparent); color: var(--accent-t, var(--accent)); font-size: 12px; font-weight: 700; display: inline-flex; align-items: center; justify-content: center; }
.p-main { flex: 1; min-width: 0; }
.p-name { display: flex; gap: 6px; align-items: center; font-size: 12.5px; font-weight: 600; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.p-est { font-size: 10.5px; color: var(--faint); }
.p-min { font-size: 11px; color: var(--faint); }
.p-ops { display: flex; gap: 4px; }
.ico { width: 24px; height: 24px; border-radius: 7px; border: 1px solid var(--line); background: var(--input-bg); color: var(--sub); cursor: pointer; font-size: 12px; }
.ico:disabled { opacity: .35; cursor: default; }
.ico.bad { color: #e11d48; }
.meet-foot { border-top: 1px dashed var(--line-soft); padding-top: 10px; display: flex; justify-content: space-between; align-items: center; gap: 10px; flex-wrap: wrap; }
.est-total { font-size: 12px; color: var(--mut); }
.est-total b { font-size: 19px; color: var(--accent-t, var(--accent)); margin: 0 6px; }
.est-total span { font-size: 11px; color: var(--faint); }
.empty { text-align: center; padding: 34px 0; color: var(--faint); font-size: 12.5px; grid-column: 1 / -1; }
.copy-tip { font-size: 12px; color: var(--mut); margin: 0 0 10px; }
</style>

<style>
.sel-drawer .dw { padding: 24px 22px; }
.sel-drawer .dw-kind { font-size: 10px; letter-spacing: .18em; color: var(--accent-t, var(--accent)); }
.sel-drawer .dw h3 { margin: 8px 0 6px; font-size: 19px; }
.sel-drawer .dw-sub { margin: 0 0 16px; font-size: 12.5px; line-height: 1.7; color: var(--mut); }
.sel-drawer .dw-rows { border-top: 1px solid var(--line-soft); }
.sel-drawer .dw-row { display: flex; justify-content: space-between; gap: 14px; padding: 9px 0; border-bottom: 1px dashed var(--line-soft); font-size: 13px; }
.sel-drawer .dw-row span { color: var(--mut); flex: 0 0 74px; }
.sel-drawer .dw-actions { display: flex; gap: 10px; margin-top: 18px; flex-wrap: wrap; }
.sel-drawer .dw-actions button { border: 1px solid var(--accent); background: color-mix(in srgb, var(--accent) 10%, transparent); color: var(--accent-t, var(--accent)); padding: 8px 14px; border-radius: 9px; font-size: 12.5px; cursor: pointer; }
</style>
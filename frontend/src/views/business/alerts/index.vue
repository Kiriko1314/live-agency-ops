<template>
  <div class="al-page">
    <div class="al-hero">
      <div>
        <div class="al-title">预警中心 <span class="al-lens">{{ lensLabel }}</span></div>
        <div class="al-sub">{{ lensSub }}</div>
      </div>
      <div class="al-seg">
        <span :class="{ on: range === 0 }" @click="range = 0">全部</span>
        <span :class="{ on: range === 7 }" @click="range = 7">7 天内</span>
        <span :class="{ on: range === 30 }" @click="range = 30">30 天内</span>
        <el-button size="small" text :loading="loading" @click="load">刷新</el-button>
      </div>
    </div>

    <div class="al-kpis">
      <div v-for="k in kpis" :key="k.label" class="al-kpi" :style="{ '--kc': k.color }" @click="pickKpi(k.label)">
        <div class="k-num">{{ k.value }}</div>
        <div class="k-label">{{ k.label }}</div>
      </div>
    </div>

    <div class="al-grid">
      <section v-for="lane in lanes" :key="lane.key" class="al-lane">
        <div class="lane-head">
          <span class="lane-title">{{ lane.title }}</span>
          <span class="lane-count">{{ lane.items.length }}</span>
        </div>
        <div v-loading="loading" class="lane-list">
          <div
            v-for="it in lane.items"
            :key="lane.key + it.id"
            class="al-card"
            :class="it.level"
            @click="openDetail(it)"
          >
            <div class="cd" :class="it.level">
              <template v-if="it.days < 0"><b>{{ -it.days }}</b><span>天前逾期</span></template>
              <template v-else-if="it.days === 0"><b>今天</b><span>到期</span></template>
              <template v-else><b>{{ it.days }}</b><span>天后到期</span></template>
            </div>
            <div class="al-main">
              <div class="al-name" :title="it.title">{{ it.title }}</div>
              <div class="al-meta">{{ it.type }}<template v-if="it.no"> · {{ it.no }}</template></div>
              <div class="al-date">截止 {{ it.date }}</div>
            </div>
            <span v-if="it.triageStatus && it.triageStatus !== 'new'" class="al-tag triage">{{ triageText(it.triageStatus) }}</span>
            <span class="al-tag" :class="it.level">{{ levelText(it.level) }}</span>
          </div>
          <div v-if="!lane.items.length && !loading" class="al-empty">暂无预警</div>
        </div>
      </section>
    </div>

    <!-- 预警详情 -->
    <el-drawer v-model="sel.visible" :title="sel.item ? sel.item.title : '预警详情'" size="380px" append-to-body>
      <template v-if="sel.item">
        <div class="al-detail-cd" :class="sel.item.level">
          <template v-if="sel.item.days < 0"><b>{{ -sel.item.days }}</b><span>天前已逾期</span></template>
          <template v-else-if="sel.item.days === 0"><b>今天</b><span>到期</span></template>
          <template v-else><b>{{ sel.item.days }}</b><span>天后到期</span></template>
        </div>
        <div class="al-detail">
          <div class="d-row"><span>预警类型</span><b>{{ kindText(sel.item.kind) }}</b></div>
          <div class="d-row"><span>{{ sel.item.kind === 'rectify' ? '违规片段' : '对象' }}</span><b>{{ sel.item.title }}</b></div>
          <div class="d-row"><span>{{ sel.item.kind === 'cert' ? '证照类型' : sel.item.kind === 'contract' ? '合同状态' : '整改状态' }}</span><b>{{ sel.item.type || '—' }}</b></div>
          <div v-if="sel.item.no" class="d-row"><span>编号</span><b>{{ sel.item.no }}</b></div>
          <div class="d-row"><span>截止日期</span><b>{{ sel.item.date }}</b></div>
          <div class="d-row"><span>紧急程度</span><b :class="sel.item.level">{{ levelText(sel.item.level) }}</b></div>
        </div>
        <div class="al-detail-tip">
          建议：{{ adviceText(sel.item) }}
        </div>
        <div v-if="canTriage" class="al-detail-actions">
          <el-button v-if="sel.item.triageStatus === 'new'" type="warning" plain @click="doTriage(sel.item)">分诊</el-button>
          <el-button v-if="sel.item.triageStatus === 'triaged'" type="primary" plain @click="openAssign(sel.item)">指派</el-button>
          <el-button v-if="sel.item.triageStatus === 'assigned'" type="success" plain @click="doClose(sel.item)">闭环</el-button>
        </div>
        <div class="al-detail-actions">
          <el-button @click="sel.visible = false">关 闭</el-button>
          <el-button v-if="canHandle" type="primary" @click="goHandle(sel.item)">去处理</el-button>
        </div>
      </template>
    </el-drawer>

    <!-- 指派抽屉（经理） -->
    <el-drawer v-model="assignDlg.visible" title="指派预警处置" size="360px" append-to-body>
      <el-form label-position="top">
        <el-form-item label="指派角色">
          <el-select v-model="assignDlg.role" style="width: 100%">
            <el-option label="内容操作员" value="operator" />
            <el-option label="合规复核员" value="rechecker" />
          </el-select>
        </el-form-item>
        <el-form-item label="处置备注">
          <el-input v-model="assignDlg.note" type="textarea" :rows="3" placeholder="说明处置要求…" />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="assignDlg.withTicket">同时发起异常处置单（跨角色走流程中心）</el-checkbox>
          <div class="tip-line">勾选后由对应角色回执、经理确认闭环；闭环时这条预警自动置为已闭环。</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignDlg.visible = false">取 消</el-button>
        <el-button type="primary" @click="doAssign">确认指派</el-button>
      </template>
    </el-drawer>

  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, nextTick } from 'vue';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import { useRouter } from 'vue-router';
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
import { hasRoute } from '@/utils/navigation';
import { useUserStore } from '@/store/modules/user';
import { checkPermi } from '@/utils/permission';


interface WarnItem {
  id: number;
  kind: 'cert' | 'contract' | 'rectify';
  title: string;
  type: string;
  no: string;
  date: string;
  days: number;
  level: 'overdue' | 'urgent' | 'soon' | 'watch';
}

const router = useRouter();
const userStore = useUserStore();
// 角色自适应 lens：经理=经营分诊视角，复核员=合规风险视角（同一页不同排序/口径）
const lens = computed<'biz' | 'compliance'>(() => (userStore.roles.includes('rechecker') ? 'compliance' : 'biz'));
const lensLabel = computed(() => (lens.value === 'compliance' ? '合规风险视角' : '经营分诊视角'));
const lensSub = computed(() =>
  lens.value === 'compliance'
    ? '合规视角：整改逾期与违规风险优先，证照/合同作为合规背景'
    : '经营视角：证照/合同到期影响排期与商单履约，整改逾期协同跟进'
);
const loading = ref(false);
const range = ref(0);
const certList = ref<WarnItem[]>([]);
const contractList = ref<WarnItem[]>([]);
const rectifyList = ref<WarnItem[]>([]);
const summary = ref<any>({});
const assignDlg = reactive({ visible: false, item: null as any, role: 'operator', note: '', withTicket: false });
// 仅经理(经营分诊视角)可分诊/指派/闭环
// 分诊动作按权限串门禁（alerts:triage 只发经理/超管），lens 保留只做视角排序，防止「按钮可见点了必 403」（2026-11-20 大排查）
const canTriage = computed(() => lens.value === 'biz' && checkPermi(['business:alerts:triage']));
const triageText = (s: string) => (s === 'triaged' ? '已分诊' : s === 'assigned' ? '已指派' : s === 'closed' ? '已闭环' : '待分诊');

const lanes = computed(() => {
  const pick = (list: WarnItem[]) =>
    list.filter((i) => range.value === 0 || i.days <= range.value);
  const cert = { key: 'cert', title: '证照临期', items: pick(certList.value) };
  const contract = { key: 'contract', title: '合同到期', items: pick(contractList.value) };
  const rectify = { key: 'rectify', title: '整改逾期', items: pick(rectifyList.value) };
  // 角色自适应：合规视角整改优先，经营视角证照/合同优先
  return lens.value === 'compliance' ? [rectify, cert, contract] : [cert, contract, rectify];
});

const sel = reactive({ visible: false, item: null as WarnItem | null });
const canHandle = computed(() => !!sel.item && !!resolvePath(sel.item.kind));
useOverlayDismiss(sel);
useOverlayDismiss(assignDlg);


/** 各业务页在不同角色下的可能路径（只跳到实际存在的那个） */
const ROUTE_CANDIDATES: Record<string, string[]> = {
  cert: ['/talent/anchors', '/operationManage/anchor', '/anchor'],
  contract: ['/talent/anchors', '/operationManage/anchor', '/anchor'],
  rectify: ['/complianceCenter/rectify', '/liveOps/materials', '/rectify']
};

function resolvePath(kind: string) {
  for (const p of ROUTE_CANDIDATES[kind] || []) {
    if (hasRoute(router, p)) return p;
  }
  return '';
}

function kindText(k: string) {
  return k === 'cert' ? '证照临期' : k === 'contract' ? '合同到期' : '整改逾期';
}

function adviceText(it: WarnItem) {
  if (it.kind === 'cert') return it.days < 0 ? '证照已过期，请尽快更新并重新上传，未更新将暂停该主播排期。' : '请在到期前完成证照续期并更新登记信息。';
  if (it.kind === 'contract') return it.days < 0 ? '合同已到期，请确认是否续签，未续签的商单需暂停排期。' : '请提前联系主播确认续签意向，并更新合同到期日。';
  return it.days < 0 ? '整改已逾期，请尽快提交整改材料并申请复审。' : '请在截止日前完成整改并提交复核。';
}

const kpis = computed(() => [
  { label: '预警总数', value: summary.value.total || 0, color: 'var(--accent)' },
  { label: '已逾期', value: summary.value.overdue || 0, color: 'var(--rose)' },
  { label: '7 天内到期', value: summary.value.urgent7 || 0, color: 'var(--orange)' },
  { label: '30 天内到期', value: summary.value.soon30 || 0, color: 'var(--gold)' }
]);

/** KPI 卡片 → 原地应用时间范围过滤并滚到泳道 */
function pickKpi(label: string) {
  range.value = label === '7 天内到期' ? 7 : label === '30 天内到期' ? 30 : 0;
  nextTick(() => document.querySelector('.al-grid')?.scrollIntoView({ behavior: 'smooth', block: 'start' }));
}

function levelText(l: string) {
  return l === 'overdue' ? '逾期' : l === 'urgent' ? '紧急' : l === 'soon' ? '临期' : '关注';
}

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/stats/warnings', method: 'get' });
    const d = res.data || {};
    const tr: any = await request({ url: '/business/alerts/triageList', method: 'get' });
    const tmap: Record<string, any> = {};
    (tr.data || []).forEach((t: any) => { tmap[t.kind + ':' + t.sourceId] = t; });
    const annotate = (list: any[]) => list.forEach((it) => {
      const t = tmap[it.kind + ':' + it.id];
      it.triageStatus = t ? t.status : 'new';
      it.assigneeRole = t ? t.assigneeRole : null;
    });
    certList.value = d.certList || []; annotate(certList.value);
    contractList.value = d.contractList || []; annotate(contractList.value);
    rectifyList.value = d.rectifyList || []; annotate(rectifyList.value);
    summary.value = d.summary || {};
  } catch (e: any) {
    ElMessage.error(e?.msg || '预警数据加载失败');
  } finally {
    loading.value = false;
  }
}

function openDetail(it: WarnItem) {
  sel.item = it;
  sel.visible = true;
}

function goHandle(it: WarnItem) {
  const target = resolvePath(it.kind);
  if (target) {
    sel.visible = false;
    router.push(target);
  } else {
    ElMessage.info('当前角色没有对应处理页面的权限');
  }
}

async function doTriage(it: any) {
  await request({ url: `/business/alerts/triage/${it.kind}/${it.id}`, method: 'post' });
  ElMessage.success('已分诊');
  sel.visible = false;
  load();
}
function openAssign(it: any) {
  assignDlg.item = it;
  assignDlg.role = it.kind === 'rectify' ? 'rechecker' : 'operator';
  assignDlg.note = '';
  assignDlg.withTicket = false;
  assignDlg.visible = true;
}
async function doAssign() {
  const it = assignDlg.item;
  await request({ url: `/business/alerts/assign/${it.kind}/${it.id}`, method: 'post', data: { assigneeRole: assignDlg.role, note: assignDlg.note } });
  // 跨角色正式走流程：把这张单指回本条预警（related_id + alertKind），
  // 经理确认闭环时后端会按这两个字段把预警置为已闭环，两边不再各说各话
  if (assignDlg.withTicket) {
    await request({
      url: '/business/workflow',
      method: 'post',
      data: {
        type: 'EXCEPTION',
        title: `${kindLabel(it.kind)}待处置｜${it.label || it.title || '来源 #' + it.id}`,
        relatedId: it.id,
        payload: { assigneeRole: assignDlg.role, alertKind: it.kind, sourceId: it.id, note: assignDlg.note }
      }
    });
  }
  ElMessage.success(assignDlg.withTicket ? '已指派，并发起异常处置单' : '已指派');
  assignDlg.visible = false;
  sel.visible = false;
  load();
}
const kindLabel = (k: string) => ({ cert: '证照到期', contract: '合同到期', rectify: '整改逾期' }[k] || '异常');
async function doClose(it: any) {
  await request({ url: `/business/alerts/close/${it.kind}/${it.id}`, method: 'post' });
  ElMessage.success('已闭环');
  sel.visible = false;
  load();
}

onMounted(load);
</script>

<style lang="scss" scoped>
.al-page { display: flex; flex-direction: column; gap: 14px; }

.al-hero {
  display: flex; align-items: center; justify-content: space-between; gap: 16px; flex-wrap: wrap;
  padding: 16px 20px; border-radius: 12px; border: 1px solid var(--line-soft);
  background: linear-gradient(120deg, var(--c1t, rgba(34, 211, 238, 0.1)), transparent 60%), var(--panel);
}
.al-title { font-size: 17px; font-weight: 800; color: var(--text); letter-spacing: .5px; }
.al-sub { font-size: 12px; color: var(--faint); margin-top: 3px; }
.al-seg { display: flex; align-items: center; gap: 6px; font-size: 12px; }
.al-seg span {
  padding: 4px 12px; border-radius: 20px; cursor: pointer; color: var(--mut);
  border: 1px solid var(--line-soft); transition: all .2s;
}
.al-seg span.on { color: var(--accent-t); border-color: var(--accent); background: var(--a10, rgba(34, 211, 238, .1)); }

.al-kpis { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; }
@media (max-width: 900px) { .al-kpis { grid-template-columns: repeat(2, 1fr); } }
.al-kpi {
  padding: 14px 16px; border-radius: 12px; border: 1px solid var(--line-soft);
  background: var(--panel); border-left: 3px solid var(--kc);
  cursor: pointer; transition: transform .16s, box-shadow .16s;
}
.al-kpi:hover { transform: translateY(2px); box-shadow: inset 0 2px 10px rgba(0, 0, 0, .1); }
.k-num { font-size: 30px; font-weight: 800; color: var(--kc); line-height: 1.1; font-variant-numeric: tabular-nums; }
.k-label { font-size: 12px; color: var(--mut); margin-top: 4px; }

.al-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
@media (max-width: 1100px) { .al-grid { grid-template-columns: 1fr; } }

.al-lane { border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel); overflow: hidden; }
.lane-head {
  display: flex; align-items: center; justify-content: space-between;
  padding: 12px 16px; border-bottom: 1px solid var(--line-soft);
}
.lane-title { font-size: 14px; font-weight: 700; color: var(--text); }
.lane-count {
  min-width: 22px; height: 22px; padding: 0 6px; border-radius: 11px; font-size: 12px;
  display: inline-flex; align-items: center; justify-content: center;
  background: var(--input-bg, rgba(2, 6, 23, .4)); color: var(--mut);
}
.lane-list { padding: 10px; display: flex; flex-direction: column; gap: 8px; min-height: 120px; }

.al-card {
  display: flex; align-items: center; gap: 12px; padding: 10px 12px; border-radius: 10px;
  background: var(--input-bg, rgba(2, 6, 23, .4)); border: 1px solid transparent; cursor: pointer;
  transition: border-color .2s, transform .2s;
}
.al-card:hover { border-color: var(--line); transform: translateY(-1px); }
.al-card.overdue { border-left: 3px solid var(--rose); }
.al-card.urgent { border-left: 3px solid var(--orange); }
.al-card.soon { border-left: 3px solid var(--gold); }
.al-card.watch { border-left: 3px solid var(--line); }

.cd { width: 74px; flex-shrink: 0; text-align: center; }
.cd b { display: block; font-size: 22px; font-weight: 800; line-height: 1.1; font-variant-numeric: tabular-nums; }
.cd span { font-size: 10.5px; color: var(--faint); }
.cd.overdue b { color: var(--rose); }
.cd.urgent b { color: var(--orange); }
.cd.soon b { color: var(--gold); }
.cd.watch b { color: var(--sub, var(--text)); }
.cd:has(b:only-child) span { display: block; }

.al-main { flex: 1; min-width: 0; }
.al-name {
  font-size: 13px; font-weight: 600; color: var(--text);
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.al-meta { font-size: 11.5px; color: var(--mut); margin-top: 2px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.al-date { font-size: 11px; color: var(--faint); margin-top: 2px; font-variant-numeric: tabular-nums; }

.al-tag {
  flex-shrink: 0; font-size: 11px; padding: 2px 8px; border-radius: 10px;
  background: var(--input-bg, rgba(2, 6, 23, .4)); color: var(--mut);
}
.al-tag.overdue { color: var(--rose); background: color-mix(in srgb, var(--rose) 14%, transparent); }
.al-tag.urgent { color: var(--orange); background: color-mix(in srgb, var(--orange) 14%, transparent); }
.al-tag.soon { color: var(--gold); background: color-mix(in srgb, var(--gold) 14%, transparent); }

.al-empty { text-align: center; color: var(--faint); font-size: 12px; padding: 30px 0; }
.al-tag.triage { color: var(--accent-t); background: var(--a10, rgba(34, 211, 238, .1)); }

.al-detail-cd { text-align: center; padding: 16px 0 20px; border-radius: 12px; margin-bottom: 14px; background: var(--input-bg, rgba(2, 6, 23, .4)); }
.al-detail-cd b { display: block; font-size: 44px; font-weight: 800; line-height: 1.1; font-variant-numeric: tabular-nums; }
.al-detail-cd span { font-size: 12px; color: var(--mut); }
.al-detail-cd.overdue b { color: var(--rose); }
.al-detail-cd.urgent b { color: var(--orange); }
.al-detail-cd.soon b { color: var(--gold); }
.al-detail-cd.watch b { color: var(--accent-t); }
.al-detail { display: flex; flex-direction: column; }
.d-row { display: flex; justify-content: space-between; gap: 12px; padding: 10px 0; border-bottom: 1px solid var(--line-soft); font-size: 13px; }
.d-row span { color: var(--mut); flex-shrink: 0; }
.d-row b { color: var(--text); font-weight: 600; text-align: right; word-break: break-all; }
.d-row b.overdue { color: var(--rose); }
.d-row b.urgent { color: var(--orange); }
.al-detail-tip { margin-top: 14px; padding: 10px 12px; border-radius: 8px; background: var(--input-bg, rgba(2, 6, 23, .4)); color: var(--mut); font-size: 12px; line-height: 1.7; }
.al-detail-actions { margin-top: 18px; display: flex; justify-content: flex-end; gap: 10px; }
.al-lens {
  font-size: 11px; font-weight: 600; padding: 2px 10px; border-radius: 10px; vertical-align: middle;
  color: var(--accent-t); background: var(--a10, rgba(34, 211, 238, .1)); border: 1px solid var(--accent);
}
</style>

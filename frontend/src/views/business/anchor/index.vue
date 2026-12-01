<template>
  <div class="aw-page" v-loading="loading">
    <!-- 顶栏统计 -->
    <div class="aw-head">
      <div class="aw-stats">
        <div class="aw-stat"><b class="ok">{{ anchors.length }}</b><span>主播总数</span></div>
        <div class="aw-stat"><b class="warn">{{ dueCount }}</b><span>证照/合同临期</span></div>
        <div class="aw-stat"><b>{{ onContract }}</b><span>在约</span></div>
        <div class="aw-stat"><b class="avg">{{ avgScore }}</b><span>平均合规分</span></div>
      </div>
      <div class="aw-actions">
        <el-button v-if="canEdit" type="primary" plain icon="Plus" @click="openAdd">新增主播</el-button>
      </div>
    </div>

    <div class="aw-lens-bar"><span class="aw-lens">{{ lensLabel }}</span><span class="aw-lens-hint">{{ lensHint }}</span></div>

    <!-- 卡片墙 -->
    <div class="aw-grid">
      <div v-for="a in anchors" :key="a.anchorId" class="aw-card" @click="openProfile(a)">
        <div class="aw-card-top">
          <span class="ava" :style="{ background: levelGrad(a.level) }">{{ (a.name || '?').slice(0, 1) }}</span>
          <div class="aw-id">
            <div class="aw-name">{{ a.name }}</div>
            <div class="aw-meta">{{ a.platform || '—' }} · {{ a.category || '—' }}</div>
          </div>
          <span class="lvl" :class="lvlCls(a.level)">{{ a.level || '普通' }}</span>
        </div>

        <div class="aw-tags">
          <span class="tg" :class="a.signStatus === '已签约' ? 'green' : a.signStatus === '已解约' ? 'rose' : 'acc'">{{ a.signStatus || '在约' }}</span>
          <span v-if="dueLabel(a)" class="tg" :class="dueLabel(a) === '已到期' ? 'rose' : 'orange'">{{ dueLabel(a) }}</span>
        </div>

        <div class="aw-card-foot">
          <div class="aw-score-ring" :style="ringStyle(scoreOf(a))">
            <span>{{ scoreOf(a) }}</span>
          </div>
          <div class="aw-foot-txt">
            <div>综合合规分</div>
            <div class="aw-risk" :style="{ color: scoreColor(scoreOf(a)) }">{{ riskText(scoreOf(a)) }}</div>
          </div>
        </div>
      </div>
      <div v-if="!anchors.length" class="aw-empty">暂无主播，点击右上角新增。</div>
    </div>

    <!-- 画像抽屉 -->
    <el-drawer v-model="pf.visible" :title="pf.anchor ? pf.anchor.name + ' · 主播画像' : '主播画像'" size="460px" append-to-body>
      <template v-if="pf.anchor">
        <div class="pf-head">
          <span class="ava big" :style="{ background: levelGrad(pf.anchor.level) }">{{ (pf.anchor.name || '?').slice(0, 1) }}</span>
          <div>
            <div class="pf-name">{{ pf.anchor.name }}</div>
            <div class="pf-sub">{{ pf.anchor.platform || '—' }} · {{ pf.anchor.category || '—' }} · {{ pf.anchor.level || '普通' }}</div>
          </div>
          <span class="lvl" :class="lvlCls(pf.anchor.level)">{{ pf.anchor.level || '普通' }}</span>
        </div>

        <div v-if="canEdit" class="pf-actions">
          <el-button size="small" plain @click="openEdit(pf.anchor)">编辑资料</el-button>
          <el-button size="small" plain @click="openAdjust">调整合规分</el-button>
        </div>

        <div class="pf-score">
          <div class="pf-score-num" :style="{ color: scoreColor(pfScore) }">{{ pfScore }}</div>
          <div class="pf-score-lbl">综合合规分</div>
        </div>

        <div ref="radarRef" class="pf-radar"></div>

        <div class="pf-bars">
          <div v-for="b in pfBars" :key="b.label" class="pf-bar">
            <div class="pf-bar-lbl"><span>{{ b.label }}</span><b>{{ b.value }}</b></div>
            <div class="pf-track"><div class="pf-fill" :style="{ width: b.value + '%', background: b.grad }"></div></div>
          </div>
        </div>

        <div class="pf-sec-title">基础信息</div>
        <div class="pf-info">
          <div class="pf-row"><span>签约状态</span><b>{{ pf.anchor.signStatus || '—' }}</b></div>
          <div class="pf-row"><span>性别</span><b>{{ genderText(pf.anchor.gender) }}</b></div>
          <div class="pf-row"><span>联系电话</span><b>{{ pf.anchor.phone || '—' }}</b></div>
        </div>

        <div class="pf-sec-title sec-row">证照（{{ pf.certs.length }}）<el-button v-if="canEdit" size="small" text type="primary" @click="openCertAdd">+ 新增</el-button></div>
        <div v-if="pf.certs.length" class="pf-list">
          <div v-for="c in pf.certs" :key="c.certId" :class="['pf-row', canEdit ? 'pf-row-edit' : '']" @click="canEdit && openCertEdit(c)">
            <span>{{ c.certType }}</span>
            <b :class="{ rose: certExpired(c) }">{{ (c.expireDate || '').slice(0, 10) }}</b>
          </div>
        </div>
        <div v-else class="pf-mut">未登记证照</div>

        <div class="pf-sec-title sec-row">合同（{{ pf.contracts.length }}）<el-button v-if="canEdit" size="small" text type="primary" @click="openContractAdd">+ 新增</el-button></div>
        <div v-if="pf.contracts.length" class="pf-list">
          <div v-for="c in pf.contracts" :key="c.contractId" :class="['pf-row', canEdit ? 'pf-row-edit' : '']" @click="canEdit && openContractEdit(c)">
            <span>{{ c.contractNo }}</span>
            <b :class="{ rose: contractExpired(c) }">{{ (c.endDate || '').slice(0, 10) }}</b>
          </div>
        </div>
        <div v-else class="pf-mut">未签合同</div>

        <div class="pf-sec-title">评分明细（{{ pf.scores.length }}）</div>
        <div v-if="pf.scores.length" class="pf-list">
          <div v-for="s in pf.scores.slice(0, 8)" :key="s.detailId" class="pf-row">
            <span>{{ s.eventType }}</span>
            <b :class="{ rose: (s.delta || 0) < 0, ok: (s.delta || 0) > 0 }">{{ (s.delta > 0 ? '+' : '') + (s.delta ?? 0) }}</b>
          </div>
        </div>
        <div v-else class="pf-mut">暂无评分记录</div>

        <div class="pf-sec-title">培训考核（{{ pf.trainings.length }}）</div>
        <div v-if="pf.trainings.length" class="pf-list">
          <div v-for="t in pf.trainings" :key="t.trainingId" class="pf-row">
            <span>{{ t.theme || '培训' }}</span>
            <b :class="{ rose: t.result === '不合格' || t.result === '补考' }">{{ t.result || '—' }}</b>
          </div>
        </div>
        <div v-else class="pf-mut">暂无培训记录</div>
      </template>
    </el-drawer>

    <!-- 新增/编辑主播抽屉 -->
    <el-drawer v-model="add.visible" :title="add.mode === 'add' ? '新增主播' : '编辑主播资料'" size="420px" append-to-body>
      <el-form :model="add.form" label-position="top">
        <el-form-item label="姓名/艺名"><el-input v-model="add.form.name" placeholder="请输入主播姓名" /></el-form-item>
        <el-form-item label="性别">
          <el-select v-model="add.form.gender" style="width: 100%">
            <el-option label="男" :value="1" /><el-option label="女" :value="2" /><el-option label="未知" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话"><el-input v-model="add.form.phone" placeholder="选填" /></el-form-item>
        <el-form-item label="直播平台"><el-input v-model="add.form.platform" placeholder="抖音 / 快手 / B站…" /></el-form-item>
        <el-form-item label="主类目"><el-input v-model="add.form.category" placeholder="美妆 / 食品…" /></el-form-item>
        <el-form-item label="等级">
          <el-select v-model="add.form.level" style="width: 100%">
            <el-option v-for="l in ['金牌', '银牌', '铜牌', '普通']" :key="l" :label="l" :value="l" />
          </el-select>
        </el-form-item>
        <el-form-item label="签约状态">
          <el-select v-model="add.form.signStatus" style="width: 100%">
            <el-option v-for="s in ['已签约', '已解约', '在约']" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item :label="add.mode === 'add' ? '初始合规分' : '当前合规分'">
          <el-input :model-value="String(add.form.riskScore ?? 100)" disabled />
          <div class="add-hint">
            {{ add.mode === 'add' ? '新主播默认 100 分，后续按审查违规、整改时效自动扣减' : '分数由审查与整改事件自动计算，人工干预请用「调整合规分」并填写原因' }}
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="add.visible = false">取 消</el-button>
        <el-button type="primary" :loading="add.loading" @click="submitAdd">确 定</el-button>
      </template>
    </el-drawer>

    <!-- 调整合规分 -->
    <el-dialog v-model="adj.visible" title="调整合规分" width="380px" append-to-body>
      <el-form label-position="top">
        <el-form-item label="当前合规分"><b class="adj-cur">{{ adj.current }}</b> 分</el-form-item>
        <el-form-item label="调整分差">
          <el-input-number v-model="adj.delta" :min="-40" :max="40" :step="1" />
          <div class="add-hint">正数加分、负数扣分，最终结果限制在 0-100</div>
        </el-form-item>
        <el-form-item label="调整原因（必填）">
          <el-input v-model="adj.reason" type="textarea" :rows="3" placeholder="例如：复核申诉成立，恢复被误扣分数" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="adj.visible = false">取 消</el-button>
        <el-button type="primary" :loading="adj.loading" @click="submitAdjust">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 证照新增/编辑 -->
    <el-dialog v-model="certDlg.visible" :title="certDlg.form.certId ? '编辑证照' : '新增证照'" width="420px" append-to-body>
      <el-form label-position="top">
        <el-form-item label="证照类型"><el-input v-model="certDlg.form.certType" placeholder="如：实名认证 / 健康证 / 演出证" /></el-form-item>
        <el-form-item label="证照编号"><el-input v-model="certDlg.form.certNo" placeholder="选填" /></el-form-item>
        <el-form-item label="签发日期">
          <el-date-picker v-model="certDlg.form.issueDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="到期日期">
          <el-date-picker v-model="certDlg.form.expireDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="certDlg.visible = false">取 消</el-button>
        <el-button type="primary" :loading="certDlg.loading" @click="submitCert">确 定</el-button>
      </template>
    </el-dialog>

    <!-- 合同新增/编辑 -->
    <el-dialog v-model="contractDlg.visible" :title="contractDlg.form.contractId ? '编辑合同' : '新增合同'" width="420px" append-to-body>
      <el-form label-position="top">
        <el-form-item label="合同编号"><el-input v-model="contractDlg.form.contractNo" placeholder="如 HT-2026-001" /></el-form-item>
        <el-form-item label="起始日期">
          <el-date-picker v-model="contractDlg.form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="到期日期">
          <el-date-picker v-model="contractDlg.form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="分成比例（%）">
          <el-input-number v-model="contractDlg.form.commissionRate" :min="0" :max="100" :step="1" />
        </el-form-item>
        <el-form-item label="合同状态">
          <el-select v-model="contractDlg.form.status" style="width: 100%">
            <el-option v-for="s in ['履约中', '已到期', '已解约']" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="contractDlg.visible = false">取 消</el-button>
        <el-button type="primary" :loading="contractDlg.loading" @click="submitContract">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import request from '@/utils/request';
import * as echarts from 'echarts';
import { useUserStore } from '@/store/modules/user';
import { checkPermi } from '@/utils/permission';

const userStore = useUserStore();
// 角色自适应 lens：manager/admin=维护执行（有 anchor:edit 授权），operator=只读参考，rechecker=合规视角
const lens = computed<'exec' | 'biz' | 'compliance'>(() => {
  const r = userStore.roles;
  if (r.includes('rechecker')) return 'compliance';
  if (r.includes('manager') || r.includes('admin') || r.includes('superadmin')) return 'exec';
  return 'biz';
});
const canEdit = computed(() => checkPermi(['business:anchor:edit']));
const lensLabel = computed(() => ({ exec: '维护执行视角', biz: '经营 oversight 视角', compliance: '合规视角' })[lens.value]);
const lensHint = computed(() => ({
  exec: '可新增/编辑主播、登记证照合同、调整合规分',
  biz: '只读查看主播档案/证照/合同与合规分，供素材与排期参考；经纪维护由运营经理负责',
  compliance: '只读关注合规分/评分明细/违规风险，规则调整走流程单提议'
})[lens.value]);
// 按角色决定可加载的数据集，避免无权限接口返回 403 拖垮整页
const isOperator = computed(() => userStore.roles.includes('operator') || userStore.roles.includes('admin') || userStore.roles.includes('superadmin'));
const canSeeBiz = computed(() => userStore.roles.includes('operator') || userStore.roles.includes('manager') || userStore.roles.includes('admin') || userStore.roles.includes('superadmin'));

const loading = ref(false);
const anchors = ref<any[]>([]);
const profiles = ref<any[]>([]);
const certs = ref<any[]>([]);
const contracts = ref<any[]>([]);
const trainings = ref<any[]>([]);

const pf = reactive({ visible: false, anchor: null as any, certs: [] as any[], contracts: [] as any[], trainings: [] as any[], scores: [] as any[] });
const add = reactive({ visible: false, loading: false, mode: 'add' as 'add' | 'edit', form: {} as any });
useOverlayDismiss(pf);
useOverlayDismiss(add);

const adj = reactive({ visible: false, loading: false, current: 0, delta: -5, reason: '' });
const certDlg = reactive({ visible: false, loading: false, form: {} as any });
const contractDlg = reactive({ visible: false, loading: false, form: {} as any });

const profileMap = computed(() => {
  const m: Record<string, any> = {};
  profiles.value.forEach((p) => (m[p.anchorId] = p));
  return m;
});
const certsByAnchor = computed(() => {
  const m: Record<string, any[]> = {};
  certs.value.forEach((c) => (m[c.anchorId] = m[c.anchorId] || []).push(c));
  return m;
});
const contractsByAnchor = computed(() => {
  const m: Record<string, any[]> = {};
  contracts.value.forEach((c) => (m[c.anchorId] = m[c.anchorId] || []).push(c));
  return m;
});
const trainingsByAnchor = computed(() => {
  const m: Record<string, any[]> = {};
  trainings.value.forEach((c) => (m[c.anchorId] = m[c.anchorId] || []).push(c));
  return m;
});

const onContract = computed(() => anchors.value.filter((a) => a.signStatus === '已签约').length);
const avgScore = computed(() => {
  if (!anchors.value.length) return 0;
  const s = anchors.value.reduce((sum, a) => sum + (a.riskScore || 0), 0);
  return Math.round(s / anchors.value.length);
});
const dueCount = computed(() => anchors.value.filter((a) => certDue(a) || contractDue(a)).length);

const safeList = async (url: string) => {
  try {
    const r: any = await request({ url, method: 'get', params: { pageNum: 1, pageSize: 999 } });
    return r.rows || [];
  } catch {
    return [];
  }
};
async function load() {
  loading.value = true;
  try {
    anchors.value = await safeList('/business/anchor/list');
    if (canSeeBiz.value) {
      const [p, c, t] = await Promise.all([
        safeList('/business/profile/list'),
        safeList('/business/anchorCert/list'),
        safeList('/business/contract/list')
      ]);
      profiles.value = p;
      certs.value = c;
      contracts.value = t;
    } else {
      profiles.value = [];
      certs.value = [];
      contracts.value = [];
    }
    if (isOperator.value) {
      trainings.value = await safeList('/business/anchorTraining/list');
    } else {
      trainings.value = [];
    }
  } finally {
    loading.value = false;
  }
}
onMounted(load);

const scoreOf = (a: any) => profileMap.value[a.anchorId]?.totalScore ?? a.riskScore ?? 0;
const scoreColor = (s: number) => (s >= 80 ? 'var(--emerald, #34d399)' : s >= 60 ? 'var(--gold)' : 'var(--rose)');
const riskText = (s: number) => (s >= 80 ? '稳健' : s >= 60 ? '关注' : '风险');
const ringStyle = (s: number) => {
  const c = scoreColor(s);
  return { background: `conic-gradient(${c} ${s}%, var(--input-bg, rgba(2,6,23,.5)) 0)` };
};
const levelGrad = (l: string) => {
  if (l === '金牌') return 'linear-gradient(135deg,#e7b93c,#b98a2e)';
  if (l === '银牌') return 'linear-gradient(135deg,#cbd5e1,#94a3b8)';
  if (l === '铜牌') return 'linear-gradient(135deg,#fb923c,#b45309)';
  return 'linear-gradient(135deg, var(--accent), var(--c3, #8b5cf6))';
};
const lvlCls = (l: string) => ({ 金牌: 'gold', 银牌: 'silver', 铜牌: 'bronze', 普通: '' } as any)[l] || '';
const genderText = (g: any) => (g === 1 ? '男' : g === 2 ? '女' : '未知');

const DAY = 24 * 3600 * 1000;
const daysLeft = (d: string) => (d ? Math.ceil((new Date(String(d).slice(0, 10)).getTime() - Date.now()) / DAY) : 9999);
const certExpired = (c: any) => daysLeft(c.expireDate) <= 60;
const contractExpired = (c: any) => daysLeft(c.endDate) <= 60;
const certDue = (a: any) => (certsByAnchor.value[a.anchorId] || []).some((c) => certExpired(c));
const contractDue = (a: any) => (contractsByAnchor.value[a.anchorId] || []).some((c) => contractExpired(c));
const dueLabel = (a: any) => {
  const dl: number[] = [];
  (certsByAnchor.value[a.anchorId] || []).forEach((c) => dl.push(daysLeft(c.expireDate)));
  (contractsByAnchor.value[a.anchorId] || []).forEach((c) => dl.push(daysLeft(c.endDate)));
  if (!dl.length) return '';
  const min = Math.min(...dl);
  if (min < 0) return '已到期';
  if (min <= 60) return '临期';
  return '';
};

const radarRef = ref<HTMLElement>();
let radarChart: any = null;

const pfScore = computed(() => (pf.anchor ? scoreOf(pf.anchor) : 0));
const pfBars = computed(() => {
  const p = pf.anchor ? profileMap.value[pf.anchor.anchorId] : null;
  return [
    { label: '内容违规维度', value: p?.dimViolation ?? 100, grad: 'linear-gradient(90deg,var(--rose),#8e1c1c)' },
    { label: '整改时效维度', value: p?.dimRectify ?? 100, grad: 'var(--acc-grad)' },
    { label: '复核推翻维度', value: p?.dimOverturn ?? 100, grad: 'linear-gradient(90deg,var(--emerald),#1b5e20)' }
  ];
});

function openProfile(a: any) {
  pf.anchor = a;
  pf.visible = true;
  pf.certs = certsByAnchor.value[a.anchorId] || [];
  pf.contracts = contractsByAnchor.value[a.anchorId] || [];
  pf.trainings = trainingsByAnchor.value[a.anchorId] || [];
  pf.scores = [];
  loadScores(a.anchorId);
}

async function loadScores(anchorId: number) {
  try {
    const r: any = await request({ url: '/business/scoreDetail/list', method: 'get', params: { anchorId, pageNum: 1, pageSize: 20 } });
    pf.scores = ((r.rows || []) as any[]).slice().reverse();
  } catch {
    pf.scores = [];
  }
}

function refreshPf() {
  const id = pf.anchor?.anchorId;
  if (!id) return;
  pf.anchor = anchors.value.find((x) => x.anchorId === id) || pf.anchor;
  pf.certs = certsByAnchor.value[id] || [];
  pf.contracts = contractsByAnchor.value[id] || [];
  pf.trainings = trainingsByAnchor.value[id] || [];
  loadScores(id);
}
watch(
  () => pf.visible,
  async (v) => {
    if (!v) {
      radarChart?.dispose();
      radarChart = null;
      return;
    }
    await nextTick();
    if (!radarRef.value) return;
    radarChart?.dispose();
    radarChart = echarts.init(radarRef.value);
    const p = pf.anchor ? profileMap.value[pf.anchor.anchorId] || {} : {};
    const accent = getComputedStyle(document.documentElement).getPropertyValue('--accent').trim() || '#22d3ee';
    radarChart.setOption({
      radar: {
        indicator: [
          { name: '内容违规', max: 100 },
          { name: '整改时效', max: 100 },
          { name: '复核推翻', max: 100 }
        ],
        radius: '60%',
        axisName: { color: '#94a3b8' },
        splitLine: { lineStyle: { color: 'rgba(148,163,184,.22)' } },
        splitArea: { areaStyle: { color: ['transparent'] } },
        axisLine: { lineStyle: { color: 'rgba(148,163,184,.22)' } }
      },
      series: [
        {
          type: 'radar',
          data: [
            {
              value: [p.dimViolation ?? 100, p.dimRectify ?? 100, p.dimOverturn ?? 100],
              name: '合规维度',
              areaStyle: { color: 'rgba(34,211,238,.2)' },
              lineStyle: { color: accent, width: 2 },
              itemStyle: { color: accent }
            }
          ]
        }
      ]
    });
  }
);

function todayStr(offsetYear = 0) {
  const d = new Date();
  d.setFullYear(d.getFullYear() + offsetYear);
  return d.toISOString().slice(0, 10);
}

/** 日期转后端可解析的 yyyy-MM-dd HH:mm:ss */
function dt(d: string) {
  return d ? `${d.slice(0, 10)} 00:00:00` : null;
}

function openAdd() {
  add.mode = 'add';
  add.form = { name: '', gender: 1, phone: '', platform: '', category: '', level: '普通', signStatus: '已签约', riskScore: 100 };
  add.visible = true;
}

function openEdit(a: any) {
  if (!a) return;
  add.mode = 'edit';
  add.form = {
    anchorId: a.anchorId,
    name: a.name,
    gender: a.gender ?? 1,
    phone: a.phone || '',
    platform: a.platform || '',
    category: a.category || '',
    level: a.level || '普通',
    signStatus: a.signStatus || '在约',
    riskScore: scoreOf(a)
  };
  add.visible = true;
}

async function submitAdd() {
  if (!add.form.name) return ElMessage.warning('请填写主播姓名');
  add.loading = true;
  try {
    if (add.mode === 'edit') {
      await request({ url: '/business/anchor', method: 'put', data: add.form });
      ElMessage.success('主播资料已更新');
      add.visible = false;
      await load();
      refreshPf();
    } else {
      await request({ url: '/business/anchor', method: 'post', data: add.form });
      ElMessage.success('已新增主播');
      add.visible = false;
      load();
    }
  } catch (e: any) {
    ElMessage.error(e?.msg || '保存失败');
  } finally {
    add.loading = false;
  }
}

/* ---------- 合规分人工调整 ---------- */
function openAdjust() {
  adj.current = pfScore.value;
  adj.delta = -5;
  adj.reason = '';
  adj.visible = true;
}

async function submitAdjust() {
  if (!adj.reason.trim()) return ElMessage.warning('请填写调整原因，便于留痕追溯');
  if (!adj.delta) return ElMessage.warning('调整分值不能为 0');
  adj.loading = true;
  try {
    const r: any = await request({
      url: `/business/anchor/${pf.anchor.anchorId}/adjustScore`,
      method: 'post',
      data: { delta: adj.delta, reason: adj.reason.trim() }
    });
    ElMessage.success(`合规分已调整为 ${r.data} 分`);
    adj.visible = false;
    await load();
    refreshPf();
  } catch (e: any) {
    ElMessage.error(e?.msg || '调分失败');
  } finally {
    adj.loading = false;
  }
}

/* ---------- 证照 ---------- */
function openCertAdd() {
  certDlg.form = { anchorId: pf.anchor.anchorId, certType: '实名认证', certNo: '', issueDate: todayStr(), expireDate: todayStr(1), remindFlag: 0 };
  certDlg.visible = true;
}
function openCertEdit(c: any) {
  certDlg.form = {
    certId: c.certId,
    anchorId: c.anchorId,
    certType: c.certType,
    certNo: c.certNo,
    issueDate: (c.issueDate || '').slice(0, 10),
    expireDate: (c.expireDate || '').slice(0, 10),
    remindFlag: c.remindFlag ?? 0
  };
  certDlg.visible = true;
}
async function submitCert() {
  if (!certDlg.form.certType) return ElMessage.warning('请填写证照类型');
  certDlg.loading = true;
  try {
    const data = {
      ...certDlg.form,
      issueDate: dt(certDlg.form.issueDate),
      expireDate: dt(certDlg.form.expireDate)
    };
    if (certDlg.form.certId) {
      await request({ url: '/business/anchorCert', method: 'put', data });
    } else {
      await request({ url: '/business/anchorCert', method: 'post', data });
    }
    ElMessage.success('证照已保存');
    certDlg.visible = false;
    await load();
    refreshPf();
  } catch (e: any) {
    ElMessage.error(e?.msg || '证照保存失败');
  } finally {
    certDlg.loading = false;
  }
}

/* ---------- 合同 ---------- */
function openContractAdd() {
  contractDlg.form = {
    anchorId: pf.anchor.anchorId,
    contractNo: '',
    startDate: todayStr(),
    endDate: todayStr(1),
    commissionRate: 30,
    status: '履约中'
  };
  contractDlg.visible = true;
}
function openContractEdit(c: any) {
  contractDlg.form = {
    contractId: c.contractId,
    anchorId: c.anchorId,
    contractNo: c.contractNo,
    startDate: (c.startDate || '').slice(0, 10),
    endDate: (c.endDate || '').slice(0, 10),
    commissionRate: Number(c.commissionRate ?? 0),
    status: c.status || '履约中'
  };
  contractDlg.visible = true;
}
async function submitContract() {
  if (!contractDlg.form.contractNo) return ElMessage.warning('请填写合同编号');
  if (!contractDlg.form.startDate || !contractDlg.form.endDate) return ElMessage.warning('请填写合同起止日期');
  contractDlg.loading = true;
  try {
    const data = {
      ...contractDlg.form,
      startDate: dt(contractDlg.form.startDate),
      endDate: dt(contractDlg.form.endDate)
    };
    if (contractDlg.form.contractId) {
      await request({ url: '/business/contract', method: 'put', data });
    } else {
      await request({ url: '/business/contract', method: 'post', data });
    }
    ElMessage.success('合同已保存');
    contractDlg.visible = false;
    await load();
    refreshPf();
  } catch (e: any) {
    ElMessage.error(e?.msg || '合同保存失败');
  } finally {
    contractDlg.loading = false;
  }
}
</script>

<style lang="scss" scoped>
.aw-page { display: flex; flex-direction: column; gap: 14px; }
.aw-head { display: flex; align-items: center; justify-content: space-between; gap: 16px; flex-wrap: wrap; }
.aw-stats { display: flex; flex-wrap: wrap; gap: 10px; }
.aw-stat { display: flex; align-items: baseline; gap: 6px; border: 1px solid var(--line-soft); background: var(--panel); border-radius: 10px; padding: 8px 14px; white-space: nowrap; }
.aw-stat b { font-size: 18px; color: var(--text); font-variant-numeric: tabular-nums; }
.aw-stat b.ok { color: var(--emerald, #34d399); }
.aw-stat b.warn { color: var(--rose); }
.aw-stat b.avg { color: var(--accent-t); }
.aw-stat span { font-size: 11.5px; color: var(--mut); }
.add-hint { font-size: 11.5px; color: var(--faint); line-height: 1.6; margin-top: 2px; }

.aw-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(230px, 1fr)); gap: 14px; }
.aw-card { border-radius: 12px; border: 1px solid var(--line-soft); background: linear-gradient(170deg, var(--panel2), var(--panel)); padding: 14px 16px; cursor: pointer; transition: border-color .15s, transform .15s; }
.aw-card:hover { border-color: var(--a40); transform: translateY(-2px); }
.aw-card-top { display: flex; align-items: center; gap: 11px; }
.ava { width: 40px; height: 40px; border-radius: 50%; display: grid; place-items: center; font-size: 17px; font-weight: 700; color: #fff; flex-shrink: 0; }
.ava.big { width: 52px; height: 52px; font-size: 22px; }
.aw-id { min-width: 0; flex: 1; }
.aw-name { font-size: 15px; font-weight: 700; color: var(--text); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.aw-meta { font-size: 11.5px; color: var(--mut); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.lvl { font-size: 10.5px; font-weight: 600; border-radius: 5px; padding: 1px 7px; background: var(--chip-bg); color: var(--mut); white-space: nowrap; }
.lvl.gold { background: var(--gold-bg); color: var(--gold); }
.lvl.silver { background: var(--blue-bg); color: var(--blue-t); }
.lvl.bronze { background: var(--orange-bg); color: var(--orange); }

.aw-tags { display: flex; gap: 6px; margin-top: 10px; flex-wrap: wrap; }
.tg { font-size: 10.5px; border-radius: 5px; padding: 1px 8px; white-space: nowrap; }
.tg.green { background: var(--emerald-bg); color: var(--emerald-t); }
.tg.rose { background: var(--rose-bg); color: var(--rose); }
.tg.orange { background: var(--orange-bg); color: var(--orange); }
.tg.acc { background: var(--a10); color: var(--accent-t); }

.aw-card-foot { display: flex; align-items: center; gap: 12px; margin-top: 14px; }
.aw-score-ring { width: 46px; height: 46px; border-radius: 50%; display: grid; place-items: center; position: relative; flex-shrink: 0; }
.aw-score-ring::after { content: ''; position: absolute; inset: 5px; border-radius: 50%; background: var(--panel); }
.aw-score-ring span { position: relative; z-index: 1; font-size: 14px; font-weight: 700; color: var(--text); }
.aw-foot-txt { font-size: 11px; color: var(--mut); }
.aw-risk { margin-top: 3px; font-size: 12px; font-weight: 600; }
.aw-empty { grid-column: 1 / -1; text-align: center; color: var(--faint); padding: 40px 0; }

.pf-head { display: flex; align-items: center; gap: 12px; margin-bottom: 18px; }
.pf-name { font-size: 17px; font-weight: 700; color: var(--text); }
.pf-sub { font-size: 12px; color: var(--mut); margin-top: 3px; }
.pf-score { text-align: center; padding: 10px 0 16px; }
.pf-score-num { font-size: 44px; font-weight: 800; line-height: 1; }
.pf-score-lbl { font-size: 12px; color: var(--mut); margin-top: 6px; }
.pf-radar { width: 100%; height: 200px; margin-bottom: 8px; }
.pf-bars { display: flex; flex-direction: column; gap: 12px; margin-bottom: 18px; }
.pf-bar-lbl { display: flex; justify-content: space-between; font-size: 12px; color: var(--sub); margin-bottom: 6px; }
.pf-bar-lbl b { color: var(--text); font-variant-numeric: tabular-nums; }
.pf-track { height: 8px; border-radius: 999px; background: var(--input-bg, rgba(2,6,23,.5)); overflow: hidden; }
.pf-fill { height: 100%; border-radius: 999px; }
.pf-sec-title { font-size: 13px; font-weight: 700; color: var(--accent-t); margin: 16px 0 10px; }
.sec-row { display: flex; align-items: center; justify-content: space-between; }
.pf-actions { display: flex; gap: 8px; margin: -6px 0 14px; }
.pf-row-edit { cursor: pointer; border-radius: 6px; padding-left: 6px; padding-right: 6px; }
.pf-row-edit:hover { background: var(--input-bg, rgba(2, 6, 23, .4)); }
.adj-cur { color: var(--accent-t); font-size: 20px; }
.pf-info, .pf-list { display: flex; flex-direction: column; }
.pf-row { display: flex; justify-content: space-between; align-items: center; padding: 8px 0; border-bottom: 1px solid var(--line-soft); font-size: 13px; }
.pf-row:last-child { border-bottom: 0; }
.pf-row span { color: var(--mut); }
.pf-row b { color: var(--text); font-weight: 600; }
.pf-row b.rose { color: var(--rose); }
.pf-row b.ok { color: var(--emerald, #34d399); }
.pf-mut { font-size: 12px; color: var(--faint); }
.aw-lens-bar { display: flex; align-items: center; gap: 10px; margin: -4px 0 12px; flex-wrap: wrap; }
.aw-lens {
  font-size: 11px; font-weight: 700; padding: 3px 12px; border-radius: 12px;
  color: var(--accent-t); background: var(--a10, rgba(34, 211, 238, .1)); border: 1px solid var(--accent);
}
.aw-lens-hint { font-size: 12px; color: var(--mut); }
</style>

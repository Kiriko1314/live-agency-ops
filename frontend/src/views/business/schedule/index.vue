<template>
  <div class="sc-page" v-loading="loading">
    <div class="sc-head">
      <div class="sc-nav">
        <el-button-group>
          <el-button :icon="'ArrowLeft'" @click="moveWeek(-1)">上周</el-button>
          <el-button @click="goToday">本周</el-button>
          <el-button :icon="'ArrowRight'" @click="moveWeek(1)">下周</el-button>
        </el-button-group>
        <span class="sc-range">{{ rangeText }}</span>
      </div>
      <div class="sc-right">
        <div class="sc-legend">
          <span class="lg"><i class="dot rose"></i>档期冲突</span>
          <span class="lg"><i class="dot acc"></i>正常排期</span>
        </div>
        <el-button v-if="checkPermi(['business:schedule:add'])" type="primary" plain icon="Plus" @click="openAdd">新增排期</el-button>
      </div>
    </div>

    <div class="sc-week">
      <div v-for="d in weekDays" :key="d.key" class="sc-day" :class="{ today: d.isToday }">
        <div class="sc-day-head">
          <span class="wk">{{ d.week }}</span>
          <span class="dt">{{ d.day }}</span>
          <span class="cnt">{{ byDay[d.key]?.length || 0 }}</span>
        </div>
        <div class="sc-day-body">
          <div v-for="s in byDay[d.key] || []" :key="s.scheduleId" class="sc-card" :class="{ cf: s.conflictFlag === 1 }" @click="openEdit(s)">
            <div class="sc-time">{{ timeText(s) }}</div>
            <div class="sc-anchor">{{ anchorName(s.anchorId) }}</div>
            <div class="sc-meta">{{ studioName(s.studioId) }} · {{ orderNo(s.orderId) }}</div>
            <span v-if="s.conflictFlag === 1" class="sc-cf">冲突</span>
          </div>
          <div v-if="!(byDay[d.key] || []).length && checkPermi(['business:schedule:add'])" class="sc-empty" @click="openAddOnDay(d.key)">＋</div>
        </div>
      </div>
    </div>

    <el-drawer v-model="dlg.visible" :title="dlg.form.scheduleId ? '编辑排期' : '新增排期'" size="420px" append-to-body>
      <el-form :model="dlg.form" label-position="top" :disabled="!canSave">
        <el-form-item label="主播">
          <el-select v-model="dlg.form.anchorId" filterable placeholder="选择主播" style="width: 100%">
            <el-option v-for="a in anchors" :key="a.anchorId" :label="a.name" :value="a.anchorId" />
          </el-select>
        </el-form-item>
        <el-form-item label="直播间">
          <el-select v-model="dlg.form.studioId" filterable clearable placeholder="选择直播间" style="width: 100%">
            <el-option v-for="s in studios" :key="s.studioId" :label="s.studioName" :value="s.studioId" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联商单（可选）">
          <el-select v-model="dlg.form.orderId" filterable clearable placeholder="关联商单" style="width: 100%">
            <el-option v-for="o in orders" :key="o.orderId" :label="o.orderNo + ' · ' + o.status" :value="o.orderId" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="dlg.form.date" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="开始">
              <el-time-select v-model="dlg.form.startTime" start="08:00" step="00:30" end="23:00" placeholder="开始" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束">
              <el-time-select v-model="dlg.form.endTime" start="08:30" step="00:30" end="23:30" placeholder="结束" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <div v-if="dlg.suggestion" class="sc-suggest">⚠ {{ dlg.suggestion }}</div>
      </el-form>
      <template #footer>
        <el-button v-if="canAdjudicate && dlg.form.scheduleId && dlg.form.conflictFlag === 1" type="warning" plain icon="Stamp" @click="adjudicate">裁决冲突</el-button>
        <el-button v-if="dlg.form.scheduleId && checkPermi(['business:schedule:remove'])" type="danger" plain icon="Delete" @click="remove">删除</el-button>
        <el-button @click="dlg.visible = false">取 消</el-button>
        <el-button v-if="canSave" type="primary" :loading="dlg.loading" @click="submit">保 存</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import request from '@/utils/request';
import { checkPermi } from '@/utils/permission';

// 档期裁决口径与写权限同源：schedule:edit（当前只发经理/超管），不再按角色名硬编码（2026-11-20 大排查）
const canAdjudicate = computed(() => checkPermi(['business:schedule:edit']));
// 写操作按权限字符门禁：操作员只读日历，经理/管理员可增改删
const canSave = computed(() => (dlg.form.scheduleId ? checkPermi(['business:schedule:edit']) : checkPermi(['business:schedule:add'])));

const loading = ref(false);
const schedules = ref<any[]>([]);
const anchors = ref<any[]>([]);
const studios = ref<any[]>([]);
const orders = ref<any[]>([]);
const weekStart = ref(monday(new Date()));
const dlg = reactive({ visible: false, loading: false, suggestion: '', form: {} as any });
useOverlayDismiss(dlg);


const anchorMap = computed(() => Object.fromEntries(anchors.value.map((a) => [a.anchorId, a.name])));
const studioMap = computed(() => Object.fromEntries(studios.value.map((s) => [s.studioId, s.studioName])));
const orderMap = computed(() => Object.fromEntries(orders.value.map((o) => [o.orderId, o.orderNo])));
const anchorName = (id: any) => anchorMap.value[id] || '未指派';
const studioName = (id: any) => studioMap.value[id] || '未分配';
const orderNo = (id: any) => orderMap.value[id] || '—';

function monday(d: Date) {
  const dt = new Date(d);
  const day = dt.getDay();
  const diff = day === 0 ? -6 : 1 - day;
  dt.setDate(dt.getDate() + diff);
  dt.setHours(0, 0, 0, 0);
  return dt;
}
const pad = (n: number) => String(n).padStart(2, '0');
const keyOf = (d: Date) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;

const weekDays = computed(() => {
  const WK = ['周一', '周二', '周三', '周四', '周五', '周六', '周日'];
  const todayKey = keyOf(new Date());
  return WK.map((w, i) => {
    const d = new Date(weekStart.value);
    d.setDate(d.getDate() + i);
    return { week: w, day: pad(d.getDate()), key: keyOf(d), isToday: keyOf(d) === todayKey };
  });
});
const rangeText = computed(() => {
  const keys = weekDays.value.map((d) => d.key);
  return `${keys[0].slice(5)} ~ ${keys[6].slice(5)}`;
});

const byDay = computed(() => {
  const m: Record<string, any[]> = {};
  const keys = new Set(weekDays.value.map((d) => d.key));
  schedules.value.forEach((s) => {
    const k = (s.slotStart || '').slice(0, 10);
    if (keys.has(k)) (m[k] = m[k] || []).push(s);
  });
  Object.values(m).forEach((list) => list.sort((a, b) => String(a.slotStart).localeCompare(String(b.slotStart))));
  return m;
});

async function load() {
  loading.value = true;
  try {
    const [s, a, st, o] = await Promise.all([
      request({ url: '/business/schedule/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }),
      request({ url: '/business/anchor/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }),
      request({ url: '/business/studio/list', method: 'get', params: { pageNum: 1, pageSize: 999 } }),
      request({ url: '/business/order/list', method: 'get', params: { pageNum: 1, pageSize: 999 } })
    ]);
    schedules.value = s.rows || [];
    anchors.value = a.rows || [];
    studios.value = st.rows || [];
    orders.value = o.rows || [];
  } finally {
    loading.value = false;
  }
}
onMounted(load);

function moveWeek(n: number) {
  const d = new Date(weekStart.value);
  d.setDate(d.getDate() + n * 7);
  weekStart.value = monday(d);
}
function goToday() {
  weekStart.value = monday(new Date());
}
const timeText = (s: any) => {
  const a = (s.slotStart || '').slice(11, 16);
  const b = (s.slotEnd || '').slice(11, 16);
  return a ? `${a}–${b}` : '—';
};

const toMin = (t: string) => {
  const [h, m] = (t || '').split(':').map(Number);
  return (h || 0) * 60 + (m || 0);
};
const fmtMin = (m: number) => `${pad(Math.floor(m / 60))}:${pad(m % 60)}`;

function openAdd() {
  const today = keyOf(new Date());
  dlg.form = { anchorId: undefined, studioId: undefined, orderId: undefined, date: today, startTime: '19:00', endTime: '21:00' };
  dlg.suggestion = '';
  dlg.visible = true;
}
function openAddOnDay(dayKey: string) {
  openAdd();
  dlg.form.date = dayKey;
}
function openEdit(s: any) {
  dlg.form = {
    scheduleId: s.scheduleId,
    anchorId: s.anchorId,
    studioId: s.studioId,
    orderId: s.orderId,
    date: (s.slotStart || '').slice(0, 10),
    startTime: (s.slotStart || '').slice(11, 16),
    endTime: (s.slotEnd || '').slice(11, 16),
    conflictFlag: s.conflictFlag
  };
  dlg.suggestion = '';
  dlg.visible = true;
}

/** 冲突检测：同主播或同场地时段重叠；返回冲突信息 + 推荐空档 */
function checkConflict() {
  const f = dlg.form;
  if (!f.date || !f.startTime || !f.endTime) return null;
  const s0 = toMin(f.startTime);
  const e0 = toMin(f.endTime);
  if (e0 <= s0) return { msg: '结束时间必须晚于开始时间' };
  const sameDay = schedules.value.filter((s) => (s.slotStart || '').slice(0, 10) === f.date && s.scheduleId !== f.scheduleId);
  const overlap = sameDay.filter((s) => {
    const a0 = toMin((s.slotStart || '').slice(11, 16));
    const a1 = toMin((s.slotEnd || '').slice(11, 16));
    return a0 < e0 && a1 > s0;
  });
  const anchorHit = overlap.find((s) => String(s.anchorId) === String(f.anchorId));
  const studioHit = f.studioId ? overlap.find((s) => String(s.studioId) === String(f.studioId)) : null;
  if (!anchorHit && !studioHit) return null;
  const who = anchorHit ? `主播「${anchorName(f.anchorId)}」` : `直播间「${studioName(f.studioId)}」`;
  // 智能推荐：当天 08:00-23:00 找一个双方都不冲突的 2 小时空档
  let suggest = '';
  const busy = sameDay.map((s) => [toMin((s.slotStart || '').slice(11, 16)), toMin((s.slotEnd || '').slice(11, 16))]);
  for (let t = 8 * 60; t + 120 <= 23 * 60; t += 30) {
    const free = !busy.some(([a0, a1]) => a0 < t + 120 && a1 > t);
    if (free) {
      suggest = `该时段 ${who} 已被占用；推荐改到 ${fmtMin(t)}–${fmtMin(t + 120)}。`;
      break;
    }
  }
  return { msg: `该时段 ${who} 已有排期，冲突。`, suggestion: suggest || '当天已无空闲 2 小时时段，建议换一天。' };
}

async function submit() {
  const f = dlg.form;
  if (!f.anchorId || !f.date || !f.startTime || !f.endTime) return ElMessage.warning('请选择主播、日期和时段');
  const cf = checkConflict();
  if (cf) {
    dlg.suggestion = cf.msg + (cf.suggestion ? ' ' + cf.suggestion : '');
    ElMessage.warning('检测到档期冲突，请调整时间');
    return;
  }
  dlg.loading = true;
  try {
    const data: any = {
      anchorId: f.anchorId,
      studioId: f.studioId,
      orderId: f.orderId,
      slotStart: `${f.date} ${f.startTime}:00`,
      slotEnd: `${f.date} ${f.endTime}:00`,
      conflictFlag: 0
    };
    if (f.scheduleId) {
      data.scheduleId = f.scheduleId;
      await request({ url: '/business/schedule', method: 'put', data });
    } else {
      await request({ url: '/business/schedule', method: 'post', data });
    }
    ElMessage.success('已保存');
    dlg.visible = false;
    load();
  } finally {
    dlg.loading = false;
  }
}

async function remove() {
  await ElMessageBox.confirm('确认删除该排期？', '提示', { type: 'warning' });
  await request({ url: '/business/schedule/' + dlg.form.scheduleId, method: 'delete' });
  ElMessage.success('已删除');
  dlg.visible = false;
  load();
}

async function adjudicate() {
  await ElMessageBox.confirm('确认该档期冲突已处置（调整时段/换场/换主播），标记为已裁决？', '裁决冲突', { type: 'warning' });
  await request({ url: '/business/schedule/adjudicate/' + dlg.form.scheduleId, method: 'post' });
  ElMessage.success('已裁决，冲突标记清除');
  dlg.visible = false;
  load();
}
</script>

<style lang="scss" scoped>
.sc-page { display: flex; flex-direction: column; gap: 14px; }
.sc-head { display: flex; align-items: center; justify-content: space-between; gap: 16px; flex-wrap: wrap; }
.sc-nav { display: flex; align-items: center; gap: 12px; }
.sc-range { font-size: 14px; font-weight: 700; color: var(--accent-t); }
.sc-right { display: flex; align-items: center; gap: 16px; }
.sc-legend { display: flex; gap: 16px; }
.lg { display: inline-flex; align-items: center; gap: 6px; font-size: 12px; color: var(--mut); }
.lg .dot { width: 8px; height: 8px; border-radius: 50%; }
.dot.rose { background: var(--rose); box-shadow: 0 0 8px var(--rose); }
.dot.acc { background: var(--accent); box-shadow: 0 0 8px var(--accent); }

.sc-week { display: grid; grid-template-columns: repeat(7, minmax(0, 1fr)); gap: 10px; }
.sc-day { border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel2, var(--panel)); min-height: 220px; display: flex; flex-direction: column; }
.sc-day.today { border-color: var(--a40); box-shadow: 0 0 0 1px var(--a25) inset; }
.sc-day-head { display: flex; align-items: center; gap: 7px; padding: 10px 12px; border-bottom: 1px solid var(--line-soft); }
.sc-day-head .wk { font-size: 12px; color: var(--mut); }
.sc-day-head .dt { font-size: 15px; font-weight: 700; color: var(--text); }
.sc-day-head .cnt { margin-left: auto; font-size: 11px; color: var(--faint); background: var(--chip-bg); border-radius: 999px; padding: 1px 7px; }
.sc-day-body { display: flex; flex-direction: column; gap: 8px; padding: 10px; overflow-y: auto; }

.sc-card { position: relative; border-radius: 9px; border: 1px solid var(--line-soft); background: var(--panel); padding: 8px 10px; cursor: pointer; transition: border-color .15s; }
.sc-card:hover { border-color: var(--accent); }
.sc-card.cf { border-color: var(--rose-bd, rgba(253,164,175,.4)); background: linear-gradient(135deg, var(--rose-bg), var(--panel)); }
.sc-time { font-size: 11px; color: var(--accent-t); font-variant-numeric: tabular-nums; }
.sc-anchor { margin-top: 3px; font-size: 13px; font-weight: 700; color: var(--text); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.sc-meta { margin-top: 2px; font-size: 11px; color: var(--mut); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.sc-cf { position: absolute; top: 7px; right: 8px; font-size: 10px; color: var(--rose); font-weight: 700; }
.sc-empty { text-align: center; color: var(--faint); font-size: 16px; padding: 18px 0; cursor: pointer; }
.sc-empty:hover { color: var(--accent-t); }
.sc-suggest { font-size: 12.5px; color: var(--orange); background: var(--orange-bg); border-radius: 8px; padding: 10px 12px; line-height: 1.6; }
</style>

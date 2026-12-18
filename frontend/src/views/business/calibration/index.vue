<template>
  <div class="cal-page">
    <section class="cal-head">
      <div>
        <h2>引擎校准台</h2>
        <p>复核员每一次「确认 / 误报」裁决都在校准审查引擎：误报集中在哪条规则、趋势往哪走，规则变更单从这里取依据。</p>
      </div>
      <span class="cal-basis">口径：复核标注（确认+误报）· 近 20 周</span>
    </section>

    <section class="cal-kpis">
      <div class="kpi" v-for="k in kpis" :key="k.label">
        <b>{{ k.value }}</b>
        <span>{{ k.label }}</span>
        <em>{{ k.sub }}</em>
      </div>
    </section>

    <section class="cal-charts">
      <div class="chart-card wide">
        <div class="cc-head"><span class="t">规则误报 TOP10</span><span class="s">条长=误报次数 · 色深=误报率</span></div>
        <div ref="topRef" class="cc-body tall"></div>
        <el-table :data="data?.top || []" size="small" style="width: 100%; margin-top: 8px">
          <el-table-column prop="word" label="规则 / 引擎" min-width="180" show-overflow-tooltip />
          <el-table-column prop="rtype" label="类型" width="110" />
          <el-table-column prop="total" label="标注" width="70" />
          <el-table-column prop="fp" label="误报" width="70" />
          <el-table-column label="误报率" width="90">
            <template #default="{ row }">{{ (row.fpRate * 100).toFixed(1) }}%</template>
          </el-table-column>
          <el-table-column v-if="isRechecker" label="操作" width="130">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click="cite(row)">引用开规则变更单</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div class="chart-card">
        <div class="cc-head"><span class="t">周误报率曲线</span><span class="s">误报 / (确认+误报)</span></div>
        <div ref="weekRef" class="cc-body tall"></div>
      </div>
    </section>

    <section class="cal-table">
      <div class="cc-head"><span class="t">标注明细</span><span class="s">最近 50 条</span></div>
      <el-table :data="rows" size="small" style="width: 100%">
        <el-table-column prop="createdAt" label="时间" width="150">
          <template #default="{ row }">{{ String(row.createdAt || '').replace('T', ' ').slice(0, 16) }}</template>
        </el-table-column>
        <el-table-column prop="marker" label="复核员" width="100" />
        <el-table-column label="裁决" width="86">
          <template #default="{ row }">
            <el-tag :type="row.verdict === '误报' ? 'danger' : row.verdict === '确认' ? 'success' : 'warning'" size="small">{{ row.verdict }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="word" label="规则 / 引擎" min-width="150" show-overflow-tooltip />
        <el-table-column prop="vsn" label="命中片段" min-width="220" show-overflow-tooltip />
        <el-table-column prop="mcontent" label="来源文案" min-width="220" show-overflow-tooltip />
        <el-table-column label="评测集" width="80">
          <template #default="{ row }">{{ row.inEvalSet ? '✓' : '' }}</template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import * as echarts from 'echarts';
import request from '@/utils/request';
import { useUserStore } from '@/store/modules/user';

const userStore = useUserStore();
const route = useRoute();
const router = useRouter();
const isRechecker = computed(() => (userStore.roles || []).includes('rechecker'));

const topRef = ref<HTMLElement>();
const weekRef = ref<HTMLElement>();
let charts: echarts.ECharts[] = [];

const data = ref<any>(null);
const kpis = computed(() => {
  const k = data.value?.kpi || {};
  const rate = k.fpRate == null ? 0 : k.fpRate;
  return [
    { label: '标注总量', value: k.total ?? 0, sub: '含待复核' },
    { label: '确认违规', value: k.conf ?? 0, sub: '引擎判对' },
    { label: '误报', value: k.fp ?? 0, sub: '引擎判错' },
    { label: '误报率', value: (rate * 100).toFixed(1) + '%', sub: '误报/(确认+误报)' },
    { label: '覆盖规则', value: k.rulesCovered ?? 0, sub: '被标注命中的规则数' },
  ];
});
const rows = computed(() => data.value?.rows || []);

function draw() {
  charts.forEach((c) => c.dispose());
  charts = [];
  const top = data.value?.top || [];
  if (topRef.value && top.length) {
    const ch = echarts.init(topRef.value);
    const words = top.map((t: any) => t.word).reverse();
    const fps = top.map((t: any) => t.fp).reverse();
    const rates = top.map((t: any) => t.fpRate).reverse();
    ch.setOption({
      grid: { left: 8, right: 46, top: 8, bottom: 8, containLabel: true },
      xAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed' } } },
      yAxis: { type: 'category', data: words, axisLabel: { width: 130, overflow: 'truncate' } },
      tooltip: {
        formatter: (p: any) => {
          const t = top[top.length - 1 - p.dataIndex];
          return `${t.word}<br/>误报 ${t.fp} / 标注 ${t.total} · 误报率 ${(t.fpRate * 100).toFixed(1)}%`;
        },
      },
      series: [{
        type: 'bar',
        data: fps.map((v: number, i: number) => ({
          value: v,
          itemStyle: { color: rates[i] > 0.3 ? '#e11d48' : rates[i] > 0.18 ? '#f59e0b' : '#22c55e', borderRadius: [0, 4, 4, 0] },
        })),
        barWidth: 14,
        label: { show: true, position: 'right', formatter: (p: any) => `${p.value} · ${(rates[p.dataIndex] * 100).toFixed(0)}%` },
      }],
    });
    charts.push(ch);
  }
  const weekly = data.value?.weekly || [];
  if (weekRef.value && weekly.length) {
    const ch = echarts.init(weekRef.value);
    ch.setOption({
      grid: { left: 8, right: 16, top: 24, bottom: 8, containLabel: true },
      xAxis: { type: 'category', data: weekly.map((w: any) => w.wk), axisLabel: { fontSize: 10, interval: 2 } },
      yAxis: { type: 'value', axisLabel: { formatter: (v: number) => (v * 100).toFixed(0) + '%' } },
      tooltip: { formatter: (p: any) => `${weekly[p.dataIndex].wk}<br/>误报率 ${(p.value * 100).toFixed(1)}%（${weekly[p.dataIndex].fp}/${weekly[p.dataIndex].total}）` },
      series: [{
        type: 'line',
        smooth: true,
        data: weekly.map((w: any) => w.rate),
        lineStyle: { width: 2.5 },
        areaStyle: { opacity: 0.12 },
        markLine: { silent: true, data: [{ yAxis: 0.2, label: { formatter: '警戒 20%', position: 'insideStartTop' } }], lineStyle: { type: 'dashed' } },
      }],
    });
    charts.push(ch);
  }
}

function cite(row: any) {
  const reason = `校准台引用：近 20 周该规则误报 ${row.fp} 次（误报率 ${(row.fpRate * 100).toFixed(0)}%，标注 ${row.total} 条），建议评估调整阈值、收窄词面或下线。`;
  router.push({ path: '/mine/workflow', query: { prefill: 'rule', pattern: row.word || '', ruleType: row.rtype || '', reason } });
}

onMounted(async () => {
  try {
    const res: any = await request({ url: '/business/calibration/overview', method: 'get' });
    data.value = res.data;
  } catch { data.value = null; }
  await nextTick();
  draw();
  addEventListener('resize', draw);
});
onBeforeUnmount(() => {
  removeEventListener('resize', draw);
  charts.forEach((c) => c.dispose());
});
</script>

<style scoped lang="scss">
.cal-page { padding: 16px 18px; display: flex; flex-direction: column; gap: 14px; }
.cal-head { display: flex; align-items: flex-end; justify-content: space-between; gap: 12px;
  h2 { margin: 0; font-size: 19px; }
  p { margin: 4px 0 0; font-size: 12px; opacity: 0.72; }
  .cal-basis { font-size: 11px; opacity: 0.6; white-space: nowrap; }
}
.cal-kpis { display: grid; grid-template-columns: repeat(5, 1fr); gap: 10px;
  .kpi { border: 1px solid var(--el-border-color-lighter); border-radius: 10px; padding: 10px 12px; background: var(--el-bg-color);
    b { display: block; font-size: 22px; line-height: 1.2; }
    span { font-size: 11.5px; opacity: 0.8; }
    em { display: block; font-style: normal; font-size: 10.5px; opacity: 0.55; margin-top: 2px; }
  }
}
.cal-charts { display: grid; grid-template-columns: 3fr 2fr; gap: 12px; }
.chart-card, .cal-table { border: 1px solid var(--el-border-color-lighter); border-radius: 10px; background: var(--el-bg-color); padding: 10px 12px; }
.cc-head { display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 6px;
  .t { font-size: 13px; font-weight: 600; }
  .s { font-size: 10.5px; opacity: 0.6; }
}
.cc-body.tall { height: 300px; }
@media (max-width: 1100px) { .cal-charts { grid-template-columns: 1fr; } .cal-kpis { grid-template-columns: repeat(3, 1fr); } }
</style>

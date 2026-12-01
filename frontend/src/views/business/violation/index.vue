<template>
  <div class="vt-page" v-loading="loading">
    <div class="vt-head">
      <div class="vt-stats">
        <div class="vt-stat"><b class="rose">{{ total }}</b><span>命中违规</span></div>
        <div class="vt-stat"><b class="hi">{{ highCount }}</b><span>高 / 严重</span></div>
        <div class="vt-stat"><b class="mid">{{ midCount }}</b><span>中</span></div>
        <div class="vt-stat"><b>{{ lowCount }}</b><span>低</span></div>
      </div>
    </div>

    <div class="vt-timeline">
      <div v-for="(g, gi) in groups" :key="g.day" class="vt-group">
        <div class="vt-day">{{ g.day }}</div>
        <div v-for="v in g.items" :key="v.violationId" class="vt-item">
          <span class="vt-dot" :style="{ background: sevColor(v.severity) }"></span>
          <div class="vt-body">
            <div class="vt-top">
              <span class="vt-snippet">{{ v.snippet || '（无片段）' }}</span>
              <span class="vt-sev" :style="{ color: sevColor(v.severity) }">{{ v.severity }}</span>
            </div>
            <div class="vt-meta">
              <span class="vt-algo">{{ v.type || '—' }}</span>
              <span class="vt-task">任务 #{{ v.taskId }}</span>
              <span class="vt-time">{{ (v.createdAt || '').slice(11, 16) }}</span>
            </div>
          </div>
        </div>
      </div>
      <div v-if="!total" class="vt-empty">暂无违规记录</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import request from '@/utils/request';

const loading = ref(false);
const violations = ref<any[]>([]);

const total = computed(() => violations.value.length);
const highCount = computed(() => violations.value.filter((v) => v.severity === '高' || v.severity === '严重').length);
const midCount = computed(() => violations.value.filter((v) => v.severity === '中').length);
const lowCount = computed(() => violations.value.filter((v) => v.severity === '低').length);

const groups = computed(() => {
  const sorted = [...violations.value].sort((a, b) => String(b.createdAt).localeCompare(String(a.createdAt)));
  const m: Record<string, any[]> = {};
  sorted.forEach((v) => {
    const day = (v.createdAt || '').slice(0, 10) || '未知日期';
    (m[day] = m[day] || []).push(v);
  });
  return Object.entries(m).map(([day, items]) => ({ day, items }));
});
const sevColor = (s: string) => (s === '高' || s === '严重' ? 'var(--rose)' : s === '中' ? 'var(--gold)' : 'var(--emerald, #34d399)');

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/violation/list', method: 'get', params: { pageNum: 1, pageSize: 999 } });
    violations.value = res.rows || [];
  } finally {
    loading.value = false;
  }
}
onMounted(load);
</script>

<style lang="scss" scoped>
.vt-page { display: flex; flex-direction: column; gap: 16px; }
.vt-stats { display: flex; flex-wrap: wrap; gap: 10px; }
.vt-stat { display: flex; align-items: baseline; gap: 6px; border: 1px solid var(--line-soft); background: var(--panel); border-radius: 10px; padding: 8px 14px; white-space: nowrap; }
.vt-stat b { font-size: 18px; color: var(--text); font-variant-numeric: tabular-nums; }
.vt-stat b.rose { color: var(--rose); }
.vt-stat b.hi { color: var(--rose); }
.vt-stat b.mid { color: var(--gold); }
.vt-stat span { font-size: 11.5px; color: var(--mut); }

.vt-timeline { display: flex; flex-direction: column; gap: 18px; }
.vt-day { font-size: 12px; color: var(--faint); letter-spacing: .04em; margin-bottom: 8px; }
.vt-item { display: flex; gap: 12px; position: relative; padding-left: 2px; }
.vt-item + .vt-item { margin-top: 12px; }
.vt-dot { width: 10px; height: 10px; border-radius: 50%; flex-shrink: 0; margin-top: 5px; box-shadow: 0 0 8px currentColor; }
.vt-body { flex: 1; min-width: 0; border: 1px solid var(--line-soft); background: var(--panel); border-radius: 10px; padding: 11px 14px; }
.vt-top { display: flex; align-items: flex-start; justify-content: space-between; gap: 12px; }
.vt-snippet { font-size: 14px; font-weight: 600; color: var(--text); line-height: 1.5; }
.vt-sev { font-size: 12px; font-weight: 700; flex-shrink: 0; }
.vt-meta { margin-top: 6px; display: flex; align-items: center; gap: 12px; font-size: 11.5px; color: var(--mut); }
.vt-algo { color: var(--accent-t); }
.vt-task { color: var(--faint); }
.vt-time { margin-left: auto; color: var(--faint); font-variant-numeric: tabular-nums; }
.vt-empty { text-align: center; color: var(--faint); padding: 40px 0; }
</style>

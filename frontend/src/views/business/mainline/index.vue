<template>
  <div class="ml-page" v-loading="loading">
    <div class="ml-head">
      <div>
        <div class="ml-title">跨角色主线监督</div>
        <div class="ml-sub">一条素材在 操作员 → 复核员 → 经理 之间的全链路流转与留痕（管理员视角）</div>
      </div>
      <el-select v-model="materialId" filterable placeholder="选择素材" style="width: 340px" @change="load">
        <el-option v-for="m in materials" :key="m.materialId" :label="'#' + m.materialId + ' ' + (m.content || '').slice(0, 24)" :value="m.materialId" />
      </el-select>
    </div>

    <el-card shadow="never" v-if="steps.length">
      <el-timeline>
        <el-timeline-item v-for="(s, i) in steps" :key="i" :timestamp="s.time" placement="top" :type="tone(s.stage)">
          <div class="ml-step">
            <span class="ml-stage" :class="cls(s.stage)">{{ s.stage }}</span>
            <span class="ml-role">{{ s.role }}</span>
            <b>{{ s.title }}</b>
            <div class="ml-detail">{{ s.detail }}</div>
          </div>
        </el-timeline-item>
      </el-timeline>
    </el-card>
    <el-empty v-else description="选择一条素材查看跨角色主线" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import request from '@/utils/request';

const loading = ref(false);
const materials = ref<any[]>([]);
const materialId = ref<any>(undefined);
const steps = ref<any[]>([]);

const tone = (s: string) => (s === '内容生产' ? 'primary' : s === '合规审查' ? 'warning' : s === '违规命中' ? 'danger' : s === '整改闭环' ? 'success' : 'info');
const cls = (s: string) => (s === '内容生产' ? 'op' : s === '合规审查' ? 'rc' : s === '违规命中' ? 'vi' : s === '整改闭环' ? 're' : 'tr');

async function loadMaterials() {
  const r = await request({ url: '/business/material/list', method: 'get', params: { pageNum: 1, pageSize: 999 } });
  materials.value = r.rows || [];
  if (!materialId.value && materials.value.length) materialId.value = materials.value[0].materialId;
}
async function load() {
  if (!materialId.value) return;
  loading.value = true;
  try {
    const r = await request({ url: '/business/stats/mainline', method: 'get', params: { materialId: materialId.value } });
    steps.value = (r.data && r.data.steps) || [];
  } finally {
    loading.value = false;
  }
}
onMounted(async () => {
  await loadMaterials();
  await load();
});
</script>

<style lang="scss" scoped>
.ml-page { display: flex; flex-direction: column; gap: 14px; }
.ml-head { display: flex; align-items: center; justify-content: space-between; gap: 16px; flex-wrap: wrap; }
.ml-title { font-size: 17px; font-weight: 800; color: var(--text); letter-spacing: .5px; }
.ml-sub { font-size: 12px; color: var(--faint); margin-top: 3px; }
.ml-step { display: flex; flex-direction: column; gap: 4px; }
.ml-step b { color: var(--text); font-size: 14px; }
.ml-stage { align-self: flex-start; font-size: 11px; font-weight: 700; padding: 2px 10px; border-radius: 10px; }
.ml-stage.op { background: var(--a10); color: var(--accent-t); }
.ml-stage.rc { background: var(--orange-bg); color: var(--orange); }
.ml-stage.vi { background: var(--rose-bg); color: var(--rose); }
.ml-stage.re { background: var(--emerald-bg); color: var(--emerald-t); }
.ml-stage.tr { background: var(--chip-bg); color: var(--mut); }
.ml-role { font-size: 11px; color: var(--faint); }
.ml-detail { font-size: 12.5px; color: var(--mut); line-height: 1.6; }
</style>
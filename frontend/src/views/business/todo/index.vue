<template>
  <div class="td" v-loading="loading">
    <div class="td-head">
      <div>
        <h1>我的待办</h1>
        <p>按当前角色聚合 · 点一项直接去对应页面处理</p>
      </div>
      <div class="today-line" :class="{ hot: todayCount > 0 }">
        <template v-if="todayCount > 0">今天还有 <b>{{ todayCount }}</b> 件事</template>
        <template v-else>今天没有紧急待办，保持</template>
        <span class="role-chip">{{ roleLabel }}</span>
      </div>
    </div>

    <div class="cols">
      <div class="col" data-c="overdue">
        <div class="c-head"><span>已逾期</span><b>{{ buckets.overdue.length }}</b></div>
        <div class="c-body">
          <div v-for="(it, i) in buckets.overdue" :key="'o' + i" class="item" :data-l="it.level" @click="go(it)">
            <div class="i-title">{{ it.title }}</div>
            <div class="i-meta"><span class="i-src">{{ it.source }}</span><span class="i-due">截止 {{ it.due || '无明确期限' }}</span></div>
            <span class="i-go">去处理 →</span>
          </div>
          <div v-if="!buckets.overdue.length" class="c-empty">没有逾期，很好</div>
        </div>
      </div>
      <div class="col" data-c="today">
        <div class="c-head"><span>今天</span><b>{{ buckets.today.length }}</b></div>
        <div class="c-body">
          <div v-for="(it, i) in buckets.today" :key="'t' + i" class="item" :data-l="it.level" @click="go(it)">
            <div class="i-title">{{ it.title }}</div>
            <div class="i-meta"><span class="i-src">{{ it.source }}</span><span class="i-due">截止 {{ it.due }}</span></div>
            <span class="i-go">去处理 →</span>
          </div>
          <div v-if="!buckets.today.length" class="c-empty">今天暂无到期事项</div>
        </div>
      </div>
      <div class="col" data-c="week">
        <div class="c-head"><span>本周及以后</span><b>{{ weekItems.length }}</b></div>
        <div class="c-body">
          <div v-for="(it, i) in weekItems" :key="'w' + i" class="item" :data-l="it.level" @click="go(it)">
            <div class="i-title">{{ it.title }}</div>
            <div class="i-meta"><span class="i-src">{{ it.source }}</span><span class="i-due">{{ it.due ? '截止 ' + it.due : '无明确期限' }}</span></div>
            <span class="i-go">去处理 →</span>
          </div>
          <div v-if="!weekItems.length" class="c-empty">暂无待办</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/utils/request';
import { compliancePath, materialBoardPath, safePush } from '@/utils/navigation';

const router = useRouter();
const loading = ref(false);
const role = ref('');
const todayCount = ref(0);
const buckets = ref<Record<string, any[]>>({ overdue: [], today: [], week: [], later: [] });
const weekItems = computed(() => [...(buckets.value.week || []), ...(buckets.value.later || [])]);
const roleLabel = computed(() => ({ admin: '系统管理员视角', operator: '内容操作员视角', manager: '运营经理视角', rechecker: '合规复核员视角' }[role.value] || role.value));

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/todo', method: 'get' });
    role.value = res.data?.role || '';
    todayCount.value = res.data?.todayCount || 0;
    buckets.value = res.data?.buckets || { overdue: [], today: [], week: [], later: [] };
  } finally {
    loading.value = false;
  }
}
function go(it: any) {
  if (!it.path) return;
  let target = compliancePath(router, it.path);
  if (target === '/liveOps/materials') target = materialBoardPath(router);
  safePush(router, target);
}
onMounted(load);
</script>

<style scoped>
.td { padding: 16px 18px 24px; color: var(--text); }
.td-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 14px; margin-bottom: 14px; flex-wrap: wrap; }
.td-head h1 { margin: 0 0 4px; font-size: 21px; }
.td-head p { margin: 0; font-size: 12px; color: var(--mut); }
.today-line { font-size: 14px; color: var(--sub); display: flex; align-items: center; gap: 10px; }
.today-line b { font-size: 24px; color: #b45309; margin: 0 2px; }
.today-line.hot b { color: #e11d48; }
.role-chip { font-size: 11px; padding: 3px 10px; border-radius: 999px; border: 1px solid var(--line); color: var(--mut); background: var(--input-bg); }

.cols { display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 12px; align-items: start; }
@media (max-width: 1100px) { .cols { grid-template-columns: 1fr; } }
.col { min-width: 0; border-radius: 12px; border: 1px solid var(--line-soft); background: var(--panel); padding: 12px; }
.c-head { display: flex; justify-content: space-between; font-size: 13.5px; font-weight: 700; margin-bottom: 9px; }
.c-head b { color: var(--faint); }
.col[data-c='overdue'] .c-head { color: #e11d48; }
.col[data-c='today'] .c-head { color: #b45309; }
.c-body { display: flex; flex-direction: column; gap: 8px; }
.item { position: relative; border-radius: 10px; border: 1px solid var(--line-soft); background: var(--panel2, var(--panel)); padding: 10px 12px; cursor: pointer; border-left: 3px solid #b45309; transition: transform .15s, box-shadow .15s; }
.item:hover { transform: translateY(2px); box-shadow: inset 0 2px 10px rgba(0,0,0,.1); }
.item[data-l='bad'] { border-left-color: #e11d48; }
.i-title { font-size: 12.5px; font-weight: 600; line-height: 1.5; }
.i-meta { display: flex; gap: 8px; margin: 5px 0 4px; font-size: 10.5px; color: var(--faint); flex-wrap: wrap; }
.i-src { padding: 1px 7px; border-radius: 999px; background: var(--input-bg); border: 1px solid var(--line-soft); color: var(--mut); }
.i-go { font-size: 10.5px; color: var(--accent-t, var(--accent)); }
.c-empty { text-align: center; padding: 26px 0; color: var(--faint); font-size: 12px; }
</style>
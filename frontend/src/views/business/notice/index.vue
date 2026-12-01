<template>
  <div class="nt" v-loading="loading">
    <div class="nt-head">
      <div>
        <h1>消息中心</h1>
        <p>系统 / 预警 / 审批按角色投递 · 点开即已读</p>
      </div>
      <div class="head-act">
        <span class="unread-chip" v-if="unread > 0">{{ unread }} 条未读</span>
        <el-button size="small" :disabled="unread === 0" @click="readAll">全部已读</el-button>
      </div>
    </div>

    <div class="nt-bar">
      <button v-for="t in tabs" :key="t" class="tab" :class="{ on: tab === t }" @click="tab = t">{{ t }}</button>
      <label class="only-unread"><input type="checkbox" v-model="unreadOnly" /> 只看未读</label>
    </div>

    <div class="list">
      <div v-for="n in filtered" :key="n.id" class="msg" :class="{ unread: !n.read }" @click="open(n)">
        <i class="dot" v-if="!n.read"></i>
        <div class="m-main">
          <div class="m-top">
            <i class="m-level" :data-l="n.level">{{ n.level }}</i>
            <i class="m-type" :data-t="n.type">{{ n.type }}</i>
            <span class="m-title">{{ n.title }}</span>
          </div>
          <div class="m-sub">{{ n.content }}</div>
        </div>
        <span class="m-time">{{ fmtTime(n.createdAt) }}</span>
      </div>
      <div v-if="!filtered.length" class="empty">没有匹配的消息</div>
    </div>

    <el-drawer v-model="detail.visible" :with-header="false" size="390px" class="nt-drawer" append-to-body>
      <div class="dw">
        <div class="dw-kind">{{ detail.type }} · {{ detail.level }}</div>
        <h3>{{ detail.title }}</h3>
        <p class="dw-sub">{{ fmtTime(detail.createdAt) }} 投递 · {{ detail.targetRole === 'all' ? '全员' : detail.targetRole }}</p>
        <div class="dw-content">{{ detail.content }}</div>
        <div class="dw-actions">
          <button v-if="detail.path" @click="goPath">去相关页面 →</button>
          <button @click="detail.visible = false">关闭</button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/utils/request';
import { useOverlayDismiss } from '@/utils/useOverlayDismiss';
import { ElMessage } from 'element-plus';
import { alertsBoardPath, firstRoute, materialBoardPath, safePush } from '@/utils/navigation';

const router = useRouter();
const loading = ref(false);
const list = ref<any[]>([]);
const unread = ref(0);
const tab = ref('全部');
const unreadOnly = ref(false);
const tabs = ['全部', '系统', '预警', '审批'];
const detail = reactive({ visible: false, id: 0, title: '', content: '', type: '', level: '', createdAt: '', targetRole: '', path: '' });
useOverlayDismiss(detail);

const filtered = computed(() => list.value.filter((n) =>
  (tab.value === '全部' || n.type === tab.value) && (!unreadOnly.value || !n.read)));

const fmtTime = (s: any) => String(s || '').slice(5, 16).replace('T', ' ');

function noticePath(n: any) {
  if (n.type === '预警') return alertsBoardPath(router);
  if (n.type === '审批') {
    if (String(n.title || '').includes('结算')) return firstRoute(router, ['/supply/settlement', '/mine/todo']);
    return materialBoardPath(router);
  }
  return '';
}

async function load() {
  loading.value = true;
  try {
    const res: any = await request({ url: '/business/notice', method: 'get' });
    list.value = res.data?.list || [];
    unread.value = res.data?.unread || 0;
  } finally {
    loading.value = false;
  }
}
async function open(n: any) {
  Object.assign(detail, {
    visible: true, id: n.id, title: n.title, content: n.content, type: n.type, level: n.level,
    createdAt: n.createdAt, targetRole: n.targetRole,
    path: noticePath(n)
  });
  if (!n.read) {
    await request({ url: `/business/notice/read/${n.id}`, method: 'post' });
    n.read = true;
    unread.value = Math.max(0, unread.value - 1);
  }
}
async function readAll() {
  const res: any = await request({ url: '/business/notice/readAll', method: 'post' });
  if (res.code === 200) {
    ElMessage.success(`已标记 ${res.data?.marked || 0} 条为已读`);
    await load();
  }
}
function goPath() {
  detail.visible = false;
  safePush(router, detail.path);
}
onMounted(load);
</script>

<style scoped>
.nt { padding: 16px 18px 24px; color: var(--text); }
.nt-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 14px; margin-bottom: 12px; flex-wrap: wrap; }
.nt-head h1 { margin: 0 0 4px; font-size: 21px; }
.nt-head p { margin: 0; font-size: 12px; color: var(--mut); }
.head-act { display: flex; align-items: center; gap: 10px; }
.unread-chip { font-size: 11.5px; padding: 3px 10px; border-radius: 999px; background: rgba(251,113,133,.14); color: #e11d48; font-weight: 600; }

.nt-bar { display: flex; gap: 8px; align-items: center; margin-bottom: 12px; flex-wrap: wrap; }
.tab { padding: 6px 15px; border-radius: 999px; border: 1px solid var(--line); background: var(--input-bg); color: var(--sub); font-size: 12.5px; cursor: pointer; }
.tab.on { border-color: var(--accent); color: var(--accent-t, var(--accent)); background: color-mix(in srgb, var(--accent) 10%, transparent); font-weight: 600; }
.only-unread { margin-left: auto; font-size: 12px; color: var(--mut); display: flex; gap: 6px; align-items: center; cursor: pointer; }

.list { display: flex; flex-direction: column; gap: 8px; }
.msg { position: relative; display: flex; gap: 12px; align-items: flex-start; border-radius: 11px; border: 1px solid var(--line-soft); background: var(--panel); padding: 11px 14px; cursor: pointer; transition: transform .15s, box-shadow .15s; }
.msg:hover { transform: translateY(2px); box-shadow: inset 0 2px 10px rgba(0,0,0,.1); }
.msg.unread { border-left: 3px solid var(--accent); }
.dot { position: absolute; top: 12px; right: 12px; width: 7px; height: 7px; border-radius: 50%; background: #e11d48; }
.m-main { flex: 1; min-width: 0; }
.m-top { display: flex; gap: 7px; align-items: center; flex-wrap: wrap; }
.m-level { font-style: normal; font-size: 10px; padding: 1px 7px; border-radius: 999px; background: rgba(148,163,184,.15); color: var(--sub); }
.m-level[data-l='重要'] { background: rgba(231,185,60,.18); color: #b45309; }
.m-level[data-l='紧急'] { background: rgba(251,113,133,.16); color: #e11d48; }
.m-type { font-style: normal; font-size: 10px; padding: 1px 7px; border-radius: 999px; background: var(--input-bg); border: 1px solid var(--line-soft); color: var(--mut); }
.m-type[data-t='预警'] { color: #b45309; }
.m-type[data-t='审批'] { color: var(--accent-t, var(--accent)); }
.m-title { font-size: 13px; font-weight: 600; }
.m-sub { margin-top: 4px; font-size: 11.5px; color: var(--mut); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.m-time { flex: 0 0 auto; font-size: 11px; color: var(--faint); padding-top: 2px; }
.empty { text-align: center; padding: 40px 0; color: var(--faint); font-size: 12.5px; }
</style>

<style>
.nt-drawer .dw { padding: 24px 22px; }
.nt-drawer .dw-kind { font-size: 10px; letter-spacing: .18em; color: var(--accent-t, var(--accent)); }
.nt-drawer .dw h3 { margin: 8px 0 6px; font-size: 19px; }
.nt-drawer .dw-sub { margin: 0 0 16px; font-size: 12px; color: var(--mut); }
.nt-drawer .dw-content { font-size: 13px; line-height: 1.9; color: var(--sub); border-top: 1px solid var(--line-soft); padding-top: 14px; }
.nt-drawer .dw-actions { display: flex; gap: 10px; margin-top: 20px; flex-wrap: wrap; }
.nt-drawer .dw-actions button { border: 1px solid var(--accent); background: color-mix(in srgb, var(--accent) 10%, transparent); color: var(--accent-t, var(--accent)); padding: 8px 14px; border-radius: 9px; font-size: 12.5px; cursor: pointer; }
</style>
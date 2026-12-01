<template>
  <Teleport to="body">
    <Transition name="gs-fade">
      <div v-if="visible" class="gs-mask" @click.self="close">
        <div class="gs-panel" role="dialog" aria-label="全站搜索">
          <div class="gs-input-row">
            <span class="gs-ico">⌕</span>
            <input
              ref="inputRef"
              v-model="keyword"
              class="gs-input"
              placeholder="搜索主播、商单、客户、素材、场地…"
              @input="onInput"
              @keydown.down.prevent="move(1)"
              @keydown.up.prevent="move(-1)"
              @keydown.enter.prevent="openActive"
              @keydown.esc.prevent="close"
            />
            <span class="gs-esc" @click="close">ESC</span>
          </div>

          <div class="gs-body">
            <template v-if="!keyword.trim()">
              <div class="gs-group-title">快捷导航</div>
              <div
                v-for="(it, i) in navItems"
                :key="it.path"
                class="gs-item"
                :class="{ active: i === active }"
                @mouseenter="active = i"
                @click="go(it.path)"
              >
                <span class="gs-item-title">{{ it.label }}</span>
                <span class="gs-item-sub">{{ it.path }}</span>
              </div>
              <div v-if="!navItems.length" class="gs-empty">暂无可访问的页面</div>
            </template>

            <template v-else>
              <div v-if="loading" class="gs-empty">搜索中…</div>
              <template v-else-if="flatItems.length">
                <template v-for="g in accessibleGroups" :key="g.type">
                  <div class="gs-group-title">{{ g.label }}</div>
                  <div
                    v-for="it in g.items"
                    :key="g.type + it.id"
                    class="gs-item"
                    :class="{ active: isActive(g.type, it.id) }"
                    @mouseenter="active = activeIndex(g.type, it.id)"
                    @click="openResult(g.type, it.id, it.title)"
                  >
                    <span class="gs-item-title">{{ it.title }}</span>
                    <span class="gs-item-sub">{{ it.sub }}</span>
                  </div>
                </template>
              </template>
              <div v-else class="gs-empty">没有找到「{{ keyword }}」相关结果</div>
            </template>
          </div>

          <div class="gs-foot">
            <span>↑↓ 选择</span>
            <span>Enter 打开</span>
            <span>Esc 关闭</span>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
import { hasRoute } from '@/utils/navigation';

interface SearchItem { id: number; title: string; sub: string }
interface SearchGroup { type: string; label: string; items: SearchItem[] }

interface NavItem { label: string; path: string }

const router = useRouter();
const visible = ref(false);
const keyword = ref('');
const loading = ref(false);
const groups = ref<SearchGroup[]>([]);
const active = ref(0);
const inputRef = ref<HTMLInputElement>();

const ROUTE_CANDIDATES: Record<string, string[]> = {
  anchor: ['/talent/anchors', '/operationManage/anchor', '/anchor'],
  order: ['/operationManage/order', '/order'],
  client: ['/operationManage/client', '/client'],
  material: ['/liveOps/materials', '/operationManage/materialRo', '/complianceCenter/workbench', '/operationManage/material', '/material'],
  studio: ['/liveOps/studio', '/studio'],
  rectify: ['/complianceCenter/rectify', '/rectify']
};

const NAV_DEFS: NavItem[] = [
  { label: '工作台', path: '/cockpit' },
  { label: '直播作战室', path: '/liveOps/room' },
  { label: '场次复盘', path: '/liveOps/review' },
  { label: '预警中心', path: '/liveOps/alerts' },
  { label: '主播中心', path: '/talent/anchors' },
  { label: '主播成长', path: '/talent/growth' },
  { label: '绩效排行榜', path: '/talent/rank' },
  { label: '内容素材', path: '/liveOps/materials' },
  { label: '选品中心', path: '/supply/selection' },
  { label: '结算中心', path: '/supply/settlement' },
  { label: '商单看板', path: '/operationManage/order' },
  { label: '客户/品牌方', path: '/operationManage/client' },
  { label: '直播排期', path: '/liveOps/schedule' },
  { label: '直播场地', path: '/liveOps/studio' },
  { label: '合规驾驶舱', path: '/complianceCenter/cockpit' },
  { label: '审查工作台', path: '/complianceCenter/workbench' },
  { label: '报告看板', path: '/complianceCenter/dashboard' },
  { label: '整改任务', path: '/complianceCenter/rectify' },
  { label: '法规条款库', path: '/complianceCenter/lawClause' },
  { label: '我的待办', path: '/mine/todo' },
  { label: '消息中心', path: '/mine/notice' },
  { label: '主线监督', path: '/govern/mainline' },
  { label: '操作审计', path: '/govern/audit' }
];

function pickPath(candidates: string[]) {
  for (const p of candidates) {
    if (hasRoute(router, p)) return p;
  }
  return '';
}

const navItems = computed<NavItem[]>(() =>
  NAV_DEFS.map((n) => ({ ...n, path: pickPath([n.path]) })).filter((n) => n.path)
);

const accessibleGroups = computed<SearchGroup[]>(() =>
  groups.value
    .map((g) => ({ ...g, items: g.items.filter(() => !!pickPath(ROUTE_CANDIDATES[g.type] || [])) }))
    .filter((g) => g.items.length > 0)
);

const flatItems = computed(() => {
  const out: { type: string; id: number; title: string }[] = [];
  accessibleGroups.value.forEach((g) => g.items.forEach((it) => out.push({ type: g.type, id: it.id, title: it.title })));
  return out;
});

function isActive(type: string, id: number) {
  const cur = flatItems.value[active.value];
  return !!cur && cur.type === type && cur.id === id;
}
function activeIndex(type: string, id: number) {
  return flatItems.value.findIndex((i) => i.type === type && i.id === id);
}

let timer: ReturnType<typeof setTimeout> | null = null;
let seq = 0;

function onInput() {
  active.value = 0;
  if (timer) clearTimeout(timer);
  const kw = keyword.value.trim();
  if (!kw) {
    groups.value = [];
    loading.value = false;
    return;
  }
  loading.value = true;
  timer = setTimeout(() => search(kw), 260);
}

async function search(kw: string) {
  const my = ++seq;
  try {
    const res: any = await request({ url: '/business/stats/search', method: 'get', params: { keyword: kw } });
    if (my !== seq) return;
    groups.value = res.data?.groups || [];
    active.value = 0;
  } catch (e: any) {
    if (my === seq) {
      groups.value = [];
      ElMessage.error(e?.msg || '搜索失败');
    }
  } finally {
    if (my === seq) loading.value = false;
  }
}

function move(step: number) {
  const total = keyword.value.trim() ? flatItems.value.length : navItems.value.length;
  if (!total) return;
  active.value = (active.value + step + total) % total;
}

function openActive() {
  if (!keyword.value.trim()) {
    const it = navItems.value[active.value];
    if (it) go(it.path);
    return;
  }
  const cur = flatItems.value[active.value];
  if (cur) openResult(cur.type, cur.id, cur.title);
}

function go(path: string) {
  visible.value = false;
  router.push(path);
}

function openResult(type: string, id: number, title: string) {
  const target = pickPath(ROUTE_CANDIDATES[type] || []);
  if (target) {
    visible.value = false;
    router.push(target);
  } else {
    ElMessage.info(`当前角色没有「${title}」所在模块的访问权限`);
  }
}

function open() {
  visible.value = true;
  keyword.value = '';
  groups.value = [];
  active.value = 0;
  nextTick(() => inputRef.value?.focus());
}

function close() {
  visible.value = false;
}

function onKeydown(e: KeyboardEvent) {
  // Ctrl+K 在部分浏览器被地址栏占用，补充 Ctrl+/ 作为稳定入口
  const hot = (e.ctrlKey || e.metaKey) && (e.key === '/' || e.key.toLowerCase() === 'k');
  if (hot) {
    e.preventDefault();
    visible.value ? close() : open();
  }
}

onMounted(() => {
  window.addEventListener('keydown', onKeydown);
  window.addEventListener('open-global-search', open);
});

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown);
  window.removeEventListener('open-global-search', open);
});
</script>

<style lang="scss" scoped>
.gs-mask {
  position: fixed;
  inset: 0;
  z-index: 3000;
  background: rgba(2, 6, 23, 0.55);
  backdrop-filter: blur(3px);
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding-top: 16vh;
}

.gs-panel {
  width: 580px;
  max-width: calc(100vw - 40px);
  max-height: 68vh;
  display: flex;
  flex-direction: column;
  border-radius: 14px;
  border: 1px solid var(--line);
  background: var(--panel);
  box-shadow: 0 24px 80px rgba(0, 0, 0, 0.45);
  overflow: hidden;
}

.gs-input-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 16px;
  border-bottom: 1px solid var(--line-soft);
}
.gs-ico { font-size: 18px; color: var(--accent-t); }
.gs-input {
  flex: 1;
  border: none;
  outline: none;
  background: transparent;
  color: var(--text);
  font-size: 15px;
}
.gs-input::placeholder { color: var(--faint); }
.gs-esc {
  font-size: 11px;
  color: var(--faint);
  border: 1px solid var(--line-soft);
  border-radius: 4px;
  padding: 2px 6px;
  cursor: pointer;
}

.gs-body { overflow-y: auto; padding: 8px 0 10px; }

.gs-group-title {
  font-size: 11px;
  color: var(--faint);
  padding: 8px 18px 4px;
  letter-spacing: 0.5px;
}

.gs-item {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 16px;
  padding: 9px 18px;
  cursor: pointer;
}
.gs-item.active { background: var(--a10, rgba(34, 211, 238, 0.1)); }
.gs-item-title { color: var(--text); font-size: 13.5px; }
.gs-item-sub {
  color: var(--faint);
  font-size: 11.5px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 60%;
}

.gs-empty { padding: 26px 18px; text-align: center; color: var(--faint); font-size: 12.5px; }

.gs-foot {
  display: flex;
  gap: 16px;
  padding: 8px 16px;
  border-top: 1px solid var(--line-soft);
  color: var(--faint);
  font-size: 11px;
}

.gs-fade-enter-active,
.gs-fade-leave-active { transition: opacity 0.16s ease; }
.gs-fade-enter-from,
.gs-fade-leave-to { opacity: 0; }
</style>

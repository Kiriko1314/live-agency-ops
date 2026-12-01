<template>
  <div v-if="tour" ref="panelRef" class="gt-panel" :class="{ min: mini }">
    <div class="gt-head" @click="mini = !mini">
      <span class="gt-dot"></span>
      <b>任务动线 · {{ tour.name }}</b>
      <span class="gt-cnt">{{ selIdx + 1 }}/{{ total }}</span>
      <button class="gt-mini" title="折叠/展开">{{ mini ? '▸' : '▾' }}</button>
      <button class="gt-x" title="关闭动线（Esc）" @click.stop="emit('close')">✕</button>
    </div>
    <template v-if="!mini">
      <div class="gt-cur">
        <div class="gt-title">{{ cur.title }}</div>
        <p class="gt-script">{{ cur.script }}</p>
        <div v-if="atCur" class="gt-here"><span class="gt-here-dot"></span>当前所在页面</div>
        <div v-else-if="!curOpenable" class="gt-warn">当前角色没有该页面的访问权限</div>
        <div class="gt-nav">
          <button :disabled="selIdx === 0" @click="selIdx--">上一步</button>
          <button :disabled="selIdx >= total - 1" @click="selIdx++">下一步</button>
          <button class="gt-jump" :disabled="!canJump" :title="canJump ? '' : atCur ? '已经在这个页面了' : '当前角色进不去这个页面'" @click="jump">前往该页</button>
        </div>
      </div>
      <ol class="gt-list">
        <li
          v-for="(s, i) in tour.steps"
          :key="s.path + i"
          :class="{ on: i === selIdx, here: i === routeIdx, visited: i < routeIdx, off: !isOpenable(i) }"
          :title="isOpenable(i) ? '看这一步的任务说明；要过去再点「前往该页」' : '当前角色无该页面权限'"
          @click="selIdx = i"
        >
          <span class="gt-idx">{{ i + 1 }}</span>
          <span class="gt-li-t">{{ s.title }}</span>
          <span v-if="i === routeIdx" class="gt-badge">在此</span>
        </li>
      </ol>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { useRouter } from 'vue-router';
import { canOpen, safePush } from '@/utils/navigation';
import { useClickOutside, useEscDismiss } from '@/utils/useOverlayDismiss';
import { TOURS } from '@/utils/presenterTour';

const props = defineProps<{ variant: string; path: string }>();
const emit = defineEmits<{ (e: 'close'): void }>();
const router = useRouter();
const panelRef = ref<HTMLElement | null>(null);
const mini = ref(false);

// 点面板外的空白只折叠，不关闭：要边看说明边操作页面，误点不能把说明弄丢。
useClickOutside(panelRef, () => {
  if (!mini.value) mini.value = true;
});
// Esc / ✕ 才是真退出。
useEscDismiss(() => emit('close'));

const tour = computed(() => TOURS[props.variant] || null);
const total = computed(() => (tour.value ? tour.value.steps.length : 0));
/** 当前路由落在动线的第几步；不在动线里为 -1 */
const routeIdx = computed(() => (tour.value ? tour.value.steps.findIndex((s) => s.path === props.path) : -1));

/**
 * 选中步骤与「实际所在页」是两件事：先看下一步讲稿，再决定要不要过去。
 * 路由变化时跟着走；路由落到动线之外时保持原选中，别把预览中的讲稿冲掉。
 */
const selIdx = ref(routeIdx.value >= 0 ? routeIdx.value : 0);
const isOpenable = (i: number) => canOpen(router, tour.value?.steps[i]?.path);
const curOpenable = computed(() => isOpenable(selIdx.value));
const atCur = computed(() => total.value > 0 && selIdx.value === routeIdx.value);
const canJump = computed(() => total.value > 0 && !atCur.value && curOpenable.value);
const cur = computed(() => (tour.value ? tour.value.steps[selIdx.value] : null) || { title: '', script: '' });

function syncFromRoute() {
  if (routeIdx.value >= 0) selIdx.value = routeIdx.value;
}
// 路由变化时（点了「前往该页」或走菜单）重新对齐选中项；
// 落到动线之外时保持原选中，别把正在预览的讲稿冲掉。
watch(() => props.path, syncFromRoute, { immediate: true });

function jump() {
  if (!canJump.value) return;
  safePush(router, tour.value?.steps[selIdx.value].path);
}
</script>

<style scoped>
.gt-panel { position: fixed; right: 18px; bottom: 18px; z-index: 2400; width: 262px; border-radius: 12px; background: var(--panel, #111826); border: 1px solid var(--line-soft, rgba(148,163,184,.25)); box-shadow: 0 14px 40px rgba(2,8,20,.45); color: var(--text, #e6edf7); font-size: 12px; overflow: hidden; }
.gt-head { display: flex; align-items: center; gap: 8px; padding: 10px 12px; cursor: pointer; background: var(--ph-bg, rgba(148,163,184,.08)); border-bottom: 1px solid var(--line-soft, rgba(148,163,184,.2)); }
.gt-head b { font-size: 12.5px; flex: 1; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.gt-dot { width: 8px; height: 8px; border-radius: 50%; background: var(--gold, #e7b93c); box-shadow: 0 0 8px var(--gold, #e7b93c); flex: none; }
.gt-cnt { color: var(--muted, #93a4bb); font-variant-numeric: tabular-nums; }
.gt-mini { background: none; border: none; color: var(--muted, #93a4bb); cursor: pointer; flex: none; }
.gt-x { background: none; border: none; color: var(--muted, #93a4bb); cursor: pointer; font-size: 11px; line-height: 1; padding: 2px 3px; border-radius: 5px; flex: none; }
.gt-x:hover { color: var(--text, #e6edf7); background: rgba(148,163,184,.18); }
.gt-cur { padding: 10px 12px 8px; }
.gt-title { font-weight: 700; margin-bottom: 4px; }
.gt-script { margin: 0 0 8px; line-height: 1.55; color: var(--muted, #a9b8cc); }
.gt-here { display: flex; align-items: center; gap: 5px; margin: -2px 0 8px; color: var(--emerald, #34d399); font-size: 11px; }
.gt-here-dot { width: 6px; height: 6px; border-radius: 50%; background: var(--emerald, #34d399); }
.gt-warn { margin: -2px 0 8px; color: var(--gold, #e7b93c); font-size: 11px; }
.gt-nav { display: flex; gap: 6px; }
.gt-nav button { flex: 1; padding: 5px 0; border-radius: 7px; border: 1px solid var(--line-soft, rgba(148,163,184,.25)); background: transparent; color: inherit; cursor: pointer; font-size: 11.5px; }
.gt-nav button:disabled { opacity: .4; cursor: default; }
.gt-nav .gt-jump { background: var(--acc-grad, linear-gradient(135deg,#22d3ee,#8b5cf6)); color: #fff; border: none; }
.gt-nav .gt-jump:disabled { opacity: .35; background: var(--muted, #93a4bb); }
.gt-list { list-style: none; margin: 0; padding: 6px 8px 10px; max-height: 168px; overflow: auto; }
.gt-list li { display: flex; align-items: center; gap: 8px; padding: 5px 8px; border-radius: 7px; cursor: pointer; color: var(--muted, #93a4bb); }
.gt-list li:hover { background: rgba(148,163,184,.1); }
.gt-list li.on { color: var(--text, #e6edf7); background: rgba(148,163,184,.14); font-weight: 700; }
.gt-list li.visited .gt-idx { color: var(--emerald, #34d399); border-color: var(--emerald, #34d399); }
.gt-list li.off { opacity: .45; cursor: default; }
.gt-list li.off:hover { background: none; }
.gt-li-t { flex: 1; min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.gt-badge { flex: none; font-size: 10px; line-height: 1.5; padding: 0 5px; border-radius: 4px; color: var(--emerald, #34d399); border: 1px solid var(--emerald, #34d399); font-weight: 400; }
.gt-idx { width: 18px; height: 18px; flex: none; border-radius: 50%; border: 1px solid currentColor; display: grid; place-items: center; font-size: 10px; }
.gt-panel.min { width: 258px; }
.gt-panel.min .gt-head { border-bottom: none; }
</style>

import { onBeforeUnmount, onMounted, type Ref } from 'vue';

/**
 * 点击抽屉/弹层的遮罩空白处关闭。
 * 用法：const dlg = reactive({ visible: false, ... }); useOverlayDismiss(dlg);
 * 说明：Element Plus 的 Drawer 默认不响应遮罩点击，这里在捕获阶段统一处理，
 *      点抽屉内部不会触发，点遮罩（.el-overlay）才关闭。
 */
export function useOverlayDismiss(target: { visible: boolean }) {
  const onDown = (e: MouseEvent) => {
    if (!target.visible) return;
    const el = e.target as HTMLElement | null;
    if (el && el.classList && el.classList.contains('el-overlay')) {
      target.visible = false;
    }
  };
  onMounted(() => window.addEventListener('mousedown', onDown, true));
  onBeforeUnmount(() => window.removeEventListener('mousedown', onDown, true));
}

/**
 * 点击某个浮层「外部」时回调。给没有遮罩的常驻小面板用（如右下角任务动线）。
 * 与 useOverlayDismiss 的区别：那边靠 .el-overlay 遮罩判定，这里靠元素包含关系判定，
 * 所以不会挡住页面操作——面板留在原地，页面照常点。
 * 用捕获阶段的 mousedown：早于页面自身的 click 生效，但不吞掉那次 click。
 */
export function useClickOutside(root: Ref<HTMLElement | null>, onOutside: () => void) {
  const onDown = (e: MouseEvent) => {
    const el = root.value;
    if (!el) return;
    const t = e.target as Node | null;
    if (t && el.contains(t)) return;
    onOutside();
  };
  onMounted(() => window.addEventListener('mousedown', onDown, true));
  onBeforeUnmount(() => window.removeEventListener('mousedown', onDown, true));
}

/**
 * 按 Esc 关闭。带模态保护：页面上只要开着**真正可见的** Element Plus 弹窗/抽屉，
 * Esc 就归那个模态，不抢常驻面板的键。
 * 注意不能用 `querySelector('.el-overlay')` 判断——EP 会把关掉的 overlay
 * 以 display:none 常驻在 DOM 里（实测工作台同时挂着 4 个空壳），那样 Esc 永远被吞。
 */
export function useEscDismiss(onEsc: () => void, enabled: () => boolean = () => true) {
  const hasVisibleModal = () =>
    Array.from(document.querySelectorAll<HTMLElement>('.el-overlay')).some(
      (n) => getComputedStyle(n).display !== 'none' && n.getBoundingClientRect().height > 0
    );
  const onKey = (e: KeyboardEvent) => {
    if (e.key !== 'Escape' || !enabled()) return;
    if (hasVisibleModal()) return;
    onEsc();
  };
  onMounted(() => window.addEventListener('keydown', onKey));
  onBeforeUnmount(() => window.removeEventListener('keydown', onKey));
}

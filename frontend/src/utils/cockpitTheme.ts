/* 驾驶舱主题系统：5 套渐变主题 + 圆形扩散切换 + 持久化
   移植自原型 js/app.js 的 boom 扩散方案（不依赖 View Transitions，隐藏页签也稳） */

export interface CockpitTheme {
  name: string;
  desc: string;
  dots: string[];
  grad: string;
  dark: boolean;
}

export const COCKPIT_THEMES: Record<string, CockpitTheme> = {
  cyan: { name: '海军青', desc: '青→蓝→紫', dots: ['#22d3ee', '#3b82f6', '#8b5cf6'], grad: 'linear-gradient(135deg,#22d3ee,#3b82f6 52%,#8b5cf6)', dark: true },
  forest: { name: '深林翡翠', desc: '青→翠→黄绿', dots: ['#14b8a6', '#10b981', '#84cc16'], grad: 'linear-gradient(135deg,#14b8a6,#10b981 52%,#84cc16)', dark: true },
  eva01: { name: '初号机', desc: '紫→荧光绿', dots: ['#a855f7', '#7c3aed', '#4ade80'], grad: 'linear-gradient(135deg,#a855f7,#7c3aed 48%,#4ade80)', dark: true },
  eva02: { name: '二号机', desc: '红→橙→黄', dots: ['#e4002b', '#ff7f27', '#ffd166'], grad: 'linear-gradient(135deg,#e4002b,#ff7f27 52%,#ffd166)', dark: true },
  eva00: { name: '零号机', desc: '白→蓝', dots: ['#1d446c', '#2563eb', '#60a5fa'], grad: 'linear-gradient(135deg,#1d446c,#2563eb 50%,#60a5fa)', dark: false }
};

const STORAGE_KEY = 'grad_theme';
/** 浏览器级：最近一次使用（登录页回落到它，新窗口也有“上次的样子”） */
const LAST_KEY = 'grad_theme:last';
const DARK_KEY = 'useDarkKey';
const LAST_DARK_KEY = 'useDarkKey:last';
/** 浏览器级：按账号记住偏好（登录后套用，不影响其它账号） */
const USER_PREFIX = 'grad_theme:user:';
const USER_DARK_PREFIX = 'useDarkKey:user:';

/** 当前登录账号（由 user store 在拿到用户信息后设置），用于切主题时落盘到账号名下 */
let themeOwner = '';

export function setThemeOwner(name?: string) {
  themeOwner = name || '';
}

/** 登录/刷新拿到用户信息后调用：有该账号偏好就套用，没有则把当前主题记到该账号名下 */
export function applyUserTheme(name?: string) {
  const n = name || themeOwner;
  if (!n) return;
  const saved = localStorage.getItem(USER_PREFIX + n);
  const k = saved && COCKPIT_THEMES[saved] ? saved : currentCockpitTheme();
  applyCockpitTheme(k, n);
}

export function currentCockpitTheme(): string {
  const k = sessionStorage.getItem(STORAGE_KEY) || localStorage.getItem(LAST_KEY) || 'cyan';
  return COCKPIT_THEMES[k] ? k : 'cyan';
}

export function applyCockpitTheme(k: string, owner?: string) {
  const t = COCKPIT_THEMES[k] || COCKPIT_THEMES.cyan;
  const html = document.documentElement;
  html.setAttribute('data-theme', k);
  html.classList.toggle('dark', t.dark);
  sessionStorage.setItem(STORAGE_KEY, k);
  // 与若依 useDark 的 storageKey 对齐，避免设置抽屉把主题覆盖回浅色
  sessionStorage.setItem(DARK_KEY, t.dark ? 'dark' : 'light');
  // 浏览器级记忆：最近使用 + 当前账号偏好
  localStorage.setItem(LAST_KEY, k);
  localStorage.setItem(LAST_DARK_KEY, t.dark ? 'dark' : 'light');
  const name = owner || themeOwner;
  if (name) {
    localStorage.setItem(USER_PREFIX + name, k);
    localStorage.setItem(USER_DARK_PREFIX + name, t.dark ? 'dark' : 'light');
  }
  window.dispatchEvent(new CustomEvent('cockpit-theme', { detail: k }));
}

/* 圆形扩散切换：从点击坐标扩出新主题渐变，中途换肤，再淡出移除 */
export function switchCockpitTheme(k: string, ox?: number, oy?: number, done?: () => void) {
  if (!COCKPIT_THEMES[k]) return;
  if (k === currentCockpitTheme()) {
    done && done();
    return;
  }
  const R = Math.hypot(window.innerWidth, window.innerHeight);
  const cx = ox !== undefined ? ox : window.innerWidth / 2;
  const cy = oy !== undefined ? oy : window.innerHeight / 2;
  const boom = document.createElement('div');
  boom.className = 'cockpit-boom';
  boom.style.cssText = `left:${cx}px;top:${cy}px;width:${2 * R}px;height:${2 * R}px;background:${COCKPIT_THEMES[k].grad}`;
  document.body.appendChild(boom);
  const start = () => {
    boom.style.transition = 'transform .45s cubic-bezier(.4,0,.2,1)';
    boom.style.transform = 'translate(-50%,-50%) scale(1)';
  };
  // 隐藏页签 rAF 停摆，故换肤用固定计时驱动，动画仅作装饰
  if (document.visibilityState === 'visible' && typeof requestAnimationFrame === 'function') {
    requestAnimationFrame(() => requestAnimationFrame(start));
  } else {
    start();
  }
  setTimeout(() => applyCockpitTheme(k), 200);
  setTimeout(() => done && done(), 380);
  setTimeout(() => {
    boom.style.transition = 'opacity .32s ease';
    boom.style.opacity = '0';
  }, 480);
  setTimeout(() => boom.remove(), 820);
}

import { createApp } from 'vue';
// global css
import 'virtual:uno.css';
import 'element-plus/theme-chalk/dark/css-vars.css';
import '@/assets/styles/index.scss';
import '@/assets/styles/theme.css';
import '@/assets/styles/cockpit.scss';
import '@/assets/styles/biz-page.scss';

// 一次性迁移：旧版把窗口级偏好存在 localStorage，现改为 sessionStorage（按窗口隔离）。
// 界面偏好搬过去以保留用户已选主题/侧栏状态；旧登录凭证与记住密码直接清掉，避免残留串号。
const LEGACY_UI_KEYS = ['grad_theme', 'useDarkKey', 'sidebarStatus', 'language', 'size', 'layout-setting'];
const LEGACY_AUTH_KEYS = ['Admin-Token', 'lastLoginRole', 'username', 'password', 'rememberMe', 'tenantId'];
for (const k of LEGACY_UI_KEYS) {
  const v = localStorage.getItem(k);
  if (v !== null) {
    if (sessionStorage.getItem(k) === null) sessionStorage.setItem(k, v);
    localStorage.removeItem(k);
  }
}
for (const k of LEGACY_AUTH_KEYS) localStorage.removeItem(k);

// 设计系统主题方案：默认海军青深色（与 useDark 的 storageKey 对齐，避免登录后抽屉覆盖回浅色）
// 用 sessionStorage：主题按窗口隔离，多窗口演示不同角色时配色互不覆盖
if (!sessionStorage.getItem('useDarkKey')) {
  sessionStorage.setItem('useDarkKey', 'dark');
}

// App、router、store
import App from './App.vue';
import store from './store';
import router from './router';

// 自定义指令
import directive from './directive';

// 注册插件
import plugins from './plugins/index'; // plugins

// 高亮组件
// import 'highlight.js/styles/a11y-light.css';
import 'highlight.js/styles/atom-one-dark.css';
import 'highlight.js/lib/common';
import HighLight from '@highlightjs/vue-plugin';

// svg图标
import 'virtual:svg-icons-register';
import ElementIcons from '@/plugins/svgicon';

// permission control
import './permission';

// 国际化
import i18n from '@/lang/index';

// vxeTable
import VXETable from 'vxe-table';
import 'vxe-table/lib/style.css';
VXETable.setConfig({
  zIndex: 999999
});

// 修改 el-dialog 默认点击遮照为不关闭
import { ElDialog } from 'element-plus';
ElDialog.props.closeOnClickModal.default = false;

const app = createApp(App);

app.use(HighLight);
app.use(ElementIcons);
app.use(router);
app.use(store);
app.use(i18n);
app.use(VXETable);
app.use(plugins);
// 自定义指令
directive(app);

app.mount('#app');

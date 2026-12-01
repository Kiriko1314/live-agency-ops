<template>
  <div :class="classObj" class="app-wrapper" :style="{ '--current-color': theme }">
    <div v-if="device === 'mobile' && sidebar.opened" class="drawer-bg" @click="handleClickOutside" />
    <side-bar v-if="!sidebar.hide" class="sidebar-container" />
    <div :class="{ hasTagsView: needTagsView, sidebarHide: sidebar.hide }" class="main-container">
      <!-- <el-scrollbar>
        <div :class="{ 'fixed-header': fixedHeader }">
          <navbar ref="navbarRef" @setLayout="setLayout" />
          <tags-view v-if="needTagsView" />
        </div>
        <app-main />
        <settings ref="settingRef" />
      </el-scrollbar> -->
      <div :class="{ 'fixed-header': fixedHeader }">
        <navbar ref="navbarRef" @set-layout="setLayout" />
        <tags-view v-if="needTagsView" />
      </div>
      <app-main />
      <settings ref="settingRef" />
      <guide-tour v-if="tourShow" :variant="tourVariant" :path="route.path" @close="closeTour" />
    </div>
    <GlobalSearch />
  </div>
</template>

<script setup lang="ts">
import SideBar from './components/Sidebar/index.vue';
import GlobalSearch from './components/GlobalSearch.vue';
import GuideTour from './components/GuideTour.vue';
import { AppMain, Navbar, Settings, TagsView } from './components';
import { useAppStore } from '@/store/modules/app';
import { useSettingsStore } from '@/store/modules/settings';
import { useUserStore } from '@/store/modules/user';
import { NavTypeEnum } from '@/enums/NavTypeEnum';
import { initWebSocket } from '@/utils/websocket';
import { initSSE } from '@/utils/sse';
import { ElNotification } from 'element-plus';
import { useRoute } from 'vue-router';
import { TOURS, tourOn, setTour } from '@/utils/presenterTour';

const route = useRoute();
// 任务动线：角色→动线变体；顶栏「动线」按钮切换，开关状态记在 sessionStorage（每窗口独立）
const tourVariant = computed(() => {
  const rs = useUserStore().roles || [];
  if (rs.includes('operator')) return 'operator';
  if (rs.includes('manager')) return 'manager';
  if (rs.includes('rechecker')) return 'rechecker';
  if (rs.includes('admin') || rs.includes('superadmin')) return 'admin';
  return 'manager';
});
const tourShow = ref(tourOn() && !!TOURS[tourVariant.value]);
const onTourToggle = () => {
  tourShow.value = !tourShow.value;
  setTour(tourShow.value);
};
// 面板内 ✕ / Esc 退出：走同一个开关，保证顶栏「动线」按钮的状态和 sessionStorage 一致
const closeTour = () => {
  tourShow.value = false;
  setTour(false);
};
onMounted(() => window.addEventListener('toggle-demo-tour', onTourToggle));
onBeforeUnmount(() => window.removeEventListener('toggle-demo-tour', onTourToggle));

const settingsStore = useSettingsStore();
const theme = computed(() => settingsStore.theme);
const sidebar = computed(() => useAppStore().sidebar);
const device = computed(() => useAppStore().device);
const needTagsView = computed(() => settingsStore.tagsView);
const fixedHeader = computed(() => settingsStore.fixedHeader);
const layout = computed(() => settingsStore.navType);

// 根据布局模式判断是否显示侧边栏
const showSidebar = computed(() => {
  if (sidebar.value.hide) return false;
  return layout.value === NavTypeEnum.LEFT || layout.value === NavTypeEnum.MIX;
});

const classObj = computed(() => ({
  hideSidebar: !sidebar.value.opened,
  openSidebar: sidebar.value.opened,
  withoutAnimation: sidebar.value.withoutAnimation,
  mobile: device.value === 'mobile'
}));

const { width } = useWindowSize();
const WIDTH = 992; // refer to Bootstrap's responsive design

watchEffect(() => {
  if (device.value === 'mobile') {
    useAppStore().closeSideBar({ withoutAnimation: false });
  }
  if (width.value - 1 < WIDTH) {
    useAppStore().toggleDevice('mobile');
    useAppStore().closeSideBar({ withoutAnimation: true });
  } else {
    useAppStore().toggleDevice('desktop');
  }
});

const navbarRef = ref<InstanceType<typeof Navbar>>();
const settingRef = ref<InstanceType<typeof Settings>>();

onMounted(() => {
  nextTick(() => {
    navbarRef.value?.initTenantList();
  });
});

onMounted(() => {
  const protocol = window.location.protocol === 'https:' ? 'wss://' : 'ws://';
  initWebSocket(protocol + window.location.host + import.meta.env.VITE_APP_BASE_API + '/resource/websocket');
});

onMounted(() => {
  initSSE(import.meta.env.VITE_APP_BASE_API + '/resource/sse');
});

// 欢迎语只在每次登录后展示一次（本地时钟 + 用户管理里的昵称，不再走 SSE，避免跨账号累积）
onMounted(() => {
  if (sessionStorage.getItem('welcomePending') !== '1') return;
  sessionStorage.removeItem('welcomePending');
  setTimeout(() => {
    const hour = new Date().getHours();
    const greet = hour <= 6 ? '凌晨' : hour < 12 ? '上午' : hour === 12 ? '中午' : hour <= 18 ? '下午' : '晚上';
    const userStore = useUserStore();
    const nickname = userStore.nickname || userStore.name || '';
    ElNotification({
      title: '欢迎登录',
      message: `${greet}好，${nickname}，欢迎登录直播机构运营管理系统`,
      type: 'success',
      duration: 4000,
      customClass: 'welcome-notice'
    });
  }, 600);
});

const handleClickOutside = () => {
  useAppStore().closeSideBar({ withoutAnimation: false });
};

const setLayout = () => {
  settingRef.value?.openSetting();
};
</script>

<style lang="scss" scoped>
@use '@/assets/styles/mixin.scss';
@use '@/assets/styles/variables.module.scss' as *;

.app-wrapper {
  @include mixin.clearfix;
  position: relative;
  height: 100%;
  width: 100%;

  &.mobile.openSidebar {
    position: fixed;
    top: 0;
  }
}

.drawer-bg {
  background: #000;
  opacity: 0.3;
  width: 100%;
  top: 0;
  height: 100%;
  position: absolute;
  z-index: 999;
}

.fixed-header {
  position: fixed;
  top: 0;
  right: 0;
  z-index: 9;
  width: calc(100% - #{$base-sidebar-width});
  transition: width 0.28s;
  background: $fixed-header-bg;
  box-shadow: 0 2px 8px rgba(0, 21, 41, 0.10);
}

.hideSidebar .fixed-header {
  width: calc(100% - 54px);
}

.sidebarHide .fixed-header {
  width: 100%;
}

.mobile .fixed-header {
  width: 100%;
}
</style>

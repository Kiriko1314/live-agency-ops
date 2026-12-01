<template>
  <div class="navbar" :class="'nav' + navType">
    <hamburger id="hamburger-container" :is-active="appStore.sidebar.opened" class="hamburger-container" @toggle-click="toggleSideBar" />

    <div v-if="navType == NavTypeEnum.LEFT" class="navbar-breadcrumb">
      <breadcrumb id="breadcrumb-container" class="breadcrumb-container" />
    </div>

    <top-nav v-if="navType == NavTypeEnum.MIX" id="topmenu-container" class="topmenu-container" />

    <template v-if="navType == NavTypeEnum.TOP">
      <logo v-show="showLogo" :collapse="false"></logo>
      <top-bar id="topbar-container" class="topbar-container" />
    </template>
    <theme-drawer ref="themeDrawerRef" />
    <div class="right-menu flex align-center">
      <template v-if="appStore.device !== 'mobile'">
        <el-select
          v-if="userId === 1 && tenantEnabled"
          v-model="companyName"
          class="min-w-244px mr-2"
          clearable
          filterable
          reserve-keyword
          :placeholder="proxy.$t('navbar.selectTenant')"
          @change="dynamicTenantEvent"
          @clear="dynamicClearEvent"
        >
          <el-option v-for="item in tenantList" :key="item.tenantId" :label="item.companyName" :value="item.tenantId"> </el-option>
          <template #prefix><svg-icon icon-class="company" class="el-input__icon input-icon" /></template>
        </el-select>

        <el-tooltip content="全站搜索（Ctrl /）" effect="dark" placement="bottom">
          <div class="right-menu-item hover-effect gs-trigger" @click="openGlobalSearch">
            <svg-icon class-name="search-icon" icon-class="search" />
            <span class="gs-kbd">Ctrl /</span>
          </div>
        </el-tooltip>
        <!-- 消息 -->
        <el-tooltip :content="proxy.$t('navbar.message')" effect="dark" placement="bottom">
          <div style="display:flex;align-items:center">
            <el-popover placement="bottom" trigger="click" transition="el-zoom-in-top" :width="300" :persistent="false">
              <template #reference>
                <el-badge :value="newNotice > 0 ? newNotice : ''" :max="99">
                  <div class="right-menu-item hover-effect"><svg-icon icon-class="message" /></div>
                </el-badge>
              </template>
              <template #default>
                <notice></notice>
              </template>
            </el-popover>
          </div>
        </el-tooltip>
        <el-tooltip :content="proxy.$t('navbar.full')" effect="dark" placement="bottom">
          <screenfull id="screenfull" class="right-menu-item hover-effect" />
        </el-tooltip>

        <button class="cockpit-theme-btn" title="切换主题（Ctrl+Shift+T）" @click="openThemeDrawer">
          <span class="dots"><i v-for="c in themeDots" :key="c" :style="{ background: c }"></i></span>
          <span>主题</span>
        </button>
        <button class="cockpit-theme-btn" title="任务动线：右下角工作链面板开关" @click="toggleDemoTour">
          <span>动线</span>
        </button>
      </template>
      <div class="user-info">
        <span class="user-nick">{{ userStore.nickname || userStore.name || '未登录' }}</span>
        <span class="user-role-badge">{{ roleLabel }}</span>
      </div>
      <div class="avatar-container">
        <el-dropdown class="right-menu-item hover-effect" trigger="click" @command="handleCommand">
          <div class="avatar-wrapper">
            <img :src="userStore.avatar" class="user-avatar" />
            <el-icon><caret-bottom /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <router-link v-if="!dynamic" to="/user/profile">
                <el-dropdown-item>{{ proxy.$t('navbar.personalCenter') }}</el-dropdown-item>
              </router-link>
              <el-dropdown-item v-if="settingsStore.showSettings" command="setLayout">
                <span>{{ proxy.$t('navbar.layoutSetting') }}</span>
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <span>{{ proxy.$t('navbar.logout') }}</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useAppStore } from '@/store/modules/app';
import { useUserStore } from '@/store/modules/user';
import { useSettingsStore } from '@/store/modules/settings';
import { useNoticeStore } from '@/store/modules/notice';
import { getTenantList } from '@/api/login';
import { dynamicClear, dynamicTenant } from '@/api/system/tenant';
import { TenantVO } from '@/api/types';
import notice from './notice/index.vue';
import router from '@/router';
import { ElMessageBoxOptions } from 'element-plus/es/components/message-box/src/message-box.type';
import { NavTypeEnum } from '@/enums/NavTypeEnum';
import Logo from "@/layout/components/Sidebar/Logo.vue";
import TopBar from './TopBar'
import LogoIcon from '@/components/LogoIcon/index.vue';
import ThemeDrawer from './ThemeDrawer/index.vue';
import { COCKPIT_THEMES, currentCockpitTheme } from '@/utils/cockpitTheme';

const appStore = useAppStore();
const userStore = useUserStore();
const settingsStore = useSettingsStore();
const noticeStore = storeToRefs(useNoticeStore());
const newNotice = ref(<number>0);

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const userId = ref(userStore.userId);
const navType = computed(() => settingsStore.navType);
const showLogo = computed(() => settingsStore.sidebarLogo);
// 当前职责中文名（顶栏展示）
const roleLabel = computed(() => {
  const map: Record<string, string> = {
    superadmin: '系统管理员',
    admin: '系统管理员',
    operator: '内容操作员',
    manager: '运营经理',
    rechecker: '合规复核员'
  };
  for (const r of userStore.roles || []) {
    if (map[r]) return map[r];
  }
  return '运营人员';
});

const themeDrawerRef = ref<InstanceType<typeof ThemeDrawer>>();
const activeTheme = ref(currentCockpitTheme());
const themeDots = computed(() => COCKPIT_THEMES[activeTheme.value].dots);
const openThemeDrawer = () => themeDrawerRef.value?.show();
const onCockpitTheme = (e: Event) => {
  activeTheme.value = (e as CustomEvent).detail as string;
};
onMounted(() => window.addEventListener('cockpit-theme', onCockpitTheme));
onUnmounted(() => window.removeEventListener('cockpit-theme', onCockpitTheme));

// 主题快捷键：Ctrl+Shift+T 直接弹主题抽屉（Chrome 原生“恢复关闭标签页”是 Ctrl+Shift+T，本机演示按本应用优先）
const onThemeHotkey = (e: KeyboardEvent) => {
  if (e.ctrlKey && e.shiftKey && (e.key === 'T' || e.key === 't')) {
    e.preventDefault();
    openThemeDrawer();
  }
};
onMounted(() => window.addEventListener('keydown', onThemeHotkey));
onUnmounted(() => window.removeEventListener('keydown', onThemeHotkey));

const companyName = ref(undefined);
const tenantList = ref<TenantVO[]>([]);
// 是否切换了租户
const dynamic = ref(false);
// 租户开关
const tenantEnabled = ref(true);
// 全站搜索
const openGlobalSearch = () => {
  window.dispatchEvent(new CustomEvent('open-global-search'));
};

// 任务动线开关（Layout 侧监听切换）
const toggleDemoTour = () => {
  window.dispatchEvent(new CustomEvent('toggle-demo-tour'));
};

// 动态切换
const dynamicTenantEvent = async (tenantId: string) => {
  if (companyName.value != null && companyName.value !== '') {
    await dynamicTenant(tenantId);
    dynamic.value = true;
    await proxy?.$router.push('/');
    await proxy?.$tab.closeAllPage();
    await proxy?.$tab.refreshPage();
  }
};

const dynamicClearEvent = async () => {
  await dynamicClear();
  dynamic.value = false;
  await proxy?.$router.push('/');
  await proxy?.$tab.closeAllPage();
  await proxy?.$tab.refreshPage();
};

/** 租户列表 */
const initTenantList = async () => {
  const { data } = await getTenantList(true);
  tenantEnabled.value = data.tenantEnabled === undefined ? true : data.tenantEnabled;
  if (tenantEnabled.value) {
    tenantList.value = data.voList;
  }
};

defineExpose({
  initTenantList
});

const toggleSideBar = () => {
  appStore.toggleSideBar(false);
};

const logout = async () => {
  await ElMessageBox.confirm('确定注销并退出系统吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  } as ElMessageBoxOptions);
  userStore.logout().then(() => {
    useNoticeStore().clearNotice();
    sessionStorage.removeItem('welcomePending');
    router.replace({
      path: '/login',
      query: {
        redirect: encodeURIComponent(router.currentRoute.value.fullPath || '/')
      }
    });
    proxy?.$tab.closeAllPage();
  });
};

const emits = defineEmits(['setLayout']);
const setLayout = () => {
  emits('setLayout');
};
// 定义Command方法对象 通过key直接调用方法
const commandMap: { [key: string]: any } = {
  setLayout,
  logout
};
const handleCommand = (command: string) => {
  // 判断是否存在该方法
  if (commandMap[command]) {
    commandMap[command]();
  }
};
//用深度监听 消息
watch(
  () => noticeStore.state.value.notices,
  (newVal) => {
    newNotice.value = newVal.filter((item: any) => !item.read).length;
  },
  { deep: true }
);
</script>

<style lang="scss" scoped>
.navbar.navtop {
  .hamburger-container {
    display: none !important;
  }
}

:deep(.el-select .el-input__wrapper) {
  height: 30px;
}

:deep(.el-badge__content.is-fixed) {
  top: 12px;
}

.flex {
  display: flex;
}

.align-center {
  align-items: center;
}

.navbar {
  height: 50px;
  overflow: hidden;
  position: relative;
  background: var(--el-bg-color);
  border-bottom: 1px solid var(--el-border-color-lighter);
  box-shadow: none;
  display: flex;
  align-items: center;
  // padding: 0 8px;
  box-sizing: border-box;

  .hamburger-container {
    line-height: 46px;
    height: 100%;
    //float: left;
    cursor: pointer;
    transition: background 0.3s;
    -webkit-tap-highlight-color: transparent;
    display: flex;
    align-items: center;
    flex-shrink: 0;
    margin-right: 8px;

    &:hover {
      background: var(--el-fill-color-lighter);
    }
  }

  .breadcrumb-container {
    //float: left;
    flex-shrink: 0;
  }

  .topmenu-container {
    position: absolute;
    left: 50px;
  }

  .topbar-container {
    flex: 1;
    min-width: 0;
    display: flex;
    align-items: center;
    overflow: hidden;
    margin-left: 8px;
  }


  .errLog-container {
    display: inline-block;
    vertical-align: top;
  }

  .right-menu {
    height: 100%;
    display: flex;
    align-items: center;
    margin-left: auto;

    &:focus {
      outline: none;
    }

    .right-menu-item {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      padding: 0 8px;
      height: 32px;
      font-size: 18px;
      color: var(--el-text-color-regular);
      border-radius: var(--app-radius-md);

      &.hover-effect {
        cursor: pointer;
        transition: background 0.2s ease, color 0.2s ease;

        &:hover {
          background: var(--el-fill-color-light);
          color: var(--el-color-primary);
        }
      }
    }

    .gs-trigger {
      gap: 6px;
      cursor: pointer;

      .gs-kbd {
        font-size: 10px;
        color: var(--faint);
        border: 1px solid var(--line-soft);
        border-radius: 4px;
        padding: 1px 5px;
        line-height: 1.4;
        font-family: inherit;
      }
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-right: 14px;

      .user-nick {
        font-size: 13px;
        color: var(--text);
        font-weight: 600;
        max-width: 120px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .user-role-badge {
        font-size: 11px;
        color: var(--accent-t);
        border: 1px solid var(--a25, rgba(34, 211, 238, 0.25));
        background: var(--a10, rgba(34, 211, 238, 0.1));
        border-radius: 6px;
        padding: 1px 8px;
        white-space: nowrap;
      }
    }

    .avatar-container {
      margin-right: 40px;

      .avatar-wrapper {
        margin-top: 0;
        position: relative;

        .user-avatar {
          cursor: pointer;
          width: 40px;
          height: 40px;
          border-radius: var(--app-radius-md);
          margin-top: 0;
          display: block;
        }

        i {
          cursor: pointer;
          position: absolute;
          right: -20px;
          top: 25px;
          font-size: 12px;
        }
      }
    }
  }
}
</style>

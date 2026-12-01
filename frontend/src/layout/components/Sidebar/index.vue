<template>
  <div :class="{ 'has-logo': showLogo }" :style="{ backgroundColor: bgColor }">
    <logo v-if="showLogo" :collapse="isCollapse" />
    <el-scrollbar :class="sideTheme" wrap-class="scrollbar-wrapper">
      <transition :enter-active-class="proxy?.animate.menuSearchAnimate.enter" mode="out-in">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :background-color="bgColor"
          :text-color="textColor"
          :unique-opened="true"
          :active-text-color="'var(--accent-t)'"
          :collapse-transition="false"
          :popper-offset="12"
          mode="vertical"
        >
          <sidebar-item v-for="(r, index) in primaryRoutes" :key="'p' + r.path + index" :item="r" :base-path="r.path" />
          <li v-if="primaryRoutes.length && !isCollapse" class="menu-section-divider"><span>通用协作</span></li>
          <sidebar-item v-for="(r, index) in commonRoutes" :key="r.path + index" :item="r" :base-path="r.path" />
        </el-menu>
      </transition>
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
import Logo from './Logo.vue';
import SidebarItem from './SidebarItem.vue';
import { useAppStore } from '@/store/modules/app';
import { useSettingsStore } from '@/store/modules/settings';
import { usePermissionStore } from '@/store/modules/permission';
import { useUserStore } from '@/store/modules/user';
import { RouteRecordRaw } from 'vue-router';

const { proxy } = getCurrentInstance() as ComponentInternalInstance;

const route = useRoute();
const appStore = useAppStore();
const settingsStore = useSettingsStore();
const permissionStore = usePermissionStore();
const userStore = useUserStore();
const sidebarRouters = computed<RouteRecordRaw[]>(() => permissionStore.getSidebarRoutes());

/**
 * 角色主分区：主场菜单置顶，其余通用菜单用虚线分隔在下方。
 * 路径按一级路由 path 匹配（不带前导斜杠，兼容两种写法）；未配置的角色保持原顺序。
 * 新增角色：在这里加一条即可（如 operator: ['liveOps','supply']）。
 */
const ROLE_PRIMARY: Record<string, string[]> = {
  rechecker: ['complianceCenter'],
  operator: ['liveOps', 'supply'],
  manager: ['operationManage', 'complianceCenter', 'govern']
};
const norm = (p: string) => String(p || '').replace(/^\//, '');
const primarySet = computed(() => {
  const roles = userStore.roles || [];
  const key = roles.includes('rechecker') ? 'rechecker' : roles.includes('manager') ? 'manager' : roles.includes('operator') ? 'operator' : '';
  return new Set((ROLE_PRIMARY[key] || []).map(norm));
});
const primaryRoutes = computed<RouteRecordRaw[]>(() =>
  primarySet.value.size ? sidebarRouters.value.filter((r) => primarySet.value.has(norm(r.path))) : []
);
const commonRoutes = computed<RouteRecordRaw[]>(() =>
  primarySet.value.size ? sidebarRouters.value.filter((r) => !primarySet.value.has(norm(r.path))) : sidebarRouters.value
);
const showLogo = computed(() => settingsStore.sidebarLogo);
const sideTheme = computed(() => settingsStore.sideTheme);
const isCollapse = computed(() => !appStore.sidebar.opened);

const activeMenu = computed(() => {
  const { meta, path } = route;
  // if set path, the sidebar will highlight the path you set
  if (meta.activeMenu) {
    return meta.activeMenu;
  }
  return path;
});

const bgColor = computed(() => 'var(--side-bg)');
const textColor = computed(() => 'var(--mut)');
</script>

<style scoped>
/* 角色分区：主场菜单置顶，通用菜单通过虚线分隔 */
.menu-section-divider {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 13px 18px 11px;
  padding: 0;
  list-style: none;
  font-size: 11.5px;
  letter-spacing: 0.16em;
  color: var(--mut);
  opacity: 0.85;
  pointer-events: none;
}
.menu-section-divider::before,
.menu-section-divider::after {
  content: '';
  flex: 1;
  border-top: 1px dashed var(--line-soft, rgba(148, 163, 184, 0.28));
  opacity: 0.9;
}
</style>

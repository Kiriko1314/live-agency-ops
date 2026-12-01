<template>
  <el-config-provider :locale="appStore.locale" :size="appStore.size">
    <router-view />
  </el-config-provider>
</template>

<script setup lang="ts">
import { useAppStore } from '@/store/modules/app';
import { applyCockpitTheme, currentCockpitTheme } from '@/utils/cockpitTheme';

const appStore = useAppStore();

onMounted(() => {
  nextTick(() => {
    // 套用设计系统主题方案（读取持久化主题，默认海军青深色）
    applyCockpitTheme(currentCockpitTheme());
  });
});
</script>

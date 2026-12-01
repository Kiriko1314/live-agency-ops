<template>
  <!-- 四角色工作台统一为研判驾驶舱（overview 内含四角色专属分区）；?view=data 查看经营图表数据视图 -->
  <!-- 根节点必须是单元素：Fragment 根会让 AppMain 的 transition(mode=out-in) 离场卡死导致空白 -->
  <div v-if="showData" class="ws-data-view">
    <button class="ws-back" @click="closeData">← 返回工作台</button>
    <ManagerCockpit v-if="isManager || isAdmin" />
    <Overview v-else />
  </div>
  <Overview v-else />
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useUserStore } from '@/store/modules/user';
import { safePush } from '@/utils/navigation';
import ManagerCockpit from './manager.vue';
import Overview from '@/views/business/overview/index.vue';
import '@/assets/styles/workspace.scss';

const userStore = useUserStore();
const route = useRoute();
const router = useRouter();
const roles = computed(() => userStore.roles || []);
const isManager = computed(() => roles.value.includes('manager'));
const isAdmin = computed(() => roles.value.includes('admin') || roles.value.includes('superadmin'));
const showData = computed(() => route.query.view === 'data');

function closeData() {
  safePush(router, '/cockpit');
}
</script>
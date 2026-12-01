<template>
  <div></div>
</template>

<script setup name="Index" lang="ts">
import { onMounted } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();

onMounted(() => {
  // 「工作台」是所有角色的统一首页，路由固定为 /cockpit（顶层单页，无下拉）
  router.replace('/cockpit');
});
</script>

<style lang="scss" scoped></style>

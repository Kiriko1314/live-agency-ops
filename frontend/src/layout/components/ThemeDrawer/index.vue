<template>
  <teleport to="body">
    <div class="cockpit-tmask" :class="{ show: open }" @click="open = false"></div>
    <aside class="cockpit-tdrawer" :class="{ open }">
      <div class="td-title">界面主题</div>
      <div class="td-note">切换时底色 / 面板 / 强调色一起变；违规红与亮点金语义色锁定不变。</div>
      <button
        v-for="(t, k) in COCKPIT_THEMES"
        :key="k"
        class="cockpit-tcard"
        :class="{ on: k === active }"
        @click="pick(k, $event)"
      >
        <span class="dots"><i v-for="c in t.dots" :key="c" :style="{ background: c }"></i></span>
        <span class="meta"><b>{{ t.name }}</b><small>{{ t.desc }}</small></span>
        <span class="chk">✓</span>
      </button>
    </aside>
  </teleport>
</template>

<script setup lang="ts">
import { COCKPIT_THEMES, currentCockpitTheme, switchCockpitTheme } from '@/utils/cockpitTheme';

const open = ref(false);
const active = ref(currentCockpitTheme());

const show = () => {
  active.value = currentCockpitTheme();
  open.value = true;
};

const pick = (k: string, ev: MouseEvent) => {
  switchCockpitTheme(k, ev.clientX, ev.clientY, () => {
    active.value = k;
    open.value = false;
  });
};

defineExpose({ show });
</script>

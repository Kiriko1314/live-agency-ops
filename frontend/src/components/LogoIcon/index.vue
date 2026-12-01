<template>
  <span class="logo-icon" aria-hidden="true"><span class="logo-glyph">审</span></span>
</template>

<style lang="scss" scoped>
.logo-icon {
  display: block;
  width: 100%;
  height: 100%;
  container-type: inline-size;

  .logo-glyph {
    display: grid;
    place-items: center;
    width: 100%;
    height: 100%;
    border-radius: 29%;
    background: var(--acc-grad);
    color: var(--on);
    font-weight: 800;
    line-height: 1;
    font-size: 50cqw;
  }
}
</style>

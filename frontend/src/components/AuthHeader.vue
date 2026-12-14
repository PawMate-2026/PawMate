<script setup>
defineProps({ title: String });
</script>

<template>
  <header class="setting-header">
    <div class="header-left"><slot name="left"></slot></div>
    <p class="header-title">{{ title }}</p>
    <div class="header-right"><slot name="right"></slot></div>
  </header>
</template>

<style scoped>
.setting-header {
  display: grid;
  grid-template-columns: 1fr auto 1fr; /* 왼쪽 | 제목 | 오른쪽 */
  align-items: end;
  height: 6rem;
  flex-shrink: 0;
}
.header-right {
  justify-self: end;
}
:slotted(a) {
  color: var(--main-color);
  text-decoration: none;
}
</style>

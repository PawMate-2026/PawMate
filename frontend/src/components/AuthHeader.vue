<script setup>
import { FontAwesomeIcon } from '@fortawesome/vue-fontawesome';
import { faChevronLeft } from '@fortawesome/free-solid-svg-icons';

defineProps({
  title: String,
  backTo: String,
  nextTo: String,
  nextLabel: { type: String, default: "다음"},
  });
</script>

<template>
  <header class="setting-header">
    <div class="header-left">
      <RouterLink v-if="backTo" :to="backTo" class="header-link">
        <FontAwesomeIcon :icon="faChevronLeft"/>
      </RouterLink>
    </div>
    <p class="header-title">
      {{ title }}
    </p>
    <div class="header-right">
      <RouterLink v-if="nextTo" :to="nextTo" class="header-link">
        {{ nextLabel }}
      </RouterLink>
    </div>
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
.header-link {
  color: var(--main-color);
  text-decoration: none;
}
</style>

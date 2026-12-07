<script setup>
// 보호자 / 도우미 탭
// v-model로 부모(HomeView)의 탭 값과 연결됩니다.
const model = defineModel({ type: String, default: "guardian" });

const tabs = [
  { value: "guardian", label: "보호자" },
  { value: "helper", label: "도우미" },
];
</script>

<template>
  <div class="post-tabs">
    <button
      v-for="tab in tabs"
      :key="tab.value"
      :class="{ active: model === tab.value }"
      @click="model = tab.value"
    >
      {{ tab.label }}
    </button>
  </div>
</template>

<style scoped>
.post-tabs {
  display: flex;
}
.post-tabs button {
  flex: 1;
  padding: 12px 0;
  border: none;
  border-bottom: 2px solid transparent;
  background: none;
  cursor: pointer;
}
.post-tabs button.active {
  border-bottom-color: currentColor;
  font-weight: bold;
}
</style>

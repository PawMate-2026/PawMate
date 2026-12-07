<script setup>
// 글쓰기 화면의 알약 모양 토글
// 값은 홈 탭과 같은 "guardian"(보호자) / "helper"(도우미)
const model = defineModel({ type: String, default: "guardian" });

const options = [
  { value: "guardian", label: "산책 맡기기" },
  { value: "helper", label: "산책 지원하기" },
];
</script>

<template>
  <div class="type-toggle">
    <button
      v-for="opt in options"
      :key="opt.value"
      type="button"
      :class="{ active: model === opt.value }"
      @click="model = opt.value"
    >
      {{ opt.label }}
    </button>
  </div>
</template>

<style scoped>
.type-toggle {
  display: flex;
  align-self: center;
  padding: 2px;
  border: 1px solid #eee;
  border-radius: 999px;
  background: #fff;
}
.type-toggle button {
  padding: 8px 24px;
  border: none;
  border-radius: 999px;
  background: none;
  color: #aaa;
  font-size: 13px;
  cursor: pointer;
  transition: background 0.2s, color 0.2s;
}
.type-toggle button.active {
  background: var(--color-primary, #b5d200);
  color: #fff;
  font-weight: 500;
}
</style>

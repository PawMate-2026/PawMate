<script setup>
import { useRouter } from "vue-router";

// 상단 헤더: [<]  제목  [오른쪽 버튼]
// 글쓰기, 상세 화면 등에서 재사용
defineProps({
  title: { type: String, default: "" },
  rightText: { type: String, default: "" }, // 비워두면 오른쪽 버튼 안 보임
  rightDisabled: { type: Boolean, default: false },
});
const emit = defineEmits(["right"]);

const router = useRouter();
</script>

<template>
  <header class="app-header">
    <button class="side left" @click="router.back()" aria-label="뒤로가기">
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
        <path d="M15 5l-7 7 7 7" stroke="currentColor" stroke-width="2.2"
          stroke-linecap="round" stroke-linejoin="round" />
      </svg>
    </button>

    <h1 class="title">{{ title }}</h1>

    <button v-if="rightText" class="side right" :disabled="rightDisabled" @click="emit('right')">
      {{ rightText }}
    </button>
    <span v-else class="side"></span>
  </header>
</template>

<style scoped>
.app-header {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 56px;
  padding: 0 16px;
  background: #fff;
}
.title {
  margin: 0;
  font-size: 17px;
  font-weight: 500;
}
.side {
  min-width: 40px;
  border: none;
  background: none;
  padding: 0;
  cursor: pointer;
  color: var(--color-primary, #b5d200);
  font-size: 17px;
}
.left {
  display: flex;
  align-items: center;
}
.right {
  text-align: right;
}
.side:disabled {
  color: #ccc;
  cursor: default;
}
</style>

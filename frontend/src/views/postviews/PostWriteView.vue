<script setup>
import { ref, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { createPost } from "../../api/post.js";

// 글 타입 설정
const type = ref("guardian");

// 산책 날짜 설정 (오늘 날짜를 기본으로)
const today = new Date().toISOString().slice(0, 10);  // "2026-12-07" 형태
const date = ref(today);

// 산책 시간 설정
const startTime = ref("09:00");
const endTime = ref("11:00");
const anyTime = ref(false);

// 산책 요청 내용
const content = ref("");
</script>

<template>
  <div class="post-write">
    <header>
      <button><a href="#"><</a></button>
      <h2>글쓰기</h2>
      <button type="submit">등록</button>
    </header>
    <div class="post-type-toggle">
      <button type="button"
        :class="{active: type === 'guardian'}"
        @click = "type = 'guardian'"
      >산책 맡기기</button>
      <button type="button"
        :class="{active: type === 'helper'}"
        @click = "type = 'helper'"
      >산책 지원하기</button>
    </div>
    <div class="write-form">
      <div class="form-field">
        <h3>산책 날짜</h3>
        <input type="date" v-model="date" class="date-input">
      </div>
      <div class="form-field">
        <div class="time-top">
          <h3>산책 시간</h3>
          <label class="anytime">
            <input type="checkbox" v-model="anyTime">
            <p>산책 시간 무관</p>
          </label>
        </div>
        <div class="time-bottom">
          <input type="time" v-model="startTime" class="time-input" :disabled="anyTime">
          <span>~</span>
          <input type="time" v-model="endTime" class="time-input" :disabled="anyTime">
        </div>
      </div>
      <div class="form-field">
        <h3 v-if="type === 'guardian'">산책 요청 내용</h3>
        <h3 v-else>산책 지원 내용</h3>
        <!-- <h3>{{ type === 'guardian' ? '산책 요청 내용' : '산책 지원 내용' }}</h3> 삼항연산자를 쓰는 게 좋을지 고민해보자 --> 
        <textarea v-model="content" maxlength="100" class="content-input" :placeholder="type === 'guardian'
        ? '반려견의 성격이나 산책 시 주의사항을 간단히 적어주세요.'
        : '산책 경험이나 가능한 지역을 간단히 적어주세요.'"
        ></textarea>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 전체 */
.post-write {
    min-height: 100vh;
    background-color: #fff;
}

/* 헤더 */
header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 48px;
  margin-top: 48px;
  padding: 0 20px;
}
header button {
  border: none;
  background: none;
  padding: 0;
  font-size: 18px;
  color: var(--main-color);
  cursor: pointer;
}
header a {
  color: inherit;
  text-decoration: none;
  font-size: 24px;
}
header h2 {
  font-size: var(--font-16);
  font-weight: 400;
}

/* 토글 */
.post-type-toggle {
  display: flex;
  width: fit-content;
  margin: 12px auto;
  padding: 2px;
  border: 1px solid #f5f5f5;
  border-radius: 999px;
}
.post-type-toggle button {
  padding: 12px 24px;
  border: none;
  border-radius: 999px;
  background: none;
  color: var(--sub-color);
  font-size: var(--font-12);
  cursor: pointer;
}
.post-type-toggle button.active {
  background-color: var(--main-color);
  color: #202020;
  font-weight: 500;
}
/* 폼 전체 */
.write-form {
  display: flex;
  flex-direction: column;
  gap: 32px;
  padding: 32px 30px;
}
/* 폼 개별영역 */
.form-field {
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.form-field h3 {
  font-size: var(--font-16);
  font-weight: 400;
  color: #202020;
}
.date-input, .time-input {
  height: 40px;
  padding: 15px;
  border: 0.5px solid var(--sub-color);
  border-radius: 999px;
  font-size: var(--font-14);
  font-family: inherit;
  color: #666666;
  box-sizing: border-box;
}
.date-input {
  width: 100%;
}
/* 폼 - 산책 시간 */
.time-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.anytime {
  display: flex;
  align-items: center;
  gap: 7px;
  cursor: pointer;
}
.anytime p {
  font-size: var(--font-14);
  color: #666666;
}
.anytime input {
  appearance: none;
  width: 20px;
  height: 20px;
  border: 1px solid var(--main-color);
  border-radius: 50%;
  cursor: pointer;
}
.anytime input:checked {
  background-color: var(--main-color);
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath d='M6 12.5l4 4 8-9' fill='none' stroke='white' stroke-width='2.5' stroke-linecap='round' stroke-linejoin='round'/%3E%3C/svg%3E");
  background-size: 70%;
  background-position: center;
  background-repeat: no-repeat;
}
.time-bottom {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-content: space-between;
}
.time-bottom .time-input {
  flex: 1;
  min-width: 0; 
  width: 160px;
}
.time-bottom span {
  color: #666666;
  font-size: 22px;
}
.time-input:disabled {
  opacity: 0.4;
}
/* 폼 - 요청 내용 */
.content-input {
  width: 100%;
  height: 250px;
  padding: 20px;
  border: 0.5px solid var(--sub-color);
  border-radius: 8px;
  font-size: var(--font-12);
  font-family: inherit;
  resize: none;
  box-sizing: border-box;
}
.content-input::placeholder {
  color: var(--sub-color);
}
.date-input:focus, .time-input:focus, .content-input:focus {
  border: 1.5px solid var(--main-color);
  outline: none;
}
</style>

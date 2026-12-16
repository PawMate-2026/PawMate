<script setup>
import { ref, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { createPost } from "../../api/post.js";

const route = useRoute();
const router = useRouter();

// 날짜, 시간
function pad(n) {
  return String(n).padStart(2, "0");
}
function toDateString(d) {
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

// 제목
const title = ref("");

// 글 타입 설정
const type = ref(route.query.type === "helper" ? "HELPER_POST" : "OWNER_POST");
const isOwnerPost = computed(() => type.value === "OWNER_POST");

// 반려견 목록
const pets = ref([]);
const petId = ref(null);

// 활동 지역
const activeRegion = ref("");

// 산책 날짜 설정 (오늘 날짜를 기본으로)
const today = toDateString(new Date());
const date = ref(today);

// 산책 시간 설정
const startTime = ref("09:00");
const endTime = ref("11:00");
const anyTime = ref(false); 
  // 시간 무관
  const ANY_TIME_START = "09:00";
  const ANY_TIME_END = "21:00";

// 산책 요청 내용
const content = ref("");

// 에러 문구
const errorMessage = ref("");
function clearError() {
  errorMessage.value = "";
}
</script>

<template>
  <div class="globalWidth post-write">
    <header>
      <button type="button" aria-label="뒤로 가기" @click="router.back()">&lt;</button>
      <h2>글쓰기</h2>
      <button type="submit">등록</button>
    </header>
    <div class="post-type-toggle">
      <button type="button"
        :class="{active: type === 'OWNER_POST'}"
        @click = "type = 'OWNER_POST'; clearError()"
      >산책 맡기기</button>
      <button type="button"
        :class="{active: type === 'HELPER_POST'}"
        @click = "type = 'HELPER_POST'; clearError()"
      >산책 지원하기</button>
    </div>
    <div class="write-form" @input="clearError" @change="clearError">
      <div class="form-field">
        <label for="post-title">제목</label>
        <input id="post-title" type="text" v-model="title" maxlength="100" class="text-input"
        :placeholder="isOwnerPost ? '산책 도와주실 분 찾습니다' : '산책 도와드려요'">
      </div>
      <div class="form-field" v-if="isOwnerPost">
        <label for="post-pet">반려견 선택</label>
        <select id="post-pet" v-model="petId" class="text-input">
          <option v-if="pets.length === 0" :value="null" disabled>등록된 반려견이 없어요</option>
          <option v-for="pet in pets" :key="pet.petId" :value="pet.petId">
            {{ pet.name }} ({{ pet.breed }} · {{ pet.weight }}kg)
          </option>
        </select>
      </div>
      <div class="form-field" v-else>
        <label for="post-region"><h3>활동 지역</h3></label>
        <input id="post-region" type="text" v-model="activeRegion" maxlength="100" class="text-input" placeholder="예) 수성구">
      </div>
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
        <h3 v-if="type === 'OWNER_POST'">산책 요청 내용</h3>
        <h3 v-else>산책 지원 내용</h3>
        <!-- <h3>{{ type === 'OWNER_POST' ? '산책 요청 내용' : '산책 지원 내용' }}</h3> 삼항연산자를 쓰는 게 좋을지 고민해보자 --> 
        <textarea v-model="content" maxlength="100" class="content-input" :placeholder="type === 'OWNER_POST'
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
  justify-content: flex-start; /* 벌리지 말고 위에서부터 쌓기 */
}

/* 헤더 */
header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 48px;
  margin-top: 48px;
  padding: 0;
}
header button {
  border: none;
  background: none;
  padding: 0;
  font-size: 18px;
  color: var(--main-color);
  cursor: pointer;
}
header button:first-child {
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
  margin: 8px auto;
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
  padding: 16px 0;
}
/* 폼 개별영역 */
.form-field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.form-field h3 {
  font-size: var(--font-16);
  font-weight: 400;
  color: #202020;
}
.text-input, .date-input, .time-input {
  height: 40px;
  padding: 0 15px;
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
.text-input:focus, .date-input:focus, .time-input:focus, .content-input:focus {
  border: 1.5px solid var(--main-color);
  outline: none;
}
</style>

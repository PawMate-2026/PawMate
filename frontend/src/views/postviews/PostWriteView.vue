<script setup>
import { ref, computed, watch } from "vue";
import { useRouter } from "vue-router";
import { createPost } from "../../api/post.js";

// 뒤로 가기
const router = useRouter();

// 날짜 설정
const now = new Date();
const today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}-${String(now.getDate()).padStart(2, "0")}`;

const form = ref({
  type: "OWNER_POST",
  title: "",
  petId: null,
  activeRegion: "",
  date: today,
  startTime: "09:00",
  endTime: "11:00",
  anyTime: false,
  duration: 60,
  content: "",
});

// 글 타입
const isOwnerPost = computed(() => form.value.type === "OWNER_POST");

// 반려견 목록
const pets = ref([]);

// 에러 문구
const errorMessage = ref("");
function clearError() {
  errorMessage.value = "";
}

const TITLE_MAX = 100;
const titleError = ref("");

watch(
  () => form.value.title,
  (title) => {
    if (title.length > TITLE_MAX) {
      form.value.title = title.slice(0, TITLE_MAX);
      titleError.value = `제목은 ${TITLE_MAX}자까지 쓸 수 있어요.`;
    } else if (title.length < TITLE_MAX) {
      titleError.value = "";
    }
  }
);

const isPetOpen = ref(false);
const selectedPet = computed(() => pets.value.find((pet) => pet.petId === form.value.petId));
const petLabel = (pet) => `${pet.name} (${pet.breed} · ${pet.weight}kg)`; // ← 추가
function selectPet(pet) {
  form.value.petId = pet.petId;
  isPetOpen.value = false;
}

const CONTENT_MAX = 300;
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
        :class="{active: form.type === 'OWNER_POST'}"
        @click = "form.type = 'OWNER_POST'; clearError()"
      >산책 맡기기</button>
      <button type="button"
        :class="{active: form.type === 'HELPER_POST'}"
        @click = "form.type = 'HELPER_POST'; clearError()"
      >산책 지원하기</button>
    </div>
    <div class="write-form" @input="clearError" @change="clearError">
      <div class="form-field">
        <label for="post-title"><h3>제목</h3></label>
        <input id="post-title" type="text" v-model="form.title" class="text-input"
          :class="{ 'input-error': titleError }"
          :placeholder="isOwnerPost ? '산책 도와주실 분 찾습니다' : '산책 도와드려요'">
        <p v-if="titleError" class="field-error" role="alert">{{ titleError }}</p>
      </div>
      <div class="form-field" v-if="isOwnerPost">
        <h3>반려견 선택</h3>
        <div class="pet-select">
          <button type="button" class="text-input pet-trigger" :disabled="!pets.length"
            :aria-expanded="isPetOpen" @click="isPetOpen = !isPetOpen">
            <span :class="{ placeholder: !selectedPet }">
              {{ selectedPet ? petLabel(selectedPet) : pets.length ? '반려견을 선택해주세요' : '등록된 반려견이 없어요' }}
            </span>
            <span class="pet-arrow" :class="{ open: isPetOpen }">▾</span>
          </button>

          <div v-if="isPetOpen" class="pet-backdrop" @click="isPetOpen = false"></div>

          <ul v-if="isPetOpen" class="pet-list" role="listbox">
            <li v-for="pet in pets" :key="pet.petId" role="option" tabindex="0"
              :class="{ selected: pet.petId === form.petId }"
              @click="selectPet(pet)" @keydown.enter="selectPet(pet)">
              {{ petLabel(pet) }}
            </li>
          </ul>
        </div>
      </div>
      <div class="form-field" v-else>
        <label for="post-region"><h3>활동 지역</h3></label>
        <input id="post-region" type="text" v-model="form.activeRegion" maxlength="100" class="text-input" placeholder="예) 수성구">
      </div>
      <div class="form-field">
        <h3>산책 날짜</h3>
        <input type="date" v-model="form.date" class="date-input">
      </div>
      <div class="form-field">
        <div class="time-top">
          <h3>산책 시간</h3>
          <label class="anytime">
            <input type="checkbox" v-model="form.anyTime">
            <p>산책 시간 무관</p>
          </label>
        </div>
        <div class="time-bottom">
          <input type="time" v-model="form.startTime" class="time-input" :disabled="form.anyTime">
          <span>~</span>
          <input type="time" v-model="form.endTime" class="time-input" :disabled="form.anyTime">
        </div>
        <p v-if="form.anyTime" class="field-hint">산책 시간 무관을 선택하면 09:00 ~ 21:00으로 등록돼요.</p>
      </div>
      <div class="form-field">
        <h3>{{ isOwnerPost ? '산책 요청 내용' : '산책 지원 내용' }}</h3>
        <textarea v-model="form.content" :maxlength="CONTENT_MAX" class="content-input"
          :placeholder="isOwnerPost
            ? '반려견의 성격이나 산책 시 주의사항을 간단히 적어주세요.'
            : '산책 경험이나 가능한 지역을 간단히 적어주세요.'"></textarea>
        <p class="char-count" :class="{ full: form.content.length >= CONTENT_MAX }">
          {{ form.content.length }}/{{ CONTENT_MAX }}
        </p>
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
  gap: 16px;
  padding: 8px 0;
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
.field-error {
  font-size: var(--font-12);
  color: red;
}
.text-input.input-error {
  border: 1px solid red;
}
.pet-select {
  position: relative;
}
.pet-trigger {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  text-align: left;
  cursor: pointer;
}
.pet-trigger:disabled {
  opacity: 0.6;
  cursor: default;
}
.pet-trigger .placeholder {
  color: var(--sub-color);
}
.pet-arrow {
  transition: transform 0.2s;
}
.pet-arrow.open {
  transform: rotate(180deg);
}
.pet-backdrop {
  position: fixed;
  inset: 0;
  z-index: 9;
}
.pet-list {
  position: absolute;
  top: calc(100% + 6px);
  left: 0;
  right: 0;
  z-index: 10;
  margin: 0;
  padding: 6px 0;
  list-style: none;
  background-color: #fff;
  border: 0.5px solid var(--sub-color);
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  max-height: 200px;
  overflow-y: auto;
}
.pet-list li {
  padding: 10px 15px;
  font-size: var(--font-14);
  color: #666666;
  cursor: pointer;
}
.pet-list li:hover,
.pet-list li:focus,
.pet-list li.selected {
  background-color: #f5fae0;
  color: #202020;
  outline: none;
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
.field-hint {
  font-size: var(--font-14);
  color: #666666;
}
/* 폼 - 요청 내용 */
.content-input {
  width: 100%;
  height: 150px;
  padding: 20px;
  border: 0.5px solid var(--sub-color);
  border-radius: 8px;
  font-size: var(--font-14);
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
.char-count {
  align-self: flex-end;    
  font-size: var(--font-12);
  color: #999999;
}
.char-count.full {
  color: red;          
}
</style>

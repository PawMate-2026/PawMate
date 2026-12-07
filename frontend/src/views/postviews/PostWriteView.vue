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
          <div class="anytime">
            <input type="checkbox" v-model="anyTime">
            <p>산책 시간 무관</p>
          </div>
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

</style>

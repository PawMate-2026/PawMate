<script setup>
import { FontAwesomeIcon } from "@fortawesome/vue-fontawesome";
import AuthHeader from "../../components/AuthHeader.vue";
import { faChevronLeft } from "@fortawesome/free-solid-svg-icons";
</script>

<template>
  <div class="global-width">
    <AuthHeader title="회원가입">
      <template #left>
        <RouterLink to="/login">
          <FontAwesomeIcon :icon="faChevronLeft" />
        </RouterLink>
      </template>
      <template #right>
        <RouterLink to="/login/sign-up/profile-setting">다음</RouterLink>
      </template>
    </AuthHeader>
    <form class="sign-up-form">
      <div class="form-field">
        <label class="form-label" for="user-id">아이디</label>
        <input
          class="form-input"
          id="user-id"
          type="text"
          placeholder="사용할 아이디를 입력해주세요"
        />
      </div>
      <div class="form-field">
        <label class="form-label" for="password">비밀번호</label>
        <input
          class="form-input"
          id="password"
          type="password"
          placeholder="비밀번호를 입력해주세요."
        />
      </div>

      <div class="form-field">
        <label class="form-label" for="password-confirm">비밀번호 확인</label>
        <input
          class="form-input"
          id="password-confirm"
          type="password"
          placeholder="비밀번호를 다시 입력해주세요."
        />
      </div>

      <div class="form-field">
        <label class="form-label" for="user-name">이름</label>
        <input
          class="form-input"
          id="user-name"
          type="text"
          placeholder="이름을 입력해주세요."
        />
      </div>

      <div class="form-field">
        <label class="form-label" for="birth-date">생년월일</label>
        <input
          class="form-input"
          id="birth-date"
          type="text"
          inputmode="numeric"
          maxlength="8"
          placeholder="생년월일 8자리를 입력해주세요. (예: 19990101)"
        />
      </div>
    </form>
  </div>
</template>
<style scoped>
.sign-up-form {
  flex: 1;
  margin-top: 29px;
}
.form-field {
  display: flex;
  flex-direction: column;
  margin-bottom: 24px;
}

.form-label {
  margin-bottom: 12px;
}

input {
  border: 0.5px solid var(--sub-color);
  border-radius: var(--radius-input);
  padding: 13px 15px;
}
</style>

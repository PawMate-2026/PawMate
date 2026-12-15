<script setup>
import AuthHeader from "../../components/AuthHeader.vue";
import {ref} from "vue";

const password = ref("");
const passwordConfirm = ref("");


</script>

<template>
  <div class="global-width">
    <!--  -->
    <AuthHeader title="회원가입" next-to="/login/sign-up/profile-setting" back-to="/login" />
    <!--  -->
    <form class="sign-up-form">
      <div class="form-field">
        <label class="form-label" for="user-id">이메일</label>
        <input
          class="form-input"
          id="user-id"
          type="email"
          placeholder="이메일을 입력해주세요"
        />
      </div>
      <div class="form-field">
        <label class="form-label" for="password">비밀번호</label>
        <input
          class="form-input"
          id="password"
          type="password"
          placeholder="비밀번호를 입력해주세요."
          v-model="password"
          maxlength="12"
          minlength="8"
        />
        <p class="password-text" v-if=" password ">영어 대소문자와 숫자를 포함한 8~12글자 이내</p>
      </div>

      <div class="form-field">
        <label class="form-label" for="password-confirm">비밀번호 확인</label>
        <input
          class="form-input"
          id="password-confirm"
          type="password"
          placeholder="비밀번호를 다시 입력해주세요."
          v-model="passwordConfirm"
          maxlength="12"
          minlength="8"
        />
        <p class="password-text" v-if=" passwordConfirm && password !== passwordConfirm">비밀번호가 일치하지 않습니다</p>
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
  position: relative;
}

.form-label {
  margin-bottom: 12px;
}

input {
  border: 0.5px solid var(--sub-color);
  border-radius: var(--radius-input);
  padding: 13px 15px;
}

.password-text {
  position: absolute;
  font-size: var(--font-xs);
  color: red;
  bottom: -21px;
}
</style>

<script setup>
import { faUser } from "@fortawesome/free-solid-svg-icons";
import { faLock } from "@fortawesome/free-solid-svg-icons";
import { faEyeSlash } from "@fortawesome/free-solid-svg-icons";
import { ref } from "vue";
import AuthHeader from "../../components/AuthHeader.vue";

const email = ref("");
const password = ref("");
</script>
<template>
  <div class="global-width">
    <AuthHeader title="로그인" />
    <main class="page-main">
      <h1 class="logo-title">Paw <span class="lts">Mate</span></h1>
      <div class="logo"></div>
      <div class="loginBox">
        <div class="login-fr">
          <div class="id-pass">
            <div class="id-icon">
              <FontAwesomeIcon :icon="faUser" class="FontAwesomeIcon" />
              <input
                type="email"
                v-model="email"
                class="id"
                placeholder="이메일을 입력해주세요."
              />
            </div>
            <!-- <p class="emailWarning" v-if="email === ''">이메일을 입력해주세요</p> -->
            <div class="pass-icon">
              <FontAwesomeIcon :icon="faLock" class="FontAwesomeIcon" />
              <FontAwesomeIcon :icon="faEyeSlash" class="rightIcon" />
              <input
                type="password"
                v-model="password"
                class="password"
                placeholder="비밀번호를 입력해주세요."
              />
            </div>
          </div>
          <div class="login-sign-up">
            <form action="">
              <button class="login-btn">로그인</button>
            </form>
            <RouterLink to="/login/sign-up" class="sign-up"
              >회원가입</RouterLink
            >
          </div>
        </div>
      </div>
    </main>
    <footer></footer>
  </div>
</template>
<style scoped>
.emailWarning {
  color: red;
}

.page-main {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1; /* height: 100% 대신 */
  margin-top: 3.1875rem;
}
/* login */
.loginBox {
  width: 100%;
  display: flex;
  flex-direction: column;
  height: 100%;
  justify-content: space-between;
  margin-top: 2.0625rem;
}

.login-fr {
  display: flex;
  flex-direction: column;
  gap: 42px;
}

.login-fr .id-pass {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.id-icon {
  position: relative;
}
input {
  width: 100%;
  padding: 15px 58px;
  border-radius: 50px;
  border: 0.5px solid var(--sub-color);
}
.pass-icon {
  position: relative;
}
.FontAwesomeIcon {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  color: var(--sub-color);
  left: 22px;
}
.rightIcon {
  top: 50%;
  transform: translateY(-50%);
  color: var(--sub-color);
  position: absolute;
  right: 22px;
}
.rightIcon:hover {
  cursor: pointer;
}
/* 앱이라 호버 필요 없으나 기능 누락 방지용 */
.emailWarning {
  font-size: 0.8rem;
  padding-left: 58px;
}
/* 로그인 버튼란 */
.login-btn {
  width: 100%;
  font-size: var(--font-md);
  background-color: var(--main-color);
  border: 0;
  border-radius: 100px;
  height: 3.25rem;
  color: #fff;
  font-weight: 600;
}
.sign-up {
  text-underline-offset: 5px;
  color: #000;
  width: 100%;
  display: flex;
  justify-content: center;
  font-size: var(--font-sm);
  margin-top: 0.8125rem;
}
.login-btn:hover {
  cursor: pointer;
}
</style>

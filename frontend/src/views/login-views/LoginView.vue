<script setup>
import { faUser } from "@fortawesome/free-solid-svg-icons";
import { faLock } from "@fortawesome/free-solid-svg-icons";
import { faEyeSlash } from "@fortawesome/free-solid-svg-icons";
import { ref } from "vue";

const email = ref("");
const password = ref("");
</script>
<template>
  <div class="globalWidth">
    <header class="SettingHead">
      <p>로그인</p>
    </header>
    <main>
      <h1 class="logoTitle">Paw <span class="lts">Mate</span></h1>
      <div class="logo"></div>
      <div class="loginBox">
        <div class="loginFr">
          <div class="idPass">
            <div class="idIcon">
              <FontAwesomeIcon :icon="faUser" class="FontAwesomeIcon" />
              <input
                type="email"
                v-model="email"
                class="id"
                placeholder="이메일을 입력해주세요."
              />
            </div>
            <!-- <p class="emailWarning" v-if="email === ''">이메일을 입력해주세요</p> -->
            <div class="passIcon">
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
          <div class="loginSignUp">
            <form action="">
              <button class="loginBtn" >로그인</button>
            </form>
            <RouterLink to="/login/signup" class="signUp">회원가입</RouterLink>
          </div>
        </div>
        <div class="loginSec">
          <div class="otherLoginComment">
            <hr />
            <p>다른 계정으로 로그인하기</p>
            <hr />
          </div>
          <div class="otherLogin">
            <a href=""
              ><img src="../../assets/flat-color-icons_google.png" alt=""
            /></a>
            <a href=""
              ><img src="../../assets/thesvg-color_naver.png" alt=""
            /></a>
            <a href=""
              ><img src="../../assets/thesvg-color_kakaotalk.png" alt=""
            /></a>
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

main {
  display: flex;
  flex-direction: column;
  align-items: center;
  height: 100%;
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

.loginFr {
  display: flex;
  flex-direction: column;
  gap: 42px;
}

.loginFr .idPass {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.idPass .idIcon {
}
.idIcon {
  position: relative;
}
input {
  width: 100%;
  padding: 15px 58px;
  border-radius: 50px;
  border: 0.5px solid #b3b3b3;
}
.passIcon {
  position: relative;
}
.FontAwesomeIcon {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  color: #b3b3b3;
  left: 22px;
}
.rightIcon {
  top: 50%;
  transform: translateY(-50%);
  color: #b3b3b3;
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
.loginBtn {
  width: 100%;
  font-size: var(--font-16);
  background-color: var(--main-color);
  border: 0;
  border-radius: 100px;
  height: 3.25rem;
  color: #fff;
  font-weight: 600;
}
.signUp {
  text-underline-offset: 5px;
  color: #000;
  width: 100%;
  display: flex;
  justify-content: center;
  font-size: var(--font-14);
  margin-top: 0.8125rem;
}
.loginBtn:hover {
  cursor: pointer;
}
/* other login */
.loginSec {
}

.otherLoginComment {
  width: 100%;
  display: flex;
  align-items: center;
  /* flex: 1 2 1; */
  gap: 22px;
  color: var(--sub-color);
  font-size: var(--font-12);
}
.otherLoginComment p {
  color: #929292;
}
.otherLoginComment hr {
  border: none;
  border-top: 1px solid;
  margin: 0;
  flex: 1;
}
/* sns icons */
.loginSec {
    display: flex;
    flex-direction: column;
    gap: 1.5625rem;
}
.otherLogin {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 12px;
  width: 100%;
  gap: 1rem;
}
.otherLogin a {
  width: 102px;
  height: 42px;
  display: flex;
  justify-content: center;
  text-align: center;
  box-shadow: 0px 0px 2px #0000002c;
  align-items: center;
  border-radius: 100px;
}
.otherLogin img {
  width: auto;
  height: auto;
}
</style>

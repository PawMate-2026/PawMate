<script setup>
import {faUser} from '@fortawesome/free-solid-svg-icons'
import {faLock} from '@fortawesome/free-solid-svg-icons'
import {ref} from 'vue'

const email = ref('');
const password = ref('');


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
                            <input type="email" v-model="email" class="id" placeholder="이메일을 입력해주세요">
                            <p class="emailWarning" v-if="email === ''">이메일을 입력해주세요</p>
                        </div>
                        <div class="passIcon">
                            <div class="iconSec"></div>
                            <FontAwesomeIcon :icon="faLock" class="FontAwesomeIcon"/>
                            <input type="password" v-model="password" class="password" placeholder="비밀번호를 입력해주세요">
                        </div>
                    </div>
                </div>
                <div class="loginSec">
                    <p><hr>다른 계정으로 로그인하기<hr></p>
                    <div class="otherLogin">
                        <div><a href=""><img src="../../assets/flat-color-icons_google.png" alt=""></a></div>
                        <div><a href=""><img src="../../assets/thesvg-color_naver.png" alt=""></a></div>
                        <div><a href=""><img src="../../assets/thesvg-color_kakaotalk.png" alt=""></a></div>
                    </div>
                </div>
            </div>
        </main>
        <footer>
    
        </footer>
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
}
/* login */
.loginBox {
    width: 100%;
}

.loginFr {}

.loginFr .idPass {}

.idPass .idIcon {
    width: 100%;
}
.idIcon {
    position: relative;
}
.idIcon input {
    width: 100%;
    padding: 15px 40px ;
    border-radius: 50px;
    border: 0.5px solid #B3B3B3;
}
.passIcon {
    position: relative;
}
.FontAwesomeIcon {
    position: absolute;
}

</style>
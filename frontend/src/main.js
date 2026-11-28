import { createApp } from 'vue'
// Vue에서 앱 만드는 도구를 꺼내옴
import App from './App.vue'
// 최상위 컴포넌트를 가져옴
import router from './router'
// 대응표(router/index.js)를 가져옴. 폴더만 적어도 index.js를 자동으로 찾음
import './assets/main.css' 
// 전역 CSS를 앱에 연결 (from 없이 파일만 적는 건 "가져와서 쓸 값은 없고 적용만 해줘"라는 뜻)
import {FontAwesomeIcon} from '@fortawesome/vue-fontawesome'

createApp(App).component("FontAwesomeIcon", FontAwesomeIcon).use(router).mount('#app')
// 앱 생성 → 라우터 장착 → index.html의 #app 자리에 붙임
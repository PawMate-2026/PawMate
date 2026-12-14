import { createRouter, createWebHistory } from "vue-router";
// vue-router는 장착될 때 RouterView와 RouterLink를 앱 전체에 "전역 컴포넌트"로 등록해줍니다.
// **”vue-router라는 도구 상자에서 createRouter와 createWebHistory 두 개를 꺼내 이 파일에서 쓸 수 있게 한다"**는 뜻입니다.

// 원리

// vue-router는 설치할 때 node_modules라는 폴더에 들어간 외부 코드 묶음(패키지) 이에요. 설치했다고 해서 내 파일에서 자동으로 쓸 수 있는 건 아니고, 쓰고 싶은 파일마다 직접 꺼내와야 합니다.

// 비유: 공구함(vue-router)을 사놨어도, 작업대(이 파일) 위에 망치(createRouter)를 꺼내놔야 쓸 수 있는 것과 같아요.

// 그래서 이 파일에서 createRouter(...), createWebHistory()를 호출하기 전에 위에서 먼저 꺼내오는 겁니다. 안 꺼내면 “createRouter is not defined”(그런 건 모른다) 에러가 나요.

import SplashScreen from "../components/SplashScreen.vue";
import HomeView from "../views/main-view/HomeView.vue";
// 메인 로그인 - 서브페이지 (회원가입)
import LoginView from "../views/login-views/LoginView.vue";
import SignUpView from "../views/login-views/SignUpView.vue";

import ChattingView from "../views/main-view/ChattingView.vue";
import MapView from "../views/main-view/MapView.vue";
import MyPageView from "../views/main-view/MyPageView.vue";
import ProfileSetting from "../views/login-views/ProfileSetting.vue";
import PetRegister from "../views/login-views/PetRegister.vue";

const routes = [
  // ---------------------------------------------------------
  // 최원희 코드
  // ---------------------------------------------------------
  // 시작 로딩 화면
  { path: "/", name: "splash", component: SplashScreen },
  // 로그인과 회원가입
  { path: "/login", name: "login", component: LoginView },
  { path: "/login/sign-up", name: "sign-up", component: SignUpView },
  {
    path: "/login/sign-up/profile-setting",
    name: "profile-setting",
    component: ProfileSetting,
  },
  {
    path: "/login/sign-up/profile-setting/pet-register",
    name: "pet-register",
    component: PetRegister,
  },
  // 채팅 페이지
  { path: "/chatting", name: "chatting", component: ChattingView },
  // 마이페이지
  { path: "/mypage", name: "mypage", component: MyPageView },

  // ---------------------------------------------------------
  // 김혜진 코드
  // ---------------------------------------------------------
  { path: "/home", name: "home", component: HomeView },
  { path: "/map", name: "map", component: MapView },
];
// 대응표 만들기

const router = createRouter({
  history: createWebHistory(),
  // 구분법은 간단합니다. 중괄호 바로 앞에 =>가 있으면 함수 몸통, 아니면 객체
  routes,
});
// 2. 왜 객체 하나로 묶어서 넘길까?
// createRouter가 받는 재료는 객체 1개입니다. 그런데 그 안에 설정이 여러 개 들어 있는 거예요.

// “createRouter 함수를 호출해서 결과를 router에 담는다” ✅ 정확해요. 한 가지만, "함수를 담는다"가 아니라 "함수를 실행한 결과물을 담는다" 입니다. ()를 붙여 호출했으니 결과가 담겨요.

export default router;
// main.js가 쓰도록 내보내는것.

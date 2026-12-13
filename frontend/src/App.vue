<script setup>
// import SplashScreen from './components/SplashScreen.vue'
</script>

<template>
  <!-- <SplashScreen/> -->
  <RouterView />
  <nav class="tab-bar">
    <RouterLink to="/"></RouterLink>
    <RouterLink to="/home"></RouterLink>
    <RouterLink to="/chatting"></RouterLink>
    <RouterLink to="/map"></RouterLink>
    <RouterLink to="/mypage"></RouterLink>
  </nav>
  <!-- 만약 탭이 RouterView 안(예: 각 View 안)에 있다면 어떻게 될까요?

지도 탭을 누름 → HomeView가 사라짐 → HomeView 안에 있던 탭바도 같이 사라짐 → MapView가 들어옴 → MapView 안에 탭바를 또 만들어야 함

탭바가 매번 사라졌다 다시 생기니 깜빡일 수 있고, 모든 View 파일에 탭바 코드를 복사해서 넣어야 해요. -->
</template>
<style>
</style>
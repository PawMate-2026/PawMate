<script setup>
import AppHeader from '../../components/AppHeader.vue';
</script>

<template>
  <div class="global-width">
      <AppHeader title="회원가입">
        <template #left><RouterLink to="/login"><</RouterLink> </template>
        <template #right><RouterLink to="/login/sign-up/profile-setting">다음</RouterLink> </template>
      </AppHeader>
  </div>
</template>
<style scoped>

</style>
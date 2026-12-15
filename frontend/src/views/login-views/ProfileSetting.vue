<script setup lang="ts">
import AuthHeader from '../../components/AuthHeader.vue';
import ProfileImagePicker from '../../components/ProfileImagePicker.vue';

</script>

<template>
  <div class="global-width">
    <AuthHeader title="프로필 설정" next-to="/login/sign-up/profile-setting/pet-register" back-to="/login/sign-up" />
    <main class="main">
        <ProfileImagePicker/>
        <form class="profile-field">
            <div class="form-field">
                <label class="form-label" for="nickname">닉네임</label>
                <input class="form-input" id="nickname" type="text" placeholder="사용할 닉네임을 입력해주세요.">
            </div>
            <div class="form-field">
                <label class="form-label" for="phone-number">휴대폰 번호</label>
                <input class="form-input" id="phone-number" type="text" placeholder="휴대폰 번호를 입력해주세요.">
            </div>
            <div class="form-field address-parent">
                <label class="form-label" for="address">주소 정보</label>
                <input class="form-input" id="address" type="text" placeholder="주소 정보를 입력해주세요.">
                <input class="form-input-last" type="text" placeholder="상세 주소를 입력해주세요 동-호수 등">
            </div>
        </form>
    </main>
  </div>
</template>
<style scoped>
.main {
    flex: 1;
    justify-self: flex-start;
}

.form-field {
  display: flex;
  flex-direction: column;
  margin-bottom: 24px;
  position: relative;
}

.form-label {
  margin-bottom: 12px;
  font-size: var(--font-sm);
}

.address-parent input:last-child {
    margin-top: 10px;
}

input {
  border: 0.5px solid var(--sub-color);
  border-radius: var(--radius-input);
  padding: 13px 15px;
}
</style>
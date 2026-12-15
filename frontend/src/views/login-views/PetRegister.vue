<script setup lang="ts">
import AuthHeader from '../../components/AuthHeader.vue';
import ProfileImagePicker from '../../components/ProfileImagePicker.vue';

</script>

<template>
  <div class="global-width">
    <AuthHeader title="반려견 등록" next-to="/login/sign-up/profile-setting/pet-register" back-to="/login/sign-up/profile-setting" next-label="등록" />
    <main class="main">
        <ProfileImagePicker/>
        <form class="profile-field">
            <div class="form-field">
                <label class="form-label" for="name">반려견 이름</label>
                <input class="form-input" id="name" type="text" placeholder="반려견 이름을 입력해주세요.">
            </div>
            <div class="form-field">
                <label class="form-label" for="phone-number">성별</label>
                <div class="btn">
                  <button> 암컷 </button>
                  <button> 수컷 </button>
                </div>
            </div>
            <div class="form-field">
                <label class="form-label" for="phone-number">견종</label>
                <input class="form-input" id="phone-number" type="text" placeholder="견종을 입력해주세요.">
            </div>
            <div class="form-field">
                <label class="form-label" for="address">나이</label>
                <input class="form-input" id="address" type="text" placeholder="나이를 입력해주세요.">
            </div>
            <div class="form-field">
                <label class="form-label" for="address">몸무게</label>
                <input class="form-input" id="address" type="text" placeholder="몸무게를 입력해주세요.">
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

input {
  border: 0.5px solid var(--sub-color);
  border-radius: var(--radius-input);
  padding: 13px 15px;
}

.btn {
  display: flex;
  gap: 10px;
}
.btn button {
  flex: 1;
  font-size: var(--font-xs);
  padding: 13px 15px;
  border-radius: var(--radius-input);
  background-color: #fff;
  border: 0.5px solid var(--sub-color);
}
.btn button:focus {

}

</style>

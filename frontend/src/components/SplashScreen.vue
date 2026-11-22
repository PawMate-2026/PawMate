<script setup>
    import { onMounted } from 'vue';
    import { useRouter} from 'vue-router'
    import { tokenStorage} from '@/utils/tokenStorage'
    //@ = src의 alias임

    const router = useRouter();

    onMounted(() => {
        setTimeout(()=>{
            const loggedIn = !!tokenStorage.getRefresh();
            router.replace(loggedIn ? '/home' : '/login');
        }, 1500);
    });
</script>

<template>
    <main>
        <h1>Paw <span>Mate</span></h1>
        <div class="logo"></div>
    </main>
</template>

<style scoped>

@import url('https://fonts.googleapis.com/css2?family=Archivo+Black&family=Rubik+Spray+Paint&display=swap');

main {
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    height: 100%;
}
h1 {
      font-family: "Rubik Spray Paint", system-ui;
      font-weight: 100;
      font-size: 3rem;
}
span {
    color: #B4DC00;
}
.logo {
    background: url(../assets/logo.png);
    background-repeat: no-repeat;
    background-size: cover;
    width: 144px;
    aspect-ratio: 1/1;
}
</style>
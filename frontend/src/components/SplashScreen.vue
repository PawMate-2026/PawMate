<script setup>
    import { onMounted } from 'vue';
    import { useRouter} from 'vue-router'
    import { tokenStorage} from '../utils/tokenStorage.js'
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
    <div class="global-width">
        <main>
            <h1 class="logo-title">Paw <span class="lts">Mate</span></h1>
            <div class="logo"></div>
        </main>
    </div>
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

</style>
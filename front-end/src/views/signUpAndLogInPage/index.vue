<script setup>
import { onMounted } from 'vue';
import { useRouter } from 'vue-router';

import HeaderWithoutUser from'@/components/headers/headerWithoutUser.vue';
import SignUpForm from '@/components/forms/signUpForm.vue';
import LogInForm from '@/components/forms/logInForm.vue';
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore';

const logInAndSignUpStore=useLogInAndSignUpStore();
const router = useRouter();
const imageUrl ='https://architecture-history-map-web.oss-us-west-1.aliyuncs.com/src/logInAndSignUpPageImage.png';

onMounted(() => {
    const image = new Image();
    image.src = imageUrl;
    if(logInAndSignUpStore.accountState==logInAndSignUpStore.ACCOUNT_STATE.NONE||logInAndSignUpStore.accountState==logInAndSignUpStore.ACCOUNT_STATE.HAVE_ACCOUNT)
        router.push('/home');
});
</script>

<template>
    <div class="page">
        <HeaderWithoutUser/>
        <main>
            <LogInForm v-if="logInAndSignUpStore.accountState==logInAndSignUpStore.ACCOUNT_STATE.LOGIN"/> 
            <SignUpForm v-if="logInAndSignUpStore.accountState==logInAndSignUpStore.ACCOUNT_STATE.SIGNUP"/> 
            <img src="https://architecture-history-map-web.oss-us-west-1.aliyuncs.com/src/logInAndSignUpPageImage.png" title="world-map"> 
        </main>
    </div>
    
</template>

<style scoped>
    .page{
        width: 100%;
        height: 100vh;
        overflow: hidden;
        display: flex;
        flex-direction: column;
        background-color: #FAF6F0;
    }

    main{
        flex: 1;
        width: 100%;
        overflow: hidden;
    }

    main img {
        width: 80vw;
        height: auto;
        position: fixed; 
        top:-13vh;
        right:-20vw; 
        display: block;
    }
</style>
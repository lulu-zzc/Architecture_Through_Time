<script setup>
import { onMounted } from 'vue';
import { useRouter } from 'vue-router';

import HeaderWithoutUser from'@/components/headers/headerWithoutUser.vue';
import SignUpForm from '@/components/logInAndSignUpForms/signUpForm.vue';
import LogInForm from '@/components/logInAndSignUpForms/logInForm.vue';
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore';

const logInAndSignUpStore=useLogInAndSignUpStore();
const router = useRouter();
const imageUrl ='@/assets/logInAndSignUpPageBgi.png';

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

        background-image:
            linear-gradient(
            rgba(246, 239, 224, 0.08),
            rgba(246, 239, 224, 0.08)
            ),
            url('@/assets/logInAndSignUpPageBgi.png');        

        background-repeat: no-repeat;
        background-size: cover;
        background-position: center center;
    }

    main{
        flex: 1;
        width: 100%;
        overflow: hidden;
    }

</style>
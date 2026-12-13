<script setup>
import { onMounted } from 'vue';
import { useRouter } from 'vue-router';

import HeaderWithoutUser from'@/components/headers/headerWithoutUser.vue';
import SignUpForm from '@/components/logInAndSignUpForms/signUpForm.vue';
import LogInForm from '@/components/logInAndSignUpForms/logInForm.vue';
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore';

const logInAndSignUpStore=useLogInAndSignUpStore();
const router = useRouter();
const imageUrl ='@/assets/logInAndSignupPageBgi.png';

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
.page {
  width: 100%;
  min-height: 100dvh;
  display: flex;
  flex-direction: column;
  background-image:
    linear-gradient(
      rgba(246, 239, 224, 0.08),
      rgba(246, 239, 224, 0.08)
    ),
    url('@/assets/logInAndSignupPageBgi.png');
  background-repeat: no-repeat;
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
}

main {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  place-items: center;
  padding-block: clamp(16px, 3dvh, 28px);
}

@media (max-width: 760px) {
  main {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
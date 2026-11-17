<script setup>
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore';
import { useRouter } from 'vue-router';

const router = useRouter();
const logInAndSignUpStore=useLogInAndSignUpStore();

function signUp(){
    logInAndSignUpStore.signUp();
    router.push('/login');
};

function logIn(){
    logInAndSignUpStore.logIn();
    router.push('/login');
}

function openUserPage() {
  router.push('/userProfile')
}

</script>

<template>
    <div class="userButtons" v-if="logInAndSignUpStore.accountState==logInAndSignUpStore.ACCOUNT_STATE.NONE">
        <el-button  plain @click="signUp()">Sign up</el-button>
        <el-button @click="logIn">Log in</el-button>
    </div>

    <div class="userButtons haveUser" @click="openUserPage" v-if="logInAndSignUpStore.accountState==logInAndSignUpStore.ACCOUNT_STATE.HAVE_ACCOUNT">
        <img :src="logInAndSignUpStore.userMe.avatar" alt="user avatar">
        <div class="username">{{logInAndSignUpStore.userMe.username}}</div>
    </div>
</template>

<style scoped>
    .userButtons{
        margin-right:10px;
        display: flex;
        align-items: center;
    }

    .userButtons .el-button:nth-child(1){
        height: 23px;
        width: 57px;
        font-family: "Inria Serif", serif;
        font-size: 13px;
        border: 1.5px solid #E0D5C3 ;
        background-color: #F5F0E8;
        border-radius:8px;
        color:#7A6A54;
    }

    .userButtons .el-button:nth-child(2){
        border:none; 
        height: 23px;
        width: 57px;
        font-family: "Inria Serif", serif;
        font-size: 13px;
        color:#FFFFFF;
        background-color: #B8922A; 
        border-radius:8px;
    }

    .haveUser{
        transform: translateY(-2.5px);
    }

    .userButtons img{
        height: 35px;
        width: 35px;
        border-radius: 17.5px;
        border:1.5px solid #E0D5C3;
        object-fit: cover;
    }

    .userButtons .username{
        color:#7A6A54;
        font-family: 'Inria Serif',serif;
        font-size: 14px;
        margin: 0 10px;
    }
</style>
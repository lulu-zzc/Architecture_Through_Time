<script setup>
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore';
import { useUserCardStore } from '@/stores/userCardStore';
import { useRouter } from 'vue-router';

const router = useRouter();
const logInAndSignUpStore=useLogInAndSignUpStore();
const userCardStore=useUserCardStore();

function signUp(){
    logInAndSignUpStore.signUp();
    router.push('/login');
};

function logIn(){
    logInAndSignUpStore.logIn();
    router.push('/login');
}

</script>

<template>
    <div class="userButtons" v-if="logInAndSignUpStore.accountState==logInAndSignUpStore.ACCOUNT_STATE.NONE">
        <el-button  plain @click="signUp()">Sign up</el-button>
        <el-button @click="logIn">Log in</el-button>
    </div>

    <div class="userButtons" @click="userCardStore.showUserCard()" v-if="logInAndSignUpStore.accountState==logInAndSignUpStore.ACCOUNT_STATE.HAVE_ACCOUNT">
        <img src="https://pic9.iqiyipic.com/image/20260306/1d/6d/p_9000000001014605_m_601_m4.jpg" alt="user avatar">
        <div class="username">Zhang Linghe</div>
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

    .userButtons img{
        height: 35px;
        width: 35px;
        border-radius: 17.5px;
        border:2px solid #E0D5C3;
        object-fit: cover;
    }

    .userButtons .username{
        color:#7A6A54;
        font-family: 'Inria Serif',serif;
        font-size: 14px;
        margin: 0 10px;
    }
</style>
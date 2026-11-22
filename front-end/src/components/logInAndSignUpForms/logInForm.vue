<script setup>
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore';
import { ref } from 'vue'
import { loginApi } from '@/api/login'
import router from '@/router'
import { ElMessage } from 'element-plus'

const logInAndSignUpStore=useLogInAndSignUpStore();
const email = ref('')
const password = ref('')
const loading = ref(false)

const handleLogin = async () => {
    if (!email.value || !password.value) {
        ElMessage.warning('Please enter your email and password')
        return
    }
    loading.value = true
    try {
        const result = await loginApi({
            email: email.value,
            password: password.value
        });
        if (result.code) {
            const userInfo = result.data;
            logInAndSignUpStore.logInSuccess(userInfo);

            console.log('Login successful');
            ElMessage.success('Login successful');
            
            router.push('/home');
        } else {
            ElMessage.error(result.msg || 'Email or password is incorrect')
        }
    } catch (error) {
        console.error('login failed:', error);
        resultArchList.value = [];
        if (error.response?.status === 401) {
            ElMessage.error('Email or password is incorrect')
        } else {
            ElMessage.error('Login failed. Please try again later.')
        }
    } finally {
        loading.value = false
    }
}
</script>

<template>
    <div class="form">
        <div class="formLogo">
            <img src="@/assets/websiteLogo.png" title="architecture through time logo">
        </div>

        <div class="formTitle">
            <div>Welcome</div>
            <div>Log in to your account to continue exploring</div>
        </div>

        <div class="formColumn">
            <div class="formColumnTitle">EMAIL ADDRESS</div>
            <input type="text" placeholder="you@example.com" v-model.trim="email" autocomplete="email">
        </div>

        <div class="formColumn">
            <div class="formColumnTitle">PASSWORD</div>
            <input type="password" placeholder="At least 12 characters with uppercase and lowercase letters" autocomplete="current-password" v-model="password">
            <div class="forgetPasswordText">Forgot password?</div>
        </div>
        
        <button class="signUpFormButton createAccount" :disabled="loading"@click="handleLogin">
            {{ loading ? 'Logging in...' : 'Log In' }}
        </button>

        <div class="split"> 
            <span class="splitLine"></span> 
            <span class="formText">or continue with</span>
            <span class="splitLine"></span>
        </div>

        <button class="signUpFormButton continueWithGoogle">Continue with Google</button>

        <div class="afterButtonText formText ">
            Don't have an account? 
            <button @click="logInAndSignUpStore.signUp()"><a href="#">Create account</a></button>
        </div>
    </div>
</template>

<style scoped>
    .form{
        margin-left:200px;
        margin-top:130px;
        width: 440px;
        height: 636px;
        background-color: #FFFDF8;
        border:1px solid #E0D5C3;
        border-radius:20px;

        display: flex;
        flex-direction: column;
    }

    .formLogo{
        width: 56px;
        height: 56px;
        border: 2px solid #E0D5C3;
        border-radius: 15px;
        background-color: #F4EEE3;
        align-self: center;
        margin-top: 30px;
        
        display:flex;
        justify-content: center;
        align-items: center;
    }

    .formLogo img{
        width: 51px;
        display: block;
    }

    .formTitle{
        margin-top: 5px;
        margin-bottom: 15px;
        display: flex;
        flex-direction: column;
        justify-content: center;
        align-items: center;
    }

    .formTitle div:nth-child(1){
        font-family: 'Inter', sans-serif;
        color:#2B2620;
        font-weight: 700;
        font-size: 24px;
        margin-bottom: 5px;
    }

    .formTitle div:nth-child(2){
        font-family: 'Inter', sans-serif;
        color:#7A6A54;
        font-weight: 400;
        font-size: 13px;
    }

    .formColumn{
        margin-top: 15px;
        align-self: center;
        display: flex;
        flex-direction: column;
    }

    .formColumn .formColumnTitle{
        font-family: 'Inter', sans-serif;
        color:#7A6A54;
        font-size: 13px;
        font-weight: 700;
    } 
    
    .formColumn input[type="text"],
    .formColumn input[type="password"]{
        all: unset;
        align-self:center;
        margin-top: 5px;
        width: 354px;
        height: 40px;
        background-color: #fff;
        border:1.5px solid #E0D5C3;
        border-radius: 10px;
        padding: 0 20px;

        color: #7A6A54;
        font-family: 'Inter', sans-serif;
        font-size: 15px;
        font-weight: 400;
    }

    .formColumn input[type="text"]::placeholder,
    .formColumn input[type="password"]::placeholder{
        color:#C8BBA8;
        font-family: 'Inter', sans-serif;
        font-size: 13px;
        font-weight: 400;
    }

    .forgetPasswordText{
        color:#B8922A;
        font-family: 'Inter', sans-serif;
        font-size: 12px;
        font-weight: 400;
        margin-top: 5px;
        text-align: right;
    }

    .formText{
        color: #7A6A54;
        font-family: 'Inter', sans-serif;
        font-size: 12px;
        font-weight: 400;
    }

    .formText button{
        all:unset;
    }
    
    .formText a{
        all:unset;
        color:#B8922A;
    }

    .signUpFormButton{
        all:unset;
        align-self: center;
        margin-top: 15px;
        align-self: center;
        display: block;
        width: 394px;
        height: 44px;
        border-radius: 10px;      
    }

    .createAccount{
        background-color: #B8922A;
        color:#FFFFFF;
        font-family: 'Inter', sans-serif;
        font-size: 15px;
        font-weight: 700;
        text-align: center;

        margin-top: 50px;
        margin-bottom: 5px;
    }

    .continueWithGoogle{
        background-color: #FFFFFF;
        border:1.5px solid #E0D5C3;
        color:#2B2620;
        font-family: 'Inter', sans-serif;
        font-size: 13px;
        font-weight: 400;
        text-align: center;
    }

    .split{
        margin-left: 25px;
        margin-top: 10px;
        width: 394px;
        height: 15px;
        display: flex;
        align-items: center;
        justify-content: space-between;
    }

    .split .splitLine{
        display: block;
        height: 1.5px;
        width: 148px;
        background-color: #E0D5C3;
    }

    .afterButtonText{
        margin-top: 25px;
        text-align: center;
        font-size: 13px;
    }

    .afterButtonText a{
        font-weight: 700;
    }
</style>
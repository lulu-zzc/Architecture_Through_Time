<script setup>
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore';

const logInAndSignUpStore=useLogInAndSignUpStore();
</script>

<template>
    <div class="form">
        <div class="formTitle">
            <div>Create Your Account</div>
            <div>Start your journey through architectural history</div>
        </div>

        <div class="formColumn">
            <div class="formColumnTitle">USERNAME</div>
            <input type="text" placeholder="username">
        </div>

        <div class="formColumn">
            <div class="formColumnTitle">EMAIL ADDRESS</div>
            <input type="text" placeholder="you@example.com">
        </div>

        <div class="formColumn">
            <div class="formColumnTitle">PASSWORD</div>
            <input type="password" placeholder="At least 8 character with letter and numbers">
        </div>

        <div class="formColumn">
            <div class="formColumnTitle">CONFIRM PASSWORD</div>
            <input type="password" placeholder="Repeat your password">
        </div>

        <div class="formColumn agreement">
            <input type="checkbox">  
            <span class="formText">
                I agree to the 
                <a href="">Terms of Service</a> 
                and 
                <a href="">Privacy Policy</a>
            </span>
        </div>

        <button class="signUpFormButton createAccount">Create Account</button>

        <div class="split"> 
            <span class="splitLine"></span> 
            <span class="formText">or</span>
            <span class="splitLine"></span>
        </div>

        <button class="signUpFormButton continueWithGoogle">Continue with Google</button>

        <div class="afterButtonText formText ">
            Already have an account? 
            <button @click="logInAndSignUpStore.logIn()"><a href="#">Log in</a></button>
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

    .formTitle{
        margin-top: 20px;
        margin-bottom: 20px;
        display: flex;
        flex-direction: column;
        justify-content: center;
        align-items: center;

    }

    .formTitle div:nth-child(1){
        font-family: 'Inter', sans-serif;
        color:#2B2620;
        font-weight: 700;
        font-size: 22px;
    }

    .formTitle div:nth-child(2){
        font-family: 'Inter', sans-serif;
        color:#7A6A54;
        font-weight: 400;
        font-size: 13px;
    }

    .formColumn{
        margin-top: 10px;
        align-self: center;
        display: flex;
        flex-direction: column;
    }

    .formColumn .formColumnTitle{
        font-family: 'Inter', sans-serif;
        color:#7A6A54;
        font-size: 12px;
        font-weight: 700;
    } 
    
    .formColumn input[type="text"],
    .formColumn input[type="password"]{
        all: unset;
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

    .agreement{
        display: flex;
        flex-direction: row;
        align-items: center;
        width: 397px;
    }

    .formColumn input[type="checkbox"]{
        all:unset; 

        display: block;
        flex-shrink: 0;
        height: 16px;
        width: 16px;
        border:1.5px solid #E0D5C3;
        background-color: #FFFDF8;
        border-radius: 5px;
        margin-right: 10px;
    }

    .formColumn input[type="checkbox"]:checked{
        background-color: #B8922A;
        background-image: url( "data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 16 16'%3E%3Cpath d='M3 8l3 3 7-7' fill='none' stroke='white' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'/%3E%3C/svg%3E");
    }

    .formText{
        color: #7A6A54;
        font-family: 'Inter', sans-serif;
        font-size: 12px;
        font-weight: 400;
    }

    .formText a{
        all:unset;
        color:#B8922A;
    }

    .formText button{
        all:unset;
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
        width: 160px;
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
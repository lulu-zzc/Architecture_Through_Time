import {ref, computed} from 'vue';
import { defineStore} from 'pinia';

const ACCOUNT_STATE = {
    NONE: 0,
    LOGIN: 1,
    SIGNUP: 2,
    HAVE_ACCOUNT: 3
};

export const useLogInAndSignUpStore=defineStore('logInAndSignUpStore', ()=>{
    const accountState=ref(ACCOUNT_STATE.NONE);   
    function logIn(){
        accountState.value=ACCOUNT_STATE.LOGIN;
    };
    function signUp(){
        accountState.value=ACCOUNT_STATE.SIGNUP;
    };
    function haveAccount(){
        accountState.value=ACCOUNT_STATE.HAVE_ACCOUNT;
    };
    
    return {accountState, signUp, logIn, haveAccount, ACCOUNT_STATE};
});
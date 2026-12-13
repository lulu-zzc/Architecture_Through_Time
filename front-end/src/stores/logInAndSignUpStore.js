import {ref, reactive } from 'vue';
import { defineStore} from 'pinia';

const ACCOUNT_STATE = {
    NONE: 0,
    LOGIN: 1,
    SIGNUP: 2,
    HAVE_ACCOUNT: 3,
    LOGINWITHCODE: 4,
};

function readSavedUser() {
  try {
    const text = localStorage.getItem('loginUser')
    if (!text) return null
    
    const user = JSON.parse(text)
    const payload = user?.token?.split('.')[1]

    if (payload) {
      const base64 = payload.replace(/-/g, '+').replace(/_/g, '/')
      const { exp } = JSON.parse(atob(base64))
      if (Number.isFinite(exp) && exp * 1000 > Date.now())  return user
    }
  } catch (error) {
    console.warn('Invalid saved login information:', error)
  }

  localStorage.removeItem('loginUser')
  localStorage.removeItem('token')
  return null
}

export const useLogInAndSignUpStore=defineStore('logInAndSignUpStore', ()=>{
    const savedUser = readSavedUser()
    const accountState=ref(savedUser ? ACCOUNT_STATE.HAVE_ACCOUNT : ACCOUNT_STATE.NONE);  

    const userMe = reactive({
        id: savedUser?.id ?? null,
        username: savedUser?.username ?? null,
        avatar: savedUser?.avatar ?? null,
    })

    function logIn(){
        accountState.value=ACCOUNT_STATE.LOGIN;
    };

    function logInSuccess(userInfo){
        accountState.value=ACCOUNT_STATE.HAVE_ACCOUNT;
        localStorage.setItem('loginUser', JSON.stringify(userInfo));
        localStorage.setItem('token', userInfo.token);

        userMe.id=userInfo.id;
        userMe.username=userInfo.username;
        userMe.avatar=userInfo.avatar;
    };

    function signUp(){
        accountState.value=ACCOUNT_STATE.SIGNUP;
    };

    function haveAccount(){
        accountState.value=ACCOUNT_STATE.HAVE_ACCOUNT;
    };

    function loginWithCode(){
        accountState.value=ACCOUNT_STATE.LOGINWITHCODE;
    };

    function signOut() {
        localStorage.removeItem('loginUser');
        localStorage.removeItem('token');
        userMe.id = null;
        userMe.username = null;
        userMe.avatar = null;
        accountState.value = ACCOUNT_STATE.NONE;
    };

    return {accountState, userMe,
        signUp, logIn, logInSuccess, haveAccount, loginWithCode, signOut,
        ACCOUNT_STATE};
});
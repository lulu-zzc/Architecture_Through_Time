import {ref} from 'vue';
import { defineStore} from 'pinia';

export const useUserCardStore=defineStore('userCardStore', ()=>{
    const userCardVisible=ref(false);   
    function showUserCard(){
        userCardVisible.value=true;
    };
    function closeUserCard(){
        userCardVisible.value=false;
    };
    return {userCardVisible, showUserCard,closeUserCard};
});
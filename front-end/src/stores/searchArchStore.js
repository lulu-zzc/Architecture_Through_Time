import {ref} from 'vue';
import { defineStore} from 'pinia';

export const useSearchArchStore=defineStore('searchArchStore', ()=>{
    const searchFormVisible=ref(false);   
    function showSearchForm(){
        searchFormVisible.value=true;
    };
    function closeSearchForm(){
        searchFormVisible.value=false;
    };
    return {searchFormVisible, showSearchForm,closeSearchForm};
});
<script setup>
import { ref, onMounted} from 'vue';
import { useSearchArchStore } from '@/stores/searchArchStore';
import { useRouter } from 'vue-router';

const router = useRouter();
const searchArchStore=useSearchArchStore();

function checkInfo(){
    const route = router.resolve('/webInfo');
    window.open(route.href, '_blank');
}
</script>

<template>
    <div class="searchAndInfoButtons">
        <button @click="searchArchStore.showSearchForm()"><el-icon color="#7A6859" size="20"><Search /></el-icon></button> 
        <button @click="checkInfo()"><el-icon color="#7A6859" size="20"><Warning /></el-icon></button>
    </div>
    
</template>

<style scoped>
    .searchAndInfoButtons{
        width: 58px;
        display:flex;
        justify-content: space-between;
    }

    .searchAndInfoButtons button{
        all:unset;
        border:none;
        margin:0;
        padding:0;
    }
</style>
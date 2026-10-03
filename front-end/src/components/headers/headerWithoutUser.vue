<script setup>
import Logo from '@/components/logo/logoWithName.vue';
import SearchAndInfoButton from '@/components/topBarButtons/searchAndInfoButton.vue';
import SearchForm from '@/components/forms/searchForm.vue';
</script>

<template>
    <header>
        <Logo/>
        <div class="mainButtons">
            <SearchAndInfoButton/>
        </div> 
    </header> 

    <SearchForm/>
</template>

<style scoped>
    header{
        width: 100%; 
        height: 50px;
        background-color: #F5F0E8;
        display:flex;
        justify-content: space-between;
        align-items: center;
    }

    header .mainButtons{
        margin-right:40px;
        display:flex;
        justify-content: space-between;
        z-index: 1001;
    }
</style>
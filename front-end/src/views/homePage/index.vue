<script setup>
import HeaderWithUser from '@/components/headers/headerWithUser.vue';


import SmallArchCard from '@/components/smallArchCard/smallArchCard.vue';
import searchForm from '@/components/forms/searchForm.vue';
</script>

<template>
    <HeaderWithUser/>

    <!-- <DetailedArchInfoCard/>  -->

    <SmallArchCard class="smallArchCard" :idArch="3"/>    
</template>

<style scoped>

</style>
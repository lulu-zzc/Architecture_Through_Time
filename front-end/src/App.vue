<script setup>
import { onMounted } from 'vue';
import { usedetailedArchInfoListStore } from '@/stores/detailedArchInfoListStore';
const detailedArchInfoListStore = usedetailedArchInfoListStore();

onMounted(() => {
  detailedArchInfoListStore.searchAllStyle();
});

</script>

<template>
  <router-view></router-view>
</template>

<style scoped>

</style>

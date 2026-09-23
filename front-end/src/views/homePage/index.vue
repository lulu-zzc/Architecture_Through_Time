<script setup>
import HeaderWithUser from '@/components/headers/headerWithUser.vue';
import Timeline from '@/components/homepageComponents/timeline.vue'
import StyleSelector from '@/components/homepageComponents/styleSelector.vue';
import smallArchCard from '@/components/basicArchCard/smallArchCard.vue';
import ThreeDEarthMap from '@/components/homepageComponents/threeDEarthMap.vue';


</script>

<template>
    <div class="home-page">
        <HeaderWithUser/>
        <div class="mainArea">
            <Timeline :minYear="1100" />
            <StyleSelector/>
            <ThreeDEarthMap/>
        </div>
    </div>
</template>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  width: 100%;
  min-height: 100dvh;
  background-image: url('@/assets/homePageBackground.png');
    background-position: center;
    background-repeat: no-repeat;
    background-size: cover;
}

.mainArea{
    /* height: calc(100vh - 50px); */
    width: 100%;
    height: 100vh;
}


</style>
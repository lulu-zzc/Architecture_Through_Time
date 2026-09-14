<script setup>
import HeaderWithUser from '@/components/headers/headerWithUser.vue';
import Timeline from '@/components/homepageComponents/timeline.vue'
import StyleSelector from '@/components/homepageComponents/styleSelector.vue';
import smallArchCard from '@/components/basicArchCard/smallArchCard.vue';
import ThreeDEarthMap from '@/components/homepageComponents/3DEarthMap.vue';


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
  background-image: url('https://architecture-history-map-web.oss-us-west-1.aliyuncs.com/src/HomePage%20background.png');
    background-position: center;
    background-repeat: no-repeat;
    background-size: cover;
}

.mainArea{
    height: calc(100vh - 50px);
    width: 100%;
}

</style>
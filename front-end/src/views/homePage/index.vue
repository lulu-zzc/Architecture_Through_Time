<script setup>
import {ref, watch, onMounted} from 'vue'
import HeaderWithUser from '@/components/headers/headerWithUser.vue';
import Timeline from '@/components/homepageComponents/timeline.vue'
import StyleSelector from '@/components/homepageComponents/styleSelector.vue';
import smallArchCard from '@/components/basicArchCard/smallArchCard.vue';
import ThreeDEarthMap from '@/components/homepageComponents/threeDEarthMap.vue';
import { searchAllApi } from '@/api/architecture';

const selectedStyles=ref([]);
const startYear=ref(1100);
const endYear=ref(new Date().getFullYear());
const archList=ref([]);

function handleSelect(stylesIds){
    console.log("selectedIdUpdated: ", stylesIds);
    selectedStyles.value=stylesIds;
}

function handleYearChange(years) {
    startYear.value = years.startYear;
    endYear.value = years.endYear;
    console.log("startYearChanged:", startYear.value);
    console.log("endYearChanged:", endYear.value);
}

let latestRequestId = 0

const searchAll = async () => {
    const requestId = ++latestRequestId
    if (
        startYear.value == null ||
        endYear.value == null ||
        startYear.value > endYear.value
    ) {
        archList.value = []
        return
    }
    try {
        const result = await searchAllApi(
            startYear.value,
            endYear.value,
            selectedStyles.value
        )
        if (requestId !== latestRequestId) return
        console.log("back-end Architecture searchAll returned:", result)
        if (result.code) {
            archList.value = result.data
        } else {
            archList.value = []
        }
    } catch (error) {
        if (requestId !== latestRequestId) return
        console.error('searching failed:', error)
        archList.value = []
    }
}

let timer = null
watch(
    [selectedStyles, startYear, endYear],
    () => {
        clearTimeout(timer)
        timer = setTimeout(() => {searchAll()}, 300)
    }
)
</script>

<template>
    <div class="home-page">
        <div class="header-layer">
            <HeaderWithUser />
        </div>
        <div class="mainArea"> 
            
            <div class="timeline-layer">
                <Timeline :minYear="1100" @change="handleYearChange"/>
            </div>
            <div class="style-selector-layer">
                <StyleSelector @change="handleSelect"/>
            </div>
            <ThreeDEarthMap class="earth-layer" :buildings="archList" :startYear="startYear" :endYear="endYear"/>
        </div>

    </div>
</template>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  position: relative;
  width: 100%;
  min-height: 100dvh;
  
  position: relative;
  background-image: url('@/assets/homePageBackground.png');
    background-position: center;
    background-repeat: no-repeat;
    background-size: cover;

}

.mainArea{
    width: 100%;
    height: 100vh;
    position: relative;
} 

.header-layer{
    z-index: 3003;
    top: 0;
    left: 0;
    width: 100%;
}

.earth-layer {
  position: relative;
  z-index: 2000;
}

.timeline-layer {
  position: fixed;
  z-index: 3001;
  pointer-events: auto;
}

.style-selector-layer {
  position: fixed;
  z-index: 3002;
  pointer-events: auto;
}


</style>
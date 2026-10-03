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

//title disappear when mouse moves
const introTitleVisible = ref(true)

let pointerStart = null
const TITLE_DISMISS_DISTANCE = 24

function handlePagePointerMove(event) {
    if (event.pointerType !== 'mouse' || !introTitleVisible.value) return

    if (!pointerStart) {
        pointerStart = { x: event.clientX, y: event.clientY }
        return
    }

    const dx = event.clientX - pointerStart.x
    const dy = event.clientY - pointerStart.y

    if (Math.hypot(dx, dy) >= TITLE_DISMISS_DISTANCE) {
        introTitleVisible.value = false
    }
} 
</script>

<template>
    <div class="home-page" @pointermove="handlePagePointerMove">
        <div class="header-layer">
            <HeaderWithUser />
        </div>
        <div class="mainArea"> 
            <Transition name="intro-title">
                <h1 v-if="introTitleVisible" class="home-title">
                    Architecture<br />
                    Through Time
                    <span class="home-title__ornament" aria-hidden="true"></span>
                </h1>
            </Transition>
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


.home-title {
  position: absolute;
  z-index: 2001;
  top: clamp(28px, 5vh, 70px);
  left: clamp(190px, 17vw, 330px);
  width: max-content;
  margin: 0;

  color: rgba(66, 48, 33, 0.7);
  font-family: "Cormorant Garamond", "Inria Serif", Georgia, serif;
  font-size: clamp(38px, 3.2vw, 56px);
  font-weight: 400;
  line-height: 1.1;
  letter-spacing: -0.025em;

  pointer-events: none;
}

.home-title__ornament {
  position: relative;
  display: block;
  width: min(240px, 90%);
  height: 12px;
  margin-top: 8px;
}

.home-title__ornament::before {
  content: "";
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(
    to right,
    rgba(90, 67, 45, 0.55),
    rgba(90, 67, 45, 0.1)
  );
}

.home-title__ornament::after {
  content: "";
  position: absolute;
  top: 50%;
  left: 18px;
  width: 6px;
  height: 6px;
  background: #80684A;
  transform: translateY(-50%) rotate(45deg);
}

.intro-title-leave-active {
  transition:
    opacity 1200ms cubic-bezier(0.22, 0.61, 0.36, 1),
    transform 1200ms cubic-bezier(0.22, 0.61, 0.36, 1);
}

.intro-title-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
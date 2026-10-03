<script setup>
import { ref } from 'vue';
import Overview from './archCardOverview.vue'
import Influences from './archCardInfluences.vue'
import HistoricalContext from './archCardHistoricalContext.vue'
import Gallery from './archCardGallery.vue'
import RelatedBuildings from './archCardRelatedBuildings.vue'
import Comments from './archCardComments.vue'
import { searchDetailByIdApi } from '@/api/architecture.js';
import { usedetailedArchInfoListStore } from '@/stores/detailedArchInfoListStore';

const detailedArchInfoListStore=usedetailedArchInfoListStore();

//closeCard
const emit = defineEmits(['close'])

//query data from back-end
const props=defineProps({
    idArch:{
        type: Number,
        required: true
    }
});

const archResult=ref(null);
console.log("detailed Info card, id arch"+props.idArch);

const searchDetailById=async()=>{
    if(props.idArch==null||props.idArch<1){
        archResult.value = null;
        return;
    }
    try {
        const result = await searchDetailByIdApi(props.idArch);
        console.log('searching idArch:', props.idArch);
        console.log('back-end returned value:', result);
        if (result.code) {
            archResult.value = result.data;
        } else {
            archResult.value = null;
        }
    } catch (error) {
        console.error('searching failed:', error);
        archResult.value = null;
    }
}

searchDetailById();

//saving architecture
const isSaved = ref(false);
function toggleSave() {
    isSaved.value = !isSaved.value;
}


// sidebar status
const activeSection = ref('Overview');
const sections = [
    'Overview',
    'Influences',
    'Historical Context',
    'Gallery',
    'Related Buildings',
    'Comments'
];

function changeSection(section) {
    activeSection.value = section;
}

const sectionComponents = {
    'Overview':Overview,
    'Influences':Influences,
    'Historical Context': HistoricalContext,
    'Gallery':Gallery,
    'Related Buildings': RelatedBuildings,
    'Comments':Comments
};

//dragging
const detailedArchCard = ref(null);

// const detailedArchCardStyle = ref({ top: '85px', right: '50px'});

const detailedArchCardStyle = ref({
  left: '50%',
  top: '50%',
  transform: 'translate(-50%, -50%)'
});

const startDrag = (event) => {
    if (event.target.closest('input') ||event.target.closest('button')) 
        return;

    const rect = detailedArchCard.value.getBoundingClientRect();

    const startX = event.clientX;
    const startY = event.clientY;

    const startLeft = rect.left;
    const startTop = rect.top;

    // first time dragging
    detailedArchCardStyle.value = {
        left: `${startLeft}px`,
        top: `${startTop}px`
    };

    const onMouseMove = (event) => {
        const dx = event.clientX - startX;
        const dy = event.clientY - startY;

        detailedArchCardStyle.value = {left: `${startLeft + dx}px`, top: `${startTop + dy}px`};
    };

    const onMouseUp = () => {
        document.removeEventListener('mousemove', onMouseMove);
        document.removeEventListener('mouseup', onMouseUp);
    };

    document.addEventListener('mousemove', onMouseMove);
    document.addEventListener('mouseup', onMouseUp);
};


</script>

<template>
    <Teleport to="body">
    <div 
        ref="detailedArchCard"
        class="detailedArchInfoCard"
        :style="detailedArchCardStyle"
        @mousedown="startDrag"
    >
        <div class="header">
            <div class="savingButton">
                <button :class="{ active: isSaved }" @click="toggleSave">
                    <svg viewBox="0 0 100 100"> <polygon points="50,5 61,35 95,35 68,55 78,90 50,70 22,90 32,55 5,35 39,35"/></svg>
                </button>
            </div>
            <div class="titleAndBasicInfo">
                <div class="firstRow">
                    <div class="archName">{{ archResult.name }}</div>
                    <button class="closeCardButton" @click="emit('close')"><el-icon><Close /></el-icon></button>
                </div>
                <div class="location">{{ archResult.location }}</div>
                <div class="style">{{detailedArchInfoListStore.getStyleById(archResult.style).name }}</div>
                <div class="constructionPeriod">{{ archResult.constructionPeriod }}</div>
                <div class="uploaderArea">
                    <div>Uploaded By·</div>
                    <!-- <img src="" alt=""> -->
                    <button class="uploader">
                        <img src="https://pic9.iqiyipic.com/image/20260306/1d/6d/p_9000000001014605_m_601_m4.jpg" alt="">
                        <div class="uploaderText">ZHANGLINGHE</div>
                    </button>
                </div>
            </div>
        </div>

        <div class="body">
            <div class="sideBar">
                <button 
                    v-for="section in sections"
                    :key="section"
                    class="sideBarButton"
                    :class="{active: activeSection === section}"
                    @click="changeSection(section)"
                >
                    {{ section }}
                </button>
            </div>

            <div class="mainArea">
                <component v-if="archResult" :is="sectionComponents[activeSection]" :arch="archResult"/>
            </div>
        </div>
    </div>
    </Teleport>
</template>

<style scoped>
    .detailedArchInfoCard{
        position: fixed;
        z-index: 4000;

        width: min(380px, calc(100vw - 24px));
        height: min(600px, calc(100dvh - 24px));

        border-radius: 16px;
        border: 0.5px solid #C8BBA8;
        background-color: #F0E6D6;
        overflow: hidden;
    }

    .detailedArchInfoCard .header{
        width: 100%;
        height: 87px;
        border: 16px;
        display: flex;

        border-bottom: 1px solid #EDE8E0;
    }

    .detailedArchInfoCard .header .savingButton{
        width: 75px;
        height: 100%;
        display: flex;
        justify-content: flex-end;
    }

    .detailedArchInfoCard .header .savingButton button{
        all:unset;
        width: 18px;
        height: 18px;
        margin-right: 15px;
        margin-top:10px;
    }

    .detailedArchInfoCard .header .savingButton button polygon {
        fill: transparent;     
        stroke: #000000;
        stroke-width: 3;
        transition: 0.2s;
    }

    .detailedArchInfoCard .header .savingButton button.active polygon{
        fill: #E8C040;     
        stroke: #2B2620;
        stroke-width: 5;
        transition: 0.2s;
        animation: pop 0.2s;
    }

    @keyframes pop {
        50% {
            transform: scale(1.2);
        }
    }

    .detailedArchInfoCard .header .titleAndBasicInfo{
        margin-top: 2px;
        display: flex;
        flex-direction: column;
        width: 305px;
    }

    .detailedArchInfoCard .header .titleAndBasicInfo .firstRow{
        display: flex;
        align-items: center;
        width: 100%;
        justify-content: space-between;
    }


    .detailedArchInfoCard .header .titleAndBasicInfo .firstRow .archName{
        font-family: 'Inria Serif', serif;
        color:#2A2018;
        font-size: 20px;
    }

    .detailedArchInfoCard .header .titleAndBasicInfo .firstRow .closeCardButton{
        all: unset;
        width: 15px;
        height: 15px;
        border-radius: 7.5px;
        background-color: #2A201214;
        margin-right: 10px;

        color:#8A7D70;
        font-size: 15px;
    }


    .detailedArchInfoCard .header .titleAndBasicInfo .location,
    .detailedArchInfoCard .header .titleAndBasicInfo .style,
    .detailedArchInfoCard .header .titleAndBasicInfo .constructionPeriod{
        font-family: 'Inria Serif', serif;
        color:#A09080;
        font-size: 11px;
        font-weight: 400;
    }

    .detailedArchInfoCard .header .titleAndBasicInfo .uploaderArea{
        margin-right: 20px;
        align-self: flex-end;
        margin-top: 3px;
        
        font-family: 'Inria Serif', serif;
        color:#C8BBA8;
        font-size: 8px;

        display: flex;
        align-items: center;
    }

    .detailedArchInfoCard .header .titleAndBasicInfo .uploaderArea img{
        width: 16px;
        height: 16px;
        object-fit: cover;
        border:1px solid #E0D5C3;
        border-radius: 8px;
        margin: 0 3px;
    }

    .detailedArchInfoCard .header .titleAndBasicInfo .uploaderArea .uploader{
        all:unset;
        display: flex;
        align-items: center;
    }

    .detailedArchInfoCard .header .titleAndBasicInfo .uploaderArea .uploaderText{
        font-family: 'Inria Serif', serif;
        color:#7A6A54;
        font-size: 7px;
    }

    /* body */
    .detailedArchInfoCard .body{
        width: 100%;
        height: 461px;
        display: flex;
        justify-content: space-between;
    }

    .detailedArchInfoCard .body .sideBar{
        width: 59px;
        border-right: 0.5px solid #EDE8E0;
        border-bottom: 0.5px solid #EDE8E0;
    }

    .detailedArchInfoCard .body .sideBar .sideBarButton{
        all:unset;
        width: 100%;
        height: 76.8px;
        background-color: #E8DCC9;

        font-family: 'Inria Serif', serif;
        color:#8A7D70;
        font-size: 10px;
        text-align: center;

        position:relative;
        transition:
            background-color 0.25s ease,
            color 0.25s ease,
            transform 0.25s ease;
    }

    .detailedArchInfoCard .body .sideBar .sideBarButton.sideBarButton.active{
        border-left: 1.5px solid #C8A830;
        background-color:  #E2D0B2A1;
        color:#2A2018;
        transform:translateX(3px);
    }


    .detailedArchInfoCard .body .mainArea{
        height: 100%;
        width: 316px;
        border-bottom: 0.5px solid #EDE8E0;
    }

    


</style>
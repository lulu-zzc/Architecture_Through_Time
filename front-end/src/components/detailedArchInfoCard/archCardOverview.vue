<script setup>
import { ref, watch } from 'vue'
import { usedetailedArchInfoListStore } from '@/stores/detailedArchInfoListStore';

const detailedArchInfoListStore=usedetailedArchInfoListStore();

const props = defineProps({
    arch: {
        type: Object,
        required: true
    }
});

const portraitWidth = ref(null)

watch(() => props.arch.mainImage, () => {
    portraitWidth.value = null
})

function handleMainImageLoad(event) {
    const { naturalWidth, naturalHeight } = event.currentTarget

    if (naturalWidth >= naturalHeight) {
        portraitWidth.value = null
        return
    }
    
    portraitWidth.value = Math.min(180, 240 * naturalWidth / naturalHeight)
}

</script>

<template>
    <div class="overview">
        <img
            v-if="arch.mainImage"
            :key="arch.mainImage"
            class="mainImage"
            :src="arch.mainImage"
            :alt="arch.name || 'Building cover photo'"
            :style="portraitWidth === null ? null : { width: `${portraitWidth}px` }"
            @load="handleMainImageLoad"
        >

        <div class="group1">
            <h3>Quick Facts</h3>
            <div class="inOneLine">
                <h4>Built: </h4>
                <span>{{props.arch.constructionPeriod}}</span>
            </div>
            <div class="inOneLine">
                <h4>Height: </h4>
                <span>{{ props.arch.height }}</span>
            </div>
            <div class="inOneLine">
                <h4>Visitor Status: </h4>
                <span>{{ detailedArchInfoListStore.visitorStatusList[props.arch.visitorStatus].status }}</span>
            </div>
            <div class="inOneLine">
                <h4>Preservation Status: </h4>
                <span>{{ detailedArchInfoListStore.preservationStatusList[props.arch.preservationStatus].status  }}</span>
            </div>
            <div class="inOneLine">
                <h4>Coordinates: </h4>
                <span> {{props.arch.latitude}}° {{ props.arch.latitude>=0? 'N':'S' }}, 
                    {{props.arch.longitude}}° {{ props.arch.longitude>=0?'E':'W' }}
                </span>
            </div>
        </div>
        
        <div class="group2">
            <h3>Basic Information</h3>
            <div class="inOneLine">
                <h4>Architectural Style:</h4>
                <span>{{detailedArchInfoListStore.getStyleById(props.arch.style).name }}</span>
            </div>
            <div class="inOneLine">
                <h4>Construction Period:</h4>
                <span>{{props.arch.constructionPeriod}}</span>
            </div>
            <div class="inOneLine">
                <h4>Location:</h4>
                <span>{{props.arch.location}}</span>
            </div>
            <div class="inOneLine" v-if="props.arch.preservationCondition!=null&&props.arch.preservationCondition.trim().length > 0">
                <h4>Condition:</h4>
                <span>{{props.arch.preservationCondition}}</span>
            </div>
        </div>


        <div class="group1">
            <h3>Why It Matters</h3>
            <span class="onlySpanInGroup">
                {{ props.arch.summary }}
            </span>
        </div>

        <div class="group2">
            <h3>Famous For</h3>
            <span class="onlySpanInGroup">
                {{props.arch.famousFor }}
            </span>
        </div>

        <div class="group1" v-if="props.arch.achievementList!=null && props.arch.achievementList.length>0">
            <h3>Achievement</h3>
            <div 
                class="numberAndText"
                v-for="(achievement,index) in props.arch.achievementList"
                :key="achievement.id"
            >
                <div class="number">{{index+1}}.</div> 
                {{ achievement.achievement }}
            </div>
        </div>
    </div>
</template>

<style scoped>
    .overview{
        height: 461px;
        width: 316px;
        padding: 5px 10px 10px;
        display: flex;
        flex-direction: column;

        overflow-y: auto;
        scrollbar-color:#C8BBA8 transparent;
    }

    .overview::-webkit-scrollbar-track,
    .overview::-webkit-scrollbar-thumb  {
        background: #E7DDD0;
    }
    
    .overview .mainImage {
        display: block;
        flex-shrink: 0;
        width: 276px;
        max-width: 100%;
        height: auto;
        margin: 5px 5px;
        border-radius: 5px;
    }

    .overview .group1{
        margin-top: 15px;
        background-color: #E9DDCA;
        border-radius: 8px;
        padding: 3px 10px 10px 5px;
        width: fit-content;
    }

    .overview .group2{
        margin-top: 15px;
        border-radius: 8px;
        border: 1px solid #EDE8E0;
        padding: 3px 10px 10px 5px;
        width: fit-content;
    }

    .overview h3{
        all: unset;
        font-family: 'Inria Serif', serif;
        color:#2A2018;
        font-size: 13px;
        font-weight: 700;
    }

    .overview .inOneLine{
        display: flex;
        margin-top: 5px;
    }

    .overview h4{
        font-family: 'Inria Serif', serif;
        color:#8A7D70;
        font-size: 10px;
        display: block;
        font-weight: 400;
    }

    .overview .inOneLine h4{
        margin-right: 10px;
        flex-shrink:0;
    }

    .overview .group1 .inOneLine span,
    .overview .group2 .inOneLine span{
        font-family: 'Inria Serif', serif;
        color:#3A2E1E;
        font-size: 10px;
        display: inline;
    }


    .overview .group1 .onlySpanInGroup,
    .overview .group2 .onlySpanInGroup{
        display: block;
        margin-top: 2px;
        font-family: 'Inria Serif', serif;
        color:#6A5848;
        font-size: 10px;
    }   

    .overview .group1 .numberAndText{
        display: flex;
        font-family: 'Inria Serif', serif;
        color:#6A5848;
        font-size: 10px;
        margin-left: 5px;
        margin-top: 2px;
    }

    .overview .group1 .number{
        margin-right: 3px;
    }

    
    
</style>
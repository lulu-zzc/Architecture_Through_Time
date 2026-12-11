<script setup>
import { ref } from 'vue'

const portraitWidth = ref(null)

function handleInfluenceImageLoad(event) {
    const { naturalWidth, naturalHeight } = event.currentTarget

    portraitWidth.value = naturalWidth < naturalHeight
        ? Math.min(180, 240 * naturalWidth / naturalHeight)
        : null
}

const props = defineProps({
    arch: {
        type: Object,
        required: true
    }
});

const influenceList=props.arch.influenceList;
let description1=null;
let description2=null;
let influenceImage=null;
let keyInfluences=null;


if(influenceList.length>=3){
    if(influenceList[influenceList.length-1].image!=null&&influenceList[influenceList.length-1].image.trim().length>0){
        influenceImage=influenceList[influenceList.length-1].image;
    }
    if(influenceList[influenceList.length-2].description!=null&&influenceList[influenceList.length-2].description.trim().length>0){
        description2=influenceList[influenceList.length-2].description;
    }
    if(influenceList[influenceList.length-3].description!=null&&influenceList[influenceList.length-3].description.trim().length>0){
        description1=influenceList[influenceList.length-3].description;
    }
    keyInfluences=influenceList.slice(0, influenceList.length-3);
}

</script>

<template>
    <div class="influences">
        <img
            v-if="influenceImage"
            class="styleImage"
            :src="influenceImage"
            :alt="props.arch.name"
            :style="portraitWidth === null ? null : { width: `${portraitWidth}px` }"
            @load="handleInfluenceImageLoad"
        >

        <p class="description" v-if="description1!=null&&description1.trim().length>0">
            {{ description1 }}
        </p>

        <div class="influenceCard">
            <h3>Key Influence</h3>
            <ul>
                <li
                    v-for="item in keyInfluences"
                    :key="item" 
                >
                    {{ item.influence }}
                </li>
            </ul>
        </div>

        <p class="description" v-if="description2!=null&&description2.trim().length>0">
            {{ description2 }}
        </p>
    </div>
</template>

<style scoped>
    .influences {
        height: 461px;
        width: 316px;

        box-sizing: border-box;
        padding: 10px 15px 20px;

        overflow-y: auto;
        scrollbar-color: #C8BBA8 transparent;
    }

    .styleImage {
        display: block;
        width: 276px;
        max-width: 100%;
        height: auto;
        border-radius: 8px;
    }

   
    .description {
        margin: 20px 0 0;
        font-family: 'Inria Serif', serif;
        font-size: 11px;
        line-height: 1.25;
        color: #2A2018;
    }

    .influenceCard {
        margin-top: 12px;
        padding: 5px 12px 14px;
        background-color: #E9DDCA;
        border-radius: 10px;
    }

    .influenceCard h3 {
        margin: 0 0 5px;
        font-family: 'Inria Serif', serif;
        font-size: 12px;
        font-weight: 700;

        color: #2A2018;
    }

    .influenceCard ul {
        margin: 0;
        padding-left: 15px;
        list-style: none;
    }

    .influenceCard li {
        position: relative;
        padding-left: 3px;
        margin-bottom: 2px;

        font-family: 'Inria Serif', serif;
        font-size: 10px;
        line-height: 1.2;

        color: #6A5848;
    }

    .influenceCard li::before {
        content: "";

        position: absolute;
        left: -8px;

        /* 控制圆点上下位置 */
        top: 5px;

        width: 2px;
        height: 2px;

        border-radius: 50%;
        background-color: #6A5848;
    }

    .influenceCard li:last-child {
        margin-bottom: 0;
    }

</style>
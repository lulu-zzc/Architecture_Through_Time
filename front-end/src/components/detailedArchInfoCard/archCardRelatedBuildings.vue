<script setup>
import {ref} from 'vue';
import SmallArchCard from '@/components/smallArchCard/smallArchCard.vue';

const activeSection = ref('Style');
const sections = [
    'Style',
    'Historical Period',
    'Location',
    'Architectural Features'
];

function changeSection(section) {
    activeSection.value = section;
}
</script>

<template>
    <div class="relatedBuilding">
        <div class="topBar">
            <button
                v-for="(section) in sections" 
                :key="section"
                :class="{active: activeSection === section}"
                class="topBarButton"
                @click="changeSection(section)"
            >
            {{ section }}
            </button>
        </div>
    </div>

    <!-- <SmallArchCard/> -->

</template>

<style scoped>
    .relatedBuilding{
        height: 461px;
        width: 316px;
        display: flex;
        flex-direction: column;
        justify-content: space-between;

        overflow-y: auto;
        scrollbar-color:#C8BBA8 transparent;
        padding: 0px 10px 10px 5px;
    }

    .relatedBuilding .topBar{
        height: 20px; 
        width: 100%;
        
        display: flex;
        border-bottom: 1px solid #EDE8E0;
    }
    
    .topBarButton {
        all: unset;

        position: relative;

        height: 100%;
        padding: 0 7px;

        cursor: pointer;

        font-family: 'Inria Serif', serif;
        font-size: 10px;
        color: #8A7D70;

        transition:
            color 0.25s ease,
            transform 0.25s ease;
    }

    .topBarButton:hover {
        color: #6F6257;
    }

    .topBarButton.active {
        color: #B8922A;
    }

    .topBarButton::after {
        content: "";

        position: absolute;

        left: 50%;
        bottom: -1px;

        width: 100%;
        height: 2.5px;

        background-color: #B8922A;

        transform: translateX(-50%) scaleX(0);
        transform-origin: center;

        transition: transform 0.28s ease;
    }

    .topBarButton.active::after {
        transform: translateX(-50%) scaleX(1);
    }

    
</style>
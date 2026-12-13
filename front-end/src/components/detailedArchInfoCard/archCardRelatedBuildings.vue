<script setup>
import {ref} from 'vue';
import BigArchCard from '@/components/basicArchCard/bigArchCard.vue';

const props = defineProps({
    arch: {
        type: Object,
        required: true
    }
});

const emit = defineEmits(['open-related'])

const activeSection = ref('Style');
const sections = [
    'Style',
    'Historical Period',
    'Location',
    'Architectural Features'
];

const sectionDataList={
    'Style': props.arch.relatedByStyle,
    'Historical Period': props.arch.relatedByYear,
    'Location': props.arch.relatedByLocation,
    'Architectural Features': props.arch.relatedByFeature
};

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

        <Transition
            name="section-switch"
            mode="out-in"
        >
            <div class="archCardArea" :key="activeSection">   
                <div
                    v-for="(relatedArch, index) in (sectionDataList[activeSection] ?? [])"
                    :key="relatedArch.id"
                    class="archCardItem"
                    :style="{ '--card-index': index }"
                >
                    <BigArchCard
                        :idArch="Number(relatedArch.id)"
                        :openInParent="true"
                        @open-detail="emit('open-related', $event)"
                    />
                </div>
            </div>
        </Transition>
    </div>

</template>

<style scoped>
    .relatedBuilding{
        height: 461px;
        width: 316px;
        display: flex;
        flex-direction: column;
        overflow-y: auto;
        scrollbar-color:#C8BBA8 transparent;
        padding: 0px 10px 10px 5px;
    }

    .relatedBuilding .topBar{
        height: 20px; 
        width: 100%;
        
        display: flex;
        justify-content: space-between;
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

    .archCardArea{
        margin: 10px 0;
        display: flex;   
        flex-direction: column;   
        align-items: center;
        gap:15px;  
        flex:1;
        min-height: 0;
        width: 100%;


        overflow-x: hidden;
        overflow-y: auto;
        
        scrollbar-color:#C8BBA8 transparent;
    }

    .archCardArea .archCardItem{
        position: relative;

        flex: 0 0 135px;

        width: 252px;
        height: 135px;
        min-height: 135px;
    }

    .archCardItem :deep(.bigArchCard) {
        position: relative;

        width: 252px;
        height: 135px;
        min-height: 135px;

        flex-shrink: 0;
    }
    


    .section-switch-enter-active,
    .section-switch-leave-active {
        transition:
            opacity 0.12s ease-out,
            transform 0.16s cubic-bezier(
            0.22,
            1,
            0.36,
            1
            ),
            filter 0.12s ease-out;
    }

    .section-switch-enter-from {
        opacity: 0;

        transform:
            translateX(6px)
            translateY(2px);

        filter: blur(1px);
    }

    .section-switch-enter-to {
        opacity: 1;
        transform: translate(0, 0);
        filter: blur(0);
    }

    .section-switch-leave-from {
        opacity: 1;
        transform: translate(0, 0);
        filter: blur(0);
    }

    .section-switch-leave-to {
        opacity: 0;

        transform:
            translateX(-5px)
            translateY(-1px);

        filter: blur(0.8px);
    }

    .section-switch-enter-active .archCardItem {
        animation:
            arch-card-enter
            0.2s
            cubic-bezier(0.22, 1, 0.36, 1)
            both;

        animation-delay:
            calc(var(--card-index) * 15ms);
    }

    @keyframes arch-card-enter {
        from {
            opacity: 0;

            transform:
            translateY(6px)
            scale(0.99);
        }

        to {
            opacity: 1;

            transform:
            translateY(0)
            scale(1);
        }
    }
</style>
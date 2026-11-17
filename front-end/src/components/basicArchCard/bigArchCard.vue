<script setup>
import { ref , onMounted, watch} from 'vue';
import GlowDot from '../glowDot/glowDot.vue';
import { searchByIdsApi } from '@/api/architecture';
import { usedetailedArchInfoListStore } from '@/stores/detailedArchInfoListStore';
import DetailedArchInfoCard from '@/components/detailedArchInfoCard/detailedArchInfoCard.vue'

const props = defineProps({
    idArch: {
        type: Number,
        required: true
    },
    openInParent: {
        type: Boolean,
        default: false
    }
});

const emit = defineEmits(['open-detail'])

const isVisibleDetailedArchCard= ref(false);

function handleCloseDetailedArchCard(){
    isVisibleDetailedArchCard.value=false;
}

function showDetailedArchCard() {
    if (props.openInParent) {
        emit('open-detail', props.idArch)
        return
    }
    isVisibleDetailedArchCard.value = true
}

const detailedArchInfoListStore=usedetailedArchInfoListStore();

const archResult=ref(null);

const loading = ref(false);
const searchById=async()=>{
    if(props.idArch==null||props.idArch<1){
        archResult.value=null;
        return;
    }
    loading.value=true;
    try{
        const result=await searchByIdsApi(props.idArch);
        console.log("searching id: "+ props.idArch);
        console.log("searchByIds back-end returned value: ", result);
        if(result.code){
            archResult.value=result.data[0];
        }else{
            archResult.value=null;
        }
    }catch(error){
        console.error("searchByIds failed: ", error);
        archResult.value=null;
    }finally {
        loading.value=false;
    }
}

searchById();
</script>

<template>
    <div class="bigArchCard" v-if="!loading && archResult!=null">
        <img class="bigArchCard__frame"
            :src="detailedArchInfoListStore.getStyleById(archResult.style).borderImage"
            alt="Architecture card frame"
            aria-hidden="true"
        />  

        <div class="bigArchCard__content">
            <img class="bigArchCard__photo" 
                :src="archResult.mainImage" 
                :alt="archResult.name+' image'"
            />  
            <div class="bigArchCard__rightSide">
                <section class="bigArchCard__info">
                    <h2 class="bigArchCard__title">{{ archResult.name }}</h2> 
                    <div class="bigArchCard__meta">
                        <!-- style -->
                        <div class="bigArchCard__row">
                            <span class="bigArchCard__dotSlot"><GlowDot :type="detailedArchInfoListStore.getStyleById(archResult.style).id" /></span>
                            <span class="bigArchCard__row__text">{{ detailedArchInfoListStore.getStyleById(archResult.style).name }}</span>
                        </div>

                        <!-- year -->
                        <div class="bigArchCard__row">
                            <el-icon><Calendar /></el-icon>
                            <span class="bigArchCard__row__text">{{ archResult.constructionPeriod }}</span>
                        </div>

                        <!-- location -->
                        <div class="bigArchCard__row ">
                            <el-icon><Location /></el-icon>
                            <span class="bigArchCard__row__text">{{ archResult.location }}</span>
                        </div>
                    </div>
                </section>

                <button class="bigArchCard__detail" @click="showDetailedArchCard">
                    <span>Detail</span>
                    <el-icon :style="{color:detailedArchInfoListStore.getStyleById(archResult.style)?.color || '#C03858'}"
                    ><Right /></el-icon>
                </button>
            </div>    
        </div>
    </div>

    <DetailedArchInfoCard
        v-if="isVisibleDetailedArchCard && !openInParent"
        :idArch="props.idArch"
        @close="handleCloseDetailedArchCard"
    />
</template>

<style scoped>
    .bigArchCard {
        position: relative;
        width: 252px;
        height: 135px;
        font-family: "Inria Serif", serif;
        filter: drop-shadow(3px 3px 0 rgb(76 58 42 / 13%));
        display: flex;

        overflow: hidden;
        flex: 0 0 135px;
        flex-shrink: 0;
    }

    .bigArchCard__frame {
        justify-self: center;
        align-self: center;
        width: 100%;
        height: 100%;
        object-fit: cover;
        z-index: 0;
    }

    .bigArchCard__content {
        position: absolute;
        z-index: 1;
        display: flex;
        width: 100%;
        height: 100%;
    }

    .bigArchCard__photo {
        display: block;
        width: 79px;
        height: 73%;
        border-radius: 2px;
        object-fit: cover;
        margin-left: 15px;
        margin-bottom: 3px;
        align-self: center;
    }

    .bigArchCard__rightSide{
        padding: 5px 3px 10px 5px;
        width: 61%;
        position: relative;
    }

    .bigArchCard__close {
        all:unset;
        position: absolute;
        z-index: 2;
        top:0;
        right:0;
        font-size: 16px;
        margin: 8px 8px 0 0; 
    }

    .bigArchCard__info {
        display: flex;
        flex-direction: column;
        height: 74%;
        margin-top: 18px;
        margin-right: 3px;
    }

    .bigArchCard__title {
        color:#2A2018;
        font-size: 14px;
        font-weight: 400;
        margin-left: 6px;

        overflow: hidden;
        line-height: 18px; 
        text-overflow: ellipsis;
        white-space: nowrap;

        width: calc(100% -3px);
        max-width: calc(100% -3px);
        min-width: 0;
        box-sizing: border-box;
        flex-shrink: 0;
    }

    .bigArchCard__meta {
        width: auto;
        padding-bottom: 4px;
        border-bottom: 0.8px solid #E0D8C8;
        overflow: hidden;
        padding-top: 5px;
    }

    .bigArchCard__row {
        display: flex;
        align-items: center;
        line-height: 1.08;
        margin-bottom: 3px;
    }

    .bigArchCard__row__text{
        color:#6A5848;
        font-size: 11px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap; 
    }

    .bigArchCard__dotSlot {
        position: relative;

        display: inline-block;
        flex: 0 0 20px;

        width: 28px;
        height: 15px;

        overflow: visible;
        margin-right: 3px;
    }

    .bigArchCard__dotSlot :deep(.glow-dot) {
        position: absolute;
        top: 50%;
        left: 55%;

        width: 20px;
        height: 20px;

        transform: translate(-50%, -50%);
    }

    .bigArchCard__row .el-icon{
        color:#A09080;
        font-size: 10px;
        margin-left:6px;
        margin-right: 7.5px;
    }
    
    .bigArchCard__icon {
        width: 44px;
        height: 44px;
        flex: 0 0 44px;
        color: var(--card-icon);
    }

/* detail button animation */
    .bigArchCard__detail {
        all: unset;

        position: absolute;
        right: 15px;
        bottom: 14px;
        z-index: 1;

        display: inline-flex;
        align-items: center;
        gap: 3px;

        padding: 3px 5px;
        border-radius: 999px;

        color: #5a4838;
        font-family: inherit;
        font-size: 11px;
        line-height: 1;

        cursor: pointer;
        user-select: none;
        isolation: isolate;

        transition:
            color 0.2s ease,
            transform 0.2s ease;
    }

    .bigArchCard__detail::before {
        content: "";

        position: absolute;
        z-index: -1;
        inset: 0;

        border-radius: inherit;

        background: color-mix(
            in srgb,
            var(--detail-color) 12%,
            transparent
        );

        opacity: 0;
        transform: scale(0.65);

        transition:
            opacity 0.22s ease,   
            transform 0.25s cubic-bezier(
            0.34,
            1.56,
            0.64,
            1
            );
        }
        .bigArchCard__detail span {
        display: inline-block;

        transition:
            color 0.2s ease,
            transform 0.2s ease;
    }

    .bigArchCard__detail .el-icon {
        color: var(--detail-color);
        transform-origin: center;

        transition:
            color 0.2s ease,
            transform 0.2s ease;
    }


    .bigArchCard__detail:hover {
        color: var(--detail-color);
        transform: translateY(-1px);
    }

    .bigArchCard__detail:hover::before {
        opacity: 1;
        transform: scale(1);
    }


    .bigArchCard__detail:hover span {
        transform: translateX(-1px);
    }

    .bigArchCard__detail:hover .el-icon {
        animation: detail-arrow-bounce 0.65s
            cubic-bezier(0.34, 1.56, 0.64, 1);
    }

    .bigArchCard__detail:active {
        transform:
            translateY(1px)
            scale(0.92);
    }

    .bigArchCard__detail:focus-visible {
        outline: 1.5px solid var(--detail-color);
        outline-offset: 2px;
    }

    @keyframes detail-arrow-bounce {
        0% {
            transform: translateX(0);
        }

        35% {
            transform:
            translateX(4px)
            rotate(-6deg);
        }

        60% {
            transform:
            translateX(1px)
            rotate(3deg);
        }

        80% {
            transform:
            translateX(3px)
            rotate(-2deg);
        }

        100% {
            transform:
            translateX(0)
            rotate(0);
        }
    }

    @media (prefers-reduced-motion: reduce) {
        .bigArchCard__detail,
        .bigArchCard__detail::before,
        .bigArchCard__detail span,
        .bigArchCard__detail .el-icon {
            transition: none;
            animation: none;
        }
    }

</style>
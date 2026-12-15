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
    }
});

const isVisibleDetailedArchCard= ref(false);

function handleCloseDetailedArchCard(){
    isVisibleDetailedArchCard.value=false;
}

function showDetailedArchCard(){
    isVisibleDetailedArchCard.value=true;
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

const emit = defineEmits(['close'])
function closeSmallArchCard() {
  emit('close', props.idArch)
}

watch(
  () => props.idArch,
  () => searchById(),
  { immediate: true },
)

</script>

<template>
    <div class="smallArchCard" v-if="!loading && archResult!=null">
        <img class="smallArchCard__frame"
            :src="detailedArchInfoListStore.getStyleById(archResult.style)?.borderImage"
            alt="Architecture card frame"
            aria-hidden="true"
        />  

        <div class="smallArchCard__content">
            <img class="smallArchCard__photo" 
                :src="archResult.mainImage" 
                :alt="archResult.name+' image'"
            />  
            <div class="smallArchCard__rightSide">
                <button class="smallArchCard__close" 
                    :style="{color:detailedArchInfoListStore.getStyleById(archResult.style)?.color || '#C03858'}"
                    @click.stop="closeSmallArchCard"
                >
                ×</button>
                <section class="smallArchCard__info">
                    <h2 class="smallArchCard__title" :title="archResult.name">
                        <span class="smallArchCard__titleText">{{ archResult.name }}</span>
                    </h2>
                    <div class="smallArchCard__meta">
                        <!-- style -->
                        <div class="smallArchCard__row">
                            <span class="smallArchCard__dotSlot"><GlowDot :type="detailedArchInfoListStore.getStyleById(archResult.style).id" /></span>
                            <span class="smallArchCard__row__text">{{ detailedArchInfoListStore.getStyleById(archResult.style).name }}</span>
                        </div>

                        <!-- year -->
                        <div class="smallArchCard__row">
                            <el-icon><Calendar /></el-icon>
                            <span class="smallArchCard__row__text">{{ archResult.constructionPeriod }}</span>
                        </div>

                        <!-- location -->
                        <div class="smallArchCard__row ">
                            <el-icon><Location /></el-icon>
                            <span class="smallArchCard__row__text">{{ archResult.location }}</span>
                        </div>
                    </div>
                </section>

                <button
                    class="smallArchCard__detail"
                    type="button"
                    :style="{
                        '--detail-color':
                        detailedArchInfoListStore.getStyleById(
                            archResult.style
                        )?.color || '#C03858'
                    }"
                    @click="showDetailedArchCard"
                >
                    <span>Detail</span>
                    <el-icon :style="{color:detailedArchInfoListStore.getStyleById(archResult.style)?.color || '#C03858'}"
                    ><Right /></el-icon>
                </button>
            </div>    
        </div>
    </div>

    <DetailedArchInfoCard 
        :idArch="props.idArch"
        v-if="isVisibleDetailedArchCard" 
        @close="handleCloseDetailedArchCard"
    />
</template>

<style scoped>
    .smallArchCard {
        position: relative;
        isolation: isolate;
        display: flex;
        overflow: hidden;

        width: 180px;
        height: 90px;

        font-family: "Inria Serif", serif;
    }

    .smallArchCard__frame {
        position: absolute;
        inset: 0;
        z-index: 0;

        width: 100%;
        height: 100%;
        object-fit: cover;
    }

    
    .smallArchCard__content {
        position: absolute;
        z-index: 2;
        inset: 0;

        display: flex;
        width: 100%;
        height: 100%;
    }

    .smallArchCard__content::after{
        content: "";
        position: absolute;
        inset: 0px 2px 1px;
        z-index: 1;

        background: rgba(213, 183, 141, 0.3);
        pointer-events: none;
    }

    .smallArchCard__photo {
        display: block;
        width: 49px;
        height: 75%;
        border-radius: 2px;
        object-fit: cover;
        margin-left: 15px;
        margin-bottom: 3px;
        align-self: center;
    }

    .smallArchCard__rightSide{
        padding: 5px 3px 10px 5px;
        width: 61%;
        position: relative;
    }

    .smallArchCard__close {
        all:unset;
        position: absolute;
        z-index: 2;
        top:0;
        right:0;
        font-size: 12px;
        margin: 2px 4px 0 0; 
        cursor: pointer;
    }

    .smallArchCard__info {
    display: flex;
    flex-direction: column;
    height: 78%;
    margin-top: 4px;
    margin-right: 3px;
    }

    .smallArchCard__title {
    width: calc(100% - 6px);
    min-width: 0;
    height: 22px;
    flex: 0 0 22px;
    margin: 0 0 0 6px;
    display: flex;
    align-items: center;
    color: #2a2018;
    font-weight: 400;
    }

    .smallArchCard__titleText {
    width: 100%;
    min-width: 0;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
    overflow: hidden;
    overflow-wrap: anywhere;
    white-space: normal;
    font-size: 10px;
    line-height: 13px;
    }

    .smallArchCard__meta {
    width: auto;
    padding-top: 1px;
    padding-bottom: 7px;
    border-bottom: 0.8px solid #e0d8c8;
    overflow: hidden;
    }

    .smallArchCard__row {
    display: flex;
    align-items: center;
    line-height: 1.08;
    margin-bottom: 1px;
    }

    .smallArchCard__row__text{
        color:#6A5848;
        font-size: 8px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap; 
    }

    .smallArchCard__dotSlot {
        position: relative;

        display: inline-block;
        flex: 0 0 20px;

        width: 20px;
        height: 11px;

        overflow: visible;
    }

    .smallArchCard__dotSlot :deep(.glow-dot) {
        position: absolute;
        top: 50%;
        left: 50%;

        width: 20px;
        height: 20px;

        transform: translate(-50%, -50%);
    }

    .smallArchCard__row .el-icon{
        color:#A09080;
        font-size: 8px;
        margin-left:6px;
        margin-right: 5.5px;
    }
    
    .smallArchCard__icon {
        width: 44px;
        height: 44px;
        flex: 0 0 44px;
        color: var(--card-icon);
    }

    /* detail button animation */
    .smallArchCard__detail {
        all: unset;

        position: absolute;
        right: 0;
        z-index: 1;

        display: inline-flex;
        align-items: center;
        gap: 2px;

        margin-top: 3px;
        margin-right: 10px;
        padding: 2px 3px;

        border-radius: 999px;

        color: #5a4838;
        font-family: inherit;
        font-size: 8px;
        line-height: 1;

        cursor: pointer;
        user-select: none;
        isolation: isolate;

        transition:
            color 0.2s ease,
            transform 0.2s ease;
    }


    .smallArchCard__detail::before {
        content: "";

        position: absolute;
        z-index: -1;
        inset: 0;

        border-radius: inherit;

        opacity: 0;
        transform: scale(0.65);

        transition:
            opacity 0.2s ease,
            transform 0.25s cubic-bezier(
            0.34,
            1.56,
            0.64,
            1
            );
    }


    .smallArchCard__detail span {
        display: inline-block;

        transition:
            color 0.2s ease,
            transform 0.2s ease;
    }

    .smallArchCard__detail .el-icon {
        flex: 0 0 auto;

        color: var(--detail-color);
        transform-origin: center;

        transition:
            color 0.2s ease,
            transform 0.2s ease;
    }


    .smallArchCard__detail:hover {
        transform: translateY(-1px);
    }


    .smallArchCard__detail:hover::before {
        opacity: 1;
        transform: scale(1);
    }


    .smallArchCard__detail:hover span {
        transform: translateX(-1px);
    }


    .smallArchCard__detail:hover .el-icon {
        animation: small-detail-arrow-bounce 0.65s
            cubic-bezier(0.34, 1.56, 0.64, 1);
    }

    .smallArchCard__detail:active {
        transform:
            translateY(1px)
            scale(0.92);
    }

    .smallArchCard__detail:focus-visible {
        outline: 1px solid var(--detail-color);
        outline-offset: 1px;
    }

    @keyframes small-detail-arrow-bounce {
        0% {
            transform: translateX(0);
        }

        35% {
            transform:
            translateX(3px)
            rotate(-6deg);
        }

        60% {
            transform:
            translateX(1px)
            rotate(3deg);
        }

        80% {
            transform:
            translateX(2px)
            rotate(-2deg);
        }

        100% {
            transform:
            translateX(0)
            rotate(0);
        }
        }

        @media (prefers-reduced-motion: reduce) {
        .smallArchCard__detail,
        .smallArchCard__detail::before,
        .smallArchCard__detail span,
        .smallArchCard__detail .el-icon {
            transition: none;
            animation: none;
        }
    }
</style>
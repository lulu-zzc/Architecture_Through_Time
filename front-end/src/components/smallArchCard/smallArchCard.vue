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

searchById();
</script>

<template>
    <div class="smallArchCard" v-if="!loading && archResult!=null">
        <img class="smallArchCard__frame"
            :src="detailedArchInfoListStore.getStyleById(archResult.style).borderImage"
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
                >
                ×</button>
                <section class="smallArchCard__info">
                    <h2 class="smallArchCard__title">{{ archResult.name }}</h2> 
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

                <button class="smallArchCard__detail" @click="showDetailedArchCard()">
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
        width: 180px;
        height: 90px;
        font-family: "Inria Serif", serif;
        filter: drop-shadow(3px 3px 0 rgb(76 58 42 / 13%));
        position: fixed;
        display: flex;

        overflow: hidden;
    }

    .smallArchCard__frame {
        justify-self: center;
        align-self: center;
        width: 100%;
        height: 100%;
        object-fit: cover;
        z-index: 0;
    }

    .smallArchCard__content {
        position: absolute;
        z-index: 1;
        display: flex;
        width: 100%;
        height: 100%;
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
    }

    .smallArchCard__info {
        display: flex;
        flex-direction: column;
        height: 74%;
        margin-top: 8px;
        margin-right: 3px;
    }

    .smallArchCard__title {
        color:#2A2018;
        font-size: 9px;
        font-weight: 400;
        margin-left: 6px;

        overflow: hidden;
        line-height: 12px; 
        text-overflow: ellipsis;
        white-space: nowrap;

        width: calc(100% -3px);
        max-width: calc(100% -3px);
        min-width: 0;
        box-sizing: border-box;
        flex-shrink: 0;
    }

    .smallArchCard__meta {
        width: auto;
        padding-bottom: 4px;
        border-bottom: 0.8px solid #E0D8C8;
        overflow: hidden;
        padding-top: 5px;
    }

    .smallArchCard__row {
        display: flex;
        align-items: center;
        line-height: 1.08;
        margin-bottom: 2px;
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

    .smallArchCard__detail {
        all:unset;
        position: absolute;
        right:0;
        display: inline-flex;
        align-items: center;
        gap: 2px;
        margin-top: 2px;
        margin-right: 10px;
        font-family: inherit;
        background: transparent;
        color: #5A4838;
        font-size: 8px;
    }

    .smallArchCard__detail .el-icon{
        color:#C03858;
    }

</style>
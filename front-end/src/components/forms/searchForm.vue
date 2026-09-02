<script setup>
import {ref, watch, onMounted, onBeforeUnmount} from 'vue';
import {searchByNameApi, searchByIdsApi} from '@/api/architecture';
import { useSearchArchStore } from '@/stores/searchArchStore';
import DetailedArchInfoCard from '../detailedArchInfoCard/detailedArchInfoCard.vue';

const searchArchStore=useSearchArchStore();

//dragging
const searchForm = ref(null);

const searchFormStyle = ref({ top: '70px', right: '20px'});

const startDrag = (event) => {
    if (event.target.closest('input') ||event.target.closest('button')) 
        return;

    const rect = searchForm.value.getBoundingClientRect();

    const startX = event.clientX;
    const startY = event.clientY;

    const startLeft = rect.left;
    const startTop = rect.top;

    // first time dragging
    searchFormStyle.value = {
        left: `${startLeft}px`,
        top: `${startTop}px`
    };

    const onMouseMove = (event) => {
        const dx = event.clientX - startX;
        const dy = event.clientY - startY;

        searchFormStyle.value = {left: `${startLeft + dx}px`, top: `${startTop + dy}px`};
    };

    const onMouseUp = () => {
        document.removeEventListener('mousemove', onMouseMove);
        document.removeEventListener('mouseup', onMouseUp);
    };

    document.addEventListener('mousemove', onMouseMove);
    document.addEventListener('mouseup', onMouseUp);
};

//searching
const searchName=ref('');
const resultArchList=ref([]);

const suggestionArchIds=[1,2,3,4];
const suggestedArchList=ref([]);

const searchByName=async()=>{
    if(!searchName.value.trim()){
        resultArchList.value = [];
        return;
    }
    try {
        const result = await searchByNameApi(searchName.value.trim());
        console.log('searching value:', searchName.value);
        console.log('back-end returned value:', result);
        if (result.code) {
            resultArchList.value = result.data;
        } else {
            resultArchList.value = [];
        }
    } catch (error) {
        console.error('searching failed:', error);
        resultArchList.value = [];
    }
}

let timer = null;  //debounce
watch(searchName,(newVal, oldVal)=>{
    clearTimeout(timer);
    timer = setTimeout(() => {
        searchByName();
    }, 300);
});

onBeforeUnmount(() => {
    clearTimeout(timer);
});

//suggestion
const searchSuggestion=async()=>{
    try{
        const result=await searchByIdsApi(suggestionArchIds);
        console.log('search suggested architecture id:', suggestionArchIds.value);
        console.log('back-end returned value:', result);
        if(result.code){
            suggestedArchList.value = result.data;
        } else {
            suggestedArchList.value = [];
        }
    }catch (error) {
        console.error('searching failed:', error);
        suggestedArchList.value = [];
    }
}

onMounted(()=>{
  searchSuggestion(); 
})

//Detailed Arch Card
const selectedIdArch=ref(null);

const openDetailedArchCard=(idArch)=>{
    selectedIdArch.value=idArch;
};

const closeDetailedArchCard=()=>{
    selectedIdArch.value=null;
};

</script>

<template>
    <div ref="searchForm"
    class="searchForm"
    :style="searchFormStyle"
    @mousedown="startDrag"
    v-if="searchArchStore.searchFormVisible"
    >
        <div class="searchFormHeader" >
            <div class="searchArea">
                <button @click="searchByName()" class="searchButton"><el-icon><Search /></el-icon></button>
                <input type="text" placeholder="Search architecture..." v-model="searchName">
            </div>
            <button class="closeFormButton" @click="searchArchStore.closeSearchForm()"><el-icon><CloseBold /></el-icon></button>
        </div>

        <!-- suggestions when search nothing -->
        <div class="searchInfo" v-show="!searchName">
            <div class="infoTitle">SUGGESTIONS</div>

            <button 
                class="archInfoCard" 
                v-for="(arch) in suggestedArchList" 
                :key="arch.id"
                @click="openDetailedArchCard(arch.id)" 
            >
                <img class="archInfoImg" :src="arch.mainImage" :title="arch.name">
                <div class="archInfo">
                    <div class="archName">{{ arch.name }}</div>
                    <div class="archPosition">{{ arch.location }}</div>
                </div>
            </button>
        </div>

        <!-- searchResult -->
        <div class="searchInfo" v-show="searchName">
            <div class="infoTitle">RESULTS</div>

            <!-- no searching results -->
            <div class="noSearchResult" v-show="resultArchList.length===0">
                <img src="https://architecture-history-map-web.oss-us-west-1.aliyuncs.com/src/no%20searching%20result.jpg" alt="NO Results">
                <div class="noResultTitle">No results for “{{searchName}}”</div>
                <div class="noResultNote">Check the spelling, try a more common name,</div>
                <div class="noResultNote">or search by style or place.</div>
            </div>

            <!-- have searching results -->
            <div class="archList" v-show="resultArchList.length>0">
                <button 
                    class="archInfoCard" 
                    v-for="(arch) in resultArchList" 
                    :key="arch.id"
                    @click="openDetailedArchCard(arch.id)" 
                >
                    <img class="archInfoImg" :src="arch.mainImage" :title="arch.name"> 
                    <div class="archInfo">
                        <div class="archName">{{ arch.name }}</div>
                        <div class="archPosition">{{ arch.location }}</div>
                    </div>
                </button>
            </div>
        </div>
    </div>

    <DetailedArchInfoCard 
        :idArch="selectedIdArch"
        v-if="selectedIdArch!=null"
        @close="closeDetailedArchCard()"
    />
</template>

<style scoped>
    .searchForm{
        width: 520px;
        height: 287px;
        background-color: #FAF6F0;
        border-radius: 15px;
        border: 1.5px solid #E7DDD0;

        display: flex;
        flex-direction: column;
        position: fixed;
        z-index: 1000;
    }

    .searchFormHeader{
        width: 520px;
        padding: 0px 10px 3px;
        display:flex;
        border-bottom: 1px solid #EFE7DA;
    }

    .searchForm .closeFormButton{
        all:unset;
        color:#6B5A45;
        font-size: 12px;
        align-self: flex-start;
        justify-self: flex-end;
        padding-top: 5px;
    }

    .searchForm .searchArea{
        display: flex;
        align-items: center;
        padding-top: 10px;
    }

    .searchForm .searchArea .searchButton{
        all:unset;
        color:#9A8F80;
        font-size: 20px; 
    }

    .searchArea input[type="text"]{
        all: unset;
        width: 450px;
        padding-bottom: 5px;
        padding-left: 10px;

        color: #6B5A45;
        font-family: 'Inria Serif', sans-serif;
        font-size: 15px;
        font-weight: 400;
    }

    .searchArea input[type="text"]::placeholder{
        color: #A89C8C;
        font-family: 'Inria Serif', sans-serif;
        font-size: 13px;
        font-weight: 400;
        text-align: left;
    }

    .searchInfo{
        margin: 15px 15px;
    }

    .searchInfo .infoTitle{
        color:#A89C8C;
        font-family: 'Inria Serif', sans-serif;
        font-weight: 700;
        font-size: 12px;
        margin-bottom: 10px;
    }

    .searchInfo .archInfoCard{
        all: unset;
        height: 36px;
        display: flex;
        align-items:center;
        margin-bottom: 10px;
    }

    .searchInfo .archList {
        max-height: 180px;
        margin-bottom: 10px;
        overflow-y: auto;
    }

    .searchInfo .archInfoCard .archInfoImg{
        width: 36px;
        height: 36px;
        border-radius: 5px;
        object-fit: cover;
    }

    .searchInfo .archInfoCard .archInfo{
        margin-left: 15px;
    }

    .searchInfo .archInfoCard .archInfo .archName{
        color: #2B2620;
        font-family: 'Inria Serif', sans-serif;
        font-size: 14px;
        font-weight: 700;
    }

    .searchInfo .archInfoCard .archInfo .archPosition{
        color: #A89C8C;
        font-family: 'Inria Serif', sans-serif;
        font-size: 12px;
        font-weight: 400;
    }

    .noSearchResult{
        display: flex;
        flex-direction: column;
        align-items: center;
    }

    .noSearchResult img{
        width: 280px;
        margin: 10px 0;
    }
    
    .noSearchResult .noResultTitle{
        color: #2C2A22;
        font-family: 'Inria Serif', sans-serif;
        font-size: 14px;
        margin-bottom: 5px;
    }

    .noSearchResult .noResultNote{
        color: #948C74;
        font-family: 'Inria Serif', sans-serif;
        font-size: 11px;
    }

    .detailedArchInfoCard {
        position: fixed;
        z-index: 1100;
    }
</style>
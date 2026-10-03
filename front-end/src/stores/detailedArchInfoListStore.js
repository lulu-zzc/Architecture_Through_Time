import {ref, computed} from 'vue';
import { defineStore} from 'pinia';
import { searchAllApi } from '@/api/style';

const visitorStatusList=[
    {"id":0, "status": "None"},
    {"id":1, "status": "Open"},
    {"id":2, "status": "Partially Open"},
    {"id":3, "status": "Closed"},
    {"id":4, "status": "Private Access"}
];

const preservationStatusList=[
    {"id":0, "status": "None"},
    {"id":1, "status": "Original"},
    {"id":2, "status": "Restored"},
    {"id":3, "status": "Under Restoration"},
    {"id":4, "status": "Reconstructed"},
    {"id":5, "status": "Ruins"},
    {"id":6, "status": "Destroyed"}
];

const styleList=ref([]);

/* 当前是否正在请求。*/
const styleLoading = ref(false)

/* 是否已经成功加载过。*/
const styleLoaded = ref(false)

const searchAllStyle=async(force = false)=>{
    if (styleLoading.value) return;
    if (styleLoaded.value && !force) return;

    styleLoading.value = true
    try {
        const result = await searchAllApi();
        console.log('searchAllStyle back-end returned value:', result);
        if (result.code) {
            styleList.value = result.data;
            styleLoaded.value = true;
        } else {
            styleList.value = null;
            styleLoaded.value = false;
        }
    } catch (error) {
        console.error('searching failed:', error);
        styleList.value = null;
        styleLoaded.value = false;
        styleError.value = error;
    }finally {
        styleLoading.value = false;
    }
};

function getStyleById(styleId) {
    if (styleId==null) return null;
    for (const style of styleList.value) {
        if (style.id == styleId) {
            return style;
        }
    }
    return null;  
}

export const usedetailedArchInfoListStore=defineStore('detailedArchInfoListStore', ()=>{
    return {
        styleList, visitorStatusList, preservationStatusList, 
        searchAllStyle, styleLoaded, styleLoading,
        getStyleById
    };
});
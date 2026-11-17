import request from '@/utils/request';

export const reportApi=(idGallery, reason, note)=>{
    return request.post('/report',{idGallery, reason, note})
}
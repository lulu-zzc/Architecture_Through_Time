import request from '@/utils/request';

export const searchByIdsApi=(ids)=>{
    return request.get(`/user/search/batch?ids=${ids}`);
}

export const searchByIdApi=(id)=>{
    return request.get(`/user/search?id=${id}`);
}
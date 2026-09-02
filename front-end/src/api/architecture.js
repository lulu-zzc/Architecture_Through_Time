import request from '@/utils/request';

export const searchByNameApi =(name)=>{
    return request.get(`/architecture/search?name=${name}`);
}

export const searchByIdsApi =(ids)=>{
    return request.get(`/architecture/informationCard?ids=${ids}`);
}

export const searchDetailByIdApi=(id)=>{
    return request.get(`/architecture/detail/${id}`);
}

import request from '@/utils/request';

export const searchAllApi=(startYear, endYear, style)=>{
    return request.get(`/architecture?startYear=${startYear}&endYear=${endYear}&style=${style}`);
}

export const searchByNameApi =(name)=>{
    return request.get(`/architecture/search?name=${name}`);
}

export const searchByIdsApi =(ids)=>{
    return request.get(`/architecture/informationCard?ids=${ids}`);
}

export const searchDetailByIdApi=(id)=>{
    return request.get(`/architecture/detail/${id}`);
}

export const searchAllByUserApi=(page) => {
    return request.get('/architecture/user', {params: { page } })
}

export const searchSuggestionsApi = () => {
    return request.get('/architecture/suggestions');
};


import request from '@/utils/request';

export const insertApi = (idArch) => {
    return request.post('/savedArchitecture', {idArch})
}

export const deleteApi=(id)=>{
    return request.delete(`/savedArchitecture?id=${id}`);
}

export const haveSavedArchApi=(idArch)=>{
    return request.get(`/savedArchitecture/haveSavedArch?idArch=${idArch}`)
}

export const searchByUserApi=(page)=>{
    return request.get(`/savedArchitecture?page=${page}`)
}

export const deleteAllApi=()=>{
    return request.delete(`/savedArchitecture/all`)
}
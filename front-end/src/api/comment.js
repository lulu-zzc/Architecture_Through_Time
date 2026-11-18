import request from '@/utils/request';

export const insertApi = (idArch, comment) => {
    return request.post('/comment', { idArch, comment })
}

export const deleteApi=(id)=>{
    return request.delete(`/comment?id=${id}`);
}

export const searchByUserApi=(page)=>{
    return request.get(`/comment/user?page=${page}`)
}
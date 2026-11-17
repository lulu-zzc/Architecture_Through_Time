import request from '@/utils/request';

export const likeImageApi=(idGallery)=>{
    return request.post(`/likedImage/${idGallery}`);
}

export const dislikeImageApi=(idGallery)=>{
    return request.delete(`/likedImage/${idGallery}`);
}

export const getMyLikedImagesPageApi = (page) => {
    return request.get(`/likedImage?page=${page}`)
}

export const deleteAllApi=()=>{
    return request.delete(`/likedImage/all`)
}
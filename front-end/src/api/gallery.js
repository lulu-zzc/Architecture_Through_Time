import request from '@/utils/request';

export const insertGalleryApi=(idArch, image, caption, uploaderId, source)=>{
    return request.post('/gallery',{idArch, image, caption, uploaderId, source})
}

export const deleteGalleryApi=(idGallery)=>{
    return request.delete(`/gallery/${idGallery}`)
}

export const searchByUserApi=(page)=>{
    return request.get(`/gallery?page=${page}`)
}

export const deleteAllApi=()=>{
    return request.delete(`/gallery/all`)
}
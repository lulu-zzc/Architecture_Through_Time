import request from '@/utils/request';

export const loginApi=(loginData)=>{
    return request.post('/login',loginData)
}
import request from '@/utils/request';

export const searchAllApi =()=>{
    return request.get('/style');
}
import request from '@/utils/request';

export const searchByIdsApi=(ids)=>{
    return request.get(`/user/search/batch?ids=${ids}`);
}

export const searchByIdApi=(id)=>{
    return request.get(`/user/search?id=${id}`);
}

export const searchSelfApi=()=>{
    return request.get(`/user/me`);
}

export const updateAvatarApi=(avatar)=>{
    return request.put(`/user/avatar`,avatar)
}

export const updateUserApi=(user)=>{
    return request.put(`/user`, user)
}

export const requestEmailChangeApi = (payload) => {
  return request.post('/user/email/change-request', payload, {suppressErrorToast: true,})
}

export const updateEmailApi = (payload) => {
  return request.put('/user/email', payload, {suppressErrorToast: true,})
}

export const updatePasswordApi = (payload) => {
  return request.put('/user/password', payload, {suppressErrorToast: true,})
}

export const requestPasswordChangeCodeApi = () => {
  return request.post('/user/password/code/request', undefined, {suppressErrorToast: true,})
}

export const updatePasswordByEmailCodeApi = (payload) => {
  return request.put('/user/password/code', payload, {suppressErrorToast: true,})
}

export const deleteUserApi = () => {
  return request.delete('/user', {suppressErrorToast: true,})
}

export const requestSignupApi = (payload) => {
  return request.post('/user/signup', payload, {suppressErrorToast: true,})
}

export const verifySignupApi = (payload) => {
  return request.post('/user/signup/verify', payload, {suppressErrorToast: true,})
}
import request from '@/utils/request';

export const loginApi=(loginData)=>{
    return request.post('/login',loginData)
}

export const requestEmailLoginCodeApi = (email) => {
  return request.post('/login/code/request',{ email },{ suppressErrorToast: true },)
}

export const verifyEmailLoginCodeApi = (challengeId, code) => {
  return request.post( '/login/code/verify',{ challengeId, code }, { suppressErrorToast: true },)
}
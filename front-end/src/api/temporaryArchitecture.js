import request from '@/utils/request';

export const searchTemporaryArchByUserApi=(page) => {
    return request.get('/temporaryArchitecture', {params: { page } })
}

export const insertTemporaryArchApi = (data) => {
  return request.post('/temporaryArchitecture', data, {suppressErrorToast: true,})
}
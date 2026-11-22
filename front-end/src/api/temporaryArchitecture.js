import request from '@/utils/request';

export const searchTemporaryArchByUserApi=(page) => {
    return request.get('/temporaryArchitecture', {params: { page } })
}
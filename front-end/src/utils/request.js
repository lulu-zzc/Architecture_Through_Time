import axios from 'axios'
import router from '@/router'
import { ElMessage } from 'element-plus'

const request=axios.create({
    //baseURL:'http://127.0.0.1:4523/m1/8336672-8101002-default',
    baseURL:'/api',
    timeout: 600000
})

request.interceptors.request.use(
    // (config)=>{
    //     const loginUser=JSON.parse(localStorage.getItem('loginUser'));
    //     if(loginUser&&loginUser.token){
    //         config.headers.token=loginUser.token;
    //     }
    //     return config
    // }, 
    // (error)=>{
    //     return Promise.reject(error)
    // }
)

request.interceptors.response.use(
    (response)=>{
        return response.data
    },
    (error)=>{
        // if(error.response.status===401) {
        //     ElMessage.error('登录超时，请重新登录');
        //     router.push('/login');
        // }
        // else ElMessage.error('接口访问异常');
        return Promise.reject(error)
    }
)

export default request;
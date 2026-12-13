import axios from 'axios'
import router from '@/router'
import { ElMessage } from 'element-plus'
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore'

const request=axios.create({
    //baseURL:'http://127.0.0.1:4523/m1/8336672-8101002-default',
    baseURL:'/api',
    timeout: 600000
})

request.interceptors.request.use(
    (config)=>{
        const loginUserText = localStorage.getItem('loginUser');
        let loginUser = null;
        if (loginUserText && loginUserText !== 'undefined' && loginUserText !== 'null') {
            try {
                loginUser = JSON.parse(loginUserText);
            } catch (error) {
                console.error( 'loginUser JSON parse failed:',error);
                localStorage.removeItem('loginUser');
                localStorage.removeItem('token');
            }
        }

        if (loginUser?.token) {
            config.headers = config.headers || {};
            config.headers.token = loginUser.token;
        }
        return config;
    }, 
     (error)=>{
        return Promise.reject(error);
    }
)

request.interceptors.response.use(
    (response)=>{
        return response.data
    },
    (error)=>{
        const status = error.response?.status;
        const url = error.config?.url || '';

        const publicPaths = [
            '/login',
            '/login',
            '/architecture',
            '/style',
            '/user/signup',
            '/user/signup/*',
            '/user/search',
            '/report',
            '/country',
            '/upload'
        ];
        const isPublicRequest = publicPaths.some((path) => url.startsWith(path));

       if (status === 401 && !isPublicRequest) {
            const sentToken = error.config?.headers?.token
            if (sentToken && sentToken !== localStorage.getItem('token')) return Promise.reject(error)
            
            const loginStore = useLogInAndSignUpStore()
            loginStore.signOut()
            loginStore.logIn()
            ElMessage.error('Please log in first')
            router.push('/login')
        }else if (!error.config?.suppressErrorToast) {
            if (status === 401) {
                ElMessage.error(error.response?.data?.msg || 'This request could not be completed');
            } else if (status) {
                ElMessage.error(error.response?.data?.msg || 'API access error');
            } else {
                ElMessage.error('Failed to connect to the server. Please dont be mad~');
            }
        }

        return Promise.reject(error)
    }
)

export default request;
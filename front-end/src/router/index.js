import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useLogInAndSignUpStore } from '@/stores/logInAndSignUpStore'

import HomePageView from '@/views/homePage/index.vue'
import SignUpAndLogInPageView from '@/views/signUpAndLogInPage/index.vue'
import aboutPageView from '@/views/aboutPage/index.vue'
import userPageView from '@/views/userPage/index.vue'
import addArchitecturePageView from '@/views/addArchitecturePage/index.vue'
import termOfServiceView from '@/views/termOfServicePage/index.vue'
import privacyPolicyView from '@/views/privacyPolicyPage/index.vue'

const routes = []

const router = createRouter({
  history: createWebHistory(),
  routes:[
    {path:'/', name:'', redirect: '/home'},
    {path:'/home', name:'home', component: HomePageView },
    {path:'/login', name:'login', component: SignUpAndLogInPageView },
    {path:'/webInfo',name:'webInfo', component:aboutPageView },
    {path:'/userProfile',name:'userpage', component:userPageView },
    {
      path: '/addArch',
      name: 'addArchitecturePage',
      component: addArchitecturePageView,
      beforeEnter() {
        const loginStore = useLogInAndSignUpStore()
        if (loginStore.userMe.id) return
        loginStore.logIn()
        ElMessage.warning('Please log in first')
        return { name: 'login', replace: true }
      },
    },
    {path: '/terms', name:"termsOfServicePage", component:termOfServiceView},
    {path:'/privacy', name:'privacyPolicyPage', component:privacyPolicyView},
  ]
})

export default router
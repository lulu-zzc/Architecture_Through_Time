import { createRouter, createWebHistory } from 'vue-router'

import HomePageView from '@/views/homePage/index.vue'
import SignUpAndLogInPageView from '@/views/signUpAndLogInPage/index.vue'
import aboutPageView from '@/views/aboutPage/index.vue'
import userPageView from '@/views/userPage/index.vue'
import addArchitecturePageView from '@/views/addArchitecturePage/index.vue'
import testView from '@/views/test.vue'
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
    {path:'/addArch', name:'addArchitecturePage', component:addArchitecturePageView},
    {path: '/terms', name:"termsOfServicePage", component:termOfServiceView},
    {path:'/privacy', name:'privacyPolicyPage', component:privacyPolicyView},

    {path:'/test',name:'testpage', component:testView},
  ]
})

export default router
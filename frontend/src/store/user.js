import { defineStore } from 'pinia'
import { login, logout, getUserInfo } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: '',
    userInfo: null,
    role: '', // family, followup, doctor, admin
    permissions: [],
    menus: []
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.token,
    username: (state) => state.userInfo?.username || '',
    realName: (state) => state.userInfo?.realName || '',
    avatar: (state) => state.userInfo?.avatar || ''
  },
  
  actions: {
    // 登录
    async loginAction(loginForm) {
      try {
        const res = await login(loginForm)
        this.token = res.data.token
        this.role = res.data.role
        return res
      } catch (error) {
        throw error
      }
    },
    
    // 获取用户信息
    async getUserInfoAction() {
      try {
        const res = await getUserInfo()
        this.userInfo = res.data.userInfo
        this.permissions = res.data.permissions || []
        this.menus = res.data.menus || []
        return res
      } catch (error) {
        throw error
      }
    },
    
    // 登出
    async logoutAction() {
      try {
        await logout()
      } finally {
        this.resetState()
        router.push('/login')
      }
    },
    
    // 重置状态
    resetState() {
      this.token = ''
      this.userInfo = null
      this.role = ''
      this.permissions = []
      this.menus = []
    },
    
    // 根据角色跳转首页
    redirectToHome() {
      const roleHomeMap = {
        family: '/family/elderly',
        followup: '/followup/elderly',
        doctor: '/doctor/patient',
        admin: '/admin/user',
        grid_admin: '/grid/dashboard',
        grid_worker: '/grid/dashboard'
      }
      const homePath = roleHomeMap[this.role] || '/login'
      router.push(homePath)
    }
  },
  
  persist: {
    key: 'yjxt-user',
    storage: sessionStorage,
    paths: ['token', 'role', 'userInfo']
  }
})

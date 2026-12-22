import { defineStore } from 'pinia'

/**
 * 用户状态：token + 用户信息
 * 同时存一份到 localStorage，刷新页面不丢失登录状态
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null')
  }),

  getters: {
    isLogin: state => !!state.token,
    isAdmin: state => state.userInfo?.role === 'ADMIN'
  },

  actions: {
    /** 登录成功后调用：保存 token 和用户信息 */
    setLogin(data) {
      this.token = data.token
      this.userInfo = {
        id: data.id,
        username: data.username,
        nickname: data.nickname,
        avatar: data.avatar,
        role: data.role
      }
      localStorage.setItem('token', this.token)
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
    },

    /** 更新头像：同步 Pinia 和 localStorage，导航栏立即生效 */
    setAvatar(avatar) {
      this.userInfo = { ...this.userInfo, avatar }
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
    },

    /** 退出登录：清空状态和本地存储 */
    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }
  }
})

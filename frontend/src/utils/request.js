import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 创建 axios 实例：baseURL='/api'，配合 vite 代理转发到后端
const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器：每个请求自动从 localStorage 取 token 放进请求头
request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    // 和后端 JwtInterceptor 约定好的格式：Bearer + 空格 + token
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：统一处理后端的 { code, message, data }
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      // 成功：直接返回业务数据 data，业务代码不用每次都 res.data.data
      return res.data
    }
    if (res.code === 401) {
      // 未登录或 token 过期：清凭证，跳登录页
      ElMessage.error('请先登录')
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
      return Promise.reject(new Error(res.message))
    }
    // 其他业务错误（400/500 等）：弹出后端给的提示
    ElMessage.error(res.message || '操作失败')
    return Promise.reject(new Error(res.message || '操作失败'))
  },
  error => {
    // HTTP 状态码非 2xx 时走这里（拦截器返回的 401/403）
    const status = error.response?.status
    if (status === 401) {
      ElMessage.error('请先登录')
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
    } else if (status === 403) {
      ElMessage.error('没有操作权限')
    } else {
      ElMessage.error(error.response?.data?.message || '网络异常，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default request

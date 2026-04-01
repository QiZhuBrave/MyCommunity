import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request = axios.create({
  baseURL: '/',
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    const adminToken = localStorage.getItem('adminToken')

    if (config.url.includes('/admin')) {
      if (adminToken) {
        config.headers.Authorization = adminToken
      }
    } else {
      if (token) {
        config.headers.Authorization = token
      }
    }

    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data

    if (res.code === 200) {
      return res
    } else {
      // 只在非 401 错误时显示消息
      if (res.code !== 1001 && res.code !== 401) {
        ElMessage.error(res.message || '请求失败')
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
  },
  error => {
    if (error.response) {
      const { status, data } = error.response

      if (status === 401 || data?.code === 1001) {
        const isAdminRoute = window.location.pathname.startsWith('/admin')

        if (isAdminRoute) {
          ElMessage.error('登录已过期，请重新登录')
          localStorage.removeItem('adminToken')
          router.push('/admin/login')
        } else {
          ElMessage.error('登录已过期，请重新登录')
          localStorage.removeItem('token')
          router.push('/login')
        }
      } else {
        // 只显示一次错误消息
        ElMessage.error(data?.message || '请求失败')
      }
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }

    return Promise.reject(error)
  }
)

export default request

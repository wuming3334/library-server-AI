import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'
import { useUserStore } from '../store/user'

const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000,
})

service.interceptors.request.use((config) => {
  const store = useUserStore()
  if (store.token) {
    config.headers.Authorization = `Bearer ${store.token}`
  }
  return config
})

service.interceptors.response.use(
  (response) => response.data,
  (error) => {
    const status = error?.response?.status
    const message = error?.response?.data?.message || '请求失败'
    if (status === 401) {
      useUserStore().logout()
      router.push('/login')
    } else if (status === 403) {
      ElMessage.error('无权限')
    } else {
      ElMessage.error(message)
    }
    return Promise.reject(error)
  },
)

export default service


import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  // 部署时通过环境变量 VITE_API_BASE 指定后端地址，例如 https://api.example.com/api
  baseURL: import.meta.env.VITE_API_BASE || 'http://localhost:8080/api',
  timeout: 15000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('admin_token')
  if (token) {
    config.headers['Authorization'] = `Bearer ${token}`
  }
  return config
})

function toLogin() {
  localStorage.removeItem('admin_token')
  router.push('/admin/login')
  ElMessage.error('登录已过期，请重新登录')
}

request.interceptors.response.use(
  response => {
    const body = response.data
    // 业务失败也是 HTTP 200，必须看 code，否则删除失败会毫无提示
    if (body && typeof body === 'object' && typeof body.code === 'number') {
      if (body.code === 200) return body
      if (body.code === 401) {
        toLogin()
        return Promise.reject(new Error(body.msg || '未登录'))
      }
      ElMessage.error(body.msg || '操作失败')
      return Promise.reject(new Error(body.msg || '操作失败'))
    }
    return body
  },
  error => {
    if (error.response?.status === 401) {
      toLogin()
    } else if (error.response?.status === 403) {
      ElMessage.error('当前账号没有权限执行该操作')
    } else {
      const msg = error.response?.data?.msg || error.message || '请求失败'
      ElMessage.error(msg)
    }
    return Promise.reject(error)
  }
)

export default request
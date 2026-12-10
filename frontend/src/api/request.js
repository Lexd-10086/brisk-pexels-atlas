import axios from 'axios'
import { ElMessage } from 'element-plus'
import { clearLogin, getUserToken, openAuthDialog } from '../utils/auth'

const request = axios.create({
  // 部署时通过环境变量 VITE_API_BASE 指定后端地址，例如 https://api.example.com/api
  baseURL: import.meta.env.VITE_API_BASE || 'http://localhost:8080/api',
  timeout: 15000,
  headers: { 'Cache-Control': 'no-cache' }
})

request.interceptors.request.use(config => {
  const token = getUserToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

function handleUnauthorized() {
  clearLogin()
  openAuthDialog('login')
}

request.interceptors.response.use(
  response => {
    const body = response.data
    // 后端统一返回 {code,msg,data}，HTTP 200 也可能是业务失败（例如未登录、参数错误）
    if (body && typeof body === 'object' && typeof body.code === 'number') {
      if (body.code === 200) return body
      if (body.code === 401) {
        handleUnauthorized()
        return Promise.reject(new Error(body.msg || '请先登录'))
      }
      ElMessage.error(body.msg || '请求失败')
      return Promise.reject(new Error(body.msg || '请求失败'))
    }
    return body
  },
  error => {
    const status = error.response?.status
    const msg = error.response?.data?.msg || error.message || '请求失败'
    if (status === 401) {
      handleUnauthorized()
    } else {
      ElMessage.error(msg)
    }
    return Promise.reject(error)
  }
)

export default request
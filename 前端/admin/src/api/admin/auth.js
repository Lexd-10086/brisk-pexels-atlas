import request from '../request'

export function login(data) {
  return request.post('/admin/login', data)
}

/** 用首页的每日密钥换后台 token */
export function loginByKey(key) {
  return request.post('/admin/login-by-key', { key })
}
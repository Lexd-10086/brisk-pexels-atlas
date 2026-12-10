import request from './request'

/** 今天的后台入口密钥：{ key, date, expireAt } */
export function getTodayKey() {
  return request.get('/access-key/today')
}

/** 校验一串密钥今天还算不算数 */
export function verifyKey(key) {
  return request.get('/access-key/verify', { params: { key } })
}
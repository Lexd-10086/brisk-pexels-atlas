import request from './request'

export function register(data) {
  return request.post('/user/register', data)
}

export function login(data) {
  return request.post('/user/login', data)
}

export function getMe() {
  return request.get('/user/me')
}

export function changePassword(data) {
  return request.put('/user/password', data)
}
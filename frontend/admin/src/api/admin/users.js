import request from '../request'

export function getUsers(params) {
  return request.get('/admin/users', { params })
}

export function updateUserStatus(id, status) {
  return request.put(`/admin/users/${id}/status`, { status })
}

export function deleteUser(id) {
  return request.delete(`/admin/users/${id}`)
}
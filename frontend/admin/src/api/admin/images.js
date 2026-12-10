import request from '../request'

export function getImages(params) {
  return request.get('/admin/images', { params })
}

export function updateImageStatus(id, status) {
  return request.put(`/admin/images/${id}/status`, { status })
}

export function deleteImage(id) {
  return request.delete(`/admin/images/${id}`)
}

import request from '../request'

export function getDownloads(params) {
  return request.get('/admin/downloads', { params })
}
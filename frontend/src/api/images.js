import request from './request'

export function getImages(params) {
  return request.get('/images', { params })
}

export function getImageById(id) {
  return request.get(`/images/${id}`)
}

export function getRandomImages(size = 10) {
  return request.get('/images/random', { params: { size } })
}

export function searchImages(params) {
  return request.get('/images/search', { params })
}

export function downloadImage(id, quality = 'large') {
  return request.post(`/images/${id}/download`, null, { params: { quality } })
}

export function getRelatedImages(id) {
  return request.get(`/images/${id}/related`)
}

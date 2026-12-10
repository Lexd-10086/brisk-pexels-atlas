import request from '../request'

export function getSyncConfigs() {
  return request.get('/admin/sync/config')
}

export function updateSyncConfig(id, data) {
  return request.put(`/admin/sync/config/${id}`, data)
}

export function triggerSync(configId) {
  const params = configId ? { configId } : {}
  return request.post('/admin/sync/trigger', null, { params })
}

/** 轮询某个同步任务的进度 */
export function getSyncProgress(taskId) {
  return request.get(`/admin/sync/progress/${taskId}`)
}

/** 最近一次任务，刷新页面后接上进度 */
export function getLatestSyncProgress() {
  return request.get('/admin/sync/progress/latest')
}
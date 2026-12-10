import { downloadImage } from '../api/images'
import { ElMessage } from 'element-plus'
import { requireLogin } from './auth'

/**
 * 触发图片下载。下载属于「需要登录」的操作，未登录时先弹登录框。
 *
 * 后端只返回图片的远程 URL（Pexels CDN，跨域），直接把该 URL 赋给 <a download> 时，
 * 浏览器会忽略跨域的 download 属性并跳转打开图片。因此这里先把图片抓成 Blob，
 * 再用同源的 blob: 地址触发下载，才能真正"另存为"。
 */
export async function triggerDownload(imageId, quality = 'large') {
  if (!requireLogin('下载图片')) return false

  try {
    const res = await downloadImage(imageId, quality)
    const url = res.data?.url
    if (!url) {
      ElMessage.error('下载失败，请重试')
      return false
    }

    const response = await fetch(url)
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`)
    }
    const blob = await response.blob()
    const objectUrl = URL.createObjectURL(blob)

    const a = document.createElement('a')
    a.href = objectUrl
    a.download = `imghub-${imageId}-${quality}.jpg`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    // 立刻 revoke 会让部分浏览器拿到空文件，延后释放更稳
    setTimeout(() => URL.revokeObjectURL(objectUrl), 10000)

    ElMessage.success('下载已开始')
    return true
  } catch (e) {
    // 401 已由 request 拦截器处理（清 token + 弹登录框），这里只兜底网络错误
    if (!e?.response) {
      ElMessage.error('下载失败，请检查网络后重试')
    }
    return false
  }
}
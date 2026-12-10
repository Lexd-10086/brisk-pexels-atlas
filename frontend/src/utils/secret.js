import { reactive } from 'vue'
import { getTodayKey } from '../api/accessKey'

/** 后台地址：默认本机 3001，构建时可用 VITE_ADMIN_URL 覆盖 */
export const ADMIN_URL = import.meta.env.VITE_ADMIN_URL || 'http://localhost:3001'

/** 暗号＝管理员用户名：点满 10 次 logo 后，键盘敲出它才弹出当天密钥 */
export const ADMIN_USERNAME = 'somni'

/** 密钥弹窗的状态。放在模块级，组件重新挂载也不会丢。 */
export const secretDialog = reactive({
  visible: false,
  key: '',
  date: '',
  expireAt: ''
})

let clicks = 0
let armed = false
let resetTimer = null

/** 点满十下时首页 logo 反过来，用颜色当信号 */
export const logoState = reactive({ inverted: false })

/** 每点一次 logo 记一笔，点满 10 次进入「等暗号」状态，20 秒没人理就忘掉 */
export function registerLogoClick() {
  clicks += 1
  clearTimeout(resetTimer)
  resetTimer = setTimeout(() => {
    clicks = 0
    armed = false
    logoState.inverted = false
  }, 20000)
  if (clicks >= 10) {
    armed = true
    logoState.inverted = true
  }
  return { clicks, armed }
}

export function isArmed() {
  return armed
}

export function disarm() {
  clicks = 0
  armed = false
  logoState.inverted = false
  clearTimeout(resetTimer)
}

/** 拿今天的密钥并弹窗 */
export async function openSecretDialog() {
  disarm()
  const res = await getTodayKey()
  secretDialog.key = res.data?.key || ''
  secretDialog.date = res.data?.date || ''
  secretDialog.expireAt = res.data?.expireAt || ''
  secretDialog.visible = true
}

/** 带着密钥去后台登录页（新开一个窗口），那边会自动换成 token */
export function enterAdminWithKey(key) {
  window.open(`${ADMIN_URL}/admin/login?key=${encodeURIComponent(key)}`, '_blank', 'noopener')
}
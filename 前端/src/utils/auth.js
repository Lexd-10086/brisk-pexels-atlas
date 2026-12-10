import { ref, reactive, computed } from 'vue'

const TOKEN_KEY = 'imghub_user_token'
const USER_KEY = 'imghub_user_info'

export const userToken = ref(localStorage.getItem(TOKEN_KEY) || '')
export const currentUser = ref(safeParse(localStorage.getItem(USER_KEY)))
export const isLoggedIn = computed(() => !!userToken.value)

/** 全局登录/注册弹窗状态，任何组件都能把它叫出来 */
export const authDialog = reactive({
  visible: false,
  mode: 'login'
})

function safeParse(text) {
  if (!text) return null
  try {
    return JSON.parse(text)
  } catch (e) {
    return null
  }
}

export function getUserToken() {
  return userToken.value || localStorage.getItem(TOKEN_KEY) || ''
}

export function setLogin(token, user) {
  userToken.value = token || ''
  currentUser.value = user || null
  if (token) localStorage.setItem(TOKEN_KEY, token)
  else localStorage.removeItem(TOKEN_KEY)
  if (user) localStorage.setItem(USER_KEY, JSON.stringify(user))
  else localStorage.removeItem(USER_KEY)
  authDialog.visible = false
}

export function clearLogin() {
  setLogin('', null)
}

export function openAuthDialog(mode = 'login') {
  authDialog.mode = mode
  authDialog.visible = true
}

/** 未登录时自动弹登录框，返回 false 让调用方直接 return */
export function requireLogin(action = '下载图片') {
  if (isLoggedIn.value) return true
  openAuthDialog('login')
  return false
}
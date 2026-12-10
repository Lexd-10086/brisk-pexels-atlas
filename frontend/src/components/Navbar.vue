<template>
  <nav class="navbar">
    <div class="navbar-inner">
      <router-link to="/" class="logo" aria-label="ImgHub 首页" @click="onLogoClick">
        <img :src="markTile" alt="" class="logo-mark" :class="{ inverted: logoState.inverted }" />
        <span class="logo-text">ImgHub</span>
      </router-link>

      <div class="search-wrap">
        <el-input
          v-model="keyword"
          placeholder="搜索图片..."
          @keyup.enter="doSearch"
          clearable
          class="nav-search"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>

      <div class="category-menu">
        <router-link
          v-for="cat in categories"
          :key="cat.id"
          :to="`/category/${cat.id}`"
          class="cat-link"
        >{{ cat.name }}</router-link>
      </div>

      <div class="user-area">
        <template v-if="isLoggedIn">
          <el-dropdown trigger="click" @command="onCommand">
            <span class="user-chip">
              <span class="avatar">{{ initial }}</span>
              <span class="name">{{ currentUser?.username }}</span>
              <el-icon class="caret"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="downloads">已下载 {{ currentUser?.downloadCount || 0 }} 张</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <button class="text-btn" @click="openAuthDialog('login')">登录</button>
          <button class="solid-btn" @click="openAuthDialog('register')">注册</button>
        </template>
      </div>
    </div>
  </nav>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCategories } from '../api/categories'
import markTile from '../assets/logo/mark-tile.svg'
import { getMe } from '../api/user'
import { verifyKey } from '../api/accessKey'
import { registerLogoClick, isArmed, openSecretDialog, enterAdminWithKey, logoState, ADMIN_USERNAME } from '../utils/secret'
import {
  currentUser,
  isLoggedIn,
  clearLogin,
  openAuthDialog,
  setLogin,
  getUserToken
} from '../utils/auth'

const router = useRouter()
const keyword = ref('')
const categories = ref([])

const initial = computed(() => (currentUser.value?.username || '?').slice(0, 1).toUpperCase())

async function loadCategories() {
  const res = await getCategories()
  categories.value = res.data || []
}

/** 刷新页面时用本地 token 拉一次用户信息，顺便校验 token 是否还有效 */
async function refreshMe() {
  if (!getUserToken()) return
  try {
    const res = await getMe()
    if (res.data) setLogin(getUserToken(), res.data)
  } catch (e) {
    // token 失效会被拦截器清掉并弹出登录框，这里不用再提示
  }
}

function onCommand(command) {
  if (command === 'logout') {
    clearLogin()
    ElMessage.success('已退出登录')
  } else if (command === 'downloads') {
    ElMessage.info(`你已通过 ImgHub 下载 ${currentUser.value?.downloadCount || 0} 张图片`)
  }
}

function doSearch() {
  const kw = keyword.value.trim()
  if (!kw) return
  // 十个字符、只由密钥表的字符组成 —— 可能是今天那串密钥
  if (/^[2-9A-HJ-NP-Z]{10}$/i.test(kw)) {
    verifyKey(kw).then(res => {
      if (res.data === true) {
        enterAdminWithKey(kw.toUpperCase())
      } else {
        router.push({ path: '/search', query: { q: kw } })
      }
    })
    return
  }
  router.push({ path: '/search', query: { q: kw } })
}

/** 点 logo：满 10 次 logo 自己翻过来当信号，然后进入等暗号的状态 */
function onLogoClick() {
  registerLogoClick()
}

/** 等暗号期间敲键盘：只要按顺序先后出现用户名的每个字符就算命中（模糊匹配） */
const TYPED_KEEP = 30
let typed = ''
let typedTimer = null
/** 判断 code 是不是 typed 的子序列，例如 s..o..m..n..i */
function containsInOrder(text, code) {
  let i = 0
  for (const ch of text) {
    if (ch === code[i]) i += 1
    if (i === code.length) return true
  }
  return false
}
function onSecretKeydown(e) {
  if (!isArmed() || e.key.length !== 1) return
  typed = (typed + e.key.toLowerCase()).slice(-TYPED_KEEP)
  clearTimeout(typedTimer)
  typedTimer = setTimeout(() => { typed = '' }, 10000)
  if (containsInOrder(typed, ADMIN_USERNAME)) {
    typed = ''
    openSecretDialog()
  }
}

onMounted(() => {
  loadCategories()
  refreshMe()
  window.addEventListener('keydown', onSecretKeydown)
})

onUnmounted(() => {
  window.removeEventListener('keydown', onSecretKeydown)
})
</script>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.96);
  border-bottom: 1px solid #ebebeb;
  backdrop-filter: blur(8px);
}

.navbar-inner {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
  height: 60px;
  display: flex;
  align-items: center;
  gap: 20px;
}

.logo {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: 700;
  color: #111111;
  letter-spacing: -0.5px;
  white-space: nowrap;
  flex-shrink: 0;
}

.logo-mark {
  transition: filter 0.25s ease;
  width: 26px;
  height: 26px;
  display: block;
  flex-shrink: 0;
}

.logo-mark.inverted {
  filter: invert(1);
  /* 反转后是白底，在白导航条上会糊掉，描一道极浅的边把它捞出来 */
  box-shadow: 0 0 0 1px rgba(17, 17, 17, 0.14);
  border-radius: 7px;
  background: #ffffff;
}

.logo-text {
  line-height: 1;
}

.search-wrap {
  flex: 1;
  max-width: 420px;
}

.nav-search :deep(.el-input__wrapper) {
  border-radius: 20px;
  background: #f5f5f5;
  box-shadow: none;
  border: 1px solid transparent;
}

.nav-search :deep(.el-input__wrapper:focus-within) {
  border-color: #111;
}

.category-menu {
  display: flex;
  gap: 16px;
  align-items: center;
  overflow-x: auto;
  scrollbar-width: none;
}

.category-menu::-webkit-scrollbar {
  display: none;
}

.cat-link {
  font-size: 13px;
  color: #767676;
  white-space: nowrap;
  transition: color 0.2s, font-weight 0.2s;
  font-weight: 400;
}

.cat-link:hover {
  color: #111111;
}

.cat-link.router-link-active {
  color: #111111;
  font-weight: 700;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: auto;
  flex-shrink: 0;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px 4px 4px;
  border-radius: 20px;
  transition: background 0.2s;
}

.user-chip:hover {
  background: #f5f5f5;
}

.avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #111111;
  color: #ffffff;
  font-size: 13px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
}

.name {
  font-size: 13px;
  color: #111111;
  font-weight: 500;
  max-width: 90px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.caret {
  font-size: 12px;
  color: #767676;
}

.text-btn {
  border: none;
  background: transparent;
  color: #767676;
  font-size: 13px;
  cursor: pointer;
  padding: 6px 10px;
  border-radius: 6px;
}

.text-btn:hover {
  color: #111111;
  background: #f5f5f5;
}

.solid-btn {
  border: none;
  background: #111111;
  color: #ffffff;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  padding: 7px 14px;
  border-radius: 18px;
  transition: opacity 0.2s;
}

.solid-btn:hover {
  opacity: 0.85;
}

@media (max-width: 900px) {
  .category-menu { display: none; }
  .search-wrap { max-width: 100%; }
}
</style>
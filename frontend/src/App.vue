<template>
  <router-view />
  <!-- 登录/注册弹窗挂在最外层：导航栏是 position:fixed + backdrop-filter，
       弹窗放进去会被困在导航栏的盒子里，跑到页面顶部去 -->
  <AuthDialog />
  <!-- 密钥弹窗同理，也要挂在最外层 -->
  <SecretDialog />
</template>

<script setup>
import { onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthDialog from './components/AuthDialog.vue'
import SecretDialog from './components/SecretDialog.vue'
import { verifyKey } from './api/accessKey'
import { enterAdminWithKey } from './utils/secret'

const route = useRoute()
const router = useRouter()

/** 首页地址带 ?key=今天的密钥，就直接送进后台 */
onMounted(async () => {
  // 首屏挂载时路由可能还没解析完，等一下才读得到 ?key=
  await router.isReady()
  const raw = route.query.key
  if (!raw) return
  const key = String(raw).trim()
  const res = await verifyKey(key)
  if (res.data === true) {
    enterAdminWithKey(key.toUpperCase())
    // 开完就把密钥从地址栏抹掉，免得刷新一次又弹一个后台窗口
    router.replace({ query: {} })
  } else {
    ElMessage.error('这串密钥不对，或者已经过期了')
    router.replace({ query: {} })
  }
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background-color: #f5f5f5;
  color: #111111;
}

a {
  text-decoration: none;
  color: inherit;
}

</style>
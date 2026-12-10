<template>
  <div class="admin-layout">
    <!-- Sidebar -->
    <aside class="sidebar">
      <div class="sidebar-header">
        <img :src="markLight" alt="" class="logo-mark" />
        <span class="logo">ImgHub 管理</span>
      </div>
      <nav class="sidebar-nav">
        <router-link
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          active-class="active"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>
    </aside>

    <!-- Main -->
    <div class="main-wrap">
      <!-- Topbar -->
      <header class="topbar">
        <h2 class="page-title">{{ currentTitle }}</h2>
        <el-button text @click="logout" class="logout-btn">
          <el-icon><SwitchButton /></el-icon>
          退出登录
        </el-button>
      </header>

      <!-- Content -->
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import markLight from '../assets/logo/mark-tile-light.svg'

const router = useRouter()
const route = useRoute()

const menuItems = [
  { path: '/admin/dashboard',  label: '仪表盘',  icon: 'DataLine' },
  { path: '/admin/images',     label: '图片管理', icon: 'Picture' },
  { path: '/admin/categories', label: '分类管理', icon: 'Grid' },
  { path: '/admin/users',      label: '用户管理', icon: 'User' },
  { path: '/admin/downloads',  label: '下载记录', icon: 'Download' },
  { path: '/admin/sync',       label: '数据同步', icon: 'Refresh' }
]

const currentTitle = computed(() => {
  const item = menuItems.find(m => route.path.startsWith(m.path))
  return item ? item.label : '管理后台'
})

function logout() {
  localStorage.removeItem('admin_token')
  router.push('/admin/login')
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #f5f5f5;
}

.sidebar {
  width: 220px;
  background: #1d1d1d;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  position: fixed;
  top: 0;
  left: 0;
  height: 100vh;
  z-index: 10;
}

.sidebar-header {
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255,255,255,0.08);
  display: flex;
  align-items: center;
  gap: 9px;
}

.logo-mark {
  width: 22px;
  height: 22px;
  display: block;
  flex-shrink: 0;
}

.logo {
  font-size: 16px;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: -0.3px;
}

.sidebar-nav {
  padding: 12px 0;
  flex: 1;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 24px;
  color: rgba(255,255,255,0.6);
  font-size: 14px;
  transition: all 0.2s;
  text-decoration: none;
}

.nav-item:hover {
  color: #ffffff;
  background: rgba(255,255,255,0.06);
}

.nav-item.active {
  color: #ffffff;
  background: rgba(255,255,255,0.12);
}

.main-wrap {
  margin-left: 220px;
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.topbar {
  background: #ffffff;
  border-bottom: 1px solid #ebebeb;
  padding: 0 28px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: sticky;
  top: 0;
  z-index: 9;
}

.page-title {
  font-size: 16px;
  font-weight: 600;
  color: #111111;
}

.logout-btn {
  color: #767676;
  font-size: 13px;
}

.logout-btn:hover {
  color: #111111;
}

.main-content {
  padding: 28px;
  flex: 1;
}
</style>

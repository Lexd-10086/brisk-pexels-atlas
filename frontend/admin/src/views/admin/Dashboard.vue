<template>
  <div class="dashboard">
    <div class="stat-grid">
      <StatCard label="图片总数"   :value="stats.totalImages"     icon="Picture"    color="#111111" />
      <StatCard label="分类总数"   :value="stats.totalCategories" icon="Grid"       color="#555555" />
      <StatCard label="注册用户"   :value="stats.totalUsers"      icon="User"       color="#2a2a2a" />
      <StatCard label="今日注册"   :value="stats.todayUsers"      icon="UserFilled" color="#3a3a3a" />
      <div class="stat-click" title="点开看今天谁下载了什么" @click="goDownloads(true)">
        <StatCard label="今日下载" :value="stats.todayDownloads" icon="Download" color="#222222" />
      </div>
      <div class="stat-click" title="点开看谁下载了哪些图片" @click="goDownloads(false)">
        <StatCard label="总下载量" :value="stats.totalDownloads" icon="TrendCharts" color="#444444" />
      </div>
    </div>

    <div class="quick-links">
      <h3 class="section-title">快捷操作</h3>
      <div class="link-row">
        <router-link to="/admin/images" class="quick-card">
          <el-icon><Picture /></el-icon>
          <span>管理图片</span>
        </router-link>
        <router-link to="/admin/categories" class="quick-card">
          <el-icon><Grid /></el-icon>
          <span>管理分类</span>
        </router-link>
        <router-link to="/admin/users" class="quick-card">
          <el-icon><User /></el-icon>
          <span>管理用户</span>
        </router-link>
        <router-link to="/admin/downloads" class="quick-card">
          <el-icon><Download /></el-icon>
          <span>下载记录</span>
        </router-link>
        <router-link to="/admin/sync" class="quick-card">
          <el-icon><Refresh /></el-icon>
          <span>数据同步</span>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import StatCard from '../../components/StatCard.vue'
import { getStats } from '../../api/admin/stats'

const router = useRouter()

function goDownloads(today) {
  router.push({ path: '/admin/downloads', query: today ? { today: '1' } : {} })
}

const stats = ref({
  totalImages: 0,
  totalCategories: 0,
  totalUsers: 0,
  todayUsers: 0,
  todayDownloads: 0,
  totalDownloads: 0
})

onMounted(async () => {
  const res = await getStats()
  if (res.data) stats.value = res.data
})
</script>

<style scoped>
.dashboard {}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(170px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.stat-click {
  cursor: pointer;
  border-radius: 10px;
  transition: transform 0.2s;
}

.stat-click:hover {
  transform: translateY(-2px);
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #111111;
  margin-bottom: 16px;
}

.link-row {
  display: flex;
  gap: 16px;
}

.quick-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 28px 36px;
  background: #ffffff;
  border-radius: 10px;
  color: #111111;
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  transition: box-shadow 0.2s, transform 0.2s;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

.quick-card .el-icon {
  font-size: 24px;
  color: #555555;
}

.quick-card:hover {
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
  transform: translateY(-2px);
}

@media (max-width: 900px) {
  .stat-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>

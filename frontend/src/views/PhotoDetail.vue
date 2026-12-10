<template>
  <div class="detail-page">
    <Navbar />

    <div class="content" v-if="image">
      <!-- Breadcrumb -->
      <div class="breadcrumb">
        <span class="back-link" @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon> 返回
        </span>
      </div>

      <div class="detail-layout">
        <!-- Main Image -->
        <div class="image-section">
          <div class="image-wrap" :style="{ backgroundColor: image.avgColor || '#e0e0e0' }">
            <img
              :src="image.urlLarge || image.urlMedium"
              :alt="image.title || image.photographer"
              class="main-img"
            />
          </div>
        </div>

        <!-- Sidebar Info -->
        <div class="sidebar">
          <div class="photographer-info">
            <div class="photo-name">
              <el-icon><User /></el-icon>
              <a :href="image.photographerUrl" target="_blank" class="photo-link">
                {{ image.photographer }}
              </a>
            </div>
            <p class="pexels-credit">Photo provided by Pexels</p>
          </div>

          <div class="meta-grid">
            <div class="meta-item">
              <span class="meta-label">尺寸</span>
              <span class="meta-value">{{ image.width }} × {{ image.height }}</span>
            </div>
            <div class="meta-item" v-if="image.avgColor">
              <span class="meta-label">主色调</span>
              <span class="color-block" :style="{ background: image.avgColor }"></span>
              <span class="meta-value">{{ image.avgColor }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">下载次数</span>
              <span class="meta-value">{{ image.downloadCount }}</span>
            </div>
          </div>

          <div class="tags" v-if="image.tags">
            <el-tag
              v-for="tag in tagList"
              :key="tag"
              size="small"
              class="tag-item"
              @click="goSearch(tag)"
            >{{ tag }}</el-tag>
          </div>

          <div class="download-section">
            <p class="download-title">下载图片</p>
            <div class="download-buttons">
              <el-button
                v-for="q in qualities"
                :key="q.value"
                @click="doDownload(q.value)"
                :loading="downloading === q.value"
                class="dl-btn"
              >
                <el-icon><Download /></el-icon>
                {{ q.label }}
              </el-button>
            </div>
            <p class="login-hint" v-if="!isLoggedIn">
              下载前需要先注册登录，
              <a @click="openAuthDialog('register')">立即注册</a> 或
              <a @click="openAuthDialog('login')">登录</a>
            </p>
            <p class="login-hint" v-else>
              当前账号：{{ currentUser?.username }}，已下载 {{ currentUser?.downloadCount || 0 }} 张
            </p>
          </div>
        </div>
      </div>

      <!-- Related Images -->
      <div class="related-section" v-if="related.length">
        <h3 class="related-title">相关图片</h3>
        <div class="related-scroll">
          <div
            v-for="img in related"
            :key="img.id"
            class="related-item"
            @click="$router.push(`/photo/${img.id}`)"
          >
            <img
              :src="img.urlSmall"
              :alt="img.photographer"
              :style="{ backgroundColor: img.avgColor }"
            />
          </div>
        </div>
      </div>
    </div>

    <div class="loading-wrap" v-else-if="loading">
      <el-skeleton :rows="8" animated />
    </div>

    <Footer />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Navbar from '../components/Navbar.vue'
import Footer from '../components/Footer.vue'
import { getImageById, getRelatedImages } from '../api/images'
import { triggerDownload } from '../utils/download'
import { isLoggedIn, currentUser, openAuthDialog } from '../utils/auth'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const image = ref(null)
const related = ref([])
const loading = ref(true)
const downloading = ref(null)

const qualities = [
  { label: '原图', value: 'original' },
  { label: '大图', value: 'large' },
  { label: '中图', value: 'medium' }
]

const tagList = computed(() =>
  image.value?.tags ? image.value.tags.split(',').filter(Boolean) : []
)

async function load(id) {
  loading.value = true
  try {
    const [imgRes, relRes] = await Promise.all([
      getImageById(id),
      getRelatedImages(id)
    ])
    image.value = imgRes.data
    related.value = relRes.data || []
  } catch (e) {
    ElMessage.error('图片加载失败')
  } finally {
    loading.value = false
  }
}

async function doDownload(quality) {
  downloading.value = quality
  try {
    await triggerDownload(image.value.id, quality)
  } finally {
    downloading.value = null
  }
}

function goSearch(tag) {
  router.push({ path: '/search', query: { q: tag } })
}

watch(() => route.params.id, id => { if (id) load(id) })

onMounted(() => load(route.params.id))
</script>

<style scoped>
.detail-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 80px 24px 40px;
}

.breadcrumb {
  margin-bottom: 20px;
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #767676;
  cursor: pointer;
  transition: color 0.2s;
}

.back-link:hover { color: #111111; }

.detail-layout {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 32px;
  align-items: start;
}

.image-wrap {
  border-radius: 12px;
  overflow: hidden;
}

.main-img {
  width: 100%;
  height: auto;
  display: block;
  object-fit: contain;
}

.sidebar {
  background: #ffffff;
  border-radius: 12px;
  padding: 24px;
  position: sticky;
  top: 80px;
}

.photographer-info {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebebeb;
}

.photo-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.photo-link {
  color: #111111;
  text-decoration: underline;
}

.pexels-credit {
  font-size: 12px;
  color: #767676;
}

.meta-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 20px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.meta-label {
  font-size: 12px;
  color: #767676;
  width: 64px;
  flex-shrink: 0;
}

.meta-value {
  font-size: 13px;
  color: #111111;
  font-weight: 500;
}

.color-block {
  width: 18px;
  height: 18px;
  border-radius: 4px;
  border: 1px solid #e0e0e0;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 20px;
}

.tag-item {
  cursor: pointer;
  border-color: #e0e0e0;
  color: #767676;
}

.tag-item:hover {
  border-color: #111;
  color: #111;
}

.download-section {
  border-top: 1px solid #ebebeb;
  padding-top: 20px;
}

.download-title {
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #111111;
}

.download-buttons {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.dl-btn {
  background: #000000;
  color: #ffffff;
  border: none;
  width: 100%;
  margin-left: 0 !important;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  border-radius: 6px;
}

.dl-btn:hover {
  background: #333333;
  color: #ffffff;
}

.login-hint {
  margin-top: 12px;
  font-size: 12px;
  color: #767676;
  line-height: 1.6;
}

.login-hint a {
  color: #111111;
  font-weight: 600;
  cursor: pointer;
  text-decoration: underline;
}

.related-section {
  margin-top: 48px;
}

.related-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 16px;
  color: #111111;
}

.related-scroll {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 8px;
}

.related-item {
  flex: 0 0 180px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
}

.related-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.related-item:hover img {
  transform: scale(1.05);
}

.loading-wrap {
  max-width: 900px;
  margin: 100px auto;
  padding: 0 24px;
}

@media (max-width: 768px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }
  .sidebar { position: static; }
}
</style>

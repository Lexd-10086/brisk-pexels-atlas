<template>
  <div class="home">
    <Navbar />

    <!-- Hero -->
    <div class="hero" :style="heroStyle">
      <div class="hero-overlay"></div>
      <div class="hero-content">
        <h1 class="hero-title">发现精彩图片</h1>
        <p class="hero-sub">数万张高质量免费图片，由全球摄影师提供</p>
        <div class="hero-search">
          <SearchBar placeholder="搜索风景、人物、建筑..." />
        </div>
        <div class="hero-tags">
          <router-link
            v-for="cat in categories"
            :key="cat.id"
            :to="`/category/${cat.id}`"
            class="hero-tag"
          >{{ cat.name }}</router-link>
        </div>
      </div>
    </div>

    <!-- Image Grid -->
    <div class="content">
      <Waterfall :fetchFn="fetchImages" :params="{}" />
    </div>

    <Footer />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import Navbar from '../components/Navbar.vue'
import Footer from '../components/Footer.vue'
import SearchBar from '../components/SearchBar.vue'
import Waterfall from '../components/Waterfall.vue'
import { getImages, getRandomImages } from '../api/images'
import { getCategories } from '../api/categories'

const heroImage = ref(null)
const categories = ref([])

const heroStyle = computed(() => {
  if (heroImage.value) {
    return {
      backgroundImage: `url(${heroImage.value.urlLarge || heroImage.value.urlMedium})`,
      backgroundSize: 'cover',
      backgroundPosition: 'center'
    }
  }
  return { backgroundColor: '#1a1a1a' }
})

async function fetchImages(params) {
  return getImages(params)
}

onMounted(async () => {
  try {
    const [imgRes, catRes] = await Promise.all([
      getRandomImages(1),
      getCategories()
    ])
    if (imgRes.data && imgRes.data.length > 0) {
      heroImage.value = imgRes.data[0]
    }
    const list = catRes.data || []
    // 按分类名去重，保留首次出现的项
    const seen = new Set()
    categories.value = list.filter(cat => {
      if (seen.has(cat.name)) return false
      seen.add(cat.name)
      return true
    })
  } catch (e) {
    // ignore
  }
})
</script>

<style scoped>
.home {
  min-height: 100vh;
  background: #f5f5f5;
}

.hero {
  position: relative;
  height: 520px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-top: 60px;
}

.hero-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.42);
}

.hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
  padding: 0 24px;
  width: 100%;
  max-width: 680px;
}

.hero-title {
  font-size: 44px;
  font-weight: 700;
  color: #ffffff;
  margin-bottom: 10px;
  letter-spacing: -1px;
}

.hero-sub {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.85);
  margin-bottom: 28px;
}

.hero-search {
  margin-bottom: 20px;
}

.hero-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
}

.hero-tag {
  padding: 5px 14px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.18);
  color: #ffffff;
  font-size: 13px;
  transition: background 0.2s;
  border: 1px solid rgba(255,255,255,0.3);
}

.hero-tag:hover {
  background: rgba(255, 255, 255, 0.32);
}

.content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 32px 24px;
}

@media (max-width: 600px) {
  .hero { height: 400px; }
  .hero-title { font-size: 30px; }
}
</style>

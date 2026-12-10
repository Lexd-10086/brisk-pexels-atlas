<template>
  <div class="category-page">
    <Navbar />
    <div class="content">
      <div class="page-header">
        <h2 class="page-title">{{ categoryName }}</h2>
      </div>
      <Waterfall :fetchFn="fetchImages" :params="{ categoryId: id }" :key="id" />
    </div>
    <Footer />
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import Navbar from '../components/Navbar.vue'
import Footer from '../components/Footer.vue'
import Waterfall from '../components/Waterfall.vue'
import { getImages } from '../api/images'
import { getCategories } from '../api/categories'

const route = useRoute()
const id = computed(() => Number(route.params.id))
const categories = ref([])

const categoryName = computed(() => {
  const cat = categories.value.find(c => c.id === id.value)
  return cat ? cat.name : '分类图片'
})

async function fetchImages(params) {
  return getImages(params)
}

onMounted(async () => {
  const res = await getCategories()
  categories.value = res.data || []
})
</script>

<style scoped>
.category-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 90px 24px 32px;
}

.page-header {
  margin-bottom: 28px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #111111;
}
</style>

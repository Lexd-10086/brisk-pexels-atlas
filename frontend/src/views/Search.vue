<template>
  <div class="search-page">
    <Navbar />
    <div class="content">
      <div class="search-header">
        <h2 class="search-title">
          <span v-if="keyword">「{{ keyword }}」的搜索结果</span>
          <span v-else>全部图片</span>
        </h2>

        <div class="filters">
          <div class="cat-tabs">
            <span
              class="tab"
              :class="{ active: !selectedCategory }"
              @click="selectedCategory = null"
            >全部</span>
            <span
              v-for="cat in categories"
              :key="cat.id"
              class="tab"
              :class="{ active: selectedCategory === cat.id }"
              @click="selectedCategory = cat.id"
            >{{ cat.name }}</span>
          </div>

          <el-select v-model="sort" size="small" class="sort-select" @change="onSortChange">
            <el-option label="最新" value="latest" />
            <el-option label="最多下载" value="popular" />
          </el-select>
        </div>
      </div>

      <Waterfall :fetchFn="fetchImages" :params="searchParams" :key="paramsKey" />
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
const keyword = ref(route.query.q || '')
const selectedCategory = ref(null)
const sort = ref('latest')
const categories = ref([])
const paramsKey = ref(0)

const searchParams = computed(() => ({
  keyword: keyword.value || undefined,
  categoryId: selectedCategory.value || undefined,
  sort: sort.value
}))

async function fetchImages(params) {
  return getImages(params)
}

function onSortChange() {
  paramsKey.value++
}

watch(() => route.query.q, val => {
  keyword.value = val || ''
  paramsKey.value++
})

watch(selectedCategory, () => {
  paramsKey.value++
})

onMounted(async () => {
  const res = await getCategories()
  categories.value = res.data || []
})
</script>

<style scoped>
.search-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 90px 24px 32px;
}

.search-header {
  margin-bottom: 28px;
}

.search-title {
  font-size: 26px;
  font-weight: 700;
  color: #111111;
  margin-bottom: 16px;
}

.filters {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}

.cat-tabs {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tab {
  padding: 5px 14px;
  border-radius: 20px;
  font-size: 13px;
  color: #767676;
  cursor: pointer;
  border: 1px solid #e0e0e0;
  background: #ffffff;
  transition: all 0.2s;
}

.tab:hover {
  border-color: #111111;
  color: #111111;
}

.tab.active {
  background: #111111;
  color: #ffffff;
  border-color: #111111;
}

.sort-select {
  width: 120px;
}
</style>

<template>
  <div ref="container" class="waterfall-wrap">
    <div class="waterfall" v-if="images.length">
      <div v-for="(col, ci) in columnsData" :key="ci" class="wf-col">
        <ImageCard
          v-for="image in col"
          :key="image.id"
          :image="image"
        />
      </div>
    </div>

    <div class="skeleton-grid" v-if="loading && !images.length">
      <el-skeleton
        v-for="n in 12"
        :key="n"
        animated
        class="skeleton-item"
      >
        <template #template>
          <el-skeleton-item
            variant="image"
            :style="{ height: (Math.random() * 120 + 160) + 'px', borderRadius: '8px' }"
          />
        </template>
      </el-skeleton>
    </div>

    <div ref="sentinel" class="sentinel"></div>

    <div class="load-more-tip" v-if="loading && images.length">
      <el-icon class="spinning"><Loading /></el-icon>
      <span>加载中...</span>
    </div>

    <div class="error-box" v-if="errorMsg && !loading">
      <span>{{ errorMsg }}</span>
      <el-button size="small" @click="retry">重试</el-button>
    </div>

    <div class="empty-box" v-if="!loading && !errorMsg && !images.length">
      <el-icon><Picture /></el-icon>
      <span>这里还没有图片</span>
    </div>

    <div class="no-more" v-if="noMore && images.length">
      <span>已加载全部图片</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import ImageCard from './ImageCard.vue'

const props = defineProps({
  fetchFn: { type: Function, required: true },
  params: { type: Object, default: () => ({}) }
})

const images = ref([])
const loading = ref(false)
const noMore = ref(false)
const errorMsg = ref('')
const page = ref(1)
const sentinel = ref(null)
const container = ref(null)
const colCount = ref(3)
let observer = null
let resizeObserver = null
let loadVersion = 0

/**
 * 自己分列，不用 CSS columns。
 * columns 方案在追加数据时会把整块重新分配，Chrome 上偶尔会留下上一帧的卡片
 * （同一张图看起来出现了两次），顺带还有滚动位置跳动的问题。
 */
const columnsData = computed(() => {
  const n = colCount.value
  const buckets = Array.from({ length: n }, () => [])
  const heights = new Array(n).fill(0)
  for (const img of images.value) {
    let shortest = 0
    for (let i = 1; i < n; i++) {
      if (heights[i] < heights[shortest]) shortest = i
    }
    buckets[shortest].push(img)
    // 用图片自身宽高比估高度，宽设成 1 个单位即可
    const ratio = img.width && img.height ? img.height / img.width : 1.4
    heights[shortest] += ratio
  }
  return buckets
})

function updateCols() {
  const w = container.value?.clientWidth || window.innerWidth
  colCount.value = w > 900 ? 3 : w > 480 ? 2 : 1
}

function paramsKey() {
  return JSON.stringify(props.params || {})
}

const lastParamsKey = ref(paramsKey())

async function loadMore() {
  if (loading.value || noMore.value || errorMsg.value) return
  loading.value = true
  const myVer = ++loadVersion
  const myKey = paramsKey()
  try {
    const res = await props.fetchFn({ ...props.params, page: page.value, size: 20 })
    if (myVer !== loadVersion) return
    if (myKey !== paramsKey()) return
    const list = res.data?.list || []
    const total = res.data?.total || 0
    // 客户端按 id 去重，确保任何来源的分页重叠都不会导致同一图片重复展示
    const seen = new Set(images.value.map(img => img.id))
    const fresh = list.filter(img => !seen.has(img.id))
    images.value.push(...fresh)
    if (images.value.length >= total || list.length === 0) {
      noMore.value = true
    } else {
      page.value++
    }
  } catch (e) {
    if (myVer !== loadVersion) return
    // 失败不推进页码，给用户一个明确的重试入口（以前这里静默吞掉了错误）
    errorMsg.value = e?.message || '加载失败，请检查网络'
  } finally {
    if (myVer === loadVersion) loading.value = false
  }
}

function retry() {
  errorMsg.value = ''
  loadMore()
}

function reset() {
  loadVersion++
  images.value = []
  page.value = 1
  noMore.value = false
  errorMsg.value = ''
  loading.value = false
  loadMore()
}

watch(() => props.params, (nv, ov) => {
  const k = paramsKey()
  if (k === lastParamsKey.value) return
  lastParamsKey.value = k
  reset()
}, { deep: true })

onMounted(() => {
  observer = new IntersectionObserver(entries => {
    if (entries[0].isIntersecting) loadMore()
  }, { rootMargin: '200px' })
  if (sentinel.value) observer.observe(sentinel.value)

  updateCols()
  if (window.ResizeObserver && container.value) {
    resizeObserver = new ResizeObserver(updateCols)
    resizeObserver.observe(container.value)
  } else {
    window.addEventListener('resize', updateCols)
  }

  loadMore()
})

onUnmounted(() => {
  if (observer) observer.disconnect()
  if (resizeObserver) resizeObserver.disconnect()
  else window.removeEventListener('resize', updateCols)
})
</script>

<style scoped>
.waterfall-wrap {
  width: 100%;
}

.waterfall {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.wf-col {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-grid {
  columns: 3;
  column-gap: 16px;
}

.skeleton-item {
  break-inside: avoid;
  margin-bottom: 16px;
}

.sentinel {
  height: 1px;
}

.load-more-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 24px;
  color: #767676;
  font-size: 14px;
}

.no-more {
  text-align: center;
  padding: 24px;
  color: #767676;
  font-size: 13px;
}

.empty-box,
.error-box {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 60px 20px;
  color: #999999;
  font-size: 14px;
}

.spinning {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@media (max-width: 900px) {
  .skeleton-grid { columns: 2; }
}

@media (max-width: 480px) {
  .skeleton-grid { columns: 1; }
}
</style>
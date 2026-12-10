<template>
  <div class="downloads-page">
    <!-- Filters -->
    <div class="toolbar">
      <el-input
        v-model="filters.keyword"
        placeholder="搜索图片标题 / 用户名"
        clearable
        style="width: 240px"
        @keyup.enter="loadData"
        @clear="loadData"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>

      <el-checkbox v-model="filters.today" label="只看今天" @change="loadData" />

      <el-tag
        v-if="filters.imageId"
        closable
        type="info"
        @close="clearImageFilter"
      >
        只看某张图（ID {{ filters.imageId }}）
      </el-tag>

      <el-button @click="loadData" type="primary" class="search-btn">
        <el-icon><Search /></el-icon> 查询
      </el-button>
    </div>

    <!-- Table -->
    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="编号" width="80" align="center" />

        <el-table-column label="图片" min-width="260">
          <template #default="{ row }">
            <div class="img-cell">
              <img
                v-if="row.urlSmall"
                :src="row.urlSmall"
                :alt="row.title"
                class="thumb"
              />
              <div class="img-meta">
                <p class="img-title">{{ row.title || '（图片已删除）' }}</p>
                <p class="img-id">图片 ID：{{ row.imageId }}</p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="用户" width="140">
          <template #default="{ row }">
            <span v-if="row.username">{{ row.username }}</span>
            <span v-else class="muted">未记录用户</span>
          </template>
        </el-table-column>

        <el-table-column label="规格" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ qualityText(row.quality) }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="下载时间" width="170">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>

        <el-table-column label="操作" width="110" align="center">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="onlyThisImage(row)">只看此图</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[20, 50, 100]"
          layout="total, sizes, prev, pager, next"
          @current-change="loadData"
          @size-change="onSizeChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getDownloads } from '../../api/admin/downloads'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(20)

const filters = reactive({
  keyword: '',
  today: route.query.today === '1',
  imageId: route.query.imageId ? Number(route.query.imageId) : null
})

async function loadData() {
  loading.value = true
  try {
    const params = {
      page: page.value,
      size: pageSize.value
    }
    if (filters.keyword) params.keyword = filters.keyword
    if (filters.today) params.today = 1
    if (filters.imageId) params.imageId = filters.imageId

    const res = await getDownloads(params)
    const data = res.data || {}
    tableData.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function onSizeChange() {
  page.value = 1
  loadData()
}

function clearImageFilter() {
  filters.imageId = null
  page.value = 1
  router.replace({ path: '/admin/downloads' })
  loadData()
}

function onlyThisImage(row) {
  filters.imageId = row.imageId
  page.value = 1
  router.replace({ path: '/admin/downloads', query: { imageId: row.imageId } })
  loadData()
}

function qualityText(q) {
  return { original: '原图', large: '大图', medium: '中图' }[q] || q || '-'
}

function formatDate(t) {
  if (!t) return '-'
  return String(t).replace('T', ' ').slice(0, 19)
}

watch(
  () => route.query.imageId,
  (val) => {
    const next = val ? Number(val) : null
    if (next !== filters.imageId) {
      filters.imageId = next
      page.value = 1
      loadData()
    }
  }
)

onMounted(loadData)
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 18px;
  flex-wrap: wrap;
}

.table-wrap {
  background: #ffffff;
  border-radius: 10px;
  padding: 8px 16px 16px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.img-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.thumb {
  width: 60px;
  height: 42px;
  object-fit: cover;
  border-radius: 4px;
  background: #e0e0e0;
  flex-shrink: 0;
}

.img-meta {
  min-width: 0;
}

.img-title {
  font-size: 13px;
  color: #111111;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 200px;
}

.img-id {
  font-size: 12px;
  color: #999999;
  margin-top: 2px;
}

.muted {
  color: #bbbbbb;
  font-size: 13px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
<template>
  <div class="images-page">
    <!-- Filters -->
    <div class="toolbar">
      <el-input
        v-model="filters.keyword"
        placeholder="搜索摄影师/标题"
        clearable
        style="width: 220px"
        @keyup.enter="loadData"
        @clear="loadData"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>

      <el-select v-model="filters.categoryId" placeholder="分类筛选" clearable style="width: 150px" @change="loadData">
        <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
      </el-select>

      <el-select v-model="filters.status" placeholder="状态筛选" clearable style="width: 120px" @change="loadData">
        <el-option label="启用" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>

      <el-button @click="loadData" type="primary" class="search-btn">
        <el-icon><Search /></el-icon> 查询
      </el-button>
    </div>

    <!-- Table -->
    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="缩略图" width="80">
          <template #default="{ row }">
            <img
              :src="row.urlSmall"
              :alt="row.photographer"
              style="width:60px; height:42px; object-fit:cover; border-radius:4px; background:#e0e0e0;"
            />
          </template>
        </el-table-column>
        <el-table-column prop="photographer" label="摄影师" min-width="120" />
        <el-table-column label="分类" width="100">
          <template #default="{ row }">{{ getCategoryName(row.categoryId) }}</template>
        </el-table-column>
        <el-table-column label="下载次数" width="100" align="center">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="viewDownloads(row)">
              {{ row.downloadCount }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <el-button
              size="small"
              :type="row.status === 1 ? 'warning' : 'success'"
              text
              @click="toggleStatus(row)"
            >{{ row.status === 1 ? '禁用' : '启用' }}</el-button>
            <el-popconfirm title="确认删除该图片？" @confirm="deleteRow(row)">
              <template #reference>
                <el-button size="small" type="danger" text>删除</el-button>
              </template>
            </el-popconfirm>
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
          @change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getImages, updateImageStatus, deleteImage } from '../../api/admin/images'
import { getCategories } from '../../api/admin/categories'
import { ElMessage } from 'element-plus'

const router = useRouter()

const tableData = ref([])
const categories = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)
const filters = ref({ keyword: '', categoryId: null, status: null })

function getCategoryName(id) {
  return categories.value.find(c => c.id === id)?.name || '-'
}

function formatDate(val) {
  if (!val) return '-'
  return new Date(val).toLocaleString('zh-CN', { hour12: false })
}

function viewDownloads(row) {
  router.push({ path: '/admin/downloads', query: { imageId: row.id } })
}

async function loadData() {
  loading.value = true
  try {
    const res = await getImages({
      page: page.value,
      size: pageSize.value,
      keyword: filters.value.keyword || undefined,
      categoryId: filters.value.categoryId || undefined,
      status: filters.value.status ?? undefined
    })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

async function toggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await updateImageStatus(row.id, newStatus)
    ElMessage.success(newStatus === 1 ? '已启用，前台立即可见' : '已禁用，前台已隐藏')
    loadData()
  } catch (e) {
    // 错误提示已由拦截器统一弹出
  }
}

async function deleteRow(row) {
  try {
    await deleteImage(row.id)
    ElMessage.success('已删除')
    if (tableData.value.length === 1 && page.value > 1) page.value -= 1
    loadData()
  } catch (e) {
    // 错误提示已由拦截器统一弹出
  }
}

onMounted(async () => {
  const res = await getCategories()
  categories.value = res.data || []
  loadData()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 20px;
  background: #ffffff;
  padding: 16px;
  border-radius: 10px;
}

.search-btn {
  background: #000000;
  border-color: #000000;
}

.table-wrap {
  background: #ffffff;
  border-radius: 10px;
  padding: 16px;
}

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>

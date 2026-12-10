<template>
  <div class="sync-page">
    <div class="toolbar">
      <el-button @click="triggerAll" :loading="syncing" :disabled="running" class="sync-btn">
        <el-icon><Refresh /></el-icon> 立即同步全部
      </el-button>
    </div>

    <!-- 同步进度 -->
    <div v-if="progress" class="progress-card">
      <div class="progress-head">
        <span class="progress-title">
          <el-icon v-if="running" class="is-loading"><Loading /></el-icon>
          {{ progressTitle }}
        </span>
        <span class="progress-pct" :class="progress.status">{{ progress.percent }}%</span>
      </div>
      <el-progress
        :percentage="progress.percent"
        :stroke-width="8"
        :show-text="false"
        :status="progressBarStatus"
      />
      <div class="progress-meta">
        <span v-if="progress.status !== 'done'" class="msg">{{ progress.message }}</span>
        <span v-if="running && progress.target" class="nums">
          已抓 {{ progress.fetched }} / {{ progress.target }} 张
          · 新增 {{ progress.saved }} 张
          · 第 {{ progress.page }} 页
        </span>
        <span v-else-if="progress.status === 'done'" class="nums done-nums">
          共抓取 {{ progress.totalFetched ?? progress.fetched }} 张
          · 新增 <b>{{ progress.totalSaved ?? progress.saved }}</b> 张
        </span>
      </div>
    </div>

    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="分类" min-width="170">
          <template #default="{ row }">
            {{ catName(row) }}
          </template>
        </el-table-column>
        <el-table-column label="每次抓取（张）" width="170" align="center">
          <template #default="{ row }">
            <el-input-number
              v-model="row.perPage"
              :min="1"
              :max="500"
              :step="10"
              size="small"
              controls-position="right"
              style="width: 120px"
              @change="savePerPage(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="启用状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.enabled"
              :active-value="1"
              :inactive-value="0"
              @change="quickSave(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="下次从第几页抓" width="130" align="center">
          <template #default="{ row }">
            {{ (row.lastPage || 0) + 1 }} 页
          </template>
        </el-table-column>
        <el-table-column label="上次同步" min-width="160">
          <template #default="{ row }">
            {{ row.lastSyncAt ? formatDate(row.lastSyncAt) : '从未同步' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <el-button size="small" text @click="openEdit(row)">编辑</el-button>
            <el-button
              size="small"
              text
              type="success"
              :disabled="running"
              @click="triggerOne(row)"
            >立即同步</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Edit Dialog -->
    <el-dialog v-model="dialogVisible" title="编辑同步配置" width="440px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="所属分类">
          <span class="form-cat">{{ editName }}</span>
        </el-form-item>
        <el-form-item label="英文搜索词">
          <el-input v-model="form.query" placeholder="如 nature" />
          <p class="form-tip">发给 Pexels 的搜索词必须用英文，前台显示的是上面的分类名。</p>
        </el-form-item>
        <el-form-item label="每次抓取数">
          <el-input-number v-model="form.perPage" :min="1" :max="500" :step="10" />
          <p class="form-tip">每次同步最多抓这么多张。Pexels 单页最多 24 张，程序会自动翻页凑够。</p>
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save" class="save-btn">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import {
  getSyncConfigs,
  updateSyncConfig,
  triggerSync,
  getSyncProgress,
  getLatestSyncProgress
} from '../../api/admin/sync'
import { getCategories } from '../../api/admin/categories'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const loading = ref(false)
const syncing = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const form = ref({ query: '', perPage: 20, enabled: 1 })
const editName = ref('')
const progress = ref(null)
const catMap = ref({})
let editId = null
let timer = null

const running = computed(() => {
  const s = progress.value?.status
  return s === 'queued' || s === 'running'
})

const progressTitle = computed(() => {
  const p = progress.value
  if (!p) return ''
  if (p.status === 'queued') return '任务排队中'
  if (p.status === 'running') return p.mode === 'all' ? '正在同步全部分类' : '正在同步这个分类'
  if (p.status === 'failed') return '同步失败'
  const saved = p.totalSaved ?? p.saved ?? 0
  const fetched = p.totalFetched ?? p.fetched ?? 0
  if (!fetched) return '同步完成'
  return saved > 0 ? `同步完成，新增 ${saved} 张` : '同步完成，没有新图片'
})

const progressBarStatus = computed(() => {
  const s = progress.value?.status
  if (s === 'done') return 'success'
  if (s === 'failed') return 'exception'
  return ''
})

// Pexels 英文搜索词 -> 中文显示映射（实际发给 Pexels 的仍是英文 query）
const CN_MAP = {
  'nature': '自然风光',
  'architecture': '建筑城市',
  'people portrait': '人物肖像',
  'wildlife animals': '动物野生',
  'food beverage': '美食饮料',
  'travel adventure': '旅行探险',
  'technology business': '科技商业',
  'art creative': '艺术创意',
  'abstract': '抽象图案',
  'background': '背景纹理',
  'texture': '纹理素材',
  'pattern': '图案设计'
}

// 优先用分类名显示（分类改名后这里跟着变），拿不到再退回英文词的映射
function catName(row) {
  if (!row) return '-'
  const byId = catMap.value[row.categoryId]
  if (byId) return byId
  const key = String(row.query || '').trim().toLowerCase()
  return CN_MAP[key] || row.query || '-'
}

function formatDate(val) {
  if (!val) return '-'
  return new Date(val).toLocaleString('zh-CN', { hour12: false })
}

async function loadData() {
  loading.value = true
  try {
    const [res, cats] = await Promise.all([getSyncConfigs(), getCategories().catch(() => null)])
    tableData.value = res.data || []
    const map = {}
    ;(cats?.data || []).forEach((c) => { map[c.id] = c.name })
    catMap.value = map
  } finally {
    loading.value = false
  }
}

function openEdit(row) {
  editId = row.id
  editName.value = catName(row)
  form.value = { query: row.query, perPage: row.perPage, enabled: row.enabled }
  dialogVisible.value = true
}

async function save() {
  saving.value = true
  try {
    await updateSyncConfig(editId, form.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

async function quickSave(row) {
  await updateSyncConfig(row.id, { query: row.query, perPage: row.perPage, enabled: row.enabled })
  ElMessage.success('状态已更新')
}

async function savePerPage(row) {
  try {
    await updateSyncConfig(row.id, { query: row.query, perPage: row.perPage, enabled: row.enabled })
    ElMessage.success(`「${catName(row)}」每次抓取改为 ${row.perPage} 张，下次同步生效`)
  } catch (e) {
    // 错误提示由拦截器统一弹出
    loadData()
  }
}

function stopPoll() {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

function poll(taskId) {
  stopPoll()
  timer = setInterval(async () => {
    try {
      const res = await getSyncProgress(taskId)
      progress.value = res.data
      if (res.data?.status === 'done' || res.data?.status === 'failed') {
        stopPoll()
        loadData()
        if (res.data.status === 'done') {
          ElMessage.success(res.data.message || '同步完成')
        } else {
          ElMessage.error(res.data.message || '同步失败')
        }
      }
    } catch (e) {
      stopPoll()
    }
  }, 800)
}

async function triggerAll() {
  syncing.value = true
  try {
    const res = await triggerSync(null)
    const taskId = res.data?.taskId
    if (taskId) {
      progress.value = { status: 'queued', percent: 0, mode: 'all', message: '任务已排入后台，马上开始' }
      poll(taskId)
    }
  } finally {
    syncing.value = false
  }
}

async function triggerOne(row) {
  try {
    const res = await triggerSync(row.id)
    const taskId = res.data?.taskId
    if (taskId) {
      progress.value = { status: 'queued', percent: 0, mode: 'single', message: `「${catName(row)}」排队中` }
      poll(taskId)
    }
  } finally {
    // 进度条自己会结束，这里不用管 loading
  }
}

onMounted(async () => {
  loadData()
  // 刷新页面时如果后台还在跑，接上进度
  try {
    const res = await getLatestSyncProgress()
    const p = res.data
    if (!p) return
    // 刚才那次同步的结果也留着，刷新后还能看到「新增了多少张」
    progress.value = p
    if (p.status === 'running' || p.status === 'queued') {
      poll(p.taskId)
    }
  } catch (e) {
    // 忽略，最近没有任务
  }
})

onUnmounted(stopPoll)
</script>

<style scoped>
.toolbar {
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 14px;
}

.sync-btn {
  background: #000000;
  color: #ffffff;
  border-color: #000000;
}

.sync-btn:hover {
  background: #333333;
  border-color: #333333;
}

.progress-card {
  background: #ffffff;
  border-radius: 10px;
  padding: 16px 18px;
  margin-bottom: 16px;
}

.progress-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 10px;
}

.progress-title {
  font-size: 14px;
  font-weight: 600;
  color: #111111;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.progress-pct {
  font-size: 20px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
  color: #111111;
}

.progress-pct.done {
  color: #1a7f37;
}

.progress-pct.failed {
  color: #d1242f;
}

.progress-meta {
  margin-top: 10px;
  display: flex;
  justify-content: space-between;
  gap: 16px;
  font-size: 12px;
  color: #777777;
}

.progress-meta .nums {
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}

.table-wrap {
  background: #ffffff;
  border-radius: 10px;
  padding: 16px;
}

.save-btn {
  background: #000000;
  border-color: #000000;
}

.save-btn:hover {
  background: #333333;
  border-color: #333333;
}

.form-tip {
  font-size: 12px;
  color: #999999;
  line-height: 1.5;
  margin-top: 6px;
}

.done-nums b {
  font-size: 13px;
  color: #2E7D32;
}

.form-cat {
  font-size: 14px;
  color: #1A1A1A;
}
</style>

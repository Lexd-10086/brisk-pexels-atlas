<template>
  <div class="users-page">
    <div class="toolbar">
      <el-input
        v-model="filters.keyword"
        placeholder="搜索用户名"
        clearable
        class="search-input"
        @keyup.enter="reload"
        @clear="reload"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>

      <el-select v-model="filters.status" placeholder="全部状态" clearable class="status-select" @change="reload">
        <el-option label="正常" :value="1" />
        <el-option label="已禁用" :value="0" />
      </el-select>

      <el-button @click="reload">查询</el-button>

      <div class="spacer"></div>
      <span class="total-tip">共 {{ total }} 位注册用户</span>
    </div>

    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="username" label="用户名" min-width="120">
          <template #default="{ row }">
            <div class="user-cell">
              <span class="avatar">{{ (row.username || '?').slice(0, 1).toUpperCase() }}</span>
              <span>{{ row.username }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="160">
          <template #default="{ row }">
            <span class="muted">{{ row.email || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="downloadCount" label="下载次数" width="100" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '已禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="170" align="center">
          <template #default="{ row }">
            <span class="muted">{{ formatTime(row.createdAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="上次登录" width="170" align="center">
          <template #default="{ row }">
            <span class="muted">{{ formatTime(row.lastLoginAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <el-button
              size="small"
              text
              @click="toggleStatus(row)"
            >{{ row.status === 1 ? '禁用' : '启用' }}</el-button>
            <el-popconfirm title="确认删除该用户？此操作不可恢复" @confirm="removeUser(row)">
              <template #reference>
                <el-button size="small" type="danger" text>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          layout="prev, pager, next, total"
          :total="total"
          :page-size="pageSize"
          :current-page="page"
          @current-change="onPageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUsers, updateUserStatus, deleteUser } from '../../api/admin/users'

const tableData = ref([])
const loading = ref(false)
const total = ref(0)
const page = ref(1)
const pageSize = 20

const filters = reactive({ keyword: '', status: null })

function formatTime(value) {
  if (!value) return '—'
  return String(value).replace('T', ' ').slice(0, 19)
}

async function loadData() {
  loading.value = true
  try {
    const res = await getUsers({
      keyword: filters.keyword || undefined,
      status: filters.status === null ? undefined : filters.status,
      page: page.value,
      size: pageSize
    })
    tableData.value = res.data?.list || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 1
  loadData()
}

function onPageChange(p) {
  page.value = p
  loadData()
}

async function toggleStatus(row) {
  const next = row.status === 1 ? 0 : 1
  await updateUserStatus(row.id, next)
  ElMessage.success(next === 1 ? '已启用该用户' : '已禁用该用户')
  loadData()
}

async function removeUser(row) {
  await deleteUser(row.id)
  ElMessage.success('用户已删除')
  if (tableData.value.length === 1 && page.value > 1) page.value -= 1
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.toolbar {
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-input {
  width: 240px;
}

.status-select {
  width: 140px;
}

.spacer {
  flex: 1;
}

.total-tip {
  font-size: 13px;
  color: #767676;
}

.table-wrap {
  background: #ffffff;
  border-radius: 10px;
  padding: 16px;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.avatar {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  background: #111111;
  color: #ffffff;
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.muted {
  color: #767676;
  font-size: 13px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
<template>
  <div class="categories-page">
    <div class="toolbar">
      <el-button @click="openAdd" class="add-btn">
        <el-icon><Plus /></el-icon> 新增分类
      </el-button>
    </div>

    <div class="table-wrap">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="name"   label="分类名称" min-width="120" />
        <el-table-column prop="nameEn" label="英文名"   min-width="140" />
        <el-table-column prop="imageCount" label="图片数" width="90" align="center" />
        <el-table-column prop="sort"   label="排序"     width="70" align="center" />
        <el-table-column label="状态"  width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="center">
          <template #default="{ row }">
            <el-button size="small" text @click="openEdit(row)">编辑</el-button>
            <el-tooltip
              v-if="row.imageCount > 0"
              :content="`「${row.name}」下还有 ${row.imageCount} 张图片，先移走图片才能删除`"
              placement="top"
            >
              <span>
                <el-button size="small" type="danger" text disabled>删除</el-button>
              </span>
            </el-tooltip>
            <el-popconfirm
              v-else
              title="确认删除该分类？"
              @confirm="deleteRow(row)"
            >
              <template #reference>
                <el-button size="small" type="danger" text>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Dialog -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '新增分类'" width="480px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="如：自然风光" />
        </el-form-item>
        <el-form-item label="英文名" prop="nameEn">
          <el-input v-model="form.nameEn" placeholder="如：nature（Pexels搜索词）" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="如：PictureFilled" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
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
import { ref, onMounted } from 'vue'
import { getCategories, addCategory, updateCategory, deleteCategory } from '../../api/admin/categories'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const emptyForm = () => ({ name: '', nameEn: '', icon: '', sort: 0, status: 1 })
const form = ref(emptyForm())
let editId = null

const rules = {
  name:   [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  nameEn: [{ required: true, message: '请输入英文名（Pexels搜索词）', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getCategories()
    tableData.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openAdd() {
  isEdit.value = false
  editId = null
  form.value = emptyForm()
  dialogVisible.value = true
}

function openEdit(row) {
  isEdit.value = true
  editId = row.id
  form.value = { name: row.name, nameEn: row.nameEn, icon: row.icon, sort: row.sort, status: row.status }
  dialogVisible.value = true
}

async function save() {
  await formRef.value.validate(async valid => {
    if (!valid) return
    saving.value = true
    try {
      if (isEdit.value) {
        await updateCategory(editId, form.value)
      } else {
        await addCategory(form.value)
      }
      ElMessage.success('保存成功')
      dialogVisible.value = false
      loadData()
    } finally {
      saving.value = false
    }
  })
}

async function deleteRow(row) {
  try {
    await deleteCategory(row.id)
    ElMessage.success('已删除')
    loadData()
  } catch (e) {
    // 错误提示由 request 拦截器统一弹出（如分类下还有图片）
  }
}

onMounted(loadData)
</script>

<style scoped>
.toolbar {
  margin-bottom: 16px;
}

.add-btn {
  background: #000000;
  color: #ffffff;
  border-color: #000000;
}

.add-btn:hover {
  background: #333333;
  border-color: #333333;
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
</style>

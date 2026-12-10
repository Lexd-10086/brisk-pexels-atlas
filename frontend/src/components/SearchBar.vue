<template>
  <div class="search-bar">
    <el-input
      v-model="keyword"
      :placeholder="placeholder"
      size="large"
      @keyup.enter="doSearch"
      clearable
      class="search-input"
    >
      <template #prefix>
        <el-icon><Search /></el-icon>
      </template>
      <template #append>
        <el-button @click="doSearch" class="search-btn">搜索</el-button>
      </template>
    </el-input>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { verifyKey } from '../api/accessKey'
import { enterAdminWithKey } from '../utils/secret'

const props = defineProps({
  placeholder: { type: String, default: '搜索高质量图片...' },
  initialValue: { type: String, default: '' }
})

const emit = defineEmits(['search'])
const router = useRouter()
const keyword = ref(props.initialValue)

async function doSearch() {
  const kw = keyword.value.trim()
  if (!kw) return

  // 输入的是今天那串 10 位密钥，就直接进后台；否则当普通关键词搜
  if (/^[2-9A-HJ-NP-Z]{10}$/i.test(kw)) {
    const res = await verifyKey(kw)
    if (res.data === true) {
      enterAdminWithKey(kw.toUpperCase())
      return
    }
  }

  emit('search', kw)
  router.push({ path: '/search', query: { q: kw } })
}
</script>

<style scoped>
.search-bar {
  width: 100%;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 28px 0 0 28px;
  padding: 0 20px;
  background: #ffffff;
  box-shadow: none;
  border: none;
  height: 52px;
}

.search-input :deep(.el-input-group__append) {
  border-radius: 0 28px 28px 0;
  background: #000000;
  border: none;
  padding: 0 28px;
}

.search-btn {
  background: #000000;
  color: #ffffff;
  border: none;
  font-size: 15px;
  font-weight: 500;
}

.search-btn:hover {
  background: #333333;
  color: #ffffff;
}
</style>

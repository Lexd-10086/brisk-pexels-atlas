<template>
  <el-dialog
    v-model="secretDialog.visible"
    width="400px"
    align-center
    append-to-body
    :lock-scroll="true"
    class="secret-dialog"
  >
    <div class="secret-body">
      <code class="key">{{ secretDialog.key }}</code>
      <el-button text class="copy" @click="copyKey">{{ copied ? '已复制' : '复制密钥' }}</el-button>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { secretDialog } from '../utils/secret'

const copied = ref(false)

async function copyKey() {
  try {
    await navigator.clipboard.writeText(secretDialog.key)
  } catch (e) {
    ElMessage.warning('浏览器不让复制，手动选中吧')
    return
  }
  copied.value = true
  setTimeout(() => { copied.value = false }, 2000)
}
</script>

<style scoped>
.secret-body {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14px;
  padding: 10px 4px 14px;
}

.key {
  font-family: ui-monospace, "SFMono-Regular", Consolas, monospace;
  font-size: 28px;
  font-weight: 700;
  letter-spacing: 3px;
  color: #111111;
  user-select: all;
}

.copy {
  font-size: 13px;
  color: #767676;
  flex-shrink: 0;
}
</style>

<style>
.secret-dialog {
  border-radius: 14px;
}

.secret-dialog .el-dialog__header {
  padding: 0;
  margin: 0;
}

.secret-dialog .el-dialog__body {
  padding: 18px 24px 10px;
}
</style>
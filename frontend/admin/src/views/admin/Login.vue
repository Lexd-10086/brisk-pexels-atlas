<template>
  <div class="login-page">
    <div class="login-card">
      <h1 class="title"><img :src="markTile" alt="" class="title-mark" />ImgHub 管理后台</h1>
      <p class="sub">填写用户名和今日密钥</p>

      <el-form :model="form" :rules="rules" ref="formRef" @submit.prevent="doLogin">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码 / 每日密钥"
            size="large"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="doLogin"
          />
        </el-form-item>
        <el-button
          type="primary"
          size="large"
          :loading="loading"
          @click="doLogin"
          class="login-btn"
        >登录</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '../../api/admin/auth'
import { ElMessage } from 'element-plus'
import markTile from '../../assets/logo/mark-tile.svg'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const form = ref({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function doLogin() {
  if (!formRef.value) return
  await formRef.value.validate(async valid => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login(form.value)
      if (res.data?.token) {
        localStorage.setItem('admin_token', res.data.token)
        ElMessage.success('登录成功')
        router.push('/admin/dashboard')
      } else {
        ElMessage.error(res.msg || '登录失败')
      }
    } catch (e) {
      // handled by interceptor
    } finally {
      loading.value = false
    }
  })
}

</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-card {
  background: #ffffff;
  border-radius: 12px;
  padding: 48px 40px;
  width: 380px;
  box-shadow: 0 4px 24px rgba(0,0,0,0.08);
}

.title {
  font-size: 22px;
  font-weight: 700;
  color: #111111;
  margin-bottom: 6px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 9px;
}

.title-mark {
  width: 26px;
  height: 26px;
  display: block;
  flex-shrink: 0;
}

.sub {
  font-size: 13px;
  color: #767676;
  text-align: center;
  margin-bottom: 32px;
}

.el-form-item {
  margin-bottom: 16px;
}

.login-btn {
  width: 100%;
  background: #000000;
  border-color: #000000;
  margin-top: 8px;
  border-radius: 6px;
}

.login-btn:hover {
  background: #333333;
  border-color: #333333;
}
</style>

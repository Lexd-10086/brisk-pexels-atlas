<template>
  <el-dialog
    v-model="authDialog.visible"
    :show-close="true"
    width="420px"
    align-center
    append-to-body
    :lock-scroll="true"
    class="auth-dialog"
    @closed="resetForm"
  >
    <template #header>
      <div class="dialog-head">
        <span class="brand">ImgHub</span>
        <span class="sub">{{ authDialog.mode === 'login' ? '登录后即可下载图片' : '注册一个新账号' }}</span>
      </div>
    </template>

    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      size="large"
      @submit.prevent="submit"
    >
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="3-20 位字母、数字或中文" autocomplete="username" />
      </el-form-item>

      <el-form-item v-if="authDialog.mode === 'register'" label="邮箱（可选）" prop="email">
        <el-input v-model="form.email" placeholder="用于以后找回账号" autocomplete="email" />
      </el-form-item>

      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          show-password
          placeholder="至少 6 位"
          autocomplete="current-password"
          @keyup.enter="submit"
        />
      </el-form-item>

      <el-form-item v-if="authDialog.mode === 'register'" label="确认密码" prop="confirm">
        <el-input
          v-model="form.confirm"
          type="password"
          show-password
          placeholder="再输入一次"
          autocomplete="new-password"
          @keyup.enter="submit"
        />
      </el-form-item>

      <el-button
        type="primary"
        class="submit-btn"
        :loading="loading"
        @click="submit"
      >
        {{ authDialog.mode === 'login' ? '登录' : '注册并登录' }}
      </el-button>

      <div class="switch-line">
        <template v-if="authDialog.mode === 'login'">
          还没有账号？<a @click="authDialog.mode = 'register'">立即注册</a>
        </template>
        <template v-else>
          已经有账号了？<a @click="authDialog.mode = 'login'">去登录</a>
        </template>
      </div>
    </el-form>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { authDialog, setLogin } from '../utils/auth'
import { login, register } from '../api/user'

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '', confirm: '', email: '' })

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为 3-20 位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度为 6-32 位', trigger: 'blur' }
  ],
  confirm: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

watch(() => authDialog.mode, () => {
  formRef.value?.clearValidate()
})

function resetForm() {
  form.username = ''
  form.password = ''
  form.confirm = ''
  form.email = ''
  loading.value = false
  formRef.value?.clearValidate()
}

async function submit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }

  loading.value = true
  try {
    const payload = { username: form.username.trim(), password: form.password }
    if (authDialog.mode === 'register') payload.email = form.email.trim() || undefined

    const res = authDialog.mode === 'login' ? await login(payload) : await register(payload)
    setLogin(res.data?.token, res.data?.user)
    ElMessage.success(authDialog.mode === 'login' ? '登录成功' : '注册成功，已自动登录')
  } catch (e) {
    // 错误提示已由 request 拦截器统一弹出
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.dialog-head {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.brand {
  font-size: 22px;
  font-weight: 700;
  color: #111111;
  letter-spacing: -0.5px;
}

.sub {
  font-size: 13px;
  color: #767676;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
  font-weight: 600;
}

.switch-line {
  margin-top: 14px;
  text-align: center;
  font-size: 13px;
  color: #767676;
}

.switch-line a {
  color: #111111;
  font-weight: 600;
  cursor: pointer;
  margin-left: 2px;
}

.switch-line a:hover {
  text-decoration: underline;
}
</style>

<style>
/* 弹窗被 append-to-body 挂到 body 下，scoped 样式够不到外框，这里单独写 */
.auth-dialog {
  border-radius: 14px;
  overflow: hidden;
}

.auth-dialog .el-dialog__header {
  padding: 22px 24px 0;
  margin-right: 0;
}

.auth-dialog .el-dialog__body {
  padding: 14px 24px 24px;
}

.auth-dialog .el-dialog__headerbtn {
  top: 14px;
  right: 14px;
}
</style>
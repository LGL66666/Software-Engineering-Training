<template>
  <div class="login-page">
    <main class="login-box">
      <h1>社区团购管理系统</h1>
      <p class="subtitle">使用演示账号登录对应端口</p>
      <form @submit.prevent="handleLogin">
        <div class="form-group" style="margin-bottom: 12px">
          <label>用户名</label>
          <input v-model="username" required placeholder="请输入用户名" />
          <span class="error">{{ errors.username }}</span>
        </div>
        <div class="form-group" style="margin-bottom: 12px">
          <label>密码</label>
          <input v-model="password" type="password" required placeholder="请输入密码" />
          <span class="error">{{ errors.password }}</span>
        </div>
        <button type="submit" class="btn btn-primary btn-block" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>
      <div v-if="message" class="message" :class="msgType" style="margin-top: 12px">{{ message }}</div>
      <div class="demo-hint">
        演示账号：<br />
        admin / admin123 (管理员)<br />
        user / user123 (用户)<br />
        leader / leader123 (团长)
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { login as loginApi } from '../api/auth.js'
import { useAuth } from '../composables/useAuth.js'
import { required } from '../utils/validators.js'

const router = useRouter()
const { login: saveAuth } = useAuth()

const username = ref('admin')
const password = ref('admin123')
const loading = ref(false)
const message = ref('')
const msgType = ref('error')
const errors = reactive({ username: '', password: '' })

async function handleLogin() {
  errors.username = required(username.value, '用户名')
  errors.password = required(password.value, '密码')
  if (errors.username || errors.password) return

  loading.value = true
  message.value = ''
  try {
    const data = await loginApi(username.value, password.value)
    saveAuth(data.token, data.role, String(data.userId), data.username)
    msgType.value = 'success'
    message.value = '登录成功'
    const role = data.role
    if (role === 'ADMIN') router.push('/admin')
    else if (role === 'USER') router.push('/user')
    else if (role === 'LEADER') router.push('/leader')
  } catch (e) {
    msgType.value = 'error'
    message.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

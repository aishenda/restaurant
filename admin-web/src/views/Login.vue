<template>
  <div class="login-wrap">
    <div class="login-card">
      <div class="login-logo">悦</div>
      <div class="login-title">悦味轩 管理后台</div>
      <div class="login-sub">请输入账号密码登录</div>
      <div class="form-group">
        <label>账号</label>
        <input class="form-control" v-model="username" placeholder="请输入账号" />
      </div>
      <div class="form-group">
        <label>密码</label>
        <input class="form-control" type="password" v-model="password" placeholder="请输入密码" @keyup.enter="login" />
      </div>
      <button class="btn btn-primary btn-block" @click="login" :disabled="loading">
        {{ loading ? '登录中...' : '登 录' }}
      </button>
    </div>
    <div v-if="toast" class="toast">{{ toast }}</div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { post, setToken } from '../api/request'

const router = useRouter()
const username = ref('admin')
const password = ref('admin123')
const loading = ref(false)
const toast = ref('')

async function login() {
  if (!username.value || !password.value) {
    showToast('请输入账号密码')
    return
  }
  loading.value = true
  try {
    const data = await post('/admin/login', {
      username: username.value,
      password: password.value
    })
    setToken(data.token)
    localStorage.setItem('adminRole', data.role || 'admin')
    localStorage.setItem('adminName', data.name || '')
    router.push('/dashboard')
  } catch (e) {
    showToast(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}

function showToast(msg) {
  toast.value = msg
  setTimeout(() => (toast.value = ''), 2500)
}
</script>

<style scoped>
.login-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #F5F0EA 0%, #E8D5C4 100%);
}

.login-card {
  background: #fff;
  border-radius: var(--radius-lg);
  padding: 48px 40px;
  width: 400px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
}

.login-logo {
  width: 72px;
  height: 72px;
  background: linear-gradient(135deg, var(--primary), #E09A6B);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  color: #fff;
  font-size: 32px;
  font-weight: 700;
}

.login-title {
  text-align: center;
  font-size: var(--font-xl);
  font-weight: 600;
  margin-bottom: 8px;
}

.login-sub {
  text-align: center;
  color: var(--text-hint);
  margin-bottom: 36px;
}
</style>

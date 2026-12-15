<template>
  <div class="layout">
    <!-- 侧边栏 -->
    <aside class="sidebar">
      <div class="sidebar-logo">
        <div class="logo-icon">悦</div>
        <div class="logo-name">悦味轩后台</div>
      </div>
      <nav class="sidebar-nav">
        <router-link
          v-for="item in visibleMenus"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: $route.path === item.path }"
        >
          <span class="nav-icon" v-html="item.icon"></span>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>
      <div class="sidebar-footer">
        <a class="nav-item" @click="logout">
          <span class="nav-icon">&#8617;</span>
          <span>退出登录</span>
        </a>
      </div>
    </aside>

    <!-- 内容区 -->
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { clearToken } from '../api/request'

const router = useRouter()
const role = localStorage.getItem('adminRole') || 'admin'

const allMenus = [
  { path: '/dashboard', label: '仪表盘', icon: '&#9632;', roles: ['admin','merchant','store_manager','cashier'] },
  { path: '/merchant', label: '商户管理', icon: '&#9878;', roles: ['admin'] },
  { path: '/store', label: '门店管理', icon: '&#9783;', roles: ['admin','merchant'] },
  { path: '/dish', label: '菜品管理', icon: '&#9733;', roles: ['admin','merchant','store_manager','cashier'] },
  { path: '/category', label: '分类管理', icon: '&#9776;', roles: ['admin','merchant','store_manager'] },
  { path: '/order', label: '订单管理', icon: '&#9743;', roles: ['admin','merchant','store_manager','cashier'] },
  { path: '/reservation', label: '预约管理', icon: '&#9998;', roles: ['admin','merchant','store_manager'] },
  { path: '/banner', label: '轮播管理', icon: '&#10022;', roles: ['admin','merchant','store_manager'] },
  { path: '/role', label: '角色管理', icon: '&#9776;', roles: ['admin','merchant'] },
  { path: '/staff', label: '员工管理', icon: '&#9879;', roles: ['admin','merchant'] }
]

const visibleMenus = computed(() => {
  return allMenus.filter(m => m.roles.includes(role))
})

function logout() {
  clearToken()
  router.push('/login')
}
</script>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: var(--sidebar-width);
  background: var(--text);
  color: #fff;
  position: fixed;
  top: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  z-index: 100;
}

.sidebar-logo {
  padding: 24px 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-icon {
  width: 40px;
  height: 40px;
  background: var(--primary);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 700;
}

.logo-name { font-size: 16px; font-weight: 600; }

.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  overflow-y: auto;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 12px;
  cursor: pointer;
  color: rgba(255, 255, 255, 0.6);
  font-size: 14px;
  margin-bottom: 4px;
  transition: all 0.2s;
  text-decoration: none;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.08);
  color: #fff;
}

.nav-item.active {
  background: var(--primary);
  color: #fff;
}

.nav-icon {
  width: 20px;
  text-align: center;
  font-size: 16px;
}

.sidebar-footer {
  padding: 16px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.main {
  margin-left: var(--sidebar-width);
  flex: 1;
  padding: 24px 32px;
}
</style>

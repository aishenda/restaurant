<template>
  <div>
    <div class="page-header">
      <div>
        <div class="page-title">仪表盘</div>
        <div class="page-desc">经营数据一览</div>
      </div>
      <button class="btn btn-outline btn-sm" @click="load">&#8635; 刷新</button>
    </div>
    <div class="stat-grid">
      <div class="stat-card">
        <div class="label">总营收</div>
        <div class="value primary">&yen;{{ stats.totalRevenue || 0 }}</div>
        <div class="sub">已支付订单收入</div>
      </div>
      <div class="stat-card">
        <div class="label">今日订单</div>
        <div class="value">{{ stats.todayOrderCount || 0 }}</div>
        <div class="sub">总订单 {{ stats.orderCount || 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="label">待处理预约</div>
        <div class="value danger">{{ stats.pendingResvCount || 0 }}</div>
        <div class="sub">总预约 {{ stats.resvCount || 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="label">待确认订单</div>
        <div class="value danger">{{ stats.pendingOrderCount || 0 }}</div>
        <div class="sub">需及时处理</div>
      </div>
      <div class="stat-card">
        <div class="label">菜品数</div>
        <div class="value success">{{ stats.dishCount || 0 }}</div>
        <div class="sub">在售菜品</div>
      </div>
      <div class="stat-card">
        <div class="label">分类数</div>
        <div class="value">{{ stats.categoryCount || 0 }}</div>
        <div class="sub">菜品分类</div>
      </div>
      <div class="stat-card" v-if="role === 'admin'">
        <div class="label">用户数</div>
        <div class="value">{{ stats.userCount || 0 }}</div>
        <div class="sub">注册用户</div>
      </div>
      <div class="stat-card" v-if="role === 'admin'">
        <div class="label">商户数</div>
        <div class="value">{{ stats.merchantCount || 0 }}</div>
        <div class="sub">入驻商户</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { get } from '../api/request'

const stats = ref({})
const role = localStorage.getItem('adminRole') || 'admin'

async function load() {
  try {
    stats.value = await get('/admin/dashboard')
  } catch (e) {
    console.error(e)
  }
}

onMounted(load)
</script>

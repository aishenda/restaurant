import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'merchant', component: () => import('../views/Merchant.vue') },
      { path: 'store', component: () => import('../views/Store.vue') },
      { path: 'dish', component: () => import('../views/Dish.vue') },
      { path: 'category', component: () => import('../views/Category.vue') },
      { path: 'order', component: () => import('../views/Order.vue') },
      { path: 'reservation', component: () => import('../views/Reservation.vue') },
      { path: 'banner', component: () => import('../views/Banner.vue') },
      { path: 'role', component: () => import('../views/Role.vue') },
      { path: 'staff', component: () => import('../views/Staff.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('adminToken')
  if (to.path !== '/login' && !token) {
    return '/login'
  }
})

export default router

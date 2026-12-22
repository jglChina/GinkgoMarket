import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/product/:id',
    name: 'ProductDetail',
    component: () => import('@/views/ProductDetail.vue')
  },
  {
    path: '/seller/:id',
    name: 'SellerHome',
    component: () => import('@/views/SellerHome.vue')
  },
  {
    path: '/publish',
    name: 'Publish',
    meta: { requiresAuth: true },
    component: () => import('@/views/Publish.vue')
  },
  {
    path: '/my-products',
    name: 'MyProducts',
    meta: { requiresAuth: true },
    component: () => import('@/views/MyProducts.vue')
  },
  {
    path: '/orders',
    name: 'Orders',
    meta: { requiresAuth: true },
    component: () => import('@/views/Orders.vue')
  },
  {
    path: '/favorites',
    name: 'Favorites',
    meta: { requiresAuth: true },
    component: () => import('@/views/Favorites.vue')
  },
  {
    path: '/messages',
    name: 'Messages',
    meta: { requiresAuth: true },
    component: () => import('@/views/Messages.vue')
  },
  {
    // 管理端：嵌套路由，父级渲染布局，子级渲染具体页面
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        meta: { title: '数据看板' },
        component: () => import('@/views/admin/Dashboard.vue')
      },
      {
        path: 'products',
        name: 'AdminProducts',
        meta: { title: '商品审核' },
        component: () => import('@/views/admin/Products.vue')
      },
      {
        path: 'users',
        name: 'AdminUsers',
        meta: { title: '用户管理' },
        component: () => import('@/views/admin/Users.vue')
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        meta: { title: '订单查询' },
        component: () => import('@/views/admin/Orders.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')

  // 1. 需要登录的页面：没 token 跳登录，并记住原地址
  if (to.meta.requiresAuth && !token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  // 2. 需要管理员角色的页面：从本地用户信息里读 role 判断
  if (to.meta.requiresAdmin) {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
    if (userInfo?.role !== 'ADMIN') {
      ElMessage.error('没有操作权限')
      next('/')
      return
    }
  }

  next()
})

export default router

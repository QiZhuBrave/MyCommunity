import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/login',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页', requireAuth: true }
      },
      {
        path: 'orders/create',
        name: 'OrderCreate',
        component: () => import('@/views/order/OrderCreate.vue'),
        meta: { title: '发布订单', requireAuth: true }
      },
      {
        path: 'orders/my',
        name: 'MyOrders',
        component: () => import('@/views/order/MyOrders.vue'),
        meta: { title: '我的订单', requireAuth: true }
      },
      {
        path: 'orders/accepted',
        name: 'AcceptedOrders',
        component: () => import('@/views/order/AcceptedOrders.vue'),
        meta: { title: '我接的订单', requireAuth: true }
      },
      {
        path: 'orders/available',
        name: 'AvailableOrders',
        component: () => import('@/views/order/AvailableOrders.vue'),
        meta: { title: '可接单列表', requireAuth: true }
      },
      {
        path: 'orders/:id',
        name: 'OrderDetail',
        component: () => import('@/views/order/OrderDetail.vue'),
        meta: { title: '订单详情', requireAuth: true }
      },
      {
        path: 'certification',
        name: 'Certification',
        component: () => import('@/views/Certification.vue'),
        meta: { title: '认证中心', requireAuth: true }
      },
      {
        path: 'wallet',
        name: 'Wallet',
        component: () => import('@/views/Wallet.vue'),
        meta: { title: '我的钱包', requireAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心', requireAuth: true }
      },
      {
        path: 'notifications',
        name: 'Notifications',
        component: () => import('@/views/Notifications.vue'),
        meta: { title: '消息通知', requireAuth: true }
      }
    ]
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/AdminLogin.vue'),
    meta: { title: '管理员登录' }
  },
  {
    path: '/admin',
    component: () => import('@/layout/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '数据看板', requireAuth: true, isAdmin: true }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/Users.vue'),
        meta: { title: '用户管理', requireAuth: true, isAdmin: true }
      },
      {
        path: 'orders',
        name: 'AdminOrders',
        component: () => import('@/views/admin/Orders.vue'),
        meta: { title: '订单管理', requireAuth: true, isAdmin: true }
      },
      {
        path: 'certifications',
        name: 'AdminCertifications',
        component: () => import('@/views/admin/Certifications.vue'),
        meta: { title: '认证管理', requireAuth: true, isAdmin: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 社区便民服务` : '社区便民服务'

  // 管理员页面验证
  if (to.meta.isAdmin) {
    const adminToken = localStorage.getItem('adminToken')
    if (!adminToken) {
      next('/admin/login')
      return
    }
  }

  // 需要登录的页面
  if (to.meta.requireAuth && !to.meta.isAdmin) {
    if (!userStore.isLogin) {
      next('/login')
      return
    }
  }

  next()
})

export default router

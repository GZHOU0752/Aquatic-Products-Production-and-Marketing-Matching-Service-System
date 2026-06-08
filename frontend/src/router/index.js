import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/user/Login.vue'),
    meta: { title: '登录' },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/user/Register.vue'),
    meta: { title: '注册' },
  },
  {
    path: '/',
    component: () => import('@/components/layout/MainLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/Index.vue'),
        meta: { title: '首页' },
      },
      {
        path: 'supply',
        name: 'SupplyList',
        component: () => import('@/views/supply/List.vue'),
        meta: { title: '供应大厅' },
      },
      {
        path: 'supply/:id',
        name: 'SupplyDetail',
        component: () => import('@/views/supply/Detail.vue'),
        meta: { title: '供应详情' },
      },
      {
        path: 'supply/publish',
        name: 'SupplyPublish',
        component: () => import('@/views/supply/Publish.vue'),
        meta: { title: '发布供应', auth: true, role: ['FARMER', 'ADMIN'] },
      },
      {
        path: 'demand',
        name: 'DemandList',
        component: () => import('@/views/demand/List.vue'),
        meta: { title: '需求大厅' },
      },
      {
        path: 'demand/:id',
        name: 'DemandDetail',
        component: () => import('@/views/demand/Detail.vue'),
        meta: { title: '需求详情' },
      },
      {
        path: 'demand/publish',
        name: 'DemandPublish',
        component: () => import('@/views/demand/Publish.vue'),
        meta: { title: '发布需求', auth: true, role: ['BUYER', 'ADMIN'] },
      },
      {
        path: 'match',
        name: 'MatchCenter',
        component: () => import('@/views/match/Index.vue'),
        meta: { title: '智能匹配', auth: true, excludeRole: ['ADMIN'] },
      },
      {
        path: 'traceability/:supplyId',
        name: 'Traceability',
        component: () => import('@/views/traceability/Detail.vue'),
        meta: { title: '产地溯源' },
      },
      {
        path: 'order',
        name: 'OrderList',
        component: () => import('@/views/order/List.vue'),
        meta: { title: '我的订单', auth: true, excludeRole: ['ADMIN'] },
      },
      {
        path: 'order/:id',
        name: 'OrderDetail',
        component: () => import('@/views/order/Detail.vue'),
        meta: { title: '订单详情', auth: true },
      },
      {
        path: 'price',
        name: 'PriceTrend',
        component: () => import('@/views/price/Index.vue'),
        meta: { title: '价格行情' },
      },
      {
        path: 'user/profile',
        name: 'UserProfile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心', auth: true },
      },
      {
        path: 'admin',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '管理后台', auth: true, role: ['ADMIN'] },
      },
      {
        path: 'admin/users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/Users.vue'),
        meta: { title: '用户管理', auth: true, role: ['ADMIN'] },
      },
      {
        path: 'admin/supply',
        name: 'AdminSupply',
        component: () => import('@/views/admin/SupplyAudit.vue'),
        meta: { title: '供应审核', auth: true, role: ['ADMIN'] },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 粤西水产产销对接` : '粤西水产产销对接服务系统'

  const token = localStorage.getItem('token')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')

  if (to.meta.auth && !token) {
    next('/login')
    return
  }

  if (to.meta.role && token) {
    if (!to.meta.role.includes(userInfo.role)) {
      next('/home')
      return
    }
  }

  // 排除特定角色（如管理员不能访问匹配/订单）
  if (to.meta.excludeRole && token) {
    if (to.meta.excludeRole.includes(userInfo.role)) {
      next('/home')
      return
    }
  }

  next()
})

export default router

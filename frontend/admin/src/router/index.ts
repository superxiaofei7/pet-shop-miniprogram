import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: () => import('../views/Login.vue'), meta: { loginRole: 'MERCHANT', title: '商家登录' } },
    { path: '/admin/login', component: () => import('../views/Login.vue'), meta: { loginRole: 'ADMIN', title: '管理员登录' } },
    { path: '/merchant/login', component: () => import('../views/Login.vue'), meta: { loginRole: 'MERCHANT', title: '商家登录' } },
    {
      path: '/merchant',
      component: () => import('../layouts/MerchantLayout.vue'),
      redirect: '/merchant/dashboard',
      children: [
        { path: 'dashboard', component: () => import('../views/merchant/Dashboard.vue'), meta: { title: '商家看板' } },
        { path: 'products', component: () => import('../views/merchant/Products.vue'), meta: { title: '门店商品' } },
        { path: 'orders', component: () => import('../views/merchant/Orders.vue'), meta: { title: '门店订单' } },
        { path: 'orders/:id', component: () => import('../views/merchant/OrderDetail.vue'), meta: { title: '订单详情' } },
        { path: 'appointments', component: () => import('../views/merchant/Appointments.vue'), meta: { title: '门店预约' } }
      ]
    },
    {
      path: '/',
      component: () => import('../layouts/AdminLayout.vue'),
      redirect: '/merchant/dashboard',
      children: [
        { path: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '数据看板' } },
        { path: 'products', component: () => import('../views/Products.vue'), meta: { title: '商品管理' } },
        { path: 'orders', component: () => import('../views/Orders.vue'), meta: { title: '订单管理' } },
        { path: 'users', component: () => import('../views/Users.vue'), meta: { title: '用户管理' } },
        { path: 'merchants', component: () => import('../views/Merchants.vue'), meta: { title: '商家账号' } },
        { path: 'appointments', component: () => import('../views/Appointments.vue'), meta: { title: '服务预约' } },
        { path: 'marketing', component: () => import('../views/Marketing.vue'), meta: { title: '营销中心' } },
        { path: 'ai', component: () => import('../views/AiCenter.vue'), meta: { title: 'AI 运营中心' } },
        { path: 'settings', component: () => import('../views/Settings.vue'), meta: { title: '系统设置' } }
      ]
    },
    { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
  ]
})

router.beforeEach((to) => {
  if (to.meta.loginRole) return true
  if (to.path === '/merchant' || to.path.startsWith('/merchant/')) {
    if (!localStorage.getItem('merchant_token')) {
      return { path: '/merchant/login', query: { redirect: to.fullPath } }
    }
    return true
  }
  const token = localStorage.getItem('admin_token')
  if (to.path !== '/login' && !token) {
    return { path: '/admin/login', query: { redirect: to.fullPath } }
  }
  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} · 宠爱之家运营后台` : '宠爱之家运营后台'
})

export default router

import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior: () => ({ top: 0 }),
  routes: [
    {
      path: '/',
      component: () => import('../layouts/MallLayout.vue'),
      children: [
        { path: '', name: 'home', component: () => import('../views/Home.vue') },
        { path: 'products', name: 'products', component: () => import('../views/ProductList.vue') },
        { path: 'product/:id', name: 'product-detail', component: () => import('../views/ProductDetail.vue') },
        { path: 'services', name: 'services', component: () => import('../views/Services.vue') },
        { path: 'service/:id', name: 'service-detail', component: () => import('../views/ServiceDetail.vue') },
        { path: 'ai', name: 'ai', component: () => import('../views/AiAssistant.vue') },
        { path: 'about/:section', name: 'about-section', component: () => import('../views/AboutPage.vue') },
        { path: 'cart', name: 'cart', component: () => import('../views/Cart.vue'), meta: { auth: true } },
        { path: 'checkout', name: 'checkout', component: () => import('../views/Checkout.vue'), meta: { auth: true } },
        { path: 'orders', name: 'orders', component: () => import('../views/Orders.vue'), meta: { auth: true } },
        { path: 'orders/:id', name: 'order-detail', component: () => import('../views/OrderDetail.vue'), meta: { auth: true } },
        { path: 'profile', name: 'profile', component: () => import('../views/Profile.vue'), meta: { auth: true } },
        { path: 'appointments', name: 'appointments', component: () => import('../views/Appointments.vue'), meta: { auth: true } },
        { path: 'coupons', name: 'coupons', component: () => import('../views/Coupons.vue') }
      ]
    },
    { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
    { path: '/:pathMatch(.*)*', redirect: '/' }
  ]
})

router.beforeEach((to) => {
  const token = localStorage.getItem('pet_token')
  if (to.meta.auth && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router

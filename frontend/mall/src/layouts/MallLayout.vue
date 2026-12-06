<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { useCartStore } from '../stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const keyword = ref(String(route.query.keyword || ''))
const menuOpen = ref(false)

const navItems = [
  { label: '首页', to: '/' },
  { label: '全部商品', to: '/products' },
  { label: '宠物服务', to: '/services' },
  { label: 'AI 助手', to: '/ai' },
  { label: '领券中心', to: '/coupons' }
]

watch(
  () => route.query.keyword,
  (value) => {
    keyword.value = String(value || '')
  }
)

const isActive = (to: string) => {
  if (to === '/') return route.path === '/'
  return route.path.startsWith(to)
}

function search() {
  router.push({ path: '/products', query: keyword.value ? { keyword: keyword.value } : {} })
}

function logout() {
  userStore.logout()
  cartStore.count = 0
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<template>
  <div class="shell">
    <div class="announce">
      <div class="container announce-inner">
        <span class="announce-dot"></span>
        <span>新用户注册即送 100 积分与 10 元无门槛券，全场满 199 减 30</span>
        <span class="announce-right">7×24 小时 AI 客服在线 · 全场正品保障</span>
      </div>
    </div>

    <header class="header">
      <div class="container header-inner">
        <router-link to="/" class="brand">
          <span class="brand-mark">
            <svg viewBox="0 0 44 44" aria-hidden="true">
              <circle cx="22" cy="22" r="21" fill="currentColor" opacity="0.12" />
              <ellipse cx="15" cy="17" rx="4" ry="5.5" fill="currentColor" />
              <ellipse cx="29" cy="17" rx="4" ry="5.5" fill="currentColor" />
              <ellipse cx="9" cy="25" rx="3.2" ry="4.4" fill="currentColor" />
              <ellipse cx="35" cy="25" rx="3.2" ry="4.4" fill="currentColor" />
              <path d="M22 21c-5 0-9 4.2-9 8.3 0 3.2 2.6 5.2 5.6 5.2 1.6 0 2.6-.6 3.4-1.2.8.6 1.8 1.2 3.4 1.2 3 0 5.6-2 5.6-5.2C31 25.2 27 21 22 21Z" fill="currentColor" />
            </svg>
          </span>
          <span class="brand-text">
            <strong>宠爱之家</strong>
            <small>PET &amp; LOVE</small>
          </span>
        </router-link>

        <nav class="nav" :class="{ open: menuOpen }">
          <router-link
            v-for="item in navItems"
            :key="item.to"
            :to="item.to"
            class="nav-link"
            :class="{ active: isActive(item.to) }"
            @click="menuOpen = false"
          >
            {{ item.label }}
          </router-link>
        </nav>

        <div class="search">
          <el-icon class="search-icon"><Search /></el-icon>
          <input
            v-model="keyword"
            type="text"
            placeholder="搜猫粮、零食、洗护服务…"
            @keyup.enter="search"
          />
          <button class="search-btn" @click="search">搜索</button>
        </div>

        <div class="actions">
          <router-link to="/cart" class="action cart-action">
            <el-badge :value="cartStore.count" :hidden="!cartStore.count" :max="99">
              <el-icon :size="21"><ShoppingCart /></el-icon>
            </el-badge>
            <span>购物车</span>
          </router-link>

          <el-dropdown v-if="userStore.isLoggedIn" trigger="click">
            <div class="user-chip">
              <el-avatar :size="32" :src="userStore.user?.avatar || ''">
                {{ userStore.nickname.slice(0, 1) }}
              </el-avatar>
              <span class="user-name">{{ userStore.nickname }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/profile')">个人中心</el-dropdown-item>
                <el-dropdown-item @click="router.push('/orders')">我的订单</el-dropdown-item>
                <el-dropdown-item @click="router.push('/appointments')">我的预约</el-dropdown-item>
                <el-dropdown-item @click="router.push('/coupons')">我的优惠券</el-dropdown-item>
                <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <router-link v-else to="/login" class="login-link">
            <el-icon><User /></el-icon>
            登录 / 注册
          </router-link>

          <button class="menu-toggle" @click="menuOpen = !menuOpen">
            <el-icon :size="22"><Menu /></el-icon>
          </button>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <router-link to="/ai" class="ai-float" title="AI 养宠助手">
      <span class="ai-float-pulse"></span>
      <span class="ai-float-icon">🐾</span>
      <span class="ai-float-text">问 AI</span>
    </router-link>

    <footer class="footer">
      <div class="container footer-grid">
        <div class="footer-brand">
          <div class="brand footer-logo">
            <span class="brand-mark">
              <svg viewBox="0 0 44 44" aria-hidden="true">
                <circle cx="22" cy="22" r="21" fill="currentColor" opacity="0.12" />
                <ellipse cx="15" cy="17" rx="4" ry="5.5" fill="currentColor" />
                <ellipse cx="29" cy="17" rx="4" ry="5.5" fill="currentColor" />
                <ellipse cx="9" cy="25" rx="3.2" ry="4.4" fill="currentColor" />
                <ellipse cx="35" cy="25" rx="3.2" ry="4.4" fill="currentColor" />
                <path d="M22 21c-5 0-9 4.2-9 8.3 0 3.2 2.6 5.2 5.6 5.2 1.6 0 2.6-.6 3.4-1.2.8.6 1.8 1.2 3.4 1.2 3 0 5.6-2 5.6-5.2C31 25.2 27 21 22 21Z" fill="currentColor" />
              </svg>
            </span>
            <span class="brand-text">
              <strong>宠爱之家</strong>
              <small>PET &amp; LOVE</small>
            </span>
          </div>
          <p>让每一份宠爱，都有专业的选择。<br />商品 · 服务 · AI 养宠助手，一站式守护。</p>
          <div class="footer-badges">
            <span>正品保障</span>
            <span>7 天无理由</span>
            <span>顺丰包邮</span>
          </div>
        </div>

        <div class="footer-col">
          <h4>逛商城</h4>
          <router-link to="/products?categoryId=1">猫咪主粮</router-link>
          <router-link to="/products?categoryId=2">狗狗主粮</router-link>
          <router-link to="/products?categoryId=4">互动玩具</router-link>
          <router-link to="/products?categoryId=8">智能用品</router-link>
        </div>

        <div class="footer-col">
          <h4>享服务</h4>
          <router-link to="/services">洗护美容</router-link>
          <router-link to="/services">寄养服务</router-link>
          <router-link to="/services">医疗体检</router-link>
          <router-link to="/services">行为训练</router-link>
        </div>

        <div class="footer-col">
          <h4>关于我们</h4>
          <router-link to="/about/brand">品牌故事</router-link>
          <router-link to="/about/stores">门店分布</router-link>
          <router-link to="/about/careers">加入我们</router-link>
          <router-link to="/about/contact">联系客服</router-link>
        </div>

        <div class="footer-col contact">
          <h4>联系我们</h4>
          <a class="phone" href="tel:4008882026">400-888-2026</a>
          <p>服务时间 09:00 - 21:00</p>
          <p>上海市静安区南京西路 1266 号</p>
        </div>
      </div>
      <div class="container footer-bottom">
        <span>© 2026 宠爱之家 Pet &amp; Love · 本站为教学演示项目</span>
        <span>沪ICP备2026000000号 · 沪公网安备 31010602000000号</span>
      </div>
    </footer>
  </div>
</template>

<style scoped>
.shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.announce {
  background: var(--ink);
  color: #f6ede2;
  font-size: 12px;
  letter-spacing: 0.3px;
}

.announce-inner {
  height: 34px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.announce-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--coral);
  box-shadow: 0 0 0 3px rgba(255, 122, 89, 0.25);
}

.announce-right {
  margin-left: auto;
  color: #b9aa99;
}

.header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(251, 247, 241, 0.9);
  backdrop-filter: blur(18px);
  border-bottom: 1px solid rgba(236, 227, 215, 0.8);
}

.header-inner {
  height: 78px;
  display: flex;
  align-items: center;
  gap: 26px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  color: var(--coral-deep);
  flex-shrink: 0;
}

.brand-mark {
  width: 38px;
  height: 38px;
  display: grid;
  place-items: center;
}

.brand-mark svg {
  width: 100%;
  height: 100%;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.1;
  color: var(--ink);
}

.brand-text strong {
  font-size: 20px;
  font-weight: 900;
  letter-spacing: 1px;
}

.brand-text small {
  font-size: 9px;
  letter-spacing: 3px;
  color: var(--ink-3);
  margin-top: 3px;
}

.nav {
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-link {
  position: relative;
  padding: 10px 14px;
  font-size: 14px;
  font-weight: 600;
  color: var(--ink-2);
  border-radius: 999px;
  transition: all 0.18s;
  white-space: nowrap;
}

.nav-link:hover {
  color: var(--coral-deep);
  background: rgba(255, 122, 89, 0.08);
}

.nav-link.active {
  color: var(--coral-deep);
  background: var(--coral-soft);
}

.search {
  margin-left: auto;
  display: flex;
  align-items: center;
  height: 42px;
  width: min(330px, 30vw);
  padding: 0 6px 0 14px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: #fff;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.search:focus-within {
  border-color: var(--coral);
  box-shadow: 0 0 0 4px rgba(255, 122, 89, 0.1);
}

.search-icon {
  color: var(--ink-3);
  margin-right: 8px;
}

.search input {
  flex: 1;
  min-width: 0;
  border: 0;
  outline: 0;
  background: transparent;
  font-size: 13px;
  color: var(--ink);
}

.search input::placeholder {
  color: #b3a89c;
}

.search-btn {
  height: 32px;
  padding: 0 14px;
  border: 0;
  border-radius: 999px;
  background: var(--coral);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
}

.actions {
  display: flex;
  align-items: center;
  gap: 18px;
  flex-shrink: 0;
}

.action {
  display: flex;
  align-items: center;
  gap: 5px;
  color: var(--ink-2);
  font-size: 13px;
  font-weight: 600;
}

.action:hover {
  color: var(--coral-deep);
}

.login-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 38px;
  padding: 0 16px;
  border-radius: 999px;
  background: var(--ink);
  color: #fff;
  font-size: 13px;
  font-weight: 600;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px 4px 4px;
  border-radius: 999px;
  transition: background 0.2s;
}

.user-chip:hover {
  background: var(--sand);
}

.user-name {
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 13px;
  font-weight: 600;
}

.menu-toggle {
  display: none;
  border: 0;
  background: transparent;
  color: var(--ink);
}

.main {
  flex: 1;
}

.ai-float {
  position: fixed;
  right: 28px;
  bottom: 30px;
  z-index: 90;
  display: flex;
  align-items: center;
  gap: 8px;
  height: 54px;
  padding: 0 20px 0 8px;
  border-radius: 999px;
  background: var(--ink);
  color: #fff;
  box-shadow: 0 16px 36px rgba(43, 38, 34, 0.28);
  transition: transform 0.2s;
}

.ai-float:hover {
  transform: translateY(-3px);
}

.ai-float-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--coral);
  display: grid;
  place-items: center;
  font-size: 18px;
}

.ai-float-text {
  font-weight: 700;
  font-size: 14px;
}

.ai-float-pulse {
  position: absolute;
  inset: 0;
  border-radius: 999px;
  box-shadow: 0 0 0 0 rgba(255, 122, 89, 0.5);
  animation: pulse 2.6s infinite;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(255, 122, 89, 0.4);
  }
  70% {
    box-shadow: 0 0 0 16px rgba(255, 122, 89, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(255, 122, 89, 0);
  }
}

.footer {
  margin-top: 60px;
  padding: 56px 0 22px;
  background: #241f1b;
  color: #c7baab;
}

.footer-grid {
  display: grid;
  grid-template-columns: 1.6fr 1fr 1fr 1fr 1.2fr;
  gap: 36px;
}

.footer-logo {
  color: var(--coral);
}

.footer-logo .brand-text {
  color: #fff;
}

.footer-brand p {
  margin-top: 16px;
  font-size: 13px;
  line-height: 1.9;
  color: #a2958a;
}

.footer-badges {
  display: flex;
  gap: 8px;
  margin-top: 18px;
  flex-wrap: wrap;
}

.footer-badges span {
  padding: 4px 10px;
  border: 1px solid #403832;
  border-radius: 999px;
  font-size: 11px;
  color: #a2958a;
}

.footer-col {
  display: flex;
  flex-direction: column;
  gap: 10px;
  font-size: 13px;
}

.footer-col h4 {
  color: #fff;
  font-size: 14px;
  margin-bottom: 6px;
}

.footer-col a {
  color: #a2958a;
  transition: color 0.2s;
}

.footer-col a:hover {
  color: var(--coral);
}

.footer-col.contact p {
  color: #a2958a;
  font-size: 13px;
}

.footer-col .phone {
  color: #fff;
  font-size: 22px;
  font-weight: 800;
  letter-spacing: 0.5px;
}

.footer-bottom {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  margin-top: 42px;
  padding-top: 20px;
  border-top: 1px solid #3a322c;
  font-size: 12px;
  color: #7d7167;
}

@media (max-width: 1080px) {
  .search {
    width: 220px;
  }

  .nav-link {
    padding: 9px 10px;
  }

  .action span {
    display: none;
  }
}

@media (max-width: 900px) {
  .nav {
    position: absolute;
    top: 78px;
    left: 0;
    right: 0;
    display: none;
    flex-direction: column;
    align-items: stretch;
    padding: 12px 16px;
    background: #fff;
    border-bottom: 1px solid var(--line);
    box-shadow: var(--shadow-md);
  }

  .nav.open {
    display: flex;
  }

  .menu-toggle {
    display: block;
  }

  .search {
    display: none;
  }

  .header-inner {
    height: 68px;
  }

  .footer-grid {
    grid-template-columns: 1fr 1fr;
  }

  .footer-bottom {
    flex-direction: column;
  }

  .ai-float {
    right: 16px;
    bottom: 18px;
  }
}

@media (max-width: 560px) {
  .announce-right {
    display: none;
  }

  .user-name {
    display: none;
  }

  .footer-grid {
    grid-template-columns: 1fr;
  }
}
</style>

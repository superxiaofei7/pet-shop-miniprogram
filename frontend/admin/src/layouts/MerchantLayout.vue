<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const merchantName = localStorage.getItem('merchant_name') || '门店商家'

const navItems = [
  { path: '/merchant/dashboard', label: '经营概览', icon: 'DataLine' },
  { path: '/merchant/orders', label: '订单与发货', icon: 'List' },
  { path: '/merchant/products', label: '商品管理', icon: 'Goods' },
  { path: '/merchant/appointments', label: '预约管理', icon: 'Calendar' }
]

const pageTitle = computed(() => String(route.meta.title || '商家工作台'))

function logout() {
  localStorage.removeItem('merchant_token')
  localStorage.removeItem('merchant_name')
  localStorage.removeItem('merchant_store_name')
  ElMessage.success('已退出商家工作台')
  router.replace('/login')
}
</script>

<template>
  <div class="merchant-shell">
    <aside class="merchant-sidebar">
      <router-link class="merchant-brand" to="/merchant/dashboard">
        <span class="brand-mark">🐾</span>
        <span><strong>宠爱之家</strong><small>商家工作台</small></span>
      </router-link>

      <nav class="merchant-nav">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          :class="{ active: route.path.startsWith(item.path) }"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>

      <div class="sidebar-note">
        <strong>门店数据保护中</strong>
        <span>商品、订单和预约均由服务端按绑定门店过滤。</span>
      </div>
    </aside>

    <main class="merchant-main">
      <header class="merchant-topbar">
        <div>
          <p>商家工作台</p>
          <h1>{{ pageTitle }}</h1>
        </div>
        <div class="merchant-user">
          <el-avatar :size="34">{{ merchantName.slice(0, 1) }}</el-avatar>
          <span>{{ merchantName }}</span>
          <el-button text @click="logout">退出</el-button>
        </div>
      </header>
      <section class="merchant-content">
        <router-view />
      </section>
    </main>
  </div>
</template>

<style scoped>
.merchant-shell {
  min-height: 100vh;
  background: #f5f6f3;
}

.merchant-sidebar {
  position: fixed;
  inset: 0 auto 0 0;
  z-index: 20;
  display: flex;
  flex-direction: column;
  width: 236px;
  padding: 22px 16px;
  background: #202a25;
  color: #d7e0da;
}

.merchant-brand {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 8px 8px 28px;
  color: inherit;
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border-radius: 12px;
  background: #ff7a59;
  font-size: 19px;
}

.merchant-brand strong,
.merchant-brand small {
  display: block;
}

.merchant-brand strong {
  color: #fff;
  font-size: 14px;
}

.merchant-brand small {
  margin-top: 3px;
  color: #98a79e;
  font-size: 10px;
}

.merchant-nav {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.merchant-nav a {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 9px;
  color: #b7c3bb;
  font-size: 12px;
}

.merchant-nav a.active,
.merchant-nav a:hover {
  background: rgba(255, 122, 89, 0.16);
  color: #ffb59b;
}

.sidebar-note {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-top: auto;
  padding: 13px;
  border: 1px solid #3b4941;
  border-radius: 10px;
  color: #aab7ae;
  font-size: 10px;
  line-height: 1.6;
}

.sidebar-note strong {
  color: #fff;
  font-size: 11px;
}

.merchant-main {
  min-height: 100vh;
  margin-left: 236px;
}

.merchant-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 82px;
  padding: 14px 28px;
  border-bottom: 1px solid #e8ebe6;
  background: #fff;
}

.merchant-topbar p {
  color: #8c948d;
  font-size: 10px;
}

.merchant-topbar h1 {
  margin-top: 3px;
  color: #27322c;
  font-size: 18px;
}

.merchant-user {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #536058;
  font-size: 12px;
}

.merchant-content {
  padding: 24px 28px 40px;
}

@media (max-width: 760px) {
  .merchant-sidebar {
    position: static;
    width: auto;
    padding: 12px 16px;
  }

  .merchant-brand {
    padding-bottom: 12px;
  }

  .merchant-nav {
    flex-direction: row;
    overflow-x: auto;
  }

  .merchant-nav a {
    flex: 0 0 auto;
    padding: 9px 10px;
    font-size: 10px;
  }

  .sidebar-note {
    display: none;
  }

  .merchant-main {
    margin-left: 0;
  }

  .merchant-topbar {
    min-height: 68px;
    padding: 12px 16px;
  }

  .merchant-user span {
    display: none;
  }

  .merchant-content {
    padding: 16px;
  }
}
</style>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const collapsed = ref(false)
const mobileOpen = ref(false)

const adminName = localStorage.getItem('admin_name') || '超级管理员'

const groups = [
  {
    title: '概览',
    items: [{ path: '/dashboard', label: '数据看板', icon: 'DataLine' }]
  },
  {
    title: '交易',
    items: [
      { path: '/orders', label: '订单管理', icon: 'List' },
      { path: '/users', label: '用户管理', icon: 'User' },
      { path: '/merchants', label: '商家账号', icon: 'Shop' }
    ]
  },
  {
    title: '商品与服务',
    items: [
      { path: '/products', label: '商品管理', icon: 'Goods' },
      { path: '/appointments', label: '服务预约', icon: 'Calendar' }
    ]
  },
  {
    title: '增长',
    items: [
      { path: '/marketing', label: '营销中心', icon: 'Ticket' },
      { path: '/ai', label: 'AI 运营中心', icon: 'MagicStick' }
    ]
  },
  {
    title: '系统',
    items: [{ path: '/settings', label: '系统设置', icon: 'Setting' }]
  }
]

const pageTitle = computed(() => String(route.meta.title || '数据看板'))

function logout() {
  localStorage.removeItem('admin_token')
  localStorage.removeItem('admin_name')
  ElMessage.success('已退出登录')
  router.push('/admin/login')
}

function go(path: string) {
  router.push(path)
  mobileOpen.value = false
}
</script>

<template>
  <div class="admin-shell" :class="{ collapsed, 'mobile-open': mobileOpen }">
    <aside class="sidebar">
      <div class="logo" @click="go('/dashboard')">
        <span class="logo-mark">🐾</span>
        <div v-show="!collapsed" class="logo-text">
          <strong>宠爱之家</strong>
          <small>运营管理后台</small>
        </div>
      </div>

      <nav class="nav">
        <div v-for="group in groups" :key="group.title" class="nav-group">
          <span v-show="!collapsed" class="nav-title">{{ group.title }}</span>
          <button
            v-for="item in group.items"
            :key="item.path"
            class="nav-item"
            :class="{ active: route.path.startsWith(item.path) }"
            :title="item.label"
            @click="go(item.path)"
          >
            <el-icon :size="17"><component :is="item.icon" /></el-icon>
            <span v-show="!collapsed">{{ item.label }}</span>
            <span v-if="item.path === '/orders'" class="nav-dot"></span>
          </button>
        </div>
      </nav>

      <div class="sidebar-foot">
        <div v-show="!collapsed" class="health">
          <div class="health-dot"></div>
          <div>
            <strong>系统运行正常</strong>
            <small>API · MySQL · AI 服务</small>
          </div>
        </div>
        <button class="collapse-btn" @click="collapsed = !collapsed">
          <el-icon><component :is="collapsed ? 'Expand' : 'Fold'" /></el-icon>
        </button>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <button class="mobile-menu" @click="mobileOpen = !mobileOpen">
          <el-icon><Menu /></el-icon>
        </button>
        <div class="crumb">
          <span>宠爱之家</span>
          <span class="sep">/</span>
          <strong>{{ pageTitle }}</strong>
        </div>

        <div class="top-actions">
          <a class="mall-link" href="http://localhost:5173" target="_blank">
            <el-icon><Shop /></el-icon> 访问商城
          </a>
          <button class="icon-btn" title="通知">
            <el-badge is-dot>
              <el-icon :size="18"><Bell /></el-icon>
            </el-badge>
          </button>
          <el-dropdown trigger="click">
            <div class="admin-chip">
              <span class="avatar">{{ adminName.slice(0, 1) }}</span>
              <div class="admin-meta">
                <strong>{{ adminName }}</strong>
                <small>超级管理员</small>
              </div>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="go('/settings')">账号设置</el-dropdown-item>
                <el-dropdown-item @click="go('/ai')">AI 配置</el-dropdown-item>
                <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <div class="content">
        <router-view />
      </div>
    </div>

    <div v-if="mobileOpen" class="overlay" @click="mobileOpen = false"></div>
  </div>
</template>

<style scoped>
.admin-shell {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 50;
  width: 232px;
  display: flex;
  flex-direction: column;
  background: var(--sidebar);
  color: #b9c4bd;
  transition: width 0.25s ease, transform 0.25s ease;
  overflow: hidden;
}

.collapsed .sidebar {
  width: 74px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 11px;
  height: 68px;
  padding: 0 18px;
  border-bottom: 1px solid #2c352f;
  cursor: pointer;
  flex-shrink: 0;
}

.logo-mark {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: var(--coral);
  display: grid;
  place-items: center;
  font-size: 17px;
  flex-shrink: 0;
}

.logo-text strong {
  display: block;
  color: #fff;
  font-size: 15px;
  font-weight: 800;
  letter-spacing: 0.5px;
}

.logo-text small {
  display: block;
  font-size: 9px;
  color: #7e8d84;
  margin-top: 2px;
  letter-spacing: 0.5px;
}

.nav {
  flex: 1;
  padding: 14px 10px;
  overflow-y: auto;
}

.nav-group {
  margin-bottom: 14px;
}

.nav-title {
  display: block;
  padding: 6px 10px;
  font-size: 9px;
  letter-spacing: 2px;
  color: #66756c;
  text-transform: uppercase;
}

.nav-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 11px;
  width: 100%;
  padding: 10px 12px;
  margin: 2px 0;
  border: 0;
  border-radius: 9px;
  background: transparent;
  color: #aebbb3;
  font-size: 12.5px;
  cursor: pointer;
  transition: all 0.18s;
  white-space: nowrap;
}

.nav-item:hover {
  background: #273029;
  color: #fff;
}

.nav-item.active {
  background: linear-gradient(100deg, rgba(255, 122, 89, 0.18), rgba(255, 122, 89, 0.05));
  color: #ffb59b;
}

.nav-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 9px;
  bottom: 9px;
  width: 3px;
  border-radius: 3px;
  background: var(--coral);
}

.nav-dot {
  margin-left: auto;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--coral);
}

.collapsed .nav-item {
  justify-content: center;
  padding: 11px 0;
}

.sidebar-foot {
  border-top: 1px solid #2c352f;
  padding: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.health {
  flex: 1;
  display: flex;
  gap: 8px;
  align-items: center;
  padding: 9px 10px;
  background: #232c26;
  border-radius: 9px;
  min-width: 0;
}

.health-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #42c08b;
  box-shadow: 0 0 0 3px rgba(66, 192, 139, 0.14);
  flex-shrink: 0;
}

.health strong {
  display: block;
  color: #dfe8e2;
  font-size: 10px;
}

.health small {
  display: block;
  font-size: 8px;
  color: #74837a;
  margin-top: 1px;
}

.collapse-btn {
  width: 32px;
  height: 32px;
  border: 1px solid #36423a;
  border-radius: 8px;
  background: transparent;
  color: #8d9b92;
  cursor: pointer;
  flex-shrink: 0;
}

.main {
  flex: 1;
  margin-left: 232px;
  min-width: 0;
  transition: margin-left 0.25s ease;
}

.collapsed .main {
  margin-left: 74px;
}

.topbar {
  position: sticky;
  top: 0;
  z-index: 40;
  height: 64px;
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 0 26px;
  background: rgba(245, 242, 236, 0.9);
  backdrop-filter: blur(14px);
  border-bottom: 1px solid var(--line);
}

.crumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--ink-3);
}

.crumb strong {
  color: var(--ink);
  font-weight: 700;
}

.crumb .sep {
  color: #c9c1b6;
}

.top-actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 12px;
}

.mall-link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  height: 32px;
  padding: 0 12px;
  border-radius: 8px;
  border: 1px solid var(--line);
  background: #fff;
  font-size: 11px;
  color: var(--ink-2);
  font-weight: 600;
}

.mall-link:hover {
  color: var(--coral-deep);
  border-color: var(--coral);
}

.icon-btn {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: #fff;
  color: var(--ink-2);
  cursor: pointer;
}

.admin-chip {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 4px 8px 4px 4px;
  border-radius: 9px;
  cursor: pointer;
}

.admin-chip:hover {
  background: #ece7df;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 9px;
  background: var(--ink);
  color: #fff;
  display: grid;
  place-items: center;
  font-size: 12px;
  font-weight: 700;
}

.admin-meta strong {
  display: block;
  font-size: 11px;
  line-height: 1.2;
}

.admin-meta small {
  display: block;
  font-size: 9px;
  color: var(--ink-3);
}

.mobile-menu {
  display: none;
  border: 0;
  background: transparent;
  color: var(--ink);
}

.content {
  min-height: calc(100vh - 64px);
}

.overlay {
  display: none;
}

@media (max-width: 900px) {
  .sidebar {
    transform: translateX(-100%);
    width: 232px;
  }

  .mobile-open .sidebar {
    transform: translateX(0);
  }

  .main,
  .collapsed .main {
    margin-left: 0;
  }

  .mobile-menu {
    display: block;
  }

  .mall-link,
  .admin-meta {
    display: none;
  }

  .overlay {
    display: block;
    position: fixed;
    inset: 0;
    z-index: 45;
    background: rgba(0, 0, 0, 0.35);
  }

  .topbar {
    padding: 0 16px;
  }
}
</style>

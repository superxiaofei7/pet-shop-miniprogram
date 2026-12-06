<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { useCartStore } from '../stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const mode = ref<'login' | 'register'>('login')
const loading = ref(false)

const loginForm = reactive({ username: 'petuser', password: '123456' })
const registerForm = reactive({ username: '', password: '', nickname: '', phone: '' })

function goBack() {
  const redirect = String(route.query.redirect || '/')
  router.replace(redirect)
}

async function submitLogin() {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await userStore.login(loginForm)
    await cartStore.fetchCount()
    ElMessage.success(`欢迎回来，${userStore.nickname}`)
    goBack()
  } finally {
    loading.value = false
  }
}

async function submitRegister() {
  if (!registerForm.username || !registerForm.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  if (registerForm.password.length < 6) {
    ElMessage.warning('密码至少 6 位')
    return
  }
  loading.value = true
  try {
    await userStore.register(registerForm)
    ElMessage.success('注册成功，已为你登录')
    goBack()
  } finally {
    loading.value = false
  }
}

function fillDemo() {
  loginForm.username = 'petuser'
  loginForm.password = '123456'
  mode.value = 'login'
}
</script>

<template>
  <div class="login-page">
    <router-link to="/" class="back-home">← 返回首页</router-link>

    <div class="login-card">
      <div class="visual">
        <div class="visual-top">
          <div class="logo">
            <span class="logo-mark">🐾</span>
            <div><strong>宠爱之家</strong><small>PET &amp; LOVE</small></div>
          </div>
          <p class="quote">“它不是一只宠物，<br />它是家里的一员。”</p>
          <p class="quote-sub">商品 · 服务 · AI 养宠助手，一站式守护毛孩子的生活。</p>
        </div>
        <div class="visual-art">
          <img src="/images/hero-pet.svg" alt="宠物插画" />
        </div>
        <div class="visual-stats">
          <div><strong>12,000+</strong><span>精选好物</span></div>
          <div><strong>98.6%</strong><span>用户好评</span></div>
          <div><strong>7×24</strong><span>AI 在线</span></div>
        </div>
      </div>

      <div class="form-side">
        <div class="tabs">
          <button :class="{ active: mode === 'login' }" @click="mode = 'login'">登录</button>
          <button :class="{ active: mode === 'register' }" @click="mode = 'register'">注册</button>
        </div>

        <transition name="fade" mode="out-in">
          <div v-if="mode === 'login'" key="login" class="form">
            <h1>欢迎回来</h1>
            <p class="form-sub">登录后同步购物车、订单与积分。</p>

            <label class="field">
              <span>用户名</span>
              <el-input v-model="loginForm.username" size="large" placeholder="请输入用户名" @keyup.enter="submitLogin">
                <template #prefix><el-icon><User /></el-icon></template>
              </el-input>
            </label>
            <label class="field">
              <span>密码</span>
              <el-input v-model="loginForm.password" type="password" show-password size="large" placeholder="请输入密码" @keyup.enter="submitLogin">
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </label>

            <div class="form-options">
              <el-checkbox>记住我</el-checkbox>
              <a href="javascript:void(0)">忘记密码？</a>
            </div>

            <button class="btn-primary submit" :disabled="loading" @click="submitLogin">
              {{ loading ? '登录中…' : '登录' }}
            </button>

            <div class="demo-tip" @click="fillDemo">
              <span class="demo-icon">✦</span>
              <div>
                <strong>演示账号</strong>
                <p>petuser / 123456（点击自动填充）</p>
              </div>
            </div>

            <p class="switch">还没有账号？<a @click="mode = 'register'">立即注册</a></p>
          </div>

          <div v-else key="register" class="form">
            <h1>加入宠爱之家</h1>
            <p class="form-sub">注册即送 100 积分与新人无门槛券。</p>

            <label class="field">
              <span>用户名</span>
              <el-input v-model="registerForm.username" size="large" placeholder="3-20 位字母或数字">
                <template #prefix><el-icon><User /></el-icon></template>
              </el-input>
            </label>
            <label class="field">
              <span>昵称</span>
              <el-input v-model="registerForm.nickname" size="large" placeholder="怎么称呼你？" />
            </label>
            <label class="field">
              <span>手机号</span>
              <el-input v-model="registerForm.phone" size="large" maxlength="11" placeholder="选填，用于接收订单通知" />
            </label>
            <label class="field">
              <span>密码</span>
              <el-input v-model="registerForm.password" type="password" show-password size="large" placeholder="至少 6 位" @keyup.enter="submitRegister">
                <template #prefix><el-icon><Lock /></el-icon></template>
              </el-input>
            </label>

            <button class="btn-primary submit" :disabled="loading" @click="submitRegister">
              {{ loading ? '注册中…' : '注册并登录' }}
            </button>

            <p class="agreement">注册即表示同意《用户协议》与《隐私政策》</p>
            <p class="switch">已有账号？<a @click="mode = 'login'">去登录</a></p>
          </div>
        </transition>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 40px 20px;
  background:
    radial-gradient(circle at 10% 20%, rgba(255, 122, 89, 0.18), transparent 40%),
    radial-gradient(circle at 90% 80%, rgba(47, 158, 143, 0.16), transparent 40%),
    var(--cream);
  position: relative;
}

.back-home {
  position: absolute;
  top: 26px;
  left: 32px;
  font-size: 13px;
  color: var(--ink-2);
  font-weight: 600;
}

.login-card {
  width: min(980px, 100%);
  min-height: 620px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  background: #fff;
  border-radius: 30px;
  overflow: hidden;
  box-shadow: 0 30px 80px rgba(74, 53, 35, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.7);
}

.visual {
  position: relative;
  padding: 40px;
  background: linear-gradient(155deg, #ffd8c8, #ffc1a8 55%, #f7ad93);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.visual::before {
  content: '';
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(255, 255, 255, 0.35) 1px, transparent 1px);
  background-size: 22px 22px;
  opacity: 0.4;
}

.logo {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  z-index: 2;
}

.logo-mark {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.5);
  display: grid;
  place-items: center;
  font-size: 20px;
}

.logo strong {
  display: block;
  font-size: 19px;
  font-weight: 900;
  color: #4a2b1d;
}

.logo small {
  font-size: 9px;
  letter-spacing: 3px;
  color: #8a5a44;
}

.quote {
  position: relative;
  z-index: 2;
  margin-top: 44px;
  font-size: 30px;
  line-height: 1.45;
  font-weight: 800;
  color: #4a2b1d;
  letter-spacing: -0.5px;
}

.quote-sub {
  position: relative;
  z-index: 2;
  margin-top: 12px;
  font-size: 13px;
  color: #7d4f39;
  line-height: 1.7;
}

.visual-art {
  position: relative;
  z-index: 2;
  flex: 1;
  display: grid;
  place-items: center;
  margin: 10px 0;
}

.visual-art img {
  width: 82%;
  max-height: 260px;
  filter: drop-shadow(0 20px 30px rgba(120, 60, 35, 0.2));
}

.visual-stats {
  position: relative;
  z-index: 2;
  display: flex;
  justify-content: space-between;
  padding-top: 18px;
  border-top: 1px solid rgba(120, 60, 35, 0.16);
}

.visual-stats strong {
  display: block;
  font-size: 18px;
  color: #4a2b1d;
}

.visual-stats span {
  font-size: 10px;
  color: #8a5a44;
}

.form-side {
  padding: 44px 48px;
  display: flex;
  flex-direction: column;
}

.tabs {
  display: flex;
  gap: 4px;
  padding: 4px;
  background: var(--cream);
  border-radius: 12px;
  align-self: flex-start;
}

.tabs button {
  padding: 7px 22px;
  border: 0;
  border-radius: 9px;
  background: transparent;
  font-size: 13px;
  color: var(--ink-3);
  cursor: pointer;
}

.tabs button.active {
  background: #fff;
  color: var(--ink);
  font-weight: 700;
  box-shadow: var(--shadow-sm);
}

.form {
  margin-top: 34px;
}

.form h1 {
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -0.5px;
}

.form-sub {
  color: var(--ink-3);
  font-size: 13px;
  margin-top: 4px;
  margin-bottom: 24px;
}

.field {
  display: block;
  margin-bottom: 16px;
}

.field > span {
  display: block;
  font-size: 12px;
  color: var(--ink-2);
  margin-bottom: 6px;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  margin: 4px 0 20px;
}

.form-options a {
  color: var(--coral-deep);
}

.submit {
  width: 100%;
}

.demo-tip {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 16px;
  padding: 12px 14px;
  border-radius: 12px;
  background: var(--teal-soft);
  cursor: pointer;
}

.demo-icon {
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: #fff;
  color: var(--teal);
  display: grid;
  place-items: center;
  flex-shrink: 0;
}

.demo-tip strong {
  font-size: 12px;
  color: var(--teal-deep);
}

.demo-tip p {
  font-size: 11px;
  color: #5a8b82;
}

.switch {
  margin-top: 22px;
  text-align: center;
  font-size: 12px;
  color: var(--ink-3);
}

.switch a {
  color: var(--coral-deep);
  font-weight: 700;
  cursor: pointer;
}

.agreement {
  margin-top: 14px;
  text-align: center;
  font-size: 10px;
  color: var(--ink-3);
}

@media (max-width: 860px) {
  .login-card {
    grid-template-columns: 1fr;
    min-height: auto;
  }

  .visual {
    padding: 28px;
  }

  .quote {
    margin-top: 20px;
    font-size: 24px;
  }

  .visual-art,
  .visual-stats {
    display: none;
  }

  .form-side {
    padding: 30px 26px 36px;
  }
}
</style>

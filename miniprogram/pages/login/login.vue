<template>
  <view class="login-page">
    <view class="brand">
      <text class="logo">🐾</text>
      <text class="name">宠爱之家</text>
      <text class="slogan">让每一份宠爱，都有专业的选择</text>
    </view>

    <view class="tabs">
      <text :class="{ active: mode === 'login' }" @tap="mode = 'login'">登录</text>
      <text :class="{ active: mode === 'register' }" @tap="mode = 'register'">注册</text>
    </view>

    <view class="form card">
      <template v-if="mode === 'login'">
        <text class="title">欢迎回来</text>
        <text class="sub">登录后同步购物车、订单与积分</text>
        <input v-model="loginForm.username" class="input" placeholder="用户名" />
        <input v-model="loginForm.password" class="input" password placeholder="密码" />
        <button class="btn-primary submit" :loading="loading" @tap="doLogin">登录</button>
        <view class="demo" @tap="fillDemo">
          <text>✦ 演示账号：petuser / 123456（点击填充）</text>
        </view>
      </template>

      <template v-else>
        <text class="title">加入宠爱之家</text>
        <text class="sub">注册即送 100 积分与新人无门槛券</text>
        <input v-model="registerForm.username" class="input" placeholder="用户名（3-20 位）" />
        <input v-model="registerForm.nickname" class="input" placeholder="昵称" />
        <input v-model="registerForm.phone" class="input" type="number" maxlength="11" placeholder="手机号（选填）" />
        <input v-model="registerForm.password" class="input" password placeholder="密码（至少 6 位）" />
        <button class="btn-primary submit" :loading="loading" @tap="doRegister">注册并登录</button>
      </template>
    </view>

    <text class="agreement">登录即表示同意《用户协议》与《隐私政策》</text>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { api } from '../../common/request'

const mode = ref('login')
const loading = ref(false)
const loginForm = reactive({ username: 'petuser', password: '123456' })
const registerForm = reactive({ username: '', password: '', nickname: '', phone: '' })

function fillDemo() {
  loginForm.username = 'petuser'
  loginForm.password = '123456'
}

function afterLogin(data) {
  uni.setStorageSync('pet_token', data.token)
  uni.setStorageSync('pet_user', data.user)
  uni.showToast({ title: '登录成功', icon: 'success' })
  setTimeout(() => {
    const pages = getCurrentPages()
    if (pages.length > 1) {
      uni.navigateBack()
    } else {
      uni.switchTab({ url: '/pages/user/user' })
    }
  }, 600)
}

async function doLogin() {
  if (!loginForm.username || !loginForm.password) {
    uni.showToast({ title: '请输入账号密码', icon: 'none' })
    return
  }
  loading.value = true
  try {
    const data = await api.login(loginForm)
    afterLogin(data)
  } finally {
    loading.value = false
  }
}

async function doRegister() {
  if (!registerForm.username || !registerForm.password) {
    uni.showToast({ title: '请填写用户名和密码', icon: 'none' })
    return
  }
  if (registerForm.password.length < 6) {
    uni.showToast({ title: '密码至少 6 位', icon: 'none' })
    return
  }
  loading.value = true
  try {
    const data = await api.register(registerForm)
    afterLogin(data)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  padding: 70rpx 40rpx;
  background: linear-gradient(160deg, #ffe6d7, #fbf7f1 45%);
}

.brand {
  text-align: center;
  margin-bottom: 40rpx;
}

.logo {
  display: inline-block;
  width: 104rpx;
  height: 104rpx;
  line-height: 104rpx;
  border-radius: 28rpx;
  background: #ff7a59;
  font-size: 52rpx;
  box-shadow: 0 16rpx 34rpx rgba(239, 91, 55, 0.28);
}

.name {
  display: block;
  margin-top: 18rpx;
  font-size: 40rpx;
  font-weight: 900;
  letter-spacing: 2rpx;
}

.slogan {
  display: block;
  margin-top: 6rpx;
  font-size: 20rpx;
  color: #8c837a;
}

.tabs {
  display: flex;
  width: 300rpx;
  margin: 0 auto 24rpx;
  padding: 6rpx;
  background: #fff;
  border-radius: 999rpx;
}

.tabs text {
  flex: 1;
  height: 56rpx;
  line-height: 56rpx;
  text-align: center;
  border-radius: 999rpx;
  font-size: 22rpx;
  color: #8c837a;
}

.tabs text.active {
  background: #2b2622;
  color: #fff;
  font-weight: 600;
}

.form {
  padding: 36rpx 30rpx;
  background: #fff;
  border-radius: 28rpx;
  border: 1rpx solid #ece3d7;
}

.title {
  display: block;
  font-size: 34rpx;
  font-weight: 800;
}

.sub {
  display: block;
  margin: 6rpx 0 26rpx;
  font-size: 20rpx;
  color: #8c837a;
}

.input {
  height: 84rpx;
  padding: 0 24rpx;
  margin-bottom: 16rpx;
  background: #fbf7f1;
  border-radius: 14rpx;
  font-size: 24rpx;
}

.submit {
  margin-top: 14rpx;
  height: 84rpx;
  line-height: 84rpx;
  font-size: 28rpx;
}

.demo {
  margin-top: 18rpx;
  padding: 14rpx;
  border-radius: 12rpx;
  background: #e2f4f0;
  text-align: center;
}

.demo text {
  font-size: 19rpx;
  color: #228073;
}

.agreement {
  display: block;
  margin-top: 30rpx;
  text-align: center;
  font-size: 18rpx;
  color: #b3a89c;
}
</style>

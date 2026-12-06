<template>
  <view class="user-page">
    <view class="header" :style="{ paddingTop: statusBarHeight + 20 + 'px' }">
      <view v-if="user.id" class="profile">
        <view class="avatar">{{ (user.nickname || '宠').slice(0, 1) }}</view>
        <view class="profile-info">
          <text class="nickname">{{ user.nickname }}</text>
          <view class="level">
            <text>🐾 {{ user.memberName || '普通会员' }}</text>
            <text class="points">{{ user.points }} 积分</text>
          </view>
        </view>
        <text class="edit" @tap="goLogin">切换</text>
      </view>
      <view v-else class="profile" @tap="goLogin">
        <view class="avatar">🐾</view>
        <view class="profile-info">
          <text class="nickname">点击登录</text>
          <text class="login-tip">登录后查看订单、积分与预约</text>
        </view>
        <text class="edit">登录 ›</text>
      </view>

      <view class="stats">
        <view><text class="num">{{ user.points || 0 }}</text><text class="label">积分</text></view>
        <view><text class="num">{{ user.growth || 0 }}</text><text class="label">成长值</text></view>
        <view><text class="num">{{ counts.pendingPay }}</text><text class="label">待支付</text></view>
        <view><text class="num">{{ counts.pendingReceive }}</text><text class="label">待收货</text></view>
      </view>
    </view>

    <view class="order-card card">
      <view class="card-head">
        <text class="card-title">我的订单</text>
        <text class="more" @tap="goOrders(0)">全部 ›</text>
      </view>
      <view class="order-types">
        <view class="order-type" @tap="goOrders(1)">
          <text class="icon">💰</text>
          <text>待支付</text>
          <text v-if="counts.pendingPay" class="badge">{{ counts.pendingPay }}</text>
        </view>
        <view class="order-type" @tap="goOrders(2)">
          <text class="icon">📦</text>
          <text>待发货</text>
        </view>
        <view class="order-type" @tap="goOrders(3)">
          <text class="icon">🚚</text>
          <text>待收货</text>
          <text v-if="counts.pendingReceive" class="badge">{{ counts.pendingReceive }}</text>
        </view>
        <view class="order-type" @tap="goOrders(4)">
          <text class="icon">⭐</text>
          <text>待评价</text>
        </view>
      </view>
    </view>

    <view class="menu card">
      <view class="menu-item" @tap="goMerchant">
        <text class="menu-icon">🧾</text>
        <text class="menu-label">商家工作台</text>
        <text class="tag">运营</text>
        <text class="arrow">›</text>
      </view>
      <view class="menu-item" @tap="goAppointments">
        <text class="menu-icon">📅</text>
        <text class="menu-label">我的预约</text>
        <text class="arrow">›</text>
      </view>
      <view class="menu-item" @tap="goServices">
        <text class="menu-icon">🛁</text>
        <text class="menu-label">宠物服务</text>
        <text class="arrow">›</text>
      </view>
      <view class="menu-item" @tap="goAi">
        <text class="menu-icon">🐾</text>
        <text class="menu-label">AI 养宠助手</text>
        <text class="tag">7×24</text>
        <text class="arrow">›</text>
      </view>
      <view class="menu-item" @tap="goOrders(0)">
        <text class="menu-icon">📋</text>
        <text class="menu-label">全部订单</text>
        <text class="arrow">›</text>
      </view>
    </view>

    <view class="menu card">
      <view class="menu-item" @tap="contact">
        <text class="menu-icon">💬</text>
        <text class="menu-label">联系客服</text>
        <text class="arrow">›</text>
      </view>
      <view class="menu-item" @tap="about">
        <text class="menu-icon">ℹ️</text>
        <text class="menu-label">关于宠爱之家</text>
        <text class="arrow">›</text>
      </view>
    </view>

    <view v-if="user.id" class="logout" @tap="logout">退出登录</view>
    <view class="footer">宠爱之家 · PET &amp; LOVE</view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { api, isLoggedIn } from '../../common/request'

const statusBarHeight = uni.getSystemInfoSync().statusBarHeight || 20
const user = ref({})
const counts = ref({ pendingPay: 0, pendingReceive: 0 })
const logged = ref(false)

const avatarText = computed(() => (user.value.nickname || '宠').slice(0, 1))

async function load() {
  logged.value = isLoggedIn()
  if (!logged.value) {
    user.value = {}
    counts.value = { pendingPay: 0, pendingReceive: 0 }
    return
  }
  try {
    user.value = await api.me()
    const data = await api.orders({ page: 1, size: 50 })
    counts.value = {
      pendingPay: data.records.filter((o) => o.status === 1).length,
      pendingReceive: data.records.filter((o) => o.status === 3).length
    }
  } catch (e) {
    console.error(e)
  }
}

function goLogin() {
  if (logged.value) {
    uni.showToast({ title: '当前已登录', icon: 'none' })
    return
  }
  uni.navigateTo({ url: '/pages/login/login' })
}

function goOrders(status) {
  uni.navigateTo({ url: `/pages/order/list?status=${status}` })
}

function goAppointments() {
  uni.navigateTo({ url: '/pages/appointment/list' })
}

function goMerchant() {
  const page = uni.getStorageSync('pet_admin_token')
    ? '/pages/merchant/index'
    : '/pages/merchant/login'
  uni.navigateTo({ url: page })
}

function goServices() {
  uni.navigateTo({ url: '/pages/service/list' })
}

function goAi() {
  uni.navigateTo({ url: '/pages/ai/chat' })
}

function contact() {
  uni.showModal({
    title: '联系客服',
    content: '客服热线：400-888-2026\n服务时间：09:00 - 21:00',
    showCancel: false
  })
}

function about() {
  uni.showModal({
    title: '宠爱之家',
    content: '宠物商品 + 服务预约 + AI 智能助手\n版本 v1.0.0（教学演示项目）',
    showCancel: false
  })
}

async function logout() {
  const res = await uni.showModal({ title: '退出登录', content: '确定退出当前账号吗？' })
  if (!res.confirm) return
  uni.removeStorageSync('pet_token')
  uni.removeStorageSync('pet_user')
  user.value = {}
  logged.value = false
  counts.value = { pendingPay: 0, pendingReceive: 0 }
  uni.showToast({ title: '已退出', icon: 'success' })
}

onShow(load)
</script>

<style scoped>
.user-page {
  min-height: 100vh;
  background: #fbf7f1;
  padding-bottom: 50rpx;
}

.header {
  padding: 0 32rpx 70rpx;
  background: linear-gradient(150deg, #ffe4d4, #ffc9ae);
}

.profile {
  display: flex;
  align-items: center;
  padding-top: 20rpx;
}

.avatar {
  width: 110rpx;
  height: 110rpx;
  border-radius: 50%;
  background: #fff;
  color: #ef5b37;
  text-align: center;
  line-height: 110rpx;
  font-size: 46rpx;
  font-weight: 800;
  margin-right: 20rpx;
  border: 4rpx solid rgba(255, 255, 255, 0.6);
}

.profile-info {
  flex: 1;
}

.nickname {
  display: block;
  font-size: 34rpx;
  font-weight: 800;
  color: #3e2c23;
}

.level {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 6rpx;
}

.level text {
  font-size: 19rpx;
  color: #7d4f39;
}

.level .points {
  padding: 2rpx 12rpx;
  background: rgba(255, 255, 255, 0.55);
  border-radius: 999rpx;
}

.login-tip {
  display: block;
  margin-top: 6rpx;
  font-size: 20rpx;
  color: #7d4f39;
}

.edit {
  font-size: 21rpx;
  color: #7d4f39;
}

.stats {
  display: flex;
  margin-top: 30rpx;
}

.stats view {
  flex: 1;
  text-align: center;
}

.stats .num {
  display: block;
  font-size: 32rpx;
  font-weight: 800;
  color: #3e2c23;
}

.stats .label {
  display: block;
  font-size: 18rpx;
  color: #7d4f39;
  margin-top: 2rpx;
}

.order-card {
  margin: -50rpx 24rpx 18rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 26rpx;
  position: relative;
}

.card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.card-title {
  font-size: 26rpx;
  font-weight: 700;
}

.more {
  font-size: 20rpx;
  color: #8c837a;
}

.order-types {
  display: flex;
}

.order-type {
  position: relative;
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  font-size: 20rpx;
  color: #5d554d;
}

.order-type .icon {
  font-size: 36rpx;
  margin-bottom: 6rpx;
}

.badge {
  position: absolute;
  top: -8rpx;
  right: 18rpx;
  min-width: 28rpx;
  height: 28rpx;
  line-height: 28rpx;
  padding: 0 6rpx;
  border-radius: 999rpx;
  background: #ff7a59;
  color: #fff;
  font-size: 16rpx;
  text-align: center;
}

.menu {
  margin: 0 24rpx 18rpx;
  padding: 0 24rpx;
  background: #fff;
  border-radius: 24rpx;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 26rpx 0;
  border-bottom: 1rpx solid #f4ece4;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-icon {
  font-size: 30rpx;
  margin-right: 16rpx;
}

.menu-label {
  flex: 1;
  font-size: 25rpx;
  color: #2b2622;
}

.tag {
  font-size: 18rpx;
  color: #2f9e8f;
  background: #e2f4f0;
  padding: 2rpx 10rpx;
  border-radius: 999rpx;
  margin-right: 8rpx;
}

.arrow {
  color: #c4b8ab;
  font-size: 30rpx;
}

.logout {
  margin: 30rpx 24rpx;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  background: #fff;
  border-radius: 999rpx;
  border: 1rpx solid #ece3d7;
  color: #b4746a;
  font-size: 24rpx;
}

.footer {
  text-align: center;
  font-size: 18rpx;
  color: #c4b8ab;
  letter-spacing: 2rpx;
  margin-top: 30rpx;
}
</style>

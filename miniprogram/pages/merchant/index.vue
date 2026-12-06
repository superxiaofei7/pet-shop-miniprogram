<template>
  <view class="page">
    <view class="top">
      <view class="top-line">
        <view>
          <text class="eyebrow">PET &amp; LOVE · MERCHANT</text>
          <text class="greeting">商家工作台</text>
          <text class="account">你好，{{ adminName }}</text>
        </view>
        <text class="logout" @tap="logout">退出</text>
      </view>
      <view class="date">{{ today }}</view>
    </view>

    <view class="stats">
      <view class="stat-card sales">
        <text class="stat-label">今日销售额</text>
        <text class="stat-value">¥{{ money(data.todaySales) }}</text>
        <text class="stat-note">已支付订单</text>
      </view>
      <view class="stat-card">
        <text class="stat-label">今日订单</text>
        <text class="stat-value">{{ data.todayOrders || 0 }}</text>
        <text class="stat-note">全部订单 {{ data.totalOrders || 0 }}</text>
      </view>
      <view class="stat-card">
        <text class="stat-label">待发货</text>
        <text class="stat-value">{{ data.pendingShipments || 0 }}</text>
        <text class="stat-note">及时处理订单</text>
      </view>
      <view class="stat-card">
        <text class="stat-label">今日预约</text>
        <text class="stat-value">{{ data.todayAppointments || 0 }}</text>
        <text class="stat-note">查看服务安排</text>
      </view>
    </view>

    <view class="section-head">
      <text>经营管理</text>
      <text class="refresh" @tap="load">刷新</text>
    </view>
    <view class="actions">
      <view class="action-card" @tap="open('/pages/merchant/orders')">
        <text class="icon orange">📦</text>
        <text class="action-title">订单管理</text>
        <text class="action-desc">查询订单、填写物流发货</text>
        <text class="arrow">›</text>
      </view>
      <view class="action-card" @tap="open('/pages/merchant/products')">
        <text class="icon green">🛍️</text>
        <text class="action-title">商品管理</text>
        <text class="action-desc">查看商品、切换上下架</text>
        <text class="arrow">›</text>
      </view>
      <view class="action-card" @tap="open('/pages/merchant/appointments')">
        <text class="icon purple">📅</text>
        <text class="action-title">预约管理</text>
        <text class="action-desc">确认预约、更新服务状态</text>
        <text class="arrow">›</text>
      </view>
    </view>

    <view class="notice">
      <text class="notice-icon">💡</text>
      <text>数据按当前账号绑定的门店过滤。平台管理员的全局管理请使用网页运营后台。</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { merchantApi } from '../../common/merchant-request'
import { money } from '../../common/format'

const data = ref({})
const adminName = ref('管理员')
const loading = ref(false)
const today = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric',
  month: 'long',
  day: 'numeric',
  weekday: 'long'
})

onShow(() => {
  adminName.value = uni.getStorageSync('pet_admin_name') || '管理员'
  if (!uni.getStorageSync('pet_admin_token')) {
    uni.redirectTo({ url: '/pages/merchant/login' })
    return
  }
  load()
})

async function load() {
  if (loading.value) return
  loading.value = true
  try {
    data.value = await merchantApi.dashboard()
  } catch (error) {
    // 请求工具已显示错误信息。
  } finally {
    loading.value = false
  }
}

function open(url) {
  uni.navigateTo({ url })
}

async function logout() {
  const result = await uni.showModal({
    title: '退出商家工作台',
    content: '只会退出管理员账号，不影响消费者账号登录。',
    confirmText: '退出'
  })
  if (!result.confirm) return
  uni.removeStorageSync('pet_admin_token')
  uni.removeStorageSync('pet_admin_name')
  uni.redirectTo({ url: '/pages/merchant/login' })
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 28rpx;
  background: #fbf7f1;
}

.top {
  margin: -28rpx -28rpx 24rpx;
  padding: 44rpx 32rpx 30rpx;
  background: linear-gradient(145deg, #26352f, #1d2420);
  color: #fff;
  border-radius: 0 0 30rpx 30rpx;
}

.top-line {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.eyebrow,
.greeting,
.account,
.date {
  display: block;
}

.eyebrow {
  color: #ffc0a9;
  font-size: 17rpx;
  letter-spacing: 3rpx;
}

.greeting {
  margin-top: 12rpx;
  font-size: 38rpx;
  font-weight: 800;
}

.account {
  margin-top: 8rpx;
  color: #bdc9c1;
  font-size: 22rpx;
}

.logout {
  padding: 10rpx 18rpx;
  border: 1rpx solid rgba(255, 255, 255, 0.25);
  border-radius: 999rpx;
  color: #e3ebe5;
  font-size: 20rpx;
}

.date {
  margin-top: 22rpx;
  color: #98a79e;
  font-size: 19rpx;
}

.stats {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16rpx;
}

.stat-card {
  min-height: 164rpx;
  padding: 22rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 20rpx;
  background: #fff;
}

.stat-card.sales {
  background: #fff0e8;
  border-color: #ffddcf;
}

.stat-label,
.stat-value,
.stat-note {
  display: block;
}

.stat-label {
  color: #8c837a;
  font-size: 20rpx;
}

.stat-value {
  margin-top: 10rpx;
  color: #2b2622;
  font-size: 40rpx;
  font-weight: 800;
}

.sales .stat-value {
  color: #ef5b37;
  font-size: 36rpx;
}

.stat-note {
  margin-top: 4rpx;
  color: #a2958a;
  font-size: 18rpx;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 34rpx 2rpx 16rpx;
  font-size: 28rpx;
  font-weight: 800;
}

.refresh {
  color: #ef5b37;
  font-size: 21rpx;
  font-weight: 500;
}

.actions {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.action-card {
  position: relative;
  display: flex;
  flex-direction: column;
  min-height: 142rpx;
  padding: 20rpx 22rpx 20rpx 92rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 18rpx;
  background: #fff;
}

.icon {
  position: absolute;
  left: 22rpx;
  top: 24rpx;
  display: grid;
  place-items: center;
  width: 52rpx;
  height: 52rpx;
  border-radius: 15rpx;
  font-size: 28rpx;
}

.icon.orange { background: #fff0e8; }
.icon.green { background: #e8f5ef; }
.icon.purple { background: #f0ecfb; }

.action-title {
  color: #2b2622;
  font-size: 25rpx;
  font-weight: 700;
}

.action-desc {
  margin-top: 8rpx;
  color: #8c837a;
  font-size: 20rpx;
}

.arrow {
  position: absolute;
  top: 44rpx;
  right: 22rpx;
  color: #b6a99d;
  font-size: 36rpx;
}

.notice {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
  margin-top: 22rpx;
  padding: 17rpx;
  border: 1rpx solid #f1e3c7;
  border-radius: 14rpx;
  background: #fff8e8;
  color: #8a723f;
  font-size: 18rpx;
  line-height: 1.6;
}

.notice-icon {
  flex-shrink: 0;
}
</style>

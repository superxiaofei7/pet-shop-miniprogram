<template>
  <view class="appointment-page">
    <view v-if="!list.length && !loading" class="empty">
      <text class="emoji">📅</text>
      <text>暂无预约记录</text>
      <button class="btn-primary go-btn" @tap="goServices">去看服务</button>
    </view>

    <view v-for="item in list" :key="item.id" class="card">
      <view class="head">
        <view>
          <text class="title">{{ item.serviceName }}</text>
          <text class="no">{{ item.appointmentNo }}</text>
        </view>
        <text class="status" :class="'s' + item.status">{{ statusText(item.status) }}</text>
      </view>
      <view class="info">
        <view><text>预约时间</text><text>{{ item.appointDate }} {{ item.timeSlot }}</text></view>
        <view><text>门店</text><text>{{ item.storeName || '—' }}</text></view>
        <view><text>服务人员</text><text>{{ item.staffName || '门店安排' }}</text></view>
        <view><text>宠物</text><text>{{ item.petName }} · {{ item.petType }}</text></view>
      </view>
      <view class="foot">
        <text class="amount">¥{{ money(item.amount) }}</text>
        <view class="actions">
          <view v-if="item.status < 2" class="btn ghost" @tap="cancel(item)">取消预约</view>
          <view class="btn primary" @tap="goServices">再次预约</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { api } from '../../common/request'
import { money } from '../../common/format'

const list = ref([])
const loading = ref(false)

const statusMap = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }

function statusText(status) {
  return statusMap[status] || '未知'
}

async function load() {
  loading.value = true
  try {
    list.value = await api.appointments()
  } finally {
    loading.value = false
  }
}

async function cancel(item) {
  const res = await uni.showModal({ title: '取消预约', content: '确定取消该预约吗？' })
  if (!res.confirm) return
  await api.cancelAppointment(item.id)
  uni.showToast({ title: '已取消', icon: 'success' })
  load()
}

function goServices() {
  uni.navigateTo({ url: '/pages/service/list' })
}

onShow(load)
</script>

<style scoped>
.appointment-page {
  min-height: 100vh;
  background: #fbf7f1;
  padding: 24rpx;
}

.go-btn {
  margin-top: 30rpx;
  width: 260rpx;
  height: 76rpx;
  line-height: 76rpx;
  font-size: 26rpx;
}

.card {
  margin-bottom: 18rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid #ece3d7;
}

.head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.title {
  display: block;
  font-size: 28rpx;
  font-weight: 700;
}

.no {
  display: block;
  margin-top: 4rpx;
  font-size: 18rpx;
  color: #b3a89c;
}

.status {
  padding: 4rpx 14rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
  background: #f4f1ee;
  color: #8c837a;
}

.status.s0 {
  background: #fff3e0;
  color: #c47b1c;
}

.status.s1 {
  background: #e2f4f0;
  color: #228073;
}

.status.s3 {
  background: #f4f1ee;
  color: #a79a8d;
}

.info {
  display: flex;
  flex-wrap: wrap;
  margin: 18rpx 0;
  padding: 14rpx 0;
  border-top: 1rpx dashed #ece3d7;
  border-bottom: 1rpx dashed #ece3d7;
}

.info view {
  width: 50%;
  margin-bottom: 10rpx;
}

.info text {
  display: block;
  font-size: 18rpx;
  color: #8c837a;
}

.info text:last-child {
  font-size: 22rpx;
  color: #2b2622;
  margin-top: 2rpx;
}

.foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.amount {
  font-size: 30rpx;
  font-weight: 800;
  color: #ef5b37;
}

.actions {
  display: flex;
  gap: 12rpx;
}

.btn {
  padding: 10rpx 24rpx;
  border-radius: 999rpx;
  font-size: 20rpx;
}

.btn.ghost {
  border: 1rpx solid #ece3d7;
  color: #5d554d;
}

.btn.primary {
  background: #ff7a59;
  color: #fff;
}
</style>

<template>
  <view class="page">
    <view class="title-row">
      <text class="title">预约管理</text>
      <text class="refresh" @tap="load">刷新</text>
    </view>

    <scroll-view scroll-x class="tabs" :show-scrollbar="false">
      <text
        v-for="tab in tabs"
        :key="String(tab.value)"
        :class="{ active: status === tab.value }"
        @tap="selectStatus(tab.value)"
      >{{ tab.label }}</text>
    </scroll-view>

    <view v-if="loading && !appointments.length" class="state">预约加载中…</view>
    <view v-else-if="!appointments.length" class="state">当前筛选下没有预约</view>
    <view v-else class="appointment-list">
      <view v-for="item in appointments" :key="item.id" class="appointment-card">
        <view class="card-head">
          <view>
            <text class="service-name">{{ item.serviceName || '宠物服务' }}</text>
            <text class="appointment-no">{{ item.appointmentNo }}</text>
          </view>
          <text :class="['status', `status-${item.status}`]">{{ statusLabel(item.status) }}</text>
        </view>
        <view class="details">
          <view><text>预约时间</text><text>{{ item.appointDate }} {{ item.timeSlot }}</text></view>
          <view><text>门店</text><text>{{ item.storeName || '—' }}</text></view>
          <view><text>服务人员</text><text>{{ item.staffName || '门店安排' }}</text></view>
          <view><text>宠物</text><text>{{ item.petName || '—' }} · {{ item.petType || '—' }}</text></view>
          <view><text>联系人</text><text>{{ item.contactName }} {{ item.contactPhone }}</text></view>
        </view>
        <view class="card-foot">
          <text class="amount">服务费 ¥{{ money(item.amount) }}</text>
          <view class="buttons">
            <button v-if="item.status === 0" class="secondary" :disabled="savingId === item.id" @tap="changeStatus(item, 3)">取消预约</button>
            <button v-if="item.status === 0" class="primary" :disabled="savingId === item.id" @tap="changeStatus(item, 1)">确认预约</button>
            <button v-if="item.status === 1" class="primary" :disabled="savingId === item.id" @tap="changeStatus(item, 2)">标记完成</button>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { money } from '../../common/format'
import { merchantApi } from '../../common/merchant-request'

const tabs = [
  { label: '全部', value: null },
  { label: '待确认', value: 0 },
  { label: '已确认', value: 1 },
  { label: '已完成', value: 2 },
  { label: '已取消', value: 3 }
]

const status = ref(null)
const appointments = ref([])
const loading = ref(false)
const savingId = ref(null)

onShow(() => {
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
    appointments.value = await merchantApi.appointments({ status: status.value })
  } catch (error) {
    // 请求工具已显示错误信息。
  } finally {
    loading.value = false
  }
}

function selectStatus(value) {
  status.value = value
  load()
}

function statusLabel(value) {
  return ['待确认', '已确认', '已完成', '已取消'][value] || '未知状态'
}

async function changeStatus(item, nextStatus) {
  if (savingId.value) return
  const action = nextStatus === 1 ? '确认这条预约吗？' : nextStatus === 2 ? '将这条预约标记为已完成吗？' : '确定取消这条预约吗？'
  const result = await uni.showModal({ title: '更新预约状态', content: action, confirmText: '确认' })
  if (!result.confirm) return
  savingId.value = item.id
  try {
    await merchantApi.appointmentStatus(item.id, nextStatus)
    uni.showToast({ title: `已${statusLabel(nextStatus)}`, icon: 'success' })
    await load()
  } catch (error) {
    // 请求工具已显示错误信息。
  } finally {
    savingId.value = null
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 24rpx;
  background: #fbf7f1;
}

.title-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18rpx;
}

.title {
  color: #2b2622;
  font-size: 34rpx;
  font-weight: 800;
}

.refresh {
  color: #ef5b37;
  font-size: 21rpx;
}

.tabs {
  margin-bottom: 18rpx;
  white-space: nowrap;
}

.tabs text {
  display: inline-block;
  margin-right: 10rpx;
  padding: 10rpx 18rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 999rpx;
  background: #fff;
  color: #776d63;
  font-size: 20rpx;
}

.tabs text.active {
  border-color: #ff7a59;
  background: #ffe9e1;
  color: #ef5b37;
}

.state {
  padding: 110rpx 20rpx;
  color: #8c837a;
  text-align: center;
  font-size: 22rpx;
}

.appointment-list {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.appointment-card {
  padding: 20rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 18rpx;
  background: #fff;
}

.card-head,
.card-foot,
.buttons {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-head {
  gap: 12rpx;
  padding-bottom: 14rpx;
  border-bottom: 1rpx solid #f1ebe4;
}

.service-name,
.appointment-no {
  display: block;
}

.service-name {
  color: #2b2622;
  font-size: 24rpx;
  font-weight: 700;
}

.appointment-no {
  margin-top: 6rpx;
  color: #a2958a;
  font-size: 17rpx;
}

.status {
  flex-shrink: 0;
  padding: 7rpx 12rpx;
  border-radius: 999rpx;
  font-size: 18rpx;
}

.status-0 { background: #fff4df; color: #a8731e; }
.status-1 { background: #e8f5ef; color: #287c68; }
.status-2 { background: #f0ecfb; color: #6f5aa5; }
.status-3 { background: #f0ede9; color: #8c837a; }

.details {
  padding: 8rpx 0;
}

.details > view {
  display: flex;
  justify-content: space-between;
  gap: 14rpx;
  padding: 7rpx 0;
  font-size: 19rpx;
}

.details > view text:first-child {
  flex: 0 0 110rpx;
  color: #9a8f83;
}

.details > view text:last-child {
  flex: 1;
  color: #5d554d;
  text-align: right;
}

.card-foot {
  gap: 10rpx;
  padding-top: 12rpx;
  border-top: 1rpx solid #f1ebe4;
}

.amount {
  color: #ef5b37;
  font-size: 20rpx;
  font-weight: 700;
}

.buttons {
  gap: 8rpx;
}

.buttons button {
  height: 58rpx;
  margin: 0;
  padding: 0 18rpx;
  border-radius: 999rpx;
  font-size: 18rpx;
  line-height: 58rpx;
}

.buttons .primary {
  border: 0;
  background: #ff7a59;
  color: #fff;
}

.buttons .secondary {
  border: 1rpx solid #e6ddd3;
  background: #fff;
  color: #776d63;
}
</style>

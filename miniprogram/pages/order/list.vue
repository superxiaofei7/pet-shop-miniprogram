<template>
  <view class="orders-page">
    <scroll-view scroll-x class="tabs" :show-scrollbar="false">
      <view
        v-for="tab in tabs"
        :key="tab.value"
        class="tab"
        :class="{ active: status === tab.value }"
        @tap="chooseTab(tab.value)"
      >
        {{ tab.label }}
      </view>
    </scroll-view>

    <view v-if="!orders.length && !loading" class="empty">
      <text class="emoji">📦</text>
      <text>暂无相关订单</text>
    </view>

    <view class="list">
      <view v-for="order in orders" :key="order.id" class="order-card" @tap="goDetail(order.id)">
        <view class="order-head">
          <view class="order-meta">
            <text class="order-no">{{ order.orderNo }}</text>
            <text class="seller-name">配送商家：{{ order.storeName || '宠爱之家平台自营' }}</text>
          </view>
          <text class="status" :class="'status-' + order.status">{{ order.statusText }}</text>
        </view>
        <view class="items">
          <view v-for="item in order.items" :key="item.id" class="item">
            <image :src="asset(item.productImage)" mode="aspectFill" />
            <view class="item-info">
              <text class="item-name">{{ item.productName }}</text>
              <text class="item-sku">{{ item.skuName }} ×{{ item.quantity }}</text>
            </view>
            <text class="item-price">¥{{ money(item.price) }}</text>
          </view>
        </view>
        <view class="order-foot">
          <text class="total">实付 <text>¥{{ money(order.payAmount) }}</text></text>
          <view class="actions" @tap.stop>
            <view v-if="order.status === 1" class="btn ghost" @tap="cancel(order)">取消</view>
            <view v-if="order.status === 1" class="btn primary" @tap="pay(order)">去支付</view>
            <view v-if="order.status === 3" class="btn primary" @tap="confirm(order)">确认收货</view>
            <view v-if="order.status === 4" class="btn ghost" @tap="goDetail(order.id)">去评价</view>
          </view>
        </view>
      </view>
    </view>

    <view v-if="loading" class="loading">加载中…</view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onShow, onReachBottom } from '@dcloudio/uni-app'
import { api } from '../../common/request'
import { asset } from '../../common/config'
import { money } from '../../common/format'

const tabs = [
  { label: '全部', value: 0 },
  { label: '待支付', value: 1 },
  { label: '待发货', value: 2 },
  { label: '待收货', value: 3 },
  { label: '待评价', value: 4 },
  { label: '已完成', value: 5 }
]
const status = ref(0)
const orders = ref([])
const page = ref(1)
const loading = ref(false)
const finished = ref(false)

async function load(reset = false) {
  if (loading.value) return
  loading.value = true
  try {
    const data = await api.orders({ status: status.value || undefined, page: page.value, size: 10 })
    orders.value = reset ? data.records : orders.value.concat(data.records)
    finished.value = orders.value.length >= data.total
  } finally {
    loading.value = false
  }
}

function chooseTab(value) {
  status.value = value
  page.value = 1
  orders.value = []
  load(true)
}

async function pay(order) {
  const res = await uni.showModal({ title: '收银台', content: `确认支付 ¥${money(order.payAmount)}？`, confirmText: '支付' })
  if (!res.confirm) return
  await api.pay(order.id, { payType: 1 })
  uni.showToast({ title: '支付成功', icon: 'success' })
  chooseTab(status.value)
}

async function cancel(order) {
  const res = await uni.showModal({ title: '取消订单', content: '确定取消该订单吗？' })
  if (!res.confirm) return
  await api.cancelOrder(order.id)
  uni.showToast({ title: '已取消', icon: 'success' })
  chooseTab(status.value)
}

async function confirm(order) {
  const res = await uni.showModal({ title: '确认收货', content: '确认已收到商品？' })
  if (!res.confirm) return
  await api.confirmOrder(order.id)
  uni.showToast({ title: '已确认收货', icon: 'success' })
  chooseTab(status.value)
}

function goDetail(id) {
  uni.navigateTo({ url: `/pages/order/detail?id=${id}` })
}

onLoad((options) => {
  if (options.status) status.value = Number(options.status)
})

onShow(() => {
  page.value = 1
  load(true)
})
onReachBottom(() => {
  if (finished.value) return
  page.value += 1
  load(false)
})
</script>

<style scoped>
.orders-page {
  min-height: 100vh;
  background: #fbf7f1;
  padding: 20rpx 24rpx 40rpx;
}

.tabs {
  white-space: nowrap;
  margin-bottom: 20rpx;
}

.tab {
  display: inline-block;
  padding: 12rpx 26rpx;
  margin-right: 10rpx;
  border-radius: 999rpx;
  background: #fff;
  border: 1rpx solid #ece3d7;
  font-size: 22rpx;
  color: #5d554d;
}

.tab.active {
  background: #2b2622;
  color: #fff;
  border-color: #2b2622;
  font-weight: 600;
}

.order-card {
  margin-bottom: 18rpx;
  padding: 22rpx;
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid #ece3d7;
}

.order-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 14rpx;
  border-bottom: 1rpx solid #f4ece4;
}

.order-meta {
  display: flex;
  flex-direction: column;
  gap: 5rpx;
  min-width: 0;
}

.order-no {
  font-size: 20rpx;
  color: #8c837a;
}

.seller-name {
  color: #43836f;
  font-size: 17rpx;
}

.status {
  font-size: 22rpx;
  font-weight: 700;
  color: #8c837a;
}

.status-1 {
  color: #c47b1c;
}

.status-2 {
  color: #ef5b37;
}

.status-3 {
  color: #2f9e8f;
}

.status-4 {
  color: #8a6bc9;
}

.item {
  display: flex;
  align-items: center;
  padding: 16rpx 0;
}

.item image {
  width: 100rpx;
  height: 100rpx;
  border-radius: 14rpx;
  background: #f2e9dd;
  margin-right: 16rpx;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-name {
  display: block;
  font-size: 24rpx;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-sku {
  display: block;
  margin-top: 4rpx;
  font-size: 18rpx;
  color: #8c837a;
}

.item-price {
  font-size: 22rpx;
  color: #5d554d;
}

.order-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 14rpx;
  border-top: 1rpx dashed #ece3d7;
}

.total {
  font-size: 20rpx;
  color: #8c837a;
}

.total text {
  font-size: 28rpx;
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
  background: #fff;
}

.btn.primary {
  background: #ff7a59;
  color: #fff;
}

.loading {
  text-align: center;
  padding: 30rpx;
  font-size: 20rpx;
  color: #b3a89c;
}
</style>

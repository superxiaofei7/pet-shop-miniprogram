<template>
  <view class="page">
    <view class="title-row">
      <text class="title">订单管理</text>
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

    <view v-if="loading && !orders.length" class="state">订单加载中…</view>
    <view v-else-if="!orders.length" class="state">当前筛选下没有订单</view>
    <view v-else class="order-list">
      <view v-for="order in orders" :key="order.id" class="order-card" @tap="openOrder(order)">
        <view class="order-head">
          <text class="order-no">订单号 {{ order.orderNo }}</text>
          <text class="status">{{ order.statusText || statusLabel(order.status) }}</text>
        </view>
        <view v-for="item in (order.items || []).slice(0, 2)" :key="item.id" class="order-item">
          <image :src="asset(item.productImage)" mode="aspectFill" />
          <view class="item-info">
            <text class="item-name">{{ item.productName }}</text>
            <text class="item-sku">{{ item.skuName || '默认规格' }} × {{ item.quantity }}</text>
          </view>
          <text class="item-price">¥{{ money(item.totalAmount) }}</text>
        </view>
        <view v-if="(order.items || []).length > 2" class="more-items">
          另有 {{ order.items.length - 2 }} 件商品
        </view>
        <view class="order-foot">
          <text>{{ order.createTime || '' }}</text>
          <text>实付 <strong>¥{{ money(order.payAmount) }}</strong></text>
        </view>
        <view v-if="order.status === 2" class="ship-tip">待发货 · 点击查看并填写物流信息</view>
      </view>
      <view v-if="orders.length < total" class="load-more" @tap="loadMore">
        {{ loading ? '加载中…' : '加载更多' }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { asset } from '../../common/config'
import { money } from '../../common/format'
import { merchantApi } from '../../common/merchant-request'

const tabs = [
  { label: '全部', value: null },
  { label: '待支付', value: 1 },
  { label: '待发货', value: 2 },
  { label: '待收货', value: 3 },
  { label: '待评价', value: 4 },
  { label: '已完成', value: 5 },
  { label: '已取消', value: 6 }
]

const status = ref(null)
const orders = ref([])
const loading = ref(false)
const page = ref(1)
const total = ref(0)
const pageSize = 10

onShow(() => {
  if (!uni.getStorageSync('pet_admin_token')) {
    uni.redirectTo({ url: '/pages/merchant/login' })
    return
  }
  page.value = 1
  load(true)
})

async function load(reset = true) {
  if (loading.value) return
  loading.value = true
  try {
    const result = await merchantApi.orders({
      status: status.value,
      page: page.value,
      size: pageSize
    })
    orders.value = reset ? result.records : orders.value.concat(result.records)
    total.value = result.total
  } catch (error) {
    // 请求工具已显示错误信息。
  } finally {
    loading.value = false
  }
}

function selectStatus(value) {
  status.value = value
  page.value = 1
  orders.value = []
  load(true)
}

async function loadMore() {
  if (loading.value || orders.value.length >= total.value) return
  page.value += 1
  await load(false)
}

function openOrder(order) {
  uni.navigateTo({ url: `/pages/merchant/order-detail?id=${order.id}` })
}

function statusLabel(value) {
  return tabs.find((item) => item.value === value)?.label || '未知状态'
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
  align-items: center;
  justify-content: space-between;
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
  width: 100%;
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

.order-list {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.order-card {
  padding: 20rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 18rpx;
  background: #fff;
}

.order-head,
.order-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12rpx;
}

.order-head {
  padding-bottom: 14rpx;
  border-bottom: 1rpx solid #f1ebe4;
}

.order-no {
  overflow: hidden;
  color: #5d554d;
  font-size: 19rpx;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status {
  flex-shrink: 0;
  color: #ef5b37;
  font-size: 20rpx;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 13rpx;
  padding-top: 15rpx;
}

.order-item image {
  width: 82rpx;
  height: 82rpx;
  border-radius: 12rpx;
  background: #f2e9dd;
}

.item-info {
  min-width: 0;
  flex: 1;
}

.item-name,
.item-sku {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-name {
  color: #2b2622;
  font-size: 21rpx;
}

.item-sku {
  margin-top: 6rpx;
  color: #9a8f83;
  font-size: 18rpx;
}

.item-price {
  color: #5d554d;
  font-size: 20rpx;
}

.more-items {
  padding-top: 12rpx;
  color: #8c837a;
  font-size: 18rpx;
  text-align: right;
}

.order-foot {
  margin-top: 16rpx;
  padding-top: 14rpx;
  border-top: 1rpx solid #f1ebe4;
  color: #8c837a;
  font-size: 18rpx;
}

.order-foot strong {
  color: #ef5b37;
  font-size: 24rpx;
}

.ship-tip {
  margin-top: 13rpx;
  padding: 10rpx 12rpx;
  border-radius: 9rpx;
  background: #fff3ec;
  color: #c95536;
  font-size: 19rpx;
}

.load-more {
  padding: 24rpx;
  color: #8c837a;
  text-align: center;
  font-size: 20rpx;
}
</style>

<template>
  <view class="page">
    <view class="header">
      <text class="title">商品管理</text>
      <text class="subtitle">共 {{ total }} 件商品</text>
    </view>

    <view class="filters">
      <text :class="{ active: status === null }" @tap="setStatus(null)">全部</text>
      <text :class="{ active: status === 1 }" @tap="setStatus(1)">已上架</text>
      <text :class="{ active: status === 0 }" @tap="setStatus(0)">已下架</text>
      <text class="refresh" @tap="load">刷新</text>
    </view>

    <view v-if="loading && !products.length" class="state">商品加载中…</view>
    <view v-else-if="!products.length" class="state">没有找到商品</view>
    <view v-else class="product-list">
      <view v-for="product in products" :key="product.id" class="product-card">
        <image class="product-image" :src="asset(product.mainImage)" mode="aspectFill" />
        <view class="product-info">
          <text class="product-name">{{ product.name }}</text>
          <text class="product-meta">{{ product.categoryName || '未分类' }} · {{ product.brandName || '无品牌' }}</text>
          <view class="price-row">
            <text class="price">¥{{ money(product.price) }}</text>
            <text class="stock">库存 {{ product.stock || 0 }}</text>
          </view>
          <view class="status-row">
            <text :class="['status', product.status === 1 ? 'on' : 'off']">
              {{ product.status === 1 ? '已上架' : '已下架' }}
            </text>
            <switch
              :checked="product.status === 1"
              color="#ff7a59"
              :disabled="savingId === product.id"
              @change="toggleStatus(product)"
            />
          </view>
        </view>
      </view>
      <view v-if="products.length < total" class="load-more" @tap="loadMore">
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

const products = ref([])
const loading = ref(false)
const savingId = ref(null)
const status = ref(null)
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
    const data = await merchantApi.products({
      page: page.value,
      size: pageSize,
      status: status.value
    })
    products.value = reset ? data.records : products.value.concat(data.records)
    total.value = data.total
  } catch (error) {
    // 请求工具已显示错误信息。
  } finally {
    loading.value = false
  }
}

function setStatus(value) {
  status.value = value
  page.value = 1
  products.value = []
  load(true)
}

async function loadMore() {
  if (loading.value || products.value.length >= total.value) return
  page.value += 1
  await load(false)
}

async function toggleStatus(product) {
  if (savingId.value) return
  const nextStatus = product.status === 1 ? 0 : 1
  savingId.value = product.id
  try {
    await merchantApi.productStatus(product.id, nextStatus)
    product.status = nextStatus
    uni.showToast({ title: nextStatus === 1 ? '商品已上架' : '商品已下架', icon: 'success' })
  } catch (error) {
    await load(true)
  } finally {
    savingId.value = null
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 26rpx;
  background: #fbf7f1;
}

.header {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.title {
  color: #2b2622;
  font-size: 34rpx;
  font-weight: 800;
}

.subtitle {
  color: #8c837a;
  font-size: 20rpx;
}

.filters {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 18rpx;
}

.filters text {
  padding: 10rpx 20rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 999rpx;
  background: #fff;
  color: #776d63;
  font-size: 20rpx;
}

.filters text.active {
  border-color: #ff7a59;
  background: #ffe9e1;
  color: #ef5b37;
}

.filters .refresh {
  margin-left: auto;
  border: 0;
  background: transparent;
  color: #ef5b37;
}

.state {
  padding: 100rpx 20rpx;
  color: #8c837a;
  text-align: center;
  font-size: 22rpx;
}

.product-list {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.product-card {
  display: flex;
  gap: 18rpx;
  padding: 18rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 18rpx;
  background: #fff;
}

.product-image {
  flex: 0 0 150rpx;
  width: 150rpx;
  height: 150rpx;
  border-radius: 14rpx;
  background: #f2e9dd;
}

.product-info {
  min-width: 0;
  flex: 1;
}

.product-name,
.product-meta {
  display: block;
}

.product-name {
  overflow: hidden;
  color: #2b2622;
  font-size: 23rpx;
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-meta {
  margin-top: 6rpx;
  color: #9a8f83;
  font-size: 18rpx;
}

.price-row,
.status-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.price-row {
  margin-top: 12rpx;
}

.price {
  color: #ef5b37;
  font-size: 24rpx;
  font-weight: 800;
}

.stock {
  color: #8c837a;
  font-size: 18rpx;
}

.status-row {
  margin-top: 8rpx;
}

.status {
  font-size: 18rpx;
}

.status.on {
  color: #228073;
}

.status.off {
  color: #a2958a;
}

.status-row switch {
  transform: scale(0.75);
  transform-origin: right center;
}

.load-more {
  padding: 24rpx;
  color: #8c837a;
  text-align: center;
  font-size: 20rpx;
}
</style>

<template>
  <view v-if="product.id" class="detail-page">
    <swiper class="gallery" indicator-dots circular>
      <swiper-item v-for="image in images" :key="image">
        <image :src="asset(image)" mode="aspectFill" />
      </swiper-item>
    </swiper>

    <view class="info-card">
      <view class="tags">
        <text v-for="tag in tags" :key="tag">{{ tag }}</text>
      </view>
      <text class="name">{{ product.name }}</text>
      <text class="subtitle">{{ product.subtitle }}</text>
      <view class="seller-row" @tap="goStoreProducts">
        <text>配送商家</text>
        <text class="seller-name">{{ product.storeName || '宠爱之家平台自营' }}</text>
        <text v-if="product.storeId" class="seller-more">查看该店商品 ›</text>
      </view>
      <view class="price-row">
        <view class="price"><text class="symbol">¥</text>{{ money(currentPrice) }}</view>
        <text v-if="product.originalPrice" class="original">¥{{ money(product.originalPrice) }}</text>
        <text class="sales">已售 {{ product.sales }}</text>
      </view>
      <view class="meta-row">
        <text>库存 {{ currentStock }} 件</text>
        <text>24 小时内发货</text>
        <text>7 天无理由</text>
      </view>
    </view>

    <view v-if="product.skus && product.skus.length" class="block">
      <text class="block-title">选择规格</text>
      <view class="sku-list">
        <view
          v-for="sku in product.skus"
          :key="sku.id"
          class="sku"
          :class="{ active: activeSku && activeSku.id === sku.id }"
          @tap="chooseSku(sku)"
        >
          <text>{{ sku.skuName }}</text>
          <text class="sku-price">¥{{ money(sku.price) }}</text>
        </view>
      </view>
    </view>

    <view class="block qty-block">
      <text class="block-title">购买数量</text>
      <view class="stepper">
        <text @tap="changeQty(-1)">−</text>
        <text class="qty">{{ quantity }}</text>
        <text @tap="changeQty(1)">+</text>
      </view>
    </view>

    <view class="ai-tip" @tap="askAi">
      <text class="ai-icon">✦</text>
      <view>
        <text class="ai-title">AI 帮你划重点</text>
        <text class="ai-text">{{ product.aiSummary || product.subtitle }}</text>
      </view>
      <text class="ai-more">问问 AI ›</text>
    </view>

    <view class="block">
      <text class="block-title">商品详情</text>
      <rich-text :nodes="product.detail || '<p>暂无详情</p>'" />
    </view>

    <view class="block">
      <view class="review-head">
        <text class="block-title">用户评价（{{ reviews.length }}）</text>
      </view>
      <view v-if="!reviews.length" class="no-review">还没有评价，等你来晒单～</view>
      <view v-for="review in reviews" :key="review.id" class="review">
        <view class="review-top">
          <text class="nickname">{{ review.nickname || '宠物家长' }}</text>
          <text class="stars">{{ '★'.repeat(review.rating) }}</text>
        </view>
        <text class="review-content">{{ review.content }}</text>
        <text class="review-time">{{ review.createTime }}</text>
      </view>
    </view>

    <view class="bottom-space"></view>

    <view class="bottom-bar">
      <view class="icon-btn" @tap="goAi">
        <text>🐾</text>
        <text class="icon-label">问 AI</text>
      </view>
      <view class="icon-btn" @tap="goCart">
        <text>🛒</text>
        <text class="icon-label">购物车</text>
      </view>
      <view class="btn ghost" @tap="addCart">加入购物车</view>
      <view class="btn primary" @tap="buyNow">立即购买</view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { api, isLoggedIn } from '../../common/request'
import { asset } from '../../common/config'
import { money } from '../../common/format'

const product = ref({})
const reviews = ref([])
const activeSku = ref(null)
const quantity = ref(1)

const images = computed(() => {
  if (!product.value.id) return []
  const list = [product.value.mainImage, ...(product.value.images || []).map((i) => i.url)]
  return [...new Set(list.filter(Boolean))]
})
const tags = computed(() => String(product.value.tags || '').split(',').filter(Boolean))
const currentPrice = computed(() => activeSku.value?.price || product.value.price || 0)
const currentStock = computed(() => activeSku.value?.stock ?? product.value.stock ?? 0)

onLoad(async (options) => {
  product.value = await api.product(options.id)
  activeSku.value = product.value.skus?.[0] || null
  reviews.value = await api.reviews(options.id)
})

function chooseSku(sku) {
  activeSku.value = sku
  if (sku.stock < quantity.value) quantity.value = 1
}

function changeQty(delta) {
  const next = quantity.value + delta
  if (next < 1) return
  if (next > currentStock.value) {
    uni.showToast({ title: '库存不足', icon: 'none' })
    return
  }
  quantity.value = next
}

function requireLogin() {
  if (!isLoggedIn()) {
    uni.navigateTo({ url: '/pages/login/login' })
    return false
  }
  return true
}

async function addCart() {
  if (!requireLogin()) return
  await api.cartAdd({
    productId: product.value.id,
    skuId: activeSku.value?.id,
    quantity: quantity.value
  })
  uni.showToast({ title: '已加入购物车', icon: 'success' })
}

function buyNow() {
  if (!requireLogin()) return
  uni.navigateTo({
    url: `/pages/checkout/checkout?productId=${product.value.id}&skuId=${activeSku.value?.id || ''}&quantity=${quantity.value}`
  })
}

function goCart() {
  uni.switchTab({ url: '/pages/cart/cart' })
}

function goStoreProducts() {
  if (!product.value.storeId) return
  uni.setStorageSync('pet_filter', { storeId: product.value.storeId })
  uni.switchTab({ url: '/pages/category/category' })
}

function goAi() {
  uni.navigateTo({
    url: `/pages/ai/chat?q=${encodeURIComponent('帮我介绍一下「' + product.value.name + '」，适合什么样的宠物？')}`
  })
}

function askAi() {
  goAi()
}
</script>

<style scoped>
.detail-page {
  padding-bottom: 20rpx;
}

.gallery {
  height: 700rpx;
  background: #f2e9dd;
}

.gallery image {
  width: 100%;
  height: 100%;
}

.info-card {
  margin: -30rpx 24rpx 0;
  position: relative;
  padding: 28rpx;
  background: #fff;
  border-radius: 28rpx;
  box-shadow: 0 10rpx 30rpx rgba(74, 53, 35, 0.08);
}

.tags {
  display: flex;
  gap: 10rpx;
  margin-bottom: 10rpx;
}

.tags text {
  padding: 4rpx 12rpx;
  border-radius: 999rpx;
  background: #ffe9e1;
  color: #ef5b37;
  font-size: 18rpx;
}

.name {
  display: block;
  font-size: 36rpx;
  font-weight: 800;
  line-height: 1.4;
}

.subtitle {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #8c837a;
}

.seller-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-top: 16rpx;
  padding: 12rpx 14rpx;
  border-radius: 12rpx;
  background: #f3f8f4;
  color: #8c837a;
  font-size: 19rpx;
}

.seller-name {
  flex: 1;
  overflow: hidden;
  color: #287c68;
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.seller-more {
  flex-shrink: 0;
  color: #ef5b37;
  font-size: 17rpx;
}

.price-row {
  display: flex;
  align-items: baseline;
  margin-top: 18rpx;
}

.price {
  font-size: 48rpx;
  color: #ef5b37;
  font-weight: 900;
}

.symbol {
  font-size: 24rpx;
}

.original {
  margin-left: 12rpx;
  font-size: 22rpx;
  color: #b3a89c;
  text-decoration: line-through;
}

.sales {
  margin-left: auto;
  font-size: 20rpx;
  color: #8c837a;
}

.meta-row {
  display: flex;
  gap: 24rpx;
  margin-top: 14rpx;
  padding-top: 14rpx;
  border-top: 1rpx dashed #ece3d7;
  font-size: 20rpx;
  color: #8c837a;
}

.block {
  margin: 20rpx 24rpx;
  padding: 26rpx;
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid #ece3d7;
}

.block-title {
  display: block;
  font-size: 26rpx;
  font-weight: 700;
  margin-bottom: 16rpx;
}

.sku-list {
  display: flex;
  flex-wrap: wrap;
  gap: 14rpx;
}

.sku {
  padding: 12rpx 22rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 14rpx;
  font-size: 22rpx;
  color: #5d554d;
}

.sku text {
  display: block;
}

.sku-price {
  font-size: 18rpx;
  color: #ef5b37;
  margin-top: 2rpx;
}

.sku.active {
  border-color: #ff7a59;
  background: #fff4ee;
  color: #ef5b37;
}

.qty-block {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.qty-block .block-title {
  margin-bottom: 0;
}

.stepper {
  display: flex;
  align-items: center;
  border: 1rpx solid #ece3d7;
  border-radius: 10rpx;
  overflow: hidden;
}

.stepper text {
  width: 56rpx;
  height: 56rpx;
  line-height: 56rpx;
  text-align: center;
  background: #faf6f0;
  font-size: 28rpx;
}

.stepper .qty {
  width: 70rpx;
  background: #fff;
  font-size: 24rpx;
}

.ai-tip {
  display: flex;
  align-items: flex-start;
  margin: 20rpx 24rpx;
  padding: 24rpx;
  border-radius: 20rpx;
  background: #e2f4f0;
}

.ai-icon {
  width: 44rpx;
  height: 44rpx;
  border-radius: 10rpx;
  background: #fff;
  color: #2f9e8f;
  text-align: center;
  line-height: 44rpx;
  margin-right: 14rpx;
  flex-shrink: 0;
}

.ai-title {
  display: block;
  font-size: 22rpx;
  font-weight: 700;
  color: #228073;
}

.ai-text {
  display: block;
  font-size: 20rpx;
  color: #4f6b66;
  margin-top: 4rpx;
  line-height: 1.6;
}

.ai-more {
  margin-left: auto;
  font-size: 20rpx;
  color: #228073;
  white-space: nowrap;
}

.review-head {
  display: flex;
  justify-content: space-between;
}

.no-review {
  font-size: 22rpx;
  color: #8c837a;
  padding: 20rpx 0;
}

.review {
  padding: 20rpx 0;
  border-bottom: 1rpx dashed #ece3d7;
}

.review:last-child {
  border-bottom: none;
}

.review-top {
  display: flex;
  justify-content: space-between;
}

.nickname {
  font-size: 22rpx;
  font-weight: 600;
}

.stars {
  color: #f5a623;
  font-size: 20rpx;
}

.review-content {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #5d554d;
  line-height: 1.6;
}

.review-time {
  display: block;
  margin-top: 4rpx;
  font-size: 18rpx;
  color: #b3a89c;
}

.bottom-space {
  height: 130rpx;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1rpx solid #ece3d7;
}

.icon-btn {
  width: 80rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  font-size: 26rpx;
}

.icon-label {
  font-size: 18rpx;
  color: #8c837a;
  margin-top: 2rpx;
}

.btn {
  flex: 1;
  height: 78rpx;
  line-height: 78rpx;
  text-align: center;
  border-radius: 999rpx;
  font-size: 26rpx;
  font-weight: 700;
}

.btn.ghost {
  background: #fff;
  color: #ef5b37;
  border: 1rpx solid #ff7a59;
}

.btn.primary {
  background: linear-gradient(135deg, #ff8d6d, #ef5b37);
  color: #fff;
}
</style>

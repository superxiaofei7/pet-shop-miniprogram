<template>
  <view class="home">
    <view class="top" :style="{ paddingTop: contentTop + 'px' }">
      <view class="top-bar">
        <view class="brand">
          <text class="logo">🐾</text>
          <view>
            <text class="brand-name">宠爱之家</text>
            <text class="brand-sub">PET &amp; LOVE</text>
          </view>
        </view>
        <view class="ai-entry" @tap="goAi">AI 助手</view>
      </view>
      <view class="search">
        <text class="search-icon">🔍</text>
        <input v-model="keyword" placeholder="搜猫粮、零食、洗护服务…" confirm-type="search" @confirm="search" />
        <text class="search-btn" @tap="search">搜索</text>
      </view>
    </view>

    <swiper class="banner" indicator-dots autoplay circular :interval="4000" indicator-active-color="#FF7A59">
      <swiper-item v-for="(banner, index) in home.banners" :key="index" @tap="goCategory()">
        <image :src="asset(banner.image)" mode="widthFix" />
      </swiper-item>
    </swiper>

    <view class="category-grid">
      <view v-for="category in home.categories" :key="category.id" class="category-item" @tap="goCategory(category.id)">
        <view class="category-icon">{{ category.icon || '🐾' }}</view>
        <text>{{ category.name }}</text>
      </view>
    </view>

    <view class="section-head">
      <view>
        <text class="kicker">BEST SELLERS</text>
        <text class="title">毛孩子都在囤</text>
      </view>
      <text class="more" @tap="goCategory()">全部 ›</text>
    </view>

    <view v-if="home.hotProducts && home.hotProducts.length" class="product-grid">
      <view v-for="product in home.hotProducts" :key="product.id" class="product-cell">
        <product-card class="product-card-host" :product="product" @add="addCart" />
      </view>
    </view>
    <view v-else class="product-empty">
      <text class="empty-emoji">🐾</text>
      <text>{{ loading ? '商品加载中…' : (loadError || '暂无商品，去后台看看吧') }}</text>
      <view v-if="!loading" class="retry-btn" @tap="loadHome">重新加载</view>
    </view>

    <view class="ai-banner" @tap="goAi">
      <view class="ai-copy">
        <text class="ai-pill">AI PET ASSISTANT</text>
        <text class="ai-title">不确定买什么？</text>
        <text class="ai-desc">告诉我品种、年龄和需求，AI 帮你挑。</text>
        <view class="ai-btn">开始对话 →</view>
      </view>
      <view class="ai-emoji">🐾</view>
    </view>

    <view class="section-head">
      <view>
        <text class="kicker">GROOMING &amp; CARE</text>
        <text class="title">到店服务</text>
      </view>
      <text class="more" @tap="goServices">全部 ›</text>
    </view>

    <scroll-view scroll-x class="service-scroll" :show-scrollbar="false">
      <view v-for="service in home.services" :key="service.id" class="service-card" @tap="goService(service.id)">
        <image :src="asset(service.image)" mode="aspectFill" />
        <text class="service-name">{{ service.name }}</text>
        <view class="service-meta">
          <text class="price">¥{{ service.price }}</text>
          <text>已售 {{ service.sales }}</text>
        </view>
      </view>
    </scroll-view>

    <view class="footer-tip">— 让每一份宠爱，都有专业的选择 —</view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { api, isLoggedIn } from '../../common/request'
import { asset } from '../../common/config'
import ProductCard from '../../components/product-card.vue'

const systemInfo = uni.getSystemInfoSync()
const statusBarHeight = systemInfo.statusBarHeight || 20
// 让标题、搜索栏、AI 按钮整体下移到微信右上角胶囊按钮下方，避免重叠
let menuBottom = statusBarHeight + 44
try {
  const menu = uni.getMenuButtonBoundingClientRect()
  if (menu && menu.bottom) menuBottom = menu.bottom
} catch (e) {
  // H5 等环境没有胶囊按钮，使用默认值
}
const contentTop = menuBottom + 8

const keyword = ref('')
const loading = ref(true)
const loadError = ref('')
const home = ref({ banners: [], categories: [], hotProducts: [], services: [] })

async function loadHome() {
  loading.value = true
  loadError.value = ''
  try {
    const data = await api.home()
    // 兜底：首页聚合接口没有返回商品时，直接查询商品列表
    if (!data.hotProducts || !data.hotProducts.length) {
      const list = await api.products({ page: 1, size: 8, sort: 'sales' })
      data.hotProducts = list.records || []
    }
    home.value = data
    if (!home.value.hotProducts.length) {
      loadError.value = '商品数据为空，请检查后台是否已初始化'
    }
  } catch (e) {
    loadError.value = '商品加载失败，请确认后端 8081 已启动'
  } finally {
    loading.value = false
  }
}

onShow(loadHome)

function search() {
  uni.setStorageSync('pet_filter', { keyword: keyword.value })
  uni.switchTab({ url: '/pages/category/category' })
}

function goCategory(categoryId) {
  uni.setStorageSync('pet_filter', { categoryId: categoryId || null })
  uni.switchTab({ url: '/pages/category/category' })
}

function goServices() {
  uni.navigateTo({ url: '/pages/service/list' })
}

function goService(id) {
  uni.navigateTo({ url: `/pages/service/detail?id=${id}` })
}

function goAi() {
  uni.navigateTo({ url: '/pages/ai/chat' })
}

async function addCart(product) {
  if (!isLoggedIn()) {
    uni.navigateTo({ url: '/pages/login/login' })
    return
  }
  try {
    await api.cartAdd({ productId: product.id, quantity: 1 })
    uni.showToast({ title: '已加入购物车', icon: 'success' })
  } catch (e) {
    console.error(e)
  }
}
</script>

<style scoped>
.home {
  padding-bottom: 50rpx;
}

.top {
  background: linear-gradient(160deg, #ffe9dc, #fbf7f1);
  padding: 0 28rpx 24rpx;
}

.top-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8rpx 0 20rpx;
}

.brand {
  display: flex;
  align-items: center;
}

.logo {
  width: 68rpx;
  height: 68rpx;
  border-radius: 20rpx;
  background: #ff7a59;
  color: #fff;
  text-align: center;
  line-height: 68rpx;
  font-size: 34rpx;
  margin-right: 14rpx;
}

.brand-name {
  display: block;
  font-size: 34rpx;
  font-weight: 900;
  letter-spacing: 2rpx;
}

.brand-sub {
  display: block;
  font-size: 16rpx;
  letter-spacing: 4rpx;
  color: #8c837a;
}

.ai-entry {
  padding: 10rpx 22rpx;
  border-radius: 999rpx;
  background: #2b2622;
  color: #fff;
  font-size: 22rpx;
  font-weight: 600;
}

.search {
  display: flex;
  align-items: center;
  height: 76rpx;
  padding: 0 10rpx 0 22rpx;
  background: #fff;
  border-radius: 999rpx;
  border: 1rpx solid #ece3d7;
}

.search-icon {
  font-size: 26rpx;
  margin-right: 10rpx;
}

.search input {
  flex: 1;
  font-size: 24rpx;
}

.search-btn {
  padding: 10rpx 24rpx;
  border-radius: 999rpx;
  background: #ff7a59;
  color: #fff;
  font-size: 22rpx;
  font-weight: 600;
}

.banner {
  height: 250rpx;
  margin: 24rpx 28rpx 0;
  border-radius: 28rpx;
  overflow: hidden;
  background: #f2e9dd;
}

.banner image {
  display: block;
  width: 100%;
  height: auto;
}

.category-grid {
  display: flex;
  flex-wrap: wrap;
  margin: 26rpx 28rpx 0;
  padding: 24rpx 8rpx;
  background: #fff;
  border-radius: 28rpx;
  border: 1rpx solid #ece3d7;
}

.category-item {
  width: 20%;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 10rpx;
}

.category-icon {
  width: 84rpx;
  height: 84rpx;
  border-radius: 50%;
  background: #fff3ec;
  text-align: center;
  line-height: 84rpx;
  font-size: 38rpx;
  margin-bottom: 8rpx;
}

.category-item text {
  font-size: 20rpx;
  color: #5d554d;
}

.section-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin: 40rpx 28rpx 20rpx;
}

.kicker {
  display: block;
  font-size: 18rpx;
  letter-spacing: 3rpx;
  color: #ef5b37;
  font-weight: 700;
}

.title {
  display: block;
  font-size: 36rpx;
  font-weight: 800;
  margin-top: 4rpx;
}

.more {
  font-size: 22rpx;
  color: #8c837a;
}

.product-grid {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  width: 100%;
  padding: 0 28rpx;
  box-sizing: border-box;
}

.product-cell {
  width: calc(50% - 8rpx);
  margin-bottom: 16rpx;
  box-sizing: border-box;
}

.product-card-host {
  display: block;
  width: 100%;
}

.product-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60rpx 40rpx;
  color: #8c837a;
  font-size: 22rpx;
}

.empty-emoji {
  font-size: 64rpx;
  margin-bottom: 12rpx;
}

.retry-btn {
  margin-top: 18rpx;
  padding: 10rpx 30rpx;
  border-radius: 999rpx;
  background: #ff7a59;
  color: #fff;
  font-size: 22rpx;
}

.ai-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 30rpx 28rpx;
  padding: 36rpx 30rpx;
  border-radius: 28rpx;
  background: #241f1b;
  color: #fff;
}

.ai-pill {
  display: inline-block;
  font-size: 16rpx;
  letter-spacing: 3rpx;
  color: #ffb59b;
  border: 1rpx solid rgba(255, 122, 89, 0.4);
  padding: 4rpx 12rpx;
  border-radius: 999rpx;
}

.ai-title {
  display: block;
  font-size: 34rpx;
  font-weight: 800;
  margin-top: 12rpx;
}

.ai-desc {
  display: block;
  font-size: 20rpx;
  color: #b9aa99;
  margin-top: 6rpx;
}

.ai-btn {
  display: inline-block;
  margin-top: 18rpx;
  padding: 10rpx 22rpx;
  border-radius: 999rpx;
  background: #ff7a59;
  font-size: 22rpx;
  font-weight: 600;
}

.ai-emoji {
  font-size: 100rpx;
}

.service-scroll {
  white-space: nowrap;
  padding-left: 28rpx;
}

.service-card {
  display: inline-block;
  width: 300rpx;
  margin-right: 20rpx;
  padding: 14rpx;
  background: #fff;
  border: 1rpx solid #ece3d7;
  border-radius: 24rpx;
}

.service-card image {
  width: 100%;
  height: 180rpx;
  border-radius: 16rpx;
  background: #f2e9dd;
}

.service-name {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  font-weight: 700;
}

.service-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 6rpx;
  font-size: 18rpx;
  color: #8c837a;
}

.service-meta .price {
  font-size: 26rpx;
}

.footer-tip {
  text-align: center;
  margin: 40rpx 0 20rpx;
  font-size: 18rpx;
  color: #b3a89c;
  letter-spacing: 2rpx;
}
</style>

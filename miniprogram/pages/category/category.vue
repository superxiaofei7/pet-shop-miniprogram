<template>
  <view class="category-page">
    <view class="search-bar">
      <text class="icon">🔍</text>
      <input v-model="keyword" placeholder="搜索商品" confirm-type="search" @confirm="reload" />
      <text v-if="keyword" class="clear" @tap="clearKeyword">×</text>
    </view>

    <scroll-view scroll-x class="store-filter" :show-scrollbar="false">
      <text :class="{ active: !selectedStoreId }" @tap="chooseStore(null)">全部商家</text>
      <text
        v-for="store in stores"
        :key="store.id"
        :class="{ active: selectedStoreId === store.id }"
        @tap="chooseStore(store.id)"
      >{{ store.name }}</text>
    </scroll-view>

    <view class="body">
      <scroll-view scroll-y class="side">
        <view class="side-item" :class="{ active: !activeCategory }" @tap="chooseCategory(null)">全部</view>
        <view
          v-for="category in categories"
          :key="category.id"
          class="side-item"
          :class="{ active: activeCategory === category.id }"
          @tap="chooseCategory(category.id)"
        >
          <text class="side-icon">{{ category.icon }}</text>
          <text>{{ category.name }}</text>
        </view>
      </scroll-view>

      <scroll-view scroll-y class="content" @scrolltolower="loadMore">
        <view class="content-head">
          <text class="content-title">{{ currentName }}</text>
          <text class="content-count">共 {{ total }} 件</text>
        </view>

        <view v-if="!products.length && !loading" class="empty">
          <text class="emoji">🐾</text>
          <text>没有找到相关商品</text>
        </view>

        <view class="grid">
          <view v-for="product in products" :key="product.id" class="product-cell">
            <product-card class="product-card-host" :product="product" @add="addCart" />
          </view>
        </view>

        <view v-if="loading" class="loading">加载中…</view>
        <view v-else-if="finished && products.length" class="loading">— 已经到底啦 —</view>
      </scroll-view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow, onReachBottom } from '@dcloudio/uni-app'
import { api, isLoggedIn } from '../../common/request'
import ProductCard from '../../components/product-card.vue'

const categories = ref([])
const stores = ref([])
const products = ref([])
const activeCategory = ref(null)
const selectedStoreId = ref(null)
const keyword = ref('')
const page = ref(1)
const total = ref(0)
const loading = ref(false)
const finished = ref(false)

const currentName = computed(() => {
  if (keyword.value) return `“${keyword.value}”`
  const found = categories.value.find((c) => c.id === activeCategory.value)
  return found ? found.name : '全部商品'
})

async function init() {
  if (!categories.value.length) {
    categories.value = await api.categories()
  }
  if (!stores.value.length) {
    stores.value = await api.stores()
  }
  const filter = uni.getStorageSync('pet_filter')
  if (filter) {
    if (filter.categoryId) activeCategory.value = filter.categoryId
    if (filter.keyword) keyword.value = filter.keyword
    selectedStoreId.value = filter.storeId ? Number(filter.storeId) : null
    uni.removeStorageSync('pet_filter')
  }
  reload()
}

async function load(reset = false) {
  if (loading.value) return
  loading.value = true
  try {
    const data = await api.products({
      page: page.value,
      size: 10,
      categoryId: activeCategory.value || undefined,
      storeId: selectedStoreId.value || undefined,
      keyword: keyword.value || undefined,
      sort: 'default'
    })
    products.value = reset ? data.records : products.value.concat(data.records)
    total.value = data.total
    finished.value = products.value.length >= data.total
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 1
  finished.value = false
  products.value = []
  load(true)
}

function loadMore() {
  if (finished.value || loading.value) return
  page.value += 1
  load(false)
}

function chooseCategory(id) {
  activeCategory.value = id
  keyword.value = ''
  reload()
}

function chooseStore(storeId) {
  selectedStoreId.value = storeId
  reload()
}

function clearKeyword() {
  keyword.value = ''
  reload()
}

async function addCart(product) {
  if (!isLoggedIn()) {
    uni.navigateTo({ url: '/pages/login/login' })
    return
  }
  await api.cartAdd({ productId: product.id, quantity: 1 })
  uni.showToast({ title: '已加入购物车', icon: 'success' })
}

onShow(init)
onReachBottom(loadMore)
</script>

<style scoped>
.category-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #fbf7f1;
}

.search-bar {
  display: flex;
  align-items: center;
  margin: 20rpx 24rpx;
  padding: 0 22rpx;
  height: 72rpx;
  background: #fff;
  border: 1rpx solid #ece3d7;
  border-radius: 999rpx;
  flex-shrink: 0;
}

.store-filter {
  flex: 0 0 auto;
  padding: 0 24rpx 16rpx;
  white-space: nowrap;
}

.store-filter text {
  display: inline-block;
  margin-right: 10rpx;
  padding: 8rpx 16rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 999rpx;
  background: #fff;
  color: #776d63;
  font-size: 19rpx;
}

.store-filter text.active {
  border-color: #ff7a59;
  background: #ffe9e1;
  color: #ef5b37;
}

.search-bar .icon {
  margin-right: 10rpx;
  font-size: 24rpx;
}

.search-bar input {
  flex: 1;
  font-size: 24rpx;
}

.clear {
  color: #b3a89c;
  font-size: 32rpx;
  padding: 0 6rpx;
}

.body {
  flex: 1;
  display: flex;
  min-height: 0;
}

.side {
  width: 180rpx;
  height: 100%;
  background: #f4ece2;
}

.side-item {
  padding: 28rpx 12rpx;
  text-align: center;
  font-size: 24rpx;
  color: #5d554d;
  border-left: 6rpx solid transparent;
}

.side-item.active {
  background: #fbf7f1;
  color: #ef5b37;
  font-weight: 700;
  border-left-color: #ff7a59;
}

.side-icon {
  display: block;
  font-size: 30rpx;
  margin-bottom: 4rpx;
}

.content {
  flex: 1;
  height: 100%;
  padding: 0 20rpx;
}

.content-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  padding: 22rpx 8rpx 10rpx;
}

.content-title {
  font-size: 28rpx;
  font-weight: 700;
}

.content-count {
  font-size: 20rpx;
  color: #8c837a;
}

.grid {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  width: 100%;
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

.loading {
  text-align: center;
  padding: 24rpx;
  font-size: 20rpx;
  color: #b3a89c;
}
</style>

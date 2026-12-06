<template>
  <view class="service-page">
    <view class="hero">
      <text class="kicker">GROOMING &amp; CARE</text>
      <text class="title">专业呵护，让毛孩子体面又舒服</text>
      <text class="desc">洗护 · 寄养 · 体检 · 训练 · 上门服务</text>
    </view>

    <scroll-view scroll-x class="chips" :show-scrollbar="false">
      <view class="chip" :class="{ active: !activeCategory }" @tap="chooseCategory('')">全部</view>
      <view
        v-for="category in categories"
        :key="category"
        class="chip"
        :class="{ active: activeCategory === category }"
        @tap="chooseCategory(category)"
      >
        {{ category }}
      </view>
    </scroll-view>

    <view class="list">
      <view v-for="service in filtered" :key="service.id" class="service-card" @tap="goDetail(service.id)">
        <image :src="asset(service.image)" mode="aspectFill" />
        <view class="body">
          <view class="tags">
            <text>{{ service.category }}</text>
            <text>{{ service.duration }} 分钟</text>
          </view>
          <text class="name">{{ service.name }}</text>
          <text class="sub">{{ service.subtitle }}</text>
          <view class="meta">
            <text class="price">¥{{ service.price }}</text>
            <text class="sales">已服务 {{ service.sales }} 次</text>
          </view>
        </view>
      </view>
    </view>

    <view class="stores">
      <text class="section-title">线下门店</text>
      <view v-for="store in stores" :key="store.id" class="store">
        <image :src="asset(store.image)" mode="aspectFill" />
        <view class="store-info">
          <text class="store-name">{{ store.name }}</text>
          <text class="store-addr">{{ store.address }}</text>
          <text class="store-time">{{ store.businessHours }} · {{ store.phone }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { api } from '../../common/request'
import { asset } from '../../common/config'

const services = ref([])
const stores = ref([])
const activeCategory = ref('')

const categories = computed(() => [...new Set(services.value.map((s) => s.category))])
const filtered = computed(() =>
  activeCategory.value ? services.value.filter((s) => s.category === activeCategory.value) : services.value
)

function chooseCategory(category) {
  activeCategory.value = category
}

function goDetail(id) {
  uni.navigateTo({ url: `/pages/service/detail?id=${id}` })
}

onLoad(async () => {
  const [serviceList, storeList] = await Promise.all([api.services(), api.stores()])
  services.value = serviceList
  stores.value = storeList
})
</script>

<style scoped>
.service-page {
  min-height: 100vh;
  background: #fbf7f1;
  padding-bottom: 40rpx;
}

.hero {
  padding: 44rpx 32rpx 40rpx;
  background: linear-gradient(150deg, #e2f4f0, #fbf7f1);
}

.kicker {
  font-size: 18rpx;
  letter-spacing: 3rpx;
  color: #2f9e8f;
  font-weight: 700;
}

.title {
  display: block;
  margin-top: 12rpx;
  font-size: 42rpx;
  line-height: 1.35;
  font-weight: 900;
}

.desc {
  display: block;
  margin-top: 10rpx;
  font-size: 22rpx;
  color: #5d554d;
}

.chips {
  white-space: nowrap;
  padding: 24rpx 24rpx 8rpx;
}

.chip {
  display: inline-block;
  padding: 12rpx 28rpx;
  margin-right: 12rpx;
  background: #fff;
  border: 1rpx solid #ece3d7;
  border-radius: 999rpx;
  font-size: 22rpx;
  color: #5d554d;
}

.chip.active {
  background: #2b2622;
  color: #fff;
  border-color: #2b2622;
}

.list {
  padding: 20rpx 24rpx;
}

.service-card {
  margin-bottom: 20rpx;
  background: #fff;
  border-radius: 26rpx;
  overflow: hidden;
  border: 1rpx solid #ece3d7;
}

.service-card image {
  width: 100%;
  height: 300rpx;
  background: #f2e9dd;
}

.body {
  padding: 22rpx;
}

.tags {
  display: flex;
  gap: 10rpx;
}

.tags text {
  padding: 3rpx 12rpx;
  border-radius: 6rpx;
  background: #e2f4f0;
  color: #228073;
  font-size: 18rpx;
}

.name {
  display: block;
  margin-top: 10rpx;
  font-size: 30rpx;
  font-weight: 700;
}

.sub {
  display: block;
  margin-top: 4rpx;
  font-size: 20rpx;
  color: #8c837a;
}

.meta {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-top: 12rpx;
}

.price {
  font-size: 34rpx;
  font-weight: 900;
  color: #ef5b37;
}

.sales {
  font-size: 18rpx;
  color: #8c837a;
}

.stores {
  padding: 10rpx 24rpx;
}

.section-title {
  display: block;
  font-size: 30rpx;
  font-weight: 800;
  margin: 16rpx 0;
}

.store {
  display: flex;
  gap: 16rpx;
  margin-bottom: 16rpx;
  padding: 16rpx;
  background: #fff;
  border-radius: 20rpx;
  border: 1rpx solid #ece3d7;
}

.store image {
  width: 200rpx;
  height: 140rpx;
  border-radius: 14rpx;
  background: #f2e9dd;
  flex-shrink: 0;
}

.store-info {
  flex: 1;
  min-width: 0;
}

.store-name {
  display: block;
  font-size: 24rpx;
  font-weight: 700;
  margin-top: 4rpx;
}

.store-addr {
  display: block;
  margin-top: 4rpx;
  font-size: 20rpx;
  color: #8c837a;
  line-height: 1.5;
}

.store-time {
  display: block;
  margin-top: 6rpx;
  font-size: 18rpx;
  color: #b3a89c;
}
</style>

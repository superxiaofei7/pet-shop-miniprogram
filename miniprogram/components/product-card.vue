<template>
  <view class="pet-card" @tap="go">
    <view class="media">
      <image :src="asset(product.mainImage)" mode="aspectFill" />
      <text v-if="product.tags" class="tag">{{ String(product.tags).split(',')[0] }}</text>
    </view>
    <view class="body">
      <text class="name">{{ product.name }}</text>
      <text class="sub">{{ product.subtitle }}</text>
      <text class="seller">{{ product.storeName || '宠爱之家平台自营' }}</text>
      <view class="bottom">
        <view class="price-block">
          <view class="price"><text class="symbol">¥</text>{{ money(product.price) }}</view>
          <text class="sales">已售 {{ product.sales }}</text>
        </view>
        <view class="add" @tap.stop="add">+</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { asset } from '../common/config'
import { money } from '../common/format'

const props = defineProps({
  product: { type: Object, required: true }
})
const emit = defineEmits(['add'])

function go() {
  uni.navigateTo({ url: `/pages/product/detail?id=${props.product.id}` })
}

function add() {
  emit('add', props.product)
}
</script>

<style scoped>
.pet-card,
.media,
.body,
.bottom {
  box-sizing: border-box;
}

.pet-card {
  position: relative;
  width: 100%;
  background: #fff;
  border: 1rpx solid #ece3d7;
  border-radius: 22rpx;
  overflow: hidden;
}

.media {
  position: relative;
  width: 100%;
  height: 260rpx;
  background: #f2e9dd;
}

.media image {
  display: block;
  width: 100%;
  height: 100%;
}

.tag {
  position: absolute;
  left: 12rpx;
  top: 12rpx;
  max-width: 80%;
  padding: 3rpx 10rpx;
  border-radius: 999rpx;
  background: rgba(43, 38, 34, 0.75);
  color: #fff;
  font-size: 17rpx;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.body {
  padding: 14rpx 14rpx 16rpx;
}

.name {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  font-size: 24rpx;
  font-weight: 700;
  line-height: 1.4;
  height: 68rpx;
}

.sub {
  display: block;
  margin-top: 3rpx;
  font-size: 19rpx;
  color: #8c837a;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.seller {
  display: block;
  margin-top: 4rpx;
  color: #43836f;
  font-size: 17rpx;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.bottom {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 6rpx;
  margin-top: 10rpx;
}

.price-block {
  flex: 1;
  min-width: 0;
}

.price {
  font-size: 30rpx;
  color: #ef5b37;
  font-weight: 800;
  line-height: 1.2;
  white-space: nowrap;
}

.symbol {
  font-size: 20rpx;
}

.sales {
  display: block;
  margin-top: 2rpx;
  font-size: 17rpx;
  color: #8c837a;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.add {
  width: 44rpx;
  height: 44rpx;
  flex-shrink: 0;
  border-radius: 50%;
  background: #ff7a59;
  color: #fff;
  text-align: center;
  line-height: 42rpx;
  font-size: 32rpx;
  font-weight: 600;
}
</style>

<template>
  <view class="cart-page">
    <view v-if="!logged" class="empty">
      <text class="emoji">🔐</text>
      <text>登录后查看购物车</text>
      <button class="btn-primary login-btn" @tap="goLogin">去登录</button>
    </view>

    <view v-else-if="!items.length" class="empty">
      <text class="emoji">🛒</text>
      <text>购物车还是空的</text>
      <button class="btn-primary login-btn" @tap="goShopping">去逛逛</button>
    </view>

    <template v-else>
      <view class="list">
        <view v-for="item in items" :key="item.id" class="cart-item">
          <view class="check" :class="{ checked: item.checked === 1 }" @tap="toggle(item)">
            <text v-if="item.checked === 1">✓</text>
          </view>
          <image class="thumb" :src="asset(item.productImage)" mode="aspectFill" />
          <view class="info">
            <text class="name">{{ item.productName }}</text>
            <text class="sku">{{ item.skuName || '默认规格' }}</text>
            <text class="seller">{{ item.storeName || '宠爱之家平台自营' }}</text>
            <view class="line">
              <text class="price">¥{{ money(item.price) }}</text>
              <view class="stepper">
                <text @tap="changeQty(item, -1)">−</text>
                <text class="qty">{{ item.quantity }}</text>
                <text @tap="changeQty(item, 1)">+</text>
              </view>
            </view>
          </view>
          <text class="remove" @tap="remove(item)">×</text>
        </view>
      </view>

      <view class="summary">
        <view class="seller-row">
          <text>配送商家</text>
          <text :class="{ warning: hasMixedStores }">
            {{ hasMixedStores ? '所选商品来自多个商家' : (selectedStoreName || '选择商品后显示') }}
          </text>
        </view>
        <view class="summary-row">
          <text>已选 {{ selectedCount }} 件</text>
          <text class="total">合计 <text class="amount">¥{{ money(total) }}</text></text>
        </view>
        <view class="summary-row tip">
          <text>{{ total >= 99 ? '已满足包邮条件' : `再买 ¥${money(99 - total)} 包邮` }}</text>
        </view>
        <view class="checkout-btn" :class="{ disabled: hasMixedStores || !selectedCount }" @tap="checkout">去结算（{{ selectedCount }}）</view>
      </view>
      <view class="bottom-space"></view>
    </template>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { api, isLoggedIn } from '../../common/request'
import { asset } from '../../common/config'
import { money } from '../../common/format'

const items = ref([])
const logged = ref(false)

const selected = computed(() => items.value.filter((i) => i.checked === 1 && i.productStatus === 1))
const selectedStoreIds = computed(() => [...new Set(selected.value.map((item) => item.storeId ?? 'platform'))])
const hasMixedStores = computed(() => selectedStoreIds.value.length > 1)
const selectedStoreName = computed(() => {
  if (!selected.value.length || hasMixedStores.value) return ''
  const item = selected.value[0]
  return item.storeId == null ? '宠爱之家平台自营' : item.storeName || '指定门店'
})
const selectedCount = computed(() => selected.value.reduce((sum, i) => sum + i.quantity, 0))
const total = computed(() => selected.value.reduce((sum, i) => sum + Number(i.price) * i.quantity, 0))

async function load() {
  logged.value = isLoggedIn()
  if (!logged.value) return
  items.value = await api.cart()
}

async function toggle(item) {
  item.checked = item.checked === 1 ? 0 : 1
  await api.cartUpdate(item.id, { checked: item.checked })
}

async function changeQty(item, delta) {
  const next = item.quantity + delta
  if (next < 1) return
  if (next > item.stock) {
    uni.showToast({ title: '库存不足', icon: 'none' })
    return
  }
  item.quantity = next
  await api.cartUpdate(item.id, { quantity: next })
}

async function remove(item) {
  const res = await uni.showModal({ title: '移除商品', content: `确定移除「${item.productName}」吗？` })
  if (!res.confirm) return
  await api.cartRemove(item.id)
  load()
}

function checkout() {
  if (!selected.value.length) {
    uni.showToast({ title: '请选择商品', icon: 'none' })
    return
  }
  if (hasMixedStores.value) {
    uni.showToast({ title: '请先选择同一商家的商品结算', icon: 'none' })
    return
  }
  const ids = selected.value.map((i) => i.id).join(',')
  uni.navigateTo({ url: `/pages/checkout/checkout?cartItemIds=${ids}` })
}

function goLogin() {
  uni.navigateTo({ url: '/pages/login/login' })
}

function goShopping() {
  uni.switchTab({ url: '/pages/category/category' })
}

onShow(load)
</script>

<style scoped>
.cart-page {
  min-height: 100vh;
  background: #fbf7f1;
}

.login-btn {
  margin-top: 30rpx;
  width: 260rpx;
  height: 76rpx;
  line-height: 76rpx;
  font-size: 26rpx;
}

.list {
  padding: 24rpx;
}

.cart-item {
  position: relative;
  display: flex;
  align-items: center;
  padding: 22rpx;
  margin-bottom: 18rpx;
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid #ece3d7;
}

.check {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  border: 2rpx solid #d6c9bb;
  margin-right: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 22rpx;
  flex-shrink: 0;
}

.check.checked {
  background: #ff7a59;
  border-color: #ff7a59;
}

.thumb {
  width: 140rpx;
  height: 140rpx;
  border-radius: 18rpx;
  background: #f2e9dd;
  margin-right: 18rpx;
  flex-shrink: 0;
}

.info {
  flex: 1;
  min-width: 0;
}

.name {
  display: block;
  font-size: 26rpx;
  font-weight: 700;
  line-height: 1.4;
  padding-right: 20rpx;
}

.sku {
  display: inline-block;
  margin-top: 6rpx;
  padding: 2rpx 10rpx;
  background: #fbf7f1;
  border-radius: 6rpx;
  font-size: 18rpx;
  color: #8c837a;
}

.seller {
  display: block;
  margin-top: 5rpx;
  color: #43836f;
  font-size: 17rpx;
}

.line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12rpx;
}

.price {
  font-size: 30rpx;
  font-weight: 800;
  color: #ef5b37;
}

.stepper {
  display: flex;
  border: 1rpx solid #ece3d7;
  border-radius: 8rpx;
  overflow: hidden;
}

.stepper text {
  width: 48rpx;
  height: 44rpx;
  line-height: 44rpx;
  text-align: center;
  background: #faf6f0;
  font-size: 24rpx;
}

.stepper .qty {
  width: 56rpx;
  background: #fff;
  font-size: 22rpx;
}

.remove {
  position: absolute;
  right: 18rpx;
  top: 12rpx;
  color: #c4b8ab;
  font-size: 34rpx;
  padding: 6rpx;
}

.summary {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 18rpx 24rpx calc(18rpx + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1rpx solid #ece3d7;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  font-size: 22rpx;
  color: #8c837a;
}

.seller-row {
  display: flex;
  flex-direction: column;
  gap: 5rpx;
  margin-bottom: 10rpx;
  padding: 10rpx 12rpx;
  border-radius: 10rpx;
  background: #eaf5ef;
  color: #8c837a;
  font-size: 18rpx;
}

.seller-row text:last-child {
  color: #287c68;
  font-weight: 700;
}

.seller-row text.warning {
  color: #c95536;
}

.summary-row .total {
  font-size: 22rpx;
  color: #5d554d;
}

.amount {
  font-size: 34rpx;
  font-weight: 900;
  color: #ef5b37;
}

.summary-row.tip {
  margin-top: 2rpx;
  font-size: 18rpx;
  color: #2f9e8f;
}

.checkout-btn {
  margin-top: 12rpx;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #ff8d6d, #ef5b37);
  color: #fff;
  font-size: 28rpx;
  font-weight: 700;
}

.checkout-btn.disabled {
  opacity: 0.45;
}

.bottom-space {
  height: 200rpx;
}
</style>

<template>
  <view class="checkout-page">
    <view class="address card" @tap="showAddress = !showAddress">
      <view v-if="address">
        <view class="addr-top">
          <text class="receiver">{{ address.receiver }}</text>
          <text class="phone">{{ address.phone }}</text>
          <text v-if="address.isDefault === 1" class="default">默认</text>
        </view>
        <text class="addr-text">{{ address.province }}{{ address.city }}{{ address.district }}{{ address.detail }}</text>
      </view>
      <view v-else class="no-addr">+ 添加收货地址</view>
      <text class="arrow">›</text>
    </view>

    <view v-if="showAddress" class="address-list card">
      <view
        v-for="item in addresses"
        :key="item.id"
        class="address-option"
        :class="{ active: item.id === selectedAddressId }"
        @tap="selectAddress(item)"
      >
        <text>{{ item.receiver }} {{ item.phone }}</text>
        <text class="addr-text">{{ item.province }}{{ item.city }}{{ item.district }}{{ item.detail }}</text>
      </view>
      <view class="add-form">
        <input v-model="newAddress.receiver" placeholder="收货人" />
        <input v-model="newAddress.phone" type="number" maxlength="11" placeholder="手机号" />
        <input v-model="newAddress.detail" placeholder="详细地址（省市区+门牌号）" />
        <button class="btn-primary small" @tap="addAddress">保存地址</button>
      </view>
    </view>

    <view class="card block">
      <text class="block-title">商品清单</text>
      <view class="seller-line" :class="{ warning: hasMixedStores }">
        <text>配送商家</text>
        <text class="seller-name">
          {{ hasMixedStores ? '所选商品来自多个商家，请返回购物车分开结算' : (sellerName || '选择商品后显示') }}
        </text>
      </view>
      <view v-for="item in items" :key="item.id || item.productId" class="item">
        <image :src="asset(item.productImage)" mode="aspectFill" />
        <view class="item-info">
          <text class="item-name">{{ item.productName }}</text>
          <text class="item-sku">{{ item.skuName }}</text>
        </view>
        <view class="item-price">
          <text>¥{{ money(item.price) }}</text>
          <text class="qty">×{{ item.quantity }}</text>
        </view>
      </view>
    </view>

    <view class="card block">
      <text class="block-title">优惠券</text>
      <view v-if="!coupons.length" class="muted">暂无可用优惠券</view>
      <view v-else class="coupon-list">
        <view
          v-for="coupon in coupons"
          :key="coupon.id"
          class="coupon"
          :class="{ active: selectedCouponId === coupon.id, disabled: Number(coupon.threshold) > totalAmount }"
          @tap="toggleCoupon(coupon)"
        >
          <text v-if="coupon.type === 2" class="coupon-amount">{{ Math.round(Number(coupon.discount) * 10) }}折</text>
          <text v-else class="coupon-amount">¥{{ Number(coupon.discount).toFixed(0) }}</text>
          <text class="coupon-name">{{ coupon.name }}</text>
        </view>
      </view>
    </view>

    <view class="card block">
      <view class="points-row">
        <view>
          <text class="block-title">积分抵扣</text>
          <text class="muted">可用 {{ user.points || 0 }} 积分，最多抵扣 30%</text>
        </view>
        <switch :checked="usePoints" color="#ff7a59" @change="togglePoints" />
      </view>
    </view>

    <view class="card block">
      <text class="block-title">订单备注</text>
      <textarea v-model="remark" class="remark" placeholder="选填：口味偏好、送达时间等" maxlength="200" />
    </view>

    <view class="bottom-space"></view>

    <view class="bottom-bar">
      <view class="amount-box">
        <text>应付</text>
        <text class="pay-amount">¥{{ money(payAmount) }}</text>
      </view>
      <view class="submit" :class="{ disabled: hasMixedStores || submitting }" @tap="submit">提交订单</view>
    </view>
  </view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { api } from '../../common/request'
import { asset } from '../../common/config'
import { money } from '../../common/format'

const items = ref([])
const addresses = ref([])
const coupons = ref([])
const selectedAddressId = ref(null)
const selectedCouponId = ref(null)
const usePoints = ref(false)
const remark = ref('')
const showAddress = ref(false)
const user = ref({})
const submitting = ref(false)
const newAddress = reactive({ receiver: '', phone: '', province: '上海市', city: '上海市', district: '静安区', detail: '', isDefault: 1 })

const address = computed(() => addresses.value.find((a) => a.id === selectedAddressId.value))
const totalAmount = computed(() => items.value.reduce((sum, i) => sum + Number(i.price) * i.quantity, 0))
const storeKeys = computed(() => [...new Set(items.value.map((item) => item.storeId ?? 'platform'))])
const hasMixedStores = computed(() => storeKeys.value.length > 1)
const sellerName = computed(() => {
  if (!items.value.length || hasMixedStores.value) return ''
  const item = items.value[0]
  return item.storeId == null ? '宠爱之家平台自营' : item.storeName || '指定门店'
})
const freight = computed(() => (totalAmount.value >= 99 ? 0 : 10))
const selectedCoupon = computed(() => coupons.value.find((c) => c.id === selectedCouponId.value))
const discount = computed(() => {
  if (!selectedCoupon.value) return 0
  const couponDiscount = Number(selectedCoupon.value.discount)
  const amount = selectedCoupon.value.type === 2
    ? totalAmount.value * (1 - couponDiscount)
    : couponDiscount
  return Math.min(amount, totalAmount.value)
})
const maxPoints = computed(() => Math.floor(totalAmount.value * 0.3 * 100))
const pointsUsed = computed(() => (usePoints.value ? Math.min(user.value.points || 0, maxPoints.value) : 0))
const pointsAmount = computed(() => pointsUsed.value / 100)
const payAmount = computed(() => Math.max(0.01, totalAmount.value - discount.value - pointsAmount.value + freight.value))

onLoad(async (options) => {
  const [addressList, couponList, me] = await Promise.all([api.addresses(), api.coupons(), api.me()])
  addresses.value = addressList
  coupons.value = couponList.filter((c) => c.status === 0)
  user.value = me
  const def = addressList.find((a) => a.isDefault === 1) || addressList[0]
  selectedAddressId.value = def?.id || null

  if (options.cartItemIds) {
    const ids = String(options.cartItemIds).split(',').map(Number)
    const cart = await api.cart()
    items.value = cart.filter((i) => ids.includes(i.id))
  } else if (options.productId) {
    const product = await api.product(options.productId)
    const sku = (product.skus || []).find((s) => String(s.id) === String(options.skuId))
    items.value = [{
      productId: product.id,
      skuId: sku?.id,
       productName: product.name,
       productImage: product.mainImage,
       storeId: product.storeId,
       storeName: product.storeName,
       skuName: sku?.skuName || '默认规格',
      price: sku?.price || product.price,
      quantity: Number(options.quantity || 1)
    }]
  }
})

function selectAddress(item) {
  selectedAddressId.value = item.id
  showAddress.value = false
}

function toggleCoupon(coupon) {
  if (Number(coupon.threshold) > totalAmount.value) {
    uni.showToast({ title: '未达到使用门槛', icon: 'none' })
    return
  }
  selectedCouponId.value = selectedCouponId.value === coupon.id ? null : coupon.id
}

function togglePoints(e) {
  usePoints.value = e.detail.value
}

async function addAddress() {
  if (!newAddress.receiver || !newAddress.phone || !newAddress.detail) {
    uni.showToast({ title: '请填写完整地址', icon: 'none' })
    return
  }
  const created = await api.createAddress(newAddress)
  addresses.value = await api.addresses()
  selectedAddressId.value = created.id
  showAddress.value = false
  uni.showToast({ title: '地址已保存', icon: 'success' })
}

async function submit() {
  if (submitting.value) return
  if (hasMixedStores.value) {
    uni.showToast({ title: '请返回购物车选择同一商家的商品', icon: 'none' })
    return
  }
  if (!selectedAddressId.value) {
    uni.showToast({ title: '请添加收货地址', icon: 'none' })
    showAddress.value = true
    return
  }
  submitting.value = true
  try {
    const payload = {
      addressId: selectedAddressId.value,
      couponId: selectedCouponId.value || undefined,
      pointsUsed: pointsUsed.value,
      remark: remark.value
    }
    if (items.value[0].id) {
      payload.cartItemIds = items.value.map((i) => i.id)
    } else {
      payload.productId = items.value[0].productId
      payload.skuId = items.value[0].skuId
      payload.quantity = items.value[0].quantity
    }
    const order = await api.submitOrder(payload)
    const res = await uni.showModal({
      title: '收银台',
      content: `应付 ¥${money(order.payAmount)}，演示环境将模拟支付成功。`,
      confirmText: '确认支付',
      cancelText: '稍后支付'
    })
    if (res.confirm) {
      await api.pay(order.id, { payType: 1 })
      uni.showToast({ title: '支付成功', icon: 'success' })
    }
    setTimeout(() => {
      uni.redirectTo({ url: '/pages/order/list' })
    }, 700)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.checkout-page {
  min-height: 100vh;
  background: #fbf7f1;
  padding: 24rpx;
}

.card {
  margin-bottom: 18rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid #ece3d7;
}

.address {
  position: relative;
}

.addr-top {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.receiver {
  font-size: 28rpx;
  font-weight: 700;
}

.phone {
  font-size: 22rpx;
  color: #8c837a;
}

.default {
  padding: 2rpx 10rpx;
  border-radius: 6rpx;
  background: #ffe9e1;
  color: #ef5b37;
  font-size: 18rpx;
}

.addr-text {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  color: #5d554d;
  line-height: 1.5;
}

.no-addr {
  font-size: 24rpx;
  color: #ef5b37;
}

.arrow {
  position: absolute;
  right: 24rpx;
  top: 24rpx;
  color: #c4b8ab;
  font-size: 34rpx;
}

.address-list {
  padding: 18rpx;
}

.address-option {
  padding: 18rpx;
  border-radius: 16rpx;
  border: 1rpx solid #ece3d7;
  margin-bottom: 12rpx;
}

.address-option.active {
  border-color: #ff7a59;
  background: #fff8f4;
}

.address-option text {
  display: block;
  font-size: 22rpx;
}

.add-form {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  padding: 12rpx;
}

.add-form input {
  height: 68rpx;
  padding: 0 18rpx;
  background: #fbf7f1;
  border-radius: 10rpx;
  font-size: 22rpx;
}

.small {
  height: 68rpx;
  line-height: 68rpx;
  font-size: 24rpx;
}

.block-title {
  display: block;
  font-size: 26rpx;
  font-weight: 700;
  margin-bottom: 14rpx;
}

.seller-line {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  margin-bottom: 14rpx;
  padding: 12rpx;
  border-radius: 12rpx;
  background: #eaf5ef;
  color: #8c837a;
  font-size: 19rpx;
}

.seller-name {
  color: #287c68;
  font-size: 21rpx;
  font-weight: 700;
}

.seller-line.warning {
  background: #fff1e9;
}

.seller-line.warning .seller-name {
  color: #c95536;
}

.item {
  display: flex;
  align-items: center;
  padding: 12rpx 0;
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
}

.item-sku {
  display: block;
  margin-top: 4rpx;
  font-size: 18rpx;
  color: #8c837a;
}

.item-price {
  text-align: right;
  font-size: 24rpx;
  font-weight: 700;
  color: #ef5b37;
}

.item-price .qty {
  display: block;
  font-size: 18rpx;
  color: #8c837a;
  font-weight: 400;
}

.muted {
  font-size: 20rpx;
  color: #8c837a;
}

.coupon-list {
  display: flex;
  gap: 12rpx;
  flex-wrap: wrap;
}

.coupon {
  width: calc(50% - 6rpx);
  padding: 16rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 14rpx;
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.coupon.active {
  border-color: #ff7a59;
  background: #fff8f4;
}

.coupon.disabled {
  opacity: 0.45;
}

.coupon-amount {
  font-size: 32rpx;
  font-weight: 900;
  color: #ef5b37;
}

.coupon-name {
  font-size: 20rpx;
  color: #5d554d;
}

.points-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.points-row .block-title {
  margin-bottom: 2rpx;
}

.remark {
  width: 100%;
  height: 120rpx;
  padding: 16rpx;
  background: #fbf7f1;
  border-radius: 12rpx;
  font-size: 22rpx;
}

.bottom-space {
  height: 160rpx;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1rpx solid #ece3d7;
}

.amount-box {
  flex: 1;
  font-size: 22rpx;
  color: #8c837a;
}

.pay-amount {
  font-size: 40rpx;
  font-weight: 900;
  color: #ef5b37;
  margin-left: 8rpx;
}

.submit {
  width: 260rpx;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #ff8d6d, #ef5b37);
  color: #fff;
  font-size: 28rpx;
  font-weight: 700;
}

.submit.disabled {
  opacity: 0.45;
}
</style>

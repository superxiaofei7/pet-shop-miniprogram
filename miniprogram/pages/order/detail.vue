<template>
  <view v-if="order.id" class="detail-page">
    <view class="status-card">
      <text class="status-title">{{ order.statusText }}</text>
      <text class="status-desc">{{ statusDesc }}</text>
      <view v-if="order.status === 1 || order.status === 3" class="status-actions">
        <view v-if="order.status === 1" class="btn primary" @tap="pay">立即支付</view>
        <view v-if="order.status === 3" class="btn primary" @tap="confirm">确认收货</view>
      </view>
    </view>

    <view v-if="shipment" class="card block">
      <text class="block-title">物流信息</text>
      <view class="logistics-head">{{ shipment.company }} · {{ shipment.trackingNo }}</view>
      <view class="timeline">
        <view v-for="(trace, index) in traces" :key="index" class="trace" :class="{ first: index === 0 }">
          <view class="dot"></view>
          <view>
            <text>{{ trace.desc }}</text>
            <text class="time">{{ trace.time }}</text>
          </view>
        </view>
      </view>
    </view>

    <view class="card block">
      <text class="block-title">收货信息</text>
      <view class="receiver">
        <text class="name">{{ order.receiverName }}</text>
        <text class="phone">{{ order.receiverPhone }}</text>
      </view>
      <text class="addr">{{ order.receiverAddress }}</text>
    </view>

    <view class="card block seller-card">
      <text class="block-title">配送商家</text>
      <text>{{ order.storeName || '宠爱之家平台自营' }}</text>
      <text v-if="order.trackingNo" class="seller-tracking">
        {{ order.shipmentCompany }} · {{ order.trackingNo }}
      </text>
    </view>

    <view class="card block">
      <text class="block-title">商品清单</text>
      <view v-for="item in order.items" :key="item.id" class="item">
        <image :src="asset(item.productImage)" mode="aspectFill" />
        <view class="item-info">
          <text class="item-name">{{ item.productName }}</text>
          <text class="item-sku">{{ item.skuName }} ×{{ item.quantity }}</text>
        </view>
        <text class="item-total">¥{{ money(item.totalAmount) }}</text>
      </view>
    </view>

    <view class="card block">
      <text class="block-title">金额明细</text>
      <view class="row"><text>商品金额</text><text>¥{{ money(order.totalAmount) }}</text></view>
      <view class="row"><text>运费</text><text>¥{{ money(order.freight) }}</text></view>
      <view class="row"><text>优惠</text><text>-¥{{ money(order.discountAmount) }}</text></view>
      <view class="row"><text>积分抵扣</text><text>-¥{{ money(order.pointsAmount) }}</text></view>
      <view class="row total"><text>实付</text><text>¥{{ money(order.payAmount) }}</text></view>
    </view>

    <view class="card block">
      <text class="block-title">订单信息</text>
      <view class="row"><text>订单号</text><text>{{ order.orderNo }}</text></view>
      <view class="row"><text>下单时间</text><text>{{ order.createTime }}</text></view>
      <view class="row"><text>支付时间</text><text>{{ order.payTime || '—' }}</text></view>
      <view class="row"><text>备注</text><text>{{ order.remark || '—' }}</text></view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { api } from '../../common/request'
import { asset } from '../../common/config'
import { money } from '../../common/format'

const order = ref({})
const shipment = ref(null)
const orderId = ref(null)

const traces = computed(() => {
  if (!shipment.value || !shipment.value.traces) return []
  try {
    return JSON.parse(shipment.value.traces)
  } catch {
    return []
  }
})

const statusDesc = computed(() => {
  const map = {
    1: '请在 30 分钟内完成支付',
    2: '商家正在备货，预计 24 小时内发出',
    3: '包裹已发出，请留意物流信息',
    4: '已确认收货，期待你的评价',
    5: '订单已完成，感谢你的信任',
    6: '订单已取消，库存与优惠已释放'
  }
  return map[order.value.status] || ''
})

async function load() {
  order.value = await api.order(orderId.value)
  try {
    shipment.value = await api.logistics(orderId.value)
  } catch {
    shipment.value = null
  }
}

async function pay() {
  const res = await uni.showModal({ title: '收银台', content: `确认支付 ¥${money(order.value.payAmount)}？` })
  if (!res.confirm) return
  await api.pay(orderId.value, { payType: 1 })
  uni.showToast({ title: '支付成功', icon: 'success' })
  load()
}

async function confirm() {
  const res = await uni.showModal({ title: '确认收货', content: '确认已收到商品？' })
  if (!res.confirm) return
  await api.confirmOrder(orderId.value)
  uni.showToast({ title: '已确认收货', icon: 'success' })
  load()
}

onLoad((options) => {
  orderId.value = options.id
  load()
})
</script>

<style scoped>
.detail-page {
  min-height: 100vh;
  background: #fbf7f1;
  padding: 24rpx;
}

.status-card {
  padding: 36rpx 30rpx;
  border-radius: 28rpx;
  background: linear-gradient(135deg, #ff8d6d, #ef5b37);
  color: #fff;
  margin-bottom: 18rpx;
}

.status-title {
  display: block;
  font-size: 40rpx;
  font-weight: 800;
}

.status-desc {
  display: block;
  margin-top: 8rpx;
  font-size: 22rpx;
  opacity: 0.85;
}

.status-actions {
  margin-top: 20rpx;
}

.btn {
  display: inline-block;
  padding: 12rpx 32rpx;
  border-radius: 999rpx;
  font-size: 22rpx;
  font-weight: 600;
}

.btn.primary {
  background: #fff;
  color: #ef5b37;
}

.card {
  margin-bottom: 18rpx;
  padding: 24rpx;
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

.logistics-head {
  font-size: 22rpx;
  color: #5d554d;
  margin-bottom: 16rpx;
}

.trace {
  display: flex;
  gap: 14rpx;
  padding-bottom: 20rpx;
}

.dot {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: #d6c9bb;
  margin-top: 10rpx;
  flex-shrink: 0;
}

.trace.first .dot {
  background: #ff7a59;
  box-shadow: 0 0 0 6rpx rgba(255, 122, 89, 0.15);
}

.trace text {
  display: block;
  font-size: 22rpx;
  color: #5d554d;
  line-height: 1.5;
}

.trace .time {
  font-size: 18rpx;
  color: #b3a89c;
  margin-top: 2rpx;
}

.receiver {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.receiver .name {
  font-size: 26rpx;
  font-weight: 700;
}

.receiver .phone {
  font-size: 22rpx;
  color: #8c837a;
}

.addr {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #5d554d;
  line-height: 1.6;
}

.seller-card > text:last-child {
  display: block;
  color: #287c68;
  font-size: 22rpx;
  font-weight: 700;
}

.seller-card .seller-tracking {
  margin-top: 8rpx;
  color: #8c837a;
  font-size: 18rpx;
  font-weight: 400;
}

.item {
  display: flex;
  align-items: center;
  padding: 12rpx 0;
}

.item image {
  width: 96rpx;
  height: 96rpx;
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

.item-total {
  font-size: 24rpx;
  font-weight: 700;
  color: #ef5b37;
}

.row {
  display: flex;
  justify-content: space-between;
  font-size: 22rpx;
  color: #5d554d;
  padding: 7rpx 0;
}

.row.total {
  margin-top: 8rpx;
  padding-top: 12rpx;
  border-top: 1rpx dashed #ece3d7;
}

.row.total text:last-child {
  font-size: 32rpx;
  font-weight: 900;
  color: #ef5b37;
}
</style>

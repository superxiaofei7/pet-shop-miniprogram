<template>
  <view class="page">
    <view v-if="loading && !order.id" class="state">订单加载中…</view>
    <template v-else-if="order.id">
      <view class="panel order-summary">
        <view class="summary-head">
          <text class="order-no">{{ order.orderNo }}</text>
          <text class="status">{{ order.statusText || statusLabel(order.status) }}</text>
        </view>
        <text class="created">{{ order.createTime || '' }}</text>
        <view class="money-row">
          <text>商品总额</text>
          <text>¥{{ money(order.totalAmount) }}</text>
        </view>
        <view class="money-row">
          <text>运费</text>
          <text>¥{{ money(order.freight) }}</text>
        </view>
        <view class="money-row" v-if="Number(order.discountAmount) > 0">
          <text>优惠</text>
          <text>-¥{{ money(order.discountAmount) }}</text>
        </view>
        <view class="money-row pay-total">
          <text>实付金额</text>
          <text>¥{{ money(order.payAmount) }}</text>
        </view>
      </view>

      <view class="panel block">
        <text class="block-title">收货信息</text>
        <view class="info-row"><text>收货人</text><text>{{ order.receiverName }}</text></view>
        <view class="info-row"><text>联系电话</text><text>{{ order.receiverPhone }}</text></view>
        <view class="info-row address"><text>收货地址</text><text>{{ order.receiverAddress }}</text></view>
        <view v-if="order.remark" class="info-row address"><text>备注</text><text>{{ order.remark }}</text></view>
      </view>

      <view class="panel block">
        <text class="block-title">商品明细（{{ (order.items || []).length }}）</text>
        <view v-for="item in order.items || []" :key="item.id" class="item">
          <image :src="asset(item.productImage)" mode="aspectFill" />
          <view class="item-info">
            <text class="item-name">{{ item.productName }}</text>
            <text class="item-sku">{{ item.skuName || '默认规格' }} × {{ item.quantity }}</text>
          </view>
          <text class="item-price">¥{{ money(item.totalAmount) }}</text>
        </view>
      </view>

      <view v-if="order.status === 2" class="panel block ship-panel">
        <text class="block-title">填写发货信息</text>
        <view class="field">
          <text>快递公司</text>
          <input v-model.trim="shipForm.company" placeholder="例如：顺丰速运" />
        </view>
        <view class="field">
          <text>物流单号</text>
          <input v-model.trim="shipForm.trackingNo" placeholder="请输入物流单号" />
        </view>
        <button class="ship-button" :disabled="shipping" @tap="ship">
          {{ shipping ? '提交中…' : '确认发货' }}
        </button>
      </view>
      <view v-else class="panel notice">
        <text>{{ order.status === 1 ? '订单尚未支付，暂不能发货。' : '该订单当前状态无需发货操作。' }}</text>
      </view>
    </template>
    <view v-else class="state">未找到订单</view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { asset } from '../../common/config'
import { money } from '../../common/format'
import { merchantApi } from '../../common/merchant-request'

const order = ref({})
const loading = ref(false)
const shipping = ref(false)
const shipForm = reactive({ company: '顺丰速运', trackingNo: '' })
let orderId = ''

onLoad((options) => {
  orderId = options.id || ''
  if (!uni.getStorageSync('pet_admin_token')) {
    uni.redirectTo({ url: '/pages/merchant/login' })
    return
  }
  load()
})

async function load() {
  if (!orderId) return
  loading.value = true
  try {
    order.value = await merchantApi.order(orderId)
  } catch (error) {
    // 请求工具已显示错误信息。
  } finally {
    loading.value = false
  }
}

function statusLabel(status) {
  return ({
    1: '待支付',
    2: '待发货',
    3: '待收货',
    4: '待评价',
    5: '已完成',
    6: '已取消',
    7: '售后中'
  })[status] || '未知状态'
}

async function ship() {
  if (!shipForm.company || !shipForm.trackingNo) {
    uni.showToast({ title: '请填写快递公司和物流单号', icon: 'none' })
    return
  }
  if (shipping.value) return
  shipping.value = true
  try {
    await merchantApi.shipOrder(orderId, shipForm)
    uni.showToast({ title: '发货成功', icon: 'success' })
    await load()
  } catch (error) {
    // 请求工具已显示错误信息。
  } finally {
    shipping.value = false
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 22rpx 24rpx 44rpx;
  background: #fbf7f1;
}

.panel {
  margin-bottom: 16rpx;
  padding: 22rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 18rpx;
  background: #fff;
}

.state {
  padding: 100rpx 20rpx;
  color: #8c837a;
  text-align: center;
  font-size: 22rpx;
}

.summary-head {
  display: flex;
  justify-content: space-between;
  gap: 12rpx;
}

.order-no {
  color: #5d554d;
  font-size: 20rpx;
}

.status {
  color: #ef5b37;
  font-size: 21rpx;
  font-weight: 700;
}

.created {
  display: block;
  margin: 10rpx 0 18rpx;
  color: #a2958a;
  font-size: 18rpx;
}

.money-row,
.info-row {
  display: flex;
  justify-content: space-between;
  gap: 18rpx;
  padding: 8rpx 0;
  color: #776d63;
  font-size: 20rpx;
}

.pay-total {
  margin-top: 8rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #f1ebe4;
  color: #2b2622;
  font-weight: 700;
}

.pay-total text:last-child {
  color: #ef5b37;
  font-size: 25rpx;
}

.block-title {
  display: block;
  margin-bottom: 14rpx;
  color: #2b2622;
  font-size: 24rpx;
  font-weight: 800;
}

.info-row > text:first-child {
  flex: 0 0 100rpx;
  color: #9a8f83;
}

.info-row > text:last-child {
  flex: 1;
  text-align: right;
  word-break: break-all;
}

.info-row.address {
  align-items: flex-start;
}

.item {
  display: flex;
  align-items: center;
  gap: 14rpx;
  padding: 12rpx 0;
  border-top: 1rpx solid #f5f0ea;
}

.item image {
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
  color: #ef5b37;
  font-size: 20rpx;
}

.field {
  margin-bottom: 18rpx;
}

.field text {
  display: block;
  margin-bottom: 8rpx;
  color: #776d63;
  font-size: 20rpx;
}

.field input {
  height: 78rpx;
  padding: 0 18rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 12rpx;
  background: #fffdfa;
  font-size: 22rpx;
}

.ship-button {
  height: 82rpx;
  border: 0;
  border-radius: 999rpx;
  background: #ff7a59;
  color: #fff;
  font-size: 25rpx;
  font-weight: 700;
  line-height: 82rpx;
}

.ship-button[disabled] {
  opacity: 0.6;
}

.notice {
  color: #8c837a;
  font-size: 20rpx;
}
</style>

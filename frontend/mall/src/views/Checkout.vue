<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'
import { money } from '../utils/format'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const loading = ref(true)
const submitting = ref(false)
const paying = ref(false)
const items = ref<any[]>([])
const addresses = ref<any[]>([])
const coupons = ref<any[]>([])
const selectedAddressId = ref<number | null>(null)
const selectedCouponId = ref<number | null>(null)
const pointsUsed = ref(0)
const remark = ref('')
const addressDialog = ref(false)
const payDialog = ref(false)
const success = ref(false)
const createdOrder = ref<any>(null)
const payType = ref(1)
const addressForm = reactive({
  receiver: '',
  phone: '',
  province: '上海市',
  city: '上海市',
  district: '',
  detail: '',
  isDefault: 1
})

const cartItemIds = computed(() =>
  String(route.query.cartItemIds || '')
    .split(',')
    .filter(Boolean)
    .map(Number)
)

const totalAmount = computed(() =>
  items.value.reduce((sum, item) => sum + Number(item.price) * item.quantity, 0)
)
const freight = computed(() => (totalAmount.value >= 99 ? 0 : 10))
const orderStoreIds = computed(() => [...new Set(items.value.map((item) => item.storeId ?? 'platform'))])
const hasMixedStores = computed(() => orderStoreIds.value.length > 1)
const merchantName = computed(() => {
  if (hasMixedStores.value) return ''
  return items.value[0]?.storeId == null
    ? '宠爱之家平台自营'
    : items.value[0]?.storeName || '指定门店'
})

const selectedCoupon = computed(() => coupons.value.find((c) => c.id === selectedCouponId.value) || null)
const discount = computed(() => {
  if (!selectedCoupon.value) return 0
  const c = selectedCoupon.value
  if (c.type === 2) return totalAmount.value * (1 - Number(c.discount))
  return Math.min(Number(c.discount), totalAmount.value)
})
const maxPoints = computed(() =>
  Math.min(
    Math.floor(totalAmount.value * 0.3 * 100),
    Math.max(0, Number(userStore.user?.points || 0))
  )
)
const pointsAmount = computed(() => Math.floor(pointsUsed.value) / 100)
const payAmount = computed(() => Math.max(0.01, totalAmount.value - discount.value - pointsAmount.value + freight.value))
const selectedAddress = computed(() => addresses.value.find((a) => a.id === selectedAddressId.value))

const usableCoupons = computed(() => coupons.value.filter((c) => Number(c.threshold) <= totalAmount.value))

async function load() {
  loading.value = true
  try {
    const [addressList, couponList] = await Promise.all([
      api.addresses(),
      api.myCoupons(),
      userStore.fetchMe()
    ])
    addresses.value = addressList
    coupons.value = couponList.filter((c: any) => c.status === 0)
    const defaultAddress = addresses.value.find((a) => a.isDefault === 1) || addresses.value[0]
    selectedAddressId.value = defaultAddress?.id || null

    if (cartItemIds.value.length) {
      const cart = await api.cartList()
      items.value = cart.filter((item: any) => cartItemIds.value.includes(item.id))
    } else if (route.query.productId) {
      const product = await api.product(route.query.productId as string)
      const sku = product.skus?.find((s: any) => String(s.id) === String(route.query.skuId))
      items.value = [
        {
          id: null,
          productId: product.id,
          skuId: sku?.id,
          productName: product.name,
          productImage: product.mainImage,
          storeId: product.storeId,
          storeName: product.storeName,
          skuName: sku?.skuName || '默认规格',
          price: sku?.price || product.price,
          quantity: Number(route.query.quantity || 1),
          productStatus: 1
        }
      ]
    }
    if (!items.value.length) {
      ElMessage.warning('结算商品为空')
      router.replace('/cart')
    }
  } finally {
    loading.value = false
  }
}

function chooseCoupon(id: number | null) {
  selectedCouponId.value = selectedCouponId.value === id ? null : id
}

function openAddressDialog() {
  Object.assign(addressForm, {
    receiver: userStore.user?.nickname || '',
    phone: '',
    province: '上海市',
    city: '上海市',
    district: '',
    detail: '',
    isDefault: addresses.value.length === 0 ? 1 : 0
  })
  addressDialog.value = true
}

async function saveAddress() {
  if (!addressForm.receiver || !addressForm.phone || !addressForm.detail) {
    ElMessage.warning('请填写完整的收货信息')
    return
  }
  const address = await api.createAddress(addressForm)
  addressDialog.value = false
  ElMessage.success('地址已添加')
  addresses.value = await api.addresses()
  selectedAddressId.value = address.id
}

async function submit() {
  if (hasMixedStores.value) {
    ElMessage.warning('一次订单只能购买同一商家的商品，请返回购物车调整选择')
    return
  }
  if (!selectedAddressId.value) {
    ElMessage.warning('请先选择收货地址')
    openAddressDialog()
    return
  }
  submitting.value = true
  try {
    const payload: any = {
      addressId: selectedAddressId.value,
      couponId: selectedCouponId.value || undefined,
      pointsUsed: Math.floor(pointsUsed.value) || 0,
      remark: remark.value
    }
    if (cartItemIds.value.length) {
      payload.cartItemIds = cartItemIds.value
    } else {
      payload.productId = items.value[0].productId
      payload.skuId = items.value[0].skuId
      payload.quantity = items.value[0].quantity
    }
    createdOrder.value = await api.submitOrder(payload)
    cartStore.fetchCount()
    payDialog.value = true
  } finally {
    submitting.value = false
  }
}

async function pay() {
  paying.value = true
  try {
    await api.payOrder(createdOrder.value.id, { payType: payType.value })
    payDialog.value = false
    success.value = true
    ElMessage.success('支付成功')
  } finally {
    paying.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="checkout-page">
    <div v-if="!success" class="page-hero">
      <div class="container">
        <h1 class="page-title">确认订单</h1>
        <p class="page-subtitle">核对收货信息与优惠，提交后即可支付。</p>
      </div>
    </div>

    <div v-if="loading" class="container panel loading"><el-skeleton :rows="8" animated /></div>

    <div v-else-if="success" class="container success-wrap">
      <div class="panel success-card">
        <div class="success-icon">✓</div>
        <h2>支付成功</h2>
        <p>订单已进入待发货状态，我们会尽快为你安排发货。</p>
        <div class="success-amount">¥{{ money(createdOrder?.payAmount) }}</div>
        <div class="success-meta">
          <span>订单号：{{ createdOrder?.orderNo }}</span>
          <span>支付方式：{{ payType === 1 ? '微信支付（模拟）' : '支付宝（模拟）' }}</span>
        </div>
        <div class="success-actions">
          <button class="btn-primary" @click="router.push(`/orders/${createdOrder.id}`)">查看订单</button>
          <button class="btn-ghost" @click="router.push('/products')">继续逛逛</button>
        </div>
      </div>
    </div>

    <div v-else class="container checkout-layout">
      <div class="checkout-main">
        <section class="panel block">
          <div class="block-head">
            <h2><span class="step">1</span> 收货地址</h2>
            <button class="text-btn" @click="openAddressDialog">+ 新增地址</button>
          </div>
          <div v-if="!addresses.length" class="no-address" @click="openAddressDialog">
            <span>📍</span> 还没有收货地址，点击添加
          </div>
          <div v-else class="address-grid">
            <button
              v-for="address in addresses"
              :key="address.id"
              class="address-card"
              :class="{ active: selectedAddressId === address.id }"
              @click="selectedAddressId = address.id"
            >
              <div class="address-top">
                <strong>{{ address.receiver }}</strong>
                <span>{{ address.phone }}</span>
                <span v-if="address.isDefault === 1" class="default-tag">默认</span>
              </div>
              <p>{{ address.province }}{{ address.city }}{{ address.district }}{{ address.detail }}</p>
              <span class="address-check" v-if="selectedAddressId === address.id">✓</span>
            </button>
          </div>
        </section>

        <section class="panel block">
          <div class="block-head">
            <h2><span class="step">2</span> 商品清单</h2>
            <span class="block-sub">共 {{ items.length }} 种</span>
          </div>
          <div class="seller-banner" :class="{ warning: hasMixedStores }">
            <span>配送商家</span>
            <strong v-if="!hasMixedStores">{{ merchantName }}</strong>
            <strong v-else>所选商品来自多个商家，请返回购物车分开结算</strong>
          </div>
          <div class="order-items">
            <div v-for="item in items" :key="item.id || item.productId" class="order-item">
              <img :src="item.productImage" :alt="item.productName" />
              <div class="oi-info">
                <strong>{{ item.productName }}</strong>
                <span>{{ item.skuName }}</span>
              </div>
              <span class="oi-price">¥{{ money(item.price) }}</span>
              <span class="oi-qty">×{{ item.quantity }}</span>
              <span class="oi-total">¥{{ money(Number(item.price) * item.quantity) }}</span>
            </div>
          </div>
          <div class="remark-row">
            <span>订单备注</span>
            <el-input v-model="remark" placeholder="选填：口味偏好、送达时间等" maxlength="200" />
          </div>
        </section>

        <section class="panel block">
          <div class="block-head">
            <h2><span class="step">3</span> 优惠与积分</h2>
          </div>
          <div class="coupon-section">
            <div class="sub-title">优惠券</div>
            <div v-if="!usableCoupons.length" class="no-coupon">
              暂无可用优惠券，<router-link to="/coupons">去领券中心看看 →</router-link>
            </div>
            <div v-else class="coupon-list">
              <button
                v-for="coupon in usableCoupons"
                :key="coupon.id"
                class="coupon-card"
                :class="{ active: selectedCouponId === coupon.id }"
                @click="chooseCoupon(coupon.id)"
              >
                <div class="coupon-amount">
                  <template v-if="coupon.type === 2">{{ Math.round(Number(coupon.discount) * 10) }}折</template>
                  <template v-else><small>¥</small>{{ Number(coupon.discount).toFixed(0) }}</template>
                </div>
                <div class="coupon-info">
                  <strong>{{ coupon.name }}</strong>
                  <span>满 {{ money(coupon.threshold) }} 可用</span>
                </div>
                <span class="coupon-radio" :class="{ checked: selectedCouponId === coupon.id }"></span>
              </button>
            </div>
          </div>
          <div class="points-section">
            <div class="sub-title">积分抵扣 <small>可用 {{ userStore.user?.points || 0 }} 积分，最多抵扣 30%</small></div>
            <div class="points-row">
              <el-slider v-model="pointsUsed" :max="maxPoints" :step="10" :disabled="maxPoints === 0" />
              <span class="points-value">{{ pointsUsed }} 积分 = ¥{{ money(pointsAmount) }}</span>
            </div>
          </div>
        </section>
      </div>

      <aside class="panel summary">
        <h3>支付明细</h3>
        <div class="row"><span>商品金额</span><strong>¥{{ money(totalAmount) }}</strong></div>
        <div class="row"><span>运费</span><strong :class="{ green: freight === 0 }">{{ freight === 0 ? '免运费' : `¥${money(freight)}` }}</strong></div>
        <div class="row"><span>优惠券</span><strong class="coral">-¥{{ money(discount) }}</strong></div>
        <div class="row"><span>积分抵扣</span><strong class="coral">-¥{{ money(pointsAmount) }}</strong></div>
        <div class="divider"></div>
        <div class="total"><span>应付金额</span><strong><small>¥</small>{{ money(payAmount) }}</strong></div>
        <div class="address-preview" v-if="selectedAddress">
          <span>送至</span>
          <p>{{ selectedAddress.province }}{{ selectedAddress.city }}{{ selectedAddress.district }}{{ selectedAddress.detail }}</p>
        </div>
        <button class="btn-primary submit-btn" :disabled="submitting || hasMixedStores" @click="submit">
          {{ submitting ? '提交中…' : '提交订单' }}
        </button>
        <p class="agreement">提交即表示同意《用户协议》与《隐私政策》</p>
      </aside>
    </div>

    <el-dialog v-model="addressDialog" title="新增收货地址" width="480px">
      <el-form label-width="80px">
        <el-form-item label="收货人"><el-input v-model="addressForm.receiver" placeholder="请输入姓名" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="addressForm.phone" placeholder="请输入手机号" maxlength="11" /></el-form-item>
        <el-form-item label="所在地区">
          <div class="region-row">
            <el-input v-model="addressForm.province" placeholder="省" />
            <el-input v-model="addressForm.city" placeholder="市" />
            <el-input v-model="addressForm.district" placeholder="区" />
          </div>
        </el-form-item>
        <el-form-item label="详细地址"><el-input v-model="addressForm.detail" type="textarea" :rows="2" placeholder="街道、门牌号" /></el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="addressForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存并使用</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="payDialog" title="收银台" width="460px" :close-on-click-modal="false">
      <div class="pay-box">
        <p class="pay-label">应付金额</p>
        <div class="pay-amount">¥{{ money(payAmount) }}</div>
        <div class="pay-methods">
          <button class="pay-method" :class="{ active: payType === 1 }" @click="payType = 1">
            <span class="pay-icon wx">微</span>
            <div><strong>微信支付</strong><small>演示环境将模拟支付成功</small></div>
            <span class="radio" :class="{ checked: payType === 1 }"></span>
          </button>
          <button class="pay-method" :class="{ active: payType === 2 }" @click="payType = 2">
            <span class="pay-icon ali">支</span>
            <div><strong>支付宝</strong><small>演示环境将模拟支付成功</small></div>
            <span class="radio" :class="{ checked: payType === 2 }"></span>
          </button>
        </div>
        <p class="pay-tip">当前为演示环境，不会产生真实扣款。</p>
      </div>
      <template #footer>
        <el-button @click="payDialog = false; router.push(`/orders/${createdOrder.id}`)">稍后支付</el-button>
        <el-button type="primary" :loading="paying" @click="pay">确认支付</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.checkout-layout {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 24px;
  padding: 34px 0 40px;
  align-items: start;
}

.checkout-main {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.loading {
  padding: 30px;
  margin-top: 30px;
}

.block {
  padding: 24px;
}

.block-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
}

.block-head h2 {
  font-size: 16px;
  display: flex;
  align-items: center;
  gap: 9px;
}

.step {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: var(--ink);
  color: #fff;
  font-size: 12px;
  display: grid;
  place-items: center;
}

.block-sub {
  font-size: 12px;
  color: var(--ink-3);
}

.text-btn {
  border: 0;
  background: transparent;
  color: var(--coral-deep);
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}

.no-address {
  padding: 26px;
  border: 1px dashed #d9cabb;
  border-radius: 12px;
  text-align: center;
  color: var(--ink-3);
  cursor: pointer;
  font-size: 13px;
}

.address-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.address-card {
  position: relative;
  text-align: left;
  padding: 16px;
  border: 1px solid var(--line);
  border-radius: 14px;
  background: #fff;
  cursor: pointer;
  transition: all 0.2s;
}

.address-card.active {
  border-color: var(--coral);
  background: #fff8f4;
  box-shadow: 0 0 0 3px rgba(255, 122, 89, 0.1);
}

.address-top {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: var(--ink-3);
}

.address-top strong {
  font-size: 14px;
  color: var(--ink);
}

.default-tag {
  background: var(--coral-soft);
  color: var(--coral-deep);
  padding: 1px 6px;
  border-radius: 4px;
  font-size: 10px;
}

.address-card p {
  margin-top: 6px;
  font-size: 12px;
  color: var(--ink-2);
  line-height: 1.6;
}

.address-check {
  position: absolute;
  right: 12px;
  bottom: 12px;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: var(--coral);
  color: #fff;
  font-size: 11px;
  display: grid;
  place-items: center;
}

.order-items {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.seller-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  padding: 10px 12px;
  border-radius: 9px;
  background: #f3f8f4;
  color: #647a6d;
  font-size: 11px;
}

.seller-banner strong {
  color: #287c68;
  font-weight: 700;
}

.seller-banner.warning {
  background: #fff3ec;
  color: #b94a31;
}

.seller-banner.warning strong {
  color: #b94a31;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 14px;
}

.order-item img {
  width: 68px;
  height: 68px;
  border-radius: 10px;
  object-fit: cover;
  background: var(--sand);
}

.oi-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.oi-info strong {
  font-size: 13px;
}

.oi-info span {
  font-size: 11px;
  color: var(--ink-3);
}

.oi-price,
.oi-qty {
  width: 70px;
  text-align: right;
  font-size: 12px;
  color: var(--ink-3);
}

.oi-total {
  width: 84px;
  text-align: right;
  font-size: 13px;
  font-weight: 700;
  color: var(--coral-deep);
}

.remark-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 20px;
  padding-top: 18px;
  border-top: 1px dashed var(--line);
  font-size: 13px;
  color: var(--ink-2);
}

.remark-row > span {
  flex-shrink: 0;
}

.sub-title {
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 10px;
}

.sub-title small {
  font-weight: 400;
  color: var(--ink-3);
  margin-left: 6px;
}

.coupon-list {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.coupon-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: #fff;
  cursor: pointer;
  text-align: left;
}

.coupon-card.active {
  border-color: var(--coral);
  background: #fff8f4;
}

.coupon-amount {
  color: var(--coral-deep);
  font-size: 24px;
  font-weight: 900;
  min-width: 58px;
}

.coupon-amount small {
  font-size: 12px;
}

.coupon-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.coupon-info strong {
  font-size: 12px;
}

.coupon-info span {
  font-size: 10px;
  color: var(--ink-3);
}

.coupon-radio,
.radio {
  width: 18px;
  height: 18px;
  border: 1px solid #d6c9bb;
  border-radius: 50%;
  flex-shrink: 0;
}

.coupon-radio.checked,
.radio.checked {
  border: 5px solid var(--coral);
}

.no-coupon {
  font-size: 12px;
  color: var(--ink-3);
  padding: 12px;
  background: var(--cream);
  border-radius: 8px;
}

.no-coupon a {
  color: var(--coral-deep);
}

.points-section {
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px dashed var(--line);
}

.points-row {
  display: flex;
  align-items: center;
  gap: 20px;
}

.points-row .el-slider {
  flex: 1;
}

.points-value {
  font-size: 12px;
  color: var(--coral-deep);
  white-space: nowrap;
}

.summary {
  padding: 24px;
  position: sticky;
  top: 100px;
}

.summary h3 {
  font-size: 16px;
  margin-bottom: 14px;
}

.row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: var(--ink-2);
  padding: 7px 0;
}

.row .green {
  color: var(--teal);
}

.row .coral {
  color: var(--coral-deep);
}

.divider {
  height: 1px;
  background: var(--line);
  margin: 12px 0;
}

.total {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  font-size: 13px;
}

.total strong {
  font-size: 30px;
  font-weight: 900;
  color: var(--coral-deep);
  letter-spacing: -1px;
}

.total small {
  font-size: 15px;
}

.address-preview {
  margin-top: 14px;
  padding: 10px 12px;
  background: var(--cream);
  border-radius: 8px;
  font-size: 11px;
  color: var(--ink-3);
}

.address-preview span {
  color: var(--coral-deep);
  font-weight: 600;
}

.address-preview p {
  margin-top: 2px;
  line-height: 1.5;
}

.submit-btn {
  width: 100%;
  margin-top: 18px;
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.agreement {
  margin-top: 10px;
  font-size: 10px;
  color: var(--ink-3);
  text-align: center;
}

.region-row {
  display: flex;
  gap: 8px;
}

.region-row .el-input {
  flex: 1;
}

.pay-box {
  text-align: center;
}

.pay-label {
  font-size: 12px;
  color: var(--ink-3);
}

.pay-amount {
  font-size: 34px;
  font-weight: 900;
  color: var(--coral-deep);
  margin: 6px 0 20px;
}

.pay-methods {
  display: flex;
  flex-direction: column;
  gap: 10px;
  text-align: left;
}

.pay-method {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: #fff;
  cursor: pointer;
}

.pay-method.active {
  border-color: var(--coral);
  background: #fff8f4;
}

.pay-icon {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  display: grid;
  place-items: center;
  color: #fff;
  font-size: 12px;
  font-weight: 700;
}

.pay-icon.wx {
  background: #22b35e;
}

.pay-icon.ali {
  background: #1677ff;
}

.pay-method div {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.pay-method strong {
  font-size: 13px;
}

.pay-method small {
  font-size: 10px;
  color: var(--ink-3);
}

.pay-tip {
  margin-top: 14px;
  font-size: 11px;
  color: var(--ink-3);
}

.success-wrap {
  padding: 60px 0;
  display: flex;
  justify-content: center;
}

.success-card {
  width: min(560px, 100%);
  padding: 44px;
  text-align: center;
}

.success-icon {
  width: 62px;
  height: 62px;
  border-radius: 50%;
  background: var(--teal-soft);
  color: var(--teal);
  font-size: 30px;
  display: grid;
  place-items: center;
  margin: 0 auto 18px;
}

.success-card h2 {
  font-size: 26px;
}

.success-card > p {
  color: var(--ink-3);
  margin-top: 6px;
}

.success-amount {
  font-size: 40px;
  font-weight: 900;
  color: var(--coral-deep);
  margin: 20px 0 8px;
}

.success-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 12px;
  color: var(--ink-3);
}

.success-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-top: 26px;
}

@media (max-width: 900px) {
  .checkout-layout {
    grid-template-columns: 1fr;
  }

  .summary {
    position: static;
  }

  .address-grid,
  .coupon-list {
    grid-template-columns: 1fr;
  }
}
</style>

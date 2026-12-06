<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'
import { useCartStore } from '../stores/cart'
import { money } from '../utils/format'

const router = useRouter()
const cartStore = useCartStore()
const loading = ref(true)
const items = ref<any[]>([])

const validItems = computed(() => items.value.filter((i) => i.productStatus === 1))
const selectedItems = computed(() => validItems.value.filter((i) => i.checked === 1))
const selectedStoreIds = computed(() => [...new Set(selectedItems.value.map((item) => item.storeId ?? 'platform'))])
const hasMixedStores = computed(() => selectedStoreIds.value.length > 1)
const selectedStoreName = computed(() => {
  if (!selectedItems.value.length || hasMixedStores.value) return ''
  const item = selectedItems.value[0]
  return item.storeId == null ? '宠爱之家平台自营' : item.storeName || '指定门店'
})
const allChecked = computed(
  () => validItems.value.length > 0 && selectedItems.value.length === validItems.value.length
)
const totalAmount = computed(() =>
  selectedItems.value.reduce((sum, item) => sum + Number(item.price) * item.quantity, 0)
)
const totalCount = computed(() => selectedItems.value.reduce((sum, item) => sum + item.quantity, 0))
const freight = computed(() => (totalAmount.value >= 99 || totalAmount.value === 0 ? 0 : 10))

async function load() {
  loading.value = true
  try {
    items.value = await api.cartList()
    cartStore.count = items.value.length
  } finally {
    loading.value = false
  }
}

async function toggle(item: any) {
  item.checked = item.checked === 1 ? 0 : 1
  await api.cartUpdate(item.id, { checked: item.checked })
}

async function toggleAll() {
  const next = allChecked.value ? 0 : 1
  await api.cartCheckAll(!!next)
  items.value.forEach((item) => {
    if (item.productStatus === 1) item.checked = next
  })
}

async function changeQty(item: any, delta: number) {
  const next = item.quantity + delta
  if (next < 1) return
  if (next > item.stock) {
    ElMessage.warning('库存不足')
    return
  }
  item.quantity = next
  await api.cartUpdate(item.id, { quantity: next })
}

async function remove(item: any) {
  await ElMessageBox.confirm(`确定从购物车移除「${item.productName}」吗？`, '移除商品', {
    confirmButtonText: '移除',
    cancelButtonText: '再想想',
    type: 'warning'
  })
  await api.cartRemove(item.id)
  ElMessage.success('已移除')
  await load()
}

function checkout() {
  if (!selectedItems.value.length) {
    ElMessage.warning('请先选择要结算的商品')
    return
  }
  if (hasMixedStores.value) {
    ElMessage.warning('一次订单只能购买同一商家的商品，请选择同一商家的商品结算')
    return
  }
  const ids = selectedItems.value.map((item) => item.id).join(',')
  router.push({ path: '/checkout', query: { cartItemIds: ids } })
}

function goShopping() {
  router.push('/products')
}

onMounted(load)
</script>

<template>
  <div class="cart-page">
    <div class="page-hero">
      <div class="container">
        <h1 class="page-title">购物车</h1>
        <p class="page-subtitle">共 {{ items.length }} 件商品，为毛孩子再挑一点吧。</p>
      </div>
    </div>

    <div class="container cart-layout">
      <div class="cart-main">
        <div v-if="loading" class="panel loading"><el-skeleton :rows="5" animated /></div>

        <div v-else-if="!items.length" class="panel empty-state">
          <div class="emoji">🛒</div>
          <h2>购物车还是空的</h2>
          <p>去挑几件毛孩子喜欢的，或者让 AI 帮你推荐。</p>
          <div class="empty-actions">
            <button class="btn-primary" @click="goShopping">去逛逛</button>
            <button class="btn-ghost" @click="router.push('/ai')">问 AI 推荐</button>
          </div>
        </div>

        <template v-else>
          <div class="cart-toolbar panel">
            <label class="check" @click.prevent="toggleAll">
              <span class="checkbox" :class="{ checked: allChecked }">
                <el-icon v-if="allChecked"><Check /></el-icon>
              </span>
              全选
            </label>
            <span class="toolbar-info">已选 {{ selectedItems.length }} 种 / {{ totalCount }} 件</span>
            <button class="clear-btn" @click="goShopping">继续购物 →</button>
          </div>

          <div class="cart-list">
            <div
              v-for="item in items"
              :key="item.id"
              class="cart-item panel"
              :class="{ invalid: item.productStatus !== 1 }"
            >
              <button class="checkbox" :class="{ checked: item.checked === 1 }" @click="toggle(item)">
                <el-icon v-if="item.checked === 1"><Check /></el-icon>
              </button>

              <router-link :to="`/product/${item.productId}`" class="item-image">
                <img :src="item.productImage" :alt="item.productName" />
              </router-link>

              <div class="item-info">
                <router-link :to="`/product/${item.productId}`" class="item-name">
                  {{ item.productName }}
                </router-link>
                <span class="item-sku">{{ item.skuName || '默认规格' }}</span>
                <span class="item-seller">{{ item.storeName || '宠爱之家平台自营' }}</span>
                <span v-if="item.productStatus !== 1" class="invalid-tag">已下架</span>
                <span v-else-if="item.stock <= 10" class="stock-tag">仅剩 {{ item.stock }} 件</span>
              </div>

              <div class="item-price">
                <span>单价</span>
                <strong>¥{{ money(item.price) }}</strong>
              </div>

              <div class="stepper">
                <button @click="changeQty(item, -1)">−</button>
                <span>{{ item.quantity }}</span>
                <button @click="changeQty(item, 1)">+</button>
              </div>

              <div class="item-total">
                <span>小计</span>
                <strong>¥{{ money(Number(item.price) * item.quantity) }}</strong>
              </div>

              <button class="remove" title="移除" @click="remove(item)">
                <el-icon><Delete /></el-icon>
              </button>
            </div>
          </div>
        </template>
      </div>

      <aside class="summary panel">
        <h3>订单摘要</h3>
        <div class="seller-row">
          <span>配送商家</span>
          <strong v-if="!hasMixedStores">{{ selectedStoreName || '选择商品后显示' }}</strong>
          <strong v-else class="seller-warning">请选择同一商家的商品</strong>
        </div>
        <div class="summary-row">
          <span>商品金额</span>
          <strong>¥{{ money(totalAmount) }}</strong>
        </div>
        <div class="summary-row">
          <span>运费</span>
          <strong :class="{ free: freight === 0 }">{{ freight === 0 ? '免运费' : `¥${money(freight)}` }}</strong>
        </div>
        <div class="summary-row muted">
          <span>已优惠</span>
          <span>结算页可用券</span>
        </div>
        <div class="summary-divider"></div>
        <div class="summary-total">
          <span>合计</span>
          <strong><small>¥</small>{{ money(totalAmount + freight) }}</strong>
        </div>
        <p class="summary-tip">
          {{ totalAmount >= 99 ? '已满足包邮条件 🎉' : `再买 ¥${money(99 - totalAmount)} 即可包邮` }}
        </p>
        <button class="btn-primary checkout-btn" :disabled="!selectedItems.length || hasMixedStores" @click="checkout">
          去结算（{{ totalCount }}）
        </button>
        <div class="summary-assurance">
          <span>✓ 正品保障</span><span>✓ 7 天无理由</span><span>✓ 安全支付</span>
        </div>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.cart-layout {
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 24px;
  padding: 34px 0 40px;
  align-items: start;
}

.cart-main {
  min-width: 0;
}

.loading {
  padding: 30px;
}

.empty-state {
  padding: 70px 20px;
}

.empty-state h2 {
  font-size: 22px;
  margin: 8px 0 6px;
}

.empty-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-top: 22px;
}

.cart-toolbar {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 14px 20px;
  margin-bottom: 14px;
}

.check,
.checkbox {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 13px;
  color: var(--ink-2);
}

.checkbox {
  width: 22px;
  height: 22px;
  padding: 0;
  border: 1px solid #d6c9bb;
  border-radius: 6px;
  background: #fff;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.checkbox.checked {
  background: var(--coral);
  border-color: var(--coral);
}

.toolbar-info {
  font-size: 12px;
  color: var(--ink-3);
}

.clear-btn {
  margin-left: auto;
  border: 0;
  background: transparent;
  color: var(--coral-deep);
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}

.cart-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.cart-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 18px 20px;
}

.cart-item.invalid {
  opacity: 0.6;
}

.item-image {
  width: 92px;
  height: 92px;
  border-radius: 14px;
  overflow: hidden;
  background: var(--sand);
  flex-shrink: 0;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.item-name {
  font-size: 14px;
  font-weight: 700;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-name:hover {
  color: var(--coral-deep);
}

.item-sku {
  font-size: 11px;
  color: var(--ink-3);
  background: var(--cream);
  align-self: flex-start;
  padding: 2px 8px;
  border-radius: 5px;
}

.invalid-tag,
.stock-tag {
  align-self: flex-start;
  font-size: 10px;
  padding: 2px 7px;
  border-radius: 4px;
}

.invalid-tag {
  background: #f1f1f1;
  color: #999;
}

.stock-tag {
  background: #fff1e8;
  color: var(--coral-deep);
}

.item-price,
.item-total {
  width: 88px;
  display: flex;
  flex-direction: column;
  gap: 3px;
  font-size: 11px;
  color: var(--ink-3);
  text-align: right;
}

.item-price strong {
  font-size: 13px;
  color: var(--ink-2);
}

.item-total strong {
  font-size: 15px;
  color: var(--coral-deep);
}

.stepper {
  display: flex;
  align-items: center;
  border: 1px solid var(--line);
  border-radius: 8px;
  overflow: hidden;
}

.stepper button {
  width: 28px;
  height: 30px;
  border: 0;
  background: #faf6f0;
  cursor: pointer;
  color: var(--ink-2);
}

.stepper span {
  width: 36px;
  text-align: center;
  font-size: 12px;
  font-weight: 600;
}

.remove {
  border: 0;
  background: transparent;
  color: #b8ac9f;
  cursor: pointer;
  padding: 6px;
}

.remove:hover {
  color: var(--coral-deep);
}

.summary {
  padding: 24px;
  position: sticky;
  top: 100px;
}

.summary h3 {
  font-size: 16px;
  margin-bottom: 16px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: var(--ink-2);
  padding: 7px 0;
}

.seller-row {
  display: flex;
  flex-direction: column;
  gap: 5px;
  margin-bottom: 10px;
  padding: 10px 11px;
  border-radius: 9px;
  background: #f3f8f4;
  color: var(--ink-3);
  font-size: 10px;
}

.seller-row strong {
  color: #287c68;
  font-size: 11px;
}

.seller-row strong.seller-warning {
  color: #c95536;
}

.item-seller {
  display: block;
  margin-top: 3px;
  color: #8c837a;
  font-size: 10px;
}

.summary-row.muted {
  font-size: 11px;
  color: var(--ink-3);
}

.summary-row .free {
  color: var(--teal);
}

.summary-divider {
  height: 1px;
  background: var(--line);
  margin: 12px 0;
}

.summary-total {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  font-size: 13px;
}

.summary-total strong {
  color: var(--coral-deep);
  font-size: 30px;
  font-weight: 900;
  letter-spacing: -1px;
}

.summary-total small {
  font-size: 15px;
  margin-right: 2px;
}

.summary-tip {
  margin-top: 8px;
  font-size: 11px;
  color: var(--teal-deep);
  background: var(--teal-soft);
  padding: 6px 10px;
  border-radius: 6px;
  text-align: center;
}

.checkout-btn {
  width: 100%;
  margin-top: 18px;
}

.checkout-btn:disabled {
  opacity: 0.5;
  box-shadow: none;
  cursor: not-allowed;
}

.summary-assurance {
  display: flex;
  justify-content: space-between;
  margin-top: 14px;
  font-size: 10px;
  color: var(--ink-3);
}

@media (max-width: 900px) {
  .cart-layout {
    grid-template-columns: 1fr;
  }

  .summary {
    position: static;
  }
}

@media (max-width: 640px) {
  .cart-item {
    flex-wrap: wrap;
    gap: 10px;
  }

  .item-info {
    flex-basis: calc(100% - 130px);
  }

  .item-price {
    display: none;
  }

  .item-total {
    width: auto;
    margin-left: auto;
  }

  .cart-item .remove {
    position: absolute;
  }
}
</style>

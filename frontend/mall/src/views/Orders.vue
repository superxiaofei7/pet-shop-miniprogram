<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'
import { money, orderStatusMap } from '../utils/format'

const router = useRouter()
const loading = ref(true)
const orders = ref<any[]>([])
const total = ref(0)
const activeStatus = ref(0)
const page = ref(1)
const size = 5
const reviewDialog = ref(false)
const reviewOrder = ref<any>(null)
const reviewForm = ref({ rating: 5, content: '', anonymous: 0 })

const tabs = [
  { label: '全部订单', value: 0 },
  { label: '待支付', value: 1 },
  { label: '待发货', value: 2 },
  { label: '待收货', value: 3 },
  { label: '待评价', value: 4 },
  { label: '已完成', value: 5 }
]

async function load() {
  loading.value = true
  try {
    const data = await api.orders({ status: activeStatus.value || undefined, page: page.value, size })
    orders.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function chooseTab(value: number) {
  activeStatus.value = value
  page.value = 1
  load()
}

async function pay(order: any) {
  await ElMessageBox.confirm(`确认支付订单 ¥${money(order.payAmount)} 吗？（演示环境）`, '收银台', {
    confirmButtonText: '确认支付',
    cancelButtonText: '取消',
    type: 'info'
  })
  await api.payOrder(order.id, { payType: 1 })
  ElMessage.success('支付成功')
  load()
}

async function cancel(order: any) {
  await ElMessageBox.confirm('取消后库存与优惠将释放，确定取消吗？', '取消订单', {
    confirmButtonText: '确定取消',
    cancelButtonText: '再想想',
    type: 'warning'
  })
  await api.cancelOrder(order.id)
  ElMessage.success('订单已取消')
  load()
}

async function confirm(order: any) {
  await ElMessageBox.confirm('确认已经收到商品了吗？', '确认收货', {
    confirmButtonText: '确认收货',
    cancelButtonText: '还没收到'
  })
  await api.confirmOrder(order.id)
  ElMessage.success('已确认收货，快去评价吧')
  load()
}

function openReview(order: any) {
  reviewOrder.value = order
  reviewForm.value = { rating: 5, content: '', anonymous: 0 }
  reviewDialog.value = true
}

async function submitReview() {
  if (!reviewForm.value.content.trim()) {
    ElMessage.warning('写点评价内容吧')
    return
  }
  await api.reviewOrder(reviewOrder.value.id, {
    productId: reviewOrder.value.items?.[0]?.productId,
    ...reviewForm.value
  })
  reviewDialog.value = false
  ElMessage.success('评价成功，获得 20 积分')
  load()
}

onMounted(load)
</script>

<template>
  <div class="orders-page">
    <div class="page-hero">
      <div class="container">
        <h1 class="page-title">我的订单</h1>
        <p class="page-subtitle">查看订单进度、物流与售后。</p>
      </div>
    </div>

    <div class="container">
      <div class="tabs">
        <button
          v-for="tab in tabs"
          :key="tab.value"
          class="tab"
          :class="{ active: activeStatus === tab.value }"
          @click="chooseTab(tab.value)"
        >
          {{ tab.label }}
        </button>
      </div>

      <div v-if="loading" class="panel loading"><el-skeleton :rows="5" animated /></div>

      <div v-else-if="!orders.length" class="panel empty-state">
        <div class="emoji">📦</div>
        <h2>暂无相关订单</h2>
        <p>去挑点毛孩子喜欢的吧。</p>
        <button class="btn-primary" style="margin-top: 16px" @click="router.push('/products')">去逛逛</button>
      </div>

      <div v-else class="order-list">
        <article v-for="order in orders" :key="order.id" class="panel order-card">
          <header class="order-head">
            <div class="head-left">
              <span class="order-no">订单号 {{ order.orderNo }}</span>
              <span class="order-time">{{ order.createTime }}</span>
              <span class="order-seller">配送商家：{{ order.storeName || '宠爱之家平台自营' }}</span>
            </div>
            <span class="status" :class="`status-${order.status}`">{{ order.statusText || orderStatusMap[order.status] }}</span>
          </header>

          <div class="order-body" @click="router.push(`/orders/${order.id}`)">
            <div class="order-items">
              <div v-for="item in order.items" :key="item.id" class="order-item">
                <img :src="item.productImage" :alt="item.productName" />
                <div class="item-info">
                  <strong>{{ item.productName }}</strong>
                  <span>{{ item.skuName }} · ×{{ item.quantity }}</span>
                </div>
                <span class="item-price">¥{{ money(item.price) }}</span>
              </div>
            </div>
            <div class="order-total">
              <span>实付</span>
              <strong>¥{{ money(order.payAmount) }}</strong>
            </div>
          </div>

          <footer class="order-foot">
            <span class="foot-tip">
              <template v-if="order.status === 2">商家正在备货，预计 24 小时内发出</template>
              <template v-else-if="order.status === 3">包裹运输中，注意查收</template>
              <template v-else-if="order.status === 1">请尽快完成支付，超时订单将自动取消</template>
              <template v-else-if="order.status === 4">收货完成，晒单可得 20 积分</template>
              <template v-else>感谢你的信任，期待再次光临</template>
            </span>
            <div class="actions">
              <button class="ghost-btn" @click="router.push(`/orders/${order.id}`)">订单详情</button>
              <button v-if="order.status === 1" class="ghost-btn" @click="cancel(order)">取消订单</button>
              <button v-if="order.status === 1" class="primary-btn" @click="pay(order)">立即支付</button>
              <button v-if="order.status === 3" class="primary-btn" @click="confirm(order)">确认收货</button>
              <button v-if="order.status === 4" class="primary-btn" @click="openReview(order)">去评价</button>
            </div>
          </footer>
        </article>
      </div>

      <div v-if="total > size" class="pagination">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="size"
          :current-page="page"
          @current-change="(p: number) => { page = p; load() }"
        />
      </div>
    </div>

    <el-dialog v-model="reviewDialog" title="评价商品" width="480px">
      <div v-if="reviewOrder" class="review-form">
        <div class="review-product">
          <img :src="reviewOrder.items?.[0]?.productImage" alt="" />
          <span>{{ reviewOrder.items?.[0]?.productName }}</span>
        </div>
        <div class="rate-row">
          <span>满意度</span>
          <el-rate v-model="reviewForm.rating" show-text :texts="['很差', '较差', '一般', '满意', '超赞']" />
        </div>
        <el-input
          v-model="reviewForm.content"
          type="textarea"
          :rows="4"
          maxlength="500"
          show-word-limit
          placeholder="说说商品的使用感受，帮助更多宠物家长～"
        />
        <el-checkbox v-model="reviewForm.anonymous" :true-value="1" :false-value="0">匿名评价</el-checkbox>
      </div>
      <template #footer>
        <el-button @click="reviewDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReview">发布评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.tabs {
  display: flex;
  gap: 4px;
  padding: 5px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 14px;
  margin: 26px 0 20px;
  overflow-x: auto;
}

.tab {
  padding: 9px 20px;
  border: 0;
  border-radius: 10px;
  background: transparent;
  color: var(--ink-2);
  font-size: 13px;
  cursor: pointer;
  white-space: nowrap;
}

.tab.active {
  background: var(--ink);
  color: #fff;
  font-weight: 700;
}

.loading {
  padding: 30px;
}

.empty-state h2 {
  margin-top: 6px;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  overflow: hidden;
}

.order-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 22px;
  background: var(--cream);
  border-bottom: 1px solid var(--line);
}

.head-left {
  display: flex;
  gap: 18px;
  font-size: 12px;
  color: var(--ink-3);
  flex-wrap: wrap;
}

.order-no {
  color: var(--ink-2);
  font-weight: 600;
}

.order-seller {
  color: #43836f;
  font-size: 10px;
}

.status {
  font-size: 13px;
  font-weight: 700;
}

.status-1 {
  color: #d98a2b;
}

.status-2 {
  color: var(--coral-deep);
}

.status-3 {
  color: var(--teal);
}

.status-4 {
  color: #8a6bc9;
}

.status-5,
.status-6 {
  color: var(--ink-3);
}

.order-body {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 18px 22px;
  cursor: pointer;
}

.order-items {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.order-item img {
  width: 62px;
  height: 62px;
  border-radius: 10px;
  object-fit: cover;
  background: var(--sand);
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.item-info strong {
  font-size: 13px;
}

.item-info span {
  font-size: 11px;
  color: var(--ink-3);
}

.item-price {
  font-size: 12px;
  color: var(--ink-3);
}

.order-total {
  width: 130px;
  text-align: right;
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: 11px;
  color: var(--ink-3);
  flex-shrink: 0;
}

.order-total strong {
  font-size: 20px;
  color: var(--coral-deep);
  font-weight: 800;
}

.order-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 12px 22px;
  border-top: 1px dashed var(--line);
  flex-wrap: wrap;
}

.foot-tip {
  font-size: 11px;
  color: var(--ink-3);
}

.actions {
  display: flex;
  gap: 8px;
}

.ghost-btn,
.primary-btn {
  height: 32px;
  padding: 0 14px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}

.ghost-btn {
  border: 1px solid var(--line);
  background: #fff;
  color: var(--ink-2);
}

.ghost-btn:hover {
  border-color: var(--coral);
  color: var(--coral-deep);
}

.primary-btn {
  border: 1px solid var(--coral);
  background: var(--coral);
  color: #fff;
}

.pagination {
  display: flex;
  justify-content: center;
  margin: 30px 0;
}

.review-product {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: var(--cream);
  border-radius: 10px;
  font-size: 12px;
}

.review-product img {
  width: 46px;
  height: 46px;
  border-radius: 8px;
  object-fit: cover;
}

.rate-row {
  display: flex;
  align-items: center;
  gap: 14px;
  margin: 16px 0;
  font-size: 13px;
}

.review-form .el-checkbox {
  margin-top: 12px;
}

@media (max-width: 640px) {
  .order-body {
    flex-direction: column;
    align-items: stretch;
  }

  .order-total {
    width: auto;
    flex-direction: row;
    justify-content: space-between;
    align-items: baseline;
  }
}
</style>

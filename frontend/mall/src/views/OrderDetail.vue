<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'
import { money, orderStatusMap } from '../utils/format'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const order = ref<any>(null)
const shipment = ref<any>(null)
const logs = ref<any[]>([])
const reviewDialog = ref(false)
const reviewForm = reactive({ rating: 5, content: '', anonymous: 0 })

const steps = ['提交订单', '付款成功', '商家发货', '确认收货', '评价完成']
const activeStep = computed(() => {
  if (!order.value) return 0
  const map: Record<number, number> = { 1: 0, 2: 1, 3: 2, 4: 3, 5: 4, 6: 0, 7: 1 }
  return map[order.value.status] ?? 0
})

const traces = computed(() => {
  if (!shipment.value?.traces) return []
  try {
    return JSON.parse(shipment.value.traces)
  } catch {
    return []
  }
})

async function load() {
  loading.value = true
  try {
    order.value = await api.order(route.params.id)
    logs.value = await api.orderLogs(route.params.id)
    try {
      shipment.value = await api.logistics(route.params.id)
    } catch {
      shipment.value = null
    }
  } finally {
    loading.value = false
  }
}

async function pay() {
  await ElMessageBox.confirm(`确认支付 ¥${money(order.value.payAmount)}？`, '收银台', {
    confirmButtonText: '确认支付',
    cancelButtonText: '取消'
  })
  await api.payOrder(order.value.id, { payType: 1 })
  ElMessage.success('支付成功')
  load()
}

async function cancel() {
  await ElMessageBox.confirm('确定取消该订单吗？', '取消订单', {
    confirmButtonText: '确定取消',
    cancelButtonText: '再想想',
    type: 'warning'
  })
  await api.cancelOrder(order.value.id)
  ElMessage.success('订单已取消')
  load()
}

async function confirmReceive() {
  await ElMessageBox.confirm('确认已收到商品？', '确认收货', {
    confirmButtonText: '确认收货',
    cancelButtonText: '还没收到'
  })
  await api.confirmOrder(order.value.id)
  ElMessage.success('已确认收货')
  load()
}

function openReview() {
  reviewForm.rating = 5
  reviewForm.content = ''
  reviewForm.anonymous = 0
  reviewDialog.value = true
}

async function submitReview() {
  if (!reviewForm.content.trim()) {
    ElMessage.warning('写点评价内容吧')
    return
  }
  await api.reviewOrder(order.value.id, {
    productId: order.value.items?.[0]?.productId,
    ...reviewForm
  })
  reviewDialog.value = false
  ElMessage.success('评价成功，获得 20 积分')
  load()
}

onMounted(load)
watch(() => route.params.id, load)
</script>

<template>
  <div class="order-detail-page">
    <div class="page-hero">
      <div class="container">
        <div class="breadcrumb">
          <router-link to="/orders">我的订单</router-link><span>/</span><span>订单详情</span>
        </div>
        <h1 class="page-title">订单详情</h1>
      </div>
    </div>

    <div v-if="loading" class="container panel loading"><el-skeleton :rows="8" animated /></div>

    <div v-else-if="order" class="container detail-layout">
      <div class="main">
        <section class="panel status-card">
          <div class="status-banner">
            <div>
              <span class="status-kicker">ORDER STATUS</span>
              <h2>{{ order.statusText || orderStatusMap[order.status] }}</h2>
              <p>
                <template v-if="order.status === 1">请在 30 分钟内完成支付，超时订单将自动取消。</template>
                <template v-else-if="order.status === 2">支付成功，商家正在备货，预计 24 小时内发出。</template>
                <template v-else-if="order.status === 3">包裹已发出，请留意物流信息。</template>
                <template v-else-if="order.status === 4">已确认收货，期待你的评价。</template>
                <template v-else-if="order.status === 5">订单已完成，感谢你的信任。</template>
                <template v-else>订单已取消，库存与优惠已释放。</template>
              </p>
              <div class="seller-label">配送商家：{{ order.storeName || '宠爱之家平台自营' }}</div>
            </div>
            <div class="status-art">📦</div>
          </div>

          <el-steps v-if="order.status !== 6" :active="activeStep" finish-status="success" align-center class="steps">
            <el-step v-for="step in steps" :key="step" :title="step" />
          </el-steps>

          <div class="status-actions">
            <button v-if="order.status === 1" class="btn-primary" @click="pay">立即支付</button>
            <button v-if="order.status === 1" class="btn-ghost" @click="cancel">取消订单</button>
            <button v-if="order.status === 3" class="btn-primary" @click="confirmReceive">确认收货</button>
            <button v-if="order.status === 4" class="btn-primary" @click="openReview">去评价</button>
            <button class="btn-ghost" @click="router.push('/products')">继续购物</button>
          </div>
        </section>

        <section v-if="shipment" class="panel block">
          <div class="block-head">
            <h3>物流信息</h3>
            <span class="logistics-no">{{ shipment.company }} · {{ shipment.trackingNo }}</span>
          </div>
          <div class="timeline" v-if="traces.length">
            <div v-for="(trace, index) in traces" :key="index" class="timeline-item" :class="{ first: index === 0 }">
              <span class="dot"></span>
              <div>
                <p>{{ trace.desc }}</p>
                <span>{{ trace.time }}</span>
              </div>
            </div>
          </div>
          <div v-else class="empty-state" style="padding: 26px">暂无物流轨迹</div>
        </section>

        <section class="panel block">
          <div class="block-head"><h3>商品清单</h3><span class="subtle">共 {{ order.items?.length }} 种</span></div>
          <div class="items">
            <div v-for="item in order.items" :key="item.id" class="item">
              <img :src="item.productImage" :alt="item.productName" />
              <div class="item-info">
                <strong>{{ item.productName }}</strong>
                <span>{{ item.skuName }}</span>
              </div>
              <span class="price">¥{{ money(item.price) }}</span>
              <span class="qty">×{{ item.quantity }}</span>
              <span class="total">¥{{ money(item.totalAmount) }}</span>
            </div>
          </div>
        </section>

        <section class="panel block">
          <div class="block-head"><h3>订单日志</h3></div>
          <div class="logs">
            <div v-for="log in logs" :key="log.id" class="log-item">
              <span class="log-time">{{ log.createTime }}</span>
              <span class="log-action">{{ log.action }}</span>
              <span class="log-remark">{{ log.operator }} · {{ log.remark }}</span>
            </div>
          </div>
        </section>
      </div>

      <aside class="side">
        <section class="panel block">
          <h3>收货信息</h3>
          <div class="receiver">
            <strong>{{ order.receiverName }}</strong>
            <span>{{ order.receiverPhone }}</span>
          </div>
          <p class="address">{{ order.receiverAddress }}</p>
          <p v-if="order.remark" class="remark">备注：{{ order.remark }}</p>
        </section>

        <section class="panel block">
          <h3>金额明细</h3>
          <div class="row"><span>商品金额</span><strong>¥{{ money(order.totalAmount) }}</strong></div>
          <div class="row"><span>运费</span><strong>{{ Number(order.freight) === 0 ? '免运费' : `¥${money(order.freight)}` }}</strong></div>
          <div class="row"><span>优惠券</span><strong>-¥{{ money(order.discountAmount) }}</strong></div>
          <div class="row"><span>积分抵扣</span><strong>-¥{{ money(order.pointsAmount) }}</strong></div>
          <div class="divider"></div>
          <div class="row total"><span>实付金额</span><strong>¥{{ money(order.payAmount) }}</strong></div>
        </section>

        <section class="panel block">
          <h3>订单信息</h3>
          <div class="info-row"><span>订单编号</span><strong>{{ order.orderNo }}</strong></div>
          <div class="info-row"><span>下单时间</span><strong>{{ order.createTime }}</strong></div>
          <div v-if="order.payTime" class="info-row"><span>支付时间</span><strong>{{ order.payTime }}</strong></div>
          <div v-if="order.shipTime" class="info-row"><span>发货时间</span><strong>{{ order.shipTime }}</strong></div>
          <div class="info-row"><span>支付方式</span><strong>{{ order.payType === 2 ? '支付宝' : '微信支付' }}</strong></div>
        </section>
      </aside>
    </div>

    <el-dialog v-model="reviewDialog" title="评价商品" width="480px">
      <div class="review-form">
        <div class="rate-row">
          <span>满意度</span>
          <el-rate v-model="reviewForm.rating" show-text :texts="['很差', '较差', '一般', '满意', '超赞']" />
        </div>
        <el-input v-model="reviewForm.content" type="textarea" :rows="4" maxlength="500" show-word-limit placeholder="分享你的使用感受～" />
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
.breadcrumb {
  display: flex;
  gap: 8px;
  font-size: 12px;
  color: var(--ink-3);
  margin-bottom: 14px;
}

.breadcrumb a:hover {
  color: var(--coral);
}

.loading {
  margin-top: 24px;
  padding: 30px;
}

.detail-layout {
  display: grid;
  grid-template-columns: 1fr 330px;
  gap: 20px;
  padding: 28px 0 40px;
  align-items: start;
}

.main,
.side {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}

.status-card {
  padding: 26px;
}

.status-banner {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  padding: 22px;
  border-radius: 16px;
  background: linear-gradient(120deg, #fff4ee, #fffaf6);
  border: 1px solid #ffe3d5;
}

.status-kicker {
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 2px;
  color: var(--coral-deep);
}

.status-banner h2 {
  font-size: 26px;
  margin: 6px 0 4px;
  font-weight: 800;
}

.status-banner p {
  font-size: 12px;
  color: var(--ink-3);
}

.seller-label {
  margin-top: 9px;
  color: #287c68;
  font-size: 11px;
  font-weight: 700;
}

.status-art {
  font-size: 52px;
  line-height: 1;
  align-self: center;
}

.steps {
  margin: 26px 0 10px;
}

.status-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 14px;
  flex-wrap: wrap;
}

.status-actions .btn-primary,
.status-actions .btn-ghost {
  height: 38px;
  padding: 0 20px;
  font-size: 12px;
}

.block {
  padding: 22px;
}

.block-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.block-head h3 {
  font-size: 15px;
}

.subtle {
  font-size: 12px;
  color: var(--ink-3);
}

.logistics-no {
  font-size: 11px;
  color: var(--ink-3);
}

.timeline {
  padding-left: 4px;
}

.timeline-item {
  position: relative;
  display: flex;
  gap: 16px;
  padding: 0 0 18px 18px;
  border-left: 1px solid var(--line);
}

.timeline-item:last-child {
  border-left-color: transparent;
}

.timeline-item .dot {
  position: absolute;
  left: -4px;
  top: 4px;
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #d6c9bb;
}

.timeline-item.first .dot {
  background: var(--coral);
  box-shadow: 0 0 0 4px rgba(255, 122, 89, 0.16);
}

.timeline-item p {
  font-size: 13px;
  color: var(--ink-2);
}

.timeline-item.first p {
  color: var(--ink);
  font-weight: 600;
}

.timeline-item span {
  font-size: 11px;
  color: var(--ink-3);
}

.items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.item {
  display: flex;
  align-items: center;
  gap: 14px;
}

.item img {
  width: 64px;
  height: 64px;
  border-radius: 10px;
  object-fit: cover;
  background: var(--sand);
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.item-info strong {
  font-size: 13px;
}

.item-info span {
  font-size: 11px;
  color: var(--ink-3);
}

.item .price,
.item .qty {
  width: 74px;
  text-align: right;
  font-size: 12px;
  color: var(--ink-3);
}

.item .total {
  width: 84px;
  text-align: right;
  font-weight: 700;
  color: var(--coral-deep);
  font-size: 13px;
}

.logs {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.log-item {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: var(--ink-3);
  padding-bottom: 10px;
  border-bottom: 1px dashed var(--line);
}

.log-action {
  color: var(--ink-2);
  font-weight: 600;
  width: 90px;
}

.receiver {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 6px;
}

.receiver strong {
  font-size: 15px;
}

.receiver span {
  font-size: 12px;
  color: var(--ink-3);
}

.address {
  font-size: 12px;
  color: var(--ink-2);
  line-height: 1.7;
}

.remark {
  margin-top: 8px;
  font-size: 11px;
  color: var(--ink-3);
  background: var(--cream);
  padding: 6px 10px;
  border-radius: 6px;
}

.row {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  padding: 6px 0;
  color: var(--ink-2);
}

.row.total strong {
  font-size: 20px;
  color: var(--coral-deep);
  font-weight: 900;
}

.divider {
  height: 1px;
  background: var(--line);
  margin: 8px 0;
}

.info-row {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  font-size: 11px;
  color: var(--ink-3);
  padding: 5px 0;
}

.info-row strong {
  color: var(--ink-2);
  font-weight: 500;
  text-align: right;
  word-break: break-all;
}

.rate-row {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 16px;
  font-size: 13px;
}

.review-form .el-checkbox {
  margin-top: 12px;
}

@media (max-width: 900px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }

  .status-art {
    display: none;
  }
}
</style>

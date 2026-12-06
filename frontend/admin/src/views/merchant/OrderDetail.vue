<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { merchantApi } from '../../api/merchant'
import { money, orderStatusMap } from '../../utils/format'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const shipping = ref(false)
const order = ref<any>(null)
const form = reactive({ company: '顺丰速运', trackingNo: '' })

async function load() {
  loading.value = true
  try {
    order.value = await merchantApi.order(Number(route.params.id))
  } finally {
    loading.value = false
  }
}

async function ship() {
  if (!form.company.trim() || !form.trackingNo.trim()) {
    ElMessage.warning('请填写快递公司和物流单号')
    return
  }
  shipping.value = true
  try {
    await merchantApi.shipOrder(Number(route.params.id), form)
    ElMessage.success('订单已发货')
    await load()
  } finally {
    shipping.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="page" v-loading="loading">
    <div class="page-head">
      <div>
        <el-button link @click="router.push('/merchant/orders')">← 返回订单列表</el-button>
        <h2>订单详情</h2>
      </div>
      <el-tag v-if="order" :type="orderStatusMap[order.status]?.type || 'info'">
        {{ order.statusText || orderStatusMap[order.status]?.text }}
      </el-tag>
    </div>

    <template v-if="order">
      <div class="detail-grid">
        <div class="main-column">
          <section class="card">
            <div class="section-head">
              <h3>商品明细</h3>
              <span>{{ order.items?.length || 0 }} 种商品</span>
            </div>
            <div v-for="item in order.items || []" :key="item.id" class="order-item">
              <img :src="item.productImage" alt="" />
              <div class="item-info">
                <strong>{{ item.productName }}</strong>
                <small>{{ item.skuName || '默认规格' }} × {{ item.quantity }}</small>
              </div>
              <strong class="amount">¥{{ money(item.totalAmount) }}</strong>
            </div>
          </section>

          <section class="card">
            <h3 class="card-title">收货信息</h3>
            <dl class="info-list">
              <div><dt>收货人</dt><dd>{{ order.receiverName }}</dd></div>
              <div><dt>联系电话</dt><dd>{{ order.receiverPhone }}</dd></div>
              <div><dt>收货地址</dt><dd>{{ order.receiverAddress }}</dd></div>
              <div v-if="order.remark"><dt>订单备注</dt><dd>{{ order.remark }}</dd></div>
            </dl>
          </section>
        </div>

        <aside class="side-column">
          <section class="card">
            <h3 class="card-title">订单信息</h3>
            <dl class="info-list">
              <div><dt>订单号</dt><dd>{{ order.orderNo }}</dd></div>
              <div><dt>下单时间</dt><dd>{{ order.createTime }}</dd></div>
              <div><dt>商品金额</dt><dd>¥{{ money(order.totalAmount) }}</dd></div>
              <div><dt>运费</dt><dd>¥{{ money(order.freight) }}</dd></div>
              <div><dt>优惠</dt><dd>-¥{{ money(order.discountAmount) }}</dd></div>
              <div class="total"><dt>实付金额</dt><dd>¥{{ money(order.payAmount) }}</dd></div>
            </dl>
          </section>

          <section v-if="order.status === 2" class="card ship-card">
            <h3 class="card-title">确认发货</h3>
            <el-form label-position="top">
              <el-form-item label="快递公司">
                <el-input v-model="form.company" placeholder="如：顺丰速运" />
              </el-form-item>
              <el-form-item label="物流单号">
                <el-input v-model="form.trackingNo" placeholder="请输入物流单号" />
              </el-form-item>
            </el-form>
            <el-button type="primary" :loading="shipping" style="width: 100%" @click="ship">确认发货</el-button>
          </section>
          <section v-else class="card">
            <h3 class="card-title">物流信息</h3>
            <p class="muted">
              {{ order.trackingNo ? `${order.shipmentCompany || ''} ${order.trackingNo}` : '当前订单无需发货操作。' }}
            </p>
          </section>
        </aside>
      </div>
    </template>
  </div>
</template>

<style scoped>
.page-head { display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 16px; }
.page-head h2 { margin-top: 8px; color: #27322c; font-size: 19px; }
.detail-grid { display: grid; grid-template-columns: minmax(0, 1fr) 330px; gap: 15px; align-items: start; }
.main-column,.side-column { display: flex; flex-direction: column; gap: 14px; min-width: 0; }
.card { padding: 18px; border: 1px solid #e8ebe6; border-radius: 13px; background: #fff; }
.section-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.section-head h3,.card-title { color: #344139; font-size: 13px; }
.section-head span,.muted { color: #8c948d; font-size: 10px; }
.order-item { display: flex; align-items: center; gap: 11px; padding: 11px 0; border-top: 1px solid #f0f2ef; }
.order-item img { width: 48px; height: 48px; border-radius: 8px; object-fit: cover; background: #f2e9dd; }
.item-info { display: flex; flex: 1; flex-direction: column; gap: 5px; min-width: 0; }
.item-info strong { overflow: hidden; color: #344139; font-size: 11px; text-overflow: ellipsis; white-space: nowrap; }
.item-info small { color: #8c948d; font-size: 9px; }
.amount { color: #e85f3e; font-size: 11px; }
.card-title { margin-bottom: 13px; }
.info-list { display: flex; flex-direction: column; gap: 10px; margin: 0; }
.info-list div { display: flex; justify-content: space-between; gap: 14px; font-size: 10px; }
.info-list dt { flex: 0 0 65px; color: #8c948d; }
.info-list dd { margin: 0; color: #49564e; text-align: right; overflow-wrap: anywhere; }
.info-list .total { padding-top: 11px; border-top: 1px solid #edf0ec; font-weight: 700; }
.info-list .total dd { color: #e85f3e; font-size: 13px; }
.ship-card { border-color: #f3d9ce; }
@media (max-width: 900px) { .detail-grid { grid-template-columns: 1fr; } }
</style>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { money, orderStatusMap } from '../utils/format'

const loading = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const status = ref<number | null>(null)
const keyword = ref('')
const drawer = ref(false)
const detail = ref<any>(null)
const shipDialog = ref(false)
const shipForm = reactive({ company: '顺丰速运', trackingNo: '' })
const shipping = ref(false)
const currentOrder = ref<any>(null)

const tabs = [
  { label: '全部订单', value: null },
  { label: '待支付', value: 1 },
  { label: '待发货', value: 2 },
  { label: '待收货', value: 3 },
  { label: '待评价', value: 4 },
  { label: '已完成', value: 5 },
  { label: '已取消', value: 6 }
]

const companies = ['顺丰速运', '京东物流', '中通快递', '圆通速递', '韵达快递', 'EMS']

async function load() {
  loading.value = true
  try {
    const data = await api.orders({
      page: page.value,
      size: size.value,
      status: status.value ?? undefined,
      keyword: keyword.value || undefined
    })
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function chooseTab(value: number | null) {
  status.value = value
  page.value = 1
  load()
}

function search() {
  page.value = 1
  load()
}

async function openDetail(row: any) {
  detail.value = null
  drawer.value = true
  detail.value = await api.order(row.id)
}

function openShip(row: any) {
  currentOrder.value = row
  shipForm.company = '顺丰速运'
  shipForm.trackingNo = ''
  shipDialog.value = true
}

async function submitShip() {
  if (!shipForm.trackingNo) {
    ElMessage.warning('请填写快递单号')
    return
  }
  shipping.value = true
  try {
    await api.ship(currentOrder.value.id, shipForm)
    ElMessage.success('发货成功')
    shipDialog.value = false
    drawer.value = false
    await load()
  } finally {
    shipping.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1>订单管理</h1>
        <p>处理发货、查看订单详情与交易状态。</p>
      </div>
      <el-button :icon="'Refresh'" @click="load">刷新</el-button>
    </div>

    <div class="card">
      <div class="card-body">
        <div class="tab-row">
          <button
            v-for="tab in tabs"
            :key="String(tab.value)"
            class="tab"
            :class="{ active: status === tab.value }"
            @click="chooseTab(tab.value)"
          >
            {{ tab.label }}
          </button>
        </div>

        <div class="toolbar">
          <el-input v-model="keyword" placeholder="搜索订单号 / 收货人" clearable style="width: 240px" @keyup.enter="search">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-button type="primary" plain @click="search">查询</el-button>
          <div class="spacer"></div>
          <span class="muted">共 {{ total }} 笔订单</span>
        </div>

        <el-table v-loading="loading" :data="list" row-key="id">
          <el-table-column label="订单号" width="180">
            <template #default="{ row }">
              <strong style="font-size: 11px">{{ row.orderNo }}</strong>
              <div class="muted">{{ row.createTime }}</div>
            </template>
          </el-table-column>
          <el-table-column label="商品" min-width="240">
            <template #default="{ row }">
              <div class="order-products">
                <img v-for="item in row.items?.slice(0, 3)" :key="item.id" :src="item.productImage" alt="" />
                <span class="product-count">{{ row.items?.length }} 种</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="收货人" width="120">
            <template #default="{ row }">
              {{ row.receiverName }}
              <div class="muted">{{ row.receiverPhone }}</div>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="100">
            <template #default="{ row }">
              <strong style="color: #ec5a36">¥{{ money(row.payAmount) }}</strong>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="orderStatusMap[row.status]?.type || 'info'">
                {{ orderStatusMap[row.status]?.text || row.statusText }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openDetail(row)">详情</el-button>
              <el-button v-if="row.status === 2" link type="success" @click="openShip(row)">发货</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination">
          <el-pagination
            background
            layout="total, prev, pager, next"
            :total="total"
            :page-size="size"
            :current-page="page"
            @current-change="(p: number) => { page = p; load() }"
          />
        </div>
      </div>
    </div>

    <el-drawer v-model="drawer" title="订单详情" size="520px">
      <div v-if="detail" class="order-detail">
        <div class="detail-head">
          <div>
            <span class="muted">订单号</span>
            <strong>{{ detail.orderNo }}</strong>
          </div>
          <el-tag :type="orderStatusMap[detail.status]?.type || 'info'">{{ detail.statusText }}</el-tag>
        </div>

        <div class="detail-section">
          <h4>收货信息</h4>
          <p><strong>{{ detail.receiverName }}</strong> {{ detail.receiverPhone }}</p>
          <p class="muted">{{ detail.receiverAddress }}</p>
          <p v-if="detail.remark" class="remark">备注：{{ detail.remark }}</p>
        </div>

        <div class="detail-section">
          <h4>商品清单</h4>
          <div v-for="item in detail.items" :key="item.id" class="detail-item">
            <img :src="item.productImage" alt="" />
            <div>
              <strong>{{ item.productName }}</strong>
              <span>{{ item.skuName }} · ¥{{ money(item.price) }} × {{ item.quantity }}</span>
            </div>
            <span class="item-total">¥{{ money(item.totalAmount) }}</span>
          </div>
        </div>

        <div class="detail-section">
          <h4>金额明细</h4>
          <div class="money-row"><span>商品金额</span><span>¥{{ money(detail.totalAmount) }}</span></div>
          <div class="money-row"><span>运费</span><span>¥{{ money(detail.freight) }}</span></div>
          <div class="money-row"><span>优惠券</span><span>-¥{{ money(detail.discountAmount) }}</span></div>
          <div class="money-row"><span>积分抵扣</span><span>-¥{{ money(detail.pointsAmount) }}</span></div>
          <div class="money-row total"><span>实付金额</span><strong>¥{{ money(detail.payAmount) }}</strong></div>
        </div>

        <div class="detail-section">
          <h4>交易信息</h4>
          <div class="money-row"><span>下单时间</span><span>{{ detail.createTime }}</span></div>
          <div class="money-row"><span>支付时间</span><span>{{ detail.payTime || '—' }}</span></div>
          <div class="money-row"><span>发货时间</span><span>{{ detail.shipTime || '—' }}</span></div>
          <div class="money-row"><span>物流单号</span><span>{{ detail.trackingNo || '—' }}</span></div>
        </div>

        <el-button v-if="detail.status === 2" type="primary" style="width: 100%" @click="openShip(detail)">
          立即发货
        </el-button>
      </div>
    </el-drawer>

    <el-dialog v-model="shipDialog" title="订单发货" width="440px">
      <el-form label-width="80px">
        <el-form-item label="快递公司">
          <el-select v-model="shipForm.company" style="width: 100%">
            <el-option v-for="company in companies" :key="company" :label="company" :value="company" />
          </el-select>
        </el-form-item>
        <el-form-item label="快递单号">
          <el-input v-model="shipForm.trackingNo" placeholder="请输入快递单号" />
        </el-form-item>
      </el-form>
      <p class="muted" style="margin-top: -8px">发货后将自动通知用户，并写入物流轨迹。</p>
      <template #footer>
        <el-button @click="shipDialog = false">取消</el-button>
        <el-button type="primary" :loading="shipping" @click="submitShip">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.tab-row {
  display: flex;
  gap: 4px;
  padding: 4px;
  background: #f8f4ee;
  border-radius: 10px;
  margin-bottom: 16px;
  overflow-x: auto;
}

.tab {
  padding: 7px 16px;
  border: 0;
  border-radius: 7px;
  background: transparent;
  color: var(--ink-2);
  font-size: 11px;
  cursor: pointer;
  white-space: nowrap;
}

.tab.active {
  background: #fff;
  color: var(--ink);
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(50, 40, 30, 0.07);
}

.order-products {
  display: flex;
  align-items: center;
  gap: 5px;
}

.order-products img {
  width: 34px;
  height: 34px;
  border-radius: 7px;
  object-fit: cover;
  background: #f3ece3;
}

.product-count {
  font-size: 10px;
  color: var(--ink-3);
  margin-left: 3px;
}

.order-detail {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.detail-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px;
  background: #faf7f2;
  border-radius: 10px;
}

.detail-head span {
  display: block;
}

.detail-head strong {
  font-size: 13px;
}

.detail-section {
  border-bottom: 1px solid var(--line);
  padding-bottom: 16px;
}

.detail-section h4 {
  font-size: 12px;
  color: var(--ink-3);
  margin-bottom: 10px;
  font-weight: 600;
}

.detail-section p {
  font-size: 12px;
  line-height: 1.7;
}

.remark {
  margin-top: 6px;
  padding: 6px 10px;
  background: #faf7f2;
  border-radius: 6px;
  color: var(--ink-3);
  font-size: 11px !important;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 0;
}

.detail-item img {
  width: 46px;
  height: 46px;
  border-radius: 8px;
  object-fit: cover;
  background: #f3ece3;
}

.detail-item div {
  flex: 1;
}

.detail-item strong {
  display: block;
  font-size: 11px;
}

.detail-item span {
  font-size: 10px;
  color: var(--ink-3);
}

.item-total {
  font-size: 11px;
  font-weight: 700;
}

.money-row {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  padding: 4px 0;
  color: var(--ink-2);
}

.money-row.total {
  padding-top: 8px;
  margin-top: 4px;
  border-top: 1px dashed var(--line);
}

.money-row.total strong {
  font-size: 18px;
  color: var(--coral-deep);
}
</style>

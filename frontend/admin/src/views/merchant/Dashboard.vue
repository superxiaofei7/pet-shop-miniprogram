<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { merchantApi } from '../../api/merchant'
import { money } from '../../utils/format'

const router = useRouter()
const loading = ref(false)
const data = ref<any>({})
const storeName = ref(localStorage.getItem('merchant_store_name') || '')

async function load() {
  loading.value = true
  try {
    data.value = await merchantApi.dashboard()
    if (data.value.storeName) {
      storeName.value = data.value.storeName
      localStorage.setItem('merchant_store_name', data.value.storeName)
    }
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="page" v-loading="loading">
    <div class="page-heading">
      <div>
        <h2>{{ storeName || '门店经营概览' }}</h2>
        <p>仅统计当前账号绑定门店的数据。</p>
      </div>
      <el-button :icon="'Refresh'" @click="load">刷新</el-button>
    </div>

    <div class="stat-grid">
      <div class="stat-card highlight">
        <span>今日销售额</span>
        <strong>¥{{ money(data.todaySales) }}</strong>
        <small>按已支付订单统计</small>
      </div>
      <div class="stat-card">
        <span>今日订单</span>
        <strong>{{ data.todayOrders || 0 }}</strong>
        <small>累计 {{ data.totalOrders || 0 }} 单</small>
      </div>
      <div class="stat-card">
        <span>待发货订单</span>
        <strong>{{ data.pendingShipments || 0 }}</strong>
        <small>仅本门店订单</small>
      </div>
      <div class="stat-card">
        <span>今日预约</span>
        <strong>{{ data.todayAppointments || 0 }}</strong>
        <small>仅本门店预约</small>
      </div>
      <div class="stat-card">
        <span>门店商品</span>
        <strong>{{ data.totalProducts || 0 }}</strong>
        <small>含上架和下架商品</small>
      </div>
    </div>

    <div class="quick-grid">
      <button class="quick-card" @click="router.push('/merchant/orders')">
        <span class="quick-icon orange">📦</span>
        <span><strong>处理订单</strong><small>查看本店订单、录入物流</small></span>
        <el-icon><ArrowRight /></el-icon>
      </button>
      <button class="quick-card" @click="router.push('/merchant/products')">
        <span class="quick-icon green">🛍️</span>
        <span><strong>管理商品</strong><small>新增商品、维护价格库存和上下架</small></span>
        <el-icon><ArrowRight /></el-icon>
      </button>
      <button class="quick-card" @click="router.push('/merchant/appointments')">
        <span class="quick-icon purple">📅</span>
        <span><strong>处理预约</strong><small>确认预约并更新服务状态</small></span>
        <el-icon><ArrowRight /></el-icon>
      </button>
    </div>
  </div>
</template>

<style scoped>
.page-heading {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 20px;
}

.page-heading h2 {
  color: #27322c;
  font-size: 19px;
}

.page-heading p {
  margin-top: 5px;
  color: #8c948d;
  font-size: 11px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 12px;
}

.stat-card {
  display: flex;
  flex-direction: column;
  min-height: 132px;
  padding: 17px;
  border: 1px solid #e8ebe6;
  border-radius: 13px;
  background: #fff;
}

.stat-card.highlight {
  border-color: #ffd8c9;
  background: #fff4ee;
}

.stat-card span {
  color: #7d8981;
  font-size: 11px;
}

.stat-card strong {
  margin-top: 12px;
  color: #27322c;
  font-size: 24px;
}

.stat-card.highlight strong {
  color: #e85f3e;
}

.stat-card small {
  margin-top: auto;
  color: #9aa39d;
  font-size: 9px;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 20px;
}

.quick-card {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
  padding: 17px;
  border: 1px solid #e8ebe6;
  border-radius: 13px;
  background: #fff;
  text-align: left;
  cursor: pointer;
}

.quick-card > span:nth-child(2) {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 5px;
  min-width: 0;
}

.quick-card strong {
  color: #354139;
  font-size: 12px;
}

.quick-card small {
  color: #8c948d;
  font-size: 9px;
  line-height: 1.5;
}

.quick-icon {
  display: grid;
  place-items: center;
  width: 40px;
  height: 40px;
  flex: 0 0 40px;
  border-radius: 11px;
  font-size: 18px;
}

.quick-icon.orange { background: #fff0e8; }
.quick-icon.green { background: #e8f5ef; }
.quick-icon.purple { background: #f0ecfb; }

@media (max-width: 1050px) {
  .stat-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }

  .quick-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>

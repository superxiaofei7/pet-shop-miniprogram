<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { merchantApi } from '../../api/merchant'
import { money, orderStatusMap } from '../../utils/format'

const router = useRouter()
const loading = ref(false)
const records = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const status = ref<number | null>(null)

async function load() {
  loading.value = true
  try {
    const result = await merchantApi.orders({
      page: page.value,
      size: pageSize.value,
      keyword: keyword.value || undefined,
      status: status.value ?? undefined
    })
    records.value = result.records
    total.value = result.total
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  load()
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>门店订单</h2>
        <p>只显示绑定门店商品产生的订单。</p>
      </div>
      <el-button :icon="'Refresh'" @click="load">刷新</el-button>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="keyword" clearable placeholder="订单号 / 收货人" style="width: 250px" @keyup.enter="search" />
        <el-select v-model="status" clearable placeholder="全部状态" style="width: 150px" @change="search">
          <el-option v-for="(value, key) in orderStatusMap" :key="key" :label="value.text" :value="Number(key)" />
        </el-select>
        <el-button type="primary" plain @click="search">查询</el-button>
      </div>

      <el-table v-loading="loading" :data="records" row-key="id">
        <el-table-column prop="orderNo" label="订单号" min-width="190" />
        <el-table-column label="收货信息" min-width="160">
          <template #default="{ row }">
            <strong>{{ row.receiverName }}</strong>
            <small class="subline">{{ row.receiverPhone }}</small>
          </template>
        </el-table-column>
        <el-table-column label="商品件数" width="100">
          <template #default="{ row }">
            {{ (row.items || []).reduce((sum: number, item: any) => sum + (item.quantity || 0), 0) }}
          </template>
        </el-table-column>
        <el-table-column label="实付金额" width="120">
          <template #default="{ row }"><strong class="amount">¥{{ money(row.payAmount) }}</strong></template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" min-width="160" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="orderStatusMap[row.status]?.type || 'info'" size="small">
              {{ row.statusText || orderStatusMap[row.status]?.text || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="router.push(`/merchant/orders/${row.id}`)">详情</el-button>
          </template>
        </el-table-column>
        <template #empty><el-empty description="当前门店暂无订单" /></template>
      </el-table>

      <div class="pagination">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="page"
          @current-change="(value: number) => { page = value; load() }"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 18px; }
.page-head h2 { color: #27322c; font-size: 19px; }
.page-head p { margin-top: 5px; color: #8c948d; font-size: 11px; }
.card { padding: 18px; border: 1px solid #e8ebe6; border-radius: 13px; background: #fff; }
.toolbar { display: flex; gap: 9px; margin-bottom: 15px; }
.subline { display: block; margin-top: 4px; color: #8c948d; font-size: 10px; }
.amount { color: #e85f3e; }
.pagination { display: flex; justify-content: flex-end; padding-top: 16px; }
@media (max-width: 700px) {
  .toolbar { flex-wrap: wrap; }
}
</style>

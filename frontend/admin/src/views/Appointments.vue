<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { appointmentStatusMap, money } from '../utils/format'

const loading = ref(false)
const list = ref<any[]>([])
const status = ref<number | null>(null)

const tabs = [
  { label: '全部', value: null },
  { label: '待确认', value: 0 },
  { label: '已确认', value: 1 },
  { label: '已完成', value: 2 },
  { label: '已取消', value: 3 }
]

async function load() {
  loading.value = true
  try {
    list.value = await api.appointments(status.value === null ? {} : { status: status.value })
  } finally {
    loading.value = false
  }
}

function chooseTab(value: number | null) {
  status.value = value
  load()
}

async function update(row: any, next: number, message: string) {
  await api.appointmentStatus(row.id, next)
  ElMessage.success(message)
  load()
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1>服务预约</h1>
        <p>确认、完成或取消用户的服务预约。</p>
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

        <el-table v-loading="loading" :data="list" row-key="id">
          <el-table-column label="预约单号" width="170">
            <template #default="{ row }">
              <strong style="font-size: 11px">{{ row.appointmentNo }}</strong>
              <div class="muted">{{ row.createTime }}</div>
            </template>
          </el-table-column>
          <el-table-column label="服务项目" min-width="160">
            <template #default="{ row }">
              <div class="service-cell">
                <img :src="row.serviceImage" alt="" />
                <span>{{ row.serviceName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="预约时间" width="170">
            <template #default="{ row }">
              <strong>{{ row.appointDate }}</strong>
              <div class="muted">{{ row.timeSlot }}</div>
            </template>
          </el-table-column>
          <el-table-column prop="storeName" label="门店" width="150" />
          <el-table-column label="宠物 / 联系人" width="150">
            <template #default="{ row }">
              {{ row.petName }}（{{ row.petType }}）
              <div class="muted">{{ row.contactName }} · {{ row.contactPhone }}</div>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="90">
            <template #default="{ row }">¥{{ money(row.amount) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag size="small" :type="appointmentStatusMap[row.status]?.type || 'info'">
                {{ appointmentStatusMap[row.status]?.text }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="170" fixed="right">
            <template #default="{ row }">
              <el-button v-if="row.status === 0" link type="primary" @click="update(row, 1, '预约已确认')">确认</el-button>
              <el-button v-if="row.status === 1" link type="success" @click="update(row, 2, '服务已完成')">完成</el-button>
              <el-button v-if="row.status < 2" link type="danger" @click="update(row, 3, '预约已取消')">取消</el-button>
              <span v-if="row.status >= 2" class="muted">已结束</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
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
}

.tab {
  padding: 7px 18px;
  border: 0;
  border-radius: 7px;
  background: transparent;
  color: var(--ink-2);
  font-size: 11px;
  cursor: pointer;
}

.tab.active {
  background: #fff;
  color: var(--ink);
  font-weight: 700;
  box-shadow: 0 2px 8px rgba(50, 40, 30, 0.07);
}

.service-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.service-cell img {
  width: 38px;
  height: 38px;
  border-radius: 8px;
  object-fit: cover;
  background: #f3ece3;
}
</style>

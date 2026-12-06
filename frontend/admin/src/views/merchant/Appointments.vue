<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { merchantApi } from '../../api/merchant'
import { appointmentStatusMap, money } from '../../utils/format'

const loading = ref(false)
const savingId = ref<number | null>(null)
const records = ref<any[]>([])
const status = ref<number | null>(null)

async function load() {
  loading.value = true
  try {
    records.value = await merchantApi.appointments({ status: status.value ?? undefined })
  } finally {
    loading.value = false
  }
}

async function changeStatus(row: any, nextStatus: number) {
  const action = nextStatus === 1 ? '确认这条预约' : nextStatus === 2 ? '将这条预约标记为完成' : '取消这条预约'
  try {
    await ElMessageBox.confirm(`确定${action}吗？`, '更新预约状态', { type: 'warning' })
  } catch {
    return
  }
  savingId.value = row.id
  try {
    await merchantApi.appointmentStatus(row.id, nextStatus)
    ElMessage.success(`已${appointmentStatusMap[nextStatus]?.text}`)
    await load()
  } finally {
    savingId.value = null
  }
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>门店预约</h2>
        <p>只显示绑定门店的预约；确认、完成或取消操作会校验门店归属。</p>
      </div>
      <el-button :icon="'Refresh'" @click="load">刷新</el-button>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-select v-model="status" clearable placeholder="全部状态" style="width: 160px" @change="load">
          <el-option v-for="(value, key) in appointmentStatusMap" :key="key" :label="value.text" :value="Number(key)" />
        </el-select>
      </div>
      <el-table v-loading="loading" :data="records" row-key="id">
        <el-table-column prop="appointmentNo" label="预约编号" min-width="180" />
        <el-table-column prop="serviceName" label="服务项目" min-width="150" />
        <el-table-column label="预约时间" min-width="165">
          <template #default="{ row }">{{ row.appointDate }} {{ row.timeSlot }}</template>
        </el-table-column>
        <el-table-column label="宠物信息" min-width="125">
          <template #default="{ row }">{{ row.petName || '—' }} · {{ row.petType || '—' }}</template>
        </el-table-column>
        <el-table-column label="联系人" min-width="145">
          <template #default="{ row }">{{ row.contactName }} · {{ row.contactPhone }}</template>
        </el-table-column>
        <el-table-column label="金额" width="100">
          <template #default="{ row }">¥{{ money(row.amount) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="appointmentStatusMap[row.status]?.type || 'info'" size="small">
              {{ appointmentStatusMap[row.status]?.text || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0"
              link
              type="primary"
              :loading="savingId === row.id"
              @click="changeStatus(row, 1)"
            >确认</el-button>
            <el-button
              v-if="row.status === 1"
              link
              type="success"
              :loading="savingId === row.id"
              @click="changeStatus(row, 2)"
            >完成</el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              link
              type="danger"
              :loading="savingId === row.id"
              @click="changeStatus(row, 3)"
            >取消</el-button>
          </template>
        </el-table-column>
        <template #empty><el-empty description="当前门店暂无预约" /></template>
      </el-table>
    </div>
  </div>
</template>

<style scoped>
.page-head { display: flex; justify-content: space-between; align-items: center; gap: 16px; margin-bottom: 18px; }
.page-head h2 { color: #27322c; font-size: 19px; }
.page-head p { margin-top: 5px; color: #8c948d; font-size: 11px; }
.card { padding: 18px; border: 1px solid #e8ebe6; border-radius: 13px; background: #fff; }
.toolbar { display: flex; margin-bottom: 14px; }
@media (max-width: 700px) { .page-head { align-items: flex-start; } }
</style>

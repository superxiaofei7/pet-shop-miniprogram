<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'
import { appointmentStatusMap, money } from '../utils/format'

const router = useRouter()
const loading = ref(true)
const list = ref<any[]>([])
const activeStatus = ref<number | null>(null)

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
    list.value = await api.appointments()
  } finally {
    loading.value = false
  }
}

function filtered() {
  return activeStatus.value === null ? list.value : list.value.filter((item) => item.status === activeStatus.value)
}

async function cancel(item: any) {
  await ElMessageBox.confirm('确定取消该预约吗？服务前 2 小时可免费取消。', '取消预约', {
    confirmButtonText: '确定取消',
    cancelButtonText: '再想想',
    type: 'warning'
  })
  await api.cancelAppointment(item.id)
  ElMessage.success('预约已取消')
  load()
}

onMounted(load)
</script>

<template>
  <div class="appointments-page">
    <div class="page-hero">
      <div class="container">
        <h1 class="page-title">我的预约</h1>
        <p class="page-subtitle">查看服务预约状态，到店前请出示预约编号。</p>
      </div>
    </div>

    <div class="container">
      <div class="tabs">
        <button
          v-for="tab in tabs"
          :key="String(tab.value)"
          class="tab"
          :class="{ active: activeStatus === tab.value }"
          @click="activeStatus = tab.value"
        >
          {{ tab.label }}
        </button>
      </div>

      <div v-if="loading" class="panel loading"><el-skeleton :rows="4" animated /></div>

      <div v-else-if="!filtered().length" class="panel empty-state">
        <div class="emoji">📅</div>
        <h2>暂无预约记录</h2>
        <p>给毛孩子安排一次洗护或体检吧。</p>
        <button class="btn-primary" style="margin-top: 16px" @click="router.push('/services')">去看服务</button>
      </div>

      <div v-else class="appointment-list">
        <article v-for="item in filtered()" :key="item.id" class="panel appointment-card">
          <div class="apt-image">
            <img :src="item.serviceImage" :alt="item.serviceName" />
          </div>
          <div class="apt-main">
            <div class="apt-top">
              <div>
                <h3>{{ item.serviceName }}</h3>
                <span class="apt-no">预约单号 {{ item.appointmentNo }}</span>
              </div>
              <span class="apt-status" :class="`status-${item.status}`">
                {{ appointmentStatusMap[item.status]?.text || '未知' }}
              </span>
            </div>
            <div class="apt-info">
              <div><span>预约时间</span><strong>{{ item.appointDate }} {{ item.timeSlot }}</strong></div>
              <div><span>门店</span><strong>{{ item.storeName || '—' }}</strong></div>
              <div><span>服务人员</span><strong>{{ item.staffName || '门店安排' }}</strong></div>
              <div><span>宠物</span><strong>{{ item.petName }} · {{ item.petType }}</strong></div>
            </div>
            <div class="apt-foot">
              <span class="apt-amount">¥{{ money(item.amount) }}</span>
              <div class="apt-actions">
                <button v-if="item.status === 0 || item.status === 1" class="ghost-btn" @click="cancel(item)">取消预约</button>
                <button class="primary-btn" @click="router.push('/services')">再次预约</button>
              </div>
            </div>
          </div>
        </article>
      </div>
    </div>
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
  padding: 9px 22px;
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

.appointment-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding-bottom: 30px;
}

.appointment-card {
  display: flex;
  gap: 20px;
  padding: 18px;
}

.apt-image {
  width: 130px;
  height: 130px;
  border-radius: 14px;
  overflow: hidden;
  background: var(--sand);
  flex-shrink: 0;
}

.apt-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.apt-main {
  flex: 1;
  min-width: 0;
}

.apt-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.apt-top h3 {
  font-size: 16px;
}

.apt-no {
  font-size: 10px;
  color: var(--ink-3);
}

.apt-status {
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 600;
  background: var(--cream);
  color: var(--ink-2);
}

.status-0 {
  background: #fff3e0;
  color: #c47b1c;
}

.status-1 {
  background: var(--teal-soft);
  color: var(--teal-deep);
}

.status-2 {
  background: #eef0f4;
  color: #7c8494;
}

.status-3 {
  background: #f4f1ee;
  color: #a79a8d;
}

.apt-info {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
  margin: 14px 0;
}

.apt-info div {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.apt-info span {
  font-size: 10px;
  color: var(--ink-3);
}

.apt-info strong {
  font-size: 12px;
  font-weight: 600;
}

.apt-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 10px;
  border-top: 1px dashed var(--line);
}

.apt-amount {
  font-size: 18px;
  font-weight: 800;
  color: var(--coral-deep);
}

.apt-actions {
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

.primary-btn {
  border: 1px solid var(--coral);
  background: var(--coral);
  color: #fff;
}

@media (max-width: 760px) {
  .appointment-card {
    flex-direction: column;
  }

  .apt-image {
    width: 100%;
    height: 160px;
  }

  .apt-info {
    grid-template-columns: 1fr 1fr;
  }
}
</style>

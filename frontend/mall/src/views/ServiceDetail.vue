<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { useUserStore } from '../stores/user'
import { money } from '../utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(true)
const submitting = ref(false)
const detail = ref<any>(null)
const stores = ref<any[]>([])
const staffList = ref<any[]>([])
const slots = ref<any[]>([])
const selectedDate = ref('')
const selectedSlot = ref('')
const successDialog = ref(false)
const created = ref<any>(null)

const form = reactive({
  storeId: null as number | null,
  staffId: null as number | null,
  petName: '',
  petType: '猫咪',
  contactName: '',
  contactPhone: '',
  remark: ''
})

const quickDates = computed(() => {
  const list = []
  for (let i = 0; i < 7; i++) {
    const d = new Date()
    d.setDate(d.getDate() + i)
    const value = d.toISOString().slice(0, 10)
    const week = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][d.getDay()]
    list.push({ value, label: i === 0 ? '今天' : i === 1 ? '明天' : week, day: d.getDate() })
  }
  return list
})

const availableCount = computed(() => slots.value.filter((s) => s.available).length)

async function load() {
  loading.value = true
  try {
    detail.value = await api.service(route.params.id)
    stores.value = await api.stores()
    form.storeId = detail.value.store?.id || stores.value[0]?.id
    staffList.value = detail.value.staff || []
    form.staffId = staffList.value[0]?.id || null
    selectedDate.value = quickDates.value[0].value
    form.contactName = userStore.user?.nickname || ''
    await loadSlots()
  } finally {
    loading.value = false
  }
}

async function loadSlots() {
  if (!selectedDate.value) return
  selectedSlot.value = ''
  const data = await api.slots(route.params.id, { date: selectedDate.value, storeId: form.storeId })
  slots.value = data
}

async function changeStore() {
  staffList.value = await api.staff(form.storeId!)
  form.staffId = staffList.value[0]?.id || null
  await loadSlots()
}

function pickSlot(slot: any) {
  if (!slot.available) return
  selectedSlot.value = slot.time
}

function requireLogin() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再预约')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return false
  }
  return true
}

async function submit() {
  if (!requireLogin()) return
  if (!selectedSlot.value) {
    ElMessage.warning('请选择预约时段')
    return
  }
  if (!form.petName || !form.contactName || !form.contactPhone) {
    ElMessage.warning('请填写宠物信息与联系方式')
    return
  }
  submitting.value = true
  try {
    created.value = await api.createAppointment({
      serviceId: detail.value.service.id,
      storeId: form.storeId,
      staffId: form.staffId,
      appointDate: selectedDate.value,
      timeSlot: selectedSlot.value,
      petName: form.petName,
      petType: form.petType,
      contactName: form.contactName,
      contactPhone: form.contactPhone,
      remark: form.remark
    })
    successDialog.value = true
    await loadSlots()
  } finally {
    submitting.value = false
  }
}

watch(selectedDate, loadSlots)
onMounted(load)
</script>

<template>
  <div class="service-detail-page">
    <div class="container">
      <div class="breadcrumb">
        <router-link to="/">首页</router-link><span>/</span>
        <router-link to="/services">宠物服务</router-link><span>/</span>
        <span>{{ detail?.service?.name }}</span>
      </div>

      <div v-if="loading" class="panel loading"><el-skeleton :rows="8" animated /></div>

      <template v-else-if="detail">
        <div class="detail-layout">
          <div class="main">
            <div class="panel intro">
              <div class="intro-image">
                <img :src="detail.service.image" :alt="detail.service.name" />
                <span class="category-tag">{{ detail.service.category }}</span>
              </div>
              <div class="intro-body">
                <h1>{{ detail.service.name }}</h1>
                <p class="subtitle">{{ detail.service.subtitle }}</p>
                <div class="meta-row">
                  <span>⏱ {{ detail.service.duration }} 分钟</span>
                  <span>🏪 {{ detail.store?.name }}</span>
                  <span>⭐ 已服务 {{ detail.service.sales }} 次</span>
                </div>
                <div class="price-row">
                  <span class="price"><small>¥</small>{{ money(detail.service.price) }}</span>
                  <span v-if="detail.service.originalPrice" class="original">门店价 ¥{{ money(detail.service.originalPrice) }}</span>
                </div>
                <div class="desc" v-html="detail.service.description"></div>
                <div class="assurance">
                  <span>✓ 专业持证</span><span>✓ 低敏用品</span><span>✓ 全程可视</span><span>✓ 不满意重做</span>
                </div>
              </div>
            </div>

            <div class="panel block">
              <h3>门店信息</h3>
              <div class="store-info" v-if="detail.store">
                <img :src="detail.store.image" alt="" />
                <div>
                  <strong>{{ detail.store.name }}</strong>
                  <p>{{ detail.store.address }}</p>
                  <p class="muted">营业时间：{{ detail.store.businessHours }} · 电话：{{ detail.store.phone }}</p>
                </div>
              </div>
            </div>

            <div class="panel block">
              <h3>服务团队</h3>
              <div class="staff-grid">
                <div v-for="staff in staffList" :key="staff.id" class="staff-card">
                  <img :src="staff.avatar" :alt="staff.name" />
                  <div>
                    <strong>{{ staff.name }}</strong>
                    <span>{{ staff.title }}</span>
                    <p>{{ staff.intro }}</p>
                  </div>
                </div>
              </div>
            </div>

            <div class="panel block">
              <h3>服务说明</h3>
              <ul class="notes">
                <li>请提前 10 分钟到店，出示预约码核销。</li>
                <li>疫苗未齐全、发情期或患有传染病的宠物暂不接待。</li>
                <li>服务开始前 2 小时可免费取消，逾期取消将影响信用。</li>
                <li>如需调整服务项目，请现场与美容师沟通。</li>
              </ul>
            </div>
          </div>

          <aside class="booking panel">
            <div class="booking-head">
              <h3>在线预约</h3>
              <span class="available">今日剩余 {{ availableCount }} 个时段</span>
            </div>

            <div class="field">
              <label>选择门店</label>
              <el-select v-model="form.storeId" style="width: 100%" @change="changeStore">
                <el-option v-for="store in stores" :key="store.id" :label="store.name" :value="store.id" />
              </el-select>
            </div>

            <div class="field">
              <label>预约日期</label>
              <div class="date-row">
                <button
                  v-for="date in quickDates"
                  :key="date.value"
                  class="date-chip"
                  :class="{ active: selectedDate === date.value }"
                  @click="selectedDate = date.value"
                >
                  <small>{{ date.label }}</small>
                  <strong>{{ date.day }}</strong>
                </button>
              </div>
            </div>

            <div class="field">
              <label>预约时段</label>
              <div class="slot-grid">
                <button
                  v-for="slot in slots"
                  :key="slot.time"
                  class="slot"
                  :class="{ active: selectedSlot === slot.time, disabled: !slot.available }"
                  @click="pickSlot(slot)"
                >
                  {{ slot.time }}
                </button>
                <div v-if="!slots.length" class="slot-empty">当日暂无可约时段</div>
              </div>
            </div>

            <div class="field">
              <label>指定服务人员（选填）</label>
              <el-select v-model="form.staffId" clearable style="width: 100%" placeholder="不指定由门店安排">
                <el-option v-for="staff in staffList" :key="staff.id" :label="`${staff.name} · ${staff.title}`" :value="staff.id" />
              </el-select>
            </div>

            <div class="field-grid">
              <div class="field">
                <label>宠物昵称</label>
                <el-input v-model="form.petName" placeholder="如：奶糖" />
              </div>
              <div class="field">
                <label>宠物类型</label>
                <el-select v-model="form.petType" style="width: 100%">
                  <el-option label="猫咪" value="猫咪" />
                  <el-option label="狗狗" value="狗狗" />
                  <el-option label="其他" value="其他" />
                </el-select>
              </div>
            </div>

            <div class="field-grid">
              <div class="field">
                <label>联系人</label>
                <el-input v-model="form.contactName" />
              </div>
              <div class="field">
                <label>手机号</label>
                <el-input v-model="form.contactPhone" maxlength="11" />
              </div>
            </div>

            <div class="field">
              <label>备注（选填）</label>
              <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="如：猫咪怕吹风机，请轻一点" />
            </div>

            <div class="booking-total">
              <span>服务费用</span>
              <strong>¥{{ money(detail.service.price) }}</strong>
            </div>
            <button class="btn-primary book-submit" :disabled="submitting" @click="submit">
              {{ submitting ? '提交中…' : '提交预约' }}
            </button>
            <p class="booking-tip">到店支付 · 可提前 2 小时免费取消</p>
          </aside>
        </div>
      </template>
    </div>

    <el-dialog v-model="successDialog" width="420px" :show-close="false">
      <div class="success-box">
        <div class="success-icon">✓</div>
        <h2>预约成功</h2>
        <p>请按预约时间到店，出示预约编号核销。</p>
        <div class="success-info">
          <div><span>预约编号</span><strong>{{ created?.appointmentNo }}</strong></div>
          <div><span>预约时间</span><strong>{{ created?.appointDate }} {{ created?.timeSlot }}</strong></div>
          <div><span>门店</span><strong>{{ created?.storeName }}</strong></div>
        </div>
      </div>
      <template #footer>
        <el-button @click="successDialog = false">继续逛逛</el-button>
        <el-button type="primary" @click="router.push('/appointments')">查看我的预约</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.breadcrumb {
  display: flex;
  gap: 8px;
  padding: 24px 0 16px;
  font-size: 12px;
  color: var(--ink-3);
}

.breadcrumb a:hover {
  color: var(--coral);
}

.loading {
  padding: 30px;
}

.detail-layout {
  display: grid;
  grid-template-columns: 1fr 390px;
  gap: 22px;
  padding-bottom: 40px;
  align-items: start;
}

.main {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}

.intro {
  display: grid;
  grid-template-columns: 0.9fr 1.1fr;
  overflow: hidden;
}

.intro-image {
  position: relative;
  min-height: 330px;
  background: var(--sand);
}

.intro-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.category-tag {
  position: absolute;
  top: 16px;
  left: 16px;
  padding: 4px 11px;
  background: rgba(43, 38, 34, 0.82);
  color: #fff;
  border-radius: 999px;
  font-size: 10px;
}

.intro-body {
  padding: 30px;
}

.intro-body h1 {
  font-size: 28px;
  font-weight: 800;
}

.subtitle {
  color: var(--ink-3);
  margin-top: 6px;
  font-size: 13px;
}

.meta-row {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  margin-top: 14px;
  font-size: 11px;
  color: var(--ink-3);
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin: 18px 0 12px;
}

.price {
  font-size: 34px;
  color: var(--coral-deep);
  font-weight: 900;
}

.price small {
  font-size: 15px;
}

.original {
  font-size: 12px;
  color: var(--ink-3);
  text-decoration: line-through;
}

.desc {
  font-size: 13px;
  color: var(--ink-2);
  line-height: 1.8;
}

.assurance {
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
  margin-top: 18px;
  padding-top: 16px;
  border-top: 1px dashed var(--line);
  font-size: 11px;
  color: var(--ink-3);
}

.block {
  padding: 22px;
}

.block h3 {
  font-size: 15px;
  margin-bottom: 14px;
}

.store-info {
  display: flex;
  gap: 14px;
}

.store-info img {
  width: 120px;
  height: 84px;
  border-radius: 12px;
  object-fit: cover;
}

.store-info strong {
  font-size: 14px;
}

.store-info p {
  font-size: 12px;
  color: var(--ink-2);
  margin-top: 3px;
}

.store-info .muted {
  color: var(--ink-3);
  font-size: 11px;
}

.staff-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.staff-card {
  display: flex;
  gap: 10px;
  padding: 12px;
  background: var(--cream);
  border-radius: 12px;
}

.staff-card img {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  object-fit: cover;
}

.staff-card strong {
  font-size: 13px;
  margin-right: 6px;
}

.staff-card span {
  font-size: 10px;
  color: var(--coral-deep);
}

.staff-card p {
  font-size: 11px;
  color: var(--ink-3);
  margin-top: 3px;
  line-height: 1.5;
}

.notes {
  display: flex;
  flex-direction: column;
  gap: 7px;
  padding-left: 16px;
  list-style: disc;
  font-size: 12px;
  color: var(--ink-2);
}

.notes li::marker {
  color: var(--coral);
}

.booking {
  padding: 24px;
  position: sticky;
  top: 96px;
}

.booking-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 18px;
}

.booking-head h3 {
  font-size: 18px;
}

.available {
  font-size: 10px;
  color: var(--teal-deep);
  background: var(--teal-soft);
  padding: 3px 8px;
  border-radius: 6px;
}

.field {
  margin-bottom: 14px;
}

.field label {
  display: block;
  font-size: 11px;
  color: var(--ink-3);
  margin-bottom: 6px;
}

.field-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.date-row {
  display: flex;
  gap: 5px;
  overflow-x: auto;
  padding-bottom: 2px;
}

.date-chip {
  min-width: 48px;
  padding: 7px 4px;
  border: 1px solid var(--line);
  border-radius: 9px;
  background: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1px;
  cursor: pointer;
}

.date-chip small {
  font-size: 9px;
  color: var(--ink-3);
}

.date-chip strong {
  font-size: 14px;
}

.date-chip.active {
  border-color: var(--coral);
  background: var(--coral);
  color: #fff;
}

.date-chip.active small {
  color: rgba(255, 255, 255, 0.8);
}

.slot-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 6px;
}

.slot {
  padding: 7px 2px;
  border: 1px solid var(--line);
  border-radius: 7px;
  background: #fff;
  font-size: 10px;
  color: var(--ink-2);
  cursor: pointer;
}

.slot.active {
  background: var(--coral-soft);
  border-color: var(--coral);
  color: var(--coral-deep);
  font-weight: 700;
}

.slot.disabled {
  color: #c8bdb1;
  background: #faf7f3;
  text-decoration: line-through;
  cursor: not-allowed;
}

.slot-empty {
  grid-column: 1 / -1;
  text-align: center;
  color: var(--ink-3);
  font-size: 11px;
  padding: 10px;
}

.booking-total {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-top: 8px;
  padding-top: 14px;
  border-top: 1px dashed var(--line);
  font-size: 12px;
  color: var(--ink-2);
}

.booking-total strong {
  font-size: 26px;
  color: var(--coral-deep);
  font-weight: 900;
}

.book-submit {
  width: 100%;
  margin-top: 12px;
}

.booking-tip {
  text-align: center;
  font-size: 10px;
  color: var(--ink-3);
  margin-top: 8px;
}

.success-box {
  text-align: center;
}

.success-icon {
  width: 58px;
  height: 58px;
  border-radius: 50%;
  background: var(--teal-soft);
  color: var(--teal);
  font-size: 28px;
  display: grid;
  place-items: center;
  margin: 0 auto 14px;
}

.success-box h2 {
  font-size: 23px;
}

.success-box > p {
  font-size: 12px;
  color: var(--ink-3);
  margin-top: 4px;
}

.success-info {
  margin-top: 18px;
  padding: 14px;
  background: var(--cream);
  border-radius: 10px;
  text-align: left;
}

.success-info div {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  padding: 4px 0;
}

.success-info span {
  color: var(--ink-3);
}

.success-info strong {
  font-weight: 600;
}

@media (max-width: 1000px) {
  .detail-layout {
    grid-template-columns: 1fr;
  }

  .booking {
    position: static;
  }
}

@media (max-width: 640px) {
  .intro {
    grid-template-columns: 1fr;
  }

  .intro-image {
    min-height: 220px;
  }

  .staff-grid {
    grid-template-columns: 1fr;
  }
}
</style>

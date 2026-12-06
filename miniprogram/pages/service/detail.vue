<template>
  <view v-if="service.id" class="service-detail">
    <image class="cover" :src="asset(service.image)" mode="aspectFill" />

    <view class="intro card">
      <text class="name">{{ service.name }}</text>
      <text class="sub">{{ service.subtitle }}</text>
      <view class="meta">
        <text class="price">¥{{ service.price }}</text>
        <text>{{ service.duration }} 分钟</text>
        <text>已服务 {{ service.sales }} 次</text>
      </view>
      <text class="desc">{{ service.description }}</text>
    </view>

    <view class="card block">
      <text class="block-title">选择门店</text>
      <picker :range="storeNames" @change="changeStore">
        <view class="picker">{{ store ? store.name : '请选择门店' }} ›</view>
      </picker>
    </view>

    <view class="card block">
      <text class="block-title">选择日期</text>
      <scroll-view scroll-x class="dates" :show-scrollbar="false">
        <view
          v-for="date in dates"
          :key="date.value"
          class="date"
          :class="{ active: selectedDate === date.value }"
          @tap="chooseDate(date.value)"
        >
          <text>{{ date.label }}</text>
          <text class="day">{{ date.day }}</text>
        </view>
      </scroll-view>
    </view>

    <view class="card block">
      <text class="block-title">选择时段</text>
      <view class="slots">
        <view
          v-for="slot in slots"
          :key="slot.time"
          class="slot"
          :class="{ active: selectedSlot === slot.time, disabled: !slot.available }"
          @tap="chooseSlot(slot)"
        >
          {{ slot.time }}
        </view>
      </view>
      <text v-if="!slots.length" class="muted">当日暂无可约时段</text>
    </view>

    <view class="card block">
      <text class="block-title">服务人员（选填）</text>
      <picker :range="staffNames" @change="changeStaff">
        <view class="picker">{{ selectedStaffName || '由门店安排' }} ›</view>
      </picker>
    </view>

    <view class="card block">
      <text class="block-title">宠物信息</text>
      <input v-model="form.petName" class="input" placeholder="宠物昵称，如：奶糖" />
      <input v-model="form.petType" class="input" placeholder="宠物类型，如：英短 / 柯基" />
      <input v-model="form.contactName" class="input" placeholder="联系人" />
      <input v-model="form.contactPhone" class="input" type="number" maxlength="11" placeholder="联系电话" />
      <textarea v-model="form.remark" class="textarea" placeholder="备注：如猫咪怕吹风机" maxlength="200" />
    </view>

    <view class="bottom-space"></view>
    <view class="bottom-bar">
      <view class="amount"><text>服务费</text><text class="price">¥{{ service.price }}</text></view>
      <view class="submit" @tap="submit">提交预约</view>
    </view>
  </view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { api, isLoggedIn } from '../../common/request'
import { asset } from '../../common/config'

const detail = ref({})
const service = computed(() => detail.value.service || {})
const store = ref(null)
const stores = ref([])
const staffList = ref([])
const slots = ref([])
const selectedDate = ref('')
const selectedSlot = ref('')
const selectedStaffId = ref(null)
const selectedStaffName = ref('')

const form = reactive({
  petName: '',
  petType: '猫咪',
  contactName: '',
  contactPhone: '',
  remark: ''
})

const storeNames = computed(() => stores.value.map((s) => s.name))
const staffNames = computed(() => staffList.value.map((s) => `${s.name} · ${s.title}`))
const dates = computed(() => {
  const list = []
  for (let i = 0; i < 7; i++) {
    const d = new Date()
    d.setDate(d.getDate() + i)
    const y = d.getFullYear()
    const m = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    list.push({
      value: `${y}-${m}-${day}`,
      label: i === 0 ? '今天' : i === 1 ? '明天' : ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][d.getDay()],
      day: d.getDate()
    })
  }
  return list
})

async function loadSlots() {
  if (!selectedDate.value) return
  slots.value = await api.slots(service.value.id, {
    date: selectedDate.value,
    storeId: store.value?.id
  })
  selectedSlot.value = ''
}

async function init() {
  detail.value = await api.service(service.value.id)
  stores.value = await api.stores()
  store.value = stores.value.find((s) => s.id === detail.value.store?.id) || stores.value[0]
  staffList.value = await api.staff(store.value.id)
  form.contactName = uni.getStorageSync('pet_user')?.nickname || ''
  selectedDate.value = dates.value[0].value
  await loadSlots()
}

function changeStore(e) {
  store.value = stores.value[Number(e.detail.value)]
  staffList.value = []
  selectedStaffId.value = null
  selectedStaffName.value = ''
  api.staff(store.value.id).then((data) => { staffList.value = data })
  loadSlots()
}

function chooseDate(value) {
  selectedDate.value = value
  loadSlots()
}

function chooseSlot(slot) {
  if (!slot.available) return
  selectedSlot.value = slot.time
}

function changeStaff(e) {
  const idx = Number(e.detail.value)
  selectedStaffId.value = staffList.value[idx]?.id || null
  selectedStaffName.value = staffList.value[idx] ? `${staffList.value[idx].name} · ${staffList.value[idx].title}` : ''
}

async function submit() {
  if (!isLoggedIn()) {
    uni.navigateTo({ url: '/pages/login/login' })
    return
  }
  if (!selectedSlot.value) {
    uni.showToast({ title: '请选择预约时段', icon: 'none' })
    return
  }
  if (!form.petName || !form.contactName || !form.contactPhone) {
    uni.showToast({ title: '请填写宠物与联系信息', icon: 'none' })
    return
  }
  const appointment = await api.createAppointment({
    serviceId: service.value.id,
    storeId: store.value.id,
    staffId: selectedStaffId.value,
    appointDate: selectedDate.value,
    timeSlot: selectedSlot.value,
    petName: form.petName,
    petType: form.petType,
    contactName: form.contactName,
    contactPhone: form.contactPhone,
    remark: form.remark
  })
  uni.showModal({
    title: '预约成功',
    content: `预约编号 ${appointment.appointmentNo}\n${appointment.appointDate} ${appointment.timeSlot}`,
    showCancel: false,
    success: () => uni.redirectTo({ url: '/pages/appointment/list' })
  })
}

onLoad((options) => {
  detail.value = { service: { id: options.id } }
  init()
})
</script>

<style scoped>
.service-detail {
  min-height: 100vh;
  background: #fbf7f1;
  padding-bottom: 30rpx;
}

.cover {
  width: 100%;
  height: 380rpx;
  background: #f2e9dd;
}

.intro {
  margin: -40rpx 24rpx 18rpx;
  padding: 28rpx;
  background: #fff;
  border-radius: 26rpx;
  position: relative;
}

.name {
  display: block;
  font-size: 36rpx;
  font-weight: 800;
}

.sub {
  display: block;
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #8c837a;
}

.meta {
  display: flex;
  align-items: baseline;
  gap: 20rpx;
  margin-top: 14rpx;
  font-size: 20rpx;
  color: #8c837a;
}

.meta .price {
  font-size: 38rpx;
}

.desc {
  display: block;
  margin-top: 14rpx;
  padding-top: 14rpx;
  border-top: 1rpx dashed #ece3d7;
  font-size: 22rpx;
  color: #5d554d;
  line-height: 1.7;
}

.card {
  margin: 0 24rpx 18rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 24rpx;
  border: 1rpx solid #ece3d7;
}

.block-title {
  display: block;
  font-size: 26rpx;
  font-weight: 700;
  margin-bottom: 16rpx;
}

.picker {
  padding: 16rpx 20rpx;
  background: #fbf7f1;
  border-radius: 12rpx;
  font-size: 24rpx;
  color: #5d554d;
}

.dates {
  white-space: nowrap;
}

.date {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  width: 92rpx;
  padding: 12rpx 0;
  margin-right: 10rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 14rpx;
  font-size: 18rpx;
  color: #8c837a;
}

.date .day {
  font-size: 28rpx;
  font-weight: 700;
  color: #2b2622;
  margin-top: 2rpx;
}

.date.active {
  background: #ff7a59;
  border-color: #ff7a59;
  color: #fff;
}

.date.active .day {
  color: #fff;
}

.slots {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
}

.slot {
  width: calc(33.33% - 8rpx);
  padding: 14rpx 0;
  text-align: center;
  background: #fbf7f1;
  border: 1rpx solid #ece3d7;
  border-radius: 10rpx;
  font-size: 20rpx;
  color: #5d554d;
}

.slot.active {
  background: #fff4ee;
  border-color: #ff7a59;
  color: #ef5b37;
  font-weight: 700;
}

.slot.disabled {
  color: #c4b8ab;
  text-decoration: line-through;
}

.muted {
  font-size: 20rpx;
  color: #8c837a;
}

.input {
  height: 76rpx;
  padding: 0 20rpx;
  margin-bottom: 12rpx;
  background: #fbf7f1;
  border-radius: 12rpx;
  font-size: 24rpx;
}

.textarea {
  width: 100%;
  height: 110rpx;
  padding: 16rpx 20rpx;
  background: #fbf7f1;
  border-radius: 12rpx;
  font-size: 22rpx;
}

.bottom-space {
  height: 140rpx;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1rpx solid #ece3d7;
}

.amount {
  flex: 1;
  font-size: 20rpx;
  color: #8c837a;
}

.amount .price {
  font-size: 36rpx;
  margin-left: 8rpx;
}

.submit {
  width: 240rpx;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #ff8d6d, #ef5b37);
  color: #fff;
  font-size: 26rpx;
  font-weight: 700;
}
</style>

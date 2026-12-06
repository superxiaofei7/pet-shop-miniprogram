<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'
import { useUserStore } from '../stores/user'
import { useCartStore } from '../stores/cart'
import { money } from '../utils/format'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const activeTab = ref('profile')
const loading = ref(true)
const pointsLogs = ref<any[]>([])
const addresses = ref<any[]>([])
const coupons = ref<any[]>([])
const levels = ref<any[]>([])
const editing = ref(false)
const addressDialog = ref(false)
const editingAddressId = ref<number | null>(null)

const profileForm = reactive({
  nickname: '',
  email: '',
  gender: 0,
  birthday: '',
  petInfo: ''
})

const addressForm = reactive({
  receiver: '',
  phone: '',
  province: '上海市',
  city: '上海市',
  district: '',
  detail: '',
  isDefault: 0
})

const user = computed(() => userStore.user || {})
const currentLevel = computed(() => levels.value.find((l) => l.level === user.value.memberLevel) || levels.value[0] || {})
const nextLevel = computed(() => levels.value.find((l) => l.level === (user.value.memberLevel || 1) + 1))
const growthPercent = computed(() => {
  if (!nextLevel.value) return 100
  const min = currentLevel.value.minGrowth || 0
  const max = nextLevel.value.minGrowth || 1
  return Math.min(100, Math.max(0, ((user.value.growth - min) / (max - min)) * 100))
})

async function load() {
  loading.value = true
  try {
    await userStore.fetchMe()
    const [logs, addressList, couponList, levelList] = await Promise.all([
      api.points(),
      api.addresses(),
      api.myCoupons(),
      api.memberLevels()
    ])
    pointsLogs.value = logs
    addresses.value = addressList
    coupons.value = couponList.filter((c: any) => c.status === 0)
    levels.value = levelList
    resetForm()
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(profileForm, {
    nickname: user.value.nickname || '',
    email: user.value.email || '',
    gender: user.value.gender || 0,
    birthday: user.value.birthday || '',
    petInfo: user.value.petInfo || ''
  })
}

async function saveProfile() {
  await api.updateProfile(profileForm)
  await userStore.fetchMe()
  editing.value = false
  ElMessage.success('资料已更新')
}

function openAddress(address?: any) {
  editingAddressId.value = address?.id || null
  Object.assign(addressForm, {
    receiver: address?.receiver || user.value.nickname || '',
    phone: address?.phone || '',
    province: address?.province || '上海市',
    city: address?.city || '上海市',
    district: address?.district || '',
    detail: address?.detail || '',
    isDefault: address?.isDefault || 0
  })
  addressDialog.value = true
}

async function saveAddress() {
  if (!addressForm.receiver || !addressForm.phone || !addressForm.detail) {
    ElMessage.warning('请填写完整的收货信息')
    return
  }
  if (editingAddressId.value) {
    await api.updateAddress(editingAddressId.value, addressForm)
  } else {
    await api.createAddress(addressForm)
  }
  addressDialog.value = false
  addresses.value = await api.addresses()
  ElMessage.success('地址已保存')
}

async function removeAddress(id: number) {
  await ElMessageBox.confirm('确定删除该地址吗？', '删除地址', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await api.deleteAddress(id)
  addresses.value = await api.addresses()
  ElMessage.success('已删除')
}

function logout() {
  userStore.logout()
  cartStore.count = 0
  ElMessage.success('已退出登录')
  router.push('/')
}

onMounted(load)
</script>

<template>
  <div class="profile-page">
    <div class="page-hero">
      <div class="container">
        <h1 class="page-title">个人中心</h1>
        <p class="page-subtitle">管理你的资料、宠物档案、地址与积分。</p>
      </div>
    </div>

    <div v-if="loading" class="container panel loading"><el-skeleton :rows="8" animated /></div>

    <div v-else class="container profile-layout">
      <aside class="profile-side">
        <div class="panel user-card">
          <div class="avatar-wrap">
            <el-avatar :size="76" :src="user.avatar || ''">{{ (user.nickname || '宠').slice(0, 1) }}</el-avatar>
            <span class="level-badge">{{ currentLevel.icon }} {{ currentLevel.name }}</span>
          </div>
          <h2>{{ user.nickname }}</h2>
          <p class="username">@{{ user.username }}</p>
          <p class="pet-info" v-if="user.petInfo">🐾 {{ user.petInfo }}</p>

          <div class="growth">
            <div class="growth-head">
              <span>成长值 {{ user.growth }}</span>
              <span v-if="nextLevel">距 {{ nextLevel.name }} 还差 {{ Math.max(0, nextLevel.minGrowth - user.growth) }}</span>
              <span v-else>已是最高等级</span>
            </div>
            <div class="growth-bar"><i :style="{ width: growthPercent + '%' }"></i></div>
          </div>

          <div class="stat-row">
            <div><strong>{{ user.points }}</strong><span>积分</span></div>
            <div><strong>{{ coupons.length }}</strong><span>优惠券</span></div>
            <div><strong>{{ user.memberLevel }}</strong><span>会员等级</span></div>
          </div>

          <div class="side-links">
            <button @click="router.push('/orders')"><el-icon><List /></el-icon>我的订单<el-icon><ArrowRight /></el-icon></button>
            <button @click="router.push('/appointments')"><el-icon><Calendar /></el-icon>我的预约<el-icon><ArrowRight /></el-icon></button>
            <button @click="router.push('/coupons')"><el-icon><Ticket /></el-icon>优惠券<el-icon><ArrowRight /></el-icon></button>
            <button @click="router.push('/cart')"><el-icon><ShoppingCart /></el-icon>购物车<el-icon><ArrowRight /></el-icon></button>
            <button class="logout" @click="logout"><el-icon><SwitchButton /></el-icon>退出登录</button>
          </div>
        </div>
      </aside>

      <main class="profile-main">
        <div class="panel content-card">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本资料" name="profile">
              <div class="tab-head">
                <div>
                  <h3>基本资料</h3>
                  <p>完善资料，让我们更懂你和毛孩子。</p>
                </div>
                <button v-if="!editing" class="btn-ghost small" @click="editing = true">编辑资料</button>
              </div>

              <div v-if="!editing" class="info-grid">
                <div><span>昵称</span><strong>{{ user.nickname }}</strong></div>
                <div><span>用户名</span><strong>{{ user.username }}</strong></div>
                <div><span>手机号</span><strong>{{ user.phone || '未绑定' }}</strong></div>
                <div><span>邮箱</span><strong>{{ user.email || '未填写' }}</strong></div>
                <div><span>性别</span><strong>{{ user.gender === 1 ? '男' : user.gender === 2 ? '女' : '保密' }}</strong></div>
                <div><span>生日</span><strong>{{ user.birthday || '未填写' }}</strong></div>
                <div class="wide"><span>宠物档案</span><strong>{{ user.petInfo || '还没有填写宠物档案' }}</strong></div>
              </div>

              <div v-else class="edit-form">
                <el-form label-width="90px">
                  <el-form-item label="昵称"><el-input v-model="profileForm.nickname" /></el-form-item>
                  <el-form-item label="邮箱"><el-input v-model="profileForm.email" /></el-form-item>
                  <el-form-item label="性别">
                    <el-radio-group v-model="profileForm.gender">
                      <el-radio :value="0">保密</el-radio>
                      <el-radio :value="1">男</el-radio>
                      <el-radio :value="2">女</el-radio>
                    </el-radio-group>
                  </el-form-item>
                  <el-form-item label="生日">
                    <el-date-picker v-model="profileForm.birthday" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
                  </el-form-item>
                  <el-form-item label="宠物档案">
                    <el-input v-model="profileForm.petInfo" placeholder="例如：英短蓝白 · 奶糖 · 2岁 · 4.2kg" />
                  </el-form-item>
                </el-form>
                <div class="form-actions">
                  <button class="btn-ghost small" @click="editing = false; resetForm()">取消</button>
                  <button class="btn-primary small" @click="saveProfile">保存修改</button>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="收货地址" name="address">
              <div class="tab-head">
                <div><h3>收货地址</h3><p>最多可添加 20 个地址。</p></div>
                <button class="btn-ghost small" @click="openAddress()">+ 新增地址</button>
              </div>
              <div v-if="!addresses.length" class="empty-state">还没有收货地址</div>
              <div v-else class="address-list">
                <div v-for="address in addresses" :key="address.id" class="address-item">
                  <div class="address-main">
                    <div class="address-top">
                      <strong>{{ address.receiver }}</strong>
                      <span>{{ address.phone }}</span>
                      <span v-if="address.isDefault === 1" class="default-tag">默认</span>
                    </div>
                    <p>{{ address.province }}{{ address.city }}{{ address.district }}{{ address.detail }}</p>
                  </div>
                  <div class="address-actions">
                    <button @click="openAddress(address)">编辑</button>
                    <button class="danger" @click="removeAddress(address.id)">删除</button>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="积分明细" name="points">
              <div class="tab-head">
                <div><h3>积分明细</h3><p>消费 1 元 = 10 积分，100 积分可抵 1 元。</p></div>
                <div class="points-total">当前 <strong>{{ user.points }}</strong> 积分</div>
              </div>
              <div class="points-list">
                <div v-for="log in pointsLogs" :key="log.id" class="points-item">
                  <span class="points-icon">{{ log.points > 0 ? '+' : '' }}</span>
                  <div>
                    <strong>{{ log.remark }}</strong>
                    <span>{{ log.createTime }}</span>
                  </div>
                  <span class="points-num" :class="{ plus: log.points > 0 }">{{ log.points > 0 ? '+' : '' }}{{ log.points }}</span>
                </div>
                <div v-if="!pointsLogs.length" class="empty-state">暂无积分记录</div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="会员权益" name="member">
              <div class="tab-head">
                <div><h3>会员等级</h3><p>消费与互动可积累成长值，等级越高权益越多。</p></div>
              </div>
              <div class="level-list">
                <div
                  v-for="level in levels"
                  :key="level.id"
                  class="level-item"
                  :class="{ current: level.level === user.memberLevel, locked: level.level > user.memberLevel }"
                >
                  <span class="level-icon">{{ level.icon }}</span>
                  <div class="level-info">
                    <strong>{{ level.name }}</strong>
                    <span>成长值 ≥ {{ level.minGrowth }}</span>
                    <p>{{ level.benefits }}</p>
                  </div>
                  <span class="level-discount">{{ Number(level.discount) === 1 ? '无折扣' : `${Number(level.discount) * 10} 折` }}</span>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </main>
    </div>

    <el-dialog v-model="addressDialog" :title="editingAddressId ? '编辑收货地址' : '新增收货地址'" width="480px">
      <el-form label-width="80px">
        <el-form-item label="收货人"><el-input v-model="addressForm.receiver" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="addressForm.phone" maxlength="11" /></el-form-item>
        <el-form-item label="所在地区">
          <div class="region-row">
            <el-input v-model="addressForm.province" placeholder="省" />
            <el-input v-model="addressForm.city" placeholder="市" />
            <el-input v-model="addressForm.district" placeholder="区" />
          </div>
        </el-form-item>
        <el-form-item label="详细地址"><el-input v-model="addressForm.detail" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="默认地址"><el-switch v-model="addressForm.isDefault" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.loading {
  margin-top: 24px;
  padding: 30px;
}

.profile-layout {
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 20px;
  padding: 28px 0 40px;
  align-items: start;
}

.user-card {
  padding: 26px;
  text-align: center;
}

.avatar-wrap {
  position: relative;
  display: inline-block;
  margin-bottom: 12px;
}

.level-badge {
  position: absolute;
  bottom: -6px;
  left: 50%;
  transform: translateX(-50%);
  white-space: nowrap;
  padding: 2px 10px;
  border-radius: 999px;
  background: var(--ink);
  color: #ffe1b8;
  font-size: 10px;
  font-weight: 600;
}

.user-card h2 {
  font-size: 20px;
  margin-top: 8px;
}

.username {
  font-size: 12px;
  color: var(--ink-3);
}

.pet-info {
  margin-top: 8px;
  font-size: 12px;
  color: var(--ink-2);
  background: var(--cream);
  padding: 6px 10px;
  border-radius: 8px;
}

.growth {
  margin-top: 18px;
  text-align: left;
}

.growth-head {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  color: var(--ink-3);
  margin-bottom: 5px;
}

.growth-bar {
  height: 7px;
  background: var(--sand);
  border-radius: 999px;
  overflow: hidden;
}

.growth-bar i {
  display: block;
  height: 100%;
  background: linear-gradient(90deg, var(--coral), #ffb08f);
  border-radius: 999px;
}

.stat-row {
  display: flex;
  margin-top: 18px;
  padding: 14px 0;
  border-top: 1px solid var(--line);
  border-bottom: 1px solid var(--line);
}

.stat-row div {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.stat-row strong {
  font-size: 19px;
  font-weight: 800;
}

.stat-row span {
  font-size: 10px;
  color: var(--ink-3);
}

.side-links {
  display: flex;
  flex-direction: column;
  gap: 2px;
  margin-top: 14px;
  text-align: left;
}

.side-links button {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 10px 8px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  font-size: 12px;
  color: var(--ink-2);
  cursor: pointer;
}

.side-links button:hover {
  background: var(--cream);
  color: var(--coral-deep);
}

.side-links button .el-icon:last-child {
  margin-left: auto;
  color: #c9bcb0;
}

.side-links .logout {
  margin-top: 6px;
  color: #b4746a;
}

.content-card {
  padding: 10px 26px 26px;
}

.tab-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  margin: 10px 0 20px;
}

.tab-head h3 {
  font-size: 16px;
}

.tab-head p {
  font-size: 12px;
  color: var(--ink-3);
  margin-top: 3px;
}

.btn-ghost.small,
.btn-primary.small {
  height: 34px;
  padding: 0 16px;
  font-size: 12px;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
}

.info-grid > div {
  padding: 14px 16px;
  border-radius: 12px;
  background: var(--cream);
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.info-grid .wide {
  grid-column: 1 / -1;
}

.info-grid span {
  font-size: 10px;
  color: var(--ink-3);
}

.info-grid strong {
  font-size: 13px;
  font-weight: 600;
}

.edit-form {
  max-width: 520px;
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.address-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 16px;
  border: 1px solid var(--line);
  border-radius: 12px;
}

.address-main {
  flex: 1;
}

.address-top {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: var(--ink-3);
}

.address-top strong {
  font-size: 14px;
  color: var(--ink);
}

.default-tag {
  padding: 1px 6px;
  background: var(--coral-soft);
  color: var(--coral-deep);
  border-radius: 4px;
  font-size: 10px;
}

.address-main p {
  margin-top: 4px;
  font-size: 12px;
  color: var(--ink-2);
}

.address-actions {
  display: flex;
  gap: 12px;
}

.address-actions button {
  border: 0;
  background: transparent;
  font-size: 12px;
  color: var(--ink-3);
  cursor: pointer;
}

.address-actions button:hover {
  color: var(--coral-deep);
}

.address-actions .danger:hover {
  color: #d9534f;
}

.points-total {
  font-size: 12px;
  color: var(--ink-3);
  background: var(--cream);
  padding: 6px 12px;
  border-radius: 8px;
}

.points-total strong {
  color: var(--coral-deep);
  font-size: 16px;
}

.points-list {
  display: flex;
  flex-direction: column;
}

.points-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 0;
  border-bottom: 1px dashed var(--line);
}

.points-icon {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: var(--teal-soft);
  color: var(--teal);
  display: grid;
  place-items: center;
  font-size: 12px;
  font-weight: 700;
}

.points-item > div {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.points-item strong {
  font-size: 12px;
  font-weight: 600;
}

.points-item span {
  font-size: 10px;
  color: var(--ink-3);
}

.points-num {
  color: var(--ink-3);
  font-weight: 700;
}

.points-num.plus {
  color: var(--teal);
}

.level-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.level-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  border: 1px solid var(--line);
  border-radius: 12px;
}

.level-item.current {
  border-color: var(--coral);
  background: #fff8f4;
}

.level-item.locked {
  opacity: 0.55;
}

.level-icon {
  font-size: 26px;
}

.level-info {
  flex: 1;
}

.level-info strong {
  font-size: 14px;
}

.level-info span {
  font-size: 10px;
  color: var(--ink-3);
  margin-left: 8px;
}

.level-info p {
  font-size: 11px;
  color: var(--ink-3);
  margin-top: 3px;
}

.level-discount {
  font-size: 12px;
  font-weight: 700;
  color: var(--coral-deep);
}

.region-row {
  display: flex;
  gap: 8px;
}

.region-row .el-input {
  flex: 1;
}

@media (max-width: 900px) {
  .profile-layout {
    grid-template-columns: 1fr;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>

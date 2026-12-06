<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'

const loading = ref(false)
const saving = ref(false)
const dialog = ref(false)
const merchants = ref<any[]>([])
const stores = ref<any[]>([])
const form = reactive({
  username: '',
  password: '',
  nickname: '',
  storeId: null as number | null
})

async function load() {
  loading.value = true
  try {
    const [merchantList, storeList] = await Promise.all([api.merchants(), api.stores()])
    merchants.value = merchantList
    stores.value = storeList
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { username: '', password: '', nickname: '', storeId: stores.value[0]?.id || null })
  dialog.value = true
}

async function createMerchant() {
  if (!form.username.trim() || !form.password || !form.nickname.trim() || !form.storeId) {
    ElMessage.warning('请完整填写账号、密码、商家名称和绑定门店')
    return
  }
  saving.value = true
  try {
    await api.createMerchant(form)
    ElMessage.success('商家账号已创建')
    dialog.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function changeStatus(row: any, status: number) {
  try {
    await api.merchantStatus(row.id, status)
    row.status = status
    ElMessage.success(status === 1 ? '商家账号已启用' : '商家账号已停用')
  } catch {
    await load()
  }
}

async function changeStore(row: any, storeId: number) {
  if (!storeId || storeId === row.storeId) return
  try {
    await api.merchantStore(row.id, storeId)
    row.storeId = storeId
    ElMessage.success('门店绑定已更新，旧门店登录令牌已失效')
  } catch {
    await load()
  }
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1>商家账号</h1>
        <p>每个商家账号绑定一个门店；商家端接口仅返回该门店的数据。</p>
      </div>
      <el-button :icon="'Refresh'" @click="load">刷新</el-button>
      <el-button type="primary" @click="openCreate">+ 创建商家账号</el-button>
    </div>

    <div class="card">
      <el-table v-loading="loading" :data="merchants" row-key="id">
        <el-table-column prop="username" label="登录账号" min-width="150" />
        <el-table-column prop="nickname" label="商家名称" min-width="160" />
        <el-table-column label="绑定门店" min-width="220">
          <template #default="{ row }">
            <el-select
              :model-value="row.storeId"
              size="small"
              style="width: 100%"
              @change="(value: number) => changeStore(row, value)"
            >
              <el-option v-for="store in stores" :key="store.id" :label="store.name" :value="store.id" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              :type="row.status === 1 ? 'danger' : 'success'"
              @click="changeStatus(row, row.status === 1 ? 0 : 1)"
            >
              {{ row.status === 1 ? '停用账号' : '启用账号' }}
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="还没有商家账号，请先创建并绑定门店" />
        </template>
      </el-table>
    </div>

    <el-dialog v-model="dialog" title="创建商家账号" width="520px">
      <el-form label-width="100px">
        <el-form-item label="登录账号">
          <el-input v-model="form.username" maxlength="50" placeholder="3-50 位账号" />
        </el-form-item>
        <el-form-item label="商家名称">
          <el-input v-model="form.nickname" maxlength="50" placeholder="例如：静安店商家" />
        </el-form-item>
        <el-form-item label="初始密码">
          <el-input v-model="form.password" type="password" show-password placeholder="至少 8 位" />
        </el-form-item>
        <el-form-item label="绑定门店">
          <el-select v-model="form.storeId" style="width: 100%" placeholder="请选择门店">
            <el-option v-for="store in stores" :key="store.id" :label="store.name" :value="store.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="createMerchant">创建账号</el-button>
      </template>
    </el-dialog>
  </div>
</template>

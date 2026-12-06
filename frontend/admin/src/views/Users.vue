<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { api } from '../api'

const loading = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const keyword = ref('')

async function load() {
  loading.value = true
  try {
    const data = await api.users({ page: page.value, size: size.value, keyword: keyword.value || undefined })
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  load()
}

async function toggleStatus(row: any) {
  const next = row.status === 1 ? 0 : 1
  try {
    await api.userStatus(row.id, next)
    row.status = next
    ElMessage.success(next === 1 ? '账号已启用' : '账号已禁用')
  } catch {
    try {
      await load()
    } catch {
      // 请求失败时保留后端错误提示，避免状态开关与数据库状态不一致。
    }
  }
}

function levelName(level: number) {
  return ['普通会员', '普通会员', '银卡会员', '金卡会员', '钻石会员'][level] || '普通会员'
}

onMounted(load)
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1>用户管理</h1>
        <p>查看会员信息、成长值与账号状态，共 {{ total }} 位用户。</p>
      </div>
      <el-button :icon="'Refresh'" @click="load">刷新</el-button>
    </div>

    <div class="card">
      <div class="card-body">
        <div class="toolbar">
          <el-input v-model="keyword" placeholder="搜索用户名 / 昵称 / 手机号" clearable style="width: 260px" @keyup.enter="search">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-button type="primary" plain @click="search">查询</el-button>
          <div class="spacer"></div>
          <span class="muted">会员体系：普通 / 银卡 / 金卡 / 钻石</span>
        </div>

        <el-table v-loading="loading" :data="list" row-key="id">
          <el-table-column label="用户" min-width="200">
            <template #default="{ row }">
              <div class="user-cell">
                <el-avatar :size="36" :src="row.avatar || ''">{{ (row.nickname || '宠').slice(0, 1) }}</el-avatar>
                <div>
                  <strong>{{ row.nickname }}</strong>
                  <span>@{{ row.username }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="130" />
          <el-table-column label="会员等级" width="110">
            <template #default="{ row }">
              <el-tag size="small" :type="row.memberLevel >= 3 ? 'danger' : row.memberLevel === 2 ? 'warning' : 'info'" effect="plain">
                {{ levelName(row.memberLevel) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="成长值" width="100">
            <template #default="{ row }">{{ row.growth }}</template>
          </el-table-column>
          <el-table-column label="积分" width="90">
            <template #default="{ row }">{{ row.points }}</template>
          </el-table-column>
          <el-table-column label="宠物档案" min-width="180">
            <template #default="{ row }">
              <span class="pet">{{ row.petInfo || '—' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="注册时间" width="150" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-switch
                :model-value="row.status === 1"
                inline-prompt
                active-text="启用"
                inactive-text="禁用"
                @change="toggleStatus(row)"
              />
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
  </div>
</template>

<style scoped>
.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-cell strong {
  display: block;
  font-size: 12px;
}

.user-cell span {
  display: block;
  font-size: 10px;
  color: var(--ink-3);
}

.pet {
  font-size: 11px;
  color: var(--ink-2);
}
</style>

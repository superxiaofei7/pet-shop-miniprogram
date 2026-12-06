<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'
import { money } from '../utils/format'

const loading = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const categories = ref<any[]>([])
const stores = ref<any[]>([])
const page = ref(1)
const size = ref(10)
const keyword = ref('')
const categoryId = ref<number | null>(null)
const status = ref<number | null>(null)

const dialog = ref(false)
const saving = ref(false)
const editingId = ref<number | null>(null)
const form = reactive<any>({
  name: '',
  subtitle: '',
  categoryId: null,
  brandName: '',
  storeId: -1,
  price: 0,
  originalPrice: 0,
  memberPrice: 0,
  stock: 100,
  status: 1,
  mainImage: '/images/products/p1.svg',
  tags: '',
  aiSummary: '',
  detail: '',
  sortOrder: 0
})

async function load() {
  loading.value = true
  try {
    const data = await api.products({
      page: page.value,
      size: size.value,
      keyword: keyword.value || undefined,
      categoryId: categoryId.value || undefined,
      status: status.value ?? undefined
    })
    list.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, {
    name: '',
    subtitle: '',
    categoryId: categories.value[0]?.id || null,
    brandName: '',
    storeId: -1,
    price: 0,
    originalPrice: 0,
    memberPrice: 0,
    stock: 100,
    status: 1,
    mainImage: '/images/products/p1.svg',
    tags: '',
    aiSummary: '',
    detail: '',
    sortOrder: 0
  })
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialog.value = true
}

async function openEdit(row: any) {
  editingId.value = row.id
  const detail = await api.product(row.id)
  Object.assign(form, {
    name: detail.name,
    subtitle: detail.subtitle,
    categoryId: detail.categoryId,
    brandName: row.brandName || '',
    storeId: detail.storeId ?? -1,
    price: Number(detail.price),
    originalPrice: Number(detail.originalPrice || 0),
    memberPrice: Number(detail.memberPrice || 0),
    stock: detail.stock,
    status: detail.status,
    mainImage: detail.mainImage,
    tags: detail.tags,
    aiSummary: detail.aiSummary,
    detail: detail.detail,
    sortOrder: detail.sortOrder || 0
  })
  dialog.value = true
}

async function save() {
  if (!form.name || !form.categoryId) {
    ElMessage.warning('请填写商品名称并选择分类')
    return
  }
  if (!form.price || Number(form.price) <= 0) {
    ElMessage.warning('请填写正确的销售价')
    return
  }
  saving.value = true
  try {
    if (editingId.value) {
      await api.updateProduct(editingId.value, form)
      ElMessage.success('商品已更新')
    } else {
      await api.createProduct(form)
      ElMessage.success('商品已创建')
    }
    dialog.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row: any) {
  const next = row.status === 1 ? 0 : 1
  try {
    await api.productStatus(row.id, next)
    row.status = next
    ElMessage.success(next === 1 ? '商品已上架' : '商品已下架')
  } catch {
    row.status = row.status === 1 ? 0 : 1
  }
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确定删除「${row.name}」吗？该操作不可恢复。`, '删除商品', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await api.deleteProduct(row.id)
  ElMessage.success('已删除')
  await load()
}

function search() {
  page.value = 1
  load()
}

onMounted(async () => {
  const [categoryList, storeList] = await Promise.all([api.categories(), api.stores()])
  categories.value = categoryList
  stores.value = storeList
  await load()
})
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1>商品管理</h1>
        <p>维护商品信息、库存与上下架状态，共 {{ total }} 件商品。</p>
      </div>
      <el-button type="primary" @click="openCreate">+ 新增商品</el-button>
    </div>

    <div class="card">
      <div class="card-body">
        <div class="toolbar">
          <el-input v-model="keyword" placeholder="搜索商品名称 / 标签" clearable style="width: 230px" @keyup.enter="search">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select v-model="categoryId" placeholder="全部分类" clearable style="width: 150px" @change="search">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
          <el-select v-model="status" placeholder="全部状态" clearable style="width: 130px" @change="search">
            <el-option label="已上架" :value="1" />
            <el-option label="已下架" :value="0" />
          </el-select>
          <el-button type="primary" plain @click="search">查询</el-button>
          <div class="spacer"></div>
          <span class="muted">共 {{ total }} 条</span>
        </div>

        <el-table v-loading="loading" :data="list" row-key="id">
          <el-table-column label="商品" min-width="280">
            <template #default="{ row }">
              <div class="product-cell">
                <img :src="row.mainImage" alt="" />
                <div>
                  <div class="name">{{ row.name }}</div>
                  <div class="sub">{{ row.brandName || '无品牌' }} · ID {{ row.id }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="categoryName" label="分类" width="100" />
          <el-table-column label="价格" width="110">
            <template #default="{ row }">
              <strong style="color: #ec5a36">¥{{ money(row.price) }}</strong>
              <div class="muted" v-if="row.originalPrice">¥{{ money(row.originalPrice) }}</div>
            </template>
          </el-table-column>
          <el-table-column prop="stock" label="库存" width="80" />
          <el-table-column prop="sales" label="销量" width="80" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-switch
                :model-value="row.status === 1"
                inline-prompt
                active-text="上架"
                inactive-text="下架"
                @change="toggleStatus(row)"
              />
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="150" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="dialog" :title="editingId ? '编辑商品' : '新增商品'" width="720px">
      <el-form label-width="90px">
        <div class="form-grid">
          <el-form-item label="商品名称" class="span-2">
            <el-input v-model="form.name" placeholder="例如：皇家 幼猫粮 K36 2kg" />
          </el-form-item>
          <el-form-item label="副标题" class="span-2">
            <el-input v-model="form.subtitle" placeholder="一句话卖点" />
          </el-form-item>
          <el-form-item label="商品分类">
            <el-select v-model="form.categoryId" style="width: 100%">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="归属门店">
            <el-select v-model="form.storeId" style="width: 100%">
              <el-option label="平台商品（未分配）" :value="-1" />
              <el-option v-for="store in stores" :key="store.id" :label="store.name" :value="store.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="品牌">
            <el-input v-model="form.brandName" maxlength="50" clearable placeholder="手动填写品牌；已有品牌会自动匹配，新品牌会自动创建" />
          </el-form-item>
          <el-form-item label="销售价">
            <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="原价">
            <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="会员价">
            <el-input-number v-model="form.memberPrice" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="库存">
            <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
          </el-form-item>
          <el-form-item label="上架状态">
            <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="上架" inactive-text="下架" />
          </el-form-item>
          <el-form-item label="排序">
            <el-input-number v-model="form.sortOrder" :min="0" style="width: 100%" />
          </el-form-item>
          <el-form-item label="主图" class="span-2">
            <el-input v-model="form.mainImage" placeholder="/images/products/p1.svg" />
          </el-form-item>
          <el-form-item label="标签" class="span-2">
            <el-input v-model="form.tags" placeholder="多个标签用英文逗号分隔，如：幼猫,护肠道" />
          </el-form-item>
          <el-form-item label="AI 摘要" class="span-2">
            <el-input v-model="form.aiSummary" type="textarea" :rows="2" placeholder="用于商品详情页 AI 划重点" />
          </el-form-item>
          <el-form-item label="商品详情" class="span-2">
            <el-input v-model="form.detail" type="textarea" :rows="4" placeholder="支持 HTML 富文本" />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 16px;
}

.span-2 {
  grid-column: 1 / -1;
}
</style>

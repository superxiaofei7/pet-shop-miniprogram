<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { merchantApi } from '../../api/merchant'
import { money } from '../../utils/format'

const loading = ref(false)
const saving = ref(false)
const list = ref<any[]>([])
const categories = ref<any[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const status = ref<number | null>(null)
const dialog = ref(false)
const editingId = ref<number | null>(null)

const emptyForm = () => ({
  name: '',
  subtitle: '',
  categoryId: null as number | null,
  brandName: '',
  price: 0,
  originalPrice: 0,
  memberPrice: 0,
  stock: 0,
  status: 1,
  mainImage: '/images/products/p1.svg',
  tags: '',
  aiSummary: '',
  detail: '',
  sortOrder: 0
})
const form = reactive(emptyForm())

async function load() {
  loading.value = true
  try {
    const result = await merchantApi.products({
      page: page.value,
      size: pageSize.value,
      keyword: keyword.value || undefined,
      status: status.value ?? undefined
    })
    list.value = result.records
    total.value = result.total
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  load()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, emptyForm(), { categoryId: categories.value[0]?.id || null })
  dialog.value = true
}

async function openEdit(row: any) {
  const detail = await merchantApi.product(row.id)
  editingId.value = row.id
  Object.assign(form, {
    name: detail.name,
    subtitle: detail.subtitle || '',
    categoryId: detail.categoryId,
    brandName: row.brandName || '',
    price: Number(detail.price),
    originalPrice: Number(detail.originalPrice || 0),
    memberPrice: Number(detail.memberPrice || 0),
    stock: detail.stock || 0,
    status: detail.status,
    mainImage: detail.mainImage || '',
    tags: detail.tags || '',
    aiSummary: detail.aiSummary || '',
    detail: detail.detail || '',
    sortOrder: detail.sortOrder || 0
  })
  dialog.value = true
}

async function save() {
  if (!form.name.trim() || !form.categoryId || Number(form.price) <= 0) {
    ElMessage.warning('请填写商品名称、分类和有效销售价')
    return
  }
  saving.value = true
  try {
    if (editingId.value) {
      await merchantApi.updateProduct(editingId.value, form)
      ElMessage.success('商品已更新')
    } else {
      await merchantApi.createProduct(form)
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
    await merchantApi.productStatus(row.id, next)
    row.status = next
    ElMessage.success(next === 1 ? '商品已上架' : '商品已下架')
  } catch {
    await load()
  }
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确定删除「${row.name}」吗？此操作不可恢复。`, '删除商品', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await merchantApi.deleteProduct(row.id)
  ElMessage.success('商品已删除')
  await load()
}

onMounted(async () => {
  categories.value = await merchantApi.categories()
  await load()
})
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2>门店商品</h2>
        <p>只能查看和维护当前账号绑定门店的商品。</p>
      </div>
      <el-button type="primary" @click="openCreate">+ 新增商品</el-button>
    </div>

    <div class="card">
      <div class="toolbar">
        <el-input v-model="keyword" clearable placeholder="搜索商品名称或标签" style="width: 250px" @keyup.enter="search" />
        <el-select v-model="status" clearable placeholder="全部状态" style="width: 140px" @change="search">
          <el-option label="已上架" :value="1" />
          <el-option label="已下架" :value="0" />
        </el-select>
        <el-button @click="search">查询</el-button>
        <div class="spacer"></div>
        <span class="muted">共 {{ total }} 件</span>
      </div>

      <el-table v-loading="loading" :data="list" row-key="id">
        <el-table-column label="商品" min-width="250">
          <template #default="{ row }">
            <div class="product-cell">
              <img :src="row.mainImage" alt="" />
              <div><strong>{{ row.name }}</strong><small>{{ row.brandName || '无品牌' }}</small></div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" width="110" />
        <el-table-column label="价格" width="110">
          <template #default="{ row }">¥{{ money(row.price) }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="85" />
        <el-table-column label="状态" width="110">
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
        <el-table-column label="操作" width="130" fixed="right">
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
          :page-size="pageSize"
          :current-page="page"
          @current-change="(value: number) => { page = value; load() }"
        />
      </div>
    </div>

    <el-dialog v-model="dialog" :title="editingId ? '编辑门店商品' : '新增门店商品'" width="720px">
      <el-form label-width="95px">
        <div class="form-grid">
          <el-form-item label="商品名称" class="span-2">
            <el-input v-model="form.name" maxlength="200" />
          </el-form-item>
          <el-form-item label="副标题" class="span-2">
            <el-input v-model="form.subtitle" maxlength="300" />
          </el-form-item>
          <el-form-item label="分类">
            <el-select v-model="form.categoryId" style="width: 100%">
              <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="品牌">
            <el-input v-model="form.brandName" maxlength="50" placeholder="填写平台已维护的品牌" />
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
            <el-input-number v-model="form.stock" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
          <el-form-item label="上架状态">
            <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="上架" inactive-text="下架" />
          </el-form-item>
          <el-form-item label="排序">
            <el-input-number v-model="form.sortOrder" :min="0" :precision="0" style="width: 100%" />
          </el-form-item>
          <el-form-item label="主图" class="span-2">
            <el-input v-model="form.mainImage" placeholder="/images/products/p1.svg" />
          </el-form-item>
          <el-form-item label="标签" class="span-2">
            <el-input v-model="form.tags" placeholder="多个标签用英文逗号分隔" />
          </el-form-item>
          <el-form-item label="AI 摘要" class="span-2">
            <el-input v-model="form.aiSummary" type="textarea" :rows="2" />
          </el-form-item>
          <el-form-item label="商品详情" class="span-2">
            <el-input v-model="form.detail" type="textarea" :rows="4" />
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
.page-head { display: flex; align-items: center; justify-content: space-between; gap: 16px; margin-bottom: 18px; }
.page-head h2 { color: #27322c; font-size: 19px; }
.page-head p { margin-top: 5px; color: #8c948d; font-size: 11px; }
.card { padding: 18px; border: 1px solid #e8ebe6; border-radius: 13px; background: #fff; }
.toolbar { display: flex; align-items: center; gap: 9px; margin-bottom: 15px; }
.spacer { flex: 1; }
.muted { color: #8c948d; font-size: 10px; }
.product-cell { display: flex; align-items: center; gap: 10px; min-width: 0; }
.product-cell img { width: 42px; height: 42px; border-radius: 8px; object-fit: cover; background: #f2e9dd; }
.product-cell div { min-width: 0; }
.product-cell strong,.product-cell small { display: block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.product-cell strong { color: #354139; font-size: 11px; }
.product-cell small { margin-top: 4px; color: #929b94; font-size: 9px; }
.pagination { display: flex; justify-content: flex-end; padding-top: 16px; }
.form-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 0 16px; }
.span-2 { grid-column: 1 / -1; }
@media (max-width: 760px) {
  .toolbar { flex-wrap: wrap; }
  .form-grid { grid-template-columns: 1fr; }
  .span-2 { grid-column: auto; }
}
</style>

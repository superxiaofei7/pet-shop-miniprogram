<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import ProductCard from '../components/ProductCard.vue'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const loading = ref(false)
const categories = ref<any[]>([])
const brands = ref<any[]>([])
const stores = ref<any[]>([])
const products = ref<any[]>([])
const total = ref(0)
const sort = ref(String(route.query.sort || 'default'))
const priceRange = ref<[number, number]>([0, 1000])
const selectedBrand = ref<number | null>(null)
const selectedStore = ref<number | null>(route.query.storeId ? Number(route.query.storeId) : null)

const filters = reactive({
  categoryId: route.query.categoryId ? Number(route.query.categoryId) : null as number | null,
  keyword: String(route.query.keyword || ''),
  page: Number(route.query.page || 1),
  size: 12
})

const sortOptions = [
  { key: 'default', label: '综合推荐' },
  { key: 'sales', label: '销量优先' },
  { key: 'priceAsc', label: '价格从低到高' },
  { key: 'priceDesc', label: '价格从高到低' },
  { key: 'newest', label: '最新上架' }
]

const activeCategoryName = computed(() => {
  if (!filters.categoryId) return '全部商品'
  const found = categories.value.find((c) => c.id === filters.categoryId)
  return found ? found.name : '全部商品'
})

async function load() {
  loading.value = true
  try {
    const data = await api.products({
      page: filters.page,
      size: filters.size,
      categoryId: filters.categoryId || undefined,
      keyword: filters.keyword || undefined,
      brandId: selectedBrand.value || undefined,
      storeId: selectedStore.value || undefined,
      minPrice: priceRange.value[0] || undefined,
      maxPrice: priceRange.value[1] >= 1000 ? undefined : priceRange.value[1],
      sort: sort.value
    })
    products.value = data.records
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function syncRoute() {
  router.replace({
    path: '/products',
    query: {
      ...(filters.categoryId ? { categoryId: filters.categoryId } : {}),
      ...(filters.keyword ? { keyword: filters.keyword } : {}),
      ...(selectedStore.value ? { storeId: selectedStore.value } : {}),
      ...(sort.value !== 'default' ? { sort: sort.value } : {}),
      ...(filters.page > 1 ? { page: filters.page } : {})
    }
  })
}

function chooseCategory(id: number | null) {
  filters.categoryId = id
  filters.page = 1
  syncRoute()
  load()
}

function chooseSort(value: string) {
  sort.value = value
  filters.page = 1
  syncRoute()
  load()
}

function applyFilters() {
  filters.page = 1
  syncRoute()
  load()
}

function resetFilters() {
  filters.categoryId = null
  filters.keyword = ''
  selectedBrand.value = null
  selectedStore.value = null
  priceRange.value = [0, 1000]
  sort.value = 'default'
  filters.page = 1
  syncRoute()
  load()
}

function changePage(page: number) {
  filters.page = page
  syncRoute()
  load()
  window.scrollTo({ top: 220, behavior: 'smooth' })
}

async function addToCart(product: any) {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再加入购物车')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  await cartStore.add({ productId: product.id, quantity: 1 })
}

watch(
  () => route.query,
  (query) => {
    filters.categoryId = query.categoryId ? Number(query.categoryId) : null
    filters.keyword = String(query.keyword || '')
    filters.page = Number(query.page || 1)
    selectedStore.value = query.storeId ? Number(query.storeId) : null
    sort.value = String(query.sort || 'default')
    load()
  }
)

onMounted(async () => {
  const [categoryList, brandList, storeList] = await Promise.all([
    api.categories(),
    api.brands(),
    api.stores()
  ])
  categories.value = categoryList
  brands.value = brandList
  stores.value = storeList
  await load()
})
</script>

<template>
  <div class="product-list-page">
    <div class="page-hero">
      <div class="container">
        <div class="breadcrumb">
          <router-link to="/">首页</router-link>
          <span>/</span>
          <span>全部商品</span>
        </div>
        <h1 class="page-title">{{ filters.keyword ? `“${filters.keyword}” 的搜索结果` : activeCategoryName }}</h1>
        <p class="page-subtitle">
          {{ filters.keyword ? '为你找到相关商品，也可以试试 AI 语义搜索。' : '严选配方与材质，让每一次选择都更安心。' }}
        </p>
      </div>
    </div>

    <div class="container layout">
      <aside class="sidebar">
        <div class="filter-block">
          <h3>商品分类</h3>
          <button class="cat-link" :class="{ active: !filters.categoryId }" @click="chooseCategory(null)">
            全部商品
          </button>
          <button
            v-for="category in categories"
            :key="category.id"
            class="cat-link"
            :class="{ active: filters.categoryId === category.id }"
            @click="chooseCategory(category.id)"
          >
            <span>{{ category.icon }}</span>{{ category.name }}
            <small>{{ category.children?.length || '' }}</small>
          </button>
        </div>

        <div class="filter-block">
          <h3>指定商家</h3>
          <el-select v-model="selectedStore" clearable placeholder="全部商家" style="width: 100%" @change="applyFilters">
            <el-option v-for="store in stores" :key="store.id" :label="store.name" :value="store.id" />
          </el-select>
          <p class="store-hint">下单后由所选门店负责配送</p>
        </div>

        <div class="filter-block">
          <h3>价格区间</h3>
          <el-slider v-model="priceRange" range :min="0" :max="1000" :step="10" />
          <div class="price-labels">
            <span>¥{{ priceRange[0] }}</span>
            <span>{{ priceRange[1] >= 1000 ? '¥1000+' : `¥${priceRange[1]}` }}</span>
          </div>
          <button class="apply-btn" @click="applyFilters">应用筛选</button>
        </div>

        <div class="filter-block">
          <h3>品牌</h3>
          <div class="brand-list">
            <button
              v-for="brand in brands"
              :key="brand.id"
              class="brand-chip"
              :class="{ active: selectedBrand === brand.id }"
              @click="selectedBrand = selectedBrand === brand.id ? null : brand.id; applyFilters()"
            >
              {{ brand.name }}
            </button>
          </div>
        </div>

        <div class="sidebar-tip">
          <span>✦</span>
          <strong>不知道怎么选？</strong>
          <p>告诉 AI 你家毛孩子的年龄和需求，帮你挑到合适的。</p>
          <router-link to="/ai">问问 AI →</router-link>
        </div>
      </aside>

      <div class="content">
        <div class="toolbar">
          <div class="sort-tabs">
            <button
              v-for="option in sortOptions"
              :key="option.key"
              class="sort-tab"
              :class="{ active: sort === option.key }"
              @click="chooseSort(option.key)"
            >
              {{ option.label }}
            </button>
          </div>
          <div class="result-count">
            共 <strong>{{ total }}</strong> 件商品
            <button class="reset" @click="resetFilters">重置筛选</button>
          </div>
        </div>

        <div v-if="loading" class="grid">
          <el-skeleton v-for="i in 6" :key="i" animated>
            <template #template>
              <el-skeleton-item variant="image" style="width: 100%; height: 230px; border-radius: 20px" />
              <div style="padding: 14px 4px">
                <el-skeleton-item variant="h3" style="width: 70%" />
                <el-skeleton-item variant="text" style="width: 40%; margin-top: 8px" />
              </div>
            </template>
          </el-skeleton>
        </div>

        <template v-else>
          <div v-if="products.length" class="grid">
            <ProductCard v-for="product in products" :key="product.id" :product="product" @add="addToCart" />
          </div>
          <div v-else class="empty-state panel">
            <div class="emoji">🐾</div>
            <h3>没有找到相关商品</h3>
            <p>换个关键词或放宽筛选条件试试，也可以让 AI 帮你找。</p>
            <button class="btn-primary" style="margin-top: 18px" @click="resetFilters">查看全部商品</button>
          </div>

          <div v-if="total > filters.size" class="pagination">
            <el-pagination
              background
              layout="prev, pager, next"
              :total="total"
              :page-size="filters.size"
              :current-page="filters.page"
              @current-change="changePage"
            />
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<style scoped>
.breadcrumb {
  display: flex;
  gap: 8px;
  font-size: 12px;
  color: var(--ink-3);
  margin-bottom: 18px;
}

.breadcrumb a:hover {
  color: var(--coral);
}

.layout {
  display: grid;
  grid-template-columns: 230px 1fr;
  gap: 32px;
  padding: 34px 0 20px;
}

.sidebar {
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: sticky;
  top: 100px;
  align-self: start;
}

.filter-block {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 18px;
  padding: 18px;
}

.filter-block h3 {
  font-size: 14px;
  margin-bottom: 10px;
}

.store-hint {
  margin-top: 8px;
  color: var(--ink-3);
  font-size: 10px;
  line-height: 1.5;
}

.cat-link {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 9px 10px;
  border: 0;
  border-radius: 10px;
  background: transparent;
  color: var(--ink-2);
  font-size: 13px;
  cursor: pointer;
  text-align: left;
  transition: all 0.18s;
}

.cat-link:hover {
  background: var(--cream);
  color: var(--coral-deep);
}

.cat-link.active {
  background: var(--coral-soft);
  color: var(--coral-deep);
  font-weight: 700;
}

.cat-link small {
  margin-left: auto;
  font-size: 10px;
  color: var(--ink-3);
}

.price-labels {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: var(--ink-3);
  margin-top: -4px;
}

.apply-btn {
  width: 100%;
  height: 34px;
  margin-top: 12px;
  border: 1px solid var(--line);
  border-radius: 9px;
  background: #fff;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}

.apply-btn:hover {
  background: var(--ink);
  color: #fff;
  border-color: var(--ink);
}

.brand-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.brand-chip {
  padding: 6px 10px;
  border: 1px solid var(--line);
  border-radius: 8px;
  background: #fff;
  font-size: 11px;
  color: var(--ink-2);
  cursor: pointer;
}

.brand-chip.active {
  border-color: var(--coral);
  color: var(--coral-deep);
  background: var(--coral-soft);
}

.sidebar-tip {
  padding: 20px;
  border-radius: 18px;
  background: var(--ink);
  color: #d9cabb;
  font-size: 12px;
}

.sidebar-tip > span {
  color: var(--coral);
  font-size: 18px;
}

.sidebar-tip strong {
  display: block;
  color: #fff;
  font-size: 14px;
  margin-top: 6px;
}

.sidebar-tip p {
  margin: 6px 0 10px;
  line-height: 1.7;
}

.sidebar-tip a {
  color: var(--coral);
  font-weight: 700;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.sort-tabs {
  display: flex;
  gap: 4px;
  padding: 4px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: #fff;
}

.sort-tab {
  padding: 7px 14px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  font-size: 12px;
  color: var(--ink-2);
  cursor: pointer;
  white-space: nowrap;
}

.sort-tab.active {
  background: var(--ink);
  color: #fff;
  font-weight: 600;
}

.result-count {
  font-size: 12px;
  color: var(--ink-3);
}

.result-count strong {
  color: var(--coral-deep);
  font-size: 15px;
}

.reset {
  margin-left: 12px;
  border: 0;
  background: transparent;
  color: var(--ink-3);
  font-size: 12px;
  cursor: pointer;
  text-decoration: underline;
}

.grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin: 38px 0 10px;
}

@media (max-width: 1080px) {
  .grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 900px) {
  .layout {
    grid-template-columns: 1fr;
  }

  .sidebar {
    position: static;
  }

  .filter-block:nth-child(2),
  .filter-block:nth-child(3),
  .sidebar-tip {
    display: none;
  }

  .filter-block {
    padding: 14px;
  }

  .filter-block .cat-link {
    display: inline-flex;
    width: auto;
    margin: 3px;
  }
}

@media (max-width: 560px) {
  .grid {
    grid-template-columns: 1fr 1fr;
    gap: 12px;
  }

  .sort-tabs {
    overflow-x: auto;
    max-width: 100%;
  }
}
</style>

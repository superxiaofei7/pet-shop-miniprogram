<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import ProductCard from '../components/ProductCard.vue'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'
import { money } from '../utils/format'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const loading = ref(true)
const product = ref<any>(null)
const reviews = ref<any[]>([])
const related = ref<any[]>([])
const activeImage = ref('')
const activeSku = ref<any>(null)
const quantity = ref(1)
const activeTab = ref('detail')
const addLoading = ref(false)

const images = computed(() => {
  if (!product.value) return []
  const list = [product.value.mainImage, ...(product.value.images || []).map((i: any) => i.url)]
  return [...new Set(list.filter(Boolean))]
})

const currentPrice = computed(() => activeSku.value?.price ?? product.value?.price ?? 0)
const currentStock = computed(() => activeSku.value?.stock ?? product.value?.stock ?? 0)
const discount = computed(() => {
  if (!product.value?.originalPrice) return null
  return Math.round((Number(product.value.price) / Number(product.value.originalPrice)) * 10)
})

const ratingAvg = computed(() => {
  if (!reviews.value.length) return 5
  return reviews.value.reduce((sum, r) => sum + r.rating, 0) / reviews.value.length
})

const ratingBars = computed(() => {
  const counts = [5, 4, 3, 2, 1].map((star) => ({
    star,
    count: reviews.value.filter((r) => r.rating === star).length
  }))
  const max = Math.max(1, ...counts.map((c) => c.count))
  return counts.map((c) => ({ ...c, percent: (c.count / max) * 100 }))
})

async function load() {
  loading.value = true
  const id = route.params.id
  try {
    product.value = await api.product(id)
    activeImage.value = product.value.mainImage
    activeSku.value = product.value.skus?.[0] || null
    quantity.value = 1
    reviews.value = await api.productReviews(id)
    const recommend = await api.aiRecommend(8)
    related.value = recommend.filter((p: any) => String(p.id) !== String(id)).slice(0, 4)
  } finally {
    loading.value = false
  }
}

function chooseSku(sku: any) {
  activeSku.value = sku
  if (sku.stock < quantity.value) quantity.value = Math.max(1, sku.stock)
}

function changeQty(delta: number) {
  const next = quantity.value + delta
  if (next < 1) return
  if (next > currentStock.value) {
    ElMessage.warning('已达到库存上限')
    return
  }
  quantity.value = next
}

function requireLogin() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return false
  }
  return true
}

async function addToCart() {
  if (!requireLogin()) return
  addLoading.value = true
  try {
    await cartStore.add({
      productId: product.value.id,
      skuId: activeSku.value?.id,
      quantity: quantity.value
    })
  } finally {
    addLoading.value = false
  }
}

function buyNow() {
  if (!requireLogin()) return
  router.push({
    path: '/checkout',
    query: {
      productId: product.value.id,
      skuId: activeSku.value?.id,
      quantity: quantity.value
    }
  })
}

function askAi() {
  router.push({ path: '/ai', query: { q: `帮我介绍一下「${product.value.name}」，适合什么样的宠物？` } })
}

onMounted(load)
watch(() => route.params.id, load)
</script>

<template>
  <div class="detail-page">
    <div class="container">
      <div class="breadcrumb">
        <router-link to="/">首页</router-link><span>/</span>
        <router-link :to="{ path: '/products', query: { categoryId: product?.categoryId } }">
          {{ product?.categoryName || '商品' }}
        </router-link><span>/</span>
        <span class="current">{{ product?.name }}</span>
      </div>

      <div v-if="loading" class="panel loading-panel">
        <el-skeleton :rows="8" animated />
      </div>

      <template v-else-if="product">
        <div class="main-panel">
          <div class="gallery">
            <div class="main-image">
              <img :src="activeImage" :alt="product.name" />
              <span v-if="discount" class="discount-badge">{{ discount }} 折</span>
            </div>
            <div class="thumbs">
              <button
                v-for="image in images"
                :key="image"
                class="thumb"
                :class="{ active: activeImage === image }"
                @click="activeImage = image"
              >
                <img :src="image" alt="" />
              </button>
            </div>
          </div>

          <div class="info">
            <div class="tags">
              <span v-for="tag in String(product.tags || '').split(',').filter(Boolean)" :key="tag" class="tag-soft">{{ tag }}</span>
            </div>
            <h1>{{ product.name }}</h1>
            <p class="subtitle">{{ product.subtitle }}</p>
            <div class="rating-line">
              <el-rate :model-value="ratingAvg" disabled allow-half size="small" />
              <span>{{ ratingAvg.toFixed(1) }} 分</span>
              <span class="dot">·</span>
              <span>{{ product.reviewCount }} 条评价</span>
              <span class="dot">·</span>
              <span>已售 {{ product.sales }}</span>
            </div>

            <div class="seller-row">
              <span class="seller-label">配送商家</span>
              <router-link
                v-if="product.storeId"
                :to="{ path: '/products', query: { storeId: product.storeId } }"
                class="seller-name"
              >
                {{ product.storeName || '门店商家' }} · 查看该店商品
              </router-link>
              <span v-else class="seller-name">宠爱之家平台自营</span>
            </div>

            <div class="price-box">
              <div class="price-main">
                <span class="symbol">¥</span><strong>{{ money(currentPrice) }}</strong>
                <span v-if="product.originalPrice" class="original">¥{{ money(product.originalPrice) }}</span>
              </div>
              <div class="price-extra">
                <span v-if="product.memberPrice" class="member-price">
                  银卡价 ¥{{ money(product.memberPrice) }}
                </span>
                <span class="stock">库存 {{ currentStock }} 件</span>
              </div>
            </div>

            <div v-if="product.skus?.length" class="option-block">
              <div class="option-label">规格</div>
              <div class="sku-list">
                <button
                  v-for="sku in product.skus"
                  :key="sku.id"
                  class="sku-chip"
                  :class="{ active: activeSku?.id === sku.id }"
                  @click="chooseSku(sku)"
                >
                  {{ sku.skuName }}
                  <small>¥{{ money(sku.price) }}</small>
                </button>
              </div>
            </div>

            <div class="option-block">
              <div class="option-label">数量</div>
              <div class="qty-row">
                <div class="stepper">
                  <button @click="changeQty(-1)">−</button>
                  <span>{{ quantity }}</span>
                  <button @click="changeQty(1)">+</button>
                </div>
                <span class="qty-tip">单次最多购买 {{ currentStock }} 件</span>
              </div>
            </div>

            <div class="actions">
              <button class="btn-ghost cart-btn" :disabled="addLoading" @click="addToCart">
                <el-icon><ShoppingCart /></el-icon> 加入购物车
              </button>
              <button class="btn-primary buy-btn" @click="buyNow">立即购买</button>
            </div>

            <div class="assurance">
              <span><el-icon><CircleCheck /></el-icon> 正品保障</span>
              <span><el-icon><Van /></el-icon> 满 99 包邮</span>
              <span><el-icon><RefreshLeft /></el-icon> 7 天无理由</span>
              <span><el-icon><Service /></el-icon> 售后无忧</span>
            </div>
          </div>
        </div>

        <div class="ai-summary">
          <div class="ai-summary-icon">✦</div>
          <div>
            <strong>AI 帮你划重点</strong>
            <p>{{ product.aiSummary || product.subtitle }}</p>
          </div>
          <button @click="askAi">问 AI 详情 <el-icon><Right /></el-icon></button>
        </div>

        <div class="detail-grid">
          <div class="detail-main panel">
            <el-tabs v-model="activeTab">
              <el-tab-pane label="商品详情" name="detail">
                <div class="rich-detail" v-html="product.detail || '<p>暂无详情</p>'"></div>
                <div class="detail-banner">
                  <span>🐾</span>
                  <div>
                    <strong>给毛孩子更好的日常</strong>
                    <p>所有商品均经过供应商资质审核，支持批次溯源。</p>
                  </div>
                </div>
              </el-tab-pane>
              <el-tab-pane :label="`用户评价 (${product.reviewCount})`" name="reviews">
                <div v-if="!reviews.length" class="empty-state">
                  <div class="emoji">💬</div>
                  <p>还没有评价，等你来晒单～</p>
                </div>
                <template v-else>
                  <div class="review-summary">
                    <div class="review-score">
                      <strong>{{ ratingAvg.toFixed(1) }}</strong>
                      <el-rate :model-value="ratingAvg" disabled allow-half />
                      <span>{{ reviews.length }} 条真实评价</span>
                    </div>
                    <div class="review-bars">
                      <div v-for="bar in ratingBars" :key="bar.star" class="bar-row">
                        <span>{{ bar.star }} 星</span>
                        <div class="bar"><i :style="{ width: bar.percent + '%' }"></i></div>
                        <span>{{ bar.count }}</span>
                      </div>
                    </div>
                  </div>
                  <div class="review-list">
                    <div v-for="review in reviews" :key="review.id" class="review-item">
                      <el-avatar :size="38" :src="review.avatar || ''">{{ (review.nickname || '宠').slice(0, 1) }}</el-avatar>
                      <div class="review-content">
                        <div class="review-head">
                          <strong>{{ review.nickname || '宠物家长' }}</strong>
                          <el-rate :model-value="review.rating" disabled size="small" />
                          <span class="review-time">{{ review.createTime }}</span>
                        </div>
                        <p>{{ review.content }}</p>
                        <div v-if="review.reply" class="reply">商家回复：{{ review.reply }}</div>
                      </div>
                    </div>
                  </div>
                </template>
              </el-tab-pane>
              <el-tab-pane label="规格参数" name="params">
                <table class="param-table">
                  <tbody>
                    <tr><td>商品编号</td><td>PS-{{ String(product.id).padStart(5, '0') }}</td></tr>
                    <tr><td>商品分类</td><td>{{ product.categoryName }}</td></tr>
                    <tr><td>品牌</td><td>{{ product.brandName || '—' }}</td></tr>
                    <tr><td>适用宠物</td><td>猫 / 犬（详见商品说明）</td></tr>
                    <tr><td>储存方式</td><td>阴凉干燥处密封保存</td></tr>
                    <tr><td>发货时效</td><td>付款后 24 小时内</td></tr>
                  </tbody>
                </table>
              </el-tab-pane>
            </el-tabs>
          </div>

          <aside class="side">
            <div class="panel side-card">
              <h3>同类好物</h3>
              <div class="side-products">
                <div
                  v-for="item in related.slice(0, 3)"
                  :key="item.id"
                  class="side-product"
                  @click="router.push(`/product/${item.id}`)"
                >
                  <img :src="item.mainImage" :alt="item.name" />
                  <div>
                    <strong>{{ item.name }}</strong>
                    <span class="price">¥{{ money(item.price) }}</span>
                  </div>
                </div>
              </div>
            </div>
            <div class="panel side-service">
              <span class="side-emoji">🛁</span>
              <h3>需要洗护服务？</h3>
              <p>专业美容师一对一，线上一键预约到店。</p>
              <router-link to="/services">去看看 →</router-link>
            </div>
          </aside>
        </div>

        <section class="related-section">
          <div class="section-head">
            <div>
              <span class="section-kicker">YOU MAY ALSO LIKE</span>
              <h2 class="section-title">可能还喜欢</h2>
            </div>
          </div>
          <div class="related-grid">
            <ProductCard
              v-for="item in related"
              :key="item.id"
              :product="item"
              @add="(p) => cartStore.add({ productId: p.id, quantity: 1 })"
            />
          </div>
        </section>
      </template>
    </div>
  </div>
</template>

<style scoped>
.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 24px 0 18px;
  font-size: 12px;
  color: var(--ink-3);
}

.breadcrumb a:hover {
  color: var(--coral);
}

.breadcrumb .current {
  color: var(--ink-2);
  max-width: 320px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.loading-panel {
  padding: 40px;
}

.main-panel {
  display: grid;
  grid-template-columns: 0.95fr 1.05fr;
  gap: 48px;
  padding: 34px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 28px;
  box-shadow: var(--shadow-sm);
}

.gallery {
  min-width: 0;
}

.main-image {
  position: relative;
  border-radius: 22px;
  overflow: hidden;
  background: var(--sand);
  aspect-ratio: 1;
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.discount-badge {
  position: absolute;
  top: 16px;
  left: 16px;
  padding: 5px 12px;
  border-radius: 999px;
  background: rgba(43, 38, 34, 0.85);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
}

.thumbs {
  display: flex;
  gap: 10px;
  margin-top: 12px;
}

.thumb {
  width: 70px;
  height: 70px;
  padding: 0;
  border: 2px solid transparent;
  border-radius: 12px;
  overflow: hidden;
  background: var(--sand);
  cursor: pointer;
  opacity: 0.65;
}

.thumb.active {
  border-color: var(--coral);
  opacity: 1;
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.info {
  min-width: 0;
  padding-top: 6px;
}

.tags {
  display: flex;
  gap: 6px;
}

.info h1 {
  font-size: 29px;
  line-height: 1.35;
  margin-top: 12px;
  font-weight: 800;
}

.subtitle {
  color: var(--ink-3);
  margin-top: 8px;
  font-size: 14px;
}

.rating-line {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 14px;
  font-size: 12px;
  color: var(--ink-3);
}

.rating-line .dot {
  color: #cfc4b8;
}

.seller-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 13px;
  padding: 10px 12px;
  border: 1px solid var(--line);
  border-radius: 9px;
  background: #fffdfa;
  font-size: 11px;
}

.seller-label {
  flex: 0 0 auto;
  color: var(--ink-3);
}

.seller-name {
  overflow: hidden;
  color: var(--coral-deep);
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.price-box {
  margin-top: 22px;
  padding: 20px 22px;
  border-radius: 16px;
  background: linear-gradient(120deg, #fff4ee, #fffaf6);
  border: 1px solid #ffe3d5;
}

.price-main {
  display: flex;
  align-items: baseline;
  color: var(--coral-deep);
}

.price-main .symbol {
  font-size: 18px;
  font-weight: 700;
}

.price-main strong {
  font-size: 40px;
  line-height: 1;
  font-weight: 900;
  letter-spacing: -1px;
}

.price-main .original {
  margin-left: 12px;
  font-size: 14px;
  color: var(--ink-3);
  text-decoration: line-through;
}

.price-extra {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 12px;
}

.member-price {
  color: #a06a2c;
  background: #fdf0d8;
  padding: 2px 8px;
  border-radius: 6px;
}

.stock {
  color: var(--ink-3);
}

.option-block {
  margin-top: 22px;
}

.option-label {
  font-size: 12px;
  color: var(--ink-3);
  margin-bottom: 9px;
}

.sku-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.sku-chip {
  padding: 9px 14px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: #fff;
  font-size: 12px;
  color: var(--ink-2);
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
  transition: all 0.18s;
}

.sku-chip small {
  color: var(--coral-deep);
  font-weight: 700;
}

.sku-chip.active {
  border-color: var(--coral);
  background: var(--coral-soft);
  color: var(--coral-deep);
}

.qty-row {
  display: flex;
  align-items: center;
  gap: 14px;
}

.stepper {
  display: flex;
  align-items: center;
  border: 1px solid var(--line);
  border-radius: 10px;
  overflow: hidden;
}

.stepper button {
  width: 36px;
  height: 36px;
  border: 0;
  background: #faf6f0;
  font-size: 16px;
  cursor: pointer;
  color: var(--ink-2);
}

.stepper span {
  width: 46px;
  text-align: center;
  font-weight: 600;
  font-size: 13px;
}

.qty-tip {
  font-size: 11px;
  color: var(--ink-3);
}

.actions {
  display: flex;
  gap: 12px;
  margin-top: 28px;
}

.cart-btn {
  flex: 1;
  border-color: var(--coral);
  color: var(--coral-deep);
}

.buy-btn {
  flex: 1.3;
}

.assurance {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  margin-top: 22px;
  padding-top: 18px;
  border-top: 1px dashed var(--line);
  font-size: 11px;
  color: var(--ink-3);
}

.assurance span {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.ai-summary {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 20px;
  padding: 18px 22px;
  border-radius: 18px;
  background: #fff;
  border: 1px solid var(--line);
  box-shadow: var(--shadow-sm);
}

.ai-summary-icon {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: var(--teal-soft);
  color: var(--teal);
  display: grid;
  place-items: center;
  font-size: 20px;
  flex-shrink: 0;
}

.ai-summary strong {
  font-size: 13px;
}

.ai-summary p {
  color: var(--ink-2);
  font-size: 12.5px;
  margin-top: 2px;
  line-height: 1.6;
}

.ai-summary button {
  margin-left: auto;
  flex-shrink: 0;
  border: 0;
  background: transparent;
  color: var(--teal);
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 24px;
  margin-top: 24px;
}

.detail-main {
  padding: 12px 30px 30px;
}

.rich-detail {
  padding: 10px 0 20px;
  color: var(--ink-2);
  line-height: 1.9;
  font-size: 14px;
}

.rich-detail :deep(p) {
  margin: 0 0 12px;
}

.detail-banner {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  border-radius: 16px;
  background: var(--cream);
}

.detail-banner > span {
  font-size: 30px;
}

.detail-banner strong {
  display: block;
  margin-bottom: 2px;
}

.detail-banner p {
  color: var(--ink-3);
  font-size: 12px;
}

.review-summary {
  display: grid;
  grid-template-columns: 180px 1fr;
  gap: 30px;
  padding: 20px;
  background: var(--cream);
  border-radius: 16px;
  margin: 8px 0 10px;
}

.review-score {
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.review-score strong {
  font-size: 42px;
  font-weight: 900;
  color: var(--coral-deep);
  line-height: 1;
}

.review-score span {
  font-size: 11px;
  color: var(--ink-3);
}

.bar-row {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 11px;
  color: var(--ink-3);
  margin-bottom: 5px;
}

.bar {
  flex: 1;
  height: 6px;
  background: #fff;
  border-radius: 999px;
  overflow: hidden;
}

.bar i {
  display: block;
  height: 100%;
  background: var(--coral);
  border-radius: 999px;
}

.review-item {
  display: flex;
  gap: 12px;
  padding: 18px 0;
  border-bottom: 1px dashed var(--line);
}

.review-content {
  flex: 1;
}

.review-head {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.review-head strong {
  font-size: 13px;
}

.review-time {
  margin-left: auto;
  font-size: 11px;
  color: var(--ink-3);
}

.review-content p {
  font-size: 13px;
  color: var(--ink-2);
  margin-top: 6px;
  line-height: 1.7;
}

.reply {
  margin-top: 8px;
  padding: 8px 12px;
  border-radius: 8px;
  background: var(--cream);
  font-size: 12px;
  color: var(--ink-3);
}

.param-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.param-table td {
  padding: 12px 16px;
  border-bottom: 1px solid var(--line);
}

.param-table td:first-child {
  width: 150px;
  color: var(--ink-3);
  background: var(--cream);
}

.side {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.side-card {
  padding: 20px;
}

.side-card h3 {
  font-size: 15px;
  margin-bottom: 14px;
}

.side-products {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.side-product {
  display: flex;
  gap: 10px;
  cursor: pointer;
}

.side-product img {
  width: 58px;
  height: 58px;
  border-radius: 10px;
  object-fit: cover;
  background: var(--sand);
}

.side-product strong {
  font-size: 12px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.side-product .price {
  font-size: 13px;
  display: block;
  margin-top: 4px;
}

.side-service {
  padding: 22px;
  background: var(--teal-soft);
  border-color: #cfe9e3;
}

.side-emoji {
  font-size: 26px;
}

.side-service h3 {
  font-size: 15px;
  margin-top: 6px;
}

.side-service p {
  font-size: 12px;
  color: var(--ink-2);
  margin: 6px 0 10px;
}

.side-service a {
  font-size: 12px;
  font-weight: 700;
  color: var(--teal-deep);
}

.related-section {
  padding: 54px 0 20px;
}

.related-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

@media (max-width: 1000px) {
  .main-panel {
    grid-template-columns: 1fr;
    gap: 28px;
  }

  .gallery {
    max-width: 520px;
  }

  .detail-grid {
    grid-template-columns: 1fr;
  }

  .side {
    flex-direction: row;
  }

  .side > * {
    flex: 1;
  }

  .related-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .main-panel {
    padding: 18px;
  }

  .info h1 {
    font-size: 22px;
  }

  .price-main strong {
    font-size: 32px;
  }

  .actions {
    flex-direction: column;
  }

  .ai-summary {
    align-items: flex-start;
  }

  .ai-summary button {
    display: none;
  }

  .review-summary {
    grid-template-columns: 1fr;
  }

  .side {
    flex-direction: column;
  }

  .detail-main {
    padding: 8px 16px 20px;
  }
}
</style>

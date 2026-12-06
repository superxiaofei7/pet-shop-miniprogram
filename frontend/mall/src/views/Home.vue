<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import ProductCard from '../components/ProductCard.vue'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'

const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()
const loading = ref(true)
const home = ref<any>({ categories: [], hotProducts: [], services: [], brands: [], announcements: [] })

onMounted(async () => {
  try {
    home.value = await api.home()
  } finally {
    loading.value = false
  }
})

async function addToCart(product: any) {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再加入购物车')
    router.push({ path: '/login', query: { redirect: '/' } })
    return
  }
  await cartStore.add({ productId: product.id, quantity: 1 })
}

function goCategory(id: number) {
  router.push({ path: '/products', query: { categoryId: id } })
}
</script>

<template>
  <div class="home">
    <section class="hero">
      <div class="container hero-grid">
        <div class="hero-copy">
          <div class="hero-kicker">
            <span class="dot"></span>
            宠爱之家 · 一站式宠物生活
          </div>
          <h1>
            把每一份宠爱<br />
            都送到<span class="mark">毛孩子</span>身边
          </h1>
          <p class="hero-desc">
            精选全球好粮与安心用品，连接专业洗护、寄养与医疗门店。<br />
            还有 7×24 小时 AI 养宠助手，懂商品，更懂你的猫狗。
          </p>
          <div class="hero-actions">
            <button class="btn-primary" @click="router.push('/products')">
              去逛逛
              <el-icon><Right /></el-icon>
            </button>
            <button class="btn-ghost" @click="router.push('/ai')">
              <span class="spark">✦</span> 问问 AI 助手
            </button>
          </div>
          <div class="hero-stats">
            <div><strong>12,000+</strong><span>精选商品</span></div>
            <div class="divider"></div>
            <div><strong>98.6%</strong><span>用户好评</span></div>
            <div class="divider"></div>
            <div><strong>30 min</strong><span>同城极速达</span></div>
          </div>
        </div>

        <div class="hero-visual">
          <div class="hero-blob"></div>
          <div class="hero-image-wrap">
            <img src="/images/hero-pet.svg" alt="宠物插画" />
          </div>
          <div class="float-card float-ai">
            <span class="float-icon">✦</span>
            <div>
              <strong>AI 营养师</strong>
              <small>已为 3,286 只宠物定制食谱</small>
            </div>
          </div>
          <div class="float-card float-review">
            <div class="stars">★★★★★</div>
            <strong>「奶糖超爱吃！」</strong>
            <small>来自 1,208 条真实评价</small>
          </div>
          <div class="float-card float-delivery">
            <span class="float-icon teal">🚚</span>
            <div>
              <strong>满 99 包邮</strong>
              <small>顺丰冷链 · 次日达</small>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="category-band">
      <div class="container">
        <div v-if="loading" class="category-skeleton">
          <el-skeleton :rows="1" animated />
        </div>
        <div v-else class="category-grid">
          <button
            v-for="category in home.categories"
            :key="category.id"
            class="category-item"
            @click="goCategory(category.id)"
          >
            <span class="category-icon">{{ category.icon || '🐾' }}</span>
            <span class="category-name">{{ category.name }}</span>
          </button>
        </div>
      </div>
    </section>

    <section class="section hot-section">
      <div class="container">
        <div class="section-head">
          <div>
            <span class="section-kicker">BEST SELLERS</span>
            <h2 class="section-title">毛孩子都在囤的爆款</h2>
            <p class="section-desc">基于真实销量与复购数据，替你筛掉选择困难。</p>
          </div>
          <router-link to="/products?sort=sales" class="link-more">
            查看全部 <el-icon><Right /></el-icon>
          </router-link>
        </div>

        <div v-if="loading" class="product-grid">
          <el-skeleton v-for="i in 4" :key="i" animated>
            <template #template>
              <el-skeleton-item variant="image" style="width: 100%; height: 220px; border-radius: 20px" />
              <div style="padding: 14px 4px">
                <el-skeleton-item variant="h3" style="width: 70%" />
                <el-skeleton-item variant="text" style="width: 40%; margin-top: 8px" />
              </div>
            </template>
          </el-skeleton>
        </div>
        <div v-else class="product-grid">
          <ProductCard
            v-for="product in home.hotProducts"
            :key="product.id"
            :product="product"
            @add="addToCart"
          />
        </div>
      </div>
    </section>

    <section class="section ai-section">
      <div class="container">
        <div class="ai-banner">
          <div class="ai-banner-copy">
            <span class="ai-pill">AI PET ASSISTANT</span>
            <h2>不确定买什么？<br />让 AI 帮你做决定。</h2>
            <p>描述你家毛孩子的品种、年龄和需求，AI 会结合商品库与养宠知识，给出更靠谱的建议。</p>
            <div class="ai-points">
              <span>✓ 语义搜索「适合幼猫的猫粮」</span>
              <span>✓ 商品成分与适口性解读</span>
              <span>✓ 7×24 小时售后与养宠问答</span>
            </div>
            <button class="ai-cta" @click="router.push('/ai')">
              开始对话 <el-icon><Right /></el-icon>
            </button>
          </div>
          <div class="ai-chat-demo">
            <div class="chat-head">
              <span class="chat-avatar">🐾</span>
              <div>
                <strong>宠爱 AI 助手</strong>
                <small><i></i> 在线 · 平均 1.2s 响应</small>
              </div>
            </div>
            <div class="bubble user">我家 3 个月的英短，最近有点软便，吃什么好？</div>
            <div class="bubble ai">
              3 个月幼猫肠胃比较娇嫩，建议先换成易消化的幼猫粮，并补充益生菌。皇家 K36 和这款宠物益生菌都比较适合，换粮记得用 7 天过渡法～
              <div class="chat-products">
                <span>皇家 K36 幼猫粮</span>
                <span>宠物益生菌 30 袋</span>
              </div>
            </div>
            <div class="chat-input">
              <span>继续问点什么…</span>
              <button>发送</button>
            </div>
          </div>
        </div>
      </div>
    </section>

    <section class="section service-section">
      <div class="container">
        <div class="section-head">
          <div>
            <span class="section-kicker">GROOMING &amp; CARE</span>
            <h2 class="section-title">不止卖货，更照顾它的每一天</h2>
            <p class="section-desc">专业门店、持证美容师与兽医，在线预约到店服务。</p>
          </div>
          <router-link to="/services" class="link-more">
            全部服务 <el-icon><Right /></el-icon>
          </router-link>
        </div>
        <div class="service-grid">
          <article
            v-for="service in home.services"
            :key="service.id"
            class="service-card"
            @click="router.push(`/service/${service.id}`)"
          >
            <div class="service-img">
              <img :src="service.image" :alt="service.name" />
            </div>
            <div class="service-body">
              <span class="tag-soft">{{ service.category }}</span>
              <h3>{{ service.name }}</h3>
              <p>{{ service.subtitle }}</p>
              <div class="service-meta">
                <span class="price"><span class="price-symbol">¥</span>{{ Number(service.price).toFixed(0) }}</span>
                <span>{{ service.duration }} 分钟</span>
                <span>已售 {{ service.sales }}</span>
              </div>
            </div>
          </article>
        </div>
      </div>
    </section>

    <section class="section brand-section">
      <div class="container brand-grid">
        <div class="brand-copy">
          <span class="section-kicker">TRUSTED BRANDS</span>
          <h2 class="section-title">只和认真做宠物的品牌合作</h2>
          <p>每一款上架商品都经过资质审核与成分初筛。我们相信，长期主义比低价更重要。</p>
          <div class="brands">
            <span v-for="brand in home.brands" :key="brand.id">{{ brand.name }}</span>
          </div>
        </div>
        <div class="notice-card">
          <div class="notice-head">
            <span class="notice-icon">📣</span>
            <h3>商城公告</h3>
          </div>
          <ul>
            <li v-for="(notice, index) in home.announcements" :key="index">
              <span class="notice-dot"></span>{{ notice }}
            </li>
          </ul>
          <router-link to="/coupons" class="notice-link">去领券中心 →</router-link>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.hero {
  position: relative;
  padding: 54px 0 70px;
  overflow: hidden;
  background:
    radial-gradient(circle at 84% 24%, rgba(255, 122, 89, 0.18), transparent 38%),
    radial-gradient(circle at 8% 78%, rgba(47, 158, 143, 0.14), transparent 34%),
    var(--cream);
}

.hero::after {
  content: '';
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(43, 38, 34, 0.08) 1px, transparent 1px);
  background-size: 26px 26px;
  opacity: 0.35;
  pointer-events: none;
  mask-image: linear-gradient(to bottom, transparent, #000 30%, transparent);
}

.hero-grid {
  position: relative;
  z-index: 2;
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  gap: 40px;
  align-items: center;
}

.hero-kicker {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 14px 6px 9px;
  border-radius: 999px;
  background: #fff;
  border: 1px solid var(--line);
  font-size: 12px;
  font-weight: 600;
  color: var(--ink-2);
  box-shadow: var(--shadow-sm);
}

.hero-kicker .dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--teal);
}

h1 {
  margin: 22px 0 18px;
  font-size: clamp(38px, 4.6vw, 62px);
  line-height: 1.14;
  font-weight: 900;
  letter-spacing: -2px;
}

.mark {
  position: relative;
  color: var(--coral-deep);
  white-space: nowrap;
}

.mark::after {
  content: '';
  position: absolute;
  left: -2px;
  right: -2px;
  bottom: 4px;
  height: 10px;
  background: rgba(255, 122, 89, 0.22);
  border-radius: 4px;
  z-index: -1;
}

.hero-desc {
  color: var(--ink-2);
  font-size: 15px;
  line-height: 1.9;
  max-width: 500px;
}

.hero-actions {
  display: flex;
  gap: 14px;
  margin-top: 28px;
  flex-wrap: wrap;
}

.spark {
  color: var(--coral);
}

.hero-stats {
  display: flex;
  align-items: center;
  gap: 22px;
  margin-top: 38px;
}

.hero-stats div {
  display: flex;
  flex-direction: column;
}

.hero-stats strong {
  font-size: 21px;
  font-weight: 800;
}

.hero-stats span {
  font-size: 11px;
  color: var(--ink-3);
  margin-top: 2px;
}

.hero-stats .divider {
  width: 1px;
  height: 32px;
  background: var(--line);
}

.hero-visual {
  position: relative;
  min-height: 470px;
  display: grid;
  place-items: center;
}

.hero-blob {
  position: absolute;
  width: 92%;
  aspect-ratio: 1;
  border-radius: 46% 54% 58% 42% / 48% 42% 58% 52%;
  background: linear-gradient(145deg, #ffd9c9, #f8c7b1 55%, #ffb59b);
  animation: blob 12s ease-in-out infinite alternate;
}

@keyframes blob {
  to {
    border-radius: 56% 44% 45% 55% / 42% 56% 44% 58%;
    transform: rotate(4deg) scale(1.02);
  }
}

.hero-image-wrap {
  position: relative;
  z-index: 2;
  width: 80%;
  filter: drop-shadow(0 28px 40px rgba(150, 82, 50, 0.22));
}

.hero-image-wrap img {
  width: 100%;
}

.float-card {
  position: absolute;
  z-index: 3;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: var(--shadow-md);
  border: 1px solid rgba(255, 255, 255, 0.8);
  animation: floaty 5s ease-in-out infinite;
}

.float-card strong {
  display: block;
  font-size: 13px;
}

.float-card small {
  display: block;
  color: var(--ink-3);
  font-size: 10px;
  margin-top: 2px;
}

.float-icon {
  width: 36px;
  height: 36px;
  border-radius: 12px;
  display: grid;
  place-items: center;
  background: var(--coral-soft);
  color: var(--coral-deep);
  font-size: 16px;
}

.float-icon.teal {
  background: var(--teal-soft);
  color: var(--teal);
}

.float-ai {
  top: 6%;
  left: -2%;
}

.float-review {
  right: -3%;
  top: 34%;
  display: block;
  animation-delay: -1.8s;
}

.float-review .stars {
  color: #f5a623;
  letter-spacing: 2px;
  font-size: 11px;
  margin-bottom: 4px;
}

.float-delivery {
  left: 2%;
  bottom: 8%;
  animation-delay: -3s;
}

@keyframes floaty {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.category-band {
  position: relative;
  z-index: 3;
  margin-top: -28px;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(9, 1fr);
  gap: 8px;
  padding: 18px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 24px;
  box-shadow: var(--shadow-md);
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 14px 4px;
  border: 0;
  border-radius: 16px;
  background: transparent;
  cursor: pointer;
  transition: background 0.2s, transform 0.2s;
}

.category-item:hover {
  background: var(--cream);
  transform: translateY(-3px);
}

.category-icon {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  font-size: 24px;
  background: linear-gradient(145deg, #fff3ec, #ffe3d7);
}

.category-item:nth-child(even) .category-icon {
  background: linear-gradient(145deg, #eef8f5, #ddf0eb);
}

.category-name {
  font-size: 12px;
  font-weight: 600;
  color: var(--ink-2);
}

.hot-section {
  padding-bottom: 20px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 22px;
}

.ai-section {
  padding-bottom: 30px;
}

.ai-banner {
  position: relative;
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  gap: 40px;
  align-items: center;
  padding: 52px 54px;
  border-radius: 32px;
  background:
    radial-gradient(circle at 20% 0%, rgba(255, 122, 89, 0.22), transparent 45%),
    #241f1b;
  color: #f6ede2;
  overflow: hidden;
}

.ai-banner::after {
  content: '宠';
  position: absolute;
  right: 34%;
  top: -40px;
  font-size: 240px;
  font-weight: 900;
  color: rgba(255, 255, 255, 0.03);
  pointer-events: none;
}

.ai-pill {
  display: inline-block;
  padding: 5px 12px;
  border-radius: 999px;
  border: 1px solid rgba(255, 122, 89, 0.4);
  color: #ffb59b;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 2px;
}

.ai-banner h2 {
  font-size: 36px;
  line-height: 1.25;
  margin: 16px 0 14px;
  font-weight: 800;
}

.ai-banner p {
  color: #b9aa99;
  font-size: 14px;
  line-height: 1.9;
  max-width: 440px;
}

.ai-points {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin: 20px 0 26px;
  color: #d9cabb;
  font-size: 13px;
}

.ai-cta {
  height: 46px;
  padding: 0 24px;
  border: 0;
  border-radius: 999px;
  background: var(--coral);
  color: #fff;
  font-weight: 700;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.ai-chat-demo {
  position: relative;
  z-index: 2;
  background: #fff;
  color: var(--ink);
  border-radius: 24px;
  padding: 20px;
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.35);
}

.chat-head {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--line);
}

.chat-avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: var(--coral-soft);
  display: grid;
  place-items: center;
  font-size: 18px;
}

.chat-head strong {
  display: block;
  font-size: 14px;
}

.chat-head small {
  font-size: 10px;
  color: var(--ink-3);
  display: flex;
  align-items: center;
  gap: 4px;
}

.chat-head i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #3ec28f;
  display: inline-block;
}

.bubble {
  max-width: 88%;
  padding: 12px 14px;
  border-radius: 14px;
  font-size: 12.5px;
  line-height: 1.7;
  margin-top: 12px;
}

.bubble.user {
  margin-left: auto;
  background: var(--coral);
  color: #fff;
  border-bottom-right-radius: 4px;
}

.bubble.ai {
  background: var(--cream);
  border-bottom-left-radius: 4px;
}

.chat-products {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  margin-top: 10px;
}

.chat-products span {
  padding: 5px 9px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 8px;
  font-size: 10px;
  color: var(--coral-deep);
}

.chat-input {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 14px;
  height: 42px;
  padding: 0 6px 0 14px;
  border-radius: 12px;
  border: 1px solid var(--line);
  color: #b3a89c;
  font-size: 12px;
}

.chat-input button {
  height: 32px;
  padding: 0 16px;
  border: 0;
  border-radius: 8px;
  background: var(--ink);
  color: #fff;
  font-size: 11px;
  font-weight: 600;
}

.service-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 22px;
}

.service-card {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.25s, box-shadow 0.25s;
}

.service-card:hover {
  transform: translateY(-5px);
  box-shadow: var(--shadow-md);
}

.service-img {
  aspect-ratio: 1.45;
  background: var(--sand);
  overflow: hidden;
}

.service-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.service-card:hover .service-img img {
  transform: scale(1.05);
}

.service-body {
  padding: 16px 18px 18px;
}

.service-body h3 {
  margin: 8px 0 4px;
  font-size: 16px;
}

.service-body p {
  color: var(--ink-3);
  font-size: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.service-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
  font-size: 11px;
  color: var(--ink-3);
}

.service-meta .price {
  font-size: 19px;
}

.brand-section {
  padding-bottom: 30px;
}

.brand-grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 40px;
  align-items: center;
}

.brand-copy p {
  color: var(--ink-3);
  margin-top: 12px;
  max-width: 520px;
}

.brands {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 22px;
}

.brands span {
  padding: 8px 16px;
  border-radius: 999px;
  border: 1px solid var(--line);
  background: #fff;
  font-size: 12px;
  font-weight: 600;
  color: var(--ink-2);
}

.notice-card {
  padding: 28px;
  border-radius: 24px;
  background: #fff;
  border: 1px solid var(--line);
  box-shadow: var(--shadow-sm);
}

.notice-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.notice-icon {
  font-size: 20px;
}

.notice-head h3 {
  font-size: 17px;
}

.notice-card li {
  display: flex;
  gap: 10px;
  padding: 12px 0;
  border-bottom: 1px dashed var(--line);
  font-size: 13px;
  color: var(--ink-2);
  line-height: 1.6;
}

.notice-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--coral);
  margin-top: 8px;
  flex-shrink: 0;
}

.notice-link {
  display: inline-block;
  margin-top: 16px;
  color: var(--coral-deep);
  font-size: 12px;
  font-weight: 700;
}

.category-skeleton {
  background: #fff;
  padding: 24px;
  border-radius: 24px;
}

@media (max-width: 1080px) {
  .product-grid,
  .service-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .category-grid {
    grid-template-columns: repeat(5, 1fr);
  }

  .hero-grid {
    grid-template-columns: 1fr 0.9fr;
  }
}

@media (max-width: 900px) {
  .hero {
    padding-top: 30px;
  }

  .hero-grid,
  .ai-banner,
  .brand-grid {
    grid-template-columns: 1fr;
  }

  .hero-visual {
    min-height: 360px;
    margin-top: 10px;
  }

  .float-review {
    right: 0;
  }

  .category-grid {
    grid-template-columns: repeat(5, 1fr);
  }

  .product-grid,
  .service-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 14px;
  }

  .ai-banner {
    padding: 32px 24px;
  }

  .ai-banner h2 {
    font-size: 28px;
  }
}

@media (max-width: 560px) {
  .category-grid {
    grid-template-columns: repeat(4, 1fr);
  }

  .category-icon {
    width: 44px;
    height: 44px;
    font-size: 20px;
  }

  .hero-stats {
    gap: 14px;
  }

  .hero-stats strong {
    font-size: 17px;
  }

  .product-grid,
  .service-grid {
    grid-template-columns: 1fr 1fr;
  }

  .ai-float-text {
    display: none;
  }
}
</style>

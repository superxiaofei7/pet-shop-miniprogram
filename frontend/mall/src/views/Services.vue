<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../api'
import { money } from '../utils/format'

const router = useRouter()
const loading = ref(true)
const services = ref<any[]>([])
const stores = ref<any[]>([])
const activeCategory = ref('全部')

const categories = computed(() => ['全部', ...new Set(services.value.map((s) => s.category))])
const filtered = computed(() =>
  activeCategory.value === '全部' ? services.value : services.value.filter((s) => s.category === activeCategory.value)
)

onMounted(async () => {
  try {
    const [serviceList, storeList] = await Promise.all([api.services(), api.stores()])
    services.value = serviceList
    stores.value = storeList
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="services-page">
    <section class="service-hero">
      <div class="container hero-grid">
        <div class="hero-copy">
          <span class="section-kicker">GROOMING &amp; CARE</span>
          <h1>专业呵护，<br />让毛孩子<span class="mark">体面又舒服</span></h1>
          <p>持证美容师、执业兽医与寄养管家，提供洗护、寄养、体检、训练与上门服务。线上一键预约，到店无需等待。</p>
          <div class="hero-tags">
            <span>✓ 全程可视化</span>
            <span>✓ 低敏洗护用品</span>
            <span>✓ 不满意可重做</span>
          </div>
        </div>
        <div class="hero-image">
          <img src="/images/services/s1.svg" alt="宠物洗护" />
          <div class="hero-sticker">今日可约 <strong>12</strong> 个时段</div>
        </div>
      </div>
    </section>

    <section class="section">
      <div class="container">
        <div class="section-head">
          <div>
            <span class="section-kicker">SERVICE MENU</span>
            <h2 class="section-title">服务项目</h2>
          </div>
          <div class="filter-chips">
            <button
              v-for="category in categories"
              :key="category"
              class="chip"
              :class="{ active: activeCategory === category }"
              @click="activeCategory = category"
            >
              {{ category }}
            </button>
          </div>
        </div>

        <div v-if="loading" class="service-grid">
          <el-skeleton v-for="i in 3" :key="i" animated>
            <template #template>
              <el-skeleton-item variant="image" style="width: 100%; height: 220px; border-radius: 20px" />
              <div style="padding: 14px 4px"><el-skeleton-item variant="h3" style="width: 60%" /></div>
            </template>
          </el-skeleton>
        </div>

        <div v-else class="service-grid">
          <article
            v-for="service in filtered"
            :key="service.id"
            class="service-card"
            @click="router.push(`/service/${service.id}`)"
          >
            <div class="card-image">
              <img :src="service.image" :alt="service.name" />
              <span class="category-tag">{{ service.category }}</span>
              <span class="duration-tag">约 {{ service.duration }} 分钟</span>
            </div>
            <div class="card-body">
              <h3>{{ service.name }}</h3>
              <p>{{ service.subtitle }}</p>
              <div class="card-meta">
                <div>
                  <span class="price"><small>¥</small>{{ money(service.price) }}</span>
                  <span class="original" v-if="service.originalPrice">¥{{ money(service.originalPrice) }}</span>
                </div>
                <span class="sales">已服务 {{ service.sales }} 次</span>
              </div>
              <button class="book-btn">立即预约 <el-icon><Right /></el-icon></button>
            </div>
          </article>
        </div>
      </div>
    </section>

    <section class="section process-section">
      <div class="container">
        <div class="section-head">
          <div>
            <span class="section-kicker">HOW IT WORKS</span>
            <h2 class="section-title">预约流程，简单四步</h2>
          </div>
        </div>
        <div class="process-grid">
          <div class="process-item">
            <span class="process-no">01</span>
            <div class="process-icon">🔍</div>
            <h3>选择服务</h3>
            <p>按需求挑选洗护、寄养、体检或训练项目。</p>
          </div>
          <div class="process-item">
            <span class="process-no">02</span>
            <div class="process-icon">📅</div>
            <h3>选择门店与时段</h3>
            <p>查看实时可约时段，选择心仪的美容师。</p>
          </div>
          <div class="process-item">
            <span class="process-no">03</span>
            <div class="process-icon">🛁</div>
            <h3>到店享受服务</h3>
            <p>出示预约码，全程可视化，安心又省心。</p>
          </div>
          <div class="process-item">
            <span class="process-no">04</span>
            <div class="process-icon">⭐</div>
            <h3>评价返积分</h3>
            <p>服务完成后评价，得 20 积分下次抵扣。</p>
          </div>
        </div>
      </div>
    </section>

    <section class="section">
      <div class="container">
        <div class="section-head">
          <div>
            <span class="section-kicker">OUR STORES</span>
            <h2 class="section-title">线下门店</h2>
            <p class="section-desc">到店前建议提前预约，减少等待时间。</p>
          </div>
        </div>
        <div class="store-grid">
          <div v-for="store in stores" :key="store.id" class="store-card">
            <img :src="store.image" :alt="store.name" />
            <div class="store-overlay">
              <h3>{{ store.name }}</h3>
              <p>{{ store.address }}</p>
              <div class="store-meta">
                <span>🕘 {{ store.businessHours }}</span>
                <span>📞 {{ store.phone }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.service-hero {
  padding: 56px 0 64px;
  background:
    radial-gradient(circle at 80% 20%, rgba(47, 158, 143, 0.15), transparent 40%),
    radial-gradient(circle at 5% 80%, rgba(255, 122, 89, 0.13), transparent 40%),
    var(--cream);
}

.hero-grid {
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 40px;
  align-items: center;
}

.hero-copy h1 {
  font-size: clamp(34px, 4vw, 52px);
  line-height: 1.2;
  font-weight: 900;
  letter-spacing: -1.5px;
  margin: 14px 0;
}

.mark {
  color: var(--teal);
  position: relative;
}

.mark::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: 3px;
  height: 9px;
  background: rgba(47, 158, 143, 0.18);
  border-radius: 4px;
  z-index: -1;
}

.hero-copy p {
  color: var(--ink-2);
  font-size: 14px;
  line-height: 1.9;
  max-width: 500px;
}

.hero-tags {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 22px;
}

.hero-tags span {
  padding: 6px 12px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 999px;
  font-size: 11px;
  color: var(--ink-2);
}

.hero-image {
  position: relative;
  border-radius: 28px;
  overflow: hidden;
  aspect-ratio: 1.25;
  box-shadow: var(--shadow-md);
}

.hero-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hero-sticker {
  position: absolute;
  left: 20px;
  bottom: 20px;
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.94);
  border-radius: 12px;
  font-size: 12px;
  color: var(--ink-2);
  box-shadow: var(--shadow-sm);
}

.hero-sticker strong {
  color: var(--coral-deep);
  font-size: 18px;
}

.filter-chips {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
}

.chip {
  padding: 7px 16px;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: #fff;
  font-size: 12px;
  color: var(--ink-2);
  cursor: pointer;
}

.chip.active {
  background: var(--ink);
  color: #fff;
  border-color: var(--ink);
}

.service-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 22px;
}

.service-card {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 22px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.25s, box-shadow 0.25s;
}

.service-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-md);
}

.card-image {
  position: relative;
  aspect-ratio: 1.6;
  overflow: hidden;
  background: var(--sand);
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s;
}

.service-card:hover .card-image img {
  transform: scale(1.05);
}

.category-tag {
  position: absolute;
  left: 14px;
  top: 14px;
  padding: 4px 10px;
  border-radius: 999px;
  background: rgba(43, 38, 34, 0.82);
  color: #fff;
  font-size: 10px;
  font-weight: 600;
}

.duration-tag {
  position: absolute;
  right: 14px;
  bottom: 14px;
  padding: 4px 9px;
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.92);
  font-size: 10px;
  color: var(--ink-2);
}

.card-body {
  padding: 20px;
}

.card-body h3 {
  font-size: 17px;
  font-weight: 700;
}

.card-body > p {
  color: var(--ink-3);
  font-size: 12px;
  margin-top: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-meta {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-top: 14px;
}

.price {
  font-size: 24px;
  color: var(--coral-deep);
  font-weight: 900;
}

.price small {
  font-size: 13px;
}

.original {
  font-size: 11px;
  color: var(--ink-3);
  text-decoration: line-through;
  margin-left: 6px;
}

.sales {
  font-size: 10px;
  color: var(--ink-3);
}

.book-btn {
  width: 100%;
  height: 38px;
  margin-top: 16px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: #fff;
  color: var(--ink-2);
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  transition: all 0.2s;
}

.service-card:hover .book-btn {
  background: var(--coral);
  border-color: var(--coral);
  color: #fff;
}

.process-section {
  background: #fff;
  border-top: 1px solid var(--line);
  border-bottom: 1px solid var(--line);
}

.process-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.process-item {
  position: relative;
  padding: 26px 22px;
  border: 1px solid var(--line);
  border-radius: 18px;
  background: var(--cream);
}

.process-no {
  position: absolute;
  right: 18px;
  top: 16px;
  font-size: 32px;
  font-weight: 900;
  color: rgba(43, 38, 34, 0.07);
  line-height: 1;
}

.process-icon {
  font-size: 26px;
}

.process-item h3 {
  margin-top: 12px;
  font-size: 15px;
}

.process-item p {
  color: var(--ink-3);
  font-size: 12px;
  margin-top: 6px;
  line-height: 1.7;
}

.store-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.store-card {
  position: relative;
  border-radius: 22px;
  overflow: hidden;
  aspect-ratio: 2.1;
  background: var(--sand);
}

.store-card img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.store-overlay {
  position: absolute;
  inset: auto 0 0 0;
  padding: 40px 24px 22px;
  background: linear-gradient(transparent, rgba(20, 16, 13, 0.85));
  color: #fff;
}

.store-overlay h3 {
  font-size: 18px;
}

.store-overlay p {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.72);
  margin-top: 3px;
}

.store-meta {
  display: flex;
  gap: 16px;
  margin-top: 10px;
  font-size: 10px;
  color: rgba(255, 255, 255, 0.85);
}

@media (max-width: 900px) {
  .hero-grid,
  .service-grid {
    grid-template-columns: 1fr;
  }

  .service-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .process-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .store-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .service-grid {
    grid-template-columns: 1fr;
  }

  .process-grid {
    grid-template-columns: 1fr;
  }
}
</style>

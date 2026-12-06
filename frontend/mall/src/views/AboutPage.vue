<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api'

const route = useRoute()
const router = useRouter()
const stores = ref<any[]>([])
const storesLoading = ref(false)
const storesError = ref('')

const pages: Record<string, { title: string; subtitle: string }> = {
  brand: {
    title: '品牌故事',
    subtitle: '让每一份宠爱，都有专业的选择。'
  },
  stores: {
    title: '门店分布',
    subtitle: '找到离你更近的门店，了解地址、营业时间并开启导航。'
  },
  careers: {
    title: '加入我们',
    subtitle: '和一群热爱宠物的人一起，让专业服务走进更多家庭。'
  },
  contact: {
    title: '联系客服',
    subtitle: '购物、订单或服务问题，我们会尽力为你提供帮助。'
  }
}

const section = computed(() => String(route.params.section || 'brand'))
const page = computed(() => pages[section.value] || pages.brand)
const contactTopic = computed(() => String(route.query.topic || ''))

async function loadStores() {
  storesLoading.value = true
  storesError.value = ''
  try {
    stores.value = await api.stores()
  } catch {
    storesError.value = '门店信息暂时无法加载，请稍后重试。'
  } finally {
    storesLoading.value = false
  }
}

watch(section, (value) => {
  if (value === 'stores') loadStores()
}, { immediate: true })

function mapUrl(store: any) {
  if (store.longitude == null || store.latitude == null) return ''
  const position = `${store.longitude},${store.latitude}`
  return `https://uri.amap.com/marker?position=${position}&name=${encodeURIComponent(store.name)}&coordinate=gaode&callnative=0`
}

function askAi(question: string) {
  router.push({ path: '/ai', query: { q: question } })
}
</script>

<template>
  <div class="about-page">
    <section class="about-hero">
      <div class="container">
        <div class="breadcrumbs">
          <router-link to="/">首页</router-link>
          <span>/</span>
          <span>关于我们</span>
          <span>/</span>
          <strong>{{ page.title }}</strong>
        </div>
        <p class="eyebrow">PET &amp; LOVE</p>
        <h1>{{ page.title }}</h1>
        <p class="hero-subtitle">{{ page.subtitle }}</p>
      </div>
    </section>

    <div class="container about-layout">
      <aside class="about-nav panel">
        <h2>关于我们</h2>
        <router-link :class="{ active: section === 'brand' }" to="/about/brand">品牌故事</router-link>
        <router-link :class="{ active: section === 'stores' }" to="/about/stores">门店分布</router-link>
        <router-link :class="{ active: section === 'careers' }" to="/about/careers">加入我们</router-link>
        <router-link :class="{ active: section === 'contact' }" to="/about/contact">联系客服</router-link>
      </aside>

      <main class="about-content panel">
        <section v-if="section === 'brand'" class="brand-content">
          <div class="brand-intro">
            <span class="paw-mark">🐾</span>
            <div>
              <h2>因为爱，所以更专业</h2>
              <p>宠爱之家从一个简单的想法开始：让每位宠物主人都能更安心地照顾家里的毛孩子。</p>
            </div>
          </div>
          <p>
            我们汇集宠物日常所需的商品与线下服务，希望通过清晰的商品信息、可靠的门店服务和易获取的养宠知识，
            帮助用户把关心落到每一天。无论是挑选一份口粮，还是预约一次护理，都值得被认真对待。
          </p>
          <div class="values-grid">
            <article>
              <span>01</span>
              <h3>认真选品</h3>
              <p>关注商品信息与适用场景，帮助主人更清楚地做选择。</p>
            </article>
            <article>
              <span>02</span>
              <h3>用心服务</h3>
              <p>连接门店、服务人员与宠物家庭，提供便捷的预约体验。</p>
            </article>
            <article>
              <span>03</span>
              <h3>持续陪伴</h3>
              <p>用知识内容和 AI 助手，为日常养宠问题提供参考。</p>
            </article>
          </div>
          <div class="brand-cta">
            <div>
              <strong>从今天开始，给毛孩子多一点专业陪伴。</strong>
              <p>逛逛商品，或了解附近的宠物服务门店。</p>
            </div>
            <router-link class="btn-primary" to="/products">去逛商城</router-link>
          </div>
        </section>

        <section v-else-if="section === 'stores'" class="stores-content">
          <div class="section-heading">
            <div>
              <h2>线下门店</h2>
              <p>门店信息来自当前服务系统，营业时间以门店实际安排为准。</p>
            </div>
            <router-link class="text-link" to="/services">查看可预约服务 →</router-link>
          </div>
          <div v-if="storesLoading" class="state-message">正在加载门店信息…</div>
          <div v-else-if="storesError" class="state-message error">
            {{ storesError }}
            <button class="text-link" @click="loadStores">重新加载</button>
          </div>
          <div v-else-if="!stores.length" class="state-message">暂时没有可展示的门店。</div>
          <div v-else class="store-grid">
            <article v-for="store in stores" :key="store.id" class="store-card">
              <img v-if="store.image" class="store-image" :src="store.image" :alt="store.name" />
              <div v-else class="store-image store-image-placeholder">🐾</div>
              <div class="store-info">
                <div class="store-title">
                  <h3>{{ store.name }}</h3>
                  <span class="open-tag">服务门店</span>
                </div>
                <p><strong>地址</strong>{{ store.address || '暂无地址信息' }}</p>
                <p><strong>营业时间</strong>{{ store.businessHours || '请电话咨询' }}</p>
                <p><strong>联系电话</strong>
                  <a v-if="store.phone" :href="`tel:${store.phone}`">{{ store.phone }}</a>
                  <span v-else>暂无联系电话</span>
                </p>
                <div class="store-actions">
                  <a v-if="store.phone" class="btn-primary" :href="`tel:${store.phone}`">拨打门店电话</a>
                  <a v-if="mapUrl(store)" class="btn-secondary" :href="mapUrl(store)" target="_blank" rel="noopener noreferrer">地图导航</a>
                </div>
              </div>
            </article>
          </div>
        </section>

        <section v-else-if="section === 'careers'" class="careers-content">
          <div class="section-heading">
            <div>
              <h2>和我们一起照顾毛孩子</h2>
              <p>我们欢迎热爱宠物、乐于学习并愿意认真服务用户的伙伴。</p>
            </div>
          </div>
          <div class="career-banner">
            <span>🐶</span>
            <div>
              <strong>让热爱成为专业，让专业带来更好的陪伴。</strong>
              <p>目前页面用于展示招聘方向；岗位与名额请通过客服进一步确认。</p>
            </div>
          </div>
          <div class="job-list">
            <article class="job-card">
              <div><span class="job-type">门店服务</span><h3>宠物美容师</h3></div>
              <p>负责宠物洗护、美容及到店服务沟通，关注宠物状态与服务体验。</p>
              <ul><li>有宠物美容或洗护相关经验优先</li><li>耐心细致，具备良好的沟通能力</li></ul>
              <router-link class="text-link" :to="{ path: '/about/contact', query: { topic: '宠物美容师岗位咨询' } }">咨询该岗位 →</router-link>
            </article>
            <article class="job-card">
              <div><span class="job-type">宠物健康</span><h3>宠物护理顾问</h3></div>
              <p>协助解答日常养宠与护理问题，为用户介绍合适的服务与商品。</p>
              <ul><li>有宠物护理、宠物医疗相关背景优先</li><li>表达清晰，重视服务规范</li></ul>
              <router-link class="text-link" :to="{ path: '/about/contact', query: { topic: '宠物护理顾问岗位咨询' } }">咨询该岗位 →</router-link>
            </article>
            <article class="job-card">
              <div><span class="job-type">用户服务</span><h3>线上客服专员</h3></div>
              <p>处理用户咨询、订单及预约问题，跟进服务反馈并做好记录。</p>
              <ul><li>有电商客服经验优先</li><li>耐心负责，熟悉常见办公软件</li></ul>
              <router-link class="text-link" :to="{ path: '/about/contact', query: { topic: '线上客服专员岗位咨询' } }">咨询该岗位 →</router-link>
            </article>
          </div>
          <p class="career-note">以上岗位为招聘方向示例，实际岗位、工作地点及薪酬以沟通确认内容为准。</p>
        </section>

        <section v-else class="contact-content">
          <div class="section-heading">
            <div>
              <h2>我们在这里为你提供帮助</h2>
              <p>选择适合的方式联系我们。服务时间：每天 09:00—21:00。</p>
            </div>
          </div>
          <div v-if="contactTopic" class="topic-notice">当前咨询：{{ contactTopic }}</div>
          <div class="contact-grid">
            <a class="contact-card" href="tel:4008882026">
              <span class="contact-icon">☎</span>
              <span class="contact-label">客服电话</span>
              <strong>400-888-2026</strong>
              <small>点击拨打 · 09:00—21:00</small>
            </a>
            <button class="contact-card" @click="askAi('我需要联系客服咨询订单或服务问题')">
              <span class="contact-icon">🐾</span>
              <span class="contact-label">AI 养宠助手</span>
              <strong>在线咨询</strong>
              <small>常见问题可先向 AI 助手提问</small>
            </button>
            <router-link class="contact-card" to="/about/stores">
              <span class="contact-icon">⌖</span>
              <span class="contact-label">线下门店</span>
              <strong>查看门店地址</strong>
              <small>查询地址、营业时间与导航</small>
            </router-link>
          </div>
          <div class="contact-address">
            <h3>服务时间与地址</h3>
            <p>客服服务时间：每天 09:00—21:00</p>
            <p>演示门店地址：上海市静安区南京西路 1266 号</p>
            <router-link class="text-link" to="/about/stores">查看所有门店 →</router-link>
          </div>
          <div class="faq-block">
            <h3>常见问题</h3>
            <button @click="askAi('订单多久发货？')">订单多久发货？</button>
            <button @click="askAi('怎么查询物流？')">怎么查询物流？</button>
            <button @click="askAi('怎么预约洗护服务？')">如何预约服务？</button>
            <button @click="askAi('支持七天无理由退货吗？')">退换货政策</button>
          </div>
        </section>
      </main>
    </div>
  </div>
</template>

<style scoped>
.about-page {
  min-height: 65vh;
  padding-bottom: 48px;
  background: var(--cream);
}

.about-hero {
  padding: 18px 0 34px;
  background: linear-gradient(135deg, #fff0e8, #fbf7f1 70%);
  border-bottom: 1px solid var(--line);
}

.breadcrumbs {
  display: flex;
  gap: 8px;
  align-items: center;
  color: var(--ink-3);
  font-size: 11px;
}

.breadcrumbs strong {
  color: var(--ink);
  font-weight: 600;
}

.eyebrow {
  margin-top: 30px;
  color: var(--coral-deep);
  font-size: 10px;
  font-weight: 800;
  letter-spacing: 3px;
}

.about-hero h1 {
  margin-top: 5px;
  font-size: 32px;
  font-weight: 900;
}

.hero-subtitle {
  margin-top: 6px;
  color: var(--ink-3);
  font-size: 13px;
}

.about-layout {
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr);
  align-items: start;
  gap: 18px;
  padding-top: 24px;
}

.panel {
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 14px;
}

.about-nav {
  position: sticky;
  top: 96px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 16px;
}

.about-nav h2 {
  padding: 4px 10px 10px;
  font-size: 14px;
}

.about-nav a {
  padding: 10px;
  border-radius: 8px;
  color: var(--ink-2);
  font-size: 12px;
}

.about-nav a:hover,
.about-nav a.active {
  background: var(--coral-soft);
  color: var(--coral-deep);
  font-weight: 700;
}

.about-content {
  min-height: 420px;
  padding: 26px;
}

.brand-intro {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 22px;
  border-radius: 12px;
  background: linear-gradient(120deg, #fff3ec, #fffaf5);
}

.paw-mark {
  display: grid;
  place-items: center;
  width: 58px;
  height: 58px;
  flex: 0 0 58px;
  border-radius: 17px;
  background: var(--coral);
  font-size: 28px;
}

.brand-intro h2,
.section-heading h2 {
  font-size: 20px;
  font-weight: 800;
}

.brand-intro p,
.section-heading p {
  margin-top: 5px;
  color: var(--ink-3);
  font-size: 12px;
  line-height: 1.7;
}

.brand-content > p {
  margin: 22px 2px;
  color: var(--ink-2);
  font-size: 13px;
  line-height: 2;
}

.values-grid,
.job-list,
.contact-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.values-grid article,
.job-card {
  padding: 17px;
  border: 1px solid var(--line);
  border-radius: 11px;
  background: #fffdfa;
}

.values-grid article > span {
  color: var(--coral-deep);
  font-size: 10px;
  font-weight: 800;
}

.values-grid h3,
.job-card h3 {
  margin-top: 8px;
  font-size: 14px;
}

.values-grid p,
.job-card p,
.job-card li {
  margin-top: 6px;
  color: var(--ink-3);
  font-size: 11px;
  line-height: 1.7;
}

.brand-cta,
.career-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  margin-top: 20px;
  padding: 18px 20px;
  border-radius: 12px;
  background: var(--ink);
  color: #fff;
}

.brand-cta strong,
.career-banner strong {
  font-size: 13px;
}

.brand-cta p,
.career-banner p {
  margin-top: 5px;
  color: #d7c9bb;
  font-size: 11px;
}

.btn-primary,
.btn-secondary {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 36px;
  padding: 0 14px;
  border-radius: 8px;
  font-size: 11px;
  font-weight: 700;
  white-space: nowrap;
}

.btn-primary {
  border: 0;
  background: var(--coral);
  color: #fff;
}

.btn-secondary {
  border: 1px solid var(--line);
  background: #fff;
  color: var(--ink-2);
}

.section-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.text-link {
  border: 0;
  background: none;
  color: var(--coral-deep);
  font-size: 11px;
  font-weight: 700;
  cursor: pointer;
  white-space: nowrap;
}

.state-message {
  padding: 50px 20px;
  color: var(--ink-3);
  text-align: center;
  font-size: 12px;
}

.state-message.error {
  color: #bd4b36;
}

.store-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.store-card {
  overflow: hidden;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: #fffdfa;
}

.store-image {
  display: block;
  width: 100%;
  height: 150px;
  object-fit: cover;
  background: #f5eee6;
}

.store-image-placeholder {
  display: grid;
  place-items: center;
  color: var(--coral);
  font-size: 34px;
}

.store-info {
  padding: 16px;
}

.store-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 12px;
}

.store-title h3 {
  font-size: 14px;
}

.open-tag,
.job-type {
  padding: 4px 7px;
  border-radius: 999px;
  background: #eaf6f1;
  color: #287c68;
  font-size: 9px;
  white-space: nowrap;
}

.store-info > p {
  display: flex;
  gap: 8px;
  margin-top: 8px;
  color: var(--ink-2);
  font-size: 11px;
  line-height: 1.6;
}

.store-info > p strong {
  width: 54px;
  flex: 0 0 54px;
  color: var(--ink-3);
  font-weight: 500;
}

.store-info > p a {
  color: var(--coral-deep);
}

.store-actions {
  display: flex;
  gap: 8px;
  margin-top: 14px;
}

.career-banner {
  justify-content: flex-start;
  margin: 0 0 16px;
}

.career-banner > span {
  font-size: 30px;
}

.job-list {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.job-card h3 {
  margin-top: 10px;
}

.job-card ul {
  margin: 10px 0 14px;
  padding-left: 16px;
}

.career-note {
  margin-top: 14px;
  color: var(--ink-3);
  font-size: 10px;
}

.topic-notice {
  margin: -4px 0 16px;
  padding: 10px 12px;
  border-radius: 8px;
  background: #fff3ec;
  color: var(--coral-deep);
  font-size: 12px;
}

.contact-grid {
  margin-bottom: 22px;
}

.contact-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 7px;
  min-height: 148px;
  padding: 16px;
  border: 1px solid var(--line);
  border-radius: 11px;
  background: #fffdfa;
  color: inherit;
  text-align: left;
  cursor: pointer;
}

.contact-card:hover {
  border-color: #f2b29f;
  transform: translateY(-2px);
}

.contact-icon {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: var(--coral-soft);
  color: var(--coral-deep);
  font-size: 17px;
}

.contact-label {
  color: var(--ink-3);
  font-size: 10px;
}

.contact-card strong {
  font-size: 14px;
}

.contact-card small {
  color: var(--ink-3);
  font-size: 10px;
}

.contact-address {
  padding: 17px;
  border-radius: 10px;
  background: #f8f5f0;
}

.contact-address h3,
.faq-block h3 {
  margin-bottom: 9px;
  font-size: 13px;
}

.contact-address p {
  margin: 5px 0;
  color: var(--ink-2);
  font-size: 11px;
}

.contact-address .text-link {
  display: inline-block;
  margin-top: 7px;
}

.faq-block {
  margin-top: 20px;
}

.faq-block button {
  margin: 4px 6px 0 0;
  padding: 8px 11px;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: #fff;
  color: var(--ink-2);
  font-size: 10px;
  cursor: pointer;
}

.faq-block button:hover {
  border-color: var(--coral);
  color: var(--coral-deep);
}

@media (max-width: 760px) {
  .about-layout {
    grid-template-columns: 1fr;
  }

  .about-nav {
    position: static;
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 2px;
    padding: 10px;
  }

  .about-nav h2 {
    display: none;
  }

  .about-nav a {
    padding: 9px 5px;
    text-align: center;
    font-size: 10px;
  }

  .about-content {
    padding: 18px;
  }

  .values-grid,
  .contact-grid {
    grid-template-columns: 1fr;
  }

  .store-grid,
  .job-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 460px) {
  .about-hero h1 {
    font-size: 26px;
  }

  .brand-intro {
    align-items: flex-start;
    padding: 15px;
  }

  .paw-mark {
    width: 42px;
    height: 42px;
    flex-basis: 42px;
    font-size: 21px;
  }

  .brand-cta {
    align-items: flex-start;
    flex-direction: column;
  }

  .section-heading {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>

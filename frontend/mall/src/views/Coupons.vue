<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { useUserStore } from '../stores/user'
import { money } from '../utils/format'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(true)
const available = ref<any[]>([])
const mine = ref<any[]>([])
const activeTab = ref<'center' | 'mine'>('center')

async function load() {
  loading.value = true
  try {
    available.value = await api.coupons()
    if (userStore.isLoggedIn) {
      mine.value = await api.myCoupons()
    }
  } finally {
    loading.value = false
  }
}

async function claim(coupon: any) {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再领取')
    router.push({ path: '/login', query: { redirect: '/coupons' } })
    return
  }
  await api.claimCoupon(coupon.id)
  ElMessage.success('领取成功，可在结算时使用')
  await load()
}

function isClaimed(coupon: any) {
  return mine.value.some((item) => item.templateId === coupon.id)
}

onMounted(load)
</script>

<template>
  <div class="coupons-page">
    <section class="coupon-hero">
      <div class="container">
        <span class="section-kicker">COUPON CENTER</span>
        <h1>领券再下单，<br />省下的都是<span class="mark">罐头钱</span></h1>
        <p>新客无门槛券、满减券与会员专属券，结算时自动匹配最优方案。</p>
        <div class="hero-deco">🎟️</div>
      </div>
    </section>

    <div class="container">
      <div class="tabs">
        <button :class="{ active: activeTab === 'center' }" @click="activeTab = 'center'">领券中心</button>
        <button :class="{ active: activeTab === 'mine' }" @click="activeTab = 'mine'">我的优惠券</button>
      </div>

      <div v-if="loading" class="panel loading"><el-skeleton :rows="5" animated /></div>

      <template v-else-if="activeTab === 'center'">
        <div v-if="!available.length" class="panel empty-state">
          <div class="emoji">🎟️</div>
          <p>暂时没有可领取的优惠券，敬请期待。</p>
        </div>
        <div v-else class="coupon-grid">
          <article v-for="coupon in available" :key="coupon.id" class="coupon-card">
            <div class="coupon-left">
              <div class="amount"><small>¥</small>{{ Number(coupon.discount).toFixed(0) }}</div>
              <span>满 {{ money(coupon.threshold) }} 可用</span>
            </div>
            <div class="coupon-right">
              <div class="coupon-head">
                <span class="coupon-type">{{ coupon.type === 2 ? '折扣券' : '满减券' }}</span>
                <h3>{{ coupon.name }}</h3>
              </div>
              <p>{{ coupon.description }}</p>
              <div class="coupon-foot">
                <span class="expire">{{ String(coupon.endTime).slice(0, 10) }} 到期</span>
                <button
                  class="claim-btn"
                  :class="{ claimed: isClaimed(coupon) }"
                  :disabled="isClaimed(coupon)"
                  @click="claim(coupon)"
                >
                  {{ isClaimed(coupon) ? '已领取' : '立即领取' }}
                </button>
              </div>
            </div>
            <div class="coupon-cut top"></div>
            <div class="coupon-cut bottom"></div>
          </article>
        </div>
      </template>

      <template v-else>
        <div v-if="!userStore.isLoggedIn" class="panel empty-state">
          <div class="emoji">🔐</div>
          <p>登录后查看你的优惠券</p>
          <button class="btn-primary" style="margin-top: 14px" @click="router.push('/login?redirect=/coupons')">去登录</button>
        </div>
        <div v-else-if="!mine.length" class="panel empty-state">
          <div class="emoji">🎟️</div>
          <p>还没有优惠券，去领券中心逛逛吧。</p>
        </div>
        <div v-else class="coupon-grid">
          <article
            v-for="coupon in mine"
            :key="coupon.id"
            class="coupon-card"
            :class="{ used: coupon.status !== 0 }"
          >
            <div class="coupon-left">
              <div class="amount"><small>¥</small>{{ Number(coupon.discount).toFixed(0) }}</div>
              <span>满 {{ money(coupon.threshold) }} 可用</span>
            </div>
            <div class="coupon-right">
              <div class="coupon-head">
                <span class="coupon-type">{{ coupon.status === 0 ? '可使用' : coupon.status === 1 ? '已使用' : '已过期' }}</span>
                <h3>{{ coupon.name }}</h3>
              </div>
              <p>{{ coupon.description }}</p>
              <div class="coupon-foot">
                <span class="expire">{{ String(coupon.expireTime).slice(0, 10) }} 到期</span>
                <button v-if="coupon.status === 0" class="claim-btn" @click="router.push('/products')">去使用</button>
              </div>
            </div>
            <div class="coupon-cut top"></div>
            <div class="coupon-cut bottom"></div>
          </article>
        </div>
      </template>

      <div class="rules panel">
        <h3>使用规则</h3>
        <ol>
          <li>优惠券不可叠加使用，单笔订单限用一张。</li>
          <li>满减券需满足门槛金额（不含运费）方可使用。</li>
          <li>优惠券有效期以券面显示为准，过期自动失效，不予补发。</li>
          <li>订单取消后优惠券将自动退回（仍在有效期内）。</li>
          <li>本活动最终解释权归宠爱之家所有。</li>
        </ol>
      </div>
    </div>
  </div>
</template>

<style scoped>
.coupon-hero {
  position: relative;
  padding: 50px 0 40px;
  background:
    radial-gradient(circle at 85% 20%, rgba(255, 122, 89, 0.2), transparent 42%),
    radial-gradient(circle at 10% 80%, rgba(47, 158, 143, 0.14), transparent 40%);
  overflow: hidden;
}

.coupon-hero h1 {
  font-size: clamp(32px, 4vw, 48px);
  line-height: 1.2;
  font-weight: 900;
  letter-spacing: -1.5px;
  margin: 12px 0;
}

.mark {
  color: var(--coral-deep);
}

.coupon-hero p {
  color: var(--ink-3);
  font-size: 13px;
}

.hero-deco {
  position: absolute;
  right: 8%;
  top: 30%;
  font-size: 100px;
  transform: rotate(-12deg);
  opacity: 0.5;
}

.tabs {
  display: inline-flex;
  gap: 4px;
  padding: 5px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 14px;
  margin: 24px 0 22px;
}

.tabs button {
  padding: 9px 24px;
  border: 0;
  border-radius: 10px;
  background: transparent;
  color: var(--ink-2);
  font-size: 13px;
  cursor: pointer;
}

.tabs button.active {
  background: var(--ink);
  color: #fff;
  font-weight: 700;
}

.loading {
  padding: 30px;
}

.coupon-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.coupon-card {
  position: relative;
  display: flex;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 18px;
  overflow: hidden;
  min-height: 136px;
  box-shadow: var(--shadow-sm);
}

.coupon-card.used {
  opacity: 0.55;
  filter: grayscale(0.4);
}

.coupon-left {
  width: 140px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  background: linear-gradient(150deg, #ff8f70, var(--coral-deep));
  color: #fff;
  flex-shrink: 0;
}

.amount {
  font-size: 40px;
  font-weight: 900;
  line-height: 1;
  letter-spacing: -1px;
}

.amount small {
  font-size: 17px;
}

.coupon-left span {
  font-size: 10px;
  opacity: 0.85;
}

.coupon-right {
  flex: 1;
  padding: 16px 18px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.coupon-head {
  display: flex;
  align-items: center;
  gap: 8px;
}

.coupon-type {
  font-size: 9px;
  padding: 2px 7px;
  border-radius: 4px;
  background: var(--coral-soft);
  color: var(--coral-deep);
}

.coupon-head h3 {
  font-size: 14px;
}

.coupon-right p {
  font-size: 11px;
  color: var(--ink-3);
  line-height: 1.6;
}

.coupon-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: auto;
}

.expire {
  font-size: 10px;
  color: var(--ink-3);
}

.claim-btn {
  height: 28px;
  padding: 0 14px;
  border: 0;
  border-radius: 999px;
  background: var(--coral);
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  cursor: pointer;
}

.claim-btn.claimed {
  background: #eee;
  color: #aaa;
  cursor: default;
}

.coupon-cut {
  position: absolute;
  left: 131px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: var(--cream);
  border: 1px solid var(--line);
}

.coupon-cut.top {
  top: -9px;
}

.coupon-cut.bottom {
  bottom: -9px;
}

.rules {
  margin: 26px 0 40px;
  padding: 24px;
}

.rules h3 {
  font-size: 15px;
  margin-bottom: 12px;
}

.rules ol {
  padding-left: 18px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 12px;
  color: var(--ink-2);
}

.rules li::marker {
  color: var(--coral);
}

@media (max-width: 760px) {
  .coupon-grid {
    grid-template-columns: 1fr;
  }

  .coupon-left {
    width: 110px;
  }

  .coupon-cut {
    left: 101px;
  }

  .hero-deco {
    display: none;
  }
}
</style>

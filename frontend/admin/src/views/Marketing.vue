<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { api } from '../api'
import { money } from '../utils/format'

const loading = ref(true)
const coupons = ref<any[]>([])

const claimedTotal = computed(() => coupons.value.reduce((sum, c) => sum + Number(c.received || 0), 0))
const issuedTotal = computed(() => coupons.value.reduce((sum, c) => sum + Number(c.total || 0), 0))
const usageRate = computed(() => (issuedTotal.value ? ((claimedTotal.value / issuedTotal.value) * 100).toFixed(1) : '0.0'))

const campaigns = [
  { name: '新人专享礼包', desc: '注册即送 100 积分与 10 元无门槛券', status: '运行中', icon: '🎁', color: '#ff7a59' },
  { name: '满 199 减 30', desc: '全场通用满减，提升客单价', status: '运行中', icon: '🧧', color: '#2f9e8f' },
  { name: '拼团 · 2 人成团', desc: '社交裂变拉新，阶梯价格', status: '规划中', icon: '👥', color: '#7a8fc4' },
  { name: '限时秒杀', desc: '每日 20:00 限量开抢', status: '规划中', icon: '⚡', color: '#e6b15c' }
]

onMounted(async () => {
  try {
    coupons.value = await api.coupons()
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1>营销中心</h1>
        <p>优惠券、满减与裂变活动的统一管理。</p>
      </div>
      <el-button type="primary" plain disabled>+ 新建活动（规划中）</el-button>
    </div>

    <div v-loading="loading">
      <div class="stat-grid">
        <div class="stat-card" style="--tint: rgba(255,122,89,.12); --accent: #ec5a36">
          <div class="stat-label"><span class="stat-icon">🎟️</span> 优惠券模板</div>
          <div class="stat-value">{{ coupons.length }}<small> 个</small></div>
          <div class="stat-foot">覆盖新人、满减场景</div>
        </div>
        <div class="stat-card" style="--tint: rgba(47,158,143,.12); --accent: #2f9e8f">
          <div class="stat-label"><span class="stat-icon">📥</span> 累计领取</div>
          <div class="stat-value">{{ claimedTotal }}<small> 张</small></div>
          <div class="stat-foot">已发放 / 总量 {{ usageRate }}%</div>
        </div>
        <div class="stat-card" style="--tint: rgba(122,143,196,.14); --accent: #5e78b0">
          <div class="stat-label"><span class="stat-icon">🎯</span> 总发行量</div>
          <div class="stat-value">{{ issuedTotal }}<small> 张</small></div>
          <div class="stat-foot">预算内可控发放</div>
        </div>
        <div class="stat-card" style="--tint: rgba(230,177,92,.16); --accent: #b9832f">
          <div class="stat-label"><span class="stat-icon">📈</span> 支付转化率</div>
          <div class="stat-value">12.8<small>%</small></div>
          <div class="stat-foot">演示数据 · 由看板实时计算</div>
        </div>
      </div>

      <div class="campaign-grid">
        <div v-for="campaign in campaigns" :key="campaign.name" class="campaign-card">
          <span class="campaign-icon" :style="{ background: campaign.color + '18', color: campaign.color }">{{ campaign.icon }}</span>
          <div class="campaign-info">
            <strong>{{ campaign.name }}</strong>
            <p>{{ campaign.desc }}</p>
          </div>
          <span class="campaign-status" :class="{ live: campaign.status === '运行中' }">{{ campaign.status }}</span>
        </div>
      </div>

      <div class="card">
        <div class="card-head">
          <h3>优惠券模板</h3>
          <span class="muted">券模板由营销活动统一发放</span>
        </div>
        <el-table :data="coupons" row-key="id">
          <el-table-column label="优惠券" min-width="230">
            <template #default="{ row }">
              <div class="coupon-cell">
                <div class="coupon-amount">¥{{ Number(row.discount).toFixed(0) }}</div>
                <div>
                  <strong>{{ row.name }}</strong>
                  <span>{{ row.description }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="类型" width="90">
            <template #default="{ row }">
              <el-tag size="small" effect="plain">{{ row.type === 2 ? '折扣券' : '满减券' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="使用门槛" width="110">
            <template #default="{ row }">满 ¥{{ money(row.threshold) }}</template>
          </el-table-column>
          <el-table-column label="有效期" width="210">
            <template #default="{ row }">
              <span class="muted">{{ String(row.startTime).slice(0, 10) }} ~ {{ String(row.endTime).slice(0, 10) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="领取 / 总量" width="130">
            <template #default="{ row }">
              <div class="progress-cell">
                <div class="bar"><i :style="{ width: Math.min(100, (row.received / row.total) * 100) + '%' }"></i></div>
                <span>{{ row.received }} / {{ row.total }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '进行中' : '已停用' }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<style scoped>
.campaign-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin-bottom: 18px;
}

.campaign-card {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 16px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 14px;
}

.campaign-icon {
  width: 40px;
  height: 40px;
  border-radius: 11px;
  display: grid;
  place-items: center;
  font-size: 19px;
  flex-shrink: 0;
}

.campaign-info {
  flex: 1;
  min-width: 0;
}

.campaign-info strong {
  font-size: 12px;
}

.campaign-info p {
  font-size: 10px;
  color: var(--ink-3);
  margin-top: 2px;
  line-height: 1.5;
}

.campaign-status {
  font-size: 9px;
  padding: 2px 7px;
  border-radius: 999px;
  background: #f1ece5;
  color: var(--ink-3);
  white-space: nowrap;
}

.campaign-status.live {
  background: rgba(47, 158, 143, 0.12);
  color: var(--teal);
}

.coupon-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.coupon-amount {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  background: var(--coral-soft);
  color: var(--coral-deep);
  display: grid;
  place-items: center;
  font-size: 17px;
  font-weight: 900;
  flex-shrink: 0;
}

.coupon-cell strong {
  display: block;
  font-size: 12px;
}

.coupon-cell span {
  display: block;
  font-size: 10px;
  color: var(--ink-3);
  margin-top: 2px;
}

.progress-cell {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.progress-cell .bar {
  height: 4px;
  background: #f1ece5;
  border-radius: 4px;
  overflow: hidden;
}

.progress-cell .bar i {
  display: block;
  height: 100%;
  background: var(--coral);
  border-radius: 4px;
}

.progress-cell span {
  font-size: 9px;
  color: var(--ink-3);
}

@media (max-width: 1100px) {
  .campaign-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 700px) {
  .campaign-grid {
    grid-template-columns: 1fr;
  }
}
</style>

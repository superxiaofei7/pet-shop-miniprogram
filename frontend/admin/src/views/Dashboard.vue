<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { api } from '../api'
import { money } from '../utils/format'

const router = useRouter()
const loading = ref(true)
const data = ref<any>({
  trend: [],
  categorySales: [],
  topProducts: [],
  recentOrders: [],
  aiStats: {}
})
const trendRef = ref<HTMLElement>()
const pieRef = ref<HTMLElement>()
let trendChart: echarts.ECharts | null = null
let pieChart: echarts.ECharts | null = null

const today = new Date().toLocaleDateString('zh-CN', {
  year: 'numeric',
  month: 'long',
  day: 'numeric',
  weekday: 'long'
})

async function load() {
  loading.value = true
  try {
    data.value = await api.dashboard()
    await nextTick()
    renderCharts()
  } finally {
    loading.value = false
  }
}

function renderCharts() {
  if (trendRef.value) {
    trendChart = trendChart || echarts.init(trendRef.value)
    trendChart.setOption({
      grid: { left: 10, right: 18, top: 38, bottom: 4, containLabel: true },
      tooltip: {
        trigger: 'axis',
        backgroundColor: '#232825',
        borderWidth: 0,
        textStyle: { color: '#fff', fontSize: 11 },
        formatter: (params: any[]) => {
          const p = params[0]
          return `${p.axisValue}<br/>销售额 <b>¥${p.value}</b>`
        }
      },
      legend: { show: false },
      xAxis: {
        type: 'category',
        data: data.value.trend.map((t: any) => t.date),
        axisLine: { lineStyle: { color: '#e9e3da' } },
        axisTick: { show: false },
        axisLabel: { color: '#8a948e', fontSize: 10 }
      },
      yAxis: {
        type: 'value',
        splitLine: { lineStyle: { color: '#f2ece4', type: 'dashed' } },
        axisLabel: { color: '#8a948e', fontSize: 10, formatter: (v: number) => (v >= 1000 ? `${v / 1000}k` : v) }
      },
      series: [
        {
          name: '销售额',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          data: data.value.trend.map((t: any) => Number(t.sales)),
          lineStyle: { width: 3, color: '#ff7a59' },
          itemStyle: { color: '#ff7a59', borderColor: '#fff', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(255,122,89,.26)' },
              { offset: 1, color: 'rgba(255,122,89,0)' }
            ])
          }
        },
        {
          name: '订单数',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 5,
          data: data.value.trend.map((t: any) => Number(t.orders)),
          lineStyle: { width: 2, color: '#2f9e8f', type: 'dashed' },
          itemStyle: { color: '#2f9e8f' }
        }
      ]
    })
  }

  if (pieRef.value) {
    pieChart = pieChart || echarts.init(pieRef.value)
    const colors = ['#ff7a59', '#2f9e8f', '#e6b15c', '#7a8fc4', '#c98d9f', '#95a57c']
    pieChart.setOption({
      color: colors,
      tooltip: { trigger: 'item', formatter: '{b}<br/>¥{c} ({d}%)', textStyle: { fontSize: 11 } },
      legend: {
        bottom: 0,
        icon: 'circle',
        itemWidth: 7,
        itemHeight: 7,
        textStyle: { color: '#6b756e', fontSize: 10 }
      },
      series: [
        {
          type: 'pie',
          radius: ['46%', '68%'],
          center: ['50%', '43%'],
          avoidLabelOverlap: true,
          itemStyle: { borderColor: '#fff', borderWidth: 3, borderRadius: 5 },
          label: { show: false },
          data: data.value.categorySales.length
            ? data.value.categorySales
            : [{ name: '暂无数据', value: 1 }]
        }
      ]
    })
  }
}

function resize() {
  trendChart?.resize()
  pieChart?.resize()
}

onMounted(() => {
  load()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  trendChart?.dispose()
  pieChart?.dispose()
})
</script>

<template>
  <div class="page dashboard">
    <div class="page-head">
      <div>
        <h1>数据看板</h1>
        <p>{{ today }} · 这里是今天的经营概况</p>
      </div>
      <div class="head-actions">
        <el-button :icon="'Refresh'" @click="load">刷新数据</el-button>
        <el-button type="primary" @click="router.push('/products')">+ 新增商品</el-button>
      </div>
    </div>

    <div v-loading="loading">
      <div class="stat-grid">
        <div class="stat-card" style="--tint: rgba(255,122,89,.12); --accent: #ec5a36">
          <div class="stat-label">
            <span class="stat-icon">¥</span> 今日销售额
          </div>
          <div class="stat-value">¥{{ money(data.todaySales) }}</div>
          <div class="stat-foot"><span class="up">↑ 实时汇总</span> · 已支付订单</div>
        </div>
        <div class="stat-card" style="--tint: rgba(47,158,143,.12); --accent: #2f9e8f">
          <div class="stat-label"><span class="stat-icon">📦</span> 今日订单</div>
          <div class="stat-value">{{ data.todayOrders || 0 }}<small> 单</small></div>
          <div class="stat-foot">累计 {{ data.totalOrders || 0 }} 单</div>
        </div>
        <div class="stat-card" style="--tint: rgba(122,143,196,.14); --accent: #5e78b0">
          <div class="stat-label"><span class="stat-icon">👥</span> 注册用户</div>
          <div class="stat-value">{{ data.totalUsers || 0 }}<small> 人</small></div>
          <div class="stat-foot">支付转化率 {{ data.conversionRate || 0 }}%</div>
        </div>
        <div class="stat-card" style="--tint: rgba(230,177,92,.16); --accent: #b9832f">
          <div class="stat-label"><span class="stat-icon">🚚</span> 待发货</div>
          <div class="stat-value">{{ data.pendingShipments || 0 }}<small> 单</small></div>
          <div class="stat-foot">请及时处理，避免超时</div>
        </div>
      </div>

      <div class="stat-grid secondary">
        <div class="mini-stat">
          <span>累计销售额</span>
          <strong>¥{{ money(data.totalSales) }}</strong>
        </div>
        <div class="mini-stat">
          <span>客单价</span>
          <strong>¥{{ money(data.avgOrderAmount) }}</strong>
        </div>
        <div class="mini-stat">
          <span>在售商品</span>
          <strong>{{ data.totalProducts || 0 }} <small>件</small></strong>
        </div>
        <div class="mini-stat">
          <span>今日服务预约</span>
          <strong>{{ data.todayAppointments || 0 }} <small>单</small></strong>
        </div>
        <div class="mini-stat">
          <span>今日大模型调用</span>
          <strong>{{ data.aiCalls || 0 }} <small>次</small></strong>
        </div>
      </div>

      <div class="chart-grid">
        <div class="card">
          <div class="card-head">
            <h3>销售趋势（近 7 天）</h3>
            <span class="muted">单位：元</span>
          </div>
          <div ref="trendRef" class="chart"></div>
        </div>
        <div class="card">
          <div class="card-head">
            <h3>品类销售占比</h3>
            <span class="muted">已支付订单</span>
          </div>
          <div ref="pieRef" class="chart"></div>
        </div>
      </div>

      <div class="bottom-grid">
        <div class="card top-card">
          <div class="card-head">
            <h3>热销商品 TOP 6</h3>
            <el-button link type="primary" @click="router.push('/products')">全部商品</el-button>
          </div>
          <div class="top-list">
            <div v-for="(product, index) in data.topProducts" :key="product.id" class="top-item">
              <span class="rank" :class="`rank-${index + 1}`">{{ index + 1 }}</span>
              <img :src="product.image" alt="" />
              <div class="top-info">
                <strong>{{ product.name }}</strong>
                <span>售出 {{ product.quantity }} 件</span>
              </div>
              <span class="top-amount">¥{{ money(product.amount) }}</span>
            </div>
            <div v-if="!data.topProducts?.length" class="empty">暂无销售数据</div>
          </div>
        </div>

        <div class="card recent-card">
          <div class="card-head">
            <h3>最新订单</h3>
            <el-button link type="primary" @click="router.push('/orders')">查看全部</el-button>
          </div>
          <el-table :data="data.recentOrders" size="small">
            <el-table-column prop="orderNo" label="订单号" width="150" />
            <el-table-column label="收货人" width="88">
              <template #default="{ row }">{{ row.receiverName }}</template>
            </el-table-column>
            <el-table-column label="金额" width="88">
              <template #default="{ row }">¥{{ money(row.payAmount) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="80">
              <template #default="{ row }">
                <el-tag size="small" :type="row.status === 1 ? 'warning' : row.status === 2 ? 'danger' : row.status === 6 ? 'info' : 'success'">
                  {{ row.statusText }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="下单时间" min-width="130" />
          </el-table>
        </div>

        <div class="card ai-card">
          <div class="card-head">
            <h3>AI 运营</h3>
            <el-tag size="small" type="success" effect="plain">运行中</el-tag>
          </div>
          <div class="ai-body">
            <div class="ai-orbit">
              <div class="ai-core">AI</div>
              <span class="orbit orbit-1"></span>
              <span class="orbit orbit-2"></span>
            </div>
            <div class="ai-stats">
              <div><span>累计大模型调用</span><strong>{{ data.aiStats?.totalCalls || 0 }}</strong></div>
              <div><span>Token 消耗</span><strong>{{ data.aiStats?.tokens || 0 }}</strong></div>
              <div><span>累计估算成本</span><strong>¥{{ Number(data.aiStats?.cost || 0).toFixed(4) }}</strong></div>
            </div>
            <div class="ai-note">
              <span>💡</span>
              <p>知识库命中率良好。可在 AI 运营中心维护问答与 Prompt 模板。</p>
            </div>
            <el-button type="primary" plain style="width: 100%" @click="router.push('/ai')">进入 AI 运营中心</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.head-actions {
  display: flex;
  gap: 8px;
}

.stat-grid.secondary {
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;
}

.mini-stat {
  padding: 14px 18px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 12px;
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}

.mini-stat span {
  font-size: 11px;
  color: var(--ink-3);
}

.mini-stat strong {
  font-size: 17px;
  font-weight: 800;
}

.mini-stat small {
  font-size: 10px;
  color: var(--ink-3);
  font-weight: 400;
}

.bottom-grid {
  display: grid;
  grid-template-columns: 1fr 1.25fr 0.9fr;
  gap: 16px;
}

.top-list {
  padding: 8px 14px 14px;
}

.top-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 6px;
  border-bottom: 1px dashed var(--line);
}

.top-item:last-child {
  border-bottom: 0;
}

.rank {
  width: 19px;
  height: 19px;
  border-radius: 6px;
  display: grid;
  place-items: center;
  font-size: 10px;
  font-weight: 800;
  background: #f1ece5;
  color: var(--ink-3);
  flex-shrink: 0;
}

.rank-1 {
  background: #ffe1c4;
  color: #b96a20;
}

.rank-2 {
  background: #e8eef2;
  color: #64798a;
}

.rank-3 {
  background: #f3e3d8;
  color: #a06a45;
}

.top-item img {
  width: 38px;
  height: 38px;
  border-radius: 8px;
  object-fit: cover;
  background: #f3ece3;
}

.top-info {
  flex: 1;
  min-width: 0;
}

.top-info strong {
  display: block;
  font-size: 11px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.top-info span {
  font-size: 9px;
  color: var(--ink-3);
}

.top-amount {
  font-size: 11px;
  font-weight: 700;
  color: var(--coral-deep);
}

.recent-card :deep(.el-table) {
  border-radius: 0 0 16px 16px;
}

.ai-body {
  padding: 18px;
}

.ai-orbit {
  position: relative;
  height: 92px;
  display: grid;
  place-items: center;
  margin-bottom: 10px;
}

.ai-core {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: linear-gradient(145deg, var(--coral), #ffb59b);
  color: #fff;
  font-weight: 900;
  font-size: 16px;
  display: grid;
  place-items: center;
  box-shadow: 0 8px 24px rgba(255, 122, 89, 0.35);
  z-index: 2;
}

.orbit {
  position: absolute;
  border: 1px dashed #e5d8cb;
  border-radius: 50%;
}

.orbit-1 {
  width: 92px;
  height: 92px;
}

.orbit-2 {
  width: 128px;
  height: 128px;
  border-style: solid;
  border-color: #f3ece4;
}

.ai-stats {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-top: 1px solid var(--line);
  border-bottom: 1px solid var(--line);
}

.ai-stats div {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.ai-stats span {
  font-size: 9px;
  color: var(--ink-3);
}

.ai-stats strong {
  font-size: 15px;
  font-weight: 800;
}

.ai-note {
  display: flex;
  gap: 7px;
  margin: 12px 0;
  padding: 9px 10px;
  background: #faf7f1;
  border-radius: 8px;
}

.ai-note p {
  font-size: 10px;
  color: var(--ink-3);
  line-height: 1.6;
}

@media (max-width: 1200px) {
  .bottom-grid {
    grid-template-columns: 1fr 1fr;
  }

  .ai-card {
    grid-column: 1 / -1;
  }

  .stat-grid.secondary {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 800px) {
  .bottom-grid {
    grid-template-columns: 1fr;
  }

  .stat-grid.secondary {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>

<script setup lang="ts">
import { ElMessage } from 'element-plus'

const adminName = localStorage.getItem('admin_name') || '超级管理员'

const roles = [
  { role: '超级管理员', scope: '全部模块', desc: '系统配置、权限分配、所有业务数据' },
  { role: '运营管理员', scope: '商品 / 订单 / 营销', desc: '商品上下架、订单发货、优惠券配置' },
  { role: '客服', scope: '订单 / 售后 / AI 日志', desc: '查询订单、处理售后、查看 AI 对话' },
  { role: '财务', scope: '订单 / 报表', desc: '对账、退款审核、销售报表导出' }
]

const modules = [
  { name: '数据看板', desc: 'GMV、订单、用户、AI 成本' },
  { name: '商品管理', desc: '商品、分类、库存、上下架' },
  { name: '订单管理', desc: '查询、发货、物流' },
  { name: '用户管理', desc: '会员、成长值、账号状态' },
  { name: '服务预约', desc: '预约确认与核销' },
  { name: 'AI 运营', desc: '知识库、Prompt、日志' }
]

const env = [
  { key: '前端框架', value: 'Vue 3.4 + TypeScript + Vite 5' },
  { key: 'UI 组件库', value: 'Element Plus 2.7' },
  { key: '后端框架', value: 'Spring Boot 3.2 + Spring Security 6' },
  { key: '持久层', value: 'MyBatis-Plus 3.5.7' },
  { key: '开发数据库', value: 'H2 (MySQL 兼容模式)' },
  { key: '生产数据库', value: 'MySQL 8.0（见 sql/pet_shop.sql）' },
  { key: '鉴权方式', value: 'JWT + RBAC（无状态）' },
  { key: '接口规范', value: 'RESTful · /api/v1 · /api/admin/v1' }
]

function copy(text: string) {
  navigator.clipboard?.writeText(text)
  ElMessage.success('已复制')
}
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1>系统设置</h1>
        <p>账号、权限与运行环境信息。</p>
      </div>
    </div>

    <div class="settings-grid">
      <div class="card account-card">
        <div class="account-cover"></div>
        <div class="account-body">
          <div class="avatar">{{ adminName.slice(0, 1) }}</div>
          <h2>{{ adminName }}</h2>
          <p class="role">超级管理员 · ADMIN</p>
          <div class="account-meta">
            <div><span>账号状态</span><strong class="green">正常</strong></div>
            <div><span>登录方式</span><strong>账号密码 + JWT</strong></div>
            <div><span>最近登录</span><strong>本次会话</strong></div>
            <div><span>操作审计</span><strong>已开启</strong></div>
          </div>
          <el-alert title="演示环境默认管理员：admin / admin123，请在生产环境立即修改。" type="warning" :closable="false" show-icon />
        </div>
      </div>

      <div class="card">
        <div class="card-head"><h3>运行环境</h3><el-tag size="small" type="success" effect="plain">正常</el-tag></div>
        <div class="env-list">
          <div v-for="item in env" :key="item.key" class="env-item">
            <span>{{ item.key }}</span>
            <strong>{{ item.value }}</strong>
          </div>
        </div>
      </div>

      <div class="card">
        <div class="card-head"><h3>角色与权限（RBAC）</h3><span class="muted">只读预览</span></div>
        <el-table :data="roles" size="small">
          <el-table-column prop="role" label="角色" width="120" />
          <el-table-column prop="scope" label="权限范围" width="180" />
          <el-table-column prop="desc" label="说明" min-width="220" />
        </el-table>
      </div>

      <div class="card">
        <div class="card-head"><h3>功能模块</h3><span class="muted">已上线</span></div>
        <div class="module-grid">
          <div v-for="module in modules" :key="module.name" class="module-item">
            <span class="check">✓</span>
            <div><strong>{{ module.name }}</strong><p>{{ module.desc }}</p></div>
          </div>
        </div>
      </div>

      <div class="card">
        <div class="card-head"><h3>接口与文档</h3></div>
        <div class="api-list">
          <div class="api-item">
            <div><strong>用户端 API</strong><span>http://localhost:8080/api/v1</span></div>
            <el-button link type="primary" @click="copy('http://localhost:8080/api/v1')">复制</el-button>
          </div>
          <div class="api-item">
            <div><strong>管理端 API</strong><span>http://localhost:8080/api/admin/v1</span></div>
            <el-button link type="primary" @click="copy('http://localhost:8080/api/admin/v1')">复制</el-button>
          </div>
          <div class="api-item">
            <div><strong>健康检查</strong><span>http://localhost:8080/actuator/health</span></div>
            <el-button link type="primary" @click="copy('http://localhost:8080/actuator/health')">复制</el-button>
          </div>
          <div class="api-item">
            <div><strong>数据库控制台（开发）</strong><span>http://localhost:8080/h2-console</span></div>
            <el-button link type="primary" @click="copy('http://localhost:8080/h2-console')">复制</el-button>
          </div>
        </div>
      </div>

      <div class="card">
        <div class="card-head"><h3>关于</h3></div>
        <div class="about">
          <div class="about-logo">🐾</div>
          <div>
            <strong>宠爱之家 · 宠物商城</strong>
            <p>版本 v1.0.0 · 教学演示项目</p>
            <p>涵盖商品、服务预约、订单支付、会员积分与 AI 智能客服。</p>
          </div>
        </div>
        <div class="about-links">
          <a href="http://localhost:5173" target="_blank">访问用户商城 →</a>
          <a href="http://localhost:8080/actuator/health" target="_blank">查看服务健康状态 →</a>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.settings-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  align-items: start;
}

.account-card {
  grid-row: span 2;
  overflow: hidden;
}

.account-cover {
  height: 86px;
  background:
    radial-gradient(circle at 80% 20%, rgba(255, 122, 89, 0.4), transparent 45%),
    #232825;
}

.account-body {
  padding: 0 22px 22px;
  position: relative;
}

.avatar {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  background: var(--coral);
  color: #fff;
  display: grid;
  place-items: center;
  font-size: 24px;
  font-weight: 800;
  border: 4px solid #fff;
  margin-top: -32px;
}

.account-body h2 {
  margin-top: 8px;
  font-size: 19px;
}

.role {
  font-size: 10px;
  color: var(--ink-3);
  letter-spacing: 1px;
}

.account-meta {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin: 18px 0;
}

.account-meta div {
  padding: 10px 12px;
  background: #faf7f2;
  border-radius: 8px;
}

.account-meta span {
  display: block;
  font-size: 9px;
  color: var(--ink-3);
}

.account-meta strong {
  display: block;
  font-size: 11px;
  margin-top: 2px;
}

.green {
  color: var(--teal);
}

.env-list {
  padding: 8px 20px 16px;
}

.env-item {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  padding: 9px 0;
  border-bottom: 1px dashed var(--line);
  font-size: 11px;
}

.env-item:last-child {
  border-bottom: 0;
}

.env-item span {
  color: var(--ink-3);
  flex-shrink: 0;
}

.env-item strong {
  font-weight: 600;
  text-align: right;
}

.module-grid {
  padding: 14px 20px 20px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.module-item {
  display: flex;
  gap: 8px;
  padding: 10px;
  background: #faf7f2;
  border-radius: 8px;
}

.check {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: var(--teal-soft);
  color: var(--teal);
  font-size: 9px;
  display: grid;
  place-items: center;
  flex-shrink: 0;
  margin-top: 2px;
}

.module-item strong {
  font-size: 11px;
}

.module-item p {
  font-size: 9px;
  color: var(--ink-3);
  margin-top: 1px;
}

.api-list {
  padding: 8px 20px 16px;
}

.api-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px dashed var(--line);
}

.api-item:last-child {
  border-bottom: 0;
}

.api-item strong {
  display: block;
  font-size: 11px;
}

.api-item span {
  display: block;
  font-size: 9px;
  color: var(--ink-3);
  margin-top: 1px;
}

.about {
  display: flex;
  gap: 14px;
  padding: 18px 20px 10px;
}

.about-logo {
  width: 48px;
  height: 48px;
  border-radius: 13px;
  background: #faf3ec;
  display: grid;
  place-items: center;
  font-size: 23px;
}

.about strong {
  font-size: 14px;
}

.about p {
  font-size: 10px;
  color: var(--ink-3);
  line-height: 1.7;
}

.about-links {
  display: flex;
  gap: 16px;
  padding: 8px 20px 20px;
  font-size: 10px;
}

.about-links a {
  color: var(--coral-deep);
  font-weight: 600;
}

@media (max-width: 1000px) {
  .settings-grid {
    grid-template-columns: 1fr;
  }

  .account-card {
    grid-row: auto;
  }
}
</style>

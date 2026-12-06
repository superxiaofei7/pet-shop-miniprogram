<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { api } from '../api'
import { merchantApi } from '../api/merchant'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const isMerchantLogin = computed(() => route.meta.loginRole === 'MERCHANT')
const form = reactive({
  username: isMerchantLogin.value ? '' : 'admin',
  password: isMerchantLogin.value ? '' : 'admin123'
})

watch(isMerchantLogin, (merchant) => {
  form.username = merchant ? '' : 'admin'
  form.password = merchant ? '' : 'admin123'
})

async function submit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    if (isMerchantLogin.value) {
      const data = await merchantApi.login(form)
      if (data.role !== 'MERCHANT') {
        throw new Error('该账号不是商家账号，请联系平台管理员')
      }
      localStorage.setItem('merchant_token', data.token)
      localStorage.setItem('merchant_name', form.username.trim())
      ElMessage.success('商家登录成功')
      router.replace(String(route.query.redirect || '/merchant/dashboard'))
      return
    }

    const data = await api.login(form)
    if (data.role !== 'ADMIN') {
      throw new Error('该账号不是平台管理员账号')
    }
    localStorage.setItem('admin_token', data.token)
    localStorage.setItem('admin_name', '超级管理员')
    ElMessage.success('登录成功')
    router.replace(String(route.query.redirect || '/dashboard'))
  } catch (e: any) {
    ElMessage.error(e?.message || '登录失败，请检查账号和密码')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">
      <div class="visual">
        <div class="brand">
          <span class="brand-mark">🐾</span>
          <div><strong>宠爱之家</strong><small>PET &amp; LOVE · {{ isMerchantLogin ? 'MERCHANT' : 'ADMIN' }}</small></div>
        </div>
        <div class="visual-copy">
          <span class="pill">OPERATION CONSOLE</span>
          <h1>
            {{ isMerchantLogin ? '把门店的每一份服务，' : '把每一笔生意，' }}<br />
            都经营得<span>明明白白</span>。
          </h1>
          <p>
            {{ isMerchantLogin
              ? '专注本门店的商品、订单和服务预约，经营数据安全隔离。'
              : '商品、订单、会员、服务预约与 AI 运营数据，在一个后台里全部掌握。' }}
          </p>
        </div>
        <div class="preview">
          <div class="preview-head">
            <span>{{ isMerchantLogin ? '门店经营概览' : '平台经营概览' }}</span>
            <span class="live"><i></i> 实时</span>
          </div>
          <div class="preview-grid">
            <div><span>今日销售额</span><strong>¥ 12,680</strong><small class="up">↑ 18.2%</small></div>
            <div><span>今日订单</span><strong>86</strong><small class="up">↑ 9.4%</small></div>
          </div>
          <div class="preview-bars">
            <i v-for="(h, i) in [38, 55, 42, 68, 52, 84, 72, 92, 65, 78, 58, 88]" :key="i" :style="{ height: h + '%' }"></i>
          </div>
        </div>
        <div class="visual-foot">
          <span>© 2026 宠爱之家</span>
          <span>v1.0.0 · 演示环境</span>
        </div>
      </div>

      <div class="form-side">
        <div class="form-head">
          <span class="lock">🔐</span>
            <h2>{{ isMerchantLogin ? '商家登录' : '管理员登录' }}</h2>
            <p>{{ isMerchantLogin ? '登录门店工作台，处理本店日常业务。' : '登录平台运营后台，开始今天的工作。' }}</p>
        </div>

        <label class="field">
          <span>{{ isMerchantLogin ? '商家账号' : '管理员账号' }}</span>
          <el-input v-model="form.username" size="large" :placeholder="isMerchantLogin ? '请输入商家账号' : '请输入管理员账号'" @keyup.enter="submit">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </label>
        <label class="field">
          <span>密码</span>
          <el-input v-model="form.password" type="password" show-password size="large" placeholder="请输入密码" @keyup.enter="submit">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </label>

        <div class="row">
          <el-checkbox>记住登录状态</el-checkbox>
          <a>忘记密码？</a>
        </div>

        <button class="login-btn" :disabled="loading" @click="submit">
          {{ loading ? '登录中…' : (isMerchantLogin ? '登录商家工作台' : '登录管理后台') }}
        </button>

        <div v-if="!isMerchantLogin" class="demo">
          <span>✦</span>
          <div>
            <strong>演示账号</strong>
            <p>admin / admin123</p>
          </div>
        </div>
        <div v-else class="demo merchant-hint">
          <span>✦</span>
          <div>
            <strong>商家账号</strong>
            <p>由平台管理员创建并绑定门店</p>
          </div>
        </div>

        <p class="tip">
          {{ isMerchantLogin ? '账号仅能访问已绑定门店的数据。' : '仅限授权运营人员访问，所有操作将被记录审计。' }}
        </p>
        <router-link v-if="isMerchantLogin" class="merchant-entry" to="/admin/login">平台管理员登录入口 →</router-link>
        <router-link v-else class="merchant-entry" to="/login">商家登录入口 →</router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 30px;
  background:
    radial-gradient(circle at 15% 15%, rgba(255, 122, 89, 0.15), transparent 38%),
    radial-gradient(circle at 85% 85%, rgba(47, 158, 143, 0.13), transparent 38%),
    #f2eee7;
}

.login-card {
  width: min(1020px, 100%);
  min-height: 640px;
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  border-radius: 26px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 30px 80px rgba(45, 35, 25, 0.16);
}

.visual {
  position: relative;
  padding: 36px 40px;
  background:
    radial-gradient(circle at 80% 0%, rgba(255, 122, 89, 0.28), transparent 45%),
    #1d2420;
  color: #b9c4bd;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.visual::after {
  content: '';
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(255, 255, 255, 0.06) 1px, transparent 1px);
  background-size: 24px 24px;
  mask-image: linear-gradient(to bottom, transparent, #000 40%, transparent);
}

.brand {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-mark {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: var(--coral);
  display: grid;
  place-items: center;
  font-size: 18px;
}

.brand strong {
  display: block;
  color: #fff;
  font-size: 16px;
  font-weight: 800;
}

.brand small {
  display: block;
  font-size: 8px;
  color: #7e8d84;
  letter-spacing: 1.5px;
  margin-top: 2px;
}

.visual-copy {
  position: relative;
  z-index: 2;
  margin-top: 50px;
}

.pill {
  font-size: 9px;
  letter-spacing: 3px;
  color: #ffb59b;
  border: 1px solid rgba(255, 122, 89, 0.35);
  padding: 4px 10px;
  border-radius: 999px;
}

.visual-copy h1 {
  margin: 16px 0 12px;
  font-size: 32px;
  line-height: 1.35;
  font-weight: 900;
  color: #fff;
  letter-spacing: -0.8px;
}

.visual-copy h1 span {
  color: var(--coral);
}

.visual-copy p {
  font-size: 12px;
  line-height: 1.9;
  color: #8d9b92;
  max-width: 380px;
}

.preview {
  position: relative;
  z-index: 2;
  margin-top: 28px;
  padding: 18px;
  border: 1px solid #334039;
  border-radius: 16px;
  background: rgba(35, 44, 38, 0.8);
  backdrop-filter: blur(6px);
}

.preview-head {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  color: #9eadA4;
}

.live {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #58c995;
}

.live i {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #58c995;
}

.preview-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  margin-top: 14px;
}

.preview-grid div {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.preview-grid span {
  font-size: 9px;
  color: #7e8d84;
}

.preview-grid strong {
  color: #fff;
  font-size: 22px;
  font-weight: 800;
}

.preview-grid small {
  font-size: 9px;
}

.up {
  color: #58c995;
}

.preview-bars {
  display: flex;
  align-items: flex-end;
  gap: 5px;
  height: 62px;
  margin-top: 14px;
}

.preview-bars i {
  flex: 1;
  background: linear-gradient(180deg, var(--coral), rgba(255, 122, 89, 0.18));
  border-radius: 3px 3px 0 0;
}

.visual-foot {
  position: relative;
  z-index: 2;
  margin-top: auto;
  padding-top: 18px;
  display: flex;
  justify-content: space-between;
  font-size: 9px;
  color: #5f6d64;
}

.form-side {
  padding: 56px 48px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.lock {
  font-size: 26px;
}

.form-head h2 {
  font-size: 26px;
  font-weight: 800;
  margin-top: 10px;
  letter-spacing: -0.5px;
}

.form-head p {
  font-size: 12px;
  color: var(--ink-3);
  margin: 4px 0 26px;
}

.field {
  display: block;
  margin-bottom: 16px;
}

.field > span {
  display: block;
  font-size: 11px;
  color: var(--ink-2);
  margin-bottom: 6px;
}

.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 11px;
  margin-bottom: 20px;
}

.row a {
  color: var(--coral-deep);
}

.login-btn {
  height: 46px;
  border: 0;
  border-radius: 10px;
  background: var(--ink);
  color: #fff;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
  transition: background 0.2s;
}

.login-btn:hover {
  background: var(--coral-deep);
}

.login-btn:disabled {
  opacity: 0.6;
}

.demo {
  display: flex;
  gap: 9px;
  align-items: center;
  margin-top: 16px;
  padding: 10px 12px;
  background: var(--teal-soft);
  border-radius: 9px;
}

.demo > span {
  color: var(--teal);
}

.demo strong {
  display: block;
  font-size: 10px;
  color: var(--teal-deep);
}

.demo p {
  font-size: 10px;
  color: #5f8e85;
}

.tip {
  margin-top: 22px;
  font-size: 9px;
  color: var(--ink-3);
  text-align: center;
}

.merchant-entry {
  display: block;
  margin-top: 12px;
  color: var(--teal-deep);
  font-size: 11px;
  text-align: center;
}

@media (max-width: 860px) {
  .login-card {
    grid-template-columns: 1fr;
  }

  .visual {
    display: none;
  }

  .form-side {
    padding: 40px 28px;
  }
}
</style>

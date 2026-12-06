<template>
  <view class="page">
    <view class="brand">
      <view class="brand-mark">🐾</view>
      <text class="brand-name">宠爱之家</text>
      <text class="brand-sub">商家工作台</text>
    </view>

    <view class="card">
      <text class="title">管理员登录</text>
      <text class="subtitle">登录后管理商品、订单与服务预约</text>

      <view class="field">
        <text>管理员账号</text>
        <input v-model.trim="form.username" placeholder="请输入管理员账号" confirm-type="next" />
      </view>
      <view class="field">
        <text>密码</text>
        <input v-model="form.password" password placeholder="请输入密码" confirm-type="done" @confirm="submit" />
      </view>

      <button class="submit" :disabled="loading" @tap="submit">
        {{ loading ? '登录中…' : '登录工作台' }}
      </button>
      <text class="hint">商家账号需由平台管理员创建并绑定门店</text>
      <text class="back" @tap="goBack">返回消费者小程序</text>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { merchantApi } from '../../common/merchant-request'

const form = reactive({ username: '', password: '' })
const loading = ref(false)

onLoad(() => {
  if (uni.getStorageSync('pet_admin_token')) {
    uni.redirectTo({ url: '/pages/merchant/index' })
  }
})

async function submit() {
  if (!form.username || !form.password) {
    uni.showToast({ title: '请输入账号和密码', icon: 'none' })
    return
  }
  if (loading.value) return
  loading.value = true
  try {
    const result = await merchantApi.login(form)
    uni.setStorageSync('pet_admin_token', result.token)
    uni.setStorageSync('pet_admin_name', form.username)
    uni.redirectTo({ url: '/pages/merchant/index' })
  } catch (error) {
    // 请求工具会显示后端返回的错误信息。
  } finally {
    loading.value = false
  }
}

function goBack() {
  uni.switchTab({ url: '/pages/user/user' })
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 90rpx 34rpx 50rpx;
  background: linear-gradient(160deg, #fff0e8, #fbf7f1 48%);
}

.brand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  margin-bottom: 48rpx;
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 70rpx;
  height: 70rpx;
  border-radius: 22rpx;
  background: #ff7a59;
  color: #fff;
  font-size: 34rpx;
}

.brand-name {
  font-size: 32rpx;
  font-weight: 800;
  color: #2b2622;
}

.brand-sub {
  align-self: flex-end;
  margin: 0 0 5rpx -4rpx;
  color: #8c837a;
  font-size: 20rpx;
}

.card {
  padding: 42rpx 34rpx 32rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 28rpx;
  background: #fff;
  box-shadow: 0 16rpx 45rpx rgba(74, 53, 35, 0.08);
}

.title,
.subtitle,
.field > text,
.hint,
.back {
  display: block;
}

.title {
  font-size: 38rpx;
  font-weight: 800;
  color: #2b2622;
}

.subtitle {
  margin-top: 10rpx;
  margin-bottom: 38rpx;
  color: #8c837a;
  font-size: 23rpx;
}

.field {
  margin-bottom: 26rpx;
}

.field > text {
  margin-bottom: 10rpx;
  color: #5d554d;
  font-size: 22rpx;
}

.field input {
  height: 88rpx;
  padding: 0 24rpx;
  border: 1rpx solid #ece3d7;
  border-radius: 14rpx;
  background: #fffdfa;
  font-size: 25rpx;
}

.submit {
  height: 88rpx;
  margin-top: 8rpx;
  border: none;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #ff8d6d, #ef5b37);
  color: #fff;
  font-size: 27rpx;
  font-weight: 700;
  line-height: 88rpx;
}

.submit[disabled] {
  opacity: 0.6;
}

.hint {
  margin-top: 20rpx;
  color: #a2958a;
  font-size: 20rpx;
  text-align: center;
}

.back {
  margin-top: 28rpx;
  color: #ef5b37;
  font-size: 22rpx;
  text-align: center;
}
</style>

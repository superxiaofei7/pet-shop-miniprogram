<template>
  <view class="chat-page">
    <scroll-view
      scroll-y
      class="messages"
      :scroll-into-view="scrollTo"
      :scroll-with-animation="true"
    >
      <view
        v-for="(message, index) in messages"
        :id="'msg-' + index"
        :key="index"
        class="message"
        :class="message.role"
      >
        <view v-if="message.role === 'ai'" class="avatar">🐾</view>
        <view class="bubble-wrap">
          <view class="bubble">{{ message.content }}</view>
          <text v-if="message.source" class="source">{{ sourceLabel[message.source] || message.source }}</text>
        </view>
        <view v-if="message.role === 'user'" class="avatar user-avatar">我</view>
      </view>
      <view v-if="sending" id="msg-loading" class="message ai">
        <view class="avatar">🐾</view>
        <view class="bubble typing">正在思考…</view>
      </view>
      <view class="scroll-anchor" id="msg-bottom"></view>
    </scroll-view>

    <view class="suggestions">
      <scroll-view scroll-x :show-scrollbar="false">
        <text
          v-for="item in suggestions"
          :key="item"
          class="suggestion"
          @tap="send(item)"
        >
          {{ item }}
        </text>
      </scroll-view>
    </view>

    <view class="input-bar">
      <input
        v-model="input"
        class="input"
        placeholder="输入你的问题…"
        confirm-type="send"
        :adjust-position="true"
        @confirm="send()"
      />
      <view class="send" :class="{ disabled: !input.trim() || sending }" @tap="send()">发送</view>
    </view>
  </view>
</template>

<script setup>
import { nextTick, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { api } from '../../common/request'

const messages = ref([
  {
    role: 'ai',
    content: '你好，我是宠爱之家的 AI 养宠助手 🐾\n可以帮你挑粮、解读成分、查询订单、介绍门店服务。告诉我毛孩子的品种、年龄和需求吧～',
    source: 'welcome'
  }
])
const input = ref('')
const sending = ref(false)
const sessionId = ref('')
const suggestions = ref([])
const scrollTo = ref('')

const sourceLabel = {
  knowledge: '知识库',
  llm: '大模型',
  fallback: '智能兜底',
  welcome: 'AI 助手'
}

function scrollBottom() {
  nextTick(() => {
    scrollTo.value = ''
    nextTick(() => {
      scrollTo.value = 'msg-bottom'
    })
  })
}

async function send(text) {
  const message = (text || input.value).trim()
  if (!message || sending.value) return
  messages.value.push({ role: 'user', content: message })
  input.value = ''
  sending.value = true
  scrollBottom()
  try {
    const data = await api.aiChat({ message, sessionId: sessionId.value })
    sessionId.value = data.sessionId
    messages.value.push({ role: 'ai', content: data.answer, source: data.source })
    if (data.suggestions && data.suggestions.length) suggestions.value = data.suggestions
  } catch (e) {
    messages.value.push({ role: 'ai', content: '抱歉，服务暂时不可用，请稍后再试或联系人工客服 400-888-2026。', source: 'error' })
  } finally {
    sending.value = false
    scrollBottom()
  }
}

onLoad(async (options) => {
  try {
    suggestions.value = await api.aiSuggestions()
  } catch (e) {
    suggestions.value = ['幼猫吃什么猫粮？', '怎么预约洗护？']
  }
  if (options.q) {
    send(decodeURIComponent(options.q))
  }
})
</script>

<style scoped>
.chat-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #fbf7f1;
}

.messages {
  flex: 1;
  padding: 24rpx;
  min-height: 0;
}

.message {
  display: flex;
  gap: 12rpx;
  margin-bottom: 22rpx;
  max-width: 86%;
}

.message.user {
  width: 100%;
  max-width: 100%;
  justify-content: flex-end;
}

.avatar {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  background: #e2f4f0;
  text-align: center;
  line-height: 60rpx;
  font-size: 28rpx;
  flex-shrink: 0;
}

.message.user .avatar {
  background: #2b2622;
  color: #fff;
  font-size: 20rpx;
}

.bubble-wrap {
  min-width: 0;
}

.message.user .bubble-wrap {
  max-width: calc(100% - 72rpx);
}

.bubble {
  padding: 20rpx 24rpx;
  border-radius: 20rpx;
  border-top-left-radius: 6rpx;
  background: #fff;
  font-size: 26rpx;
  line-height: 1.7;
  color: #2b2622;
  white-space: pre-line;
}

.message.user .bubble {
  background: #ff7a59;
  color: #fff;
  border-top-left-radius: 20rpx;
  border-top-right-radius: 6rpx;
}

.source {
  display: block;
  margin-top: 6rpx;
  font-size: 18rpx;
  color: #b3a89c;
}

.typing {
  color: #8c837a;
}

.suggestions {
  padding: 0 24rpx 12rpx;
  white-space: nowrap;
}

.suggestion {
  display: inline-block;
  padding: 8rpx 18rpx;
  margin-right: 10rpx;
  background: #fff;
  border: 1rpx solid #ece3d7;
  border-radius: 999rpx;
  font-size: 20rpx;
  color: #5d554d;
  max-width: 400rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  vertical-align: middle;
}

.input-bar {
  display: flex;
  align-items: center;
  padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
  background: #fff;
  border-top: 1rpx solid #ece3d7;
}

.input {
  flex: 1;
  height: 76rpx;
  padding: 0 24rpx;
  background: #fbf7f1;
  border-radius: 999rpx;
  font-size: 24rpx;
}

.send {
  width: 120rpx;
  height: 76rpx;
  line-height: 76rpx;
  margin-left: 12rpx;
  text-align: center;
  border-radius: 999rpx;
  background: #ff7a59;
  color: #fff;
  font-size: 24rpx;
  font-weight: 700;
}

.send.disabled {
  opacity: 0.45;
}

.scroll-anchor {
  height: 10rpx;
}
</style>

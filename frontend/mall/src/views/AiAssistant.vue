<script setup lang="ts">
import { nextTick, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '../api'
import { money } from '../utils/format'

const route = useRoute()
const router = useRouter()

const messages = ref<any[]>([
  {
    role: 'ai',
    content: '你好，我是宠爱之家的 AI 养宠助手 🐾\n可以帮你挑粮、解读成分、查询订单、介绍门店服务。告诉我你家毛孩子的品种、年龄和需求吧～',
    source: 'welcome',
    time: now()
  }
])
const input = ref('')
const sending = ref(false)
const sessionId = ref('')
const suggestions = ref<string[]>([])
const recommend = ref<any[]>([])
const chatRef = ref<HTMLElement>()

function now() {
  return new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

function scrollBottom() {
  nextTick(() => {
    if (chatRef.value) {
      chatRef.value.scrollTop = chatRef.value.scrollHeight
    }
  })
}

async function send(text?: string) {
  const message = (text ?? input.value).trim()
  if (!message || sending.value) return
  messages.value.push({ role: 'user', content: message, time: now() })
  input.value = ''
  sending.value = true
  scrollBottom()
  try {
    const data = await api.aiChat({ message, sessionId: sessionId.value })
    sessionId.value = data.sessionId
    messages.value.push({
      role: 'ai',
      content: data.answer,
      source: data.source,
      time: now()
    })
    if (data.suggestions?.length) {
      suggestions.value = data.suggestions
    }
  } catch {
    messages.value.push({
      role: 'ai',
      content: '抱歉，网络似乎开小差了，请稍后再试，或联系人工客服 400-888-2026。',
      source: 'error',
      time: now()
    })
  } finally {
    sending.value = false
    scrollBottom()
  }
}

function reset() {
  messages.value = [
    {
      role: 'ai',
      content: '会话已刷新。还有什么想了解的，尽管问我～',
      source: 'welcome',
      time: now()
    }
  ]
  sessionId.value = ''
}

const sourceLabel: Record<string, string> = {
  knowledge: '知识库',
  llm: '大模型',
  fallback: '智能兜底',
  welcome: 'AI 助手',
  error: '系统提示'
}

onMounted(async () => {
  try {
    const [s, r] = await Promise.all([api.aiSuggestions(), api.aiRecommend(4)])
    suggestions.value = s
    recommend.value = r
  } catch {
    /* ignore */
  }
  const q = String(route.query.q || '')
  if (q) {
    await send(q)
  }
})
</script>

<template>
  <div class="ai-page">
    <div class="container ai-layout">
      <aside class="ai-side">
        <div class="panel intro-card">
          <div class="intro-icon">🐾</div>
          <h2>宠爱 AI 助手</h2>
          <p>结合商品库与养宠知识库，为你提供 7×24 小时的选购与养护建议。</p>
          <div class="intro-tags">
            <span>语义搜索</span><span>成分解读</span><span>订单查询</span><span>服务推荐</span>
          </div>
        </div>

        <div class="panel side-block">
          <h3>可以这样问</h3>
          <button v-for="item in suggestions.slice(0, 5)" :key="item" class="suggestion" @click="send(item)">
            <span>“</span>{{ item }}
          </button>
        </div>

        <div class="panel side-block">
          <h3>AI 为你推荐</h3>
          <div class="recommend-list">
            <div
              v-for="product in recommend"
              :key="product.id"
              class="recommend-item"
              @click="router.push(`/product/${product.id}`)"
            >
              <img :src="product.mainImage" :alt="product.name" />
              <div>
                <strong>{{ product.name }}</strong>
                <span class="price">¥{{ money(product.price) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="tip-card">
          <span>💡</span>
          <p>AI 回答仅供参考，疾病诊断请及时咨询执业兽医。</p>
        </div>
      </aside>

      <main class="panel chat">
        <header class="chat-head">
          <div class="chat-title">
            <span class="bot-avatar">🐾</span>
            <div>
              <strong>AI 养宠助手</strong>
              <small><i></i> 在线 · 知识库已更新至 2026.12</small>
            </div>
          </div>
          <button class="reset-btn" @click="reset">
            <el-icon><RefreshRight /></el-icon> 新对话
          </button>
        </header>

        <div ref="chatRef" class="messages">
          <div v-for="(message, index) in messages" :key="index" class="message" :class="message.role">
            <div v-if="message.role === 'ai'" class="avatar">🐾</div>
            <div class="message-body">
              <div class="bubble">
                <p>{{ message.content }}</p>
              </div>
              <div class="message-meta">
                <span>{{ message.time }}</span>
                <span v-if="message.role === 'ai' && message.source" class="source">
                  {{ sourceLabel[message.source] || message.source }}
                </span>
              </div>
            </div>
            <div v-if="message.role === 'user'" class="avatar user-avatar">我</div>
          </div>

          <div v-if="sending" class="message ai">
            <div class="avatar">🐾</div>
            <div class="message-body">
              <div class="bubble typing"><i></i><i></i><i></i></div>
            </div>
          </div>
        </div>

        <div class="quick-questions">
          <button v-for="item in suggestions.slice(0, 3)" :key="item" @click="send(item)">{{ item }}</button>
        </div>

        <div class="input-area">
          <el-input
            v-model="input"
            type="textarea"
            :rows="2"
            resize="none"
            maxlength="500"
            placeholder="输入你的问题，例如：3 个月的英短软便吃什么？"
            @keydown.enter.exact.prevent="send()"
          />
          <button class="send-btn" :disabled="sending || !input.trim()" @click="send()">
            <el-icon><Promotion /></el-icon>
          </button>
        </div>
        <p class="input-tip">Enter 发送 · Shift + Enter 换行 · 内容由 AI 生成，请自行甄别</p>
      </main>
    </div>
  </div>
</template>

<style scoped>
.ai-page {
  padding: 28px 0 40px;
  background:
    radial-gradient(circle at 90% 0%, rgba(47, 158, 143, 0.1), transparent 35%),
    var(--cream);
}

.ai-layout {
  display: grid;
  grid-template-columns: 300px 1fr;
  gap: 20px;
  align-items: start;
}

.ai-side {
  display: flex;
  flex-direction: column;
  gap: 14px;
  position: sticky;
  top: 96px;
}

.intro-card {
  padding: 22px;
  background: var(--ink);
  color: #d9cabb;
  border: 0;
}

.intro-icon {
  width: 46px;
  height: 46px;
  border-radius: 14px;
  background: var(--coral);
  display: grid;
  place-items: center;
  font-size: 22px;
}

.intro-card h2 {
  color: #fff;
  font-size: 19px;
  margin-top: 12px;
}

.intro-card p {
  font-size: 12px;
  line-height: 1.8;
  margin-top: 6px;
}

.intro-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 14px;
}

.intro-tags span {
  font-size: 10px;
  padding: 3px 9px;
  border-radius: 999px;
  border: 1px solid #453c35;
  color: #b9aa99;
}

.side-block {
  padding: 18px;
}

.side-block h3 {
  font-size: 13px;
  margin-bottom: 10px;
}

.suggestion {
  display: block;
  width: 100%;
  text-align: left;
  padding: 8px 10px;
  margin-bottom: 6px;
  border: 0;
  border-radius: 8px;
  background: var(--cream);
  font-size: 11.5px;
  color: var(--ink-2);
  cursor: pointer;
  line-height: 1.5;
}

.suggestion:hover {
  background: var(--coral-soft);
  color: var(--coral-deep);
}

.suggestion span {
  color: var(--coral);
  margin-right: 2px;
}

.recommend-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.recommend-item {
  display: flex;
  gap: 9px;
  cursor: pointer;
}

.recommend-item img {
  width: 52px;
  height: 52px;
  border-radius: 9px;
  object-fit: cover;
  background: var(--sand);
}

.recommend-item strong {
  font-size: 11px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.recommend-item .price {
  display: block;
  font-size: 12px;
  margin-top: 3px;
}

.tip-card {
  display: flex;
  gap: 8px;
  padding: 14px;
  border-radius: 12px;
  background: #fff8e8;
  border: 1px solid #f3e3c2;
}

.tip-card p {
  font-size: 10.5px;
  color: #8a723f;
  line-height: 1.6;
}

.chat {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 185px);
  min-height: 560px;
  overflow: hidden;
}

.chat-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 22px;
  border-bottom: 1px solid var(--line);
}

.chat-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.bot-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--coral-soft);
  display: grid;
  place-items: center;
  font-size: 19px;
}

.chat-title strong {
  display: block;
  font-size: 14px;
}

.chat-title small {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 10px;
  color: var(--ink-3);
}

.chat-title i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #3ec28f;
}

.reset-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  border: 1px solid var(--line);
  background: #fff;
  border-radius: 8px;
  padding: 6px 11px;
  font-size: 11px;
  color: var(--ink-2);
  cursor: pointer;
}

.messages {
  flex: 1;
  overflow-y: auto;
  padding: 22px;
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.message {
  display: flex;
  gap: 10px;
  max-width: 82%;
}

.message.user {
  margin-left: auto;
  flex-direction: row;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--teal-soft);
  display: grid;
  place-items: center;
  font-size: 15px;
  flex-shrink: 0;
}

.user-avatar {
  background: var(--ink);
  color: #fff;
  font-size: 11px;
  font-weight: 700;
}

.message-body {
  min-width: 0;
}

.bubble {
  padding: 12px 15px;
  border-radius: 14px;
  background: var(--cream);
  border-bottom-left-radius: 4px;
  font-size: 13px;
  line-height: 1.75;
  color: var(--ink);
}

.bubble p {
  white-space: pre-line;
}

.message.user .bubble {
  background: var(--coral);
  color: #fff;
  border-bottom-left-radius: 14px;
  border-bottom-right-radius: 4px;
}

.message-meta {
  display: flex;
  gap: 8px;
  margin-top: 4px;
  font-size: 9px;
  color: var(--ink-3);
}

.message.user .message-meta {
  justify-content: flex-end;
}

.source {
  padding: 0 6px;
  border-radius: 4px;
  background: var(--teal-soft);
  color: var(--teal-deep);
}

.typing {
  display: flex;
  gap: 4px;
  align-items: center;
  padding: 15px;
}

.typing i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #b8a99a;
  animation: blink 1.2s infinite;
}

.typing i:nth-child(2) {
  animation-delay: 0.2s;
}

.typing i:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes blink {
  0%,
  80%,
  100% {
    opacity: 0.3;
    transform: translateY(0);
  }
  40% {
    opacity: 1;
    transform: translateY(-3px);
  }
}

.quick-questions {
  display: flex;
  gap: 6px;
  padding: 0 22px 10px;
  flex-wrap: wrap;
}

.quick-questions button {
  padding: 5px 11px;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: #fff;
  font-size: 10.5px;
  color: var(--ink-2);
  cursor: pointer;
}

.quick-questions button:hover {
  border-color: var(--coral);
  color: var(--coral-deep);
}

.input-area {
  display: flex;
  align-items: flex-end;
  gap: 8px;
  padding: 12px 22px;
  border-top: 1px solid var(--line);
}

.input-area .el-textarea {
  flex: 1;
}

.input-area :deep(.el-textarea__inner) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px var(--line) inset;
  padding: 9px 12px;
  font-size: 13px;
}

.send-btn {
  width: 44px;
  height: 44px;
  border: 0;
  border-radius: 12px;
  background: var(--coral);
  color: #fff;
  display: grid;
  place-items: center;
  font-size: 18px;
  cursor: pointer;
  flex-shrink: 0;
}

.send-btn:disabled {
  background: #e8dcd0;
  cursor: not-allowed;
}

.input-tip {
  padding: 0 22px 10px;
  font-size: 9px;
  color: var(--ink-3);
  text-align: center;
}

@media (max-width: 900px) {
  .ai-layout {
    grid-template-columns: 1fr;
  }

  .ai-side {
    position: static;
    display: none;
  }

  .chat {
    height: calc(100vh - 110px);
    min-height: 560px;
  }
}
</style>

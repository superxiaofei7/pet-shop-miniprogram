<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { api } from '../api'

const activeTab = ref('knowledge')
const loading = ref(false)
const knowledge = ref<any[]>([])
const keyword = ref('')
const logs = ref<any[]>([])
const logTotal = ref(0)
const logPage = ref(1)
const logSize = ref(8)
const costDays = ref(30)
const costStats = ref<any>({
  records: [],
  totalCalls: 0,
  promptTokens: 0,
  completionTokens: 0,
  totalTokens: 0,
  totalCost: 0
})
const prompts = ref<any[]>([])

const knowledgeDialog = ref(false)
const saving = ref(false)
const editingId = ref<number | null>(null)
const form = reactive<any>({
  category: '商品',
  question: '',
  keywords: '',
  content: '',
  status: 1
})

const promptDialog = ref(false)
const currentPrompt = ref<any>(null)
const promptContent = ref('')

const categories = ['商品', '物流', '售后', '服务', '会员', '支付', '宠物健康', '其他']

async function loadKnowledge() {
  loading.value = true
  try {
    knowledge.value = await api.knowledge({ keyword: keyword.value || undefined })
  } finally {
    loading.value = false
  }
}

async function loadLogs() {
  loading.value = true
  try {
    const data = await api.aiLogs({ page: logPage.value, size: logSize.value })
    logs.value = data.records
    logTotal.value = data.total
  } finally {
    loading.value = false
  }
}

async function loadCostStats() {
  loading.value = true
  try {
    costStats.value = await api.aiCostStats({ days: costDays.value })
  } finally {
    loading.value = false
  }
}

async function loadPrompts() {
  loading.value = true
  try {
    prompts.value = await api.prompts()
  } finally {
    loading.value = false
  }
}

function switchTab(tab: string) {
  activeTab.value = tab
  if (tab === 'knowledge') loadKnowledge()
  if (tab === 'logs') loadLogs()
  if (tab === 'costs') loadCostStats()
  if (tab === 'prompts') loadPrompts()
}

function openCreate() {
  editingId.value = null
  Object.assign(form, { category: '商品', question: '', keywords: '', content: '', status: 1 })
  knowledgeDialog.value = true
}

function openEdit(row: any) {
  editingId.value = row.id
  Object.assign(form, {
    category: row.category,
    question: row.question,
    keywords: row.keywords,
    content: row.content,
    status: row.status
  })
  knowledgeDialog.value = true
}

async function saveKnowledge() {
  if (!form.question || !form.content) {
    ElMessage.warning('请填写问题与答案')
    return
  }
  saving.value = true
  try {
    if (editingId.value) {
      await api.updateKnowledge(editingId.value, form)
      ElMessage.success('知识条目已更新')
    } else {
      await api.createKnowledge(form)
      ElMessage.success('知识条目已新增')
    }
    knowledgeDialog.value = false
    await loadKnowledge()
  } finally {
    saving.value = false
  }
}

async function removeKnowledge(row: any) {
  await ElMessageBox.confirm('确定删除该知识条目吗？', '删除知识', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await api.deleteKnowledge(row.id)
  ElMessage.success('已删除')
  await loadKnowledge()
}

function openPrompt(prompt: any) {
  currentPrompt.value = prompt
  promptContent.value = prompt.content
  promptDialog.value = true
}

async function savePrompt() {
  await api.updatePrompt(currentPrompt.value.id, { ...currentPrompt.value, content: promptContent.value })
  ElMessage.success('Prompt 已保存')
  promptDialog.value = false
  await loadPrompts()
}

function sourceType(source: string) {
  return source === 'knowledge' ? 'success' : source === 'llm' ? 'primary' : 'info'
}

onMounted(() => {
  loadKnowledge()
  loadLogs()
  loadPrompts()
})
</script>

<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h1>AI 运营中心</h1>
        <p>维护 RAG 知识库、Prompt 模板，洞察每一次 AI 对话。</p>
      </div>
      <el-tag type="success" effect="plain" round>
        <span class="live-dot"></span> AI 服务运行中
      </el-tag>
    </div>

    <div class="ai-overview">
      <div class="overview-card">
        <span class="ov-icon">📚</span>
        <div><strong>{{ knowledge.length }}</strong><span>知识库条目</span></div>
      </div>
      <div class="overview-card">
        <span class="ov-icon">💬</span>
        <div><strong>{{ logTotal }}</strong><span>累计对话</span></div>
      </div>
      <div class="overview-card">
        <span class="ov-icon">🧩</span>
        <div><strong>{{ prompts.length }}</strong><span>Prompt 模板</span></div>
      </div>
      <div class="overview-card hint">
        <span>💡</span>
        <p>演示环境默认使用本地知识库；配置 <code>AI_ENABLED=true</code> 与 API Key 后可切换大模型。</p>
      </div>
    </div>

    <div class="card">
      <div class="card-tabs">
        <button :class="{ active: activeTab === 'knowledge' }" @click="switchTab('knowledge')">知识库</button>
        <button :class="{ active: activeTab === 'logs' }" @click="switchTab('logs')">对话日志</button>
        <button :class="{ active: activeTab === 'costs' }" @click="switchTab('costs')">按日成本</button>
        <button :class="{ active: activeTab === 'prompts' }" @click="switchTab('prompts')">Prompt 模板</button>
      </div>

      <div v-if="activeTab === 'knowledge'" class="card-body">
        <div class="toolbar">
          <el-input v-model="keyword" placeholder="搜索问题 / 关键词 / 分类" clearable style="width: 260px" @keyup.enter="loadKnowledge">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-button type="primary" plain @click="loadKnowledge">查询</el-button>
          <div class="spacer"></div>
          <el-button type="primary" @click="openCreate">+ 新增知识</el-button>
        </div>

        <el-table v-loading="loading" :data="knowledge" row-key="id">
          <el-table-column prop="category" label="分类" width="100">
            <template #default="{ row }"><el-tag size="small" effect="plain">{{ row.category }}</el-tag></template>
          </el-table-column>
          <el-table-column prop="question" label="标准问题" min-width="180" />
          <el-table-column label="关键词" min-width="150">
            <template #default="{ row }"><span class="muted">{{ row.keywords }}</span></template>
          </el-table-column>
          <el-table-column label="答案预览" min-width="280">
            <template #default="{ row }">
              <span class="answer-preview">{{ row.content }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag size="small" :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="110" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="removeKnowledge(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div v-if="activeTab === 'logs'" class="card-body">
        <div class="toolbar">
          <span class="muted">最近对话记录，用于评估回答质量与成本。</span>
          <div class="spacer"></div>
          <el-button :icon="'Refresh'" @click="loadLogs">刷新</el-button>
        </div>
        <el-table v-loading="loading" :data="logs" row-key="id">
          <el-table-column prop="question" label="用户提问" min-width="200" />
          <el-table-column label="AI 回答" min-width="300">
            <template #default="{ row }">
              <el-tooltip :content="row.answer" placement="top" :show-after="300">
                <span class="answer-preview">{{ row.answer }}</span>
              </el-tooltip>
            </template>
          </el-table-column>
          <el-table-column label="来源" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="sourceType(row.source)">{{ row.source }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="tokens" label="Token" width="80" />
          <el-table-column label="估算成本" width="100">
            <template #default="{ row }">¥{{ Number(row.cost || 0).toFixed(4) }}</template>
          </el-table-column>
          <el-table-column prop="createTime" label="时间" width="150" />
        </el-table>
        <div class="pagination">
          <el-pagination
            background
            layout="total, prev, pager, next"
            :total="logTotal"
            :page-size="logSize"
            :current-page="logPage"
            @current-change="(p: number) => { logPage = p; loadLogs() }"
          />
        </div>
      </div>

      <div v-if="activeTab === 'costs'" class="card-body">
        <div class="toolbar">
          <span class="muted">按日期汇总大模型调用次数、Token 与估算成本；费率按 ¥0.000002/Token 估算，实际以供应商账单为准。</span>
          <div class="spacer"></div>
          <el-select v-model="costDays" style="width: 130px" @change="loadCostStats">
            <el-option label="最近 7 天" :value="7" />
            <el-option label="最近 30 天" :value="30" />
            <el-option label="最近 90 天" :value="90" />
            <el-option label="最近 365 天" :value="365" />
          </el-select>
          <el-button :icon="'Refresh'" @click="loadCostStats">刷新</el-button>
        </div>
        <div class="cost-summary">
          <div><span>模型调用</span><strong>{{ costStats.totalCalls || 0 }}</strong></div>
          <div><span>Prompt Tokens</span><strong>{{ costStats.promptTokens || 0 }}</strong></div>
          <div><span>Completion Tokens</span><strong>{{ costStats.completionTokens || 0 }}</strong></div>
          <div><span>估算成本</span><strong>¥{{ Number(costStats.totalCost || 0).toFixed(4) }}</strong></div>
        </div>
        <el-table v-loading="loading" :data="costStats.records" row-key="id" empty-text="暂无大模型调用成本数据">
          <el-table-column prop="statDate" label="日期" width="140" />
          <el-table-column prop="scene" label="场景" width="120">
            <template #default="{ row }">{{ row.scene === 'chat' ? 'AI 对话' : row.scene }}</template>
          </el-table-column>
          <el-table-column prop="calls" label="模型调用次数" width="140" />
          <el-table-column prop="promptTokens" label="Prompt Tokens" min-width="140" />
          <el-table-column prop="completionTokens" label="Completion Tokens" min-width="160" />
          <el-table-column label="估算成本" width="130">
            <template #default="{ row }">¥{{ Number(row.cost || 0).toFixed(4) }}</template>
          </el-table-column>
        </el-table>
      </div>

      <div v-if="activeTab === 'prompts'" class="card-body">
        <div class="prompt-grid" v-loading="loading">
          <div v-for="prompt in prompts" :key="prompt.id" class="prompt-card">
            <div class="prompt-head">
              <el-tag size="small" effect="dark">{{ prompt.scene }}</el-tag>
              <span class="muted">{{ prompt.version }}</span>
            </div>
            <h4>{{ prompt.name }}</h4>
            <p>{{ prompt.content }}</p>
            <div class="prompt-foot">
              <span class="muted">已启用</span>
              <el-button link type="primary" @click="openPrompt(prompt)">编辑模板</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="knowledgeDialog" :title="editingId ? '编辑知识' : '新增知识'" width="600px">
      <el-form label-width="80px">
        <el-form-item label="分类">
          <el-select v-model="form.category" style="width: 100%">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="标准问题">
          <el-input v-model="form.question" placeholder="例如：订单多久发货？" />
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="form.keywords" placeholder="逗号分隔，例如：发货,物流,多久" />
        </el-form-item>
        <el-form-item label="答案">
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="AI 将优先基于该答案回复" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="knowledgeDialog = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveKnowledge">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="promptDialog" title="编辑 Prompt 模板" width="620px">
      <p class="muted" style="margin-bottom: 10px">{{ currentPrompt?.name }} · {{ currentPrompt?.scene }} · {{ currentPrompt?.version }}</p>
      <el-input v-model="promptContent" type="textarea" :rows="10" />
      <template #footer>
        <el-button @click="promptDialog = false">取消</el-button>
        <el-button type="primary" @click="savePrompt">保存模板</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.live-dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #3ec28f;
  margin-right: 5px;
  vertical-align: 1px;
}

.ai-overview {
  display: grid;
  grid-template-columns: repeat(3, 1fr) 1.6fr;
  gap: 14px;
  margin-bottom: 18px;
}

.overview-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 18px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 14px;
}

.ov-icon {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  background: #faf3ec;
  display: grid;
  place-items: center;
  font-size: 18px;
}

.overview-card strong {
  display: block;
  font-size: 21px;
  font-weight: 900;
}

.overview-card span {
  font-size: 10px;
  color: var(--ink-3);
}

.overview-card.hint {
  align-items: flex-start;
  background: #fdf8ee;
  border-color: #f1e3c7;
}

.overview-card.hint p {
  font-size: 10.5px;
  color: #8a723f;
  line-height: 1.7;
}

.overview-card.hint code {
  background: #fff;
  padding: 1px 4px;
  border-radius: 3px;
}

.card-tabs {
  display: flex;
  gap: 4px;
  padding: 12px 18px 0;
  border-bottom: 1px solid var(--line);
}

.card-tabs button {
  padding: 10px 16px;
  border: 0;
  border-bottom: 2px solid transparent;
  background: transparent;
  color: var(--ink-3);
  font-size: 12px;
  cursor: pointer;
}

.card-tabs button.active {
  color: var(--coral-deep);
  border-bottom-color: var(--coral);
  font-weight: 700;
}

.cost-summary {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.cost-summary > div {
  display: flex;
  flex-direction: column;
  gap: 5px;
  padding: 14px 16px;
  border: 1px solid var(--line);
  border-radius: 10px;
  background: #fcfaf6;
}

.cost-summary span {
  color: var(--ink-3);
  font-size: 11px;
}

.cost-summary strong {
  color: var(--ink);
  font-size: 18px;
}

.answer-preview {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  font-size: 11px;
  color: var(--ink-2);
  line-height: 1.6;
}

.prompt-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
}

.prompt-card {
  padding: 18px;
  border: 1px solid var(--line);
  border-radius: 12px;
  background: #fcfaf6;
}

.prompt-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.prompt-card h4 {
  margin: 10px 0 6px;
  font-size: 13px;
}

.prompt-card p {
  font-size: 11px;
  color: var(--ink-3);
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 4;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.prompt-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px dashed var(--line);
}

@media (max-width: 1100px) {
  .ai-overview {
    grid-template-columns: repeat(2, 1fr);
  }

  .overview-card.hint {
    grid-column: 1 / -1;
  }
}

@media (max-width: 700px) {
  .cost-summary {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .prompt-grid {
    grid-template-columns: 1fr;
  }
}
</style>

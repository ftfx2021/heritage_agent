<!-- eslint-disable -->
<template>
  <div class="heritage-agent-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-header-inner">
        <div class="page-breadcrumb">
          <a @click="$router.push('/')">首页</a>
          <span class="separator">&gt;</span>
          <span class="current">非遗智能助手</span>
        </div>
        <div class="page-title-row">
          <h1 class="page-title">
            <span class="deco"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
            <span class="title-text">非遗智能助手</span>
            <span class="deco deco-right"><img src="@/assets/icons/bracket-icon.svg" alt="" /></span>
          </h1>
          <div class="title-divider">
            <img src="@/assets/icons/line-left.svg" class="divider-ornament" alt="" />
            <div class="divider-line"></div>
            <img src="@/assets/icons/line-right.svg" class="divider-ornament" alt="" />
          </div>
        </div>
      </div>
    </div>

    <div class="page-body">
      <div class="agent-layout">
        <!-- 左侧功能栏 -->
        <aside class="agent-sidebar">
          <div class="sidebar-section">
            <h3 class="sidebar-title">功能操作</h3>
            <button class="filter-tag sidebar-btn" @click="showSessionDialog">
              <i class="fas fa-history"></i> 对话历史
            </button>
            <button class="filter-tag sidebar-btn" @click="clearChat" :disabled="messages.length === 0 || isLoading">
              <i class="fas fa-plus"></i> 新建对话
            </button>
          </div>
          <div class="sidebar-section">
            <h3 class="sidebar-title">智能体能力</h3>
            <div class="capability-grid">
              <span class="capability-chip"><i class="fas fa-palette"></i>非遗知识</span>
              <span class="capability-chip"><i class="fas fa-user-tie"></i>传承人查询</span>
              <span class="capability-chip"><i class="fas fa-calendar-alt"></i>活动推荐</span>
              <span class="capability-chip"><i class="fas fa-graduation-cap"></i>课程推荐</span>
              <span class="capability-chip"><i class="fas fa-store"></i>商品查询</span>
              <span class="capability-chip"><i class="fas fa-search"></i>智能搜索</span>
              <span class="capability-chip"><i class="fas fa-image"></i>图片识别</span>
              <span class="capability-chip"><i class="fas fa-paint-brush"></i>AI绘图</span>
            </div>
          </div>
          <div class="sidebar-section">
            <h3 class="sidebar-title">使用提示</h3>
            <ul class="tips-list">
              <li>可以询问任何非遗技艺知识</li>
              <li>支持按类别、地域查询非遗项目</li>
              <li>支持多轮对话深入了解</li>
              <li>可以查询传承人和活动信息</li>
              <li>支持上传图片进行识别和问答</li>
              <li>可以让AI生成非遗相关图片</li>
            </ul>
          </div>
        </aside>

        <!-- 右侧聊天区 -->
        <div class="agent-main">
          <div class="chat-card">
            <!-- 对话历史区域 -->
            <div class="chat-history" ref="chatScrollArea">
              <!-- 欢迎消息 -->
              <div v-if="messages.length === 0" class="welcome-area">
                <div class="welcome-card">
                  <div class="welcome-icon">
                    <i class="fas fa-landmark"></i>
                  </div>
                  <h2 class="welcome-title">欢迎使用非遗智能助手</h2>
                  <p class="welcome-desc">
                    我可以帮您了解非遗知识、查询传承人信息、推荐活动课程和文创商品。
                    告诉我您想了解的非遗内容，让我为您开启文化探索之旅！
                  </p>
                  <div class="welcome-suggestions">
                    <h4 class="suggestions-label">试试这样问我：</h4>
                    <div class="suggestion-tags">
                      <span
                        v-for="(suggestion, index) in suggestions"
                        :key="index"
                        class="filter-tag suggestion-tag"
                        @click="useSuggestion(suggestion)"
                      >{{ suggestion }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 消息列表 -->
              <div class="messages-list">
                <div
                  v-for="(msg, index) in messages"
                  :key="msg.id"
                  class="message-item"
                  :class="{ 'message-user': msg.role === 'user', 'message-assistant': msg.role === 'assistant' }"
                >
                  <!-- 用户消息 -->
                  <div v-if="msg.role === 'user'" class="message-wrapper user-message-wrapper">
                    <div class="message-content user-content">
                      <div v-if="msg.image" class="message-image">
                        <img :src="msg.image" alt="上传的图片" />
                      </div>
                      <div class="message-text">{{ msg.content }}</div>
                    </div>
                    <div class="message-avatar user-avatar">
                      <i class="fas fa-user"></i>
                    </div>
                  </div>

                  <!-- AI 消息 -->
                  <div v-else class="message-wrapper assistant-message-wrapper">
                    <div class="message-avatar assistant-avatar">
                      <i class="fas fa-scroll"></i>
                    </div>
                    <div class="message-content assistant-content">
                      <!-- 思考过程展示 -->
                      <div v-if="msg.thinking && msg.thinking.length > 0" class="thinking-process">
                        <div v-if="isLoading && index === messages.length - 1" class="thinking-live">
                          <div class="thinking-live-header">
                            <i class="fas fa-spinner fa-spin thinking-live-icon"></i>
                            <span class="thinking-live-label">正在思考</span>
                            <span class="thinking-live-step">第 {{ msg.thinking.length }} 步</span>
                            <span class="thinking-live-detail">{{ getLastThinkingSummary(msg.thinking) }}</span>
                          </div>
                          <div class="thinking-live-toggle" @click="toggleThinking(index)">
                            <span>{{ msg.showThinking ? '收起详情' : '查看详情' }}</span>
                            <i :class="msg.showThinking ? 'fas fa-chevron-up' : 'fas fa-chevron-down'"></i>
                          </div>
                          <div v-show="msg.showThinking" class="thinking-steps-compact">
                            <div v-for="(step, stepIndex) in msg.thinking" :key="stepIndex" class="thinking-step-item">
                              <div class="thinking-step-line" @click="toggleStepDetail(msg, stepIndex)">
                                <span class="step-dot" :class="'dot-' + step.type"></span>
                                <span class="step-line-num">{{ step.step }}</span>
                                <span class="step-line-type" :class="'type-' + step.type">{{ getStepTypeLabel(step.type) }}</span>
                                <span v-if="step.tools && step.tools.length > 0" class="step-line-tools">{{ step.tools.join(', ') }}</span>
                                <i class="step-expand-icon" :class="step.expanded ? 'fas fa-chevron-up' : 'fas fa-chevron-down'"></i>
                              </div>
                              <div v-show="step.expanded" class="step-detail-content">{{ step.content }}</div>
                            </div>
                          </div>
                        </div>
                        <div v-else>
                          <div class="thinking-header" @click="toggleThinking(index)">
                            <i class="fas fa-brain"></i>
                            <span>思考过程 ({{ msg.thinking.length }} 步)</span>
                            <i :class="msg.showThinking ? 'fas fa-chevron-up' : 'fas fa-chevron-down'"></i>
                          </div>
                          <div v-show="msg.showThinking" class="thinking-steps-compact">
                            <div v-for="(step, stepIndex) in msg.thinking" :key="stepIndex" class="thinking-step-item">
                              <div class="thinking-step-line" @click="toggleStepDetail(msg, stepIndex)">
                                <span class="step-dot" :class="'dot-' + step.type"></span>
                                <span class="step-line-num">{{ step.step }}</span>
                                <span class="step-line-type" :class="'type-' + step.type">{{ getStepTypeLabel(step.type) }}</span>
                                <span v-if="step.tools && step.tools.length > 0" class="step-line-tools">{{ step.tools.join(', ') }}</span>
                                <i class="step-expand-icon" :class="step.expanded ? 'fas fa-chevron-up' : 'fas fa-chevron-down'"></i>
                              </div>
                              <div v-show="step.expanded" class="step-detail-content">{{ step.content }}</div>
                            </div>
                          </div>
                        </div>
                      </div>
                      <div class="message-text markdown-body" v-html="renderMarkdown(msg.content)"></div>
                      <!-- TTS -->
                      <div v-if="msg.content && !isLoading" class="tts-bar">
                        <button
                          class="btn-tts"
                          :class="{ 'is-playing': playingMsgId === msg.id, 'is-loading': ttsLoading === msg.id }"
                          @click="playTts(msg)"
                          :disabled="ttsLoading === msg.id"
                          :title="playingMsgId === msg.id ? '停止播放' : '朗读此回复'"
                        >
                          <i v-if="ttsLoading === msg.id" class="fas fa-spinner fa-spin"></i>
                          <i v-else-if="playingMsgId === msg.id" class="fas fa-stop"></i>
                          <i v-else class="fas fa-volume-up"></i>
                          <span>{{ ttsLoading === msg.id ? '合成中...' : playingMsgId === msg.id ? '停止' : '朗读' }}</span>
                        </button>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- 加载中 -->
                <div v-if="isLoading && (!messages.length || messages[messages.length-1].role !== 'assistant')" class="message-item message-assistant">
                  <div class="message-wrapper assistant-message-wrapper">
                    <div class="message-avatar assistant-avatar">
                      <i class="fas fa-scroll"></i>
                    </div>
                    <div class="message-content assistant-content">
                      <div class="typing-indicator">
                        <span class="typing-dot"></span>
                        <span class="typing-dot"></span>
                        <span class="typing-dot"></span>
                        <span class="typing-text">{{ loadingText }}</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 错误提示 -->
            <div v-if="errorMessage" class="error-banner">
              <div class="error-content">
                <i class="fas fa-exclamation-triangle"></i>
                <span class="error-text">{{ errorMessage }}</span>
              </div>
              <div class="error-actions">
                <button class="btn-retry" @click="retryLastMessage" :disabled="isLoading">
                  <i class="fas fa-redo"></i> 重试
                </button>
                <button class="btn-dismiss" @click="errorMessage = ''">
                  <i class="fas fa-times"></i> 关闭
                </button>
              </div>
            </div>

            <!-- 输入区域 -->
            <div class="input-area">
              <div class="input-container">
                <div v-if="imagePreviewUrl" class="image-preview-bar">
                  <div class="image-preview-item">
                    <img :src="imagePreviewUrl" alt="预览" class="image-preview-thumb" />
                    <span class="image-preview-name">{{ selectedImage?.name }}</span>
                    <button class="image-preview-remove" @click="removeImage">
                      <i class="fas fa-times"></i>
                    </button>
                  </div>
                </div>
                <a-textarea
                  v-model:value="userInput"
                  :auto-size="{ minRows: 2, maxRows: 6 }"
                  :placeholder="imagePreviewUrl ? '请输入关于图片的问题...' : '请输入您想了解的非遗知识，例如：苏绣有什么特点？'"
                  :disabled="isLoading"
                  @pressEnter="handleEnter"
                  class="chat-input"
                />
                <input
                  ref="imageInputRef"
                  type="file"
                  accept="image/*"
                  style="display: none"
                  @change="handleImageSelect"
                />
                <div class="input-actions">
                  <div class="input-left-actions">
                    <button class="btn-upload-image" @click="triggerImageUpload" :disabled="isLoading" title="上传图片">
                      <i class="fas fa-image"></i>
                    </button>
                    <span class="input-hint">按 Enter 发送，Shift + Enter 换行</span>
                  </div>
                  <button
                    class="filter-tag btn-send"
                    :class="{ active: !isLoading && (userInput.trim() || selectedImage) }"
                    :disabled="(!userInput.trim() && !selectedImage) || isLoading"
                    @click="sendMessage"
                  >
                    <i v-if="!isLoading" class="fas fa-paper-plane"></i>
                    <i v-else class="fas fa-spinner fa-spin"></i>
                    {{ isLoading ? '思考中...' : '发送' }}
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 对话历史对话框 -->
    <a-modal v-model:open="sessionDialogVisible" title="对话历史" :width="500" :footer="null" class="session-dialog">
      <a-spin :spinning="isLoadingSessions">
        <div class="session-dialog-header">
          <button class="filter-tag btn-new-session" @click="handleCreateSessionFromDialog">
            <i class="fas fa-plus"></i> 新建对话
          </button>
        </div>
        <div class="session-dialog-list">
          <div
            v-for="session in sessionList"
            :key="session.id"
            class="session-item"
            :class="{ 'active': session.id === currentSessionId }"
            @click="handleSwitchSessionFromDialog(session.id)"
          >
            <div class="session-info">
              <div class="session-title">
                <i class="fas fa-comment-dots"></i>
                {{ session.title || '新对话' }}
              </div>
              <div class="session-meta">
                <span>{{ session.messageCount || 0 }} 条消息</span>
                <span>{{ formatSessionTime(session.updateTime) }}</span>
              </div>
            </div>
            <div class="session-actions" @click.stop>
              <a-button size="small" @click="handleDeleteSession(session.id)">
                <template #icon><i class="fas fa-trash-alt"></i></template>
              </a-button>
            </div>
          </div>
          <div v-if="sessionList.length === 0 && !isLoadingSessions" class="session-empty">
            <i class="fas fa-inbox"></i>
            <p>暂无对话记录</p>
          </div>
        </div>
      </a-spin>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, nextTick, onMounted, onUnmounted } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { marked } from 'marked'
import '@/styles/scroll-header.css'
import {
  chatWithAgent,
  chatWithImage,
  textToSpeech,
  getSessionList as getSessionListApi,
  createSession as createSessionApi,
  switchSession as switchSessionApi,
  deleteSession as deleteSessionApi,
  getSessionMessages as getSessionMessagesApi
} from '@/api/HeritageAgentApi'

const messages = ref([])
const userInput = ref('')
const isLoading = ref(false)
const loadingText = ref('正在思考...')
const errorMessage = ref('')
const chatScrollArea = ref(null)
const lastUserMessage = ref('')
let currentController = null

const selectedImage = ref(null)
const imagePreviewUrl = ref('')
const imageInputRef = ref(null)
// 记录已通过 generated_image 事件推送的图片 URL，用于去重
const pushedImageUrls = ref(new Set())

const sessionList = ref([])
const currentSessionId = ref('')
const isLoadingSessions = ref(false)
const sessionDialogVisible = ref(false)

const suggestions = [
  '苏绣有什么特点和历史？',
  '有哪些正在进行的非遗活动？',
  '推荐一些非遗入门课程',
  '景德镇瓷器有哪些代表作品？',
  '帮我画一幅中国剪纸风格的凤凰图'
]

marked.setOptions({ breaks: true, gfm: true, headerIds: false, mangle: false })
const renderMarkdown = (content) => {
  if (!content) return ''
  try {
    // 去除模型流式输出中重复的已推送图片 markdown（保留第一次出现）
    let cleaned = content
    for (const url of pushedImageUrls.value) {
      // 统计该 URL 出现的次数，只保留第一次
      const escapedUrl = url.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
      const imgRegex = new RegExp(`!\\[.*?\\]\\(${escapedUrl}\\)\\s*`, 'g')
      let matchCount = 0
      cleaned = cleaned.replace(imgRegex, (match) => {
        matchCount++
        return matchCount === 1 ? match : ''
      })
    }
    return marked(cleaned)
  } catch { return content }
}

const getLastThinkingSummary = (thinking) => {
  if (!thinking || thinking.length === 0) return ''
  const last = thinking[thinking.length - 1]
  const typeLabel = getStepTypeLabel(last.type)
  const tools = last.tools && last.tools.length > 0 ? ` → ${last.tools.join(', ')}` : ''
  return `${typeLabel}${tools}`
}

const getStepTypeLabel = (type) => {
  const labels = { think: '思考', act: '执行', final: '完成', result: '结果', error: '错误' }
  return labels[type] || type
}

const toggleThinking = (index) => {
  const msg = messages.value[index]
  if (msg && msg.role === 'assistant') msg.showThinking = !msg.showThinking
}

const toggleStepDetail = (msg, stepIndex) => {
  const step = msg.thinking[stepIndex]
  if (step) step.expanded = !step.expanded
}

const loadSessionList = async () => {
  try {
    isLoadingSessions.value = true
    sessionList.value = (await getSessionListApi()) || []
  } catch (error) {
    console.error('加载会话列表失败:', error)
  } finally {
    isLoadingSessions.value = false
  }
}

const handleSwitchSession = async (targetSessionId) => {
  if (targetSessionId === currentSessionId.value || isLoading.value) return
  try {
    const result = await switchSessionApi(targetSessionId)
    currentSessionId.value = targetSessionId
    localStorage.setItem('lastSessionId', targetSessionId)
    messages.value = (result.messages || []).map((msg, index) => {
      const isUser = msg.role?.toLowerCase() === 'user'
      const userParsed = isUser ? parseUserMessageContent(msg.content) : { content: msg.content, image: null }
      return {
        id: msg.id || Date.now() + index,
        role: isUser ? 'user' : 'assistant',
        content: userParsed.content,
        image: userParsed.image,
        thinking: msg.thinkingProcess ? parseThinkingProcess(msg.thinkingProcess) : [],
        showThinking: false
      }
    })
    await scrollToBottom()
  } catch (error) {
    console.error('切换会话失败:', error)
    message.error('切换会话失败')
  }
}

const parseUserMessageContent = (rawContent) => {
  if (!rawContent || typeof rawContent !== 'string') return { content: '', image: null }
  try {
    const parsed = JSON.parse(rawContent)
    if (parsed && typeof parsed === 'object' && parsed.type === 'user_image_message') {
      const text = typeof parsed.text === 'string' && parsed.text.trim() ? parsed.text : '（上传了一张图片）'
      const image = typeof parsed.imageUrl === 'string' && parsed.imageUrl.trim() ? parsed.imageUrl : null
      return { content: text, image }
    }
  } catch {}
  return { content: rawContent, image: null }
}

const parseThinkingProcess = (thinkingStr) => {
  if (!thinkingStr) return []
  try {
    const parsed = JSON.parse(thinkingStr)
    if (Array.isArray(parsed)) return parsed
    if (parsed && parsed.content) {
      const content = parsed.content
      const steps = []
      const stepRegex = /### 步骤 (\d+)\n/g
      const parts = content.split(stepRegex)
      for (let i = 1; i < parts.length; i += 2) {
        const stepNum = parseInt(parts[i])
        const stepContent = parts[i + 1] || ''
        const thinkingMatch = stepContent.match(/\*\*思考：\*\*\n([\s\S]*?)(?=\*\*工具调用：|\*\*执行结果：|---$|$)/)
        const thinkingText = thinkingMatch ? thinkingMatch[1].trim() : ''
        const tools = []
        const toolMatch = stepContent.match(/\*\*工具调用：\*\*\n([\s\S]*?)(?=\*\*执行结果：|---$|$)/)
        if (toolMatch) {
          toolMatch[1].trim().split('\n').forEach(line => {
            const nameMatch = line.match(/工具名称：(\w+)/)
            if (nameMatch) tools.push(nameMatch[1])
          })
        }
        const resultMatch = stepContent.match(/\*\*执行结果：\*\*\n([\s\S]*?)(?=---$|$)/)
        const resultText = resultMatch ? resultMatch[1].trim() : ''
        if (thinkingText) {
          steps.push({ step: stepNum, type: 'think', content: thinkingText, tools, expanded: false })
        }
        if (resultText) {
          const isFinal = resultText.includes('**最终答案：**')
          steps.push({
            step: stepNum, type: isFinal ? 'final' : 'act',
            content: isFinal ? '任务完成，返回最终答案' : resultText,
            tools: isFinal ? ['doTerminate'] : tools, expanded: false
          })
        }
      }
      return steps
    }
    return []
  } catch { return [] }
}

const handleCreateSession = async () => {
  try {
    const session = await createSessionApi('新对话')
    currentSessionId.value = session.id
    localStorage.setItem('lastSessionId', session.id)
    messages.value = []
    errorMessage.value = ''
    await loadSessionList()
    message.success('已创建新对话')
  } catch (error) {
    console.error('创建会话失败:', error)
    message.error('创建会话失败')
  }
}

const handleDeleteSession = async (targetSessionId) => {
  Modal.confirm({
    title: '删除确认',
    content: '确定要删除这个对话吗？删除后无法恢复。',
    okText: '删除',
    okType: 'danger',
    cancelText: '取消',
    async onOk() {
      try {
        await deleteSessionApi(targetSessionId)
        sessionList.value = sessionList.value.filter(s => s.id !== targetSessionId)
        if (targetSessionId === currentSessionId.value) {
          if (sessionList.value.length > 0) await handleSwitchSession(sessionList.value[0].id)
          else await handleCreateSession()
        }
        message.success('对话已删除')
      } catch (error) {
        console.error('删除会话失败:', error)
        message.error('删除失败')
      }
    }
  })
}

const showSessionDialog = async () => {
  sessionDialogVisible.value = true
  await loadSessionList()
}

const handleSwitchSessionFromDialog = async (targetSessionId) => {
  await handleSwitchSession(targetSessionId)
  sessionDialogVisible.value = false
}

const handleCreateSessionFromDialog = async () => {
  await handleCreateSession()
  sessionDialogVisible.value = false
}

const formatSessionTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now - date
  if (diff < 24 * 60 * 60 * 1000 && date.getDate() === now.getDate())
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  if (diff < 7 * 24 * 60 * 60 * 1000) {
    return ['周日','周一','周二','周三','周四','周五','周六'][date.getDay()]
  }
  return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
}

const initSession = async () => {
  await loadSessionList()
  const lastSessionId = localStorage.getItem('lastSessionId')
  if (lastSessionId && sessionList.value.some(s => s.id === lastSessionId)) {
    await handleSwitchSession(lastSessionId)
  } else if (sessionList.value.length > 0) {
    await handleSwitchSession(sessionList.value[0].id)
  } else {
    await handleCreateSession()
  }
}

const handleSSEMessage = (data, msgIndex) => {
  const assistantMsg = messages.value[msgIndex]
  if (!assistantMsg) return

  let event = null
  if (typeof data === 'string') {
    try { event = JSON.parse(data) } catch { event = null }
  } else if (typeof data === 'object') {
    event = data
  }

  if (event && event.type) {
    const eventData = event.data
    switch (event.type) {
      case 'step_start':
        loadingText.value = `Step ${eventData.step}/${eventData.maxSteps}: 正在处理...`
        break
      case 'thinking':
        loadingText.value = `Step ${eventData.step}: ${eventData.type === 'think' ? '正在思考...' : '正在执行工具...'}`
        assistantMsg.thinking.push({
          step: eventData.step, type: eventData.type,
          content: eventData.content, tools: eventData.tools || [], expanded: false
        })
        break
      case 'stream': {
        const cur = assistantMsg.content || ''
        messages.value[msgIndex] = { ...assistantMsg, content: cur + eventData.text }
        break
      }
      case 'stream_done':
        loadingText.value = '生成完成'
        break
      case 'generated_image': {
        // 后端直接推送的生成图片，确保一定展示
        const imgUrl = eventData.url || eventData
        pushedImageUrls.value.add(imgUrl)
        const imgMarkdown = `\n\n![AI生成的图片](${imgUrl})\n\n`
        const curContent = messages.value[msgIndex].content || ''
        if (!curContent.includes(imgUrl)) {
          messages.value[msgIndex] = { ...messages.value[msgIndex], content: curContent + imgMarkdown }
        }
        break
      }
      case 'final_answer':
        if (eventData && !assistantMsg.content) {
          messages.value[msgIndex] = { ...assistantMsg, content: eventData }
        }
        break
      case 'max_steps':
        assistantMsg.thinking.push({
          step: assistantMsg.thinking.length + 1, type: 'result',
          content: eventData, tools: [], expanded: false
        })
        break
      case 'error':
        errorMessage.value = eventData || '发生未知错误'
        break
      default:
        break
    }
    scrollToBottom()
    return
  }

  if (typeof data === 'string') {
    const stepMatch = data.match(/^Step (\d+): (.+)$/s)
    if (stepMatch) {
      const stepNum = parseInt(stepMatch[1])
      let stepContent = stepMatch[2]
      if (stepContent.startsWith('"') && stepContent.endsWith('"'))
        stepContent = stepContent.slice(1, -1)
      stepContent = stepContent.replace(/\\n/g, '\n').replace(/\\"/g, '"')
      loadingText.value = `Step ${stepNum}: 正在处理...`
      const toolResultMatch = stepContent.match(/^工具 (\w+) 返回的结果[：:](.+)$/s)
      if (toolResultMatch) {
        const toolName = toolResultMatch[1]
        const toolResult = toolResultMatch[2]
        if (toolName === 'doTerminate') {
          messages.value[msgIndex] = { ...assistantMsg, content: toolResult }
          assistantMsg.thinking.push({ step: stepNum, type: 'final', content: '任务完成', tools: ['doTerminate'], expanded: false })
        } else {
          assistantMsg.thinking.push({
            step: stepNum, type: 'act',
            content: toolResult.substring(0, 300) + (toolResult.length > 300 ? '...' : ''),
            tools: [toolName], expanded: false
          })
        }
      } else {
        assistantMsg.thinking.push({
          step: stepNum, type: 'think',
          content: stepContent.substring(0, 300) + (stepContent.length > 300 ? '...' : ''),
          tools: [], expanded: false
        })
      }
    }
  }
  scrollToBottom()
}

const handleSSEComplete = (msgIndex) => {
  isLoading.value = false
  currentController = null
  const assistantMsg = messages.value[msgIndex]
  if (!assistantMsg) return
  if (!assistantMsg.content) {
    messages.value[msgIndex] = { ...assistantMsg, content: '抱歉，我暂时无法回答您的问题。请稍后重试。' }
  }
  messages.value[msgIndex] = { ...messages.value[msgIndex], showThinking: false }
  scrollToBottom()
}

const handleSSEError = (error) => {
  console.error('SSE 连接错误:', error)
  isLoading.value = false
  currentController = null
  const errorMsg = error?.message?.toLowerCase() || ''
  if (errorMsg.includes('timeout')) errorMessage.value = '连接超时，请检查网络后重试'
  else if (errorMsg.includes('network') || errorMsg.includes('failed to fetch')) errorMessage.value = '网络连接失败，请检查网络设置后重试'
  else errorMessage.value = '连接中断，请点击重试按钮重新发送'
  const lastMsg = messages.value[messages.value.length - 1]
  if (lastMsg && lastMsg.role === 'assistant' && !lastMsg.content) messages.value.pop()
}

const triggerImageUpload = () => {
  if (imageInputRef.value) imageInputRef.value.click()
}

const handleImageSelect = (event) => {
  const file = event.target.files[0]
  if (!file) return
  if (!file.type.startsWith('image/')) { message.error('请选择图片文件'); return }
  if (file.size > 10 * 1024 * 1024) { message.error('图片大小不能超过 10MB'); return }
  selectedImage.value = file
  imagePreviewUrl.value = URL.createObjectURL(file)
}

const removeImage = () => {
  if (imagePreviewUrl.value) URL.revokeObjectURL(imagePreviewUrl.value)
  selectedImage.value = null
  imagePreviewUrl.value = ''
  if (imageInputRef.value) imageInputRef.value.value = ''
}

const playingMsgId = ref(null)
const ttsLoading = ref(null)
let currentAudio = null

const playTts = async (msg) => {
  if (playingMsgId.value === msg.id) { stopTts(); return }
  stopTts()
  if (!msg.content || msg.content.length < 2) { message.warning('内容太短，无法合成语音'); return }
  ttsLoading.value = msg.id
  try {
    const blob = await textToSpeech(msg.content)
    const audioUrl = URL.createObjectURL(blob)
    currentAudio = new Audio(audioUrl)
    currentAudio.onended = () => { playingMsgId.value = null; URL.revokeObjectURL(audioUrl); currentAudio = null }
    currentAudio.onerror = () => { playingMsgId.value = null; message.error('音频播放失败'); URL.revokeObjectURL(audioUrl); currentAudio = null }
    playingMsgId.value = msg.id
    await currentAudio.play()
  } catch (error) {
    console.error('TTS 失败:', error)
    message.error('语音合成失败，请稍后重试')
  } finally {
    ttsLoading.value = null
  }
}

const stopTts = () => {
  if (currentAudio) { currentAudio.pause(); currentAudio.currentTime = 0; currentAudio = null }
  playingMsgId.value = null
}

const sendMessage = async () => {
  const msg = userInput.value.trim()
  if ((!msg && !selectedImage.value) || isLoading.value) return

  const currentImage = selectedImage.value
  const currentImagePreview = imagePreviewUrl.value
  userInput.value = ''
  lastUserMessage.value = msg
  errorMessage.value = ''

  selectedImage.value = null
  imagePreviewUrl.value = ''
  if (imageInputRef.value) imageInputRef.value.value = ''

  messages.value.push({
    id: Date.now(), role: 'user', content: msg || '（上传了一张图片）',
    image: currentImagePreview || null
  })
  await scrollToBottom()

  isLoading.value = true
  pushedImageUrls.value.clear()
  loadingText.value = currentImage ? '正在分析图片...' : '正在思考...'

  const assistantMsg = { id: Date.now() + 1, role: 'assistant', content: '', thinking: [], showThinking: false }
  messages.value.push(assistantMsg)
  const msgIndex = messages.value.length - 1

  if (!currentSessionId.value) {
    message.error('会话未初始化，请刷新页面')
    isLoading.value = false
    messages.value.pop()
    return
  }

  try {
    if (currentImage) {
      currentController = chatWithImage(
        msg || '请描述这张图片', currentImage,
        (data) => handleSSEMessage(data, msgIndex),
        () => handleSSEComplete(msgIndex),
        (error) => handleSSEError(error),
        currentSessionId.value
      )
    } else {
      currentController = chatWithAgent(
        msg,
        (data) => handleSSEMessage(data, msgIndex),
        () => handleSSEComplete(msgIndex),
        (error) => handleSSEError(error),
        currentSessionId.value
      )
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    handleSSEError(error)
  }
}

const handleEnter = (e) => { if (e.shiftKey) return; e.preventDefault(); sendMessage() }

const retryLastMessage = () => {
  if (!lastUserMessage.value) return
  errorMessage.value = ''
  if (currentController) { currentController.abort(); currentController = null }
  const lastMsg = messages.value[messages.value.length - 1]
  if (lastMsg && lastMsg.role === 'user' && lastMsg.content === lastUserMessage.value) messages.value.pop()
  userInput.value = lastUserMessage.value
  nextTick(() => sendMessage())
}

const useSuggestion = (suggestion) => { userInput.value = suggestion; sendMessage() }

const clearChat = () => {
  Modal.confirm({
    title: '提示',
    content: '确定要开始新对话吗？当前对话会保存在历史记录中。',
    okText: '确定',
    cancelText: '取消',
    async onOk() { await handleCreateSession() }
  })
}

const scrollToBottom = async () => {
  await nextTick()
  if (chatScrollArea.value) chatScrollArea.value.scrollTop = chatScrollArea.value.scrollHeight
}

onMounted(async () => { await initSession(); scrollToBottom() })
onUnmounted(() => {
  if (currentController) { currentController.abort(); currentController = null }
  stopTts()
})
</script>

<style scoped>
.heritage-agent-page {
  min-height: 100vh;
  background: #faf8f5;
}

/* 布局 - 参考非遗列表左右布局 */
.agent-layout {
  display: flex;
  gap: 32px;
  align-items: flex-start;
}

/* 左侧边栏 */
.agent-sidebar {
  width: 200px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 24px;
  position: sticky;
  top: 100px;
}

.sidebar-section {
  min-width: 0;
}

.sidebar-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 15px;
  color: #2C2C2C;
  margin: 0 0 12px;
  letter-spacing: 2px;
}

.sidebar-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  width: 200px;
  height: 44px;
  margin-bottom: 8px;
  font-size: 13px;
}

.sidebar-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.capability-grid {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.capability-chip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  font-size: 13px;
  color: #666;
  border-bottom: 1px solid #f0ebe3;
}

.capability-chip i {
  color: #8B1A1A;
  font-size: 12px;
  width: 16px;
  text-align: center;
}

.tips-list {
  margin: 0;
  padding: 0;
  list-style: none;
}

.tips-list li {
  position: relative;
  padding: 6px 0 6px 18px;
  font-size: 12px;
  color: #888;
  line-height: 1.6;
}

.tips-list li::before {
  content: '·';
  position: absolute;
  left: 4px;
  color: #8B1A1A;
  font-weight: bold;
}

/* 右侧聊天主区域 */
.agent-main {
  flex: 1;
  min-width: 0;
}

.chat-card {
  border: 1px solid #e8e0d4;
  background: #fff;
  display: flex;
  flex-direction: column;
  height: calc(100vh - 260px);
  min-height: 500px;
}

/* 对话历史 */
.chat-history {
  flex: 1;
  overflow-y: auto;
  background: #faf8f5;
}

.chat-history::-webkit-scrollbar { width: 4px; }
.chat-history::-webkit-scrollbar-thumb { background: #d3c8b8; }

/* 欢迎区域 */
.welcome-area {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100%;
  padding: 40px 24px;
}

.welcome-card {
  text-align: center;
  max-width: 500px;
}

.welcome-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 20px;
  border: 2px solid #e8e0d4;
  display: flex;
  align-items: center;
  justify-content: center;
}

.welcome-icon i {
  font-size: 28px;
  color: #8B1A1A;
}

.welcome-title {
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
  font-size: 24px;
  color: #2C2C2C;
  margin: 0 0 12px;
  letter-spacing: 4px;
}

.welcome-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
  margin: 0 0 28px;
}

.suggestions-label {
  font-size: 13px;
  color: #999;
  margin: 0 0 12px;
  text-align: left;
}

.suggestion-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.suggestion-tag {
  padding: 8px 16px !important;
  font-size: 12px !important;
  cursor: pointer;
}

/* 消息列表 */
.messages-list { padding: 20px; }

.message-item {
  display: flex;
  margin-bottom: 20px;
}

.message-item:last-child { margin-bottom: 0; }
.message-item.message-user { justify-content: flex-end; }
.message-item.message-assistant { justify-content: flex-start; }

.message-wrapper {
  display: flex;
  gap: 12px;
  max-width: 80%;
}

.user-message-wrapper { margin-left: auto; }
.assistant-message-wrapper { margin-right: auto; }

.message-avatar {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border: 1px solid #e8e0d4;
}

.message-avatar i { font-size: 16px; }

.user-avatar {
  background: #8B1A1A;
  border-color: #8B1A1A;
  color: #fff;
}

.assistant-avatar {
  background: #fff;
  color: #8B1A1A;
}

.message-content {
  padding: 14px 18px;
  max-width: 100%;
}

.user-content {
  background: #8B1A1A;
  color: #fff;
  border: 1px solid #8B1A1A;
}

.assistant-content {
  background: #fff;
  color: #2C2C2C;
  border: 1px solid #e8e0d4;
}

.message-text {
  font-size: 14px;
  line-height: 1.8;
  word-break: break-word;
}

/* Markdown */
.markdown-body :deep(h1),
.markdown-body :deep(h2),
.markdown-body :deep(h3),
.markdown-body :deep(h4) {
  margin: 14px 0 8px;
  font-weight: 700;
  color: #2C2C2C;
  font-family: 'FZQingKeBenYueSong', 'Noto Serif SC', serif;
}

.markdown-body :deep(h3) { color: #8B1A1A; }
.markdown-body :deep(p) { margin: 6px 0; line-height: 1.8; }
.markdown-body :deep(ul),
.markdown-body :deep(ol) { margin: 6px 0; padding-left: 20px; }
.markdown-body :deep(li) { margin: 3px 0; line-height: 1.8; }
.markdown-body :deep(strong) { font-weight: 600; }

.markdown-body :deep(code) {
  background: rgba(139, 26, 26, 0.06);
  padding: 2px 6px;
  font-size: 13px;
  color: #8B1A1A;
}

.markdown-body :deep(pre) {
  background: #2C2C2C;
  color: #f9fafb;
  padding: 12px;
  overflow-x: auto;
}

.markdown-body :deep(pre code) {
  background: transparent;
  padding: 0;
  color: inherit;
}

.markdown-body :deep(blockquote) {
  border-left: 3px solid #8B1A1A;
  padding: 10px 14px;
  margin: 10px 0;
  color: #666;
  background: rgba(139, 26, 26, 0.03);
}

.markdown-body :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 10px 0;
}

.markdown-body :deep(th),
.markdown-body :deep(td) {
  border: 1px solid #e8e0d4;
  padding: 8px 12px;
  text-align: left;
}

.markdown-body :deep(th) {
  background: rgba(139, 26, 26, 0.04);
  font-weight: 600;
}

.markdown-body :deep(img) {
  max-width: 100%;
  margin: 8px 0;
  border: 1px solid #e8e0d4;
}

/* 思考过程 */
.thinking-process {
  margin-bottom: 10px;
  border-bottom: 1px solid #f0ebe3;
  padding-bottom: 10px;
}

.thinking-live {
  background: #faf8f5;
  padding: 10px 12px;
}

.thinking-live-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #888;
  flex-wrap: wrap;
}

.thinking-live-icon { color: #8B1A1A; }
.thinking-live-label { font-weight: 600; color: #8B1A1A; }
.thinking-live-step { background: #e8e0d4; padding: 2px 8px; font-size: 11px; }
.thinking-live-detail { color: #aaa; font-size: 11px; }

.thinking-live-toggle {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #8B1A1A;
  cursor: pointer;
  margin-top: 6px;
}

.thinking-live-toggle:hover { text-decoration: underline; }

.thinking-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #8B1A1A;
  cursor: pointer;
  padding: 8px 10px;
  background: #faf8f5;
}

.thinking-header:hover { background: #f3ede4; }

.thinking-steps-compact { margin-top: 6px; padding-left: 8px; }
.thinking-step-item { margin-bottom: 3px; }

.thinking-step-line {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: #888;
  cursor: pointer;
  padding: 3px 6px;
}

.thinking-step-line:hover { background: #f3ede4; }

.step-dot {
  width: 6px;
  height: 6px;
  flex-shrink: 0;
}

.step-dot.dot-think { background: #3b82f6; }
.step-dot.dot-act { background: #f59e0b; }
.step-dot.dot-final { background: #10b981; }
.step-dot.dot-result { background: #6b7280; }
.step-dot.dot-error { background: #ef4444; }

.step-line-num { font-weight: 600; min-width: 14px; }
.step-line-type.type-think { color: #3b82f6; }
.step-line-type.type-act { color: #f59e0b; }
.step-line-type.type-final { color: #10b981; }
.step-line-type.type-error { color: #ef4444; }
.step-line-tools { color: #aaa; font-size: 10px; }
.step-expand-icon { margin-left: auto; font-size: 9px; color: #aaa; }

.step-detail-content {
  font-size: 11px;
  color: #888;
  padding: 4px 10px 4px 28px;
  line-height: 1.5;
  white-space: pre-wrap;
  word-break: break-word;
  max-height: 180px;
  overflow-y: auto;
}

/* 加载指示器 */
.typing-indicator {
  display: flex;
  align-items: center;
  gap: 6px;
}

.typing-dot {
  width: 6px;
  height: 6px;
  background: #8B1A1A;
  animation: typing 1.4s infinite ease-in-out;
}

.typing-dot:nth-child(1) { animation-delay: 0s; }
.typing-dot:nth-child(2) { animation-delay: 0.2s; }
.typing-dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes typing {
  0%, 60%, 100% { transform: translateY(0); opacity: 0.4; }
  30% { transform: translateY(-3px); opacity: 1; }
}

.typing-text { font-size: 13px; color: #999; margin-left: 6px; }

/* 错误提示 */
.error-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 18px;
  background: #fef2f2;
  border-top: 1px solid #e8e0d4;
  flex-shrink: 0;
}

.error-content {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #dc2626;
}

.error-content i { font-size: 14px; }
.error-text { font-size: 13px; }
.error-actions { display: flex; gap: 8px; }

.btn-retry,
.btn-dismiss {
  padding: 5px 12px;
  font-size: 12px;
  cursor: pointer;
  border: 1px solid #c9c0b4;
  background: #fff;
  color: #333;
}

.btn-retry:hover { background: #8B1A1A; color: #fff; border-color: #8B1A1A; }
.btn-retry:disabled { opacity: 0.5; cursor: not-allowed; }
.btn-dismiss:hover { background: #f3ede4; }

/* TTS */
.tts-bar {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid #f0ebe3;
}

.btn-tts {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 4px 10px;
  border: 1px solid #e8e0d4;
  background: #faf8f5;
  color: #888;
  font-size: 11px;
  cursor: pointer;
}

.btn-tts:hover:not(:disabled) { border-color: #8B1A1A; color: #8B1A1A; }
.btn-tts:disabled { opacity: 0.5; cursor: wait; }
.btn-tts.is-playing { background: #8B1A1A; color: #fff; border-color: #8B1A1A; }
.btn-tts i { font-size: 11px; }

/* 输入区域 */
.input-area {
  padding: 16px 18px;
  background: #fff;
  border-top: 1px solid #e8e0d4;
  flex-shrink: 0;
}

.input-container {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.chat-input :deep(.ant-input) {
  border: 1px solid #c9c0b4 !important;
  border-radius: 0 !important;
  padding: 10px 14px;
  font-size: 14px;
  resize: none;
}

.chat-input :deep(.ant-input:focus) {
  border-color: #8B1A1A !important;
  box-shadow: 0 0 0 2px rgba(139, 26, 26, 0.1) !important;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.input-left-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.input-hint { font-size: 11px; color: #bbb; }

.btn-upload-image {
  width: 32px;
  height: 32px;
  border: 1px solid #c9c0b4;
  background: #fff;
  color: #8B1A1A;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.btn-upload-image:hover:not(:disabled) { border-color: #8B1A1A; background: #faf8f5; }
.btn-upload-image:disabled { opacity: 0.5; cursor: not-allowed; }

.btn-send {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 24px !important;
  font-size: 13px !important;
}

.btn-send:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 图片预览 */
.image-preview-bar {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  background: #faf8f5;
  border: 1px solid #e8e0d4;
}

.image-preview-item {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.image-preview-thumb {
  width: 44px;
  height: 44px;
  object-fit: cover;
  border: 1px solid #e8e0d4;
}

.image-preview-name {
  flex: 1;
  font-size: 12px;
  color: #888;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.image-preview-remove {
  width: 22px;
  height: 22px;
  border: none;
  background: #dc2626;
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  flex-shrink: 0;
}

.image-preview-remove:hover { background: #b91c1c; }

/* 消息中的图片 */
.message-image {
  margin-bottom: 8px;
}

.message-image img {
  max-width: 220px;
  max-height: 160px;
  object-fit: cover;
  border: 1px solid rgba(255,255,255,0.3);
}

/* 对话历史弹窗 */
.session-dialog-header { margin-bottom: 14px; }

.btn-new-session {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  height: 40px;
}

.session-dialog-list { max-height: 400px; overflow-y: auto; }

.session-item {
  display: flex;
  align-items: center;
  padding: 12px 14px;
  margin-bottom: 8px;
  cursor: pointer;
  background: #faf8f5;
  border: 1px solid transparent;
}

.session-item:hover {
  background: #f3ede4;
  border-color: #e8e0d4;
}

.session-item:hover .session-actions { opacity: 1; }

.session-item.active {
  background: #f3ede4;
  border-color: #8B1A1A;
}

.session-item.active .session-title { color: #8B1A1A; font-weight: 600; }

.session-info { flex: 1; min-width: 0; }

.session-title {
  font-size: 14px;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 4px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.session-title i { color: #bbb; font-size: 12px; }
.session-meta { font-size: 12px; color: #aaa; display: flex; gap: 10px; }
.session-actions { display: flex; gap: 4px; opacity: 0; transition: opacity 0.2s; margin-left: 10px; }

.session-empty {
  text-align: center;
  padding: 40px 20px;
  color: #bbb;
}

.session-empty i { font-size: 32px; margin-bottom: 12px; display: block; color: #ddd; }
.session-empty p { margin: 0; font-size: 14px; color: #999; }

/* 响应式 */
@media (max-width: 1024px) {
  .agent-layout {
    flex-direction: column;
  }

  .agent-sidebar {
    width: 100%;
    position: static;
    flex-direction: row;
    flex-wrap: wrap;
    gap: 16px;
  }

  .sidebar-section { flex: 1; min-width: 200px; }
  .sidebar-btn { width: 100%; }

  .chat-card {
    height: calc(100vh - 300px);
  }
}
</style>

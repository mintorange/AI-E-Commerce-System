<template>
  <div class="ai-chat">
    <!-- 悬浮按钮 -->
    <div class="chat-fab" @click="toggleChat" :class="{ active: isOpen }">
      <el-icon :size="24"><ChatDotRound v-if="!isOpen" /><Close v-else /></el-icon>
    </div>

    <!-- 聊天窗口 -->
    <transition name="chat-slide">
      <div v-if="isOpen" class="chat-window">
        <div class="chat-header">
          <div class="chat-header-info">
            <el-icon :size="20"><Service /></el-icon>
            <span>智能导购 · 小商</span>
          </div>
          <el-button :icon="Delete" text size="small" @click="clearHistory" title="清空记录" />
        </div>

        <div class="chat-body" ref="chatBody">
          <!-- 欢迎消息 -->
          <div v-if="messages.length === 0" class="chat-welcome">
            <el-icon :size="40" color="#409eff"><Service /></el-icon>
            <p>你好！我是智能导购小商</p>
            <p class="sub">有什么可以帮你的？</p>
            <div class="quick-questions">
              <el-tag v-for="q in quickQuestions" :key="q" @click="sendQuick(q)" effect="plain" class="quick-tag">{{ q }}</el-tag>
            </div>
          </div>

          <!-- 消息列表 -->
          <div v-for="(msg, index) in messages" :key="index" class="chat-message" :class="msg.role">
            <div class="message-avatar">
              <el-icon v-if="msg.role === 'assistant'" :size="18"><Service /></el-icon>
              <el-icon v-else :size="18"><User /></el-icon>
            </div>
            <div v-if="msg.role === 'assistant'" class="message-bubble markdown-body" v-html="renderMarkdown(msg.content)"></div>
            <div v-else class="message-bubble">{{ msg.content }}</div>
          </div>

          <!-- 加载中 -->
          <div v-if="loading" class="chat-message assistant">
            <div class="message-avatar">
              <el-icon :size="18"><Service /></el-icon>
            </div>
            <div class="message-bubble loading-bubble">
              <span class="dot-typing"></span>
            </div>
          </div>
        </div>

        <div class="chat-footer">
          <el-input
            v-model="inputText"
            placeholder="输入你的问题..."
            @keyup.enter="sendMessage"
            :disabled="loading"
            size="default"
          >
            <template #append>
              <el-button :icon="Promotion" @click="sendMessage" :loading="loading" />
            </template>
          </el-input>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { ChatDotRound, Close, Service, User, Promotion, Delete } from '@element-plus/icons-vue'
import { chatApi } from '../api'
import { marked } from 'marked'

// 配置 marked
marked.setOptions({
  breaks: true,
  gfm: true
})

const renderMarkdown = (content) => {
  if (!content) return ''
  return marked.parse(content)
}

const isOpen = ref(false)
const inputText = ref('')
const loading = ref(false)
const messages = ref([])
const chatBody = ref(null)

const quickQuestions = ['如何下单？', '怎么退货？', '有什么优惠？', '物流多久到？']

const toggleChat = () => { isOpen.value = !isOpen.value }

const scrollToBottom = async () => {
  await nextTick()
  if (chatBody.value) {
    chatBody.value.scrollTop = chatBody.value.scrollHeight
  }
}

const sendMessage = async () => {
  const text = inputText.value.trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  inputText.value = ''
  loading.value = true
  scrollToBottom()

  try {
    // 只发送最近 10 轮对话作为上下文
    const contextMessages = messages.value.slice(-20)
    const res = await chatApi.send(contextMessages)
    if (res.success) {
      messages.value.push({ role: 'assistant', content: res.reply })
    } else {
      messages.value.push({ role: 'assistant', content: '抱歉，我暂时无法回答，请稍后再试。' })
    }
  } catch (e) {
    messages.value.push({ role: 'assistant', content: '网络异常，请检查网络后重试。' })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const sendQuick = (question) => {
  inputText.value = question
  sendMessage()
}

const clearHistory = () => {
  messages.value = []
}
</script>

<style scoped>
.ai-chat {
  position: fixed;
  bottom: 24px;
  right: 24px;
  z-index: 9999;
}

.chat-fab {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #337ecc);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.4);
  transition: all 0.3s;
}
.chat-fab:hover { transform: scale(1.08); }
.chat-fab.active { background: #909399; box-shadow: 0 4px 12px rgba(0,0,0,0.15); }

.chat-window {
  position: absolute;
  bottom: 72px;
  right: 0;
  width: 380px;
  height: 520px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0,0,0,0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-header {
  padding: 14px 16px;
  background: linear-gradient(135deg, #409eff, #337ecc);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.chat-header-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 500;
}
.chat-header .el-button { color: #fff; }

.chat-body {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #f9fafb;
}

.chat-welcome {
  text-align: center;
  padding: 40px 20px 20px;
  color: #606266;
}
.chat-welcome p { margin-top: 12px; font-size: 16px; font-weight: 500; }
.chat-welcome .sub { font-size: 13px; color: #909399; margin-top: 4px; }
.quick-questions { margin-top: 20px; display: flex; flex-wrap: wrap; gap: 8px; justify-content: center; }
.quick-tag { cursor: pointer; }
.quick-tag:hover { color: #409eff; border-color: #409eff; }

.chat-message {
  display: flex;
  gap: 8px;
  margin-bottom: 14px;
  align-items: flex-start;
}
.chat-message.user { flex-direction: row-reverse; }

.message-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.chat-message.assistant .message-avatar { background: #e6f0ff; color: #409eff; }
.chat-message.user .message-avatar { background: #e6ffe6; color: #67c23a; }

.message-bubble {
  max-width: 260px;
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
}
.chat-message.assistant .message-bubble { background: #fff; color: #303133; box-shadow: 0 1px 4px rgba(0,0,0,0.06); }
.chat-message.user .message-bubble { background: #409eff; color: #fff; white-space: pre-wrap; }

/* Markdown 渲染样式 */
.markdown-body :deep(p) { margin: 0 0 8px 0; }
.markdown-body :deep(p:last-child) { margin-bottom: 0; }
.markdown-body :deep(strong) { font-weight: 600; }
.markdown-body :deep(ul), .markdown-body :deep(ol) { margin: 4px 0; padding-left: 20px; }
.markdown-body :deep(li) { margin-bottom: 2px; }
.markdown-body :deep(h1), .markdown-body :deep(h2), .markdown-body :deep(h3) { margin: 8px 0 4px; font-size: 15px; font-weight: 600; }
.markdown-body :deep(code) { background: #f0f2f5; padding: 2px 5px; border-radius: 3px; font-size: 13px; }
.markdown-body :deep(pre) { background: #f0f2f5; padding: 8px 10px; border-radius: 6px; overflow-x: auto; margin: 6px 0; }
.markdown-body :deep(pre code) { background: none; padding: 0; }
.markdown-body :deep(table) { border-collapse: collapse; margin: 6px 0; font-size: 13px; }
.markdown-body :deep(th), .markdown-body :deep(td) { border: 1px solid #e4e7ed; padding: 4px 8px; }
.markdown-body :deep(th) { background: #f5f7fa; font-weight: 600; }
.markdown-body :deep(blockquote) { border-left: 3px solid #409eff; margin: 6px 0; padding: 4px 10px; color: #606266; background: #f5f7fa; }
.markdown-body :deep(hr) { border: none; border-top: 1px solid #e4e7ed; margin: 8px 0; }

.loading-bubble { display: flex; align-items: center; padding: 14px 18px; }
.dot-typing {
  display: inline-flex;
  gap: 4px;
}
.dot-typing::before, .dot-typing::after, .dot-typing {
  content: '';
  width: 6px; height: 6px;
  border-radius: 50%;
  background: #409eff;
  animation: dotBounce 1.2s infinite;
}
.dot-typing::before { animation-delay: 0s; }
.dot-typing { animation-delay: 0.2s; }
.dot-typing::after { animation-delay: 0.4s; }
@keyframes dotBounce {
  0%, 80%, 100% { opacity: 0.3; transform: scale(0.8); }
  40% { opacity: 1; transform: scale(1); }
}

.chat-footer { padding: 12px; border-top: 1px solid #ebeef5; background: #fff; }

/* 动画 */
.chat-slide-enter-active, .chat-slide-leave-active { transition: all 0.3s ease; }
.chat-slide-enter-from, .chat-slide-leave-to { opacity: 0; transform: translateY(20px) scale(0.95); }
</style>
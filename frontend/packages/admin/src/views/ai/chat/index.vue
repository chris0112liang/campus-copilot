<template>
  <div class="ai-chat-container">
    <h2 class="page-title">AI智能对话</h2>

    <el-card class="chat-card">
      <!-- 模型选择 -->
      <div class="model-selector">
        <span class="label">选择AI模型:</span>
        <el-radio-group v-model="currentModel" @change="handleModelChange">
          <el-radio-button label="gpt-4">GPT-4</el-radio-button>
          <el-radio-button label="deepseek">DeepSeek</el-radio-button>
          <el-radio-button label="gemini">Gemini</el-radio-button>
          <el-radio-button label="z.ai">z.ai</el-radio-button>
        </el-radio-group>
        <el-button type="danger" size="small" @click="handleClearChat" style="margin-left: 20px;">
          清空对话
        </el-button>
      </div>

      <!-- 聊天消息区域 -->
      <div class="chat-messages" ref="messagesRef">
        <div
          v-for="(msg, index) in messages"
          :key="index"
          :class="['message-item', msg.role === 'user' ? 'user-message' : 'ai-message']"
        >
          <div class="message-avatar">
            <el-icon v-if="msg.role === 'user'" :size="24"><User /></el-icon>
            <el-icon v-else :size="24"><ChatDotRound /></el-icon>
          </div>
          <div class="message-content">
            <div class="message-header">
              <span class="message-role">{{ msg.role === 'user' ? '我' : currentModel.toUpperCase() }}</span>
              <span class="message-time">{{ msg.timestamp }}</span>
            </div>
            <div class="message-text" v-html="formatMessage(msg.content)"></div>
          </div>
        </div>

        <!-- 加载中提示 -->
        <div v-if="isLoading" class="message-item ai-message">
          <div class="message-avatar">
            <el-icon :size="24"><ChatDotRound /></el-icon>
          </div>
          <div class="message-content">
            <div class="loading-dots">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="chat-input">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="3"
          placeholder="输入你的问题..."
          @keydown.enter.ctrl="handleSendMessage"
        />
        <div class="input-actions">
          <span class="input-tip">Ctrl + Enter 发送</span>
          <el-button type="primary" @click="handleSendMessage" :loading="isLoading">
            发送消息
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User, ChatDotRound } from '@element-plus/icons-vue'
import { chat as aiChat } from '@smart-campus/common/api/modules/ai'

interface Message {
  role: 'user' | 'assistant'
  content: string
  timestamp: string
}

const currentModel = ref<string>('gpt-4')
const inputMessage = ref('')
const isLoading = ref(false)
const messages = ref<Message[]>([])
const messagesRef = ref<HTMLElement>()

// 初始化欢迎消息
onMounted(() => {
  messages.value.push({
    role: 'assistant',
    content: '你好！我是AI智能助手，有什么可以帮助你的吗？',
    timestamp: formatTime(new Date())
  })
})

// 切换模型
const handleModelChange = (model: string) => {
  ElMessage.success(`已切换到 ${model.toUpperCase()} 模型`)
}

// 清空对话
const handleClearChat = () => {
  messages.value = [{
    role: 'assistant',
    content: '对话已清空，有什么可以帮助你的吗？',
    timestamp: formatTime(new Date())
  }]
  ElMessage.success('对话已清空')
}

// 发送消息
const handleSendMessage = async () => {
  if (!inputMessage.value.trim()) {
    ElMessage.warning('请输入消息内容')
    return
  }

  if (isLoading.value) {
    ElMessage.warning('请等待AI回复')
    return
  }

  // 添加用户消息
  const userMessage: Message = {
    role: 'user',
    content: inputMessage.value,
    timestamp: formatTime(new Date())
  }
  messages.value.push(userMessage)

  const userInput = inputMessage.value
  inputMessage.value = ''

  // 滚动到底部
  scrollToBottom()

  // 调用AI接口
  isLoading.value = true
  try {
    const response = await aiChat({
      model: currentModel.value,
      message: userInput,
      conversationHistory: messages.value.slice(0, -1).map(m => ({
        role: m.role,
        content: m.content
      }))
    })

    // 添加AI回复
    const aiMessage: Message = {
      role: 'assistant',
      content: response.data.reply || '抱歉，我没有理解你的问题。',
      timestamp: formatTime(new Date())
    }
    messages.value.push(aiMessage)

    // 滚动到底部
    scrollToBottom()
  } catch (error: any) {
    ElMessage.error(error.message || 'AI服务异常，请稍后重试')
    // 移除用户消息
    messages.value.pop()
    // 恢复输入内容
    inputMessage.value = userInput
  } finally {
    isLoading.value = false
  }
}

// 格式化消息（支持Markdown）
const formatMessage = (content: string): string => {
  // 简单的Markdown处理
  return content
    .replace(/\n/g, '<br>')
    .replace(/`([^`]+)`/g, '<code>$1</code>')
    .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
    .replace(/\*([^*]+)\*/g, '<em>$1</em>')
}

// 格式化时间
const formatTime = (date: Date): string => {
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}
</script>

<style lang="scss" scoped>
.ai-chat-container {
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 20px;
  }

  .chat-card {
    height: calc(100vh - 200px);
    display: flex;
    flex-direction: column;

    .model-selector {
      display: flex;
      align-items: center;
      padding-bottom: 20px;
      border-bottom: 1px solid #e4e7ed;
      margin-bottom: 20px;

      .label {
        font-weight: 600;
        margin-right: 10px;
      }
    }

    .chat-messages {
      flex: 1;
      overflow-y: auto;
      padding: 20px 0;
      margin-bottom: 20px;

      .message-item {
        display: flex;
        margin-bottom: 20px;

        .message-avatar {
          width: 40px;
          height: 40px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-right: 12px;
          flex-shrink: 0;
        }

        .message-content {
          flex: 1;
          max-width: calc(100% - 60px);

          .message-header {
            display: flex;
            align-items: center;
            margin-bottom: 8px;

            .message-role {
              font-weight: 600;
              font-size: 14px;
              margin-right: 10px;
            }

            .message-time {
              font-size: 12px;
              color: #909399;
            }
          }

          .message-text {
            background: #f4f4f5;
            padding: 12px 16px;
            border-radius: 8px;
            line-height: 1.6;
            word-wrap: break-word;

            :deep(code) {
              background: #e6e6e6;
              padding: 2px 6px;
              border-radius: 4px;
              font-family: 'Courier New', monospace;
            }

            :deep(strong) {
              font-weight: 600;
            }

            :deep(em) {
              font-style: italic;
            }
          }

          .loading-dots {
            display: flex;
            gap: 4px;
            padding: 12px 16px;
            background: #f4f4f5;
            border-radius: 8px;
            width: 60px;

            span {
              width: 8px;
              height: 8px;
              border-radius: 50%;
              background: #909399;
              animation: loading 1.4s infinite both;

              &:nth-child(1) {
                animation-delay: 0s;
              }
              &:nth-child(2) {
                animation-delay: 0.2s;
              }
              &:nth-child(3) {
                animation-delay: 0.4s;
              }
            }
          }
        }

        &.user-message {
          flex-direction: row-reverse;

          .message-avatar {
            margin-right: 0;
            margin-left: 12px;
            background: #409eff;
            color: white;
          }

          .message-content {
            .message-header {
              flex-direction: row-reverse;

              .message-role {
                margin-right: 0;
                margin-left: 10px;
              }
            }

            .message-text {
              background: #409eff;
              color: white;
            }
          }
        }

        &.ai-message {
          .message-avatar {
            background: #67c23a;
            color: white;
          }
        }
      }
    }

    .chat-input {
      border-top: 1px solid #e4e7ed;
      padding-top: 20px;

      .input-actions {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-top: 12px;

        .input-tip {
          font-size: 12px;
          color: #909399;
        }
      }
    }
  }
}

@keyframes loading {
  0%, 80%, 100% {
    opacity: 0.3;
    transform: scale(0.8);
  }
  40% {
    opacity: 1;
    transform: scale(1);
  }
}
</style>

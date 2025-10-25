<template>
  <div v-if="hasError" class="error-boundary">
    <div class="error-container">
      <div class="error-icon">
        <el-icon :size="64" color="#ff4949">
          <Warning />
        </el-icon>
      </div>

      <h2 class="error-title">页面出错了</h2>

      <p class="error-message">{{ errorMessage }}</p>

      <div class="error-details" v-if="showDetails">
        <el-card class="error-stack">
          <template #header>
            <div class="card-header">
              <span>错误详情</span>
              <el-button text @click="showDetails = false">隐藏</el-button>
            </div>
          </template>
          <pre class="stack-trace">{{ errorStack }}</pre>
        </el-card>
      </div>

      <div class="error-actions">
        <el-button type="primary" @click="handleReload" :icon="RefreshRight">
          刷新页面
        </el-button>
        <el-button @click="handleGoHome" :icon="House">
          返回首页
        </el-button>
        <el-button
          v-if="!showDetails && errorStack"
          text
          @click="showDetails = true"
        >
          查看详情
        </el-button>
      </div>

      <div class="error-tips">
        <p class="tip-text">💡 提示：如果问题持续存在，请尝试以下操作：</p>
        <ul class="tip-list">
          <li>清除浏览器缓存（Ctrl+Shift+Delete）</li>
          <li>检查网络连接是否正常</li>
          <li>联系系统管理员报告问题</li>
        </ul>
      </div>
    </div>
  </div>

  <slot v-else />
</template>

<script setup lang="ts">
import { ref, onErrorCaptured, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Warning, RefreshRight, House } from '@element-plus/icons-vue'

// Props定义
interface Props {
  // 是否在开发环境显示详细错误
  showInDev?: boolean
  // 自定义错误消息
  fallbackMessage?: string
  // 是否自动上报错误
  reportError?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  showInDev: true,
  fallbackMessage: '抱歉，页面遇到了一些问题。我们正在努力修复，请稍后再试。',
  reportError: true
})

// Emits定义
const emit = defineEmits<{
  error: [error: Error, instance: any, info: string]
}>()

const route = useRoute()
const router = useRouter()

// 错误状态
const hasError = ref(false)
const errorMessage = ref('')
const errorStack = ref('')
const showDetails = ref(false)

// 捕获子组件错误
onErrorCaptured((error: Error, instance: any, info: string) => {
  console.error('🔥 错误边界捕获到错误:', {
    error,
    instance,
    info,
    route: route.path
  })

  // 设置错误状态
  hasError.value = true
  errorMessage.value = error.message || props.fallbackMessage

  // 在开发环境或设置了showInDev时显示堆栈
  if (import.meta.env.DEV && props.showInDev) {
    errorStack.value = error.stack || '无堆栈信息'
  }

  // 触发错误事件
  emit('error', error, instance, info)

  // 上报错误（生产环境）
  if (props.reportError && import.meta.env.PROD) {
    reportErrorToServer(error, info)
  }

  // 显示错误提示
  ElMessage.error({
    message: '页面组件发生错误，已自动恢复',
    duration: 5000,
    showClose: true
  })

  // 返回false阻止错误继续向上传播
  return false
})

// 路由变化时重置错误状态
watch(() => route.path, () => {
  if (hasError.value) {
    resetError()
  }
})

// 重置错误状态
const resetError = () => {
  hasError.value = false
  errorMessage.value = ''
  errorStack.value = ''
  showDetails.value = false
}

// 刷新页面
const handleReload = () => {
  window.location.reload()
}

// 返回首页
const handleGoHome = () => {
  resetError()
  router.push('/')
}

// 错误上报（模拟）
const reportErrorToServer = async (error: Error, info: string) => {
  try {
    // 这里应该调用真实的错误上报API
    const errorData = {
      message: error.message,
      stack: error.stack,
      info,
      url: window.location.href,
      userAgent: navigator.userAgent,
      timestamp: new Date().toISOString()
    }

    console.log('📤 错误上报数据:', errorData)

    // 实际项目中应该发送到后端
    // await fetch('/api/error-report', {
    //   method: 'POST',
    //   headers: { 'Content-Type': 'application/json' },
    //   body: JSON.stringify(errorData)
    // })
  } catch (e) {
    console.error('错误上报失败:', e)
  }
}

// 暴露重置方法给父组件
defineExpose({
  resetError
})
</script>

<style lang="scss" scoped>
.error-boundary {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.error-container {
  background: white;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.1);
  padding: 40px;
  max-width: 600px;
  width: 100%;
  text-align: center;
  animation: slideUp 0.3s ease-out;
}

@keyframes slideUp {
  from {
    transform: translateY(30px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.error-icon {
  margin-bottom: 24px;
  animation: shake 0.5s ease-in-out;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  10%, 30%, 50%, 70%, 90% { transform: translateX(-5px); }
  20%, 40%, 60%, 80% { transform: translateX(5px); }
}

.error-title {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.error-message {
  font-size: 16px;
  color: #606266;
  margin-bottom: 32px;
  line-height: 1.6;
}

.error-details {
  margin-bottom: 24px;

  .error-stack {
    text-align: left;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .stack-trace {
      font-family: 'Courier New', monospace;
      font-size: 12px;
      color: #909399;
      overflow-x: auto;
      white-space: pre-wrap;
      word-break: break-all;
      max-height: 200px;
      overflow-y: auto;
      background: #f5f7fa;
      padding: 12px;
      border-radius: 4px;
    }
  }
}

.error-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-bottom: 32px;
  flex-wrap: wrap;
}

.error-tips {
  background: #f0f9ff;
  border-left: 4px solid #409eff;
  padding: 16px;
  border-radius: 4px;
  text-align: left;

  .tip-text {
    font-weight: 500;
    color: #303133;
    margin-bottom: 8px;
  }

  .tip-list {
    margin: 0;
    padding-left: 20px;
    color: #606266;
    font-size: 14px;
    line-height: 1.8;

    li {
      margin-bottom: 4px;
    }
  }
}

// 响应式布局
@media (max-width: 640px) {
  .error-container {
    padding: 24px;
  }

  .error-title {
    font-size: 24px;
  }

  .error-actions {
    flex-direction: column;

    .el-button {
      width: 100%;
    }
  }
}
</style>
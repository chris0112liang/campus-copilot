<!--
  错误边界组件

  @author BaSui
  @date 2025-10-23
  @description 捕获子组件错误并优雅降级（Vue 3 没有官方ErrorBoundary，这是简化实现）

  使用示例:
  <ErrorBoundary>
    <YourComponent />
  </ErrorBoundary>
-->
<template>
  <div class="error-boundary">
    <!-- 正常渲染插槽内容 -->
    <slot v-if="!hasError"></slot>

    <!-- 错误降级界面 -->
    <div v-else class="error-fallback">
      <div class="error-icon">⚠️</div>
      <h3 class="error-title">{{ errorTitle }}</h3>
      <p class="error-message">{{ errorMessage }}</p>

      <!-- 错误详情（仅开发环境显示） -->
      <details v-if="isDev && errorDetails" class="error-details">
        <summary>查看错误详情</summary>
        <pre>{{ errorDetails }}</pre>
      </details>

      <div class="error-actions">
        <button @click="handleRetry" class="btn-retry">重试</button>
        <button @click="handleReset" class="btn-reset">重置</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onErrorCaptured, computed } from 'vue'

/**
 * 组件属性
 */
interface Props {
  /** 自定义错误标题 */
  errorTitle?: string
  /** 自定义错误消息 */
  errorMessage?: string
  /** 错误回调 */
  onError?: (error: Error, instance: any, info: string) => void
  /** 重试回调 */
  onRetry?: () => void
}

const props = withDefaults(defineProps<Props>(), {
  errorTitle: '组件渲染出错',
  errorMessage: '抱歉，组件遇到了一些问题，请稍后重试'
})

const emit = defineEmits<{
  (e: 'error', error: Error, instance: any, info: string): void
  (e: 'retry'): void
  (e: 'reset'): void
}>()

// 错误状态
const hasError = ref(false)
const errorDetails = ref<string>('')
const errorCount = ref(0)

// 开发环境标识
const isDev = computed(() => import.meta.env.DEV)

/**
 * 捕获子组件错误
 */
onErrorCaptured((error: Error, instance: any, info: string) => {
  console.error('[ErrorBoundary] 捕获到错误:', {
    error: error.message,
    stack: error.stack,
    component: instance?.$options?.name || 'Unknown',
    info
  })

  hasError.value = true
  errorCount.value++

  // 记录错误详情（开发环境）
  if (isDev.value) {
    errorDetails.value = `错误消息: ${error.message}\n\n堆栈信息:\n${error.stack || '无堆栈信息'}\n\n错误位置: ${info}`
  }

  // 触发错误回调
  if (props.onError) {
    props.onError(error, instance, info)
  }
  emit('error', error, instance, info)

  // 阻止错误向上传播
  return false
})

/**
 * 重试（重新渲染组件）
 */
const handleRetry = () => {
  console.log('[ErrorBoundary] 用户点击重试')

  hasError.value = false
  errorDetails.value = ''

  if (props.onRetry) {
    props.onRetry()
  }
  emit('retry')
}

/**
 * 重置（刷新页面）
 */
const handleReset = () => {
  console.log('[ErrorBoundary] 用户点击重置，即将刷新页面')

  emit('reset')

  // 延迟刷新，给用户反馈时间
  setTimeout(() => {
    window.location.reload()
  }, 300)
}
</script>

<style scoped>
.error-boundary {
  width: 100%;
  height: 100%;
}

/* 错误降级界面 */
.error-fallback {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 300px;
  padding: 40px 20px;
  background-color: #fff;
  border: 1px solid #f5c6cb;
  border-radius: 8px;
  text-align: center;
}

.error-icon {
  font-size: 64px;
  margin-bottom: 20px;
  animation: shake 0.5s ease-in-out;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-10px); }
  75% { transform: translateX(10px); }
}

.error-title {
  font-size: 24px;
  font-weight: 600;
  color: #721c24;
  margin-bottom: 12px;
}

.error-message {
  font-size: 16px;
  color: #721c24;
  margin-bottom: 24px;
  max-width: 600px;
  line-height: 1.6;
}

/* 错误详情 */
.error-details {
  margin-bottom: 24px;
  max-width: 800px;
  width: 100%;
  text-align: left;
}

.error-details summary {
  cursor: pointer;
  padding: 8px 12px;
  background-color: #f8d7da;
  border-radius: 4px;
  color: #721c24;
  font-weight: 500;
  user-select: none;
}

.error-details summary:hover {
  background-color: #f5c6cb;
}

.error-details pre {
  margin-top: 12px;
  padding: 16px;
  background-color: #f8f9fa;
  border: 1px solid #dee2e6;
  border-radius: 4px;
  overflow-x: auto;
  font-size: 14px;
  line-height: 1.5;
  color: #495057;
  white-space: pre-wrap;
  word-wrap: break-word;
}

/* 操作按钮 */
.error-actions {
  display: flex;
  gap: 12px;
}

.error-actions button {
  padding: 10px 24px;
  font-size: 14px;
  font-weight: 500;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-retry {
  background-color: #409eff;
  color: white;
}

.btn-retry:hover {
  background-color: #66b1ff;
}

.btn-reset {
  background-color: #f56c6c;
  color: white;
}

.btn-reset:hover {
  background-color: #f78989;
}

.error-actions button:active {
  transform: scale(0.95);
}
</style>

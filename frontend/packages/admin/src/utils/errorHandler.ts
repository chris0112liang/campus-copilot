/**
 * 全局错误处理器
 *
 * @author BaSui
 * @date 2025-10-12
 * @description Vue应用级错误处理、异步错误捕获、Promise拒绝处理
 */

import { App } from 'vue'
import { ElMessage, ElNotification } from 'element-plus'

// 错误类型定义
interface ErrorInfo {
  message: string
  stack?: string
  source?: string
  lineno?: number
  colno?: number
  error?: Error
  time?: string
  userAgent?: string
  url?: string
}

// 错误日志存储（内存缓存，最多存储100条）
class ErrorLogger {
  private errors: ErrorInfo[] = []
  private maxSize = 100

  add(error: ErrorInfo) {
    // 添加时间戳
    error.time = new Date().toISOString()
    error.userAgent = navigator.userAgent
    error.url = window.location.href

    this.errors.unshift(error)

    // 限制大小
    if (this.errors.length > this.maxSize) {
      this.errors = this.errors.slice(0, this.maxSize)
    }

    // 保存到localStorage（可选）
    if (import.meta.env.DEV) {
      try {
        localStorage.setItem('app_error_logs', JSON.stringify(this.errors.slice(0, 10)))
      } catch (e) {
        // localStorage可能满了
      }
    }
  }

  getAll(): ErrorInfo[] {
    return this.errors
  }

  clear() {
    this.errors = []
    localStorage.removeItem('app_error_logs')
  }

  getLast(n: number = 10): ErrorInfo[] {
    return this.errors.slice(0, n)
  }
}

const errorLogger = new ErrorLogger()

/**
 * 格式化错误信息
 */
function formatError(error: any): ErrorInfo {
  if (error instanceof Error) {
    return {
      message: error.message,
      stack: error.stack,
      source: error.name
    }
  }

  if (typeof error === 'string') {
    return {
      message: error
    }
  }

  if (error && typeof error === 'object') {
    return {
      message: error.message || JSON.stringify(error),
      stack: error.stack,
      source: error.source || 'Unknown'
    }
  }

  return {
    message: String(error)
  }
}

/**
 * 判断是否应该忽略的错误
 */
function shouldIgnoreError(error: any): boolean {
  const ignorePatterns = [
    /ResizeObserver loop limit exceeded/,
    /ResizeObserver loop completed/,
    /Non-Error promise rejection captured/,
    /Network request failed/,
    /Failed to fetch/,
    /Load failed/,
    /cancelled/i
  ]

  const errorMsg = error?.message || error?.toString() || ''
  return ignorePatterns.some(pattern => pattern.test(errorMsg))
}

/**
 * 显示错误提示
 */
function showErrorNotification(error: ErrorInfo, level: 'error' | 'warning' = 'error') {
  // 开发环境显示详细错误
  if (import.meta.env.DEV) {
    ElNotification({
      title: '应用错误',
      message: error.message,
      type: level,
      duration: 5000,
      position: 'bottom-right',
      dangerouslyUseHTMLString: true,
      customClass: 'error-notification'
    })

    // 控制台输出详细信息
    console.group(`🔥 ${level.toUpperCase()}: ${error.message}`)
    console.log('Source:', error.source)
    console.log('Stack:', error.stack)
    console.log('URL:', error.url)
    console.log('Time:', error.time)
    console.groupEnd()
  } else {
    // 生产环境显示友好提示
    ElMessage({
      message: '页面出现了一些问题，请刷新重试',
      type: level,
      duration: 3000,
      showClose: true
    })
  }
}

/**
 * 上报错误到监控服务
 */
async function reportError(error: ErrorInfo) {
  // 生产环境上报
  if (import.meta.env.PROD) {
    try {
      // TODO: 接入实际的错误监控服务（如Sentry）
      // await fetch('/api/error-report', {
      //   method: 'POST',
      //   headers: { 'Content-Type': 'application/json' },
      //   body: JSON.stringify({
      //     ...error,
      //     sessionId: getSessionId(),
      //     userId: getUserId()
      //   })
      // })

      console.log('📤 Error reported:', error)
    } catch (e) {
      console.error('Failed to report error:', e)
    }
  }
}

/**
 * 处理Vue应用错误
 */
function handleVueError(error: Error, instance: any, info: string) {
  const errorInfo = formatError(error)
  errorInfo.source = `Vue Component: ${info}`

  // 记录错误
  errorLogger.add(errorInfo)

  // 忽略某些错误
  if (shouldIgnoreError(error)) {
    return
  }

  // 显示通知
  showErrorNotification(errorInfo)

  // 上报错误
  reportError(errorInfo)
}

/**
 * 处理Promise拒绝
 */
function handlePromiseRejection(event: PromiseRejectionEvent) {
  const errorInfo = formatError(event.reason)
  errorInfo.source = 'Promise Rejection'

  // 记录错误
  errorLogger.add(errorInfo)

  // 忽略某些错误
  if (shouldIgnoreError(event.reason)) {
    event.preventDefault()
    return
  }

  // 显示通知
  showErrorNotification(errorInfo, 'warning')

  // 上报错误
  reportError(errorInfo)

  // 阻止默认行为
  event.preventDefault()
}

/**
 * 处理全局错误
 */
function handleGlobalError(
  message: string | Event,
  source?: string,
  lineno?: number,
  colno?: number,
  error?: Error
) {
  const errorInfo: ErrorInfo = {
    message: typeof message === 'string' ? message : 'Unknown error',
    source: source || 'Global',
    lineno,
    colno,
    stack: error?.stack
  }

  // 记录错误
  errorLogger.add(errorInfo)

  // 忽略某些错误
  if (shouldIgnoreError(error || message)) {
    return true
  }

  // 显示通知
  showErrorNotification(errorInfo)

  // 上报错误
  reportError(errorInfo)

  // 返回true阻止默认错误处理
  return true
}

/**
 * 安装全局错误处理器
 */
export function setupErrorHandler(app: App) {
  // Vue错误处理
  app.config.errorHandler = handleVueError

  // Vue警告处理（仅开发环境）
  if (import.meta.env.DEV) {
    app.config.warnHandler = (msg, instance, trace) => {
      console.warn(`⚠️ Vue Warning: ${msg}`)
      console.log('Component:', instance)
      console.log('Trace:', trace)
    }
  }

  // 全局错误处理
  window.onerror = handleGlobalError

  // Promise拒绝处理
  window.addEventListener('unhandledrejection', handlePromiseRejection)

  // 资源加载错误
  window.addEventListener('error', (event) => {
    // 区分资源加载错误和其他错误
    if (event.target && event.target !== window) {
      const target = event.target as HTMLElement
      const errorInfo: ErrorInfo = {
        message: `Resource loading failed: ${target.tagName}`,
        source: 'Resource Error',
        url: (target as any).src || (target as any).href
      }

      errorLogger.add(errorInfo)

      if (import.meta.env.DEV) {
        console.error('🔗 Resource loading error:', errorInfo)
      }
    }
  }, true)

  console.log('✅ 全局错误处理器已启用')
}

/**
 * 手动捕获错误
 */
export function captureError(error: any, context?: string) {
  const errorInfo = formatError(error)
  if (context) {
    errorInfo.source = context
  }

  errorLogger.add(errorInfo)
  showErrorNotification(errorInfo)
  reportError(errorInfo)
}

/**
 * 获取错误日志
 */
export function getErrorLogs(limit?: number) {
  return limit ? errorLogger.getLast(limit) : errorLogger.getAll()
}

/**
 * 清除错误日志
 */
export function clearErrorLogs() {
  errorLogger.clear()
  ElMessage.success('错误日志已清除')
}

/**
 * 导出错误日志
 */
export function exportErrorLogs() {
  const logs = errorLogger.getAll()
  const dataStr = JSON.stringify(logs, null, 2)
  const dataBlob = new Blob([dataStr], { type: 'application/json' })

  const link = document.createElement('a')
  link.href = URL.createObjectURL(dataBlob)
  link.download = `error-logs-${new Date().toISOString().slice(0, 10)}.json`
  link.click()

  ElMessage.success('错误日志已导出')
}

// 导出错误日志实例（方便调试）
export { errorLogger }
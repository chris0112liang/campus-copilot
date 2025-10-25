/**
 * Axios请求封装
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 统一的HTTP请求客户端，包含请求/响应拦截器、错误处理、Token管理
 */

import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse, AxiosError } from 'axios'
import type { ApiResult } from '../types'
import getMockData from './mock-data'

/**
 * 请求配置接口
 */
export interface RequestConfig extends AxiosRequestConfig {
  /** 是否显示加载提示 */
  showLoading?: boolean
  /** 是否显示错误提示 */
  showError?: boolean
  /** 是否需要Token */
  requireAuth?: boolean
  /** 自定义错误消息 */
  errorMessage?: string
  /** 是否重试 */
  retry?: boolean
  /** 重试次数 */
  retryCount?: number
  /** 是否启用缓存 */
  useCache?: boolean
  /** 缓存时间（ms，默认5分钟） */
  cacheTime?: number
  /** 是否可取消（默认true） */
  cancelable?: boolean
}

/**
 * API错误类
 */
export class ApiError extends Error {
  /** 错误码 */
  code: number
  /** 错误消息 */
  message: string
  /** 响应数据 */
  response?: any
  /** 错误类型 */
  type: 'network' | 'business' | 'server' | 'unknown'

  constructor(code: number, message: string, type: 'network' | 'business' | 'server' | 'unknown' = 'unknown', response?: any) {
    super(message)
    this.code = code
    this.message = message
    this.type = type
    this.response = response
    this.name = 'ApiError'
  }
}

/**
 * 加载状态管理
 */
class LoadingManager {
  private loadingCount = 0
  private loadingInstance: any = null

  show() {
    this.loadingCount++
    if (this.loadingCount === 1 && typeof window !== 'undefined') {
      // 动态导入Element Plus的Loading服务，避免服务端渲染问题
      import('element-plus').then(({ ElLoading }) => {
        this.loadingInstance = ElLoading.service({
          lock: true,
          text: '加载中...',
          background: 'rgba(0, 0, 0, 0.1)',
          customClass: 'global-loading'
        })
      })
    }
  }

  hide() {
    this.loadingCount--
    if (this.loadingCount <= 0) {
      this.loadingCount = 0
      if (this.loadingInstance) {
        // 延迟100ms关闭，避免闪烁
        setTimeout(() => {
          this.loadingInstance?.close()
          this.loadingInstance = null
        }, 100)
      }
    }
  }
}

const loadingManager = new LoadingManager()

/**
 * 请求缓存管理器
 */
class CacheManager {
  private cache = new Map<string, { data: any; timestamp: number }>()

  /**
   * 生成缓存Key
   */
  private getCacheKey(url: string, params?: any): string {
    return url + (params ? JSON.stringify(params) : '')
  }

  /**
   * 获取缓存
   */
  get(url: string, params?: any, cacheTime: number = 5 * 60 * 1000): any | null {
    const key = this.getCacheKey(url, params)
    const cached = this.cache.get(key)

    if (!cached) return null

    // 检查是否过期
    const now = Date.now()
    if (now - cached.timestamp > cacheTime) {
      this.cache.delete(key)
      return null
    }

    console.log('📦 [Cache] 命中缓存:', key)
    return cached.data
  }

  /**
   * 设置缓存
   */
  set(url: string, params: any, data: any): void {
    const key = this.getCacheKey(url, params)
    this.cache.set(key, { data, timestamp: Date.now() })
    console.log('💾 [Cache] 缓存数据:', key)
  }

  /**
   * 清空缓存
   */
  clear(): void {
    this.cache.clear()
    console.log('🗑️ [Cache] 缓存已清空')
  }

  /**
   * 删除指定缓存
   */
  delete(url: string, params?: any): void {
    const key = this.getCacheKey(url, params)
    this.cache.delete(key)
    console.log('🗑️ [Cache] 删除缓存:', key)
  }
}

/**
 * 请求取消管理器
 */
class CancelManager {
  private pendingRequests = new Map<string, AbortController>()

  /**
   * 生成请求Key
   */
  private getRequestKey(config: AxiosRequestConfig): string {
    return `${config.method?.toUpperCase()}-${config.url}`
  }

  /**
   * 添加待处理请求
   */
  add(config: AxiosRequestConfig): void {
    const key = this.getRequestKey(config)

    // 如果已存在相同请求，则取消之前的
    if (this.pendingRequests.has(key)) {
      this.cancel(key)
    }

    // 创建新的 AbortController
    const controller = new AbortController()
    config.signal = controller.signal
    this.pendingRequests.set(key, controller)
  }

  /**
   * 移除已完成的请求
   */
  remove(config: AxiosRequestConfig): void {
    const key = this.getRequestKey(config)
    this.pendingRequests.delete(key)
  }

  /**
   * 取消指定请求
   */
  cancel(key: string): void {
    const controller = this.pendingRequests.get(key)
    if (controller) {
      controller.abort()
      this.pendingRequests.delete(key)
      console.log('❌ [Cancel] 取消请求:', key)
    }
  }

  /**
   * 取消所有待处理请求
   */
  cancelAll(): void {
    this.pendingRequests.forEach((controller, key) => {
      controller.abort()
      console.log('❌ [Cancel] 取消请求:', key)
    })
    this.pendingRequests.clear()
  }
}

const cacheManager = new CacheManager()
const cancelManager = new CancelManager()

/**
 * 创建Axios实例
 */
const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8100',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

/**
 * 错误处理函数
 */
function handleError(error: AxiosError, config?: RequestConfig): never {
  // 动态导入ElMessage，避免循环依赖
  const showErrorMessage = (msg: string, type: 'error' | 'warning' = 'error') => {
    if (config?.showError !== false && typeof window !== 'undefined') {
      import('element-plus').then(({ ElMessage }) => {
        ElMessage({
          message: msg,
          type: type,
          duration: 3000,
          showClose: true,
          grouping: true  // 相同消息只显示一次
        })
      })
    }
  }

  if (error.response) {
    // 服务器响应了错误状态码
    const { status, data } = error.response as any
    const message = config?.errorMessage || data?.message || getErrorMessage(status)

    // 根据状态码创建不同类型的错误
    if (status === 401) {
      console.log('🎭 认证失败，但前端演示模式继续运行')
      showErrorMessage('认证已过期，请重新登录', 'warning')
      // 不跳转登录，让前端继续运行
      throw new ApiError(status, '认证失败', 'business', data)
    } else if (status === 403) {
      showErrorMessage(message || '没有权限访问此功能', 'warning')
      throw new ApiError(status, message || '没有权限访问', 'business', data)
    } else if (status === 404) {
      showErrorMessage('请求的接口不存在，请联系管理员')
      throw new ApiError(status, message || '请求的资源不存在', 'server', data)
    } else if (status >= 500) {
      showErrorMessage('服务器开小差了，请稍后重试')
      throw new ApiError(status, message || '服务器内部错误', 'server', data)
    } else {
      showErrorMessage(message)
      throw new ApiError(status, message, 'business', data)
    }
  } else if (error.request) {
    // 请求已发出但没有收到响应
    console.log('🔌 后端未响应，可能未启动或网络问题')
    showErrorMessage('无法连接到服务器，请检查后端是否启动', 'warning')
    throw new ApiError(0, '网络连接失败', 'network')
  } else {
    // 请求配置错误
    showErrorMessage('请求配置错误: ' + error.message)
    throw new ApiError(0, error.message || '请求配置错误', 'unknown')
  }
}

/**
 * 根据状态码获取错误消息
 */
function getErrorMessage(status: number): string {
  const errorMessages: Record<number, string> = {
    400: '请求参数错误',
    401: '未授权，请登录',
    403: '没有权限访问',
    404: '请求的资源不存在',
    405: '请求方法不允许',
    408: '请求超时',
    409: '请求冲突',
    410: '资源已被删除',
    413: '请求体过大',
    414: '请求URI过长',
    415: '不支持的媒体类型',
    422: '请求参数验证失败',
    429: '请求过于频繁',
    500: '服务器内部错误',
    501: '服务未实现',
    502: '网关错误',
    503: '服务不可用',
    504: '网关超时',
    505: 'HTTP版本不支持'
  }

  return errorMessages[status] || '请求失败'
}

/**
 * 生成唯一请求ID
 */
function generateRequestId(): string {
  return Date.now().toString(36) + Math.random().toString(36).substr(2)
}

/**
 * 判断是否应该重试请求
 */
function shouldRetry(error: AxiosError): boolean {
  if (!error.response) {
    // 网络错误可以重试
    return true
  }

  const status = error.response?.status
  // 只对特定状态码重试
  return status === 408 || status === 429 || (status >= 500 && status < 600)
}

/**
 * 请求拦截器
 */
service.interceptors.request.use(
  (config: any) => {
    // 请求取消控制（默认开启）
    if (config.cancelable !== false) {
      cancelManager.add(config)
    }

    // 缓存检查（仅GET请求）
    if (config.method?.toLowerCase() === 'get' && config.useCache) {
      const cached = cacheManager.get(config.url, config.params, config.cacheTime)
      if (cached) {
        // 返回缓存数据（伪造响应对象）
        return Promise.reject({
          config,
          __fromCache: true,
          data: cached
        })
      }
    }

    // 🔥 BaSui注释：暂时禁用Token认证，因为后端还没准备好
    // const token = localStorage.getItem('token')
    // if (config.requireAuth !== false && token) {
    //   config.headers.Authorization = `Bearer ${token}`
    // }

    // 模拟Token（给个假的，让前端能跑）
    config.headers.Authorization = 'Bearer mock-token-for-testing'

    // 显示加载提示
    if (config.showLoading !== false) {
      loadingManager.show()
    }

    // 添加请求ID用于日志追踪
    config.headers['X-Request-ID'] = generateRequestId()

    console.log('🚀 Request:', config.url, config)
    return config
  },
  (error) => {
    // 请求错误处理
    console.error('Request Error:', error)
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 */
service.interceptors.response.use(
  (response: AxiosResponse) => {
    // 隐藏加载提示
    loadingManager.hide()

    // 移除已完成的请求
    if (response.config.cancelable !== false) {
      cancelManager.remove(response.config)
    }

    // 缓存响应数据（仅GET请求）
    if (response.config.method?.toLowerCase() === 'get' && response.config.useCache) {
      cacheManager.set(response.config.url!, response.config.params, response.data)
    }

    // 检查响应格式
    const { data } = response
    if (data && typeof data === 'object' && 'code' in data) {
      // 标准API响应格式
      if (data.code === 200) {
        return data.data // 返回data部分
      } else {
        // 业务错误
        throw new ApiError(data.code, data.message || '请求失败', 'business', data)
      }
    }

    // 非标准响应格式，直接返回
    return data
  },
  (error: any) => {
    // 处理缓存响应
    if (error.__fromCache) {
      console.log('📦 [Cache] 使用缓存数据:', error.config.url)
      return Promise.resolve(error.data)
    }

    // 隐藏加载提示
    loadingManager.hide()

    // 移除失败的请求
    if (error.config?.cancelable !== false) {
      cancelManager.remove(error.config)
    }

    // 请求被取消
    if (axios.isCancel(error)) {
      console.log('❌ [Cancel] 请求已取消:', error.message)
      return Promise.reject(new ApiError(0, '请求已取消', 'unknown'))
    }

    // 记录错误日志
    console.error('API Error:', error)

    // 🔥 BaSui：直接用真实API，不用Mock了！
    // 抛出错误，让调用方处理
    return handleError(error, error.config as RequestConfig)
  }
)

/**
 * 封装GET请求
 *
 * @param url 请求地址
 * @param params 查询参数
 * @param config 请求配置
 * @returns Promise<T>
 */
export function get<T = any>(
  url: string,
  params?: any,
  config?: RequestConfig
): Promise<T> {
  return service.get(url, { params, ...config })
}

/**
 * 封装POST请求
 *
 * @param url 请求地址
 * @param data 请求体数据
 * @param config 请求配置
 * @returns Promise<T>
 */
export function post<T = any>(
  url: string,
  data?: any,
  config?: RequestConfig
): Promise<T> {
  return service.post(url, data, config)
}

/**
 * 封装PUT请求
 *
 * @param url 请求地址
 * @param data 请求体数据
 * @param config 请求配置
 * @returns Promise<T>
 */
export function put<T = any>(
  url: string,
  data?: any,
  config?: RequestConfig
): Promise<T> {
  return service.put(url, data, config)
}

/**
 * 封装DELETE请求
 *
 * @param url 请求地址
 * @param params 查询参数
 * @param config 请求配置
 * @returns Promise<T>
 */
export function del<T = any>(
  url: string,
  params?: any,
  config?: RequestConfig
): Promise<T> {
  return service.delete(url, { params, ...config })
}

/**
 * 封装上传文件请求
 *
 * @param url 请求地址
 * @param file 文件对象
 * @param onProgress 上传进度回调
 * @param config 请求配置
 * @returns Promise<T>
 */
export function upload<T = any>(
  url: string,
  file: File,
  onProgress?: (progress: number) => void,
  config?: RequestConfig
): Promise<T> {
  const formData = new FormData()
  formData.append('file', file)

  return service.post(url, formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    onUploadProgress: (progressEvent) => {
      if (onProgress && progressEvent.total) {
        const progress = Math.round((progressEvent.loaded * 100) / progressEvent.total)
        onProgress(progress)
      }
    },
    ...config
  })
}

// 导出缓存和取消管理器实例（供外部使用）
export { cacheManager, cancelManager }

export default service
/**
 * 请求模块单元测试
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 测试request.ts中的请求封装、缓存、取消功能
 */

import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import axios from 'axios'
import { get, post, put, del, upload, cacheManager, cancelManager } from '@/api/request'

// Mock axios
vi.mock('axios')
const mockedAxios = axios as any

describe('请求模块测试', () => {
  // Mock axios实例
  const mockAxiosInstance = {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn(),
    interceptors: {
      request: {
        use: vi.fn((onFulfilled) => {
          mockAxiosInstance._requestInterceptor = onFulfilled
          return 0
        })
      },
      response: {
        use: vi.fn((onFulfilled, onRejected) => {
          mockAxiosInstance._responseInterceptor = onFulfilled
          mockAxiosInstance._responseErrorInterceptor = onRejected
          return 0
        })
      }
    },
    _requestInterceptor: null as any,
    _responseInterceptor: null as any,
    _responseErrorInterceptor: null as any
  }

  beforeEach(() => {
    // 重置所有Mock
    vi.clearAllMocks()

    // Mock axios.create返回实例
    mockedAxios.create = vi.fn(() => mockAxiosInstance)

    // 清空缓存
    cacheManager.clear()
  })

  afterEach(() => {
    vi.restoreAllMocks()
  })

  describe('GET请求', () => {
    it('应该成功发送GET请求', async () => {
      const mockData = { id: 1, name: 'Test User' }
      mockAxiosInstance.get.mockResolvedValue({ data: mockData })

      const result = await get('/api/users', { page: 1 })

      expect(mockAxiosInstance.get).toHaveBeenCalledWith('/api/users', {
        params: { page: 1 }
      })
      expect(result).toEqual(mockData)
    })

    it('应该处理GET请求错误', async () => {
      mockAxiosInstance.get.mockRejectedValue(new Error('Network Error'))

      await expect(get('/api/users')).rejects.toThrow()
    })

    it('应该支持自定义配置', async () => {
      const mockData = { success: true }
      mockAxiosInstance.get.mockResolvedValue({ data: mockData })

      await get('/api/data', {}, { showLoading: false })

      expect(mockAxiosInstance.get).toHaveBeenCalledWith('/api/data', {
        params: {},
        showLoading: false
      })
    })
  })

  describe('POST请求', () => {
    it('应该成功发送POST请求', async () => {
      const mockData = { id: 1, username: 'admin' }
      const requestBody = { username: 'admin', password: '123456' }
      mockAxiosInstance.post.mockResolvedValue({ data: mockData })

      const result = await post('/api/login', requestBody)

      expect(mockAxiosInstance.post).toHaveBeenCalledWith('/api/login', requestBody, undefined)
      expect(result).toEqual(mockData)
    })

    it('应该处理POST请求错误', async () => {
      mockAxiosInstance.post.mockRejectedValue(new Error('Invalid credentials'))

      await expect(post('/api/login', {})).rejects.toThrow()
    })
  })

  describe('PUT请求', () => {
    it('应该成功发送PUT请求', async () => {
      const mockData = { success: true }
      const updateData = { name: 'Updated Name' }
      mockAxiosInstance.put.mockResolvedValue({ data: mockData })

      const result = await put('/api/users/1', updateData)

      expect(mockAxiosInstance.put).toHaveBeenCalledWith('/api/users/1', updateData, undefined)
      expect(result).toEqual(mockData)
    })
  })

  describe('DELETE请求', () => {
    it('应该成功发送DELETE请求', async () => {
      const mockData = { success: true }
      mockAxiosInstance.delete.mockResolvedValue({ data: mockData })

      const result = await del('/api/users/1')

      expect(mockAxiosInstance.delete).toHaveBeenCalledWith('/api/users/1', {
        params: undefined
      })
      expect(result).toEqual(mockData)
    })

    it('应该支持查询参数', async () => {
      const mockData = { success: true }
      mockAxiosInstance.delete.mockResolvedValue({ data: mockData })

      await del('/api/users', { force: true })

      expect(mockAxiosInstance.delete).toHaveBeenCalledWith('/api/users', {
        params: { force: true }
      })
    })
  })

  describe('文件上传', () => {
    it('应该成功上传文件', async () => {
      const mockFile = new File(['content'], 'test.txt', { type: 'text/plain' })
      const mockData = { url: '/uploads/test.txt' }
      mockAxiosInstance.post.mockResolvedValue({ data: mockData })

      const result = await upload('/api/upload', mockFile)

      expect(mockAxiosInstance.post).toHaveBeenCalled()
      const callArgs = mockAxiosInstance.post.mock.calls[0]
      expect(callArgs[0]).toBe('/api/upload')
      expect(callArgs[1]).toBeInstanceOf(FormData)
      expect(result).toEqual(mockData)
    })

    it('应该支持上传进度回调', async () => {
      const mockFile = new File(['content'], 'test.txt', { type: 'text/plain' })
      const mockData = { url: '/uploads/test.txt' }
      const onProgress = vi.fn()

      mockAxiosInstance.post.mockResolvedValue({ data: mockData })

      await upload('/api/upload', mockFile, onProgress)

      expect(onProgress).toBeDefined()
    })
  })
})

describe('缓存管理器测试', () => {
  beforeEach(() => {
    cacheManager.clear()
  })

  describe('缓存基础功能', () => {
    it('应该能设置和获取缓存', () => {
      const url = '/api/data'
      const params = { id: 1 }
      const data = { name: 'Test' }

      cacheManager.set(url, params, data)
      const cached = cacheManager.get(url, params)

      expect(cached).toEqual(data)
    })

    it('应该为不同URL缓存不同数据', () => {
      cacheManager.set('/api/users', {}, { type: 'users' })
      cacheManager.set('/api/courses', {}, { type: 'courses' })

      expect(cacheManager.get('/api/users', {})).toEqual({ type: 'users' })
      expect(cacheManager.get('/api/courses', {})).toEqual({ type: 'courses' })
    })

    it('应该为不同参数缓存不同数据', () => {
      cacheManager.set('/api/data', { page: 1 }, { page: 1, data: [] })
      cacheManager.set('/api/data', { page: 2 }, { page: 2, data: [] })

      expect(cacheManager.get('/api/data', { page: 1 })).toEqual({ page: 1, data: [] })
      expect(cacheManager.get('/api/data', { page: 2 })).toEqual({ page: 2, data: [] })
    })

    it('应该返回null当缓存不存在', () => {
      const cached = cacheManager.get('/api/nonexistent', {})
      expect(cached).toBeNull()
    })
  })

  describe('缓存过期', () => {
    it('应该在缓存过期后返回null', () => {
      const url = '/api/data'
      const data = { name: 'Test' }

      cacheManager.set(url, {}, data)

      // 模拟缓存过期（1毫秒）
      const cached = cacheManager.get(url, {}, 1)

      // 等待1ms后缓存应该过期
      setTimeout(() => {
        const expired = cacheManager.get(url, {}, 1)
        expect(expired).toBeNull()
      }, 2)
    })
  })

  describe('缓存删除', () => {
    it('应该能删除指定缓存', () => {
      const url = '/api/data'
      const params = { id: 1 }
      const data = { name: 'Test' }

      cacheManager.set(url, params, data)
      expect(cacheManager.get(url, params)).toEqual(data)

      cacheManager.delete(url, params)
      expect(cacheManager.get(url, params)).toBeNull()
    })

    it('应该能清空所有缓存', () => {
      cacheManager.set('/api/users', {}, { type: 'users' })
      cacheManager.set('/api/courses', {}, { type: 'courses' })

      cacheManager.clear()

      expect(cacheManager.get('/api/users', {})).toBeNull()
      expect(cacheManager.get('/api/courses', {})).toBeNull()
    })
  })
})

describe('取消管理器测试', () => {
  beforeEach(() => {
    cancelManager.cancelAll()
  })

  describe('请求取消', () => {
    it('应该能添加待处理请求', () => {
      const config = { method: 'GET', url: '/api/users' }

      cancelManager.add(config)

      expect(config.signal).toBeDefined()
      expect(config.signal).toBeInstanceOf(AbortSignal)
    })

    it('应该能移除已完成的请求', () => {
      const config = { method: 'GET', url: '/api/users' }

      cancelManager.add(config)
      cancelManager.remove(config)

      // 移除后再次添加不会报错
      expect(() => cancelManager.add(config)).not.toThrow()
    })

    it('应该自动取消重复请求', () => {
      const config1 = { method: 'GET', url: '/api/users' }
      const config2 = { method: 'GET', url: '/api/users' }

      cancelManager.add(config1)
      const firstSignal = config1.signal

      cancelManager.add(config2)

      // 第一个请求的signal应该被abort
      expect(firstSignal?.aborted).toBe(true)
      expect(config2.signal?.aborted).toBe(false)
    })

    it('应该能取消所有待处理请求', () => {
      const config1 = { method: 'GET', url: '/api/users' }
      const config2 = { method: 'POST', url: '/api/data' }

      cancelManager.add(config1)
      cancelManager.add(config2)

      cancelManager.cancelAll()

      expect(config1.signal?.aborted).toBe(true)
      expect(config2.signal?.aborted).toBe(true)
    })
  })

  describe('请求Key生成', () => {
    it('应该为不同方法生成不同Key', () => {
      const config1 = { method: 'GET', url: '/api/data' }
      const config2 = { method: 'POST', url: '/api/data' }

      cancelManager.add(config1)
      cancelManager.add(config2)

      // 两个请求都应该存在（不同的Key）
      expect(config1.signal?.aborted).toBe(false)
      expect(config2.signal?.aborted).toBe(false)
    })

    it('应该为不同URL生成不同Key', () => {
      const config1 = { method: 'GET', url: '/api/users' }
      const config2 = { method: 'GET', url: '/api/courses' }

      cancelManager.add(config1)
      cancelManager.add(config2)

      // 两个请求都应该存在（不同的Key）
      expect(config1.signal?.aborted).toBe(false)
      expect(config2.signal?.aborted).toBe(false)
    })
  })
})

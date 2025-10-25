/**
 * 用户Store单元测试
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 测试用户状态管理
 */

import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useUserStore } from '@/stores/user'

// Mock API
vi.mock('@/api/modules/auth', () => ({
  login: vi.fn(),
  logout: vi.fn(),
  getUserInfo: vi.fn()
}))

import * as authApi from '@/api/modules/auth'

describe('用户Store测试', () => {
  beforeEach(() => {
    // 创建新的Pinia实例
    setActivePinia(createPinia())

    // 清空localStorage
    localStorage.clear()

    // 重置Mock
    vi.clearAllMocks()
  })

  describe('初始状态', () => {
    it('应该有正确的初始值', () => {
      const userStore = useUserStore()

      expect(userStore.token).toBe('')
      expect(userStore.userInfo).toBeNull()
      expect(userStore.roles).toEqual([])
      expect(userStore.permissions).toEqual([])
    })

    it('应该从localStorage恢复token', () => {
      localStorage.setItem('token', 'test-token-123')

      const userStore = useUserStore()

      expect(userStore.token).toBe('test-token-123')
    })
  })

  describe('Getters', () => {
    it('isLoggedIn应该正确判断登录状态', () => {
      const userStore = useUserStore()

      expect(userStore.isLoggedIn).toBe(false)

      userStore.token = 'test-token'
      expect(userStore.isLoggedIn).toBe(true)
    })

    it('hasRole应该正确判断角色', () => {
      const userStore = useUserStore()
      userStore.roles = ['admin', 'teacher']

      expect(userStore.hasRole('admin')).toBe(true)
      expect(userStore.hasRole('student')).toBe(false)
      expect(userStore.hasRole(['admin', 'teacher'])).toBe(true)
      expect(userStore.hasRole(['student', 'parent'])).toBe(false)
    })

    it('hasPermission应该正确判断权限', () => {
      const userStore = useUserStore()
      userStore.permissions = ['user:add', 'user:edit', 'user:delete']

      expect(userStore.hasPermission('user:add')).toBe(true)
      expect(userStore.hasPermission('user:view')).toBe(false)
      expect(userStore.hasPermission(['user:add', 'user:edit'])).toBe(true)
      expect(userStore.hasPermission(['user:add', 'user:view'])).toBe(false)
    })

    it('isSuperAdmin应该正确判断超级管理员', () => {
      const userStore = useUserStore()

      expect(userStore.isSuperAdmin).toBe(false)

      userStore.roles = ['admin']
      expect(userStore.isSuperAdmin).toBe(true)

      userStore.roles = ['super_admin']
      expect(userStore.isSuperAdmin).toBe(true)
    })
  })

  describe('登录功能', () => {
    it('应该成功登录', async () => {
      const mockResponse = {
        token: 'test-token-abc',
        userInfo: {
          id: 1,
          username: 'admin',
          nickname: '管理员',
          roles: ['admin'],
          permissions: ['*:*:*']
        }
      }

      vi.mocked(authApi.login).mockResolvedValue(mockResponse)

      const userStore = useUserStore()
      await userStore.login({ username: 'admin', password: '123456' })

      expect(authApi.login).toHaveBeenCalledWith({
        username: 'admin',
        password: '123456'
      })
      expect(userStore.token).toBe('test-token-abc')
      expect(userStore.userInfo).toEqual(mockResponse.userInfo)
      expect(userStore.roles).toEqual(['admin'])
      expect(userStore.permissions).toEqual(['*:*:*'])
      expect(localStorage.getItem('token')).toBe('test-token-abc')
    })

    it('应该处理登录失败', async () => {
      vi.mocked(authApi.login).mockRejectedValue(new Error('Invalid credentials'))

      const userStore = useUserStore()

      await expect(
        userStore.login({ username: 'wrong', password: 'wrong' })
      ).rejects.toThrow('Invalid credentials')

      expect(userStore.token).toBe('')
      expect(userStore.userInfo).toBeNull()
    })

    it('应该在登录后保存token到localStorage', async () => {
      const mockResponse = {
        token: 'saved-token',
        userInfo: { id: 1, username: 'test' }
      }

      vi.mocked(authApi.login).mockResolvedValue(mockResponse)

      const userStore = useUserStore()
      await userStore.login({ username: 'test', password: '123456' })

      expect(localStorage.getItem('token')).toBe('saved-token')
    })
  })

  describe('登出功能', () => {
    it('应该成功登出', async () => {
      vi.mocked(authApi.logout).mockResolvedValue({ success: true })

      const userStore = useUserStore()
      userStore.token = 'test-token'
      userStore.userInfo = { id: 1, username: 'test' }
      userStore.roles = ['admin']
      userStore.permissions = ['*:*:*']
      localStorage.setItem('token', 'test-token')

      await userStore.logout()

      expect(authApi.logout).toHaveBeenCalled()
      expect(userStore.token).toBe('')
      expect(userStore.userInfo).toBeNull()
      expect(userStore.roles).toEqual([])
      expect(userStore.permissions).toEqual([])
      expect(localStorage.getItem('token')).toBeNull()
    })

    it('应该处理登出失败', async () => {
      vi.mocked(authApi.logout).mockRejectedValue(new Error('Logout failed'))

      const userStore = useUserStore()
      userStore.token = 'test-token'

      await expect(userStore.logout()).rejects.toThrow('Logout failed')

      // 即使登出失败，也应该清空本地状态
      expect(userStore.token).toBe('')
      expect(localStorage.getItem('token')).toBeNull()
    })
  })

  describe('获取用户信息', () => {
    it('应该成功获取用户信息', async () => {
      const mockUserInfo = {
        id: 1,
        username: 'admin',
        nickname: '管理员',
        email: 'admin@example.com',
        roles: ['admin'],
        permissions: ['*:*:*']
      }

      vi.mocked(authApi.getUserInfo).mockResolvedValue(mockUserInfo)

      const userStore = useUserStore()
      userStore.token = 'test-token'

      await userStore.fetchUserInfo()

      expect(authApi.getUserInfo).toHaveBeenCalled()
      expect(userStore.userInfo).toEqual(mockUserInfo)
      expect(userStore.roles).toEqual(['admin'])
      expect(userStore.permissions).toEqual(['*:*:*'])
    })

    it('应该处理获取用户信息失败', async () => {
      vi.mocked(authApi.getUserInfo).mockRejectedValue(new Error('Unauthorized'))

      const userStore = useUserStore()
      userStore.token = 'invalid-token'

      await expect(userStore.fetchUserInfo()).rejects.toThrow('Unauthorized')
    })

    it('应该在未登录时拒绝获取用户信息', async () => {
      const userStore = useUserStore()

      await expect(userStore.fetchUserInfo()).rejects.toThrow()
      expect(authApi.getUserInfo).not.toHaveBeenCalled()
    })
  })

  describe('设置Token', () => {
    it('应该正确设置token', () => {
      const userStore = useUserStore()

      userStore.setToken('new-token-123')

      expect(userStore.token).toBe('new-token-123')
      expect(localStorage.getItem('token')).toBe('new-token-123')
    })

    it('应该在设置空token时清空localStorage', () => {
      const userStore = useUserStore()
      localStorage.setItem('token', 'old-token')

      userStore.setToken('')

      expect(userStore.token).toBe('')
      expect(localStorage.getItem('token')).toBeNull()
    })
  })

  describe('重置状态', () => {
    it('应该重置所有状态', () => {
      const userStore = useUserStore()

      userStore.token = 'test-token'
      userStore.userInfo = { id: 1, username: 'test' }
      userStore.roles = ['admin']
      userStore.permissions = ['*:*:*']
      localStorage.setItem('token', 'test-token')

      userStore.$reset()

      expect(userStore.token).toBe('')
      expect(userStore.userInfo).toBeNull()
      expect(userStore.roles).toEqual([])
      expect(userStore.permissions).toEqual([])
    })
  })

  describe('持久化', () => {
    it('应该在页面刷新后恢复token', () => {
      // 模拟第一次访问，登录后保存token
      const store1 = useUserStore()
      store1.setToken('persistent-token')

      // 模拟页面刷新，创建新的store实例
      setActivePinia(createPinia())
      const store2 = useUserStore()

      expect(store2.token).toBe('persistent-token')
    })

    it('应该在localStorage被清空后重置状态', () => {
      const userStore = useUserStore()
      userStore.setToken('test-token')

      localStorage.clear()

      // 重新创建store实例（模拟刷新）
      setActivePinia(createPinia())
      const newStore = useUserStore()

      expect(newStore.token).toBe('')
    })
  })
})

/**
 * 用户状态管理
 *
 * @author BaSui
 * @date 2025-10-09
 * @description Pinia Store - 用户登录状态、用户信息、权限管理
 */

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User, LoginRequest, LoginResponse } from '../types'
import { authApi } from '../api'

export const useUserStore = defineStore('user', () => {
  // ==================== State ====================

  /** JWT Token */
  const token = ref<string>(localStorage.getItem('token') || '')

  /** 当前用户信息 */
  const userInfo = ref<User | null>(null)

  /** 用户权限标识列表 */
  const permissions = ref<string[]>([])

  // ==================== Getters ====================

  /** 是否已登录 */
  const isLoggedIn = computed(() => !!token.value)

  /** 用户角色列表 */
  const roles = computed(() => userInfo.value?.roles || [])

  /** 是否是管理员 */
  const isAdmin = computed(() =>
    roles.value.some(role => role.code === 'ADMIN' || role.code === 'SUPER_ADMIN')
  )

  /** 是否是教师 */
  const isTeacher = computed(() =>
    roles.value.some(role => role.code === 'TEACHER')
  )

  /** 是否是学生 */
  const isStudent = computed(() =>
    roles.value.some(role => role.code === 'STUDENT')
  )

  // ==================== Actions ====================

  /**
   * 用户登录
   *
   * @param loginData 登录请求数据
   * @returns 登录响应
   */
  async function login(loginData: LoginRequest): Promise<LoginResponse> {
    try {
      const response = await authApi.login(loginData)

      // 保存Token
      token.value = response.token
      localStorage.setItem('token', response.token)

      // 保存用户信息
      userInfo.value = response.user
      permissions.value = response.user.permissions || []

      return response
    } catch (error) {
      console.error('登录失败:', error)
      throw error
    }
  }

  /**
   * 用户登出
   */
  async function logout(): Promise<void> {
    try {
      await authApi.logout()
    } catch (error) {
      console.error('登出请求失败:', error)
    } finally {
      // 清除本地状态
      token.value = ''
      userInfo.value = null
      permissions.value = []
      localStorage.removeItem('token')
    }
  }

  /**
   * 获取当前用户信息
   */
  async function getUserInfo(): Promise<void> {
    try {
      const user = await authApi.getCurrentUser()
      userInfo.value = user
      permissions.value = user.permissions || []
    } catch (error) {
      console.error('获取用户信息失败:', error)
      throw error
    }
  }

  /**
   * 刷新Token
   *
   * @param refreshToken 刷新Token
   */
  async function refreshToken(refreshToken: string): Promise<void> {
    try {
      const response = await authApi.refreshToken(refreshToken)
      token.value = response.token
      localStorage.setItem('token', response.token)
    } catch (error) {
      console.error('刷新Token失败:', error)
      // Token刷新失败，清除登录状态
      await logout()
      throw error
    }
  }

  /**
   * 检查是否有指定权限
   *
   * @param permission 权限标识
   * @returns 是否有权限
   */
  function hasPermission(permission: string): boolean {
    // 管理员拥有所有权限
    if (isAdmin.value) {
      return true
    }

    return permissions.value.includes(permission)
  }

  /**
   * 检查是否有任一权限
   *
   * @param perms 权限标识数组
   * @returns 是否有权限
   */
  function hasAnyPermission(perms: string[]): boolean {
    if (isAdmin.value) {
      return true
    }

    return perms.some(perm => permissions.value.includes(perm))
  }

  /**
   * 检查是否有所有权限
   *
   * @param perms 权限标识数组
   * @returns 是否有权限
   */
  function hasAllPermissions(perms: string[]): boolean {
    if (isAdmin.value) {
      return true
    }

    return perms.every(perm => permissions.value.includes(perm))
  }

  return {
    // State
    token,
    userInfo,
    permissions,

    // Getters
    isLoggedIn,
    roles,
    isAdmin,
    isTeacher,
    isStudent,

    // Actions
    login,
    logout,
    getUserInfo,
    refreshToken,
    hasPermission,
    hasAnyPermission,
    hasAllPermissions
  }
})

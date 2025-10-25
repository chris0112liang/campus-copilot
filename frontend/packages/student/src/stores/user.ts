/**
 * 用户状态管理
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生用户信息和认证状态管理
 */

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi, userApi } from '@smart-campus/common'
import router from '@/router'
import { ElMessage } from 'element-plus'

export interface UserInfo {
  id: number
  username: string
  realName: string
  studentId: string
  avatar?: string
  email: string
  phone: string
  gender: number
  majorId: number
  majorName: string
  classId: number
  className: string
  grade: string
  status: number
  roles: string[]
  permissions: string[]
}

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => userInfo.value?.username || '')
  const realName = computed(() => userInfo.value?.realName || '')
  const studentId = computed(() => userInfo.value?.studentId || '')
  const avatar = computed(() => userInfo.value?.avatar || '')
  const roles = computed(() => userInfo.value?.roles || [])
  const permissions = computed(() => userInfo.value?.permissions || [])

  // 登录
  async function login(loginForm: { username: string; password: string }) {
    try {
      const response = await authApi.login({
        username: loginForm.username,
        password: loginForm.password,
        type: 'student' // 学生登录类型
      })

      if (response.code === 200) {
        token.value = response.data.token
        localStorage.setItem('token', response.data.token)

        // 获取用户信息
        await fetchUserInfo()

        ElMessage.success('登录成功')
        return true
      } else {
        ElMessage.error(response.message || '登录失败')
        return false
      }
    } catch (error) {
      ElMessage.error('登录失败，请稍后重试')
      return false
    }
  }

  // 获取用户信息
  async function fetchUserInfo() {
    try {
      const response = await userApi.getCurrentUser()

      if (response.code === 200) {
        userInfo.value = response.data
        return true
      } else {
        ElMessage.error('获取用户信息失败')
        return false
      }
    } catch (error) {
      ElMessage.error('获取用户信息失败')
      return false
    }
  }

  // 退出登录
  async function logout() {
    try {
      await authApi.logout()
    } catch (error) {
      console.error('退出登录失败:', error)
    } finally {
      // 清空状态
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('token')

      // 跳转到登录页
      router.push('/login')
      ElMessage.success('已退出登录')
    }
  }

  // 更新个人信息
  async function updateProfile(data: Partial<UserInfo>) {
    try {
      const response = await userApi.updateProfile(data)

      if (response.code === 200) {
        // 更新本地用户信息
        if (userInfo.value) {
          Object.assign(userInfo.value, data)
        }
        ElMessage.success('个人信息更新成功')
        return true
      } else {
        ElMessage.error(response.message || '更新失败')
        return false
      }
    } catch (error) {
      ElMessage.error('更新失败，请稍后重试')
      return false
    }
  }

  // 修改密码
  async function changePassword(oldPassword: string, newPassword: string) {
    try {
      const response = await userApi.changePassword({
        oldPassword,
        newPassword
      })

      if (response.code === 200) {
        ElMessage.success('密码修改成功，请重新登录')
        // 修改密码成功后退出登录
        await logout()
        return true
      } else {
        ElMessage.error(response.message || '密码修改失败')
        return false
      }
    } catch (error) {
      ElMessage.error('密码修改失败，请稍后重试')
      return false
    }
  }

  // 检查权限
  function hasPermission(permission: string): boolean {
    return permissions.value.includes(permission) || permissions.value.includes('*')
  }

  // 检查角色
  function hasRole(role: string): boolean {
    return roles.value.includes(role)
  }

  return {
    // 状态
    token,
    userInfo,

    // 计算属性
    isLoggedIn,
    username,
    realName,
    studentId,
    avatar,
    roles,
    permissions,

    // 方法
    login,
    logout,
    fetchUserInfo,
    updateProfile,
    changePassword,
    hasPermission,
    hasRole
  }
})
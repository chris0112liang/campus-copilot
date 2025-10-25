/**
 * 权限判断工具
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 提供权限和角色的判断逻辑,与后端RBAC权限体系对齐
 */

import { useUserStore } from '../stores/user'

/**
 * 检查是否有指定权限
 *
 * @param permission 权限标识,格式: "模块:功能:操作",例如 "system:user:add"
 * @returns 是否有权限
 * @example
 * hasPermission('system:user:add') // 检查是否有新增用户权限
 * hasPermission('edu:course:edit') // 检查是否有编辑课程权限
 */
export function hasPermission(permission: string): boolean {
  const userStore = useUserStore()

  // 超级管理员拥有所有权限
  if (userStore.isSuperAdmin) {
    return true
  }

  // 检查权限列表
  return userStore.permissions.includes(permission)
}

/**
 * 检查是否有任意一个权限(OR逻辑)
 *
 * @param permissions 权限标识数组
 * @returns 是否有任意权限
 * @example
 * hasAnyPermission(['system:user:add', 'system:user:edit']) // 有新增或编辑权限即返回true
 */
export function hasAnyPermission(permissions: string[]): boolean {
  const userStore = useUserStore()

  // 超级管理员拥有所有权限
  if (userStore.isSuperAdmin) {
    return true
  }

  // 检查是否有任意一个权限
  return permissions.some(permission => userStore.permissions.includes(permission))
}

/**
 * 检查是否有所有权限(AND逻辑)
 *
 * @param permissions 权限标识数组
 * @returns 是否有所有权限
 * @example
 * hasAllPermissions(['system:user:query', 'system:user:list']) // 必须同时拥有两个权限
 */
export function hasAllPermissions(permissions: string[]): boolean {
  const userStore = useUserStore()

  // 超级管理员拥有所有权限
  if (userStore.isSuperAdmin) {
    return true
  }

  // 检查是否有所有权限
  return permissions.every(permission => userStore.permissions.includes(permission))
}

/**
 * 检查是否有指定角色
 *
 * @param roleCode 角色编码,例如 "admin", "teacher", "student"
 * @returns 是否有该角色
 * @example
 * hasRole('admin') // 检查是否是管理员
 * hasRole('teacher') // 检查是否是教师
 */
export function hasRole(roleCode: string): boolean {
  const userStore = useUserStore()

  // 检查角色列表
  return userStore.roles.includes(roleCode)
}

/**
 * 检查是否有任意一个角色(OR逻辑)
 *
 * @param roleCodes 角色编码数组
 * @returns 是否有任意角色
 * @example
 * hasAnyRole(['admin', 'teacher']) // 是管理员或教师即返回true
 */
export function hasAnyRole(roleCodes: string[]): boolean {
  const userStore = useUserStore()

  // 检查是否有任意一个角色
  return roleCodes.some(roleCode => userStore.roles.includes(roleCode))
}

/**
 * 检查是否有所有角色(AND逻辑)
 *
 * @param roleCodes 角色编码数组
 * @returns 是否有所有角色
 * @example
 * hasAllRoles(['admin', 'teacher']) // 必须同时拥有两个角色
 */
export function hasAllRoles(roleCodes: string[]): boolean {
  const userStore = useUserStore()

  // 检查是否有所有角色
  return roleCodes.every(roleCode => userStore.roles.includes(roleCode))
}

/**
 * 检查是否是超级管理员
 *
 * @returns 是否是超级管理员
 */
export function isSuperAdmin(): boolean {
  const userStore = useUserStore()
  return userStore.isSuperAdmin
}

/**
 * 权限指令配置(用于Vue指令绑定)
 *
 * @example
 * // 在Vue组件中使用
 * <button v-permission="'system:user:add'">新增用户</button>
 * <button v-permission="['system:user:add', 'system:user:edit']">新增或编辑</button>
 */
export const permissionDirective = {
  mounted(el: HTMLElement, binding: any) {
    const { value } = binding

    if (!value) {
      return
    }

    let hasAuth = false

    if (Array.isArray(value)) {
      // 数组表示ANY逻辑,有任意一个权限即可
      hasAuth = hasAnyPermission(value)
    } else if (typeof value === 'string') {
      // 字符串表示单个权限
      hasAuth = hasPermission(value)
    }

    // 没有权限则移除DOM元素
    if (!hasAuth && el.parentNode) {
      el.parentNode.removeChild(el)
    }
  }
}

/**
 * 角色指令配置(用于Vue指令绑定)
 *
 * @example
 * // 在Vue组件中使用
 * <div v-role="'admin'">仅管理员可见</div>
 * <div v-role="['admin', 'teacher']">管理员或教师可见</div>
 */
export const roleDirective = {
  mounted(el: HTMLElement, binding: any) {
    const { value } = binding

    if (!value) {
      return
    }

    let hasAuth = false

    if (Array.isArray(value)) {
      // 数组表示ANY逻辑,有任意一个角色即可
      hasAuth = hasAnyRole(value)
    } else if (typeof value === 'string') {
      // 字符串表示单个角色
      hasAuth = hasRole(value)
    }

    // 没有角色权限则移除DOM元素
    if (!hasAuth && el.parentNode) {
      el.parentNode.removeChild(el)
    }
  }
}

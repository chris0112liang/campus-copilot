/**
 * 权限指令
 *
 * @author BaSui
 * @date 2025-10-11
 * @description v-permission 自定义指令，用于按钮和组件的权限控制
 */

import type { Directive, DirectiveBinding } from 'vue'
import { useUserStore } from '../stores/user'

/**
 * 权限指令类型
 * 支持字符串、字符串数组、权限配置对象
 */
export type PermissionValue = string | string[] | {
  permission: string | string[]
  mode?: 'some' | 'every' // some: 满足任一权限即可, every: 需要全部权限
}

/**
 * 检查是否有权限
 * @param value 权限值
 * @returns 是否有权限
 */
function hasPermission(value: PermissionValue): boolean {
  const userStore = useUserStore()

  // 如果用户未登录，没有任何权限
  if (!userStore.isLoggedIn || !userStore.userInfo) {
    return false
  }

  // 获取用户的权限列表
  const permissions = userStore.permissions || []

  // 如果用户是超级管理员（拥有 *:*:* 权限），拥有所有权限
  if (permissions.includes('*:*:*')) {
    return true
  }

  // 处理字符串类型
  if (typeof value === 'string') {
    return permissions.includes(value)
  }

  // 处理数组类型
  if (Array.isArray(value)) {
    // 默认使用 some 模式（满足任一权限即可）
    return value.some(permission => permissions.includes(permission))
  }

  // 处理对象类型
  if (typeof value === 'object' && value.permission) {
    const { permission, mode = 'some' } = value
    const permissionList = Array.isArray(permission) ? permission : [permission]

    if (mode === 'every') {
      // every 模式：需要拥有全部权限
      return permissionList.every(p => permissions.includes(p))
    } else {
      // some 模式：满足任一权限即可
      return permissionList.some(p => permissions.includes(p))
    }
  }

  return false
}

/**
 * v-permission 指令实现
 *
 * 用法示例：
 * 1. 单个权限：v-permission="'system:user:create'"
 * 2. 多个权限（或关系）：v-permission="['system:user:create', 'system:user:update']"
 * 3. 多个权限（且关系）：v-permission="{ permission: ['system:user:create', 'system:user:update'], mode: 'every' }"
 * 4. 动态权限：v-permission="dynamicPermission"
 */
export const permission: Directive = {
  // 元素挂载时
  mounted(el: HTMLElement, binding: DirectiveBinding<PermissionValue>) {
    const { value } = binding

    if (!value) {
      console.warn('[v-permission] 权限值不能为空')
      return
    }

    // 检查权限
    if (!hasPermission(value)) {
      // 没有权限，移除元素
      el.parentNode?.removeChild(el)
    }
  },

  // 组件更新时
  updated(el: HTMLElement, binding: DirectiveBinding<PermissionValue>) {
    const { value, oldValue } = binding

    // 如果权限值没有变化，不做处理
    if (value === oldValue) {
      return
    }

    if (!value) {
      console.warn('[v-permission] 权限值不能为空')
      return
    }

    // 重新检查权限
    const hasPerm = hasPermission(value)

    if (!hasPerm) {
      // 没有权限，隐藏元素（使用 display:none 而不是移除，因为元素可能已经在DOM中）
      el.style.display = 'none'
    } else {
      // 有权限，显示元素
      el.style.display = ''
    }
  }
}

/**
 * v-permission-disabled 指令实现
 *
 * 与 v-permission 不同，此指令不会移除元素，而是将元素设置为禁用状态
 * 适用于需要保留UI结构但禁用交互的场景
 *
 * 用法示例：
 * 1. 单个权限：v-permission-disabled="'system:user:delete'"
 * 2. 多个权限：v-permission-disabled="['system:user:delete', 'system:user:update']"
 */
export const permissionDisabled: Directive = {
  // 元素挂载时
  mounted(el: HTMLElement, binding: DirectiveBinding<PermissionValue>) {
    const { value } = binding

    if (!value) {
      console.warn('[v-permission-disabled] 权限值不能为空')
      return
    }

    // 检查权限
    if (!hasPermission(value)) {
      // 没有权限，禁用元素
      el.setAttribute('disabled', 'true')
      el.classList.add('is-disabled')

      // 如果是按钮元素，添加点击拦截
      if (el.tagName === 'BUTTON' || el.getAttribute('role') === 'button') {
        el.style.cursor = 'not-allowed'
        el.style.opacity = '0.6'

        // 阻止点击事件
        el.addEventListener('click', preventClick, true)
      }
    }
  },

  // 组件卸载时
  unmounted(el: HTMLElement) {
    // 移除点击事件监听
    el.removeEventListener('click', preventClick, true)
  }
}

/**
 * 阻止点击事件
 */
function preventClick(event: Event) {
  event.stopImmediatePropagation()
  event.preventDefault()
}

/**
 * 权限检查函数（供组件内使用）
 *
 * 用法示例：
 * import { checkPermission } from '@smart-campus/common'
 *
 * if (checkPermission('system:user:create')) {
 *   // 有权限，执行操作
 * }
 */
export function checkPermission(value: PermissionValue): boolean {
  return hasPermission(value)
}

/**
 * 批量权限检查（或关系）
 *
 * 用法示例：
 * if (checkPermissions(['system:user:create', 'system:user:update'])) {
 *   // 有任意一个权限，执行操作
 * }
 */
export function checkPermissions(permissions: string[]): boolean {
  return hasPermission(permissions)
}

/**
 * 批量权限检查（且关系）
 *
 * 用法示例：
 * if (checkAllPermissions(['system:user:create', 'system:user:update'])) {
 *   // 拥有全部权限，执行操作
 * }
 */
export function checkAllPermissions(permissions: string[]): boolean {
  return hasPermission({ permission: permissions, mode: 'every' })
}

/**
 * 导出所有指令
 */
export default {
  permission,
  permissionDisabled
}

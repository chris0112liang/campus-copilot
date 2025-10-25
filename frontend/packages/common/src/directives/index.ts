/**
 * 自定义指令统一导出
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 导出所有自定义指令
 */

import type { App } from 'vue'
import {
  permission,
  permissionDisabled,
  checkPermission,
  checkPermissions,
  checkAllPermissions
} from './permission'

// 导出权限指令和函数
export {
  permission,
  permissionDisabled,
  checkPermission,
  checkPermissions,
  checkAllPermissions
}

/**
 * 注册所有自定义指令
 *
 * @param app Vue应用实例
 */
export function setupDirectives(app: App) {
  // 注册权限指令
  app.directive('permission', permission)
  app.directive('permission-disabled', permissionDisabled)

  console.log('[Directives] 自定义指令注册完成')
}

export default setupDirectives

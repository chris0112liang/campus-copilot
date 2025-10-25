/**
 * 角色管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 角色增删改查、权限分配接口（基于后端RoleController）
 */

import { get, post, put, del } from '../request'
import type { Role } from '../../types'

/**
 * 分页查询角色列表
 *
 * @param params 查询参数
 * @returns 分页结果
 */
export function listRoles(params: {
  current?: number
  size?: number
  roleName?: string
  roleKey?: string
  status?: number
}): Promise<{
  records: Role[]
  total: number
  size: number
  current: number
  pages: number
}> {
  return get('/api/roles', params)
}

/**
 * 查询所有角色列表（用于下拉选择）
 *
 * @returns 角色列表
 */
export function getAllRoles(): Promise<Role[]> {
  return get<Role[]>('/api/roles/all')
}

/**
 * 根据ID查询角色详情
 *
 * @param id 角色ID
 * @returns 角色信息
 */
export function getRoleById(id: number): Promise<Role> {
  return get<Role>(`/api/roles/${id}`)
}

/**
 * 创建角色
 *
 * @param data 角色数据
 * @returns 创建结果
 */
export function createRole(data: Role): Promise<boolean> {
  return post<boolean>('/api/roles', data)
}

/**
 * 更新角色
 *
 * @param id 角色ID
 * @param data 角色数据
 * @returns 更新结果
 */
export function updateRole(id: number, data: Role): Promise<boolean> {
  return put<boolean>(`/api/roles/${id}`, data)
}

/**
 * 删除角色
 *
 * @param id 角色ID
 * @returns 删除结果
 */
export function deleteRole(id: number): Promise<boolean> {
  return del<boolean>(`/api/roles/${id}`)
}

/**
 * 批量删除角色
 *
 * @param ids 角色ID列表
 * @returns 删除结果
 */
export function batchDeleteRoles(ids: number[]): Promise<boolean> {
  return del<boolean>('/api/roles/batch', { data: ids })
}

/**
 * 为角色分配菜单权限
 *
 * @param roleId 角色ID
 * @param menuIds 菜单ID列表
 * @returns 分配结果
 */
export function assignMenusToRole(roleId: number, menuIds: number[]): Promise<boolean> {
  return put<boolean>(`/api/roles/${roleId}/menus`, menuIds)
}

/**
 * 查询角色拥有的菜单ID列表
 *
 * @param roleId 角色ID
 * @returns 菜单ID列表
 */
export function listMenuIdsByRoleId(roleId: number): Promise<number[]> {
  return get<number[]>(`/api/roles/${roleId}/menus`)
}

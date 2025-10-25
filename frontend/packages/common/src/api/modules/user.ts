/**
 * 用户管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用户增删改查、角色分配等接口
 */

import { get, post, put, del } from '../request'
import type { User, PageParams, PageResult } from '../../types'

/**
 * 分页查询用户列表
 *
 * @param params 分页参数
 * @returns 分页结果
 */
export function getUserList(params: PageParams & {
  /** 用户名（模糊查询） */
  username?: string
  /** 真实姓名（模糊查询） */
  realName?: string
  /** 状态：0禁用，1启用 */
  status?: 0 | 1
}): Promise<PageResult<User>> {
  return get<PageResult<User>>('/api/users', params)
}

/**
 * 根据ID查询用户详情
 *
 * @param id 用户ID
 * @returns 用户信息
 */
export function getUserById(id: number): Promise<User> {
  return get<User>(`/api/users/${id}`)
}

/**
 * 创建用户
 *
 * @param data 用户数据
 * @returns 创建结果
 */
export function createUser(data: Partial<User>): Promise<User> {
  return post<User>('/api/users', data)
}

/**
 * 更新用户信息
 *
 * @param id 用户ID
 * @param data 用户数据
 * @returns 更新结果
 */
export function updateUser(id: number, data: Partial<User>): Promise<User> {
  return put<User>(`/api/users/${id}`, data)
}

/**
 * 删除用户
 *
 * @param id 用户ID
 * @returns 删除结果
 */
export function deleteUser(id: number): Promise<void> {
  return del<void>(`/api/users/${id}`)
}

/**
 * 批量删除用户
 *
 * @param ids 用户ID列表
 * @returns 删除结果
 * @description 批量逻辑删除用户（与后端UserController对齐）
 */
export function batchDeleteUsers(ids: number[]): Promise<boolean> {
  return del<boolean>('/api/users/batch', { data: ids })
}

/**
 * 重置密码
 *
 * @param id 用户ID
 * @returns 重置结果
 * @description 管理员重置用户密码为默认密码（与后端UserController对齐）
 */
export function resetPassword(id: number): Promise<boolean> {
  return put<boolean>(`/api/users/${id}/reset-password`)
}

/**
 * 分配用户角色
 *
 * @param userId 用户ID
 * @param roleIds 角色ID列表
 * @returns 分配结果
 * @description 为用户分配角色（删除旧关联并插入新关联，与后端UserController对齐）
 */
export function assignUserRoles(userId: number, roleIds: number[]): Promise<boolean> {
  return put<boolean>(`/api/users/${userId}/roles`, roleIds)
}

/**
 * 修改密码
 *
 * @param userId 用户ID
 * @param data 密码数据
 * @returns 修改结果
 * @description 用户自己修改密码（需要验证旧密码，与后端UserController对齐）
 */
export function changePassword(userId: number, data: {
  oldPassword: string
  newPassword: string
}): Promise<boolean> {
  return put<boolean>(`/api/users/${userId}/password`, data)
}

/**
 * 修改用户状态
 *
 * @param id 用户ID
 * @param status 状态（0-禁用，1-启用）
 * @returns 修改结果
 * @description 启用或禁用用户（与后端UserController对齐）
 */
export function updateUserStatus(id: number, status: 0 | 1): Promise<boolean> {
  return put<boolean>(`/api/users/${id}/status`, { status })
}

/**
 * 搜索学生（考勤手动点名专用）
 * 艹，支持学号/姓名模糊查询 + 学生角色筛选
 *
 * @param params 查询参数
 * @returns 分页结果
 * @author BaSui
 * @date 2025-10-11
 * @description 对接后端 GET /api/users/search/students 接口，支持学号或姓名模糊查询，按角色筛选（如 ROLE_STUDENT）
 */
export function searchStudents(params: PageParams & {
  keyword?: string
  roleKey?: string
}): Promise<PageResult<User>> {
  return get<PageResult<User>>('/api/users/search/students', params)
}

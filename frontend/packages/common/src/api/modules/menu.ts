/**
 * 菜单管理API
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 菜单增删改查、树形结构接口（与后端MenuController完全对齐）
 */

import { get, post, put, del } from '../request'
import type { Menu, MenuTreeVO } from '../../types'

/**
 * 查询菜单树（完整树形结构）
 *
 * @param params 查询参数
 * @returns 菜单树列表
 */
export function listMenuTree(params?: {
  menuName?: string
  status?: number
}): Promise<Menu[]> {
  return get<Menu[]>('/api/menus/tree', params)
}

/**
 * 查询所有菜单列表（扁平结构）
 *
 * @returns 菜单列表
 */
export function listAllMenus(): Promise<Menu[]> {
  return get<Menu[]>('/api/menus')
}

/**
 * 根据用户ID查询用户菜单树（完整信息）
 *
 * @param userId 用户ID
 * @returns 用户菜单树
 */
export function listMenuTreeByUserId(userId: number): Promise<Menu[]> {
  return get<Menu[]>(`/api/menus/user/${userId}`)
}

/**
 * 根据用户ID查询用户路由菜单（前端路由格式）
 *
 * @description 返回前端路由格式的菜单树，用于动态路由生成
 * @param userId 用户ID
 * @returns 用户菜单树（前端路由格式）
 */
export function getMenuRoutesByUserId(userId: number): Promise<MenuTreeVO[]> {
  return get<MenuTreeVO[]>(`/api/menus/user/${userId}/routes`)
}

/**
 * 根据ID查询菜单详情
 *
 * @param id 菜单ID
 * @returns 菜单信息
 */
export function getMenuById(id: number): Promise<Menu> {
  return get<Menu>(`/api/menus/${id}`)
}

/**
 * 创建菜单
 *
 * @param data 菜单数据
 * @returns 创建结果
 */
export function createMenu(data: Menu): Promise<boolean> {
  return post<boolean>('/api/menus', data)
}

/**
 * 更新菜单
 *
 * @param id 菜单ID
 * @param data 菜单数据
 * @returns 更新结果
 */
export function updateMenu(id: number, data: Menu): Promise<boolean> {
  return put<boolean>(`/api/menus/${id}`, data)
}

/**
 * 删除菜单
 *
 * @param id 菜单ID
 * @returns 删除结果
 */
export function deleteMenu(id: number): Promise<boolean> {
  return del<boolean>(`/api/menus/${id}`)
}


/**
 * 查询用户菜单树(用于前端菜单渲染)
 *
 * @description 获取当前登录用户的菜单树,用于前端菜单store
 * @param userId 用户ID
 * @returns 用户菜单树
 */
export function getUserMenuTree(userId: number): Promise<Menu[]> {
  return listMenuTreeByUserId(userId)
}

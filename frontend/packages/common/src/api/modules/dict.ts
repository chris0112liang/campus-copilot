/**
 * 数据字典管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 数据字典分类和字典项管理接口（基于后端DictController）
 */

import { get, post, put, del } from '../request'
import type { DictType, DictItem } from '../../types'

// 类型别名，保持向后兼容
export type Dict = DictType

/**
 * 查询所有字典分类
 *
 * @returns 字典分类列表
 */
export function listDicts(): Promise<Dict[]> {
  return get<Dict[]>('/api/system/dict')
}

/**
 * 根据字典编码获取字典项（公开接口，前端调用）
 *
 * @param dictCode 字典编码
 * @returns 字典项列表
 */
export function getDictItems(dictCode: string): Promise<DictItem[]> {
  return get<DictItem[]>(`/api/system/dict/${dictCode}/items`)
}

/**
 * 根据字典ID查询字典详情
 *
 * @param dictId 字典ID
 * @returns 字典对象
 */
export function getDictById(dictId: number): Promise<Dict> {
  return get<Dict>(`/api/system/dict/${dictId}`)
}

/**
 * 创建字典分类
 *
 * @param data 字典对象
 * @returns 操作结果
 */
export function createDict(data: Dict): Promise<void> {
  return post<void>('/api/system/dict', data)
}

/**
 * 更新字典分类
 *
 * @param dictId 字典ID
 * @param data 字典对象
 * @returns 操作结果
 */
export function updateDict(dictId: number, data: Dict): Promise<void> {
  return put<void>(`/api/system/dict/${dictId}`, data)
}

/**
 * 删除字典分类（级联删除字典项）
 *
 * @param dictId 字典ID
 * @returns 操作结果
 */
export function deleteDict(dictId: number): Promise<void> {
  return del<void>(`/api/system/dict/${dictId}`)
}

/**
 * 刷新字典缓存
 *
 * @param dictCode 字典编码
 * @returns 操作结果
 */
export function refreshCache(dictCode: string): Promise<void> {
  return post<void>(`/api/system/dict/${dictCode}/refresh`)
}
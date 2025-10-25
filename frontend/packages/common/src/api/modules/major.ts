/**
 * 专业管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 专业信息增删改查等接口
 */

import { get, post, put, del } from '../request'
import type { PageParams, PageResult } from '../../types'

/**
 * 专业信息
 */
export interface Major {
  /** 专业ID */
  id: number
  /** 专业名称 */
  majorName: string
  /** 专业代码 */
  majorCode?: string
  /** 专业类别 */
  category?: string
  /** 学制（年） */
  duration?: number
  /** 学位类型：1学士，2硕士，3博士 */
  degreeType?: 1 | 2 | 3
  /** 所属院系 */
  department?: string
  /** 专业简介 */
  description?: string
  /** 状态：0禁用，1启用 */
  status: 0 | 1
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 分页查询专业列表
 *
 * @param params 分页参数
 * @returns 分页结果
 */
export function getMajorList(params: PageParams & {
  majorName?: string
  status?: 0 | 1
}): Promise<PageResult<Major>> {
  return get<PageResult<Major>>('/api/education/majors', params)
}

/**
 * 查询所有专业列表（不分页）
 *
 * @returns 专业列表
 */
export function getAllMajors(): Promise<Major[]> {
  return get<Major[]>('/api/education/majors/all')
}

/**
 * 根据ID查询专业详情
 *
 * @param id 专业ID
 * @returns 专业信息
 */
export function getMajorById(id: number): Promise<Major> {
  return get<Major>(`/api/education/majors/${id}`)
}

/**
 * 创建专业
 *
 * @param data 专业数据
 * @returns 创建结果
 */
export function createMajor(data: Partial<Major>): Promise<void> {
  return post<void>('/api/education/majors', data)
}

/**
 * 更新专业信息
 *
 * @param id 专业ID
 * @param data 专业数据
 * @returns 更新结果
 */
export function updateMajor(id: number, data: Partial<Major>): Promise<void> {
  return put<void>(`/api/education/majors/${id}`, data)
}

/**
 * 删除专业
 *
 * @param id 专业ID
 * @returns 删除结果
 */
export function deleteMajor(id: number): Promise<void> {
  return del<void>(`/api/education/majors/${id}`)
}

/**
 * 批量删除专业
 *
 * @param ids 专业ID数组
 * @returns 删除结果
 */
export function batchDeleteMajors(ids: number[]): Promise<void> {
  return del<void>('/api/education/majors/batch', { ids })
}

/**
 * 修改专业状态
 *
 * @param id 专业ID
 * @param status 状态：0禁用，1启用
 * @returns 修改结果
 */
export function updateMajorStatus(id: number, status: 0 | 1): Promise<void> {
  return put<void>(`/api/education/majors/${id}/status`, null, { params: { status } })
}

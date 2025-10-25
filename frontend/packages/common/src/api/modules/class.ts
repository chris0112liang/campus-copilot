/**
 * 班级管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 班级信息增删改查等接口
 */

import { get, post, put, del } from '../request'
import type { PageParams, PageResult } from '../../types'

/**
 * 班级信息
 */
export interface SchoolClass {
  /** 班级ID */
  id: number
  /** 班级名称 */
  className: string
  /** 班级代码 */
  classCode?: string
  /** 专业ID */
  majorId?: number
  /** 专业名称 */
  majorName?: string
  /** 年级 */
  grade?: string
  /** 班主任ID */
  advisorId?: number
  /** 班主任姓名 */
  advisorName?: string
  /** 班级人数 */
  studentCount?: number
  /** 教室 */
  classroom?: string
  /** 状态：0禁用，1启用 */
  status: 0 | 1
  /** 备注 */
  remark?: string
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 分页查询班级列表
 *
 * @param params 分页参数
 * @returns 分页结果
 */
export function getClassList(params: PageParams & {
  className?: string
  majorId?: number
  grade?: string
  status?: 0 | 1
}): Promise<PageResult<SchoolClass>> {
  return get<PageResult<SchoolClass>>('/api/education/classes', params)
}

/**
 * 查询所有班级列表（不分页）
 *
 * @returns 班级列表
 */
export function getAllClasses(): Promise<SchoolClass[]> {
  return get<SchoolClass[]>('/api/education/classes/all')
}

/**
 * 根据ID查询班级详情
 *
 * @param id 班级ID
 * @returns 班级信息
 */
export function getClassById(id: number): Promise<SchoolClass> {
  return get<SchoolClass>(`/api/education/classes/${id}`)
}

/**
 * 创建班级
 *
 * @param data 班级数据
 * @returns 创建结果
 */
export function createClass(data: Partial<SchoolClass>): Promise<void> {
  return post<void>('/api/education/classes', data)
}

/**
 * 更新班级信息
 *
 * @param id 班级ID
 * @param data 班级数据
 * @returns 更新结果
 */
export function updateClass(id: number, data: Partial<SchoolClass>): Promise<void> {
  return put<void>(`/api/education/classes/${id}`, data)
}

/**
 * 删除班级
 *
 * @param id 班级ID
 * @returns 删除结果
 */
export function deleteClass(id: number): Promise<void> {
  return del<void>(`/api/education/classes/${id}`)
}

/**
 * 批量删除班级
 *
 * @param ids 班级ID数组
 * @returns 删除结果
 */
export function batchDeleteClasses(ids: number[]): Promise<void> {
  return del<void>('/api/education/classes/batch', { ids })
}

/**
 * 修改班级状态
 *
 * @param id 班级ID
 * @param status 状态：0禁用，1启用
 * @returns 修改结果
 */
export function updateClassStatus(id: number, status: 0 | 1): Promise<void> {
  return put<void>(`/api/education/classes/${id}/status`, null, { params: { status } })
}

/**
 * 查询专业的班级列表
 *
 * @param majorId 专业ID
 * @returns 班级列表
 */
export function getClassesByMajor(majorId: number): Promise<SchoolClass[]> {
  return get<SchoolClass[]>(`/api/education/classes/major/${majorId}`)
}

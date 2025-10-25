/**
 * 考试管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 考试安排增删改查等接口
 */

import { get, post, put, del } from '../request'
import type { PageParams, PageResult } from '../../types'

/**
 * 考试信息
 */
export interface Exam {
  /** 考试ID */
  id: number
  /** 考试名称 */
  examName: string
  /** 课程ID */
  courseId: number
  /** 课程名称 */
  courseName?: string
  /** 考试类型：1期中考试，2期末考试，3随堂测验，4补考 */
  examType: 1 | 2 | 3 | 4
  /** 考试时间 */
  examTime: string
  /** 考试时长（分钟） */
  duration: number
  /** 考场 */
  location?: string
  /** 总分 */
  totalScore?: number
  /** 及格分数 */
  passingScore?: number
  /** 考试说明 */
  description?: string
  /** 状态：0未开始，1进行中，2已结束 */
  status: 0 | 1 | 2
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 分页查询考试列表
 *
 * @param params 分页参数
 * @returns 分页结果
 */
export function getExamList(params: PageParams & {
  examName?: string
  courseId?: number
  examType?: 1 | 2 | 3 | 4
  status?: 0 | 1 | 2
}): Promise<PageResult<Exam>> {
  return get<PageResult<Exam>>('/api/edu/exams/page', params)
}

/**
 * 根据ID查询考试详情
 *
 * @param id 考试ID
 * @returns 考试信息
 */
export function getExamById(id: number): Promise<Exam> {
  return get<Exam>(`/api/edu/exams/${id}`)
}

/**
 * 创建考试安排
 *
 * @param data 考试数据
 * @returns 创建的考试ID
 */
export function createExam(data: Partial<Exam>): Promise<number> {
  return post<number>('/api/edu/exams', data)
}

/**
 * 更新考试安排
 *
 * @param data 考试数据（包含id）
 * @returns 更新结果
 */
export function updateExam(data: Partial<Exam>): Promise<void> {
  return put<void>('/api/edu/exams', data)
}

/**
 * 删除考试安排
 *
 * @param id 考试ID
 * @returns 删除结果
 */
export function deleteExam(id: number): Promise<void> {
  return del<void>(`/api/edu/exams/${id}`)
}

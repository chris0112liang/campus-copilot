/**
 * 成绩管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 成绩录入、发布、查询、统计等接口封装
 */

import { get, post } from '../request'
import type { PageResult } from '../../types'

/**
 * 成绩VO
 */
export interface ScoreVO {
  id: number
  courseId: number
  courseName: string
  courseCode: string
  teacherName: string
  credit: number
  studentId: number
  studentName: string
  studentNo: string
  usualScore?: number // 平时成绩
  examScore?: number // 考试成绩
  totalScore?: number // 总成绩
  grade?: string // 等级（A/B/C/D/F）
  status: number // 0-未发布，1-已发布
  publishTime?: string
  remark?: string
  createTime: string
  updateTime: string
}

/**
 * 成绩录入DTO
 */
export interface ScoreDTO {
  courseId: number
  studentId: number
  usualScore?: number
  examScore?: number
  totalScore?: number
  grade?: string
  remark?: string
}

/**
 * 成绩发布DTO
 */
export interface PublishScoreDTO {
  courseId: number
  studentIds?: number[] // 可选，不传则发布该课程所有成绩
}

/**
 * 成绩统计DTO
 */
export interface ScoreStatisticsDTO {
  courseId: number
  courseName: string
  totalCount: number // 总人数
  publishedCount: number // 已发布人数
  averageScore: number // 平均分
  maxScore: number // 最高分
  minScore: number // 最低分
  passRate: number // 及格率（%）
  excellentRate: number // 优秀率（%）
  distribution: {
    // 分数分布
    range: string // 如"90-100"
    count: number
    percentage: number
  }[]
}

/**
 * 批量录入成绩
 *
 * @param scores 成绩列表
 * @returns Promise<void>
 */
export function batchSaveScores(scores: ScoreDTO[]): Promise<void> {
  return post<void>('/api/edu/scores/batch', scores)
}

/**
 * 发布成绩
 *
 * @param data 发布数据
 * @returns Promise<void>
 */
export function publishScores(data: PublishScoreDTO): Promise<void> {
  return post<void>('/api/edu/scores/publish', data)
}

/**
 * 查询我的成绩（学生）
 *
 * @param params 分页参数
 * @returns 成绩列表
 */
export function getMyScores(params: {
  current: number
  size: number
  semester?: string
}): Promise<PageResult<ScoreVO>> {
  return get<PageResult<ScoreVO>>('/api/edu/scores/my', params)
}

/**
 * 分页查询成绩（管理员/教师）
 *
 * @param params 查询参数
 * @returns 成绩列表
 */
export function pageScores(params: {
  current: number
  size: number
  courseId?: number
  studentId?: number
  status?: number
  semester?: string
}): Promise<PageResult<ScoreVO>> {
  return get<PageResult<ScoreVO>>('/api/edu/scores/page', params)
}

/**
 * 课程成绩统计
 *
 * @param courseId 课程ID
 * @returns 统计数据
 */
export function getCourseStatistics(
  courseId: number
): Promise<ScoreStatisticsDTO> {
  return get<ScoreStatisticsDTO>(`/api/edu/scores/statistics/course/${courseId}`)
}

/**
 * 学期成绩统计
 *
 * @param semester 学期（如"2025-1"）
 * @returns 统计数据列表
 */
export function getSemesterStatistics(
  semester: string
): Promise<ScoreStatisticsDTO[]> {
  return get<ScoreStatisticsDTO[]>(`/api/edu/scores/statistics/semester/${semester}`)
}

/**
 * 获取学期汇总
 */
export function getSemesterSummary(): Promise<any[]> {
  return get<any[]>('/api/edu/scores/semester-summary')
}

/**
 * 获取成绩统计数据
 */
export function getScoreStats(): Promise<any> {
  return get<any>('/api/edu/scores/stats')
}

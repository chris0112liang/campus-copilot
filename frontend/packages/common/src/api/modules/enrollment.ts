/**
 * 选课管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 学生选课、退课、选课审批等接口封装
 */

import { get, post } from '../request'
import type { PageResult } from '../../types'

/**
 * 选课记录VO
 */
export interface EnrollmentVO {
  id: number
  courseId: number
  courseName: string
  courseCode: string
  teacherName: string
  credit: number
  studentId: number
  studentName: string
  studentNo: string
  status: number // 0-待审批，1-已选课，2-已退课
  enrollTime: string
  approveTime?: string
  approveBy?: number
  approveByName?: string
  remark?: string
  createTime: string
  updateTime: string
}

/**
 * 选课请求DTO
 */
export interface EnrollDTO {
  courseId: number
  remark?: string
}

/**
 * 退课请求DTO
 */
export interface WithdrawDTO {
  enrollmentId: number
  reason?: string
}

/**
 * 审批选课DTO
 */
export interface ApproveDTO {
  enrollmentIds: number[]
  approved: boolean
  remark?: string
}

/**
 * 学生选课
 *
 * @param data 选课数据
 * @returns Promise<void>
 */
export function enroll(data: EnrollDTO): Promise<void> {
  return post<void>('/api/edu/enrollments/enroll', data)
}

/**
 * 学生退课
 *
 * @param data 退课数据
 * @returns Promise<void>
 */
export function withdraw(data: WithdrawDTO): Promise<void> {
  return post<void>('/api/edu/enrollments/withdraw', data)
}

/**
 * 教务审核选课
 *
 * @param data 审批数据
 * @returns Promise<void>
 */
export function approve(data: ApproveDTO): Promise<void> {
  return post<void>('/api/edu/enrollments/approve', data)
}

/**
 * 查询我的选课
 *
 * @param params 分页参数
 * @returns 选课记录列表
 */
export function getMyEnrollments(params: {
  current: number
  size: number
}): Promise<PageResult<EnrollmentVO>> {
  return get<PageResult<EnrollmentVO>>('/api/edu/enrollments/my', params)
}

/**
 * 分页查询选课记录（管理员/教师）
 *
 * @param params 分页参数
 * @returns 选课记录列表
 */
export function pageEnrollments(params: {
  current: number
  size: number
  courseId?: number
  studentId?: number
  status?: number
}): Promise<PageResult<EnrollmentVO>> {
  return get<PageResult<EnrollmentVO>>('/api/edu/enrollments/page', params)
}

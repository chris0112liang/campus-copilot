/**
 * 考勤管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 考勤打卡、请假管理、签到码等接口封装
 */

import { get, post, put, del } from '../request'
import type { PageResult } from '../../types'

// ==================== 考勤管理 ====================

export interface Attendance {
  id: number
  studentId: number
  studentName: string
  studentNo?: string
  courseId: number
  courseName?: string
  teacherId?: number
  attendanceDate: string
  checkInTime?: string
  checkInLocation?: string
  signCode?: string
  attendanceStatus: string // PRESENT/LATE/EARLY_LEAVE/ABSENT/LEAVE
  checkInMethod?: string // SIGN_CODE/GPS/FACE/MANUAL
  lateMinutes?: number
  isWarned?: boolean
  remark?: string
  createTime?: string
  updateTime?: string
}

/**
 * 艹，分页查询考勤记录（教师端）
 */
export function pageAttendances(params: {
  pageNum: number
  pageSize: number
  studentId?: number
  courseId?: number
  attendanceStatus?: string
  startDate?: string
  endDate?: string
}): Promise<PageResult<Attendance>> {
  return get<PageResult<Attendance>>('/api/attendance/page', params)
}

/**
 * 艹，学生签到（需要签到码）
 */
export function checkIn(data: {
  courseId: number
  signCode: string
  location?: string
}): Promise<void> {
  return post<void>('/api/attendance/check-in', data)
}

/**
 * 艹，查询我的考勤记录（学生端）
 */
export function getMyAttendance(params: {
  pageNum: number
  pageSize: number
  courseId?: number
  startDate?: string
  endDate?: string
}): Promise<PageResult<Attendance>> {
  return get<PageResult<Attendance>>('/api/attendance/my', params)
}

/**
 * 艹，教师手动录入考勤（使用query params）
 */
export function manualRecord(params: {
  courseId: number
  studentId: number
  attendanceDate: string
  status: string
  remark?: string
}): Promise<void> {
  return post<void>('/api/attendance/manual', null, { params })
}

/**
 * 艹，更新考勤记录状态（使用query params）
 */
export function updateAttendanceStatus(id: number, params: {
  status: string
  remark?: string
}): Promise<void> {
  return put<void>(`/api/attendance/${id}`, null, { params })
}

/**
 * 艹，删除考勤记录
 */
export function deleteAttendance(id: number): Promise<void> {
  return del<void>(`/api/attendance/${id}`)
}

/**
 * 艹，查询考勤统计（出勤率、迟到率、旷课率）
 */
export interface AttendanceStatistics {
  total: number
  present: number
  late: number
  earlyLeave: number
  absent: number
  leave: number
  attendanceRate: number
  lateRate: number
  absentRate: number
}

export function getAttendanceStatistics(params: {
  studentId?: number
  courseId?: number
  startDate?: string
  endDate?: string
}): Promise<AttendanceStatistics> {
  return get<AttendanceStatistics>('/api/attendance/statistics', params)
}

// ==================== 请假管理 ====================

export interface LeaveRequest {
  id: number
  studentId: number
  studentName: string
  studentNo: string
  leaveType: string // SICK/PERSONAL/OFFICIAL/OTHER
  startTime: string
  endTime: string
  duration: number // 请假时长（小时）
  reason: string
  proof?: string // 证明材料（文件URL）
  status: number // 1-待审核 2-已批准 3-已拒绝
  approveBy?: number
  approveByName?: string
  approveTime?: string
  approveRemark?: string
  createTime: string
  updateTime: string
}

export function pageLeaveRequests(params: {
  current: number
  size: number
  studentId?: number
  leaveType?: string
  status?: number
}): Promise<PageResult<LeaveRequest>> {
  return get<PageResult<LeaveRequest>>('/api/leave/page', params)
}

export function submitLeaveRequest(data: Partial<LeaveRequest>): Promise<void> {
  return post<void>('/api/leave', data)
}

export function approveLeaveRequest(id: number, approved: boolean, remark?: string): Promise<void> {
  return post<void>(`/api/leave/${id}/approve`, { approved, remark })
}

export function cancelLeaveRequest(id: number): Promise<void> {
  return post<void>(`/api/leave/${id}/cancel`)
}

export function getMyLeaveRequests(params: {
  current: number
  size: number
  status?: number
}): Promise<PageResult<LeaveRequest>> {
  return get<PageResult<LeaveRequest>>('/api/leave/my', params)
}

// ==================== 签到码管理 ====================

export interface SignCode {
  id: number
  courseId: number
  courseName: string
  code: string
  validMinutes: number
  startTime: string
  endTime: string
  location?: string
  status: number // 1-有效 2-已过期
  createBy: number
  createByName: string
  createTime: string
}

export function generateSignCode(data: {
  courseId: number
  validMinutes: number
  location?: string
}): Promise<SignCode> {
  return post<SignCode>('/api/sign-code/generate', data)
}

export function verifySignCode(code: string): Promise<{
  valid: boolean
  courseId?: number
  courseName?: string
}> {
  return post('/api/sign-code/verify', { code })
}

// ==================== 学生端扩展API ====================

/**
 * 获取当前正在进行的课程（用于签到）
 */
export function getCurrentCourse(): Promise<{
  courseId?: number
  courseName?: string
  teacherName?: string
  classroom?: string
  startTime?: string
  endTime?: string
  signCode?: string
}> {
  return get('/api/attendance/current-course')
}

/**
 * 获取今日签到记录
 */
export function getTodayRecords(): Promise<Attendance[]> {
  return get<Attendance[]>('/api/attendance/today-records')
}

/**
 * 获取缺勤课程列表
 */
export function getMissedCourses(): Promise<{
  courseId: number
  courseName: string
  missedCount: number
  warningLevel: string
}[]> {
  return get('/api/attendance/missed-courses')
}

/**
 * 获取月度统计数据
 */
export function getMonthStats(): Promise<{
  totalDays: number
  shouldAttend: number
  actualAttend: number
  lateCount: number
  absentCount: number
  leaveCount: number
  attendanceRate: number
}> {
  return get('/api/attendance/month-stats')
}

/**
 * 教室与排课管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 教室管理、教室预订、排课管理等接口封装
 */

import { get, post, put, del } from '../request'
import type { PageResult } from '../../types'

// ==================== 教室管理 ====================

export interface Classroom {
  id: number
  classroomNo: string // 教室编号
  classroomName: string
  buildingName: string
  floor: number
  capacity: number
  type: number // 1-普通教室，2-多媒体教室，3-实验室，4-阶梯教室
  facilities?: string // 设施设备（JSON数组）
  status: number // 0-停用，1-正常，2-维修中
  usageRate?: number // 使用率(%)
  remark?: string
  createTime: string
  updateTime: string
}

export interface ClassroomDTO {
  classroomNo: string
  classroomName: string
  buildingName: string
  floor: number
  capacity: number
  type: number
  facilities?: string
  status?: number
  remark?: string
}

export interface ClassroomQueryDTO {
  current: number
  size: number
  buildingName?: string
  floor?: number
  type?: number
  status?: number
  keyword?: string
}

export function pageClassrooms(params: ClassroomQueryDTO): Promise<PageResult<Classroom>> {
  return get<PageResult<Classroom>>('/api/classrooms/page', params)
}

export function getClassroomById(id: number): Promise<Classroom> {
  return get<Classroom>(`/api/classrooms/${id}`)
}

export function createClassroom(data: ClassroomDTO): Promise<Classroom> {
  return post<Classroom>('/api/classrooms', data)
}

export function updateClassroom(id: number, data: Partial<ClassroomDTO>): Promise<Classroom> {
  return put<Classroom>(`/api/classrooms/${id}`, data)
}

export function deleteClassroom(id: number): Promise<void> {
  return del<void>(`/api/classrooms/${id}`)
}

export function batchDeleteClassrooms(classroomIds: number[]): Promise<void> {
  return del<void>('/api/classrooms/batch', classroomIds)
}

export function getAvailableClassrooms(params: {
  startTime: string
  endTime: string
  capacity?: number
  type?: number
}): Promise<Classroom[]> {
  return get<Classroom[]>('/api/classrooms/available', params)
}

export function getFreeClassrooms(params: {
  weekDay: number
  startTime: string
  endTime: string
}): Promise<Classroom[]> {
  return get<Classroom[]>('/api/classrooms/free', params)
}

export function getClassroomUtilization(classroomId: number, params: {
  startDate: string
  endDate: string
}): Promise<{
  classroomId: number
  classroomName: string
  totalHours: number
  usedHours: number
  utilizationRate: number
}> {
  return get('/api/classrooms/utilization', { classroomId, ...params })
}

export function countClassroomsByBuilding(): Promise<Record<string, number>> {
  return get<Record<string, number>>('/api/classrooms/count/building')
}

export function countClassroomsByType(): Promise<Record<string, number>> {
  return get<Record<string, number>>('/api/classrooms/count/type')
}

export function updateClassroomUsageRate(classroomId: number): Promise<void> {
  return post<void>(`/api/classrooms/${classroomId}/usage-rate`)
}

export function batchUpdateUsageRates(): Promise<void> {
  return post<void>('/api/classrooms/usage-rate/batch')
}

// ==================== 教室预订管理 ====================

export interface ClassroomReservation {
  id: number
  classroomId: number
  classroomName?: string
  applicantId: number
  applicantName?: string
  purpose: string // 预订用途
  startTime: string
  endTime: string
  status: number // 0-待审批，1-已通过，2-已拒绝，3-已取消，4-已完成
  approveBy?: number
  approveName?: string
  approveTime?: string
  approveRemark?: string
  createTime: string
  updateTime: string
}

export interface ReservationCreateDTO {
  classroomId: number
  purpose: string
  startTime: string
  endTime: string
  remark?: string
}

export interface ReservationQueryDTO {
  current: number
  size: number
  classroomId?: number
  applicantId?: number
  status?: number
  startDate?: string
  endDate?: string
}

export function createReservation(data: ReservationCreateDTO): Promise<ClassroomReservation> {
  return post<ClassroomReservation>('/api/classroom-reservations', data)
}

export function cancelReservation(id: number): Promise<void> {
  return post<void>(`/api/classroom-reservations/${id}/cancel`)
}

export function approveReservation(id: number, data: {
  approved: boolean
  remark?: string
}): Promise<void> {
  return post<void>(`/api/classroom-reservations/${id}/approve`, data)
}

export function completeReservation(id: number): Promise<void> {
  return post<void>(`/api/classroom-reservations/${id}/complete`)
}

export function pageReservations(params: ReservationQueryDTO): Promise<PageResult<ClassroomReservation>> {
  return get<PageResult<ClassroomReservation>>('/api/classroom-reservations/page', params)
}

export function getReservationById(id: number): Promise<ClassroomReservation> {
  return get<ClassroomReservation>(`/api/classroom-reservations/${id}`)
}

export function getMyReservations(params: {
  current: number
  size: number
  status?: number
}): Promise<PageResult<ClassroomReservation>> {
  return get<PageResult<ClassroomReservation>>('/api/classroom-reservations/my', params)
}

export function getPendingReservations(): Promise<ClassroomReservation[]> {
  return get<ClassroomReservation[]>('/api/classroom-reservations/pending')
}

export function checkReservationConflict(data: {
  classroomId: number
  startTime: string
  endTime: string
  excludeId?: number
}): Promise<boolean> {
  return post<boolean>('/api/classroom-reservations/check-conflict', data)
}

export function getReservedPeriods(params: {
  classroomId: number
  date: string
}): Promise<Array<{ startTime: string; endTime: string; purpose: string }>> {
  return get('/api/classroom-reservations/reserved-periods', params)
}

export function deleteReservation(id: number): Promise<void> {
  return del<void>(`/api/classroom-reservations/${id}`)
}

// ==================== 排课管理 ====================

export interface CourseSchedule {
  id: number
  courseId: number
  courseName?: string
  classroomId: number
  classroomName?: string
  weekDay: number // 星期几（1-7）
  startWeek: number // 开始周次
  endWeek: number // 结束周次
  startTime: string // 开始时间（如：08:00）
  endTime: string // 结束时间（如：09:40）
  semester: string // 学期（如：2025-1）
  createTime: string
  updateTime: string
}

export interface CourseScheduleDTO {
  courseId: number
  classroomId: number
  weekDay: number
  startWeek: number
  endWeek: number
  startTime: string
  endTime: string
  semester: string
}

export function getSchedulesByCourseId(courseId: number): Promise<CourseSchedule[]> {
  return get<CourseSchedule[]>(`/api/schedules/course/${courseId}`)
}

export function createSchedule(data: CourseScheduleDTO): Promise<CourseSchedule> {
  return post<CourseSchedule>('/api/schedules', data)
}

export function updateSchedule(id: number, data: Partial<CourseScheduleDTO>): Promise<CourseSchedule> {
  return put<CourseSchedule>(`/api/schedules/${id}`, data)
}

export function deleteSchedule(id: number): Promise<void> {
  return del<void>(`/api/schedules/${id}`)
}

export function batchDeleteSchedules(scheduleIds: number[]): Promise<void> {
  return del<void>('/api/schedules/batch', scheduleIds)
}

export interface ScheduleConflict {
  hasConflict: boolean
  conflictMessages: string[]
}

export function checkScheduleConflict(data: CourseScheduleDTO): Promise<ScheduleConflict> {
  return post<ScheduleConflict>('/api/schedules/check-conflict', data)
}

export interface ScheduleRecommendation {
  classroom: {
    id: number
    classroomNo: string
    classroomName: string
    buildingName: string
    capacity: number
    type: number
  }
  weekDay: number
  startWeek: number
  endWeek: number
  startTime: string
  endTime: string
  score: number // 推荐评分
  reason: string // 推荐原因
}

export function recommendSchedules(params: {
  courseId: number
  semester: string
}): Promise<ScheduleRecommendation[]> {
  return get<ScheduleRecommendation[]>('/api/schedules/recommend', params)
}

export function autoSchedule(params: {
  courseId: number
  semester: string
}): Promise<CourseSchedule> {
  return post<CourseSchedule>('/api/schedules/auto-schedule', null, { params })
}

export interface BatchScheduleResult {
  totalCount: number
  successCount: number
  failCount: number
  failedCourses: string
}

export function batchAutoSchedule(data: {
  courseIds: number[]
  semester: string
}): Promise<BatchScheduleResult> {
  return post<BatchScheduleResult>(`/api/schedules/auto-schedule/batch?semester=${data.semester}`, data.courseIds)
}

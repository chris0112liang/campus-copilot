/**
 * 教务管理扩展API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 学业预警、学分统计、学生档案等高级功能接口封装
 */

import { get, post, put, del } from '../request'
import type { PageResult } from '../../types'

// ==================== 学业预警管理 ====================

export interface StudentWarning {
  id: number
  studentId: number
  studentName: string
  studentNo: string
  warningType: number // 1-学分，2-GPA，3-挂科，4-考勤，5-毕业
  warningLevel: number // 1-黄色，2-橙色，3-红色
  warningReason: string
  status: number // 0-待处理，1-处理中，2-已处理，3-已解除
  createTime: string
  updateTime: string
}

export interface WarningHandle {
  warningId: number
  handleMethod: string
  handleResult?: string
  remark?: string
}

export interface WarningStatistics {
  totalCount: number
  unhandledCount: number
  handlingCount: number
  handledCount: number
  resolvedCount: number
  warningTypeDistribution: Record<string, number>
  warningLevelDistribution: Record<string, number>
}

export function getMyWarnings(): Promise<StudentWarning[]> {
  return get<StudentWarning[]>('/api/warnings/my')
}

export function getMyUnhandledWarnings(): Promise<StudentWarning[]> {
  return get<StudentWarning[]>('/api/warnings/my/unhandled')
}

export function getStudentWarnings(studentId: number): Promise<StudentWarning[]> {
  return get<StudentWarning[]>(`/api/warnings/student/${studentId}`)
}

export function detectStudentWarnings(studentId: number): Promise<StudentWarning[]> {
  return post<StudentWarning[]>(`/api/warnings/detect/${studentId}`)
}

export function detectAllWarnings(): Promise<void> {
  return post<void>('/api/warnings/detect/all')
}

export function handleWarning(warningId: number, data: Partial<WarningHandle>): Promise<WarningHandle> {
  return post<WarningHandle>(`/api/warnings/${warningId}/handle`, data)
}

export function resolveWarning(warningId: number): Promise<void> {
  return post<void>(`/api/warnings/${warningId}/resolve`)
}

export function getWarningStatistics(): Promise<WarningStatistics> {
  return get<WarningStatistics>('/api/warnings/statistics')
}

export function countWarnings(params: {
  warningType?: number
  warningLevel?: number
  status?: number
}): Promise<number> {
  return get<number>('/api/warnings/count', params)
}

// ==================== 学分统计管理 ====================

export interface StudentCredits {
  studentId: number
  studentName: string
  studentNo: string
  semester: string
  requiredCredits: number // 必修学分
  electiveCredits: number // 选修学分
  totalCredits: number // 总学分
  gpa: number // 平均绩点
  majorRank?: number // 专业排名
  classRank?: number // 班级排名
}

export interface CreditProgress {
  totalRequired: number // 总需学分
  totalCompleted: number // 已完成学分
  completionRate: number // 完成率(%)
  requiredCourseProgress: {
    required: number
    completed: number
  }
  electiveCourseProgress: {
    required: number
    completed: number
  }
}

export interface GraduationAudit {
  id: number
  studentId: number
  studentName: string
  studentNo: string
  auditTime: string
  totalCredits: number
  requiredCredits: number
  electiveCredits: number
  gpa: number
  passed: boolean // 是否通过毕业审核
  failureReasons?: string[] // 未通过原因
  remark?: string
}

export function getMyCredits(semester: string): Promise<StudentCredits> {
  return get<StudentCredits>('/api/credits/my', { semester })
}

export function getCreditProgress(semester: string): Promise<CreditProgress> {
  return get<CreditProgress>('/api/credits/progress', { semester })
}

export function getStudentCredits(studentId: number, semester: string): Promise<StudentCredits> {
  return get<StudentCredits>(`/api/credits/student/${studentId}`, { semester })
}

export function getGPA(studentId: number, semester: string): Promise<number> {
  return get<number>('/api/credits/gpa', { studentId, semester })
}

export function getMajorRank(studentId: number, semester: string): Promise<number> {
  return get<number>('/api/credits/rank/major', { studentId, semester })
}

export function getClassRank(studentId: number, semester: string): Promise<number> {
  return get<number>('/api/credits/rank/class', { studentId, semester })
}

export function auditGraduation(studentId: number): Promise<GraduationAudit> {
  return post<GraduationAudit>(`/api/credits/graduation/audit/${studentId}`)
}

export function getMyAuditReport(): Promise<GraduationAudit> {
  return get<GraduationAudit>('/api/credits/graduation/report')
}

export function getAuditReport(studentId: number): Promise<GraduationAudit> {
  return get<GraduationAudit>(`/api/credits/graduation/report/${studentId}`)
}

export function getAuditHistory(studentId: number): Promise<GraduationAudit[]> {
  return get<GraduationAudit[]>(`/api/credits/graduation/history/${studentId}`)
}

// ==================== 学生档案管理 ====================

export interface StudentProfile {
  id: number
  studentId: number
  studentNo: string
  studentName: string
  gender: string
  birthDate: string
  idCard: string
  phone: string
  email?: string
  majorId: number
  majorName: string
  classId: number
  className: string
  grade: number
  enrollmentDate: string
  status: number // 1-在读，2-休学，3-退学，4-毕业
  homeAddress?: string
  emergencyContact?: string
  emergencyPhone?: string
  remark?: string
  createTime: string
  updateTime: string
}

export interface StudentProfileDTO {
  studentNo: string
  studentName: string
  gender: string
  birthDate: string
  idCard: string
  phone: string
  email?: string
  majorId: number
  classId: number
  grade: number
  enrollmentDate: string
  status: number
  homeAddress?: string
  emergencyContact?: string
  emergencyPhone?: string
  remark?: string
}

export function pageStudentProfiles(params: {
  current: number
  size: number
  majorId?: number
  grade?: number
  status?: number
  keyword?: string
}): Promise<PageResult<StudentProfile>> {
  return get<PageResult<StudentProfile>>('/api/student-profiles/page', params)
}

export function getStudentProfileById(studentId: number): Promise<StudentProfile> {
  return get<StudentProfile>(`/api/student-profiles/student/${studentId}`)
}

export function getStudentProfileByNo(studentNo: string): Promise<StudentProfile> {
  return get<StudentProfile>(`/api/student-profiles/student-no/${studentNo}`)
}

export function createStudentProfile(data: StudentProfileDTO): Promise<StudentProfile> {
  return post<StudentProfile>('/api/student-profiles', data)
}

export function updateStudentProfile(studentId: number, data: Partial<StudentProfileDTO>): Promise<StudentProfile> {
  return put<StudentProfile>(`/api/student-profiles/${studentId}`, data)
}

export function deleteStudentProfile(studentId: number): Promise<void> {
  return del<void>(`/api/student-profiles/${studentId}`)
}

export function batchDeleteStudentProfiles(studentIds: number[]): Promise<void> {
  return del<void>('/api/student-profiles/batch', studentIds)
}

export function updateStudentProfileStatus(studentId: number, status: number): Promise<void> {
  return put<void>(`/api/student-profiles/${studentId}/status`, null, { params: { status } })
}

export function countStudentProfiles(params: {
  majorId?: number
  grade?: number
  status?: number
}): Promise<number> {
  return get<number>('/api/student-profiles/count', params)
}

export function getGraduatingStudents(): Promise<StudentProfile[]> {
  return get<StudentProfile[]>('/api/student-profiles/graduating')
}

export function getMyProfile(): Promise<StudentProfile> {
  return get<StudentProfile>('/api/student-profiles/my')
}

export function updateMyProfile(data: Partial<StudentProfileDTO>): Promise<StudentProfile> {
  return put<StudentProfile>('/api/student-profiles/my', data)
}

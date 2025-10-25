/**
 * 迎新招生管理API
 *
 * @author BaSui
 * @date 2025-10-24
 * @description 新生报到、迎新申请、二维码签到、离校管理等接口（与后端enrollment模块5个Controller完全对齐）
 */

import { get, post, put, del } from '../request'
import type { PageResult } from '../../types'

// ==================== 类型定义 ====================

/** 报到流程信息 */
export interface CheckinProcess {
  studentId: number
  studentName?: string
  checkinYear: number
  totalSteps: number
  completedSteps: number
  status: 'NOT_STARTED' | 'IN_PROGRESS' | 'COMPLETED'
  steps: CheckinStep[]
}

/** 报到步骤 */
export interface CheckinStep {
  stepId: number
  stepName: string
  deptCode: string
  deptName: string
  status: 'PENDING' | 'COMPLETED' | 'SKIPPED'
  operatorId?: number
  operatorName?: string
  signTime?: string
  skipReason?: string
}

/** 报到统计 */
export interface CheckinStatistics {
  year: number
  totalFreshmen: number
  arrivedFreshmen: number
  registeredFreshmen: number
  checkinRate: number
  deptCompletionRate: Record<string, number>
  dailyTrend: Array<{
    date: string
    count: number
  }>
}

/** 新生信息 */
export interface Freshman {
  id: number
  studentNo?: string
  name: string
  gender: 'MALE' | 'FEMALE'
  idCard: string
  phone: string
  email?: string
  admissionYear: number
  majorId: number
  majorName?: string
  classId?: number
  className?: string
  photo?: string
  dormId?: number
  dormName?: string
  status: number // 0-待审核 1-已审核 2-已到校 3-已报到
  auditStatus?: number // 0-待审核 1-通过 2-不通过
  auditComment?: string
  arrivalTime?: string
  registerTime?: string
}

/** 新生创建/更新DTO */
export interface FreshmanInfoDTO {
  studentNo?: string
  name: string
  gender: 'MALE' | 'FEMALE'
  idCard: string
  phone: string
  email?: string
  admissionYear: number
  majorId: number
  classId?: number
  photo?: string
  dormId?: number
}

/** 新生提交信息DTO */
export interface FreshmanSubmitDTO {
  name: string
  gender: 'MALE' | 'FEMALE'
  idCard: string
  phone: string
  email?: string
  emergencyContact: string
  emergencyPhone: string
  homeAddress?: string
  remarks?: string
}

/** 宿舍选项 */
export interface DormOption {
  dormId: number
  buildingName: string
  roomNumber: string
  bedNumber: string
  availableBeds: number
  totalBeds: number
  floor: number
  facilities?: string[]
}

/** 绿色通道申请 */
export interface GreenChannelApplication {
  freshmanId: number
  reason: string
  familyIncome?: number
  familyMembers?: number
  proofFiles?: string[]
  status: 'PENDING' | 'APPROVED' | 'REJECTED'
  reviewComment?: string
}

/** 报到进度 */
export interface CheckinProgress {
  freshmanId: number
  totalSteps: number
  completedSteps: number
  currentStep?: string
  nextStep?: string
  progress: number
  steps: Array<{
    stepName: string
    status: 'PENDING' | 'COMPLETED' | 'SKIPPED'
    completedTime?: string
  }>
}

/** 离校申请信息 */
export interface GraduationCheckout {
  id: number
  studentId: number
  studentName?: string
  applyTime: string
  status: 'IN_PROGRESS' | 'COMPLETED' | 'REJECTED'
  clearances: Clearance[]
  certificateIssued: boolean
}

/** 清退信息 */
export interface Clearance {
  deptCode: string
  deptName: string
  status: 0 | 1 | 2 // 0-待清退 1-已清退 2-不通过
  operatorId?: number
  operatorName?: string
  clearTime?: string
  reason?: string
}

/** 毕业证信息 */
export interface GraduationCertificate {
  studentId: number
  studentName: string
  studentNo: string
  majorName: string
  className?: string
  certificateNo: string
  issueDate: string
  degreeType?: string
  graduationDate: string
}

// ==================== 报到流程管理 API (CheckinProcessController) ====================

/**
 * 查询学生的报到流程和进度（7个步骤）
 */
export function getCheckinProcess(studentId: number): Promise<CheckinProcess> {
  return get<CheckinProcess>(`/api/enrollment/checkin/process/${studentId}`)
}

/**
 * 部门工作人员为学生签到
 */
export function signByDepartment(
  deptCode: string,
  studentId: number,
  operatorId: number,
  operatorName: string
): Promise<void> {
  return post<void>(`/api/enrollment/checkin/sign/${deptCode}`, null, {
    params: { studentId, operatorId, operatorName }
  })
}

/**
 * 获取报到统计数据（报到率、各部门完成率、每日趋势）
 */
export function getCheckinStatistics(year?: number): Promise<CheckinStatistics> {
  return get<CheckinStatistics>('/api/enrollment/checkin/statistics', { year })
}

/**
 * 为学生初始化报到流程
 */
export function initCheckinProcess(studentId: number, checkinYear: number): Promise<number> {
  return post<number>('/api/enrollment/checkin/init', null, { params: { studentId, checkinYear } })
}

/**
 * 特殊情况下跳过某个报到步骤
 */
export function skipCheckinStep(studentId: number, deptCode: string, reason: string): Promise<void> {
  return post<void>('/api/enrollment/checkin/skip', null, {
    params: { studentId, deptCode, reason }
  })
}

// ==================== 迎新申请管理 API (EnrollmentApplicationController) ====================

/**
 * 新生在线提交个人信息（在线迎新）
 */
export function submitFreshmanInfo(data: FreshmanSubmitDTO): Promise<number> {
  return post<number>('/api/enrollment/application/submit', data)
}

/**
 * 新生上传个人照片
 */
export function uploadFreshmanPhoto(freshmanId: number, photo: File): Promise<string> {
  const formData = new FormData()
  formData.append('photo', photo)
  return post<string>(`/api/enrollment/application/upload-photo`, formData, {
    params: { freshmanId },
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/**
 * 根据新生性别获取可选宿舍列表
 */
export function getDormOptions(freshmanId: number): Promise<DormOption[]> {
  return get<DormOption[]>('/api/enrollment/application/dorm-options', { freshmanId })
}

/**
 * 新生预选宿舍床位
 */
export function selectDorm(freshmanId: number, dormId: number): Promise<void> {
  return post<void>('/api/enrollment/application/select-dorm', null, {
    params: { freshmanId, dormId }
  })
}

/**
 * 困难学生申请绿色通道缓缴学费
 */
export function applyGreenChannel(data: GreenChannelApplication): Promise<number> {
  return post<number>('/api/enrollment/application/green-channel', data)
}

/**
 * 查询新生报到进度（7个步骤）
 */
export function getCheckinProgress(freshmanId: number): Promise<CheckinProgress> {
  return get<CheckinProgress>('/api/enrollment/application/checkin-progress', { freshmanId })
}

// ==================== 新生信息管理 API (FreshmanController) ====================

/**
 * 管理员创建新生信息
 */
export function createFreshman(data: FreshmanInfoDTO): Promise<number> {
  return post<number>('/api/enrollment/freshmen', data)
}

/**
 * 更新新生基本信息
 */
export function updateFreshman(id: number, data: FreshmanInfoDTO): Promise<void> {
  return put<void>(`/api/enrollment/freshmen/${id}`, data)
}

/**
 * 删除新生信息
 */
export function deleteFreshman(id: number): Promise<void> {
  return del<void>(`/api/enrollment/freshmen/${id}`)
}

/**
 * 根据ID获取新生详细信息
 */
export function getFreshmanInfo(id: number): Promise<Freshman> {
  return get<Freshman>(`/api/enrollment/freshmen/${id}`)
}

/**
 * 分页查询新生信息（支持按年份、状态、关键词搜索）
 */
export function getFreshmenList(params: {
  page?: number
  size?: number
  admissionYear?: number
  status?: number
  keyword?: string
}): Promise<PageResult<Freshman>> {
  return get<PageResult<Freshman>>('/api/enrollment/freshmen/page', params)
}

/**
 * 管理员审核新生提交的信息
 */
export function auditFreshman(
  id: number,
  auditorId: number,
  passed: boolean,
  comment?: string
): Promise<void> {
  return post<void>(`/api/enrollment/freshmen/${id}/audit`, null, {
    params: { auditorId, passed, comment }
  })
}

/**
 * 新生到校后标记
 */
export function markFreshmanArrived(id: number): Promise<void> {
  return post<void>(`/api/enrollment/freshmen/${id}/arrival`)
}

/**
 * 新生完成报到流程后标记
 */
export function markFreshmanRegistered(id: number): Promise<void> {
  return post<void>(`/api/enrollment/freshmen/${id}/register`)
}

// ==================== 二维码签到 API (QrCodeSignController) ====================

/**
 * 部门工作人员生成签到二维码（有效期5分钟）
 */
export function generateSignQrCode(
  deptCode: string,
  operatorId: number,
  validMinutes: number = 5
): Promise<string> {
  return post<string>('/api/enrollment/qrcode/generate', null, {
    params: { deptCode, operatorId, validMinutes }
  })
}

/**
 * 学生扫描二维码进行签到
 */
export function signByQrCode(qrCode: string, studentId: number): Promise<void> {
  return post<void>('/api/enrollment/qrcode/sign', null, { params: { qrCode, studentId } })
}

/**
 * 验证二维码是否有效
 */
export function validateQrCode(qrCode: string): Promise<boolean> {
  return get<boolean>('/api/enrollment/qrcode/validate', { qrCode })
}

// ==================== 离校管理 API (GraduationCheckoutController) ====================

/**
 * 学生申请离校手续办理
 */
export function applyCheckout(studentId: number): Promise<number> {
  return post<number>('/api/enrollment/checkout/apply', null, { params: { studentId } })
}

/**
 * 部门查看待清退学生列表
 */
export function getClearanceList(deptCode?: string, status?: number): Promise<Clearance[]> {
  return get<Clearance[]>('/api/enrollment/checkout/clearance-list', { deptCode, status })
}

/**
 * 部门工作人员确认学生清退
 */
export function confirmClearance(
  deptCode: string,
  checkoutId: number,
  passed: boolean,
  reason?: string
): Promise<void> {
  return post<void>(`/api/enrollment/checkout/clearance/${deptCode}`, null, {
    params: { checkoutId, passed, reason }
  })
}

/**
 * 所有部门清退完成后发放毕业证
 */
export function issueCertificate(studentId: number): Promise<GraduationCertificate> {
  return post<GraduationCertificate>('/api/enrollment/checkout/issue-certificate', null, {
    params: { studentId }
  })
}

/**
 * 查询学生毕业证信息
 */
export function getCertificate(studentId: number): Promise<GraduationCertificate> {
  return get<GraduationCertificate>(`/api/enrollment/checkout/certificate/${studentId}`)
}

/**
 * 查询离校申请的详细信息和清退进度
 */
export function getCheckoutDetail(checkoutId: number): Promise<GraduationCheckout> {
  return get<GraduationCheckout>(`/api/enrollment/checkout/detail/${checkoutId}`)
}

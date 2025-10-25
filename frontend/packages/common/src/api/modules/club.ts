/**
 * 社团管理API
 *
 * @author BaSui
 * @date 2025-10-24
 * @description 社团注册、活动管理、报名签到、经费管理、第二课堂等接口（与后端club模块6个Controller完全对齐）
 */

import { get, post, put, del } from '../request'
import type { PageParams, PageResult } from '../../types'

// ==================== 类型定义 ====================

/** 社团信息 */
export interface Club {
  id: number
  clubName: string
  clubLevel?: number
  clubType?: string
  description?: string
  foundDate?: string
  presidentId?: number
  presidentName?: string
  advisorId?: number
  advisorName?: string
  status: 'PENDING' | 'APPROVED' | 'ACTIVE' | 'INACTIVE' | 'DEACTIVATED'
  memberCount?: number
}

/** 社团创建请求 */
export interface ClubCreateDTO {
  clubName: string
  clubType: string
  description?: string
  foundDate?: string
  presidentId: number
  advisorId?: number
}

/** 社团更新请求 */
export interface ClubUpdateDTO {
  clubName?: string
  clubType?: string
  description?: string
  advisorId?: number
}

/** 社团审批请求 */
export interface ClubApprovalDTO {
  approved: boolean
  rejectReason?: string
}

/** 活动信息 */
export interface Activity {
  id: number
  activityName: string
  clubId: number
  clubName?: string
  activityType?: number
  activityDate?: string
  activityLocation?: string
  description?: string
  maxParticipants?: number
  currentParticipants?: number
  credit?: number
  status: 'PENDING' | 'APPROVED' | 'ONGOING' | 'ENDED' | 'CANCELLED'
}

/** 活动创建请求 */
export interface ActivityCreateDTO {
  activityName: string
  clubId: number
  activityType: number
  activityDate: string
  activityLocation: string
  description?: string
  maxParticipants?: number
  credit?: number
}

/** 活动更新请求 */
export interface ActivityUpdateDTO {
  activityName?: string
  activityType?: number
  activityDate?: string
  activityLocation?: string
  description?: string
  maxParticipants?: number
  credit?: number
}

/** 活动审批请求 */
export interface ActivityApprovalDTO {
  approved: boolean
  rejectReason?: string
}

/** 活动报名信息 */
export interface ActivityEnrollment {
  id: number
  activityId: number
  activityName?: string
  studentId: number
  studentName?: string
  enrollDate?: string
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'CANCELLED'
  rejectReason?: string
}

/** 报名创建请求 */
export interface EnrollmentCreateDTO {
  activityId: number
  studentId: number
  studentName?: string
  remark?: string
}

/** 报名审批请求 */
export interface EnrollmentApprovalDTO {
  approved: boolean
  rejectReason?: string
}

/** 活动签到记录 */
export interface ActivityCheckIn {
  id: number
  activityId: number
  studentId: number
  studentName?: string
  checkInTime?: string
  checkInLocation?: string
  creditAwarded?: number
}

/** 签到请求 */
export interface CheckInDTO {
  qrCode: string
  studentId: number
  studentName?: string
  checkInLocation?: string
}

/** 手动签到请求 */
export interface ManualCheckInDTO {
  activityId: number
  studentId: number
  studentName?: string
}

/** 社团预算 */
export interface ClubBudget {
  id: number
  clubId: number
  clubName?: string
  academicYear: number
  budgetAmount: number
  usedAmount?: number
  remainingAmount?: number
  status: 'PENDING' | 'APPROVED' | 'REJECTED'
  description?: string
}

/** 预算创建请求 */
export interface BudgetCreateDTO {
  clubId: number
  academicYear: number
  budgetAmount: number
  description?: string
}

/** 预算审批请求 */
export interface BudgetApprovalDTO {
  approved: boolean
  rejectReason?: string
}

/** 社团报销 */
export interface ClubExpense {
  id: number
  clubId: number
  clubName?: string
  expenseDate: string
  expenseAmount: number
  expenseType?: string
  description?: string
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'PAID'
  receipt?: string
}

/** 报销申请请求 */
export interface ExpenseApplyDTO {
  clubId: number
  expenseDate: string
  expenseAmount: number
  expenseType: string
  description?: string
  receipt?: string
}

/** 第二课堂记录 */
export interface SecondClassRecord {
  id: number
  studentId: number
  activityId: number
  activityName?: string
  activityType?: number
  creditAwarded: number
  awardDate?: string
  academicYear?: number
  semester?: number
}

/** 社团统计 */
export interface ClubStatistics {
  totalClubs: number
  activeClubs: number
  pendingClubs: number
  totalMembers: number
  averageMembers: number
}

/** 活动统计 */
export interface ActivityStatistics {
  totalActivities: number
  ongoingActivities: number
  endedActivities: number
  totalParticipants: number
  averageParticipants: number
}

// ==================== 社团管理 API (ClubController) ====================

/**
 * 创建社团申请
 */
export function createClub(data: ClubCreateDTO): Promise<boolean> {
  return post<boolean>('/api/clubs', data)
}

/**
 * 审批社团
 */
export function approveClub(id: number, data: ClubApprovalDTO): Promise<boolean> {
  return put<boolean>(`/api/clubs/${id}/approve`, data)
}

/**
 * 社团年审
 */
export function annualReviewClub(id: number, data: ClubApprovalDTO): Promise<boolean> {
  return put<boolean>(`/api/clubs/${id}/annual-review`, data)
}

/**
 * 更新社团信息
 */
export function updateClub(id: number, data: ClubUpdateDTO): Promise<boolean> {
  return put<boolean>(`/api/clubs/${id}`, data)
}

/**
 * 注销社团
 */
export function deactivateClub(id: number, reason?: string): Promise<boolean> {
  return del<boolean>(`/api/clubs/${id}`, { params: { reason } })
}

/**
 * 查询社团列表
 */
export function getClubList(
  params: PageParams & {
    clubLevel?: number
    clubType?: string
    status?: string
  }
): Promise<PageResult<Club>> {
  return get<PageResult<Club>>('/api/clubs', params)
}

/**
 * 根据ID查询社团详情
 */
export function getClubById(id: number): Promise<Club> {
  return get<Club>(`/api/clubs/${id}`)
}

/**
 * 查询我的社团
 */
export function getMyClubs(userId: number): Promise<Club[]> {
  return get<Club[]>('/api/clubs/my', { userId })
}

/**
 * 查询社团成员列表
 */
export function getClubMembers(clubId: number, pageNum: number = 1, pageSize: number = 10): Promise<PageResult<any>> {
  return get<PageResult<any>>(`/api/clubs/${clubId}/members`, { pageNum, pageSize })
}

/**
 * 社团统计
 */
export function getClubStatistics(): Promise<ClubStatistics> {
  return get<ClubStatistics>('/api/clubs/statistics')
}

// ==================== 活动管理 API (ActivityController) ====================

/**
 * 创建活动
 */
export function createActivity(data: ActivityCreateDTO): Promise<boolean> {
  return post<boolean>('/api/activities', data)
}

/**
 * 审批活动
 */
export function approveActivity(id: number, data: ActivityApprovalDTO): Promise<boolean> {
  return put<boolean>(`/api/activities/${id}/approve`, data)
}

/**
 * 更新活动信息
 */
export function updateActivity(id: number, data: ActivityUpdateDTO): Promise<boolean> {
  return put<boolean>(`/api/activities/${id}`, data)
}

/**
 * 取消活动
 */
export function cancelActivity(id: number, reason?: string): Promise<boolean> {
  return put<boolean>(`/api/activities/${id}/cancel`, null, { params: { reason } })
}

/**
 * 结束活动
 */
export function endActivity(id: number): Promise<boolean> {
  return put<boolean>(`/api/activities/${id}/end`)
}

/**
 * 查询活动列表
 */
export function getActivityList(
  params: PageParams & {
    clubId?: number
    activityType?: number
    status?: number
  }
): Promise<PageResult<Activity>> {
  return get<PageResult<Activity>>('/api/activities', params)
}

/**
 * 根据ID查询活动详情
 */
export function getActivityById(id: number): Promise<Activity> {
  return get<Activity>(`/api/activities/${id}`)
}

/**
 * 查询推荐活动
 */
export function getRecommendedActivities(limit: number = 10): Promise<Activity[]> {
  return get<Activity[]>('/api/activities/recommended', { limit })
}

/**
 * 查询热门活动
 */
export function getPopularActivities(limit: number = 10): Promise<Activity[]> {
  return get<Activity[]>('/api/activities/popular', { limit })
}

/**
 * 活动统计
 */
export function getActivityStatistics(clubId?: number): Promise<ActivityStatistics> {
  return get<ActivityStatistics>('/api/activities/statistics', { clubId })
}

// ==================== 活动报名管理 API (ActivityEnrollmentController) ====================

/**
 * 学生报名活动
 */
export function enrollActivity(data: EnrollmentCreateDTO): Promise<boolean> {
  return post<boolean>('/api/enrollments', data)
}

/**
 * 审核报名
 */
export function approveEnrollment(id: number, data: EnrollmentApprovalDTO): Promise<boolean> {
  return put<boolean>(`/api/enrollments/${id}/approve`, data)
}

/**
 * 学生取消报名
 */
export function cancelEnrollment(id: number, studentId: number): Promise<boolean> {
  return put<boolean>(`/api/enrollments/${id}/cancel`, null, { params: { studentId } })
}

/**
 * 查询我的报名
 */
export function getMyEnrollments(studentId: number): Promise<ActivityEnrollment[]> {
  return get<ActivityEnrollment[]>('/api/enrollments/my', { studentId })
}

/**
 * 查询活动报名列表
 */
export function getActivityEnrollments(
  activityId: number,
  pageNum: number = 1,
  pageSize: number = 10
): Promise<PageResult<ActivityEnrollment>> {
  return get<PageResult<ActivityEnrollment>>('/api/enrollments/activity', {
    activityId,
    pageNum,
    pageSize
  })
}

/**
 * 批量审批报名
 */
export function batchApproveEnrollments(enrollmentIds: number[], approved: boolean): Promise<number> {
  return post<number>('/api/enrollments/batch-approve', {
    enrollmentIds,
    approved
  })
}

// ==================== 活动签到管理 API (ActivityCheckInController) ====================

/**
 * 生成签到二维码
 */
export function generateCheckInQRCode(activityId: number): Promise<string> {
  return post<string>('/api/check-ins/qrcode', null, { params: { activityId } })
}

/**
 * 扫码签到
 */
export function checkInByQRCode(data: CheckInDTO): Promise<boolean> {
  return post<boolean>('/api/check-ins/scan', data)
}

/**
 * 手动签到
 */
export function manualCheckIn(data: ManualCheckInDTO): Promise<boolean> {
  return post<boolean>('/api/check-ins/manual', data)
}

/**
 * 查询活动签到记录
 */
export function getCheckInRecords(
  activityId: number,
  pageNum: number = 1,
  pageSize: number = 10
): Promise<PageResult<ActivityCheckIn>> {
  return get<PageResult<ActivityCheckIn>>(`/api/check-ins/activity/${activityId}`, {
    current: pageNum,
    size: pageSize
  })
}

/**
 * 查询我的签到记录
 */
export function getMyCheckIns(studentId: number): Promise<ActivityCheckIn[]> {
  return get<ActivityCheckIn[]>('/api/check-ins/my', { studentId })
}

/**
 * 查询签到统计
 */
export function getCheckInStatistics(activityId: number): Promise<Record<string, any>> {
  return get<Record<string, any>>(`/api/check-ins/statistics/${activityId}`)
}

/**
 * 批量发放学分
 */
export function batchAwardCredit(activityId: number, credit: number): Promise<number> {
  return post<number>('/api/check-ins/batch-award', null, {
    params: { activityId, credit }
  })
}

// ==================== 社团经费管理 API (ClubFinanceController) ====================

/**
 * 创建年度预算
 */
export function createBudget(data: BudgetCreateDTO): Promise<boolean> {
  return post<boolean>('/api/club-finance/budget', data)
}

/**
 * 审批预算
 */
export function approveBudget(id: number, data: BudgetApprovalDTO): Promise<boolean> {
  return put<boolean>(`/api/club-finance/budget/${id}/approve`, data)
}

/**
 * 查询社团预算列表
 */
export function getBudgetList(clubId?: number, academicYear?: number): Promise<ClubBudget[]> {
  return get<ClubBudget[]>('/api/club-finance/budget', { clubId, academicYear })
}

/**
 * 查询预算详情
 */
export function getBudgetById(id: number): Promise<ClubBudget> {
  return get<ClubBudget>(`/api/club-finance/budget/${id}`)
}

/**
 * 提交报销申请
 */
export function applyExpense(data: ExpenseApplyDTO): Promise<boolean> {
  return post<boolean>('/api/club-finance/expense', data)
}

/**
 * 审批报销
 */
export function approveExpense(id: number, data: BudgetApprovalDTO): Promise<boolean> {
  return put<boolean>(`/api/club-finance/expense/${id}/approve`, data)
}

/**
 * 查询报销列表
 */
export function getExpenseList(
  clubId?: number,
  status?: string,
  pageNum: number = 1,
  pageSize: number = 10
): Promise<PageResult<ClubExpense>> {
  return get<PageResult<ClubExpense>>('/api/club-finance/expense', {
    clubId,
    status,
    pageNum,
    pageSize
  })
}

/**
 * 查询报销详情
 */
export function getExpenseById(id: number): Promise<ClubExpense> {
  return get<ClubExpense>(`/api/club-finance/expense/${id}`)
}

/**
 * 查询社团财务统计
 */
export function getFinanceStatistics(clubId: number, academicYear?: number): Promise<Record<string, any>> {
  return get<Record<string, any>>(`/api/club-finance/statistics/${clubId}`, { academicYear })
}

/**
 * 导出财务报表
 */
export function exportFinanceReport(clubId: number, academicYear: number): Promise<string> {
  return get<string>('/api/club-finance/export', { clubId, academicYear })
}

// ==================== 第二课堂管理 API (SecondClassController) ====================

/**
 * 查询学生总学分
 */
export function getTotalCredit(studentId: number): Promise<number> {
  return get<number>(`/api/second-class/credit/${studentId}`)
}

/**
 * 查询学分详情
 */
export function getCreditDetails(studentId: number): Promise<SecondClassRecord[]> {
  return get<SecondClassRecord[]>(`/api/second-class/credit/${studentId}/details`)
}

/**
 * 按学期查询学分
 */
export function getCreditBySemester(studentId: number, academicYear: number, semester: number): Promise<number> {
  return get<number>(`/api/second-class/credit/${studentId}/semester`, {
    academicYear,
    semester
  })
}

/**
 * 按类型查询学分
 */
export function getCreditByType(studentId: number, activityType: number): Promise<number> {
  return get<number>(`/api/second-class/credit/${studentId}/type`, {
    activityType
  })
}

/**
 * 查询学分统计
 */
export function getCreditStatistics(studentId: number): Promise<Array<Record<string, any>>> {
  return get<Array<Record<string, any>>>(`/api/second-class/credit/${studentId}/statistics`)
}

/**
 * 生成证书
 */
export function generateCertificate(studentId: number, requiredCredit: number = 8): Promise<boolean> {
  return post<boolean>(`/api/second-class/certificate/${studentId}`, null, {
    params: { requiredCredit }
  })
}

/**
 * 查询学分排名
 */
export function getCreditRankings(limit: number = 10): Promise<Array<Record<string, any>>> {
  return get<Array<Record<string, any>>>('/api/second-class/rankings', { limit })
}

/**
 * 查询班级学分排名
 */
export function getClassCreditRankings(classId: number): Promise<Array<Record<string, any>>> {
  return get<Array<Record<string, any>>>('/api/second-class/class-rankings', { classId })
}

/**
 * 手动发放学分
 */
export function manualAwardCredit(
  studentId: number,
  activityId: number,
  credit: number,
  reason: string
): Promise<boolean> {
  return post<boolean>('/api/second-class/manual-award', {
    studentId,
    activityId,
    credit,
    reason
  })
}

/**
 * 导出学分成绩单
 */
export function exportCreditTranscript(studentId: number): Promise<string> {
  return get<string>(`/api/second-class/export/${studentId}`)
}

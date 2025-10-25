/**
 * 奖学金管理API（SFA - Student Financial Aid）
 *
 * @author BaSui
 * @date 2025-10-24
 * @description 奖学金创建、申请、评审、发放全流程管理接口（与后端sfa模块4个Controller完全对齐）
 */

import { get, post, put, del } from '../request'
import type { PageParams, PageResult } from '../../types'

// ==================== 类型定义 ====================

/** 奖学金信息 */
export interface Scholarship {
  id: number
  /** 奖学金名称 */
  scholarshipName: string
  /** 奖学金类型 */
  scholarshipType: 'NATIONAL' | 'PROVINCIAL' | 'SCHOOL' | 'ENTERPRISE'
  /** 学年 */
  academicYear: string
  /** 学期 */
  semester: string
  /** 金额 */
  amount: number
  /** 总名额 */
  totalQuota: number
  /** 已用名额 */
  usedQuota?: number
  /** 申请开始时间 */
  applicationStartTime: string
  /** 申请结束时间 */
  applicationEndTime: string
  /** 描述 */
  description?: string
  /** 申请条件 */
  requirements?: string
  /** 状态 */
  status: 'ENABLED' | 'DISABLED'
  /** 创建时间 */
  createdAt?: string
}

/** 奖学金创建DTO */
export interface ScholarshipCreateDTO {
  scholarshipName: string
  scholarshipType: 'NATIONAL' | 'PROVINCIAL' | 'SCHOOL' | 'ENTERPRISE'
  academicYear: string
  semester: string
  amount: number
  totalQuota: number
  applicationStartTime: string
  applicationEndTime: string
  description?: string
  requirements?: string
}

/** 奖学金更新DTO */
export interface ScholarshipUpdateDTO {
  id?: number
  scholarshipName?: string
  amount?: number
  totalQuota?: number
  applicationStartTime?: string
  applicationEndTime?: string
  description?: string
  requirements?: string
}

/** 奖学金查询DTO */
export interface ScholarshipQueryDTO extends PageParams {
  scholarshipName?: string
  scholarshipType?: string
  academicYear?: string
  semester?: string
  status?: string
}

/** 奖学金申请 */
export interface ScholarshipApplication {
  id: number
  /** 奖学金ID */
  scholarshipId: number
  /** 奖学金名称 */
  scholarshipName?: string
  /** 学生ID */
  studentId: number
  /** 学生姓名 */
  studentName?: string
  /** 学生班级 */
  studentClass?: string
  /** 学年 */
  academicYear: string
  /** 学期 */
  semester: string
  /** 申请理由 */
  applicationReason?: string
  /** 申请时间 */
  applicationTime?: string
  /** 初审状态 */
  firstReviewStatus?: 'PENDING' | 'PASSED' | 'REJECTED'
  /** 初审人ID */
  firstReviewerId?: number
  /** 初审人姓名 */
  firstReviewerName?: string
  /** 初审意见 */
  firstReviewComment?: string
  /** 初审时间 */
  firstReviewTime?: string
  /** 复审状态 */
  secondReviewStatus?: 'PENDING' | 'PASSED' | 'REJECTED'
  /** 复审人ID */
  secondReviewerId?: number
  /** 复审人姓名 */
  secondReviewerName?: string
  /** 复审意见 */
  secondReviewComment?: string
  /** 复审时间 */
  secondReviewTime?: string
  /** 公示状态 */
  publicizeStatus?: 'NOT_STARTED' | 'IN_PROGRESS' | 'COMPLETED'
  /** 公示开始时间 */
  publicizeStartTime?: string
  /** 公示结束时间 */
  publicizeEndTime?: string
  /** 申请状态 */
  status: 'SUBMITTED' | 'FIRST_REVIEWING' | 'SECOND_REVIEWING' | 'PUBLICIZING' | 'APPROVED' | 'REJECTED' | 'PAID' | 'CANCELLED'
  /** 发放金额 */
  payAmount?: number
  /** 发放时间 */
  payTime?: string
}

/** 奖学金申请创建DTO */
export interface ScholarshipApplicationCreateDTO {
  scholarshipId: number
  studentId: number
  applicationReason?: string
}

/** 奖学金申请查询DTO */
export interface ScholarshipApplicationQueryDTO extends PageParams {
  scholarshipId?: number
  studentId?: number
  academicYear?: string
  semester?: string
  status?: string
  firstReviewStatus?: string
  secondReviewStatus?: string
}

/** 评审DTO */
export interface ReviewDTO {
  /** 申请ID */
  applicationId: number
  /** 是否通过 */
  approved: boolean
  /** 评审人ID */
  reviewerId: number
  /** 评审人姓名 */
  reviewerName: string
  /** 评审意见 */
  comment?: string
}

/** 公示DTO */
export interface PublicizeDTO {
  /** 申请ID列表 */
  applicationIds: number[]
  /** 公示开始时间 */
  startTime: string
  /** 公示结束时间 */
  endTime: string
}

/** 发放DTO */
export interface PayScholarshipDTO {
  /** 申请ID列表 */
  applicationIds: number[]
  /** 发放金额 */
  payAmount: number
}

/** 奖学金统计 */
export interface ScholarshipStatistics {
  /** 奖学金ID */
  scholarshipId?: number
  /** 奖学金名称 */
  scholarshipName?: string
  /** 学年 */
  academicYear?: string
  /** 学期 */
  semester?: string
  /** 申请总数 */
  totalApplications: number
  /** 批准人数 */
  approvedCount: number
  /** 已发放人数 */
  paidCount: number
  /** 发放总金额 */
  totalPaidAmount: number
  /** 覆盖率（已发放/总名额） */
  coverageRate?: number
}

// ==================== 奖学金管理 API (ScholarshipController) ====================

/**
 * 创建奖学金
 */
export function createScholarship(data: ScholarshipCreateDTO): Promise<number> {
  return post<number>('/api/sfa/scholarships', data)
}

/**
 * 查询奖学金详情
 */
export function getScholarshipById(id: number): Promise<Scholarship> {
  return get<Scholarship>(`/api/sfa/scholarships/${id}`)
}

/**
 * 分页查询奖学金
 */
export function pageScholarships(
  params: ScholarshipQueryDTO
): Promise<PageResult<Scholarship>> {
  return get<PageResult<Scholarship>>('/api/sfa/scholarships', params)
}

/**
 * 更新奖学金
 */
export function updateScholarship(id: number, data: ScholarshipUpdateDTO): Promise<void> {
  return put<void>(`/api/sfa/scholarships/${id}`, data)
}

/**
 * 启用奖学金
 */
export function enableScholarship(id: number): Promise<void> {
  return put<void>(`/api/sfa/scholarships/${id}/enable`)
}

/**
 * 禁用奖学金
 */
export function disableScholarship(id: number): Promise<void> {
  return put<void>(`/api/sfa/scholarships/${id}/disable`)
}

/**
 * 删除奖学金（仅当usedQuota为0时可删除）
 */
export function deleteScholarship(id: number): Promise<void> {
  return del<void>(`/api/sfa/scholarships/${id}`)
}

/**
 * 查询所有启用的奖学金
 */
export function listEnabledScholarships(
  academicYear: string,
  semester: string
): Promise<Scholarship[]> {
  return get<Scholarship[]>('/api/sfa/scholarships/enabled', { academicYear, semester })
}

/**
 * 检查奖学金是否可申请
 */
export function checkScholarshipApplicable(id: number): Promise<boolean> {
  return get<boolean>(`/api/sfa/scholarships/${id}/applicable`)
}

// ==================== 奖学金申请 API (ScholarshipApplicationController) ====================

/**
 * 学生提交申请
 */
export function submitScholarshipApplication(
  data: ScholarshipApplicationCreateDTO
): Promise<number> {
  return post<number>('/api/sfa/applications', data)
}

/**
 * 查询我的申请记录
 */
export function getMyScholarshipApplications(
  studentId: number,
  academicYear?: string,
  semester?: string
): Promise<ScholarshipApplication[]> {
  return get<ScholarshipApplication[]>('/api/sfa/applications/my', {
    studentId,
    academicYear,
    semester
  })
}

/**
 * 分页查询申请记录（管理员）
 */
export function pageScholarshipApplications(
  params: ScholarshipApplicationQueryDTO
): Promise<PageResult<ScholarshipApplication>> {
  return get<PageResult<ScholarshipApplication>>('/api/sfa/applications', params)
}

/**
 * 查询申请详情
 */
export function getScholarshipApplicationById(id: number): Promise<ScholarshipApplication> {
  return get<ScholarshipApplication>(`/api/sfa/applications/${id}`)
}

/**
 * 取消申请（仅待审核状态可取消）
 */
export function cancelScholarshipApplication(id: number, studentId: number): Promise<void> {
  return put<void>(`/api/sfa/applications/${id}/cancel`, null, {
    params: { studentId }
  })
}

// ==================== 奖学金评审 API (ScholarshipReviewController) ====================

/**
 * 初审
 * 对奖学金申请进行初审（通过或驳回）
 */
export function firstReviewScholarship(data: ReviewDTO): Promise<void> {
  return put<void>('/api/sfa/review/first', data)
}

/**
 * 复审
 * 对奖学金申请进行复审（通过或驳回）
 */
export function secondReviewScholarship(data: ReviewDTO): Promise<void> {
  return put<void>('/api/sfa/review/second', data)
}

/**
 * 批量开始公示
 * 将复审通过的申请进行批量公示
 */
export function startPublicizeScholarship(data: PublicizeDTO): Promise<void> {
  return put<void>('/api/sfa/review/publicize', data)
}

/**
 * 批准申请
 * 公示期结束后批准申请
 */
export function approveScholarshipApplication(id: number): Promise<void> {
  return put<void>(`/api/sfa/review/approve/${id}`)
}

// ==================== 奖学金发放 API (ScholarshipPaymentController) ====================

/**
 * 批量发放奖学金
 * 将已批准的申请批量发放奖学金
 */
export function payScholarships(data: PayScholarshipDTO): Promise<void> {
  return put<void>('/api/sfa/payment/pay', data)
}

/**
 * 查询发放记录
 * 查询已发放的奖学金申请记录
 */
export function listPaidScholarshipApplications(
  scholarshipId?: number,
  academicYear?: string,
  semester?: string
): Promise<ScholarshipApplication[]> {
  return get<ScholarshipApplication[]>('/api/sfa/payment/paid', {
    scholarshipId,
    academicYear,
    semester
  })
}

/**
 * 统计奖学金发放情况
 * 统计发放金额、人数、覆盖率等
 */
export function getScholarshipStatistics(
  scholarshipId?: number,
  academicYear?: string,
  semester?: string
): Promise<ScholarshipStatistics> {
  return get<ScholarshipStatistics>('/api/sfa/payment/statistics', {
    scholarshipId,
    academicYear,
    semester
  })
}

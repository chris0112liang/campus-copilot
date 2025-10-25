/**
 * 学费管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 学费标准、学生账单、缴费记录等接口封装
 */

import { get, post, put, del } from '../request'
import type { PageResult } from '../../types'
// 艹，学费模块需要专业信息，重新导出方便使用（门面模式）
import { getAllMajors, type Major } from './major'

// ==================== 学费标准管理 ====================

export interface TuitionStandard {
  id: number
  majorId: number
  majorName: string
  grade: number
  tuitionFee: number
  accommodationFee: number
  bookFee: number
  insuranceFee: number
  otherFee: number
  totalFee: number
  semester: number // 1-第一学期，2-第二学期
  academicYear: string // 学年(如"2024-2025")
  status: number // 1-启用，0-禁用
  createTime: string
  updateTime: string
}

export interface TuitionStandardDTO {
  majorId: number
  majorName: string
  grade: number
  tuitionFee: number
  accommodationFee: number
  bookFee: number
  insuranceFee: number
  otherFee: number
  semester: number
  academicYear: string
  status: number
}

export function createTuitionStandard(data: TuitionStandardDTO): Promise<number> {
  return post<number>('/api/finance/tuition-standards', data)
}

export function updateTuitionStandard(id: number, data: TuitionStandardDTO): Promise<void> {
  return put<void>(`/api/finance/tuition-standards/${id}`, data)
}

export function deleteTuitionStandard(id: number): Promise<void> {
  return del<void>(`/api/finance/tuition-standards/${id}`)
}

export function deleteTuitionStandardBatch(ids: number[]): Promise<void> {
  return del<void>('/api/finance/tuition-standards/batch', ids)
}

export function getTuitionStandardById(id: number): Promise<TuitionStandard> {
  return get<TuitionStandard>(`/api/finance/tuition-standards/${id}`)
}

export function pageTuitionStandards(params: {
  current: number
  size: number
  majorName?: string
  grade?: number
  academicYear?: string
  status?: number
}): Promise<PageResult<TuitionStandard>> {
  return get<PageResult<TuitionStandard>>('/api/finance/tuition-standards/page', params)
}

export function listEnabledTuitionStandards(): Promise<TuitionStandard[]> {
  return get<TuitionStandard[]>('/api/finance/tuition-standards/list')
}

export function getTuitionStandardByCondition(params: {
  majorId: number
  grade: number
  academicYear: string
  semester: number
}): Promise<TuitionStandard> {
  return get<TuitionStandard>('/api/finance/tuition-standards/by-condition', params)
}

// ==================== 学生账单管理 ====================

export interface StudentFee {
  id: number
  billNo: string // 账单编号(BILL+年月日+6位序号)
  studentId: number
  studentName: string
  studentNo: string
  standardId: number
  academicYear: string
  semester: number
  totalAmount: number // 应缴总额
  paidAmount: number // 已缴金额
  unpaidAmount: number // 欠费金额
  paymentStatus: number // 0-未缴费，1-部分缴费，2-已缴清
  dueDate: string // 截止日期
  remindCount: number // 催缴次数
  firstRemindTime?: string // 首次催缴时间
  lastRemindTime?: string // 最后催缴时间
  createTime: string
  updateTime: string
}

export interface GenerateBillDTO {
  majorId: number
  gradeList: number[] // 年级列表
  academicYear: string
  semester: number
  dueDate: string
}

export function generateStudentBills(data: GenerateBillDTO): Promise<number> {
  return post<number>('/api/finance/student-fees/generate', data)
}

export function getStudentFeeById(id: number): Promise<StudentFee> {
  return get<StudentFee>(`/api/finance/student-fees/${id}`)
}

export function pageStudentFees(params: {
  current: number
  size: number
  studentName?: string
  studentNo?: string
  grade?: number
  academicYear?: string
  semester?: number
  paymentStatus?: number
}): Promise<PageResult<StudentFee>> {
  return get<PageResult<StudentFee>>('/api/finance/student-fees/page', params)
}

export function getMyBills(studentId: number): Promise<StudentFee[]> {
  return get<StudentFee[]>('/api/finance/student-fees/my-bills', { studentId })
}

export function pageUnpaidFees(params: {
  current: number
  size: number
}): Promise<PageResult<StudentFee>> {
  return get<PageResult<StudentFee>>('/api/finance/student-fees/unpaid/page', params)
}

export function remindStudentFee(id: number): Promise<void> {
  return post<void>(`/api/finance/student-fees/remind/${id}`)
}

export function remindStudentFeeBatch(feeIds: number[]): Promise<void> {
  return post<void>('/api/finance/student-fees/remind/batch', feeIds)
}

export function getPaymentStatistics(params?: {
  academicYear?: string
  semester?: number
}): Promise<{
  totalCount: number
  paidCount: number
  unpaidCount: number
  totalAmount: number
  paidAmount: number
  unpaidAmount: number
  paymentRate: number
}> {
  return get('/api/finance/student-fees/statistics', params)
}

// ==================== 缴费记录管理 ====================

export interface PaymentRecord {
  id: number
  transactionNo: string // 交易流水号(PAY+年月日时分秒+6位随机数)
  feeId: number
  studentId: number
  studentName: string
  studentNo: string
  paymentAmount: number // 缴费金额
  paymentMethod: number // 1-微信，2-支付宝，3-银行卡，4-现金
  paymentStatus: number // 1-待支付，2-支付成功，3-支付失败
  initiateTime: string // 发起时间
  completeTime?: string // 完成时间
  receiptNo?: string // 收据编号
  receiptUrl?: string // 收据URL
  operatorId?: number // 操作员ID
  operatorName?: string // 操作员姓名
  remark?: string
  createTime: string
  updateTime: string
}

export interface PaymentDTO {
  feeId: number
  studentId: number
  paymentAmount: number
  paymentMethod: number
  remark?: string
}

export function createPayment(data: PaymentDTO): Promise<number> {
  return post<number>('/api/finance/payments', data)
}

export function getPaymentById(id: number): Promise<PaymentRecord> {
  return get<PaymentRecord>(`/api/finance/payments/${id}`)
}

export function pagePayments(params: {
  current: number
  size: number
  studentName?: string
  studentNo?: string
  paymentMethod?: number
  paymentStatus?: number
}): Promise<PageResult<PaymentRecord>> {
  return get<PageResult<PaymentRecord>>('/api/finance/payments/page', params)
}

export function pagePaymentsByFeeId(params: {
  feeId: number
  current: number
  size: number
}): Promise<PageResult<PaymentRecord>> {
  return get<PageResult<PaymentRecord>>(`/api/finance/payments/by-fee/${params.feeId}`, {
    current: params.current,
    size: params.size
  })
}

export function generateReceipt(id: number): Promise<string> {
  return post<string>(`/api/finance/payments/${id}/generate-receipt`)
}

// ==================== 专业信息（重新导出，方便学费模块使用） ====================

/**
 * 重新导出Major类型
 * 艹，学费标准和学生账单都需要专业信息，这里重新导出方便使用
 */
export type { Major }

/**
 * 重新导出getAllMajors函数
 * 艹，获取所有专业列表（不分页），用于下拉选择等场景
 */
export { getAllMajors }

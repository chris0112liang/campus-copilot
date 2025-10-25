/**
 * 学分管理API
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学分统计、毕业要求、学分审核等接口封装
 */

import { get, post } from '../request'

/**
 * 学分详情VO
 */
export interface CreditDetailVO {
  studentId: number
  studentName: string
  studentNo: string
  major: string
  grade: string
  totalCredits: number // 已修总学分
  requiredCredits: number // 必修学分
  electiveCredits: number // 选修学分
  practiceCredits: number // 实践学分
  graduationRequired: number // 毕业要求学分
  progress: number // 完成进度百分比
  gpa: number // 平均绩点
  courseDetails: {
    courseType: string // 课程类型
    courseName: string
    courseCode: string
    credit: number
    score: number
    grade: string
    semester: string
    status: string // 已修/在修/未修
  }[]
}

/**
 * 学分汇总VO
 */
export interface CreditSummaryVO {
  totalCredits: number
  requiredCredits: number
  electiveCredits: number
  practiceCredits: number
  publicCredits: number // 公共基础课学分
  professionalCredits: number // 专业课学分
  graduationRequired: number
  remainingCredits: number // 剩余学分
  completionRate: number // 完成率
}

/**
 * 毕业要求VO
 */
export interface GraduationRequirementVO {
  id: number
  majorId: number
  majorName: string
  totalCredits: number // 总学分要求
  requiredCredits: number // 必修学分要求
  electiveCredits: number // 选修学分要求
  practiceCredits: number // 实践学分要求
  publicCredits: number // 公共课学分要求
  professionalCredits: number // 专业课学分要求
  gpaRequirement?: number // GPA要求
  additionalRequirements?: string // 其他要求
}

/**
 * 学分预警VO
 */
export interface CreditWarningVO {
  id: number
  studentId: number
  studentName: string
  studentNo: string
  warningType: string // 学分不足/进度缓慢/GPA过低
  warningLevel: string // 轻度/中度/严重
  currentCredits: number
  expectedCredits: number
  gap: number // 差距
  message: string
  createTime: string
}

/**
 * 获取学分详情
 * @param params 查询参数
 * @returns 学分详情
 */
export function getCreditDetail(params?: {
  studentId?: number
  semester?: string
}): Promise<CreditDetailVO> {
  return get<CreditDetailVO>('/api/edu/credits/detail', params)
}

/**
 * 获取学分汇总
 * @param studentId 学生ID（可选，默认当前学生）
 * @returns 学分汇总
 */
export function getCreditSummary(studentId?: number): Promise<CreditSummaryVO> {
  return get<CreditSummaryVO>('/api/edu/credits/summary', { studentId })
}

/**
 * 获取学分进度
 * @returns 学分进度百分比
 */
export function getCreditProgress(): Promise<{
  current: number
  required: number
  percentage: number
}> {
  return get('/api/edu/credits/progress')
}

/**
 * 获取毕业要求
 * @param majorId 专业ID（可选，默认当前学生专业）
 * @returns 毕业要求
 */
export function getGraduationRequirements(
  majorId?: number
): Promise<GraduationRequirementVO> {
  return get<GraduationRequirementVO>('/api/edu/credits/graduation-requirements', {
    majorId
  })
}

/**
 * 获取学分预警
 * @param studentId 学生ID（可选，默认当前学生）
 * @returns 预警列表
 */
export function getCreditWarnings(studentId?: number): Promise<CreditWarningVO[]> {
  return get<CreditWarningVO[]>('/api/edu/credits/warnings', { studentId })
}

/**
 * 计算GPA
 * @param params 查询参数
 * @returns GPA信息
 */
export function calculateGPA(params?: {
  studentId?: number
  semester?: string
}): Promise<{
  gpa: number
  totalCredits: number
  totalPoints: number
}> {
  return get('/api/edu/credits/gpa', params)
}

/**
 * 获取学分统计图表数据
 * @returns 图表数据
 */
export function getCreditChartData(): Promise<{
  categories: string[]
  required: number[]
  completed: number[]
  remaining: number[]
}> {
  return get('/api/edu/credits/chart-data')
}

/**
 * 导出学分成绩单
 * @param format 格式（pdf/excel）
 * @returns Blob文件
 */
export function exportCreditTranscript(format: 'pdf' | 'excel' = 'pdf'): Promise<Blob> {
  return get<Blob>('/api/edu/credits/export', { format }, { responseType: 'blob' })
}

// 导出creditApi对象，方便命名空间调用
export const creditApi = {
  getCreditDetail,
  getCreditSummary,
  getCreditProgress,
  getGraduationRequirements,
  getCreditWarnings,
  calculateGPA,
  getCreditChartData,
  exportCreditTranscript
}

export default creditApi
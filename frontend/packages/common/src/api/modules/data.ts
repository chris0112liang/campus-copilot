/**
 * 数据分析API
 *
 * @author BaSui
 * @date 2025-10-24
 * @description BI仪表盘、风险评估等数据分析接口（与后端data模块2个Controller完全对齐）
 */

import { get, post } from '../request'

// ==================== 类型定义 ====================

/** 仪表盘数据 */
export interface DashboardData {
  /** 仪表盘标题 */
  title: string
  /** 仪表盘编码 */
  code?: string
  /** 数据时间范围 */
  dateRange?: string
  /** 统计数据 */
  statistics?: Record<string, any>
  /** 图表数据 */
  charts?: ChartData[]
  /** 表格数据 */
  tables?: TableData[]
  /** 数据更新时间 */
  updateTime?: string
}

/** 图表数据 */
export interface ChartData {
  /** 图表ID */
  chartId: string
  /** 图表类型: line-折线图, bar-柱状图, pie-饼图, etc. */
  chartType: 'line' | 'bar' | 'pie' | 'scatter' | 'radar' | 'gauge'
  /** 图表标题 */
  title: string
  /** X轴数据 */
  xAxis?: string[]
  /** Y轴数据 */
  yAxis?: any[]
  /** 数据系列 */
  series?: ChartSeries[]
  /** 其他配置 */
  options?: Record<string, any>
}

/** 图表系列数据 */
export interface ChartSeries {
  /** 系列名称 */
  name: string
  /** 系列数据 */
  data: any[]
  /** 系列类型 */
  type?: string
}

/** 表格数据 */
export interface TableData {
  /** 表格ID */
  tableId: string
  /** 表格标题 */
  title: string
  /** 表格列定义 */
  columns: TableColumn[]
  /** 表格行数据 */
  rows: Record<string, any>[]
  /** 汇总行 */
  summary?: Record<string, any>
}

/** 表格列定义 */
export interface TableColumn {
  /** 列键名 */
  key: string
  /** 列标题 */
  label: string
  /** 列宽度 */
  width?: number
  /** 列对齐方式 */
  align?: 'left' | 'center' | 'right'
  /** 列格式化函数 */
  formatter?: string
}

/** 风险评估结果 */
export interface RiskAssessment {
  /** 学生ID */
  studentId: number
  /** 学生姓名 */
  studentName?: string
  /** 班级 */
  className?: string
  /** 专业 */
  majorName?: string
  /** 评估学期 */
  semester?: string
  /** 风险类型: FAIL-挂科, DROPOUT-辍学, EMPLOYMENT-就业 */
  riskType: 'FAIL' | 'DROPOUT' | 'EMPLOYMENT' | 'COMPREHENSIVE'
  /** 风险等级: LOW-低, MEDIUM-中, HIGH-高, CRITICAL-极高 */
  riskLevel: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL'
  /** 风险分数 (0-100) */
  riskScore: number
  /** 风险因素 */
  riskFactors?: RiskFactor[]
  /** 预警建议 */
  suggestions?: string[]
  /** 评估时间 */
  assessmentTime?: string
  /** 历史评估记录 */
  history?: RiskAssessment[]
}

/** 风险因素 */
export interface RiskFactor {
  /** 因素名称 */
  factorName: string
  /** 因素描述 */
  description?: string
  /** 因素权重 */
  weight: number
  /** 因素值 */
  value: any
  /** 影响程度: POSITIVE-正面, NEGATIVE-负面, NEUTRAL-中性 */
  impact: 'POSITIVE' | 'NEGATIVE' | 'NEUTRAL'
}

/** 招生数据看板请求 */
export interface EnrollmentDashboardParams {
  /** 年份，如2025 */
  year: number
}

/** 教学质量看板请求 */
export interface TeachingQualityDashboardParams {
  /** 学期，如2025-1 */
  semester: string
}

/** 就业数据看板请求 */
export interface EmploymentDashboardParams {
  /** 毕业年份，如2025 */
  year: number
}

/** 财务数据看板请求 */
export interface FinanceDashboardParams {
  /** 年份，如2025 */
  year: number
}

/** 自定义看板请求 */
export interface CustomDashboardParams {
  /** 看板编码 */
  dashboardCode: string
  /** 查询参数 */
  params: Record<string, any>
}

/** 挂科风险评估请求 */
export interface FailRiskParams {
  /** 学生ID */
  studentId: number
  /** 学期，如2025-1 */
  semester: string
}

/** 辍学风险评估请求 */
export interface DropoutRiskParams {
  /** 学生ID */
  studentId: number
  /** 学期，如2025-1 */
  semester: string
}

/** 就业困难风险评估请求 */
export interface EmploymentRiskParams {
  /** 学生ID */
  studentId: number
}

/** 综合风险评估请求 */
export interface ComprehensiveAssessmentParams {
  /** 学生ID */
  studentId: number
  /** 学期，如2025-1 */
  semester: string
}

/** 批量风险评估请求 */
export interface BatchAssessmentParams {
  /** 学生ID列表 */
  studentIds: number[]
  /** 学期，如2025-1 */
  semester: string
}

/** 高风险学生列表请求 */
export interface HighRiskStudentsParams {
  /** 学期，如2025-1 */
  semester: string
  /** 风险类型：FAIL-挂科，DROPOUT-辍学，EMPLOYMENT-就业 */
  riskType: 'FAIL' | 'DROPOUT' | 'EMPLOYMENT'
  /** 风险等级：LOW-低，MEDIUM-中，HIGH-高，CRITICAL-极高 */
  riskLevel: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL'
}

// ==================== BI仪表盘管理 API (BiDashboardController) ====================

/**
 * 获取招生数据看板
 */
export function getEnrollmentDashboard(year: number): Promise<DashboardData> {
  return get<DashboardData>(`/data/bi-dashboard/enrollment/${year}`)
}

/**
 * 获取教学质量看板
 */
export function getTeachingQualityDashboard(semester: string): Promise<DashboardData> {
  return get<DashboardData>(`/data/bi-dashboard/teaching-quality/${semester}`)
}

/**
 * 获取就业数据看板
 */
export function getEmploymentDashboard(year: number): Promise<DashboardData> {
  return get<DashboardData>(`/data/bi-dashboard/employment/${year}`)
}

/**
 * 获取财务数据看板
 */
export function getFinanceDashboard(year: number): Promise<DashboardData> {
  return get<DashboardData>(`/data/bi-dashboard/finance/${year}`)
}

/**
 * 获取自定义看板数据
 */
export function getCustomDashboard(
  dashboardCode: string,
  params: Record<string, any>
): Promise<DashboardData> {
  return post<DashboardData>(`/data/bi-dashboard/custom/${dashboardCode}`, params)
}

/**
 * 刷新看板缓存
 */
export function refreshDashboardCache(dashboardCode: string): Promise<void> {
  return post<void>(`/data/bi-dashboard/refresh/${dashboardCode}`)
}

// ==================== 风险评估管理 API (RiskAssessmentController) ====================

/**
 * 评估挂科风险
 */
export function assessFailRisk(studentId: number, semester: string): Promise<RiskAssessment> {
  return get<RiskAssessment>(`/data/risk-assessment/fail-risk/${studentId}`, { semester })
}

/**
 * 评估辍学风险
 */
export function assessDropoutRisk(studentId: number, semester: string): Promise<RiskAssessment> {
  return get<RiskAssessment>(`/data/risk-assessment/dropout-risk/${studentId}`, { semester })
}

/**
 * 评估就业困难风险
 */
export function assessEmploymentRisk(studentId: number): Promise<RiskAssessment> {
  return get<RiskAssessment>(`/data/risk-assessment/employment-risk/${studentId}`)
}

/**
 * 综合风险评估
 */
export function comprehensiveAssessment(
  studentId: number,
  semester: string
): Promise<RiskAssessment> {
  return get<RiskAssessment>(`/data/risk-assessment/comprehensive/${studentId}`, { semester })
}

/**
 * 批量风险评估
 */
export function batchAssessment(
  studentIds: number[],
  semester: string
): Promise<RiskAssessment[]> {
  return post<RiskAssessment[]>('/data/risk-assessment/batch', studentIds, {
    params: { semester }
  })
}

/**
 * 获取高风险学生列表
 */
export function getHighRiskStudents(
  semester: string,
  riskType: 'FAIL' | 'DROPOUT' | 'EMPLOYMENT',
  riskLevel: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL'
): Promise<RiskAssessment[]> {
  return get<RiskAssessment[]>('/data/risk-assessment/high-risk-students', {
    semester,
    riskType,
    riskLevel
  })
}

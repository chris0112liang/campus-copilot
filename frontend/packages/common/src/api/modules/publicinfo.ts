/**
 * 公共信息API模块
 *
 * @author BaSui 😎
 * @date 2025-10-23
 * @description 对接后端 smart-campus-public 模块 - 28个API（无需登录）
 */

import request from '../request'

// ==================== 类型定义 ====================

/**
 * 分页查询参数
 */
export interface PageQuery {
  page: number
  size: number
}

/**
 * 分页响应
 */
export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

// ==================== 公开文件相关类型 ====================

/**
 * 公开文件实体
 */
export interface PublicDocument {
  id: number
  title: string
  category: string // 政策文件/规章制度/年度报告
  year: number
  publishDate: string
  content: string
  fileUrl?: string
  attachments?: string
  isTop: boolean
  viewCount: number
  downloadCount: number
  createTime: string
}

export interface PublicDocumentQueryDTO extends PageQuery {
  title?: string
  category?: string
  year?: number
}

// ==================== 招生信息相关类型 ====================

/**
 * 招生信息实体
 */
export interface RecruitmentInfo {
  id: number
  title: string
  category: string // 招生计划/录取结果/咨询渠道
  year: number
  publishDate: string
  content: string
  fileUrl?: string
  attachments?: string
  isTop: boolean
  viewCount: number
  createTime: string
}

export interface RecruitmentInfoQueryDTO extends PageQuery {
  title?: string
  category?: string
  year?: number
}

// ==================== 财务公开相关类型 ====================

/**
 * 财务公开信息实体
 */
export interface FinancePublic {
  id: number
  title: string
  year: number
  type: string // 预算/决算/收费标准
  publishDate: string
  content: string
  fileUrl?: string
  attachments?: string
  isTop: boolean
  viewCount: number
  createTime: string
}

export interface FinancePublicQueryDTO extends PageQuery {
  title?: string
  type?: string
  year?: number
}

// ==================== FAQ相关类型 ====================

/**
 * 常见问题实体
 */
export interface PublicFaq {
  id: number
  question: string
  answer: string
  category: string // 招生/教学/生活/就业
  viewCount: number
  helpfulCount: number
  createTime: string
}

export interface PublicFaqQueryDTO extends PageQuery {
  keyword?: string
  category?: string
}

// ==================== API接口定义 ====================

/**
 * 公开文件API（6个接口）
 */
export const publicDocumentApi = {
  /**
   * 分页查询公开文件
   * @param params 查询参数
   */
  page: (params: PublicDocumentQueryDTO) =>
    request.get<PageResult<PublicDocument>>('/api/public/documents/page', { params }),

  /**
   * 查询文件详情（自动增加浏览次数）
   * @param id 文件ID
   */
  detail: (id: number) =>
    request.get<PublicDocument>(`/api/public/documents/${id}`),

  /**
   * 查询最新文件
   * @param limit 数量限制，默认10
   */
  latest: (limit = 10) =>
    request.get<PublicDocument[]>('/api/public/documents/latest', { params: { limit } }),

  /**
   * 查询置顶文件
   */
  top: () =>
    request.get<PublicDocument[]>('/api/public/documents/top'),

  /**
   * 按类别查询文件
   * @param category 文件类别
   */
  byCategory: (category: string) =>
    request.get<PublicDocument[]>(`/api/public/documents/category/${category}`),

  /**
   * 记录下载次数
   * @param id 文件ID
   */
  download: (id: number) =>
    request.post(`/api/public/documents/${id}/download`)
}

/**
 * 招生信息API（7个接口）
 */
export const recruitmentInfoApi = {
  /**
   * 分页查询招生信息
   */
  page: (params: RecruitmentInfoQueryDTO) =>
    request.get<PageResult<RecruitmentInfo>>('/api/public/recruitment/page', { params }),

  /**
   * 查询招生信息详情（自动增加浏览次数）
   */
  detail: (id: number) =>
    request.get<RecruitmentInfo>(`/api/public/recruitment/${id}`),

  /**
   * 查询最新招生信息
   */
  latest: (limit = 10) =>
    request.get<RecruitmentInfo[]>('/api/public/recruitment/latest', { params: { limit } }),

  /**
   * 查询置顶招生信息
   */
  top: () =>
    request.get<RecruitmentInfo[]>('/api/public/recruitment/top'),

  /**
   * 获取可用年份列表
   */
  years: () =>
    request.get<number[]>('/api/public/recruitment/years'),

  /**
   * 按年份查询招生信息
   */
  byYear: (year: number) =>
    request.get<RecruitmentInfo[]>(`/api/public/recruitment/year/${year}`),

  /**
   * 按类别查询招生信息
   */
  byCategory: (category: string) =>
    request.get<RecruitmentInfo[]>(`/api/public/recruitment/category/${category}`)
}

/**
 * 财务公开API（7个接口）
 */
export const financePublicApi = {
  /**
   * 分页查询财务公开信息
   */
  page: (params: FinancePublicQueryDTO) =>
    request.get<PageResult<FinancePublic>>('/api/public/finance/page', { params }),

  /**
   * 查询财务公开详情（自动增加浏览次数）
   */
  detail: (id: number) =>
    request.get<FinancePublic>(`/api/public/finance/${id}`),

  /**
   * 查询最新财务信息
   */
  latest: (limit = 10) =>
    request.get<FinancePublic[]>('/api/public/finance/latest', { params: { limit } }),

  /**
   * 查询置顶财务信息
   */
  top: () =>
    request.get<FinancePublic[]>('/api/public/finance/top'),

  /**
   * 获取可用年度列表
   */
  years: () =>
    request.get<number[]>('/api/public/finance/years'),

  /**
   * 按年度查询财务信息
   */
  byYear: (year: number) =>
    request.get<FinancePublic[]>(`/api/public/finance/year/${year}`),

  /**
   * 按类型查询财务信息
   */
  byType: (type: string) =>
    request.get<FinancePublic[]>(`/api/public/finance/type/${type}`)
}

/**
 * 常见问题API（5个接口）
 */
export const publicFaqApi = {
  /**
   * 分页查询FAQ
   */
  page: (params: PublicFaqQueryDTO) =>
    request.get<PageResult<PublicFaq>>('/api/public/faq/page', { params }),

  /**
   * 查询FAQ详情（自动增加浏览次数）
   */
  detail: (id: number) =>
    request.get<PublicFaq>(`/api/public/faq/${id}`),

  /**
   * 按类别查询FAQ
   */
  byCategory: (category: string) =>
    request.get<PublicFaq[]>(`/api/public/faq/category/${category}`),

  /**
   * 查询热门FAQ（按浏览次数排序）
   */
  hot: (limit = 10) =>
    request.get<PublicFaq[]>('/api/public/faq/hot', { params: { limit } }),

  /**
   * 标记FAQ为有帮助
   */
  markHelpful: (id: number) =>
    request.post(`/api/public/faq/${id}/helpful`)
}

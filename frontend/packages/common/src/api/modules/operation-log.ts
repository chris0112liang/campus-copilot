/**
 * 操作日志API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 操作日志查询接口（严格对齐后端OperationLogController）
 */

import { get } from '../request'
import type { PageParams, PageResult } from '../../types'

/**
 * 操作日志信息（字段名与后端OperationLog实体完全一致）
 */
export interface OperationLog {
  /** 日志ID */
  id: number
  /** 操作模块（如：用户管理、课程管理） */
  module: string
  /** 操作类型（QUERY/INSERT/UPDATE/DELETE/IMPORT/EXPORT/OTHER） */
  operationType: string
  /** 操作描述 */
  description?: string
  /** 操作人用户名 */
  operator?: string
  /** HTTP请求方法（GET/POST/PUT/DELETE） */
  requestMethod?: string
  /** 请求URL */
  requestUrl?: string
  /** 请求参数（JSON格式） */
  requestParams?: string
  /** 响应结果（JSON格式） */
  responseData?: string
  /** 操作IP地址 */
  ip?: string
  /** 执行状态（SUCCESS/FAIL） */
  status?: string
  /** 错误信息（失败时记录） */
  errorMessage?: string
  /** 执行时长（毫秒） */
  executionTime?: number
  /** 创建时间 */
  createTime?: string
  /** 更新时间 */
  updateTime?: string
}

/**
 * 分页查询操作日志
 *
 * @param params 分页参数（严格对齐后端Controller参数）
 * @returns 分页结果
 * @see com.smartcampus.system.controller.OperationLogController#pageQuery
 */
export function getOperationLogList(params: PageParams & {
  /** 操作模块 */
  module?: string
  /** 操作人用户名 */
  operator?: string
  /** 执行状态 */
  status?: string
}): Promise<PageResult<OperationLog>> {
  return get<PageResult<OperationLog>>('/api/logs/operation', params)
}

/**
 * 根据ID查询操作日志详情
 *
 * @param id 日志ID
 * @returns 日志详情
 * @see com.smartcampus.system.controller.OperationLogController#getById
 */
export function getOperationLogById(id: number): Promise<OperationLog> {
  return get<OperationLog>(`/api/logs/operation/${id}`)
}

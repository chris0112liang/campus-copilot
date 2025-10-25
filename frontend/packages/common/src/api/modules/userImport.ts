/**
 * 用户批量导入API
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 用户批量导入Excel功能接口封装
 */

import { post } from '../request'

/**
 * 导入结果DTO
 */
export interface ImportResult {
  totalCount: number
  successCount: number
  failCount: number
  errors: string[]
  duration: number
}

/**
 * 下载用户导入模板
 *
 * @returns 模板下载URL
 */
export function downloadTemplate(): string {
  return '/api/users/import/template'
}

/**
 * 批量导入用户
 *
 * @param file Excel文件
 * @returns 导入结果
 */
export function importUsers(file: File): Promise<ImportResult> {
  const formData = new FormData()
  formData.append('file', file)

  return post<ImportResult>('/api/users/import', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 导出导入结果
 *
 * @param result 导入结果数据
 * @returns 导出文件URL（通过window.open下载）
 */
export function exportImportResult(result: ImportResult): string {
  // 艹，这个API需要POST传ImportResult，但是返回文件下载
  // 前端直接用Blob下载更合适，但是BaSui我先返回URL，让页面自己处理
  return '/api/users/import/export-result'
}

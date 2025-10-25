/**
 * 文件管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 文件上传、下载、删除等功能接口封装
 */

import { get, post, del } from '../request'
import service from '../request'  // 艹，批量删除需要用到原始service
import type { PageResult } from '../../types'

/**
 * 文件信息VO
 */
export interface FileInfo {
  id: number
  fileName: string
  originalName: string
  filePath: string
  fileSize: number
  fileType: string
  fileExt: string
  storageType: string
  uploaderId: number
  uploaderName: string
  businessType?: string
  businessId?: number
  status: number
  createTime: string
  updateTime: string
}

/**
 * 文件上传参数
 */
export interface FileUploadParams {
  businessType?: string
  businessId?: number
}

/**
 * 上传单个文件
 *
 * @param file 文件对象
 * @param params 上传参数（业务类型、业务ID）
 * @returns 文件信息
 */
export function uploadFile(
  file: File,
  params?: FileUploadParams
): Promise<FileInfo> {
  const formData = new FormData()
  formData.append('file', file)

  if (params?.businessType) {
    formData.append('businessType', params.businessType)
  }
  if (params?.businessId) {
    formData.append('businessId', params.businessId.toString())
  }

  return post<FileInfo>('/api/files/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 批量上传文件
 *
 * @param files 文件数组
 * @param params 上传参数
 * @returns 文件信息列表
 */
export function uploadFiles(
  files: File[],
  params?: FileUploadParams
): Promise<FileInfo[]> {
  const formData = new FormData()

  files.forEach(file => {
    formData.append('files', file)
  })

  if (params?.businessType) {
    formData.append('businessType', params.businessType)
  }
  if (params?.businessId) {
    formData.append('businessId', params.businessId.toString())
  }

  return post<FileInfo[]>('/api/files/upload/batch', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 下载文件
 *
 * @param fileId 文件ID
 * @returns 文件下载URL
 */
export function downloadFile(fileId: number): string {
  return `/api/files/${fileId}`
}

/**
 * 删除文件
 *
 * @param fileId 文件ID
 * @returns Promise<void>
 */
export function deleteFile(fileId: number): Promise<void> {
  return del<void>(`/api/files/${fileId}`)
}

/**
 * 批量删除文件
 *
 * @param fileIds 文件ID数组
 * @returns Promise<void>
 */
export function deleteFiles(fileIds: number[]): Promise<void> {
  // 艹，后端用的DELETE + @RequestBody，得用service.delete并传data
  return service.delete('/api/files/batch', { data: fileIds })
}

/**
 * 获取文件详情
 *
 * @param fileId 文件ID
 * @returns 文件信息
 */
export function getFileInfo(fileId: number): Promise<FileInfo> {
  return get<FileInfo>(`/api/files/info/${fileId}`)
}

/**
 * 分页查询文件
 *
 * @param params 查询参数
 * @returns 分页结果
 */
export function pageFiles(params: {
  pageNum: number
  pageSize: number
  businessType?: string
}): Promise<PageResult<FileInfo>> {
  return get<PageResult<FileInfo>>('/api/files/page', params)
}

/**
 * 根据业务查询文件列表
 *
 * @param businessType 业务类型
 * @param businessId 业务ID
 * @returns 文件列表
 */
export function listByBusiness(
  businessType: string,
  businessId: number
): Promise<FileInfo[]> {
  return get<FileInfo[]>('/api/files/business', { businessType, businessId })
}

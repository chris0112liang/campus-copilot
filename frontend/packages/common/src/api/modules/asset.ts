/**
 * 资产管理API
 *
 * @author BaSui
 * @date 2025-10-24
 * @description 资产台账、借用、采购、维修、盘点、报废、折旧等接口（与后端asset模块7个Controller完全对齐）
 */

import { get, post, put, del } from '../request'
import type { PageParams, PageResult } from '../../types'

// ==================== 类型定义 ====================

/** 资产信息 */
export interface Asset {
  id: number
  assetCode: string
  assetName: string
  category: string
  model?: string
  specifications?: string
  purchaseDate?: string
  purchasePrice?: number
  currentValue?: number
  status: 'IDLE' | 'IN_USE' | 'MAINTENANCE' | 'SCRAPPED'
  location?: string
  departmentId?: number
  departmentName?: string
  managerId?: number
  managerName?: string
}

/** 资产查询参数 */
export interface AssetQueryParams extends PageParams {
  assetCode?: string
  assetName?: string
  category?: string
  status?: string
  departmentId?: number
  locationLike?: string
}

/** 资产创建请求 */
export interface AssetCreateDTO {
  assetCode?: string
  assetName: string
  category: string
  model?: string
  specifications?: string
  purchaseDate: string
  purchasePrice: number
  location?: string
  departmentId: number
  managerId?: number
}

/** 资产更新请求 */
export interface AssetUpdateDTO {
  assetName?: string
  category?: string
  model?: string
  specifications?: string
  location?: string
  departmentId?: number
  managerId?: number
  status?: string
}

/** 借用申请 */
export interface AssetBorrow {
  id: number
  assetId: number
  assetName?: string
  borrowerId: number
  borrowerName?: string
  borrowDate?: string
  expectedReturnDate: string
  actualReturnDate?: string
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'RETURNED'
  remark?: string
}

/** 借用创建请求 */
export interface BorrowCreateDTO {
  assetId: number
  borrowDate: string
  expectedReturnDate: string
  purpose?: string
  remark?: string
}

/** 采购申请 */
export interface AssetPurchase {
  id: number
  purchaseNo?: string
  assetName: string
  category: string
  quantity: number
  estimatedPrice: number
  applicantId?: number
  applicantName?: string
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'ORDERED' | 'RECEIVED'
  applyDate?: string
  approveDate?: string
  remark?: string
}

/** 采购创建请求 */
export interface PurchaseCreateDTO {
  assetName: string
  category: string
  model?: string
  specifications?: string
  quantity: number
  estimatedPrice: number
  urgency?: string
  purpose?: string
  remark?: string
}

/** 采购更新请求 */
export interface PurchaseUpdateDTO {
  id?: number
  assetName?: string
  category?: string
  quantity?: number
  estimatedPrice?: number
  urgency?: string
  purpose?: string
  remark?: string
}

/** 维修申请 */
export interface AssetMaintenance {
  id: number
  assetId: number
  assetName?: string
  faultDescription: string
  status: 'PENDING' | 'ASSIGNED' | 'IN_PROGRESS' | 'COMPLETED' | 'ACCEPTED'
  technicianId?: number
  technicianName?: string
  cost?: number
  repairDate?: string
  completeDate?: string
}

/** 维修创建请求 */
export interface MaintenanceCreateDTO {
  assetId: number
  faultDescription: string
  urgency?: string
  remark?: string
}

/** 盘点任务 */
export interface AssetInventory {
  id: number
  inventoryNo?: string
  inventoryName: string
  startDate: string
  endDate?: string
  status: 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED'
  totalCount?: number
  checkedCount?: number
  surplusCount?: number
  deficitCount?: number
  remark?: string
}

/** 盘点创建请求 */
export interface InventoryCreateDTO {
  inventoryName: string
  startDate: string
  endDate?: string
  scope?: string
  remark?: string
}

/** 盘点明细请求 */
export interface InventoryDetailDTO {
  assetId: number
  actualStatus?: string
  actualLocation?: string
  remark?: string
}

/** 报废申请 */
export interface AssetScrap {
  id: number
  assetId: number
  assetName?: string
  scrapReason: string
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'DISPOSED'
  applyDate?: string
  approveDate?: string
  disposalMethod?: string
  disposalValue?: number
}

/** 报废创建请求 */
export interface ScrapCreateDTO {
  assetId: number
  scrapReason: string
  estimatedResidualValue?: number
  remark?: string
}

/** 折旧记录 */
export interface AssetDepreciation {
  id: number
  assetId: number
  depreciationDate: string
  depreciationAmount: number
  accumulatedDepreciation: number
  netValue: number
}

/** 折旧配置 */
export interface DepreciationConfigDTO {
  assetId: number
  depreciationMethod: 'STRAIGHT_LINE' | 'DECLINING_BALANCE'
  usefulLife: number
  residualRate?: number
}

/** 资产统计 */
export interface AssetStatistics {
  totalAssets: number
  totalValue: number
  idleAssets: number
  inUseAssets: number
  maintenanceAssets: number
  scrappedAssets: number
}

/** 借用统计 */
export interface BorrowStatistics {
  totalBorrows: number
  pendingBorrows: number
  approvedBorrows: number
  overdueReturns: number
}

/** 采购统计 */
export interface PurchaseStatistics {
  totalPurchases: number
  pendingApprovals: number
  totalAmount: number
  completedThisMonth: number
}

/** 维修统计 */
export interface MaintenanceStatistics {
  totalMaintenances: number
  pendingMaintenances: number
  completedThisMonth: number
  totalCost: number
}

/** 报废统计 */
export interface ScrapStatistics {
  totalScraps: number
  pendingScraps: number
  disposedThisYear: number
  totalRecoveryValue: number
}

// ==================== 资产台账管理 API (AssetController) ====================

/**
 * 创建资产
 */
export function createAsset(data: AssetCreateDTO): Promise<number> {
  return post<number>('/api/asset', data)
}

/**
 * 更新资产信息
 */
export function updateAsset(id: number, data: AssetUpdateDTO): Promise<void> {
  return put<void>(`/api/asset/${id}`, data)
}

/**
 * 删除资产
 */
export function deleteAsset(id: number): Promise<void> {
  return del<void>(`/api/asset/${id}`)
}

/**
 * 根据ID查询资产详情
 */
export function getAssetById(id: number): Promise<Asset> {
  return get<Asset>(`/api/asset/${id}`)
}

/**
 * 分页查询资产列表
 */
export function getAssetList(params: AssetQueryParams): Promise<PageResult<Asset>> {
  return get<PageResult<Asset>>('/api/asset', params)
}

/**
 * 导出资产数据
 */
export function exportAssets(params: AssetQueryParams): Promise<Asset[]> {
  return get<Asset[]>('/api/asset/export', params)
}

/**
 * 批量导入资产
 */
export function importAssets(file: File): Promise<any> {
  const formData = new FormData()
  formData.append('file', file)
  return post<any>('/api/asset/import', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/**
 * 资产统计信息
 */
export function getAssetStatistics(): Promise<AssetStatistics> {
  return get<AssetStatistics>('/api/asset/statistics')
}

/**
 * 根据分类统计资产
 */
export function getAssetsByCategory(): Promise<Record<string, number>> {
  return get<Record<string, number>>('/api/asset/statistics/category')
}

/**
 * 根据部门统计资产
 */
export function getAssetsByDepartment(): Promise<Array<Record<string, any>>> {
  return get<Array<Record<string, any>>>('/api/asset/statistics/department')
}

// ==================== 设备借用管理 API (AssetBorrowController) ====================

/**
 * 提交借用申请
 */
export function createBorrow(data: BorrowCreateDTO): Promise<number> {
  return post<number>('/api/asset/borrow', data)
}

/**
 * 审批借用申请
 */
export function approveBorrow(id: number, remark?: string): Promise<void> {
  return post<void>(`/api/asset/borrow/${id}/approve`, null, { params: { remark } })
}

/**
 * 驳回借用申请
 */
export function rejectBorrow(id: number, reason: string): Promise<void> {
  return post<void>(`/api/asset/borrow/${id}/reject`, null, { params: { reason } })
}

/**
 * 归还设备
 */
export function returnAsset(id: number): Promise<void> {
  return post<void>(`/api/asset/borrow/${id}/return`)
}

/**
 * 续借申请
 */
export function renewBorrow(id: number, newReturnDate: string): Promise<void> {
  return post<void>(`/api/asset/borrow/${id}/renew`, null, { params: { newReturnDate } })
}

/**
 * 查询借用详情
 */
export function getBorrowDetail(id: number): Promise<AssetBorrow> {
  return get<AssetBorrow>(`/api/asset/borrow/${id}`)
}

/**
 * 查询借用列表
 */
export function getBorrowList(params: PageParams): Promise<PageResult<AssetBorrow>> {
  return get<PageResult<AssetBorrow>>('/api/asset/borrow', params)
}

/**
 * 查询个人借用记录
 */
export function getMyBorrows(pageNum: number = 1, pageSize: number = 10): Promise<PageResult<AssetBorrow>> {
  return get<PageResult<AssetBorrow>>('/api/asset/borrow/my', { pageNum, pageSize })
}

/**
 * 查询逾期未还列表
 */
export function getOverdueBorrows(): Promise<AssetBorrow[]> {
  return get<AssetBorrow[]>('/api/asset/borrow/overdue')
}

/**
 * 借用统计
 */
export function getBorrowStatistics(): Promise<BorrowStatistics> {
  return get<BorrowStatistics>('/api/asset/borrow/statistics')
}

// ==================== 采购管理 API (AssetPurchaseController) ====================

/**
 * 创建采购申请
 */
export function createPurchase(data: PurchaseCreateDTO): Promise<number> {
  return post<number>('/api/asset/purchase', data)
}

/**
 * 审批采购申请
 */
export function approvePurchase(id: number, remark?: string): Promise<void> {
  return post<void>(`/api/asset/purchase/${id}/approve`, null, { params: { remark } })
}

/**
 * 驳回采购申请
 */
export function rejectPurchase(id: number, reason: string): Promise<void> {
  return post<void>(`/api/asset/purchase/${id}/reject`, null, { params: { reason } })
}

/**
 * 更新采购申请
 */
export function updatePurchase(id: number, data: PurchaseUpdateDTO): Promise<void> {
  return put<void>(`/api/asset/purchase/${id}`, data)
}

/**
 * 查询采购详情
 */
export function getPurchaseDetail(id: number): Promise<AssetPurchase> {
  return get<AssetPurchase>(`/api/asset/purchase/${id}`)
}

/**
 * 分页查询采购列表
 */
export function getPurchaseList(params: PageParams): Promise<PageResult<AssetPurchase>> {
  return get<PageResult<AssetPurchase>>('/api/asset/purchase', params)
}

/**
 * 查询待审批采购
 */
export function getPendingPurchases(): Promise<AssetPurchase[]> {
  return get<AssetPurchase[]>('/api/asset/purchase/pending')
}

/**
 * 采购统计
 */
export function getPurchaseStatistics(startDate?: string, endDate?: string): Promise<PurchaseStatistics> {
  return get<PurchaseStatistics>('/api/asset/purchase/statistics', { startDate, endDate })
}

/**
 * 导出采购记录
 */
export function exportPurchases(params: any): Promise<string> {
  return get<string>('/api/asset/purchase/export', params)
}

// ==================== 设备维修管理 API (AssetMaintenanceController) ====================

/**
 * 提交维修申请
 */
export function createMaintenance(data: MaintenanceCreateDTO): Promise<number> {
  return post<number>('/api/asset/maintenance', data)
}

/**
 * 派单维修
 */
export function assignMaintenance(id: number, technicianId: number): Promise<void> {
  return post<void>(`/api/asset/maintenance/${id}/assign`, null, { params: { technicianId } })
}

/**
 * 完成维修
 */
export function completeMaintenance(id: number, cost: number, description: string): Promise<void> {
  return post<void>(`/api/asset/maintenance/${id}/complete`, null, {
    params: { cost, description }
  })
}

/**
 * 验收维修
 */
export function acceptMaintenance(id: number): Promise<void> {
  return post<void>(`/api/asset/maintenance/${id}/accept`)
}

/**
 * 查询维修列表
 */
export function getMaintenanceList(params: PageParams): Promise<PageResult<AssetMaintenance>> {
  return get<PageResult<AssetMaintenance>>('/api/asset/maintenance', params)
}

/**
 * 查询维修详情
 */
export function getMaintenanceDetail(id: number): Promise<AssetMaintenance> {
  return get<AssetMaintenance>(`/api/asset/maintenance/${id}`)
}

/**
 * 查询待派单维修
 */
export function getPendingMaintenances(): Promise<AssetMaintenance[]> {
  return get<AssetMaintenance[]>('/api/asset/maintenance/pending')
}

/**
 * 查询个人维修任务
 */
export function getMyMaintenances(): Promise<AssetMaintenance[]> {
  return get<AssetMaintenance[]>('/api/asset/maintenance/my')
}

/**
 * 维修统计
 */
export function getMaintenanceStatistics(): Promise<MaintenanceStatistics> {
  return get<MaintenanceStatistics>('/api/asset/maintenance/statistics')
}

// ==================== 资产盘点管理 API (AssetInventoryController) ====================

/**
 * 创建盘点任务
 */
export function createInventory(data: InventoryCreateDTO): Promise<number> {
  return post<number>('/api/asset/inventory', data)
}

/**
 * 录入盘点明细
 */
export function addInventoryDetail(id: number, data: InventoryDetailDTO): Promise<void> {
  return post<void>(`/api/asset/inventory/${id}/detail`, data)
}

/**
 * 完成盘点
 */
export function completeInventory(id: number): Promise<void> {
  return put<void>(`/api/asset/inventory/${id}/complete`)
}

/**
 * 查询盘点任务详情
 */
export function getInventoryDetail(id: number): Promise<AssetInventory> {
  return get<AssetInventory>(`/api/asset/inventory/${id}`)
}

/**
 * 盘点任务列表
 */
export function getInventoryList(pageNum: number = 1, pageSize: number = 10): Promise<PageResult<AssetInventory>> {
  return get<PageResult<AssetInventory>>('/api/asset/inventory', { pageNum, pageSize })
}

/**
 * 查询盘点明细
 */
export function getInventoryDetails(inventoryId: number): Promise<Array<Record<string, any>>> {
  return get<Array<Record<string, any>>>(`/api/asset/inventory/${inventoryId}/details`)
}

/**
 * 生成盘点报告
 */
export function generateInventoryReport(id: number): Promise<string> {
  return get<string>(`/api/asset/inventory/${id}/report`)
}

/**
 * 处理盘盈盘亏
 */
export function handleInventoryDifference(id: number, data: any): Promise<void> {
  return post<void>(`/api/asset/inventory/${id}/handle-difference`, data)
}

// ==================== 资产报废管理 API (AssetScrapController) ====================

/**
 * 提交报废申请
 */
export function createScrap(data: ScrapCreateDTO): Promise<number> {
  return post<number>('/api/asset/scrap', data)
}

/**
 * 审批报废申请
 */
export function approveScrap(id: number, remark?: string): Promise<void> {
  return post<void>(`/api/asset/scrap/${id}/approve`, null, { params: { remark } })
}

/**
 * 驳回报废申请
 */
export function rejectScrap(id: number, reason: string): Promise<void> {
  return post<void>(`/api/asset/scrap/${id}/reject`, null, { params: { reason } })
}

/**
 * 处置报废资产
 */
export function disposeScrap(id: number, disposalMethod: string, disposalValue: number): Promise<void> {
  return post<void>(`/api/asset/scrap/${id}/dispose`, null, {
    params: { disposalMethod, disposalValue }
  })
}

/**
 * 查询报废列表
 */
export function getScrapList(params: PageParams): Promise<PageResult<AssetScrap>> {
  return get<PageResult<AssetScrap>>('/api/asset/scrap', params)
}

/**
 * 查询报废详情
 */
export function getScrapDetail(id: number): Promise<AssetScrap> {
  return get<AssetScrap>(`/api/asset/scrap/${id}`)
}

/**
 * 查询待审批报废
 */
export function getPendingScraps(): Promise<AssetScrap[]> {
  return get<AssetScrap[]>('/api/asset/scrap/pending')
}

/**
 * 报废统计
 */
export function getScrapStatistics(): Promise<ScrapStatistics> {
  return get<ScrapStatistics>('/api/asset/scrap/statistics')
}

// ==================== 资产折旧管理 API (AssetDepreciationController) ====================

/**
 * 计算单个资产折旧
 */
export function calculateDepreciation(assetId: number, date?: string): Promise<number> {
  return post<number>('/api/asset/depreciation/calculate', null, {
    params: { assetId, date }
  })
}

/**
 * 批量计算折旧（月度计提）
 */
export function batchCalculateDepreciation(date?: string): Promise<Record<string, any>> {
  return post<Record<string, any>>('/api/asset/depreciation/batch-calculate', null, {
    params: { date }
  })
}

/**
 * 查询资产折旧记录
 */
export function getDepreciationRecords(assetId: number): Promise<AssetDepreciation[]> {
  return get<AssetDepreciation[]>('/api/asset/depreciation', { assetId })
}

/**
 * 折旧统计（按年度）
 */
export function getDepreciationStatistics(year?: number): Promise<Record<string, any>> {
  return get<Record<string, any>>('/api/asset/depreciation/statistics', { year })
}

/**
 * 设置折旧配置
 */
export function setDepreciationConfig(data: DepreciationConfigDTO): Promise<void> {
  return post<void>('/api/asset/depreciation/config', data)
}

/**
 * 查询折旧配置
 */
export function getDepreciationConfig(assetId: number): Promise<DepreciationConfigDTO> {
  return get<DepreciationConfigDTO>(`/api/asset/depreciation/config/${assetId}`)
}

/**
 * 导出折旧报表
 */
export function exportDepreciationReport(startDate: string, endDate: string): Promise<string> {
  return get<string>('/api/asset/depreciation/export', { startDate, endDate })
}

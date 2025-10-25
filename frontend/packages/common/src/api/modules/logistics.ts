/**
 * 后勤管理API
 *
 * @author BaSui
 * @date 2025-10-24
 * @description 食堂、车辆、保洁、校医院等后勤服务接口（与后端logistics模块4个Controller完全对齐）
 */

import { get, post, put, del } from '../request'
import type { PageParams, PageResult } from '../../types'

// ==================== 类型定义 ====================

/** 食堂菜单 */
export interface CanteenMenu {
  id: number
  menuDate: string
  mealType: 'BREAKFAST' | 'LUNCH' | 'DINNER'
  dishName: string
  category?: string
  price?: number
  description?: string
  imageUrl?: string
  nutritionInfo?: string
  canteenId?: number
  canteenName?: string
  status: 'AVAILABLE' | 'SOLD_OUT'
}

/** 食堂菜单DTO */
export interface CanteenMenuDTO {
  menuDate: string
  mealType: 'BREAKFAST' | 'LUNCH' | 'DINNER'
  dishName: string
  category?: string
  price?: number
  description?: string
  canteenId?: number
}

/** 满意度调查 */
export interface CanteenSurvey {
  id: number
  userId: number
  userName?: string
  canteenId: number
  canteenName?: string
  menuId?: number
  dishName?: string
  tasteScore: number
  hygieneScore: number
  serviceScore: number
  overallScore: number
  comments?: string
  surveyDate: string
}

/** 满意度调查DTO */
export interface CanteenSurveyDTO {
  userId: number
  canteenId: number
  menuId?: number
  tasteScore: number
  hygieneScore: number
  serviceScore: number
  comments?: string
}

/** 满意度统计 */
export interface CanteenSurveyStatistics {
  canteenId: number
  canteenName?: string
  totalSurveys: number
  avgTasteScore: number
  avgHygieneScore: number
  avgServiceScore: number
  avgOverallScore: number
  satisfactionRate: number
  recentComments: string[]
}

/** 推荐菜品 */
export interface RecommendedDish {
  menuId: number
  dishName: string
  recommendReason: string
  score: number
  imageUrl?: string
  price?: number
}

/** 车辆信息 */
export interface Vehicle {
  id: number
  plateNumber: string
  vehicleType: 'SEDAN' | 'SUV' | 'VAN' | 'BUS' | 'TRUCK'
  brand?: string
  model?: string
  seats?: number
  purchaseDate?: string
  mileage?: number
  fuelType?: 'GASOLINE' | 'DIESEL' | 'ELECTRIC' | 'HYBRID'
  status: 'AVAILABLE' | 'IN_USE' | 'MAINTENANCE' | 'SCRAPPED'
  driverId?: number
  driverName?: string
  remarks?: string
}

/** 车辆DTO */
export interface VehicleDTO {
  plateNumber: string
  vehicleType: 'SEDAN' | 'SUV' | 'VAN' | 'BUS' | 'TRUCK'
  brand?: string
  model?: string
  seats?: number
  purchaseDate?: string
  fuelType?: 'GASOLINE' | 'DIESEL' | 'ELECTRIC' | 'HYBRID'
}

/** 车辆调度 */
export interface VehicleDispatch {
  id: number
  vehicleId: number
  plateNumber?: string
  applicantId: number
  applicantName?: string
  deptId?: number
  deptName?: string
  purpose: string
  destination?: string
  passengers?: number
  departureTime: string
  expectedReturnTime?: string
  actualReturnTime?: string
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'IN_USE' | 'COMPLETED' | 'CANCELLED'
  approverId?: number
  approverName?: string
  approvalComments?: string
  mileageStart?: number
  mileageEnd?: number
  fuelCost?: number
  applyDate: string
}

/** 车辆调度申请DTO */
export interface VehicleDispatchDTO {
  applicantId: number
  deptId?: number
  purpose: string
  destination?: string
  passengers?: number
  departureTime: string
  expectedReturnTime?: string
}

/** 保洁任务 */
export interface CleaningTask {
  id: number
  taskName: string
  taskType: 'ROUTINE' | 'SPECIAL' | 'EMERGENCY'
  buildingId?: number
  buildingName?: string
  floor?: string
  roomNumber?: string
  area?: string
  description?: string
  assigneeId?: number
  assigneeName?: string
  scheduledDate: string
  startTime?: string
  endTime?: string
  actualStartTime?: string
  actualEndTime?: string
  workload?: number
  status: 'PENDING' | 'ASSIGNED' | 'IN_PROGRESS' | 'COMPLETED' | 'VERIFIED'
  qualityScore?: number
  evaluatorId?: number
  evaluatorName?: string
  evaluationComments?: string
  imageUrls?: string[]
  createdAt?: string
}

/** 保洁任务DTO */
export interface CleaningTaskDTO {
  taskName: string
  taskType: 'ROUTINE' | 'SPECIAL' | 'EMERGENCY'
  buildingId?: number
  floor?: string
  roomNumber?: string
  description?: string
  scheduledDate: string
  workload?: number
}

/** 保洁任务查询参数 */
export interface CleaningTaskQueryDTO extends PageParams {
  assigneeId?: number
  status?: string
  taskType?: string
  startDate?: string
  endDate?: string
}

/** 保洁统计 */
export interface CleaningStatistics {
  totalTasks: number
  completedTasks: number
  pendingTasks: number
  inProgressTasks: number
  completionRate: number
  averageScore: number
  avgWorkload: number
}

/** 工作量报告 */
export interface WorkloadReport {
  assigneeId: number
  assigneeName: string
  totalTasks: number
  completedTasks: number
  totalWorkload: number
  avgQualityScore: number
  period: string
}

/** 就诊记录 */
export interface ClinicVisit {
  id: number
  patientId: number
  patientName?: string
  patientType: 'STUDENT' | 'TEACHER' | 'STAFF'
  gender?: 'MALE' | 'FEMALE'
  age?: number
  symptoms?: string
  diagnosis?: string
  treatment?: string
  prescriptions?: string
  fee?: number
  doctorId?: number
  doctorName?: string
  visitDate: string
  followUpDate?: string
  remarks?: string
}

/** 就诊登记DTO */
export interface ClinicVisitDTO {
  patientId: number
  patientType: 'STUDENT' | 'TEACHER' | 'STAFF'
  symptoms?: string
  diagnosis?: string
  treatment?: string
  prescriptions?: string
  fee?: number
  doctorId?: number
  followUpDate?: string
}

/** 就诊查询参数 */
export interface ClinicVisitQueryDTO extends PageParams {
  patientId?: number
  doctorId?: number
  startDate?: string
  endDate?: string
}

/** 药品信息 */
export interface ClinicMedicine {
  id: number
  medicineName: string
  category?: string
  specification?: string
  manufacturer?: string
  batchNumber?: string
  quantity: number
  unit?: string
  price?: number
  expiryDate?: string
  storageLocation?: string
  lowStockThreshold?: number
  status: 'IN_STOCK' | 'LOW_STOCK' | 'OUT_OF_STOCK' | 'EXPIRED'
  remarks?: string
}

/** 药品DTO */
export interface ClinicMedicineDTO {
  medicineName: string
  category?: string
  specification?: string
  manufacturer?: string
  batchNumber?: string
  quantity: number
  unit?: string
  price?: number
  expiryDate?: string
  storageLocation?: string
  lowStockThreshold?: number
}

/** 药品查询参数 */
export interface ClinicMedicineQueryDTO extends PageParams {
  keyword?: string
  category?: string
  status?: string
}

// ==================== 食堂管理 API (CanteenController) ====================

/**
 * 创建菜单
 */
export function createCanteenMenu(data: CanteenMenuDTO): Promise<number> {
  return post<number>('/api/logistics/canteen/menus', data)
}

/**
 * 更新菜单
 */
export function updateCanteenMenu(id: number, data: CanteenMenuDTO): Promise<void> {
  return put<void>(`/api/logistics/canteen/menus/${id}`, data)
}

/**
 * 查询菜单列表
 */
export function listCanteenMenus(
  menuDate?: string,
  mealType?: string,
  canteenId?: number
): Promise<CanteenMenu[]> {
  return get<CanteenMenu[]>('/api/logistics/canteen/menus', { menuDate, mealType, canteenId })
}

/**
 * 提交满意度调查
 */
export function submitCanteenSurvey(data: CanteenSurveyDTO): Promise<number> {
  return post<number>('/api/logistics/canteen/surveys', data)
}

/**
 * 获取满意度统计
 */
export function getCanteenSurveyStatistics(
  canteenId?: number,
  startDate?: string,
  endDate?: string
): Promise<CanteenSurveyStatistics> {
  return get<CanteenSurveyStatistics>('/api/logistics/canteen/surveys/statistics', {
    canteenId,
    startDate,
    endDate
  })
}

/**
 * 查询我的调查记录
 */
export function listMyCanteenSurveys(userId: number): Promise<CanteenSurvey[]> {
  return get<CanteenSurvey[]>('/api/logistics/canteen/surveys/my', { userId })
}

/**
 * 智能推荐菜品
 */
export function recommendDishes(
  userId: number,
  mealType: string,
  limit: number = 5
): Promise<RecommendedDish[]> {
  return post<RecommendedDish[]>('/api/logistics/canteen/menus/recommend', null, {
    params: { userId, mealType, limit }
  })
}

// ==================== 车辆管理 API (VehicleController) ====================

/**
 * 新增车辆
 */
export function createVehicle(data: VehicleDTO): Promise<number> {
  return post<number>('/api/logistics/vehicles', data)
}

/**
 * 更新车辆信息
 */
export function updateVehicle(id: number, data: VehicleDTO): Promise<void> {
  return put<void>(`/api/logistics/vehicles/${id}`, data)
}

/**
 * 删除车辆
 */
export function deleteVehicle(id: number): Promise<void> {
  return del<void>(`/api/logistics/vehicles/${id}`)
}

/**
 * 查询车辆详情
 */
export function getVehicleById(id: number): Promise<Vehicle> {
  return get<Vehicle>(`/api/logistics/vehicles/${id}`)
}

/**
 * 查询车辆列表
 */
export function listVehicles(status?: string, vehicleType?: string): Promise<Vehicle[]> {
  return get<Vehicle[]>('/api/logistics/vehicles', { status, vehicleType })
}

/**
 * 申请用车
 */
export function applyForVehicle(data: VehicleDispatchDTO): Promise<number> {
  return post<number>('/api/logistics/vehicles/dispatch/apply', data)
}

/**
 * 批准调度
 */
export function approveDispatch(
  id: number,
  vehicleId: number,
  comments?: string
): Promise<void> {
  return put<void>(`/api/logistics/vehicles/dispatch/${id}/approve`, null, {
    params: { vehicleId, comments }
  })
}

/**
 * 拒绝调度
 */
export function rejectDispatch(id: number, comments: string): Promise<void> {
  return put<void>(`/api/logistics/vehicles/dispatch/${id}/reject`, null, {
    params: { comments }
  })
}

/**
 * 完成调度（归还车辆）
 */
export function completeDispatch(
  id: number,
  mileageEnd: number,
  fuelCost?: number
): Promise<void> {
  return put<void>(`/api/logistics/vehicles/dispatch/${id}/complete`, null, {
    params: { mileageEnd, fuelCost }
  })
}

// ==================== 保洁管理 API (CleaningController) ====================

/**
 * 创建保洁任务
 */
export function createCleaningTask(data: CleaningTaskDTO): Promise<number> {
  return post<number>('/api/logistics/cleaning/tasks', data)
}

/**
 * 分配任务
 */
export function assignCleaningTask(id: number, assigneeId: number): Promise<void> {
  return put<void>(`/api/logistics/cleaning/tasks/${id}/assign`, null, {
    params: { assigneeId }
  })
}

/**
 * 开始任务
 */
export function startCleaningTask(id: number): Promise<void> {
  return put<void>(`/api/logistics/cleaning/tasks/${id}/start`)
}

/**
 * 完成任务
 */
export function completeCleaningTask(id: number, imageUrls?: string[]): Promise<void> {
  return put<void>(`/api/logistics/cleaning/tasks/${id}/complete`, null, {
    params: { imageUrls: imageUrls?.join(',') }
  })
}

/**
 * 评价任务
 */
export function evaluateCleaningTask(
  id: number,
  qualityScore: number,
  evaluationComments?: string
): Promise<void> {
  return put<void>(`/api/logistics/cleaning/tasks/${id}/evaluate`, null, {
    params: { qualityScore, evaluationComments }
  })
}

/**
 * 查询任务列表
 */
export function listCleaningTasks(
  assigneeId?: number,
  status?: string,
  startDate?: string,
  endDate?: string
): Promise<CleaningTask[]> {
  return get<CleaningTask[]>('/api/logistics/cleaning/tasks', {
    assigneeId,
    status,
    startDate,
    endDate
  })
}

/**
 * 分页查询任务
 */
export function pageCleaningTasks(
  params: CleaningTaskQueryDTO
): Promise<PageResult<CleaningTask>> {
  return get<PageResult<CleaningTask>>('/api/logistics/cleaning/tasks/page', params)
}

/**
 * 获取任务统计
 */
export function getCleaningTaskStatistics(
  startDate?: string,
  endDate?: string
): Promise<CleaningStatistics> {
  return get<CleaningStatistics>('/api/logistics/cleaning/tasks/statistics', {
    startDate,
    endDate
  })
}

/**
 * 获取完成率
 */
export function getCleaningCompletionRate(
  assigneeId?: number,
  startDate?: string,
  endDate?: string
): Promise<number> {
  return get<number>('/api/logistics/cleaning/tasks/completion-rate', {
    assigneeId,
    startDate,
    endDate
  })
}

/**
 * 获取平均质量分数
 */
export function getCleaningAverageScore(
  assigneeId?: number,
  startDate?: string,
  endDate?: string
): Promise<number> {
  return get<number>('/api/logistics/cleaning/tasks/average-score', {
    assigneeId,
    startDate,
    endDate
  })
}

/**
 * 获取工作量报告
 */
export function getCleaningWorkloadReport(
  startDate?: string,
  endDate?: string
): Promise<WorkloadReport[]> {
  return get<WorkloadReport[]>('/api/logistics/cleaning/tasks/workload', {
    startDate,
    endDate
  })
}

// ==================== 校医院管理 API (ClinicController) ====================

/**
 * 就诊登记
 */
export function registerClinicVisit(data: ClinicVisitDTO): Promise<number> {
  return post<number>('/api/logistics/clinic/visits', data)
}

/**
 * 查询就诊详情
 */
export function getClinicVisitById(id: number): Promise<ClinicVisit> {
  return get<ClinicVisit>(`/api/logistics/clinic/visits/${id}`)
}

/**
 * 查询就诊记录
 */
export function listClinicVisits(params: ClinicVisitQueryDTO): Promise<PageResult<ClinicVisit>> {
  return get<PageResult<ClinicVisit>>('/api/logistics/clinic/visits', params)
}

/**
 * 新增药品
 */
export function createClinicMedicine(data: ClinicMedicineDTO): Promise<number> {
  return post<number>('/api/logistics/clinic/medicines', data)
}

/**
 * 更新药品信息
 */
export function updateClinicMedicine(id: number, data: ClinicMedicineDTO): Promise<void> {
  return put<void>(`/api/logistics/clinic/medicines/${id}`, data)
}

/**
 * 查询药品列表
 */
export function listClinicMedicines(
  params: ClinicMedicineQueryDTO
): Promise<PageResult<ClinicMedicine>> {
  return get<PageResult<ClinicMedicine>>('/api/logistics/clinic/medicines', params)
}

/**
 * 查询库存不足药品
 */
export function listLowStockMedicines(): Promise<ClinicMedicine[]> {
  return get<ClinicMedicine[]>('/api/logistics/clinic/medicines/low-stock')
}

/**
 * 查询即将过期药品
 */
export function listExpiringMedicines(days: number = 30): Promise<ClinicMedicine[]> {
  return get<ClinicMedicine[]>('/api/logistics/clinic/medicines/expiring', { days })
}

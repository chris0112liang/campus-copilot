/**
 * 宿舍管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 宿舍楼、房间、床位、分配、报修、调换、门禁、来访等接口封装
 */

import { get, post, put, del } from '../request'
import type { PageParams, PageResult } from '../../types'

// ==================== 宿舍楼管理 ====================

/**
 * 宿舍楼信息（字段名与后端DormBuilding实体完全一致）
 */
export interface DormBuilding {
  /** 宿舍楼ID */
  id: number
  /** 宿舍楼名称 */
  buildingName: string
  /** 宿舍楼编号 */
  buildingCode: string
  /** 性别限制（1-男生，2-女生，3-混合） */
  gender: number
  /** 楼层数 */
  floorCount: number
  /** 房间数 */
  roomCount: number
  /** 宿管姓名 */
  managerName?: string
  /** 宿管电话 */
  managerPhone?: string
  /** 地址 */
  address?: string
  /** 状态（1-正常，0-停用） */
  status: number
  /** 创建时间 */
  createTime?: string
  /** 更新时间 */
  updateTime?: string
}

/**
 * 分页查询宿舍楼
 *
 * @param params 分页参数
 * @returns 分页结果
 * @see com.smartcampus.dorm.controller.DormBuildingController#page
 */
export function pageDormBuildings(params: PageParams & {
  /** 宿舍楼名称（模糊搜索） */
  buildingName?: string
  /** 性别限制 */
  gender?: number
  /** 状态 */
  status?: number
}): Promise<PageResult<DormBuilding>> {
  return get<PageResult<DormBuilding>>('/api/dorm/buildings/page', params)
}

/**
 * 根据ID查询宿舍楼详情
 *
 * @param id 宿舍楼ID
 * @returns 宿舍楼详情
 * @see com.smartcampus.dorm.controller.DormBuildingController#getById
 */
export function getDormBuilding(id: number): Promise<DormBuilding> {
  return get<DormBuilding>(`/api/dorm/buildings/${id}`)
}

/**
 * 新增宿舍楼
 *
 * @param data 宿舍楼数据
 * @returns 宿舍楼ID
 * @see com.smartcampus.dorm.controller.DormBuildingController#add
 */
export function createBuilding(data: Partial<DormBuilding>): Promise<number> {
  return post<number>('/api/dorm/buildings', data)
}

/**
 * 更新宿舍楼
 *
 * @param data 宿舍楼数据（必须包含id）
 * @returns void
 * @see com.smartcampus.dorm.controller.DormBuildingController#update
 */
export function updateBuilding(data: DormBuilding): Promise<void> {
  return put<void>('/api/dorm/buildings', data)
}

/**
 * 删除宿舍楼
 *
 * @param id 宿舍楼ID
 * @returns void
 * @see com.smartcampus.dorm.controller.DormBuildingController#delete
 */
export function deleteBuilding(id: number): Promise<void> {
  return del<void>(`/api/dorm/buildings/${id}`)
}


// ==================== 宿舍房间管理 ====================

export interface DormRoom {
  id: number
  buildingId: number
  buildingName: string
  roomNumber: string
  floor: number
  roomType: string
  capacity: number
  currentCount: number
  gender: string // MALE/FEMALE/MIXED
  status: number
  createTime: string
  updateTime: string
}

export function listRooms(buildingId?: number): Promise<DormRoom[]> {
  return get<DormRoom[]>('/api/dorm/rooms/list', { buildingId })
}

export function getRoomById(id: number): Promise<DormRoom> {
  return get<DormRoom>(`/api/dorm/rooms/${id}`)
}

export function createRoom(data: Partial<DormRoom>): Promise<void> {
  return post<void>('/api/dorm/rooms', data)
}

export function updateRoom(id: number, data: Partial<DormRoom>): Promise<void> {
  return put<void>(`/api/dorm/rooms/${id}`, data)
}

export function deleteRoom(id: number): Promise<void> {
  return del<void>(`/api/dorm/rooms/${id}`)
}

// ==================== 床位管理 ====================

export interface DormBed {
  id: number
  roomId: number
  buildingName: string
  roomNumber: string
  bedNumber: string
  studentId?: number
  studentName?: string
  studentNo?: string
  status: number // 1-空闲 2-已分配 3-维修中
  createTime: string
  updateTime: string
}

export function listBeds(params: {
  roomId?: number
  buildingId?: number
  status?: number
}): Promise<DormBed[]> {
  return get<DormBed[]>('/api/dorm/beds/list', params)
}

export function getBedById(id: number): Promise<DormBed> {
  return get<DormBed>(`/api/dorm/beds/${id}`)
}

export function createBed(data: Partial<DormBed>): Promise<void> {
  return post<void>('/api/dorm/beds', data)
}

export function updateBed(id: number, data: Partial<DormBed>): Promise<void> {
  return put<void>(`/api/dorm/beds/${id}`, data)
}

export function deleteBed(id: number): Promise<void> {
  return del<void>(`/api/dorm/beds/${id}`)
}

// ==================== 宿舍分配 ====================

export interface DormAssignment {
  id: number
  studentId: number
  studentName: string
  studentNo: string
  bedId: number
  buildingName: string
  roomNumber: string
  bedNumber: string
  assignTime: string
  status: number // 1-已分配 2-已退宿
  createTime: string
  updateTime: string
}

export function pageAssignments(params: {
  current: number
  size: number
  studentId?: number
  buildingId?: number
  status?: number
}): Promise<PageResult<DormAssignment>> {
  return get<PageResult<DormAssignment>>('/api/dorm/assignments/page', params)
}

export function assignBed(data: {
  studentId: number
  bedId: number
}): Promise<void> {
  return post<void>('/api/dorm/assignments', data)
}

export function checkout(assignmentId: number): Promise<void> {
  return post<void>(`/api/dorm/assignments/${assignmentId}/checkout`)
}

// ==================== 报修管理 ====================

export interface DormRepair {
  id: number
  studentId: number
  studentName: string
  studentNo: string
  roomId: number
  buildingName: string
  roomNumber: string
  repairType: string
  description: string
  images?: string
  status: number // 1-待处理 2-处理中 3-已完成 4-已取消
  submitTime: string
  handleTime?: string
  completeTime?: string
  handleBy?: number
  handleByName?: string
  remark?: string
  createTime: string
  updateTime: string
}

export function pageRepairs(params: {
  current: number
  size: number
  studentId?: number
  roomId?: number
  status?: number
}): Promise<PageResult<DormRepair>> {
  return get<PageResult<DormRepair>>('/api/dorm/repairs/page', params)
}

export function submitRepair(data: Partial<DormRepair>): Promise<void> {
  return post<void>('/api/dorm/repairs', data)
}

export function handleRepair(id: number): Promise<void> {
  return post<void>(`/api/dorm/repairs/${id}/handle`)
}

export function completeRepair(id: number, remark?: string): Promise<void> {
  return post<void>(`/api/dorm/repairs/${id}/complete`, { remark })
}

// ==================== 调换申请 ====================

export interface DormTransferRequest {
  id: number
  studentId: number
  studentName: string
  studentNo: string
  currentBedId: number
  currentBuilding: string
  currentRoom: string
  targetBedId?: number
  targetBuilding?: string
  targetRoom?: string
  reason: string
  status: number // 1-待审核 2-已批准 3-已拒绝
  submitTime: string
  approveTime?: string
  approveBy?: number
  approveByName?: string
  remark?: string
  createTime: string
  updateTime: string
}

export function pageTransferRequests(params: {
  current: number
  size: number
  studentId?: number
  status?: number
}): Promise<PageResult<DormTransferRequest>> {
  return get<PageResult<DormTransferRequest>>('/api/dorm/transfer-requests/page', params)
}

export function submitTransferRequest(data: Partial<DormTransferRequest>): Promise<void> {
  return post<void>('/api/dorm/transfer-requests', data)
}

export function approveTransfer(id: number, approved: boolean, remark?: string): Promise<void> {
  return post<void>(`/api/dorm/transfer-requests/${id}/approve`, { approved, remark })
}

// ==================== 门禁记录 ====================

export interface DormAccessLog {
  id: number
  studentId: number
  studentName: string
  studentNo: string
  buildingId: number
  buildingName: string
  accessType: string // IN/OUT
  accessTime: string
  deviceId?: string
  createTime: string
}

export function pageAccessLogs(params: {
  current: number
  size: number
  studentId?: number
  buildingId?: number
  accessType?: string
  startTime?: string
  endTime?: string
}): Promise<PageResult<DormAccessLog>> {
  return get<PageResult<DormAccessLog>>('/api/dorm/access-logs/page', params)
}

// ==================== 来访管理 ====================

export interface DormVisit {
  id: number
  visitorName: string
  visitorPhone: string
  visitorIdCard: string
  studentId: number
  studentName: string
  studentNo: string
  buildingId: number
  buildingName: string
  visitReason: string
  visitTime: string
  leaveTime?: string
  status: number // 1-进入 2-离开
  createTime: string
  updateTime: string
}

export function pageVisits(params: {
  current: number
  size: number
  studentId?: number
  buildingId?: number
  status?: number
}): Promise<PageResult<DormVisit>> {
  return get<PageResult<DormVisit>>('/api/dorm/visits/page', params)
}

export function registerVisit(data: Partial<DormVisit>): Promise<void> {
  return post<void>('/api/dorm/visits', data)
}

export function recordLeave(id: number): Promise<void> {
  return post<void>(`/api/dorm/visits/${id}/leave`)
}

// ==================== 访客黑名单 ====================

export interface DormVisitorBlacklist {
  id: number
  visitorName: string
  visitorPhone: string
  visitorIdCard: string
  reason: string
  addTime: string
  addBy: number
  addByName: string
  status: number
  createTime: string
  updateTime: string
}

export function pageBlacklist(params: {
  current: number
  size: number
  visitorName?: string
  visitorPhone?: string
}): Promise<PageResult<DormVisitorBlacklist>> {
  return get<PageResult<DormVisitorBlacklist>>('/api/dorm/blacklist/page', params)
}

export function addToBlacklist(data: Partial<DormVisitorBlacklist>): Promise<void> {
  return post<void>('/api/dorm/blacklist', data)
}

export function removeFromBlacklist(id: number): Promise<void> {
  return del<void>(`/api/dorm/blacklist/${id}`)
}

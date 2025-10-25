/**
 * 一卡通管理API
 *
 * @author BaSui
 * @date 2025-10-24
 * @description 一卡通的发卡、充值、消费、门禁等接口（与后端card模块5个Controller完全对齐）
 */

import { get, post, put, del } from '../request'
import type { PageParams, PageResult } from '../../types'

// ==================== 类型定义 ====================

/** 一卡通信息 */
export interface Card {
  id: number
  cardNumber: string
  userId: number
  userName?: string
  userType?: string
  status: 'NORMAL' | 'LOSS' | 'FROZEN' | 'CANCELLED'
  balance: number
  dailyLimit?: number
  singleLimit?: number
  issueDate?: string
  expireDate?: string
}

/** 一卡通查询参数 */
export interface CardQueryParams extends PageParams {
  cardNumber?: string
  userName?: string
  status?: string
  userType?: string
}

/** 发卡请求 */
export interface CardCreateDTO {
  userId: number
  cardNumber?: string
  initialBalance?: number
  dailyLimit?: number
  singleLimit?: number
}

/** 充值请求 */
export interface CardRechargeDTO {
  amount: number
  payMethod: 'CASH' | 'ALIPAY' | 'WECHAT' | 'BANK'
  remark?: string
}

/** 充值记录 */
export interface RechargeRecord {
  id: number
  rechargeNo: string
  cardId: number
  cardNumber?: string
  amount: number
  payMethod: string
  status: 'PENDING' | 'SUCCESS' | 'FAILED' | 'REFUNDED'
  rechargeTime?: string
}

/** 充值查询参数 */
export interface RechargeQueryParams extends PageParams {
  cardNumber?: string
  rechargeNo?: string
  status?: string
  payMethod?: string
  startDate?: string
  endDate?: string
}

/** 在线充值请求 */
export interface OnlineRechargeDTO {
  cardId: number
  amount: number
  returnUrl?: string
}

/** 交易记录 */
export interface Transaction {
  id: number
  transactionNo: string
  cardId: number
  cardNumber?: string
  merchantId?: number
  merchantName?: string
  amount: number
  type: 'CONSUME' | 'REFUND' | 'RECHARGE'
  status: string
  transactionTime?: string
}

/** 交易查询参数 */
export interface TransactionQueryParams extends PageParams {
  cardNumber?: string
  transactionNo?: string
  merchantId?: number
  type?: string
  startDate?: string
  endDate?: string
}

/** 消费请求 */
export interface ConsumeDTO {
  cardNumber: string
  merchantId: number
  amount: number
  terminalId?: string
  remark?: string
}

/** 商户信息 */
export interface Merchant {
  id: number
  merchantCode: string
  merchantName: string
  type: string
  status: 'ENABLED' | 'DISABLED'
  settlementRate?: number
  contactPerson?: string
  contactPhone?: string
}

/** 商户查询参数 */
export interface MerchantQueryParams extends PageParams {
  merchantName?: string
  merchantCode?: string
  type?: string
  status?: string
}

/** 商户创建请求 */
export interface MerchantCreateDTO {
  merchantCode?: string
  merchantName: string
  type: string
  contactPerson: string
  contactPhone: string
  settlementRate?: number
}

/** 商户更新请求 */
export interface MerchantUpdateDTO {
  merchantName?: string
  type?: string
  contactPerson?: string
  contactPhone?: string
  settlementRate?: number
}

/** 门禁验证请求 */
export interface AccessVerifyDTO {
  cardNumber: string
  accessPointId: number
  verifyType?: 'CARD' | 'FACE' | 'QR_CODE'
}

/** 门禁验证结果 */
export interface AccessVerifyResult {
  success: boolean
  message: string
  cardId?: number
  userName?: string
}

/** 门禁记录查询参数 */
export interface AccessQueryParams extends PageParams {
  cardNumber?: string
  accessPointId?: number
  accessType?: 'IN' | 'OUT'
  startDate?: string
  endDate?: string
}

/** 门禁授权请求 */
export interface AccessAuthDTO {
  cardId: number
  accessPointIds: number[]
  validFrom?: string
  validTo?: string
}

/** 统计数据 */
export interface CardStatistics {
  totalCards: number
  activeCards: number
  lossCards: number
  frozenCards: number
  totalBalance: number
}

export interface RechargeStatistics {
  totalAmount: number
  totalCount: number
  todayAmount: number
  todayCount: number
}

export interface TransactionStatistics {
  totalAmount: number
  totalCount: number
  todayAmount: number
  todayCount: number
}

export interface MerchantStatistics {
  merchantId: number
  merchantName?: string
  transactionCount: number
  transactionAmount: number
}

export interface AccessStatistics {
  totalAccessCount: number
  todayAccessCount: number
  inCount: number
  outCount: number
}

// ==================== 一卡通管理 API (CardController) ====================

/**
 * 分页查询一卡通列表
 */
export function getCardList(params: CardQueryParams): Promise<PageResult<Card>> {
  return get<PageResult<Card>>('/api/card/page', params)
}

/**
 * 根据ID查询一卡通详情
 */
export function getCardById(id: number): Promise<Card> {
  return get<Card>(`/api/card/${id}`)
}

/**
 * 根据卡号查询一卡通
 */
export function getCardByNumber(cardNumber: string): Promise<Card> {
  return get<Card>(`/api/card/number/${cardNumber}`)
}

/**
 * 发卡（创建新卡）
 */
export function issueCard(data: CardCreateDTO): Promise<number> {
  return post<number>('/api/card/issue', data)
}

/**
 * 挂失
 */
export function reportLoss(id: number, reason?: string): Promise<void> {
  return post<void>(`/api/card/${id}/loss`, null, { params: { reason } })
}

/**
 * 解挂
 */
export function cancelLoss(id: number): Promise<void> {
  return post<void>(`/api/card/${id}/unloss`)
}

/**
 * 冻结
 */
export function freezeCard(id: number, reason?: string): Promise<void> {
  return post<void>(`/api/card/${id}/freeze`, null, { params: { reason } })
}

/**
 * 解冻
 */
export function unfreezeCard(id: number): Promise<void> {
  return post<void>(`/api/card/${id}/unfreeze`)
}

/**
 * 注销
 */
export function cancelCard(id: number, reason?: string): Promise<void> {
  return post<void>(`/api/card/${id}/cancel`, null, { params: { reason } })
}

/**
 * 补卡
 */
export function replaceCard(id: number, newCardNumber: string): Promise<number> {
  return post<number>(`/api/card/${id}/replace`, null, { params: { newCardNumber } })
}

/**
 * 充值
 */
export function rechargeCard(id: number, data: CardRechargeDTO): Promise<string> {
  return post<string>(`/api/card/${id}/recharge`, data)
}

/**
 * 查询余额
 */
export function getBalance(id: number): Promise<number> {
  return get<number>(`/api/card/${id}/balance`)
}

/**
 * 修改密码
 */
export function changeCardPassword(id: number, oldPassword: string, newPassword: string): Promise<void> {
  return post<void>(`/api/card/${id}/password`, null, {
    params: { oldPassword, newPassword }
  })
}

/**
 * 重置密码
 */
export function resetCardPassword(id: number): Promise<void> {
  return post<void>(`/api/card/${id}/password/reset`)
}

/**
 * 设置消费限额
 */
export function setCardLimit(id: number, dailyLimit?: number, singleLimit?: number): Promise<void> {
  return post<void>(`/api/card/${id}/limit`, null, {
    params: { dailyLimit, singleLimit }
  })
}

/**
 * 批量导入一卡通
 */
export function importCards(fileId: string): Promise<number> {
  return post<number>('/api/card/import', null, { params: { fileId } })
}

/**
 * 导出一卡通列表
 */
export function exportCards(params: CardQueryParams): Promise<string> {
  return get<string>('/api/card/export', params)
}

/**
 * 一卡通统计信息
 */
export function getCardStatistics(): Promise<CardStatistics> {
  return get<CardStatistics>('/api/card/statistics')
}

// ==================== 充值管理 API (CardRechargeController) ====================

/**
 * 分页查询充值记录
 */
export function getRechargeList(params: RechargeQueryParams): Promise<PageResult<RechargeRecord>> {
  return get<PageResult<RechargeRecord>>('/api/card/recharge/page', params)
}

/**
 * 根据ID查询充值详情
 */
export function getRechargeById(id: number): Promise<RechargeRecord> {
  return get<RechargeRecord>(`/api/card/recharge/${id}`)
}

/**
 * 根据充值单号查询
 */
export function getRechargeByNo(rechargeNo: string): Promise<RechargeRecord> {
  return get<RechargeRecord>(`/api/card/recharge/no/${rechargeNo}`)
}

/**
 * 支付宝充值
 */
export function rechargeByAlipay(data: OnlineRechargeDTO): Promise<Record<string, string>> {
  return post<Record<string, string>>('/api/card/recharge/online/alipay', data)
}

/**
 * 微信充值
 */
export function rechargeByWechat(data: OnlineRechargeDTO): Promise<Record<string, string>> {
  return post<Record<string, string>>('/api/card/recharge/online/wechat', data)
}

/**
 * 查询充值状态
 */
export function getRechargeStatus(rechargeNo: string): Promise<string> {
  return get<string>(`/api/card/recharge/status/${rechargeNo}`)
}

/**
 * 批量充值
 */
export function batchRecharge(fileId: string, amount: number, remark?: string): Promise<number> {
  return post<number>('/api/card/recharge/batch', null, {
    params: { fileId, amount, remark }
  })
}

/**
 * 充值退款
 */
export function refundRecharge(id: number, reason?: string): Promise<string> {
  return post<string>(`/api/card/recharge/${id}/refund`, null, { params: { reason } })
}

/**
 * 查询个人充值记录
 */
export function getMyRecharges(
  pageNum: number = 1,
  pageSize: number = 10,
  startDate?: string,
  endDate?: string
): Promise<PageResult<RechargeRecord>> {
  return get<PageResult<RechargeRecord>>('/api/card/recharge/my', {
    pageNum,
    pageSize,
    startDate,
    endDate
  })
}

/**
 * 充值统计
 */
export function getRechargeStatistics(startDate: string, endDate: string): Promise<RechargeStatistics> {
  return get<RechargeStatistics>('/api/card/recharge/statistics', { startDate, endDate })
}

/**
 * 充值排行榜
 */
export function getRechargeRanking(period: string = 'MONTHLY', limit: number = 10): Promise<RechargeRecord[]> {
  return get<RechargeRecord[]>('/api/card/recharge/ranking', { period, limit })
}

/**
 * 获取充值赠送规则
 */
export function getBonusRules(): Promise<Array<Record<string, any>>> {
  return get<Array<Record<string, any>>>('/api/card/recharge/bonus/rules')
}

/**
 * 设置充值赠送规则
 */
export function setBonusRules(rules: Array<Record<string, any>>): Promise<void> {
  return post<void>('/api/card/recharge/bonus/rules', rules)
}

/**
 * 导出充值记录
 */
export function exportRecharges(params: RechargeQueryParams): Promise<string> {
  return get<string>('/api/card/recharge/export', params)
}

// ==================== 交易管理 API (CardTransactionController) ====================

/**
 * 分页查询交易记录
 */
export function getTransactionList(params: TransactionQueryParams): Promise<PageResult<Transaction>> {
  return get<PageResult<Transaction>>('/api/card/transaction/page', params)
}

/**
 * 根据ID查询交易详情
 */
export function getTransactionById(id: number): Promise<Transaction> {
  return get<Transaction>(`/api/card/transaction/${id}`)
}

/**
 * 根据交易单号查询
 */
export function getTransactionByNo(transactionNo: string): Promise<Transaction> {
  return get<Transaction>(`/api/card/transaction/no/${transactionNo}`)
}

/**
 * 消费（POS刷卡）
 */
export function consume(data: ConsumeDTO): Promise<string> {
  return post<string>('/api/card/transaction/consume', data)
}

/**
 * 扫码消费
 */
export function consumeByQrCode(cardNumber: string, qrCode: string): Promise<string> {
  return post<string>('/api/card/transaction/consume/qrcode', null, {
    params: { cardNumber, qrCode }
  })
}

/**
 * 交易退款
 */
export function refundTransaction(id: number, reason?: string): Promise<string> {
  return post<string>(`/api/card/transaction/${id}/refund`, null, { params: { reason } })
}

/**
 * 撤销交易
 */
export function reverseTransaction(id: number, reason?: string): Promise<void> {
  return post<void>(`/api/card/transaction/${id}/reverse`, null, { params: { reason } })
}

/**
 * 查询个人交易记录
 */
export function getMyTransactions(
  pageNum: number = 1,
  pageSize: number = 10,
  type?: string,
  startDate?: string,
  endDate?: string
): Promise<PageResult<Transaction>> {
  return get<PageResult<Transaction>>('/api/card/transaction/my', {
    pageNum,
    pageSize,
    type,
    startDate,
    endDate
  })
}

/**
 * 今日消费统计
 */
export function getTodayStatistics(): Promise<TransactionStatistics> {
  return get<TransactionStatistics>('/api/card/transaction/statistics/today')
}

/**
 * 消费排行榜
 */
export function getConsumptionRanking(period: string = 'DAILY', limit: number = 10): Promise<Transaction[]> {
  return get<Transaction[]>('/api/card/transaction/ranking', { period, limit })
}

/**
 * 对账
 */
export function reconcile(date: string, merchantId?: number): Promise<number> {
  return post<number>('/api/card/transaction/reconcile', null, {
    params: { date, merchantId }
  })
}

/**
 * 生成对账单
 */
export function generateStatement(startDate: string, endDate: string, merchantId?: number): Promise<string> {
  return get<string>('/api/card/transaction/statement', { startDate, endDate, merchantId })
}

/**
 * 导出交易记录
 */
export function exportTransactions(params: TransactionQueryParams): Promise<string> {
  return get<string>('/api/card/transaction/export', params)
}

// ==================== 商户管理 API (CardMerchantController) ====================

/**
 * 分页查询商户列表
 */
export function getMerchantList(params: MerchantQueryParams): Promise<PageResult<Merchant>> {
  return get<PageResult<Merchant>>('/api/card/merchant/page', params)
}

/**
 * 根据ID查询商户详情
 */
export function getMerchantById(id: number): Promise<Merchant> {
  return get<Merchant>(`/api/card/merchant/${id}`)
}

/**
 * 根据商户编号查询
 */
export function getMerchantByCode(merchantCode: string): Promise<Merchant> {
  return get<Merchant>(`/api/card/merchant/code/${merchantCode}`)
}

/**
 * 获取所有商户列表
 */
export function getAllMerchants(): Promise<Merchant[]> {
  return get<Merchant[]>('/api/card/merchant/all')
}

/**
 * 按类型获取商户列表
 */
export function getMerchantsByType(type: string): Promise<Merchant[]> {
  return get<Merchant[]>(`/api/card/merchant/type/${type}`)
}

/**
 * 创建商户
 */
export function createMerchant(data: MerchantCreateDTO): Promise<number> {
  return post<number>('/api/card/merchant', data)
}

/**
 * 更新商户信息
 */
export function updateMerchant(id: number, data: MerchantUpdateDTO): Promise<void> {
  return put<void>(`/api/card/merchant/${id}`, data)
}

/**
 * 启用商户
 */
export function enableMerchant(id: number): Promise<void> {
  return post<void>(`/api/card/merchant/${id}/enable`)
}

/**
 * 停用商户
 */
export function disableMerchant(id: number, reason?: string): Promise<void> {
  return post<void>(`/api/card/merchant/${id}/disable`, null, { params: { reason } })
}

/**
 * 删除商户
 */
export function deleteMerchant(id: number): Promise<void> {
  return del<void>(`/api/card/merchant/${id}`)
}

/**
 * 商户结算
 */
export function settleMerchant(id: number, startDate: string, endDate: string): Promise<string> {
  return post<string>(`/api/card/merchant/${id}/settle`, null, {
    params: { startDate, endDate }
  })
}

/**
 * 商户日结算
 */
export function dailySettlement(id: number): Promise<string> {
  return post<string>(`/api/card/merchant/${id}/settlement`)
}

/**
 * 批量结算
 */
export function batchSettle(date: string): Promise<number> {
  return post<number>('/api/card/merchant/settle/batch', null, { params: { date } })
}

/**
 * 商户交易统计
 */
export function getMerchantStatistics(id: number, startDate: string, endDate: string): Promise<MerchantStatistics> {
  return get<MerchantStatistics>(`/api/card/merchant/${id}/statistics`, { startDate, endDate })
}

/**
 * 商户统计汇总
 */
export function getMerchantStatisticsSummary(
  id?: number,
  startDate?: string,
  endDate?: string
): Promise<MerchantStatistics> {
  return get<MerchantStatistics>('/api/card/merchant/statistics', { id, startDate, endDate })
}

/**
 * 商户营业额排行
 */
export function getMerchantRanking(period: string = 'MONTHLY', limit: number = 10): Promise<MerchantStatistics[]> {
  return get<MerchantStatistics[]>('/api/card/merchant/ranking', { period, limit })
}

/**
 * 绑定终端设备
 */
export function bindTerminal(id: number, terminalId: string, location?: string): Promise<void> {
  return post<void>(`/api/card/merchant/${id}/terminal/bind`, null, {
    params: { terminalId, location }
  })
}

/**
 * 解绑终端设备
 */
export function unbindTerminal(id: number, terminalId: string): Promise<void> {
  return post<void>(`/api/card/merchant/${id}/terminal/unbind`, null, {
    params: { terminalId }
  })
}

/**
 * 设置商户结算费率
 */
export function setMerchantRate(id: number, rate: number): Promise<void> {
  return post<void>(`/api/card/merchant/${id}/rate`, null, { params: { rate } })
}

/**
 * 导出商户列表
 */
export function exportMerchants(params: MerchantQueryParams): Promise<string> {
  return get<string>('/api/card/merchant/export', params)
}

// ==================== 门禁管理 API (AccessController) ====================

/**
 * 门禁验证（刷卡验证）
 */
export function verifyAccess(data: AccessVerifyDTO): Promise<AccessVerifyResult> {
  return post<AccessVerifyResult>('/api/access/verify', data)
}

/**
 * 记录进入
 */
export function recordAccessIn(data: any): Promise<number> {
  return post<number>('/api/access/in', data)
}

/**
 * 记录离开
 */
export function recordAccessOut(data: any): Promise<number> {
  return post<number>('/api/access/out', data)
}

/**
 * 门禁记录查询
 */
export function getAccessRecords(params: AccessQueryParams): Promise<PageResult<any>> {
  return get<PageResult<any>>('/api/access/records', params)
}

/**
 * 实时监控
 */
export function getAccessMonitor(accessPointId?: number, limit: number = 10): Promise<Record<string, any>> {
  return get<Record<string, any>>('/api/access/monitor', { accessPointId, limit })
}

/**
 * 设置门禁权限
 */
export function setAccessPermission(data: AccessAuthDTO): Promise<void> {
  return put<void>('/api/access/permission', data)
}

/**
 * 批量授权
 */
export function batchAuth(data: AccessAuthDTO[]): Promise<number> {
  return post<number>('/api/access/batch-auth', data)
}

/**
 * 黑名单管理
 */
export function manageBlacklist(cardId: number, action: 'ADD' | 'REMOVE', reason?: string): Promise<void> {
  return post<void>('/api/access/blacklist', null, { params: { cardId, action, reason } })
}

/**
 * 白名单管理
 */
export function manageWhitelist(cardNo: string, action: 'ADD' | 'REMOVE', reason?: string): Promise<void> {
  return post<void>('/api/access/whitelist', null, { params: { cardNo, action, reason } })
}

/**
 * 设置时间段控制
 */
export function setTimeControl(
  accessPointId: number,
  startTime: string,
  endTime: string,
  weekdays?: string
): Promise<void> {
  return put<void>('/api/access/time-control', null, {
    params: { accessPointId, startTime, endTime, weekdays }
  })
}

/**
 * 紧急开门
 */
export function emergencyOpen(accessPointId: number, reason: string): Promise<boolean> {
  return post<boolean>('/api/access/emergency', null, { params: { accessPointId, reason } })
}

/**
 * 门禁统计
 */
export function getAccessStatistics(
  startDate?: string,
  endDate?: string,
  accessPointId?: number
): Promise<AccessStatistics> {
  return get<AccessStatistics>('/api/access/statistics', { startDate, endDate, accessPointId })
}

/**
 * 异常告警
 */
export function getAccessAlerts(hours: number = 24): Promise<Array<Record<string, any>>> {
  return get<Array<Record<string, any>>>('/api/access/alerts', { hours })
}

/**
 * 设备管理
 */
export function getAccessDevices(status?: string): Promise<Array<Record<string, any>>> {
  return get<Array<Record<string, any>>>('/api/access/devices', { status })
}

/**
 * 在场查询
 */
export function queryPresence(areaId?: number, building?: string): Promise<Array<Record<string, any>>> {
  return get<Array<Record<string, any>>>('/api/access/presence', { areaId, building })
}

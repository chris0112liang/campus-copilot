/**
 * 通知公告管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 通知公告创建、发布、查询、更新、删除等接口封装
 */

import { get, post, put, del } from '../request'
import type { PageResult } from '../../types'

// ==================== 通知管理 ====================

export interface Notice {
  id: number
  title: string
  content: string
  noticeType: number // 1-系统公告，2-活动通知，3-紧急通知
  targetType: number // 1-全体，2-角色，3-部门，4-指定用户
  targetIds?: string // 目标ID列表（JSON数组）
  publisherId?: number
  publisherName?: string
  publishStatus: number // 0-草稿，1-已发布，2-已撤回
  publishTime?: string
  scheduledTime?: string // 定时发布时间
  expireTime?: string // 过期时间
  isTop: number // 是否置顶
  topOrder?: number // 置顶排序
  viewCount?: number // 浏览次数
  attachments?: string // 附件列表（JSON数组）
  createTime: string
  updateTime: string
}

export interface NoticeCreateDTO {
  title: string
  content: string
  noticeType: number
  targetType: number
  targetIds?: string
  scheduledTime?: string
  expireTime?: string
  isTop?: number
  topOrder?: number
  attachments?: string
}

export interface NoticeUpdateDTO {
  id: number
  title?: string
  content?: string
  noticeType?: number
  targetType?: number
  targetIds?: string
  scheduledTime?: string
  expireTime?: string
  isTop?: number
  topOrder?: number
  attachments?: string
}

export interface NoticePublishDTO {
  id: number
  publishNow?: boolean // 是否立即发布
  scheduledTime?: string // 定时发布时间
}

export interface NoticeQueryDTO {
  current: number
  size: number
  noticeType?: number
  publishStatus?: number
  keyword?: string
}

export function createNotice(data: NoticeCreateDTO): Promise<number> {
  return post<number>('/api/notices', data)
}

export function updateNotice(data: NoticeUpdateDTO): Promise<void> {
  return put<void>('/api/notices', data)
}

export function publishNotice(data: NoticePublishDTO): Promise<void> {
  return post<void>('/api/notices/publish', data)
}

export function revokeNotice(id: number): Promise<void> {
  return post<void>(`/api/notices/${id}/revoke`)
}

export function deleteNotice(id: number): Promise<void> {
  return del<void>(`/api/notices/${id}`)
}

export function pageNotices(params: NoticeQueryDTO): Promise<PageResult<Notice>> {
  return get<PageResult<Notice>>('/api/notices/page', params)
}

export function getNoticeById(id: number): Promise<Notice> {
  return get<Notice>(`/api/notices/${id}`)
}

export function getMyNotices(params: NoticeQueryDTO): Promise<PageResult<Notice>> {
  return get<PageResult<Notice>>('/api/notices/my', params)
}

// ==================== 消息中心 ====================

export interface Message {
  id: number
  noticeId?: number
  userId: number
  title: string
  content: string
  senderId?: number
  senderName?: string
  pushChannel: number // 1-站内信，2-邮件，3-短信，4-微信
  isRead: number // 0-未读，1-已读
  readTime?: string
  createTime: string
}

export interface MessageQueryDTO {
  current: number
  size: number
  isRead?: number
  noticeId?: number
}

export function pageMessages(params: MessageQueryDTO): Promise<PageResult<Message>> {
  return get<PageResult<Message>>('/api/messages/page', params)
}

export function getMessageById(id: number): Promise<Message> {
  return get<Message>(`/api/messages/${id}`)
}

export function getUnreadCount(): Promise<number> {
  return get<number>('/api/messages/unread-count')
}

export function markMessageAsRead(id: number): Promise<void> {
  return post<void>(`/api/messages/${id}/read`)
}

export function batchMarkMessagesAsRead(messageIds: number[]): Promise<void> {
  return post<void>('/api/messages/batch-read', messageIds)
}

/**
 * 标记当前用户所有消息为已读
 *
 * @author BaSui
 * @date 2025-10-10
 * @returns {Promise<void>} 无返回值
 */
export function markAllMessagesAsRead(): Promise<void> {
  return post<void>('/api/messages/read/all')
}

export function deleteMessage(id: number): Promise<void> {
  return del<void>(`/api/messages/${id}`)
}

export function batchDeleteMessages(messageIds: number[]): Promise<void> {
  return del<void>('/api/messages/batch', messageIds)
}

// ==================== 消息模板管理 ====================

export interface MessageTemplate {
  id: number
  templateName: string
  templateCode: string // 唯一编码
  titleTemplate: string
  contentTemplate: string
  templateType?: string
  variables?: string // 变量列表（JSON数组）
  status: number // 0-禁用，1-启用
  createTime: string
  updateTime: string
}

export function pageMessageTemplates(params: {
  current: number
  size: number
  templateCode?: string
  templateName?: string
  templateType?: string
  status?: number
}): Promise<PageResult<MessageTemplate>> {
  return get<PageResult<MessageTemplate>>('/api/message-templates/page', params)
}

export function getMessageTemplateById(id: number): Promise<MessageTemplate> {
  return get<MessageTemplate>(`/api/message-templates/${id}`)
}

export function getMessageTemplateByCode(code: string): Promise<MessageTemplate> {
  return get<MessageTemplate>(`/api/message-templates/code/${code}`)
}

export function createMessageTemplate(data: Partial<MessageTemplate>): Promise<MessageTemplate> {
  return post<MessageTemplate>('/api/message-templates', data)
}

export function updateMessageTemplate(id: number, data: Partial<MessageTemplate>): Promise<MessageTemplate> {
  return put<MessageTemplate>(`/api/message-templates/${id}`, data)
}

export function deleteMessageTemplate(id: number): Promise<void> {
  return del<void>(`/api/message-templates/${id}`)
}

export function updateMessageTemplateStatus(id: number, status: number): Promise<void> {
  return put<void>(`/api/message-templates/${id}/status`, null, { params: { status } })
}

export function renderMessageTemplate(templateCode: string, variables: Record<string, any>): Promise<{
  title: string
  content: string
}> {
  return post('/api/message-templates/render', { templateCode, variables })
}

// ==================== 推送规则管理 ====================

export interface PushRule {
  id: number
  ruleName: string
  ruleCode: string // 唯一编码
  ruleExpression: string // 规则表达式
  targetChannels: string // 目标推送渠道
  priority: number // 优先级
  status: number // 0-禁用，1-启用
  executionCount?: number // 执行次数
  lastExecutionTime?: string // 最后执行时间
  createTime: string
  updateTime: string
}

export function pagePushRules(params: {
  current: number
  size: number
  ruleCode?: string
  ruleName?: string
  status?: number
}): Promise<PageResult<PushRule>> {
  return get<PageResult<PushRule>>('/api/push-rules/page', params)
}

export function getPushRuleById(id: number): Promise<PushRule> {
  return get<PushRule>(`/api/push-rules/${id}`)
}

export function getPushRuleByCode(code: string): Promise<PushRule> {
  return get<PushRule>(`/api/push-rules/code/${code}`)
}

export function createPushRule(data: Partial<PushRule>): Promise<PushRule> {
  return post<PushRule>('/api/push-rules', data)
}

export function updatePushRule(id: number, data: Partial<PushRule>): Promise<PushRule> {
  return put<PushRule>(`/api/push-rules/${id}`, data)
}

export function deletePushRule(id: number): Promise<void> {
  return del<void>(`/api/push-rules/${id}`)
}

export function updatePushRuleStatus(id: number, status: number): Promise<void> {
  return put<void>(`/api/push-rules/${id}/status`, null, { params: { status } })
}

export function getEnabledPushRules(): Promise<PushRule[]> {
  return get<PushRule[]>('/api/push-rules/enabled')
}

export function evaluatePushRule(ruleCode: string, context: Record<string, any>): Promise<boolean> {
  return post<boolean>('/api/push-rules/evaluate', { ruleCode, context })
}

export function findMatchingPushRules(context: Record<string, any>): Promise<PushRule[]> {
  return post<PushRule[]>('/api/push-rules/match', context)
}

// ==================== 邮件管理 ====================

/**
 * 邮件发送请求DTO
 */
export interface MailSendDTO {
  /** 收件人邮箱 */
  to: string
  /** 邮件主题 */
  subject: string
  /** 邮件内容（纯文本或HTML） */
  content: string
  /** 抄送人邮箱（可选，多个邮箱用逗号分隔） */
  cc?: string
  /** 密送人邮箱（可选，多个邮箱用逗号分隔） */
  bcc?: string
}

/**
 * 发送简单文本邮件
 * @param data 邮件信息
 */
export function sendSimpleMail(data: MailSendDTO): Promise<string> {
  return post<string>('/api/mail/send/simple', data)
}

/**
 * 发送HTML邮件
 * @param data 邮件信息
 */
export function sendHtmlMail(data: MailSendDTO): Promise<string> {
  return post<string>('/api/mail/send/html', data)
}

/**
 * 异步发送简单文本邮件
 * @param data 邮件信息
 */
export function sendSimpleMailAsync(data: MailSendDTO): Promise<string> {
  return post<string>('/api/mail/send/simple/async', data)
}

/**
 * 异步发送HTML邮件
 * @param data 邮件信息
 */
export function sendHtmlMailAsync(data: MailSendDTO): Promise<string> {
  return post<string>('/api/mail/send/html/async', data)
}

/**
 * 测试邮件配置
 * @param testEmail 测试邮箱地址
 */
export function testMailConfig(testEmail: string): Promise<string> {
  return get<string>('/api/mail/test', { params: { testEmail } })
}

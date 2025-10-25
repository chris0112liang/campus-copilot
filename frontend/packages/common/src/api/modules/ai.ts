/**
 * AI功能API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description AI对话、作业批改、智能推荐等接口
 */

import { post } from '../request'
import type { AiChatRequest, AiChatResponse } from '../../types'

/**
 * AI智能对话
 *
 * @param request 对话请求
 * @returns 对话响应
 */
export function chat(request: AiChatRequest): Promise<AiChatResponse> {
  return post<AiChatResponse>('/api/ai/chat', request)
}

/**
 * AI流式对话（Server-Sent Events）
 *
 * @param request 对话请求
 * @param onMessage 接收消息回调
 * @param onError 错误回调
 * @param onComplete 完成回调
 */
export function chatStream(
  request: AiChatRequest,
  onMessage: (chunk: string) => void,
  onError?: (error: Error) => void,
  onComplete?: () => void
): void {
  const token = localStorage.getItem('token')
  const url = `${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8100'}/api/ai/chat/stream`

  const eventSource = new EventSource(url, {
    headers: {
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    }
  } as any)

  // 发送请求数据
  fetch(url, {
    method: 'POST',
    headers: {
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ ...request, stream: true })
  })

  // 接收SSE消息
  eventSource.onmessage = (event) => {
    const data = JSON.parse(event.data)
    if (data.done) {
      eventSource.close()
      onComplete?.()
    } else {
      onMessage(data.content)
    }
  }

  eventSource.onerror = (error) => {
    eventSource.close()
    onError?.(new Error('流式对话连接错误'))
  }
}

/**
 * AI作业批改
 *
 * @param data 批改请求
 * @returns 批改结果
 */
export function gradeHomework(data: {
  courseId: number
  studentId: number
  homeworkContent: string
  rubric?: string
}): Promise<{
  score: number
  feedback: string
  suggestions: string[]
}> {
  return post('/api/ai/grade-homework', data)
}

/**
 * AI课程推荐
 *
 * @param studentId 学生ID
 * @returns 推荐课程列表
 */
export function recommendCourses(studentId: number): Promise<{
  courseId: number
  courseName: string
  reason: string
  matchScore: number
}[]> {
  return post('/api/ai/recommend-courses', { studentId })
}

/**
 * AI智能问答（知识库检索增强）
 *
 * @param question 问题
 * @param context 上下文类型：course课程，exam考试，dorm宿舍
 * @returns 答案
 */
export function ask(question: string, context?: 'course' | 'exam' | 'dorm'): Promise<{
  answer: string
  references: string[]
  confidence: number
}> {
  return post('/api/ai/ask', { question, context })
}

/**
 * 获取AI使用统计
 *
 * @returns 使用统计数据
 */
export function getAiStats(): Promise<{
  totalChats: number
  totalTokens: number
  avgResponseTime: number
  modelUsage: Record<string, number>
}> {
  return post('/api/ai/stats')
}

/**
 * 提交作业批改任务
 *
 * @param request 批改请求
 * @returns 任务ID
 */
export function submitHomeworkGrading(request: {
  studentId: number
  courseId: number
  homeworkId: number
  content: string
}): Promise<string> {
  return post<string>('/api/ai/homework/grade', request)
}

/**
 * 查询作业批改结果
 *
 * @param taskId 任务ID
 * @returns 批改结果
 */
export function getHomeworkGradingResult(taskId: string): Promise<{
  taskId: string
  status: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED'
  score: number
  grade: string
  feedback: string
  createdAt: string
  completedAt: string
}> {
  return post<any>(`/api/ai/homework/grade/${taskId}`)
}

/**
 * 获取AI使用统计（按时间范围和模型）
 *
 * @param params 查询参数
 * @returns 统计数据列表
 */
export function getAiUsageStatistics(params: {
  startDate?: string
  endDate?: string
  modelType?: string
}): Promise<Array<{
  modelType: string
  scenario: string
  totalCount: number
  totalTokens: number
  totalCost: number
  avgResponseTime: number
  successRate: number
}>> {
  return post<any>('/api/ai/usage/statistics', params)
}

/**
 * 获取AI使用历史记录
 *
 * @param params 查询参数
 * @returns 分页结果
 */
export function getAiUsageHistory(params: {
  current: number
  size: number
  userId?: number
  scenario?: string
}): Promise<{
  records: Array<{
    id: number
    userId: number
    username: string
    scenario: string
    modelType: string
    tokenCount: number
    cost: number
    responseTime: number
    createdAt: string
  }>
  total: number
  current: number
  size: number
}> {
  return post<any>('/api/ai/usage/history', params)
}

/**
 * 获取可用AI模型列表
 *
 * @returns 模型信息列表
 */
export function getAvailableModels(): Promise<Array<{
  modelType: string
  modelName: string
  description: string
  pricePerToken: number
  maxTokens: number
  supportedScenarios: string[]
  available: boolean
}>> {
  return post<any>('/api/ai/models')
}

/**
 * 检查AI模型状态
 *
 * @param modelType 模型类型
 * @returns 模型状态信息
 */
export function checkModelStatus(modelType: string): Promise<{
  modelType: string
  available: boolean
  lastCheckTime: string
  responseTime: number
  errorCount: number
  errorMessage: string | null
}> {
  return post<any>(`/api/ai/models/${modelType}/status`)
}

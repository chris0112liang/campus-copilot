/**
 * 工作流管理API
 *
 * @author BaSui
 * @date 2025-10-24
 * @description 流程定义、流程实例、任务管理、历史查询、流程监控等全流程工作流接口（与后端workflow模块6个Controller完全对齐）
 */

import { get, post, put, del } from '../request'

// ==================== 类型定义 ====================

/** 流程定义 */
export interface ProcessDefinition {
  /** 流程定义ID */
  id: string
  /** 流程定义Key */
  key: string
  /** 流程名称 */
  name: string
  /** 版本号 */
  version: number
  /** 分类 */
  category?: string
  /** 描述 */
  description?: string
  /** 部署ID */
  deploymentId?: string
  /** 是否挂起 */
  suspended?: boolean
  /** 部署时间 */
  deploymentTime?: string
}

/** 流程定义部署请求 */
export interface ProcessDefinitionDeployRequest {
  /** 流程名称 */
  processName: string
  /** BPMN XML内容 */
  bpmnXml: string
  /** 流程分类 */
  category?: string
}

/** 流程实例 */
export interface ProcessInstance {
  /** 流程实例ID */
  id: string
  /** 流程定义ID */
  processDefinitionId: string
  /** 流程定义Key */
  processDefinitionKey?: string
  /** 流程定义名称 */
  processDefinitionName?: string
  /** 业务Key */
  businessKey?: string
  /** 发起人ID */
  startUserId?: number
  /** 发起人姓名 */
  startUserName?: string
  /** 开始时间 */
  startTime?: string
  /** 结束时间 */
  endTime?: string
  /** 流程状态 */
  status?: 'ACTIVE' | 'SUSPENDED' | 'COMPLETED'
  /** 当前节点 */
  currentActivityId?: string
  /** 流程变量 */
  variables?: Record<string, any>
}

/** 流程实例启动请求 */
export interface ProcessInstanceStartRequest {
  /** 流程定义Key */
  processDefinitionKey: string
  /** 业务Key */
  businessKey?: string
  /** 发起人ID */
  startUserId: number
  /** 流程变量 */
  variables?: Record<string, any>
}

/** 任务信息 */
export interface Task {
  /** 任务ID */
  id: string
  /** 任务名称 */
  name: string
  /** 任务描述 */
  description?: string
  /** 流程实例ID */
  processInstanceId: string
  /** 流程定义Key */
  processDefinitionKey?: string
  /** 流程定义名称 */
  processDefinitionName?: string
  /** 业务Key */
  businessKey?: string
  /** 任务办理人ID */
  assignee?: number
  /** 任务办理人姓名 */
  assigneeName?: string
  /** 候选用户 */
  candidateUsers?: number[]
  /** 候选用户组 */
  candidateGroups?: string[]
  /** 创建时间 */
  createTime?: string
  /** 到期时间 */
  dueDate?: string
  /** 优先级 */
  priority?: number
  /** 任务变量 */
  taskVariables?: Record<string, any>
  /** 流程变量 */
  processVariables?: Record<string, any>
}

/** 任务完成请求 */
export interface TaskCompleteRequest {
  /** 任务ID */
  taskId: string
  /** 办理人ID */
  userId: number
  /** 审批意见 */
  comment?: string
  /** 任务变量 */
  variables?: Record<string, any>
}

/** 批量任务完成请求 */
export interface TaskBatchCompleteRequest {
  /** 任务ID列表 */
  taskIds: string[]
  /** 办理人ID */
  userId: number
  /** 审批意见 */
  comment?: string
  /** 任务变量 */
  variables?: Record<string, any>
}

/** 加签请求 */
export interface AddSignRequest {
  /** 任务ID */
  taskId: string
  /** 加签人ID列表 */
  signUserIds: number[]
  /** 加签类型 */
  signType: 'BEFORE' | 'AFTER'
  /** 加签原因 */
  reason?: string
}

/** 会签请求 */
export interface CountersignRequest {
  /** 任务ID */
  taskId: string
  /** 会签人ID列表 */
  countersignUserIds: number[]
  /** 会签通过规则 */
  passRule: 'ALL' | 'ANY' | 'HALF'
  /** 会签原因 */
  reason?: string
}

/** 流程历史 */
export interface ProcessHistory {
  /** 流程实例ID */
  processInstanceId: string
  /** 流程定义Key */
  processDefinitionKey: string
  /** 流程定义名称 */
  processDefinitionName?: string
  /** 业务Key */
  businessKey?: string
  /** 发起人ID */
  startUserId?: number
  /** 发起人姓名 */
  startUserName?: string
  /** 开始时间 */
  startTime?: string
  /** 结束时间 */
  endTime?: string
  /** 耗时（毫秒） */
  durationInMillis?: number
  /** 结束原因 */
  endReason?: string
  /** 流程状态 */
  status?: 'COMPLETED' | 'TERMINATED'
  /** 活动历史列表 */
  activities?: ActivityHistory[]
}

/** 活动历史 */
export interface ActivityHistory {
  /** 活动ID */
  activityId: string
  /** 活动名称 */
  activityName: string
  /** 活动类型 */
  activityType: string
  /** 办理人ID */
  assignee?: number
  /** 办理人姓名 */
  assigneeName?: string
  /** 开始时间 */
  startTime?: string
  /** 结束时间 */
  endTime?: string
  /** 耗时（毫秒） */
  durationInMillis?: number
  /** 审批意见 */
  comment?: string
}

/** 流程变量审计 */
export interface ProcessVariableAudit {
  /** 变量名称 */
  variableName: string
  /** 变量类型 */
  variableType?: string
  /** 变量值 */
  value?: any
  /** 流程实例ID */
  processInstanceId?: string
  /** 任务ID */
  taskId?: string
  /** 操作时间 */
  createTime?: string
  /** 操作人ID */
  userId?: number
}

/** 流程统计 */
export interface ProcessStatistics {
  /** 流程定义Key */
  processDefinitionKey: string
  /** 流程定义名称 */
  processDefinitionName?: string
  /** 总启动数 */
  totalStarted: number
  /** 运行中数量 */
  activeCount: number
  /** 已完成数量 */
  completedCount: number
  /** 已终止数量 */
  terminatedCount: number
  /** 平均耗时（毫秒） */
  avgDurationInMillis?: number
  /** 通过率 */
  approvalRate?: number
}

/** 任务统计 */
export interface TaskStatistics {
  /** 用户ID */
  userId: number
  /** 待办任务数 */
  pendingCount: number
  /** 候选任务数 */
  candidateCount: number
  /** 已办任务数 */
  completedCount: number
  /** 超时任务数 */
  overdueCount: number
  /** 平均处理时长（毫秒） */
  avgHandleTime?: number
}

// ==================== 流程定义管理 API (ProcessDefinitionController) ====================

/**
 * 部署流程定义
 */
export function deployProcessDefinition(
  data: ProcessDefinitionDeployRequest
): Promise<ProcessDefinition> {
  return post<ProcessDefinition>('/workflow/process-definitions/deploy', data)
}

/**
 * 根据Key查询流程定义（最新版本）
 */
export function getProcessDefinitionByKey(key: string): Promise<ProcessDefinition> {
  return get<ProcessDefinition>(`/workflow/process-definitions/key/${key}`)
}

/**
 * 根据ID查询流程定义
 */
export function getProcessDefinitionById(id: string): Promise<ProcessDefinition> {
  return get<ProcessDefinition>(`/workflow/process-definitions/${id}`)
}

/**
 * 查询所有流程定义（最新版本）
 */
export function listProcessDefinitions(): Promise<ProcessDefinition[]> {
  return get<ProcessDefinition[]>('/workflow/process-definitions')
}

/**
 * 根据分类查询流程定义
 */
export function listProcessDefinitionsByCategory(
  category: string
): Promise<ProcessDefinition[]> {
  return get<ProcessDefinition[]>(`/workflow/process-definitions/category/${category}`)
}

/**
 * 删除流程定义
 */
export function deleteProcessDefinition(deploymentId: string): Promise<void> {
  return del<void>(`/workflow/process-definitions/${deploymentId}`)
}

/**
 * 挂起流程定义
 */
export function suspendProcessDefinition(processDefinitionId: string): Promise<void> {
  return put<void>(`/workflow/process-definitions/${processDefinitionId}/suspend`)
}

/**
 * 激活流程定义
 */
export function activateProcessDefinition(processDefinitionId: string): Promise<void> {
  return put<void>(`/workflow/process-definitions/${processDefinitionId}/activate`)
}

// ==================== 流程实例管理 API (ProcessInstanceController) ====================

/**
 * 启动流程实例
 */
export function startProcessInstance(
  data: ProcessInstanceStartRequest
): Promise<ProcessInstance> {
  return post<ProcessInstance>('/workflow/process-instances/start', data)
}

/**
 * 根据ID查询流程实例
 */
export function getProcessInstanceById(processInstanceId: string): Promise<ProcessInstance> {
  return get<ProcessInstance>(`/workflow/process-instances/${processInstanceId}`)
}

/**
 * 根据业务Key查询流程实例
 */
export function getProcessInstanceByBusinessKey(businessKey: string): Promise<ProcessInstance> {
  return get<ProcessInstance>(`/workflow/process-instances/business-key/${businessKey}`)
}

/**
 * 查询用户发起的流程实例列表
 */
export function listProcessInstancesByUserId(userId: number): Promise<ProcessInstance[]> {
  return get<ProcessInstance[]>(`/workflow/process-instances/user/${userId}`)
}

/**
 * 查询所有运行中的流程实例
 */
export function listActiveProcessInstances(): Promise<ProcessInstance[]> {
  return get<ProcessInstance[]>('/workflow/process-instances/active')
}

/**
 * 挂起流程实例
 */
export function suspendProcessInstance(processInstanceId: string): Promise<void> {
  return put<void>(`/workflow/process-instances/${processInstanceId}/suspend`)
}

/**
 * 激活流程实例
 */
export function activateProcessInstance(processInstanceId: string): Promise<void> {
  return put<void>(`/workflow/process-instances/${processInstanceId}/activate`)
}

/**
 * 终止流程实例
 */
export function terminateProcessInstance(
  processInstanceId: string,
  reason?: string
): Promise<void> {
  return del<void>(`/workflow/process-instances/${processInstanceId}`, {
    params: { reason }
  })
}

// ==================== 任务管理 API (TaskController) ====================

/**
 * 查询用户的待办任务列表
 */
export function listPendingTasksByUserId(userId: number): Promise<Task[]> {
  return get<Task[]>(`/workflow/tasks/pending/user/${userId}`)
}

/**
 * 查询用户的候选任务列表
 */
export function listCandidateTasksByUserId(userId: number): Promise<Task[]> {
  return get<Task[]>(`/workflow/tasks/candidate/user/${userId}`)
}

/**
 * 查询用户的已办任务列表
 */
export function listCompletedTasksByUserId(userId: number): Promise<Task[]> {
  return get<Task[]>(`/workflow/tasks/completed/user/${userId}`)
}

/**
 * 查询用户组的候选任务列表
 */
export function listCandidateTasksByGroupId(groupId: string): Promise<Task[]> {
  return get<Task[]>(`/workflow/tasks/candidate/group/${groupId}`)
}

/**
 * 根据ID查询任务
 */
export function getTaskById(taskId: string): Promise<Task> {
  return get<Task>(`/workflow/tasks/${taskId}`)
}

/**
 * 认领任务
 */
export function claimTask(taskId: string, userId: number): Promise<void> {
  return put<void>(`/workflow/tasks/${taskId}/claim`, null, { params: { userId } })
}

/**
 * 取消认领任务
 */
export function unclaimTask(taskId: string): Promise<void> {
  return put<void>(`/workflow/tasks/${taskId}/unclaim`)
}

/**
 * 完成任务
 */
export function completeTask(data: TaskCompleteRequest): Promise<void> {
  return post<void>('/workflow/tasks/complete', data)
}

/**
 * 批量完成任务
 */
export function batchCompleteTasks(data: TaskBatchCompleteRequest): Promise<void> {
  return post<void>('/workflow/tasks/batch/complete', data)
}

/**
 * 委派任务
 */
export function delegateTask(taskId: string, userId: number): Promise<void> {
  return put<void>(`/workflow/tasks/${taskId}/delegate`, null, { params: { userId } })
}

/**
 * 转办任务
 */
export function transferTask(taskId: string, userId: number): Promise<void> {
  return put<void>(`/workflow/tasks/${taskId}/transfer`, null, { params: { userId } })
}

// ==================== 高级任务管理 API (TaskAdvancedController) ====================

/**
 * 加签
 * 在当前任务前/后增加审批节点
 */
export function addSign(data: AddSignRequest): Promise<void> {
  return post<void>('/workflow/tasks/advanced/add-sign', data)
}

/**
 * 会签
 * 将任务分配给多人并行审批
 */
export function countersign(data: CountersignRequest): Promise<void> {
  return post<void>('/workflow/tasks/advanced/countersign', data)
}

/**
 * 完成会签任务
 */
export function completeCountersignTask(
  taskId: string,
  userId: number,
  approved: boolean
): Promise<void> {
  return post<void>(`/workflow/tasks/advanced/countersign/${taskId}/complete`, null, {
    params: { userId, approved }
  })
}

// ==================== 流程历史 API (ProcessHistoryController) ====================

/**
 * 获取流程历史详情
 */
export function getProcessHistory(processInstanceId: string): Promise<ProcessHistory> {
  return get<ProcessHistory>(`/workflow/history/process/${processInstanceId}`)
}

/**
 * 查询用户的历史流程实例
 */
export function listUserHistoricProcesses(userId: number): Promise<ProcessHistory[]> {
  return get<ProcessHistory[]>(`/workflow/history/process/user/${userId}`)
}

/**
 * 查询流程定义的历史实例
 */
export function listProcessDefinitionHistory(
  processDefinitionKey: string
): Promise<ProcessHistory[]> {
  return get<ProcessHistory[]>(`/workflow/history/process/definition/${processDefinitionKey}`)
}

/**
 * 查询用户的历史任务
 */
export function listUserHistoricTasks(userId: number): Promise<ActivityHistory[]> {
  return get<ActivityHistory[]>(`/workflow/history/task/user/${userId}`)
}

/**
 * 查询流程变量审计记录
 */
export function listVariableAudits(
  processInstanceId?: string,
  taskId?: string,
  variableName?: string
): Promise<ProcessVariableAudit[]> {
  return get<ProcessVariableAudit[]>('/workflow/history/variables', {
    processInstanceId,
    taskId,
    variableName
  })
}

// ==================== 流程监控 API (ProcessMonitorController) ====================

/**
 * 获取流程统计信息
 */
export function getProcessStatistics(
  processDefinitionKey: string
): Promise<ProcessStatistics> {
  return get<ProcessStatistics>(`/workflow/monitor/process/statistics/${processDefinitionKey}`)
}

/**
 * 获取所有流程统计列表
 */
export function listAllProcessStatistics(): Promise<ProcessStatistics[]> {
  return get<ProcessStatistics[]>('/workflow/monitor/process/statistics')
}

/**
 * 获取用户任务统计信息
 */
export function getTaskStatisticsByUserId(userId: number): Promise<TaskStatistics> {
  return get<TaskStatistics>(`/workflow/monitor/task/statistics/user/${userId}`)
}

/**
 * 获取超时任务数量
 */
export function getOverdueTaskCount(userId?: number): Promise<number> {
  return get<number>('/workflow/monitor/task/overdue-count', { userId })
}

/**
 * 获取流程平均耗时
 */
export function getAverageProcessDuration(
  processDefinitionKey: string,
  startDate?: string,
  endDate?: string
): Promise<number> {
  return get<number>(`/workflow/monitor/process/average-duration/${processDefinitionKey}`, {
    startDate,
    endDate
  })
}

/**
 * 获取流程通过率
 */
export function getProcessApprovalRate(
  processDefinitionKey: string,
  startDate?: string,
  endDate?: string
): Promise<number> {
  return get<number>(`/workflow/monitor/process/approval-rate/${processDefinitionKey}`, {
    startDate,
    endDate
  })
}

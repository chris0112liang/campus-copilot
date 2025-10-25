/**
 * 监控告警API
 *
 * @author BaSui
 * @date 2025-10-24
 * @description Prometheus监控、钉钉告警、健康检查接口（与后端monitoring模块2个Controller完全对齐）
 */

import { get, post } from '../request'

// ==================== 类型定义 ====================

/** 告警级别 */
export type AlertLevel = 'INFO' | 'WARNING' | 'ERROR' | 'CRITICAL'

/** Prometheus告警 */
export interface PrometheusAlert {
  /** 告警列表 */
  alerts: PrometheusAlertItem[]
  /** 告警接收者 */
  receiver?: string
  /** 告警状态 */
  status?: string
  /** 分组标签 */
  groupLabels?: Record<string, string>
  /** 公共标签 */
  commonLabels?: Record<string, string>
  /** 公共注解 */
  commonAnnotations?: Record<string, string>
  /** 外部URL */
  externalURL?: string
}

/** Prometheus告警项 */
export interface PrometheusAlertItem {
  /** 告警状态 */
  status: 'firing' | 'resolved'
  /** 标签 */
  labels: {
    /** 告警名称 */
    alertname: string
    /** 告警级别 */
    severity?: string
    /** 实例 */
    instance?: string
    /** 任务 */
    job?: string
    /** 其他标签 */
    [key: string]: string | undefined
  }
  /** 注解 */
  annotations: {
    /** 描述 */
    description?: string
    /** 摘要 */
    summary?: string
    /** 其他注解 */
    [key: string]: string | undefined
  }
  /** 开始时间 */
  startsAt: string
  /** 结束时间 */
  endsAt?: string
  /** 生成URL */
  generatorURL?: string
}

/** 告警消息 */
export interface AlertMessage {
  /** 标题 */
  title: string
  /** 内容 */
  content: string
  /** 告警级别 */
  level: AlertLevel
  /** 告警来源 */
  source?: string
  /** 指标名称 */
  metricName?: string
  /** 阈值 */
  threshold?: string
  /** 当前值 */
  currentValue?: string
  /** 告警时间 */
  alertTime?: string
}

/** 健康检查响应 */
export interface HealthCheckResponse {
  /** 状态 */
  status: 'UP' | 'DOWN'
  /** 时间戳 */
  timestamp: number
  /** SkyWalking状态 */
  skyWalking: {
    /** 服务名称 */
    serviceName: string
    /** 后端服务 */
    backendService: string
    /** 是否可创建Span */
    canCreateSpan: boolean
  }
  /** 钉钉告警状态 */
  dingTalk: {
    /** Webhook配置状态 */
    webhook: '已配置' | '未配置'
  }
  /** Prometheus状态 */
  prometheus: {
    /** 是否启用 */
    enabled: boolean
    /** 指标端点 */
    endpoint: string
  }
}

/** 测试告警响应 */
export interface TestAlertResponse {
  /** 是否成功 */
  success: boolean
  /** 告警标题 */
  title?: string
  /** 告警内容 */
  content?: string
  /** 返回消息 */
  message: string
}

// ==================== 告警Webhook API (AlertWebhookController) ====================

/**
 * 接收Prometheus告警并转发到钉钉
 */
export function receivePrometheusAlert(data: PrometheusAlert): Promise<string> {
  return post<string>('/api/monitoring/alert/dingtalk', data)
}

/**
 * 测试告警发送（AlertWebhook）
 */
export function testAlertWebhook(level: AlertLevel = 'WARNING'): Promise<string> {
  return post<string>('/api/monitoring/alert/test', null, {
    params: { level: level.toLowerCase() }
  })
}

// ==================== 监控管理 API (MonitoringController) ====================

/**
 * 健康检查
 * 检查监控系统各组件状态（SkyWalking、钉钉、Prometheus）
 */
export function getMonitoringHealth(): Promise<HealthCheckResponse> {
  return get<HealthCheckResponse>('/api/monitoring/health')
}

/**
 * 测试告警
 * 发送一条测试告警到钉钉
 */
export function testAlert(title?: string, content?: string): Promise<TestAlertResponse> {
  return post<TestAlertResponse>('/api/monitoring/test-alert', null, {
    params: {
      title: title || '测试告警',
      content: content || '这是一条测试告警消息'
    }
  })
}

// ==================== 便捷方法 ====================

/**
 * 发送自定义告警
 * 简化调用，直接发送自定义告警消息到钉钉
 */
export function sendCustomAlert(
  title: string,
  content: string,
  level: AlertLevel = 'INFO'
): Promise<string> {
  const alertData: PrometheusAlert = {
    alerts: [
      {
        status: 'firing',
        labels: {
          alertname: title,
          severity: level.toLowerCase(),
          instance: 'custom'
        },
        annotations: {
          description: content
        },
        startsAt: new Date().toISOString()
      }
    ]
  }
  return receivePrometheusAlert(alertData)
}

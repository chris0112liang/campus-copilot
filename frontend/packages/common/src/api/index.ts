/**
 * API模块导出
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 统一导出所有API模块
 */

export * from './request'
export * as authApi from './modules/auth'
export * as userApi from './modules/user'
export * from './modules/user'  // 直接导出，方便页面使用
export * as roleApi from './modules/role'
export * as menuApi from './modules/menu'
export * as dictApi from './modules/dict'
export * as operationLogApi from './modules/operation-log'
export * as studentApi from './modules/student'
export * as majorApi from './modules/major'
export * as classApi from './modules/class'
export * as classroomApi from './modules/classroom'
export * as courseApi from './modules/course'
export * from './modules/course'  // 直接导出，方便页面使用
export * as examApi from './modules/exam'
export * as aiApi from './modules/ai'
export * as fileApi from './modules/file'
export * from './modules/file'  // 直接导出，方便页面使用
export * as enrollmentApi from './modules/enrollment'
export * as scoreApi from './modules/score'
export * as creditApi from './modules/credit'
export * from './modules/credit'  // 直接导出，方便页面使用
export * as dormApi from './modules/dorm'
export * as attendanceApi from './modules/attendance'
export * from './modules/attendance'  // 直接导出，方便页面使用
export * as noticeApi from './modules/notice'
export * from './modules/notice'  // 直接导出，方便页面使用
export * as financeApi from './modules/finance'  // 命名空间导出
export * from './modules/finance'  // 艹，finance模块同时直接导出,方便页面使用
export * as eduExtendedApi from './modules/eduExtended'
export * as userImportApi from "./modules/userImport"
export * as publicinfoApi from './modules/publicinfo'  // 公共信息API（无需登录）
export * from './modules/publicinfo'  // 直接导出，方便公共门户使用

// ==================== 新增模块（2025-10-24）====================
export * as cardApi from './modules/card'  // 一卡通管理
export * as assetApi from './modules/asset'  // 资产管理
export * as clubApi from './modules/club'  // 社团管理
export * as dataApi from './modules/data'  // 数据分析
export * as admissionApi from './modules/admission'  // 招生管理（新生入学）
export * as feedbackApi from './modules/feedback'  // 意见反馈
export * as gatewayApi from './modules/gateway'  // API网关
export * as hrApi from './modules/hr'  // 人力资源
export * as libraryApi from './modules/library'  // 图书馆管理
export * as logisticsApi from './modules/logistics'  // 后勤管理
export * as monitoringApi from './modules/monitoring'  // 监控告警
export * as integrationApi from './modules/integration'  // 第三方集成
export * as sfaApi from './modules/sfa'  // 奖学金管理（Student Financial Aid）
export * as workflowApi from './modules/workflow'  // 工作流管理

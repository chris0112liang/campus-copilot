/**
 * 公共类型定义
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 智慧校园系统通用类型定义，与后端API保持一致
 */

/**
 * 统一API响应格式
 */
export interface ApiResult<T = any> {
  /** 状态码：200成功，其他失败 */
  code: number
  /** 提示信息 */
  message: string
  /** 业务数据 */
  data: T
  /** 时间戳 */
  timestamp?: number
}

/**
 * 分页请求参数
 */
export interface PageParams {
  /** 当前页码，从1开始 */
  current: number
  /** 每页大小 */
  size: number
  /** 排序字段 */
  sortField?: string
  /** 排序方向：asc升序，desc降序 */
  sortOrder?: 'asc' | 'desc'
}

/**
 * 分页响应数据
 */
export interface PageResult<T = any> {
  /** 数据列表 */
  records: T[]
  /** 总记录数 */
  total: number
  /** 当前页码 */
  current: number
  /** 每页大小 */
  size: number
  /** 总页数 */
  pages: number
}

/**
 * 用户信息
 */
export interface User {
  /** 用户ID */
  id: number
  /** 用户名（唯一） */
  username: string
  /** 密码（BCrypt加密，新增/修改时使用） */
  password?: string
  /** 真实姓名 */
  realName?: string
  /** 邮箱 */
  email?: string
  /** 手机号 */
  phone?: string
  /** 头像URL */
  avatar?: string
  /** 性别：0未知，1男，2女 */
  gender?: 0 | 1 | 2
  /** 班级名称（学生用户） */
  className?: string
  /** 学号 */
  studentNo?: string
  /** 所属部门ID */
  departmentId?: number
  /** 用户状态：0禁用，1启用 */
  status: 0 | 1
  /** 备注 */
  remark?: string
  /** 登录失败次数（连续失败） */
  loginFailCount?: number
  /** 账户锁定时间 */
  lockTime?: string
  /** 最后登录时间 */
  lastLoginTime?: string
  /** 最后登录IP */
  lastLoginIp?: string
  /** 角色列表（关联查询） */
  roles?: Role[]
  /** 权限标识列表（关联查询） */
  permissions?: string[]
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 角色信息
 */
export interface Role {
  /** 角色ID */
  id: number
  /** 角色名称 */
  roleName: string
  /** 角色标识（唯一，例如：ADMIN、TEACHER、STUDENT） */
  roleKey: string
  /** 状态：0禁用，1启用 */
  status: 0 | 1
  /** 备注 */
  remark?: string
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 菜单信息
 */
export interface Menu {
  /** 菜单ID */
  id: number
  /** 菜单名称 */
  menuName: string
  /** 父菜单ID，0表示顶级菜单 */
  parentId: number
  /** 路由路径 */
  path: string
  /** 组件路径 */
  component?: string
  /** 菜单图标 */
  icon?: string
  /** 菜单类型：1目录，2菜单，3按钮 */
  type: 1 | 2 | 3
  /** 权限标识（如"system:user:query"） */
  perms?: string
  /** 显示顺序 */
  orderNum: number
  /** 菜单状态：0禁用，1启用 */
  status: 0 | 1
  /** 备注 */
  remark?: string
  /** 子菜单（前端扩展字段） */
  children?: Menu[]
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 课程信息
 */
export interface Course {
  /** 课程ID */
  id: number
  /** 课程名称 */
  courseName: string
  /** 课程编码（唯一标识） */
  courseCode: string
  /** 授课教师ID */
  teacherId?: number
  /** 学分 */
  credit: number
  /** 总学时 */
  totalHours: number
  /** 学期（如 "2025-1" 表示2025年第1学期） */
  semester: string
  /** 课程容量（最大选课人数） */
  capacity: number
  /** 已选人数 */
  enrolled: number
  /** 课程状态：0未开课，1开课中，2已结课 */
  status: 0 | 1 | 2
  /** 课程简介 */
  description?: string
  /** 备注 */
  remark?: string
  /** 选课开始时间 */
  enrollStartTime?: string
  /** 选课结束时间 */
  enrollEndTime?: string
  /** 退课截止时间 */
  dropEndTime?: string
  /** 版本号（乐观锁） */
  version?: number
  /** 课程类型：THEORY理论课，LAB实验课，PRACTICE实习课 */
  courseType?: 'THEORY' | 'LAB' | 'PRACTICE'
  /** 课程难度：BASIC基础课，MAJOR专业课，CORE核心课 */
  courseLevel?: 'BASIC' | 'MAJOR' | 'CORE'
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 选课记录
 */
export interface Enrollment {
  /** 选课记录ID */
  id: number
  /** 学生ID */
  studentId: number
  /** 学生姓名 */
  studentName?: string
  /** 课程ID */
  courseId: number
  /** 课程名称 */
  courseName?: string
  /** 选课状态：0待审批，1已选课，2已退课，3已拒绝 */
  status: 0 | 1 | 2 | 3
  /** 选课时间 */
  enrolledAt?: string
  /** 审批人ID */
  approvedBy?: number
  /** 审批时间 */
  approvedAt?: string
}

/**
 * 成绩信息
 */
export interface Score {
  /** 成绩ID */
  id: number
  /** 课程ID */
  courseId: number
  /** 课程名称（前端扩展字段） */
  courseName?: string
  /** 学生ID */
  studentId: number
  /** 学生姓名（前端扩展字段） */
  studentName?: string
  /** 学号（冗余字段，便于查询） */
  studentNo?: string
  /** 学期（如 2025-1） */
  semester: string
  /** 平时成绩（满分100） */
  usualScore?: number
  /** 考试成绩（满分100） */
  examScore?: number
  /** 总评成绩（平时*30% + 考试*70%） */
  totalScore?: number
  /** 成绩等级：A≥90, B≥80, C≥70, D≥60, F<60 */
  grade?: 'A' | 'B' | 'C' | 'D' | 'F'
  /** 绩点：A:4.0, B:3.0, C:2.0, D:1.0, F:0 */
  gpa?: number
  /** 发布状态：0未发布，1已发布 */
  status: 0 | 1
  /** 是否重修：0否，1是 */
  isRetake?: 0 | 1
  /** 教师评语 */
  comment?: string
  /** 备注 */
  remark?: string
  /** 考试ID */
  examId?: number
  /** 是否锁定：0未锁定，1已锁定 */
  isLocked?: 0 | 1
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * AI对话消息
 */
export interface AiMessage {
  /** 角色：user用户，assistant助手 */
  role: 'user' | 'assistant'
  /** 消息内容 */
  content: string
  /** 发送时间 */
  timestamp?: number
}

/**
 * AI聊天请求
 */
export interface AiChatRequest {
  /** 场景类型：HOMEWORK_GRADING作业批改，CUSTOMER_SERVICE智能客服，DATA_ANALYSIS数据分析 */
  scenario: 'HOMEWORK_GRADING' | 'CUSTOMER_SERVICE' | 'DATA_ANALYSIS' | 'GENERAL'
  /** 消息列表 */
  messages: AiMessage[]
  /** 是否流式输出 */
  stream?: boolean
  /** 温度参数：0-2，越高越随机 */
  temperature?: number
  /** 最大生成token数 */
  maxTokens?: number
}

/**
 * AI聊天响应
 */
export interface AiChatResponse {
  /** AI回复内容 */
  message: string
  /** 使用的模型 */
  model: string
  /** 消耗的token数 */
  tokensUsed: number
  /** 响应时间（毫秒） */
  responseTime: number
}

/**
 * 登录请求
 */
export interface LoginRequest {
  /** 用户名 */
  username: string
  /** 密码 */
  password: string
  /** 验证码UUID（失败3次后必填） */
  captchaUuid?: string
  /** 验证码（失败3次后必填） */
  captchaCode?: string
  /** 客户端IP地址（服务端填充） */
  ip?: string
  /** 记住我 */
  rememberMe?: boolean
}

/**
 * 登录响应
 */
export interface LoginResponse {
  /** JWT Token */
  token: string
  /** Token类型（固定为Bearer） */
  tokenType: string
  /** Token过期时间（时间戳，毫秒） */
  expiresIn: number
  /** 用户ID */
  userId: number
  /** 用户名 */
  username: string
  /** 真实姓名 */
  realName: string
}

/**
 * 上传文件响应
 */
export interface UploadResponse {
  /** 文件URL */
  url: string
  /** 文件名 */
  filename: string
  /** 文件大小（字节） */
  size: number
  /** 文件类型 */
  contentType: string
}

/**
 * 验证码响应
 */
export interface CaptchaResponse {
  /** 验证码图片URL */
  url: string
  /** 验证码UUID */
  uuid: string
}

/**
 * 数据字典类型
 */
export interface DictType {
  /** 字典ID */
  id: number
  /** 字典名称 */
  dictName: string
  /** 字典类型 */
  dictType: string
  /** 状态：0禁用，1启用 */
  status: 0 | 1
  /** 备注 */
  remark?: string
  /** 创建时间 */
  createTime?: string
  /** 更新时间 */
  updateTime?: string
}

/**
 * 数据字典项
 */
export interface DictItem {
  /** 字典项ID */
  id: number
  /** 字典类型ID */
  dictId: number
  /** 字典标签 */
  dictLabel: string
  /** 字典值 */
  dictValue: string
  /** 字典排序 */
  dictSort: number
  /** 状态：0禁用，1启用 */
  status: 0 | 1
  /** 备注 */
  remark?: string
  /** 创建时间 */
  createTime?: string
  /** 更新时间 */
  updateTime?: string
}

/**
 * 操作日志
 */
export interface OperationLog {
  /** 日志ID */
  id: number
  /** 操作模块 */
  module: string
  /** 操作类型 */
  operation: string
  /** 操作人ID */
  userId: number
  /** 操作人用户名 */
  username: string
  /** IP地址 */
  ipAddress?: string
  /** User-Agent */
  userAgent?: string
  /** 执行时长（毫秒） */
  duration?: number
  /** 状态：0失败，1成功 */
  status: 0 | 1
  /** 错误信息 */
  errorMsg?: string
  /** 创建时间 */
  createTime?: string
}

/**
 * 学生档案
 */
export interface StudentProfile {
  /** 档案ID */
  id: number
  /** 学生用户ID */
  studentId: number
  /** 学号 */
  studentNo: string
  /** 专业ID */
  majorId?: number
  /** 专业名称 */
  majorName?: string
  /** 年级（如2024表示2024级） */
  grade: number
  /** 班级ID */
  classId?: number
  /** 班级名称 */
  className?: string
  /** 入学年份 */
  enrollmentYear: number
  /** 身份证号 */
  idCard?: string
  /** 手机号 */
  phone?: string
  /** 邮箱 */
  email?: string
  /** 家庭住址 */
  familyAddress?: string
  /** 紧急联系人 */
  emergencyContact?: string
  /** 紧急联系人电话 */
  emergencyPhone?: string
  /** 学籍状态：1在读，2休学，3退学，4毕业 */
  status: 1 | 2 | 3 | 4
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 学分统计
 */
export interface StudentCredits {
  /** 统计ID */
  id: number
  /** 学生ID */
  studentId: number
  /** 学生姓名 */
  studentName: string
  /** 学号 */
  studentNumber: string
  /** 专业名称 */
  majorName: string
  /** 已修学分 */
  completedCredits: number
  /** 总学分要求 */
  totalCredits: number
  /** 平均绩点 */
  gpa?: number
  /** 是否满足毕业要求 */
  isEligibleForGraduation: boolean
  /** 统计时间 */
  statisticsDate?: string
}

/**
 * 学业预警
 */
export interface AcademicWarning {
  /** 预警ID */
  id: number
  /** 学生ID */
  studentId: number
  /** 学生姓名 */
  studentName: string
  /** 学号 */
  studentNumber: string
  /** 预警类型：1成绩预警，2出勤预警，3学分预警 */
  warningType: 1 | 2 | 3
  /** 预警级别：1一般，2严重，3紧急 */
  warningLevel: 1 | 2 | 3
  /** 预警原因 */
  reason: string
  /** 预警内容 */
  content: string
  /** 处理状态：0未处理，1处理中，2已处理 */
  status: 0 | 1 | 2
  /** 处理人ID */
  handlerId?: number
  /** 处理人姓名 */
  handlerName?: string
  /** 处理时间 */
  handleTime?: string
  /** 处理备注 */
  handleRemark?: string
  /** 创建时间 */
  createTime?: string
  /** 更新时间 */
  updateTime?: string
}

/**
 * 宿舍楼
 */
export interface DormBuilding {
  /** 宿舍楼ID */
  id: number
  /** 宿舍楼名称 */
  buildingName: string
  /** 楼栋编号（唯一） */
  buildingCode: string
  /** 性别限制：0不限，1男生，2女生 */
  gender: 0 | 1 | 2
  /** 楼层数 */
  floorCount: number
  /** 房间总数 */
  roomCount: number
  /** 管理员姓名 */
  managerName?: string
  /** 管理员电话 */
  managerPhone?: string
  /** 地址 */
  address?: string
  /** 状态：0停用，1启用 */
  status: 0 | 1
  /** 备注 */
  remark?: string
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 宿舍房间
 */
export interface DormRoom {
  /** 房间ID */
  id: number
  /** 宿舍楼ID */
  buildingId: number
  /** 宿舍楼名称（前端扩展字段） */
  buildingName?: string
  /** 房间号 */
  roomNumber: string
  /** 楼层 */
  floor: number
  /** 容纳人数 */
  capacity: number
  /** 已入住人数 */
  occupied: number
  /** 房间类型：standard标准，superior高级，suite套房 */
  roomType: 'standard' | 'superior' | 'suite'
  /** 设施描述（空调、热水器等） */
  facilities?: string
  /** 状态：0停用，1可用，2维修中 */
  status: 0 | 1 | 2
  /** 备注 */
  remark?: string
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 宿舍床位
 */
export interface DormBed {
  /** 床位ID */
  id: number
  /** 床位号 */
  bedNumber: string
  /** 房间ID */
  roomId: number
  /** 房间号（前端扩展字段） */
  roomNumber?: string
  /** 楼栋ID（冗余） */
  buildingId: number
  /** 床位状态：1可用，2已占用，3维修中，4停用 */
  bedStatus: 1 | 2 | 3 | 4
  /** 床位位置（上铺/下铺/左/右） */
  bedPosition?: string
  /** 学生ID */
  studentId?: number
  /** 学生姓名（冗余） */
  studentName?: string
  /** 学号 */
  studentNo?: string
  /** 分配日期 */
  assignDate?: string
  /** 释放日期 */
  releaseDate?: string
  /** 备注 */
  remark?: string
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 路由元信息
 */
export interface RouteMeta {
  /** 标题 */
  title: string
  /** 图标 */
  icon?: string
  /** 是否缓存 */
  keepAlive?: boolean
  /** 是否隐藏 */
  hidden?: boolean
  /** 权限标识 */
  permission?: string
}


/**
 * 部门信息
 */
export interface Department {
  /** 部门ID */
  id: number
  /** 部门编码 */
  code: string
  /** 部门名称 */
  name: string
  /** 父部门ID（0表示根节点） */
  parentId: number
  /** 部门类型：COLLEGE学院，DEPARTMENT系，MAJOR专业，CLASS班级，ADMIN_DEPT行政科室 */
  type: 'COLLEGE' | 'DEPARTMENT' | 'MAJOR' | 'CLASS' | 'ADMIN_DEPT'
  /** 部门负责人ID */
  leaderId?: number
  /** 联系电话 */
  phone?: string
  /** 邮箱 */
  email?: string
  /** 部门地址 */
  address?: string
  /** 排序字段 */
  sortOrder?: number
  /** 状态：0禁用，1启用 */
  status: 0 | 1
  /** 子部门（前端扩展字段） */
  children?: Department[]
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 菜单树形结构VO (用于前端路由生成)
 */
export interface MenuTreeVO {
  /** 菜单ID */
  id: number
  /** 菜单名称 */
  menuName: string
  /** 父菜单ID */
  parentId: number
  /** 路由路径 */
  path: string
  /** 组件路径 */
  component?: string
  /** 菜单图标 */
  icon?: string
  /** 菜单类型：1目录，2菜单，3按钮 */
  type: 1 | 2 | 3
  /** 权限标识 */
  perms?: string
  /** 显示顺序 */
  orderNum: number
  /** 菜单状态：0禁用，1启用 */
  status: 0 | 1
  /** 备注 */
  remark?: string
  /** 子菜单列表 */
  children?: MenuTreeVO[]
  /** 是否有子菜单 */
  hasChildren?: boolean
  /** 路由名称（用于前端路由） */
  name?: string
  /** 路由元信息 */
  meta?: RouteMeta
}

/**
 * 一卡通信息
 */
export interface Card {
  /** 卡片ID */
  id: number
  /** 卡号（唯一，8位数字） */
  cardNumber: string
  /** 持卡人ID */
  userId: number
  /** 持卡人姓名 */
  holderName: string
  /** 持卡人类型：STUDENT学生，TEACHER教职工，STAFF职工，TEMP临时 */
  holderType: 'STUDENT' | 'TEACHER' | 'STAFF' | 'TEMP'
  /** 学号/工号 */
  holderCode: string
  /** 身份证号（加密存储） */
  idCard?: string
  /** 手机号（加密存储） */
  phone?: string
  /** 卡片状态：NORMAL正常，LOST挂失，FROZEN冻结，CANCELLED注销 */
  status: 'NORMAL' | 'LOST' | 'FROZEN' | 'CANCELLED'
  /** 余额（精确到分） */
  balance: number
  /** 最后使用时间 */
  lastUseTime?: string
  /** 押金金额 */
  deposit?: number
  /** 物理卡号（IC卡物理ID） */
  physicalNumber?: string
  /** 密码（加密存储） */
  password?: string
  /** 日消费限额 */
  dailyLimit?: number
  /** 单次消费限额 */
  singleLimit?: number
  /** 发卡日期 */
  issueDate?: string
  /** 有效期开始日期 */
  validFrom?: string
  /** 有效期结束日期 */
  validUntil?: string
  /** 最后使用时间 */
  lastUsedTime?: string
  /** 版本号（乐观锁） */
  version?: number
  /** 备注 */
  remark?: string
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 学生缴费账单信息
 */
export interface StudentFee {
  /** 主键ID */
  id: number
  /** 账单编号（唯一，格式: BILL202410090000001） */
  billNo: string
  /** 学生ID */
  studentId: number
  /** 学生姓名 */
  studentName: string
  /** 学号 */
  studentNo: string
  /** 专业名称 */
  majorName?: string
  /** 年级 */
  grade?: number
  /** 学年（如：2024-2025） */
  academicYear: string
  /** 学期：1第一学期，2第二学期 */
  semester: 1 | 2
  /** 学费标准ID */
  standardId?: number
  /** 应缴学费（元） */
  tuitionFee: number
  /** 应缴住宿费（元） */
  accommodationFee: number
  /** 应缴书本费（元） */
  bookFee: number
  /** 应缴保险费（元） */
  insuranceFee: number
  /** 其他费用（元） */
  otherFee: number
  /** 奖学金抵扣（元） */
  scholarshipDeduction: number
  /** 助学金抵扣（元） */
  grantDeduction: number
  /** 应缴总额（元） */
  totalAmount: number
  /** 已缴金额（元） */
  paidAmount: number
  /** 欠费金额（元） */
  unpaidAmount: number
  /** 缴费状态：0未缴费，1部分缴费，2已缴清 */
  paymentStatus: 0 | 1 | 2
  /** 缴费截止日期 */
  dueDate: string
  /** 首次催缴时间 */
  firstRemindTime?: string
  /** 最后催缴时间 */
  lastRemindTime?: string
  /** 催缴次数 */
  remindCount?: number
  /** 备注说明 */
  remark?: string
  /** 创建时间 */
  createTime?: string
  /** 更新时间 */
  updateTime?: string
}


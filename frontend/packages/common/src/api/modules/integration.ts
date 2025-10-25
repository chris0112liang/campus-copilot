/**
 * 第三方集成API
 *
 * @author BaSui
 * @date 2025-10-24
 * @description 学信网、省教育厅、智慧教育平台、1+X证书等对接接口（与后端integration模块1个Controller完全对齐）
 */

import { get, post, put } from '../request'

// ==================== 类型定义 ====================

/** 学信网学生信息 */
export interface ChsiStudent {
  /** 学信网学生ID */
  chsiStudentId?: string
  /** 学生姓名 */
  studentName: string
  /** 身份证号 */
  idCard: string
  /** 性别 */
  gender: 'MALE' | 'FEMALE'
  /** 出生日期 */
  birthDate: string
  /** 民族 */
  nation?: string
  /** 学校代码 */
  schoolCode: string
  /** 学校名称 */
  schoolName: string
  /** 专业代码 */
  majorCode: string
  /** 专业名称 */
  majorName: string
  /** 学制 */
  studyLength: number
  /** 学历层次 */
  educationLevel: 'JUNIOR_COLLEGE' | 'BACHELOR' | 'MASTER' | 'DOCTOR'
  /** 入学日期 */
  enrollmentDate: string
  /** 学籍状态 */
  status?: 'STUDYING' | 'SUSPENDED' | 'GRADUATED' | 'DROPPED_OUT'
  /** 毕业日期 */
  graduationDate?: string
}

/** 学信网学生DTO */
export interface ChsiStudentDTO extends ChsiStudent {}

/** 教育厅上报数据 */
export interface EducationBureauData {
  /** 数据类型 */
  dataType: 'STUDENT' | 'TEACHER' | 'COURSE'
  /** 上报年份 */
  year: number
  /** 上报学期 */
  semester: number
  /** 数据内容 */
  dataContent: Record<string, any>
  /** 数据摘要 */
  summary?: string
  /** 备注 */
  remarks?: string
}

/** 教育厅上报数据DTO */
export interface EducationBureauDataDTO extends EducationBureauData {}

/** 教育厅上报记录 */
export interface EducationBureauReport {
  id: number
  /** 上报ID */
  reportId: string
  /** 数据类型 */
  dataType: 'STUDENT' | 'TEACHER' | 'COURSE'
  /** 上报年份 */
  year: number
  /** 上报学期 */
  semester: number
  /** 上报时间 */
  reportTime: string
  /** 上报状态 */
  status: 'PENDING' | 'SUCCESS' | 'FAILED'
  /** 响应消息 */
  responseMessage?: string
  /** 数据摘要 */
  summary?: string
}

/** 课程资源 */
export interface CourseResource {
  /** 资源ID */
  resourceId?: string
  /** 课程ID */
  courseId: string
  /** 课程名称 */
  courseName: string
  /** 资源标题 */
  resourceTitle: string
  /** 资源类型 */
  resourceType: 'VIDEO' | 'DOCUMENT' | 'IMAGE' | 'AUDIO' | 'PACKAGE'
  /** 资源URL */
  resourceUrl?: string
  /** 文件大小 */
  fileSize?: number
  /** 文件格式 */
  fileFormat?: string
  /** 资源描述 */
  description?: string
  /** 上传者 */
  uploader?: string
  /** 上传时间 */
  uploadTime?: string
  /** 共享范围 */
  shareScope?: 'PUBLIC' | 'SCHOOL' | 'PRIVATE'
  /** 下载次数 */
  downloadCount?: number
  /** 资源标签 */
  tags?: string[]
}

/** 课程资源DTO */
export interface CourseResourceDTO extends CourseResource {}

/** 1+X证书信息 */
export interface VocationalCert {
  /** 证书编号 */
  certNo?: string
  /** 证书名称 */
  certName: string
  /** 证书类型 */
  certType: 'X_CERTIFICATE' | 'SKILL_CERTIFICATE'
  /** 学生姓名 */
  studentName: string
  /** 身份证号 */
  studentIdCard: string
  /** 学校名称 */
  schoolName?: string
  /** 专业名称 */
  majorName?: string
  /** 证书等级 */
  certLevel?: 'JUNIOR' | 'INTERMEDIATE' | 'SENIOR'
  /** 发证机构 */
  issueOrg?: string
  /** 发证日期 */
  issueDate?: string
  /** 有效期至 */
  validUntil?: string
  /** 证书状态 */
  status?: 'VALID' | 'EXPIRED' | 'REVOKED'
  /** 吊销原因 */
  revokeReason?: string
}

/** 1+X证书DTO */
export interface VocationalCertDTO extends VocationalCert {}

// ==================== 学信网API (ChsiService) ====================

/**
 * 学生学籍注册
 * 向学信网注册学生学籍信息
 */
export function registerChsiStudent(data: ChsiStudentDTO): Promise<string> {
  return post<string>('/api/education/chsi/register', data)
}

/**
 * 更新学籍状态
 * 更新学信网学生的学籍状态（在读、休学、毕业、退学）
 */
export function updateChsiStudentStatus(chsiStudentId: string, newStatus: string): Promise<void> {
  return put<void>('/api/education/chsi/status', null, {
    params: { chsiStudentId, newStatus }
  })
}

/**
 * 查询学生学籍信息
 * 从学信网查询指定学生的学籍信息
 */
export function queryChsiStudentInfo(studentId: string): Promise<ChsiStudentDTO> {
  return get<ChsiStudentDTO>(`/api/education/chsi/student/${studentId}`)
}

/**
 * 上报毕业证书信息
 * 向学信网上报学生毕业证书信息
 */
export function reportGraduationCertificate(
  chsiStudentId: string,
  certNo: string
): Promise<void> {
  return post<void>('/api/education/chsi/graduation', null, {
    params: { chsiStudentId, certNo }
  })
}

// ==================== 省教育厅API (EducationBureauService) ====================

/**
 * 上报学生数据
 * 向省教育厅上报学生相关数据
 */
export function reportStudentData(data: EducationBureauDataDTO): Promise<string> {
  return post<string>('/api/education/bureau/report/student', data)
}

/**
 * 上报教师数据
 * 向省教育厅上报教师相关数据
 */
export function reportTeacherData(data: EducationBureauDataDTO): Promise<string> {
  return post<string>('/api/education/bureau/report/teacher', data)
}

/**
 * 上报课程数据
 * 向省教育厅上报课程相关数据
 */
export function reportCourseData(data: EducationBureauDataDTO): Promise<string> {
  return post<string>('/api/education/bureau/report/course', data)
}

/**
 * 查询上报历史
 * 查询指定时间范围内的教育厅上报历史记录
 */
export function queryReportHistory(
  startDate: string,
  endDate: string
): Promise<EducationBureauReport[]> {
  return get<EducationBureauReport[]>('/api/education/bureau/report/history', {
    startDate,
    endDate
  })
}

// ==================== 智慧教育平台API (SmartEduService) ====================

/**
 * 上传课程资源
 * 上传课程资源到智慧教育云平台
 */
export function uploadCourseResource(resource: CourseResourceDTO): Promise<string> {
  return post<string>('/api/education/smartedu/upload', resource)
}

/**
 * 下载课程资源
 * 从智慧教育云平台下载课程资源
 */
export function downloadCourseResource(resourceId: string): Promise<CourseResourceDTO> {
  return get<CourseResourceDTO>(`/api/education/smartedu/resource/${resourceId}`)
}

/**
 * 共享课程到其他学校
 * 将课程资源共享给其他学校使用
 */
export function shareCourse(courseId: string, targetSchools: string[]): Promise<void> {
  return post<void>('/api/education/smartedu/share', null, {
    params: { courseId, targetSchools: targetSchools.join(',') }
  })
}

/**
 * 查询共享课程列表
 * 查询智慧教育平台上的共享课程资源
 */
export function querySharedCourses(keyword?: string): Promise<CourseResourceDTO[]> {
  return get<CourseResourceDTO[]>('/api/education/smartedu/courses', { keyword })
}

// ==================== 1+X证书API (VocationalCertService) ====================

/**
 * 申请职业技能等级证书
 * 向1+X证书平台申请职业技能等级证书
 */
export function applyVocationalCertificate(certDTO: VocationalCertDTO): Promise<string> {
  return post<string>('/api/education/voccert/apply', certDTO)
}

/**
 * 查询证书信息
 * 从1+X证书平台查询证书详细信息
 */
export function queryVocationalCertificate(certNo: string): Promise<VocationalCertDTO> {
  return get<VocationalCertDTO>(`/api/education/voccert/certificate/${certNo}`)
}

/**
 * 验证证书真伪
 * 验证1+X证书的真伪和有效性
 */
export function verifyVocationalCertificate(
  certNo: string,
  studentIdCard: string
): Promise<boolean> {
  return post<boolean>('/api/education/voccert/verify', null, {
    params: { certNo, studentIdCard }
  })
}

/**
 * 吊销证书
 * 吊销指定的1+X职业技能等级证书
 */
export function revokeVocationalCertificate(certNo: string, reason: string): Promise<void> {
  return post<void>('/api/education/voccert/revoke', null, {
    params: { certNo, reason }
  })
}

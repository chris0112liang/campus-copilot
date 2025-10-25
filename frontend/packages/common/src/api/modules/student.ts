/**
 * 学生管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 学生信息增删改查等接口
 */

import { get, post, put, del } from '../request'
import type { PageParams, PageResult } from '../../types'

/**
 * 学生信息
 */
export interface Student {
  /** 学生ID */
  id: number
  /** 学号 */
  studentNo: string
  /** 姓名 */
  name: string
  /** 性别：0未知，1男，2女 */
  gender?: 0 | 1 | 2
  /** 出生日期 */
  birthDate?: string
  /** 身份证号 */
  idCard?: string
  /** 手机号 */
  phone?: string
  /** 邮箱 */
  email?: string
  /** 专业ID */
  majorId?: number
  /** 专业名称 */
  majorName?: string
  /** 班级ID */
  classId?: number
  /** 班级名称 */
  className?: string
  /** 年级 */
  grade?: string
  /** 入学日期 */
  enrollmentDate?: string
  /** 状态：0在读，1休学，2退学，3毕业 */
  status: 0 | 1 | 2 | 3
  /** 备注 */
  remark?: string
  /** 创建时间 */
  createdAt?: string
  /** 更新时间 */
  updatedAt?: string
}

/**
 * 分页查询学生列表
 *
 * @param params 分页参数
 * @returns 分页结果
 */
export function getStudentList(params: PageParams & {
  studentNo?: string
  name?: string
  majorId?: number
  classId?: number
  grade?: string
  status?: 0 | 1 | 2 | 3
}): Promise<PageResult<Student>> {
  return get<PageResult<Student>>('/api/education/students', params)
}

/**
 * 根据ID查询学生详情
 *
 * @param id 学生ID
 * @returns 学生信息
 */
export function getStudentById(id: number): Promise<Student> {
  return get<Student>(`/api/education/students/${id}`)
}

/**
 * 根据学号查询学生
 *
 * @param studentNo 学号
 * @returns 学生信息
 */
export function getStudentByNo(studentNo: string): Promise<Student> {
  return get<Student>(`/api/education/students/no/${studentNo}`)
}

/**
 * 创建学生
 *
 * @param data 学生数据
 * @returns 创建结果
 */
export function createStudent(data: Partial<Student>): Promise<void> {
  return post<void>('/api/education/students', data)
}

/**
 * 更新学生信息
 *
 * @param id 学生ID
 * @param data 学生数据
 * @returns 更新结果
 */
export function updateStudent(id: number, data: Partial<Student>): Promise<void> {
  return put<void>(`/api/education/students/${id}`, data)
}

/**
 * 删除学生
 *
 * @param id 学生ID
 * @returns 删除结果
 */
export function deleteStudent(id: number): Promise<void> {
  return del<void>(`/api/education/students/${id}`)
}

/**
 * 批量删除学生
 *
 * @param ids 学生ID数组
 * @returns 删除结果
 */
export function batchDeleteStudents(ids: number[]): Promise<void> {
  return del<void>('/api/education/students/batch', { ids })
}

/**
 * 修改学生状态
 *
 * @param id 学生ID
 * @param status 状态：0在读，1休学，2退学，3毕业
 * @returns 修改结果
 */
export function updateStudentStatus(id: number, status: 0 | 1 | 2 | 3): Promise<void> {
  return put<void>(`/api/education/students/${id}/status`, null, { params: { status } })
}

/**
 * 查询班级学生列表
 *
 * @param classId 班级ID
 * @returns 学生列表
 */
export function getStudentsByClass(classId: number): Promise<Student[]> {
  return get<Student[]>(`/api/education/students/class/${classId}`)
}

/**
 * 查询专业学生列表
 *
 * @param majorId 专业ID
 * @returns 学生列表
 */
export function getStudentsByMajor(majorId: number): Promise<Student[]> {
  return get<Student[]>(`/api/education/students/major/${majorId}`)
}

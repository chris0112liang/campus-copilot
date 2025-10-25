/**
 * 课程管理API
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 课程增删改查接口（基于后端CourseController）
 */

import { get, post, put, del } from '../request'
import type { CourseDTO, CourseVO, PageResult } from '../../types'

/**
 * 新增课程
 *
 * @param data 课程数据
 * @returns 课程ID
 */
export function addCourse(data: CourseDTO): Promise<number> {
  return post<number>('/api/edu/courses', data)
}

/**
 * 删除课程
 *
 * @param id 课程ID
 * @returns 操作结果
 */
export function deleteCourse(id: number): Promise<void> {
  return del<void>(`/api/edu/courses/${id}`)
}

/**
 * 修改课程
 *
 * @param data 课程数据
 * @returns 操作结果
 */
export function updateCourse(data: CourseDTO): Promise<void> {
  return put<void>('/api/edu/courses', data)
}

/**
 * 查询课程详情
 *
 * @param id 课程ID
 * @returns 课程详情
 */
export function getCourseById(id: number): Promise<CourseVO> {
  return get<CourseVO>(`/api/edu/courses/${id}`)
}

/**
 * 分页查询课程
 *
 * @param params 分页参数
 * @returns 分页结果
 */
export function pageCourses(params: {
  current?: number
  size?: number
}): Promise<PageResult<CourseVO>> {
  return get<PageResult<CourseVO>>('/api/edu/courses/page', params)
}

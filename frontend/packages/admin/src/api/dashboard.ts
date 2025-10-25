/**
 * 首页仪表盘API
 * 
 * @author BaSui
 * @date 2024-01-15
 */

import { http } from '@smart-campus/common'

/**
 * 获取仪表盘统计数据
 */
export const getDashboardStats = () => {
  return http.get<{
    userCount: number
    studentCount: number
    teacherCount: number
    courseCount: number
    classCount: number
    majorCount: number
    examCount: number
    aiChatCount: number
    noticeCount: number
    repairCount: number
  }>('/api/dashboard/stats')
}

/**
 * 获取今日统计
 */
export const getTodayStats = () => {
  return http.get<{
    newStudents: number
    newCourses: number
    todayAttendance: number
    todayLeaves: number
    todayNotices: number
    todayChats: number
  }>('/api/dashboard/today')
}

/**
 * 获取最近活动
 */
export const getRecentActivities = () => {
  return http.get<{
    activities: Array<{
      id: number
      type: string
      title: string
      description: string
      time: string
      icon: string
      color: string
    }>
  }>('/api/dashboard/activities')
}

/**
 * 获取系统公告
 */
export const getSystemNotices = () => {
  return http.get<{
    notices: Array<{
      id: number
      title: string
      content: string
      type: 'info' | 'warning' | 'error' | 'success'
      createTime: string
    }>
  }>('/api/dashboard/notices')
}

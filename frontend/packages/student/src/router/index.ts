/**
 * 路由配置
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生门户路由配置
 */

import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'

// 公共路由
const publicRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在', hidden: true }
  }
]

// 学生专属路由
const studentRoutes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/components/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: '/profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'User' }
      },
      {
        path: '/course',
        name: 'Course',
        meta: { title: '课程中心', icon: 'Reading' },
        children: [
          {
            path: 'list',
            name: 'CourseList',
            component: () => import('@/views/course/list.vue'),
            meta: { title: '课程查询' }
          },
          {
            path: 'selection',
            name: 'CourseSelection',
            component: () => import('@/views/course/selection.vue'),
            meta: { title: '选课管理' }
          },
          {
            path: 'schedule',
            name: 'CourseSchedule',
            component: () => import('@/views/course/schedule.vue'),
            meta: { title: '我的课表' }
          }
        ]
      },
      {
        path: '/score',
        name: 'Score',
        meta: { title: '成绩管理', icon: 'TrendCharts' },
        children: [
          {
            path: 'query',
            name: 'ScoreQuery',
            component: () => import('@/views/score/query.vue'),
            meta: { title: '成绩查询' }
          },
          {
            path: 'analysis',
            name: 'ScoreAnalysis',
            component: () => import('@/views/score/analysis.vue'),
            meta: { title: '成绩分析' }
          },
          {
            path: 'credit',
            name: 'Credit',
            component: () => import('@/views/score/credit.vue'),
            meta: { title: '学分统计' }
          }
        ]
      },
      {
        path: '/attendance',
        name: 'Attendance',
        meta: { title: '考勤管理', icon: 'Calendar' },
        children: [
          {
            path: 'sign',
            name: 'AttendanceSign',
            component: () => import('@/views/attendance/sign.vue'),
            meta: { title: '考勤签到' }
          },
          {
            path: 'leave',
            name: 'AttendanceLeave',
            component: () => import('@/views/attendance/leave.vue'),
            meta: { title: '请假申请' }
          },
          {
            path: 'record',
            name: 'AttendanceRecord',
            component: () => import('@/views/attendance/record.vue'),
            meta: { title: '考勤记录' }
          }
        ]
      },
      {
        path: '/dorm',
        name: 'Dorm',
        meta: { title: '宿舍管理', icon: 'House' },
        children: [
          {
            path: 'info',
            name: 'DormInfo',
            component: () => import('@/views/dorm/info.vue'),
            meta: { title: '我的宿舍' }
          },
          {
            path: 'repair',
            name: 'DormRepair',
            component: () => import('@/views/dorm/repair.vue'),
            meta: { title: '报修申请' }
          },
          {
            path: 'visitor',
            name: 'DormVisitor',
            component: () => import('@/views/dorm/visitor.vue'),
            meta: { title: '访客登记' }
          }
        ]
      },
      {
        path: '/finance',
        name: 'Finance',
        meta: { title: '学费管理', icon: 'Wallet' },
        children: [
          {
            path: 'bill',
            name: 'FinanceBill',
            component: () => import('@/views/finance/bill.vue'),
            meta: { title: '学费账单' }
          },
          {
            path: 'payment',
            name: 'FinancePayment',
            component: () => import('@/views/finance/payment.vue'),
            meta: { title: '缴费记录' }
          }
        ]
      },
      {
        path: '/notice',
        name: 'Notice',
        meta: { title: '通知消息', icon: 'Bell' },
        children: [
          {
            path: 'announcement',
            name: 'Announcement',
            component: () => import('@/views/notice/announcement.vue'),
            meta: { title: '通知公告' }
          },
          {
            path: 'message',
            name: 'Message',
            component: () => import('@/views/notice/message.vue'),
            meta: { title: '个人消息' }
          }
        ]
      }
    ]
  },
  // 捕获所有未匹配的路由
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [...publicRoutes, ...studentRoutes]
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  // 🔥 BaSui注释：暂时关闭登录验证，让所有页面都能访问
  const userStore = useUserStore()

  // 设置页面标题
  document.title = `${to.meta.title || '智慧校园'} - 学生门户`

  // 模拟登录状态（给个假的token）
  if (!userStore.token) {
    userStore.token = 'mock-token-for-testing'
    userStore.userInfo = {
      id: 1,
      username: 'student',
      nickname: '测试学生',
      studentNo: '2022010101',
      major: '计算机科学与技术',
      className: '计科2201班',
      roles: ['student'],
      permissions: ['*']
    }
  }

  // 所有路由都放行
  next()
})

export default router
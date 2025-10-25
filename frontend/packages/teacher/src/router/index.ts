import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@smart-campus/common'
import { ElMessage } from 'element-plus'

// 静态路由
const constantRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/404',
    name: '404',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '404', hidden: true }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '工作台', icon: 'Monitor' }
      }
    ]
  }
]

// 动态路由（根据角色权限动态加载）
const asyncRoutes: RouteRecordRaw[] = [
  {
    path: '/course',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/course/list',
    meta: { title: '我的课程', icon: 'Reading' },
    children: [
      {
        path: 'list',
        name: 'CourseList',
        component: () => import('@/views/course/list/index.vue'),
        meta: { title: '课程列表' }
      },
      {
        path: 'schedule',
        name: 'CourseSchedule',
        component: () => import('@/views/course/schedule/index.vue'),
        meta: { title: '课表查询' }
      },
      {
        path: 'detail/:id',
        name: 'CourseDetail',
        component: () => import('@/views/course/detail/index.vue'),
        meta: { title: '课程详情', hidden: true }
      }
    ]
  },
  {
    path: '/score',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/score/input',
    meta: { title: '成绩管理', icon: 'DocumentCopy' },
    children: [
      {
        path: 'input',
        name: 'ScoreInput',
        component: () => import('@/views/score/input/index.vue'),
        meta: { title: '成绩录入' }
      },
      {
        path: 'query',
        name: 'ScoreQuery',
        component: () => import('@/views/score/query/index.vue'),
        meta: { title: '成绩查询' }
      },
      {
        path: 'statistics',
        name: 'ScoreStatistics',
        component: () => import('@/views/score/statistics/index.vue'),
        meta: { title: '成绩统计' }
      }
    ]
  },
  {
    path: '/attendance',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/attendance/sign',
    meta: { title: '考勤管理', icon: 'Calendar' },
    children: [
      {
        path: 'sign',
        name: 'AttendanceSign',
        component: () => import('@/views/attendance/sign/index.vue'),
        meta: { title: '签到管理' }
      },
      {
        path: 'record',
        name: 'AttendanceRecord',
        component: () => import('@/views/attendance/record/index.vue'),
        meta: { title: '考勤记录' }
      },
      {
        path: 'leave',
        name: 'LeaveApproval',
        component: () => import('@/views/attendance/leave/index.vue'),
        meta: { title: '请假审批' }
      },
      {
        path: 'statistics',
        name: 'AttendanceStatistics',
        component: () => import('@/views/attendance/statistics/index.vue'),
        meta: { title: '考勤统计' }
      }
    ]
  },
  {
    path: '/homework',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/homework/publish',
    meta: { title: '作业管理', icon: 'Edit' },
    children: [
      {
        path: 'publish',
        name: 'HomeworkPublish',
        component: () => import('@/views/homework/publish/index.vue'),
        meta: { title: '作业发布' }
      },
      {
        path: 'review',
        name: 'HomeworkReview',
        component: () => import('@/views/homework/review/index.vue'),
        meta: { title: '作业批改' }
      },
      {
        path: 'ai-review',
        name: 'HomeworkAIReview',
        component: () => import('@/views/homework/ai-review/index.vue'),
        meta: { title: 'AI辅助批改' }
      },
      {
        path: 'statistics',
        name: 'HomeworkStatistics',
        component: () => import('@/views/homework/statistics/index.vue'),
        meta: { title: '作业统计' }
      }
    ]
  },
  {
    path: '/student',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/student/list',
    meta: { title: '学生管理', icon: 'User' },
    children: [
      {
        path: 'list',
        name: 'StudentList',
        component: () => import('@/views/student/list/index.vue'),
        meta: { title: '学生名单' }
      },
      {
        path: 'info/:id',
        name: 'StudentInfo',
        component: () => import('@/views/student/info/index.vue'),
        meta: { title: '学生信息', hidden: true }
      },
      {
        path: 'performance',
        name: 'StudentPerformance',
        component: () => import('@/views/student/performance/index.vue'),
        meta: { title: '学生表现' }
      }
    ]
  },
  {
    path: '/evaluation',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/evaluation/view',
    meta: { title: '教学评价', icon: 'Star' },
    children: [
      {
        path: 'view',
        name: 'EvaluationView',
        component: () => import('@/views/evaluation/view/index.vue'),
        meta: { title: '查看评价' }
      },
      {
        path: 'feedback',
        name: 'EvaluationFeedback',
        component: () => import('@/views/evaluation/feedback/index.vue'),
        meta: { title: '教学反馈' }
      }
    ]
  },
  {
    path: '/profile',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/profile/info',
    meta: { title: '个人中心', icon: 'UserFilled' },
    children: [
      {
        path: 'info',
        name: 'ProfileInfo',
        component: () => import('@/views/profile/info/index.vue'),
        meta: { title: '个人信息' }
      },
      {
        path: 'password',
        name: 'ProfilePassword',
        component: () => import('@/views/profile/password/index.vue'),
        meta: { title: '修改密码' }
      },
      {
        path: 'workload',
        name: 'ProfileWorkload',
        component: () => import('@/views/profile/workload/index.vue'),
        meta: { title: '工作量统计' }
      }
    ]
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory('/teacher/'),
  routes: constantRoutes,
  scrollBehavior: () => ({ top: 0 })
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  // 设置页面标题
  document.title = `${to.meta.title || '教师门户'} - 智慧校园`

  // 白名单路由直接放行
  const whiteList = ['/login', '/404']
  if (whiteList.includes(to.path)) {
    next()
    return
  }

  // 检查登录状态
  const userStore = useUserStore()
  const hasToken = userStore.token

  if (hasToken) {
    if (to.path === '/login') {
      // 已登录访问登录页，重定向到首页
      next({ path: '/' })
    } else {
      // 检查是否有用户信息
      const hasUserInfo = userStore.username
      if (hasUserInfo) {
        next()
      } else {
        try {
          // 获取用户信息
          await userStore.getCurrentUser()

          // TODO: 根据角色动态添加路由
          // 暂时添加所有异步路由
          asyncRoutes.forEach(route => {
            router.addRoute(route)
          })

          // hack 方法确保 addRoute 已完成
          next({ ...to, replace: true })
        } catch (error) {
          // 获取用户信息失败，清除token并跳转登录页
          userStore.logout()
          ElMessage.error('获取用户信息失败，请重新登录')
          next(`/login?redirect=${to.path}`)
        }
      }
    }
  } else {
    // 未登录跳转登录页
    next(`/login?redirect=${to.path}`)
  }
})

// 路由错误处理
router.onError((error) => {
  console.error('路由错误:', error)
  ElMessage.error('页面加载失败')
})

export default router
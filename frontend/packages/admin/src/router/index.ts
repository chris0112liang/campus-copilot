/**
 * 路由配置
 *
 * @author BaSui
 * @date 2025-10-09
 * @description Vue Router配置 - 路由守卫、动态路由加载
 */

import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore, useMenuStore } from '@smart-campus/common'
import { ElMessage } from 'element-plus'

// 静态路由（不需要权限）
const staticRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/',
    redirect: '/dashboard'
  }
]

// 动态路由（需要权限）
export const asyncRoutes: RouteRecordRaw[] = [
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/dashboard/index',
    children: [
      {
        path: 'index',
        name: 'DashboardIndex',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      }
    ]
  },
  {
    path: '/system',
    name: 'System',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/system/user',
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      {
        path: 'user',
        name: 'SystemUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'role',
        name: 'SystemRole',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', icon: 'UserFilled' }
      },
      {
        path: 'menu',
        name: 'SystemMenu',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: '菜单管理', icon: 'Menu' }
      },
      {
        path: 'operation-log',
        name: 'SystemOperationLog',
        component: () => import('@/views/system/operation-log/index.vue'),
        meta: { title: '操作日志', icon: 'Document' }
      }
    ]
  },
  {
    path: '/education',
    name: 'Education',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/education/student',
    meta: { title: '教务管理', icon: 'Reading' },
    children: [
      {
        path: 'student',
        name: 'EducationStudent',
        component: () => import('@/views/education/student/index.vue'),
        meta: { title: '学生管理', icon: 'Avatar' }
      },
      {
        path: 'major',
        name: 'EducationMajor',
        component: () => import('@/views/education/major/index.vue'),
        meta: { title: '专业管理', icon: 'Notebook' }
      },
      {
        path: 'class',
        name: 'EducationClass',
        component: () => import('@/views/education/class/index.vue'),
        meta: { title: '班级管理', icon: 'School' }
      },
      {
        path: 'course',
        name: 'EducationCourse',
        component: () => import('@/views/education/course/index.vue'),
        meta: { title: '课程管理', icon: 'Reading' }
      },
      {
        path: 'enrollment',
        name: 'EducationEnrollment',
        component: () => import('@/views/education/enrollment/index.vue'),
        meta: { title: '选课管理', icon: 'Edit' }
      },
      {
        path: 'score',
        name: 'EducationScore',
        component: () => import('@/views/education/score/index.vue'),
        meta: { title: '成绩管理', icon: 'TrendCharts' }
      },
      {
        path: 'exam',
        name: 'EducationExam',
        component: () => import('@/views/education/exam/index.vue'),
        meta: { title: '考试管理', icon: 'EditPen' }
      }
    ]
  },
  {
    path: '/ai',
    name: 'AI',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/ai/chat',
    meta: { title: 'AI功能', icon: 'ChatDotRound' },
    children: [
      {
        path: 'chat',
        name: 'AIChat',
        component: () => import('@/views/ai/chat/index.vue'),
        meta: { title: 'AI对话', icon: 'ChatLineRound' }
      },
      {
        path: 'homework',
        name: 'AIHomework',
        component: () => import('@/views/ai/homework/index.vue'),
        meta: { title: '作业批改', icon: 'DocumentChecked' }
      },
      {
        path: 'statistics',
        name: 'AIStatistics',
        component: () => import('@/views/ai/statistics/index.vue'),
        meta: { title: '使用统计', icon: 'DataAnalysis' }
      }
    ]
  },
  {
    path: '/dorm',
    name: 'Dorm',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/dorm/building',
    meta: { title: '宿舍管理', icon: 'House' },
    children: [
      {
        path: 'building',
        name: 'DormBuilding',
        component: () => import('@/views/dorm/building/index.vue'),
        meta: { title: '宿舍楼管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'room',
        name: 'DormRoom',
        component: () => import('@/views/dorm/room/index.vue'),
        meta: { title: '房间管理', icon: 'House' }
      },
      {
        path: 'assignment',
        name: 'DormAssignment',
        component: () => import('@/views/dorm/assignment/index.vue'),
        meta: { title: '分配管理', icon: 'UserFilled' }
      },
      {
        path: 'repair',
        name: 'DormRepair',
        component: () => import('@/views/dorm/repair/index.vue'),
        meta: { title: '报修管理', icon: 'Tools' }
      }
    ]
  },
  // 财务管理路由
  {
    path: '/finance',
    name: 'Finance',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/finance/tuition-standard',
    meta: { title: '财务管理', icon: 'Wallet' },
    children: [
      {
        path: 'tuition-standard',
        name: 'FinanceTuitionStandard',
        component: () => import('@/views/finance/tuition-standard/index.vue'),
        meta: { title: '学费标准', icon: 'Money' }
      },
      {
        path: 'student-fee',
        name: 'FinanceStudentFee',
        component: () => import('@/views/finance/student-fee/index.vue'),
        meta: { title: '学生账单', icon: 'Ticket' }
      }
    ]
  },
  // 考勤管理路由
  {
    path: '/attendance',
    name: 'Attendance',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/attendance/record',
    meta: { title: '考勤管理', icon: 'Calendar' },
    children: [
      {
        path: 'record',
        name: 'AttendanceRecord',
        component: () => import('@/views/attendance/record/index.vue'),
        meta: { title: '考勤记录', icon: 'Clock' }
      },
      {
        path: 'leave',
        name: 'AttendanceLeave',
        component: () => import('@/views/attendance/leave/index.vue'),
        meta: { title: '请假管理', icon: 'Document' }
      },
      {
        path: 'sign-code',
        name: 'AttendanceSignCode',
        component: () => import('@/views/attendance/sign-code/index.vue'),
        meta: { title: '签到码', icon: 'Stamp' }
      }
    ]
  },
  // 通知管理路由
  {
    path: '/notice',
    name: 'Notice',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/notice/announcement',
    meta: { title: '通知管理', icon: 'Bell' },
    children: [
      {
        path: 'announcement',
        name: 'NoticeAnnouncement',
        component: () => import('@/views/notice/announcement/index.vue'),
        meta: { title: '通知公告', icon: 'Notification' }
      },
      {
        path: 'message',
        name: 'NoticeMessage',
        component: () => import('@/views/notice/message/index.vue'),
        meta: { title: '消息管理', icon: 'Message' }
      },
      {
        path: 'mail',
        name: 'NoticeMail',
        component: () => import('@/views/notice/mail/index.vue'),
        meta: { title: '邮件管理', icon: 'Promotion' }
      }
    ]
  },
  // 文件管理路由
  {
    path: '/file',
    name: 'File',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/file/list',
    meta: { title: '文件管理', icon: 'Folder' },
    children: [
      {
        path: 'list',
        name: 'FileList',
        component: () => import('@/views/file/list/index.vue'),
        meta: { title: '文件列表', icon: 'Files' }
      },
      {
        path: 'import',
        name: 'FileImport',
        component: () => import('@/views/file/import/index.vue'),
        meta: { title: '批量导入', icon: 'Upload' }
      }
    ]
  },
  // 图书馆管理路由
  {
    path: '/library',
    name: 'Library',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/library/book',
    meta: { title: '图书馆管理', icon: 'Collection' },
    children: [
      {
        path: 'book',
        name: 'LibraryBook',
        component: () => import('@/views/library/book/index.vue'),
        meta: { title: '图书管理', icon: 'Notebook' }
      },
      {
        path: 'borrow',
        name: 'LibraryBorrow',
        component: () => import('@/views/library/borrow/index.vue'),
        meta: { title: '借阅管理', icon: 'Reading' }
      },
      // TODO: 座位预约页面待开发
      // {
      //   path: 'seat',
      //   name: 'LibrarySeat',
      //   component: () => import('@/views/library/seat/index.vue'),
      //   meta: { title: '座位预约', icon: 'Position' }
      // },
      // TODO: 罚款管理页面待开发
      // {
      //   path: 'fine',
      //   name: 'LibraryFine',
      //   component: () => import('@/views/library/fine/index.vue'),
      //   meta: { title: '罚款管理', icon: 'WalletFilled' }
      // },
      {
        path: 'recommend',
        name: 'LibraryRecommend',
        component: () => import('@/views/library/recommend/index.vue'),
        meta: { title: '智能推荐', icon: 'MagicStick' }
      }
    ]
  },
  // 一卡通管理路由
  {
    path: '/card',
    name: 'Card',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/card/manage',
    meta: { title: '一卡通管理', icon: 'CreditCard' },
    children: [
      {
        path: 'manage',
        name: 'CardManage',
        component: () => import('@/views/card/manage/index.vue'),
        meta: { title: '卡片管理', icon: 'Postcard' }
      },
      {
        path: 'recharge',
        name: 'CardRecharge',
        component: () => import('@/views/card/recharge/index.vue'),
        meta: { title: '充值管理', icon: 'Coin' }
      },
      {
        path: 'transaction',
        name: 'CardTransaction',
        component: () => import('@/views/card/transaction/index.vue'),
        meta: { title: '消费记录', icon: 'List' }
      },
      {
        path: 'merchant',
        name: 'CardMerchant',
        component: () => import('@/views/card/merchant/index.vue'),
        meta: { title: '商户管理', icon: 'Shop' }
      },
      {
        path: 'access',
        name: 'CardAccess',
        component: () => import('@/views/card/access/index.vue'),
        meta: { title: '门禁管理', icon: 'Lock' }
      }
    ]
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/components/layout/AppLayout.vue'),
    redirect: '/profile/index',
    meta: { title: '个人中心', hidden: true },
    children: [
      {
        path: 'index',
        name: 'ProfileIndex',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', icon: 'User' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: staticRoutes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  const menuStore = useMenuStore()

  // 设置页面标题
  document.title = `${to.meta.title || '智慧校园'} - 管理后台`

  // 白名单路由
  const whiteList = ['/login']

  if (userStore.isLoggedIn) {
    if (to.path === '/login') {
      next({ path: '/' })
    } else {
      // 动态加载用户菜单并生成路由（首次加载时）
      if (!menuStore.isLoaded && userStore.userInfo?.id) {
        try {
          // 从后端加载用户菜单
          await menuStore.loadUserMenu(userStore.userInfo.id)

          // 添加静态的asyncRoutes作为后备（优先使用后端菜单，如果没有就用静态配置）
          if (menuStore.routes.length > 0) {
            // TODO: 将menuStore的路由配置转换为Vue Router格式（需要根据component字符串动态导入）
            console.log('从后端加载到的菜单路由:', menuStore.routes)
          }

          // 当前先使用静态路由作为后备
          asyncRoutes.forEach(route => {
            router.addRoute(route)
          })

          // 重新导航到目标页面
          next({ ...to, replace: true })
        } catch (error) {
          console.error('加载菜单失败:', error)
          ElMessage.error('加载菜单失败,请重新登录')
          await userStore.logout()
          next(`/login?redirect=${to.path}`)
        }
      } else {
        next()
      }
    }
  } else {
    if (whiteList.includes(to.path)) {
      next()
    } else {
      ElMessage.warning('请先登录')
      next(`/login?redirect=${to.path}`)
    }
  }
})

export default router

/**
 * Vue Router配置
 *
 * @author BaSui 😎
 * @date 2025-10-23
 * @description 公共门户路由配置 - 4个核心页面
 */

import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/home/index.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/documents',
    name: 'Documents',
    component: () => import('@/views/documents/index.vue'),
    meta: { title: '公开文件' }
  },
  {
    path: '/documents/:id',
    name: 'DocumentDetail',
    component: () => import('@/views/documents/detail.vue'),
    meta: { title: '文件详情' }
  },
  {
    path: '/recruitment',
    name: 'Recruitment',
    component: () => import('@/views/recruitment/index.vue'),
    meta: { title: '招生信息' }
  },
  {
    path: '/recruitment/:id',
    name: 'RecruitmentDetail',
    component: () => import('@/views/recruitment/detail.vue'),
    meta: { title: '招生详情' }
  },
  {
    path: '/finance',
    name: 'Finance',
    component: () => import('@/views/finance/index.vue'),
    meta: { title: '财务公开' }
  },
  {
    path: '/finance/:id',
    name: 'FinanceDetail',
    component: () => import('@/views/finance/detail.vue'),
    meta: { title: '财务详情' }
  },
  {
    path: '/faq',
    name: 'Faq',
    component: () => import('@/views/faq/index.vue'),
    meta: { title: '常见问题' }
  },
  {
    path: '/faq/:id',
    name: 'FaqDetail',
    component: () => import('@/views/faq/detail.vue'),
    meta: { title: 'FAQ详情' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/404.vue'),
    meta: { title: '页面未找到' }
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// 全局路由守卫（设置页面标题）
router.beforeEach((to, from, next) => {
  const title = to.meta.title as string
  document.title = title ? `${title} - 智慧校园` : '智慧校园'
  next()
})

export default router

<template>
  <div class="dashboard-container">
    <!-- 欢迎卡片 -->
    <div class="welcome-card card">
      <div class="welcome-info">
        <h2>{{ greeting }}，{{ userStore.realName || '同学' }}</h2>
        <p>{{ today }} · {{ currentSemester }}</p>
        <p>今日课程：{{ todayCourses }}节 · 待办事项：{{ todoCount }}项</p>
      </div>
      <div class="welcome-stats">
        <div class="stat-item">
          <div class="stat-value">{{ studyDays }}</div>
          <div class="stat-label">学习天数</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ totalCredits }}</div>
          <div class="stat-label">已修学分</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ avgScore }}</div>
          <div class="stat-label">平均成绩</div>
        </div>
      </div>
    </div>

    <el-row :gutter="20">
      <!-- 今日课表 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="8">
        <div class="card">
          <div class="card-header">
            <h3>今日课表</h3>
            <el-button link @click="router.push('/course/schedule')">
              查看全部 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
          <div class="course-list">
            <div v-if="todaySchedule.length === 0" class="empty-state">
              <el-icon :size="48" color="#909399"><Calendar /></el-icon>
              <p>今日没有课程安排</p>
            </div>
            <div v-else v-for="course in todaySchedule" :key="course.id" class="course-item">
              <div class="course-time">
                <span class="time">{{ course.time }}</span>
                <span class="period">第{{ course.period }}节</span>
              </div>
              <div class="course-info">
                <div class="course-name">{{ course.name }}</div>
                <div class="course-detail">
                  <el-icon><Location /></el-icon>
                  <span>{{ course.location }}</span>
                  <el-icon style="margin-left: 10px"><User /></el-icon>
                  <span>{{ course.teacher }}</span>
                </div>
              </div>
              <el-tag v-if="course.status === 'ongoing'" type="success" size="small">
                进行中
              </el-tag>
              <el-tag v-else-if="course.status === 'upcoming'" size="small">
                即将开始
              </el-tag>
              <el-tag v-else type="info" size="small">
                已结束
              </el-tag>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 待办事项 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="8">
        <div class="card">
          <div class="card-header">
            <h3>待办事项</h3>
            <el-button link @click="showAllTodos">
              查看全部 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
          <div class="todo-list">
            <div v-if="todoList.length === 0" class="empty-state">
              <el-icon :size="48" color="#909399"><Finished /></el-icon>
              <p>暂无待办事项</p>
            </div>
            <div v-else v-for="todo in todoList" :key="todo.id" class="todo-item">
              <el-tag :type="getTodoTagType(todo.type)" size="small">
                {{ todo.typeLabel }}
              </el-tag>
              <div class="todo-content">
                <div class="todo-title">{{ todo.title }}</div>
                <div class="todo-time">
                  <el-icon><Clock /></el-icon>
                  <span>{{ todo.deadline }}</span>
                </div>
              </div>
              <el-button
                v-if="todo.actionable"
                type="primary"
                size="small"
                plain
                @click="handleTodoAction(todo)"
              >
                {{ todo.actionText }}
              </el-button>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 通知公告 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="8">
        <div class="card">
          <div class="card-header">
            <h3>通知公告</h3>
            <el-button link @click="router.push('/notice/announcement')">
              查看全部 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
          <div class="notice-list">
            <div v-if="noticeList.length === 0" class="empty-state">
              <el-icon :size="48" color="#909399"><Bell /></el-icon>
              <p>暂无通知公告</p>
            </div>
            <div v-else v-for="notice in noticeList" :key="notice.id" class="notice-item">
              <div class="notice-header">
                <el-tag v-if="notice.important" type="danger" size="small">重要</el-tag>
                <el-tag v-if="notice.isNew" type="success" size="small">新</el-tag>
                <span class="notice-time">{{ notice.publishTime }}</span>
              </div>
              <div class="notice-title" @click="viewNotice(notice)">
                {{ notice.title }}
              </div>
              <div class="notice-meta">
                <span>{{ notice.publisher }}</span>
                <span>阅读 {{ notice.viewCount }}</span>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 第二行 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 成绩概览 -->
      <el-col :xs="24" :sm="24" :md="12">
        <div class="card">
          <div class="card-header">
            <h3>成绩概览</h3>
            <el-button link @click="router.push('/score/query')">
              查看详情 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
          <div class="score-overview">
            <div class="score-summary">
              <div class="summary-item">
                <span class="label">本学期课程数</span>
                <span class="value">{{ scoreOverview.courseCount }}</span>
              </div>
              <div class="summary-item">
                <span class="label">已出成绩</span>
                <span class="value">{{ scoreOverview.publishedCount }}</span>
              </div>
              <div class="summary-item">
                <span class="label">平均绩点</span>
                <span class="value highlight">{{ scoreOverview.gpa }}</span>
              </div>
            </div>
            <div class="recent-scores">
              <div class="score-header">最新成绩</div>
              <div v-for="score in recentScores" :key="score.id" class="score-item">
                <span class="course-name">{{ score.courseName }}</span>
                <span class="score-value" :class="getScoreClass(score.score)">
                  {{ score.score }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 快捷入口 -->
      <el-col :xs="24" :sm="24" :md="12">
        <div class="card">
          <div class="card-header">
            <h3>快捷入口</h3>
          </div>
          <div class="quick-links">
            <div
              v-for="link in quickLinks"
              :key="link.path"
              class="link-item"
              @click="router.push(link.path)"
            >
              <el-icon :size="32" :color="link.color">
                <component :is="link.icon" />
              </el-icon>
              <span>{{ link.title }}</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
/**
 * 学生门户首页
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生门户仪表盘，展示课表、待办、通知、成绩等信息
 */

import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowRight,
  Calendar,
  Location,
  User,
  Finished,
  Clock,
  Bell,
  Reading,
  TrendCharts,
  House,
  Wallet,
  Document,
  Promotion
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 响应式数据
const todaySchedule = ref<any[]>([])
const todoList = ref<any[]>([])
const noticeList = ref<any[]>([])
const recentScores = ref<any[]>([])
const scoreOverview = ref({
  courseCount: 0,
  publishedCount: 0,
  gpa: 0.0
})

// 统计数据
const studyDays = ref(156)
const totalCredits = ref(68.5)
const avgScore = ref(85.6)
const todoCount = ref(0)
const todayCourses = ref(0)

// 计算属性
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '凌晨好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const today = computed(() => {
  const date = new Date()
  const year = date.getFullYear()
  const month = date.getMonth() + 1
  const day = date.getDate()
  const weekDay = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][date.getDay()]
  return `${year}年${month}月${day}日 ${weekDay}`
})

const currentSemester = computed(() => {
  return '2025年春季学期 第12周'
})

// 快捷入口配置
const quickLinks = [
  {
    title: '选课中心',
    path: '/course/selection',
    icon: 'Reading',
    color: '#409eff'
  },
  {
    title: '成绩查询',
    path: '/score/query',
    icon: 'TrendCharts',
    color: '#67c23a'
  },
  {
    title: '考勤签到',
    path: '/attendance/sign',
    icon: 'Calendar',
    color: '#e6a23c'
  },
  {
    title: '宿舍报修',
    path: '/dorm/repair',
    icon: 'House',
    color: '#f56c6c'
  },
  {
    title: '学费账单',
    path: '/finance/bill',
    icon: 'Wallet',
    color: '#909399'
  },
  {
    title: '请假申请',
    path: '/attendance/leave',
    icon: 'Document',
    color: '#409eff'
  }
]

// 获取待办事项标签类型
function getTodoTagType(type: string) {
  const typeMap: Record<string, string> = {
    homework: 'warning',
    exam: 'danger',
    course: 'primary',
    payment: 'success',
    other: 'info'
  }
  return typeMap[type] || 'info'
}

// 获取成绩样式类
function getScoreClass(score: number) {
  if (score >= 90) return 'excellent'
  if (score >= 80) return 'good'
  if (score >= 60) return 'pass'
  return 'fail'
}

// 查看全部待办
function showAllTodos() {
  ElMessage.info('待办事项功能正在开发中')
}

// 处理待办操作
function handleTodoAction(todo: any) {
  switch (todo.type) {
    case 'homework':
      router.push(`/course/homework/${todo.id}`)
      break
    case 'payment':
      router.push('/finance/bill')
      break
    case 'course':
      router.push('/course/selection')
      break
    default:
      ElMessage.info('功能正在开发中')
  }
}

// 查看通知详情
function viewNotice(notice: any) {
  router.push(`/notice/announcement?id=${notice.id}`)
}

// 加载数据
async function loadDashboardData() {
  // TODO: 调用API获取真实数据
  // 模拟今日课表数据
  todaySchedule.value = [
    {
      id: 1,
      name: '高等数学',
      time: '08:00-09:35',
      period: '1-2',
      location: '教学楼A301',
      teacher: '张老师',
      status: 'finished'
    },
    {
      id: 2,
      name: '大学英语',
      time: '10:10-11:45',
      period: '3-4',
      location: '教学楼B202',
      teacher: '李老师',
      status: 'ongoing'
    },
    {
      id: 3,
      name: '数据结构',
      time: '14:00-15:35',
      period: '5-6',
      location: '实验楼C401',
      teacher: '王老师',
      status: 'upcoming'
    }
  ]

  todayCourses.value = todaySchedule.value.length

  // 模拟待办事项
  todoList.value = [
    {
      id: 1,
      type: 'homework',
      typeLabel: '作业',
      title: '数据结构实验报告',
      deadline: '明天 23:59',
      actionable: true,
      actionText: '去提交'
    },
    {
      id: 2,
      type: 'exam',
      typeLabel: '考试',
      title: '高等数学期中考试',
      deadline: '本周六 09:00',
      actionable: false
    },
    {
      id: 3,
      type: 'payment',
      typeLabel: '缴费',
      title: '本学期学费缴纳',
      deadline: '本月底',
      actionable: true,
      actionText: '去缴费'
    }
  ]

  todoCount.value = todoList.value.length

  // 模拟通知公告
  noticeList.value = [
    {
      id: 1,
      title: '关于2025年春季学期选课的通知',
      publisher: '教务处',
      publishTime: '2小时前',
      viewCount: 1234,
      important: true,
      isNew: true
    },
    {
      id: 2,
      title: '图书馆开放时间调整通知',
      publisher: '图书馆',
      publishTime: '昨天',
      viewCount: 456,
      important: false,
      isNew: true
    },
    {
      id: 3,
      title: '关于举办第十届校园文化节的通知',
      publisher: '学生处',
      publishTime: '3天前',
      viewCount: 789,
      important: false,
      isNew: false
    }
  ]

  // 模拟成绩数据
  scoreOverview.value = {
    courseCount: 8,
    publishedCount: 5,
    gpa: 3.65
  }

  recentScores.value = [
    { id: 1, courseName: '高等数学', score: 92 },
    { id: 2, courseName: '大学英语', score: 88 },
    { id: 3, courseName: '程序设计', score: 95 },
    { id: 4, courseName: '大学物理', score: 78 }
  ]
}

// 组件挂载
onMounted(() => {
  loadDashboardData()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 120px);
}

.card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  margin-bottom: 20px;
}

.welcome-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  margin-bottom: 20px;

  .welcome-info {
    margin-bottom: 20px;

    h2 {
      font-size: 24px;
      margin-bottom: 10px;
    }

    p {
      opacity: 0.9;
      margin: 5px 0;
    }
  }

  .welcome-stats {
    display: flex;
    gap: 40px;

    .stat-item {
      .stat-value {
        font-size: 28px;
        font-weight: bold;
      }

      .stat-label {
        font-size: 14px;
        opacity: 0.9;
        margin-top: 5px;
      }
    }
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;

  h3 {
    font-size: 16px;
    font-weight: 600;
    margin: 0;
  }
}

// 今日课表样式
.course-list {
  .course-item {
    display: flex;
    align-items: center;
    gap: 15px;
    padding: 15px;
    background: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 12px;

    .course-time {
      display: flex;
      flex-direction: column;
      align-items: center;
      min-width: 60px;

      .time {
        font-size: 12px;
        color: #606266;
      }

      .period {
        font-size: 12px;
        color: #909399;
      }
    }

    .course-info {
      flex: 1;

      .course-name {
        font-size: 14px;
        font-weight: 600;
        margin-bottom: 5px;
      }

      .course-detail {
        display: flex;
        align-items: center;
        gap: 5px;
        font-size: 12px;
        color: #909399;

        .el-icon {
          font-size: 12px;
        }
      }
    }
  }
}

// 待办事项样式
.todo-list {
  .todo-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px;
    border-bottom: 1px solid #ebeef5;

    &:last-child {
      border-bottom: none;
    }

    .todo-content {
      flex: 1;

      .todo-title {
        font-size: 14px;
        margin-bottom: 5px;
      }

      .todo-time {
        display: flex;
        align-items: center;
        gap: 5px;
        font-size: 12px;
        color: #909399;

        .el-icon {
          font-size: 12px;
        }
      }
    }
  }
}

// 通知公告样式
.notice-list {
  .notice-item {
    padding: 12px;
    border-bottom: 1px solid #ebeef5;

    &:last-child {
      border-bottom: none;
    }

    .notice-header {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;

      .notice-time {
        margin-left: auto;
        font-size: 12px;
        color: #909399;
      }
    }

    .notice-title {
      font-size: 14px;
      line-height: 1.5;
      cursor: pointer;
      color: #303133;

      &:hover {
        color: #409eff;
      }
    }

    .notice-meta {
      display: flex;
      gap: 15px;
      margin-top: 8px;
      font-size: 12px;
      color: #909399;
    }
  }
}

// 成绩概览样式
.score-overview {
  .score-summary {
    display: flex;
    justify-content: space-around;
    padding: 15px 0;
    border-bottom: 1px solid #ebeef5;
    margin-bottom: 15px;

    .summary-item {
      text-align: center;

      .label {
        display: block;
        font-size: 12px;
        color: #909399;
        margin-bottom: 5px;
      }

      .value {
        display: block;
        font-size: 20px;
        font-weight: 600;
        color: #303133;

        &.highlight {
          color: #409eff;
        }
      }
    }
  }

  .recent-scores {
    .score-header {
      font-size: 14px;
      font-weight: 600;
      margin-bottom: 10px;
    }

    .score-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 8px 0;

      .course-name {
        font-size: 14px;
        color: #606266;
      }

      .score-value {
        font-size: 16px;
        font-weight: 600;

        &.excellent {
          color: #67c23a;
        }

        &.good {
          color: #409eff;
        }

        &.pass {
          color: #e6a23c;
        }

        &.fail {
          color: #f56c6c;
        }
      }
    }
  }
}

// 快捷入口样式
.quick-links {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;

  .link-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      background: #e6f2ff;
      transform: translateY(-2px);
    }

    span {
      margin-top: 8px;
      font-size: 14px;
      color: #606266;
    }
  }
}

// 空状态样式
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
  color: #909399;

  p {
    margin-top: 10px;
    font-size: 14px;
  }
}

// 响应式适配
@media screen and (max-width: 768px) {
  .dashboard-container {
    padding: 10px;
  }

  .welcome-card {
    .welcome-stats {
      gap: 20px;

      .stat-item {
        .stat-value {
          font-size: 20px;
        }
      }
    }
  }

  .quick-links {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
<template>
  <div class="dashboard-container">
    <!-- 欢迎栏 -->
    <div class="welcome-section">
      <div class="welcome-content">
        <h1 class="welcome-title">{{ greeting }}，{{ userInfo.realName || userInfo.username }}老师！</h1>
        <p class="welcome-desc">今天是{{ currentDate }}，{{ weekDay }}</p>
      </div>
      <div class="welcome-actions">
        <el-button type="primary" @click="handleSignIn">
          <el-icon><Calendar /></el-icon>
          生成签到码
        </el-button>
        <el-button @click="handleCourseSchedule">
          <el-icon><Clock /></el-icon>
          查看课表
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card primary">
          <div class="stat-icon">
            <el-icon><Reading /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.courseCount }}</div>
            <div class="stat-label">本学期课程</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card success">
          <div class="stat-icon">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.studentCount }}</div>
            <div class="stat-label">授课学生</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card warning">
          <div class="stat-icon">
            <el-icon><Edit /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.homeworkCount }}</div>
            <div class="stat-label">待批作业</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card danger">
          <div class="stat-icon">
            <el-icon><Bell /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.noticeCount }}</div>
            <div class="stat-label">未读通知</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 主要内容区 -->
    <el-row :gutter="20">
      <!-- 左侧内容 -->
      <el-col :xs="24" :md="16">
        <!-- 今日课程 -->
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><Calendar /></el-icon>
                今日课程
              </span>
              <el-link type="primary" :underline="false" @click="handleMoreCourse">
                查看全部
              </el-link>
            </div>
          </template>

          <el-timeline v-if="todayCourses.length > 0">
            <el-timeline-item
              v-for="course in todayCourses"
              :key="course.id"
              :timestamp="course.time"
              placement="top"
              :type="getCourseStatus(course.status)"
            >
              <div class="course-item">
                <h4 class="course-name">{{ course.name }}</h4>
                <div class="course-info">
                  <span><el-icon><Location /></el-icon> {{ course.location }}</span>
                  <span><el-icon><User /></el-icon> {{ course.studentCount }}人</span>
                </div>
                <el-button
                  v-if="course.status === 'ongoing'"
                  type="primary"
                  size="small"
                  link
                  @click="handleGenerateCode(course)"
                >
                  生成签到码
                </el-button>
              </div>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="今天没有课程安排" />
        </el-card>

        <!-- 待办事项 -->
        <el-card class="content-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><Memo /></el-icon>
                待办事项
              </span>
              <el-link type="primary" :underline="false" @click="handleMoreTodo">
                查看全部
              </el-link>
            </div>
          </template>

          <el-table :data="todoList" style="width: 100%">
            <el-table-column label="事项" prop="title" />
            <el-table-column label="类型" prop="type" width="100">
              <template #default="{ row }">
                <el-tag :type="getTodoType(row.type)" size="small">
                  {{ row.typeLabel }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="截止时间" prop="deadline" width="150" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleTodo(row)">
                  处理
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 右侧内容 -->
      <el-col :xs="24" :md="8">
        <!-- 快捷操作 -->
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><Operation /></el-icon>
                快捷操作
              </span>
            </div>
          </template>

          <div class="quick-actions">
            <div class="action-item" @click="handleAction('score')">
              <el-icon :size="24"><DocumentCopy /></el-icon>
              <span>成绩录入</span>
            </div>
            <div class="action-item" @click="handleAction('homework')">
              <el-icon :size="24"><Edit /></el-icon>
              <span>作业发布</span>
            </div>
            <div class="action-item" @click="handleAction('attendance')">
              <el-icon :size="24"><Calendar /></el-icon>
              <span>考勤管理</span>
            </div>
            <div class="action-item" @click="handleAction('student')">
              <el-icon :size="24"><User /></el-icon>
              <span>学生名单</span>
            </div>
            <div class="action-item" @click="handleAction('evaluation')">
              <el-icon :size="24"><Star /></el-icon>
              <span>教学评价</span>
            </div>
            <div class="action-item" @click="handleAction('ai')">
              <el-icon :size="24"><Cpu /></el-icon>
              <span>AI助手</span>
            </div>
          </div>
        </el-card>

        <!-- 教学日历 -->
        <el-card class="content-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><Calendar /></el-icon>
                教学日历
              </span>
            </div>
          </template>

          <el-calendar v-model="calendarDate">
            <template #date-cell="{ data }">
              <div class="calendar-cell">
                <div class="calendar-day">{{ data.day.split('-')[2] }}</div>
                <div v-if="hasEvent(data.day)" class="calendar-event"></div>
              </div>
            </template>
          </el-calendar>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@smart-campus/common'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import {
  Calendar,
  Clock,
  Reading,
  User,
  Edit,
  Bell,
  Location,
  Memo,
  Operation,
  DocumentCopy,
  Star,
  Cpu
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 用户信息
const userInfo = computed(() => ({
  username: userStore.username,
  realName: userStore.realName
}))

// 当前日期信息
const currentDate = ref(dayjs().format('YYYY年MM月DD日'))
const weekDay = ref(['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'][dayjs().day()])
const calendarDate = ref(new Date())

// 问候语
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

// 统计数据
const stats = reactive({
  courseCount: 5,
  studentCount: 186,
  homeworkCount: 12,
  noticeCount: 3
})

// 今日课程
const todayCourses = ref([
  {
    id: 1,
    name: '高等数学',
    time: '08:00-09:40',
    location: '教学楼A301',
    studentCount: 45,
    status: 'finished'
  },
  {
    id: 2,
    name: '线性代数',
    time: '10:00-11:40',
    location: '教学楼B201',
    studentCount: 38,
    status: 'ongoing'
  },
  {
    id: 3,
    name: '概率论与数理统计',
    time: '14:00-15:40',
    location: '教学楼C101',
    studentCount: 42,
    status: 'upcoming'
  }
])

// 待办事项
const todoList = ref([
  {
    id: 1,
    title: '批改《高等数学》第三章作业',
    type: 'homework',
    typeLabel: '作业',
    deadline: '2025-10-15 23:59'
  },
  {
    id: 2,
    title: '审批张三的请假申请',
    type: 'leave',
    typeLabel: '请假',
    deadline: '2025-10-14 18:00'
  },
  {
    id: 3,
    title: '录入期中考试成绩',
    type: 'score',
    typeLabel: '成绩',
    deadline: '2025-10-16 17:00'
  }
])

// 日历事件（示例数据）
const events = ref([
  '2025-10-15',
  '2025-10-18',
  '2025-10-22'
])

// 获取课程状态样式
const getCourseStatus = (status: string) => {
  const map: Record<string, string> = {
    finished: 'success',
    ongoing: 'primary',
    upcoming: 'info'
  }
  return map[status] || 'info'
}

// 获取待办类型样式
const getTodoType = (type: string) => {
  const map: Record<string, string> = {
    homework: 'primary',
    leave: 'warning',
    score: 'success'
  }
  return map[type] || ''
}

// 判断日期是否有事件
const hasEvent = (date: string) => {
  return events.value.includes(date)
}

// 生成签到码
const handleSignIn = () => {
  router.push('/attendance/sign')
}

// 查看课表
const handleCourseSchedule = () => {
  router.push('/course/schedule')
}

// 查看更多课程
const handleMoreCourse = () => {
  router.push('/course/list')
}

// 生成签到码
const handleGenerateCode = (course: any) => {
  ElMessage.success(`已为《${course.name}》生成签到码`)
}

// 查看更多待办
const handleMoreTodo = () => {
  ElMessage.info('查看所有待办事项')
}

// 处理待办
const handleTodo = (todo: any) => {
  const routeMap: Record<string, string> = {
    homework: '/homework/review',
    leave: '/attendance/leave',
    score: '/score/input'
  }

  if (routeMap[todo.type]) {
    router.push(routeMap[todo.type])
  } else {
    ElMessage.info(`处理待办：${todo.title}`)
  }
}

// 快捷操作
const handleAction = (action: string) => {
  const routeMap: Record<string, string> = {
    score: '/score/input',
    homework: '/homework/publish',
    attendance: '/attendance/sign',
    student: '/student/list',
    evaluation: '/evaluation/view',
    ai: '/homework/ai-review'
  }

  if (routeMap[action]) {
    router.push(routeMap[action])
  } else {
    ElMessage.info(`执行操作：${action}`)
  }
}

// 初始化数据
onMounted(() => {
  // TODO: 加载真实数据
})
</script>

<style scoped lang="scss">
.dashboard-container {
  // 欢迎栏
  .welcome-section {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 8px;
    padding: 30px;
    color: #ffffff;
    margin-bottom: 20px;
    display: flex;
    justify-content: space-between;
    align-items: center;

    .welcome-content {
      .welcome-title {
        font-size: 24px;
        margin-bottom: 8px;
      }

      .welcome-desc {
        font-size: 14px;
        opacity: 0.9;
      }
    }

    .welcome-actions {
      display: flex;
      gap: 10px;
    }
  }

  // 统计卡片
  .stat-cards {
    margin-bottom: 20px;

    .stat-card {
      background: #ffffff;
      border-radius: 8px;
      padding: 20px;
      display: flex;
      align-items: center;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
      transition: transform 0.3s;
      cursor: pointer;

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
      }

      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 16px;

        .el-icon {
          font-size: 28px;
          color: #ffffff;
        }
      }

      .stat-info {
        flex: 1;

        .stat-value {
          font-size: 28px;
          font-weight: 600;
          color: #303133;
          line-height: 1;
          margin-bottom: 8px;
        }

        .stat-label {
          font-size: 14px;
          color: #909399;
        }
      }

      &.primary .stat-icon {
        background: linear-gradient(135deg, #409EFF, #53a8ff);
      }

      &.success .stat-icon {
        background: linear-gradient(135deg, #67C23A, #85ce61);
      }

      &.warning .stat-icon {
        background: linear-gradient(135deg, #E6A23C, #ebb563);
      }

      &.danger .stat-icon {
        background: linear-gradient(135deg, #F56C6C, #f78989);
      }
    }
  }

  // 内容卡片
  .content-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .card-title {
        font-size: 16px;
        font-weight: 500;
        display: flex;
        align-items: center;
        gap: 5px;
      }
    }

    // 课程项
    .course-item {
      .course-name {
        font-size: 16px;
        font-weight: 500;
        margin-bottom: 8px;
        color: #303133;
      }

      .course-info {
        display: flex;
        gap: 20px;
        font-size: 14px;
        color: #909399;
        margin-bottom: 8px;

        span {
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }
    }

    // 快捷操作
    .quick-actions {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 15px;

      .action-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 20px 10px;
        border-radius: 8px;
        background-color: #f5f7fa;
        cursor: pointer;
        transition: all 0.3s;

        &:hover {
          background-color: #ecf5ff;
          transform: translateY(-2px);

          .el-icon {
            color: #409EFF;
          }
        }

        .el-icon {
          color: #606266;
          margin-bottom: 8px;
        }

        span {
          font-size: 12px;
          color: #606266;
        }
      }
    }

    // 日历
    .calendar-cell {
      position: relative;
      height: 100%;

      .calendar-day {
        font-size: 14px;
      }

      .calendar-event {
        position: absolute;
        bottom: 2px;
        left: 50%;
        transform: translateX(-50%);
        width: 6px;
        height: 6px;
        border-radius: 50%;
        background-color: #409EFF;
      }
    }
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .dashboard-container {
    .welcome-section {
      flex-direction: column;
      align-items: flex-start;

      .welcome-actions {
        margin-top: 15px;
      }
    }

    .stat-cards {
      .stat-card {
        margin-bottom: 10px;
      }
    }
  }
}</style>
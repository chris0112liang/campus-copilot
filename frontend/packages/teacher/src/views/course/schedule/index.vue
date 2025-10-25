<template>
  <div class="course-schedule-container">
    <!-- 顶部控制栏 -->
    <el-card class="control-card">
      <div class="control-bar">
        <div class="left-controls">
          <el-button-group>
            <el-button
              :type="viewMode === 'week' ? 'primary' : 'default'"
              @click="viewMode = 'week'"
            >
              周视图
            </el-button>
            <el-button
              :type="viewMode === 'day' ? 'primary' : 'default'"
              @click="viewMode = 'day'"
            >
              日视图
            </el-button>
            <el-button
              :type="viewMode === 'month' ? 'primary' : 'default'"
              @click="viewMode = 'month'"
            >
              月视图
            </el-button>
          </el-button-group>

          <el-select v-model="currentWeek" placeholder="选择周次" style="margin-left: 20px;">
            <el-option
              v-for="week in 20"
              :key="week"
              :label="`第${week}周`"
              :value="week"
            />
          </el-select>
        </div>

        <div class="center-controls">
          <el-button @click="handlePrevWeek" :icon="ArrowLeft" circle />
          <span class="current-date">{{ currentDateRange }}</span>
          <el-button @click="handleNextWeek" :icon="ArrowRight" circle />
          <el-button @click="handleToday">今天</el-button>
        </div>

        <div class="right-controls">
          <el-button @click="handlePrint" :icon="Printer">打印</el-button>
          <el-button @click="handleExport" :icon="Download">导出</el-button>
        </div>
      </div>
    </el-card>

    <!-- 周视图课表 -->
    <el-card class="schedule-card" v-if="viewMode === 'week'">
      <div class="week-schedule">
        <table class="schedule-table">
          <thead>
            <tr>
              <th class="time-header">时间</th>
              <th v-for="day in weekDays" :key="day.value" :class="{ 'today': isToday(day.value) }">
                <div class="day-header">
                  <div class="day-name">{{ day.label }}</div>
                  <div class="day-date">{{ getDateForDay(day.value) }}</div>
                </div>
              </th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="period in classPeriods" :key="period.index">
              <td class="time-cell">
                <div class="period-info">
                  <div class="period-index">第{{ period.index }}节</div>
                  <div class="period-time">{{ period.time }}</div>
                </div>
              </td>
              <td
                v-for="day in weekDays"
                :key="day.value"
                class="course-cell"
                :class="{ 'has-course': getCourse(day.value, period.index) }"
              >
                <div
                  v-if="getCourse(day.value, period.index)"
                  class="course-item"
                  :style="{ backgroundColor: getCourseColor(getCourse(day.value, period.index)) }"
                  @click="handleCourseClick(getCourse(day.value, period.index))"
                >
                  <div class="course-name">{{ getCourse(day.value, period.index).name }}</div>
                  <div class="course-info">
                    <span class="course-class">{{ getCourse(day.value, period.index).className }}</span>
                    <span class="course-location">{{ getCourse(day.value, period.index).location }}</span>
                  </div>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </el-card>

    <!-- 日视图课表 -->
    <el-card class="schedule-card" v-if="viewMode === 'day'">
      <div class="day-schedule">
        <el-timeline>
          <el-timeline-item
            v-for="course in todayCourses"
            :key="course.id"
            :timestamp="course.time"
            placement="top"
            :type="getCourseStatus(course)"
          >
            <el-card>
              <div class="day-course-item">
                <div class="course-header">
                  <h4>{{ course.name }}</h4>
                  <el-tag :type="getCourseTagType(course.type)" size="small">
                    {{ course.type }}
                  </el-tag>
                </div>
                <div class="course-details">
                  <div class="detail-item">
                    <el-icon><Location /></el-icon>
                    <span>{{ course.location }}</span>
                  </div>
                  <div class="detail-item">
                    <el-icon><User /></el-icon>
                    <span>{{ course.className }} ({{ course.studentCount }}人)</span>
                  </div>
                  <div class="detail-item">
                    <el-icon><Clock /></el-icon>
                    <span>{{ course.duration }}分钟</span>
                  </div>
                </div>
                <div class="course-actions">
                  <el-button type="primary" size="small" @click="handleStartClass(course)">
                    开始上课
                  </el-button>
                  <el-button size="small" @click="handleViewCourse(course)">
                    查看详情
                  </el-button>
                </div>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>

        <el-empty v-if="todayCourses.length === 0" description="今天没有课程安排" />
      </div>
    </el-card>

    <!-- 月视图课表 -->
    <el-card class="schedule-card" v-if="viewMode === 'month'">
      <el-calendar v-model="calendarDate">
        <template #date-cell="{ data }">
          <div class="calendar-cell">
            <div class="calendar-date">{{ data.day.split('-').slice(2).join('-') }}</div>
            <div class="calendar-courses">
              <div
                v-for="course in getCoursesForDate(data.day)"
                :key="course.id"
                class="calendar-course"
                :style="{ backgroundColor: getCourseColor(course) }"
                @click="handleCourseClick(course)"
              >
                {{ course.name }}
              </div>
            </div>
          </div>
        </template>
      </el-calendar>
    </el-card>

    <!-- 课程统计 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="weekStats.totalCourses">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                本周课时
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="weekStats.completedCourses">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                已完成
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="weekStats.totalStudents">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                授课学生
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="weekStats.workload" suffix="小时">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                教学工作量
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 课程详情对话框 -->
    <el-dialog
      v-model="courseDialog"
      title="课程详情"
      width="600px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="课程名称">
          {{ currentCourse.name }}
        </el-descriptions-item>
        <el-descriptions-item label="上课时间">
          {{ currentCourse.time }}
        </el-descriptions-item>
        <el-descriptions-item label="上课地点">
          {{ currentCourse.location }}
        </el-descriptions-item>
        <el-descriptions-item label="班级">
          {{ currentCourse.className }}
        </el-descriptions-item>
        <el-descriptions-item label="学生人数">
          {{ currentCourse.studentCount }}人
        </el-descriptions-item>
        <el-descriptions-item label="课程类型">
          {{ currentCourse.type }}
        </el-descriptions-item>
        <el-descriptions-item label="本次内容" :span="2">
          {{ currentCourse.content }}
        </el-descriptions-item>
        <el-descriptions-item label="课前准备" :span="2">
          {{ currentCourse.preparation }}
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="courseDialog = false">关闭</el-button>
        <el-button type="primary" @click="handleStartClass(currentCourse)">
          开始上课
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  ArrowRight,
  Printer,
  Download,
  Location,
  User,
  Clock
} from '@element-plus/icons-vue'

// 视图模式
const viewMode = ref('week')

// 当前周次
const currentWeek = ref(15)

// 日历日期
const calendarDate = ref(new Date())

// 星期几
const weekDays = [
  { label: '周一', value: 1 },
  { label: '周二', value: 2 },
  { label: '周三', value: 3 },
  { label: '周四', value: 4 },
  { label: '周五', value: 5 },
  { label: '周六', value: 6 },
  { label: '周日', value: 7 }
]

// 课程节次
const classPeriods = [
  { index: 1, time: '08:00-08:45' },
  { index: 2, time: '08:55-09:40' },
  { index: 3, time: '10:00-10:45' },
  { index: 4, time: '10:55-11:40' },
  { index: 5, time: '14:00-14:45' },
  { index: 6, time: '14:55-15:40' },
  { index: 7, time: '16:00-16:45' },
  { index: 8, time: '16:55-17:40' },
  { index: 9, time: '19:00-19:45' },
  { index: 10, time: '19:55-20:40' }
]

// 课程数据（模拟）
const courseSchedule = ref([
  {
    id: 1,
    name: '程序设计基础',
    className: '计科2101',
    location: '教学楼A301',
    day: 1,
    periods: [1, 2],
    type: '必修',
    studentCount: 45,
    content: '第8章：面向对象编程',
    preparation: '准备PPT、示例代码'
  },
  {
    id: 2,
    name: '数据结构',
    className: '软件2102',
    location: '实验楼B203',
    day: 2,
    periods: [3, 4],
    type: '必修',
    studentCount: 42,
    content: '二叉树遍历算法',
    preparation: '准备算法演示动画'
  },
  {
    id: 3,
    name: '算法设计与分析',
    className: '计科2001',
    location: '教学楼C402',
    day: 3,
    periods: [5, 6],
    type: '选修',
    studentCount: 38,
    content: '动态规划',
    preparation: '准备练习题'
  },
  {
    id: 4,
    name: '程序设计基础',
    className: '计科2102',
    location: '教学楼A301',
    day: 4,
    periods: [1, 2],
    type: '必修',
    studentCount: 48,
    content: '第8章：面向对象编程',
    preparation: '准备PPT、示例代码'
  },
  {
    id: 5,
    name: '数据库原理',
    className: '信管2101',
    location: '教学楼D201',
    day: 5,
    periods: [7, 8],
    type: '必修',
    studentCount: 50,
    content: 'SQL高级查询',
    preparation: '准备数据库示例'
  }
])

// 今日课程
const todayCourses = ref([
  {
    id: 1,
    name: '程序设计基础',
    time: '08:00-09:40',
    location: '教学楼A301',
    className: '计科2101',
    studentCount: 45,
    duration: 90,
    type: '必修',
    status: 'completed'
  },
  {
    id: 2,
    name: '数据结构',
    time: '10:00-11:40',
    location: '实验楼B203',
    className: '软件2102',
    studentCount: 42,
    duration: 90,
    type: '必修',
    status: 'ongoing'
  },
  {
    id: 3,
    name: '算法设计与分析',
    time: '14:00-15:40',
    location: '教学楼C402',
    className: '计科2001',
    studentCount: 38,
    duration: 90,
    type: '选修',
    status: 'upcoming'
  }
])

// 周统计
const weekStats = reactive({
  totalCourses: 10,
  completedCourses: 6,
  totalStudents: 223,
  workload: 18
})

// 课程对话框
const courseDialog = ref(false)
const currentCourse = ref<any>({})

// 计算当前日期范围
const currentDateRange = computed(() => {
  const now = new Date()
  const weekStart = new Date(now)
  weekStart.setDate(now.getDate() - now.getDay() + 1)
  const weekEnd = new Date(weekStart)
  weekEnd.setDate(weekStart.getDate() + 6)

  return `${weekStart.getMonth() + 1}月${weekStart.getDate()}日 - ${weekEnd.getMonth() + 1}月${weekEnd.getDate()}日`
})

// 颜色映射
const courseColors = [
  '#409eff',
  '#67c23a',
  '#e6a23c',
  '#f56c6c',
  '#909399'
]

// 获取课程
const getCourse = (day: number, period: number) => {
  return courseSchedule.value.find(course =>
    course.day === day && course.periods.includes(period)
  )
}

// 获取课程颜色
const getCourseColor = (course: any) => {
  if (!course) return ''
  const index = courseSchedule.value.indexOf(course) % courseColors.length
  return courseColors[index] + '20'
}

// 获取日期对应的星期几
const getDateForDay = (dayIndex: number) => {
  const now = new Date()
  const currentDay = now.getDay() || 7
  const diff = dayIndex - currentDay
  const targetDate = new Date(now)
  targetDate.setDate(now.getDate() + diff)
  return `${targetDate.getMonth() + 1}-${targetDate.getDate()}`
}

// 判断是否是今天
const isToday = (dayIndex: number) => {
  const now = new Date()
  const currentDay = now.getDay() || 7
  return dayIndex === currentDay
}

// 获取某天的课程
const getCoursesForDate = (dateStr: string) => {
  // 模拟返回数据
  const date = new Date(dateStr)
  const day = date.getDay() || 7
  return courseSchedule.value.filter(course => course.day === day).slice(0, 2)
}

// 获取课程状态
const getCourseStatus = (course: any) => {
  const map: Record<string, string> = {
    completed: 'success',
    ongoing: 'primary',
    upcoming: 'warning'
  }
  return map[course.status] || ''
}

// 获取课程标签类型
const getCourseTagType = (type: string) => {
  return type === '必修' ? 'primary' : 'success'
}

// 上一周
const handlePrevWeek = () => {
  if (currentWeek.value > 1) {
    currentWeek.value--
  }
}

// 下一周
const handleNextWeek = () => {
  if (currentWeek.value < 20) {
    currentWeek.value++
  }
}

// 今天
const handleToday = () => {
  currentWeek.value = 15
}

// 打印
const handlePrint = () => {
  window.print()
}

// 导出
const handleExport = () => {
  ElMessage.info('正在导出课表...')
}

// 点击课程
const handleCourseClick = (course: any) => {
  currentCourse.value = course
  courseDialog.value = true
}

// 开始上课
const handleStartClass = (course: any) => {
  ElMessage.success(`开始上课：${course.name}`)
  courseDialog.value = false
}

// 查看课程
const handleViewCourse = (course: any) => {
  handleCourseClick(course)
}
</script>

<style scoped lang="scss">
.course-schedule-container {
  padding: 20px;

  .control-card {
    margin-bottom: 20px;

    .control-bar {
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 20px;

      .left-controls,
      .center-controls,
      .right-controls {
        display: flex;
        align-items: center;
        gap: 10px;
      }

      .current-date {
        margin: 0 15px;
        font-size: 16px;
        font-weight: 600;
      }
    }
  }

  .schedule-card {
    margin-bottom: 20px;

    .week-schedule {
      overflow-x: auto;

      .schedule-table {
        width: 100%;
        border-collapse: collapse;

        th, td {
          border: 1px solid #ebeef5;
          padding: 0;
        }

        .time-header {
          width: 100px;
          background: #f5f7fa;
          font-weight: 600;
        }

        th {
          background: #f5f7fa;
          height: 60px;
          text-align: center;

          &.today {
            background: #ecf5ff;
          }

          .day-header {
            .day-name {
              font-weight: 600;
              margin-bottom: 5px;
            }

            .day-date {
              font-size: 12px;
              color: #909399;
            }
          }
        }

        .time-cell {
          background: #fafafa;
          text-align: center;
          vertical-align: middle;
          height: 80px;

          .period-info {
            .period-index {
              font-weight: 600;
              margin-bottom: 5px;
            }

            .period-time {
              font-size: 12px;
              color: #909399;
            }
          }
        }

        .course-cell {
          position: relative;
          height: 80px;
          padding: 5px;
          vertical-align: top;

          &.has-course {
            padding: 0;
          }

          .course-item {
            height: 100%;
            padding: 8px;
            cursor: pointer;
            transition: all 0.3s;
            display: flex;
            flex-direction: column;
            justify-content: center;

            &:hover {
              opacity: 0.8;
              transform: scale(1.02);
            }

            .course-name {
              font-weight: 600;
              font-size: 13px;
              margin-bottom: 5px;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
            }

            .course-info {
              font-size: 11px;
              color: #606266;
              display: flex;
              flex-direction: column;
              gap: 2px;

              .course-class,
              .course-location {
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
              }
            }
          }
        }
      }
    }

    .day-schedule {
      padding: 20px;

      .day-course-item {
        .course-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 15px;

          h4 {
            margin: 0;
          }
        }

        .course-details {
          margin-bottom: 15px;

          .detail-item {
            display: flex;
            align-items: center;
            gap: 8px;
            margin-bottom: 8px;
            color: #606266;
            font-size: 14px;
          }
        }

        .course-actions {
          display: flex;
          gap: 10px;
        }
      }
    }

    .calendar-cell {
      height: 80px;
      overflow: hidden;

      .calendar-date {
        font-size: 12px;
        margin-bottom: 5px;
      }

      .calendar-courses {
        .calendar-course {
          font-size: 11px;
          padding: 2px 4px;
          margin-bottom: 2px;
          border-radius: 2px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
          cursor: pointer;

          &:hover {
            opacity: 0.8;
          }
        }
      }
    }
  }

  .stats-row {
    margin-bottom: 20px;
  }
}

// 打印样式
@media print {
  .control-card,
  .stats-row {
    display: none;
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .course-schedule-container {
    padding: 10px;

    .control-bar {
      flex-direction: column;

      .left-controls,
      .center-controls,
      .right-controls {
        width: 100%;
        justify-content: center;
      }
    }

    .schedule-table {
      font-size: 12px;

      .course-item {
        .course-name {
          font-size: 12px;
        }

        .course-info {
          font-size: 10px;
        }
      }
    }
  }
}
</style>
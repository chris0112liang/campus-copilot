<template>
  <div class="schedule-container">
    <!-- 顶部控制栏 -->
    <div class="schedule-header">
      <el-row :gutter="20" align="middle">
        <el-col :xs="24" :sm="12">
          <el-space>
            <!-- 视图切换 -->
            <el-radio-group v-model="viewMode" @change="handleViewChange">
              <el-radio-button value="week">
                <el-icon><Calendar /></el-icon> 周课表
              </el-radio-button>
              <el-radio-button value="day">
                <el-icon><Sunrise /></el-icon> 日课表
              </el-radio-button>
              <el-radio-button value="list">
                <el-icon><List /></el-icon> 列表视图
              </el-radio-button>
            </el-radio-group>

            <!-- 学期选择 -->
            <el-select
              v-model="currentSemester"
              placeholder="选择学期"
              @change="handleSemesterChange"
            >
              <el-option label="2025春季学期" value="2025-1" />
              <el-option label="2024秋季学期" value="2024-2" />
              <el-option label="2024春季学期" value="2024-1" />
            </el-select>
          </el-space>
        </el-col>

        <el-col :xs="24" :sm="12" style="text-align: right">
          <el-space>
            <el-button @click="exportSchedule">
              <el-icon><Download /></el-icon>导出课表
            </el-button>
            <el-button @click="printSchedule">
              <el-icon><Printer /></el-icon>打印
            </el-button>
            <el-button type="primary" @click="showSettings">
              <el-icon><Setting /></el-icon>设置
            </el-button>
          </el-space>
        </el-col>
      </el-row>
    </div>

    <!-- 周次选择器（周课表模式） -->
    <div v-if="viewMode === 'week'" class="week-selector">
      <el-row align="middle" :gutter="20">
        <el-col :span="16">
          <div class="week-nav">
            <el-button
              :icon="ArrowLeft"
              circle
              @click="previousWeek"
              :disabled="currentWeek <= 1"
            />
            <el-select
              v-model="currentWeek"
              style="width: 200px; margin: 0 20px"
              @change="handleWeekChange"
            >
              <el-option
                v-for="week in 20"
                :key="week"
                :label="`第${week}周`"
                :value="week"
              >
                <span style="float: left">第{{ week }}周</span>
                <span style="float: right; color: #8492a6; font-size: 13px">
                  {{ getWeekDateRange(week) }}
                </span>
              </el-option>
            </el-select>
            <el-button
              :icon="ArrowRight"
              circle
              @click="nextWeek"
              :disabled="currentWeek >= 20"
            />
          </div>
        </el-col>
        <el-col :span="8" style="text-align: right">
          <el-tag type="primary">
            {{ getWeekDateRange(currentWeek) }}
          </el-tag>
          <el-tag v-if="isCurrentWeek" type="success" style="margin-left: 10px">
            本周
          </el-tag>
        </el-col>
      </el-row>
    </div>

    <!-- 日期选择器（日课表模式） -->
    <div v-if="viewMode === 'day'" class="date-selector">
      <el-row align="middle">
        <el-col :span="12">
          <el-date-picker
            v-model="currentDate"
            type="date"
            placeholder="选择日期"
            :disabled-date="disabledDate"
            @change="handleDateChange"
          />
        </el-col>
        <el-col :span="12" style="text-align: right">
          <el-button-group>
            <el-button @click="selectToday">今天</el-button>
            <el-button @click="selectTomorrow">明天</el-button>
            <el-button @click="selectWeekend">周末</el-button>
          </el-button-group>
        </el-col>
      </el-row>
    </div>

    <!-- 课表内容区 -->
    <div class="schedule-content" v-loading="loading">
      <!-- 周课表视图 -->
      <div v-if="viewMode === 'week'" class="week-view">
        <el-table
          :data="weekScheduleData"
          style="width: 100%"
          height="600"
          border
        >
          <!-- 时间段列 -->
          <el-table-column
            prop="timeSlot"
            label="时间"
            width="100"
            fixed
          >
            <template #default="{ row }">
              <div class="time-slot">
                <div class="slot-number">第{{ row.slotNumber }}节</div>
                <div class="slot-time">{{ row.timeRange }}</div>
              </div>
            </template>
          </el-table-column>

          <!-- 星期列 -->
          <el-table-column
            v-for="day in weekDays"
            :key="day.value"
            :label="day.label"
            :prop="day.value"
            min-width="150"
          >
            <template #header>
              <div class="week-day-header">
                <div>{{ day.label }}</div>
                <div class="date-info">{{ getDateOfWeekDay(day.value) }}</div>
              </div>
            </template>
            <template #default="{ row }">
              <div
                v-if="row[day.value]"
                class="course-cell"
                :class="getCourseColorClass(row[day.value].courseId)"
                @click="showCourseDetail(row[day.value])"
              >
                <div class="course-name">{{ row[day.value].courseName }}</div>
                <div class="course-location">
                  <el-icon><Location /></el-icon>
                  {{ row[day.value].location }}
                </div>
                <div class="course-teacher">
                  <el-icon><User /></el-icon>
                  {{ row[day.value].teacherName }}
                </div>
              </div>
              <div v-else class="empty-cell">-</div>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 日课表视图 -->
      <div v-if="viewMode === 'day'" class="day-view">
        <el-timeline v-if="daySchedule.length > 0">
          <el-timeline-item
            v-for="course in daySchedule"
            :key="course.id"
            :timestamp="course.timeRange"
            placement="top"
            :color="getTimelineColor(course)"
          >
            <el-card class="course-timeline-card">
              <div class="course-header">
                <h3>{{ course.courseName }}</h3>
                <el-tag :type="getCourseTagType(course.status)">
                  {{ getCourseStatusText(course.status) }}
                </el-tag>
              </div>

              <el-descriptions :column="2" size="small">
                <el-descriptions-item label="上课时间">
                  {{ course.timeRange }}
                </el-descriptions-item>
                <el-descriptions-item label="上课地点">
                  {{ course.location }}
                </el-descriptions-item>
                <el-descriptions-item label="授课教师">
                  {{ course.teacherName }}
                </el-descriptions-item>
                <el-descriptions-item label="课程类型">
                  {{ course.categoryName }}
                </el-descriptions-item>
              </el-descriptions>

              <div class="course-actions">
                <el-button size="small" @click="showCourseDetail(course)">
                  查看详情
                </el-button>
                <el-button
                  v-if="course.status === 'upcoming'"
                  size="small"
                  type="primary"
                  @click="setReminder(course)"
                >
                  设置提醒
                </el-button>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>

        <!-- 无课程 -->
        <el-empty
          v-else
          description="今天没有课程安排"
          :image-size="200"
        >
          <el-button type="primary" @click="selectTomorrow">
            查看明天课程
          </el-button>
        </el-empty>
      </div>

      <!-- 列表视图 -->
      <div v-if="viewMode === 'list'" class="list-view">
        <el-table :data="allCourses" style="width: 100%" stripe>
          <el-table-column type="index" width="50" />
          <el-table-column prop="courseName" label="课程名称" min-width="200">
            <template #default="{ row }">
              <div class="course-name-cell">
                <span>{{ row.courseName }}</span>
                <el-tag
                  v-if="row.isRequired"
                  type="danger"
                  size="small"
                  style="margin-left: 8px"
                >
                  必修
                </el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="courseCode" label="课程代码" width="120" />
          <el-table-column prop="teacherName" label="授课教师" width="100" />
          <el-table-column prop="credit" label="学分" width="80" align="center" />
          <el-table-column label="上课时间" width="200">
            <template #default="{ row }">
              {{ formatScheduleTime(row.schedule) }}
            </template>
          </el-table-column>
          <el-table-column prop="location" label="上课地点" width="120" />
          <el-table-column label="周次" width="100">
            <template #default="{ row }">
              {{ row.weeks }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="small"
                text
                @click="showCourseDetail(row)"
              >
                详情
              </el-button>
              <el-button
                size="small"
                text
                @click="addToCalendar(row)"
              >
                加入日历
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 课程颜色图例 -->
    <div class="schedule-legend">
      <el-row :gutter="20">
        <el-col :span="24">
          <div class="legend-title">课程类别：</div>
          <div class="legend-items">
            <div
              v-for="legend in courseLegends"
              :key="legend.type"
              class="legend-item"
            >
              <span
                class="legend-color"
                :style="{ backgroundColor: legend.color }"
              />
              <span class="legend-label">{{ legend.label }}</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 课程详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="currentCourse?.courseName"
      width="700px"
    >
      <div v-if="currentCourse" class="course-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="课程代码">
            {{ currentCourse.courseCode }}
          </el-descriptions-item>
          <el-descriptions-item label="课程类别">
            {{ currentCourse.categoryName }}
          </el-descriptions-item>
          <el-descriptions-item label="学分">
            {{ currentCourse.credit }}
          </el-descriptions-item>
          <el-descriptions-item label="学时">
            {{ currentCourse.hours }}
          </el-descriptions-item>
          <el-descriptions-item label="授课教师">
            {{ currentCourse.teacherName }}
          </el-descriptions-item>
          <el-descriptions-item label="教师邮箱">
            {{ currentCourse.teacherEmail || '未提供' }}
          </el-descriptions-item>
          <el-descriptions-item label="上课时间" :span="2">
            {{ formatScheduleTime(currentCourse.schedule) }}
          </el-descriptions-item>
          <el-descriptions-item label="上课地点">
            {{ currentCourse.location }}
          </el-descriptions-item>
          <el-descriptions-item label="上课周次">
            {{ currentCourse.weeks }}
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">
            {{ currentCourse.remark || '无' }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="course-notes">
          <h4>课程备忘</h4>
          <el-input
            v-model="courseNotes"
            type="textarea"
            :rows="4"
            placeholder="添加个人备忘..."
          />
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="saveCourseNotes">
          保存备忘
        </el-button>
      </template>
    </el-dialog>

    <!-- 设置对话框 -->
    <el-dialog
      v-model="settingsDialogVisible"
      title="课表设置"
      width="600px"
    >
      <el-form :model="scheduleSettings" label-width="120px">
        <el-form-item label="显示周末">
          <el-switch v-model="scheduleSettings.showWeekend" />
        </el-form-item>

        <el-form-item label="显示节次时间">
          <el-switch v-model="scheduleSettings.showTimeRange" />
        </el-form-item>

        <el-form-item label="课前提醒">
          <el-switch v-model="scheduleSettings.enableReminder" />
        </el-form-item>

        <el-form-item v-if="scheduleSettings.enableReminder" label="提前时间">
          <el-select v-model="scheduleSettings.reminderTime">
            <el-option label="提前5分钟" :value="5" />
            <el-option label="提前10分钟" :value="10" />
            <el-option label="提前15分钟" :value="15" />
            <el-option label="提前30分钟" :value="30" />
          </el-select>
        </el-form-item>

        <el-form-item label="默认视图">
          <el-radio-group v-model="scheduleSettings.defaultView">
            <el-radio value="week">周课表</el-radio>
            <el-radio value="day">日课表</el-radio>
            <el-radio value="list">列表视图</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="颜色方案">
          <el-radio-group v-model="scheduleSettings.colorScheme">
            <el-radio value="category">按课程类别</el-radio>
            <el-radio value="random">随机颜色</el-radio>
            <el-radio value="custom">自定义</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="settingsDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveSettings">保存设置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 我的课表页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生课表查看，支持周课表、日课表、列表三种视图模式
 */

import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { enrollmentApi, courseApi } from '@smart-campus/common'
import {
  Calendar,
  Sunrise,
  List,
  Download,
  Printer,
  Setting,
  ArrowLeft,
  ArrowRight,
  Location,
  User
} from '@element-plus/icons-vue'

// 响应式状态
const loading = ref(false)
const viewMode = ref('week')
const currentSemester = ref('2025-1')
const currentWeek = ref(1)
const currentDate = ref(new Date())
const detailDialogVisible = ref(false)
const settingsDialogVisible = ref(false)
const currentCourse = ref<any>(null)
const courseNotes = ref('')

// 周课表数据
const weekScheduleData = ref<any[]>([])
const daySchedule = ref<any[]>([])
const allCourses = ref<any[]>([])

// 星期定义
const weekDays = [
  { label: '星期一', value: 'monday' },
  { label: '星期二', value: 'tuesday' },
  { label: '星期三', value: 'wednesday' },
  { label: '星期四', value: 'thursday' },
  { label: '星期五', value: 'friday' },
  { label: '星期六', value: 'saturday' },
  { label: '星期日', value: 'sunday' }
]

// 时间段定义
const timeSlots = [
  { slotNumber: '1-2', timeRange: '08:00-09:35' },
  { slotNumber: '3-4', timeRange: '10:05-11:40' },
  { slotNumber: '5-6', timeRange: '14:00-15:35' },
  { slotNumber: '7-8', timeRange: '15:55-17:30' },
  { slotNumber: '9-10', timeRange: '19:00-20:35' }
]

// 课程颜色图例
const courseLegends = [
  { type: 'required', label: '必修课', color: '#F56C6C' },
  { type: 'major', label: '专业课', color: '#E6A23C' },
  { type: 'elective', label: '选修课', color: '#67C23A' },
  { type: 'general', label: '通识课', color: '#409EFF' },
  { type: 'practice', label: '实践课', color: '#909399' }
]

// 课表设置
const scheduleSettings = reactive({
  showWeekend: true,
  showTimeRange: true,
  enableReminder: true,
  reminderTime: 15,
  defaultView: 'week',
  colorScheme: 'category'
})

// 计算属性：是否当前周
const isCurrentWeek = computed(() => {
  // 计算当前是第几周
  const semesterStartDate = new Date('2025-02-24')
  const today = new Date()
  const diffTime = Math.abs(today.getTime() - semesterStartDate.getTime())
  const diffWeeks = Math.ceil(diffTime / (1000 * 60 * 60 * 24 * 7))
  return currentWeek.value === diffWeeks
})

// 获取周课表数据
async function fetchWeekSchedule() {
  loading.value = true
  try {
    const params = {
      semester: currentSemester.value,
      week: currentWeek.value
    }

    const response = await courseApi.getScheduleByWeek(params)

    if (response.code === 200) {
      // 处理数据为表格格式
      weekScheduleData.value = formatWeekScheduleData(response.data)
    }
  } catch (error) {
    console.error('获取周课表失败:', error)
    ElMessage.error('获取周课表失败')
  } finally {
    loading.value = false
  }
}

// 获取日课表数据
async function fetchDaySchedule() {
  loading.value = true
  try {
    const response = await courseApi.getScheduleByDay({
      date: formatDate(currentDate.value)
    })

    if (response.code === 200) {
      daySchedule.value = response.data || []

      // 添加状态标记
      const now = new Date()
      daySchedule.value.forEach(course => {
        const courseTime = new Date(`${formatDate(currentDate.value)} ${course.startTime}`)
        if (courseTime < now) {
          course.status = 'finished'
        } else if (courseTime.getTime() - now.getTime() < 60 * 60 * 1000) {
          course.status = 'ongoing'
        } else {
          course.status = 'upcoming'
        }
      })
    }
  } catch (error) {
    console.error('获取日课表失败:', error)
    ElMessage.error('获取日课表失败')
  } finally {
    loading.value = false
  }
}

// 获取所有课程列表
async function fetchAllCourses() {
  loading.value = true
  try {
    const response = await enrollmentApi.getMySchedule({
      semester: currentSemester.value
    })

    if (response.code === 200) {
      allCourses.value = response.data || []
    }
  } catch (error) {
    console.error('获取课程列表失败:', error)
    ElMessage.error('获取课程列表失败')
  } finally {
    loading.value = false
  }
}

// 格式化周课表数据为表格格式
function formatWeekScheduleData(data: any[]) {
  return timeSlots.map(slot => {
    const row: any = {
      timeSlot: slot.slotNumber,
      slotNumber: slot.slotNumber,
      timeRange: slot.timeRange
    }

    weekDays.forEach(day => {
      const course = data.find(c =>
        c.weekDay === day.value && c.timeSlot === slot.slotNumber
      )
      row[day.value] = course || null
    })

    return row
  })
}

// 切换视图模式
function handleViewChange(mode: string) {
  viewMode.value = mode
  loadScheduleData()
}

// 加载对应视图的数据
function loadScheduleData() {
  switch (viewMode.value) {
    case 'week':
      fetchWeekSchedule()
      break
    case 'day':
      fetchDaySchedule()
      break
    case 'list':
      fetchAllCourses()
      break
  }
}

// 切换学期
function handleSemesterChange() {
  currentWeek.value = 1
  loadScheduleData()
}

// 切换周次
function handleWeekChange() {
  fetchWeekSchedule()
}

// 上一周
function previousWeek() {
  if (currentWeek.value > 1) {
    currentWeek.value--
    fetchWeekSchedule()
  }
}

// 下一周
function nextWeek() {
  if (currentWeek.value < 20) {
    currentWeek.value++
    fetchWeekSchedule()
  }
}

// 切换日期
function handleDateChange() {
  fetchDaySchedule()
}

// 选择今天
function selectToday() {
  currentDate.value = new Date()
  fetchDaySchedule()
}

// 选择明天
function selectTomorrow() {
  const tomorrow = new Date()
  tomorrow.setDate(tomorrow.getDate() + 1)
  currentDate.value = tomorrow
  fetchDaySchedule()
}

// 选择周末
function selectWeekend() {
  const today = new Date()
  const dayOfWeek = today.getDay()
  const daysUntilSaturday = 6 - dayOfWeek
  const saturday = new Date()
  saturday.setDate(today.getDate() + daysUntilSaturday)
  currentDate.value = saturday
  fetchDaySchedule()
}

// 禁用日期（只能选择学期内的日期）
function disabledDate(date: Date) {
  const semesterStart = new Date('2025-02-24')
  const semesterEnd = new Date('2025-07-11')
  return date < semesterStart || date > semesterEnd
}

// 显示课程详情
async function showCourseDetail(course: any) {
  currentCourse.value = course
  courseNotes.value = course.notes || ''
  detailDialogVisible.value = true
}

// 保存课程备忘
function saveCourseNotes() {
  // TODO: 调用API保存备忘
  ElMessage.success('备忘保存成功')
  detailDialogVisible.value = false
}

// 设置提醒
function setReminder(course: any) {
  ElMessageBox.confirm(
    `是否为课程《${course.courseName}》设置上课提醒？`,
    '设置提醒',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(() => {
    // TODO: 调用API设置提醒
    ElMessage.success('提醒设置成功')
  }).catch(() => {})
}

// 加入日历
function addToCalendar(course: any) {
  // TODO: 生成日历文件或调用系统日历
  ElMessage.info('加入日历功能开发中')
}

// 导出课表
function exportSchedule() {
  ElMessageBox.confirm(
    '请选择导出格式',
    '导出课表',
    {
      distinguishCancelAndClose: true,
      confirmButtonText: 'Excel',
      cancelButtonText: 'PDF'
    }
  ).then(() => {
    // 导出Excel
    ElMessage.success('正在导出Excel...')
  }).catch(action => {
    if (action === 'cancel') {
      // 导出PDF
      ElMessage.success('正在导出PDF...')
    }
  })
}

// 打印课表
function printSchedule() {
  window.print()
}

// 显示设置
function showSettings() {
  settingsDialogVisible.value = true
}

// 保存设置
function saveSettings() {
  localStorage.setItem('scheduleSettings', JSON.stringify(scheduleSettings))
  ElMessage.success('设置保存成功')
  settingsDialogVisible.value = false

  // 应用设置
  viewMode.value = scheduleSettings.defaultView
  loadScheduleData()
}

// 获取周日期范围
function getWeekDateRange(week: number) {
  const semesterStart = new Date('2025-02-24')
  const weekStart = new Date(semesterStart)
  weekStart.setDate(weekStart.getDate() + (week - 1) * 7)

  const weekEnd = new Date(weekStart)
  weekEnd.setDate(weekEnd.getDate() + 6)

  return `${formatDate(weekStart)} - ${formatDate(weekEnd)}`
}

// 获取星期几的日期
function getDateOfWeekDay(weekDay: string) {
  const semesterStart = new Date('2025-02-24')
  const weekStart = new Date(semesterStart)
  weekStart.setDate(weekStart.getDate() + (currentWeek.value - 1) * 7)

  const dayMap: Record<string, number> = {
    monday: 0,
    tuesday: 1,
    wednesday: 2,
    thursday: 3,
    friday: 4,
    saturday: 5,
    sunday: 6
  }

  const targetDate = new Date(weekStart)
  targetDate.setDate(targetDate.getDate() + dayMap[weekDay])

  return formatDate(targetDate, 'MM-dd')
}

// 获取课程颜色类
function getCourseColorClass(courseId: string) {
  // 根据课程类型返回不同颜色
  const colors = ['color-1', 'color-2', 'color-3', 'color-4', 'color-5']
  const index = parseInt(courseId) % colors.length
  return colors[index]
}

// 获取时间线颜色
function getTimelineColor(course: any) {
  switch (course.status) {
    case 'finished':
      return '#909399'
    case 'ongoing':
      return '#E6A23C'
    case 'upcoming':
      return '#67C23A'
    default:
      return '#409EFF'
  }
}

// 获取课程状态标签类型
function getCourseTagType(status: string) {
  const types: Record<string, string> = {
    finished: 'info',
    ongoing: 'warning',
    upcoming: 'success'
  }
  return types[status] || 'primary'
}

// 获取课程状态文本
function getCourseStatusText(status: string) {
  const texts: Record<string, string> = {
    finished: '已结束',
    ongoing: '进行中',
    upcoming: '未开始'
  }
  return texts[status] || status
}

// 格式化日期
function formatDate(date: Date, format = 'yyyy-MM-dd') {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')

  if (format === 'MM-dd') {
    return `${month}-${day}`
  }
  return `${year}-${month}-${day}`
}

// 格式化课程时间
function formatScheduleTime(schedule: string) {
  if (!schedule) return '时间待定'
  return schedule.replace(/,/g, ' ')
}

// 组件挂载
onMounted(() => {
  // 加载设置
  const savedSettings = localStorage.getItem('scheduleSettings')
  if (savedSettings) {
    Object.assign(scheduleSettings, JSON.parse(savedSettings))
    viewMode.value = scheduleSettings.defaultView
  }

  // 计算当前周
  const semesterStart = new Date('2025-02-24')
  const today = new Date()
  const diffTime = Math.abs(today.getTime() - semesterStart.getTime())
  const diffWeeks = Math.ceil(diffTime / (1000 * 60 * 60 * 24 * 7))
  currentWeek.value = Math.min(Math.max(1, diffWeeks), 20)

  // 加载数据
  loadScheduleData()
})
</script>

<style lang="scss" scoped>
.schedule-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

// 顶部控制栏
.schedule-header {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

// 周次选择器
.week-selector {
  background: #fff;
  padding: 15px 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);

  .week-nav {
    display: flex;
    align-items: center;
  }
}

// 日期选择器
.date-selector {
  background: #fff;
  padding: 15px 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

// 课表内容区
.schedule-content {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  min-height: 500px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

// 周课表视图
.week-view {
  .time-slot {
    text-align: center;

    .slot-number {
      font-weight: 600;
      margin-bottom: 5px;
    }

    .slot-time {
      font-size: 12px;
      color: #909399;
    }
  }

  .week-day-header {
    text-align: center;

    .date-info {
      font-size: 12px;
      color: #909399;
      margin-top: 5px;
    }
  }

  .course-cell {
    padding: 10px;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.3s;
    min-height: 80px;

    &:hover {
      transform: scale(1.05);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .course-name {
      font-weight: 600;
      font-size: 14px;
      margin-bottom: 8px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .course-location,
    .course-teacher {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.9);
      display: flex;
      align-items: center;
      margin-top: 4px;

      .el-icon {
        margin-right: 4px;
      }
    }

    // 课程颜色
    &.color-1 {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: #fff;
    }

    &.color-2 {
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      color: #fff;
    }

    &.color-3 {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      color: #fff;
    }

    &.color-4 {
      background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
      color: #fff;
    }

    &.color-5 {
      background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
      color: #fff;
    }
  }

  .empty-cell {
    text-align: center;
    color: #c0c4cc;
    font-size: 18px;
  }
}

// 日课表视图
.day-view {
  .course-timeline-card {
    .course-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15px;

      h3 {
        font-size: 16px;
        font-weight: 600;
        margin: 0;
      }
    }

    .course-actions {
      margin-top: 15px;
      padding-top: 15px;
      border-top: 1px solid #ebeef5;
    }
  }
}

// 列表视图
.list-view {
  .course-name-cell {
    display: flex;
    align-items: center;
  }
}

// 课程图例
.schedule-legend {
  background: #fff;
  padding: 15px 20px;
  border-radius: 8px;
  margin-top: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);

  .legend-title {
    display: inline-block;
    font-weight: 600;
    margin-right: 20px;
  }

  .legend-items {
    display: inline-flex;
    gap: 20px;

    .legend-item {
      display: flex;
      align-items: center;

      .legend-color {
        width: 16px;
        height: 16px;
        border-radius: 4px;
        margin-right: 8px;
      }

      .legend-label {
        font-size: 14px;
        color: #606266;
      }
    }
  }
}

// 课程详情
.course-detail {
  .course-notes {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;

    h4 {
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 10px;
    }
  }
}

// 打印样式
@media print {
  .schedule-header,
  .week-selector,
  .date-selector,
  .schedule-legend {
    display: none !important;
  }

  .schedule-content {
    box-shadow: none !important;
  }
}

// 响应式适配
@media screen and (max-width: 768px) {
  .schedule-container {
    padding: 10px;
  }

  .schedule-header {
    .el-col {
      margin-bottom: 10px;
      text-align: left !important;
    }
  }

  .week-view {
    overflow-x: auto;

    .el-table {
      min-width: 800px;
    }
  }
}
</style>
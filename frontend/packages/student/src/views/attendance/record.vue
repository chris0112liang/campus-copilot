<template>
  <div class="attendance-record-container">
    <!-- 统计概览 -->
    <div class="statistics-overview">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card">
            <el-statistic title="总出勤率" :value="overallStats.rate" :precision="1">
              <template #suffix>%</template>
              <template #prefix>
                <el-icon style="vertical-align: -0.125em" :color="getRateColor(overallStats.rate)">
                  <TrendCharts />
                </el-icon>
              </template>
            </el-statistic>
            <div class="stat-footer">
              <span>{{ overallStats.present }}/{{ overallStats.total }}次</span>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card">
            <el-statistic title="正常出勤" :value="overallStats.normal">
              <template #suffix>次</template>
              <template #prefix>
                <el-icon style="vertical-align: -0.125em" color="#67C23A">
                  <CircleCheck />
                </el-icon>
              </template>
            </el-statistic>
            <div class="stat-footer">
              <span>占比{{ (overallStats.normal / overallStats.total * 100).toFixed(1) }}%</span>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card">
            <el-statistic title="迟到次数" :value="overallStats.late">
              <template #suffix>次</template>
              <template #prefix>
                <el-icon style="vertical-align: -0.125em" color="#E6A23C">
                  <Warning />
                </el-icon>
              </template>
            </el-statistic>
            <div class="stat-footer">
              <span>平均迟到{{ overallStats.avgLateMinutes }}分钟</span>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stat-card">
            <el-statistic title="缺勤次数" :value="overallStats.absent">
              <template #suffix>次</template>
              <template #prefix>
                <el-icon style="vertical-align: -0.125em" color="#F56C6C">
                  <CircleClose />
                </el-icon>
              </template>
            </el-statistic>
            <div class="stat-footer">
              <span>请假{{ overallStats.leave }}次</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 查询条件 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="学期">
          <el-select
            v-model="searchForm.semester"
            placeholder="选择学期"
            clearable
            @change="handleSearch"
          >
            <el-option label="2025春季学期" value="2025-1" />
            <el-option label="2024秋季学期" value="2024-2" />
            <el-option label="2024春季学期" value="2024-1" />
          </el-select>
        </el-form-item>

        <el-form-item label="课程">
          <el-select
            v-model="searchForm.courseId"
            placeholder="选择课程"
            clearable
            filterable
            @change="handleSearch"
          >
            <el-option
              v-for="course in courseList"
              :key="course.id"
              :label="course.name"
              :value="course.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="日期范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            @change="handleSearch"
          />
        </el-form-item>

        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="全部状态"
            clearable
            @change="handleSearch"
          >
            <el-option label="全部" value="" />
            <el-option label="正常" value="normal" />
            <el-option label="迟到" value="late" />
            <el-option label="缺勤" value="absent" />
            <el-option label="请假" value="leave" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
          <el-button type="success" @click="exportRecords">
            <el-icon><Download /></el-icon>导出
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Tab切换 -->
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <!-- 考勤记录 -->
      <el-tab-pane label="考勤记录" name="records">
        <el-card>
          <div v-loading="loading">
            <el-table :data="attendanceList" stripe>
              <el-table-column type="index" width="50" />
              <el-table-column prop="date" label="日期" width="120">
                <template #default="{ row }">
                  {{ formatDate(row.date) }}
                </template>
              </el-table-column>
              <el-table-column prop="weekday" label="星期" width="80">
                <template #default="{ row }">
                  {{ getWeekday(row.date) }}
                </template>
              </el-table-column>
              <el-table-column prop="courseName" label="课程名称" min-width="200" />
              <el-table-column prop="courseTime" label="上课时间" width="120" />
              <el-table-column prop="signTime" label="签到时间" width="120">
                <template #default="{ row }">
                  <span v-if="row.signTime" :style="{ color: getSignTimeColor(row) }">
                    {{ row.signTime }}
                  </span>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <el-table-column prop="location" label="教室" width="100" />
              <el-table-column prop="signMethod" label="签到方式" width="100">
                <template #default="{ row }">
                  {{ getSignMethodText(row.signMethod) || '-' }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getStatusType(row.status)">
                    {{ getStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="备注" width="150">
                <template #default="{ row }">
                  <span v-if="row.status === 'late'">
                    迟到{{ row.lateMinutes }}分钟
                  </span>
                  <span v-else-if="row.status === 'leave'">
                    {{ row.leaveType }}
                  </span>
                  <span v-else>-</span>
                </template>
              </el-table-column>
            </el-table>

            <!-- 分页 -->
            <div class="pagination-container">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :total="total"
                :page-sizes="[20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleSizeChange"
                @current-change="handlePageChange"
              />
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 统计分析 -->
      <el-tab-pane label="统计分析" name="analysis">
        <el-card>
          <!-- 月度趋势 -->
          <div class="chart-section">
            <h3>月度考勤趋势</h3>
            <div id="monthly-trend-chart" class="chart-container"></div>
          </div>

          <!-- 课程统计 -->
          <div class="chart-section">
            <h3>课程考勤统计</h3>
            <el-table :data="courseStats" stripe>
              <el-table-column prop="courseName" label="课程名称" min-width="200" />
              <el-table-column prop="total" label="总次数" width="100" align="center" />
              <el-table-column prop="present" label="出勤次数" width="100" align="center">
                <template #default="{ row }">
                  <span style="color: #67C23A">{{ row.present }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="late" label="迟到次数" width="100" align="center">
                <template #default="{ row }">
                  <span style="color: #E6A23C">{{ row.late }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="absent" label="缺勤次数" width="100" align="center">
                <template #default="{ row }">
                  <span style="color: #F56C6C">{{ row.absent }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="rate" label="出勤率" width="120" align="center">
                <template #default="{ row }">
                  <el-progress
                    :percentage="row.rate"
                    :color="getProgressColor(row.rate)"
                    :stroke-width="6"
                  />
                </template>
              </el-table-column>
              <el-table-column label="评价" width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="getRateTagType(row.rate)">
                    {{ getRateLevel(row.rate) }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 时段分布 -->
          <div class="chart-section">
            <h3>考勤时段分布</h3>
            <div id="time-distribution-chart" class="chart-container"></div>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 月度报表 -->
      <el-tab-pane label="月度报表" name="monthly">
        <el-card>
          <!-- 月份选择 -->
          <div class="month-selector">
            <el-date-picker
              v-model="selectedMonth"
              type="month"
              placeholder="选择月份"
              @change="fetchMonthlyReport"
            />
            <el-button
              type="primary"
              style="margin-left: 10px"
              @click="printMonthlyReport"
            >
              <el-icon><Printer /></el-icon>打印报表
            </el-button>
          </div>

          <!-- 月度日历 -->
          <div class="monthly-calendar">
            <el-calendar v-model="selectedMonth">
              <template #date-cell="{ data }">
                <div class="calendar-cell" :class="getCalendarClass(data.date)">
                  <div class="date-number">{{ data.date.getDate() }}</div>
                  <div v-if="getDateRecord(data.date)" class="date-status">
                    <el-tag
                      :type="getStatusType(getDateRecord(data.date).status)"
                      size="small"
                    >
                      {{ getDateRecord(data.date).count }}节
                    </el-tag>
                  </div>
                </div>
              </template>
            </el-calendar>
          </div>

          <!-- 月度汇总 -->
          <div class="monthly-summary">
            <el-descriptions :column="4" border>
              <el-descriptions-item label="应到天数">
                {{ monthlyReport.totalDays }}天
              </el-descriptions-item>
              <el-descriptions-item label="实到天数">
                {{ monthlyReport.presentDays }}天
              </el-descriptions-item>
              <el-descriptions-item label="请假天数">
                {{ monthlyReport.leaveDays }}天
              </el-descriptions-item>
              <el-descriptions-item label="缺勤天数">
                {{ monthlyReport.absentDays }}天
              </el-descriptions-item>
              <el-descriptions-item label="应到课时">
                {{ monthlyReport.totalHours }}课时
              </el-descriptions-item>
              <el-descriptions-item label="实到课时">
                {{ monthlyReport.presentHours }}课时
              </el-descriptions-item>
              <el-descriptions-item label="月度出勤率">
                <el-tag :type="getRateTagType(monthlyReport.rate)" size="large">
                  {{ monthlyReport.rate.toFixed(1) }}%
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="评价">
                {{ getMonthlyEvaluation(monthlyReport.rate) }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
/**
 * 考勤记录页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生考勤记录查询、统计分析、月度报表等功能
 */

import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { attendanceApi } from '@smart-campus/common'
import {
  TrendCharts,
  CircleCheck,
  Warning,
  CircleClose,
  Search,
  Refresh,
  Download,
  Printer
} from '@element-plus/icons-vue'

// 响应式状态
const loading = ref(false)
const activeTab = ref('records')
const selectedMonth = ref(new Date())

// 分页
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

// 总体统计
const overallStats = reactive({
  rate: 92.5,
  total: 120,
  present: 111,
  normal: 98,
  late: 13,
  absent: 9,
  leave: 5,
  avgLateMinutes: 8
})

// 搜索表单
const searchForm = reactive({
  semester: '2025-1',
  courseId: '',
  dateRange: [],
  status: ''
})

// 课程列表
const courseList = ref<any[]>([
  { id: '1', name: '数据结构' },
  { id: '2', name: '操作系统' },
  { id: '3', name: '计算机网络' },
  { id: '4', name: '软件工程' },
  { id: '5', name: '数据库原理' }
])

// 考勤记录列表
const attendanceList = ref<any[]>([])

// 课程统计
const courseStats = ref<any[]>([])

// 月度报表
const monthlyReport = reactive({
  totalDays: 22,
  presentDays: 20,
  leaveDays: 1,
  absentDays: 1,
  totalHours: 88,
  presentHours: 80,
  rate: 90.9
})

// 日期记录映射
const dateRecords = ref<Map<string, any>>(new Map())

// 获取考勤记录列表
async function fetchAttendanceList() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      ...searchForm
    }

    const response = await attendanceApi.getMyAttendance(params)

    if (response.code === 200) {
      attendanceList.value = response.data.records || []
      total.value = response.data.total || 0

      // 模拟数据
      if (attendanceList.value.length === 0) {
        attendanceList.value = [
          {
            id: '1',
            date: new Date('2025-10-12'),
            courseName: '数据结构',
            courseTime: '08:00-09:35',
            signTime: '07:58',
            signMethod: 'code',
            location: '教学楼A301',
            status: 'normal'
          },
          {
            id: '2',
            date: new Date('2025-10-12'),
            courseName: '操作系统',
            courseTime: '10:05-11:40',
            signTime: '10:12',
            signMethod: 'qrcode',
            location: '教学楼B205',
            status: 'late',
            lateMinutes: 7
          },
          {
            id: '3',
            date: new Date('2025-10-11'),
            courseName: '计算机网络',
            courseTime: '14:00-15:35',
            signTime: '13:58',
            signMethod: 'location',
            location: '教学楼C102',
            status: 'normal'
          },
          {
            id: '4',
            date: new Date('2025-10-10'),
            courseName: '软件工程',
            courseTime: '08:00-09:35',
            signTime: null,
            signMethod: null,
            location: '教学楼A301',
            status: 'absent'
          },
          {
            id: '5',
            date: new Date('2025-10-09'),
            courseName: '数据库原理',
            courseTime: '10:05-11:40',
            signTime: null,
            signMethod: null,
            location: '教学楼B302',
            status: 'leave',
            leaveType: '病假'
          }
        ]
      }
    }
  } catch (error) {
    console.error('获取考勤记录失败:', error)
    ElMessage.error('获取考勤记录失败')
  } finally {
    loading.value = false
  }
}

// 获取课程统计
async function fetchCourseStats() {
  try {
    const response = await attendanceApi.getCourseStats()

    if (response.code === 200) {
      courseStats.value = response.data || []

      // 模拟数据
      if (courseStats.value.length === 0) {
        courseStats.value = [
          { courseName: '数据结构', total: 30, present: 28, late: 2, absent: 0, rate: 93.3 },
          { courseName: '操作系统', total: 28, present: 25, late: 3, absent: 0, rate: 89.3 },
          { courseName: '计算机网络', total: 26, present: 24, late: 1, absent: 1, rate: 92.3 },
          { courseName: '软件工程', total: 20, present: 18, late: 1, absent: 1, rate: 90.0 },
          { courseName: '数据库原理', total: 16, present: 16, late: 0, absent: 0, rate: 100.0 }
        ]
      }
    }
  } catch (error) {
    console.error('获取课程统计失败:', error)
  }
}

// 获取月度报表
async function fetchMonthlyReport() {
  try {
    const year = selectedMonth.value.getFullYear()
    const month = selectedMonth.value.getMonth() + 1

    const response = await attendanceApi.getMonthlyReport({
      year,
      month
    })

    if (response.code === 200) {
      Object.assign(monthlyReport, response.data)

      // 更新日历数据
      updateCalendarData(response.data.dailyRecords || [])
    }
  } catch (error) {
    console.error('获取月度报表失败:', error)
  }
}

// 更新日历数据
function updateCalendarData(records: any[]) {
  dateRecords.value.clear()
  records.forEach(record => {
    const dateKey = formatDateKey(new Date(record.date))
    dateRecords.value.set(dateKey, record)
  })
}

// 搜索
function handleSearch() {
  currentPage.value = 1
  fetchAttendanceList()
}

// 重置
function handleReset() {
  searchForm.semester = '2025-1'
  searchForm.courseId = ''
  searchForm.dateRange = []
  searchForm.status = ''
  handleSearch()
}

// 导出记录
async function exportRecords() {
  try {
    await ElMessageBox.confirm(
      '请选择导出格式',
      '导出考勤记录',
      {
        distinguishCancelAndClose: true,
        confirmButtonText: 'Excel',
        cancelButtonText: 'PDF'
      }
    )

    // 导出Excel
    ElMessage.success('正在导出Excel格式...')
    // TODO: 调用导出API
  } catch (action) {
    if (action === 'cancel') {
      // 导出PDF
      ElMessage.success('正在导出PDF格式...')
      // TODO: 调用导出API
    }
  }
}

// Tab切换
function handleTabChange(tab: string) {
  if (tab === 'analysis') {
    nextTick(() => {
      initCharts()
    })
    fetchCourseStats()
  } else if (tab === 'monthly') {
    fetchMonthlyReport()
  }
}

// 初始化图表
function initCharts() {
  // 实际项目中使用 ECharts 初始化图表
  console.log('初始化图表')
}

// 打印月度报表
function printMonthlyReport() {
  window.print()
}

// 分页变化
function handleSizeChange(val: number) {
  pageSize.value = val
  currentPage.value = 1
  fetchAttendanceList()
}

function handlePageChange(val: number) {
  currentPage.value = val
  fetchAttendanceList()
}

// 格式化日期
function formatDate(date: Date) {
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 格式化日期键
function formatDateKey(date: Date) {
  return formatDate(date)
}

// 获取星期
function getWeekday(date: Date) {
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekdays[new Date(date).getDay()]
}

// 获取签到时间颜色
function getSignTimeColor(row: any) {
  if (row.status === 'late') return '#E6A23C'
  if (row.status === 'normal') return '#67C23A'
  return '#909399'
}

// 获取签到方式文本
function getSignMethodText(method: string) {
  const texts: Record<string, string> = {
    qrcode: '扫码',
    code: '签到码',
    location: '定位',
    makeup: '补签'
  }
  return texts[method] || method
}

// 获取状态类型
function getStatusType(status: string) {
  const types: Record<string, string> = {
    normal: 'success',
    late: 'warning',
    absent: 'danger',
    leave: 'info'
  }
  return types[status] || 'primary'
}

// 获取状态文本
function getStatusText(status: string) {
  const texts: Record<string, string> = {
    normal: '正常',
    late: '迟到',
    absent: '缺勤',
    leave: '请假'
  }
  return texts[status] || status
}

// 获取出勤率颜色
function getRateColor(rate: number) {
  if (rate >= 95) return '#67C23A'
  if (rate >= 90) return '#409EFF'
  if (rate >= 80) return '#E6A23C'
  return '#F56C6C'
}

// 获取进度条颜色
function getProgressColor(percentage: number) {
  if (percentage >= 95) return '#67C23A'
  if (percentage >= 90) return '#409EFF'
  if (percentage >= 80) return '#E6A23C'
  return '#F56C6C'
}

// 获取出勤率标签类型
function getRateTagType(rate: number) {
  if (rate >= 95) return 'success'
  if (rate >= 90) return 'primary'
  if (rate >= 80) return 'warning'
  return 'danger'
}

// 获取出勤率等级
function getRateLevel(rate: number) {
  if (rate >= 95) return '优秀'
  if (rate >= 90) return '良好'
  if (rate >= 80) return '合格'
  return '不合格'
}

// 获取月度评价
function getMonthlyEvaluation(rate: number) {
  if (rate >= 95) return '表现优秀，请继续保持'
  if (rate >= 90) return '表现良好，还有进步空间'
  if (rate >= 80) return '基本合格，需要加强'
  return '出勤不足，请注意改进'
}

// 获取日历样式
function getCalendarClass(date: Date) {
  const record = getDateRecord(date)
  if (!record) return ''

  if (record.status === 'normal') return 'calendar-normal'
  if (record.status === 'late') return 'calendar-late'
  if (record.status === 'absent') return 'calendar-absent'
  if (record.status === 'leave') return 'calendar-leave'
  return ''
}

// 获取日期记录
function getDateRecord(date: Date) {
  const dateKey = formatDateKey(date)
  return dateRecords.value.get(dateKey)
}

// 组件挂载
onMounted(() => {
  fetchAttendanceList()
})
</script>

<style lang="scss" scoped>
.attendance-record-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

// 统计概览
.statistics-overview {
  margin-bottom: 20px;

  .stat-card {
    height: 100%;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.1);
    }

    .stat-footer {
      margin-top: 10px;
      padding-top: 10px;
      border-top: 1px solid #ebeef5;
      text-align: center;
      color: #909399;
      font-size: 14px;
    }
  }
}

// 搜索卡片
.search-card {
  margin-bottom: 20px;
}

// 分页容器
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

// 图表区域
.chart-section {
  margin-bottom: 30px;

  h3 {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 15px;
  }

  .chart-container {
    height: 300px;
    background: #f5f7fa;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #909399;

    &::after {
      content: '图表区域';
    }
  }
}

// 月份选择器
.month-selector {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

// 月度日历
.monthly-calendar {
  margin-bottom: 30px;

  .calendar-cell {
    height: 60px;
    padding: 5px;

    .date-number {
      font-size: 14px;
      margin-bottom: 5px;
    }

    .date-status {
      text-align: center;
    }

    &.calendar-normal {
      background: rgba(103, 194, 58, 0.1);
    }

    &.calendar-late {
      background: rgba(230, 162, 60, 0.1);
    }

    &.calendar-absent {
      background: rgba(245, 108, 108, 0.1);
    }

    &.calendar-leave {
      background: rgba(144, 147, 153, 0.1);
    }
  }
}

// 月度汇总
.monthly-summary {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

// 响应式
@media screen and (max-width: 768px) {
  .attendance-record-container {
    padding: 10px;
  }

  .search-card {
    :deep(.el-form) {
      .el-form-item {
        display: block;
        margin-bottom: 10px;
      }
    }
  }
}
</style>
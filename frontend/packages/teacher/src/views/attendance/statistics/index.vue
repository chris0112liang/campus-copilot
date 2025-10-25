<template>
  <div class="attendance-statistics-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="选择课程" required>
          <el-select
            v-model="searchForm.courseId"
            placeholder="请选择课程"
            @change="handleCourseChange"
          >
            <el-option
              v-for="course in courseList"
              :key="course.id"
              :label="course.name"
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="统计周期">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">
            查询统计
          </el-button>
          <el-button @click="handleExport" :icon="Download">
            导出报表
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计概览 -->
    <el-row :gutter="20" class="overview-row">
      <el-col :xs="24" :sm="12" :md="6" :lg="6">
        <el-card class="overview-card">
          <el-statistic :value="overview.totalStudents">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                学生总数
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6" :lg="6">
        <el-card class="overview-card">
          <el-statistic :value="overview.totalClasses">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                课时总数
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6" :lg="6">
        <el-card class="overview-card">
          <el-statistic :value="overview.averageRate" suffix="%">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                平均出勤率
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6" :lg="6">
        <el-card class="overview-card">
          <el-statistic :value="overview.perfectStudents">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                全勤学生
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表展示 -->
    <el-row :gutter="20" class="chart-row">
      <!-- 出勤趋势图 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>出勤趋势</span>
              <el-radio-group v-model="trendType" size="small">
                <el-radio-button label="week">近一周</el-radio-button>
                <el-radio-button label="month">近一月</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div id="trend-chart" style="height: 300px"></div>
        </el-card>
      </el-col>

      <!-- 出勤分布饼图 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="chart-card">
          <template #header>
            <span>出勤分布</span>
          </template>
          <div id="distribution-chart" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 学生考勤详情表 -->
    <el-card class="detail-card">
      <template #header>
        <div class="card-header">
          <span>学生考勤详情</span>
          <div>
            <el-button size="small" @click="handleSort('rate')">
              按出勤率排序
            </el-button>
            <el-button size="small" @click="handleSort('absent')">
              按缺勤次数排序
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        :data="studentStatistics"
        v-loading="loading"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column type="index" label="排名" width="60" />
        <el-table-column prop="studentNo" label="学号" width="100" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="totalClasses" label="总课时" width="80" align="center" />
        <el-table-column prop="normalCount" label="正常" width="70" align="center">
          <template #default="{ row }">
            <span class="count-normal">{{ row.normalCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="lateCount" label="迟到" width="70" align="center">
          <template #default="{ row }">
            <span class="count-late" v-if="row.lateCount > 0">{{ row.lateCount }}</span>
            <span v-else>0</span>
          </template>
        </el-table-column>
        <el-table-column prop="earlyCount" label="早退" width="70" align="center">
          <template #default="{ row }">
            <span class="count-early" v-if="row.earlyCount > 0">{{ row.earlyCount }}</span>
            <span v-else>0</span>
          </template>
        </el-table-column>
        <el-table-column prop="absentCount" label="缺勤" width="70" align="center">
          <template #default="{ row }">
            <span class="count-absent" v-if="row.absentCount > 0">{{ row.absentCount }}</span>
            <span v-else>0</span>
          </template>
        </el-table-column>
        <el-table-column prop="leaveCount" label="请假" width="70" align="center">
          <template #default="{ row }">
            <span class="count-leave" v-if="row.leaveCount > 0">{{ row.leaveCount }}</span>
            <span v-else>0</span>
          </template>
        </el-table-column>
        <el-table-column prop="attendanceRate" label="出勤率" width="100" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="row.attendanceRate"
              :color="getProgressColor(row.attendanceRate)"
              :stroke-width="6"
              :show-text="false"
            />
            <span class="rate-text">{{ row.attendanceRate }}%</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              link
              @click="handleViewDetail(row)"
            >
              查看明细
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { attendanceApi, courseApi, useUserStore } from '@smart-campus/common'
import {
  Search,
  Download
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const userStore = useUserStore()

// 搜索表单
const searchForm = reactive({
  courseId: null as number | null,
  dateRange: [] as string[]
})

// 统计概览
const overview = reactive({
  totalStudents: 0,
  totalClasses: 0,
  averageRate: 0,
  perfectStudents: 0
})

// 课程列表
const courseList = ref<any[]>([])

// 趋势类型
const trendType = ref('week')

// 学生统计数据
const studentStatistics = ref<any[]>([])
const loading = ref(false)

// 图表实例
let trendChart: echarts.ECharts | null = null
let distributionChart: echarts.ECharts | null = null

// 获取进度条颜色
const getProgressColor = (percentage: number) => {
  if (percentage >= 90) return '#67c23a'
  if (percentage >= 80) return '#409eff'
  if (percentage >= 60) return '#e6a23c'
  return '#f56c6c'
}

// 加载课程列表
const fetchCourseList = async () => {
  try {
    const response = await courseApi.pageCourses({
      page: 1,
      size: 100,
      teacherId: userStore.userInfo?.id
    })

    if (response.code === 200 && response.data) {
      courseList.value = response.data.records.map((course: any) => ({
        id: course.id,
        name: course.courseName || course.name
      }))

      // 默认选择第一个课程
      if (courseList.value.length > 0 && !searchForm.courseId) {
        searchForm.courseId = courseList.value[0].id
        handleCourseChange()
      }
    }
  } catch (error) {
    console.error('加载课程列表失败:', error)
  }
}

// 获取考勤统计数据
const fetchStatistics = async () => {
  if (!searchForm.courseId) {
    ElMessage.warning('请先选择课程')
    return
  }

  loading.value = true
  try {
    const params: any = {
      courseId: searchForm.courseId,
      teacherId: userStore.userInfo?.id
    }

    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }

    const response = await attendanceApi.getAttendanceStatistics(params)

    if (response.code === 200 && response.data) {
      const data = response.data

      // 更新概览数据
      overview.totalStudents = data.totalStudents || 0
      overview.totalClasses = data.totalClasses || 0
      overview.averageRate = data.averageRate || 0
      overview.perfectStudents = data.perfectStudents || 0

      // 更新学生统计表
      studentStatistics.value = data.studentList || []

      // 更新图表
      updateCharts(data)
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
    ElMessage.error('获取统计数据失败')
  } finally {
    loading.value = false
  }
}

// 初始化图表
const initCharts = () => {
  // 出勤趋势图
  const trendDom = document.getElementById('trend-chart')
  if (trendDom) {
    trendChart = echarts.init(trendDom)
  }

  // 出勤分布图
  const distributionDom = document.getElementById('distribution-chart')
  if (distributionDom) {
    distributionChart = echarts.init(distributionDom)
  }

  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    trendChart?.resize()
    distributionChart?.resize()
  })
}

// 更新图表
const updateCharts = (data: any) => {
  // 更新趋势图
  if (trendChart) {
    const trendOption = {
      tooltip: {
        trigger: 'axis'
      },
      xAxis: {
        type: 'category',
        data: data.trendDates || []
      },
      yAxis: {
        type: 'value',
        name: '出勤率(%)',
        min: 0,
        max: 100
      },
      series: [{
        data: data.trendRates || [],
        type: 'line',
        smooth: true,
        areaStyle: {}
      }]
    }
    trendChart.setOption(trendOption)
  }

  // 更新分布图
  if (distributionChart) {
    const distributionOption = {
      tooltip: {
        trigger: 'item'
      },
      legend: {
        orient: 'vertical',
        left: 'left'
      },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '20',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: data.normalTotal || 0, name: '正常', itemStyle: { color: '#67c23a' } },
          { value: data.lateTotal || 0, name: '迟到', itemStyle: { color: '#e6a23c' } },
          { value: data.earlyTotal || 0, name: '早退', itemStyle: { color: '#f56c6c' } },
          { value: data.absentTotal || 0, name: '缺勤', itemStyle: { color: '#909399' } },
          { value: data.leaveTotal || 0, name: '请假', itemStyle: { color: '#409eff' } }
        ]
      }]
    }
    distributionChart.setOption(distributionOption)
  }
}

// 课程改变
const handleCourseChange = () => {
  fetchStatistics()
}

// 搜索
const handleSearch = () => {
  fetchStatistics()
}

// 导出报表
const handleExport = () => {
  ElMessage.info('正在导出考勤统计报表...')
  // TODO: 实现导出功能
}

// 排序
const handleSort = (type: 'rate' | 'absent') => {
  if (type === 'rate') {
    studentStatistics.value.sort((a, b) => b.attendanceRate - a.attendanceRate)
  } else {
    studentStatistics.value.sort((a, b) => b.absentCount - a.absentCount)
  }
}

// 查看明细
const handleViewDetail = (row: any) => {
  ElMessage.info(`查看${row.studentName}的考勤明细`)
  // TODO: 跳转到考勤记录页面，带上学生ID参数
}

// 初始化
onMounted(async () => {
  await fetchCourseList()
  await nextTick()
  initCharts()
})
</script>

<style scoped lang="scss">
.attendance-statistics-container {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;

    .search-form {
      .el-form-item {
        margin-bottom: 0;
      }
    }
  }

  .overview-row {
    margin-bottom: 20px;

    .overview-card {
      :deep(.el-statistic) {
        .el-statistic__head {
          margin-bottom: 10px;
        }

        .el-statistic__value {
          font-size: 28px;
        }
      }
    }
  }

  .chart-row {
    margin-bottom: 20px;

    .chart-card {
      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
    }
  }

  .detail-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .count-normal {
      color: #67c23a;
    }

    .count-late {
      color: #e6a23c;
    }

    .count-early {
      color: #f56c6c;
    }

    .count-absent {
      color: #f56c6c;
      font-weight: 600;
    }

    .count-leave {
      color: #409eff;
    }

    .rate-text {
      margin-left: 5px;
      font-size: 12px;
    }
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .attendance-statistics-container {
    padding: 10px;

    .overview-row,
    .chart-row {
      .el-col {
        margin-bottom: 10px;
      }
    }
  }
}</style>
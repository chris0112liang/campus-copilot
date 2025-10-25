<template>
  <div class="homework-statistics-container">
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="课程">
          <el-select v-model="filterForm.courseId" @change="handleFilterChange">
            <el-option label="全部课程" value="" />
            <el-option label="程序设计基础" value="1" />
            <el-option label="数据结构" value="2" />
            <el-option label="算法设计与分析" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            @change="handleFilterChange"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRefresh" :icon="Refresh">
            刷新数据
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计概览 -->
    <el-row :gutter="20" class="overview-row">
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="overview.totalHomework">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                <el-icon><Document /></el-icon>
                <span style="margin-left: 5px;">作业总数</span>
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="overview.submitRate" suffix="%">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                <el-icon><SuccessFilled /></el-icon>
                <span style="margin-left: 5px;">提交率</span>
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="overview.avgScore" :precision="1" suffix="分">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                <el-icon><TrendCharts /></el-icon>
                <span style="margin-left: 5px;">平均分</span>
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="overview.reviewRate" suffix="%">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                <el-icon><CircleCheck /></el-icon>
                <span style="margin-left: 5px;">批改率</span>
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表展示 -->
    <el-row :gutter="20">
      <!-- 提交情况 -->
      <el-col :xs="24" :sm="12">
        <el-card class="chart-card">
          <template #header>
            <span>提交情况统计</span>
          </template>
          <div id="submit-chart" style="height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 成绩分布 -->
      <el-col :xs="24" :sm="12">
        <el-card class="chart-card">
          <template #header>
            <span>成绩分布</span>
          </template>
          <div id="score-chart" style="height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 作业趋势 -->
      <el-col :xs="24" :sm="24">
        <el-card class="chart-card">
          <template #header>
            <span>作业完成趋势</span>
          </template>
          <div id="trend-chart" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 作业列表 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>作业详细统计</span>
          <el-button type="success" @click="handleExport" :icon="Download">
            导出报表
          </el-button>
        </div>
      </template>

      <el-table :data="homeworkList" style="width: 100%">
        <el-table-column prop="title" label="作业标题" min-width="200" />
        <el-table-column prop="courseName" label="所属课程" width="150" />
        <el-table-column prop="publishTime" label="发布时间" width="160" />
        <el-table-column prop="deadline" label="截止时间" width="160">
          <template #default="{ row }">
            <span :class="{ 'deadline-passed': isDeadlinePassed(row.deadline) }">
              {{ row.deadline }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="totalCount" label="应交人数" width="100" align="center" />
        <el-table-column prop="submitCount" label="实交人数" width="100" align="center">
          <template #default="{ row }">
            <span :class="getSubmitClass(row.submitRate)">
              {{ row.submitCount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="submitRate" label="提交率" width="100" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="row.submitRate"
              :color="getProgressColor(row.submitRate)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="reviewCount" label="已批改" width="100" align="center" />
        <el-table-column prop="avgScore" label="平均分" width="100" align="center">
          <template #default="{ row }">
            <span v-if="row.avgScore" :class="getScoreClass(row.avgScore)">
              {{ row.avgScore.toFixed(1) }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleView(row)">
              查看
            </el-button>
            <el-button type="primary" size="small" link @click="handleAnalysis(row)">
              分析
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>

    <!-- 学生作业详情 -->
    <el-card class="detail-card">
      <template #header>
        <span>学生作业提交情况</span>
      </template>
      <el-table :data="studentList" style="width: 100%">
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="submitCount" label="已提交" width="100" align="center" />
        <el-table-column prop="totalCount" label="应提交" width="100" align="center" />
        <el-table-column prop="submitRate" label="提交率" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getSubmitTagType(row.submitRate)">
              {{ row.submitRate }}%
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="avgScore" label="平均分" width="100" align="center">
          <template #default="{ row }">
            {{ row.avgScore?.toFixed(1) || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="lateCount" label="迟交次数" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.lateCount > 0" type="warning">
              {{ row.lateCount }}
            </el-tag>
            <span v-else>0</span>
          </template>
        </el-table-column>
        <el-table-column prop="missCount" label="缺交次数" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.missCount > 0" type="danger">
              {{ row.missCount }}
            </el-tag>
            <span v-else>0</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Refresh,
  Document,
  SuccessFilled,
  TrendCharts,
  CircleCheck,
  Download
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 筛选表单
const filterForm = reactive({
  courseId: '',
  dateRange: []
})

// 统计概览
const overview = reactive({
  totalHomework: 25,
  submitRate: 88,
  avgScore: 82.5,
  reviewRate: 95
})

// 作业列表
const homeworkList = ref<any[]>([])
const studentList = ref<any[]>([])

// 分页
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 图表实例
let submitChart: echarts.ECharts | null = null
let scoreChart: echarts.ECharts | null = null
let trendChart: echarts.ECharts | null = null

// 判断截止时间是否已过
const isDeadlinePassed = (deadline: string) => {
  return new Date(deadline) < new Date()
}

// 获取提交率样式
const getSubmitClass = (rate: number) => {
  if (rate >= 90) return 'submit-high'
  if (rate >= 70) return 'submit-medium'
  return 'submit-low'
}

// 获取进度条颜色
const getProgressColor = (percentage: number) => {
  if (percentage >= 90) return '#67c23a'
  if (percentage >= 70) return '#409eff'
  if (percentage >= 50) return '#e6a23c'
  return '#f56c6c'
}

// 获取成绩样式
const getScoreClass = (score: number) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-pass'
  return 'score-fail'
}

// 获取提交率标签类型
const getSubmitTagType = (rate: number) => {
  if (rate >= 90) return 'success'
  if (rate >= 70) return 'primary'
  if (rate >= 50) return 'warning'
  return 'danger'
}

// 筛选变化
const handleFilterChange = () => {
  loadData()
}

// 刷新数据
const handleRefresh = () => {
  loadData()
  ElMessage.success('数据已刷新')
}

// 导出报表
const handleExport = () => {
  ElMessage.info('正在导出作业统计报表...')
}

// 查看作业
const handleView = (row: any) => {
  ElMessage.info(`查看作业：${row.title}`)
}

// 作业分析
const handleAnalysis = (row: any) => {
  ElMessage.info(`分析作业：${row.title}`)
}

// 加载数据
const loadData = () => {
  // 作业列表
  homeworkList.value = [
    {
      id: 1,
      title: '第一章课后习题',
      courseName: '程序设计基础',
      publishTime: '2025-10-10 10:00',
      deadline: '2025-10-17 23:59',
      totalCount: 45,
      submitCount: 42,
      submitRate: 93,
      reviewCount: 40,
      avgScore: 85.5
    },
    {
      id: 2,
      title: '算法设计练习',
      courseName: '算法设计与分析',
      publishTime: '2025-10-12 14:00',
      deadline: '2025-10-19 23:59',
      totalCount: 60,
      submitCount: 48,
      submitRate: 80,
      reviewCount: 45,
      avgScore: 78.2
    }
  ]

  // 学生列表
  studentList.value = [
    {
      studentName: '张三',
      className: '计科2101',
      submitCount: 23,
      totalCount: 25,
      submitRate: 92,
      avgScore: 88.5,
      lateCount: 2,
      missCount: 0
    },
    {
      studentName: '李四',
      className: '计科2101',
      submitCount: 20,
      totalCount: 25,
      submitRate: 80,
      avgScore: 75.3,
      lateCount: 5,
      missCount: 3
    }
  ]

  pagination.total = 25
}

// 初始化图表
const initCharts = () => {
  // 提交情况图表
  const submitDom = document.getElementById('submit-chart')
  if (submitDom) {
    submitChart = echarts.init(submitDom)
    const submitOption = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      xAxis: {
        type: 'category',
        data: ['作业1', '作业2', '作业3', '作业4', '作业5']
      },
      yAxis: {
        type: 'value',
        max: 100
      },
      series: [
        {
          name: '提交率',
          type: 'bar',
          data: [93, 80, 88, 95, 76],
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#83bff6' },
              { offset: 0.5, color: '#188df0' },
              { offset: 1, color: '#188df0' }
            ])
          }
        }
      ]
    }
    submitChart.setOption(submitOption)
  }

  // 成绩分布图表
  const scoreDom = document.getElementById('score-chart')
  if (scoreDom) {
    scoreChart = echarts.init(scoreDom)
    const scoreOption = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}人 ({d}%)'
      },
      series: [{
        type: 'pie',
        radius: '60%',
        data: [
          { value: 15, name: '90-100分' },
          { value: 28, name: '80-89分' },
          { value: 35, name: '70-79分' },
          { value: 18, name: '60-69分' },
          { value: 8, name: '60分以下' }
        ]
      }]
    }
    scoreChart.setOption(scoreOption)
  }

  // 趋势图表
  const trendDom = document.getElementById('trend-chart')
  if (trendDom) {
    trendChart = echarts.init(trendDom)
    const trendOption = {
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        data: ['提交率', '平均分']
      },
      xAxis: {
        type: 'category',
        data: ['第1周', '第2周', '第3周', '第4周', '第5周', '第6周', '第7周', '第8周']
      },
      yAxis: {
        type: 'value',
        max: 100
      },
      series: [
        {
          name: '提交率',
          type: 'line',
          data: [95, 92, 88, 90, 86, 88, 91, 88],
          smooth: true
        },
        {
          name: '平均分',
          type: 'line',
          data: [82, 85, 83, 86, 84, 85, 87, 82],
          smooth: true
        }
      ]
    }
    trendChart.setOption(trendOption)
  }

  // 窗口大小监听
  window.addEventListener('resize', () => {
    submitChart?.resize()
    scoreChart?.resize()
    trendChart?.resize()
  })
}

onMounted(() => {
  loadData()
  nextTick(() => {
    initCharts()
  })
})
</script>

<style scoped lang="scss">
.homework-statistics-container {
  padding: 20px;

  .filter-card {
    margin-bottom: 20px;
  }

  .overview-row {
    margin-bottom: 20px;

    .stat-card {
      margin-bottom: 10px;
    }
  }

  .chart-card {
    margin-bottom: 20px;
  }

  .table-card,
  .detail-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .pagination-container {
    display: flex;
    justify-content: center;
    padding: 20px 0;
  }

  .deadline-passed {
    color: #f56c6c;
  }

  .submit-high {
    color: #67c23a;
    font-weight: 600;
  }

  .submit-medium {
    color: #409eff;
  }

  .submit-low {
    color: #f56c6c;
  }

  .score-excellent {
    color: #67c23a;
    font-weight: 600;
  }

  .score-good {
    color: #409eff;
    font-weight: 600;
  }

  .score-pass {
    color: #e6a23c;
  }

  .score-fail {
    color: #f56c6c;
  }
}
</style>
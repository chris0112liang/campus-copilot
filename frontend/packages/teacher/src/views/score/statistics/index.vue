<template>
  <div class="score-statistics-container">
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="学期">
          <el-select v-model="filterForm.semester" @change="handleFilterChange">
            <el-option label="2024-2025学年第二学期" value="2024-2025-2" />
            <el-option label="2024-2025学年第一学期" value="2024-2025-1" />
          </el-select>
        </el-form-item>
        <el-form-item label="统计维度">
          <el-radio-group v-model="filterForm.dimension" @change="handleFilterChange">
            <el-radio-button label="course">按课程</el-radio-button>
            <el-radio-button label="class">按班级</el-radio-button>
            <el-radio-button label="student">按学生</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计概览 -->
    <el-row :gutter="20" class="overview-row">
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="overview.totalStudents">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                <el-icon><User /></el-icon>
                <span style="margin-left: 5px;">学生总数</span>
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
                <span style="margin-left: 5px;">平均成绩</span>
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="overview.passRate" suffix="%">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                <el-icon><CircleCheck /></el-icon>
                <span style="margin-left: 5px;">及格率</span>
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="overview.excellentRate" suffix="%">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                <el-icon><Trophy /></el-icon>
                <span style="margin-left: 5px;">优秀率</span>
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表展示 -->
    <el-row :gutter="20">
      <!-- 成绩分布图 -->
      <el-col :xs="24" :sm="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>成绩分布</span>
              <el-button type="primary" size="small" link @click="exportChart('distribution')">
                导出图表
              </el-button>
            </div>
          </template>
          <div id="distribution-chart" style="height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 课程对比图 -->
      <el-col :xs="24" :sm="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>课程对比</span>
              <el-button type="primary" size="small" link @click="exportChart('comparison')">
                导出图表
              </el-button>
            </div>
          </template>
          <div id="comparison-chart" style="height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 成绩趋势图 -->
      <el-col :xs="24" :sm="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>成绩趋势</span>
              <el-button type="primary" size="small" link @click="exportChart('trend')">
                导出图表
              </el-button>
            </div>
          </template>
          <div id="trend-chart" style="height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 班级排名 -->
      <el-col :xs="24" :sm="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>班级排名</span>
              <el-button type="primary" size="small" link @click="exportChart('ranking')">
                导出图表
              </el-button>
            </div>
          </template>
          <div id="ranking-chart" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详细数据表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>详细统计数据</span>
          <el-button type="success" @click="handleExportData" :icon="Download">
            导出数据
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" style="width: 100%">
        <el-table-column
          v-if="filterForm.dimension === 'course'"
          prop="courseName"
          label="课程名称"
          min-width="150"
        />
        <el-table-column
          v-if="filterForm.dimension === 'class'"
          prop="className"
          label="班级"
          width="120"
        />
        <el-table-column
          v-if="filterForm.dimension === 'student'"
          prop="studentName"
          label="学生姓名"
          width="120"
        />
        <el-table-column prop="totalCount" label="人数" width="80" align="center" />
        <el-table-column prop="avgScore" label="平均分" width="100" align="center">
          <template #default="{ row }">
            <span :class="getScoreClass(row.avgScore)">
              {{ row.avgScore.toFixed(1) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="maxScore" label="最高分" width="100" align="center" />
        <el-table-column prop="minScore" label="最低分" width="100" align="center" />
        <el-table-column prop="passCount" label="及格人数" width="100" align="center" />
        <el-table-column prop="passRate" label="及格率" width="100" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="row.passRate"
              :color="getProgressColor(row.passRate)"
              :stroke-width="6"
            />
          </template>
        </el-table-column>
        <el-table-column prop="excellentCount" label="优秀人数" width="100" align="center" />
        <el-table-column prop="excellentRate" label="优秀率" width="100" align="center">
          <template #default="{ row }">
            {{ row.excellentRate }}%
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
  User,
  TrendCharts,
  CircleCheck,
  Trophy,
  Download
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 筛选表单
const filterForm = reactive({
  semester: '2024-2025-2',
  dimension: 'course'
})

// 统计概览
const overview = reactive({
  totalStudents: 223,
  avgScore: 82.5,
  passRate: 92,
  excellentRate: 35
})

// 表格数据
const tableData = ref<any[]>([])

// 图表实例
let distributionChart: echarts.ECharts | null = null
let comparisonChart: echarts.ECharts | null = null
let trendChart: echarts.ECharts | null = null
let rankingChart: echarts.ECharts | null = null

// 获取成绩样式
const getScoreClass = (score: number) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-pass'
  return 'score-fail'
}

// 获取进度条颜色
const getProgressColor = (percentage: number) => {
  if (percentage >= 90) return '#67c23a'
  if (percentage >= 70) return '#409eff'
  if (percentage >= 60) return '#e6a23c'
  return '#f56c6c'
}

// 筛选变化
const handleFilterChange = () => {
  loadTableData()
  updateCharts()
}

// 导出图表
const exportChart = (type: string) => {
  ElMessage.info(`导出${type}图表`)
}

// 导出数据
const handleExportData = () => {
  ElMessage.info('正在导出统计数据...')
}

// 加载表格数据
const loadTableData = () => {
  if (filterForm.dimension === 'course') {
    tableData.value = [
      { courseName: '程序设计基础', totalCount: 85, avgScore: 82.3, maxScore: 98, minScore: 45, passCount: 78, passRate: 92, excellentCount: 28, excellentRate: 33 },
      { courseName: '数据结构', totalCount: 78, avgScore: 79.5, maxScore: 96, minScore: 42, passCount: 70, passRate: 90, excellentCount: 22, excellentRate: 28 },
      { courseName: '算法设计与分析', totalCount: 60, avgScore: 85.2, maxScore: 100, minScore: 55, passCount: 58, passRate: 97, excellentCount: 25, excellentRate: 42 }
    ]
  } else if (filterForm.dimension === 'class') {
    tableData.value = [
      { className: '计科2101', totalCount: 45, avgScore: 83.5, maxScore: 98, minScore: 52, passCount: 42, passRate: 93, excellentCount: 16, excellentRate: 36 },
      { className: '软件2102', totalCount: 42, avgScore: 81.2, maxScore: 96, minScore: 48, passCount: 38, passRate: 90, excellentCount: 14, excellentRate: 33 },
      { className: '计科2001', totalCount: 48, avgScore: 84.8, maxScore: 100, minScore: 55, passCount: 46, passRate: 96, excellentCount: 20, excellentRate: 42 }
    ]
  } else {
    tableData.value = [
      { studentName: '张三', totalCount: 5, avgScore: 88.5, maxScore: 95, minScore: 82, passCount: 5, passRate: 100, excellentCount: 3, excellentRate: 60 },
      { studentName: '李四', totalCount: 5, avgScore: 76.3, maxScore: 85, minScore: 68, passCount: 5, passRate: 100, excellentCount: 1, excellentRate: 20 },
      { studentName: '王五', totalCount: 5, avgScore: 92.8, maxScore: 98, minScore: 88, passCount: 5, passRate: 100, excellentCount: 5, excellentRate: 100 }
    ]
  }
}

// 初始化图表
const initCharts = () => {
  // 成绩分布图
  const distributionDom = document.getElementById('distribution-chart')
  if (distributionDom) {
    distributionChart = echarts.init(distributionDom)
    const distributionOption = {
      tooltip: {
        trigger: 'item',
        formatter: '{b}: {c}人 ({d}%)'
      },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: [
          { value: 35, name: '90-100分' },
          { value: 58, name: '80-89分' },
          { value: 82, name: '70-79分' },
          { value: 35, name: '60-69分' },
          { value: 13, name: '60分以下' }
        ]
      }]
    }
    distributionChart.setOption(distributionOption)
  }

  // 课程对比图
  const comparisonDom = document.getElementById('comparison-chart')
  if (comparisonDom) {
    comparisonChart = echarts.init(comparisonDom)
    const comparisonOption = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      legend: {
        data: ['平均分', '及格率', '优秀率']
      },
      xAxis: {
        type: 'category',
        data: ['程序设计', '数据结构', '算法分析']
      },
      yAxis: {
        type: 'value'
      },
      series: [
        { name: '平均分', type: 'bar', data: [82, 79, 85] },
        { name: '及格率', type: 'bar', data: [92, 90, 97] },
        { name: '优秀率', type: 'bar', data: [33, 28, 42] }
      ]
    }
    comparisonChart.setOption(comparisonOption)
  }

  // 成绩趋势图
  const trendDom = document.getElementById('trend-chart')
  if (trendDom) {
    trendChart = echarts.init(trendDom)
    const trendOption = {
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        data: ['平均分', '及格率']
      },
      xAxis: {
        type: 'category',
        data: ['第1周', '第5周', '第9周', '第13周', '期中', '第17周', '期末']
      },
      yAxis: {
        type: 'value'
      },
      series: [
        { name: '平均分', type: 'line', data: [75, 78, 80, 82, 83, 85, 82], smooth: true },
        { name: '及格率', type: 'line', data: [85, 88, 90, 91, 92, 93, 92], smooth: true }
      ]
    }
    trendChart.setOption(trendOption)
  }

  // 班级排名图
  const rankingDom = document.getElementById('ranking-chart')
  if (rankingDom) {
    rankingChart = echarts.init(rankingDom)
    const rankingOption = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      xAxis: {
        type: 'value'
      },
      yAxis: {
        type: 'category',
        data: ['计科2001', '计科2101', '软件2102', '软件2101', '信管2101']
      },
      series: [{
        type: 'bar',
        data: [84.8, 83.5, 81.2, 80.5, 78.9],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        }
      }]
    }
    rankingChart.setOption(rankingOption)
  }

  // 窗口大小监听
  window.addEventListener('resize', () => {
    distributionChart?.resize()
    comparisonChart?.resize()
    trendChart?.resize()
    rankingChart?.resize()
  })
}

// 更新图表
const updateCharts = () => {
  // 根据筛选条件更新图表数据
  nextTick(() => {
    distributionChart?.resize()
    comparisonChart?.resize()
    trendChart?.resize()
    rankingChart?.resize()
  })
}

onMounted(() => {
  loadTableData()
  nextTick(() => {
    initCharts()
  })
})
</script>

<style scoped lang="scss">
.score-statistics-container {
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

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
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

// 响应式布局
@media screen and (max-width: 768px) {
  .score-statistics-container {
    padding: 10px;
  }
}
</style>
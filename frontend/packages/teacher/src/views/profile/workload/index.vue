<template>
  <div class="workload-container">
    <!-- 时间筛选 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="统计周期">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            @change="handleDateChange"
          />
        </el-form-item>
        <el-form-item label="学期">
          <el-select v-model="filterForm.semester">
            <el-option label="2024-2025学年第二学期" value="2024-2025-2" />
            <el-option label="2024-2025学年第一学期" value="2024-2025-1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRefresh" :icon="Refresh">
            刷新统计
          </el-button>
          <el-button type="success" @click="handleExport" :icon="Download">
            导出报表
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 工作量概览 -->
    <el-row :gutter="20" class="overview-row">
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="overview.totalHours" suffix="课时">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                <el-icon><Clock /></el-icon>
                <span style="margin-left: 5px;">总课时</span>
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="overview.courseCount">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                <el-icon><Reading /></el-icon>
                <span style="margin-left: 5px;">课程数</span>
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="overview.studentCount">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                <el-icon><User /></el-icon>
                <span style="margin-left: 5px;">学生数</span>
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="overview.workloadScore" :precision="1">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                <el-icon><Trophy /></el-icon>
                <span style="margin-left: 5px;">工作量系数</span>
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 工作量详情 -->
    <el-row :gutter="20">
      <!-- 教学工作量 -->
      <el-col :xs="24" :sm="12">
        <el-card class="detail-card">
          <template #header>
            <span>教学工作量明细</span>
          </template>
          <el-table :data="teachingWorkload" style="width: 100%">
            <el-table-column prop="courseName" label="课程名称" min-width="150" />
            <el-table-column prop="className" label="班级" width="100" />
            <el-table-column prop="studentCount" label="学生数" width="80" align="center" />
            <el-table-column prop="weeklyHours" label="周课时" width="80" align="center" />
            <el-table-column prop="totalHours" label="总课时" width="80" align="center">
              <template #default="{ row }">
                <span style="font-weight: 600;">{{ row.totalHours }}</span>
              </template>
            </el-table-column>
          </el-table>
          <div class="summary">
            <span>合计：{{ teachingTotal }} 课时</span>
          </div>
        </el-card>
      </el-col>

      <!-- 其他工作量 -->
      <el-col :xs="24" :sm="12">
        <el-card class="detail-card">
          <template #header>
            <span>其他工作量</span>
          </template>
          <el-table :data="otherWorkload" style="width: 100%">
            <el-table-column prop="type" label="工作类型" width="120" />
            <el-table-column prop="content" label="工作内容" min-width="150" />
            <el-table-column prop="hours" label="工作量" width="100" align="center">
              <template #default="{ row }">
                <span style="font-weight: 600;">{{ row.hours }}</span>
              </template>
            </el-table-column>
          </el-table>
          <div class="summary">
            <span>合计：{{ otherTotal }} 小时</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 工作量趋势图 -->
    <el-card class="chart-card">
      <template #header>
        <span>工作量趋势分析</span>
      </template>
      <div id="trend-chart" style="height: 300px;"></div>
    </el-card>

    <!-- 工作量对比 -->
    <el-card class="chart-card">
      <template #header>
        <span>学期工作量对比</span>
      </template>
      <div id="comparison-chart" style="height: 300px;"></div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Refresh,
  Download,
  Clock,
  Reading,
  User,
  Trophy
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 筛选表单
const filterForm = reactive({
  dateRange: [],
  semester: '2024-2025-2'
})

// 统计概览
const overview = reactive({
  totalHours: 256,
  courseCount: 5,
  studentCount: 223,
  workloadScore: 1.85
})

// 教学工作量
const teachingWorkload = ref([
  { courseName: '程序设计基础', className: '计科2101', studentCount: 45, weeklyHours: 4, totalHours: 64 },
  { courseName: '数据结构', className: '软件2102', studentCount: 42, weeklyHours: 4, totalHours: 64 },
  { courseName: '算法设计与分析', className: '计科2001', studentCount: 38, weeklyHours: 3, totalHours: 48 },
  { courseName: '程序设计基础', className: '计科2102', studentCount: 48, weeklyHours: 4, totalHours: 64 },
  { courseName: '数据库原理', className: '信管2101', studentCount: 50, weeklyHours: 2, totalHours: 32 }
])

// 其他工作量
const otherWorkload = ref([
  { type: '指导毕业设计', content: '指导8名学生毕业设计', hours: 80 },
  { type: '科研项目', content: '国家自然科学基金项目', hours: 120 },
  { type: '论文指导', content: '指导研究生发表论文', hours: 40 },
  { type: '竞赛指导', content: 'ACM程序设计竞赛指导', hours: 60 },
  { type: '教材编写', content: '《数据结构》教材编写', hours: 100 }
])

// 计算总计
const teachingTotal = computed(() => {
  return teachingWorkload.value.reduce((sum, item) => sum + item.totalHours, 0)
})

const otherTotal = computed(() => {
  return otherWorkload.value.reduce((sum, item) => sum + item.hours, 0)
})

// 图表实例
let trendChart: echarts.ECharts | null = null
let comparisonChart: echarts.ECharts | null = null

// 日期变化
const handleDateChange = () => {
  handleRefresh()
}

// 刷新统计
const handleRefresh = () => {
  ElMessage.success('统计数据已更新')
  updateCharts()
}

// 导出报表
const handleExport = () => {
  ElMessage.info('正在导出工作量报表...')
}

// 初始化图表
const initCharts = () => {
  // 趋势图
  const trendDom = document.getElementById('trend-chart')
  if (trendDom) {
    trendChart = echarts.init(trendDom)
    const trendOption = {
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        data: ['教学工作量', '科研工作量', '其他工作量']
      },
      xAxis: {
        type: 'category',
        data: ['1月', '2月', '3月', '4月', '5月', '6月']
      },
      yAxis: {
        type: 'value',
        name: '工作量（小时）'
      },
      series: [
        {
          name: '教学工作量',
          type: 'line',
          data: [40, 42, 45, 48, 46, 44],
          smooth: true
        },
        {
          name: '科研工作量',
          type: 'line',
          data: [20, 22, 25, 23, 24, 26],
          smooth: true
        },
        {
          name: '其他工作量',
          type: 'line',
          data: [15, 16, 18, 17, 19, 20],
          smooth: true
        }
      ]
    }
    trendChart.setOption(trendOption)
  }

  // 对比图
  const comparisonDom = document.getElementById('comparison-chart')
  if (comparisonDom) {
    comparisonChart = echarts.init(comparisonDom)
    const comparisonOption = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      legend: {
        data: ['教学', '科研', '指导', '其他']
      },
      xAxis: {
        type: 'category',
        data: ['2023-1', '2023-2', '2024-1', '2024-2', '2025-1', '2025-2']
      },
      yAxis: {
        type: 'value',
        name: '工作量（小时）'
      },
      series: [
        { name: '教学', type: 'bar', stack: 'total', data: [240, 256, 248, 272, 260, 256] },
        { name: '科研', type: 'bar', stack: 'total', data: [100, 120, 110, 130, 125, 120] },
        { name: '指导', type: 'bar', stack: 'total', data: [80, 90, 85, 95, 88, 92] },
        { name: '其他', type: 'bar', stack: 'total', data: [60, 70, 65, 75, 68, 72] }
      ]
    }
    comparisonChart.setOption(comparisonOption)
  }

  // 窗口大小监听
  window.addEventListener('resize', () => {
    trendChart?.resize()
    comparisonChart?.resize()
  })
}

// 更新图表
const updateCharts = () => {
  nextTick(() => {
    trendChart?.resize()
    comparisonChart?.resize()
  })
}

onMounted(() => {
  nextTick(() => {
    initCharts()
  })
})
</script>

<style scoped lang="scss">
.workload-container {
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

  .detail-card {
    margin-bottom: 20px;

    .summary {
      padding: 10px;
      text-align: right;
      font-size: 14px;
      font-weight: 600;
      color: #303133;
      border-top: 1px solid #ebeef5;
    }
  }

  .chart-card {
    margin-bottom: 20px;
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .workload-container {
    padding: 10px;
  }
}
</style>
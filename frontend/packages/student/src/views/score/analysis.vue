<template>
  <div class="score-analysis-container">
    <!-- 分析维度选择 -->
    <el-card class="dimension-selector">
      <el-radio-group v-model="analysisDimension" @change="handleDimensionChange">
        <el-radio-button value="trend">成绩趋势</el-radio-button>
        <el-radio-button value="subject">学科分析</el-radio-button>
        <el-radio-button value="ranking">排名分析</el-radio-button>
        <el-radio-button value="distribution">分布分析</el-radio-button>
        <el-radio-button value="comparison">对比分析</el-radio-button>
      </el-radio-group>
    </el-card>

    <!-- 成绩趋势分析 -->
    <div v-if="analysisDimension === 'trend'" class="analysis-section">
      <el-row :gutter="20">
        <!-- GPA趋势图 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>GPA趋势</span>
                <el-select v-model="trendType" size="small" @change="updateTrendChart">
                  <el-option label="学期GPA" value="semester" />
                  <el-option label="累计GPA" value="cumulative" />
                </el-select>
              </div>
            </template>
            <div id="gpa-trend-chart" class="chart-container"></div>
          </el-card>
        </el-col>

        <!-- 平均分趋势图 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <span>平均分趋势</span>
            </template>
            <div id="score-trend-chart" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 成绩波动分析 -->
      <el-card class="chart-card" style="margin-top: 20px">
        <template #header>
          <span>成绩波动分析</span>
        </template>
        <div id="fluctuation-chart" class="chart-container"></div>
      </el-card>
    </div>

    <!-- 学科分析 -->
    <div v-if="analysisDimension === 'subject'" class="analysis-section">
      <el-row :gutter="20">
        <!-- 学科雷达图 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <span>学科能力雷达图</span>
            </template>
            <div id="subject-radar-chart" class="chart-container"></div>
          </el-card>
        </el-col>

        <!-- 学科成绩对比 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <span>学科成绩对比</span>
            </template>
            <div id="subject-compare-chart" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 学科详细分析 -->
      <el-card style="margin-top: 20px">
        <template #header>
          <span>学科详细分析</span>
        </template>
        <el-table :data="subjectAnalysis" stripe>
          <el-table-column prop="subject" label="学科类别" width="150" />
          <el-table-column prop="courseCount" label="课程数" width="100" align="center" />
          <el-table-column prop="avgScore" label="平均分" width="100" align="center">
            <template #default="{ row }">
              <span :style="{ color: getScoreColor(row.avgScore) }">
                {{ row.avgScore.toFixed(1) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="totalCredit" label="总学分" width="100" align="center" />
          <el-table-column prop="gpa" label="学科GPA" width="100" align="center">
            <template #default="{ row }">
              {{ row.gpa.toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column label="最高分课程" min-width="200">
            <template #default="{ row }">
              {{ row.bestCourse }} ({{ row.bestScore }}分)
            </template>
          </el-table-column>
          <el-table-column label="最低分课程" min-width="200">
            <template #default="{ row }">
              {{ row.worstCourse }} ({{ row.worstScore }}分)
            </template>
          </el-table-column>
          <el-table-column label="优势分析" width="150">
            <template #default="{ row }">
              <el-tag :type="row.advantage ? 'success' : 'warning'">
                {{ row.advantage ? '优势学科' : '待提升' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- 排名分析 -->
    <div v-if="analysisDimension === 'ranking'" class="analysis-section">
      <el-row :gutter="20">
        <!-- 排名变化图 -->
        <el-col :span="16">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>排名变化趋势</span>
                <el-radio-group v-model="rankingScope" size="small" @change="updateRankingChart">
                  <el-radio-button value="class">班级排名</el-radio-button>
                  <el-radio-button value="major">专业排名</el-radio-button>
                  <el-radio-button value="grade">年级排名</el-radio-button>
                </el-radio-group>
              </div>
            </template>
            <div id="ranking-trend-chart" class="chart-container"></div>
          </el-card>
        </el-col>

        <!-- 排名统计 -->
        <el-col :span="8">
          <el-card class="stats-card">
            <div class="ranking-stats">
              <div class="stat-item">
                <div class="stat-label">当前排名</div>
                <div class="stat-value">
                  <el-statistic :value="rankingStats.current" />
                  <span class="stat-total">/ {{ rankingStats.total }}</span>
                </div>
              </div>
              <el-divider />
              <div class="stat-item">
                <div class="stat-label">最佳排名</div>
                <div class="stat-value best">
                  <el-statistic :value="rankingStats.best" />
                  <el-tag type="success" size="small">{{ rankingStats.bestSemester }}</el-tag>
                </div>
              </div>
              <el-divider />
              <div class="stat-item">
                <div class="stat-label">平均排名</div>
                <div class="stat-value">
                  <el-statistic :value="rankingStats.average" :precision="1" />
                </div>
              </div>
              <el-divider />
              <div class="stat-item">
                <div class="stat-label">排名提升</div>
                <div class="stat-value">
                  <el-statistic
                    :value="rankingStats.improvement"
                    :value-style="{ color: rankingStats.improvement > 0 ? '#67C23A' : '#F56C6C' }"
                  >
                    <template #prefix>
                      <el-icon v-if="rankingStats.improvement > 0">
                        <Top />
                      </el-icon>
                      <el-icon v-else>
                        <Bottom />
                      </el-icon>
                    </template>
                  </el-statistic>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 排名分布 -->
      <el-card class="chart-card" style="margin-top: 20px">
        <template #header>
          <span>各学期排名分布</span>
        </template>
        <div id="ranking-distribution-chart" class="chart-container"></div>
      </el-card>
    </div>

    <!-- 分布分析 -->
    <div v-if="analysisDimension === 'distribution'" class="analysis-section">
      <el-row :gutter="20">
        <!-- 成绩分布直方图 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <span>成绩分布直方图</span>
            </template>
            <div id="score-histogram-chart" class="chart-container"></div>
          </el-card>
        </el-col>

        <!-- 成绩分布饼图 -->
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <span>成绩等级分布</span>
            </template>
            <div id="score-pie-chart" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 正态分布曲线 -->
      <el-card class="chart-card" style="margin-top: 20px">
        <template #header>
          <span>成绩正态分布</span>
        </template>
        <div id="normal-distribution-chart" class="chart-container"></div>
      </el-card>
    </div>

    <!-- 对比分析 -->
    <div v-if="analysisDimension === 'comparison'" class="analysis-section">
      <!-- 对比选择 -->
      <el-card class="comparison-selector">
        <el-form :model="comparisonForm" inline>
          <el-form-item label="对比维度">
            <el-select v-model="comparisonForm.dimension">
              <el-option label="与班级平均对比" value="class" />
              <el-option label="与专业平均对比" value="major" />
              <el-option label="与年级平均对比" value="grade" />
              <el-option label="与上学期对比" value="lastSemester" />
              <el-option label="与去年同期对比" value="lastYear" />
            </el-select>
          </el-form-item>
          <el-form-item label="对比学期">
            <el-select v-model="comparisonForm.semester">
              <el-option label="2025春季学期" value="2025-1" />
              <el-option label="2024秋季学期" value="2024-2" />
              <el-option label="2024春季学期" value="2024-1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="updateComparisonChart">
              开始对比
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 对比图表 -->
      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <span>成绩对比雷达图</span>
            </template>
            <div id="comparison-radar-chart" class="chart-container"></div>
          </el-card>
        </el-col>

        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <span>详细对比数据</span>
            </template>
            <el-table :data="comparisonData" stripe height="350">
              <el-table-column prop="metric" label="指标" width="120" />
              <el-table-column prop="myValue" label="我的成绩" align="center">
                <template #default="{ row }">
                  <span :style="{ color: getComparisonColor(row.myValue, row.avgValue) }">
                    {{ row.myValue }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="avgValue" label="平均成绩" align="center" />
              <el-table-column prop="difference" label="差值" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.difference > 0 ? 'success' : 'danger'" size="small">
                    {{ row.difference > 0 ? '+' : '' }}{{ row.difference }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="percentile" label="超越百分比" align="center">
                <template #default="{ row }">
                  <el-progress
                    :percentage="row.percentile"
                    :color="getProgressColor(row.percentile)"
                    :stroke-width="6"
                  />
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 分析建议 -->
    <el-card class="suggestion-card">
      <template #header>
        <div class="card-header">
          <span><el-icon><ChatDotSquare /></el-icon> 智能分析建议</span>
          <el-button type="primary" size="small" @click="generateSuggestion">
            重新生成
          </el-button>
        </div>
      </template>
      <div class="suggestions">
        <el-alert
          v-for="(suggestion, index) in suggestions"
          :key="index"
          :title="suggestion.title"
          :type="suggestion.type"
          :description="suggestion.content"
          show-icon
          :closable="false"
          style="margin-bottom: 10px"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
/**
 * 成绩分析页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生成绩分析，包括趋势分析、学科分析、排名分析、分布分析等
 */

import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { scoreApi } from '@smart-campus/common'
import { Top, Bottom, ChatDotSquare } from '@element-plus/icons-vue'

// 注意：实际项目中需要安装并引入 ECharts
// import * as echarts from 'echarts'

// 响应式状态
const analysisDimension = ref('trend')
const trendType = ref('semester')
const rankingScope = ref('grade')

// 学科分析数据
const subjectAnalysis = ref<any[]>([
  {
    subject: '专业必修',
    courseCount: 12,
    avgScore: 85.5,
    totalCredit: 36,
    gpa: 3.65,
    bestCourse: '数据结构',
    bestScore: 92,
    worstCourse: '操作系统',
    worstScore: 75,
    advantage: true
  },
  {
    subject: '专业选修',
    courseCount: 8,
    avgScore: 82.3,
    totalCredit: 16,
    gpa: 3.45,
    bestCourse: '人工智能',
    bestScore: 90,
    worstCourse: '编译原理',
    worstScore: 72,
    advantage: false
  },
  {
    subject: '公共必修',
    courseCount: 10,
    avgScore: 88.2,
    totalCredit: 20,
    gpa: 3.82,
    bestCourse: '大学英语',
    bestScore: 95,
    worstCourse: '马克思主义',
    worstScore: 80,
    advantage: true
  },
  {
    subject: '通识教育',
    courseCount: 6,
    avgScore: 86.7,
    totalCredit: 12,
    gpa: 3.72,
    bestCourse: '心理学导论',
    bestScore: 93,
    worstCourse: '艺术鉴赏',
    worstScore: 78,
    advantage: true
  }
])

// 排名统计
const rankingStats = reactive({
  current: 28,
  total: 156,
  best: 15,
  bestSemester: '2024春',
  average: 25.5,
  improvement: 8
})

// 对比表单
const comparisonForm = reactive({
  dimension: 'grade',
  semester: '2025-1'
})

// 对比数据
const comparisonData = ref<any[]>([
  { metric: '平均分', myValue: 85.5, avgValue: 82.3, difference: 3.2, percentile: 68 },
  { metric: 'GPA', myValue: 3.65, avgValue: 3.42, difference: 0.23, percentile: 72 },
  { metric: '必修课', myValue: 88.2, avgValue: 84.5, difference: 3.7, percentile: 75 },
  { metric: '选修课', myValue: 82.3, avgValue: 80.1, difference: 2.2, percentile: 65 },
  { metric: '实践课', myValue: 90.5, avgValue: 86.8, difference: 3.7, percentile: 80 }
])

// 智能建议
const suggestions = ref([
  {
    type: 'success',
    title: '优势学科',
    content: '您在公共必修课和通识教育课程上表现优秀，建议保持当前学习状态，继续发挥优势。'
  },
  {
    type: 'warning',
    title: '需要关注',
    content: '专业选修课成绩略低于平均水平，建议加强相关课程的学习投入，多与老师和同学交流。'
  },
  {
    type: 'info',
    title: '排名趋势',
    content: '您的年级排名呈上升趋势，本学期提升了8个名次，继续努力有望进入前20名。'
  },
  {
    type: 'primary',
    title: '学习建议',
    content: '建议重点提升编译原理和操作系统的学习，这两门课程对后续专业课程影响较大。'
  }
])

// 初始化图表
function initCharts() {
  nextTick(() => {
    // 由于实际环境中没有引入 ECharts，这里只是示例代码
    // 实际使用时需要：
    // 1. 安装 echarts: npm install echarts
    // 2. 引入并初始化图表

    // initGPATrendChart()
    // initScoreTrendChart()
    // initSubjectRadarChart()
    // 等等...

    console.log('图表初始化完成')
  })
}

// 处理维度切换
function handleDimensionChange() {
  nextTick(() => {
    initCharts()
  })
}

// 更新趋势图
function updateTrendChart() {
  // TODO: 更新趋势图数据
  console.log('更新趋势图')
}

// 更新排名图
function updateRankingChart() {
  // TODO: 更新排名图数据
  console.log('更新排名图')
}

// 更新对比图
function updateComparisonChart() {
  // TODO: 更新对比图数据
  ElMessage.success('对比数据更新成功')
}

// 生成建议
async function generateSuggestion() {
  try {
    const response = await scoreApi.getAnalysisSuggestion()
    if (response.code === 200) {
      suggestions.value = response.data
      ElMessage.success('建议已更新')
    }
  } catch (error) {
    ElMessage.error('生成建议失败')
  }
}

// 获取成绩颜色
function getScoreColor(score: number) {
  if (score >= 90) return '#67C23A'
  if (score >= 80) return '#409EFF'
  if (score >= 70) return '#E6A23C'
  if (score >= 60) return '#909399'
  return '#F56C6C'
}

// 获取对比颜色
function getComparisonColor(myValue: number, avgValue: number) {
  if (myValue > avgValue) return '#67C23A'
  if (myValue < avgValue) return '#F56C6C'
  return '#606266'
}

// 获取进度条颜色
function getProgressColor(percentage: number) {
  if (percentage >= 80) return '#67C23A'
  if (percentage >= 60) return '#409EFF'
  if (percentage >= 40) return '#E6A23C'
  return '#F56C6C'
}

// 组件挂载
onMounted(() => {
  initCharts()
})
</script>

<style lang="scss" scoped>
.score-analysis-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

// 维度选择器
.dimension-selector {
  margin-bottom: 20px;

  :deep(.el-radio-group) {
    display: flex;
    justify-content: center;
  }
}

// 分析区域
.analysis-section {
  animation: fadeIn 0.5s ease-in;
}

// 图表卡片
.chart-card {
  height: 100%;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .chart-container {
    height: 350px;
    // 实际使用时，ECharts会填充这个容器
    display: flex;
    align-items: center;
    justify-content: center;
    color: #909399;
    background: #f5f7fa;
    border-radius: 4px;

    &::after {
      content: '图表区域';
    }
  }
}

// 统计卡片
.stats-card {
  height: 100%;

  .ranking-stats {
    .stat-item {
      padding: 15px 0;

      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-bottom: 10px;
      }

      .stat-value {
        display: flex;
        align-items: center;
        gap: 10px;

        :deep(.el-statistic__number) {
          font-size: 28px;
        }

        .stat-total {
          font-size: 16px;
          color: #909399;
        }

        &.best {
          :deep(.el-statistic__number) {
            color: #67C23A;
          }
        }
      }
    }
  }
}

// 对比选择器
.comparison-selector {
  margin-bottom: 20px;
}

// 建议卡片
.suggestion-card {
  margin-top: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }

  .suggestions {
    padding: 10px 0;
  }
}

// 动画
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

// 响应式
@media screen and (max-width: 768px) {
  .score-analysis-container {
    padding: 10px;
  }

  .dimension-selector {
    :deep(.el-radio-group) {
      flex-wrap: wrap;

      .el-radio-button {
        margin-bottom: 10px;
      }
    }
  }

  .chart-container {
    height: 250px !important;
  }
}
</style>
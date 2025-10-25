<template>
  <div class="evaluation-view-container">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="overallStats.avgScore" :precision="2" suffix="分">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                综合评分
              </div>
            </template>
          </el-statistic>
          <div class="stat-trend">
            <span :class="getTrendClass(overallStats.trend)">
              {{ overallStats.trend > 0 ? '↑' : '↓' }}
              {{ Math.abs(overallStats.trend) }}%
            </span>
            <span class="trend-label">较上学期</span>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="overallStats.totalEvaluations">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                评价总数
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="overallStats.responseRate" suffix="%">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                参与率
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="overallStats.satisfaction" suffix="%">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                满意度
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 筛选栏 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="选择课程">
          <el-select
            v-model="filterForm.courseId"
            placeholder="全部课程"
            clearable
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
        <el-form-item label="学期">
          <el-select v-model="filterForm.semester" placeholder="选择学期" clearable>
            <el-option label="2024-2025学年第二学期" value="2024-2025-2" />
            <el-option label="2024-2025学年第一学期" value="2024-2025-1" />
            <el-option label="2023-2024学年第二学期" value="2023-2024-2" />
          </el-select>
        </el-form-item>
        <el-form-item label="评价等级">
          <el-select v-model="filterForm.level" placeholder="全部" clearable>
            <el-option label="优秀" value="excellent" />
            <el-option label="良好" value="good" />
            <el-option label="中等" value="medium" />
            <el-option label="较差" value="poor" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleFilter" :icon="Search">
            筛选
          </el-button>
          <el-button @click="handleExport" :icon="Download">
            导出报告
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 评价详情 -->
    <el-row :gutter="20">
      <!-- 左侧：评价维度分析 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="dimension-card">
          <template #header>
            <span>评价维度分析</span>
          </template>
          <div id="dimension-chart" style="height: 350px;"></div>
        </el-card>
      </el-col>

      <!-- 右侧：历史趋势 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="trend-card">
          <template #header>
            <span>历史评分趋势</span>
          </template>
          <div id="trend-chart" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详细评价列表 -->
    <el-card class="evaluation-list-card">
      <template #header>
        <div class="card-header">
          <span>学生评价详情</span>
          <el-tag type="info">{{ evaluationList.length }}条评价</el-tag>
        </div>
      </template>

      <!-- 评价卡片列表 -->
      <div class="evaluation-list">
        <div
          v-for="evaluation in evaluationList"
          :key="evaluation.id"
          class="evaluation-item"
        >
          <div class="item-header">
            <div class="student-info">
              <el-avatar :size="40">
                {{ getAvatarText(evaluation.anonymous ? '匿名' : evaluation.studentName) }}
              </el-avatar>
              <div class="info-detail">
                <div class="student-name">
                  {{ evaluation.anonymous ? '匿名学生' : evaluation.studentName }}
                  <el-tag v-if="evaluation.anonymous" size="small" type="info">匿名</el-tag>
                </div>
                <div class="eval-time">{{ evaluation.evaluationTime }}</div>
              </div>
            </div>
            <div class="score-display">
              <el-rate
                v-model="evaluation.score"
                disabled
                show-score
                :score-template="`{value}分`"
              />
            </div>
          </div>

          <div class="item-content">
            <!-- 各维度评分 -->
            <div class="dimension-scores">
              <div class="dimension-item" v-for="dim in evaluation.dimensions" :key="dim.name">
                <span class="dim-name">{{ dim.name }}：</span>
                <el-rate
                  v-model="dim.score"
                  disabled
                  size="small"
                />
                <span class="dim-score">{{ dim.score }}分</span>
              </div>
            </div>

            <!-- 文字评价 -->
            <div class="text-content" v-if="evaluation.content">
              <p>{{ evaluation.content }}</p>
            </div>

            <!-- 标签 -->
            <div class="tags" v-if="evaluation.tags && evaluation.tags.length > 0">
              <el-tag
                v-for="tag in evaluation.tags"
                :key="tag"
                size="small"
                type="info"
                style="margin-right: 5px;"
              >
                {{ tag }}
              </el-tag>
            </div>
          </div>

          <!-- 教师回复 -->
          <div class="teacher-reply" v-if="evaluation.reply">
            <el-divider />
            <div class="reply-header">
              <el-icon><ChatLineRound /></el-icon>
              <span>教师回复：</span>
            </div>
            <div class="reply-content">{{ evaluation.reply }}</div>
          </div>

          <!-- 操作按钮 -->
          <div class="item-actions" v-if="!evaluation.reply">
            <el-button
              type="primary"
              size="small"
              link
              @click="handleReply(evaluation)"
            >
              回复
            </el-button>
            <el-button
              type="primary"
              size="small"
              link
              @click="handleThankYou(evaluation)"
            >
              感谢
            </el-button>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 回复对话框 -->
    <el-dialog
      v-model="replyDialog"
      title="回复评价"
      width="600px"
    >
      <el-form :model="replyForm">
        <el-form-item label="学生评价">
          <div class="original-evaluation">
            {{ currentEvaluation.content }}
          </div>
        </el-form-item>
        <el-form-item label="回复内容">
          <el-input
            v-model="replyForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入回复内容"
          />
        </el-form-item>
        <el-form-item label="回复模板">
          <el-select
            v-model="replyForm.template"
            placeholder="选择回复模板（可选）"
            @change="handleTemplateSelect"
          >
            <el-option
              v-for="template in replyTemplates"
              :key="template.id"
              :label="template.title"
              :value="template.content"
            />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="replyDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReply">发送回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { courseApi, useUserStore } from '@smart-campus/common'
import {
  Search,
  Download,
  ChatLineRound
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const userStore = useUserStore()

// 整体统计
const overallStats = reactive({
  avgScore: 4.6,
  trend: 5.2,
  totalEvaluations: 238,
  responseRate: 92,
  satisfaction: 88
})

// 筛选表单
const filterForm = reactive({
  courseId: null as number | null,
  semester: '',
  level: ''
})

// 分页参数
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 课程列表
const courseList = ref<any[]>([])

// 评价列表
const evaluationList = ref<any[]>([])

// 图表实例
let dimensionChart: echarts.ECharts | null = null
let trendChart: echarts.ECharts | null = null

// 回复对话框
const replyDialog = ref(false)
const currentEvaluation = ref<any>({})
const replyForm = reactive({
  content: '',
  template: ''
})

// 回复模板
const replyTemplates = ref([
  {
    id: 1,
    title: '感谢肯定',
    content: '非常感谢您的肯定和支持！我会继续努力，为同学们提供更好的教学服务。'
  },
  {
    id: 2,
    title: '接受建议',
    content: '感谢您的宝贵建议！我会认真思考并改进教学方法，争取给大家带来更好的学习体验。'
  },
  {
    id: 3,
    title: '解释说明',
    content: '感谢您的反馈！关于您提到的问题，我想做一些解释和说明...'
  }
])

// 获取头像文字
const getAvatarText = (name: string) => {
  if (name === '匿名') return '匿'
  return name ? name.charAt(name.length - 1) : ''
}

// 获取趋势样式
const getTrendClass = (trend: number) => {
  return trend > 0 ? 'trend-up' : 'trend-down'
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
    }
  } catch (error) {
    console.error('加载课程列表失败:', error)
  }
}

// 加载评价列表
const fetchEvaluationList = async () => {
  try {
    // 模拟数据，实际应该调用评价API
    evaluationList.value = [
      {
        id: 1,
        studentName: '张三',
        anonymous: false,
        score: 5,
        evaluationTime: '2025-10-10 14:30',
        content: '老师讲课非常生动有趣，能够把复杂的概念讲解得通俗易懂。课堂互动很多，学习氛围很好。',
        dimensions: [
          { name: '教学内容', score: 5 },
          { name: '教学方法', score: 5 },
          { name: '课堂互动', score: 4.5 },
          { name: '作业辅导', score: 5 }
        ],
        tags: ['讲解清晰', '认真负责', '互动性强'],
        reply: null
      },
      {
        id: 2,
        studentName: '李四',
        anonymous: true,
        score: 4.5,
        evaluationTime: '2025-01-09 16:20',
        content: '课程内容很充实，老师备课认真。希望能增加一些实践环节，让理论知识更好地应用到实际中。',
        dimensions: [
          { name: '教学内容', score: 4.5 },
          { name: '教学方法', score: 4 },
          { name: '课堂互动', score: 4 },
          { name: '作业辅导', score: 4.5 }
        ],
        tags: ['内容充实', '需要实践'],
        reply: '感谢您的建议！下学期我会增加更多的实践环节，让大家能够更好地将理论知识应用到实际项目中。'
      },
      {
        id: 3,
        studentName: '王五',
        anonymous: false,
        score: 4,
        evaluationTime: '2025-01-08 10:15',
        content: '老师很有耐心，对学生的问题都会详细解答。课程进度安排合理，作业难度适中。',
        dimensions: [
          { name: '教学内容', score: 4 },
          { name: '教学方法', score: 4 },
          { name: '课堂互动', score: 4.5 },
          { name: '作业辅导', score: 4 }
        ],
        tags: ['耐心', '进度合理'],
        reply: null
      }
    ]
    pagination.total = 3

    // 更新图表
    updateCharts()
  } catch (error) {
    console.error('加载评价列表失败:', error)
  }
}

// 初始化图表
const initCharts = () => {
  // 维度分析图
  const dimensionDom = document.getElementById('dimension-chart')
  if (dimensionDom) {
    dimensionChart = echarts.init(dimensionDom)
  }

  // 趋势图
  const trendDom = document.getElementById('trend-chart')
  if (trendDom) {
    trendChart = echarts.init(trendDom)
  }

  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    dimensionChart?.resize()
    trendChart?.resize()
  })
}

// 更新图表
const updateCharts = () => {
  // 更新维度分析图
  if (dimensionChart) {
    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      radar: {
        indicator: [
          { name: '教学内容', max: 5 },
          { name: '教学方法', max: 5 },
          { name: '课堂互动', max: 5 },
          { name: '作业辅导', max: 5 },
          { name: '答疑解惑', max: 5 },
          { name: '综合满意度', max: 5 }
        ]
      },
      series: [{
        type: 'radar',
        data: [
          {
            value: [4.8, 4.6, 4.5, 4.7, 4.9, 4.6],
            name: '本学期',
            areaStyle: {
              color: new echarts.graphic.RadialGradient(0.1, 0.6, 1, [
                {
                  color: 'rgba(64, 158, 255, 0.1)',
                  offset: 0
                },
                {
                  color: 'rgba(64, 158, 255, 0.9)',
                  offset: 1
                }
              ])
            }
          },
          {
            value: [4.5, 4.4, 4.2, 4.5, 4.6, 4.4],
            name: '上学期',
            lineStyle: {
              type: 'dashed'
            }
          }
        ]
      }]
    }
    dimensionChart.setOption(option)
  }

  // 更新趋势图
  if (trendChart) {
    const option = {
      tooltip: {
        trigger: 'axis'
      },
      xAxis: {
        type: 'category',
        data: ['第1周', '第2周', '第3周', '第4周', '第5周', '第6周', '第7周', '第8周']
      },
      yAxis: {
        type: 'value',
        name: '评分',
        min: 0,
        max: 5
      },
      series: [
        {
          name: '平均评分',
          type: 'line',
          data: [4.2, 4.3, 4.4, 4.5, 4.6, 4.5, 4.6, 4.6],
          smooth: true,
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              {
                offset: 0,
                color: 'rgba(64, 158, 255, 0.3)'
              },
              {
                offset: 1,
                color: 'rgba(64, 158, 255, 0.1)'
              }
            ])
          }
        }
      ]
    }
    trendChart.setOption(option)
  }
}

// 课程改变
const handleCourseChange = () => {
  fetchEvaluationList()
}

// 筛选
const handleFilter = () => {
  fetchEvaluationList()
}

// 导出报告
const handleExport = () => {
  ElMessage.info('正在生成评价报告...')
}

// 回复评价
const handleReply = (evaluation: any) => {
  currentEvaluation.value = evaluation
  replyForm.content = ''
  replyForm.template = ''
  replyDialog.value = true
}

// 选择模板
const handleTemplateSelect = (content: string) => {
  replyForm.content = content
}

// 提交回复
const submitReply = () => {
  if (!replyForm.content) {
    ElMessage.warning('请输入回复内容')
    return
  }

  // 更新评价的回复
  const index = evaluationList.value.findIndex(e => e.id === currentEvaluation.value.id)
  if (index !== -1) {
    evaluationList.value[index].reply = replyForm.content
  }

  ElMessage.success('回复成功')
  replyDialog.value = false
}

// 感谢学生
const handleThankYou = (evaluation: any) => {
  ElMessage.success('已向学生发送感谢消息')
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.size = size
  fetchEvaluationList()
}

// 页码改变
const handlePageChange = (page: number) => {
  pagination.page = page
  fetchEvaluationList()
}

// 初始化
onMounted(async () => {
  await fetchCourseList()
  await fetchEvaluationList()
  await nextTick()
  initCharts()
})
</script>

<style scoped lang="scss">
.evaluation-view-container {
  padding: 20px;

  .stats-row {
    margin-bottom: 20px;

    .stat-card {
      .stat-trend {
        margin-top: 10px;
        font-size: 13px;

        .trend-up {
          color: #67c23a;
        }

        .trend-down {
          color: #f56c6c;
        }

        .trend-label {
          margin-left: 5px;
          color: #909399;
        }
      }
    }
  }

  .filter-card {
    margin-bottom: 20px;

    .filter-form {
      .el-form-item {
        margin-bottom: 0;
      }
    }
  }

  .dimension-card,
  .trend-card {
    margin-bottom: 20px;
  }

  .evaluation-list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .evaluation-list {
      .evaluation-item {
        padding: 20px;
        border: 1px solid #ebeef5;
        border-radius: 4px;
        margin-bottom: 15px;
        transition: all 0.3s;

        &:hover {
          box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
        }

        .item-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 15px;

          .student-info {
            display: flex;
            align-items: center;
            gap: 12px;

            .info-detail {
              .student-name {
                font-size: 15px;
                font-weight: 500;
                margin-bottom: 4px;
                display: flex;
                align-items: center;
                gap: 8px;
              }

              .eval-time {
                font-size: 13px;
                color: #909399;
              }
            }
          }

          .score-display {
            :deep(.el-rate) {
              display: inline-flex;
              align-items: center;

              .el-rate__text {
                margin-left: 10px;
                color: #ff9900;
                font-weight: 600;
              }
            }
          }
        }

        .item-content {
          .dimension-scores {
            display: flex;
            flex-wrap: wrap;
            gap: 20px;
            margin-bottom: 15px;
            padding: 15px;
            background: #f5f7fa;
            border-radius: 4px;

            .dimension-item {
              display: flex;
              align-items: center;
              gap: 8px;

              .dim-name {
                font-size: 13px;
                color: #606266;
                min-width: 60px;
              }

              .dim-score {
                font-size: 13px;
                color: #ff9900;
                margin-left: 5px;
              }
            }
          }

          .text-content {
            margin-bottom: 15px;
            line-height: 1.8;
            color: #303133;
          }

          .tags {
            margin-bottom: 10px;
          }
        }

        .teacher-reply {
          .reply-header {
            display: flex;
            align-items: center;
            gap: 5px;
            margin-bottom: 10px;
            color: #409eff;
            font-weight: 500;
          }

          .reply-content {
            padding: 10px 15px;
            background: #ecf5ff;
            border-left: 3px solid #409eff;
            border-radius: 4px;
            color: #303133;
          }
        }

        .item-actions {
          display: flex;
          gap: 10px;
          margin-top: 10px;
        }
      }
    }

    .pagination-container {
      display: flex;
      justify-content: center;
      padding: 20px 0;
    }
  }

  // 回复对话框
  .original-evaluation {
    padding: 10px;
    background: #f5f7fa;
    border-radius: 4px;
    color: #606266;
    line-height: 1.6;
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .evaluation-view-container {
    padding: 10px;

    .stats-row {
      .el-col {
        margin-bottom: 10px;
      }
    }
  }
}
</style>
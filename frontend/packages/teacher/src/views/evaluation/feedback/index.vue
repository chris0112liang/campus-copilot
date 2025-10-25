<template>
  <div class="evaluation-feedback-container">
    <!-- 顶部统计 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="feedbackStats.totalFeedback">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                反馈总数
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="feedbackStats.processedCount">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                已处理
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="feedbackStats.improvementItems">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                改进项
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="feedbackStats.satisfactionRate" suffix="%">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                满意度提升
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 反馈分析 -->
    <el-row :gutter="20">
      <!-- 左侧：反馈分类统计 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="analysis-card">
          <template #header>
            <span>反馈分类统计</span>
          </template>
          <div id="category-chart" style="height: 350px;"></div>
        </el-card>
      </el-col>

      <!-- 右侧：改进趋势 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="trend-card">
          <template #header>
            <span>改进效果趋势</span>
          </template>
          <div id="improvement-chart" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 教学反思记录 -->
    <el-card class="reflection-card">
      <template #header>
        <div class="card-header">
          <span>教学反思记录</span>
          <el-button type="primary" @click="handleCreateReflection" :icon="Plus">
            新建反思
          </el-button>
        </div>
      </template>

      <!-- 反思列表 -->
      <el-timeline>
        <el-timeline-item
          v-for="reflection in reflectionList"
          :key="reflection.id"
          :timestamp="reflection.createTime"
          placement="top"
          :type="reflection.type"
        >
          <el-card>
            <div class="reflection-header">
              <h4>{{ reflection.title }}</h4>
              <el-tag :type="getTypeTag(reflection.category)" size="small">
                {{ reflection.category }}
              </el-tag>
            </div>
            <div class="reflection-content">
              {{ reflection.content }}
            </div>
            <div class="reflection-actions" v-if="reflection.actions && reflection.actions.length > 0">
              <div class="action-label">改进措施：</div>
              <ul class="action-list">
                <li v-for="(action, index) in reflection.actions" :key="index">
                  <el-checkbox v-model="action.completed">
                    {{ action.text }}
                  </el-checkbox>
                  <span class="action-deadline" v-if="action.deadline">
                    （截止：{{ action.deadline }}）
                  </span>
                </li>
              </ul>
            </div>
            <div class="reflection-footer">
              <el-button size="small" link @click="handleEditReflection(reflection)">
                编辑
              </el-button>
              <el-button size="small" link @click="handleDeleteReflection(reflection)">
                删除
              </el-button>
              <el-button size="small" link @click="handleExportReflection(reflection)">
                导出
              </el-button>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <!-- 改进计划跟踪 -->
    <el-card class="improvement-card">
      <template #header>
        <div class="card-header">
          <span>改进计划跟踪</span>
          <div>
            <el-select v-model="improvementFilter" size="small" placeholder="筛选状态">
              <el-option label="全部" value="all" />
              <el-option label="进行中" value="ongoing" />
              <el-option label="已完成" value="completed" />
              <el-option label="已延期" value="overdue" />
            </el-select>
          </div>
        </div>
      </template>

      <!-- 改进计划表格 -->
      <el-table :data="improvementList" style="width: 100%">
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="item" label="改进项" min-width="200">
          <template #default="{ row }">
            <div>
              <div class="improvement-title">{{ row.item }}</div>
              <div class="improvement-source">来源：{{ row.source }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getPriorityType(row.priority)" size="small">
              {{ row.priority }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="progress" label="进度" width="150" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="row.progress"
              :color="getProgressColor(row.progress)"
              :stroke-width="6"
            />
          </template>
        </el-table-column>
        <el-table-column prop="deadline" label="截止日期" width="120" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              link
              @click="handleUpdateProgress(row)"
            >
              更新进度
            </el-button>
            <el-button
              type="primary"
              size="small"
              link
              @click="handleViewDetail(row)"
            >
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 关键词云 -->
    <el-card class="wordcloud-card">
      <template #header>
        <div class="card-header">
          <span>学生反馈关键词</span>
          <el-radio-group v-model="wordCloudPeriod" size="small" @change="updateWordCloud">
            <el-radio-button label="week">本周</el-radio-button>
            <el-radio-button label="month">本月</el-radio-button>
            <el-radio-button label="semester">本学期</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <div id="wordcloud-chart" style="height: 300px;"></div>
    </el-card>

    <!-- 创建反思对话框 -->
    <el-dialog
      v-model="reflectionDialog"
      :title="reflectionForm.id ? '编辑反思' : '新建反思'"
      width="700px"
    >
      <el-form :model="reflectionForm" label-width="100px">
        <el-form-item label="反思标题" required>
          <el-input v-model="reflectionForm.title" placeholder="请输入反思标题" />
        </el-form-item>
        <el-form-item label="反思类别" required>
          <el-select v-model="reflectionForm.category" placeholder="选择类别">
            <el-option label="教学方法" value="教学方法" />
            <el-option label="课堂管理" value="课堂管理" />
            <el-option label="作业设计" value="作业设计" />
            <el-option label="学生互动" value="学生互动" />
            <el-option label="评价方式" value="评价方式" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="反思内容" required>
          <el-input
            v-model="reflectionForm.content"
            type="textarea"
            :rows="5"
            placeholder="请详细记录您的教学反思..."
          />
        </el-form-item>
        <el-form-item label="改进措施">
          <div class="action-input-list">
            <div
              v-for="(action, index) in reflectionForm.actions"
              :key="index"
              class="action-input-item"
            >
              <el-input
                v-model="action.text"
                placeholder="具体措施"
                style="width: 300px;"
              />
              <el-date-picker
                v-model="action.deadline"
                type="date"
                placeholder="截止日期"
                format="YYYY-MM-DD"
                value-format="YYYY-MM-DD"
                style="width: 150px; margin-left: 10px;"
              />
              <el-button
                type="danger"
                link
                @click="removeAction(index)"
                style="margin-left: 10px;"
              >
                删除
              </el-button>
            </div>
            <el-button @click="addAction" :icon="Plus" size="small">
              添加措施
            </el-button>
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="reflectionDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReflection">确定</el-button>
      </template>
    </el-dialog>

    <!-- 更新进度对话框 -->
    <el-dialog
      v-model="progressDialog"
      title="更新改进进度"
      width="500px"
    >
      <el-form :model="progressForm" label-width="100px">
        <el-form-item label="改进项">
          <el-input :value="progressForm.item" disabled />
        </el-form-item>
        <el-form-item label="当前进度">
          <el-slider
            v-model="progressForm.progress"
            :step="10"
            show-stops
            :marks="progressMarks"
          />
        </el-form-item>
        <el-form-item label="进度说明">
          <el-input
            v-model="progressForm.note"
            type="textarea"
            :rows="3"
            placeholder="请说明具体进展情况"
          />
        </el-form-item>
        <el-form-item label="遇到的问题">
          <el-input
            v-model="progressForm.issues"
            type="textarea"
            :rows="2"
            placeholder="如有问题请说明（可选）"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="progressDialog = false">取消</el-button>
        <el-button type="primary" @click="submitProgress">更新</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 反馈统计
const feedbackStats = reactive({
  totalFeedback: 156,
  processedCount: 142,
  improvementItems: 23,
  satisfactionRate: 8.5
})

// 教学反思列表
const reflectionList = ref<any[]>([])

// 改进计划列表
const improvementList = ref<any[]>([])
const improvementFilter = ref('all')

// 词云周期
const wordCloudPeriod = ref('month')

// 图表实例
let categoryChart: echarts.ECharts | null = null
let improvementChart: echarts.ECharts | null = null
let wordCloudChart: echarts.ECharts | null = null

// 反思对话框
const reflectionDialog = ref(false)
const reflectionForm = reactive({
  id: null as number | null,
  title: '',
  category: '',
  content: '',
  actions: [] as Array<{ text: string; deadline: string; completed: boolean }>
})

// 进度对话框
const progressDialog = ref(false)
const progressForm = reactive({
  id: 0,
  item: '',
  progress: 0,
  note: '',
  issues: ''
})

// 进度标记
const progressMarks = {
  0: '0%',
  25: '25%',
  50: '50%',
  75: '75%',
  100: '100%'
}

// 获取类型标签颜色
const getTypeTag = (category: string) => {
  const map: Record<string, string> = {
    '教学方法': 'primary',
    '课堂管理': 'success',
    '作业设计': 'warning',
    '学生互动': 'info',
    '评价方式': 'danger',
    '其他': ''
  }
  return map[category] || ''
}

// 获取优先级类型
const getPriorityType = (priority: string) => {
  const map: Record<string, string> = {
    '高': 'danger',
    '中': 'warning',
    '低': 'info'
  }
  return map[priority] || ''
}

// 获取进度颜色
const getProgressColor = (percentage: number) => {
  if (percentage < 30) return '#f56c6c'
  if (percentage < 70) return '#e6a23c'
  return '#67c23a'
}

// 获取状态类型
const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    ongoing: 'primary',
    completed: 'success',
    overdue: 'danger',
    pending: 'warning'
  }
  return map[status] || 'info'
}

// 获取状态标签
const getStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    ongoing: '进行中',
    completed: '已完成',
    overdue: '已延期',
    pending: '待开始'
  }
  return map[status] || status
}

// 加载反思列表
const fetchReflectionList = () => {
  // 模拟数据
  reflectionList.value = [
    {
      id: 1,
      title: '关于提高课堂互动性的思考',
      category: '学生互动',
      content: '通过本周的教学观察，我发现学生在课堂讨论环节参与度不高。经过分析，主要原因是问题设置过于抽象，学生难以快速理解和回应。需要设计更贴近学生实际的问题，并给予充分的思考时间。',
      createTime: '2025-10-14 20:00',
      type: 'primary',
      actions: [
        { text: '设计3个贴近实际的讨论话题', deadline: '2025-10-20', completed: true },
        { text: '每节课预留10分钟小组讨论时间', deadline: '2025-10-25', completed: false },
        { text: '建立学生发言激励机制', deadline: '2025-10-30', completed: false }
      ]
    },
    {
      id: 2,
      title: 'AI辅助批改作业的实践总结',
      category: '作业设计',
      content: 'AI批改系统大大提高了作业批改效率，但发现AI在评价创新性和逻辑性方面还需要人工复核。建议将AI作为初步筛选工具，重点关注异常分数的作业进行人工审核。',
      createTime: '2025-10-12 15:30',
      type: 'success',
      actions: [
        { text: '制定AI批改复核流程', deadline: '2025-10-18', completed: true },
        { text: '收集学生对AI评分的反馈', deadline: '2025-10-22', completed: false }
      ]
    }
  ]
}

// 加载改进计划
const fetchImprovementList = () => {
  // 模拟数据
  improvementList.value = [
    {
      id: 1,
      item: '优化PPT课件，增加可视化内容',
      source: '学生评价反馈',
      priority: '高',
      progress: 75,
      deadline: '2025-10-25',
      status: 'ongoing'
    },
    {
      id: 2,
      item: '建立在线答疑时间',
      source: '教学督导建议',
      priority: '高',
      progress: 100,
      deadline: '2025-10-15',
      status: 'completed'
    },
    {
      id: 3,
      item: '开发实践项目案例库',
      source: '自我反思',
      priority: '中',
      progress: 30,
      deadline: '2025-02-01',
      status: 'ongoing'
    },
    {
      id: 4,
      item: '增加课堂小测验频率',
      source: '学生评价反馈',
      priority: '中',
      progress: 0,
      deadline: '2025-10-28',
      status: 'pending'
    },
    {
      id: 5,
      item: '录制补充教学视频',
      source: '课程改革要求',
      priority: '低',
      progress: 20,
      deadline: '2025-10-20',
      status: 'overdue'
    }
  ]
}

// 初始化图表
const initCharts = () => {
  // 反馈分类统计图
  const categoryDom = document.getElementById('category-chart')
  if (categoryDom) {
    categoryChart = echarts.init(categoryDom)
    updateCategoryChart()
  }

  // 改进趋势图
  const improvementDom = document.getElementById('improvement-chart')
  if (improvementDom) {
    improvementChart = echarts.init(improvementDom)
    updateImprovementChart()
  }

  // 词云图
  const wordCloudDom = document.getElementById('wordcloud-chart')
  if (wordCloudDom) {
    wordCloudChart = echarts.init(wordCloudDom)
    updateWordCloud()
  }

  // 窗口大小监听
  window.addEventListener('resize', () => {
    categoryChart?.resize()
    improvementChart?.resize()
    wordCloudChart?.resize()
  })
}

// 更新分类统计图
const updateCategoryChart = () => {
  if (!categoryChart) return

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}条 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [{
      type: 'pie',
      radius: '50%',
      data: [
        { value: 45, name: '教学方法' },
        { value: 38, name: '课堂互动' },
        { value: 32, name: '作业难度' },
        { value: 28, name: '进度安排' },
        { value: 13, name: '其他' }
      ],
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }]
  }

  categoryChart.setOption(option)
}

// 更新改进趋势图
const updateImprovementChart = () => {
  if (!improvementChart) return

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['学生满意度', '教学质量评分', '改进完成率']
    },
    xAxis: {
      type: 'category',
      data: ['9月', '10月', '11月', '12月', '1月']
    },
    yAxis: {
      type: 'value',
      max: 100
    },
    series: [
      {
        name: '学生满意度',
        type: 'line',
        data: [82, 84, 86, 88, 90.5],
        smooth: true
      },
      {
        name: '教学质量评分',
        type: 'line',
        data: [85, 86, 87.5, 89, 91],
        smooth: true
      },
      {
        name: '改进完成率',
        type: 'bar',
        data: [65, 70, 75, 82, 87]
      }
    ]
  }

  improvementChart.setOption(option)
}

// 更新词云图
const updateWordCloud = () => {
  if (!wordCloudChart) return

  // 模拟词云数据
  const words = [
    { name: '清晰易懂', value: 85 },
    { name: '认真负责', value: 80 },
    { name: '互动性强', value: 75 },
    { name: '作业适中', value: 70 },
    { name: '有趣', value: 65 },
    { name: '耐心', value: 60 },
    { name: '专业', value: 58 },
    { name: '启发性', value: 55 },
    { name: '实用', value: 52 },
    { name: '节奏合适', value: 48 },
    { name: '案例丰富', value: 45 },
    { name: '逻辑清晰', value: 42 },
    { name: '关心学生', value: 40 },
    { name: '创新', value: 38 },
    { name: '严格', value: 35 }
  ]

  const option = {
    tooltip: {
      show: true
    },
    series: [{
      type: 'wordCloud',
      shape: 'circle',
      maskImage: undefined,
      left: 'center',
      top: 'center',
      width: '100%',
      height: '100%',
      right: null,
      bottom: null,
      sizeRange: [12, 60],
      rotationRange: [-90, 90],
      rotationStep: 45,
      gridSize: 8,
      drawOutOfBound: false,
      textStyle: {
        fontFamily: 'sans-serif',
        fontWeight: 'bold',
        color: function () {
          return 'rgb(' + [
            Math.round(Math.random() * 160),
            Math.round(Math.random() * 160),
            Math.round(Math.random() * 160)
          ].join(',') + ')'
        }
      },
      emphasis: {
        textStyle: {
          shadowBlur: 10,
          shadowColor: '#333'
        }
      },
      data: words
    }]
  }

  wordCloudChart.setOption(option)
}

// 创建反思
const handleCreateReflection = () => {
  reflectionForm.id = null
  reflectionForm.title = ''
  reflectionForm.category = ''
  reflectionForm.content = ''
  reflectionForm.actions = []
  reflectionDialog.value = true
}

// 编辑反思
const handleEditReflection = (reflection: any) => {
  reflectionForm.id = reflection.id
  reflectionForm.title = reflection.title
  reflectionForm.category = reflection.category
  reflectionForm.content = reflection.content
  reflectionForm.actions = [...reflection.actions]
  reflectionDialog.value = true
}

// 删除反思
const handleDeleteReflection = async (reflection: any) => {
  await ElMessageBox.confirm(
    '确定要删除这条反思记录吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )

  const index = reflectionList.value.findIndex(r => r.id === reflection.id)
  if (index > -1) {
    reflectionList.value.splice(index, 1)
  }
  ElMessage.success('删除成功')
}

// 导出反思
const handleExportReflection = (reflection: any) => {
  ElMessage.info(`导出反思记录：${reflection.title}`)
}

// 添加改进措施
const addAction = () => {
  reflectionForm.actions.push({
    text: '',
    deadline: '',
    completed: false
  })
}

// 删除改进措施
const removeAction = (index: number) => {
  reflectionForm.actions.splice(index, 1)
}

// 提交反思
const submitReflection = () => {
  if (!reflectionForm.title || !reflectionForm.category || !reflectionForm.content) {
    ElMessage.warning('请填写完整的反思信息')
    return
  }

  if (reflectionForm.id) {
    // 编辑
    const index = reflectionList.value.findIndex(r => r.id === reflectionForm.id)
    if (index > -1) {
      reflectionList.value[index] = {
        ...reflectionList.value[index],
        title: reflectionForm.title,
        category: reflectionForm.category,
        content: reflectionForm.content,
        actions: [...reflectionForm.actions]
      }
    }
  } else {
    // 新增
    reflectionList.value.unshift({
      id: Date.now(),
      title: reflectionForm.title,
      category: reflectionForm.category,
      content: reflectionForm.content,
      createTime: new Date().toLocaleString(),
      type: 'primary',
      actions: [...reflectionForm.actions]
    })
  }

  ElMessage.success('保存成功')
  reflectionDialog.value = false
}

// 更新进度
const handleUpdateProgress = (row: any) => {
  progressForm.id = row.id
  progressForm.item = row.item
  progressForm.progress = row.progress
  progressForm.note = ''
  progressForm.issues = ''
  progressDialog.value = true
}

// 查看详情
const handleViewDetail = (row: any) => {
  ElMessage.info(`查看改进项详情：${row.item}`)
}

// 提交进度
const submitProgress = () => {
  const improvement = improvementList.value.find(i => i.id === progressForm.id)
  if (improvement) {
    improvement.progress = progressForm.progress
    if (progressForm.progress === 100) {
      improvement.status = 'completed'
    }
  }
  ElMessage.success('进度已更新')
  progressDialog.value = false
}

// 初始化
onMounted(async () => {
  fetchReflectionList()
  fetchImprovementList()
  await nextTick()
  initCharts()
})
</script>

<style scoped lang="scss">
.evaluation-feedback-container {
  padding: 20px;

  .stats-row {
    margin-bottom: 20px;
  }

  .analysis-card,
  .trend-card {
    margin-bottom: 20px;
  }

  .reflection-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .reflection-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 10px;

      h4 {
        margin: 0;
      }
    }

    .reflection-content {
      margin-bottom: 15px;
      line-height: 1.8;
      color: #606266;
    }

    .reflection-actions {
      margin-bottom: 10px;
      padding: 15px;
      background: #f5f7fa;
      border-radius: 4px;

      .action-label {
        font-weight: 600;
        margin-bottom: 10px;
      }

      .action-list {
        list-style: none;
        padding: 0;
        margin: 0;

        li {
          margin-bottom: 8px;
          display: flex;
          align-items: center;

          .action-deadline {
            margin-left: 10px;
            font-size: 13px;
            color: #909399;
          }
        }
      }
    }

    .reflection-footer {
      display: flex;
      gap: 10px;
    }
  }

  .improvement-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .improvement-title {
      font-weight: 500;
    }

    .improvement-source {
      font-size: 12px;
      color: #909399;
      margin-top: 2px;
    }
  }

  .wordcloud-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  // 对话框样式
  .action-input-list {
    .action-input-item {
      display: flex;
      align-items: center;
      margin-bottom: 10px;
    }
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .evaluation-feedback-container {
    padding: 10px;

    .stats-row {
      .el-col {
        margin-bottom: 10px;
      }
    }
  }
}
</style>
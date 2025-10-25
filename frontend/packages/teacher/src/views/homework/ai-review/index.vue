<template>
  <div class="ai-review-container">
    <!-- 顶部说明 -->
    <el-alert
      title="AI智能批改说明"
      type="info"
      :closable="false"
      show-icon
    >
      <template #default>
        <div>AI批改系统会根据作业内容、评分标准和历史数据，自动生成评分和评语。</div>
        <div>支持批量处理，可大幅提升批改效率。评分结果仅供参考，您可以随时调整。</div>
      </template>
    </el-alert>

    <!-- 选择作业 -->
    <el-card class="select-card">
      <template #header>
        <span>选择待批改作业</span>
      </template>

      <el-form :inline="true" :model="selectForm" class="select-form">
        <el-form-item label="选择课程">
          <el-select
            v-model="selectForm.courseId"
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

        <el-form-item label="选择作业">
          <el-select
            v-model="selectForm.homeworkId"
            placeholder="请选择作业"
            @change="handleHomeworkChange"
          >
            <el-option
              v-for="homework in homeworkList"
              :key="homework.id"
              :label="homework.title"
              :value="homework.id"
            >
              <span>{{ homework.title }}</span>
              <span style="float: right; color: #909399; font-size: 12px;">
                待批改: {{ homework.pendingCount }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            @click="handleLoadSubmissions"
            :icon="Refresh"
            :disabled="!selectForm.homeworkId"
          >
            加载待批改作业
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 作业信息 -->
      <div class="homework-info" v-if="currentHomework.id">
        <el-descriptions :column="4" border size="small">
          <el-descriptions-item label="作业标题">
            {{ currentHomework.title }}
          </el-descriptions-item>
          <el-descriptions-item label="截止时间">
            {{ currentHomework.deadline }}
          </el-descriptions-item>
          <el-descriptions-item label="满分">
            {{ currentHomework.maxScore }}分
          </el-descriptions-item>
          <el-descriptions-item label="待批改">
            <el-tag type="warning">{{ currentHomework.pendingCount }}份</el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>

    <!-- AI批改设置 -->
    <el-card class="settings-card" v-if="submissions.length > 0">
      <template #header>
        <span>AI批改设置</span>
      </template>

      <el-form :model="aiSettings" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="AI模型">
              <el-select v-model="aiSettings.model" placeholder="选择AI模型">
                <el-option label="GPT-4 (推荐)" value="gpt-4" />
                <el-option label="GPT-3.5" value="gpt-3.5-turbo" />
                <el-option label="Claude 3" value="claude-3" />
                <el-option label="DeepSeek" value="deepseek" />
                <el-option label="智谱AI" value="glm-4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="批改策略">
              <el-select v-model="aiSettings.strategy" placeholder="选择批改策略">
                <el-option label="严格模式" value="strict" />
                <el-option label="标准模式" value="standard" />
                <el-option label="宽松模式" value="lenient" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="评分标准">
          <el-input
            v-model="aiSettings.rubric"
            type="textarea"
            :rows="3"
            placeholder="请输入评分标准，例如：代码规范(30%)、功能完整性(40%)、创新性(30%)"
          />
        </el-form-item>

        <el-form-item label="批改重点">
          <el-checkbox-group v-model="aiSettings.focus">
            <el-checkbox label="content">内容正确性</el-checkbox>
            <el-checkbox label="format">格式规范</el-checkbox>
            <el-checkbox label="innovation">创新思维</el-checkbox>
            <el-checkbox label="logic">逻辑清晰</el-checkbox>
            <el-checkbox label="completion">完成度</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="评语风格">
          <el-radio-group v-model="aiSettings.feedbackStyle">
            <el-radio label="encouraging">鼓励为主</el-radio>
            <el-radio label="balanced">平衡客观</el-radio>
            <el-radio label="strict">严格要求</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="批量设置">
          <el-checkbox v-model="aiSettings.autoNext">自动处理下一个</el-checkbox>
          <el-checkbox v-model="aiSettings.skipReviewed">跳过已批改</el-checkbox>
          <el-checkbox v-model="aiSettings.saveProgress">实时保存进度</el-checkbox>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 批改列表 -->
    <el-card class="review-list-card" v-if="submissions.length > 0">
      <template #header>
        <div class="card-header">
          <span>待批改列表（{{ submissions.length }}份）</span>
          <div>
            <el-button
              type="primary"
              @click="handleStartBatchReview"
              :loading="batchReviewing"
              :icon="Cpu"
            >
              开始批量AI批改
            </el-button>
            <el-button
              @click="handleStopReview"
              :disabled="!batchReviewing"
              :icon="VideoPause"
            >
              暂停
            </el-button>
          </div>
        </div>
      </template>

      <!-- 进度条 -->
      <el-progress
        v-if="reviewProgress.total > 0"
        :percentage="reviewProgressPercentage"
        :status="reviewProgressStatus"
        style="margin-bottom: 20px;"
      >
        <span>{{ reviewProgress.completed }} / {{ reviewProgress.total }}</span>
      </el-progress>

      <!-- 作业列表表格 -->
      <el-table
        :data="submissions"
        style="width: 100%"
        max-height="400"
        v-loading="loading"
      >
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="studentNo" label="学号" width="100" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="submitTime" label="提交时间" width="160" />
        <el-table-column label="AI评分" width="100" align="center">
          <template #default="{ row }">
            <span v-if="row.aiScore !== null" class="ai-score">
              {{ row.aiScore }}分
            </span>
            <span v-else class="pending">待评</span>
          </template>
        </el-table-column>
        <el-table-column label="AI评语" min-width="200">
          <template #default="{ row }">
            <el-tooltip
              v-if="row.aiFeedback"
              :content="row.aiFeedback"
              placement="top"
              :show-after="500"
            >
              <span class="feedback-preview">{{ row.aiFeedback }}</span>
            </el-tooltip>
            <span v-else class="pending">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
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
              @click="handleReviewSingle(row)"
              :loading="row.reviewing"
            >
              AI批改
            </el-button>
            <el-button
              type="primary"
              size="small"
              link
              @click="handleAdjustScore(row)"
              :disabled="!row.aiScore"
            >
              调整
            </el-button>
            <el-button
              type="primary"
              size="small"
              link
              @click="handleConfirm(row)"
              :disabled="!row.aiScore"
            >
              确认
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 批量操作 -->
      <div class="batch-actions">
        <el-button
          @click="handleSelectAll"
          :disabled="batchReviewing"
        >
          全选
        </el-button>
        <el-button
          @click="handleConfirmAll"
          type="success"
          :disabled="!hasAIScores"
        >
          确认所有AI评分
        </el-button>
        <el-button
          @click="handleExportResults"
          :icon="Download"
          :disabled="!hasAIScores"
        >
          导出结果
        </el-button>
      </div>
    </el-card>

    <!-- AI批改日志 -->
    <el-card class="log-card" v-if="aiLogs.length > 0">
      <template #header>
        <div class="card-header">
          <span>AI批改日志</span>
          <el-button
            type="danger"
            size="small"
            link
            @click="handleClearLogs"
          >
            清空
          </el-button>
        </div>
      </template>

      <div class="log-container">
        <div
          v-for="(log, index) in aiLogs"
          :key="index"
          class="log-item"
          :class="log.type"
        >
          <span class="log-time">{{ log.time }}</span>
          <span class="log-content">{{ log.content }}</span>
        </div>
      </div>
    </el-card>

    <!-- 调整评分对话框 -->
    <el-dialog
      v-model="adjustDialog"
      title="调整AI评分"
      width="600px"
    >
      <el-form :model="adjustForm" label-width="100px">
        <el-form-item label="学生姓名">
          <el-input :value="adjustForm.studentName" disabled />
        </el-form-item>
        <el-form-item label="AI评分">
          <el-input-number
            v-model="adjustForm.score"
            :min="0"
            :max="currentHomework.maxScore"
            :step="1"
          />
          <span class="score-suffix">/ {{ currentHomework.maxScore }}分</span>
        </el-form-item>
        <el-form-item label="AI评语">
          <el-input
            v-model="adjustForm.feedback"
            type="textarea"
            :rows="5"
          />
        </el-form-item>
        <el-form-item label="调整原因">
          <el-input
            v-model="adjustForm.reason"
            type="textarea"
            :rows="2"
            placeholder="请说明调整原因（可选）"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="adjustDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAdjust">确定调整</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { courseApi, aiApi, useUserStore } from '@smart-campus/common'
import {
  Refresh,
  Cpu,
  VideoPause,
  Download
} from '@element-plus/icons-vue'

const userStore = useUserStore()

// 选择表单
const selectForm = reactive({
  courseId: null as number | null,
  homeworkId: null as number | null
})

// 课程列表
const courseList = ref<any[]>([])

// 作业列表
const homeworkList = ref<any[]>([])

// 当前作业
const currentHomework = ref<any>({})

// AI设置
const aiSettings = reactive({
  model: 'gpt-4',
  strategy: 'standard',
  rubric: '',
  focus: ['content', 'format', 'completion'],
  feedbackStyle: 'balanced',
  autoNext: true,
  skipReviewed: true,
  saveProgress: true
})

// 作业提交列表
const submissions = ref<any[]>([])
const loading = ref(false)

// 批量批改状态
const batchReviewing = ref(false)

// 批改进度
const reviewProgress = reactive({
  total: 0,
  completed: 0
})

// AI日志
const aiLogs = ref<any[]>([])

// 调整评分对话框
const adjustDialog = ref(false)
const adjustForm = reactive({
  submissionId: 0,
  studentName: '',
  score: 0,
  feedback: '',
  reason: ''
})

// 计算属性：进度百分比
const reviewProgressPercentage = computed(() => {
  if (reviewProgress.total === 0) return 0
  return Math.round((reviewProgress.completed / reviewProgress.total) * 100)
})

// 计算属性：进度状态
const reviewProgressStatus = computed(() => {
  if (reviewProgressPercentage.value === 100) return 'success'
  return undefined
})

// 计算属性：是否有AI评分
const hasAIScores = computed(() => {
  return submissions.value.some(s => s.aiScore !== null)
})

// 获取状态类型
const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    pending: 'warning',
    processing: 'primary',
    completed: 'success',
    failed: 'danger'
  }
  return map[status] || 'info'
}

// 获取状态标签
const getStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    pending: '待批改',
    processing: '批改中',
    completed: '已完成',
    failed: '失败'
  }
  return map[status] || status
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

// 课程改变
const handleCourseChange = () => {
  // 加载该课程的作业列表
  fetchHomeworkList()
}

// 加载作业列表
const fetchHomeworkList = async () => {
  if (!selectForm.courseId) return

  try {
    // 模拟数据，实际应该调用作业API
    homeworkList.value = [
      {
        id: 1,
        title: '第一次编程作业',
        pendingCount: 15
      },
      {
        id: 2,
        title: '数据结构实验',
        pendingCount: 8
      }
    ]
  } catch (error) {
    console.error('加载作业列表失败:', error)
  }
}

// 作业改变
const handleHomeworkChange = () => {
  const homework = homeworkList.value.find(h => h.id === selectForm.homeworkId)
  if (homework) {
    currentHomework.value = {
      ...homework,
      deadline: '2025-10-17 23:59',
      maxScore: 100
    }
  }
}

// 加载待批改作业
const handleLoadSubmissions = async () => {
  if (!selectForm.homeworkId) {
    ElMessage.warning('请先选择作业')
    return
  }

  loading.value = true
  try {
    // 模拟数据，实际应该调用API
    submissions.value = [
      {
        id: 1,
        studentId: 101,
        studentNo: '2021001',
        studentName: '张三',
        className: '计科2101',
        submitTime: '2025-10-14 20:30',
        content: '作业内容...',
        status: 'pending',
        aiScore: null,
        aiFeedback: null,
        reviewing: false
      },
      {
        id: 2,
        studentId: 102,
        studentNo: '2021002',
        studentName: '李四',
        className: '计科2101',
        submitTime: '2025-10-14 21:15',
        content: '作业内容...',
        status: 'pending',
        aiScore: null,
        aiFeedback: null,
        reviewing: false
      },
      {
        id: 3,
        studentId: 103,
        studentNo: '2021003',
        studentName: '王五',
        className: '计科2101',
        submitTime: '2025-10-15 10:30',
        content: '作业内容...',
        status: 'pending',
        aiScore: null,
        aiFeedback: null,
        reviewing: false
      }
    ]

    reviewProgress.total = submissions.value.length
    reviewProgress.completed = 0

    addLog('info', `成功加载${submissions.value.length}份待批改作业`)
  } catch (error) {
    ElMessage.error('加载失败')
    addLog('error', '加载作业失败')
  } finally {
    loading.value = false
  }
}

// 开始批量AI批改
const handleStartBatchReview = async () => {
  if (!aiSettings.rubric) {
    await ElMessageBox.confirm(
      '未设置评分标准，AI将使用默认标准进行批改，是否继续？',
      '提示',
      {
        confirmButtonText: '继续',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  }

  batchReviewing.value = true
  addLog('info', `开始批量AI批改，使用模型：${aiSettings.model}`)

  // 批量处理每个作业
  for (const submission of submissions.value) {
    if (!batchReviewing.value) break // 检查是否暂停

    if (aiSettings.skipReviewed && submission.aiScore !== null) {
      continue // 跳过已批改的
    }

    await reviewSubmissionWithAI(submission)

    // 自动处理下一个的延迟
    if (aiSettings.autoNext) {
      await new Promise(resolve => setTimeout(resolve, 1000)) // 1秒延迟
    }
  }

  batchReviewing.value = false
  addLog('success', '批量AI批改完成')
  ElMessage.success('批量AI批改完成')
}

// 使用AI批改单个作业
const reviewSubmissionWithAI = async (submission: any) => {
  submission.status = 'processing'
  submission.reviewing = true
  addLog('info', `正在批改 ${submission.studentName} 的作业...`)

  try {
    const response = await aiApi.gradeHomework({
      courseId: selectForm.courseId!,
      studentId: submission.studentId,
      homeworkContent: submission.content,
      rubric: aiSettings.rubric || '内容完整性、代码规范、创新性'
    })

    submission.aiScore = response.score
    submission.aiFeedback = response.feedback
    submission.status = 'completed'
    reviewProgress.completed++

    addLog('success', `${submission.studentName} 的作业批改完成，得分：${response.score}`)

    // 实时保存进度
    if (aiSettings.saveProgress) {
      // 调用保存API
    }
  } catch (error) {
    submission.status = 'failed'
    addLog('error', `${submission.studentName} 的作业批改失败`)
  } finally {
    submission.reviewing = false
  }
}

// 暂停批改
const handleStopReview = () => {
  batchReviewing.value = false
  addLog('warning', '批改已暂停')
}

// 单独AI批改
const handleReviewSingle = async (row: any) => {
  await reviewSubmissionWithAI(row)
}

// 调整评分
const handleAdjustScore = (row: any) => {
  adjustForm.submissionId = row.id
  adjustForm.studentName = row.studentName
  adjustForm.score = row.aiScore
  adjustForm.feedback = row.aiFeedback
  adjustForm.reason = ''
  adjustDialog.value = true
}

// 提交调整
const submitAdjust = () => {
  const submission = submissions.value.find(s => s.id === adjustForm.submissionId)
  if (submission) {
    submission.aiScore = adjustForm.score
    submission.aiFeedback = adjustForm.feedback
    addLog('info', `已调整 ${adjustForm.studentName} 的评分：${adjustForm.score}分`)
  }
  adjustDialog.value = false
}

// 确认单个评分
const handleConfirm = async (row: any) => {
  try {
    // 调用确认API
    ElMessage.success('评分已确认')
    row.confirmed = true
  } catch (error) {
    ElMessage.error('确认失败')
  }
}

// 全选
const handleSelectAll = () => {
  // 实现全选逻辑
}

// 确认所有AI评分
const handleConfirmAll = async () => {
  await ElMessageBox.confirm(
    '确定要确认所有AI评分吗？确认后将无法修改。',
    '批量确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )

  try {
    // 调用批量确认API
    ElMessage.success('所有评分已确认')
    addLog('success', '批量确认评分完成')
  } catch (error) {
    ElMessage.error('批量确认失败')
  }
}

// 导出结果
const handleExportResults = () => {
  ElMessage.info('正在导出批改结果...')
  // 实现导出逻辑
}

// 添加日志
const addLog = (type: string, content: string) => {
  const now = new Date()
  const time = `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}:${now.getSeconds().toString().padStart(2, '0')}`

  aiLogs.value.unshift({
    type,
    time,
    content
  })

  // 限制日志数量
  if (aiLogs.value.length > 50) {
    aiLogs.value = aiLogs.value.slice(0, 50)
  }
}

// 清空日志
const handleClearLogs = () => {
  aiLogs.value = []
}

// 初始化
onMounted(() => {
  fetchCourseList()
})
</script>

<style scoped lang="scss">
.ai-review-container {
  padding: 20px;

  .el-alert {
    margin-bottom: 20px;
  }

  .select-card {
    margin-bottom: 20px;

    .select-form {
      margin-bottom: 20px;
    }

    .homework-info {
      padding: 15px;
      background: #f5f7fa;
      border-radius: 4px;
    }
  }

  .settings-card {
    margin-bottom: 20px;
  }

  .review-list-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .ai-score {
      color: #409eff;
      font-weight: 600;
    }

    .pending {
      color: #c0c4cc;
    }

    .feedback-preview {
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 2;
      overflow: hidden;
      text-overflow: ellipsis;
      font-size: 13px;
      color: #606266;
    }

    .batch-actions {
      display: flex;
      gap: 10px;
      margin-top: 20px;
      padding-top: 20px;
      border-top: 1px solid #ebeef5;
    }
  }

  .log-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .log-container {
      max-height: 200px;
      overflow-y: auto;
      font-size: 13px;

      .log-item {
        padding: 8px 12px;
        margin-bottom: 5px;
        border-radius: 4px;
        display: flex;
        gap: 10px;

        &.info {
          background: #f0f9ff;
          color: #409eff;
        }

        &.success {
          background: #f0f9ff;
          color: #67c23a;
        }

        &.warning {
          background: #fdf6ec;
          color: #e6a23c;
        }

        &.error {
          background: #fef0f0;
          color: #f56c6c;
        }

        .log-time {
          font-weight: 600;
          min-width: 60px;
        }

        .log-content {
          flex: 1;
        }
      }
    }
  }

  .score-suffix {
    margin-left: 10px;
    color: #909399;
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .ai-review-container {
    padding: 10px;
  }
}
</style>
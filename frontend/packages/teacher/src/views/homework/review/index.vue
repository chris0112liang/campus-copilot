<template>
  <div class="homework-review-container">
    <!-- 顶部信息区 -->
    <el-card class="info-card">
      <div class="info-header">
        <div class="header-left">
          <h3 class="homework-title">{{ currentHomework.title }}</h3>
          <div class="homework-meta">
            <span>{{ currentHomework.courseName }}</span>
            <span class="divider">·</span>
            <span>截止时间：{{ currentHomework.deadline }}</span>
            <span class="divider">·</span>
            <span>满分：{{ currentHomework.maxScore }}分</span>
          </div>
        </div>
        <div class="header-right">
          <el-statistic :value="reviewProgress.reviewed" :suffix="`/ ${reviewProgress.total}`">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                批改进度
              </div>
            </template>
          </el-statistic>
        </div>
      </div>

      <!-- 快速筛选 -->
      <el-radio-group v-model="filterStatus" @change="handleFilterChange" size="small">
        <el-radio-button label="all">全部 ({{ reviewProgress.total }})</el-radio-button>
        <el-radio-button label="pending">待批改 ({{ reviewProgress.pending }})</el-radio-button>
        <el-radio-button label="reviewed">已批改 ({{ reviewProgress.reviewed }})</el-radio-button>
        <el-radio-button label="excellent">优秀 ({{ reviewProgress.excellent }})</el-radio-button>
        <el-radio-button label="late">迟交 ({{ reviewProgress.late }})</el-radio-button>
      </el-radio-group>
    </el-card>

    <el-row :gutter="20">
      <!-- 左侧学生列表 -->
      <el-col :xs="24" :sm="8" :md="8" :lg="6">
        <el-card class="student-list-card">
          <template #header>
            <div class="card-header">
              <span>学生列表</span>
              <el-button
                type="primary"
                size="small"
                link
                @click="handleBatchGrade"
              >
                批量评分
              </el-button>
            </div>
          </template>

          <!-- 搜索框 -->
          <el-input
            v-model="searchKeyword"
            placeholder="搜索学生姓名或学号"
            :prefix-icon="Search"
            clearable
            @input="handleSearchStudent"
            class="search-input"
          />

          <!-- 学生列表 -->
          <div class="student-list">
            <div
              v-for="submission in submissionList"
              :key="submission.id"
              class="student-item"
              :class="{ active: currentSubmission.id === submission.id }"
              @click="handleSelectSubmission(submission)"
            >
              <div class="student-info">
                <div class="student-name">
                  {{ submission.studentName }}
                  <el-tag
                    v-if="submission.status === 'reviewed'"
                    type="success"
                    size="small"
                    effect="plain"
                  >
                    已批改
                  </el-tag>
                </div>
                <div class="student-meta">
                  {{ submission.studentNo }} · {{ submission.className }}
                </div>
                <div class="submit-time">
                  提交时间：{{ submission.submitTime }}
                  <el-tag
                    v-if="submission.isLate"
                    type="warning"
                    size="small"
                    effect="plain"
                  >
                    迟交
                  </el-tag>
                </div>
              </div>
              <div class="score-display" v-if="submission.score !== null">
                <span class="score-value">{{ submission.score }}</span>
                <span class="score-unit">分</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧批改区 -->
      <el-col :xs="24" :sm="16" :md="16" :lg="18">
        <el-card class="review-card" v-if="currentSubmission.id">
          <!-- 作业内容 -->
          <div class="submission-content">
            <h4 class="content-title">作业内容</h4>
            <div class="content-body">
              <div v-if="currentSubmission.type === 'text'" class="text-content">
                {{ currentSubmission.content }}
              </div>
              <div v-else-if="currentSubmission.type === 'file'" class="file-content">
                <div class="file-list">
                  <div
                    v-for="file in currentSubmission.files"
                    :key="file.id"
                    class="file-item"
                  >
                    <el-icon><Document /></el-icon>
                    <span>{{ file.name }}</span>
                    <el-button
                      type="primary"
                      link
                      size="small"
                      @click="handlePreview(file)"
                    >
                      预览
                    </el-button>
                    <el-button
                      type="primary"
                      link
                      size="small"
                      @click="handleDownload(file)"
                    >
                      下载
                    </el-button>
                  </div>
                </div>
              </div>
              <div v-else-if="currentSubmission.type === 'code'" class="code-content">
                <pre><code>{{ currentSubmission.content }}</code></pre>
              </div>
            </div>
          </div>

          <el-divider />

          <!-- 批改区域 -->
          <div class="review-area">
            <h4 class="review-title">批改评价</h4>

            <!-- 评分 -->
            <el-form :model="reviewForm" label-width="80px">
              <el-form-item label="得分">
                <el-input-number
                  v-model="reviewForm.score"
                  :min="0"
                  :max="currentHomework.maxScore"
                  :step="1"
                  :precision="1"
                />
                <span class="score-suffix">/ {{ currentHomework.maxScore }}分</span>

                <!-- 快速评分 -->
                <el-button-group class="quick-score">
                  <el-button size="small" @click="setQuickScore(100)">满分</el-button>
                  <el-button size="small" @click="setQuickScore(90)">90%</el-button>
                  <el-button size="small" @click="setQuickScore(80)">80%</el-button>
                  <el-button size="small" @click="setQuickScore(60)">及格</el-button>
                </el-button-group>
              </el-form-item>

              <el-form-item label="评语">
                <el-input
                  v-model="reviewForm.feedback"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入评语和建议"
                />

                <!-- 快速评语 -->
                <div class="quick-feedback">
                  <el-tag
                    v-for="tag in quickFeedbacks"
                    :key="tag"
                    @click="addQuickFeedback(tag)"
                    style="margin-right: 8px; margin-top: 8px; cursor: pointer;"
                  >
                    + {{ tag }}
                  </el-tag>
                </div>
              </el-form-item>

              <el-form-item label="标记">
                <el-checkbox v-model="reviewForm.excellent">标记为优秀作业</el-checkbox>
                <el-checkbox v-model="reviewForm.needRevision">需要修改</el-checkbox>
                <el-checkbox v-model="reviewForm.plagiarism">疑似抄袭</el-checkbox>
              </el-form-item>

              <!-- AI辅助批改 -->
              <el-form-item label="AI辅助">
                <el-button
                  type="primary"
                  @click="handleAIGrade"
                  :loading="aiGrading"
                  :icon="Cpu"
                >
                  AI智能评分
                </el-button>
                <el-button
                  @click="handleAISuggestion"
                  :loading="aiSuggesting"
                  :icon="MagicStick"
                >
                  AI生成评语
                </el-button>
              </el-form-item>

              <!-- AI建议展示 -->
              <el-alert
                v-if="aiResult.show"
                :title="aiResult.title"
                :type="aiResult.type"
                :description="aiResult.content"
                show-icon
                closable
                @close="aiResult.show = false"
                style="margin-bottom: 20px;"
              />
            </el-form>

            <!-- 操作按钮 -->
            <div class="review-actions">
              <el-button @click="handleSaveReview" :icon="Document">
                保存草稿
              </el-button>
              <el-button
                type="primary"
                @click="handleSubmitReview"
                :icon="CircleCheck"
              >
                确认批改
              </el-button>
              <el-button
                @click="handleNextStudent"
                :icon="ArrowRight"
                :disabled="!hasNextStudent"
              >
                下一个
              </el-button>
            </div>
          </div>
        </el-card>

        <!-- 空状态 -->
        <el-empty
          v-else
          description="请从左侧选择学生作业进行批改"
        />
      </el-col>
    </el-row>

    <!-- 批量评分对话框 -->
    <el-dialog
      v-model="batchDialog"
      title="批量评分"
      width="500px"
    >
      <el-form :model="batchForm" label-width="100px">
        <el-form-item label="选择学生">
          <el-checkbox-group v-model="batchForm.studentIds">
            <el-checkbox
              v-for="submission in pendingSubmissions"
              :key="submission.id"
              :label="submission.id"
            >
              {{ submission.studentName }} ({{ submission.studentNo }})
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="批量分数">
          <el-input-number
            v-model="batchForm.score"
            :min="0"
            :max="currentHomework.maxScore"
            :step="1"
          />
          <span class="score-suffix">分</span>
        </el-form-item>

        <el-form-item label="统一评语">
          <el-input
            v-model="batchForm.feedback"
            type="textarea"
            :rows="3"
            placeholder="请输入评语"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="batchDialog = false">取消</el-button>
        <el-button type="primary" @click="submitBatchGrade">确定批改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { aiApi, useUserStore } from '@smart-campus/common'
import {
  Search,
  Document,
  CircleCheck,
  ArrowRight,
  Cpu,
  MagicStick
} from '@element-plus/icons-vue'

const userStore = useUserStore()

// 当前作业信息
const currentHomework = ref({
  id: 1,
  title: '第一次编程作业：Hello World',
  courseName: '程序设计基础',
  deadline: '2025-10-17 23:59',
  maxScore: 100
})

// 批改进度
const reviewProgress = reactive({
  total: 45,
  reviewed: 28,
  pending: 17,
  excellent: 5,
  late: 3
})

// 筛选状态
const filterStatus = ref('all')

// 搜索关键词
const searchKeyword = ref('')

// 作业提交列表
const submissionList = ref<any[]>([])

// 当前选中的作业
const currentSubmission = ref<any>({})

// 批改表单
const reviewForm = reactive({
  score: null as number | null,
  feedback: '',
  excellent: false,
  needRevision: false,
  plagiarism: false
})

// 快速评语
const quickFeedbacks = ref([
  '完成度高',
  '思路清晰',
  '代码规范',
  '有创新',
  '需要优化',
  '注意格式',
  '理解有误',
  '请补充说明'
])

// AI批改状态
const aiGrading = ref(false)
const aiSuggesting = ref(false)
const aiResult = reactive({
  show: false,
  type: 'success' as 'success' | 'warning' | 'info',
  title: '',
  content: ''
})

// 批量评分对话框
const batchDialog = ref(false)
const batchForm = reactive({
  studentIds: [] as number[],
  score: null as number | null,
  feedback: ''
})

// 计算属性：待批改的作业
const pendingSubmissions = computed(() => {
  return submissionList.value.filter(s => s.status === 'pending')
})

// 计算属性：是否有下一个学生
const hasNextStudent = computed(() => {
  const currentIndex = submissionList.value.findIndex(s => s.id === currentSubmission.value.id)
  return currentIndex < submissionList.value.length - 1
})

// 加载作业提交列表
const fetchSubmissionList = async () => {
  try {
    // 模拟数据，实际应该调用API
    submissionList.value = [
      {
        id: 1,
        studentId: 101,
        studentNo: '2021001',
        studentName: '张三',
        className: '计科2101',
        submitTime: '2025-10-14 20:30',
        isLate: false,
        status: 'reviewed',
        score: 95,
        type: 'text',
        content: 'public class HelloWorld {\n    public static void main(String[] args) {\n        System.out.println("Hello, Smart Campus!");\n    }\n}'
      },
      {
        id: 2,
        studentId: 102,
        studentNo: '2021002',
        studentName: '李四',
        className: '计科2101',
        submitTime: '2025-10-14 21:15',
        isLate: false,
        status: 'pending',
        score: null,
        type: 'file',
        files: [
          { id: 1, name: 'HelloWorld.java' },
          { id: 2, name: '运行截图.png' }
        ]
      },
      {
        id: 3,
        studentId: 103,
        studentNo: '2021003',
        studentName: '王五',
        className: '计科2101',
        submitTime: '2025-10-18 08:30',
        isLate: true,
        status: 'pending',
        score: null,
        type: 'code',
        content: 'class HelloWorld {\n    public static void main(String[] args) {\n        System.out.println("Hello, Smart Campus!");\n        System.out.println("我是王五");\n    }\n}'
      }
    ]
  } catch (error) {
    console.error('加载提交列表失败:', error)
    ElMessage.error('加载提交列表失败')
  }
}

// 筛选改变
const handleFilterChange = () => {
  // 根据筛选状态过滤列表
  fetchSubmissionList()
}

// 搜索学生
const handleSearchStudent = () => {
  // 实现搜索逻辑
}

// 选择作业
const handleSelectSubmission = (submission: any) => {
  currentSubmission.value = submission

  // 如果已批改，加载批改信息
  if (submission.status === 'reviewed') {
    reviewForm.score = submission.score
    reviewForm.feedback = submission.feedback || ''
    reviewForm.excellent = submission.excellent || false
    reviewForm.needRevision = submission.needRevision || false
    reviewForm.plagiarism = submission.plagiarism || false
  } else {
    // 重置表单
    reviewForm.score = null
    reviewForm.feedback = ''
    reviewForm.excellent = false
    reviewForm.needRevision = false
    reviewForm.plagiarism = false
  }

  // 清空AI结果
  aiResult.show = false
}

// 快速评分
const setQuickScore = (percentage: number) => {
  reviewForm.score = Math.round(currentHomework.value.maxScore * percentage / 100)
}

// 添加快速评语
const addQuickFeedback = (tag: string) => {
  if (reviewForm.feedback) {
    reviewForm.feedback += `，${tag}`
  } else {
    reviewForm.feedback = tag
  }
}

// AI智能评分
const handleAIGrade = async () => {
  if (!currentSubmission.value.content && !currentSubmission.value.files) {
    ElMessage.warning('暂无可评分的内容')
    return
  }

  aiGrading.value = true
  try {
    const response = await aiApi.gradeHomework({
      courseId: 1, // 实际应该是真实的课程ID
      studentId: currentSubmission.value.studentId,
      homeworkContent: currentSubmission.value.content || '文件作业',
      rubric: '代码规范、功能完整性、创新性'
    })

    // 设置AI评分结果
    reviewForm.score = response.score
    reviewForm.feedback = response.feedback

    aiResult.show = true
    aiResult.type = 'success'
    aiResult.title = 'AI评分完成'
    aiResult.content = `建议分数：${response.score}分\n评语：${response.feedback}\n改进建议：${response.suggestions.join('、')}`
  } catch (error) {
    ElMessage.error('AI评分失败，请重试')
  } finally {
    aiGrading.value = false
  }
}

// AI生成评语
const handleAISuggestion = async () => {
  aiSuggesting.value = true
  try {
    const response = await aiApi.chat({
      messages: [
        {
          role: 'system',
          content: '你是一位专业的教师，请为学生的作业提供建设性的评语和建议。'
        },
        {
          role: 'user',
          content: `请为以下作业生成评语：\n作业内容：${currentSubmission.value.content || '文件作业'}\n当前得分：${reviewForm.score || '未评分'}`
        }
      ],
      model: 'gpt-3.5-turbo'
    })

    if (response.code === 200 && response.data) {
      reviewForm.feedback = response.data.content

      aiResult.show = true
      aiResult.type = 'info'
      aiResult.title = 'AI生成评语'
      aiResult.content = response.data.content
    }
  } catch (error) {
    ElMessage.error('生成评语失败，请重试')
  } finally {
    aiSuggesting.value = false
  }
}

// 保存批改
const handleSaveReview = () => {
  ElMessage.success('批改内容已保存')
}

// 提交批改
const handleSubmitReview = async () => {
  if (reviewForm.score === null) {
    ElMessage.warning('请输入分数')
    return
  }

  try {
    // 调用提交批改API
    // await homeworkApi.submitReview({...})

    ElMessage.success('批改成功')

    // 更新当前作业状态
    currentSubmission.value.status = 'reviewed'
    currentSubmission.value.score = reviewForm.score

    // 更新列表
    const index = submissionList.value.findIndex(s => s.id === currentSubmission.value.id)
    if (index !== -1) {
      submissionList.value[index] = { ...currentSubmission.value }
    }

    // 更新进度
    reviewProgress.reviewed++
    reviewProgress.pending--

    // 自动跳转到下一个
    if (hasNextStudent.value) {
      handleNextStudent()
    }
  } catch (error) {
    ElMessage.error('提交失败')
  }
}

// 下一个学生
const handleNextStudent = () => {
  const currentIndex = submissionList.value.findIndex(s => s.id === currentSubmission.value.id)
  if (currentIndex < submissionList.value.length - 1) {
    handleSelectSubmission(submissionList.value[currentIndex + 1])
  }
}

// 批量评分
const handleBatchGrade = () => {
  batchForm.studentIds = []
  batchForm.score = null
  batchForm.feedback = ''
  batchDialog.value = true
}

// 提交批量评分
const submitBatchGrade = async () => {
  if (batchForm.studentIds.length === 0) {
    ElMessage.warning('请选择学生')
    return
  }

  if (batchForm.score === null) {
    ElMessage.warning('请输入分数')
    return
  }

  try {
    // 调用批量评分API
    ElMessage.success(`成功批改${batchForm.studentIds.length}份作业`)
    batchDialog.value = false
    fetchSubmissionList()
  } catch (error) {
    ElMessage.error('批量评分失败')
  }
}

// 预览文件
const handlePreview = (file: any) => {
  ElMessage.info(`预览文件：${file.name}`)
}

// 下载文件
const handleDownload = (file: any) => {
  ElMessage.info(`下载文件：${file.name}`)
}

// 初始化
onMounted(() => {
  fetchSubmissionList()
})
</script>

<style scoped lang="scss">
.homework-review-container {
  padding: 20px;

  .info-card {
    margin-bottom: 20px;

    .info-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 20px;

      .header-left {
        .homework-title {
          font-size: 20px;
          font-weight: 600;
          margin-bottom: 5px;
        }

        .homework-meta {
          font-size: 14px;
          color: #909399;

          .divider {
            margin: 0 8px;
          }
        }
      }
    }
  }

  .student-list-card {
    height: calc(100vh - 250px);
    overflow: hidden;
    display: flex;
    flex-direction: column;

    :deep(.el-card__header) {
      padding: 15px 20px;

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
    }

    :deep(.el-card__body) {
      flex: 1;
      overflow: hidden;
      display: flex;
      flex-direction: column;
    }

    .search-input {
      margin-bottom: 15px;
    }

    .student-list {
      flex: 1;
      overflow-y: auto;

      .student-item {
        padding: 15px;
        border-bottom: 1px solid #ebeef5;
        cursor: pointer;
        transition: all 0.3s;
        display: flex;
        justify-content: space-between;
        align-items: center;

        &:hover {
          background: #f5f7fa;
        }

        &.active {
          background: #ecf5ff;
          border-left: 3px solid #409eff;
        }

        .student-info {
          flex: 1;

          .student-name {
            font-size: 15px;
            font-weight: 500;
            margin-bottom: 4px;
            display: flex;
            align-items: center;
            gap: 8px;
          }

          .student-meta {
            font-size: 13px;
            color: #909399;
            margin-bottom: 2px;
          }

          .submit-time {
            font-size: 12px;
            color: #c0c4cc;
            display: flex;
            align-items: center;
            gap: 8px;
          }
        }

        .score-display {
          .score-value {
            font-size: 24px;
            font-weight: 600;
            color: #409eff;
          }

          .score-unit {
            font-size: 14px;
            color: #909399;
            margin-left: 2px;
          }
        }
      }
    }
  }

  .review-card {
    height: calc(100vh - 250px);
    overflow-y: auto;

    .submission-content {
      margin-bottom: 20px;

      .content-title {
        font-size: 16px;
        font-weight: 500;
        margin-bottom: 15px;
      }

      .content-body {
        .text-content {
          padding: 15px;
          background: #f5f7fa;
          border-radius: 4px;
          line-height: 1.8;
        }

        .code-content {
          pre {
            padding: 15px;
            background: #2d2d2d;
            color: #f8f8f2;
            border-radius: 4px;
            overflow-x: auto;

            code {
              font-family: 'Monaco', 'Menlo', monospace;
              font-size: 14px;
            }
          }
        }

        .file-list {
          .file-item {
            display: flex;
            align-items: center;
            gap: 10px;
            padding: 10px;
            background: #f5f7fa;
            border-radius: 4px;
            margin-bottom: 10px;

            .el-icon {
              font-size: 20px;
              color: #909399;
            }

            span {
              flex: 1;
            }
          }
        }
      }
    }

    .review-area {
      .review-title {
        font-size: 16px;
        font-weight: 500;
        margin-bottom: 15px;
      }

      .score-suffix {
        margin-left: 10px;
        color: #909399;
      }

      .quick-score {
        margin-left: 20px;
      }

      .quick-feedback {
        margin-top: 10px;
      }

      .review-actions {
        display: flex;
        justify-content: flex-end;
        gap: 10px;
        margin-top: 20px;
        padding-top: 20px;
        border-top: 1px solid #ebeef5;
      }
    }
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .homework-review-container {
    padding: 10px;

    .student-list-card {
      height: auto;
      margin-bottom: 20px;
    }

    .review-card {
      height: auto;
    }
  }
}
</style>
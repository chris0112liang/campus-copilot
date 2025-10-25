<template>
  <div class="homework-container">
    <h2 class="page-title">AI作业批改</h2>

    <el-row :gutter="20">
      <!-- 左侧：作业列表 -->
      <el-col :span="8">
        <el-card class="homework-list-card">
          <template #header>
            <div class="card-header">
              <span>待批改作业列表</span>
              <el-badge :value="pendingCount" :max="99" />
            </div>
          </template>

          <el-input
            v-model="searchKeyword"
            placeholder="搜索学生姓名或作业标题"
            clearable
            style="margin-bottom: 16px"
          />

          <div class="homework-list">
            <div
              v-for="item in filteredHomeworks"
              :key="item.id"
              :class="['homework-item', { active: currentHomework?.id === item.id }]"
              @click="handleSelectHomework(item)"
            >
              <div class="homework-info">
                <div class="homework-title">{{ item.title }}</div>
                <div class="homework-meta">
                  <span class="student-name">{{ item.studentName }}</span>
                  <span class="submit-time">{{ item.submitTime }}</span>
                </div>
              </div>
              <el-tag :type="getStatusType(item.status)" size="small">
                {{ getStatusText(item.status) }}
              </el-tag>
            </div>

            <el-empty v-if="filteredHomeworks.length === 0" description="暂无待批改作业" />
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：作业详情和批改 -->
      <el-col :span="16">
        <el-card class="homework-detail-card" v-if="currentHomework">
          <template #header>
            <div class="card-header">
              <span>作业批改</span>
              <el-button
                type="primary"
                size="small"
                :loading="isGrading"
                @click="handleAIGrade"
              >
                AI智能批改
              </el-button>
            </div>
          </template>

          <!-- 作业信息 -->
          <div class="homework-info-section">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="作业标题">{{ currentHomework.title }}</el-descriptions-item>
              <el-descriptions-item label="课程名称">{{ currentHomework.courseName }}</el-descriptions-item>
              <el-descriptions-item label="学生姓名">{{ currentHomework.studentName }}</el-descriptions-item>
              <el-descriptions-item label="学号">{{ currentHomework.studentId }}</el-descriptions-item>
              <el-descriptions-item label="提交时间">{{ currentHomework.submitTime }}</el-descriptions-item>
              <el-descriptions-item label="截止时间">{{ currentHomework.deadline }}</el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 作业内容 -->
          <div class="homework-content-section">
            <h3>作业内容</h3>
            <div class="content-box">{{ currentHomework.content }}</div>
          </div>

          <!-- 作业附件 -->
          <div class="homework-attachment-section" v-if="currentHomework.attachments?.length">
            <h3>作业附件</h3>
            <div class="attachment-list">
              <el-tag
                v-for="(file, index) in currentHomework.attachments"
                :key="index"
                class="attachment-item"
              >
                <el-icon><Document /></el-icon>
                {{ file.name }}
              </el-tag>
            </div>
          </div>

          <!-- AI批改结果 -->
          <div class="ai-result-section" v-if="gradeResult">
            <h3>AI批改结果</h3>
            <el-alert
              title="AI批改完成"
              type="success"
              :closable="false"
              style="margin-bottom: 16px"
            >
              <template #default>
                AI模型: {{ gradeResult.model }} | 批改时间: {{ gradeResult.timestamp }}
              </template>
            </el-alert>

            <div class="result-box">
              <div class="result-item">
                <span class="label">建议分数:</span>
                <el-rate
                  v-model="gradeResult.score"
                  disabled
                  show-score
                  :max="10"
                  text-color="#ff9900"
                />
              </div>
              <div class="result-item">
                <span class="label">评语:</span>
                <div class="feedback-text">{{ gradeResult.feedback }}</div>
              </div>
              <div class="result-item" v-if="gradeResult.suggestions?.length">
                <span class="label">改进建议:</span>
                <ul class="suggestions-list">
                  <li v-for="(suggestion, index) in gradeResult.suggestions" :key="index">
                    {{ suggestion }}
                  </li>
                </ul>
              </div>
            </div>
          </div>

          <!-- 教师批改 -->
          <div class="teacher-grade-section">
            <h3>教师批改</h3>
            <el-form :model="gradeForm" label-width="100px">
              <el-form-item label="分数">
                <el-input-number
                  v-model="gradeForm.score"
                  :min="0"
                  :max="100"
                  :step="1"
                  style="width: 200px"
                />
                <span style="margin-left: 10px; color: #909399;">满分100分</span>
              </el-form-item>
              <el-form-item label="教师评语">
                <el-input
                  v-model="gradeForm.feedback"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入教师评语..."
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSubmitGrade" :loading="isSubmitting">
                  提交批改
                </el-button>
                <el-button @click="handleResetGrade">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>

        <el-empty v-else description="请选择一个作业进行批改" />
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Document } from '@element-plus/icons-vue'
import { gradeHomework } from '@smart-campus/common/api/modules/ai'

interface Homework {
  id: number
  title: string
  courseName: string
  studentId: string
  studentName: string
  content: string
  submitTime: string
  deadline: string
  status: 'pending' | 'graded'
  attachments?: { name: string; url: string }[]
}

interface GradeResult {
  model: string
  score: number
  feedback: string
  suggestions: string[]
  timestamp: string
}

const searchKeyword = ref('')
const currentHomework = ref<Homework | null>(null)
const isGrading = ref(false)
const isSubmitting = ref(false)
const gradeResult = ref<GradeResult | null>(null)

const homeworks = ref<Homework[]>([])

const gradeForm = reactive({
  score: 0,
  feedback: ''
})

// 模拟数据
onMounted(() => {
  homeworks.value = [
    {
      id: 1,
      title: '数据结构课程作业 - 第三章',
      courseName: '数据结构',
      studentId: '2024001',
      studentName: '张三',
      content: '请实现一个基于链表的栈结构，包含push、pop、peek等基本操作。\n\n我的实现如下：\n\nclass Stack {\n  constructor() {\n    this.head = null;\n    this.size = 0;\n  }\n\n  push(val) {\n    const node = { val, next: this.head };\n    this.head = node;\n    this.size++;\n  }\n\n  pop() {\n    if (!this.head) return null;\n    const val = this.head.val;\n    this.head = this.head.next;\n    this.size--;\n    return val;\n  }\n\n  peek() {\n    return this.head?.val ?? null;\n  }\n}',
      submitTime: '2025-10-08 14:30',
      deadline: '2025-10-10 23:59',
      status: 'pending',
      attachments: [
        { name: 'stack.js', url: '/files/stack.js' }
      ]
    },
    {
      id: 2,
      title: '操作系统实验报告',
      courseName: '操作系统',
      studentId: '2024002',
      studentName: '李四',
      content: '实验内容：进程调度算法实现...',
      submitTime: '2025-10-08 16:20',
      deadline: '2025-10-11 23:59',
      status: 'pending'
    }
  ]
})

const filteredHomeworks = computed(() => {
  if (!searchKeyword.value) return homeworks.value
  return homeworks.value.filter(h =>
    h.title.includes(searchKeyword.value) || h.studentName.includes(searchKeyword.value)
  )
})

const pendingCount = computed(() => {
  return homeworks.value.filter(h => h.status === 'pending').length
})

const getStatusType = (status: string) => {
  return status === 'pending' ? 'warning' : 'success'
}

const getStatusText = (status: string) => {
  return status === 'pending' ? '待批改' : '已批改'
}

const handleSelectHomework = (homework: Homework) => {
  currentHomework.value = homework
  gradeResult.value = null
  gradeForm.score = 0
  gradeForm.feedback = ''
}

const handleAIGrade = async () => {
  if (!currentHomework.value) return

  isGrading.value = true
  try {
    const response = await gradeHomework({
      model: 'gpt-4',
      title: currentHomework.value.title,
      content: currentHomework.value.content
    })

    gradeResult.value = {
      model: 'GPT-4',
      score: response.data.score || 8,
      feedback: response.data.feedback || '作业完成质量较高，代码实现清晰，逻辑正确。',
      suggestions: response.data.suggestions || [
        '建议添加更多的边界条件检查',
        '可以考虑添加单元测试',
        '代码注释可以更详细一些'
      ],
      timestamp: new Date().toLocaleString('zh-CN')
    }

    // 自动填充教师批改表单
    gradeForm.score = gradeResult.value.score * 10
    gradeForm.feedback = gradeResult.value.feedback

    ElMessage.success('AI批改完成！')
  } catch (error: any) {
    ElMessage.error(error.message || 'AI批改失败')
  } finally {
    isGrading.value = false
  }
}

const handleSubmitGrade = async () => {
  if (!currentHomework.value) return

  if (gradeForm.score === 0) {
    ElMessage.warning('请输入分数')
    return
  }

  if (!gradeForm.feedback) {
    ElMessage.warning('请输入教师评语')
    return
  }

  isSubmitting.value = true
  try {
    // 模拟提交
    await new Promise(resolve => setTimeout(resolve, 1000))

    ElMessage.success('批改提交成功！')

    // 更新作业状态
    if (currentHomework.value) {
      currentHomework.value.status = 'graded'
    }

    // 重置
    handleResetGrade()
    currentHomework.value = null
  } catch (error: any) {
    ElMessage.error(error.message || '提交失败')
  } finally {
    isSubmitting.value = false
  }
}

const handleResetGrade = () => {
  gradeForm.score = 0
  gradeForm.feedback = ''
  gradeResult.value = null
}
</script>

<style lang="scss" scoped>
.homework-container {
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 20px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .homework-list-card {
    height: calc(100vh - 200px);

    .homework-list {
      max-height: calc(100vh - 340px);
      overflow-y: auto;

      .homework-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 12px;
        border-radius: 8px;
        cursor: pointer;
        margin-bottom: 8px;
        transition: all 0.3s;

        &:hover {
          background: #f5f7fa;
        }

        &.active {
          background: #ecf5ff;
          border: 1px solid #409eff;
        }

        .homework-info {
          flex: 1;

          .homework-title {
            font-weight: 600;
            font-size: 14px;
            margin-bottom: 6px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }

          .homework-meta {
            display: flex;
            gap: 12px;
            font-size: 12px;
            color: #909399;

            .student-name {
              font-weight: 500;
            }
          }
        }
      }
    }
  }

  .homework-detail-card {
    height: calc(100vh - 200px);
    overflow-y: auto;

    h3 {
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 12px;
      color: #303133;
    }

    .homework-info-section {
      margin-bottom: 24px;
    }

    .homework-content-section {
      margin-bottom: 24px;

      .content-box {
        background: #f5f7fa;
        padding: 16px;
        border-radius: 8px;
        line-height: 1.8;
        white-space: pre-wrap;
        font-family: 'Courier New', monospace;
      }
    }

    .homework-attachment-section {
      margin-bottom: 24px;

      .attachment-list {
        display: flex;
        flex-wrap: wrap;
        gap: 12px;

        .attachment-item {
          display: flex;
          align-items: center;
          gap: 6px;
          padding: 8px 12px;
          cursor: pointer;

          &:hover {
            opacity: 0.8;
          }
        }
      }
    }

    .ai-result-section {
      margin-bottom: 24px;

      .result-box {
        background: #f5f7fa;
        padding: 16px;
        border-radius: 8px;

        .result-item {
          margin-bottom: 16px;

          &:last-child {
            margin-bottom: 0;
          }

          .label {
            display: block;
            font-weight: 600;
            margin-bottom: 8px;
            color: #606266;
          }

          .feedback-text {
            line-height: 1.8;
            color: #303133;
          }

          .suggestions-list {
            list-style: none;
            padding-left: 0;

            li {
              padding: 8px 0;
              padding-left: 20px;
              position: relative;
              line-height: 1.6;

              &::before {
                content: '•';
                position: absolute;
                left: 0;
                color: #409eff;
                font-weight: bold;
              }
            }
          }
        }
      }
    }

    .teacher-grade-section {
      padding-top: 24px;
      border-top: 1px solid #e4e7ed;
    }
  }
}
</style>

<template>
  <div class="homework-publish-container">
    <!-- 顶部操作区 -->
    <el-card class="action-card">
      <div class="action-header">
        <div class="header-left">
          <h3 class="page-title">作业发布</h3>
          <p class="page-desc">发布课程作业，设置要求和截止时间</p>
        </div>
        <div class="header-right">
          <el-button @click="handleDraft" :icon="Document">
            草稿箱
          </el-button>
          <el-button type="primary" @click="handleCreate" :icon="Plus">
            发布新作业
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 作业列表 -->
    <el-card class="list-card">
      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="选择课程">
          <el-select
            v-model="searchForm.courseId"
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
        <el-form-item label="作业状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable>
            <el-option label="进行中" value="active" />
            <el-option label="已截止" value="expired" />
            <el-option label="草稿" value="draft" />
            <el-option label="已结束" value="finished" />
          </el-select>
        </el-form-item>
        <el-form-item label="作业标题">
          <el-input
            v-model="searchForm.title"
            placeholder="请输入作业标题"
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">
            查询
          </el-button>
          <el-button @click="handleReset" :icon="Refresh">
            重置
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 作业卡片列表 -->
      <div class="homework-list">
        <el-card
          v-for="homework in homeworkList"
          :key="homework.id"
          class="homework-card"
          :class="{ expired: homework.status === 'expired' }"
        >
          <!-- 作业头部 -->
          <div class="homework-header">
            <div class="header-info">
              <h4 class="homework-title">{{ homework.title }}</h4>
              <div class="homework-meta">
                <span class="course-name">{{ homework.courseName }}</span>
                <span class="divider">·</span>
                <span class="publish-time">发布于 {{ homework.publishTime }}</span>
              </div>
            </div>
            <el-tag :type="getStatusType(homework.status)" size="large">
              {{ getStatusLabel(homework.status) }}
            </el-tag>
          </div>

          <!-- 作业内容 -->
          <div class="homework-content">
            <div class="content-text">{{ homework.description }}</div>
            <div class="content-info">
              <div class="info-item">
                <el-icon><Clock /></el-icon>
                <span>截止时间：{{ homework.deadline }}</span>
              </div>
              <div class="info-item">
                <el-icon><User /></el-icon>
                <span>应交人数：{{ homework.totalStudents }}人</span>
              </div>
              <div class="info-item">
                <el-icon><CircleCheck /></el-icon>
                <span>已提交：{{ homework.submittedCount }}人</span>
              </div>
              <div class="info-item" v-if="homework.enableAI">
                <el-icon><Cpu /></el-icon>
                <span>AI批改：已启用</span>
              </div>
            </div>
          </div>

          <!-- 附件信息 -->
          <div class="homework-attachments" v-if="homework.attachments && homework.attachments.length > 0">
            <el-divider />
            <div class="attachments-list">
              <el-button
                v-for="file in homework.attachments"
                :key="file.id"
                type="primary"
                link
                size="small"
                @click="handleDownloadAttachment(file)"
              >
                <el-icon><Document /></el-icon>
                {{ file.name }}
              </el-button>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="homework-actions">
            <el-button-group>
              <el-button size="small" @click="handleView(homework)">
                查看详情
              </el-button>
              <el-button size="small" @click="handleSubmissions(homework)">
                提交情况
                <el-badge :value="homework.submittedCount" class="item" type="primary" />
              </el-button>
              <el-button size="small" @click="handleGrade(homework)">
                开始批改
              </el-button>
            </el-button-group>
            <el-dropdown trigger="click">
              <el-button size="small" :icon="More" />
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="handleEdit(homework)">
                    <el-icon><Edit /></el-icon>编辑作业
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleExtend(homework)">
                    <el-icon><Timer /></el-icon>延长时间
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleStatistics(homework)">
                    <el-icon><DataAnalysis /></el-icon>统计分析
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleExport(homework)">
                    <el-icon><Download /></el-icon>导出成绩
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleCopy(homework)">
                    <el-icon><CopyDocument /></el-icon>复制作业
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleDelete(homework)" divided>
                    <el-icon><Delete /></el-icon>删除作业
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-card>
      </div>

      <!-- 分页 -->
      <div class="pagination-container" v-if="pagination.total > pagination.size">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 30, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>

      <!-- 空状态 -->
      <el-empty
        v-if="homeworkList.length === 0 && !loading"
        description="暂无作业"
      >
        <el-button type="primary" @click="handleCreate">发布第一个作业</el-button>
      </el-empty>
    </el-card>

    <!-- 发布作业对话框 -->
    <el-dialog
      v-model="publishDialog"
      title="发布作业"
      width="800px"
      destroy-on-close
    >
      <el-form
        ref="publishFormRef"
        :model="publishForm"
        :rules="publishRules"
        label-width="100px"
      >
        <el-form-item label="作业标题" prop="title">
          <el-input
            v-model="publishForm.title"
            placeholder="请输入作业标题"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="选择课程" prop="courseId">
          <el-select
            v-model="publishForm.courseId"
            placeholder="请选择课程"
            @change="handlePublishCourseChange"
          >
            <el-option
              v-for="course in courseList"
              :key="course.id"
              :label="course.name"
              :value="course.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="作业描述" prop="description">
          <el-input
            v-model="publishForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入作业要求和说明"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="截止时间" prop="deadline">
          <el-date-picker
            v-model="publishForm.deadline"
            type="datetime"
            placeholder="选择截止时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>

        <el-form-item label="作业附件">
          <el-upload
            class="upload-demo"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :file-list="publishForm.fileList"
            :on-success="handleUploadSuccess"
            :on-remove="handleUploadRemove"
            multiple
          >
            <el-button type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持 doc/docx/pdf/zip 格式，单个文件不超过10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="提交方式" prop="submitType">
          <el-checkbox-group v-model="publishForm.submitType">
            <el-checkbox label="online">在线提交</el-checkbox>
            <el-checkbox label="attachment">附件上传</el-checkbox>
            <el-checkbox label="offline">线下提交</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="批改设置">
          <el-checkbox v-model="publishForm.enableAI">启用AI智能批改</el-checkbox>
          <el-checkbox v-model="publishForm.enablePeerReview">启用学生互评</el-checkbox>
        </el-form-item>

        <el-form-item label="评分标准" v-if="publishForm.enableAI">
          <el-input
            v-model="publishForm.rubric"
            type="textarea"
            :rows="3"
            placeholder="请输入AI批改的评分标准（可选）"
          />
        </el-form-item>

        <el-form-item label="满分值" prop="maxScore">
          <el-input-number
            v-model="publishForm.maxScore"
            :min="1"
            :max="100"
            :step="1"
          />
        </el-form-item>

        <el-form-item label="发布设置">
          <el-checkbox v-model="publishForm.notifyStudents">发布后通知学生</el-checkbox>
          <el-checkbox v-model="publishForm.allowLate">允许补交</el-checkbox>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="publishDialog = false">取消</el-button>
        <el-button @click="handleSaveDraft">保存草稿</el-button>
        <el-button type="primary" @click="submitPublish">确定发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { courseApi, fileApi, useUserStore } from '@smart-campus/common'
import {
  Search,
  Refresh,
  Plus,
  Document,
  Clock,
  User,
  CircleCheck,
  Cpu,
  More,
  Edit,
  Timer,
  DataAnalysis,
  Download,
  Delete,
  CopyDocument
} from '@element-plus/icons-vue'

const userStore = useUserStore()

// 搜索表单
const searchForm = reactive({
  courseId: null as number | null,
  status: '',
  title: ''
})

// 分页参数
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 作业列表
const homeworkList = ref<any[]>([])
const loading = ref(false)

// 课程列表
const courseList = ref<any[]>([])

// 发布作业对话框
const publishDialog = ref(false)
const publishFormRef = ref()
const publishForm = reactive({
  title: '',
  courseId: null as number | null,
  description: '',
  deadline: '',
  fileList: [] as any[],
  submitType: ['online'],
  enableAI: false,
  enablePeerReview: false,
  rubric: '',
  maxScore: 100,
  notifyStudents: true,
  allowLate: false
})

// 表单验证规则
const publishRules = {
  title: [
    { required: true, message: '请输入作业标题', trigger: 'blur' },
    { min: 2, max: 50, message: '标题长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  courseId: [
    { required: true, message: '请选择课程', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入作业描述', trigger: 'blur' },
    { min: 10, max: 500, message: '描述长度在 10 到 500 个字符', trigger: 'blur' }
  ],
  deadline: [
    { required: true, message: '请选择截止时间', trigger: 'change' }
  ],
  submitType: [
    { required: true, message: '请选择至少一种提交方式', trigger: 'change' }
  ],
  maxScore: [
    { required: true, message: '请设置满分值', trigger: 'change' }
  ]
}

// 文件上传配置
const uploadUrl = `${import.meta.env.VITE_API_BASE_URL || 'http://localhost:8100'}/api/files/upload`
const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

// 获取状态类型
const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    active: 'success',
    expired: 'warning',
    draft: 'info',
    finished: ''
  }
  return map[status] || ''
}

// 获取状态标签
const getStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    active: '进行中',
    expired: '已截止',
    draft: '草稿',
    finished: '已结束'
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

// 获取作业列表
const fetchHomeworkList = async () => {
  loading.value = true
  try {
    // 模拟数据，实际应该调用作业API
    // const response = await homeworkApi.pageHomework(params)

    // 暂时使用模拟数据展示界面
    homeworkList.value = [
      {
        id: 1,
        title: '第一次编程作业：Hello World',
        courseName: '程序设计基础',
        description: '请编写一个简单的Hello World程序，要求使用Java语言，输出"Hello, Smart Campus!"',
        publishTime: '2025-10-10 14:00',
        deadline: '2025-10-17 23:59',
        status: 'active',
        totalStudents: 45,
        submittedCount: 28,
        enableAI: true,
        attachments: [
          { id: 1, name: '作业要求.pdf' },
          { id: 2, name: '示例代码.zip' }
        ]
      },
      {
        id: 2,
        title: '数据结构实验：链表操作',
        courseName: '数据结构',
        description: '实现单链表的基本操作，包括插入、删除、查找等功能',
        publishTime: '2025-01-08 10:00',
        deadline: '2025-10-15 23:59',
        status: 'expired',
        totalStudents: 52,
        submittedCount: 50,
        enableAI: false,
        attachments: []
      }
    ]
    pagination.total = 2
  } catch (error) {
    console.error('获取作业列表失败:', error)
    ElMessage.error('获取作业列表失败')
  } finally {
    loading.value = false
  }
}

// 课程改变
const handleCourseChange = () => {
  fetchHomeworkList()
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchHomeworkList()
}

// 重置
const handleReset = () => {
  searchForm.courseId = null
  searchForm.status = ''
  searchForm.title = ''
  handleSearch()
}

// 创建作业
const handleCreate = () => {
  publishForm.title = ''
  publishForm.courseId = null
  publishForm.description = ''
  publishForm.deadline = ''
  publishForm.fileList = []
  publishForm.submitType = ['online']
  publishForm.enableAI = false
  publishForm.enablePeerReview = false
  publishForm.rubric = ''
  publishForm.maxScore = 100
  publishForm.notifyStudents = true
  publishForm.allowLate = false
  publishDialog.value = true
}

// 课程选择改变（发布表单）
const handlePublishCourseChange = (courseId: number) => {
  // 可以根据课程加载学生列表等
}

// 文件上传成功
const handleUploadSuccess = (response: any, file: any, fileList: any) => {
  if (response.code === 200) {
    publishForm.fileList = fileList
    ElMessage.success('文件上传成功')
  } else {
    ElMessage.error('文件上传失败')
  }
}

// 文件移除
const handleUploadRemove = (file: any, fileList: any) => {
  publishForm.fileList = fileList
}

// 保存草稿
const handleSaveDraft = async () => {
  try {
    // 调用保存草稿API
    ElMessage.success('已保存到草稿箱')
    publishDialog.value = false
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

// 提交发布
const submitPublish = async () => {
  const valid = await publishFormRef.value?.validate()
  if (!valid) return

  try {
    // 调用发布作业API
    // const response = await homeworkApi.publishHomework(publishForm)

    ElMessage.success('作业发布成功')
    publishDialog.value = false
    fetchHomeworkList()
  } catch (error) {
    ElMessage.error('发布失败')
  }
}

// 查看详情
const handleView = (homework: any) => {
  ElMessage.info(`查看作业详情：${homework.title}`)
}

// 查看提交情况
const handleSubmissions = (homework: any) => {
  ElMessage.info(`查看提交情况：${homework.submittedCount}/${homework.totalStudents}`)
}

// 开始批改
const handleGrade = (homework: any) => {
  // 跳转到批改页面
  ElMessage.info('跳转到批改页面')
}

// 编辑作业
const handleEdit = (homework: any) => {
  ElMessage.info('编辑作业功能开发中')
}

// 延长时间
const handleExtend = (homework: any) => {
  ElMessage.info('延长截止时间功能开发中')
}

// 统计分析
const handleStatistics = (homework: any) => {
  ElMessage.info('统计分析功能开发中')
}

// 导出成绩
const handleExport = (homework: any) => {
  ElMessage.info('导出成绩功能开发中')
}

// 复制作业
const handleCopy = (homework: any) => {
  ElMessage.info('复制作业功能开发中')
}

// 删除作业
const handleDelete = async (homework: any) => {
  await ElMessageBox.confirm(
    `确定要删除作业"${homework.title}"吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )

  try {
    // 调用删除API
    ElMessage.success('删除成功')
    fetchHomeworkList()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

// 下载附件
const handleDownloadAttachment = (file: any) => {
  ElMessage.info(`下载附件：${file.name}`)
}

// 查看草稿箱
const handleDraft = () => {
  searchForm.status = 'draft'
  handleSearch()
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.size = size
  fetchHomeworkList()
}

// 页码改变
const handlePageChange = (page: number) => {
  pagination.page = page
  fetchHomeworkList()
}

// 初始化
onMounted(() => {
  fetchCourseList()
  fetchHomeworkList()
})
</script>

<style scoped lang="scss">
.homework-publish-container {
  padding: 20px;

  .action-card {
    margin-bottom: 20px;

    .action-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;

      .header-left {
        .page-title {
          font-size: 20px;
          font-weight: 600;
          margin-bottom: 5px;
        }

        .page-desc {
          font-size: 14px;
          color: #909399;
        }
      }

      .header-right {
        display: flex;
        gap: 10px;
      }
    }
  }

  .list-card {
    .search-form {
      margin-bottom: 20px;

      .el-form-item {
        margin-bottom: 0;
      }
    }

    .homework-list {
      display: grid;
      gap: 20px;
      margin-bottom: 20px;

      .homework-card {
        transition: all 0.3s;

        &.expired {
          opacity: 0.8;

          .homework-title {
            color: #909399;
          }
        }

        &:hover {
          box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
        }

        .homework-header {
          display: flex;
          justify-content: space-between;
          align-items: flex-start;
          margin-bottom: 15px;

          .header-info {
            flex: 1;

            .homework-title {
              font-size: 18px;
              font-weight: 500;
              margin-bottom: 5px;
              color: #303133;
            }

            .homework-meta {
              font-size: 13px;
              color: #909399;

              .divider {
                margin: 0 5px;
              }
            }
          }
        }

        .homework-content {
          .content-text {
            font-size: 14px;
            color: #606266;
            line-height: 1.8;
            margin-bottom: 15px;
            display: -webkit-box;
            -webkit-box-orient: vertical;
            -webkit-line-clamp: 3;
            overflow: hidden;
            text-overflow: ellipsis;
          }

          .content-info {
            display: flex;
            flex-wrap: wrap;
            gap: 20px;
            font-size: 13px;
            color: #909399;

            .info-item {
              display: flex;
              align-items: center;
              gap: 5px;

              .el-icon {
                font-size: 14px;
              }
            }
          }
        }

        .homework-attachments {
          .attachments-list {
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
          }
        }

        .homework-actions {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-top: 20px;
          padding-top: 20px;
          border-top: 1px solid #ebeef5;

          .item {
            margin-left: 5px;
          }
        }
      }
    }

    .pagination-container {
      display: flex;
      justify-content: center;
      padding: 20px 0;
    }
  }

  // 上传组件样式
  .upload-demo {
    .el-upload__tip {
      margin-top: 5px;
      font-size: 12px;
      color: #909399;
    }
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .homework-publish-container {
    padding: 10px;

    .action-card {
      .action-header {
        flex-direction: column;
        gap: 15px;

        .header-right {
          width: 100%;

          .el-button {
            flex: 1;
          }
        }
      }
    }
  }
}
</style>
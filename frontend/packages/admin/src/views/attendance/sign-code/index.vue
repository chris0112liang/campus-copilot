<!--
  签到码管理页面

  @author BaSui
  @date 2025-10-11
  @description 签到码生成、查询、展示功能
-->
<template>
  <div class="sign-code-container">
    <!-- 操作栏 -->
    <el-card class="action-card">
      <el-button type="primary" size="large" @click="handleGenerate">
        <el-icon><Plus /></el-icon>
        生成签到码
      </el-button>
      <el-button type="success" size="large" @click="handleQuery">
        <el-icon><Refresh /></el-icon>
        刷新列表
      </el-button>
      <el-divider direction="vertical" />
      <span style="color: #909399; font-size: 14px;">
        提示：签到码默认有效期5分钟，过期后自动失效
      </span>
    </el-card>

    <!-- 签到码列表 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col
        v-for="item in signCodeList"
        :key="item.id"
        :xs="24"
        :sm="12"
        :md="8"
        :lg="6"
        style="margin-bottom: 20px;"
      >
        <el-card class="sign-code-card" :class="{ expired: item.isExpired }">
          <template #header>
            <div class="card-header">
              <span class="course-name">{{ item.courseName }}</span>
              <el-tag :type="item.isExpired ? 'info' : 'success'" size="small">
                {{ item.isExpired ? '已过期' : '有效中' }}
              </el-tag>
            </div>
          </template>

          <div class="sign-code-display">
            <div class="code-text">{{ item.signCode }}</div>
            <div class="code-hint">请学生输入此签到码完成签到</div>
          </div>

          <el-divider />

          <div class="sign-info">
            <div class="info-item">
              <span class="label">课程时间：</span>
              <span class="value">{{ item.courseDate }} {{ item.startTime }}-{{ item.endTime }}</span>
            </div>
            <div class="info-item">
              <span class="label">有效期至：</span>
              <span class="value" :class="{ 'danger-text': item.isExpired }">
                {{ item.expiresAt }}
              </span>
            </div>
            <div class="info-item">
              <span class="label">已签到：</span>
              <span class="value success-text">{{ item.checkedInCount }}人</span>
            </div>
            <div class="info-item">
              <span class="label">创建时间：</span>
              <span class="value">{{ item.createTime }}</span>
            </div>
          </div>

          <div class="card-actions">
            <el-button type="primary" size="small" @click="handleViewDetail(item)">
              <el-icon><View /></el-icon>
              查看详情
            </el-button>
            <el-button
              type="info"
              size="small"
              @click="handleCopyCode(item.signCode)"
              v-if="!item.isExpired"
            >
              <el-icon><CopyDocument /></el-icon>
              复制签到码
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 空状态 -->
    <el-empty
      v-if="signCodeList.length === 0 && !loading"
      description="暂无签到码数据"
      :image-size="150"
    >
      <el-button type="primary" @click="handleGenerate">生成签到码</el-button>
    </el-empty>

    <!-- 加载状态 -->
    <div v-loading="loading" style="min-height: 300px;" v-if="loading"></div>

    <!-- 生成签到码对话框 -->
    <el-dialog
      v-model="generateDialogVisible"
      title="生成签到码"
      width="600px"
      @close="handleGenerateDialogClose"
    >
      <el-form
        ref="generateFormRef"
        :model="generateForm"
        :rules="generateFormRules"
        label-width="120px"
      >
        <el-form-item label="课程" prop="courseId">
          <el-select
            v-model="generateForm.courseId"
            placeholder="请选择课程"
            filterable
            style="width: 100%"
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
        <el-form-item label="上课日期" prop="courseDate">
          <el-date-picker
            v-model="generateForm.courseDate"
            type="date"
            placeholder="请选择上课日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-time-picker
                v-model="generateForm.startTime"
                placeholder="请选择时间"
                value-format="HH:mm:ss"
                format="HH:mm"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-time-picker
                v-model="generateForm.endTime"
                placeholder="请选择时间"
                value-format="HH:mm:ss"
                format="HH:mm"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="有效时长" prop="validMinutes">
          <el-input-number
            v-model="generateForm.validMinutes"
            :min="1"
            :max="60"
            :step="5"
            controls-position="right"
            style="width: 150px"
          />
          <span style="margin-left: 10px; color: #909399;">分钟（默认5分钟）</span>
        </el-form-item>
        <el-form-item label="签到位置">
          <el-input
            v-model="generateForm.location"
            placeholder="请输入签到位置（如：教学楼A座101）"
            maxlength="100"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="generateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="generateLoading" @click="handleGenerateSubmit">
          生成签到码
        </el-button>
      </template>
    </el-dialog>

    <!-- 签到详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="签到详情" width="800px">
      <el-descriptions v-if="currentSignCode" :column="2" border>
        <el-descriptions-item label="签到码">
          <span class="code-large">{{ currentSignCode.signCode }}</span>
          <el-button
            type="primary"
            link
            size="small"
            @click="handleCopyCode(currentSignCode.signCode)"
            style="margin-left: 10px;"
          >
            复制
          </el-button>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentSignCode.isExpired ? 'info' : 'success'">
            {{ currentSignCode.isExpired ? '已过期' : '有效中' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="课程名称" :span="2">
          {{ currentSignCode.courseName }}
        </el-descriptions-item>
        <el-descriptions-item label="上课日期">{{ currentSignCode.courseDate }}</el-descriptions-item>
        <el-descriptions-item label="上课时间">
          {{ currentSignCode.startTime }} - {{ currentSignCode.endTime }}
        </el-descriptions-item>
        <el-descriptions-item label="签到位置" :span="2">
          {{ currentSignCode.location || '未设置' }}
        </el-descriptions-item>
        <el-descriptions-item label="已签到人数">
          <span class="success-text">{{ currentSignCode.checkedInCount }}人</span>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentSignCode.createTime }}</el-descriptions-item>
        <el-descriptions-item label="有效期至">
          <span :class="{ 'danger-text': currentSignCode.isExpired }">
            {{ currentSignCode.expiresAt }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="教师">{{ currentSignCode.teacherName }}</el-descriptions-item>
      </el-descriptions>

      <el-divider>签到学生列表</el-divider>

      <el-table :data="checkedInStudents" border stripe max-height="300">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="studentName" label="学生姓名" width="100" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="checkInTime" label="签到时间" min-width="160" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 'PRESENT' ? 'success' : 'warning'">
              {{ row.status === 'PRESENT' ? '正常' : '迟到' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Refresh, View, CopyDocument } from '@element-plus/icons-vue'
import {
  generateSignCode,
  verifySignCode,
  pageCourses
} from '@smart-campus/common'

/**
 * 签到码类型
 */
interface SignCode {
  id: number
  signCode: string
  courseId: number
  courseName: string
  courseDate: string
  startTime: string
  endTime: string
  location?: string
  expiresAt: string
  isExpired: boolean
  checkedInCount: number
  teacherName: string
  createTime: string
}

/**
 * 签到码列表
 */
const signCodeList = ref<SignCode[]>([])
const loading = ref(false)

/**
 * 课程列表
 */
const courseList = ref<any[]>([])

/**
 * 生成签到码对话框
 */
const generateDialogVisible = ref(false)
const generateLoading = ref(false)
const generateForm = reactive({
  courseId: 0,
  courseDate: '',
  startTime: '',
  endTime: '',
  validMinutes: 5,
  location: ''
})

/**
 * 生成签到码表单验证规则
 */
const generateFormRules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  courseDate: [{ required: true, message: '请选择上课日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  validMinutes: [
    { required: true, message: '请输入有效时长', trigger: 'blur' },
    { type: 'number', min: 1, max: 60, message: '有效时长必须在1-60分钟之间', trigger: 'blur' }
  ]
}

const generateFormRef = ref()

/**
 * 签到详情对话框
 */
const detailDialogVisible = ref(false)
const currentSignCode = ref<SignCode | null>(null)
const checkedInStudents = ref<any[]>([])

/**
 * 查询签到码列表
 */
const handleQuery = async () => {
  loading.value = true
  try {
    // 注意：后端暂时没有提供查询签到码列表的API
    // 签到码是短期有效的（通常5-10分钟），生成后存储在内存中
    // 页面刷新后，之前生成的签到码将丢失
    // 如需持久化，需要后端提供相应的列表查询接口

    // 检查本地存储的签到码，更新过期状态
    const now = new Date()
    signCodeList.value = signCodeList.value.map(item => ({
      ...item,
      isExpired: new Date(item.expiresAt) < now
    }))
  } catch (error) {
    console.error('查询签到码列表失败:', error)
    ElMessage.error('查询失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

/**
 * 生成签到码
 */
const handleGenerate = () => {
  resetGenerateForm()
  generateDialogVisible.value = true
}

/**
 * 课程选择变化
 */
const handleCourseChange = (courseId: number) => {
  const course = courseList.value.find(c => c.id === courseId)
  if (course) {
    // 自动填充课程信息
    generateForm.location = course.location || ''
  }
}

/**
 * 提交生成签到码
 */
const handleGenerateSubmit = async () => {
  try {
    await generateFormRef.value?.validate()
    generateLoading.value = true

    // 调用API生成签到码
    const result = await generateSignCode({
      courseId: generateForm.courseId,
      validMinutes: generateForm.validMinutes,
      location: generateForm.location
    })

    ElMessage.success(`签到码生成成功：${result.code}`)

    // 将新生成的签到码添加到列表顶部
    const course = courseList.value.find(c => c.id === generateForm.courseId)
    const now = new Date()
    const expiresAt = new Date(now.getTime() + generateForm.validMinutes * 60 * 1000)

    signCodeList.value.unshift({
      id: result.id,
      signCode: result.code,
      courseId: result.courseId,
      courseName: course?.courseName || result.courseName,
      courseDate: generateForm.courseDate,
      startTime: generateForm.startTime,
      endTime: generateForm.endTime,
      location: result.location || generateForm.location,
      expiresAt: expiresAt.toLocaleString('zh-CN'),
      isExpired: false,
      checkedInCount: 0,
      teacherName: result.createByName || '当前教师',
      createTime: result.createTime || now.toLocaleString('zh-CN')
    })

    generateDialogVisible.value = false
  } catch (error) {
    console.error('生成签到码失败:', error)
    if (error !== false) {
      ElMessage.error('生成失败，请稍后重试')
    }
  } finally {
    generateLoading.value = false
  }
}

/**
 * 重置生成表单
 */
const resetGenerateForm = () => {
  const now = new Date()
  Object.assign(generateForm, {
    courseId: 0,
    courseDate: now.toISOString().split('T')[0],
    startTime: '',
    endTime: '',
    validMinutes: 5,
    location: ''
  })
}

/**
 * 生成对话框关闭
 */
const handleGenerateDialogClose = () => {
  generateFormRef.value?.resetFields()
}

/**
 * 查看详情
 */
const handleViewDetail = async (item: SignCode) => {
  try {
    // TODO: 调用API获取签到详情
    // const detail = await getSignCodeDetail(item.id)
    // currentSignCode.value = detail
    // checkedInStudents.value = detail.checkedInStudents

    // Mock数据
    currentSignCode.value = item
    checkedInStudents.value = [
      {
        studentName: '张三',
        studentNo: '2024001',
        checkInTime: '2025-10-11 08:05:00',
        status: 'LATE'
      },
      {
        studentName: '李四',
        studentNo: '2024002',
        checkInTime: '2025-10-11 08:02:00',
        status: 'PRESENT'
      }
    ]

    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取签到详情失败:', error)
    ElMessage.error('获取详情失败，请稍后重试')
  }
}

/**
 * 复制签到码
 */
const handleCopyCode = async (code: string) => {
  try {
    await navigator.clipboard.writeText(code)
    ElMessage.success('签到码已复制到剪贴板')
  } catch (error) {
    console.error('复制失败:', error)
    ElMessage.error('复制失败，请手动复制')
  }
}

/**
 * 页面初始化
 */
onMounted(async () => {
  handleQuery()
  // 加载课程列表
  try {
    const result = await pageCourses({
      pageNum: 1,
      pageSize: 100,
      status: 1 // 只查询启用的课程
    })
    courseList.value = (result.records || []).map(course => ({
      id: course.id,
      name: course.courseName,
      location: course.classroom || ''
    }))
  } catch (error) {
    console.error('加载课程列表失败:', error)
    ElMessage.error('加载课程列表失败，请刷新页面重试')
  }
})
</script>

<style scoped lang="scss">
.sign-code-container {
  .action-card {
    margin-bottom: 20px;
  }

  .sign-code-card {
    height: 100%;
    transition: all 0.3s;

    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      transform: translateY(-2px);
    }

    &.expired {
      opacity: 0.6;

      .sign-code-display {
        background: #f5f7fa;
        border-color: #dcdfe6;

        .code-text {
          color: #909399;
        }
      }
    }

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .course-name {
        font-weight: bold;
        font-size: 16px;
        color: #303133;
      }
    }

    .sign-code-display {
      padding: 20px;
      text-align: center;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border-radius: 8px;
      border: 2px dashed #409eff;

      .code-text {
        font-size: 48px;
        font-weight: bold;
        color: #fff;
        letter-spacing: 10px;
        text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
      }

      .code-hint {
        margin-top: 10px;
        font-size: 12px;
        color: rgba(255, 255, 255, 0.9);
      }
    }

    .sign-info {
      .info-item {
        margin-bottom: 8px;
        font-size: 14px;

        &:last-child {
          margin-bottom: 0;
        }

        .label {
          color: #909399;
        }

        .value {
          color: #303133;
          margin-left: 5px;

          &.success-text {
            color: #67c23a;
            font-weight: bold;
          }

          &.danger-text {
            color: #f56c6c;
            font-weight: bold;
          }
        }
      }
    }

    .card-actions {
      display: flex;
      gap: 10px;
      margin-top: 15px;
    }
  }

  .code-large {
    font-size: 24px;
    font-weight: bold;
    color: #409eff;
    letter-spacing: 5px;
  }

  .success-text {
    color: #67c23a;
    font-weight: bold;
  }

  .danger-text {
    color: #f56c6c;
    font-weight: bold;
  }
}
</style>

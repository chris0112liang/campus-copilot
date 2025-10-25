<template>
  <div class="sign-code-container">
    <!-- 顶部操作区 -->
    <el-card class="action-card">
      <div class="action-header">
        <div class="header-left">
          <h3 class="page-title">签到码生成</h3>
          <p class="page-desc">生成课堂签到码，学生可通过签到码完成考勤</p>
        </div>
        <div class="header-right">
          <el-button @click="handleHistory" :icon="Clock">
            历史记录
          </el-button>
          <el-button type="primary" @click="handleGenerate" :icon="Refresh">
            生成新签到码
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 签到码展示区 -->
    <el-row :gutter="20">
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="sign-card" v-if="currentSignCode">
          <template #header>
            <div class="card-header">
              <span>当前签到码</span>
              <el-tag :type="getStatusType(currentSignCode.status)">
                {{ getStatusLabel(currentSignCode.status) }}
              </el-tag>
            </div>
          </template>

          <!-- 签到码显示 -->
          <div class="sign-code-display">
            <div class="code-number">{{ currentSignCode.code }}</div>
            <div class="code-info">
              <div class="info-item">
                <el-icon><Clock /></el-icon>
                <span>有效期：{{ currentSignCode.expireMinutes }}分钟</span>
              </div>
              <div class="info-item">
                <el-icon><Timer /></el-icon>
                <span>剩余：{{ remainingTime }}</span>
              </div>
            </div>
          </div>

          <!-- 课程信息 -->
          <div class="course-info">
            <h4>课程信息</h4>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="课程名称">
                {{ currentSignCode.courseName }}
              </el-descriptions-item>
              <el-descriptions-item label="上课时间">
                {{ currentSignCode.classTime }}
              </el-descriptions-item>
              <el-descriptions-item label="上课地点">
                {{ currentSignCode.classroom }}
              </el-descriptions-item>
              <el-descriptions-item label="应到人数">
                {{ currentSignCode.totalStudents }}人
              </el-descriptions-item>
              <el-descriptions-item label="已签到">
                <span class="signed-count">{{ currentSignCode.signedCount }}人</span>
              </el-descriptions-item>
            </el-descriptions>
          </div>

          <!-- 操作按钮 -->
          <div class="action-buttons">
            <el-button type="success" @click="handleRefresh" :icon="Refresh">
              刷新签到人数
            </el-button>
            <el-button type="danger" @click="handleExpire" :icon="Close">
              手动失效
            </el-button>
          </div>
        </el-card>

        <!-- 空状态 -->
        <el-card v-else class="empty-card">
          <el-empty description="暂无活跃的签到码">
            <el-button type="primary" @click="handleGenerate">生成签到码</el-button>
          </el-empty>
        </el-card>
      </el-col>

      <!-- 实时签到列表 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="realtime-card">
          <template #header>
            <div class="card-header">
              <span>实时签到记录</span>
              <el-badge :value="realtimeList.length" class="item" type="primary" />
            </div>
          </template>

          <div class="realtime-list" v-if="realtimeList.length > 0">
            <div
              v-for="record in realtimeList"
              :key="record.id"
              class="record-item"
            >
              <el-avatar :size="40">
                {{ getAvatarText(record.studentName) }}
              </el-avatar>
              <div class="record-info">
                <div class="student-name">{{ record.studentName }}</div>
                <div class="sign-time">{{ record.signTime }}</div>
              </div>
              <el-tag size="small" :type="getSignType(record.type)">
                {{ record.type }}
              </el-tag>
            </div>
          </div>

          <el-empty v-else description="暂无签到记录" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 生成签到码对话框 -->
    <el-dialog
      v-model="generateDialog"
      title="生成签到码"
      width="500px"
      @close="resetGenerateForm"
    >
      <el-form
        ref="generateFormRef"
        :model="generateForm"
        :rules="generateRules"
        label-width="100px"
      >
        <el-form-item label="选择课程" prop="courseId">
          <el-select
            v-model="generateForm.courseId"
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

        <el-form-item label="上课时间" prop="classTime">
          <el-date-picker
            v-model="generateForm.classTime"
            type="datetime"
            placeholder="选择上课时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>

        <el-form-item label="有效时长" prop="expireMinutes">
          <el-radio-group v-model="generateForm.expireMinutes">
            <el-radio :label="5">5分钟</el-radio>
            <el-radio :label="10">10分钟</el-radio>
            <el-radio :label="15">15分钟</el-radio>
            <el-radio :label="30">30分钟</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="签到范围" prop="signType">
          <el-radio-group v-model="generateForm.signType">
            <el-radio label="normal">普通签到</el-radio>
            <el-radio label="location">定位签到</el-radio>
            <el-radio label="face">人脸识别</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="generateForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="generateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitGenerate">确定生成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { attendanceApi, courseApi, useUserStore } from '@smart-campus/common'
import {
  Refresh,
  Clock,
  Timer,
  Close
} from '@element-plus/icons-vue'

const userStore = useUserStore()

// 当前签到码信息
const currentSignCode = ref<any>(null)

// 实时签到列表
const realtimeList = ref<any[]>([])

// 课程列表
const courseList = ref<any[]>([])

// 生成签到码对话框
const generateDialog = ref(false)
const generateFormRef = ref()
const generateForm = reactive({
  courseId: null as number | null,
  classTime: '',
  expireMinutes: 10,
  signType: 'normal',
  remark: ''
})

// 表单验证规则
const generateRules = {
  courseId: [
    { required: true, message: '请选择课程', trigger: 'change' }
  ],
  classTime: [
    { required: true, message: '请选择上课时间', trigger: 'change' }
  ],
  expireMinutes: [
    { required: true, message: '请选择有效时长', trigger: 'change' }
  ]
}

// 剩余时间计算
const remainingTime = computed(() => {
  if (!currentSignCode.value) return '--'

  const now = Date.now()
  const expire = new Date(currentSignCode.value.expireTime).getTime()
  const remaining = expire - now

  if (remaining <= 0) return '已过期'

  const minutes = Math.floor(remaining / 1000 / 60)
  const seconds = Math.floor((remaining / 1000) % 60)

  return `${minutes}分${seconds}秒`
})

// 定时器
let timer: any = null
let refreshTimer: any = null

// 获取状态类型
const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    active: 'success',
    expired: 'info',
    cancelled: 'danger'
  }
  return map[status] || 'info'
}

// 获取状态标签
const getStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    active: '进行中',
    expired: '已过期',
    cancelled: '已取消'
  }
  return map[status] || status
}

// 获取签到类型
const getSignType = (type: string) => {
  const map: Record<string, string> = {
    '正常': 'success',
    '迟到': 'warning',
    '早退': 'danger'
  }
  return map[type] || ''
}

// 获取头像文字
const getAvatarText = (name: string) => {
  return name ? name.charAt(name.length - 1) : ''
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
        name: course.courseName || course.name,
        classroom: course.classroom || course.location || '待定'
      }))
    }
  } catch (error) {
    console.error('加载课程列表失败:', error)
  }
}

// 获取当前活跃的签到码
const fetchActiveSignCode = async () => {
  try {
    const response = await attendanceApi.getActiveSignCode({
      teacherId: userStore.userInfo?.id
    })

    if (response.code === 200 && response.data) {
      currentSignCode.value = response.data
      // 开始轮询签到记录
      startPolling()
    }
  } catch (error) {
    console.error('获取签到码失败:', error)
  }
}

// 生成新签到码
const handleGenerate = () => {
  generateDialog.value = true
}

// 课程选择改变
const handleCourseChange = (courseId: number) => {
  const course = courseList.value.find(c => c.id === courseId)
  if (course) {
    // 可以自动填充一些信息
  }
}

// 提交生成签到码
const submitGenerate = async () => {
  const valid = await generateFormRef.value?.validate()
  if (!valid) return

  try {
    const response = await attendanceApi.generateSignCode({
      ...generateForm,
      teacherId: userStore.userInfo?.id
    })

    if (response.code === 200) {
      ElMessage.success('签到码生成成功')
      generateDialog.value = false
      currentSignCode.value = response.data
      realtimeList.value = []
      startPolling()
    } else {
      throw new Error(response.message || '生成失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '生成签到码失败')
  }
}

// 刷新签到人数
const handleRefresh = async () => {
  if (!currentSignCode.value) return

  try {
    const response = await attendanceApi.getSignRecords({
      signCodeId: currentSignCode.value.id
    })

    if (response.code === 200 && response.data) {
      currentSignCode.value.signedCount = response.data.total
      realtimeList.value = response.data.records
      ElMessage.success('刷新成功')
    }
  } catch (error) {
    ElMessage.error('刷新失败')
  }
}

// 手动失效
const handleExpire = async () => {
  await ElMessageBox.confirm(
    '确定要手动失效当前签到码吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )

  try {
    const response = await attendanceApi.expireSignCode(currentSignCode.value.id)

    if (response.code === 200) {
      ElMessage.success('签到码已失效')
      currentSignCode.value = null
      realtimeList.value = []
      stopPolling()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 查看历史记录
const handleHistory = () => {
  ElMessage.info('跳转到历史记录页面')
}

// 重置表单
const resetGenerateForm = () => {
  generateForm.courseId = null
  generateForm.classTime = ''
  generateForm.expireMinutes = 10
  generateForm.signType = 'normal'
  generateForm.remark = ''
  generateFormRef.value?.resetFields()
}

// 开始轮询
const startPolling = () => {
  stopPolling()

  // 更新剩余时间
  timer = setInterval(() => {
    if (currentSignCode.value) {
      const now = Date.now()
      const expire = new Date(currentSignCode.value.expireTime).getTime()
      if (expire <= now) {
        currentSignCode.value.status = 'expired'
        stopPolling()
      }
    }
  }, 1000)

  // 定时刷新签到记录
  refreshTimer = setInterval(() => {
    handleRefresh()
  }, 5000) // 每5秒刷新一次
}

// 停止轮询
const stopPolling = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

// 初始化
onMounted(() => {
  fetchCourseList()
  fetchActiveSignCode()
})

// 清理定时器
onUnmounted(() => {
  stopPolling()
})
</script>

<style scoped lang="scss">
.sign-code-container {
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

  .sign-card,
  .empty-card {
    height: 100%;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .sign-code-display {
      text-align: center;
      padding: 30px 0;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border-radius: 8px;
      color: #ffffff;
      margin-bottom: 20px;

      .code-number {
        font-size: 48px;
        font-weight: bold;
        letter-spacing: 8px;
        margin-bottom: 15px;
      }

      .code-info {
        display: flex;
        justify-content: center;
        gap: 30px;

        .info-item {
          display: flex;
          align-items: center;
          gap: 5px;
          font-size: 14px;
        }
      }
    }

    .course-info {
      margin-bottom: 20px;

      h4 {
        font-size: 16px;
        margin-bottom: 10px;
      }

      .signed-count {
        color: #67C23A;
        font-weight: 600;
      }
    }

    .action-buttons {
      display: flex;
      gap: 10px;
      justify-content: center;
    }
  }

  .realtime-card {
    height: 100%;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .realtime-list {
      max-height: 500px;
      overflow-y: auto;

      .record-item {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 12px;
        border-bottom: 1px solid #ebeef5;

        &:last-child {
          border-bottom: none;
        }

        .record-info {
          flex: 1;

          .student-name {
            font-size: 14px;
            font-weight: 500;
            margin-bottom: 2px;
          }

          .sign-time {
            font-size: 12px;
            color: #909399;
          }
        }
      }
    }
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .sign-code-container {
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

    .sign-code-display {
      .code-number {
        font-size: 36px;
        letter-spacing: 4px;
      }

      .code-info {
        flex-direction: column;
        gap: 10px;
      }
    }
  }
}</style>
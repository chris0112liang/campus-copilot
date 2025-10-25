<template>
  <div class="sign-container">
    <!-- 签到状态卡片 -->
    <div class="sign-status-card">
      <el-card>
        <div class="status-content">
          <div class="status-icon" :class="signStatus.type">
            <el-icon v-if="signStatus.type === 'success'" :size="60">
              <CircleCheck />
            </el-icon>
            <el-icon v-else-if="signStatus.type === 'warning'" :size="60">
              <Warning />
            </el-icon>
            <el-icon v-else :size="60">
              <Clock />
            </el-icon>
          </div>

          <div class="status-info">
            <h2>{{ signStatus.title }}</h2>
            <p>{{ signStatus.message }}</p>
            <div v-if="currentCourse" class="course-info">
              <el-descriptions :column="2" size="small">
                <el-descriptions-item label="课程">
                  {{ currentCourse.courseName }}
                </el-descriptions-item>
                <el-descriptions-item label="教师">
                  {{ currentCourse.teacherName }}
                </el-descriptions-item>
                <el-descriptions-item label="时间">
                  {{ currentCourse.timeRange }}
                </el-descriptions-item>
                <el-descriptions-item label="地点">
                  {{ currentCourse.location }}
                </el-descriptions-item>
              </el-descriptions>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 签到方式选择 -->
    <el-card class="sign-methods-card">
      <template #header>
        <span>选择签到方式</span>
      </template>

      <el-tabs v-model="signMethod" @tab-change="handleMethodChange">
        <!-- 扫码签到 -->
        <el-tab-pane label="扫码签到" name="qrcode">
          <div class="qrcode-container">
            <div v-if="!scannerActive" class="scanner-inactive">
              <el-button
                type="primary"
                size="large"
                @click="startQRScanner"
              >
                <el-icon><CameraFilled /></el-icon>
                启动扫码
              </el-button>
              <p class="tips">点击启动摄像头扫描教师展示的签到二维码</p>
            </div>

            <div v-else class="scanner-active">
              <div class="scanner-view">
                <!-- 实际项目中这里集成真实的二维码扫描组件 -->
                <div class="scanner-placeholder">
                  <el-icon :size="100" color="#409EFF">
                    <Camera />
                  </el-icon>
                  <p>摄像头扫描中...</p>
                </div>
              </div>
              <el-button type="danger" @click="stopQRScanner">
                停止扫码
              </el-button>
            </div>
          </div>
        </el-tab-pane>

        <!-- 签到码签到 -->
        <el-tab-pane label="签到码" name="code">
          <div class="code-container">
            <el-form
              ref="codeFormRef"
              :model="codeForm"
              :rules="codeRules"
              @submit.prevent="handleCodeSign"
            >
              <el-form-item prop="code">
                <el-input
                  v-model="codeForm.code"
                  placeholder="请输入6位签到码"
                  size="large"
                  maxlength="6"
                  clearable
                  @keyup.enter="handleCodeSign"
                >
                  <template #prefix>
                    <el-icon><Key /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item>
                <el-button
                  type="primary"
                  size="large"
                  :loading="signing"
                  style="width: 100%"
                  @click="handleCodeSign"
                >
                  立即签到
                </el-button>
              </el-form-item>
            </el-form>

            <p class="tips">请输入教师提供的6位数字签到码</p>
          </div>
        </el-tab-pane>

        <!-- 定位签到 -->
        <el-tab-pane label="定位签到" name="location">
          <div class="location-container">
            <div v-if="!locationEnabled" class="location-disabled">
              <el-result
                icon="warning"
                title="需要位置权限"
                sub-title="请允许浏览器获取您的位置信息"
              >
                <template #extra>
                  <el-button type="primary" @click="requestLocation">
                    授权定位
                  </el-button>
                </template>
              </el-result>
            </div>

            <div v-else class="location-enabled">
              <div class="location-info">
                <el-icon><Location /></el-icon>
                <span>当前位置：{{ currentLocation.address || '定位中...' }}</span>
              </div>

              <div v-if="currentLocation.address" class="location-map">
                <!-- 实际项目中这里集成地图组件 -->
                <div class="map-placeholder">
                  <el-icon :size="60"><MapLocation /></el-icon>
                  <p>{{ currentLocation.latitude.toFixed(6) }}, {{ currentLocation.longitude.toFixed(6) }}</p>
                </div>
              </div>

              <el-button
                type="primary"
                size="large"
                :loading="signing"
                style="width: 100%; margin-top: 20px"
                @click="handleLocationSign"
              >
                <el-icon><Location /></el-icon>
                定位签到
              </el-button>

              <p class="tips">系统将验证您是否在教室范围内（误差±50米）</p>
            </div>
          </div>
        </el-tab-pane>

        <!-- 补签申请 -->
        <el-tab-pane label="补签申请" name="makeup">
          <div class="makeup-container">
            <el-form
              ref="makeupFormRef"
              :model="makeupForm"
              :rules="makeupRules"
              label-width="100px"
            >
              <el-form-item label="选择课程" prop="courseId">
                <el-select
                  v-model="makeupForm.courseId"
                  placeholder="请选择需要补签的课程"
                  style="width: 100%"
                  @change="handleCourseSelect"
                >
                  <el-option
                    v-for="course in missedCourses"
                    :key="course.id"
                    :label="`${course.courseName} - ${course.missedDate}`"
                    :value="course.id"
                  />
                </el-select>
              </el-form-item>

              <el-form-item label="缺勤原因" prop="reason">
                <el-select
                  v-model="makeupForm.reason"
                  placeholder="请选择缺勤原因"
                >
                  <el-option label="生病" value="sick" />
                  <el-option label="事假" value="personal" />
                  <el-option label="参加活动" value="activity" />
                  <el-option label="其他" value="other" />
                </el-select>
              </el-form-item>

              <el-form-item label="详细说明" prop="description">
                <el-input
                  v-model="makeupForm.description"
                  type="textarea"
                  :rows="4"
                  placeholder="请详细说明缺勤原因..."
                />
              </el-form-item>

              <el-form-item label="证明材料">
                <el-upload
                  v-model:file-list="makeupForm.attachments"
                  action="#"
                  list-type="picture-card"
                  :auto-upload="false"
                  :limit="3"
                >
                  <el-icon><Plus /></el-icon>
                  <template #tip>
                    <div class="el-upload__tip">
                      支持上传病假条、请假条等证明材料，最多3张
                    </div>
                  </template>
                </el-upload>
              </el-form-item>

              <el-form-item>
                <el-button type="primary" @click="handleMakeupSubmit">
                  提交补签申请
                </el-button>
                <el-button @click="resetMakeupForm">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 今日签到记录 -->
    <el-card class="today-records-card">
      <template #header>
        <div class="card-header">
          <span>今日签到记录</span>
          <el-button text @click="refreshTodayRecords">
            <el-icon><Refresh /></el-icon>刷新
          </el-button>
        </div>
      </template>

      <div v-loading="loading">
        <el-timeline v-if="todayRecords.length > 0">
          <el-timeline-item
            v-for="record in todayRecords"
            :key="record.id"
            :timestamp="record.signTime"
            :color="getRecordColor(record.status)"
            placement="top"
          >
            <el-card>
              <div class="record-content">
                <div class="record-header">
                  <h4>{{ record.courseName }}</h4>
                  <el-tag :type="getRecordTagType(record.status)" size="small">
                    {{ getRecordStatusText(record.status) }}
                  </el-tag>
                </div>

                <el-descriptions :column="2" size="small">
                  <el-descriptions-item label="签到方式">
                    {{ getSignMethodText(record.signMethod) }}
                  </el-descriptions-item>
                  <el-descriptions-item label="签到时间">
                    {{ record.signTime }}
                  </el-descriptions-item>
                  <el-descriptions-item label="上课时间">
                    {{ record.courseTime }}
                  </el-descriptions-item>
                  <el-descriptions-item label="教室">
                    {{ record.location }}
                  </el-descriptions-item>
                </el-descriptions>

                <div v-if="record.status === 'late'" class="late-info">
                  <el-alert
                    :title="`迟到${record.lateMinutes}分钟`"
                    type="warning"
                    :closable="false"
                  />
                </div>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>

        <el-empty v-else description="今日暂无签到记录" />
      </div>
    </el-card>

    <!-- 签到统计 -->
    <el-card class="statistics-card">
      <template #header>
        <span>本月签到统计</span>
      </template>

      <el-row :gutter="20">
        <el-col :xs="12" :sm="6">
          <div class="stat-item">
            <el-statistic title="应到次数" :value="monthStats.total">
              <template #suffix>次</template>
            </el-statistic>
          </div>
        </el-col>

        <el-col :xs="12" :sm="6">
          <div class="stat-item">
            <el-statistic title="实到次数" :value="monthStats.present">
              <template #suffix>次</template>
              <template #prefix>
                <el-icon style="vertical-align: -0.125em" color="#67C23A">
                  <CircleCheck />
                </el-icon>
              </template>
            </el-statistic>
          </div>
        </el-col>

        <el-col :xs="12" :sm="6">
          <div class="stat-item">
            <el-statistic title="迟到次数" :value="monthStats.late">
              <template #suffix>次</template>
              <template #prefix>
                <el-icon style="vertical-align: -0.125em" color="#E6A23C">
                  <Warning />
                </el-icon>
              </template>
            </el-statistic>
          </div>
        </el-col>

        <el-col :xs="12" :sm="6">
          <div class="stat-item">
            <el-statistic title="出勤率" :value="monthStats.rate" :precision="1">
              <template #suffix>%</template>
            </el-statistic>
          </div>
        </el-col>
      </el-row>

      <!-- 出勤趋势图 -->
      <div class="attendance-chart">
        <el-progress
          :percentage="monthStats.rate"
          :stroke-width="20"
          :color="getProgressColor(monthStats.rate)"
        >
          <span class="progress-text">
            {{ monthStats.present }} / {{ monthStats.total }}
          </span>
        </el-progress>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
/**
 * 考勤签到页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生考勤签到，支持扫码、签到码、定位等多种签到方式
 */

import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { attendanceApi } from '@smart-campus/common'
import {
  CircleCheck,
  Warning,
  Clock,
  CameraFilled,
  Camera,
  Key,
  Location,
  MapLocation,
  Plus,
  Refresh
} from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'

// 表单引用
const codeFormRef = ref<FormInstance>()
const makeupFormRef = ref<FormInstance>()

// 响应式状态
const loading = ref(false)
const signing = ref(false)
const signMethod = ref('code')
const scannerActive = ref(false)
const locationEnabled = ref(false)

// 签到状态
const signStatus = reactive({
  type: 'info' as 'success' | 'warning' | 'info',
  title: '今日未签到',
  message: '请选择签到方式完成签到'
})

// 当前课程
const currentCourse = ref<any>(null)

// 签到码表单
const codeForm = reactive({
  code: ''
})

// 签到码验证规则
const codeRules: FormRules = {
  code: [
    { required: true, message: '请输入签到码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '签到码为6位数字', trigger: 'blur' }
  ]
}

// 当前位置
const currentLocation = reactive({
  latitude: 0,
  longitude: 0,
  address: ''
})

// 补签表单
const makeupForm = reactive({
  courseId: '',
  reason: '',
  description: '',
  attachments: []
})

// 补签验证规则
const makeupRules: FormRules = {
  courseId: [
    { required: true, message: '请选择课程', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请选择缺勤原因', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请详细说明原因', trigger: 'blur' },
    { min: 10, message: '说明不少于10个字', trigger: 'blur' }
  ]
}

// 缺勤课程列表
const missedCourses = ref<any[]>([])

// 今日签到记录
const todayRecords = ref<any[]>([])

// 本月统计
const monthStats = reactive({
  total: 45,
  present: 38,
  late: 5,
  absent: 2,
  rate: 84.4
})

// 获取当前课程
async function getCurrentCourse() {
  try {
    const response = await attendanceApi.getCurrentCourse()

    if (response.code === 200 && response.data) {
      currentCourse.value = response.data
      signStatus.type = 'warning'
      signStatus.title = '待签到'
      signStatus.message = `${response.data.courseName} 正在进行签到`
    }
  } catch (error) {
    console.error('获取当前课程失败:', error)
  }
}

// 获取今日签到记录
async function fetchTodayRecords() {
  loading.value = true
  try {
    const response = await attendanceApi.getTodayRecords()

    if (response.code === 200) {
      todayRecords.value = response.data || []

      // 模拟数据
      if (todayRecords.value.length === 0) {
        todayRecords.value = [
          {
            id: '1',
            courseName: '数据结构',
            courseTime: '08:00-09:35',
            signTime: '07:58',
            signMethod: 'code',
            status: 'normal',
            location: '教学楼A301'
          },
          {
            id: '2',
            courseName: '操作系统',
            courseTime: '10:05-11:40',
            signTime: '10:12',
            signMethod: 'qrcode',
            status: 'late',
            lateMinutes: 7,
            location: '教学楼B205'
          }
        ]
      }

      // 更新签到状态
      if (todayRecords.value.some(r => r.status === 'normal')) {
        signStatus.type = 'success'
        signStatus.title = '已完成签到'
        signStatus.message = `今日已签到${todayRecords.value.length}次`
      }
    }
  } catch (error) {
    console.error('获取签到记录失败:', error)
  } finally {
    loading.value = false
  }
}

// 获取缺勤课程列表
async function fetchMissedCourses() {
  try {
    const response = await attendanceApi.getMissedCourses()

    if (response.code === 200) {
      missedCourses.value = response.data || []

      // 模拟数据
      if (missedCourses.value.length === 0) {
        missedCourses.value = [
          { id: '1', courseName: '计算机网络', missedDate: '2025-10-10' },
          { id: '2', courseName: '软件工程', missedDate: '2025-10-08' }
        ]
      }
    }
  } catch (error) {
    console.error('获取缺勤课程失败:', error)
  }
}

// 获取月度统计
async function fetchMonthStats() {
  try {
    const response = await attendanceApi.getMonthStats()

    if (response.code === 200) {
      Object.assign(monthStats, response.data)
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

// 切换签到方式
function handleMethodChange(method: string) {
  signMethod.value = method

  if (method === 'location' && !locationEnabled.value) {
    requestLocation()
  }
}

// 启动扫码
function startQRScanner() {
  // 实际项目中调用摄像头API
  scannerActive.value = true

  // 模拟扫码成功
  setTimeout(() => {
    handleQRCodeScanned('SIGN123456')
  }, 3000)
}

// 停止扫码
function stopQRScanner() {
  scannerActive.value = false
}

// 处理扫码结果
async function handleQRCodeScanned(code: string) {
  signing.value = true
  try {
    const response = await attendanceApi.signByQR({ qrCode: code })

    if (response.code === 200) {
      ElMessage.success('扫码签到成功！')
      signStatus.type = 'success'
      signStatus.title = '签到成功'
      signStatus.message = '您已完成本次课程签到'
      stopQRScanner()
      refreshTodayRecords()
    } else {
      ElMessage.error(response.message || '签到失败')
    }
  } catch (error) {
    ElMessage.error('签到失败，请重试')
  } finally {
    signing.value = false
  }
}

// 签到码签到
async function handleCodeSign() {
  if (!codeFormRef.value) return

  await codeFormRef.value.validate(async (valid) => {
    if (!valid) return

    signing.value = true
    try {
      const response = await attendanceApi.sign({
        code: codeForm.code
      })

      if (response.code === 200) {
        ElMessage.success('签到成功！')
        signStatus.type = 'success'
        signStatus.title = '签到成功'
        signStatus.message = '您已完成本次课程签到'
        codeForm.code = ''
        refreshTodayRecords()
      } else {
        ElMessage.error(response.message || '签到失败')
      }
    } catch (error) {
      ElMessage.error('签到失败，请重试')
    } finally {
      signing.value = false
    }
  })
}

// 请求定位权限
function requestLocation() {
  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
      (position) => {
        currentLocation.latitude = position.coords.latitude
        currentLocation.longitude = position.coords.longitude
        currentLocation.address = '教学楼A区'
        locationEnabled.value = true
        ElMessage.success('定位成功')
      },
      (error) => {
        ElMessage.error('获取位置失败，请检查定位权限')
        console.error('定位错误:', error)
      }
    )
  } else {
    ElMessage.error('浏览器不支持定位功能')
  }
}

// 定位签到
async function handleLocationSign() {
  if (!currentLocation.latitude || !currentLocation.longitude) {
    ElMessage.warning('请先获取定位')
    return
  }

  signing.value = true
  try {
    const response = await attendanceApi.signByLocation({
      latitude: currentLocation.latitude,
      longitude: currentLocation.longitude
    })

    if (response.code === 200) {
      ElMessage.success('定位签到成功！')
      signStatus.type = 'success'
      signStatus.title = '签到成功'
      signStatus.message = '您已完成本次课程签到'
      refreshTodayRecords()
    } else {
      ElMessage.error(response.message || '签到失败，可能不在签到范围内')
    }
  } catch (error) {
    ElMessage.error('签到失败，请重试')
  } finally {
    signing.value = false
  }
}

// 选择课程
function handleCourseSelect(courseId: string) {
  const course = missedCourses.value.find(c => c.id === courseId)
  if (course) {
    makeupForm.description = `${course.missedDate}因`
  }
}

// 提交补签申请
async function handleMakeupSubmit() {
  if (!makeupFormRef.value) return

  await makeupFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      const response = await attendanceApi.applyMakeup(makeupForm)

      if (response.code === 200) {
        ElMessage.success('补签申请已提交，请等待教师审批')
        resetMakeupForm()
      } else {
        ElMessage.error(response.message || '提交失败')
      }
    } catch (error) {
      ElMessage.error('提交失败，请重试')
    }
  })
}

// 重置补签表单
function resetMakeupForm() {
  makeupFormRef.value?.resetFields()
  makeupForm.attachments = []
}

// 刷新今日记录
function refreshTodayRecords() {
  fetchTodayRecords()
}

// 获取记录颜色
function getRecordColor(status: string) {
  const colors: Record<string, string> = {
    normal: '#67C23A',
    late: '#E6A23C',
    absent: '#F56C6C',
    leave: '#909399'
  }
  return colors[status] || '#409EFF'
}

// 获取记录标签类型
function getRecordTagType(status: string) {
  const types: Record<string, string> = {
    normal: 'success',
    late: 'warning',
    absent: 'danger',
    leave: 'info'
  }
  return types[status] || 'primary'
}

// 获取记录状态文本
function getRecordStatusText(status: string) {
  const texts: Record<string, string> = {
    normal: '正常',
    late: '迟到',
    absent: '缺勤',
    leave: '请假'
  }
  return texts[status] || status
}

// 获取签到方式文本
function getSignMethodText(method: string) {
  const texts: Record<string, string> = {
    qrcode: '扫码签到',
    code: '签到码',
    location: '定位签到',
    makeup: '补签'
  }
  return texts[method] || method
}

// 获取进度条颜色
function getProgressColor(percentage: number) {
  if (percentage >= 90) return '#67C23A'
  if (percentage >= 80) return '#409EFF'
  if (percentage >= 70) return '#E6A23C'
  return '#F56C6C'
}

// 定时器
let timer: any = null

// 组件挂载
onMounted(() => {
  getCurrentCourse()
  fetchTodayRecords()
  fetchMissedCourses()
  fetchMonthStats()

  // 定时刷新当前课程
  timer = setInterval(() => {
    getCurrentCourse()
  }, 60000) // 每分钟刷新一次
})

// 组件卸载
onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }

  // 停止扫码
  if (scannerActive.value) {
    stopQRScanner()
  }
})
</script>

<style lang="scss" scoped>
.sign-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

// 签到状态卡片
.sign-status-card {
  margin-bottom: 20px;

  .status-content {
    display: flex;
    align-items: center;
    gap: 30px;

    .status-icon {
      width: 100px;
      height: 100px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;

      &.success {
        background: linear-gradient(135deg, #67C23A 0%, #85CE61 100%);
        color: #fff;
      }

      &.warning {
        background: linear-gradient(135deg, #E6A23C 0%, #F5C963 100%);
        color: #fff;
      }

      &.info {
        background: linear-gradient(135deg, #909399 0%, #B1B3B8 100%);
        color: #fff;
      }
    }

    .status-info {
      flex: 1;

      h2 {
        font-size: 24px;
        margin: 0 0 10px 0;
      }

      p {
        color: #909399;
        margin: 0 0 15px 0;
      }

      .course-info {
        padding: 15px;
        background: #f5f7fa;
        border-radius: 8px;
      }
    }
  }
}

// 签到方式卡片
.sign-methods-card {
  margin-bottom: 20px;

  // 扫码容器
  .qrcode-container {
    min-height: 300px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;

    .scanner-inactive {
      text-align: center;

      .tips {
        margin-top: 20px;
        color: #909399;
      }
    }

    .scanner-active {
      width: 100%;
      text-align: center;

      .scanner-view {
        width: 300px;
        height: 300px;
        margin: 0 auto 20px;
        border: 2px solid #409EFF;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        background: #f5f7fa;

        .scanner-placeholder {
          text-align: center;

          p {
            margin-top: 10px;
            color: #909399;
          }
        }
      }
    }
  }

  // 签到码容器
  .code-container {
    max-width: 400px;
    margin: 0 auto;
    padding: 20px 0;

    .tips {
      text-align: center;
      color: #909399;
      margin-top: 20px;
    }
  }

  // 定位容器
  .location-container {
    padding: 20px 0;

    .location-info {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 15px;
      background: #f5f7fa;
      border-radius: 8px;
      margin-bottom: 20px;
    }

    .location-map {
      .map-placeholder {
        height: 200px;
        background: #f5f7fa;
        border-radius: 8px;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        border: 1px dashed #dcdfe6;

        p {
          margin-top: 10px;
          color: #909399;
          font-size: 12px;
        }
      }
    }

    .tips {
      text-align: center;
      color: #909399;
      margin-top: 20px;
    }
  }

  // 补签容器
  .makeup-container {
    padding: 20px 0;
  }
}

// 今日记录卡片
.today-records-card {
  margin-bottom: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .record-content {
    .record-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15px;

      h4 {
        margin: 0;
        font-size: 16px;
      }
    }

    .late-info {
      margin-top: 10px;
    }
  }
}

// 统计卡片
.statistics-card {
  .stat-item {
    text-align: center;
    padding: 20px 0;
  }

  .attendance-chart {
    margin-top: 30px;
    padding: 20px;

    :deep(.el-progress__text) {
      .progress-text {
        font-size: 16px;
        font-weight: 600;
      }
    }
  }
}

// 响应式
@media screen and (max-width: 768px) {
  .sign-container {
    padding: 10px;
  }

  .sign-status-card {
    .status-content {
      flex-direction: column;
      text-align: center;

      .status-info {
        width: 100%;
      }
    }
  }

  .qrcode-container {
    .scanner-active {
      .scanner-view {
        width: 250px;
        height: 250px;
      }
    }
  }
}
</style>
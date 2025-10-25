<template>
  <div class="selection-container">
    <!-- 选课统计卡片 -->
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-icon blue">
                <el-icon><BookFilled /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-value">{{ stats.totalSelected }}</div>
                <div class="stats-label">已选课程</div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-icon green">
                <el-icon><Coin /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-value">{{ stats.totalCredits }}</div>
                <div class="stats-label">已选学分</div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-icon orange">
                <el-icon><TrendCharts /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-value">{{ stats.requiredCredits }}/{{ stats.minCredits }}</div>
                <div class="stats-label">必修/最低学分</div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-icon purple">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-value">{{ remainingDays }}天</div>
                <div class="stats-label">选课剩余时间</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 选课规则提示 -->
    <el-alert
      v-if="selectionRules.show"
      :title="selectionRules.title"
      :type="selectionRules.type"
      :description="selectionRules.description"
      show-icon
      :closable="false"
      class="selection-rules"
    />

    <!-- Tab切换 -->
    <el-tabs v-model="activeTab" class="selection-tabs">
      <!-- 已选课程 -->
      <el-tab-pane label="已选课程" name="selected">
        <div class="tab-content">
          <!-- 搜索筛选 -->
          <div class="filter-bar">
            <el-row :gutter="20">
              <el-col :xs="24" :sm="12" :md="8">
                <el-input
                  v-model="searchKeyword"
                  placeholder="搜索课程名称、教师、课程代码"
                  clearable
                  @keyup.enter="handleSearch"
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
              </el-col>

              <el-col :xs="24" :sm="12" :md="6">
                <el-select
                  v-model="filterSemester"
                  placeholder="选择学期"
                  clearable
                  @change="handleSearch"
                >
                  <el-option label="全部学期" value="" />
                  <el-option label="2025春季" value="2025-1" />
                  <el-option label="2024秋季" value="2024-2" />
                </el-select>
              </el-col>

              <el-col :xs="24" :sm="12" :md="6">
                <el-select
                  v-model="filterStatus"
                  placeholder="选课状态"
                  clearable
                  @change="handleSearch"
                >
                  <el-option label="全部状态" value="" />
                  <el-option label="选课成功" value="success" />
                  <el-option label="待抽签" value="pending" />
                  <el-option label="退选" value="dropped" />
                </el-select>
              </el-col>

              <el-col :xs="24" :sm="12" :md="4">
                <el-button type="primary" @click="exportSelection">
                  <el-icon><Download /></el-icon>导出选课单
                </el-button>
              </el-col>
            </el-row>
          </div>

          <!-- 已选课程列表 -->
          <div v-loading="loading" class="course-list">
            <el-table
              :data="selectedCourses"
              style="width: 100%"
              @selection-change="handleSelectionChange"
              row-key="id"
            >
              <el-table-column type="selection" width="55" />
              <el-table-column prop="courseCode" label="课程代码" width="120" />
              <el-table-column prop="courseName" label="课程名称" min-width="200">
                <template #default="{ row }">
                  <div class="course-name-cell">
                    <span>{{ row.courseName }}</span>
                    <el-tag
                      v-if="row.isRequired"
                      type="danger"
                      size="small"
                      style="margin-left: 8px"
                    >
                      必修
                    </el-tag>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="teacherName" label="授课教师" width="100" />
              <el-table-column prop="credit" label="学分" width="80" align="center" />
              <el-table-column label="上课时间" width="180">
                <template #default="{ row }">
                  {{ formatSchedule(row.schedule) }}
                </template>
              </el-table-column>
              <el-table-column prop="location" label="上课地点" width="120" />
              <el-table-column label="选课状态" width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="getStatusType(row.status)">
                    {{ getStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150" fixed="right">
                <template #default="{ row }">
                  <el-button
                    v-if="row.status === 'success' && !row.isRequired"
                    type="danger"
                    size="small"
                    @click="handleDrop(row)"
                  >
                    退课
                  </el-button>
                  <el-button
                    v-if="row.status === 'pending'"
                    type="warning"
                    size="small"
                    @click="handleWithdraw(row)"
                  >
                    取消申请
                  </el-button>
                  <el-button
                    type="primary"
                    size="small"
                    text
                    @click="showDetail(row)"
                  >
                    详情
                  </el-button>
                </template>
              </el-table-column>
            </el-table>

            <!-- 空状态 -->
            <el-empty
              v-if="!loading && selectedCourses.length === 0"
              description="暂未选择任何课程"
            >
              <el-button type="primary" @click="goToCourseList">
                去选课
              </el-button>
            </el-empty>
          </div>

          <!-- 批量操作 -->
          <div v-if="multipleSelection.length > 0" class="batch-actions">
            <el-space>
              <span>已选择 {{ multipleSelection.length }} 门课程</span>
              <el-button
                type="danger"
                size="small"
                @click="handleBatchDrop"
              >
                批量退课
              </el-button>
              <el-button size="small" @click="clearSelection">
                取消选择
              </el-button>
            </el-space>
          </div>
        </div>
      </el-tab-pane>

      <!-- 可选课程 -->
      <el-tab-pane label="可选课程" name="available">
        <div class="tab-content">
          <!-- 快速筛选 -->
          <div class="quick-filter">
            <el-tag
              v-for="tag in quickFilterTags"
              :key="tag.value"
              :type="currentFilter === tag.value ? 'primary' : 'info'"
              effect="plain"
              style="margin-right: 10px; margin-bottom: 10px; cursor: pointer"
              @click="handleQuickFilter(tag.value)"
            >
              {{ tag.label }}
            </el-tag>
          </div>

          <!-- 可选课程列表 -->
          <div v-loading="loading" class="available-list">
            <el-row :gutter="20">
              <el-col
                v-for="course in availableCourses"
                :key="course.id"
                :xs="24"
                :sm="12"
                :md="8"
                :lg="6"
                style="margin-bottom: 20px"
              >
                <el-card class="course-card" :body-style="{ padding: '0' }">
                  <!-- 课程类别标签 -->
                  <div class="course-category">
                    <el-tag :type="getCategoryType(course.categoryId)">
                      {{ course.categoryName }}
                    </el-tag>
                  </div>

                  <!-- 课程信息 -->
                  <div class="course-content">
                    <h4 class="course-title">{{ course.courseName }}</h4>
                    <p class="course-code">{{ course.courseCode }}</p>

                    <div class="course-meta">
                      <div class="meta-item">
                        <el-icon><User /></el-icon>
                        <span>{{ course.teacherName }}</span>
                      </div>
                      <div class="meta-item">
                        <el-icon><Coin /></el-icon>
                        <span>{{ course.credit }}学分</span>
                      </div>
                    </div>

                    <div class="course-schedule">
                      <el-icon><Clock /></el-icon>
                      <span>{{ formatSchedule(course.schedule) }}</span>
                    </div>

                    <div class="course-capacity">
                      <span>已选/容量：{{ course.enrolledCount }}/{{ course.capacity }}</span>
                      <el-progress
                        :percentage="getCapacityPercentage(course)"
                        :color="getProgressColor(course)"
                      />
                    </div>

                    <!-- 冲突检测 -->
                    <el-alert
                      v-if="course.hasConflict"
                      title="时间冲突"
                      type="warning"
                      :closable="false"
                      show-icon
                      style="margin-top: 10px"
                    >
                      与已选课程"{{ course.conflictCourseName }}"时间冲突
                    </el-alert>

                    <!-- 操作按钮 -->
                    <div class="course-actions">
                      <el-button
                        type="primary"
                        size="small"
                        :disabled="course.enrolledCount >= course.capacity || course.hasConflict"
                        @click="handleSelect(course)"
                      >
                        {{ getSelectButtonText(course) }}
                      </el-button>
                      <el-button
                        size="small"
                        @click="showDetail(course)"
                      >
                        查看详情
                      </el-button>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>

            <!-- 空状态 -->
            <el-empty
              v-if="!loading && availableCourses.length === 0"
              description="暂无可选课程"
            />
          </div>

          <!-- 分页 -->
          <div v-if="availableCourses.length > 0" class="pagination-container">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[12, 24, 48]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handlePageChange"
            />
          </div>
        </div>
      </el-tab-pane>

      <!-- 选课冲突检测 -->
      <el-tab-pane label="冲突检测" name="conflicts">
        <div class="tab-content">
          <div class="conflict-detection">
            <!-- 检测说明 -->
            <el-alert
              title="冲突检测说明"
              type="info"
              :closable="false"
              show-icon
              style="margin-bottom: 20px"
            >
              系统会自动检测您选择的课程是否存在时间冲突、学分超限等问题
            </el-alert>

            <!-- 检测结果 -->
            <div v-loading="checkingConflicts" class="conflict-results">
              <!-- 时间冲突 -->
              <el-card v-if="conflicts.time.length > 0" class="conflict-card">
                <template #header>
                  <div class="card-header">
                    <span><el-icon><Warning /></el-icon> 时间冲突</span>
                    <el-tag type="danger">{{ conflicts.time.length }}项</el-tag>
                  </div>
                </template>
                <div
                  v-for="(conflict, index) in conflicts.time"
                  :key="index"
                  class="conflict-item"
                >
                  <el-row :gutter="20" align="middle">
                    <el-col :span="10">
                      <div class="course-info">
                        <strong>{{ conflict.course1.courseName }}</strong>
                        <p>{{ formatSchedule(conflict.course1.schedule) }}</p>
                      </div>
                    </el-col>
                    <el-col :span="4" style="text-align: center">
                      <el-icon color="#F56C6C" :size="24"><WarningFilled /></el-icon>
                    </el-col>
                    <el-col :span="10">
                      <div class="course-info">
                        <strong>{{ conflict.course2.courseName }}</strong>
                        <p>{{ formatSchedule(conflict.course2.schedule) }}</p>
                      </div>
                    </el-col>
                  </el-row>
                  <el-divider v-if="index < conflicts.time.length - 1" />
                </div>
              </el-card>

              <!-- 学分限制 -->
              <el-card v-if="conflicts.credit.show" class="conflict-card">
                <template #header>
                  <div class="card-header">
                    <span><el-icon><InfoFilled /></el-icon> 学分提醒</span>
                    <el-tag :type="conflicts.credit.type">
                      {{ conflicts.credit.message }}
                    </el-tag>
                  </div>
                </template>
                <div class="credit-info">
                  <el-row :gutter="20">
                    <el-col :span="8">
                      <el-statistic
                        title="已选学分"
                        :value="conflicts.credit.current"
                        suffix="学分"
                      />
                    </el-col>
                    <el-col :span="8">
                      <el-statistic
                        title="最高限制"
                        :value="conflicts.credit.max"
                        suffix="学分"
                      />
                    </el-col>
                    <el-col :span="8">
                      <el-statistic
                        title="剩余可选"
                        :value="conflicts.credit.remaining"
                        suffix="学分"
                        :value-style="{ color: conflicts.credit.remaining > 0 ? '#67C23A' : '#F56C6C' }"
                      />
                    </el-col>
                  </el-row>
                </div>
              </el-card>

              <!-- 无冲突 -->
              <el-result
                v-if="conflicts.time.length === 0 && !conflicts.credit.show"
                icon="success"
                title="检测通过"
                sub-title="您选择的课程没有任何冲突"
              />
            </div>

            <!-- 操作按钮 -->
            <div class="conflict-actions">
              <el-button type="primary" @click="recheckConflicts">
                <el-icon><Refresh /></el-icon>重新检测
              </el-button>
              <el-button @click="resolveConflicts">
                <el-icon><Tools /></el-icon>智能解决冲突
              </el-button>
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 课程详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="currentCourse?.courseName"
      width="800px"
    >
      <div v-if="currentCourse" class="course-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="课程代码">
            {{ currentCourse.courseCode }}
          </el-descriptions-item>
          <el-descriptions-item label="课程类别">
            {{ currentCourse.categoryName }}
          </el-descriptions-item>
          <el-descriptions-item label="学分">
            {{ currentCourse.credit }}
          </el-descriptions-item>
          <el-descriptions-item label="学时">
            {{ currentCourse.hours }}
          </el-descriptions-item>
          <el-descriptions-item label="授课教师">
            {{ currentCourse.teacherName }}
          </el-descriptions-item>
          <el-descriptions-item label="开课学院">
            {{ currentCourse.collegeName }}
          </el-descriptions-item>
          <el-descriptions-item label="上课时间" :span="2">
            {{ formatSchedule(currentCourse.schedule) }}
          </el-descriptions-item>
          <el-descriptions-item label="上课地点" :span="2">
            {{ currentCourse.location || '待定' }}
          </el-descriptions-item>
          <el-descriptions-item label="先修课程" :span="2">
            {{ currentCourse.prerequisites || '无' }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="course-description">
          <h4>课程简介</h4>
          <p>{{ currentCourse.description || '暂无课程简介' }}</p>
        </div>

        <div class="course-outline">
          <h4>考核方式</h4>
          <p>{{ currentCourse.assessment || '平时成绩30% + 期末考试70%' }}</p>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button
          v-if="currentCourse && !currentCourse.isEnrolled"
          type="primary"
          :disabled="currentCourse.enrolledCount >= currentCourse.capacity"
          @click="handleSelectFromDetail"
        >
          选择此课程
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 选课管理页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生选课管理，包括已选课程查看、退课、可选课程浏览、冲突检测等功能
 */

import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { enrollmentApi, courseApi } from '@smart-campus/common'
import {
  Search,
  Download,
  BookFilled,
  Coin,
  TrendCharts,
  Clock,
  User,
  Warning,
  WarningFilled,
  InfoFilled,
  Refresh,
  Tools,
  Star,
  StarFilled
} from '@element-plus/icons-vue'

const router = useRouter()

// 响应式状态
const loading = ref(false)
const checkingConflicts = ref(false)
const activeTab = ref('selected')
const searchKeyword = ref('')
const filterSemester = ref('')
const filterStatus = ref('')
const currentFilter = ref('all')
const detailDialogVisible = ref(false)
const currentCourse = ref<any>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

// 选课统计
const stats = reactive({
  totalSelected: 0,
  totalCredits: 0,
  requiredCredits: 0,
  minCredits: 20,
  maxCredits: 30
})

// 选课规则
const selectionRules = reactive({
  show: true,
  type: 'info' as const,
  title: '选课提醒',
  description: '本学期选课时间：2025年2月20日 - 3月5日。每学期选课学分范围：20-30学分，必修课程必须选择。'
})

// 已选课程
const selectedCourses = ref<any[]>([])
const multipleSelection = ref<any[]>([])

// 可选课程
const availableCourses = ref<any[]>([])

// 冲突检测
const conflicts = reactive({
  time: [] as any[],
  credit: {
    show: false,
    type: 'info' as const,
    message: '',
    current: 0,
    max: 30,
    remaining: 0
  }
})

// 快速筛选标签
const quickFilterTags = [
  { label: '全部课程', value: 'all' },
  { label: '必修课程', value: 'required' },
  { label: '专业选修', value: 'major' },
  { label: '公共选修', value: 'public' },
  { label: '通识教育', value: 'general' }
]

// 计算剩余选课天数
const remainingDays = computed(() => {
  const endDate = new Date('2025-03-05')
  const today = new Date()
  const diff = Math.ceil((endDate.getTime() - today.getTime()) / (1000 * 60 * 60 * 24))
  return Math.max(0, diff)
})

// 获取已选课程
async function fetchSelectedCourses() {
  loading.value = true
  try {
    const response = await enrollmentApi.getMyEnrollments()

    if (response.code === 200) {
      selectedCourses.value = response.data || []

      // 更新统计信息
      stats.totalSelected = selectedCourses.value.length
      stats.totalCredits = selectedCourses.value.reduce((sum, course) => sum + course.credit, 0)
      stats.requiredCredits = selectedCourses.value
        .filter(course => course.isRequired)
        .reduce((sum, course) => sum + course.credit, 0)

      // 检测冲突
      await checkConflicts()
    }
  } catch (error) {
    console.error('获取已选课程失败:', error)
    ElMessage.error('获取已选课程失败')
  } finally {
    loading.value = false
  }
}

// 获取可选课程
async function fetchAvailableCourses() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      filter: currentFilter.value,
      keyword: searchKeyword.value
    }

    const response = await enrollmentApi.getAvailableCourses(params)

    if (response.code === 200) {
      availableCourses.value = response.data.records || []
      total.value = response.data.total || 0

      // 标记冲突课程
      await markConflictCourses()
    }
  } catch (error) {
    console.error('获取可选课程失败:', error)
    ElMessage.error('获取可选课程失败')
  } finally {
    loading.value = false
  }
}

// 检测冲突
async function checkConflicts() {
  checkingConflicts.value = true
  try {
    const response = await enrollmentApi.checkConflicts()

    if (response.code === 200) {
      conflicts.time = response.data.timeConflicts || []

      // 学分检测
      const current = stats.totalCredits
      const remaining = stats.maxCredits - current

      if (current > stats.maxCredits) {
        conflicts.credit.show = true
        conflicts.credit.type = 'danger'
        conflicts.credit.message = '学分超限'
      } else if (current < stats.minCredits) {
        conflicts.credit.show = true
        conflicts.credit.type = 'warning'
        conflicts.credit.message = '学分不足'
      } else if (remaining <= 5) {
        conflicts.credit.show = true
        conflicts.credit.type = 'warning'
        conflicts.credit.message = '学分接近上限'
      } else {
        conflicts.credit.show = false
      }

      conflicts.credit.current = current
      conflicts.credit.remaining = remaining
    }
  } catch (error) {
    console.error('检测冲突失败:', error)
  } finally {
    checkingConflicts.value = false
  }
}

// 标记冲突课程
async function markConflictCourses() {
  const selectedSchedules = selectedCourses.value.map(c => c.schedule)

  availableCourses.value.forEach(course => {
    course.hasConflict = selectedSchedules.some(schedule =>
      hasScheduleConflict(schedule, course.schedule)
    )

    if (course.hasConflict) {
      const conflictCourse = selectedCourses.value.find(c =>
        hasScheduleConflict(c.schedule, course.schedule)
      )
      course.conflictCourseName = conflictCourse?.courseName
    }
  })
}

// 判断课程时间是否冲突
function hasScheduleConflict(schedule1: string, schedule2: string): boolean {
  // 简单判断：如果两个课程的时间字符串有重叠就认为冲突
  // 实际应该解析时间段进行精确判断
  if (!schedule1 || !schedule2) return false

  const slots1 = schedule1.split(',')
  const slots2 = schedule2.split(',')

  return slots1.some(s1 => slots2.includes(s1))
}

// 选课
async function handleSelect(course: any) {
  try {
    await ElMessageBox.confirm(
      `确定要选择课程《${course.courseName}》吗？`,
      '选课确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

    const response = await enrollmentApi.selectCourse(course.id)

    if (response.code === 200) {
      ElMessage.success('选课成功')

      // 刷新列表
      await fetchSelectedCourses()
      await fetchAvailableCourses()
    } else {
      ElMessage.error(response.message || '选课失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('选课失败，请稍后重试')
    }
  }
}

// 退课
async function handleDrop(course: any) {
  try {
    await ElMessageBox.confirm(
      `确定要退选课程《${course.courseName}》吗？退课后需要重新选择。`,
      '退课确认',
      {
        confirmButtonText: '确定退课',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await enrollmentApi.dropCourse(course.enrollmentId)

    if (response.code === 200) {
      ElMessage.success('退课成功')

      // 刷新列表
      await fetchSelectedCourses()
      await fetchAvailableCourses()
    } else {
      ElMessage.error(response.message || '退课失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('退课失败，请稍后重试')
    }
  }
}

// 取消选课申请
async function handleWithdraw(course: any) {
  try {
    const response = await enrollmentApi.withdrawApplication(course.enrollmentId)

    if (response.code === 200) {
      ElMessage.success('已取消选课申请')
      await fetchSelectedCourses()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 批量退课
async function handleBatchDrop() {
  try {
    const nonRequiredCourses = multipleSelection.value.filter(c => !c.isRequired)

    if (nonRequiredCourses.length === 0) {
      ElMessage.warning('必修课程不能退选')
      return
    }

    await ElMessageBox.confirm(
      `确定要退选这 ${nonRequiredCourses.length} 门课程吗？`,
      '批量退课确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    // 批量退课API调用
    const ids = nonRequiredCourses.map(c => c.enrollmentId)
    const response = await enrollmentApi.batchDrop(ids)

    if (response.code === 200) {
      ElMessage.success('批量退课成功')
      await fetchSelectedCourses()
      clearSelection()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量退课失败')
    }
  }
}

// 导出选课单
function exportSelection() {
  // TODO: 调用导出API
  ElMessage.info('导出功能开发中')
}

// 智能解决冲突
function resolveConflicts() {
  ElMessage.info('智能冲突解决功能开发中')
}

// 重新检测冲突
function recheckConflicts() {
  checkConflicts()
}

// 显示课程详情
async function showDetail(course: any) {
  try {
    const response = await courseApi.getCourseById(course.id)

    if (response.code === 200) {
      currentCourse.value = {
        ...response.data,
        isEnrolled: course.isEnrolled
      }
      detailDialogVisible.value = true
    }
  } catch (error) {
    ElMessage.error('获取课程详情失败')
  }
}

// 从详情对话框选课
function handleSelectFromDetail() {
  if (currentCourse.value) {
    handleSelect(currentCourse.value)
    detailDialogVisible.value = false
  }
}

// 跳转到课程列表
function goToCourseList() {
  router.push('/course/list')
}

// 搜索
function handleSearch() {
  if (activeTab.value === 'selected') {
    // 前端过滤已选课程
    // 实际应该调用API
  } else {
    fetchAvailableCourses()
  }
}

// 快速筛选
function handleQuickFilter(filter: string) {
  currentFilter.value = filter
  currentPage.value = 1
  fetchAvailableCourses()
}

// 表格选择
function handleSelectionChange(val: any[]) {
  multipleSelection.value = val
}

// 清空选择
function clearSelection() {
  multipleSelection.value = []
}

// 分页变化
function handleSizeChange(val: number) {
  pageSize.value = val
  currentPage.value = 1
  fetchAvailableCourses()
}

function handlePageChange(val: number) {
  currentPage.value = val
  fetchAvailableCourses()
}

// 格式化课程时间
function formatSchedule(schedule: string) {
  if (!schedule) return '时间待定'
  return schedule.replace(/,/g, '、')
}

// 获取状态类型
function getStatusType(status: string) {
  const types: Record<string, string> = {
    success: 'success',
    pending: 'warning',
    dropped: 'info',
    failed: 'danger'
  }
  return types[status] || 'info'
}

// 获取状态文本
function getStatusText(status: string) {
  const texts: Record<string, string> = {
    success: '选课成功',
    pending: '待抽签',
    dropped: '已退选',
    failed: '选课失败'
  }
  return texts[status] || status
}

// 获取类别标签类型
function getCategoryType(categoryId: string) {
  const types: Record<string, string> = {
    '1': 'danger',
    '2': 'warning',
    '3': '',
    '4': 'success',
    '5': 'info'
  }
  return types[categoryId] || 'info'
}

// 获取容量百分比
function getCapacityPercentage(course: any) {
  if (!course.capacity) return 0
  return Math.min(100, Math.round((course.enrolledCount / course.capacity) * 100))
}

// 获取进度条颜色
function getProgressColor(course: any) {
  const percentage = getCapacityPercentage(course)
  if (percentage < 50) return '#67c23a'
  if (percentage < 80) return '#e6a23c'
  if (percentage < 100) return '#f56c6c'
  return '#909399'
}

// 获取选课按钮文本
function getSelectButtonText(course: any) {
  if (course.enrolledCount >= course.capacity) return '已满'
  if (course.hasConflict) return '时间冲突'
  return '选择'
}

// 组件挂载
onMounted(() => {
  fetchSelectedCourses()

  // 如果切换到可选课程tab，加载数据
  if (activeTab.value === 'available') {
    fetchAvailableCourses()
  }
})
</script>

<style lang="scss" scoped>
.selection-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

// 统计卡片
.stats-cards {
  margin-bottom: 20px;

  .stats-card {
    height: 100%;

    .stats-content {
      display: flex;
      align-items: center;
      padding: 10px 0;

      .stats-icon {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 15px;

        .el-icon {
          font-size: 28px;
          color: #fff;
        }

        &.blue {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        }

        &.green {
          background: linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%);
        }

        &.orange {
          background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
        }

        &.purple {
          background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
        }
      }

      .stats-info {
        flex: 1;

        .stats-value {
          font-size: 24px;
          font-weight: 600;
          color: #303133;
        }

        .stats-label {
          font-size: 14px;
          color: #909399;
          margin-top: 5px;
        }
      }
    }
  }
}

// 选课规则提示
.selection-rules {
  margin-bottom: 20px;
}

// Tab内容
.selection-tabs {
  :deep(.el-tabs__content) {
    padding: 0;
  }

  .tab-content {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    margin-top: 20px;
  }
}

// 筛选栏
.filter-bar {
  margin-bottom: 20px;
}

// 快速筛选
.quick-filter {
  margin-bottom: 20px;
}

// 课程列表
.course-list {
  min-height: 400px;

  .course-name-cell {
    display: flex;
    align-items: center;
  }
}

// 批量操作
.batch-actions {
  margin-top: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
}

// 可选课程卡片
.course-card {
  cursor: pointer;
  transition: all 0.3s;
  position: relative;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.1);
  }

  .course-category {
    position: absolute;
    top: 10px;
    right: 10px;
    z-index: 1;
  }

  .course-content {
    padding: 20px;

    .course-title {
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 8px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .course-code {
      font-size: 12px;
      color: #909399;
      margin-bottom: 15px;
    }

    .course-meta {
      margin-bottom: 10px;

      .meta-item {
        display: inline-flex;
        align-items: center;
        margin-right: 15px;
        font-size: 13px;
        color: #606266;

        .el-icon {
          margin-right: 4px;
        }
      }
    }

    .course-schedule {
      display: flex;
      align-items: center;
      font-size: 13px;
      color: #606266;
      margin-bottom: 10px;

      .el-icon {
        margin-right: 4px;
      }
    }

    .course-capacity {
      margin-bottom: 15px;
      font-size: 13px;
      color: #909399;
    }

    .course-actions {
      display: flex;
      gap: 10px;
    }
  }
}

// 冲突检测
.conflict-detection {
  .conflict-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .conflict-item {
      padding: 15px 0;

      .course-info {
        strong {
          display: block;
          margin-bottom: 5px;
        }

        p {
          font-size: 13px;
          color: #909399;
          margin: 0;
        }
      }
    }

    .credit-info {
      padding: 20px 0;
    }
  }

  .conflict-actions {
    margin-top: 20px;
    text-align: center;
  }
}

// 课程详情
.course-detail {
  .course-description,
  .course-outline {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;

    h4 {
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 10px;
      color: #303133;
    }

    p {
      line-height: 1.8;
      color: #606266;
    }
  }
}

// 分页
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

// 响应式适配
@media screen and (max-width: 768px) {
  .selection-container {
    padding: 10px;
  }

  .stats-cards {
    .el-col {
      margin-bottom: 10px;
    }
  }

  .filter-bar {
    .el-col {
      margin-bottom: 10px;
    }
  }

  .conflict-detection {
    .conflict-item {
      .el-row {
        flex-direction: column;

        .el-col {
          width: 100%;
          margin-bottom: 10px;
        }
      }
    }
  }
}
</style>
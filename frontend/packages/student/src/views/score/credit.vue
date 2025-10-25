<template>
  <div class="credit-container">
    <!-- 学分概览 -->
    <div class="credit-overview">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="overview-card">
            <div class="overview-content">
              <div class="overview-icon total">
                <el-icon><Trophy /></el-icon>
              </div>
              <div class="overview-info">
                <div class="overview-value">{{ creditStats.totalEarned }}</div>
                <div class="overview-label">已修学分</div>
                <el-progress
                  :percentage="creditStats.totalProgress"
                  :stroke-width="4"
                  :show-text="false"
                />
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="overview-card">
            <div class="overview-content">
              <div class="overview-icon required">
                <el-icon><Medal /></el-icon>
              </div>
              <div class="overview-info">
                <div class="overview-value">{{ creditStats.requiredEarned }}</div>
                <div class="overview-label">必修学分</div>
                <el-progress
                  :percentage="creditStats.requiredProgress"
                  :stroke-width="4"
                  :show-text="false"
                  status="success"
                />
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="overview-card">
            <div class="overview-content">
              <div class="overview-icon elective">
                <el-icon><Ribbon /></el-icon>
              </div>
              <div class="overview-info">
                <div class="overview-value">{{ creditStats.electiveEarned }}</div>
                <div class="overview-label">选修学分</div>
                <el-progress
                  :percentage="creditStats.electiveProgress"
                  :stroke-width="4"
                  :show-text="false"
                  status="warning"
                />
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="overview-card">
            <div class="overview-content">
              <div class="overview-icon remaining">
                <el-icon><Flag /></el-icon>
              </div>
              <div class="overview-info">
                <div class="overview-value">{{ creditStats.remaining }}</div>
                <div class="overview-label">剩余学分</div>
                <el-progress
                  :percentage="100 - creditStats.totalProgress"
                  :stroke-width="4"
                  :show-text="false"
                  status="exception"
                />
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 毕业要求进度 -->
    <el-card class="graduation-requirements">
      <template #header>
        <div class="card-header">
          <span><el-icon><GraduationCap /></el-icon> 毕业要求进度</span>
          <el-tag :type="graduationStatus.type">
            {{ graduationStatus.text }}
          </el-tag>
        </div>
      </template>

      <div class="requirements-content">
        <!-- 总体进度 -->
        <div class="total-progress">
          <el-progress
            :percentage="graduationProgress"
            :stroke-width="20"
            :color="customColors"
          >
            <span class="progress-text">
              {{ creditStats.totalEarned }} / {{ creditRequirements.total }}
            </span>
          </el-progress>
        </div>

        <!-- 各类学分要求 -->
        <el-row :gutter="20" style="margin-top: 30px">
          <el-col
            v-for="requirement in creditRequirements.details"
            :key="requirement.type"
            :xs="24"
            :sm="12"
            :md="8"
            style="margin-bottom: 20px"
          >
            <div class="requirement-item">
              <div class="requirement-header">
                <span class="requirement-name">{{ requirement.name }}</span>
                <el-tag
                  :type="requirement.completed ? 'success' : 'warning'"
                  size="small"
                >
                  {{ requirement.completed ? '已完成' : '进行中' }}
                </el-tag>
              </div>
              <div class="requirement-progress">
                <el-progress
                  :percentage="requirement.progress"
                  :color="requirement.color"
                />
              </div>
              <div class="requirement-detail">
                <span>已修: {{ requirement.earned }}</span>
                <span>要求: {{ requirement.required }}</span>
                <span>剩余: {{ requirement.remaining }}</span>
              </div>
            </div>
          </el-col>
        </el-row>

        <!-- 毕业预测 -->
        <el-alert
          v-if="graduationPrediction.show"
          :title="graduationPrediction.title"
          :type="graduationPrediction.type"
          :description="graduationPrediction.description"
          show-icon
          :closable="false"
          style="margin-top: 20px"
        />
      </div>
    </el-card>

    <!-- Tab切换 -->
    <el-tabs v-model="activeTab" class="credit-tabs">
      <!-- 学分明细 -->
      <el-tab-pane label="学分明细" name="detail">
        <el-card>
          <div class="tab-toolbar">
            <el-select v-model="filterType" placeholder="筛选类型" clearable>
              <el-option label="全部类型" value="" />
              <el-option label="必修课" value="required" />
              <el-option label="选修课" value="elective" />
              <el-option label="通识课" value="general" />
              <el-option label="实践课" value="practice" />
            </el-select>
            <el-select v-model="filterSemester" placeholder="筛选学期" clearable>
              <el-option label="全部学期" value="" />
              <el-option label="2025春季" value="2025-1" />
              <el-option label="2024秋季" value="2024-2" />
              <el-option label="2024春季" value="2024-1" />
            </el-select>
            <el-button type="primary" @click="exportCreditDetail">
              <el-icon><Download /></el-icon>导出明细
            </el-button>
          </div>

          <el-table :data="creditDetail" stripe style="margin-top: 20px">
            <el-table-column type="index" width="50" />
            <el-table-column prop="courseCode" label="课程代码" width="120" />
            <el-table-column prop="courseName" label="课程名称" min-width="200">
              <template #default="{ row }">
                <div>
                  {{ row.courseName }}
                  <el-tag
                    v-if="row.isRetake"
                    type="danger"
                    size="small"
                    style="margin-left: 8px"
                  >
                    重修
                  </el-tag>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="courseType" label="课程类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getCourseTypeTag(row.courseType)">
                  {{ getCourseTypeText(row.courseType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="credit" label="学分" width="80" align="center">
              <template #default="{ row }">
                <span :style="{ color: row.earned ? '#67C23A' : '#909399' }">
                  {{ row.credit }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="score" label="成绩" width="80" align="center">
              <template #default="{ row }">
                {{ row.score || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="semester" label="学期" width="120">
              <template #default="{ row }">
                {{ formatSemester(row.semester) }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="getCreditStatusType(row.status)">
                  {{ getCreditStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>

          <!-- 学分统计 -->
          <div class="credit-summary">
            <el-row>
              <el-col :span="8">
                <el-statistic title="总学分" :value="creditSummary.total" suffix="分" />
              </el-col>
              <el-col :span="8">
                <el-statistic title="已获得" :value="creditSummary.earned" suffix="分">
                  <template #prefix>
                    <el-icon style="vertical-align: -0.125em">
                      <CircleCheck />
                    </el-icon>
                  </template>
                </el-statistic>
              </el-col>
              <el-col :span="8">
                <el-statistic title="进行中" :value="creditSummary.inProgress" suffix="分">
                  <template #prefix>
                    <el-icon style="vertical-align: -0.125em">
                      <Clock />
                    </el-icon>
                  </template>
                </el-statistic>
              </el-col>
            </el-row>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 培养方案 -->
      <el-tab-pane label="培养方案" name="plan">
        <el-card>
          <div class="cultivation-plan">
            <!-- 培养方案概述 -->
            <div class="plan-overview">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="专业名称">
                  计算机科学与技术
                </el-descriptions-item>
                <el-descriptions-item label="学制">
                  4年
                </el-descriptions-item>
                <el-descriptions-item label="授予学位">
                  工学学士
                </el-descriptions-item>
                <el-descriptions-item label="毕业学分">
                  160学分
                </el-descriptions-item>
                <el-descriptions-item label="方案版本">
                  2021版
                </el-descriptions-item>
                <el-descriptions-item label="生效时间">
                  2021-09-01
                </el-descriptions-item>
              </el-descriptions>
            </div>

            <!-- 课程体系 -->
            <div class="course-system">
              <h4>课程体系结构</h4>
              <el-table :data="courseSystem" stripe show-summary :summary-method="getSummaries">
                <el-table-column prop="category" label="课程类别" width="150" />
                <el-table-column prop="required" label="必修学分" width="120" align="center" />
                <el-table-column prop="elective" label="选修学分" width="120" align="center" />
                <el-table-column prop="total" label="小计" width="100" align="center">
                  <template #default="{ row }">
                    <strong>{{ row.required + row.elective }}</strong>
                  </template>
                </el-table-column>
                <el-table-column prop="percentage" label="占比" width="100" align="center">
                  <template #default="{ row }">
                    {{ ((row.required + row.elective) / 160 * 100).toFixed(1) }}%
                  </template>
                </el-table-column>
                <el-table-column prop="completed" label="已完成" width="100" align="center">
                  <template #default="{ row }">
                    <el-tag :type="row.completed >= row.required + row.elective ? 'success' : 'warning'">
                      {{ row.completed }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="progress" label="完成进度" min-width="150">
                  <template #default="{ row }">
                    <el-progress
                      :percentage="Math.min(100, row.completed / (row.required + row.elective) * 100)"
                      :status="row.completed >= row.required + row.elective ? 'success' : ''"
                    />
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <!-- 学期安排建议 -->
            <div class="semester-arrangement">
              <h4>学期安排建议</h4>
              <el-timeline>
                <el-timeline-item
                  v-for="semester in semesterArrangement"
                  :key="semester.id"
                  :timestamp="semester.name"
                  placement="top"
                  :color="semester.current ? '#409EFF' : '#909399'"
                >
                  <el-card>
                    <div class="semester-content">
                      <div class="semester-courses">
                        <el-tag
                          v-for="course in semester.courses"
                          :key="course"
                          style="margin-right: 10px; margin-bottom: 10px"
                        >
                          {{ course }}
                        </el-tag>
                      </div>
                      <div class="semester-stats">
                        <span>建议学分: {{ semester.suggestedCredit }}</span>
                        <el-divider direction="vertical" />
                        <span>实际学分: {{ semester.actualCredit }}</span>
                        <el-divider direction="vertical" />
                        <span :style="{ color: semester.status === 'completed' ? '#67C23A' : '#E6A23C' }">
                          {{ semester.status === 'completed' ? '已完成' : '进行中' }}
                        </span>
                      </div>
                    </div>
                  </el-card>
                </el-timeline-item>
              </el-timeline>
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 学分预警 -->
      <el-tab-pane label="学分预警" name="warning">
        <el-card>
          <div class="credit-warning">
            <!-- 预警状态 -->
            <el-result
              v-if="!hasWarning"
              icon="success"
              title="学分状态正常"
              sub-title="您的学分进度良好，请继续保持"
            />

            <!-- 预警列表 -->
            <div v-else class="warning-list">
              <el-alert
                v-for="(warning, index) in creditWarnings"
                :key="index"
                :title="warning.title"
                :type="warning.level"
                :description="warning.description"
                show-icon
                :closable="false"
                style="margin-bottom: 15px"
              >
                <template v-if="warning.suggestions" #default>
                  <div class="warning-suggestions">
                    <strong>建议措施：</strong>
                    <ol>
                      <li v-for="(suggestion, idx) in warning.suggestions" :key="idx">
                        {{ suggestion }}
                      </li>
                    </ol>
                  </div>
                </template>
              </el-alert>
            </div>

            <!-- 学分补救计划 -->
            <div v-if="hasWarning" class="remedy-plan">
              <h4>学分补救计划</h4>
              <el-table :data="remedyPlan" stripe>
                <el-table-column prop="semester" label="学期" width="150" />
                <el-table-column prop="courses" label="建议选修课程">
                  <template #default="{ row }">
                    <el-tag
                      v-for="course in row.courses"
                      :key="course"
                      style="margin-right: 10px"
                    >
                      {{ course }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="credits" label="可获学分" width="100" align="center" />
                <el-table-column prop="difficulty" label="难度" width="100" align="center">
                  <template #default="{ row }">
                    <el-rate
                      v-model="row.difficulty"
                      disabled
                      :max="3"
                      :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
                    />
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
/**
 * 学分统计页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生学分统计，包括学分完成进度、毕业要求、培养方案、学分预警等
 */

import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { creditApi } from '@smart-campus/common'
import {
  Trophy,
  Medal,
  Ribbon,
  Flag,
  GraduationCap,
  Download,
  CircleCheck,
  Clock
} from '@element-plus/icons-vue'

// 响应式状态
const activeTab = ref('detail')
const filterType = ref('')
const filterSemester = ref('')

// 学分统计
const creditStats = reactive({
  totalEarned: 98,
  totalRequired: 160,
  totalProgress: 61.25,
  requiredEarned: 72,
  requiredRequired: 100,
  requiredProgress: 72,
  electiveEarned: 26,
  electiveRequired: 40,
  electiveProgress: 65,
  remaining: 62
})

// 毕业状态
const graduationStatus = reactive({
  type: 'warning',
  text: '进行中'
})

// 毕业进度
const graduationProgress = computed(() => {
  return Math.min(100, (creditStats.totalEarned / creditStats.totalRequired * 100))
})

// 自定义进度条颜色
const customColors = [
  { color: '#f56c6c', percentage: 20 },
  { color: '#e6a23c', percentage: 40 },
  { color: '#5cb87a', percentage: 60 },
  { color: '#1989fa', percentage: 80 },
  { color: '#6f7ad3', percentage: 100 }
]

// 学分要求
const creditRequirements = reactive({
  total: 160,
  details: [
    { type: 'required', name: '公共必修', required: 40, earned: 38, remaining: 2, progress: 95, color: '#67C23A', completed: false },
    { type: 'major', name: '专业必修', required: 60, earned: 34, remaining: 26, progress: 56.7, color: '#409EFF', completed: false },
    { type: 'elective', name: '专业选修', required: 30, earned: 18, remaining: 12, progress: 60, color: '#E6A23C', completed: false },
    { type: 'general', name: '通识教育', required: 20, earned: 8, remaining: 12, progress: 40, color: '#F56C6C', completed: false },
    { type: 'practice', name: '实践环节', required: 10, earned: 0, remaining: 10, progress: 0, color: '#909399', completed: false }
  ]
})

// 毕业预测
const graduationPrediction = reactive({
  show: true,
  type: 'info' as const,
  title: '毕业预测',
  description: '按照当前学分获取速度，预计您将在2025年6月顺利毕业。建议每学期选修20-25学分，确保学业进度正常。'
})

// 学分明细
const creditDetail = ref<any[]>([])

// 学分汇总
const creditSummary = reactive({
  total: 110,
  earned: 98,
  inProgress: 12
})

// 课程体系
const courseSystem = ref([
  { category: '公共基础课', required: 30, elective: 10, completed: 38 },
  { category: '专业基础课', required: 40, elective: 0, completed: 28 },
  { category: '专业核心课', required: 30, elective: 0, completed: 6 },
  { category: '专业选修课', required: 0, elective: 30, completed: 18 },
  { category: '通识教育课', required: 10, elective: 10, completed: 8 },
  { category: '实践环节', required: 10, elective: 0, completed: 0 }
])

// 学期安排
const semesterArrangement = ref([
  {
    id: 1,
    name: '第一学年-秋季',
    courses: ['高等数学I', '程序设计基础', '大学英语I', '思想政治I'],
    suggestedCredit: 20,
    actualCredit: 20,
    status: 'completed',
    current: false
  },
  {
    id: 2,
    name: '第一学年-春季',
    courses: ['高等数学II', '数据结构', '大学英语II', '离散数学'],
    suggestedCredit: 22,
    actualCredit: 22,
    status: 'completed',
    current: false
  },
  {
    id: 3,
    name: '第二学年-秋季',
    courses: ['操作系统', '计算机组成', '概率论', '数据库原理'],
    suggestedCredit: 24,
    actualCredit: 24,
    status: 'completed',
    current: false
  },
  {
    id: 4,
    name: '第二学年-春季',
    courses: ['计算机网络', '软件工程', '算法设计', 'Web开发'],
    suggestedCredit: 24,
    actualCredit: 22,
    status: 'completed',
    current: false
  },
  {
    id: 5,
    name: '第三学年-秋季',
    courses: ['人工智能', '编译原理', '信息安全', '移动开发'],
    suggestedCredit: 22,
    actualCredit: 10,
    status: 'in_progress',
    current: true
  }
])

// 是否有预警
const hasWarning = ref(true)

// 学分预警
const creditWarnings = ref([
  {
    level: 'warning',
    title: '通识教育学分不足',
    description: '您的通识教育学分仅完成8学分，距离毕业要求还差12学分。',
    suggestions: [
      '下学期建议选修2-3门通识课程',
      '关注学校开设的在线通识课程',
      '可以选择暑期学校的通识课程'
    ]
  },
  {
    level: 'error',
    title: '实践环节未开始',
    description: '您还未获得任何实践环节学分，这可能影响您的毕业进度。',
    suggestions: [
      '尽快联系导师确定实习单位',
      '参加学院组织的实践项目',
      '提前准备毕业设计选题'
    ]
  },
  {
    level: 'info',
    title: '专业选修进度偏慢',
    description: '专业选修课完成度为60%，建议加快选修进度。',
    suggestions: [
      '查看下学期开设的专业选修课',
      '优先选择与职业规划相关的课程'
    ]
  }
])

// 补救计划
const remedyPlan = ref([
  {
    semester: '2025春季学期',
    courses: ['人机交互', '大数据技术', '云计算'],
    credits: 9,
    difficulty: 2
  },
  {
    semester: '2025秋季学期',
    courses: ['机器学习', '分布式系统', '软件测试'],
    credits: 9,
    difficulty: 3
  },
  {
    semester: '2026春季学期',
    courses: ['毕业实习', '毕业设计'],
    credits: 10,
    difficulty: 2
  }
])

// 获取学分明细
async function fetchCreditDetail() {
  try {
    const response = await creditApi.getCreditDetail({
      type: filterType.value,
      semester: filterSemester.value
    })

    if (response.code === 200) {
      creditDetail.value = response.data || []
    }
  } catch (error) {
    console.error('获取学分明细失败:', error)
    ElMessage.error('获取学分明细失败')
  }
}

// 导出学分明细
function exportCreditDetail() {
  ElMessage.success('正在导出学分明细...')
  // TODO: 调用导出API
}

// 格式化学期
function formatSemester(semester: string) {
  const map: Record<string, string> = {
    '2025-1': '2025春',
    '2024-2': '2024秋',
    '2024-1': '2024春',
    '2023-2': '2023秋'
  }
  return map[semester] || semester
}

// 获取课程类型标签
function getCourseTypeTag(type: string) {
  const tags: Record<string, string> = {
    required: 'danger',
    elective: 'warning',
    general: 'success',
    practice: 'info'
  }
  return tags[type] || ''
}

// 获取课程类型文本
function getCourseTypeText(type: string) {
  const texts: Record<string, string> = {
    required: '必修',
    elective: '选修',
    general: '通识',
    practice: '实践'
  }
  return texts[type] || type
}

// 获取学分状态类型
function getCreditStatusType(status: string) {
  const types: Record<string, string> = {
    earned: 'success',
    in_progress: 'warning',
    failed: 'danger',
    planned: 'info'
  }
  return types[status] || 'info'
}

// 获取学分状态文本
function getCreditStatusText(status: string) {
  const texts: Record<string, string> = {
    earned: '已获得',
    in_progress: '进行中',
    failed: '未通过',
    planned: '计划中'
  }
  return texts[status] || status
}

// 表格合计
function getSummaries(param: any) {
  const { columns, data } = param
  const sums: string[] = []

  columns.forEach((column: any, index: number) => {
    if (index === 0) {
      sums[index] = '合计'
      return
    }

    if (['required', 'elective', 'completed'].includes(column.property)) {
      const values = data.map((item: any) => Number(item[column.property]))
      if (!values.every((value: number) => isNaN(value))) {
        sums[index] = values.reduce((prev: number, curr: number) => {
          const value = Number(curr)
          if (!isNaN(value)) {
            return prev + curr
          } else {
            return prev
          }
        }, 0).toString()
      } else {
        sums[index] = ''
      }
    } else if (column.property === 'total') {
      sums[index] = '160'
    } else {
      sums[index] = ''
    }
  })

  return sums
}

// 组件挂载
onMounted(() => {
  fetchCreditDetail()
})
</script>

<style lang="scss" scoped>
.credit-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

// 学分概览
.credit-overview {
  margin-bottom: 20px;

  .overview-card {
    height: 100%;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.1);
    }

    .overview-content {
      display: flex;
      align-items: center;

      .overview-icon {
        width: 60px;
        height: 60px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 15px;

        .el-icon {
          font-size: 28px;
          color: #fff;
        }

        &.total {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        }

        &.required {
          background: linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%);
        }

        &.elective {
          background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
        }

        &.remaining {
          background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
        }
      }

      .overview-info {
        flex: 1;

        .overview-value {
          font-size: 28px;
          font-weight: 600;
          color: #303133;
        }

        .overview-label {
          font-size: 14px;
          color: #909399;
          margin: 5px 0;
        }
      }
    }
  }
}

// 毕业要求
.graduation-requirements {
  margin-bottom: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }

  .requirements-content {
    .total-progress {
      :deep(.el-progress__text) {
        .progress-text {
          font-size: 16px;
          font-weight: 600;
        }
      }
    }

    .requirement-item {
      padding: 15px;
      background: #f5f7fa;
      border-radius: 8px;

      .requirement-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 10px;

        .requirement-name {
          font-weight: 600;
        }
      }

      .requirement-progress {
        margin-bottom: 10px;
      }

      .requirement-detail {
        display: flex;
        justify-content: space-between;
        font-size: 12px;
        color: #909399;
      }
    }
  }
}

// Tab内容
.credit-tabs {
  :deep(.el-tabs__content) {
    padding: 0;
  }

  .tab-toolbar {
    display: flex;
    gap: 10px;
    margin-bottom: 20px;
  }

  .credit-summary {
    margin-top: 20px;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;
  }

  .cultivation-plan {
    .plan-overview {
      margin-bottom: 30px;
    }

    .course-system,
    .semester-arrangement {
      margin-top: 30px;

      h4 {
        font-size: 16px;
        font-weight: 600;
        margin-bottom: 15px;
      }
    }

    .semester-content {
      .semester-courses {
        margin-bottom: 15px;
      }

      .semester-stats {
        font-size: 14px;
        color: #606266;
      }
    }
  }

  .credit-warning {
    .warning-suggestions {
      margin-top: 10px;
      padding-top: 10px;
      border-top: 1px dashed #e4e7ed;

      ol {
        margin: 5px 0 0 20px;
        padding: 0;

        li {
          margin: 5px 0;
        }
      }
    }

    .remedy-plan {
      margin-top: 30px;
      padding-top: 30px;
      border-top: 1px solid #ebeef5;

      h4 {
        font-size: 16px;
        font-weight: 600;
        margin-bottom: 15px;
      }
    }
  }
}

// 响应式
@media screen and (max-width: 768px) {
  .credit-container {
    padding: 10px;
  }

  .tab-toolbar {
    flex-direction: column;

    .el-select,
    .el-button {
      width: 100%;
    }
  }
}
</style>
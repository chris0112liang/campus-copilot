<template>
  <div class="score-query-container">
    <!-- 成绩统计卡片 -->
    <div class="score-stats">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card">
            <el-statistic title="累计GPA" :value="stats.totalGPA" :precision="2">
              <template #suffix>
                <el-tag
                  :type="getGPAType(stats.totalGPA)"
                  size="small"
                  style="margin-left: 5px"
                >
                  {{ getGPALevel(stats.totalGPA) }}
                </el-tag>
              </template>
            </el-statistic>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card">
            <el-statistic title="平均分" :value="stats.avgScore" :precision="1">
              <template #suffix>分</template>
            </el-statistic>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card">
            <el-statistic title="年级排名" :value="stats.gradeRank">
              <template #suffix>
                <span style="font-size: 14px">/ {{ stats.gradeTotal }}</span>
              </template>
            </el-statistic>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card class="stats-card">
            <el-statistic title="已修课程" :value="stats.courseCount">
              <template #suffix>门</template>
            </el-statistic>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 查询条件 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="学期">
          <el-select
            v-model="searchForm.semester"
            placeholder="选择学期"
            clearable
            @change="handleSearch"
          >
            <el-option label="全部学期" value="" />
            <el-option label="2025春季学期" value="2025-1" />
            <el-option label="2024秋季学期" value="2024-2" />
            <el-option label="2024春季学期" value="2024-1" />
            <el-option label="2023秋季学期" value="2023-2" />
            <el-option label="2023春季学期" value="2023-1" />
          </el-select>
        </el-form-item>

        <el-form-item label="课程类型">
          <el-select
            v-model="searchForm.courseType"
            placeholder="选择类型"
            clearable
            @change="handleSearch"
          >
            <el-option label="全部类型" value="" />
            <el-option label="必修课" value="required" />
            <el-option label="选修课" value="elective" />
            <el-option label="公共课" value="public" />
            <el-option label="专业课" value="major" />
          </el-select>
        </el-form-item>

        <el-form-item label="成绩状态">
          <el-select
            v-model="searchForm.status"
            placeholder="选择状态"
            clearable
            @change="handleSearch"
          >
            <el-option label="全部状态" value="" />
            <el-option label="已发布" value="published" />
            <el-option label="待发布" value="pending" />
            <el-option label="补考" value="makeup" />
            <el-option label="重修" value="retake" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
          <el-button type="success" @click="exportScores">
            <el-icon><Download /></el-icon>导出成绩单
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 成绩列表 -->
    <el-card class="score-list-card">
      <template #header>
        <div class="card-header">
          <span>成绩列表</span>
          <el-radio-group v-model="viewMode" size="small">
            <el-radio-button value="table">表格视图</el-radio-button>
            <el-radio-button value="card">卡片视图</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <!-- 表格视图 -->
      <div v-if="viewMode === 'table'" v-loading="loading">
        <el-table
          :data="scoreList"
          stripe
          style="width: 100%"
          @sort-change="handleSortChange"
        >
          <el-table-column type="index" width="50" />
          <el-table-column prop="courseCode" label="课程代码" width="120" />
          <el-table-column prop="courseName" label="课程名称" min-width="200">
            <template #default="{ row }">
              <div class="course-name-cell">
                <span>{{ row.courseName }}</span>
                <el-tag
                  v-if="row.courseType === 'required'"
                  type="danger"
                  size="small"
                  style="margin-left: 8px"
                >
                  必修
                </el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="semester" label="学期" width="120">
            <template #default="{ row }">
              {{ formatSemester(row.semester) }}
            </template>
          </el-table-column>
          <el-table-column prop="credit" label="学分" width="80" align="center" />
          <el-table-column
            prop="score"
            label="成绩"
            width="100"
            align="center"
            sortable="custom"
          >
            <template #default="{ row }">
              <el-tag
                :type="getScoreType(row.score)"
                size="large"
                effect="plain"
              >
                {{ row.score }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="gradePoint" label="绩点" width="80" align="center">
            <template #default="{ row }">
              <span :style="{ color: getGradePointColor(row.gradePoint) }">
                {{ row.gradePoint }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="成绩构成" width="200">
            <template #default="{ row }">
              <div class="score-composition">
                <el-tooltip content="平时成绩" placement="top">
                  <span>平时: {{ row.regularScore || '-' }}</span>
                </el-tooltip>
                <el-divider direction="vertical" />
                <el-tooltip content="期中成绩" placement="top">
                  <span>期中: {{ row.midtermScore || '-' }}</span>
                </el-tooltip>
                <el-divider direction="vertical" />
                <el-tooltip content="期末成绩" placement="top">
                  <span>期末: {{ row.finalScore || '-' }}</span>
                </el-tooltip>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="teacherName" label="任课教师" width="100" />
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="small"
                text
                @click="showScoreDetail(row)"
              >
                详情
              </el-button>
              <el-button
                v-if="row.status === 'published'"
                size="small"
                text
                @click="printScore(row)"
              >
                打印
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </div>
      </div>

      <!-- 卡片视图 -->
      <div v-else-if="viewMode === 'card'" v-loading="loading" class="card-view">
        <el-row :gutter="20">
          <el-col
            v-for="score in scoreList"
            :key="score.id"
            :xs="24"
            :sm="12"
            :md="8"
            :lg="6"
            style="margin-bottom: 20px"
          >
            <el-card class="score-card" :body-style="{ padding: '0' }">
              <!-- 成绩标签 -->
              <div class="score-header" :class="getScoreClass(score.score)">
                <div class="score-value">{{ score.score }}</div>
                <div class="score-label">分数</div>
              </div>

              <!-- 课程信息 -->
              <div class="score-body">
                <h4 class="course-name">{{ score.courseName }}</h4>
                <p class="course-code">{{ score.courseCode }}</p>

                <el-descriptions :column="1" size="small">
                  <el-descriptions-item label="学期">
                    {{ formatSemester(score.semester) }}
                  </el-descriptions-item>
                  <el-descriptions-item label="学分">
                    {{ score.credit }}
                  </el-descriptions-item>
                  <el-descriptions-item label="绩点">
                    <span :style="{ color: getGradePointColor(score.gradePoint) }">
                      {{ score.gradePoint }}
                    </span>
                  </el-descriptions-item>
                  <el-descriptions-item label="教师">
                    {{ score.teacherName }}
                  </el-descriptions-item>
                </el-descriptions>

                <!-- 成绩构成进度条 -->
                <div class="score-breakdown">
                  <div class="breakdown-title">成绩构成</div>
                  <el-progress
                    :percentage="score.regularScore || 0"
                    :stroke-width="6"
                    format="平时"
                  />
                  <el-progress
                    :percentage="score.midtermScore || 0"
                    :stroke-width="6"
                    format="期中"
                    status="warning"
                  />
                  <el-progress
                    :percentage="score.finalScore || 0"
                    :stroke-width="6"
                    format="期末"
                    status="success"
                  />
                </div>

                <!-- 操作按钮 -->
                <div class="score-actions">
                  <el-button size="small" @click="showScoreDetail(score)">
                    查看详情
                  </el-button>
                  <el-button
                    v-if="score.status === 'published'"
                    size="small"
                    @click="printScore(score)"
                  >
                    打印成绩
                  </el-button>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 空状态 -->
        <el-empty
          v-if="scoreList.length === 0"
          description="暂无成绩数据"
        />
      </div>
    </el-card>

    <!-- 学期成绩汇总 -->
    <el-card class="semester-summary-card">
      <template #header>
        <span>学期成绩汇总</span>
      </template>

      <el-table :data="semesterSummary" stripe>
        <el-table-column prop="semester" label="学期" width="150">
          <template #default="{ row }">
            {{ formatSemester(row.semester) }}
          </template>
        </el-table-column>
        <el-table-column prop="courseCount" label="课程数" width="100" align="center" />
        <el-table-column prop="totalCredit" label="总学分" width="100" align="center" />
        <el-table-column prop="avgScore" label="平均分" width="100" align="center">
          <template #default="{ row }">
            <span :style="{ color: getScoreColor(row.avgScore) }">
              {{ row.avgScore.toFixed(1) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="gpa" label="学期GPA" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getGPAType(row.gpa)">
              {{ row.gpa.toFixed(2) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rank" label="年级排名" width="120" align="center">
          <template #default="{ row }">
            {{ row.rank }} / {{ row.total }}
          </template>
        </el-table-column>
        <el-table-column label="排名变化" width="100" align="center">
          <template #default="{ row }">
            <div v-if="row.rankChange !== 0" class="rank-change">
              <el-icon v-if="row.rankChange > 0" color="#67C23A">
                <Top />
              </el-icon>
              <el-icon v-else color="#F56C6C">
                <Bottom />
              </el-icon>
              <span>{{ Math.abs(row.rankChange) }}</span>
            </div>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" @click="viewSemesterDetail(row)">
              查看明细
            </el-button>
            <el-button size="small" @click="compareSemester(row)">
              对比
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 成绩详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="`成绩详情 - ${currentScore?.courseName}`"
      width="700px"
    >
      <div v-if="currentScore" class="score-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="课程代码">
            {{ currentScore.courseCode }}
          </el-descriptions-item>
          <el-descriptions-item label="课程名称">
            {{ currentScore.courseName }}
          </el-descriptions-item>
          <el-descriptions-item label="学期">
            {{ formatSemester(currentScore.semester) }}
          </el-descriptions-item>
          <el-descriptions-item label="课程类型">
            {{ getCourseTypeText(currentScore.courseType) }}
          </el-descriptions-item>
          <el-descriptions-item label="学分">
            {{ currentScore.credit }}
          </el-descriptions-item>
          <el-descriptions-item label="学时">
            {{ currentScore.hours }}
          </el-descriptions-item>
          <el-descriptions-item label="任课教师">
            {{ currentScore.teacherName }}
          </el-descriptions-item>
          <el-descriptions-item label="考试时间">
            {{ currentScore.examTime || '未安排' }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 成绩明细 -->
        <div class="score-detail-section">
          <h4>成绩明细</h4>
          <el-table :data="currentScore.scoreDetails" border>
            <el-table-column prop="item" label="考核项目" />
            <el-table-column prop="weight" label="权重">
              <template #default="{ row }">
                {{ row.weight }}%
              </template>
            </el-table-column>
            <el-table-column prop="fullScore" label="满分" />
            <el-table-column prop="score" label="得分" />
            <el-table-column prop="weightedScore" label="加权分">
              <template #default="{ row }">
                {{ (row.score * row.weight / 100).toFixed(1) }}
              </template>
            </el-table-column>
          </el-table>

          <!-- 总分计算 -->
          <div class="total-score">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-statistic title="最终成绩" :value="currentScore.score" />
              </el-col>
              <el-col :span="8">
                <el-statistic title="绩点" :value="currentScore.gradePoint" :precision="1" />
              </el-col>
              <el-col :span="8">
                <el-statistic title="班级排名" :value="currentScore.classRank">
                  <template #suffix>
                    <span style="font-size: 14px">/ {{ currentScore.classTotal }}</span>
                  </template>
                </el-statistic>
              </el-col>
            </el-row>
          </div>
        </div>

        <!-- 教师评语 -->
        <div v-if="currentScore.comment" class="teacher-comment">
          <h4>教师评语</h4>
          <el-alert :closable="false">
            {{ currentScore.comment }}
          </el-alert>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="printScoreDetail">
          <el-icon><Printer /></el-icon>打印
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 成绩查询页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生成绩查询，包括学期成绩、成绩分析、GPA计算等功能
 */

import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { scoreApi } from '@smart-campus/common'
import {
  Search,
  Refresh,
  Download,
  Printer,
  Top,
  Bottom
} from '@element-plus/icons-vue'

// 响应式状态
const loading = ref(false)
const viewMode = ref('table')
const detailDialogVisible = ref(false)
const currentScore = ref<any>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 统计数据
const stats = reactive({
  totalGPA: 3.65,
  avgScore: 85.5,
  gradeRank: 28,
  gradeTotal: 156,
  courseCount: 42
})

// 搜索表单
const searchForm = reactive({
  semester: '',
  courseType: '',
  status: ''
})

// 成绩列表
const scoreList = ref<any[]>([])

// 学期汇总
const semesterSummary = ref<any[]>([])

// 获取成绩列表
async function fetchScoreList() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      ...searchForm
    }

    const response = await scoreApi.getMyScores(params)

    if (response.code === 200) {
      scoreList.value = response.data.records || []
      total.value = response.data.total || 0

      // 模拟添加成绩详情数据
      scoreList.value.forEach(score => {
        score.scoreDetails = [
          { item: '平时成绩', weight: 30, fullScore: 100, score: score.regularScore || 0 },
          { item: '期中考试', weight: 20, fullScore: 100, score: score.midtermScore || 0 },
          { item: '期末考试', weight: 50, fullScore: 100, score: score.finalScore || 0 }
        ]
        score.classRank = Math.floor(Math.random() * 40) + 1
        score.classTotal = 45
      })
    }
  } catch (error) {
    console.error('获取成绩失败:', error)
    ElMessage.error('获取成绩失败')
  } finally {
    loading.value = false
  }
}

// 获取学期汇总
async function fetchSemesterSummary() {
  try {
    const response = await scoreApi.getSemesterSummary()

    if (response.code === 200) {
      semesterSummary.value = response.data || []

      // 模拟排名变化
      semesterSummary.value.forEach((item, index) => {
        if (index > 0) {
          item.rankChange = Math.floor(Math.random() * 10) - 5
        } else {
          item.rankChange = 0
        }
      })
    }
  } catch (error) {
    console.error('获取学期汇总失败:', error)
  }
}

// 获取统计数据
async function fetchStats() {
  try {
    const response = await scoreApi.getScoreStats()

    if (response.code === 200) {
      Object.assign(stats, response.data)
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

// 搜索
function handleSearch() {
  currentPage.value = 1
  fetchScoreList()
}

// 重置
function handleReset() {
  searchForm.semester = ''
  searchForm.courseType = ''
  searchForm.status = ''
  handleSearch()
}

// 导出成绩单
async function exportScores() {
  try {
    await ElMessageBox.confirm(
      '请选择导出格式',
      '导出成绩单',
      {
        distinguishCancelAndClose: true,
        confirmButtonText: 'Excel',
        cancelButtonText: 'PDF'
      }
    )

    // 导出Excel
    ElMessage.success('正在导出Excel格式成绩单...')
    // TODO: 调用导出API
  } catch (action) {
    if (action === 'cancel') {
      // 导出PDF
      ElMessage.success('正在导出PDF格式成绩单...')
      // TODO: 调用导出API
    }
  }
}

// 显示成绩详情
function showScoreDetail(score: any) {
  currentScore.value = score
  detailDialogVisible.value = true
}

// 打印成绩
function printScore(score: any) {
  ElMessage.info('打印功能开发中')
}

// 打印成绩详情
function printScoreDetail() {
  window.print()
}

// 查看学期明细
function viewSemesterDetail(semester: any) {
  searchForm.semester = semester.semester
  handleSearch()
}

// 对比学期
function compareSemester(semester: any) {
  ElMessage.info('学期对比功能开发中')
}

// 排序变化
function handleSortChange({ column, prop, order }: any) {
  console.log('排序:', prop, order)
  // TODO: 实现排序逻辑
}

// 分页变化
function handleSizeChange(val: number) {
  pageSize.value = val
  currentPage.value = 1
  fetchScoreList()
}

function handlePageChange(val: number) {
  currentPage.value = val
  fetchScoreList()
}

// 格式化学期
function formatSemester(semester: string) {
  const map: Record<string, string> = {
    '2025-1': '2025春季学期',
    '2024-2': '2024秋季学期',
    '2024-1': '2024春季学期',
    '2023-2': '2023秋季学期',
    '2023-1': '2023春季学期'
  }
  return map[semester] || semester
}

// 获取成绩类型
function getScoreType(score: number) {
  if (score >= 90) return 'success'
  if (score >= 80) return 'primary'
  if (score >= 70) return 'warning'
  if (score >= 60) return 'info'
  return 'danger'
}

// 获取成绩颜色
function getScoreColor(score: number) {
  if (score >= 90) return '#67C23A'
  if (score >= 80) return '#409EFF'
  if (score >= 70) return '#E6A23C'
  if (score >= 60) return '#909399'
  return '#F56C6C'
}

// 获取成绩样式类
function getScoreClass(score: number) {
  if (score >= 90) return 'excellent'
  if (score >= 80) return 'good'
  if (score >= 70) return 'medium'
  if (score >= 60) return 'pass'
  return 'fail'
}

// 获取绩点颜色
function getGradePointColor(gradePoint: number) {
  if (gradePoint >= 4.0) return '#67C23A'
  if (gradePoint >= 3.5) return '#409EFF'
  if (gradePoint >= 3.0) return '#E6A23C'
  if (gradePoint >= 2.5) return '#909399'
  return '#F56C6C'
}

// 获取GPA类型
function getGPAType(gpa: number) {
  if (gpa >= 4.0) return 'success'
  if (gpa >= 3.5) return 'primary'
  if (gpa >= 3.0) return 'warning'
  if (gpa >= 2.5) return 'info'
  return 'danger'
}

// 获取GPA等级
function getGPALevel(gpa: number) {
  if (gpa >= 4.0) return '优秀'
  if (gpa >= 3.5) return '良好'
  if (gpa >= 3.0) return '中等'
  if (gpa >= 2.5) return '及格'
  return '不及格'
}

// 获取状态类型
function getStatusType(status: string) {
  const types: Record<string, string> = {
    published: 'success',
    pending: 'warning',
    makeup: 'danger',
    retake: 'info'
  }
  return types[status] || 'info'
}

// 获取状态文本
function getStatusText(status: string) {
  const texts: Record<string, string> = {
    published: '已发布',
    pending: '待发布',
    makeup: '补考',
    retake: '重修'
  }
  return texts[status] || status
}

// 获取课程类型文本
function getCourseTypeText(type: string) {
  const texts: Record<string, string> = {
    required: '必修课',
    elective: '选修课',
    public: '公共课',
    major: '专业课'
  }
  return texts[type] || type
}

// 组件挂载
onMounted(() => {
  fetchScoreList()
  fetchSemesterSummary()
  fetchStats()
})
</script>

<style lang="scss" scoped>
.score-query-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

// 统计卡片
.score-stats {
  margin-bottom: 20px;

  .stats-card {
    height: 100%;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.1);
    }
  }
}

// 搜索卡片
.search-card {
  margin-bottom: 20px;
}

// 成绩列表卡片
.score-list-card {
  margin-bottom: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .course-name-cell {
    display: flex;
    align-items: center;
  }

  .score-composition {
    font-size: 12px;
    color: #909399;
  }

  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}

// 卡片视图
.card-view {
  .score-card {
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.1);
    }

    .score-header {
      padding: 20px;
      text-align: center;
      color: #fff;

      &.excellent {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }

      &.good {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }

      &.medium {
        background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
      }

      &.pass {
        background: linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%);
      }

      &.fail {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }

      .score-value {
        font-size: 36px;
        font-weight: 600;
      }

      .score-label {
        font-size: 14px;
        margin-top: 5px;
      }
    }

    .score-body {
      padding: 20px;

      .course-name {
        font-size: 16px;
        font-weight: 600;
        margin-bottom: 5px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .course-code {
        font-size: 12px;
        color: #909399;
        margin-bottom: 15px;
      }

      .score-breakdown {
        margin-top: 15px;
        padding-top: 15px;
        border-top: 1px solid #ebeef5;

        .breakdown-title {
          font-size: 14px;
          font-weight: 600;
          margin-bottom: 10px;
        }

        .el-progress {
          margin-bottom: 8px;
        }
      }

      .score-actions {
        margin-top: 15px;
        padding-top: 15px;
        border-top: 1px solid #ebeef5;
        display: flex;
        gap: 10px;
      }
    }
  }
}

// 学期汇总卡片
.semester-summary-card {
  .rank-change {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 4px;
  }
}

// 成绩详情
.score-detail {
  .score-detail-section {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;

    h4 {
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 15px;
    }

    .total-score {
      margin-top: 20px;
      padding: 20px;
      background: #f5f7fa;
      border-radius: 8px;
    }
  }

  .teacher-comment {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;

    h4 {
      font-size: 16px;
      font-weight: 600;
      margin-bottom: 15px;
    }
  }
}

// 响应式适配
@media screen and (max-width: 768px) {
  .score-query-container {
    padding: 10px;
  }

  .search-card {
    :deep(.el-form) {
      .el-form-item {
        display: block;
        margin-bottom: 10px;
      }
    }
  }
}
</style>
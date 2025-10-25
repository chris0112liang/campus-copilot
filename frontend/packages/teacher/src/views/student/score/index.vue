<template>
  <div class="student-score-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="选择课程">
          <el-select
            v-model="searchForm.courseId"
            placeholder="请选择课程"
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
        <el-form-item label="考试类型">
          <el-select v-model="searchForm.examType" placeholder="全部" clearable>
            <el-option label="期中考试" value="midterm" />
            <el-option label="期末考试" value="final" />
            <el-option label="平时成绩" value="regular" />
            <el-option label="实验成绩" value="lab" />
            <el-option label="课程设计" value="design" />
          </el-select>
        </el-form-item>
        <el-form-item label="成绩范围">
          <el-input-number v-model="searchForm.minScore" :min="0" :max="100" placeholder="最低分" />
          <span style="margin: 0 5px;">-</span>
          <el-input-number v-model="searchForm.maxScore" :min="0" :max="100" placeholder="最高分" />
        </el-form-item>
        <el-form-item label="学生姓名">
          <el-input
            v-model="searchForm.studentName"
            placeholder="请输入姓名"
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
    </el-card>

    <!-- 统计分析 -->
    <el-row :gutter="20" class="analysis-row">
      <!-- 成绩分布图 -->
      <el-col :xs="24" :sm="12" :md="12" :lg="12">
        <el-card class="chart-card">
          <template #header>
            <span>成绩分布</span>
          </template>
          <div id="distribution-chart" style="height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 成绩统计 -->
      <el-col :xs="24" :sm="12" :md="12" :lg="12">
        <el-card class="stats-card">
          <template #header>
            <span>成绩统计</span>
          </template>
          <div class="stats-content">
            <div class="stat-item">
              <span class="stat-label">最高分：</span>
              <span class="stat-value highlight">{{ scoreStats.max }}分</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">最低分：</span>
              <span class="stat-value">{{ scoreStats.min }}分</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">平均分：</span>
              <span class="stat-value">{{ scoreStats.avg }}分</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">及格率：</span>
              <span class="stat-value">{{ scoreStats.passRate }}%</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">优秀率：</span>
              <span class="stat-value">{{ scoreStats.excellentRate }}%</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">标准差：</span>
              <span class="stat-value">{{ scoreStats.stdDev }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 成绩列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>成绩明细</span>
          <div>
            <el-button @click="handleAnalysis" :icon="DataAnalysis">
              成绩分析
            </el-button>
            <el-button @click="handleExport" :icon="Download">
              导出成绩
            </el-button>
          </div>
        </div>
      </template>

      <!-- 成绩表格 -->
      <el-table
        :data="scoreList"
        v-loading="loading"
        border
        stripe
        :default-sort="{ prop: 'score', order: 'descending' }"
        @sort-change="handleSortChange"
        style="width: 100%"
      >
        <el-table-column type="index" label="排名" width="60" />
        <el-table-column prop="studentNo" label="学号" width="100" />
        <el-table-column prop="studentName" label="姓名" width="100">
          <template #default="{ row }">
            <el-link type="primary" @click="handleViewStudent(row)">
              {{ row.studentName }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="courseName" label="课程" min-width="150" />
        <el-table-column prop="examType" label="考试类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ getExamTypeLabel(row.examType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="score" label="成绩" width="80" align="center" sortable>
          <template #default="{ row }">
            <span :class="getScoreClass(row.score)">{{ row.score }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="grade" label="等级" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getGradeType(row.grade)" size="small">
              {{ row.grade }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="gpa" label="绩点" width="80" align="center">
          <template #default="{ row }">
            {{ calculateGPA(row.score) }}
          </template>
        </el-table-column>
        <el-table-column prop="examDate" label="考试时间" width="110" />
        <el-table-column prop="inputTime" label="录入时间" width="160" />
        <el-table-column prop="remark" label="备注" min-width="150">
          <template #default="{ row }">
            <span v-if="row.remark">{{ row.remark }}</span>
            <span v-else class="no-remark">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              link
              @click="handleEdit(row)"
            >
              修改
            </el-button>
            <el-button
              type="primary"
              size="small"
              link
              @click="handleViewHistory(row)"
            >
              历史
            </el-button>
            <el-button
              type="primary"
              size="small"
              link
              @click="handleCompare(row)"
            >
              对比
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 成绩修改对话框 -->
    <el-dialog
      v-model="editDialog"
      title="修改成绩"
      width="500px"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
      >
        <el-form-item label="学生姓名">
          <el-input :value="editForm.studentName" disabled />
        </el-form-item>
        <el-form-item label="课程名称">
          <el-input :value="editForm.courseName" disabled />
        </el-form-item>
        <el-form-item label="考试类型">
          <el-input :value="getExamTypeLabel(editForm.examType)" disabled />
        </el-form-item>
        <el-form-item label="成绩" prop="score">
          <el-input-number
            v-model="editForm.score"
            :min="0"
            :max="100"
            :step="0.5"
            :precision="1"
          />
        </el-form-item>
        <el-form-item label="修改原因" prop="reason">
          <el-input
            v-model="editForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请说明修改原因"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editDialog = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">确定修改</el-button>
      </template>
    </el-dialog>

    <!-- 成绩对比对话框 -->
    <el-dialog
      v-model="compareDialog"
      title="成绩对比"
      width="900px"
    >
      <div class="compare-content">
        <!-- 选择对比学生 -->
        <div class="compare-select">
          <el-select
            v-model="compareStudents"
            multiple
            placeholder="请选择要对比的学生（最多5个）"
            style="width: 100%;"
            :multiple-limit="5"
          >
            <el-option
              v-for="student in studentOptions"
              :key="student.id"
              :label="student.name"
              :value="student.id"
            />
          </el-select>
          <el-button
            type="primary"
            @click="handleLoadCompareData"
            :icon="Refresh"
            style="margin-left: 10px;"
          >
            加载对比
          </el-button>
        </div>

        <!-- 对比图表 -->
        <div id="compare-chart" style="height: 400px; margin-top: 20px;"></div>
      </div>
    </el-dialog>

    <!-- 成绩历史对话框 -->
    <el-dialog
      v-model="historyDialog"
      title="成绩修改历史"
      width="800px"
    >
      <el-timeline>
        <el-timeline-item
          v-for="(record, index) in historyRecords"
          :key="index"
          :timestamp="record.time"
          placement="top"
        >
          <el-card>
            <div>
              <strong>{{ record.operator }}</strong> 修改了成绩
            </div>
            <div style="margin-top: 5px;">
              原成绩：<span class="old-score">{{ record.oldScore }}分</span> →
              新成绩：<span class="new-score">{{ record.newScore }}分</span>
            </div>
            <div style="margin-top: 5px; color: #909399;">
              修改原因：{{ record.reason }}
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { scoreApi, courseApi, useUserStore } from '@smart-campus/common'
import {
  Search,
  Refresh,
  Download,
  DataAnalysis
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const userStore = useUserStore()

// 搜索表单
const searchForm = reactive({
  courseId: null as number | null,
  examType: '',
  minScore: null as number | null,
  maxScore: null as number | null,
  studentName: ''
})

// 分页参数
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 成绩统计
const scoreStats = reactive({
  max: 0,
  min: 0,
  avg: 0,
  passRate: 0,
  excellentRate: 0,
  stdDev: 0
})

// 列表数据
const scoreList = ref<any[]>([])
const loading = ref(false)

// 课程列表
const courseList = ref<any[]>([])

// 图表实例
let distributionChart: echarts.ECharts | null = null
let compareChart: echarts.ECharts | null = null

// 修改对话框
const editDialog = ref(false)
const editFormRef = ref()
const editForm = reactive({
  id: 0,
  studentName: '',
  courseName: '',
  examType: '',
  score: 0,
  reason: ''
})

const editRules = {
  score: [
    { required: true, message: '请输入成绩', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请说明修改原因', trigger: 'blur' }
  ]
}

// 对比对话框
const compareDialog = ref(false)
const compareStudents = ref<number[]>([])
const studentOptions = ref<any[]>([])

// 历史记录对话框
const historyDialog = ref(false)
const historyRecords = ref<any[]>([])

// 获取考试类型标签
const getExamTypeLabel = (type: string) => {
  const map: Record<string, string> = {
    midterm: '期中考试',
    final: '期末考试',
    regular: '平时成绩',
    lab: '实验成绩',
    design: '课程设计'
  }
  return map[type] || type
}

// 获取成绩样式
const getScoreClass = (score: number) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-pass'
  return 'score-fail'
}

// 获取等级类型
const getGradeType = (grade: string) => {
  const map: Record<string, string> = {
    A: 'success',
    B: 'primary',
    C: 'warning',
    D: 'warning',
    F: 'danger'
  }
  return map[grade] || 'info'
}

// 计算绩点
const calculateGPA = (score: number) => {
  if (score >= 90) return '4.0'
  if (score >= 85) return '3.7'
  if (score >= 82) return '3.3'
  if (score >= 78) return '3.0'
  if (score >= 75) return '2.7'
  if (score >= 72) return '2.3'
  if (score >= 68) return '2.0'
  if (score >= 64) return '1.5'
  if (score >= 60) return '1.0'
  return '0.0'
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

// 获取成绩列表
const fetchScoreList = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size,
      teacherId: userStore.userInfo?.id
    }

    if (searchForm.courseId) params.courseId = searchForm.courseId
    if (searchForm.examType) params.examType = searchForm.examType
    if (searchForm.studentName) params.studentName = searchForm.studentName
    if (searchForm.minScore !== null) params.minScore = searchForm.minScore
    if (searchForm.maxScore !== null) params.maxScore = searchForm.maxScore

    const response = await scoreApi.pageScores(params)

    if (response.code === 200 && response.data) {
      scoreList.value = response.data.records.map((score: any) => ({
        ...score,
        examDate: score.examDate || '2025-10-10',
        inputTime: score.createTime || score.inputTime,
        grade: calculateGrade(score.score)
      }))
      pagination.total = response.data.total

      // 更新统计
      updateStatistics()

      // 更新图表
      updateCharts()
    }
  } catch (error) {
    console.error('获取成绩列表失败:', error)

    // 使用模拟数据
    scoreList.value = [
      {
        id: 1,
        studentId: 101,
        studentNo: '2021001',
        studentName: '张三',
        className: '计科2101',
        courseName: '程序设计基础',
        examType: 'final',
        score: 95,
        grade: 'A',
        examDate: '2025-10-10',
        inputTime: '2025-10-12 10:30:00',
        remark: '表现优秀'
      },
      {
        id: 2,
        studentId: 102,
        studentNo: '2021002',
        studentName: '李四',
        className: '计科2101',
        courseName: '程序设计基础',
        examType: 'final',
        score: 82,
        grade: 'B',
        examDate: '2025-10-10',
        inputTime: '2025-10-12 10:30:00',
        remark: ''
      }
    ]
    pagination.total = 2
    updateStatistics()
    updateCharts()
  } finally {
    loading.value = false
  }
}

// 计算等级
const calculateGrade = (score: number) => {
  if (score >= 90) return 'A'
  if (score >= 80) return 'B'
  if (score >= 70) return 'C'
  if (score >= 60) return 'D'
  return 'F'
}

// 更新统计
const updateStatistics = () => {
  if (scoreList.value.length === 0) {
    scoreStats.max = 0
    scoreStats.min = 0
    scoreStats.avg = 0
    scoreStats.passRate = 0
    scoreStats.excellentRate = 0
    scoreStats.stdDev = 0
    return
  }

  const scores = scoreList.value.map(s => s.score)
  scoreStats.max = Math.max(...scores)
  scoreStats.min = Math.min(...scores)
  scoreStats.avg = Math.round(scores.reduce((a, b) => a + b, 0) / scores.length * 10) / 10

  const passCount = scores.filter(s => s >= 60).length
  const excellentCount = scores.filter(s => s >= 90).length
  scoreStats.passRate = Math.round(passCount / scores.length * 100)
  scoreStats.excellentRate = Math.round(excellentCount / scores.length * 100)

  // 计算标准差
  const mean = scoreStats.avg
  const squareDiffs = scores.map(s => Math.pow(s - mean, 2))
  const avgSquareDiff = squareDiffs.reduce((a, b) => a + b, 0) / scores.length
  scoreStats.stdDev = Math.round(Math.sqrt(avgSquareDiff) * 10) / 10
}

// 初始化图表
const initCharts = () => {
  const distributionDom = document.getElementById('distribution-chart')
  if (distributionDom) {
    distributionChart = echarts.init(distributionDom)
  }
}

// 更新图表
const updateCharts = () => {
  if (!distributionChart) return

  // 计算分布
  const ranges = [
    { name: '90-100分', min: 90, max: 100 },
    { name: '80-89分', min: 80, max: 89 },
    { name: '70-79分', min: 70, max: 79 },
    { name: '60-69分', min: 60, max: 69 },
    { name: '60分以下', min: 0, max: 59 }
  ]

  const distribution = ranges.map(range => ({
    name: range.name,
    value: scoreList.value.filter(s => s.score >= range.min && s.score <= range.max).length
  }))

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}人 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: '20',
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: false
      },
      data: distribution
    }]
  }

  distributionChart.setOption(option)
}

// 课程改变
const handleCourseChange = () => {
  fetchScoreList()
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchScoreList()
}

// 重置
const handleReset = () => {
  searchForm.courseId = null
  searchForm.examType = ''
  searchForm.minScore = null
  searchForm.maxScore = null
  searchForm.studentName = ''
  handleSearch()
}

// 排序改变
const handleSortChange = (sort: any) => {
  // 处理排序逻辑
}

// 成绩分析
const handleAnalysis = () => {
  ElMessage.info('生成成绩分析报告...')
}

// 导出成绩
const handleExport = () => {
  ElMessage.info('正在导出成绩...')
}

// 查看学生
const handleViewStudent = (row: any) => {
  ElMessage.info(`查看${row.studentName}的详细信息`)
}

// 修改成绩
const handleEdit = (row: any) => {
  editForm.id = row.id
  editForm.studentName = row.studentName
  editForm.courseName = row.courseName
  editForm.examType = row.examType
  editForm.score = row.score
  editForm.reason = ''
  editDialog.value = true
}

// 提交修改
const submitEdit = async () => {
  const valid = await editFormRef.value?.validate()
  if (!valid) return

  try {
    const response = await scoreApi.updateScore(editForm.id, {
      score: editForm.score,
      reason: editForm.reason,
      operatorId: userStore.userInfo?.id,
      operatorName: userStore.userInfo?.nickname || userStore.userInfo?.username
    })

    if (response.code === 200) {
      ElMessage.success('成绩修改成功')
      editDialog.value = false
      fetchScoreList()
    }
  } catch (error) {
    ElMessage.error('修改失败')
  }
}

// 查看历史
const handleViewHistory = (row: any) => {
  // 模拟历史记录
  historyRecords.value = [
    {
      time: '2025-10-12 10:30:00',
      operator: '张老师',
      oldScore: 85,
      newScore: 95,
      reason: '试卷重新批改，发现批改错误'
    },
    {
      time: '2025-10-11 15:20:00',
      operator: '张老师',
      oldScore: 0,
      newScore: 85,
      reason: '初次录入成绩'
    }
  ]
  historyDialog.value = true
}

// 成绩对比
const handleCompare = (row: any) => {
  // 加载学生选项
  studentOptions.value = scoreList.value.map(s => ({
    id: s.studentId,
    name: s.studentName
  }))

  compareStudents.value = [row.studentId]
  compareDialog.value = true

  nextTick(() => {
    const compareDom = document.getElementById('compare-chart')
    if (compareDom) {
      compareChart = echarts.init(compareDom)
      handleLoadCompareData()
    }
  })
}

// 加载对比数据
const handleLoadCompareData = () => {
  if (!compareChart) return

  // 模拟对比数据
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['期中考试', '期末考试', '平时成绩']
    },
    xAxis: {
      type: 'category',
      data: compareStudents.value.map(id => {
        const student = scoreList.value.find(s => s.studentId === id)
        return student?.studentName || ''
      })
    },
    yAxis: {
      type: 'value',
      name: '成绩',
      min: 0,
      max: 100
    },
    series: [
      {
        name: '期中考试',
        type: 'bar',
        data: [85, 78, 92, 88, 76]
      },
      {
        name: '期末考试',
        type: 'bar',
        data: [95, 82, 88, 90, 85]
      },
      {
        name: '平时成绩',
        type: 'bar',
        data: [90, 85, 95, 92, 88]
      }
    ]
  }

  compareChart.setOption(option)
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.size = size
  fetchScoreList()
}

// 页码改变
const handlePageChange = (page: number) => {
  pagination.page = page
  fetchScoreList()
}

// 初始化
onMounted(async () => {
  await fetchCourseList()
  await fetchScoreList()
  await nextTick()
  initCharts()
})
</script>

<style scoped lang="scss">
.student-score-container {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;

    .search-form {
      .el-form-item {
        margin-bottom: 0;
      }
    }
  }

  .analysis-row {
    margin-bottom: 20px;

    .stats-card {
      height: 100%;

      .stats-content {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 15px;

        .stat-item {
          display: flex;
          align-items: center;
          padding: 10px;
          background: #f5f7fa;
          border-radius: 4px;

          .stat-label {
            color: #909399;
            margin-right: 10px;
          }

          .stat-value {
            font-size: 18px;
            font-weight: 600;
            color: #303133;

            &.highlight {
              color: #409eff;
            }
          }
        }
      }
    }
  }

  .list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .score-excellent {
      color: #67c23a;
      font-weight: 600;
    }

    .score-good {
      color: #409eff;
      font-weight: 600;
    }

    .score-pass {
      color: #e6a23c;
    }

    .score-fail {
      color: #f56c6c;
    }

    .no-remark {
      color: #c0c4cc;
    }

    .pagination-container {
      display: flex;
      justify-content: center;
      padding: 20px 0;
    }
  }

  // 对比对话框
  .compare-content {
    .compare-select {
      display: flex;
      align-items: center;
    }
  }

  // 历史记录
  .old-score {
    color: #f56c6c;
    text-decoration: line-through;
  }

  .new-score {
    color: #67c23a;
    font-weight: 600;
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .student-score-container {
    padding: 10px;

    .analysis-row {
      .el-col {
        margin-bottom: 10px;
      }
    }
  }
}
</style>
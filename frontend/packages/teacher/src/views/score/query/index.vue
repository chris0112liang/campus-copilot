<template>
  <div class="score-query-container">
    <!-- 查询条件 -->
    <el-card class="filter-card">
      <el-form :model="queryForm" ref="queryFormRef" inline>
        <el-form-item label="学期">
          <el-select v-model="queryForm.semester" placeholder="请选择学期">
            <el-option label="2024-2025学年第二学期" value="2024-2025-2" />
            <el-option label="2024-2025学年第一学期" value="2024-2025-1" />
            <el-option label="2023-2024学年第二学期" value="2023-2024-2" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程">
          <el-select v-model="queryForm.courseId" placeholder="请选择课程">
            <el-option label="全部课程" value="" />
            <el-option label="程序设计基础" value="1" />
            <el-option label="数据结构" value="2" />
            <el-option label="算法设计与分析" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="queryForm.classId" placeholder="请选择班级">
            <el-option label="全部班级" value="" />
            <el-option label="计科2101" value="1" />
            <el-option label="软件2102" value="2" />
            <el-option label="计科2001" value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="学生">
          <el-input v-model="queryForm.studentName" placeholder="学生姓名/学号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery" :icon="Search">查询</el-button>
          <el-button @click="handleReset" :icon="RefreshRight">重置</el-button>
          <el-button type="success" @click="handleExport" :icon="Download">导出</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 成绩列表 -->
    <el-card class="table-card">
      <el-table :data="scoreList" style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="studentNo" label="学号" width="100" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="courseName" label="课程名称" min-width="150" />
        <el-table-column prop="courseType" label="课程类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.courseType === '必修' ? 'primary' : 'success'" size="small">
              {{ row.courseType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="credits" label="学分" width="80" align="center" />
        <el-table-column prop="regularScore" label="平时成绩" width="100" align="center">
          <template #default="{ row }">
            <span :class="getScoreClass(row.regularScore)">
              {{ row.regularScore || '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="examScore" label="考试成绩" width="100" align="center">
          <template #default="{ row }">
            <span :class="getScoreClass(row.examScore)">
              {{ row.examScore || '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="finalScore" label="总评成绩" width="100" align="center">
          <template #default="{ row }">
            <span :class="getScoreClass(row.finalScore)" style="font-weight: 600;">
              {{ row.finalScore || '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="gradeLevel" label="等级" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="getGradeType(row.gradeLevel)" size="small">
              {{ row.gradeLevel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleEdit(row)">
              修改
            </el-button>
            <el-button type="primary" size="small" link @click="handleDetail(row)">
              详情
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

    <!-- 统计信息 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="stats.avgScore" :precision="1" suffix="分">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                平均成绩
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="stats.passRate" suffix="%">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                及格率
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="stats.excellentRate" suffix="%">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                优秀率
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic :value="stats.totalCount">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                总人数
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, RefreshRight, Download } from '@element-plus/icons-vue'
import { scoreApi, useUserStore } from '@smart-campus/common'

const userStore = useUserStore()
const loading = ref(false)

// 查询表单
const queryForm = reactive({
  semester: '2024-2025-2',
  courseId: '',
  classId: '',
  studentName: ''
})

// 成绩列表
const scoreList = ref<any[]>([])

// 分页
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 统计信息
const stats = reactive({
  avgScore: 82.5,
  passRate: 92,
  excellentRate: 35,
  totalCount: 145
})

// 获取成绩样式
const getScoreClass = (score: number) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-pass'
  return 'score-fail'
}

// 获取等级类型
const getGradeType = (level: string) => {
  const map: Record<string, string> = {
    '优秀': 'success',
    '良好': 'primary',
    '中等': 'info',
    '及格': 'warning',
    '不及格': 'danger'
  }
  return map[level] || ''
}

// 查询
const handleQuery = () => {
  fetchScoreList()
}

// 重置
const handleReset = () => {
  queryForm.semester = '2024-2025-2'
  queryForm.courseId = ''
  queryForm.classId = ''
  queryForm.studentName = ''
  fetchScoreList()
}

// 导出
const handleExport = () => {
  ElMessage.info('正在导出成绩数据...')
}

// 修改成绩
const handleEdit = (row: any) => {
  ElMessage.info(`修改成绩：${row.studentName}`)
}

// 查看详情
const handleDetail = (row: any) => {
  ElMessage.info(`查看详情：${row.studentName}`)
}

// 获取成绩列表
const fetchScoreList = async () => {
  loading.value = true
  try {
    // 模拟数据
    scoreList.value = Array.from({ length: 20 }, (_, i) => ({
      id: i + 1,
      studentNo: `2021${String(i + 1).padStart(3, '0')}`,
      studentName: `学生${i + 1}`,
      className: ['计科2101', '软件2102', '计科2001'][i % 3],
      courseName: ['程序设计基础', '数据结构', '算法设计与分析'][i % 3],
      courseType: i % 3 === 0 ? '必修' : '选修',
      credits: [4, 3, 2][i % 3],
      regularScore: Math.floor(Math.random() * 30 + 70),
      examScore: Math.floor(Math.random() * 40 + 60),
      finalScore: Math.floor(Math.random() * 30 + 70),
      gradeLevel: ['优秀', '良好', '中等', '及格', '不及格'][Math.floor(Math.random() * 5)]
    }))
    pagination.total = 145
  } finally {
    loading.value = false
  }
}

// 分页变化
const handleSizeChange = (size: number) => {
  pagination.size = size
  fetchScoreList()
}

const handlePageChange = (page: number) => {
  pagination.page = page
  fetchScoreList()
}

onMounted(() => {
  fetchScoreList()
})
</script>

<style scoped lang="scss">
.score-query-container {
  padding: 20px;

  .filter-card {
    margin-bottom: 20px;
  }

  .table-card {
    margin-bottom: 20px;
  }

  .pagination-container {
    display: flex;
    justify-content: center;
    padding: 20px 0;
  }

  .stats-row {
    .stat-card {
      margin-bottom: 20px;
    }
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
}
</style>
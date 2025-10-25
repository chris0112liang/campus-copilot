<template>
  <div class="student-performance-container">
    <!-- 筛选条件 -->
    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="课程">
          <el-select v-model="filterForm.courseId" placeholder="请选择课程">
            <el-option label="全部课程" value="" />
            <el-option label="程序设计基础" value="1" />
            <el-option label="数据结构" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="filterForm.classId" placeholder="请选择班级">
            <el-option label="全部班级" value="" />
            <el-option label="计科2101" value="1" />
            <el-option label="软件2102" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="表现评级">
          <el-select v-model="filterForm.level" placeholder="全部">
            <el-option label="全部" value="" />
            <el-option label="优秀" value="excellent" />
            <el-option label="良好" value="good" />
            <el-option label="一般" value="normal" />
            <el-option label="需关注" value="attention" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery" :icon="Search">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 学生表现列表 -->
    <el-card class="table-card">
      <el-table :data="performanceList" style="width: 100%">
        <el-table-column prop="studentNo" label="学号" width="100" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="courseName" label="课程" min-width="150" />

        <!-- 课堂表现 -->
        <el-table-column label="课堂表现" align="center">
          <el-table-column prop="attendance" label="出勤" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="getAttendanceType(row.attendance)" size="small">
                {{ row.attendance }}%
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="participation" label="参与度" width="100" align="center">
            <template #default="{ row }">
              <el-rate v-model="row.participation" disabled :max="5" />
            </template>
          </el-table-column>
        </el-table-column>

        <!-- 学习表现 -->
        <el-table-column label="学习表现" align="center">
          <el-table-column prop="homeworkScore" label="作业" width="80" align="center">
            <template #default="{ row }">
              <span :class="getScoreClass(row.homeworkScore)">
                {{ row.homeworkScore }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="examScore" label="考试" width="80" align="center">
            <template #default="{ row }">
              <span :class="getScoreClass(row.examScore)">
                {{ row.examScore }}
              </span>
            </template>
          </el-table-column>
        </el-table-column>

        <el-table-column prop="overallLevel" label="综合评级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.overallLevel)">
              {{ row.overallLevel }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="comment" label="教师评语" min-width="200" show-overflow-tooltip />

        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleEdit(row)">
              编辑评语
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
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
    </el-card>

    <!-- 统计概览 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic title="优秀率" :value="stats.excellentRate" suffix="%" />
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic title="良好率" :value="stats.goodRate" suffix="%" />
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic title="平均出勤率" :value="stats.avgAttendance" suffix="%" />
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6">
        <el-card class="stat-card">
          <el-statistic title="需关注学生" :value="stats.needAttention" suffix="人" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

// 筛选表单
const filterForm = reactive({
  courseId: '',
  classId: '',
  level: ''
})

// 表现列表
const performanceList = ref([
  {
    studentNo: '20210001',
    studentName: '张三',
    className: '计科2101',
    courseName: '程序设计基础',
    attendance: 98,
    participation: 4,
    homeworkScore: 88,
    examScore: 92,
    overallLevel: '优秀',
    comment: '学习认真，课堂表现积极，作业完成质量高'
  },
  {
    studentNo: '20210002',
    studentName: '李四',
    className: '计科2101',
    courseName: '程序设计基础',
    attendance: 85,
    participation: 3,
    homeworkScore: 75,
    examScore: 78,
    overallLevel: '良好',
    comment: '学习态度端正，但需要加强练习'
  }
])

// 分页
const pagination = reactive({
  page: 1,
  size: 20,
  total: 45
})

// 统计数据
const stats = reactive({
  excellentRate: 35,
  goodRate: 45,
  avgAttendance: 92,
  needAttention: 5
})

// 获取出勤类型
const getAttendanceType = (rate: number) => {
  if (rate >= 95) return 'success'
  if (rate >= 85) return 'primary'
  if (rate >= 75) return 'warning'
  return 'danger'
}

// 获取成绩样式
const getScoreClass = (score: number) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-pass'
  return 'score-fail'
}

// 获取评级类型
const getLevelType = (level: string) => {
  const map: Record<string, string> = {
    '优秀': 'success',
    '良好': 'primary',
    '一般': 'info',
    '需关注': 'warning'
  }
  return map[level] || ''
}

// 查询
const handleQuery = () => {
  ElMessage.success('查询成功')
}

// 编辑评语
const handleEdit = (row: any) => {
  ElMessage.info(`编辑评语：${row.studentName}`)
}

// 查看详情
const handleDetail = (row: any) => {
  ElMessage.info(`查看详情：${row.studentName}`)
}
</script>

<style scoped lang="scss">
.student-performance-container {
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
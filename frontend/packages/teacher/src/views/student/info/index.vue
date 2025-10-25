<template>
  <div class="student-info-container">
    <!-- 基本信息 -->
    <el-card class="info-card">
      <template #header>
        <div class="card-header">
          <span>学生基本信息</span>
          <el-button type="primary" @click="handleEdit" :icon="Edit">编辑</el-button>
        </div>
      </template>

      <el-descriptions :column="3" border>
        <el-descriptions-item label="学号">{{ studentInfo.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ studentInfo.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ studentInfo.gender }}</el-descriptions-item>
        <el-descriptions-item label="班级">{{ studentInfo.className }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ studentInfo.majorName }}</el-descriptions-item>
        <el-descriptions-item label="学院">{{ studentInfo.collegeName }}</el-descriptions-item>
        <el-descriptions-item label="入学时间">{{ studentInfo.enrollmentDate }}</el-descriptions-item>
        <el-descriptions-item label="学籍状态">
          <el-tag :type="studentInfo.status === '在读' ? 'success' : 'info'">
            {{ studentInfo.status }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ studentInfo.phone }}</el-descriptions-item>
        <el-descriptions-item label="电子邮箱" :span="2">{{ studentInfo.email }}</el-descriptions-item>
        <el-descriptions-item label="家庭住址" :span="3">{{ studentInfo.address }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 成绩信息 -->
    <el-card class="score-card">
      <template #header>
        <span>成绩记录</span>
      </template>

      <el-table :data="scoreList" style="width: 100%">
        <el-table-column prop="courseName" label="课程名称" min-width="150" />
        <el-table-column prop="semester" label="学期" width="150" />
        <el-table-column prop="credits" label="学分" width="80" align="center" />
        <el-table-column prop="score" label="成绩" width="100" align="center">
          <template #default="{ row }">
            <span :class="getScoreClass(row.score)">{{ row.score }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="gradePoint" label="绩点" width="100" align="center" />
      </el-table>

      <div class="score-summary">
        <el-statistic title="平均成绩" :value="avgScore" :precision="1" suffix="分" />
        <el-statistic title="平均绩点" :value="avgGradePoint" :precision="2" />
        <el-statistic title="总学分" :value="totalCredits" />
      </div>
    </el-card>

    <!-- 考勤信息 -->
    <el-card class="attendance-card">
      <template #header>
        <span>考勤记录</span>
      </template>

      <el-row :gutter="20">
        <el-col :xs="24" :sm="6">
          <el-statistic title="出勤率" :value="attendanceStats.rate" suffix="%" />
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-statistic title="迟到次数" :value="attendanceStats.late" />
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-statistic title="早退次数" :value="attendanceStats.early" />
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-statistic title="缺勤次数" :value="attendanceStats.absent" />
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Edit } from '@element-plus/icons-vue'

const route = useRoute()

// 学生信息
const studentInfo = reactive({
  studentNo: '20210001',
  name: '张三',
  gender: '男',
  className: '计科2101',
  majorName: '计算机科学与技术',
  collegeName: '计算机学院',
  enrollmentDate: '2021-09-01',
  status: '在读',
  phone: '13800138000',
  email: 'zhangsan@example.com',
  address: '某省某市某区某街道123号'
})

// 成绩列表
const scoreList = ref([
  { courseName: '程序设计基础', semester: '2024-2025第一学期', credits: 4, score: 88, gradePoint: 3.8 },
  { courseName: '数据结构', semester: '2024-2025第一学期', credits: 4, score: 85, gradePoint: 3.5 },
  { courseName: '算法设计与分析', semester: '2024-2025第二学期', credits: 3, score: 92, gradePoint: 4.0 }
])

// 统计数据
const avgScore = ref(88.3)
const avgGradePoint = ref(3.77)
const totalCredits = ref(52)

// 考勤统计
const attendanceStats = reactive({
  rate: 95,
  late: 2,
  early: 0,
  absent: 1
})

// 获取成绩样式
const getScoreClass = (score: number) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-pass'
  return 'score-fail'
}

// 编辑信息
const handleEdit = () => {
  ElMessage.info('编辑学生信息')
}

onMounted(() => {
  const studentId = route.params.id
  console.log('学生ID:', studentId)
  // TODO: 根据ID加载学生信息
})
</script>

<style scoped lang="scss">
.student-info-container {
  padding: 20px;

  .info-card,
  .score-card,
  .attendance-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
  }

  .score-summary {
    display: flex;
    justify-content: space-around;
    padding: 20px 0;
    margin-top: 20px;
    border-top: 1px solid #ebeef5;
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
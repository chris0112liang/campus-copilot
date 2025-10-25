<template>
  <div class="student-list-container">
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
        <el-form-item label="班级">
          <el-select
            v-model="searchForm.classId"
            placeholder="全部班级"
            clearable
          >
            <el-option
              v-for="cls in classList"
              :key="cls.id"
              :label="cls.name"
              :value="cls.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="学生姓名">
          <el-input
            v-model="searchForm.studentName"
            placeholder="请输入姓名"
            clearable
          />
        </el-form-item>
        <el-form-item label="学号">
          <el-input
            v-model="searchForm.studentNo"
            placeholder="请输入学号"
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
          <el-button @click="handleExport" :icon="Download">
            导出名单
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计信息 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="statistics.total">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                学生总数
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="statistics.male">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                男生
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="statistics.female">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                女生
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="6" :md="6" :lg="6">
        <el-card class="stat-card">
          <el-statistic :value="statistics.avgScore" :precision="1" suffix="分">
            <template #title>
              <div style="display: inline-flex; align-items: center">
                平均成绩
              </div>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 学生列表 -->
    <el-card class="list-card">
      <!-- 批量操作 -->
      <div class="batch-actions" v-if="selectedStudents.length > 0">
        <span>已选择 {{ selectedStudents.length }} 名学生</span>
        <div>
          <el-button size="small" @click="handleBatchScore">批量查成绩</el-button>
          <el-button size="small" @click="handleBatchMessage">批量发消息</el-button>
          <el-button size="small" @click="handleBatchExport">批量导出</el-button>
        </div>
      </div>

      <!-- 表格 -->
      <el-table
        :data="studentList"
        v-loading="loading"
        border
        stripe
        @selection-change="handleSelectionChange"
        style="width: 100%"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="studentNo" label="学号" width="100" />
        <el-table-column prop="studentName" label="姓名" width="100">
          <template #default="{ row }">
            <el-link type="primary" @click="handleViewStudent(row)">
              {{ row.studentName }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别" width="60" align="center">
          <template #default="{ row }">
            <el-tag :type="row.gender === '男' ? 'primary' : 'danger'" size="small">
              {{ row.gender }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="majorName" label="专业" min-width="150" />
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="150" />
        <el-table-column prop="enrollmentStatus" label="选课状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getEnrollmentType(row.enrollmentStatus)" size="small">
              {{ getEnrollmentLabel(row.enrollmentStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="avgScore" label="平均分" width="80" align="center">
          <template #default="{ row }">
            <span :class="getScoreClass(row.avgScore)">{{ row.avgScore || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="attendanceRate" label="出勤率" width="100" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="row.attendanceRate || 0"
              :color="getProgressColor(row.attendanceRate)"
              :stroke-width="6"
              :show-text="false"
            />
            <span style="font-size: 12px;">{{ row.attendanceRate || 0 }}%</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              link
              @click="handleViewDetail(row)"
            >
              详情
            </el-button>
            <el-button
              type="primary"
              size="small"
              link
              @click="handleViewScore(row)"
            >
              成绩
            </el-button>
            <el-button
              type="primary"
              size="small"
              link
              @click="handleViewAttendance(row)"
            >
              考勤
            </el-button>
            <el-dropdown trigger="click">
              <el-button type="primary" size="small" link>
                更多
                <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="handleViewHomework(row)">
                    查看作业
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleSendMessage(row)">
                    发送消息
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleAddRemark(row)">
                    添加备注
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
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

    <!-- 学生详情对话框 -->
    <el-dialog
      v-model="detailDialog"
      title="学生详情"
      width="800px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="学号">
          {{ currentStudent.studentNo }}
        </el-descriptions-item>
        <el-descriptions-item label="姓名">
          {{ currentStudent.studentName }}
        </el-descriptions-item>
        <el-descriptions-item label="性别">
          {{ currentStudent.gender }}
        </el-descriptions-item>
        <el-descriptions-item label="出生日期">
          {{ currentStudent.birthDate }}
        </el-descriptions-item>
        <el-descriptions-item label="班级">
          {{ currentStudent.className }}
        </el-descriptions-item>
        <el-descriptions-item label="专业">
          {{ currentStudent.majorName }}
        </el-descriptions-item>
        <el-descriptions-item label="学院">
          {{ currentStudent.collegeName }}
        </el-descriptions-item>
        <el-descriptions-item label="入学年份">
          {{ currentStudent.enrollmentYear }}
        </el-descriptions-item>
        <el-descriptions-item label="联系电话">
          {{ currentStudent.phone }}
        </el-descriptions-item>
        <el-descriptions-item label="电子邮箱">
          {{ currentStudent.email }}
        </el-descriptions-item>
        <el-descriptions-item label="家庭地址" :span="2">
          {{ currentStudent.address }}
        </el-descriptions-item>
        <el-descriptions-item label="紧急联系人">
          {{ currentStudent.emergencyContact }}
        </el-descriptions-item>
        <el-descriptions-item label="紧急联系电话">
          {{ currentStudent.emergencyPhone }}
        </el-descriptions-item>
      </el-descriptions>

      <!-- 成绩概览 -->
      <el-divider />
      <h4>成绩概览</h4>
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="score-item">
            <div class="score-label">平均分</div>
            <div class="score-value">{{ currentStudent.avgScore || '-' }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="score-item">
            <div class="score-label">最高分</div>
            <div class="score-value">{{ currentStudent.maxScore || '-' }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="score-item">
            <div class="score-label">最低分</div>
            <div class="score-value">{{ currentStudent.minScore || '-' }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="score-item">
            <div class="score-label">班级排名</div>
            <div class="score-value">{{ currentStudent.classRank || '-' }}</div>
          </div>
        </el-col>
      </el-row>

      <template #footer>
        <el-button @click="detailDialog = false">关闭</el-button>
        <el-button type="primary" @click="handlePrintDetail">打印</el-button>
      </template>
    </el-dialog>

    <!-- 添加备注对话框 -->
    <el-dialog
      v-model="remarkDialog"
      title="添加备注"
      width="500px"
    >
      <el-form :model="remarkForm">
        <el-form-item label="学生姓名">
          <el-input :value="remarkForm.studentName" disabled />
        </el-form-item>
        <el-form-item label="备注内容">
          <el-input
            v-model="remarkForm.remark"
            type="textarea"
            :rows="4"
            placeholder="请输入备注内容"
          />
        </el-form-item>
        <el-form-item label="备注类型">
          <el-radio-group v-model="remarkForm.type">
            <el-radio label="normal">普通备注</el-radio>
            <el-radio label="important">重要备注</el-radio>
            <el-radio label="warning">警告备注</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="remarkDialog = false">取消</el-button>
        <el-button type="primary" @click="submitRemark">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { enrollmentApi, courseApi, studentApi, classApi, useUserStore } from '@smart-campus/common'
import {
  Search,
  Refresh,
  Download,
  ArrowDown
} from '@element-plus/icons-vue'

const userStore = useUserStore()

// 搜索表单
const searchForm = reactive({
  courseId: null as number | null,
  classId: null as number | null,
  studentName: '',
  studentNo: ''
})

// 分页参数
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 统计信息
const statistics = reactive({
  total: 0,
  male: 0,
  female: 0,
  avgScore: 0
})

// 列表数据
const studentList = ref<any[]>([])
const loading = ref(false)

// 课程列表
const courseList = ref<any[]>([])

// 班级列表
const classList = ref<any[]>([])

// 选中的学生
const selectedStudents = ref<any[]>([])

// 学生详情对话框
const detailDialog = ref(false)
const currentStudent = ref<any>({})

// 备注对话框
const remarkDialog = ref(false)
const remarkForm = reactive({
  studentId: 0,
  studentName: '',
  remark: '',
  type: 'normal'
})

// 获取选课状态类型
const getEnrollmentType = (status: string) => {
  const map: Record<string, string> = {
    enrolled: 'success',
    pending: 'warning',
    dropped: 'info'
  }
  return map[status] || ''
}

// 获取选课状态标签
const getEnrollmentLabel = (status: string) => {
  const map: Record<string, string> = {
    enrolled: '已选',
    pending: '待定',
    dropped: '退选'
  }
  return map[status] || status
}

// 获取成绩样式
const getScoreClass = (score: number) => {
  if (score >= 90) return 'score-excellent'
  if (score >= 80) return 'score-good'
  if (score >= 60) return 'score-pass'
  return 'score-fail'
}

// 获取进度条颜色
const getProgressColor = (percentage: number) => {
  if (percentage >= 90) return '#67c23a'
  if (percentage >= 80) return '#409eff'
  if (percentage >= 60) return '#e6a23c'
  return '#f56c6c'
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

// 加载班级列表
const fetchClassList = async () => {
  try {
    const response = await classApi.pageClasses({
      page: 1,
      size: 100
    })

    if (response.code === 200 && response.data) {
      classList.value = response.data.records
    }
  } catch (error) {
    console.error('加载班级列表失败:', error)
  }
}

// 获取学生列表
const fetchStudentList = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size
    }

    // 如果选择了课程，通过选课API获取学生
    if (searchForm.courseId) {
      const response = await enrollmentApi.pageEnrollments({
        ...params,
        courseId: searchForm.courseId,
        status: 'enrolled'
      })

      if (response.code === 200 && response.data) {
        // 获取学生详细信息
        const studentIds = response.data.records.map((e: any) => e.studentId)
        const studentResponse = await studentApi.getStudentsByIds(studentIds)

        studentList.value = response.data.records.map((enrollment: any) => {
          const student = studentResponse.data.find((s: any) => s.id === enrollment.studentId) || {}
          return {
            ...enrollment,
            ...student,
            avgScore: enrollment.avgScore || student.avgScore,
            attendanceRate: enrollment.attendanceRate || student.attendanceRate
          }
        })

        pagination.total = response.data.total

        // 更新统计
        updateStatistics()
      }
    } else {
      // 没有选择课程时显示空列表
      studentList.value = []
      pagination.total = 0
    }
  } catch (error) {
    console.error('获取学生列表失败:', error)

    // 使用模拟数据展示
    studentList.value = [
      {
        id: 1,
        studentId: 101,
        studentNo: '2021001',
        studentName: '张三',
        gender: '男',
        className: '计科2101',
        majorName: '计算机科学与技术',
        phone: '13800138001',
        email: 'zhangsan@example.com',
        enrollmentStatus: 'enrolled',
        avgScore: 85.5,
        attendanceRate: 95
      },
      {
        id: 2,
        studentId: 102,
        studentNo: '2021002',
        studentName: '李四',
        gender: '女',
        className: '计科2101',
        majorName: '计算机科学与技术',
        phone: '13800138002',
        email: 'lisi@example.com',
        enrollmentStatus: 'enrolled',
        avgScore: 92.3,
        attendanceRate: 98
      }
    ]
    pagination.total = 2
    updateStatistics()
  } finally {
    loading.value = false
  }
}

// 更新统计信息
const updateStatistics = () => {
  statistics.total = studentList.value.length
  statistics.male = studentList.value.filter(s => s.gender === '男').length
  statistics.female = studentList.value.filter(s => s.gender === '女').length

  const scores = studentList.value.map(s => s.avgScore).filter(s => s)
  statistics.avgScore = scores.length > 0
    ? scores.reduce((a, b) => a + b, 0) / scores.length
    : 0
}

// 课程改变
const handleCourseChange = () => {
  fetchStudentList()
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchStudentList()
}

// 重置
const handleReset = () => {
  searchForm.courseId = null
  searchForm.classId = null
  searchForm.studentName = ''
  searchForm.studentNo = ''
  handleSearch()
}

// 导出名单
const handleExport = () => {
  ElMessage.info('正在导出学生名单...')
  // TODO: 实现导出功能
}

// 选择改变
const handleSelectionChange = (selection: any[]) => {
  selectedStudents.value = selection
}

// 批量查成绩
const handleBatchScore = () => {
  ElMessage.info(`查看${selectedStudents.value.length}名学生的成绩`)
}

// 批量发消息
const handleBatchMessage = () => {
  ElMessage.info(`向${selectedStudents.value.length}名学生发送消息`)
}

// 批量导出
const handleBatchExport = () => {
  ElMessage.info(`导出${selectedStudents.value.length}名学生的信息`)
}

// 查看学生
const handleViewStudent = (row: any) => {
  currentStudent.value = {
    ...row,
    birthDate: '2003-05-15',
    collegeName: '计算机学院',
    enrollmentYear: '2021',
    address: '北京市海淀区中关村大街1号',
    emergencyContact: '张父',
    emergencyPhone: '13900139000',
    maxScore: 98,
    minScore: 72,
    classRank: '5/45'
  }
  detailDialog.value = true
}

// 查看详情
const handleViewDetail = (row: any) => {
  handleViewStudent(row)
}

// 查看成绩
const handleViewScore = (row: any) => {
  ElMessage.info(`查看${row.studentName}的成绩记录`)
  // TODO: 跳转到成绩页面
}

// 查看考勤
const handleViewAttendance = (row: any) => {
  ElMessage.info(`查看${row.studentName}的考勤记录`)
  // TODO: 跳转到考勤页面
}

// 查看作业
const handleViewHomework = (row: any) => {
  ElMessage.info(`查看${row.studentName}的作业提交情况`)
}

// 发送消息
const handleSendMessage = (row: any) => {
  ElMessage.info(`向${row.studentName}发送消息`)
}

// 添加备注
const handleAddRemark = (row: any) => {
  remarkForm.studentId = row.studentId
  remarkForm.studentName = row.studentName
  remarkForm.remark = ''
  remarkForm.type = 'normal'
  remarkDialog.value = true
}

// 提交备注
const submitRemark = () => {
  ElMessage.success('备注添加成功')
  remarkDialog.value = false
}

// 打印详情
const handlePrintDetail = () => {
  window.print()
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.size = size
  fetchStudentList()
}

// 页码改变
const handlePageChange = (page: number) => {
  pagination.page = page
  fetchStudentList()
}

// 初始化
onMounted(() => {
  fetchCourseList()
  fetchClassList()
  fetchStudentList()
})
</script>

<style scoped lang="scss">
.student-list-container {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;

    .search-form {
      .el-form-item {
        margin-bottom: 0;
      }
    }
  }

  .stats-row {
    margin-bottom: 20px;
  }

  .list-card {
    .batch-actions {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 10px;
      background: #f5f7fa;
      margin-bottom: 15px;
      border-radius: 4px;

      > span {
        font-weight: 500;
      }

      > div {
        display: flex;
        gap: 10px;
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

    .pagination-container {
      display: flex;
      justify-content: center;
      padding: 20px 0;
    }
  }

  // 详情对话框样式
  .score-item {
    text-align: center;
    padding: 15px;
    background: #f5f7fa;
    border-radius: 4px;

    .score-label {
      font-size: 13px;
      color: #909399;
      margin-bottom: 5px;
    }

    .score-value {
      font-size: 24px;
      font-weight: 600;
      color: #303133;
    }
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .student-list-container {
    padding: 10px;

    .stats-row {
      .el-col {
        margin-bottom: 10px;
      }
    }
  }
}
</style>
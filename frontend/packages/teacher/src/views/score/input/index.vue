<template>
  <div class="score-input-container">
    <!-- 顶部操作区 -->
    <el-card class="action-card">
      <div class="action-header">
        <div class="header-left">
          <h3 class="page-title">成绩录入</h3>
          <p class="page-desc">请选择课程和考试类型，然后录入学生成绩</p>
        </div>
        <div class="header-right">
          <el-button @click="handleImport" :icon="Upload">
            批量导入
          </el-button>
          <el-button @click="handleExport" :icon="Download">
            导出模板
          </el-button>
          <el-button type="primary" @click="handleSave" :icon="Check">
            保存成绩
          </el-button>
        </div>
      </div>

      <!-- 筛选条件 -->
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="选择课程" required>
          <el-select
            v-model="filterForm.courseId"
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
        <el-form-item label="考试类型" required>
          <el-select v-model="filterForm.examType" placeholder="请选择考试类型">
            <el-option label="平时成绩" value="daily" />
            <el-option label="期中考试" value="midterm" />
            <el-option label="期末考试" value="final" />
            <el-option label="实验成绩" value="experiment" />
            <el-option label="综合成绩" value="total" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级筛选">
          <el-select v-model="filterForm.classId" placeholder="全部班级" clearable>
            <el-option
              v-for="cls in classList"
              :key="cls.id"
              :label="cls.name"
              :value="cls.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLoadStudents" :icon="Search">
            加载学生
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 成绩录入表格 -->
    <el-card v-if="studentList.length > 0" class="content-card">
      <!-- 快速操作 -->
      <div class="quick-actions">
        <el-button size="small" @click="handleQuickSet(60)">
          及格60分
        </el-button>
        <el-button size="small" @click="handleQuickSet(75)">
          中等75分
        </el-button>
        <el-button size="small" @click="handleQuickSet(85)">
          良好85分
        </el-button>
        <el-button size="small" @click="handleQuickSet(95)">
          优秀95分
        </el-button>
        <el-divider direction="vertical" />
        <el-button size="small" @click="handleRandomScore">
          随机生成（测试）
        </el-button>
      </div>

      <!-- 成绩表格 -->
      <el-table
        :data="studentList"
        border
        stripe
        class="score-table"
        max-height="500"
      >
        <el-table-column type="index" label="序号" width="60" fixed />
        <el-table-column prop="studentNo" label="学号" width="120" fixed />
        <el-table-column prop="studentName" label="姓名" width="100" fixed />
        <el-table-column prop="className" label="班级" width="120" />

        <!-- 成绩输入列 -->
        <el-table-column label="成绩" width="120" align="center">
          <template #default="{ row }">
            <el-input-number
              v-model="row.score"
              :min="0"
              :max="100"
              :step="1"
              size="small"
              controls-position="right"
              @change="handleScoreChange(row)"
            />
          </template>
        </el-table-column>

        <!-- 等级评定 -->
        <el-table-column label="等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getGradeType(row.grade)">
              {{ row.grade || '-' }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 备注 -->
        <el-table-column label="备注" min-width="200">
          <template #default="{ row }">
            <el-input
              v-model="row.remark"
              placeholder="请输入备注"
              size="small"
            />
          </template>
        </el-table-column>

        <!-- 操作 -->
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              type="danger"
              size="small"
              link
              @click="handleClearScore(row)"
            >
              清空
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 统计信息 -->
      <div class="statistics-info">
        <div class="stat-item">
          <span class="stat-label">总人数：</span>
          <span class="stat-value">{{ statistics.total }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">已录入：</span>
          <span class="stat-value success">{{ statistics.entered }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">未录入：</span>
          <span class="stat-value danger">{{ statistics.notEntered }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">平均分：</span>
          <span class="stat-value">{{ statistics.average }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">最高分：</span>
          <span class="stat-value success">{{ statistics.max }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">最低分：</span>
          <span class="stat-value danger">{{ statistics.min }}</span>
        </div>
        <div class="stat-item">
          <span class="stat-label">及格率：</span>
          <span class="stat-value">{{ statistics.passRate }}%</span>
        </div>
      </div>
    </el-card>

    <!-- 空状态 -->
    <el-empty
      v-else
      description="请先选择课程和考试类型，然后加载学生名单"
      :image-size="200"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { scoreApi, courseApi, enrollmentApi, useUserStore } from '@smart-campus/common'
import {
  Upload,
  Download,
  Check,
  Search
} from '@element-plus/icons-vue'

const userStore = useUserStore()

// 筛选表单
const filterForm = reactive({
  courseId: null as number | null,
  examType: '',
  classId: null as number | null
})

// 课程列表
const courseList = ref<any[]>([])

// 班级列表
const classList = ref<any[]>([])

// 获取教师的课程列表
const fetchTeacherCourses = async () => {
  try {
    const response = await courseApi.pageCourses({
      page: 1,
      size: 100, // 获取所有课程
      teacherId: userStore.userInfo?.id
    })

    if (response.code === 200 && response.data) {
      courseList.value = response.data.records.map((course: any) => ({
        id: course.id,
        name: course.courseName || course.name,
        code: course.courseCode || course.code
      }))
    }
  } catch (error) {
    console.error('获取课程列表失败:', error)
    ElMessage.error('获取课程列表失败')
  }
}

// 学生列表
const studentList = ref<any[]>([])

// 统计信息
const statistics = computed(() => {
  const total = studentList.value.length
  const entered = studentList.value.filter(s => s.score !== null && s.score !== undefined).length
  const notEntered = total - entered
  const scores = studentList.value
    .filter(s => s.score !== null && s.score !== undefined)
    .map(s => s.score)

  const average = scores.length > 0
    ? (scores.reduce((a, b) => a + b, 0) / scores.length).toFixed(2)
    : '0.00'

  const max = scores.length > 0 ? Math.max(...scores) : 0
  const min = scores.length > 0 ? Math.min(...scores) : 0
  const passCount = scores.filter(s => s >= 60).length
  const passRate = scores.length > 0
    ? ((passCount / scores.length) * 100).toFixed(1)
    : '0.0'

  return {
    total,
    entered,
    notEntered,
    average,
    max,
    min,
    passRate
  }
})

// 课程改变
const handleCourseChange = () => {
  // 清空学生列表
  studentList.value = []
  // TODO: 根据课程加载班级列表
}

// 加载学生名单
const handleLoadStudents = async () => {
  if (!filterForm.courseId) {
    ElMessage.warning('请先选择课程')
    return
  }
  if (!filterForm.examType) {
    ElMessage.warning('请选择考试类型')
    return
  }

  try {
    // 先获取选课学生列表
    const enrollmentResponse = await enrollmentApi.pageEnrollments({
      page: 1,
      size: 200, // 获取所有学生
      courseId: filterForm.courseId,
      status: 'enrolled'
    })

    if (enrollmentResponse.code === 200 && enrollmentResponse.data) {
      const enrollments = enrollmentResponse.data.records

      // 查询已有成绩记录
      const scoreResponse = await scoreApi.pageScores({
        page: 1,
        size: 200,
        courseId: filterForm.courseId,
        examType: filterForm.examType
      })

      const existingScores = new Map()
      if (scoreResponse.code === 200 && scoreResponse.data) {
        scoreResponse.data.records.forEach((score: any) => {
          existingScores.set(score.studentId, score)
        })
      }

      // 合并选课学生和成绩数据
      studentList.value = enrollments.map((enrollment: any) => {
        const existingScore = existingScores.get(enrollment.studentId)
        return {
          id: enrollment.studentId,
          enrollmentId: enrollment.id,
          studentNo: enrollment.studentNo || enrollment.studentCode,
          studentName: enrollment.studentName,
          className: enrollment.className || enrollment.classInfo?.name || '未分配',
          score: existingScore?.score || null,
          grade: existingScore?.grade || '',
          remark: existingScore?.remark || '',
          scoreId: existingScore?.id // 如果已有成绩记录，保存ID用于更新
        }
      })

      if (studentList.value.length === 0) {
        ElMessage.warning('该课程暂无选课学生')
      } else {
        ElMessage.success(`成功加载${studentList.value.length}名学生`)
      }
    } else {
      throw new Error(enrollmentResponse.message || '获取学生名单失败')
    }
  } catch (error: any) {
    console.error('加载学生名单失败:', error)
    ElMessage.error(error.message || '加载学生名单失败')
    studentList.value = []
  }
}

// 成绩改变时自动计算等级
const handleScoreChange = (row: any) => {
  if (row.score === null || row.score === undefined) {
    row.grade = ''
    return
  }

  if (row.score >= 90) {
    row.grade = '优秀'
  } else if (row.score >= 80) {
    row.grade = '良好'
  } else if (row.score >= 70) {
    row.grade = '中等'
  } else if (row.score >= 60) {
    row.grade = '及格'
  } else {
    row.grade = '不及格'
  }
}

// 获取等级标签类型
const getGradeType = (grade: string) => {
  const map: Record<string, string> = {
    '优秀': 'success',
    '良好': 'primary',
    '中等': '',
    '及格': 'warning',
    '不及格': 'danger'
  }
  return map[grade] || 'info'
}

// 快速设置分数
const handleQuickSet = (score: number) => {
  const selectedCount = studentList.value.filter(s => !s.score).length
  if (selectedCount === 0) {
    ElMessage.warning('没有需要设置成绩的学生')
    return
  }

  ElMessageBox.confirm(
    `确定要为${selectedCount}名未录入成绩的学生设置${score}分吗？`,
    '批量设置',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    studentList.value.forEach(student => {
      if (!student.score) {
        student.score = score
        handleScoreChange(student)
      }
    })
    ElMessage.success('批量设置成功')
  })
}

// 随机生成成绩（测试用）
const handleRandomScore = () => {
  ElMessageBox.confirm(
    '确定要为所有学生随机生成成绩吗？（仅用于测试）',
    '随机生成',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    studentList.value.forEach(student => {
      student.score = Math.floor(Math.random() * 41) + 60  // 60-100的随机分数
      handleScoreChange(student)
    })
    ElMessage.success('随机生成成功')
  })
}

// 清空成绩
const handleClearScore = (row: any) => {
  row.score = null
  row.grade = ''
  row.remark = ''
}

// 批量导入
const handleImport = () => {
  ElMessage.info('打开批量导入对话框')
}

// 导出模板
const handleExport = () => {
  ElMessage.success('正在下载成绩录入模板...')
}

// 保存成绩
const handleSave = async () => {
  const unfinished = studentList.value.filter(s => s.score === null || s.score === undefined)
  if (unfinished.length > 0) {
    await ElMessageBox.confirm(
      `还有${unfinished.length}名学生未录入成绩，确定要保存吗？`,
      '提示',
      {
        confirmButtonText: '确定保存',
        cancelButtonText: '继续录入',
        type: 'warning'
      }
    )
  }

  try {
    // 准备要保存的成绩数据
    const scoresToSave = studentList.value
      .filter(s => s.score !== null && s.score !== undefined)
      .map(s => ({
        id: s.scoreId, // 如果有已存在的成绩ID，用于更新
        studentId: s.id,
        courseId: filterForm.courseId,
        examType: filterForm.examType,
        score: s.score,
        grade: s.grade,
        remark: s.remark || '',
        teacherId: userStore.userInfo?.id
      }))

    if (scoresToSave.length === 0) {
      ElMessage.warning('没有可保存的成绩')
      return
    }

    // 调用批量保存成绩API
    const response = await scoreApi.batchSaveScores(scoresToSave)

    if (response.code === 200) {
      ElMessage.success(`成功保存${scoresToSave.length}条成绩记录`)
      // 重新加载学生列表以获取最新的成绩ID
      await handleLoadStudents()
    } else {
      throw new Error(response.message || '成绩保存失败')
    }
  } catch (error: any) {
    console.error('成绩保存失败:', error)
    ElMessage.error(error.message || '成绩保存失败')
  }
}

// 初始化
onMounted(() => {
  // 加载教师的课程列表
  fetchTeacherCourses()
})
</script>

<style scoped lang="scss">
.score-input-container {
  padding: 20px;

  .action-card {
    margin-bottom: 20px;

    .action-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 20px;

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

    .filter-form {
      .el-form-item {
        margin-bottom: 0;
      }
    }
  }

  .content-card {
    .quick-actions {
      display: flex;
      align-items: center;
      gap: 10px;
      margin-bottom: 15px;
      padding: 10px;
      background-color: #f5f7fa;
      border-radius: 4px;
    }

    .score-table {
      :deep(.el-input-number) {
        width: 100px;
      }
    }

    .statistics-info {
      display: flex;
      gap: 30px;
      margin-top: 20px;
      padding: 15px 20px;
      background-color: #f5f7fa;
      border-radius: 4px;

      .stat-item {
        display: flex;
        align-items: center;

        .stat-label {
          font-size: 14px;
          color: #606266;
          margin-right: 5px;
        }

        .stat-value {
          font-size: 16px;
          font-weight: 600;
          color: #303133;

          &.success {
            color: #67C23A;
          }

          &.danger {
            color: #F56C6C;
          }
        }
      }
    }
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .score-input-container {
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

    .content-card {
      .statistics-info {
        flex-wrap: wrap;
        gap: 15px;

        .stat-item {
          flex: 0 0 calc(50% - 8px);
        }
      }
    }
  }
}</style>
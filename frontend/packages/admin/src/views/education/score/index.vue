<template>
  <div class="score-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="queryForm" inline>
        <el-form-item label="学生姓名">
          <el-input
            v-model="queryForm.studentName"
            placeholder="请输入学生姓名"
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="学号">
          <el-input
            v-model="queryForm.studentNo"
            placeholder="请输入学号"
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="课程名称">
          <el-input
            v-model="queryForm.courseName"
            placeholder="请输入课程名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="学期">
          <el-input
            v-model="queryForm.semester"
            placeholder="如：2024-2025-1"
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="发布状态">
          <el-select
            v-model="queryForm.published"
            placeholder="请选择发布状态"
            clearable
            style="width: 150px"
          >
            <el-option label="未发布" :value="false" />
            <el-option label="已发布" :value="true" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>成绩列表</span>
          <div>
            <el-button type="primary" @click="handleBatchInput">
              <el-icon><Edit /></el-icon>
              批量录入
            </el-button>
            <el-button
              type="success"
              :disabled="!hasSelected"
              @click="handleBatchPublish"
            >
              <el-icon><Promotion /></el-icon>
              批量发布
            </el-button>
            <el-button type="warning" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出成绩
            </el-button>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="studentNo" label="学号" min-width="120" />
        <el-table-column prop="studentName" label="学生姓名" min-width="100" />
        <el-table-column prop="courseName" label="课程名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="courseCode" label="课程代码" min-width="120" />
        <el-table-column prop="semester" label="学期" width="140" />
        <el-table-column prop="usualScore" label="平时成绩" width="100" align="center">
          <template #default="{ row }">
            <span :class="getScoreClass(row.usualScore)">
              {{ row.usualScore !== null && row.usualScore !== undefined ? row.usualScore : '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="examScore" label="考试成绩" width="100" align="center">
          <template #default="{ row }">
            <span :class="getScoreClass(row.examScore)">
              {{ row.examScore !== null && row.examScore !== undefined ? row.examScore : '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="totalScore" label="总评成绩" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.totalScore !== null && row.totalScore !== undefined" :type="getScoreType(row.totalScore)">
              {{ row.totalScore }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="grade" label="等级" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.grade" :type="getGradeType(row.grade)">
              {{ row.grade }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="published" label="发布状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.published ? 'success' : 'info'">
              {{ row.published ? '已发布' : '未发布' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              录入
            </el-button>
            <el-button
              v-if="!row.published"
              link
              type="success"
              @click="handlePublish(row)"
            >
              <el-icon><Promotion /></el-icon>
              发布
            </el-button>
            <el-button
              v-else
              link
              type="warning"
              @click="handleUnpublish(row)"
            >
              <el-icon><Remove /></el-icon>
              撤回
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
      />
    </el-card>

    <!-- 成绩录入对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="成绩录入"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-form-item label="学生">
          <el-input :value="`${formData.studentName} (${formData.studentNo})`" disabled />
        </el-form-item>
        <el-form-item label="课程">
          <el-input :value="`${formData.courseName} (${formData.courseCode})`" disabled />
        </el-form-item>
        <el-form-item label="学期">
          <el-input :value="formData.semester" disabled />
        </el-form-item>
        
        <el-divider content-position="left">成绩录入</el-divider>

        <el-form-item label="成绩权重设置">
          <el-row :gutter="10">
            <el-col :span="12">
              <el-input-number
                v-model="scoreWeight.usual"
                :min="0"
                :max="100"
                :step="5"
                @change="handleWeightChange"
              />
              <span style="margin-left: 8px">% 平时</span>
            </el-col>
            <el-col :span="12">
              <el-input-number
                v-model="scoreWeight.exam"
                :min="0"
                :max="100"
                :step="5"
                @change="handleWeightChange"
              />
              <span style="margin-left: 8px">% 考试</span>
            </el-col>
          </el-row>
          <el-alert
            v-if="scoreWeight.usual + scoreWeight.exam !== 100"
            title="权重总和必须为100%"
            type="error"
            :closable="false"
            style="margin-top: 10px"
          />
        </el-form-item>

        <el-form-item label="平时成绩" prop="usualScore">
          <el-input-number
            v-model="formData.usualScore"
            :min="0"
            :max="100"
            :precision="1"
            :step="0.5"
            placeholder="请输入平时成绩"
            @change="calculateTotalScore"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #909399">满分100分</span>
        </el-form-item>

        <el-form-item label="考试成绩" prop="examScore">
          <el-input-number
            v-model="formData.examScore"
            :min="0"
            :max="100"
            :precision="1"
            :step="0.5"
            placeholder="请输入考试成绩"
            @change="calculateTotalScore"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #909399">满分100分</span>
        </el-form-item>

        <el-form-item label="总评成绩">
          <el-tag :type="getScoreType(totalScore)" size="large">
            {{ totalScore !== null ? totalScore : '-' }}
          </el-tag>
          <span style="margin-left: 10px; color: #909399">
            平时 {{ scoreWeight.usual }}% + 考试 {{ scoreWeight.exam }}%
          </span>
        </el-form-item>

        <el-form-item label="成绩等级">
          <el-tag :type="getGradeType(scoreGrade)" size="large">
            {{ scoreGrade || '-' }}
          </el-tag>
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Refresh,
  Edit,
  Promotion,
  Download,
  Delete,
  Remove
} from '@element-plus/icons-vue'
import { scoreApi } from '@smart-campus/common'

// 查询表单
const queryForm = reactive({
  current: 1,
  size: 10,
  studentName: '',
  studentNo: '',
  courseName: '',
  semester: '',
  published: undefined
})

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 选中的行
const selectedRows = ref([])
const hasSelected = computed(() => selectedRows.value.length > 0)

// 对话框
const dialogVisible = ref(false)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: undefined,
  studentNo: '',
  studentName: '',
  courseCode: '',
  courseName: '',
  semester: '',
  usualScore: undefined,
  examScore: undefined,
  remark: ''
})

// 成绩权重
const scoreWeight = reactive({
  usual: 40,
  exam: 60
})

// 计算总评成绩
const totalScore = computed(() => {
  const { usualScore, examScore } = formData
  if (usualScore !== null && usualScore !== undefined && 
      examScore !== null && examScore !== undefined) {
    const total = (usualScore * scoreWeight.usual + examScore * scoreWeight.exam) / 100
    return parseFloat(total.toFixed(1))
  }
  return null
})

// 计算成绩等级
const scoreGrade = computed(() => {
  if (totalScore.value === null) return null
  if (totalScore.value >= 90) return '优秀'
  if (totalScore.value >= 80) return '良好'
  if (totalScore.value >= 70) return '中等'
  if (totalScore.value >= 60) return '及格'
  return '不及格'
})

// 表单验证规则
const formRules = {
  usualScore: [
    { required: true, message: '请输入平时成绩', trigger: 'blur' },
    { type: 'number', min: 0, max: 100, message: '成绩范围为0-100', trigger: 'blur' }
  ],
  examScore: [
    { required: true, message: '请输入考试成绩', trigger: 'blur' },
    { type: 'number', min: 0, max: 100, message: '成绩范围为0-100', trigger: 'blur' }
  ]
}

const formRef = ref()

// 查询成绩列表
const handleQuery = async () => {
  loading.value = true
  try {
    const params = {
      ...queryForm,
      current: pagination.current,
      size: pagination.size
    }
    const result = await scoreApi.getScoreList(params)
    tableData.value = result.records
    pagination.total = result.total
  } catch (error) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 重置查询
const handleReset = () => {
  Object.assign(queryForm, {
    studentName: '',
    studentNo: '',
    courseName: '',
    semester: '',
    published: undefined
  })
  pagination.current = 1
  handleQuery()
}

// 选择改变
const handleSelectionChange = (selection: any[]) => {
  selectedRows.value = selection
}

// 权重改变
const handleWeightChange = () => {
  calculateTotalScore()
}

// 计算总分
const calculateTotalScore = () => {
  // 触发计算
}

// 获取成绩样式
const getScoreClass = (score: number) => {
  if (score === null || score === undefined) return ''
  return score < 60 ? 'text-danger' : ''
}

// 获取成绩类型
const getScoreType = (score: number) => {
  if (score >= 90) return 'success'
  if (score >= 80) return 'primary'
  if (score >= 70) return 'warning'
  if (score >= 60) return 'info'
  return 'danger'
}

// 获取等级类型
const getGradeType = (grade: string) => {
  const types: any = {
    '优秀': 'success',
    '良好': 'primary',
    '中等': 'warning',
    '及格': 'info',
    '不及格': 'danger'
  }
  return types[grade] || 'info'
}

// 录入成绩
const handleEdit = async (row: any) => {
  resetForm()
  try {
    const data = await scoreApi.getScoreById(row.id)
    Object.assign(formData, data)
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('查询成绩详情失败')
  }
}

// 批量录入
const handleBatchInput = () => {
  ElMessage.info('批量录入功能开发中')
}

// 发布成绩
const handlePublish = (row: any) => {
  ElMessageBox.confirm('确定要发布该成绩吗？发布后学生即可查看。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await scoreApi.publishScore(row.id)
      ElMessage.success('发布成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('发布失败')
    }
  })
}

// 撤回成绩
const handleUnpublish = (row: any) => {
  ElMessageBox.confirm('确定要撤回该成绩吗？撤回后学生将无法查看。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await scoreApi.unpublishScore(row.id)
      ElMessage.success('撤回成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('撤回失败')
    }
  })
}

// 批量发布
const handleBatchPublish = () => {
  const unpublishedRows = selectedRows.value.filter(
    (row: any) => !row.published && row.totalScore !== null
  )
  
  if (unpublishedRows.length === 0) {
    ElMessage.warning('请选择未发布且已录入成绩的记录')
    return
  }

  ElMessageBox.confirm(
    `确定要批量发布 ${unpublishedRows.length} 条成绩吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const ids = unpublishedRows.map((row: any) => row.id)
      await scoreApi.batchPublish(ids)
      ElMessage.success('批量发布成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('批量发布失败')
    }
  })
}

// 删除成绩
const handleDelete = (row: any) => {
  ElMessageBox.confirm('确定要删除该成绩记录吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await scoreApi.deleteScore(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 导出成绩
const handleExport = () => {
  window.open('/api/scores/export', '_blank')
}

// 提交表单
const handleSubmit = async () => {
  if (scoreWeight.usual + scoreWeight.exam !== 100) {
    ElMessage.warning('成绩权重总和必须为100%')
    return
  }

  try {
    await formRef.value?.validate()
    submitLoading.value = true

    const data = {
      usualScore: formData.usualScore,
      examScore: formData.examScore,
      totalScore: totalScore.value,
      grade: scoreGrade.value,
      remark: formData.remark
    }

    await scoreApi.inputScore(formData.id, data)
    ElMessage.success('成绩录入成功')
    
    dialogVisible.value = false
    handleQuery()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    studentNo: '',
    studentName: '',
    courseCode: '',
    courseName: '',
    semester: '',
    usualScore: undefined,
    examScore: undefined,
    remark: ''
  })
}

// 对话框关闭
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped lang="scss">
.score-container {
  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .el-pagination {
      margin-top: 20px;
      justify-content: flex-end;
    }

    .text-danger {
      color: #f56c6c;
      font-weight: bold;
    }
  }
}
</style>

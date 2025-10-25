<template>
  <div class="exam-container">
    <h2 class="page-title">考试管理</h2>

    <!-- 搜索表单 -->
    <el-card class="search-card">
      <el-form :model="searchForm" :inline="true">
        <el-form-item label="考试名称">
          <el-input v-model="searchForm.examName" placeholder="请输入考试名称" clearable />
        </el-form-item>
        <el-form-item label="课程ID">
          <el-input v-model="searchForm.courseId" placeholder="请输入课程ID" clearable />
        </el-form-item>
        <el-form-item label="考试类型">
          <el-select v-model="searchForm.examType" placeholder="请选择类型" clearable>
            <el-option label="期中考试" :value="1" />
            <el-option label="期末考试" :value="2" />
            <el-option label="随堂测验" :value="3" />
            <el-option label="补考" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="未开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">新增考试</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="examName" label="考试名称" width="180" show-overflow-tooltip />
        <el-table-column prop="courseName" label="课程名称" width="150" show-overflow-tooltip />
        <el-table-column prop="examType" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getExamTypeTag(row.examType)">
              {{ getExamTypeText(row.examType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="examTime" label="考试时间" width="180" />
        <el-table-column prop="duration" label="时长(分钟)" width="100" align="center" />
        <el-table-column prop="location" label="考场" width="120" />
        <el-table-column prop="totalScore" label="总分" width="80" align="center" />
        <el-table-column prop="passingScore" label="及格分" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="info">未开始</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">进行中</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning">已结束</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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
        @current-change="fetchData"
        @size-change="fetchData"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="考试名称" prop="examName">
              <el-input v-model="formData.examName" placeholder="请输入考试名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="课程ID" prop="courseId">
              <el-input-number v-model="formData.courseId" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="考试类型" prop="examType">
              <el-select v-model="formData.examType" placeholder="请选择类型" style="width: 100%">
                <el-option label="期中考试" :value="1" />
                <el-option label="期末考试" :value="2" />
                <el-option label="随堂测验" :value="3" />
                <el-option label="补考" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="未开始" :value="0" />
                <el-option label="进行中" :value="1" />
                <el-option label="已结束" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="考试时间" prop="examTime">
              <el-date-picker
                v-model="formData.examTime"
                type="datetime"
                placeholder="选择日期时间"
                style="width: 100%"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="考试时长" prop="duration">
              <el-input-number v-model="formData.duration" :min="30" :max="300" style="width: 100%" />
              <span style="margin-left: 8px; color: #909399;">分钟</span>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="考场" prop="location">
              <el-input v-model="formData.location" placeholder="如：A101" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="总分" prop="totalScore">
              <el-input-number v-model="formData.totalScore" :min="0" :max="200" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="及格分数" prop="passingScore">
              <el-input-number v-model="formData.passingScore" :min="0" :max="200" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="考试说明" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入考试说明"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import type { PageResult } from '@smart-campus/common'
import type { Exam } from '@smart-campus/common'
import { examApi } from '@smart-campus/common'
const { getExamList, createExam, updateExam, deleteExam } = examApi

const searchForm = reactive({
  examName: '',
  courseId: undefined as number | undefined,
  examType: undefined as 1 | 2 | 3 | 4 | undefined,
  status: undefined as 0 | 1 | 2 | undefined
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref<Exam[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增考试')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

const formData = reactive<Partial<Exam>>({
  id: undefined,
  examName: '',
  courseId: undefined,
  examType: 2,
  examTime: '',
  duration: 120,
  location: '',
  totalScore: 100,
  passingScore: 60,
  description: '',
  status: 0
})

const formRules: FormRules = {
  examName: [
    { required: true, message: '请输入考试名称', trigger: 'blur' }
  ],
  courseId: [
    { required: true, message: '请输入课程ID', trigger: 'blur' }
  ],
  examType: [
    { required: true, message: '请选择考试类型', trigger: 'change' }
  ],
  examTime: [
    { required: true, message: '请选择考试时间', trigger: 'change' }
  ],
  duration: [
    { required: true, message: '请输入考试时长', trigger: 'blur' }
  ]
}

// 获取考试类型文本
const getExamTypeText = (type: number) => {
  const map: Record<number, string> = {
    1: '期中考试',
    2: '期末考试',
    3: '随堂测验',
    4: '补考'
  }
  return map[type] || '未知'
}

// 获取考试类型标签
const getExamTypeTag = (type: number) => {
  const map: Record<number, any> = {
    1: 'warning',
    2: 'danger',
    3: 'primary',
    4: 'info'
  }
  return map[type] || 'info'
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

// 重置
const handleReset = () => {
  searchForm.examName = ''
  searchForm.courseId = undefined
  searchForm.examType = undefined
  searchForm.status = undefined
  pagination.current = 1
  fetchData()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增考试'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row: Exam) => {
  dialogTitle.value = '编辑考试'
  Object.assign(formData, {
    id: row.id,
    examName: row.examName,
    courseId: row.courseId,
    examType: row.examType,
    examTime: row.examTime,
    duration: row.duration,
    location: row.location,
    totalScore: row.totalScore,
    passingScore: row.passingScore,
    description: row.description,
    status: row.status
  })
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row: Exam) => {
  await ElMessageBox.confirm(`确认删除考试"${row.examName}"吗？`, '提示', {
    type: 'warning'
  })

  try {
    await deleteExam(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error: any) {
    ElMessage.error(error.message || '删除失败')
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate()

  submitLoading.value = true
  try {
    if (formData.id) {
      await updateExam(formData)
      ElMessage.success('更新成功')
    } else {
      await createExam(formData)
      ElMessage.success('创建成功')
    }

    dialogVisible.value = false
    fetchData()
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

// 对话框关闭回调
const handleDialogClose = () => {
  formRef.value?.resetFields()
  resetForm()
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    examName: '',
    courseId: undefined,
    examType: 2,
    examTime: '',
    duration: 120,
    location: '',
    totalScore: 100,
    passingScore: 60,
    description: '',
    status: 0
  })
}

// 获取数据
const fetchData = async () => {
  try {
    const result: PageResult<Exam> = await getExamList({
      current: pagination.current,
      size: pagination.size,
      examName: searchForm.examName || undefined,
      courseId: searchForm.courseId,
      examType: searchForm.examType,
      status: searchForm.status
    })

    tableData.value = result.records
    pagination.total = result.total
  } catch (error: any) {
    ElMessage.error(error.message || '获取数据失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.exam-container {
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 20px;
  }

  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .el-pagination {
      margin-top: 20px;
      justify-content: flex-end;
    }
  }
}
</style>

<template>
  <div class="class-container">
    <h2 class="page-title">班级管理</h2>

    <!-- 搜索表单 -->
    <el-card class="search-card">
      <el-form :model="searchForm" :inline="true">
        <el-form-item label="班级名称">
          <el-input v-model="searchForm.className" placeholder="请输入班级名称" clearable />
        </el-form-item>
        <el-form-item label="所属专业">
          <el-select v-model="searchForm.majorId" placeholder="请选择专业" clearable filterable>
            <el-option
              v-for="major in majorOptions"
              :key="major.id"
              :label="major.majorName"
              :value="major.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="年级">
          <el-input v-model="searchForm.grade" placeholder="请输入年级" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">新增班级</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="className" label="班级名称" width="150" />
        <el-table-column prop="classCode" label="班级代码" width="120" />
        <el-table-column prop="majorName" label="所属专业" width="150" />
        <el-table-column prop="grade" label="年级" width="100" align="center" />
        <el-table-column prop="advisorName" label="班主任" width="120" />
        <el-table-column prop="studentCount" label="班级人数" width="100" align="center" />
        <el-table-column prop="classroom" label="教室" width="120" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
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
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="班级名称" prop="className">
          <el-input v-model="formData.className" placeholder="请输入班级名称" />
        </el-form-item>

        <el-form-item label="班级代码" prop="classCode">
          <el-input v-model="formData.classCode" placeholder="请输入班级代码" />
        </el-form-item>

        <el-form-item label="所属专业" prop="majorId">
          <el-select v-model="formData.majorId" placeholder="请选择专业" filterable clearable style="width: 100%">
            <el-option
              v-for="major in majorOptions"
              :key="major.id"
              :label="major.majorName"
              :value="major.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="年级" prop="grade">
          <el-input v-model="formData.grade" placeholder="请输入年级（如：2024级）" />
        </el-form-item>

        <el-form-item label="教室" prop="classroom">
          <el-input v-model="formData.classroom" placeholder="请输入教室（如：教学楼A-101）" />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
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
import { classApi, majorApi, type PageResult } from '@smart-campus/common'
import type { SchoolClass } from '@smart-campus/common/api/modules/class'
import type { Major } from '@smart-campus/common/api/modules/major'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'

const searchForm = reactive({
  className: '',
  majorId: undefined as number | undefined,
  grade: '',
  status: undefined as 0 | 1 | undefined
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref<SchoolClass[]>([])
const majorOptions = ref<Major[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增班级')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

const formData = reactive<Partial<SchoolClass>>({
  id: undefined,
  className: '',
  classCode: '',
  majorId: undefined,
  grade: '',
  classroom: '',
  status: 1,
  remark: ''
})

const formRules: FormRules = {
  className: [
    { required: true, message: '请输入班级名称', trigger: 'blur' }
  ],
  classCode: [
    { required: true, message: '请输入班级代码', trigger: 'blur' }
  ],
  majorId: [
    { required: true, message: '请选择所属专业', trigger: 'change' }
  ]
}

// 加载专业选项
const loadMajorOptions = async () => {
  try {
    majorOptions.value = await majorApi.getAllMajors()
  } catch (error: any) {
    ElMessage.error(error.message || '加载专业列表失败')
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

// 重置
const handleReset = () => {
  searchForm.className = ''
  searchForm.majorId = undefined
  searchForm.grade = ''
  searchForm.status = undefined
  pagination.current = 1
  fetchData()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增班级'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row: SchoolClass) => {
  dialogTitle.value = '编辑班级'
  Object.assign(formData, {
    id: row.id,
    className: row.className,
    classCode: row.classCode,
    majorId: row.majorId,
    grade: row.grade,
    classroom: row.classroom,
    status: row.status,
    remark: row.remark
  })
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row: SchoolClass) => {
  await ElMessageBox.confirm(`确认删除班级"${row.className}"吗？`, '提示', {
    type: 'warning'
  })

  try {
    await classApi.deleteClass(row.id)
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
      await classApi.updateClass(formData.id, formData)
      ElMessage.success('更新成功')
    } else {
      await classApi.createClass(formData)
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
    className: '',
    classCode: '',
    majorId: undefined,
    grade: '',
    classroom: '',
    status: 1,
    remark: ''
  })
}

// 获取数据
const fetchData = async () => {
  try {
    const result: PageResult<SchoolClass> = await classApi.getClassList({
      current: pagination.current,
      size: pagination.size,
      className: searchForm.className || undefined,
      majorId: searchForm.majorId,
      grade: searchForm.grade || undefined,
      status: searchForm.status
    })

    tableData.value = result.records
    pagination.total = result.total
  } catch (error: any) {
    ElMessage.error(error.message || '获取数据失败')
  }
}

onMounted(() => {
  loadMajorOptions()
  fetchData()
})
</script>

<style lang="scss" scoped>
.class-container {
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

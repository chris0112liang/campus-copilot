<template>
  <div class="major-container">
    <h2 class="page-title">专业管理</h2>

    <!-- 搜索表单 -->
    <el-card class="search-card">
      <el-form :model="searchForm" :inline="true">
        <el-form-item label="专业名称">
          <el-input v-model="searchForm.majorName" placeholder="请输入专业名称" clearable />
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
          <el-button type="success" @click="handleAdd">新增专业</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="majorName" label="专业名称" width="200" />
        <el-table-column prop="majorCode" label="专业代码" width="120" />
        <el-table-column prop="category" label="专业类别" width="150" />
        <el-table-column prop="duration" label="学制(年)" width="100" align="center" />
        <el-table-column prop="degreeType" label="学位类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.degreeType === 1" type="success">学士</el-tag>
            <el-tag v-else-if="row.degreeType === 2" type="warning">硕士</el-tag>
            <el-tag v-else-if="row.degreeType === 3" type="danger">博士</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="department" label="所属院系" width="150" />
        <el-table-column prop="description" label="专业简介" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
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
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="专业名称" prop="majorName">
          <el-input v-model="formData.majorName" placeholder="请输入专业名称" />
        </el-form-item>

        <el-form-item label="专业代码" prop="majorCode">
          <el-input v-model="formData.majorCode" placeholder="请输入专业代码" />
        </el-form-item>

        <el-form-item label="专业类别" prop="category">
          <el-input v-model="formData.category" placeholder="请输入专业类别（如：工学、理学）" />
        </el-form-item>

        <el-form-item label="学制(年)" prop="duration">
          <el-input-number v-model="formData.duration" :min="1" :max="8" />
        </el-form-item>

        <el-form-item label="学位类型" prop="degreeType">
          <el-radio-group v-model="formData.degreeType">
            <el-radio :label="1">学士</el-radio>
            <el-radio :label="2">硕士</el-radio>
            <el-radio :label="3">博士</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="所属院系" prop="department">
          <el-input v-model="formData.department" placeholder="请输入所属院系" />
        </el-form-item>

        <el-form-item label="专业简介" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="4"
            placeholder="请输入专业简介"
          />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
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
import { majorApi, type PageResult } from '@smart-campus/common'
import type { Major } from '@smart-campus/common/api/modules/major'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'

const searchForm = reactive({
  majorName: '',
  status: undefined as 0 | 1 | undefined
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref<Major[]>([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增专业')
const submitLoading = ref(false)
const formRef = ref<FormInstance>()

const formData = reactive<Partial<Major>>({
  id: undefined,
  majorName: '',
  majorCode: '',
  category: '',
  duration: 4,
  degreeType: 1,
  department: '',
  description: '',
  status: 1
})

const formRules: FormRules = {
  majorName: [
    { required: true, message: '请输入专业名称', trigger: 'blur' }
  ],
  majorCode: [
    { required: true, message: '请输入专业代码', trigger: 'blur' }
  ]
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

// 重置
const handleReset = () => {
  searchForm.majorName = ''
  searchForm.status = undefined
  pagination.current = 1
  fetchData()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增专业'
  resetForm()
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row: Major) => {
  dialogTitle.value = '编辑专业'
  Object.assign(formData, {
    id: row.id,
    majorName: row.majorName,
    majorCode: row.majorCode,
    category: row.category,
    duration: row.duration,
    degreeType: row.degreeType,
    department: row.department,
    description: row.description,
    status: row.status
  })
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row: Major) => {
  await ElMessageBox.confirm(`确认删除专业"${row.majorName}"吗？`, '提示', {
    type: 'warning'
  })

  try {
    await majorApi.deleteMajor(row.id)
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
      await majorApi.updateMajor(formData.id, formData)
      ElMessage.success('更新成功')
    } else {
      await majorApi.createMajor(formData)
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
    majorName: '',
    majorCode: '',
    category: '',
    duration: 4,
    degreeType: 1,
    department: '',
    description: '',
    status: 1
  })
}

// 获取数据
const fetchData = async () => {
  try {
    const result: PageResult<Major> = await majorApi.getMajorList({
      current: pagination.current,
      size: pagination.size,
      majorName: searchForm.majorName || undefined,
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
.major-container {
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

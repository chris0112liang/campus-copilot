<template>
  <div class="student-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="queryForm" inline>
        <el-form-item label="学号">
          <el-input
            v-model="queryForm.studentNo"
            placeholder="请输入学号"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input
            v-model="queryForm.studentName"
            placeholder="请输入姓名"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="专业">
          <el-select
            v-model="queryForm.majorId"
            placeholder="请选择专业"
            clearable
            filterable
            style="width: 200px"
          >
            <el-option
              v-for="major in majorList"
              :key="major.id"
              :label="major.majorName"
              :value="major.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="班级">
          <el-select
            v-model="queryForm.classId"
            placeholder="请选择班级"
            clearable
            filterable
            style="width: 200px"
          >
            <el-option
              v-for="cls in classList"
              :key="cls.id"
              :label="cls.className"
              :value="cls.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="queryForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 150px"
          >
            <el-option label="在读" :value="1" />
            <el-option label="休学" :value="2" />
            <el-option label="退学" :value="3" />
            <el-option label="毕业" :value="4" />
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
          <span>学生列表</span>
          <div>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增学生
            </el-button>
            <el-button type="success" @click="handleImport">
              <el-icon><Upload /></el-icon>
              批量导入
            </el-button>
            <el-button type="warning" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出数据
            </el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="studentNo" label="学号" min-width="120" />
        <el-table-column prop="studentName" label="姓名" min-width="100" />
        <el-table-column prop="gender" label="性别" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.gender === 1" type="primary">男</el-tag>
            <el-tag v-else-if="row.gender === 2" type="danger">女</el-tag>
            <el-tag v-else type="info">未知</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号" min-width="180" />
        <el-table-column prop="phone" label="手机号" min-width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="majorName" label="专业" min-width="120" />
        <el-table-column prop="className" label="班级" min-width="120" />
        <el-table-column prop="enrollmentYear" label="入学年份" width="100" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">在读</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning">休学</el-tag>
            <el-tag v-else-if="row.status === 3" type="danger">退学</el-tag>
            <el-tag v-else-if="row.status === 4" type="info">毕业</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button link type="info" @click="handleView(row)">
              详情
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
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
            <el-form-item label="学号" prop="studentNo">
              <el-input
                v-model="formData.studentNo"
                placeholder="请输入学号"
                :disabled="!!formData.id"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="studentName">
              <el-input v-model="formData.studentName" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="formData.gender">
                <el-radio :label="0">未知</el-radio>
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生日期" prop="birthDate">
              <el-date-picker
                v-model="formData.birthDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="formData.idCard" placeholder="请输入身份证号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="formData.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="formData.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入学年份" prop="enrollmentYear">
              <el-date-picker
                v-model="formData.enrollmentYear"
                type="year"
                placeholder="选择年份"
                style="width: 100%"
                value-format="YYYY"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="专业" prop="majorId">
              <el-select
                v-model="formData.majorId"
                placeholder="请选择专业"
                filterable
                style="width: 100%"
                @change="handleMajorChange"
              >
                <el-option
                  v-for="major in majorList"
                  :key="major.id"
                  :label="major.majorName"
                  :value="major.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="班级" prop="classId">
              <el-select
                v-model="formData.classId"
                placeholder="请选择班级"
                filterable
                style="width: 100%"
              >
                <el-option
                  v-for="cls in filteredClassList"
                  :key="cls.id"
                  :label="cls.className"
                  :value="cls.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="在读" :value="1" />
                <el-option label="休学" :value="2" />
                <el-option label="退学" :value="3" />
                <el-option label="毕业" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="政治面貌">
              <el-select v-model="formData.politicalStatus" placeholder="请选择" style="width: 100%">
                <el-option label="群众" value="群众" />
                <el-option label="共青团员" value="共青团员" />
                <el-option label="中共党员" value="中共党员" />
                <el-option label="民主党派" value="民主党派" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="家庭住址">
              <el-input v-model="formData.address" placeholder="请输入家庭住址" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input
                v-model="formData.remark"
                type="textarea"
                :rows="3"
                placeholder="请输入备注"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 批量导入对话框 -->
    <el-dialog v-model="importDialogVisible" title="批量导入学生" width="600px">
      <div class="import-content">
        <el-alert
          title="导入说明"
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <template #default>
            <p>1. 请先下载导入模板，按照模板格式填写学生信息</p>
            <p>2. 支持 .xlsx 和 .xls 格式的Excel文件</p>
            <p>3. 单次最多导入1000条数据</p>
            <p>4. 学号不能重复，重复数据将被跳过</p>
          </template>
        </el-alert>

        <el-button type="primary" @click="handleDownloadTemplate" style="margin-bottom: 20px">
          <el-icon><Download /></el-icon>
          下载导入模板
        </el-button>

        <el-upload
          ref="uploadRef"
          :auto-upload="false"
          :on-change="handleFileChange"
          :limit="1"
          accept=".xlsx,.xls"
          drag
        >
          <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
          <div class="el-upload__text">
            将文件拖到此处，或<em>点击上传</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">
              只能上传 xlsx/xls 文件，且不超过5MB
            </div>
          </template>
        </el-upload>
      </div>

      <template #footer>
        <el-button @click="importDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="importLoading"
          @click="handleImportSubmit"
        >
          开始导入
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
  Plus,
  Upload,
  Download,
  UploadFilled
} from '@element-plus/icons-vue'
import { studentApi, majorApi, classApi } from '@smart-campus/common'

// 查询表单
const queryForm = reactive({
  current: 1,
  size: 10,
  studentNo: '',
  studentName: '',
  majorId: undefined,
  classId: undefined,
  status: undefined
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

// 专业和班级列表
const majorList = ref([])
const classList = ref([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = computed(() => (formData.id ? '编辑学生' : '新增学生'))
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: undefined,
  studentNo: '',
  studentName: '',
  gender: 1,
  birthDate: '',
  idCard: '',
  phone: '',
  email: '',
  majorId: undefined,
  classId: undefined,
  enrollmentYear: new Date().getFullYear().toString(),
  status: 1,
  politicalStatus: '群众',
  address: '',
  remark: ''
})

// 表单验证规则
const formRules = {
  studentNo: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { min: 6, max: 20, message: '学号长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  studentName: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  idCard: [
    {
      pattern: /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/,
      message: '请输入正确的身份证号',
      trigger: 'blur'
    }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  majorId: [
    { required: true, message: '请选择专业', trigger: 'change' }
  ],
  classId: [
    { required: true, message: '请选择班级', trigger: 'change' }
  ]
}

const formRef = ref()

// 根据选择的专业过滤班级
const filteredClassList = computed(() => {
  if (!formData.majorId) return []
  return classList.value.filter((cls: any) => cls.majorId === formData.majorId)
})

// 批量导入
const importDialogVisible = ref(false)
const importLoading = ref(false)
const uploadRef = ref()
const uploadFile = ref<File | null>(null)

// 查询学生列表
const handleQuery = async () => {
  loading.value = true
  try {
    const params = {
      ...queryForm,
      current: pagination.current,
      size: pagination.size
    }
    const result = await studentApi.getStudentList(params)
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
    studentNo: '',
    studentName: '',
    majorId: undefined,
    classId: undefined,
    status: undefined
  })
  pagination.current = 1
  handleQuery()
}

// 加载专业列表
const loadMajors = async () => {
  try {
    const result = await majorApi.getMajorList({ current: 1, size: 100 })
    majorList.value = result.records || []
  } catch (error) {
    console.error('加载专业列表失败', error)
  }
}

// 加载班级列表
const loadClasses = async () => {
  try {
    const result = await classApi.getClassList({ current: 1, size: 500 })
    classList.value = result.records || []
  } catch (error) {
    console.error('加载班级列表失败', error)
  }
}

// 专业改变时清空班级
const handleMajorChange = () => {
  formData.classId = undefined
}

// 新增学生
const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

// 编辑学生
const handleEdit = async (row: any) => {
  resetForm()
  try {
    const data = await studentApi.getStudentById(row.id)
    Object.assign(formData, data)
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('查询学生详情失败')
  }
}

// 查看详情
const handleView = (row: any) => {
  ElMessage.info('查看详情功能待实现')
}

// 删除学生
const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除学生"${row.studentName}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await studentApi.deleteStudent(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    submitLoading.value = true

    if (formData.id) {
      // 编辑
      await studentApi.updateStudent(formData.id, formData)
      ElMessage.success('更新成功')
    } else {
      // 新增
      await studentApi.createStudent(formData)
      ElMessage.success('创建成功')
    }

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
    gender: 1,
    birthDate: '',
    idCard: '',
    phone: '',
    email: '',
    majorId: undefined,
    classId: undefined,
    enrollmentYear: new Date().getFullYear().toString(),
    status: 1,
    politicalStatus: '群众',
    address: '',
    remark: ''
  })
}

// 对话框关闭
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

// 批量导入
const handleImport = () => {
  importDialogVisible.value = true
  uploadFile.value = null
}

// 文件改变
const handleFileChange = (file: any) => {
  uploadFile.value = file.raw
}

// 下载模板
const handleDownloadTemplate = () => {
  window.open('/api/students/template', '_blank')
}

// 导入提交
const handleImportSubmit = async () => {
  if (!uploadFile.value) {
    ElMessage.warning('请选择要导入的文件')
    return
  }

  importLoading.value = true
  try {
    const formData = new FormData()
    formData.append('file', uploadFile.value)

    await studentApi.importStudents(formData)
    ElMessage.success('导入成功')
    importDialogVisible.value = false
    handleQuery()
  } catch (error: any) {
    ElMessage.error(error.message || '导入失败')
  } finally {
    importLoading.value = false
  }
}

// 导出数据
const handleExport = () => {
  window.open('/api/students/export', '_blank')
}

onMounted(() => {
  handleQuery()
  loadMajors()
  loadClasses()
})
</script>

<style scoped lang="scss">
.student-container {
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
  }

  .import-content {
    .el-alert {
      p {
        margin: 5px 0;
      }
    }
  }
}
</style>

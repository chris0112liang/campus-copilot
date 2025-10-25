<template>
  <div class="course-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="queryForm" inline>
        <el-form-item label="课程代码">
          <el-input
            v-model="queryForm.courseCode"
            placeholder="请输入课程代码"
            clearable
            style="width: 200px"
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
        <el-form-item label="课程类型">
          <el-select
            v-model="queryForm.courseType"
            placeholder="请选择课程类型"
            clearable
            style="width: 150px"
          >
            <el-option label="必修课" value="REQUIRED" />
            <el-option label="选修课" value="ELECTIVE" />
            <el-option label="公共课" value="PUBLIC" />
            <el-option label="专业课" value="MAJOR" />
          </el-select>
        </el-form-item>
        <el-form-item label="授课教师">
          <el-select
            v-model="queryForm.teacherId"
            placeholder="请选择教师"
            clearable
            filterable
            style="width: 200px"
          >
            <el-option
              v-for="teacher in teacherList"
              :key="teacher.id"
              :label="teacher.realName"
              :value="teacher.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="学期">
          <el-input
            v-model="queryForm.semester"
            placeholder="如：2024-2025-1"
            clearable
            style="width: 180px"
          />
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
          <span>课程列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增课程
          </el-button>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="courseCode" label="课程代码" min-width="120" />
        <el-table-column prop="courseName" label="课程名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="courseType" label="课程类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.courseType === 'REQUIRED'" type="danger">必修课</el-tag>
            <el-tag v-else-if="row.courseType === 'ELECTIVE'" type="primary">选修课</el-tag>
            <el-tag v-else-if="row.courseType === 'PUBLIC'" type="success">公共课</el-tag>
            <el-tag v-else type="warning">专业课</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="credits" label="学分" width="80" align="center" />
        <el-table-column prop="hours" label="学时" width="80" align="center" />
        <el-table-column prop="teacherName" label="授课教师" min-width="100" />
        <el-table-column prop="semester" label="学期" width="140" />
        <el-table-column prop="maxStudents" label="容量" width="80" align="center">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.currentStudents >= row.maxStudents }">
              {{ row.currentStudents || 0 }} / {{ row.maxStudents }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '开课' : '停课' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button link type="info" @click="handleViewStudents(row)">
              学生名单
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
            <el-form-item label="课程代码" prop="courseCode">
              <el-input
                v-model="formData.courseCode"
                placeholder="请输入课程代码"
                :disabled="!!formData.id"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="课程名称" prop="courseName">
              <el-input v-model="formData.courseName" placeholder="请输入课程名称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="课程类型" prop="courseType">
              <el-select v-model="formData.courseType" placeholder="请选择课程类型" style="width: 100%">
                <el-option label="必修课" value="REQUIRED" />
                <el-option label="选修课" value="ELECTIVE" />
                <el-option label="公共课" value="PUBLIC" />
                <el-option label="专业课" value="MAJOR" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="授课教师" prop="teacherId">
              <el-select
                v-model="formData.teacherId"
                placeholder="请选择授课教师"
                filterable
                style="width: 100%"
              >
                <el-option
                  v-for="teacher in teacherList"
                  :key="teacher.id"
                  :label="`${teacher.realName} (${teacher.username})`"
                  :value="teacher.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="学分" prop="credits">
              <el-input-number
                v-model="formData.credits"
                :min="0"
                :max="10"
                :precision="1"
                :step="0.5"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="学时" prop="hours">
              <el-input-number
                v-model="formData.hours"
                :min="0"
                :max="200"
                :step="2"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="课程容量" prop="maxStudents">
              <el-input-number
                v-model="formData.maxStudents"
                :min="1"
                :max="500"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开课学期" prop="semester">
              <el-input
                v-model="formData.semester"
                placeholder="如：2024-2025-1"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="上课地点">
              <el-input v-model="formData.location" placeholder="请输入上课地点" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="上课时间">
              <el-input
                v-model="formData.scheduleTime"
                placeholder="如：周一 1-2节"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="课程状态" prop="status">
              <el-radio-group v-model="formData.status">
                <el-radio :label="1">开课</el-radio>
                <el-radio :label="0">停课</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="课程简介">
              <el-input
                v-model="formData.description"
                type="textarea"
                :rows="4"
                placeholder="请输入课程简介"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="教学目标">
              <el-input
                v-model="formData.objectives"
                type="textarea"
                :rows="3"
                placeholder="请输入教学目标"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="先修课程">
              <el-select
                v-model="formData.prerequisites"
                placeholder="请选择先修课程"
                multiple
                filterable
                style="width: 100%"
              >
                <el-option
                  v-for="course in courseList"
                  :key="course.id"
                  :label="course.courseName"
                  :value="course.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input
                v-model="formData.remark"
                type="textarea"
                :rows="2"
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

    <!-- 学生名单对话框 -->
    <el-dialog v-model="studentsDialogVisible" title="选课学生名单" width="900px">
      <el-table :data="studentsList" border stripe max-height="400">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="studentNo" label="学号" min-width="120" />
        <el-table-column prop="studentName" label="姓名" min-width="100" />
        <el-table-column prop="majorName" label="专业" min-width="120" />
        <el-table-column prop="className" label="班级" min-width="100" />
        <el-table-column prop="enrollTime" label="选课时间" min-width="160" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">已选</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning">待审核</el-tag>
            <el-tag v-else type="info">已退选</el-tag>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button type="primary" @click="studentsDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { courseApi, userApi } from '@smart-campus/common'

// 查询表单
const queryForm = reactive({
  current: 1,
  size: 10,
  courseCode: '',
  courseName: '',
  courseType: '',
  teacherId: undefined,
  semester: ''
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

// 教师列表
const teacherList = ref([])
// 课程列表（用于先修课程选择）
const courseList = ref([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = computed(() => (formData.id ? '编辑课程' : '新增课程'))
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: undefined,
  courseCode: '',
  courseName: '',
  courseType: 'REQUIRED',
  credits: 2,
  hours: 32,
  teacherId: undefined,
  semester: '',
  maxStudents: 100,
  location: '',
  scheduleTime: '',
  description: '',
  objectives: '',
  prerequisites: [],
  status: 1,
  remark: ''
})

// 表单验证规则
const formRules = {
  courseCode: [
    { required: true, message: '请输入课程代码', trigger: 'blur' },
    { min: 3, max: 20, message: '课程代码长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  courseName: [
    { required: true, message: '请输入课程名称', trigger: 'blur' }
  ],
  courseType: [
    { required: true, message: '请选择课程类型', trigger: 'change' }
  ],
  credits: [
    { required: true, message: '请输入学分', trigger: 'blur' }
  ],
  hours: [
    { required: true, message: '请输入学时', trigger: 'blur' }
  ],
  teacherId: [
    { required: true, message: '请选择授课教师', trigger: 'change' }
  ],
  semester: [
    { required: true, message: '请输入开课学期', trigger: 'blur' },
    { pattern: /^\d{4}-\d{4}-[12]$/, message: '学期格式不正确，如：2024-2025-1', trigger: 'blur' }
  ],
  maxStudents: [
    { required: true, message: '请输入课程容量', trigger: 'blur' }
  ]
}

const formRef = ref()

// 学生名单对话框
const studentsDialogVisible = ref(false)
const studentsList = ref([])

// 查询课程列表
const handleQuery = async () => {
  loading.value = true
  try {
    const params = {
      ...queryForm,
      current: pagination.current,
      size: pagination.size
    }
    const result = await courseApi.getCourseList(params)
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
    courseCode: '',
    courseName: '',
    courseType: '',
    teacherId: undefined,
    semester: ''
  })
  pagination.current = 1
  handleQuery()
}

// 加载教师列表
const loadTeachers = async () => {
  try {
    // 查询所有用户，筛选教师角色
    const result = await userApi.getUserList({ current: 1, size: 200 })
    teacherList.value = result.records || []
  } catch (error) {
    console.error('加载教师列表失败', error)
  }
}

// 加载课程列表（用于先修课程）
const loadCourses = async () => {
  try {
    const result = await courseApi.getCourseList({ current: 1, size: 500 })
    courseList.value = result.records || []
  } catch (error) {
    console.error('加载课程列表失败', error)
  }
}

// 新增课程
const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

// 编辑课程
const handleEdit = async (row: any) => {
  resetForm()
  try {
    const data = await courseApi.getCourseById(row.id)
    Object.assign(formData, data)
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('查询课程详情失败')
  }
}

// 删除课程
const handleDelete = (row: any) => {
  ElMessageBox.confirm(
    `确定要删除课程"${row.courseName}"吗？删除后选课记录也将被删除。`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await courseApi.deleteCourse(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 查看学生名单
const handleViewStudents = async (row: any) => {
  try {
    // 调用API查询该课程的选课学生列表
    const data = await courseApi.getCourseStudents(row.id)
    studentsList.value = data || []
    studentsDialogVisible.value = true
  } catch (error) {
    ElMessage.error('查询学生名单失败')
  }
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    submitLoading.value = true

    const data = { ...formData }

    if (formData.id) {
      // 编辑
      await courseApi.updateCourse(formData.id, data)
      ElMessage.success('更新成功')
    } else {
      // 新增
      await courseApi.createCourse(data)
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
    courseCode: '',
    courseName: '',
    courseType: 'REQUIRED',
    credits: 2,
    hours: 32,
    teacherId: undefined,
    semester: '',
    maxStudents: 100,
    location: '',
    scheduleTime: '',
    description: '',
    objectives: '',
    prerequisites: [],
    status: 1,
    remark: ''
  })
}

// 对话框关闭
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

onMounted(() => {
  handleQuery()
  loadTeachers()
  loadCourses()
})
</script>

<style scoped lang="scss">
.course-container {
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
    }
  }
}
</style>

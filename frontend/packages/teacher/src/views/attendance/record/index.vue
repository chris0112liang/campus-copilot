<template>
  <div class="attendance-record-container">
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
        <el-form-item label="考勤日期">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="考勤状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable>
            <el-option label="正常" value="normal" />
            <el-option label="迟到" value="late" />
            <el-option label="早退" value="early" />
            <el-option label="缺勤" value="absent" />
            <el-option label="请假" value="leave" />
          </el-select>
        </el-form-item>
        <el-form-item label="学生姓名">
          <el-input
            v-model="searchForm.studentName"
            placeholder="请输入学生姓名"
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
            导出
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计信息 -->
    <el-row :gutter="20" class="statistics-row">
      <el-col :xs="24" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon normal">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">正常签到</div>
              <div class="stat-value">{{ statistics.normal }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon late">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">迟到</div>
              <div class="stat-value">{{ statistics.late }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon absent">
              <el-icon><CircleClose /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">缺勤</div>
              <div class="stat-value">{{ statistics.absent }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-icon leave">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">请假</div>
              <div class="stat-value">{{ statistics.leave }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 考勤记录表格 -->
    <el-card class="table-card">
      <el-table
        :data="tableData"
        v-loading="loading"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="studentNo" label="学号" width="100" />
        <el-table-column prop="studentName" label="姓名" width="100" />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="courseName" label="课程" min-width="150" />
        <el-table-column prop="attendanceDate" label="考勤日期" width="110" />
        <el-table-column prop="attendanceTime" label="签到时间" width="100" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150">
          <template #default="{ row }">
            <span v-if="row.remark">{{ row.remark }}</span>
            <span v-else class="no-remark">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              link
              @click="handleEdit(row)"
            >
              修改
            </el-button>
            <el-button
              type="success"
              size="small"
              link
              @click="handleMakeup(row)"
              v-if="row.status === 'absent'"
            >
              补签
            </el-button>
            <el-button
              type="danger"
              size="small"
              link
              @click="handleDelete(row)"
            >
              删除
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
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 修改考勤对话框 -->
    <el-dialog
      v-model="editDialog"
      title="修改考勤记录"
      width="500px"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
      >
        <el-form-item label="学生姓名">
          <el-input v-model="editForm.studentName" disabled />
        </el-form-item>
        <el-form-item label="考勤日期">
          <el-input v-model="editForm.attendanceDate" disabled />
        </el-form-item>
        <el-form-item label="考勤状态" prop="status">
          <el-select v-model="editForm.status" placeholder="请选择状态">
            <el-option label="正常" value="normal" />
            <el-option label="迟到" value="late" />
            <el-option label="早退" value="early" />
            <el-option label="缺勤" value="absent" />
            <el-option label="请假" value="leave" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="editForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editDialog = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { attendanceApi, courseApi, useUserStore } from '@smart-campus/common'
import {
  Search,
  Refresh,
  Download,
  CircleCheck,
  CircleClose,
  Clock,
  Document
} from '@element-plus/icons-vue'

const userStore = useUserStore()

// 搜索表单
const searchForm = reactive({
  courseId: null as number | null,
  dateRange: [] as string[],
  status: '',
  studentName: ''
})

// 分页参数
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

// 统计数据
const statistics = reactive({
  normal: 0,
  late: 0,
  absent: 0,
  leave: 0
})

// 表格数据
const tableData = ref<any[]>([])
const loading = ref(false)

// 课程列表
const courseList = ref<any[]>([])

// 修改对话框
const editDialog = ref(false)
const editFormRef = ref()
const editForm = reactive({
  id: 0,
  studentName: '',
  attendanceDate: '',
  status: '',
  remark: ''
})

// 表单验证规则
const editRules = {
  status: [
    { required: true, message: '请选择考勤状态', trigger: 'change' }
  ]
}

// 获取状态类型
const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    normal: 'success',
    late: 'warning',
    early: 'warning',
    absent: 'danger',
    leave: 'info'
  }
  return map[status] || ''
}

// 获取状态标签
const getStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    normal: '正常',
    late: '迟到',
    early: '早退',
    absent: '缺勤',
    leave: '请假'
  }
  return map[status] || status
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

// 获取考勤记录
const fetchAttendanceRecords = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size,
      teacherId: userStore.userInfo?.id
    }

    // 添加搜索条件
    if (searchForm.courseId) {
      params.courseId = searchForm.courseId
    }
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    if (searchForm.status) {
      params.status = searchForm.status
    }
    if (searchForm.studentName) {
      params.studentName = searchForm.studentName
    }

    const response = await attendanceApi.pageAttendances(params)

    if (response.code === 200 && response.data) {
      tableData.value = response.data.records.map((record: any) => ({
        id: record.id,
        studentNo: record.studentNo || record.studentCode,
        studentName: record.studentName,
        className: record.className || '未分配',
        courseName: record.courseName,
        attendanceDate: record.attendanceDate,
        attendanceTime: record.attendanceTime || record.signTime,
        status: record.status,
        remark: record.remark
      }))
      pagination.total = response.data.total

      // 更新统计数据
      updateStatistics()
    }
  } catch (error) {
    console.error('获取考勤记录失败:', error)
    ElMessage.error('获取考勤记录失败')
  } finally {
    loading.value = false
  }
}

// 更新统计数据
const updateStatistics = () => {
  statistics.normal = tableData.value.filter(r => r.status === 'normal').length
  statistics.late = tableData.value.filter(r => r.status === 'late').length
  statistics.absent = tableData.value.filter(r => r.status === 'absent').length
  statistics.leave = tableData.value.filter(r => r.status === 'leave').length
}

// 课程改变
const handleCourseChange = () => {
  fetchAttendanceRecords()
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchAttendanceRecords()
}

// 重置
const handleReset = () => {
  searchForm.courseId = null
  searchForm.dateRange = []
  searchForm.status = ''
  searchForm.studentName = ''
  handleSearch()
}

// 导出
const handleExport = () => {
  ElMessage.info('正在导出考勤记录...')
  // TODO: 实现导出功能
}

// 修改考勤
const handleEdit = (row: any) => {
  editForm.id = row.id
  editForm.studentName = row.studentName
  editForm.attendanceDate = row.attendanceDate
  editForm.status = row.status
  editForm.remark = row.remark || ''
  editDialog.value = true
}

// 提交修改
const submitEdit = async () => {
  const valid = await editFormRef.value?.validate()
  if (!valid) return

  try {
    const response = await attendanceApi.updateAttendance(editForm.id, {
      status: editForm.status,
      remark: editForm.remark
    })

    if (response.code === 200) {
      ElMessage.success('修改成功')
      editDialog.value = false
      fetchAttendanceRecords()
    }
  } catch (error) {
    ElMessage.error('修改失败')
  }
}

// 补签
const handleMakeup = async (row: any) => {
  await ElMessageBox.confirm(
    `确定要为学生【${row.studentName}】补签吗？`,
    '补签确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )

  try {
    const response = await attendanceApi.makeupAttendance({
      studentId: row.studentId,
      courseId: row.courseId,
      attendanceDate: row.attendanceDate,
      status: 'normal',
      remark: '教师补签'
    })

    if (response.code === 200) {
      ElMessage.success('补签成功')
      fetchAttendanceRecords()
    }
  } catch (error) {
    ElMessage.error('补签失败')
  }
}

// 删除
const handleDelete = async (row: any) => {
  await ElMessageBox.confirm(
    `确定要删除该考勤记录吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )

  try {
    const response = await attendanceApi.deleteAttendance(row.id)

    if (response.code === 200) {
      ElMessage.success('删除成功')
      fetchAttendanceRecords()
    }
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.size = size
  fetchAttendanceRecords()
}

// 页码改变
const handlePageChange = (page: number) => {
  pagination.page = page
  fetchAttendanceRecords()
}

// 初始化
onMounted(() => {
  fetchCourseList()
  fetchAttendanceRecords()
})
</script>

<style scoped lang="scss">
.attendance-record-container {
  padding: 20px;

  .search-card {
    margin-bottom: 20px;

    .search-form {
      .el-form-item {
        margin-bottom: 0;
      }
    }
  }

  .statistics-row {
    margin-bottom: 20px;

    .stat-card {
      .stat-item {
        display: flex;
        align-items: center;
        gap: 15px;

        .stat-icon {
          width: 50px;
          height: 50px;
          border-radius: 8px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 24px;

          &.normal {
            background: #e8f5e9;
            color: #66bb6a;
          }

          &.late {
            background: #fff3e0;
            color: #ffa726;
          }

          &.absent {
            background: #ffebee;
            color: #ef5350;
          }

          &.leave {
            background: #e3f2fd;
            color: #42a5f5;
          }
        }

        .stat-content {
          .stat-title {
            font-size: 14px;
            color: #909399;
            margin-bottom: 5px;
          }

          .stat-value {
            font-size: 24px;
            font-weight: 600;
            color: #303133;
          }
        }
      }
    }
  }

  .table-card {
    .no-remark {
      color: #c0c4cc;
    }

    .pagination-container {
      display: flex;
      justify-content: center;
      padding: 20px 0;
    }
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .attendance-record-container {
    padding: 10px;

    .statistics-row {
      .el-col {
        margin-bottom: 10px;
      }
    }
  }
}</style>
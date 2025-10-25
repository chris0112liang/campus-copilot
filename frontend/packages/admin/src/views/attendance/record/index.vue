<!--
  考勤记录管理页面

  @author BaSui
  @date 2025-10-11
  @description 考勤记录查询、手动点名、考勤统计、导出功能
-->
<template>
  <div class="attendance-record-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="queryForm" inline>
        <el-form-item label="学生姓名">
          <el-input
            v-model="queryForm.studentName"
            placeholder="请输入学生姓名"
            clearable
            style="width: 150px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="学号">
          <el-input
            v-model="queryForm.studentNo"
            placeholder="请输入学号"
            clearable
            style="width: 150px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="课程名称">
          <el-input
            v-model="queryForm.courseName"
            placeholder="请输入课程名称"
            clearable
            style="width: 150px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="考勤状态">
          <el-select
            v-model="queryForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 120px"
          >
            <el-option label="正常" value="PRESENT" />
            <el-option label="迟到" value="LATE" />
            <el-option label="早退" value="EARLY_LEAVE" />
            <el-option label="旷课" value="ABSENT" />
            <el-option label="请假" value="LEAVE" />
          </el-select>
        </el-form-item>
        <el-form-item label="签到方式">
          <el-select
            v-model="queryForm.checkInMethod"
            placeholder="请选择方式"
            clearable
            style="width: 120px"
          >
            <el-option label="签到码" value="SIGN_CODE" />
            <el-option label="手动录入" value="MANUAL" />
            <el-option label="GPS定位" value="GPS" />
            <el-option label="人脸识别" value="FACE" />
          </el-select>
        </el-form-item>
        <el-form-item label="考勤日期">
          <el-date-picker
            v-model="queryForm.attendanceDate"
            type="date"
            placeholder="请选择日期"
            value-format="YYYY-MM-DD"
            clearable
            style="width: 150px"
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
          <el-button type="success" @click="handleManualCheckIn">
            <el-icon><Edit /></el-icon>
            手动点名
          </el-button>
          <el-button type="warning" @click="handleStatistics">
            <el-icon><DataAnalysis /></el-icon>
            考勤统计
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>考勤记录列表</span>
          <div class="header-actions">
            <el-button type="info" size="small" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出数据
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
        <el-table-column prop="studentName" label="学生姓名" width="100" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="courseName" label="课程名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="attendanceDate" label="考勤日期" width="110" align="center" />
        <el-table-column prop="checkInTime" label="签到时间" width="90" align="center">
          <template #default="{ row }">
            {{ row.checkInTime ? row.checkInTime.substring(11, 16) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="考勤状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="checkInMethod" label="签到方式" width="100" align="center">
          <template #default="{ row }">
            {{ getCheckInMethodText(row.checkInMethod) }}
          </template>
        </el-table-column>
        <el-table-column prop="location" label="签到位置" min-width="150" show-overflow-tooltip />
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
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

    <!-- 手动点名对话框 -->
    <el-dialog
      v-model="manualDialogVisible"
      title="手动点名录入"
      width="600px"
      @close="handleManualDialogClose"
    >
      <el-form
        ref="manualFormRef"
        :model="manualForm"
        :rules="manualFormRules"
        label-width="120px"
      >
        <el-form-item label="学生" prop="studentId">
          <el-select
            v-model="manualForm.studentId"
            placeholder="请选择学生"
            filterable
            remote
            :remote-method="searchStudents"
            :loading="studentSearchLoading"
            style="width: 100%"
          >
            <el-option
              v-for="student in studentList"
              :key="student.id"
              :label="`${student.name} (${student.studentNo})`"
              :value="student.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程" prop="courseId">
          <el-select
            v-model="manualForm.courseId"
            placeholder="请选择课程"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="course in courseList"
              :key="course.id"
              :label="course.name"
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="考勤日期" prop="attendanceDate">
          <el-date-picker
            v-model="manualForm.attendanceDate"
            type="date"
            placeholder="请选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="考勤状态" prop="status">
          <el-radio-group v-model="manualForm.status">
            <el-radio label="PRESENT">正常</el-radio>
            <el-radio label="LATE">迟到</el-radio>
            <el-radio label="ABSENT">旷课</el-radio>
            <el-radio label="LEAVE">请假</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="manualForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="manualDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="manualLoading" @click="handleManualSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 考勤统计对话框 -->
    <el-dialog v-model="statisticsDialogVisible" title="考勤统计" width="800px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="总考勤次数">
          <span class="stat-number">{{ statistics.total }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="正常">
          <span class="stat-number success">{{ statistics.present }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="迟到">
          <span class="stat-number warning">{{ statistics.late }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="早退">
          <span class="stat-number warning">{{ statistics.earlyLeave }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="旷课">
          <span class="stat-number danger">{{ statistics.absent }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="请假">
          <span class="stat-number info">{{ statistics.leave }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="出勤率">
          <el-progress :percentage="statistics.attendanceRate" :color="getProgressColor(statistics.attendanceRate)" />
        </el-descriptions-item>
        <el-descriptions-item label="迟到率">
          <el-progress :percentage="statistics.lateRate" color="#e6a23c" />
        </el-descriptions-item>
        <el-descriptions-item label="旷课率">
          <el-progress :percentage="statistics.absentRate" color="#f56c6c" />
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button type="primary" @click="statisticsDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 编辑考勤对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑考勤记录"
      width="600px"
      @close="handleEditDialogClose"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editFormRules"
        label-width="120px"
      >
        <el-form-item label="学生">
          <el-input v-model="editForm.studentName" disabled />
        </el-form-item>
        <el-form-item label="课程">
          <el-input v-model="editForm.courseName" disabled />
        </el-form-item>
        <el-form-item label="考勤日期">
          <el-input v-model="editForm.attendanceDate" disabled />
        </el-form-item>
        <el-form-item label="考勤状态" prop="status">
          <el-radio-group v-model="editForm.status">
            <el-radio label="PRESENT">正常</el-radio>
            <el-radio label="LATE">迟到</el-radio>
            <el-radio label="ABSENT">旷课</el-radio>
            <el-radio label="LEAVE">请假</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="editForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="editLoading" @click="handleEditSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Edit, Download, Delete, DataAnalysis } from '@element-plus/icons-vue'
import {
  pageAttendances,
  manualRecord,
  updateAttendanceStatus,
  deleteAttendance,
  getAttendanceStatistics,
  pageCourses,
  searchStudents as searchStudentsApi,
  exportExcel
} from '@smart-campus/common'

/**
 * 考勤记录类型
 */
interface AttendanceRecord {
  id: number
  studentId: number
  studentName: string
  studentNo: string
  courseId: number
  courseName: string
  attendanceDate: string
  checkInTime: string
  status: string
  checkInMethod: string
  location?: string
  remark?: string
  createTime: string
}

/**
 * 查询表单数据
 */
const queryForm = reactive({
  studentName: '',
  studentNo: '',
  courseName: '',
  status: undefined as string | undefined,
  checkInMethod: undefined as string | undefined,
  attendanceDate: ''
})

/**
 * 分页数据
 */
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

/**
 * 表格数据
 */
const tableData = ref<AttendanceRecord[]>([])
const loading = ref(false)

/**
 * 已选中的行ID列表
 */
const selectedIds = ref<number[]>([])

/**
 * 手动点名对话框
 */
const manualDialogVisible = ref(false)
const manualLoading = ref(false)
const manualForm = reactive({
  studentId: 0,
  courseId: 0,
  attendanceDate: '',
  status: 'PRESENT',
  remark: ''
})

const manualFormRules = {
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  attendanceDate: [{ required: true, message: '请选择考勤日期', trigger: 'change' }],
  status: [{ required: true, message: '请选择考勤状态', trigger: 'change' }]
}

const manualFormRef = ref()

/**
 * 学生列表（搜索）
 */
const studentList = ref<any[]>([])
const studentSearchLoading = ref(false)

/**
 * 课程列表
 */
const courseList = ref<any[]>([])

/**
 * 考勤统计对话框
 */
const statisticsDialogVisible = ref(false)
const statistics = reactive({
  total: 0,
  present: 0,
  late: 0,
  earlyLeave: 0,
  absent: 0,
  leave: 0,
  attendanceRate: 0,
  lateRate: 0,
  absentRate: 0
})

/**
 * 编辑考勤对话框
 */
const editDialogVisible = ref(false)
const editLoading = ref(false)
const editForm = reactive({
  id: 0,
  studentName: '',
  courseName: '',
  attendanceDate: '',
  status: 'PRESENT',
  remark: ''
})

const editFormRules = {
  status: [{ required: true, message: '请选择考勤状态', trigger: 'change' }]
}

const editFormRef = ref()

/**
 * 获取考勤状态类型
 */
const getStatusType = (status: string): string => {
  const typeMap: Record<string, string> = {
    PRESENT: 'success',
    LATE: 'warning',
    EARLY_LEAVE: 'warning',
    ABSENT: 'danger',
    LEAVE: 'info'
  }
  return typeMap[status] || 'info'
}

/**
 * 获取考勤状态文本
 */
const getStatusText = (status: string): string => {
  const textMap: Record<string, string> = {
    PRESENT: '正常',
    LATE: '迟到',
    EARLY_LEAVE: '早退',
    ABSENT: '旷课',
    LEAVE: '请假'
  }
  return textMap[status] || '未知'
}

/**
 * 获取签到方式文本
 */
const getCheckInMethodText = (method: string): string => {
  const methodMap: Record<string, string> = {
    SIGN_CODE: '签到码',
    GPS: 'GPS定位',
    FACE: '人脸识别',
    MANUAL: '手动录入'
  }
  return methodMap[method] || '未知'
}

/**
 * 获取进度条颜色
 */
const getProgressColor = (percentage: number): string => {
  if (percentage >= 90) return '#67c23a'
  if (percentage >= 80) return '#e6a23c'
  return '#f56c6c'
}

/**
 * 查询考勤记录列表
 */
const handleQuery = async () => {
  loading.value = true
  try {
    // 调用API查询考勤记录
    const params: any = {
      pageNum: pagination.current,
      pageSize: pagination.size
    }
    
    // 添加查询条件（暂时只支持后端已有的字段）
    if (queryForm.status) {
      params.attendanceStatus = queryForm.status
    }
    if (queryForm.attendanceDate) {
      // 查询指定日期的记录
      params.startDate = queryForm.attendanceDate
      params.endDate = queryForm.attendanceDate
    }
    
    const result = await pageAttendances(params)
    
    // 处理返回数据，映射字段名
    tableData.value = (result.records || []).map((item: any) => ({
      ...item,
      status: item.attendanceStatus, // 后端叫attendanceStatus，前端叫status
      location: item.checkInLocation || '', // 字段名映射
      studentNo: item.studentNo || '' // 确保有学号字段
    }))
    pagination.total = result.total
  } catch (error) {
    console.error('查询考勤记录失败:', error)
    ElMessage.error('查询失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

/**
 * 重置查询条件
 */
const handleReset = () => {
  Object.assign(queryForm, {
    studentName: '',
    studentNo: '',
    courseName: '',
    status: undefined,
    checkInMethod: undefined,
    attendanceDate: ''
  })
  pagination.current = 1
  handleQuery()
}

/**
 * 手动点名
 */
const handleManualCheckIn = () => {
  resetManualForm()
  manualDialogVisible.value = true
}

/**
 * 搜索学生
 */
const searchStudents = async (query: string) => {
  if (!query) {
    studentList.value = []
    return
  }

  studentSearchLoading.value = true
  try {
    // 艹，调用真实API搜索学生（考勤手动点名专用）
    const result = await searchStudentsApi({
      current: 1,
      size: 50, // 手动点名通常显示50个学生即可
      keyword: query,
      roleKey: 'ROLE_STUDENT' // 只搜索学生角色
    })
    
    // 将后端User数据映射为页面需要的格式
    studentList.value = (result.records || []).map((user: any) => ({
      id: user.id,
      name: user.realName || user.username, // 后端字段是realName
      studentNo: user.studentNo || ''
    }))
  } catch (error) {
    console.error('搜索学生失败:', error)
    studentList.value = [] // 失败时清空列表
  } finally {
    studentSearchLoading.value = false
  }
}

/**
 * 提交手动点名
 */
const handleManualSubmit = async () => {
  try {
    await manualFormRef.value?.validate()
    manualLoading.value = true

    // 调用API手动录入考勤
    await manualRecord({
      courseId: manualForm.courseId,
      studentId: manualForm.studentId,
      attendanceDate: manualForm.attendanceDate,
      status: manualForm.status,
      remark: manualForm.remark
    })

    ElMessage.success('录入成功')
    manualDialogVisible.value = false
    handleQuery()
  } catch (error) {
    console.error('手动录入考勤失败:', error)
    if (error !== false) {
      ElMessage.error('录入失败，请稍后重试')
    }
  } finally {
    manualLoading.value = false
  }
}

/**
 * 重置手动点名表单
 */
const resetManualForm = () => {
  Object.assign(manualForm, {
    studentId: 0,
    courseId: 0,
    attendanceDate: new Date().toISOString().split('T')[0],
    status: 'PRESENT',
    remark: ''
  })
}

/**
 * 手动点名对话框关闭
 */
const handleManualDialogClose = () => {
  manualFormRef.value?.resetFields()
}

/**
 * 考勤统计
 */
const handleStatistics = async () => {
  try {
    // 艹，调用API查询考勤统计（基于当前查询条件）
    const params: any = {}
    
    // 如果有日期范围，传递给统计API
    if (queryForm.attendanceDate) {
      params.startDate = queryForm.attendanceDate
      params.endDate = queryForm.attendanceDate
    }
    
    // TODO: 后续可以添加studentId/courseId过滤
    
    const result = await getAttendanceStatistics(params)
    
    // 将API返回的数据赋值给statistics对象
    Object.assign(statistics, result)

    statisticsDialogVisible.value = true
  } catch (error) {
    console.error('查询考勤统计失败:', error)
    ElMessage.error('查询统计失败，请稍后重试')
  }
}

/**
 * 编辑考勤记录
 */
const handleEdit = (row: AttendanceRecord) => {
  Object.assign(editForm, {
    id: row.id,
    studentName: row.studentName,
    courseName: row.courseName,
    attendanceDate: row.attendanceDate,
    status: row.status,
    remark: row.remark
  })
  editDialogVisible.value = true
}

/**
 * 提交编辑
 */
const handleEditSubmit = async () => {
  try {
    await editFormRef.value?.validate()
    editLoading.value = true

    // 艹，调用API更新考勤记录状态
    await updateAttendanceStatus(editForm.id, {
      status: editForm.status,
      remark: editForm.remark
    })
    ElMessage.success('更新成功')
    editDialogVisible.value = false
    handleQuery()
  } catch (error) {
    console.error('更新考勤记录失败:', error)
    if (error !== false) {
      ElMessage.error('更新失败，请稍后重试')
    }
  } finally {
    editLoading.value = false
  }
}

/**
 * 编辑对话框关闭
 */
const handleEditDialogClose = () => {
  editFormRef.value?.resetFields()
}

/**
 * 删除考勤记录
 */
const handleDelete = (row: AttendanceRecord) => {
  ElMessageBox.confirm(
    `确定要删除学生"${row.studentName}"在${row.attendanceDate}的考勤记录吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 艹，调用API删除考勤记录
      await deleteAttendance(row.id)

      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      console.error('删除考勤记录失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

/**
 * 导出数据
 */
const handleExport = () => {
  if (tableData.value.length === 0) {
    ElMessage.warning('暂无数据可导出')
    return
  }

  try {
    // 准备导出数据，添加状态文本
    const exportData = tableData.value.map(row => ({
      studentName: row.studentName,
      studentNo: row.studentNo,
      courseName: row.courseName,
      attendanceDate: row.attendanceDate,
      checkInTime: row.checkInTime || '-',
      statusText: row.status === 'PRESENT' ? '正常' :
                  row.status === 'LATE' ? '迟到' :
                  row.status === 'EARLY_LEAVE' ? '早退' :
                  row.status === 'ABSENT' ? '旷课' : '请假',
      checkInMethodText: row.checkInMethod === 'SIGN_CODE' ? '签到码' :
                         row.checkInMethod === 'GPS' ? 'GPS定位' :
                         row.checkInMethod === 'FACE' ? '人脸识别' :
                         row.checkInMethod === 'MANUAL' ? '手动录入' : '-',
      location: row.location || '-',
      lateMinutes: row.lateMinutes || 0,
      remark: row.remark || '-'
    }))

    // 调用导出工具函数
    exportExcel(exportData, {
      filename: `考勤记录_${new Date().toLocaleDateString().replace(/\//g, '')}`,
      headers: {
        studentName: '学生姓名',
        studentNo: '学号',
        courseName: '课程名称',
        attendanceDate: '考勤日期',
        checkInTime: '签到时间',
        statusText: '考勤状态',
        checkInMethodText: '签到方式',
        location: '签到地点',
        lateMinutes: '迟到分钟数',
        remark: '备注'
      }
    })

    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请稍后重试')
  }
}

/**
 * 表格选择变化
 */
const handleSelectionChange = (selection: AttendanceRecord[]) => {
  selectedIds.value = selection.map(item => item.id)
}

/**
 * 加载课程列表
 */
const loadCourseList = async () => {
  try {
    // 艹，获取所有课程（设置较大的pageSize）
    const result = await pageCourses({ current: 1, size: 100 })
    courseList.value = (result.records || []).map((course: any) => ({
      id: course.id,
      name: course.courseName || course.name
    }))
  } catch (error) {
    console.error('加载课程列表失败:', error)
    // 失败时使用空数组，不影响其他功能
    courseList.value = []
  }
}

/**
 * 页面初始化
 */
onMounted(() => {
  handleQuery()
  // 艹，加载课程列表（使用真实API）
  loadCourseList()
})
</script>

<style scoped lang="scss">
.attendance-record-container {
  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .header-actions {
        display: flex;
        gap: 10px;
      }
    }

    .el-pagination {
      margin-top: 20px;
      justify-content: flex-end;
    }
  }

  .stat-number {
    font-size: 18px;
    font-weight: bold;
    color: #409eff;

    &.success {
      color: #67c23a;
    }

    &.warning {
      color: #e6a23c;
    }

    &.danger {
      color: #f56c6c;
    }

    &.info {
      color: #909399;
    }
  }
}
</style>

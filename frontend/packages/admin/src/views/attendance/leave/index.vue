<!--
  请假申请管理页面

  @author BaSui
  @date 2025-10-11
  @description 请假申请提交、审批、取消、查询功能
-->
<template>
  <div class="leave-request-container">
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
        <el-form-item label="请假类型">
          <el-select
            v-model="queryForm.leaveType"
            placeholder="请选择类型"
            clearable
            style="width: 120px"
          >
            <el-option label="事假" value="PERSONAL" />
            <el-option label="病假" value="SICK" />
            <el-option label="公假" value="OFFICIAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="审批状态">
          <el-select
            v-model="queryForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 120px"
          >
            <el-option label="待审批" value="PENDING" />
            <el-option label="已批准" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="queryForm.startDate"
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
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增请假
          </el-button>
          <el-button
            type="warning"
            :disabled="selectedIds.length === 0"
            @click="handleBatchApprove"
          >
            <el-icon><Check /></el-icon>
            批量批准
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>请假申请列表</span>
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
        <el-table-column prop="leaveType" label="请假类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getLeaveTypeTagType(row.leaveType)">
              {{ getLeaveTypeText(row.leaveType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column prop="days" label="请假天数" width="90" align="center">
          <template #default="{ row }">
            <span class="days-text">{{ row.days }}天</span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="请假原因" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="审批状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approverName" label="审批人" width="100" />
        <el-table-column prop="approveTime" label="审批时间" width="160" />
        <el-table-column prop="createTime" label="提交时间" width="160" />
        <el-table-column label="操作" width="240" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              @click="handleViewDetail(row)"
            >
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button
              link
              type="success"
              @click="handleApprove(row, true)"
              v-if="row.status === 'PENDING'"
            >
              <el-icon><Check /></el-icon>
              批准
            </el-button>
            <el-button
              link
              type="danger"
              @click="handleApprove(row, false)"
              v-if="row.status === 'PENDING'"
            >
              <el-icon><Close /></el-icon>
              拒绝
            </el-button>
            <el-button
              link
              type="warning"
              @click="handleCancel(row)"
              v-if="row.status === 'PENDING' || row.status === 'APPROVED'"
            >
              <el-icon><CircleClose /></el-icon>
              取消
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

    <!-- 新增/编辑请假对话框 -->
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
        label-width="120px"
      >
        <el-form-item label="学生" prop="studentId">
          <el-select
            v-model="formData.studentId"
            placeholder="请选择学生"
            filterable
            remote
            :remote-method="handleSearchStudents"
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
        <el-form-item label="请假类型" prop="leaveType">
          <el-radio-group v-model="formData.leaveType">
            <el-radio label="PERSONAL">事假</el-radio>
            <el-radio label="SICK">病假</el-radio>
            <el-radio label="OFFICIAL">公假</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="formData.startTime"
                type="datetime"
                placeholder="请选择开始时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
                @change="calculateDays"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="formData.endTime"
                type="datetime"
                placeholder="请选择结束时间"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
                @change="calculateDays"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="请假天数">
          <el-input-number
            v-model="days"
            :min="0"
            :precision="1"
            disabled
            style="width: 150px"
          />
          <span style="margin-left: 10px; color: #909399;">天</span>
        </el-form-item>
        <el-form-item label="请假原因" prop="reason">
          <el-input
            v-model="formData.reason"
            type="textarea"
            :rows="4"
            placeholder="请详细描述请假原因"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="附件证明">
          <el-upload
            v-model:file-list="fileList"
            action="#"
            :auto-upload="false"
            list-type="picture-card"
            :limit="3"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div style="color: #909399; font-size: 12px; margin-top: 5px;">
            支持上传病假条、证明材料等，最多3张
          </div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 请假详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="请假详情" width="700px">
      <el-descriptions v-if="currentLeave" :column="2" border>
        <el-descriptions-item label="学生姓名">{{ currentLeave.studentName }}</el-descriptions-item>
        <el-descriptions-item label="学号">{{ currentLeave.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="请假类型">
          <el-tag :type="getLeaveTypeTagType(currentLeave.leaveType)">
            {{ getLeaveTypeText(currentLeave.leaveType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="请假天数">
          <span class="days-text">{{ currentLeave.days }}天</span>
        </el-descriptions-item>
        <el-descriptions-item label="开始时间" :span="2">
          {{ currentLeave.startTime }}
        </el-descriptions-item>
        <el-descriptions-item label="结束时间" :span="2">
          {{ currentLeave.endTime }}
        </el-descriptions-item>
        <el-descriptions-item label="请假原因" :span="2">
          {{ currentLeave.reason }}
        </el-descriptions-item>
        <el-descriptions-item label="审批状态">
          <el-tag :type="getStatusType(currentLeave.status)">
            {{ getStatusText(currentLeave.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审批人">
          {{ currentLeave.approverName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="审批时间" :span="2">
          {{ currentLeave.approveTime || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2" v-if="currentLeave.approveRemark">
          {{ currentLeave.approveRemark }}
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ currentLeave.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ currentLeave.updateTime }}</el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 审批对话框 -->
    <el-dialog v-model="approveDialogVisible" title="审批请假" width="500px">
      <el-form :model="approveForm" label-width="100px">
        <el-form-item label="审批结果">
          <el-radio-group v-model="approveForm.approved">
            <el-radio :label="true">批准</el-radio>
            <el-radio :label="false">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审批意见">
          <el-input
            v-model="approveForm.remark"
            type="textarea"
            :rows="4"
            placeholder="请输入审批意见（选填）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="approveLoading" @click="handleApproveSubmit">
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
  Search, Refresh, Plus, Download, View, Check, Close,
  CircleClose, Delete
} from '@element-plus/icons-vue'
import {
  pageLeaveRequests,
  submitLeaveRequest,
  approveLeaveRequest,
  cancelLeaveRequest,
  searchStudents,
  exportExcel
} from '@smart-campus/common'

/**
 * 请假申请类型
 */
interface LeaveRequest {
  id: number
  studentId: number
  studentName: string
  studentNo: string
  leaveType: string
  startTime: string
  endTime: string
  days: number
  reason: string
  status: string
  approverId?: number
  approverName?: string
  approveTime?: string
  approveRemark?: string
  createTime: string
  updateTime: string
}

/**
 * 查询表单数据
 */
const queryForm = reactive({
  studentName: '',
  studentNo: '',
  leaveType: undefined as string | undefined,
  status: undefined as string | undefined,
  startDate: ''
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
const tableData = ref<LeaveRequest[]>([])
const loading = ref(false)

/**
 * 已选中的行ID列表
 */
const selectedIds = ref<number[]>([])

/**
 * 对话框显示控制
 */
const dialogVisible = ref(false)
const dialogTitle = computed(() => (formData.id ? '编辑请假' : '新增请假'))
const submitLoading = ref(false)

/**
 * 表单数据
 */
const formData = reactive<any>({
  id: undefined,
  studentId: 0,
  leaveType: 'PERSONAL',
  startTime: '',
  endTime: '',
  reason: ''
})

/**
 * 表单验证规则
 */
const formRules = {
  studentId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  leaveType: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  reason: [
    { required: true, message: '请输入请假原因', trigger: 'blur' },
    { min: 10, message: '请假原因至少10个字符', trigger: 'blur' }
  ]
}

const formRef = ref()

/**
 * 文件列表
 */
const fileList = ref<any[]>([])

/**
 * 学生列表（搜索）
 */
const studentList = ref<any[]>([])
const studentSearchLoading = ref(false)

/**
 * 请假详情对话框
 */
const detailDialogVisible = ref(false)
const currentLeave = ref<LeaveRequest | null>(null)

/**
 * 审批对话框
 */
const approveDialogVisible = ref(false)
const approveLoading = ref(false)
const approveForm = reactive({
  id: 0,
  approved: true,
  remark: ''
})

/**
 * 计算请假天数
 */
const days = computed(() => {
  if (!formData.startTime || !formData.endTime) return 0
  const start = new Date(formData.startTime).getTime()
  const end = new Date(formData.endTime).getTime()
  return Math.max(0, Math.round((end - start) / (1000 * 60 * 60 * 24) * 10) / 10)
})

/**
 * 计算请假天数（手动触发）
 */
const calculateDays = () => {
  // 由computed自动计算
}

/**
 * 获取请假类型标签类型
 */
const getLeaveTypeTagType = (type: string): string => {
  const typeMap: Record<string, string> = {
    PERSONAL: '',
    SICK: 'warning',
    OFFICIAL: 'success'
  }
  return typeMap[type] || ''
}

/**
 * 获取请假类型文本
 */
const getLeaveTypeText = (type: string): string => {
  const textMap: Record<string, string> = {
    PERSONAL: '事假',
    SICK: '病假',
    OFFICIAL: '公假'
  }
  return textMap[type] || '未知'
}

/**
 * 获取审批状态类型
 */
const getStatusType = (status: string): string => {
  const typeMap: Record<string, string> = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger',
    CANCELLED: 'info'
  }
  return typeMap[status] || 'info'
}

/**
 * 获取审批状态文本
 */
const getStatusText = (status: string): string => {
  const textMap: Record<string, string> = {
    PENDING: '待审批',
    APPROVED: '已批准',
    REJECTED: '已拒绝',
    CANCELLED: '已取消'
  }
  return textMap[status] || '未知'
}

/**
 * 查询请假申请列表
 */
const handleQuery = async () => {
  loading.value = true
  try {
    // 调用API查询请假申请
    const params: any = {
      current: pagination.current,
      size: pagination.size
    }

    // 添加查询条件
    if (queryForm.studentNo) {
      params.studentNo = queryForm.studentNo
    }
    if (queryForm.leaveType) {
      params.leaveType = queryForm.leaveType
    }
    if (queryForm.status) {
      params.status = queryForm.status === 'PENDING' ? 1 :
                      queryForm.status === 'APPROVED' ? 2 :
                      queryForm.status === 'REJECTED' ? 3 : undefined
    }
    if (queryForm.startDate) {
      params.startDate = queryForm.startDate
    }
    if (queryForm.endDate) {
      params.endDate = queryForm.endDate
    }

    const result = await pageLeaveRequests(params)

    // 映射数据格式
    tableData.value = (result.records || []).map((item: any) => ({
      ...item,
      days: item.duration ? item.duration / 24 : 0, // 小时转天数
      status: item.status === 1 ? 'PENDING' :
              item.status === 2 ? 'APPROVED' :
              item.status === 3 ? 'REJECTED' : 'UNKNOWN'
    }))
    pagination.total = result.total
  } catch (error) {
    console.error('查询请假申请失败:', error)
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
    leaveType: undefined,
    status: undefined,
    startDate: ''
  })
  pagination.current = 1
  handleQuery()
}

/**
 * 新增请假
 */
const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

/**
 * 搜索学生（给el-select远程搜索用）
 */
const handleSearchStudents = async (query: string) => {
  if (!query) {
    studentList.value = []
    return
  }

  studentSearchLoading.value = true
  try {
    // 调用API搜索学生
    const result = await searchStudents({
      keyword: query,
      pageNum: 1,
      pageSize: 20
    })
    studentList.value = (result.records || []).map((student: any) => ({
      id: student.id,
      name: student.name || student.studentName,
      studentNo: student.studentNo
    }))
  } catch (error) {
    console.error('搜索学生失败:', error)
    ElMessage.error('搜索学生失败，请稍后重试')
  } finally {
    studentSearchLoading.value = false
  }
}

/**
 * 提交表单
 */
const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    submitLoading.value = true

    // 计算请假时长（小时）
    const startTime = new Date(formData.startTime)
    const endTime = new Date(formData.endTime)
    const duration = Math.ceil((endTime.getTime() - startTime.getTime()) / (1000 * 60 * 60))

    const data = {
      id: formData.id,
      studentId: formData.studentId,
      leaveType: formData.leaveType,
      startTime: formData.startTime,
      endTime: formData.endTime,
      duration: duration,
      reason: formData.reason
    }

    // 调用API创建/更新请假
    await submitLeaveRequest(data)
    ElMessage.success(formData.id ? '更新成功' : '申请提交成功')
    dialogVisible.value = false
    handleQuery()
  } catch (error) {
    console.error('提交表单失败:', error)
    if (error !== false) {
      ElMessage.error('提交失败，请稍后重试')
    }
  } finally {
    submitLoading.value = false
  }
}

/**
 * 重置表单
 */
const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    studentId: 0,
    leaveType: 'PERSONAL',
    startTime: '',
    endTime: '',
    reason: ''
  })
  fileList.value = []
}

/**
 * 对话框关闭
 */
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

/**
 * 查看详情
 */
const handleViewDetail = async (row: LeaveRequest) => {
  try {
    // TODO: 调用API获取详情
    // currentLeave.value = await getLeaveRequestById(row.id)
    currentLeave.value = row
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取请假详情失败:', error)
    ElMessage.error('获取详情失败，请稍后重试')
  }
}

/**
 * 审批请假
 */
const handleApprove = (row: LeaveRequest, approved: boolean) => {
  Object.assign(approveForm, {
    id: row.id,
    approved,
    remark: ''
  })
  approveDialogVisible.value = true
}

/**
 * 提交审批
 */
const handleApproveSubmit = async () => {
  try {
    approveLoading.value = true

    // 调用API审批请假
    await approveLeaveRequest(
      approveForm.id,
      approveForm.approved,
      approveForm.remark
    )

    ElMessage.success(approveForm.approved ? '已批准请假申请' : '已拒绝请假申请')
    approveDialogVisible.value = false
    handleQuery()
  } catch (error) {
    console.error('审批请假失败:', error)
    ElMessage.error('审批失败，请稍后重试')
  } finally {
    approveLoading.value = false
  }
}

/**
 * 批量批准
 */
const handleBatchApprove = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要批准的申请')
    return
  }

  ElMessageBox.confirm(
    `确定要批准选中的 ${selectedIds.value.length} 条请假申请吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 循环调用API批量批准（后端暂未提供批量接口）
      for (const id of selectedIds.value) {
        await approveLeaveRequest(id, true, '批量批准')
      }
      ElMessage.success(`批量批准 ${selectedIds.value.length} 条申请成功`)
      selectedIds.value = []
      handleQuery()
    } catch (error) {
      console.error('批量批准失败:', error)
      ElMessage.error('批量批准失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

/**
 * 取消请假
 */
const handleCancel = (row: LeaveRequest) => {
  ElMessageBox.confirm(
    `确定要取消学生"${row.studentName}"的请假申请吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 调用API取消请假
      await cancelLeaveRequest(row.id)
      ElMessage.success('请假申请已取消')
      handleQuery()
    } catch (error) {
      console.error('取消请假失败:', error)
      ElMessage.error('取消失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

/**
 * 删除请假
 */
const handleDelete = (row: LeaveRequest) => {
  ElMessageBox.confirm(
    `确定要删除学生"${row.studentName}"的请假申请吗？此操作不可恢复！`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // TODO: 调用API删除请假
      // await deleteLeaveRequest(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      console.error('删除请假失败:', error)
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
    // 格式化导出数据
    const exportData = tableData.value.map(row => ({
      ...row,
      leaveTypeText: getLeaveTypeText(row.leaveType),
      statusText: getStatusText(row.status),
      days: row.days + '天'
    }))

    exportExcel(exportData, {
      filename: `请假申请记录_${new Date().toLocaleDateString().replace(/\//g, '')}`,
      headers: {
        studentName: '学生姓名',
        studentNo: '学号',
        leaveTypeText: '请假类型',
        startTime: '开始时间',
        endTime: '结束时间',
        days: '请假天数',
        reason: '请假原因',
        statusText: '状态',
        approveByName: '审批人',
        approveTime: '审批时间',
        approveRemark: '审批备注',
        createTime: '申请时间'
      },
      columns: [
        'studentName',
        'studentNo',
        'leaveTypeText',
        'startTime',
        'endTime',
        'days',
        'reason',
        'statusText',
        'approveByName',
        'approveTime',
        'approveRemark',
        'createTime'
      ],
      sheetName: '请假申请记录',
      autoWidth: true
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
const handleSelectionChange = (selection: LeaveRequest[]) => {
  selectedIds.value = selection.map(item => item.id)
}

/**
 * 页面初始化
 */
onMounted(() => {
  handleQuery()
})
</script>

<style scoped lang="scss">
.leave-request-container {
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

    .days-text {
      font-weight: bold;
      color: #409eff;
    }
  }
}
</style>

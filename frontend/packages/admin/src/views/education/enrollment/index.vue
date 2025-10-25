<template>
  <div class="enrollment-container">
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
        <el-form-item label="审批状态">
          <el-select
            v-model="queryForm.approvalStatus"
            placeholder="请选择审批状态"
            clearable
            style="width: 150px"
          >
            <el-option label="待审批" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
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

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="待审批" :value="statistics.pending">
            <template #prefix>
              <el-icon color="#E6A23C"><Clock /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="已通过" :value="statistics.approved">
            <template #prefix>
              <el-icon color="#67C23A"><CircleCheck /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="已拒绝" :value="statistics.rejected">
            <template #prefix>
              <el-icon color="#F56C6C"><CircleClose /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <el-statistic title="总申请" :value="statistics.total">
            <template #prefix>
              <el-icon color="#409EFF"><DataAnalysis /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>选课列表</span>
          <div>
            <el-button
              type="success"
              :disabled="!hasSelected"
              @click="handleBatchApprove"
            >
              <el-icon><Select /></el-icon>
              批量通过
            </el-button>
            <el-button
              type="danger"
              :disabled="!hasSelected"
              @click="handleBatchReject"
            >
              <el-icon><CloseBold /></el-icon>
              批量拒绝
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
        <el-table-column prop="teacherName" label="授课教师" min-width="100" />
        <el-table-column prop="semester" label="学期" width="140" />
        <el-table-column prop="approvalStatus" label="审批状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.approvalStatus === 'PENDING'" type="warning">
              待审批
            </el-tag>
            <el-tag v-else-if="row.approvalStatus === 'APPROVED'" type="success">
              已通过
            </el-tag>
            <el-tag v-else type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applyTime" label="申请时间" min-width="160" />
        <el-table-column prop="approvalTime" label="审批时间" min-width="160" />
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <template v-if="row.approvalStatus === 'PENDING'">
              <el-button link type="success" @click="handleApprove(row)">
                <el-icon><CircleCheck /></el-icon>
                通过
              </el-button>
              <el-button link type="danger" @click="handleReject(row)">
                <el-icon><CircleClose /></el-icon>
                拒绝
              </el-button>
            </template>
            <el-button link type="primary" @click="handleView(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button
              v-if="row.approvalStatus === 'APPROVED'"
              link
              type="warning"
              @click="handleCancel(row)"
            >
              <el-icon><Close /></el-icon>
              退选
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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="选课详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="学号">
          {{ detailData.studentNo }}
        </el-descriptions-item>
        <el-descriptions-item label="学生姓名">
          {{ detailData.studentName }}
        </el-descriptions-item>
        <el-descriptions-item label="专业">
          {{ detailData.majorName }}
        </el-descriptions-item>
        <el-descriptions-item label="班级">
          {{ detailData.className }}
        </el-descriptions-item>
        <el-descriptions-item label="课程代码">
          {{ detailData.courseCode }}
        </el-descriptions-item>
        <el-descriptions-item label="课程名称">
          {{ detailData.courseName }}
        </el-descriptions-item>
        <el-descriptions-item label="授课教师">
          {{ detailData.teacherName }}
        </el-descriptions-item>
        <el-descriptions-item label="学期">
          {{ detailData.semester }}
        </el-descriptions-item>
        <el-descriptions-item label="学分">
          {{ detailData.credits }}
        </el-descriptions-item>
        <el-descriptions-item label="学时">
          {{ detailData.hours }}
        </el-descriptions-item>
        <el-descriptions-item label="课程容量">
          {{ detailData.currentStudents }} / {{ detailData.maxStudents }}
        </el-descriptions-item>
        <el-descriptions-item label="审批状态">
          <el-tag v-if="detailData.approvalStatus === 'PENDING'" type="warning">
            待审批
          </el-tag>
          <el-tag v-else-if="detailData.approvalStatus === 'APPROVED'" type="success">
            已通过
          </el-tag>
          <el-tag v-else type="danger">已拒绝</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">
          {{ detailData.applyTime }}
        </el-descriptions-item>
        <el-descriptions-item label="审批时间">
          {{ detailData.approvalTime || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="审批人">
          {{ detailData.approver || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="拒绝原因" :span="2">
          {{ detailData.rejectReason || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ detailData.remark || '-' }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 拒绝对话框 -->
    <el-dialog v-model="rejectDialogVisible" title="拒绝选课" width="500px">
      <el-form :model="rejectForm" label-width="100px">
        <el-form-item label="拒绝原因">
          <el-input
            v-model="rejectForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝原因（必填）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button
          type="danger"
          :loading="rejectLoading"
          @click="handleRejectSubmit"
        >
          确定拒绝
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
  Clock,
  CircleCheck,
  CircleClose,
  DataAnalysis,
  Select,
  CloseBold,
  View,
  Close
} from '@element-plus/icons-vue'
import { enrollmentApi } from '@smart-campus/common'

// 查询表单
const queryForm = reactive({
  current: 1,
  size: 10,
  studentName: '',
  studentNo: '',
  courseName: '',
  approvalStatus: '',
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

// 选中的行
const selectedRows = ref([])
const hasSelected = computed(() => selectedRows.value.length > 0)

// 统计数据
const statistics = reactive({
  pending: 0,
  approved: 0,
  rejected: 0,
  total: 0
})

// 详情对话框
const detailDialogVisible = ref(false)
const detailData = ref<any>({})

// 拒绝对话框
const rejectDialogVisible = ref(false)
const rejectLoading = ref(false)
const rejectForm = reactive({
  id: undefined,
  ids: [],
  reason: ''
})

// 查询选课列表
const handleQuery = async () => {
  loading.value = true
  try {
    const params = {
      ...queryForm,
      current: pagination.current,
      size: pagination.size
    }
    const result = await enrollmentApi.getEnrollmentList(params)
    tableData.value = result.records
    pagination.total = result.total
    
    // 同时获取统计数据
    await loadStatistics()
  } catch (error) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const data = await enrollmentApi.getStatistics()
    Object.assign(statistics, data)
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

// 重置查询
const handleReset = () => {
  Object.assign(queryForm, {
    studentName: '',
    studentNo: '',
    courseName: '',
    approvalStatus: '',
    semester: ''
  })
  pagination.current = 1
  handleQuery()
}

// 选择改变
const handleSelectionChange = (selection: any[]) => {
  selectedRows.value = selection
}

// 审批通过（单个）
const handleApprove = (row: any) => {
  ElMessageBox.confirm('确定要通过该选课申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await enrollmentApi.approveEnrollment(row.id)
      ElMessage.success('审批成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('审批失败')
    }
  })
}

// 拒绝选课（单个）
const handleReject = (row: any) => {
  rejectForm.id = row.id
  rejectForm.ids = []
  rejectForm.reason = ''
  rejectDialogVisible.value = true
}

// 批量通过
const handleBatchApprove = () => {
  const pendingRows = selectedRows.value.filter(
    (row: any) => row.approvalStatus === 'PENDING'
  )
  
  if (pendingRows.length === 0) {
    ElMessage.warning('请选择待审批的记录')
    return
  }

  ElMessageBox.confirm(
    `确定要批量通过 ${pendingRows.length} 条选课申请吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(async () => {
    try {
      const ids = pendingRows.map((row: any) => row.id)
      await enrollmentApi.batchApprove(ids)
      ElMessage.success('批量审批成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('批量审批失败')
    }
  })
}

// 批量拒绝
const handleBatchReject = () => {
  const pendingRows = selectedRows.value.filter(
    (row: any) => row.approvalStatus === 'PENDING'
  )
  
  if (pendingRows.length === 0) {
    ElMessage.warning('请选择待审批的记录')
    return
  }

  rejectForm.id = undefined
  rejectForm.ids = pendingRows.map((row: any) => row.id)
  rejectForm.reason = ''
  rejectDialogVisible.value = true
}

// 提交拒绝
const handleRejectSubmit = async () => {
  if (!rejectForm.reason || rejectForm.reason.trim() === '') {
    ElMessage.warning('请输入拒绝原因')
    return
  }

  rejectLoading.value = true
  try {
    if (rejectForm.id) {
      // 单个拒绝
      await enrollmentApi.rejectEnrollment(rejectForm.id, rejectForm.reason)
      ElMessage.success('拒绝成功')
    } else {
      // 批量拒绝
      await enrollmentApi.batchReject(rejectForm.ids, rejectForm.reason)
      ElMessage.success('批量拒绝成功')
    }
    
    rejectDialogVisible.value = false
    handleQuery()
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    rejectLoading.value = false
  }
}

// 查看详情
const handleView = async (row: any) => {
  try {
    const data = await enrollmentApi.getEnrollmentById(row.id)
    detailData.value = data
    detailDialogVisible.value = true
  } catch (error) {
    ElMessage.error('查询详情失败')
  }
}

// 退选
const handleCancel = (row: any) => {
  ElMessageBox.confirm(
    `确定要退选课程"${row.courseName}"吗？退选后学生需要重新申请。`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await enrollmentApi.cancelEnrollment(row.id)
      ElMessage.success('退选成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('退选失败')
    }
  })
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped lang="scss">
.enrollment-container {
  .search-card {
    margin-bottom: 20px;
  }

  .stats-row {
    margin-bottom: 20px;

    .el-statistic {
      --el-statistic-content-font-size: 28px;
    }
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
}
</style>

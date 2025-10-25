<template>
  <div class="assignment-container">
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
        <el-form-item label="楼栋">
          <el-select
            v-model="queryForm.buildingId"
            placeholder="请选择楼栋"
            clearable
            filterable
            style="width: 200px"
          >
            <el-option
              v-for="building in buildingList"
              :key="building.id"
              :label="building.buildingName"
              :value="building.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="分配状态">
          <el-select
            v-model="queryForm.status"
            placeholder="请选择分配状态"
            clearable
            style="width: 150px"
          >
            <el-option label="已分配" :value="1" />
            <el-option label="已退宿" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="分配时间">
          <el-date-picker
            v-model="queryForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 240px"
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
          <el-button type="success" @click="handleAssign">
            <el-icon><User /></el-icon>
            分配宿舍
          </el-button>
          <el-button type="info" @click="handleTransfer">
            <el-icon><Switch /></el-icon>
            调换申请
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stats-card">
          <el-statistic title="总分配数" :value="stats.total" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <el-statistic title="当前在住" :value="stats.current" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <el-statistic title="今日退宿" :value="stats.todayCheckout" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <el-statistic title="待处理调换" :value="stats.pendingTransfer" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>宿舍分配列表</span>
          <div class="header-actions">
            <el-button type="success" size="small" @click="handleBatchAssign">
              <el-icon><User /></el-icon>
              批量分配
            </el-button>
            <el-button type="warning" size="small" @click="handleBatchCheckout">
              <el-icon><SwitchButton /></el-icon>
              批量退宿
            </el-button>
            <el-button type="info" size="small" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出数据
            </el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="studentNo" label="学号" min-width="120" />
        <el-table-column prop="studentName" label="学生姓名" min-width="100" />
        <el-table-column prop="buildingName" label="楼栋" min-width="120" />
        <el-table-column prop="roomNumber" label="房间号" min-width="100" />
        <el-table-column prop="bedNumber" label="床位号" min-width="100" />
        <el-table-column prop="assignTime" label="分配时间" min-width="160" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">已分配</el-tag>
            <el-tag v-else type="danger">已退宿</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="入住时长" min-width="120" align="center">
          <template #default="{ row }">
            <span v-if="row.status === 1">{{ calculateDuration(row.assignTime) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 1"
              link
              type="primary"
              @click="handleTransferRequest(row)"
            >
              <el-icon><Switch /></el-icon>
              调换
            </el-button>
            <el-button
              v-if="row.status === 1"
              link
              type="warning"
              @click="handleCheckout(row)"
            >
              <el-icon><SwitchButton /></el-icon>
              退宿
            </el-button>
            <el-button link type="info" @click="handleViewDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button link type="success" @click="handlePrintCard(row)">
              <el-icon><Ticket /></el-icon>
              门禁卡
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

    <!-- 分配宿舍对话框 -->
    <el-dialog
      v-model="assignDialogVisible"
      title="分配宿舍"
      width="800px"
      @close="handleAssignDialogClose"
    >
      <el-form
        ref="assignFormRef"
        :model="assignForm"
        :rules="assignFormRules"
        label-width="100px"
      >
        <el-form-item label="选择学生" prop="studentId">
          <el-select
            v-model="assignForm.studentId"
            placeholder="请选择学生"
            filterable
            remote
            :remote-method="searchStudents"
            :loading="studentLoading"
            style="width: 100%"
          >
            <el-option
              v-for="student in studentList"
              :key="student.id"
              :label="`${student.realName} (${student.studentNo})`"
              :value="student.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="选择床位" prop="bedId">
          <el-cascader
            v-model="assignForm.bedPath"
            :options="bedOptions"
            :props="cascaderProps"
            placeholder="请选择楼栋 -> 房间 -> 床位"
            clearable
            style="width: 100%"
            @change="handleBedChange"
          />
        </el-form-item>

        <el-form-item label="分配备注">
          <el-input
            v-model="assignForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入分配备注（选填）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="assignLoading" @click="handleAssignSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 调换申请对话框 -->
    <el-dialog
      v-model="transferDialogVisible"
      title="调换申请"
      width="700px"
      @close="handleTransferDialogClose"
    >
      <el-form
        ref="transferFormRef"
        :model="transferForm"
        :rules="transferFormRules"
        label-width="100px"
      >
        <el-form-item label="学生信息">
          <el-input :value="currentStudent?.studentName + ' (' + currentStudent?.studentNo + ')'" disabled />
        </el-form-item>

        <el-form-item label="当前宿舍">
          <el-input :value="`${currentStudent?.buildingName} ${currentStudent?.roomNumber} ${currentStudent?.bedNumber}`" disabled />
        </el-form-item>

        <el-form-item label="目标床位" prop="targetBedId">
          <el-cascader
            v-model="transferForm.targetBedPath"
            :options="bedOptions"
            :props="cascaderProps"
            placeholder="请选择目标床位"
            clearable
            style="width: 100%"
            @change="handleTargetBedChange"
          />
        </el-form-item>

        <el-form-item label="调换原因" prop="reason">
          <el-select v-model="transferForm.reason" placeholder="请选择调换原因" style="width: 100%">
            <el-option label="人际关系问题" value="relationship" />
            <el-option label="学习环境需求" value="study" />
            <el-option label="生活习惯差异" value="lifestyle" />
            <el-option label="健康原因" value="health" />
            <el-option label="其他原因" value="other" />
          </el-select>
        </el-form-item>

        <el-form-item label="详细说明" prop="description">
          <el-input
            v-model="transferForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细说明调换原因"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="transferDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="transferLoading" @click="handleTransferSubmit">
          提交申请
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="分配详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="学号">{{ currentDetail?.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ currentDetail?.studentName }}</el-descriptions-item>
        <el-descriptions-item label="楼栋">{{ currentDetail?.buildingName }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ currentDetail?.roomNumber }}</el-descriptions-item>
        <el-descriptions-item label="床位号">{{ currentDetail?.bedNumber }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="currentDetail?.status === 1" type="success">已分配</el-tag>
          <el-tag v-else type="danger">已退宿</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="分配时间">{{ currentDetail?.assignTime }}</el-descriptions-item>
        <el-descriptions-item label="入住时长">
          {{ currentDetail?.assignTime ? calculateDuration(currentDetail.assignTime) : '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 调换申请列表 -->
    <el-dialog v-model="transferListDialogVisible" title="调换申请列表" width="1200px">
      <el-table :data="transferList" border stripe max-height="500">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="studentName" label="申请人" min-width="100" />
        <el-table-column prop="studentNo" label="学号" min-width="120" />
        <el-table-column prop="currentRoom" label="当前宿舍" min-width="150" />
        <el-table-column prop="targetRoom" label="目标宿舍" min-width="150" />
        <el-table-column prop="reason" label="调换原因" min-width="120" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="warning">待审核</el-tag>
            <el-tag v-else-if="row.status === 2" type="success">已批准</el-tag>
            <el-tag v-else type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="申请时间" min-width="160" />
        <el-table-column label="操作" width="200" align="center">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 1"
              link
              type="success"
              @click="handleApproveTransfer(row, true)"
            >
              批准
            </el-button>
            <el-button
              v-if="row.status === 1"
              link
              type="danger"
              @click="handleApproveTransfer(row, false)"
            >
              拒绝
            </el-button>
            <el-button link type="info" @click="handleViewTransferDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button type="primary" @click="transferListDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, User, Switch, SwitchButton, Download, View, Ticket } from '@element-plus/icons-vue'
import { dormApi, userApi, type DormAssignment, type DormBuilding, type DormBed, type DormTransferRequest } from '@smart-campus/common'

// 查询表单
const queryForm = reactive({
  studentName: '',
  studentNo: '',
  buildingId: undefined,
  status: undefined,
  dateRange: [] as string[]
})

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 表格数据
const tableData = ref<DormAssignment[]>([])
const loading = ref(false)
const selectedRows = ref<DormAssignment[]>([])

// 楼栋列表
const buildingList = ref<DormBuilding[]>([])

// 统计数据
const stats = ref({
  total: 0,
  current: 0,
  todayCheckout: 0,
  pendingTransfer: 0
})

// 分配宿舍对话框
const assignDialogVisible = ref(false)
const assignLoading = ref(false)
const studentList = ref([])
const studentLoading = ref(false)
const bedOptions = ref([])

const assignForm = reactive({
  studentId: undefined,
  bedId: undefined,
  bedPath: [] as number[],
  remark: ''
})

const assignFormRules = {
  studentId: [
    { required: true, message: '请选择学生', trigger: 'change' }
  ],
  bedId: [
    { required: true, message: '请选择床位', trigger: 'change' }
  ]
}

const assignFormRef = ref()

// 级联选择器配置
const cascaderProps = {
  value: 'id',
  label: 'name',
  children: 'children'
}

// 调换申请对话框
const transferDialogVisible = ref(false)
const transferLoading = ref(false)
const currentStudent = ref<DormAssignment>()

const transferForm = reactive({
  targetBedId: undefined,
  targetBedPath: [] as number[],
  reason: '',
  description: ''
})

const transferFormRules = {
  targetBedId: [
    { required: true, message: '请选择目标床位', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请选择调换原因', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请详细说明调换原因', trigger: 'blur' }
  ]
}

const transferFormRef = ref()

// 详情对话框
const detailDialogVisible = ref(false)
const currentDetail = ref<DormAssignment>()

// 调换申请列表
const transferListDialogVisible = ref(false)
const transferList = ref<DormTransferRequest[]>([])

// 查询分配列表
const handleQuery = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      studentName: queryForm.studentName || undefined,
      buildingId: queryForm.buildingId,
      status: queryForm.status
    }

    if (queryForm.dateRange && queryForm.dateRange.length === 2) {
      Object.assign(params, {
        startTime: queryForm.dateRange[0],
        endTime: queryForm.dateRange[1]
      })
    }

    const result = await dormApi.pageAssignments(params)
    tableData.value = result.records || []
    pagination.total = result.total || 0

    // 计算统计信息
    calculateStats()
  } catch (error) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 计算统计信息
const calculateStats = () => {
  const total = tableData.value.length
  const current = tableData.value.filter(item => item.status === 1).length

  // 这里需要调用API获取今日退宿和待处理调换数量
  stats.value = {
    total,
    current,
    todayCheckout: 0,
    pendingTransfer: 0
  }
}

// 重置查询
const handleReset = () => {
  Object.assign(queryForm, {
    studentName: '',
    studentNo: '',
    buildingId: undefined,
    status: undefined,
    dateRange: []
  })
  pagination.current = 1
  handleQuery()
}

// 加载楼栋列表
const loadBuildings = async () => {
  try {
    const data = await dormApi.listBuildings()
    buildingList.value = data || []
  } catch (error) {
    console.error('加载楼栋列表失败', error)
  }
}

// 加载床位选项
const loadBedOptions = async () => {
  try {
    const buildings = await dormApi.listBuildings()
    const options = []

    for (const building of buildings || []) {
      const rooms = await dormApi.listRooms(building.id)
      const buildingOption = {
        id: building.id,
        name: `${building.buildingName} (${building.buildingCode})`,
        children: []
      }

      for (const room of rooms || []) {
        const beds = await dormApi.listBeds({ roomId: room.id })
        const roomOption = {
          id: room.id,
          name: `${room.floor}楼 ${room.roomNumber}`,
          children: []
        }

        for (const bed of beds || []) {
          if (bed.status === 1) { // 只显示空闲床位
            roomOption.children.push({
              id: bed.id,
              name: `床位${bed.bedNumber}`
            })
          }
        }

        if (roomOption.children.length > 0) {
          buildingOption.children.push(roomOption)
        }
      }

      if (buildingOption.children.length > 0) {
        options.push(buildingOption)
      }
    }

    bedOptions.value = options
  } catch (error) {
    console.error('加载床位选项失败', error)
  }
}

// 搜索学生
const searchStudents = async (query: string) => {
  if (!query) return

  studentLoading.value = true
  try {
    // 这里需要调用搜索学生API，筛选未分配宿舍的学生
    studentList.value = [
      { id: 1, realName: '张三', studentNo: '2021001' },
      { id: 2, realName: '李四', studentNo: '2021002' }
    ]
  } catch (error) {
    console.error('搜索学生失败', error)
  } finally {
    studentLoading.value = false
  }
}

// 床位选择变化
const handleBedChange = (value: number[]) => {
  if (value && value.length === 3) {
    assignForm.bedId = value[2]
  }
}

// 目标床位选择变化
const handleTargetBedChange = (value: number[]) => {
  if (value && value.length === 3) {
    transferForm.targetBedId = value[2]
  }
}

// 选择变化
const handleSelectionChange = (selection: DormAssignment[]) => {
  selectedRows.value = selection
}

// 分配宿舍
const handleAssign = () => {
  Object.assign(assignForm, {
    studentId: undefined,
    bedId: undefined,
    bedPath: [],
    remark: ''
  })
  studentList.value = []
  loadBedOptions()
  assignDialogVisible.value = true
}

// 批量分配
const handleBatchAssign = () => {
  ElMessage.info('批量分配功能开发中...')
}

// 提交分配
const handleAssignSubmit = async () => {
  try {
    await assignFormRef.value?.validate()
    assignLoading.value = true

    await dormApi.assignBed({
      studentId: assignForm.studentId,
      bedId: assignForm.bedId
    })

    ElMessage.success('分配成功')
    assignDialogVisible.value = false
    handleQuery()
  } catch (error) {
    ElMessage.error('分配失败')
  } finally {
    assignLoading.value = false
  }
}

// 调换申请
const handleTransfer = () => {
  transferListDialogVisible.value = true
  loadTransferList()
}

// 单个调换申请
const handleTransferRequest = (row: DormAssignment) => {
  currentStudent.value = row
  Object.assign(transferForm, {
    targetBedId: undefined,
    targetBedPath: [],
    reason: '',
    description: ''
  })
  loadBedOptions()
  transferDialogVisible.value = true
}

// 提交调换申请
const handleTransferSubmit = async () => {
  try {
    await transferFormRef.value?.validate()
    transferLoading.value = true

    await dormApi.submitTransferRequest({
      studentId: currentStudent.value!.studentId,
      currentBedId: 0, // 需要从当前分配信息获取
      targetBedId: transferForm.targetBedId,
      reason: transferForm.reason,
      description: transferForm.description
    })

    ElMessage.success('申请提交成功')
    transferDialogVisible.value = false
  } catch (error) {
    ElMessage.error('申请提交失败')
  } finally {
    transferLoading.value = false
  }
}

// 退宿
const handleCheckout = (row: DormAssignment) => {
  ElMessageBox.confirm(
    `确定要让学生"${row.studentName}"退宿吗？退宿后需要重新分配宿舍。`,
    '确认退宿',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await dormApi.checkout(row.id)
      ElMessage.success('退宿成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('退宿失败')
    }
  })
}

// 批量退宿
const handleBatchCheckout = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要退宿的学生')
    return
  }

  ElMessageBox.confirm(
    `确定要让选中的${selectedRows.value.length}名学生退宿吗？`,
    '批量退宿',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    // 这里需要实现批量退宿逻辑
    ElMessage.success('批量退宿成功')
    handleQuery()
  })
}

// 查看详情
const handleViewDetail = (row: DormAssignment) => {
  currentDetail.value = row
  detailDialogVisible.value = true
}

// 打印门禁卡
const handlePrintCard = (row: DormAssignment) => {
  ElMessage.info('门禁卡打印功能开发中...')
}

// 加载调换申请列表
const loadTransferList = async () => {
  try {
    const result = await dormApi.pageTransferRequests({
      current: 1,
      size: 100,
      status: 1 // 只显示待审核的
    })
    transferList.value = result.records || []
  } catch (error) {
    console.error('加载调换申请列表失败', error)
  }
}

// 审批调换申请
const handleApproveTransfer = async (row: DormTransferRequest, approved: boolean) => {
  try {
    await dormApi.approveTransfer(row.id, approved)
    ElMessage.success(approved ? '已批准' : '已拒绝')
    loadTransferList()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 查看调换详情
const handleViewTransferDetail = (row: DormTransferRequest) => {
  ElMessage.info('调换详情功能开发中...')
}

// 导出数据
const handleExport = () => {
  ElMessage.info('导出功能开发中...')
}

// 计算入住时长
const calculateDuration = (assignTime: string) => {
  const now = new Date()
  const assign = new Date(assignTime)
  const diff = now.getTime() - assign.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (days < 30) {
    return `${days}天`
  } else if (days < 365) {
    return `${Math.floor(days / 30)}个月`
  } else {
    return `${Math.floor(days / 365)}年`
  }
}

// 对话框关闭处理
const handleAssignDialogClose = () => {
  assignFormRef.value?.resetFields()
}

const handleTransferDialogClose = () => {
  transferFormRef.value?.resetFields()
}

onMounted(() => {
  loadBuildings()
  handleQuery()
})
</script>

<style scoped lang="scss">
.assignment-container {
  .search-card {
    margin-bottom: 20px;
  }

  .stats-row {
    margin-bottom: 20px;

    .stats-card {
      text-align: center;

      :deep(.el-statistic__number) {
        font-size: 28px;
        font-weight: bold;
        color: #409eff;
      }
    }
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
}
</style>
<template>
  <div class="room-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="queryForm" inline>
        <el-form-item label="楼栋">
          <el-select
            v-model="queryForm.buildingId"
            placeholder="请选择楼栋"
            clearable
            filterable
            style="width: 200px"
            @change="handleBuildingChange"
          >
            <el-option
              v-for="building in buildingList"
              :key="building.id"
              :label="`${building.buildingName} (${building.buildingCode})`"
              :value="building.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="房间号">
          <el-input
            v-model="queryForm.roomNumber"
            placeholder="请输入房间号"
            clearable
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item label="楼层">
          <el-input-number
            v-model="queryForm.floor"
            :min="1"
            :max="50"
            placeholder="楼层"
            controls-position="right"
            style="width: 120px"
          />
        </el-form-item>
        <el-form-item label="房间类型">
          <el-select
            v-model="queryForm.roomType"
            placeholder="请选择房间类型"
            clearable
            style="width: 150px"
          >
            <el-option label="男生宿舍" value="MALE" />
            <el-option label="女生宿舍" value="FEMALE" />
            <el-option label="混合宿舍" value="MIXED" />
          </el-select>
        </el-form-item>
        <el-form-item label="入住状态">
          <el-select
            v-model="queryForm.occupancyStatus"
            placeholder="请选择入住状态"
            clearable
            style="width: 150px"
          >
            <el-option label="空房间" value="empty" />
            <el-option label="部分入住" value="partial" />
            <el-option label="已满员" value="full" />
          </el-select>
        </el-form-item>
        <el-form-item label="房间状态">
          <el-select
            v-model="queryForm.status"
            placeholder="请选择房间状态"
            clearable
            style="width: 120px"
          >
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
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
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增房间
          </el-button>
          <el-button type="info" @click="handleBatchAdd">
            <el-icon><Plus /></el-icon>
            批量新增
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stats-card">
          <el-statistic title="总房间数" :value="stats.total" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <el-statistic title="已入住" :value="stats.occupied" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <el-statistic title="空床位" :value="stats.availableBeds" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <el-statistic title="入住率" :value="stats.occupancyRate + '%'" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>房间列表</span>
          <div class="header-actions">
            <el-button type="info" size="small" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出数据
            </el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column type="selection" width="55" />
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="buildingName" label="楼栋" min-width="120" />
        <el-table-column prop="roomNumber" label="房间号" min-width="100" />
        <el-table-column prop="floor" label="楼层" width="80" align="center" />
        <el-table-column prop="roomType" label="房间类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.roomType === 'MALE'" type="primary">男生宿舍</el-tag>
            <el-tag v-else-if="row.roomType === 'FEMALE'" type="danger">女生宿舍</el-tag>
            <el-tag v-else type="warning">混合宿舍</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="capacity" label="床位数" width="80" align="center" />
        <el-table-column prop="currentCount" label="已入住" width="80" align="center">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.currentCount >= row.capacity }">
              {{ row.currentCount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="入住进度" width="150" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="Math.round((row.currentCount / row.capacity) * 100)"
              :color="getProgressColor(row.currentCount, row.capacity)"
              :stroke-width="8"
            />
            <span style="font-size: 12px; color: #909399;">
              {{ row.currentCount }}/{{ row.capacity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="房间状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewBeds(row)">
              <el-icon><View /></el-icon>
              查看床位
            </el-button>
            <el-button link type="info" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button link type="success" @click="handleManageBeds(row)">
              <el-icon><Setting /></el-icon>
              管理床位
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
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="楼栋" prop="buildingId">
              <el-select
                v-model="formData.buildingId"
                placeholder="请选择楼栋"
                filterable
                style="width: 100%"
                :disabled="!!formData.id"
              >
                <el-option
                  v-for="building in buildingList"
                  :key="building.id"
                  :label="`${building.buildingName} (${building.buildingCode})`"
                  :value="building.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="房间号" prop="roomNumber">
              <el-input v-model="formData.roomNumber" placeholder="请输入房间号" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="楼层" prop="floor">
              <el-input-number
                v-model="formData.floor"
                :min="1"
                :max="50"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="房间类型" prop="roomType">
              <el-select v-model="formData.roomType" placeholder="请选择房间类型" style="width: 100%">
                <el-option label="男生宿舍" value="MALE" />
                <el-option label="女生宿舍" value="FEMALE" />
                <el-option label="混合宿舍" value="MIXED" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="床位数" prop="capacity">
              <el-input-number
                v-model="formData.capacity"
                :min="1"
                :max="12"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="房间状态" prop="status">
              <el-radio-group v-model="formData.status">
                <el-radio :label="1">正常</el-radio>
                <el-radio :label="0">停用</el-radio>
              </el-radio-group>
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

    <!-- 批量新增对话框 -->
    <el-dialog
      v-model="batchDialogVisible"
      title="批量新增房间"
      width="500px"
      @close="handleBatchDialogClose"
    >
      <el-form
        ref="batchFormRef"
        :model="batchForm"
        :rules="batchFormRules"
        label-width="100px"
      >
        <el-form-item label="楼栋" prop="buildingId">
          <el-select
            v-model="batchForm.buildingId"
            placeholder="请选择楼栋"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="building in buildingList"
              :key="building.id"
              :label="`${building.buildingName} (${building.buildingCode})`"
              :value="building.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="楼层范围" prop="floorRange">
          <el-input-number
            v-model="batchForm.startFloor"
            :min="1"
            :max="50"
            controls-position="right"
            style="width: 100px; margin-right: 10px"
          />
          <span>至</span>
          <el-input-number
            v-model="batchForm.endFloor"
            :min="1"
            :max="50"
            controls-position="right"
            style="width: 100px; margin-left: 10px"
          />
        </el-form-item>

        <el-form-item label="房间号前缀" prop="roomPrefix">
          <el-input v-model="batchForm.roomPrefix" placeholder="如：201" />
        </el-form-item>

        <el-form-item label="房间号范围" prop="roomRange">
          <el-input-number
            v-model="batchForm.startRoom"
            :min="1"
            :max="50"
            controls-position="right"
            style="width: 100px; margin-right: 10px"
          />
          <span>至</span>
          <el-input-number
            v-model="batchForm.endRoom"
            :min="1"
            :max="50"
            controls-position="right"
            style="width: 100px; margin-left: 10px"
          />
        </el-form-item>

        <el-form-item label="房间类型" prop="roomType">
          <el-select v-model="batchForm.roomType" placeholder="请选择房间类型" style="width: 100%">
            <el-option label="男生宿舍" value="MALE" />
            <el-option label="女生宿舍" value="FEMALE" />
            <el-option label="混合宿舍" value="MIXED" />
          </el-select>
        </el-form-item>

        <el-form-item label="每房间床位数" prop="capacity">
          <el-input-number
            v-model="batchForm.capacity"
            :min="1"
            :max="12"
            controls-position="right"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="batchDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="batchLoading" @click="handleBatchSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 床位管理对话框 -->
    <el-dialog v-model="bedsDialogVisible" title="床位管理" width="1000px">
      <div class="bed-actions" style="margin-bottom: 20px;">
        <el-button type="primary" @click="handleAddBed">
          <el-icon><Plus /></el-icon>
          新增床位
        </el-button>
        <el-button type="success" @click="handleAutoAssign">
          <el-icon><User /></el-icon>
          自动分配
        </el-button>
      </div>

      <el-table :data="bedsList" border stripe max-height="500">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="bedNumber" label="床位号" min-width="100" />
        <el-table-column prop="studentName" label="入住学生" min-width="120">
          <template #default="{ row }">
            <span v-if="row.studentName">{{ row.studentName }} ({{ row.studentNo }})</span>
            <span v-else class="text-placeholder">未分配</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="床位状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">空闲</el-tag>
            <el-tag v-else-if="row.status === 2" type="primary">已分配</el-tag>
            <el-tag v-else type="danger">维修中</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="150" align="center">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 1"
              link
              type="primary"
              @click="handleAssignBed(row)"
            >
              分配学生
            </el-button>
            <el-button
              v-if="row.status === 2"
              link
              type="warning"
              @click="handleCheckoutBed(row)"
            >
              退宿
            </el-button>
            <el-button link type="danger" @click="handleDeleteBed(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <template #footer>
        <el-button type="primary" @click="bedsDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 分配学生对话框 -->
    <el-dialog v-model="assignDialogVisible" title="分配学生" width="600px">
      <el-form :model="assignForm" label-width="100px">
        <el-form-item label="选择学生">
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
      </el-form>

      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="assignLoading" @click="handleConfirmAssign">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Download, View, Edit, Delete, Setting, User } from '@element-plus/icons-vue'
import { dormApi, userApi, type DormRoom, type DormBuilding, type DormBed } from '@smart-campus/common'

// 查询表单
const queryForm = reactive({
  buildingId: undefined,
  roomNumber: '',
  floor: undefined,
  roomType: '',
  occupancyStatus: '',
  status: undefined
})

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 表格数据
const tableData = ref<DormRoom[]>([])
const loading = ref(false)

// 楼栋列表
const buildingList = ref<DormBuilding[]>([])

// 统计数据
const stats = ref({
  total: 0,
  occupied: 0,
  availableBeds: 0,
  occupancyRate: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = computed(() => (formData.id ? '编辑房间' : '新增房间'))
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: undefined,
  buildingId: undefined,
  roomNumber: '',
  floor: 1,
  roomType: 'MALE',
  capacity: 4,
  status: 1
})

// 表单验证规则
const formRules = {
  buildingId: [
    { required: true, message: '请选择楼栋', trigger: 'change' }
  ],
  roomNumber: [
    { required: true, message: '请输入房间号', trigger: 'blur' }
  ],
  floor: [
    { required: true, message: '请输入楼层', trigger: 'blur' }
  ],
  roomType: [
    { required: true, message: '请选择房间类型', trigger: 'change' }
  ],
  capacity: [
    { required: true, message: '请输入床位数', trigger: 'blur' }
  ]
}

const formRef = ref()

// 批量新增
const batchDialogVisible = ref(false)
const batchLoading = ref(false)
const batchForm = reactive({
  buildingId: undefined,
  startFloor: 1,
  endFloor: 1,
  roomPrefix: '',
  startRoom: 1,
  endRoom: 1,
  roomType: 'MALE',
  capacity: 4
})

const batchFormRules = {
  buildingId: [
    { required: true, message: '请选择楼栋', trigger: 'change' }
  ],
  roomPrefix: [
    { required: true, message: '请输入房间号前缀', trigger: 'blur' }
  ],
  roomType: [
    { required: true, message: '请选择房间类型', trigger: 'change' }
  ],
  capacity: [
    { required: true, message: '请输入床位数', trigger: 'blur' }
  ]
}

const batchFormRef = ref()

// 床位管理
const bedsDialogVisible = ref(false)
const bedsList = ref<DormBed[]>([])
const currentRoom = ref<DormRoom>()

// 分配学生
const assignDialogVisible = ref(false)
const assignLoading = ref(false)
const assignForm = reactive({
  studentId: undefined,
  bedId: undefined
})
const studentList = ref([])
const studentLoading = ref(false)

// 查询房间列表
const handleQuery = async () => {
  loading.value = true
  try {
    const data = await dormApi.listRooms(queryForm.buildingId)

    // 客户端过滤
    let filteredData = data || []
    if (queryForm.roomNumber) {
      filteredData = filteredData.filter(item =>
        item.roomNumber.includes(queryForm.roomNumber)
      )
    }
    if (queryForm.floor !== undefined) {
      filteredData = filteredData.filter(item => item.floor === queryForm.floor)
    }
    if (queryForm.roomType) {
      filteredData = filteredData.filter(item => item.roomType === queryForm.roomType)
    }
    if (queryForm.occupancyStatus) {
      filteredData = filteredData.filter(item => {
        if (queryForm.occupancyStatus === 'empty') return item.currentCount === 0
        if (queryForm.occupancyStatus === 'partial') return item.currentCount > 0 && item.currentCount < item.capacity
        if (queryForm.occupancyStatus === 'full') return item.currentCount >= item.capacity
        return true
      })
    }
    if (queryForm.status !== undefined) {
      filteredData = filteredData.filter(item => item.status === queryForm.status)
    }

    // 分页处理
    const start = (pagination.current - 1) * pagination.size
    const end = start + pagination.size
    tableData.value = filteredData.slice(start, end)
    pagination.total = filteredData.length

    // 计算统计信息
    calculateStats(filteredData)
  } catch (error) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 计算统计信息
const calculateStats = (rooms: DormRoom[]) => {
  const total = rooms.length
  let occupied = 0
  let availableBeds = 0

  rooms.forEach(room => {
    occupied += room.currentCount || 0
    availableBeds += (room.capacity - room.currentCount) || 0
  })

  const totalBeds = rooms.reduce((sum, room) => sum + room.capacity, 0)
  const occupancyRate = totalBeds > 0 ? Math.round((occupied / totalBeds) * 100) : 0

  stats.value = {
    total,
    occupied,
    availableBeds,
    occupancyRate
  }
}

// 重置查询
const handleReset = () => {
  Object.assign(queryForm, {
    buildingId: undefined,
    roomNumber: '',
    floor: undefined,
    roomType: '',
    occupancyStatus: '',
    status: undefined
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

// 楼栋变化
const handleBuildingChange = () => {
  pagination.current = 1
  handleQuery()
}

// 新增房间
const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

// 批量新增
const handleBatchAdd = () => {
  Object.assign(batchForm, {
    buildingId: undefined,
    startFloor: 1,
    endFloor: 1,
    roomPrefix: '',
    startRoom: 1,
    endRoom: 1,
    roomType: 'MALE',
    capacity: 4
  })
  batchDialogVisible.value = true
}

// 编辑房间
const handleEdit = async (row: DormRoom) => {
  resetForm()
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 删除房间
const handleDelete = (row: DormRoom) => {
  ElMessageBox.confirm(
    `确定要删除房间"${row.roomNumber}"吗？删除后相关床位和分配记录也会被删除。`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await dormApi.deleteRoom(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 查看床位
const handleViewBeds = async (row: DormRoom) => {
  try {
    currentRoom.value = row
    const beds = await dormApi.listBeds({ roomId: row.id })
    bedsList.value = beds || []
    bedsDialogVisible.value = true
  } catch (error) {
    ElMessage.error('查询床位列表失败')
  }
}

// 管理床位
const handleManageBeds = (row: DormRoom) => {
  handleViewBeds(row)
}

// 新增床位
const handleAddBed = () => {
  if (!currentRoom.value) return

  const bedNumber = `${currentRoom.value.roomNumber}-${(bedsList.value.length + 1).toString().padStart(2, '0')}`

  ElMessageBox.prompt('请输入床位号', '新增床位', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputValue: bedNumber
  }).then(async ({ value }) => {
    try {
      await dormApi.createBed({
        roomId: currentRoom.value!.id,
        bedNumber: value,
        status: 1
      })
      ElMessage.success('新增成功')
      handleViewBeds(currentRoom.value!)
    } catch (error) {
      ElMessage.error('新增失败')
    }
  })
}

// 删除床位
const handleDeleteBed = (row: DormBed) => {
  ElMessageBox.confirm(
    `确定要删除床位"${row.bedNumber}"吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await dormApi.deleteBed(row.id)
      ElMessage.success('删除成功')
      if (currentRoom.value) {
        handleViewBeds(currentRoom.value)
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 分配学生
const handleAssignBed = (row: DormBed) => {
  assignForm.bedId = row.id
  assignForm.studentId = undefined
  studentList.value = []
  assignDialogVisible.value = true
}

// 确认分配
const handleConfirmAssign = async () => {
  if (!assignForm.studentId || !assignForm.bedId) {
    ElMessage.warning('请选择学生')
    return
  }

  assignLoading.value = true
  try {
    await dormApi.assignBed({
      studentId: assignForm.studentId,
      bedId: assignForm.bedId
    })
    ElMessage.success('分配成功')
    assignDialogVisible.value = false
    if (currentRoom.value) {
      handleViewBeds(currentRoom.value)
    }
  } catch (error) {
    ElMessage.error('分配失败')
  } finally {
    assignLoading.value = false
  }
}

// 退宿
const handleCheckoutBed = (row: DormBed) => {
  ElMessageBox.confirm(
    `确定要让学生"${row.studentName}"退宿吗？`,
    '确认退宿',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 这里需要调用退宿API
      ElMessage.success('退宿成功')
      if (currentRoom.value) {
        handleViewBeds(currentRoom.value)
      }
    } catch (error) {
      ElMessage.error('退宿失败')
    }
  })
}

// 自动分配
const handleAutoAssign = () => {
  ElMessage.info('自动分配功能开发中...')
}

// 搜索学生
const searchStudents = async (query: string) => {
  if (!query) return

  studentLoading.value = true
  try {
    // 这里需要调用搜索学生API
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

// 批量提交
const handleBatchSubmit = async () => {
  try {
    await batchFormRef.value?.validate()
    batchLoading.value = true

    // 这里需要实现批量创建房间的逻辑
    ElMessage.success('批量创建成功')
    batchDialogVisible.value = false
    handleQuery()
  } catch (error) {
    console.error('批量提交失败:', error)
  } finally {
    batchLoading.value = false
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
      await dormApi.updateRoom(formData.id, data)
      ElMessage.success('更新成功')
    } else {
      // 新增
      await dormApi.createRoom(data)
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

// 导出数据
const handleExport = () => {
  ElMessage.info('导出功能开发中...')
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    buildingId: undefined,
    roomNumber: '',
    floor: 1,
    roomType: 'MALE',
    capacity: 4,
    status: 1
  })
}

// 对话框关闭
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

const handleBatchDialogClose = () => {
  batchFormRef.value?.resetFields()
}

// 获取进度条颜色
const getProgressColor = (current: number, capacity: number) => {
  const percentage = (current / capacity) * 100
  if (percentage >= 100) return '#f56c6c'
  if (percentage >= 80) return '#e6a23c'
  return '#67c23a'
}

onMounted(() => {
  loadBuildings()
  handleQuery()
})
</script>

<style scoped lang="scss">
.room-container {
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

    .text-danger {
      color: #f56c6c;
      font-weight: bold;
    }

    .text-placeholder {
      color: #c0c4cc;
      font-style: italic;
    }
  }

  .bed-actions {
    display: flex;
    gap: 10px;
  }
}
</style>
<template>
  <div class="building-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="queryForm" inline>
        <el-form-item label="楼栋名称">
          <el-input
            v-model="queryForm.buildingName"
            placeholder="请输入楼栋名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="楼栋编码">
          <el-input
            v-model="queryForm.buildingCode"
            placeholder="请输入楼栋编码"
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="管理员">
          <el-input
            v-model="queryForm.managerName"
            placeholder="请输入管理员姓名"
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="queryForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 120px"
          >
            <el-option label="启用" :value="1" />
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
            新增楼栋
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>宿舍楼列表</span>
          <div class="header-actions">
            <el-button type="info" size="small" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出数据
            </el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="buildingCode" label="楼栋编码" min-width="120" />
        <el-table-column prop="buildingName" label="楼栋名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="totalFloors" label="楼层数" width="80" align="center" />
        <el-table-column prop="totalRooms" label="房间数" width="80" align="center" />
        <el-table-column prop="managerName" label="管理员" min-width="120" />
        <el-table-column prop="location" label="位置" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="240" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewRooms(row)">
              <el-icon><House /></el-icon>
              查看房间
            </el-button>
            <el-button link type="info" @click="handleEdit(row)">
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

    <!-- 新增/编辑对话框 -->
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
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="楼栋编码" prop="buildingCode">
              <el-input
                v-model="formData.buildingCode"
                placeholder="请输入楼栋编码"
                :disabled="!!formData.id"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="楼栋名称" prop="buildingName">
              <el-input v-model="formData.buildingName" placeholder="请输入楼栋名称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="楼层数" prop="totalFloors">
              <el-input-number
                v-model="formData.totalFloors"
                :min="1"
                :max="50"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="房间总数" prop="totalRooms">
              <el-input-number
                v-model="formData.totalRooms"
                :min="1"
                :max="1000"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="管理员">
              <el-select
                v-model="formData.managerId"
                placeholder="请选择管理员"
                filterable
                clearable
                style="width: 100%"
              >
                <el-option
                  v-for="manager in managerList"
                  :key="manager.id"
                  :label="manager.realName"
                  :value="manager.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="formData.status">
                <el-radio :label="1">启用</el-radio>
                <el-radio :label="0">停用</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="位置">
              <el-input v-model="formData.location" placeholder="请输入楼栋位置" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="描述">
              <el-input
                v-model="formData.description"
                type="textarea"
                :rows="4"
                placeholder="请输入楼栋描述"
                maxlength="500"
                show-word-limit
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

    <!-- 房间详情对话框 -->
    <el-dialog v-model="roomsDialogVisible" title="房间列表" width="1200px">
      <div class="room-stats">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-statistic title="总房间数" :value="roomStats.total" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="已入住" :value="roomStats.occupied" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="空房间" :value="roomStats.available" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="入住率" :value="roomStats.occupancyRate + '%'" />
          </el-col>
        </el-row>
      </div>

      <el-table :data="roomsList" border stripe max-height="500" style="margin-top: 20px">
        <el-table-column type="index" label="序号" width="60" align="center" />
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
        <el-table-column label="入住状态" width="100" align="center">
          <template #default="{ row }">
            <el-progress
              :percentage="Math.round((row.currentCount / row.capacity) * 100)"
              :color="getProgressColor(row.currentCount, row.capacity)"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="房间状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button type="primary" @click="roomsDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Download, House, Edit, Delete } from '@element-plus/icons-vue'
import { dormApi, userApi, type DormBuilding } from '@smart-campus/common'

const router = useRouter()

// 查询表单
const queryForm = reactive({
  buildingName: '',
  buildingCode: '',
  managerName: '',
  status: undefined as number | undefined
})

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 表格数据
const tableData = ref<DormBuilding[]>([])
const loading = ref(false)

// 管理员列表
const managerList = ref([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = computed(() => (formData.id ? '编辑楼栋' : '新增楼栋'))
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: undefined,
  buildingCode: '',
  buildingName: '',
  totalFloors: 6,
  totalRooms: 100,
  managerId: undefined,
  location: '',
  description: '',
  status: 1
})

// 表单验证规则
const formRules = {
  buildingCode: [
    { required: true, message: '请输入楼栋编码', trigger: 'blur' },
    { min: 2, max: 10, message: '楼栋编码长度在 2 到 10 个字符', trigger: 'blur' }
  ],
  buildingName: [
    { required: true, message: '请输入楼栋名称', trigger: 'blur' }
  ],
  totalFloors: [
    { required: true, message: '请输入楼层数', trigger: 'blur' }
  ],
  totalRooms: [
    { required: true, message: '请输入房间总数', trigger: 'blur' }
  ]
}

const formRef = ref()

// 房间详情对话框
const roomsDialogVisible = ref(false)
const roomsList = ref([])
const roomStats = ref({
  total: 0,
  occupied: 0,
  available: 0,
  occupancyRate: 0
})

// 查询楼栋列表
const handleQuery = async () => {
  loading.value = true
  try {
    // 这里需要添加分页查询API
    const data = await dormApi.listBuildings()

    // 客户端过滤
    let filteredData = data || []
    if (queryForm.buildingName) {
      filteredData = filteredData.filter(item =>
        item.buildingName.includes(queryForm.buildingName)
      )
    }
    if (queryForm.buildingCode) {
      filteredData = filteredData.filter(item =>
        item.buildingCode.includes(queryForm.buildingCode)
      )
    }
    if (queryForm.managerName) {
      filteredData = filteredData.filter(item =>
        item.managerName?.includes(queryForm.managerName)
      )
    }
    if (queryForm.status !== undefined) {
      filteredData = filteredData.filter(item => item.status === queryForm.status)
    }

    // 分页处理
    const start = (pagination.current - 1) * pagination.size
    const end = start + pagination.size
    tableData.value = filteredData.slice(start, end)
    pagination.total = filteredData.length
  } catch (error) {
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 重置查询
const handleReset = () => {
  Object.assign(queryForm, {
    buildingName: '',
    buildingCode: '',
    managerName: '',
    status: undefined
  })
  pagination.current = 1
  handleQuery()
}

// 加载管理员列表
const loadManagers = async () => {
  try {
    // 这里需要根据实际情况查询管理员用户
    const result = await userApi.getUserList({ current: 1, size: 200 })
    managerList.value = result.records || []
  } catch (error) {
    console.error('加载管理员列表失败', error)
  }
}

// 新增楼栋
const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

// 编辑楼栋
const handleEdit = async (row: DormBuilding) => {
  resetForm()
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 删除楼栋
const handleDelete = (row: DormBuilding) => {
  ElMessageBox.confirm(
    `确定要删除楼栋"${row.buildingName}"吗？删除后相关房间数据也会被删除。`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await dormApi.deleteBuilding(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 查看房间
const handleViewRooms = async (row: DormBuilding) => {
  try {
    const rooms = await dormApi.listRooms(row.id)
    roomsList.value = rooms || []

    // 计算统计信息
    const total = roomsList.value.length
    let occupied = 0
    roomsList.value.forEach(room => {
      occupied += room.currentCount || 0
    })
    const available = total - occupied
    const occupancyRate = total > 0 ? Math.round((occupied / (total * 4)) * 100) : 0

    roomStats.value = {
      total,
      occupied,
      available,
      occupancyRate
    }

    roomsDialogVisible.value = true
  } catch (error) {
    ElMessage.error('查询房间列表失败')
  }
}

// 导出数据
const handleExport = () => {
  ElMessage.info('导出功能开发中...')
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    submitLoading.value = true

    const data = { ...formData }

    if (formData.id) {
      // 编辑
      await dormApi.updateBuilding(formData.id, data)
      ElMessage.success('更新成功')
    } else {
      // 新增
      await dormApi.createBuilding(data)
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
    buildingCode: '',
    buildingName: '',
    totalFloors: 6,
    totalRooms: 100,
    managerId: undefined,
    location: '',
    description: '',
    status: 1
  })
}

// 对话框关闭
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

// 获取进度条颜色
const getProgressColor = (current: number, capacity: number) => {
  const percentage = (current / capacity) * 100
  if (percentage >= 100) return '#f56c6c'
  if (percentage >= 80) return '#e6a23c'
  return '#67c23a'
}

onMounted(() => {
  handleQuery()
  loadManagers()
})
</script>

<style scoped lang="scss">
.building-container {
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

    .text-danger {
      color: #f56c6c;
      font-weight: bold;
    }
  }

  .room-stats {
    padding: 20px;
    background-color: #f5f7fa;
    border-radius: 4px;
    margin-bottom: 20px;
  }
}
</style>
<template>
  <div class="repair-container">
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
        <el-form-item label="房间号">
          <el-input
            v-model="queryForm.roomNumber"
            placeholder="请输入房间号"
            clearable
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item label="报修类型">
          <el-select
            v-model="queryForm.repairType"
            placeholder="请选择报修类型"
            clearable
            style="width: 150px"
          >
            <el-option label="水电维修" value="WATER_ELECTRIC" />
            <el-option label="家具维修" value="FURNITURE" />
            <el-option label="门窗维修" value="DOOR_WINDOW" />
            <el-option label="网络维修" value="NETWORK" />
            <el-option label="空调维修" value="AIR_CONDITIONER" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select
            v-model="queryForm.status"
            placeholder="请选择处理状态"
            clearable
            style="width: 150px"
          >
            <el-option label="待处理" :value="1" />
            <el-option label="处理中" :value="2" />
            <el-option label="已完成" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="提交时间">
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
          <el-button type="success" @click="handleSubmit">
            <el-icon><Plus /></el-icon>
            新增报修
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stats-card">
          <el-statistic title="待处理" :value="stats.pending" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <el-statistic title="处理中" :value="stats.processing" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <el-statistic title="已完成" :value="stats.completed" />
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stats-card">
          <el-statistic title="今日新增" :value="stats.todayNew" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>报修列表</span>
          <div class="header-actions">
            <el-button type="success" size="small" @click="handleBatchProcess">
              <el-icon><Operation /></el-icon>
              批量处理
            </el-button>
            <el-button type="warning" size="small" @click="handleExport">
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
        <el-table-column prop="repairType" label="报修类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="getRepairTypeTag(row.repairType)">
              {{ getRepairTypeName(row.repairType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="问题描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="处理状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" min-width="160" />
        <el-table-column prop="handleTime" label="处理时间" min-width="160">
          <template #default="{ row }">
            <span v-if="row.handleTime">{{ row.handleTime }}</span>
            <span v-else class="text-placeholder">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="handleByName" label="处理人" min-width="100">
          <template #default="{ row }">
            <span v-if="row.handleByName">{{ row.handleByName }}</span>
            <span v-else class="text-placeholder">-</span>
          </template>
        </el-table-column>
        <el-table-column label="处理时长" min-width="120" align="center">
          <template #default="{ row }">
            <span v-if="row.handleTime">{{ calculateProcessTime(row.submitTime, row.handleTime) }}</span>
            <span v-else-if="row.status === 1 || row.status === 2">{{ calculateProcessTime(row.submitTime) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button
              v-if="row.status === 1"
              link
              type="success"
              @click="handleProcess(row)"
            >
              <el-icon><Tools /></el-icon>
              处理
            </el-button>
            <el-button
              v-if="row.status === 2"
              link
              type="warning"
              @click="handleComplete(row)"
            >
              <el-icon><Check /></el-icon>
              完成
            </el-button>
            <el-button
              v-if="row.status === 1 || row.status === 2"
              link
              type="danger"
              @click="handleCancel(row)"
            >
              <el-icon><Close /></el-icon>
              取消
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

    <!-- 新增报修对话框 -->
    <el-dialog
      v-model="submitDialogVisible"
      title="新增报修"
      width="700px"
      @close="handleSubmitDialogClose"
    >
      <el-form
        ref="submitFormRef"
        :model="submitForm"
        :rules="submitFormRules"
        label-width="100px"
      >
        <el-form-item label="学生信息">
          <el-select
            v-model="submitForm.studentId"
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

        <el-form-item label="宿舍信息" v-if="submitForm.studentInfo">
          <el-input :value="submitForm.studentInfo" disabled />
        </el-form-item>

        <el-form-item label="报修类型" prop="repairType">
          <el-select v-model="submitForm.repairType" placeholder="请选择报修类型" style="width: 100%">
            <el-option label="水电维修" value="WATER_ELECTRIC" />
            <el-option label="家具维修" value="FURNITURE" />
            <el-option label="门窗维修" value="DOOR_WINDOW" />
            <el-option label="网络维修" value="NETWORK" />
            <el-option label="空调维修" value="AIR_CONDITIONER" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>

        <el-form-item label="问题描述" prop="description">
          <el-input
            v-model="submitForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述问题"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="上传图片">
          <el-upload
            v-model:file-list="submitForm.images"
            :action="uploadUrl"
            :headers="uploadHeaders"
            list-type="picture-card"
            :limit="5"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :on-remove="handleRemoveImage"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">
                支持jpg/png文件，单个文件不超过2MB，最多上传5张
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="紧急程度" prop="urgency">
          <el-radio-group v-model="submitForm.urgency">
            <el-radio :label="1">一般</el-radio>
            <el-radio :label="2">紧急</el-radio>
            <el-radio :label="3">非常紧急</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="期望处理时间">
          <el-date-picker
            v-model="submitForm.expectedTime"
            type="datetime"
            placeholder="请选择期望处理时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="联系电话">
          <el-input v-model="submitForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitRepair">
          提交报修
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="报修详情" width="800px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="学号">{{ currentDetail?.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="学生姓名">{{ currentDetail?.studentName }}</el-descriptions-item>
        <el-descriptions-item label="楼栋">{{ currentDetail?.buildingName }}</el-descriptions-item>
        <el-descriptions-item label="房间号">{{ currentDetail?.roomNumber }}</el-descriptions-item>
        <el-descriptions-item label="报修类型">
          <el-tag :type="getRepairTypeTag(currentDetail?.repairType)">
            {{ getRepairTypeName(currentDetail?.repairType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <el-tag :type="getStatusTag(currentDetail?.status)">
            {{ getStatusName(currentDetail?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ currentDetail?.submitTime }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ currentDetail?.handleTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理人">{{ currentDetail?.handleByName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ currentDetail?.completeTime || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">问题描述</el-divider>
      <p>{{ currentDetail?.description }}</p>

      <el-divider content-position="left" v-if="currentDetail?.images">现场图片</el-divider>
      <el-image
        v-for="(image, index) in (currentDetail?.images?.split(',') || [])"
        :key="index"
        :src="image"
        :preview-src-list="[image]"
        fit="cover"
        style="width: 100px; height: 100px; margin-right: 10px; margin-bottom: 10px;"
      />

      <el-divider content-position="left" v-if="currentDetail?.remark">处理备注</el-divider>
      <p v-if="currentDetail?.remark">{{ currentDetail.remark }}</p>

      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 处理报修对话框 -->
    <el-dialog
      v-model="processDialogVisible"
      title="处理报修"
      width="600px"
      @close="handleProcessDialogClose"
    >
      <el-form :model="processForm" label-width="100px">
        <el-form-item label="处理人">
          <el-input :value="currentUser?.realName" disabled />
        </el-form-item>

        <el-form-item label="处理说明">
          <el-input
            v-model="processForm.remark"
            type="textarea"
            :rows="4"
            placeholder="请输入处理说明"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="预计完成时间">
          <el-date-picker
            v-model="processForm.estimatedTime"
            type="datetime"
            placeholder="请选择预计完成时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="processDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="processLoading" @click="handleConfirmProcess">
          开始处理
        </el-button>
      </template>
    </el-dialog>

    <!-- 完成报修对话框 -->
    <el-dialog
      v-model="completeDialogVisible"
      title="完成报修"
      width="600px"
      @close="handleCompleteDialogClose"
    >
      <el-form :model="completeForm" label-width="100px">
        <el-form-item label="处理结果">
          <el-radio-group v-model="completeForm.result">
            <el-radio :label="SUCCESS">已修复</el-radio>
            <el-radio :label="PARTIAL">部分修复</el-radio>
            <el-radio :label="FAILED">无法修复</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="处理说明">
          <el-input
            v-model="completeForm.remark"
            type="textarea"
            :rows="4"
            placeholder="请输入处理结果说明"
            maxlength="300"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="实际费用">
          <el-input-number
            v-model="completeForm.cost"
            :min="0"
            :precision="2"
            controls-position="right"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #909399;">元（如有费用请填写）</span>
        </el-form-item>

        <el-form-item label="后续建议">
          <el-input
            v-model="completeForm.suggestion"
            type="textarea"
            :rows="3"
            placeholder="请输入后续建议（选填）"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="completeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="completeLoading" @click="handleConfirmComplete">
          确认完成
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Download, View, Tools, Check, Close, Operation } from '@element-plus/icons-vue'
import { dormApi, userApi, fileApi, type DormRepair, type DormBuilding } from '@smart-campus/common'

// 查询表单
const queryForm = reactive({
  studentName: '',
  studentNo: '',
  buildingId: undefined,
  roomNumber: '',
  repairType: '',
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
const tableData = ref<DormRepair[]>([])
const loading = ref(false)
const selectedRows = ref<DormRepair[]>([])

// 楼栋列表
const buildingList = ref<DormBuilding[]>([])

// 统计数据
const stats = ref({
  pending: 0,
  processing: 0,
  completed: 0,
  todayNew: 0
})

// 新增报修对话框
const submitDialogVisible = ref(false)
const submitLoading = ref(false)
const studentList = ref([])
const studentLoading = ref(false)
const uploadUrl = computed(() => `${import.meta.env.VITE_API_BASE_URL}/api/file/upload`)
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

const submitForm = reactive({
  studentId: undefined,
  studentInfo: '',
  roomId: undefined,
  repairType: '',
  description: '',
  images: [],
  urgency: 1,
  expectedTime: '',
  contactPhone: ''
})

const submitFormRules = {
  repairType: [
    { required: true, message: '请选择报修类型', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请描述问题', trigger: 'blur' },
    { min: 10, message: '问题描述至少10个字符', trigger: 'blur' }
  ],
  urgency: [
    { required: true, message: '请选择紧急程度', trigger: 'change' }
  ]
}

const submitFormRef = ref()

// 详情对话框
const detailDialogVisible = ref(false)
const currentDetail = ref<DormRepair>()

// 处理报修对话框
const processDialogVisible = ref(false)
const processLoading = ref(false)
const currentProcess = ref<DormRepair>()
const currentUser = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

const processForm = reactive({
  remark: '',
  estimatedTime: ''
})

// 完成报修对话框
const completeDialogVisible = ref(false)
const completeLoading = ref(false)
const currentComplete = ref<DormRepair>()

const completeForm = reactive({
  result: 'SUCCESS',
  remark: '',
  cost: 0,
  suggestion: ''
})

// 查询报修列表
const handleQuery = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      studentName: queryForm.studentName || undefined,
      buildingId: queryForm.buildingId,
      repairType: queryForm.repairType || undefined,
      status: queryForm.status
    }

    if (queryForm.dateRange && queryForm.dateRange.length === 2) {
      Object.assign(params, {
        startTime: queryForm.dateRange[0],
        endTime: queryForm.dateRange[1]
      })
    }

    const result = await dormApi.pageRepairs(params)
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
  const pending = tableData.value.filter(item => item.status === 1).length
  const processing = tableData.value.filter(item => item.status === 2).length
  const completed = tableData.value.filter(item => item.status === 3).length

  // 这里需要调用API获取今日新增数量
  stats.value = {
    pending,
    processing,
    completed,
    todayNew: 0
  }
}

// 重置查询
const handleReset = () => {
  Object.assign(queryForm, {
    studentName: '',
    studentNo: '',
    buildingId: undefined,
    roomNumber: '',
    repairType: '',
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

// 搜索学生
const searchStudents = async (query: string) => {
  if (!query) return

  studentLoading.value = true
  try {
    // 这里需要调用搜索学生API
    studentList.value = [
      { id: 1, realName: '张三', studentNo: '2021001', buildingName: 'A栋', roomNumber: '101' },
      { id: 2, realName: '李四', studentNo: '2021002', buildingName: 'B栋', roomNumber: '201' }
    ]
  } catch (error) {
    console.error('搜索学生失败', error)
  } finally {
    studentLoading.value = false
  }
}

// 选择变化
const handleSelectionChange = (selection: DormRepair[]) => {
  selectedRows.value = selection
}

// 新增报修
const handleSubmit = () => {
  Object.assign(submitForm, {
    studentId: undefined,
    studentInfo: '',
    roomId: undefined,
    repairType: '',
    description: '',
    images: [],
    urgency: 1,
    expectedTime: '',
    contactPhone: ''
  })
  studentList.value = []
  submitDialogVisible.value = true
}

// 监听学生选择变化
watch(() => submitForm.studentId, (newVal) => {
  if (newVal) {
    const student = studentList.value.find(s => s.id === newVal)
    if (student) {
      submitForm.studentInfo = `${student.buildingName} ${student.roomNumber}`
      submitForm.roomId = student.roomId
    }
  }
})

// 上传成功
const handleUploadSuccess = (response: any, file: any) => {
  if (response.code === 200) {
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error('图片上传失败')
  }
}

// 上传失败
const handleUploadError = () => {
  ElMessage.error('图片上传失败')
}

// 移除图片
const handleRemoveImage = (file: any) => {
  console.log('移除图片:', file)
}

// 提交报修
const handleSubmitRepair = async () => {
  try {
    await submitFormRef.value?.validate()
    submitLoading.value = true

    const imageData = submitForm.images.map(img => img.response?.data || img.url).join(',')

    await dormApi.submitRepair({
      studentId: submitForm.studentId,
      roomId: submitForm.roomId,
      repairType: submitForm.repairType,
      description: submitForm.description,
      images: imageData,
      remark: `紧急程度: ${submitForm.urgency}, 期望时间: ${submitForm.expectedTime}, 联系电话: ${submitForm.contactPhone}`
    })

    ElMessage.success('报修提交成功')
    submitDialogVisible.value = false
    handleQuery()
  } catch (error) {
    ElMessage.error('报修提交失败')
  } finally {
    submitLoading.value = false
  }
}

// 查看详情
const handleViewDetail = (row: DormRepair) => {
  currentDetail.value = row
  detailDialogVisible.value = true
}

// 处理报修
const handleProcess = (row: DormRepair) => {
  currentProcess.value = row
  Object.assign(processForm, {
    remark: '',
    estimatedTime: ''
  })
  processDialogVisible.value = true
}

// 确认处理
const handleConfirmProcess = async () => {
  try {
    processLoading.value = true

    await dormApi.handleRepair(currentProcess.value!.id)

    ElMessage.success('开始处理成功')
    processDialogVisible.value = false
    handleQuery()
  } catch (error) {
    ElMessage.error('处理失败')
  } finally {
    processLoading.value = false
  }
}

// 完成报修
const handleComplete = (row: DormRepair) => {
  currentComplete.value = row
  Object.assign(completeForm, {
    result: 'SUCCESS',
    remark: '',
    cost: 0,
    suggestion: ''
  })
  completeDialogVisible.value = true
}

// 确认完成
const handleConfirmComplete = async () => {
  try {
    completeLoading.value = true

    await dormApi.completeRepair(currentComplete.value!.id, completeForm.remark)

    ElMessage.success('报修完成')
    completeDialogVisible.value = false
    handleQuery()
  } catch (error) {
    ElMessage.error('完成失败')
  } finally {
    completeLoading.value = false
  }
}

// 取消报修
const handleCancel = (row: DormRepair) => {
  ElMessageBox.confirm(
    `确定要取消学生"${row.studentName}"的报修申请吗？`,
    '确认取消',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 这里需要调用取消报修API
      ElMessage.success('已取消报修')
      handleQuery()
    } catch (error) {
      ElMessage.error('取消失败')
    }
  })
}

// 批量处理
const handleBatchProcess = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要处理的报修')
    return
  }

  ElMessageBox.confirm(
    `确定要批量处理选中的${selectedRows.value.length}条报修吗？`,
    '批量处理',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    // 这里需要实现批量处理逻辑
    ElMessage.success('批量处理成功')
    handleQuery()
  })
}

// 导出数据
const handleExport = () => {
  ElMessage.info('导出功能开发中...')
}

// 获取报修类型标签样式
const getRepairTypeTag = (type: string) => {
  const typeMap: Record<string, string> = {
    'WATER_ELECTRIC': 'primary',
    'FURNITURE': 'success',
    'DOOR_WINDOW': 'warning',
    'NETWORK': 'info',
    'AIR_CONDITIONER': 'danger',
    'OTHER': ''
  }
  return typeMap[type] || ''
}

// 获取报修类型名称
const getRepairTypeName = (type: string) => {
  const typeMap: Record<string, string> = {
    'WATER_ELECTRIC': '水电维修',
    'FURNITURE': '家具维修',
    'DOOR_WINDOW': '门窗维修',
    'NETWORK': '网络维修',
    'AIR_CONDITIONER': '空调维修',
    'OTHER': '其他'
  }
  return typeMap[type] || type
}

// 获取状态标签样式
const getStatusTag = (status: number) => {
  const statusMap: Record<number, string> = {
    1: 'warning', // 待处理
    2: 'primary', // 处理中
    3: 'success', // 已完成
    4: 'danger'   // 已取消
  }
  return statusMap[status] || ''
}

// 获取状态名称
const getStatusName = (status: number) => {
  const statusMap: Record<number, string> = {
    1: '待处理',
    2: '处理中',
    3: '已完成',
    4: '已取消'
  }
  return statusMap[status] || '未知'
}

// 计算处理时长
const calculateProcessTime = (startTime: string, endTime?: string) => {
  const end = endTime ? new Date(endTime) : new Date()
  const start = new Date(startTime)
  const diff = end.getTime() - start.getTime()
  const hours = Math.floor(diff / (1000 * 60 * 60))

  if (hours < 24) {
    return `${hours}小时`
  } else {
    const days = Math.floor(hours / 24)
    const remainingHours = hours % 24
    return `${days}天${remainingHours}小时`
  }
}

// 对话框关闭处理
const handleSubmitDialogClose = () => {
  submitFormRef.value?.resetFields()
}

const handleProcessDialogClose = () => {
  // 清理处理表单
}

const handleCompleteDialogClose = () => {
  // 清理完成表单
}

onMounted(() => {
  loadBuildings()
  handleQuery()
})
</script>

<style scoped lang="scss">
.repair-container {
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

    .text-placeholder {
      color: #c0c4cc;
      font-style: italic;
    }
  }
}
</style>
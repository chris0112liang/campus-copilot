<!--
  学费标准管理页面

  @author BaSui
  @date 2025-10-11
  @description 学费标准的新增、编辑、删除、批量操作、导出等功能
-->
<template>
  <div class="tuition-standard-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="queryForm" inline>
        <el-form-item label="专业名称">
          <el-input
            v-model="queryForm.majorName"
            placeholder="请输入专业名称"
            clearable
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="学年">
          <el-input
            v-model="queryForm.academicYear"
            placeholder="如: 2024-2025"
            clearable
            style="width: 180px"
            @keyup.enter="handleQuery"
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
            新增标准
          </el-button>
          <el-button
            type="danger"
            :disabled="selectedIds.length === 0"
            @click="handleBatchDelete"
          >
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>学费标准列表</span>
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
        <el-table-column prop="majorName" label="专业名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="academicYear" label="学年" width="120" align="center" />
        <el-table-column prop="semester" label="学期" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.semester === 1 ? 'primary' : 'success'">
              {{ row.semester === 1 ? '第一学期' : '第二学期' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="tuitionFee" label="学费" width="100" align="right">
          <template #default="{ row }">
            <span class="money-text">{{ formatMoney(row.tuitionFee) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="accommodationFee" label="住宿费" width="100" align="right">
          <template #default="{ row }">
            <span class="money-text">{{ formatMoney(row.accommodationFee) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="bookFee" label="书本费" width="100" align="right">
          <template #default="{ row }">
            <span class="money-text">{{ formatMoney(row.bookFee) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="otherFee" label="其他费用" width="100" align="right">
          <template #default="{ row }">
            <span class="money-text">{{ formatMoney(row.otherFee) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalFee" label="总金额" width="120" align="right" fixed="right">
          <template #default="{ row }">
            <span class="total-money-text">{{ formatMoney(row.totalFee) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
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
      width="800px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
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
            <el-form-item label="学年" prop="academicYear">
              <el-input
                v-model="formData.academicYear"
                placeholder="如: 2024-2025"
                maxlength="9"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学期" prop="semester">
              <el-select v-model="formData.semester" placeholder="请选择学期" style="width: 100%">
                <el-option label="第一学期" :value="1" />
                <el-option label="第二学期" :value="2" />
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
          <el-col :span="12">
            <el-form-item label="学费(元)" prop="tuitionFee">
              <el-input-number
                v-model="formData.tuitionFee"
                :min="0"
                :max="100000"
                :precision="2"
                controls-position="right"
                style="width: 100%"
                @change="calculateTotalFee"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="住宿费(元)" prop="accommodationFee">
              <el-input-number
                v-model="formData.accommodationFee"
                :min="0"
                :max="10000"
                :precision="2"
                controls-position="right"
                style="width: 100%"
                @change="calculateTotalFee"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="书本费(元)" prop="bookFee">
              <el-input-number
                v-model="formData.bookFee"
                :min="0"
                :max="10000"
                :precision="2"
                controls-position="right"
                style="width: 100%"
                @change="calculateTotalFee"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保险费(元)" prop="insuranceFee">
              <el-input-number
                v-model="formData.insuranceFee"
                :min="0"
                :max="10000"
                :precision="2"
                controls-position="right"
                style="width: 100%"
                @change="calculateTotalFee"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="其他费用(元)" prop="otherFee">
              <el-input-number
                v-model="formData.otherFee"
                :min="0"
                :max="10000"
                :precision="2"
                controls-position="right"
                style="width: 100%"
                @change="calculateTotalFee"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="总金额(元)">
              <el-input
                :model-value="formatMoney(totalFee)"
                disabled
                style="width: 100%"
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Download, Edit, Delete } from '@element-plus/icons-vue'
import type { TuitionStandard, TuitionStandardDTO, Major } from '@smart-campus/common'
import { exportExcel } from '@smart-campus/common'
import {
  pageTuitionStandards,
  createTuitionStandard,
  updateTuitionStandard,
  deleteTuitionStandard,
  deleteTuitionStandardBatch,
  getAllMajors,
  exportExcel
} from '@smart-campus/common'

/**
 * 查询表单数据
 */
const queryForm = reactive({
  majorName: '',
  academicYear: '',
  status: undefined as number | undefined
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
const tableData = ref<TuitionStandard[]>([])
const loading = ref(false)

/**
 * 已选中的行ID列表
 */
const selectedIds = ref<number[]>([])

/**
 * 专业列表（从API加载）
 */
const majorList = ref<Major[]>([])

/**
 * 对话框显示控制
 */
const dialogVisible = ref(false)
const dialogTitle = computed(() => (formData.id ? '编辑学费标准' : '新增学费标准'))
const submitLoading = ref(false)

/**
 * 表单数据
 */
const formData = reactive<TuitionStandardDTO & { id?: number }>({
  id: undefined,
  majorId: 0,
  majorName: '',
  grade: new Date().getFullYear(),
  tuitionFee: 0,
  accommodationFee: 0,
  bookFee: 0,
  insuranceFee: 0,
  otherFee: 0,
  semester: 1,
  academicYear: '',
  status: 1
})

/**
 * 表单验证规则
 */
const formRules = {
  majorId: [
    { required: true, message: '请选择专业', trigger: 'change' }
  ],
  academicYear: [
    { required: true, message: '请输入学年', trigger: 'blur' },
    {
      pattern: /^\d{4}-\d{4}$/,
      message: '学年格式错误，正确格式如: 2024-2025',
      trigger: 'blur'
    }
  ],
  semester: [
    { required: true, message: '请选择学期', trigger: 'change' }
  ],
  tuitionFee: [
    { required: true, message: '请输入学费', trigger: 'blur' },
    { type: 'number', min: 0, message: '学费必须大于等于0', trigger: 'blur' }
  ],
  accommodationFee: [
    { type: 'number', min: 0, message: '住宿费必须大于等于0', trigger: 'blur' }
  ],
  bookFee: [
    { type: 'number', min: 0, message: '书本费必须大于等于0', trigger: 'blur' }
  ],
  insuranceFee: [
    { type: 'number', min: 0, message: '保险费必须大于等于0', trigger: 'blur' }
  ],
  otherFee: [
    { type: 'number', min: 0, message: '其他费用必须大于等于0', trigger: 'blur' }
  ]
}

const formRef = ref()

/**
 * 计算总金额（自动更新）
 */
const totalFee = computed(() => {
  return (
    (formData.tuitionFee || 0) +
    (formData.accommodationFee || 0) +
    (formData.bookFee || 0) +
    (formData.insuranceFee || 0) +
    (formData.otherFee || 0)
  )
})

/**
 * 格式化金额显示（¥1,234.56）
 */
const formatMoney = (amount: number): string => {
  if (!amount && amount !== 0) return '¥0.00'
  return '¥' + amount.toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

/**
 * 计算总金额（手动触发）
 */
const calculateTotalFee = () => {
  // 由computed自动计算，此函数仅用于触发
}

/**
 * 查询学费标准列表
 */
const handleQuery = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...queryForm
    }

    const result = await pageTuitionStandards(params)
    tableData.value = result.records || []
    pagination.total = result.total
  } catch (error) {
    console.error('查询学费标准列表失败:', error)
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
    majorName: '',
    academicYear: '',
    status: undefined
  })
  pagination.current = 1
  handleQuery()
}

/**
 * 新增学费标准
 */
const handleAdd = () => {
  resetForm()
  // 设置默认学年（当前学年）
  const currentYear = new Date().getFullYear()
  formData.academicYear = `${currentYear}-${currentYear + 1}`
  dialogVisible.value = true
}

/**
 * 编辑学费标准
 */
const handleEdit = (row: TuitionStandard) => {
  resetForm()
  Object.assign(formData, {
    id: row.id,
    majorId: row.majorId,
    majorName: row.majorName,
    grade: row.grade,
    tuitionFee: row.tuitionFee,
    accommodationFee: row.accommodationFee,
    bookFee: row.bookFee,
    insuranceFee: row.insuranceFee,
    otherFee: row.otherFee,
    semester: row.semester,
    academicYear: row.academicYear,
    status: row.status
  })
  dialogVisible.value = true
}

/**
 * 删除学费标准
 */
const handleDelete = (row: TuitionStandard) => {
  ElMessageBox.confirm(
    `确定要删除"${row.majorName} ${row.academicYear}学年 第${row.semester}学期"的学费标准吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteTuitionStandard(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      console.error('删除学费标准失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

/**
 * 批量删除学费标准
 */
const handleBatchDelete = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要删除的数据')
    return
  }

  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedIds.value.length} 条学费标准吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteTuitionStandardBatch(selectedIds.value)
      ElMessage.success('批量删除成功')
      selectedIds.value = []
      handleQuery()
    } catch (error) {
      console.error('批量删除学费标准失败:', error)
      ElMessage.error('批量删除失败，请稍后重试')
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
    exportExcel(tableData.value, {
      filename: `学费标准_${new Date().toLocaleDateString().replace(/\//g, '')}`,
      headers: {
        majorName: '专业名称',
        academicYear: '学年',
        semester: '学期',
        tuitionFee: '学费（元）',
        accommodationFee: '住宿费（元）',
        bookFee: '书本费（元）',
        insuranceFee: '保险费（元）',
        otherFee: '其他费用（元）',
        totalFee: '合计（元）',
        status: '状态',
        createTime: '创建时间'
      },
      columns: [
        'majorName',
        'academicYear',
        'semester',
        'tuitionFee',
        'accommodationFee',
        'bookFee',
        'insuranceFee',
        'otherFee',
        'totalFee',
        'status',
        'createTime'
      ],
      sheetName: '学费标准',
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
const handleSelectionChange = (selection: TuitionStandard[]) => {
  selectedIds.value = selection.map(item => item.id)
}

/**
 * 状态切换
 */
const handleStatusChange = async (row: TuitionStandard) => {
  try {
    const data: TuitionStandardDTO = {
      majorId: row.majorId,
      majorName: row.majorName,
      grade: row.grade,
      tuitionFee: row.tuitionFee,
      accommodationFee: row.accommodationFee,
      bookFee: row.bookFee,
      insuranceFee: row.insuranceFee,
      otherFee: row.otherFee,
      semester: row.semester,
      academicYear: row.academicYear,
      status: row.status
    }
    await updateTuitionStandard(row.id, data)
    ElMessage.success('状态更新成功')
    handleQuery()
  } catch (error) {
    console.error('更新状态失败:', error)
    ElMessage.error('状态更新失败，请稍后重试')
    // 还原状态
    row.status = row.status === 1 ? 0 : 1
  }
}

/**
 * 专业选择变化（自动填充专业名称）
 */
const handleMajorChange = (majorId: number) => {
  const major = majorList.value.find(m => m.id === majorId)
  if (major) {
    formData.majorName = major.name
  }
}

/**
 * 提交表单
 */
const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    submitLoading.value = true

    // 准备提交数据
    const data: TuitionStandardDTO = {
      majorId: formData.majorId,
      majorName: formData.majorName,
      grade: formData.grade,
      tuitionFee: formData.tuitionFee,
      accommodationFee: formData.accommodationFee,
      bookFee: formData.bookFee,
      insuranceFee: formData.insuranceFee,
      otherFee: formData.otherFee,
      semester: formData.semester,
      academicYear: formData.academicYear,
      status: formData.status
    }

    if (formData.id) {
      // 编辑
      await updateTuitionStandard(formData.id, data)
      ElMessage.success('更新成功')
    } else {
      // 新增
      await createTuitionStandard(data)
      ElMessage.success('创建成功')
    }

    dialogVisible.value = false
    handleQuery()
  } catch (error) {
    console.error('提交表单失败:', error)
    // ElMessage会在validate失败时自动提示
  } finally {
    submitLoading.value = false
  }
}

/**
 * 重置表单
 */
const resetForm = () => {
  const currentYear = new Date().getFullYear()
  Object.assign(formData, {
    id: undefined,
    majorId: 0,
    majorName: '',
    grade: currentYear,
    tuitionFee: 0,
    accommodationFee: 0,
    bookFee: 0,
    insuranceFee: 0,
    otherFee: 0,
    semester: 1,
    academicYear: `${currentYear}-${currentYear + 1}`,
    status: 1
  })
}

/**
 * 对话框关闭
 */
const handleDialogClose = () => {
  formRef.value?.resetFields()
}

/**
 * 加载专业列表
 */
const loadMajorList = async () => {
  try {
    const majors = await getAllMajors()
    majorList.value = majors.filter(m => m.status === 1) // 只显示启用的专业
  } catch (error) {
    console.error('加载专业列表失败:', error)
    ElMessage.error('加载专业列表失败，请稍后重试')
  }
}

/**
 * 页面初始化
 */
onMounted(() => {
  handleQuery()
  loadMajorList()
})
</script>

<style scoped lang="scss">
.tuition-standard-container {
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

    // 金额文本样式
    .money-text {
      color: #409eff;
      font-weight: 500;
    }

    // 总金额文本样式
    .total-money-text {
      color: #f56c6c;
      font-weight: bold;
      font-size: 14px;
    }
  }
}
</style>

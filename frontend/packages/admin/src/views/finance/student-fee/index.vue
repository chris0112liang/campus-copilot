<!--
  学生账单管理页面

  @author BaSui
  @date 2025-10-11
  @description 学生账单查询、批量生成、催缴、导出等功能
-->
<template>
  <div class="student-fee-container">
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
        <el-form-item label="年级">
          <el-select
            v-model="queryForm.grade"
            placeholder="请选择年级"
            clearable
            style="width: 120px"
          >
            <el-option
              v-for="year in gradeOptions"
              :key="year"
              :label="`${year}级`"
              :value="year"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="学年">
          <el-input
            v-model="queryForm.academicYear"
            placeholder="如: 2024-2025"
            clearable
            style="width: 150px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="缴费状态">
          <el-select
            v-model="queryForm.paymentStatus"
            placeholder="请选择状态"
            clearable
            style="width: 120px"
          >
            <el-option label="未缴费" :value="0" />
            <el-option label="部分缴费" :value="1" />
            <el-option label="已缴清" :value="2" />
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
          <el-button type="success" @click="handleGenerateBills">
            <el-icon><Plus /></el-icon>
            批量生成账单
          </el-button>
          <el-button
            type="warning"
            :disabled="selectedIds.length === 0"
            @click="handleBatchRemind"
          >
            <el-icon><Bell /></el-icon>
            批量催缴
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>学生账单列表</span>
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
        <el-table-column prop="billNo" label="账单编号" min-width="180" show-overflow-tooltip />
        <el-table-column prop="studentName" label="学生姓名" width="100" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="academicYear" label="学年" width="100" align="center" />
        <el-table-column prop="semester" label="学期" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.semester === 1 ? 'primary' : 'success'" size="small">
              {{ row.semester === 1 ? '第一学期' : '第二学期' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalAmount" label="应缴金额" width="110" align="right">
          <template #default="{ row }">
            <span class="money-text">{{ formatMoney(row.totalAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paidAmount" label="已缴金额" width="110" align="right">
          <template #default="{ row }">
            <span class="money-text success">{{ formatMoney(row.paidAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="unpaidAmount" label="欠费金额" width="110" align="right">
          <template #default="{ row }">
            <span class="money-text danger" v-if="row.unpaidAmount > 0">
              {{ formatMoney(row.unpaidAmount) }}
            </span>
            <span class="money-text success" v-else>{{ formatMoney(0) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentStatus" label="缴费状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getPaymentStatusType(row.paymentStatus)">
              {{ getPaymentStatusText(row.paymentStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dueDate" label="截止日期" width="110" align="center" />
        <el-table-column prop="remindCount" label="催缴次数" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.remindCount > 0" type="warning">
              {{ row.remindCount }}次
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button
              link
              type="warning"
              @click="handleRemind(row)"
              :disabled="row.paymentStatus === 2"
            >
              <el-icon><Bell /></el-icon>
              催缴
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

    <!-- 批量生成账单对话框 -->
    <el-dialog
      v-model="generateDialogVisible"
      title="批量生成账单"
      width="600px"
      @close="handleGenerateDialogClose"
    >
      <el-form
        ref="generateFormRef"
        :model="generateForm"
        :rules="generateFormRules"
        label-width="120px"
      >
        <el-form-item label="专业" prop="majorId">
          <el-select
            v-model="generateForm.majorId"
            placeholder="请选择专业"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="major in majorList"
              :key="major.id"
              :label="major.majorName"
              :value="major.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="年级" prop="gradeList">
          <el-select
            v-model="generateForm.gradeList"
            placeholder="请选择年级（可多选）"
            multiple
            style="width: 100%"
          >
            <el-option
              v-for="year in gradeOptions"
              :key="year"
              :label="`${year}级`"
              :value="year"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="学年" prop="academicYear">
          <el-input
            v-model="generateForm.academicYear"
            placeholder="如: 2024-2025"
            maxlength="9"
          />
        </el-form-item>
        <el-form-item label="学期" prop="semester">
          <el-select v-model="generateForm.semester" placeholder="请选择学期" style="width: 100%">
            <el-option label="第一学期" :value="1" />
            <el-option label="第二学期" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="截止日期" prop="dueDate">
          <el-date-picker
            v-model="generateForm.dueDate"
            type="date"
            placeholder="请选择截止日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="generateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="generateLoading" @click="handleGenerateSubmit">
          生成账单
        </el-button>
      </template>
    </el-dialog>

    <!-- 账单详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="账单详情" width="800px">
      <el-descriptions v-if="currentBill" :column="2" border>
        <el-descriptions-item label="账单编号">{{ currentBill.billNo }}</el-descriptions-item>
        <el-descriptions-item label="学生姓名">{{ currentBill.studentName }}</el-descriptions-item>
        <el-descriptions-item label="学号">{{ currentBill.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="学年学期">
          {{ currentBill.academicYear }}学年 第{{ currentBill.semester }}学期
        </el-descriptions-item>
        <el-descriptions-item label="应缴金额">
          <span class="money-text">{{ formatMoney(currentBill.totalAmount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="已缴金额">
          <span class="money-text success">{{ formatMoney(currentBill.paidAmount) }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="欠费金额">
          <span :class="['money-text', currentBill.unpaidAmount > 0 ? 'danger' : 'success']">
            {{ formatMoney(currentBill.unpaidAmount) }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="缴费状态">
          <el-tag :type="getPaymentStatusType(currentBill.paymentStatus)">
            {{ getPaymentStatusText(currentBill.paymentStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="截止日期">{{ currentBill.dueDate }}</el-descriptions-item>
        <el-descriptions-item label="催缴次数">{{ currentBill.remindCount }}次</el-descriptions-item>
        <el-descriptions-item label="首次催缴时间" v-if="currentBill.firstRemindTime">
          {{ currentBill.firstRemindTime }}
        </el-descriptions-item>
        <el-descriptions-item label="最后催缴时间" v-if="currentBill.lastRemindTime">
          {{ currentBill.lastRemindTime }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentBill.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ currentBill.updateTime }}</el-descriptions-item>
      </el-descriptions>

      <el-divider>缴费记录</el-divider>

      <el-table :data="paymentRecords" border stripe max-height="300">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="transactionNo" label="交易流水号" min-width="180" />
        <el-table-column prop="paymentAmount" label="缴费金额" width="110" align="right">
          <template #default="{ row }">
            <span class="money-text">{{ formatMoney(row.paymentAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="100" align="center">
          <template #default="{ row }">
            {{ getPaymentMethodText(row.paymentMethod) }}
          </template>
        </el-table-column>
        <el-table-column prop="completeTime" label="完成时间" min-width="160" />
        <el-table-column prop="operatorName" label="操作员" width="100" />
      </el-table>

      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Download, View, Bell, Delete } from '@element-plus/icons-vue'
import type { StudentFee, GenerateBillDTO, PaymentRecord, Major } from '@smart-campus/common'
import { exportExcel } from '@smart-campus/common'
import {
  pageStudentFees,
  generateStudentBills,
  getStudentFeeById,
  remindStudentFee,
  remindStudentFeeBatch,
  pagePaymentsByFeeId,
  getAllMajors,
  exportExcel
} from '@smart-campus/common'

/**
 * 查询表单数据
 */
const queryForm = reactive({
  studentName: '',
  studentNo: '',
  grade: undefined as number | undefined,
  academicYear: '',
  paymentStatus: undefined as number | undefined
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
const tableData = ref<StudentFee[]>([])
const loading = ref(false)

/**
 * 已选中的行ID列表
 */
const selectedIds = ref<number[]>([])

/**
 * 年级选项（近10年）
 */
const gradeOptions = ref<number[]>([])
const initGradeOptions = () => {
  const currentYear = new Date().getFullYear()
  gradeOptions.value = Array.from({ length: 10 }, (_, i) => currentYear - i)
}

/**
 * 专业列表（从API加载）
 */
const majorList = ref<Major[]>([])

/**
 * 批量生成账单对话框
 */
const generateDialogVisible = ref(false)
const generateLoading = ref(false)
const generateForm = reactive<GenerateBillDTO>({
  majorId: 0,
  gradeList: [],
  academicYear: '',
  semester: 1,
  dueDate: ''
})

/**
 * 生成账单表单验证规则
 */
const generateFormRules = {
  majorId: [
    { required: true, message: '请选择专业', trigger: 'change' }
  ],
  gradeList: [
    { required: true, message: '请选择年级', trigger: 'change' }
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
  dueDate: [
    { required: true, message: '请选择截止日期', trigger: 'change' }
  ]
}

const generateFormRef = ref()

/**
 * 账单详情对话框
 */
const detailDialogVisible = ref(false)
const currentBill = ref<StudentFee | null>(null)
const paymentRecords = ref<PaymentRecord[]>([])

/**
 * 格式化金额显示（¥1,234.56）
 */
const formatMoney = (amount: number): string => {
  if (!amount && amount !== 0) return '¥0.00'
  return '¥' + amount.toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

/**
 * 获取缴费状态类型
 */
const getPaymentStatusType = (status: number): string => {
  const typeMap: Record<number, string> = {
    0: 'danger',   // 未缴费
    1: 'warning',  // 部分缴费
    2: 'success'   // 已缴清
  }
  return typeMap[status] || 'info'
}

/**
 * 获取缴费状态文本
 */
const getPaymentStatusText = (status: number): string => {
  const textMap: Record<number, string> = {
    0: '未缴费',
    1: '部分缴费',
    2: '已缴清'
  }
  return textMap[status] || '未知'
}

/**
 * 获取支付方式文本
 */
const getPaymentMethodText = (method: number): string => {
  const methodMap: Record<number, string> = {
    1: '微信',
    2: '支付宝',
    3: '银行卡',
    4: '现金'
  }
  return methodMap[method] || '未知'
}

/**
 * 查询学生账单列表
 */
const handleQuery = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      ...queryForm
    }

    const result = await pageStudentFees(params)
    tableData.value = result.records || []
    pagination.total = result.total
  } catch (error) {
    console.error('查询学生账单列表失败:', error)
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
    grade: undefined,
    academicYear: '',
    paymentStatus: undefined
  })
  pagination.current = 1
  handleQuery()
}

/**
 * 批量生成账单
 */
const handleGenerateBills = () => {
  resetGenerateForm()
  generateDialogVisible.value = true
}

/**
 * 提交批量生成账单
 */
const handleGenerateSubmit = async () => {
  try {
    await generateFormRef.value?.validate()
    generateLoading.value = true

    const count = await generateStudentBills(generateForm)
    ElMessage.success(`成功生成 ${count} 条账单`)
    generateDialogVisible.value = false
    handleQuery()
  } catch (error) {
    console.error('批量生成账单失败:', error)
    ElMessage.error('生成账单失败，请稍后重试')
  } finally {
    generateLoading.value = false
  }
}

/**
 * 重置生成账单表单
 */
const resetGenerateForm = () => {
  const currentYear = new Date().getFullYear()
  Object.assign(generateForm, {
    majorId: 0,
    gradeList: [],
    academicYear: `${currentYear}-${currentYear + 1}`,
    semester: 1,
    dueDate: ''
  })
}

/**
 * 生成账单对话框关闭
 */
const handleGenerateDialogClose = () => {
  generateFormRef.value?.resetFields()
}

/**
 * 查看账单详情
 */
const handleViewDetail = async (row: StudentFee) => {
  try {
    // 获取账单详情
    currentBill.value = await getStudentFeeById(row.id)

    // 获取缴费记录
    const result = await pagePaymentsByFeeId({
      feeId: row.id,
      current: 1,
      size: 100
    })
    paymentRecords.value = result.records || []

    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取账单详情失败:', error)
    ElMessage.error('获取详情失败，请稍后重试')
  }
}

/**
 * 催缴账单
 */
const handleRemind = (row: StudentFee) => {
  ElMessageBox.confirm(
    `确定要向学生"${row.studentName}"发送催缴通知吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await remindStudentFee(row.id)
      ElMessage.success('催缴通知发送成功')
      handleQuery()
    } catch (error) {
      console.error('发送催缴通知失败:', error)
      ElMessage.error('发送催缴通知失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

/**
 * 批量催缴
 */
const handleBatchRemind = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要催缴的账单')
    return
  }

  ElMessageBox.confirm(
    `确定要向选中的 ${selectedIds.value.length} 名学生发送催缴通知吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await remindStudentFeeBatch(selectedIds.value)
      ElMessage.success('批量催缴通知发送成功')
      selectedIds.value = []
      handleQuery()
    } catch (error) {
      console.error('批量发送催缴通知失败:', error)
      ElMessage.error('批量催缴失败，请稍后重试')
    }
  }).catch(() => {
    // 用户取消操作
  })
}

/**
 * 删除账单（仅演示，实际可能不允许删除）
 */
const handleDelete = (row: StudentFee) => {
  ElMessageBox.confirm(
    `确定要删除学生"${row.studentName}"的账单吗？此操作不可恢复！`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // TODO: 调用删除API
      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      console.error('删除账单失败:', error)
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
    // 格式化支付状态文本
    const exportData = tableData.value.map(row => ({
      ...row,
      paymentStatusText: row.paymentStatus === 0 ? '未缴费' : row.paymentStatus === 1 ? '部分缴费' : '已缴费'
    }))

    exportExcel(exportData, {
      filename: `学生学费账单_${new Date().toLocaleDateString().replace(/\//g, '')}`,
      headers: {
        studentName: '学生姓名',
        studentNo: '学号',
        grade: '年级',
        majorName: '专业',
        academicYear: '学年',
        semester: '学期',
        totalAmount: '应缴金额（元）',
        paidAmount: '已缴金额（元）',
        unpaidAmount: '未缴金额（元）',
        paymentStatusText: '缴费状态',
        dueDate: '应缴日期',
        createTime: '账单生成时间'
      },
      columns: [
        'studentName',
        'studentNo',
        'grade',
        'majorName',
        'academicYear',
        'semester',
        'totalAmount',
        'paidAmount',
        'unpaidAmount',
        'paymentStatusText',
        'dueDate',
        'createTime'
      ],
      sheetName: '学生学费账单',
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
const handleSelectionChange = (selection: StudentFee[]) => {
  selectedIds.value = selection.map(item => item.id)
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
  initGradeOptions()
  handleQuery()
  loadMajorList()
})
</script>

<style scoped lang="scss">
.student-fee-container {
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

      &.success {
        color: #67c23a;
      }

      &.danger {
        color: #f56c6c;
      }
    }
  }
}
</style>

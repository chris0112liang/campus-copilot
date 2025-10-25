<template>
  <div class="borrow-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card class="stat-card breathing-light">
          <el-statistic title="当前借阅" :value="stats.currentBorrows">
            <template #prefix>
              <el-icon color="#5e72e4"><Reading /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <el-statistic title="今日借出" :value="stats.todayBorrows">
            <template #prefix>
              <el-icon color="#2dce89"><CirclePlus /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <el-statistic title="今日归还" :value="stats.todayReturns">
            <template #prefix>
              <el-icon color="#11cdef"><CircleCheck /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <el-statistic title="逾期未还" :value="stats.overdueBorrows">
            <template #prefix>
              <el-icon color="#f5365c"><Warning /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索表单 -->
    <el-card class="search-card wave-animation">
      <el-form :model="queryForm" inline>
        <el-form-item label="学号">
          <el-input 
            v-model="queryForm.studentNo" 
            placeholder="请输入学号"
            clearable
          />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input 
            v-model="queryForm.userName" 
            placeholder="请输入姓名"
            clearable
          />
        </el-form-item>
        <el-form-item label="书名">
          <el-input 
            v-model="queryForm.bookTitle" 
            placeholder="请输入书名"
            clearable
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="全部状态" clearable>
            <el-option label="借阅中" :value="0" />
            <el-option label="已归还" :value="1" />
            <el-option label="已逾期" :value="2" />
            <el-option label="已续借" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="借阅日期">
          <el-date-picker
            v-model="borrowDateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            @change="handleDateChange"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery" class="btn-3d">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 -->
    <div class="action-buttons">
      <el-button type="primary" @click="handleBorrow" class="holographic">
        <el-icon><Plus /></el-icon>
        新增借阅
      </el-button>
      <el-button type="warning" @click="handleBatchReturn">
        <el-icon><Finished /></el-icon>
        批量归还
      </el-button>
      <el-button type="danger" @click="handleOverdueNotice">
        <el-icon><Message /></el-icon>
        逾期通知
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table 
        v-loading="loading" 
        :data="tableData" 
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="userName" label="姓名" width="100" />
        <el-table-column prop="bookTitle" label="书名" min-width="180" show-overflow-tooltip />
        <el-table-column prop="bookIsbn" label="ISBN" width="140" />
        <el-table-column prop="borrowDate" label="借阅日期" width="110">
          <template #default="{ row }">
            {{ row.borrowDate?.split(' ')[0] }}
          </template>
        </el-table-column>
        <el-table-column prop="dueDate" label="应还日期" width="110">
          <template #default="{ row }">
            <span :class="{ 'text-danger': isOverdue(row) }">
              {{ row.dueDate?.split(' ')[0] }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="returnDate" label="归还日期" width="110">
          <template #default="{ row }">
            {{ row.returnDate ? row.returnDate.split(' ')[0] : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag 
              :type="getStatusType(row.status)" 
              size="small"
              effect="dark"
            >
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="renewCount" label="续借次数" width="90" align="center">
          <template #default="{ row }">
            <el-badge :value="row.renewCount" :max="3" type="info" />
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button 
                v-if="row.status === 0"
                type="success" 
                size="small" 
                text 
                @click="handleReturn(row)"
              >
                归还
              </el-button>
              <el-button 
                v-if="row.status === 0 && row.renewCount < 3"
                type="warning" 
                size="small" 
                text 
                @click="handleRenew(row)"
              >
                续借
              </el-button>
              <el-button 
                v-if="row.status === 2"
                type="danger" 
                size="small" 
                text 
                @click="handleFine(row)"
              >
                罚款
              </el-button>
              <el-button type="primary" size="small" text @click="handleView(row)">
                详情
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryForm.pageNum"
        v-model:page-size="queryForm.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleQuery"
        @current-change="handleQuery"
        class="pagination-container"
      />
    </el-card>

    <!-- 新增借阅对话框 -->
    <el-dialog
      v-model="borrowDialogVisible"
      title="新增借阅"
      width="500px"
      destroy-on-close
    >
      <el-form 
        ref="borrowFormRef" 
        :model="borrowForm" 
        :rules="borrowRules" 
        label-width="100px"
      >
        <el-form-item label="学生" prop="userId">
          <el-select 
            v-model="borrowForm.userId" 
            placeholder="请选择学生"
            filterable
            remote
            :remote-method="searchStudent"
          >
            <el-option 
              v-for="item in studentOptions" 
              :key="item.value"
              :label="item.label" 
              :value="item.value" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="图书" prop="bookId">
          <el-select 
            v-model="borrowForm.bookId" 
            placeholder="请选择图书"
            filterable
            remote
            :remote-method="searchBook"
          >
            <el-option 
              v-for="item in bookOptions" 
              :key="item.value"
              :label="item.label" 
              :value="item.value" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="借阅天数" prop="days">
          <el-input-number 
            v-model="borrowForm.days" 
            :min="1" 
            :max="90"
            placeholder="默认30天"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="borrowDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBorrowSubmit" :loading="submitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox, FormInstance, FormRules } from 'element-plus'
import { 
  Search, Refresh, Plus, Finished, Message, Warning,
  Reading, CirclePlus, CircleCheck
} from '@element-plus/icons-vue'
import { 
  getBorrowList,
  borrowBook,
  returnBook,
  renewBook,
  type BorrowRecord,
  type BorrowQuery
} from '@/api/library'

// 数据定义
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<BorrowRecord[]>([])
const total = ref(0)
const borrowDialogVisible = ref(false)
const borrowFormRef = ref<FormInstance>()
const selectedRows = ref<BorrowRecord[]>([])
const borrowDateRange = ref<[Date, Date]>()
const studentOptions = ref<{label: string, value: number}[]>([])
const bookOptions = ref<{label: string, value: number}[]>([])

// 统计数据
const stats = reactive({
  currentBorrows: 0,
  todayBorrows: 0,
  todayReturns: 0,
  overdueBorrows: 0
})

// 查询表单
const queryForm = reactive<BorrowQuery>({
  studentNo: '',
  userName: '',
  bookTitle: '',
  status: undefined,
  borrowDateStart: '',
  borrowDateEnd: '',
  pageNum: 1,
  pageSize: 20
})

// 借阅表单
const borrowForm = reactive({
  userId: undefined as number | undefined,
  bookId: undefined as number | undefined,
  days: 30
})

// 表单验证规则
const borrowRules: FormRules = {
  userId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  bookId: [{ required: true, message: '请选择图书', trigger: 'change' }],
  days: [{ required: true, message: '请输入借阅天数', trigger: 'blur' }]
}

// 判断是否逾期
const isOverdue = (row: BorrowRecord) => {
  if (row.status !== 0) return false
  const dueDate = new Date(row.dueDate)
  return dueDate < new Date()
}

// 获取状态类型
const getStatusType = (status: number) => {
  const types = ['primary', 'success', 'danger', 'warning']
  return types[status] || 'info'
}

// 获取状态文本
const getStatusText = (status: number) => {
  const texts = ['借阅中', '已归还', '已逾期', '已续借']
  return texts[status] || '未知'
}

// 查询列表
const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getBorrowList(queryForm)
    tableData.value = res.list
    total.value = res.total
    
    // 更新统计数据
    stats.currentBorrows = res.list.filter(item => item.status === 0).length
    stats.overdueBorrows = res.list.filter(item => item.status === 2).length
  } catch (error) {
    // 使用模拟数据
    tableData.value = [
      {
        id: 1,
        userId: 1,
        userName: '张三',
        studentNo: '2022010101',
        bookId: 1,
        bookTitle: 'JavaScript高级程序设计',
        bookIsbn: '978-7-115-42802-4',
        borrowDate: '2024-01-01 10:00:00',
        dueDate: '2024-01-31 10:00:00',
        status: 0,
        renewCount: 0,
        createTime: '2024-01-01 10:00:00'
      },
      {
        id: 2,
        userId: 2,
        userName: '李四',
        studentNo: '2022010102',
        bookId: 2,
        bookTitle: '深入理解计算机系统',
        bookIsbn: '978-7-111-32133-0',
        borrowDate: '2023-12-15 14:00:00',
        dueDate: '2024-01-14 14:00:00',
        returnDate: '2024-01-10 09:00:00',
        status: 1,
        renewCount: 1,
        createTime: '2023-12-15 14:00:00'
      }
    ]
    total.value = 2
    stats.currentBorrows = 1
    stats.todayBorrows = 5
    stats.todayReturns = 3
    stats.overdueBorrows = 2
  } finally {
    loading.value = false
  }
}

// 日期范围变化
const handleDateChange = () => {
  if (borrowDateRange.value) {
    queryForm.borrowDateStart = borrowDateRange.value[0].toISOString().split('T')[0]
    queryForm.borrowDateEnd = borrowDateRange.value[1].toISOString().split('T')[0]
  } else {
    queryForm.borrowDateStart = ''
    queryForm.borrowDateEnd = ''
  }
}

// 重置查询
const handleReset = () => {
  queryForm.studentNo = ''
  queryForm.userName = ''
  queryForm.bookTitle = ''
  queryForm.status = undefined
  queryForm.borrowDateStart = ''
  queryForm.borrowDateEnd = ''
  borrowDateRange.value = undefined
  queryForm.pageNum = 1
  handleQuery()
}

// 选择变化
const handleSelectionChange = (rows: BorrowRecord[]) => {
  selectedRows.value = rows
}

// 新增借阅
const handleBorrow = () => {
  borrowDialogVisible.value = true
  borrowForm.userId = undefined
  borrowForm.bookId = undefined
  borrowForm.days = 30
}

// 提交借阅
const handleBorrowSubmit = async () => {
  await borrowFormRef.value?.validate()
  submitLoading.value = true
  try {
    await borrowBook({
      userId: borrowForm.userId!,
      bookId: borrowForm.bookId!,
      days: borrowForm.days
    })
    ElMessage.success('借阅成功')
    borrowDialogVisible.value = false
    handleQuery()
  } catch (error) {
    ElMessage.error('借阅失败')
  } finally {
    submitLoading.value = false
  }
}

// 归还图书
const handleReturn = (row: BorrowRecord) => {
  ElMessageBox.confirm(
    `确定归还《${row.bookTitle}》吗？`,
    '归还确认',
    {
      type: 'success'
    }
  ).then(async () => {
    try {
      await returnBook(row.id)
      ElMessage.success('归还成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('归还失败')
    }
  })
}

// 续借图书
const handleRenew = (row: BorrowRecord) => {
  ElMessageBox.prompt('请输入续借天数', '续借图书', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /^[1-9]\d*$/,
    inputErrorMessage: '请输入有效的天数',
    inputValue: '30'
  }).then(async ({ value }) => {
    try {
      await renewBook(row.id, parseInt(value))
      ElMessage.success('续借成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('续借失败')
    }
  })
}

// 批量归还
const handleBatchReturn = () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要归还的图书')
    return
  }
  ElMessage.info('批量归还功能开发中...')
}

// 逾期通知
const handleOverdueNotice = () => {
  ElMessage.info('逾期通知功能开发中...')
}

// 罚款处理
const handleFine = (row: BorrowRecord) => {
  ElMessage.info('罚款处理功能开发中...')
}

// 查看详情
const handleView = (row: BorrowRecord) => {
  ElMessage.info('详情查看功能开发中...')
}

// 搜索学生
const searchStudent = (query: string) => {
  // 模拟搜索
  studentOptions.value = [
    { label: '张三 - 2022010101', value: 1 },
    { label: '李四 - 2022010102', value: 2 },
    { label: '王五 - 2022010103', value: 3 }
  ]
}

// 搜索图书
const searchBook = (query: string) => {
  // 模拟搜索
  bookOptions.value = [
    { label: 'JavaScript高级程序设计', value: 1 },
    { label: '深入理解计算机系统', value: 2 },
    { label: '算法导论', value: 3 }
  ]
}

onMounted(() => {
  handleQuery()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.borrow-container {
  padding: 20px;

  .stat-cards {
    margin-bottom: 20px;

    .stat-card {
      border-radius: 16px;
      background: linear-gradient(135deg, #ffffff 0%, #f8f9ff 100%);
      transition: all 0.3s ease;

      &:hover {
        transform: translateY(-5px);
        box-shadow: $box-shadow-hover;
      }

      :deep(.el-statistic__head) {
        color: $text-secondary;
        font-size: 14px;
        margin-bottom: 8px;
      }

      :deep(.el-statistic__content) {
        .el-statistic__prefix {
          margin-right: 8px;
        }

        .el-statistic__number {
          font-size: 28px;
          font-weight: 600;
          background: $primary-gradient;
          -webkit-background-clip: text;
          -webkit-text-fill-color: transparent;
          background-clip: text;
        }
      }
    }
  }

  .search-card {
    margin-bottom: 20px;
    border-radius: 16px;
  }

  .action-buttons {
    margin-bottom: 20px;
    display: flex;
    gap: 12px;
  }

  .table-card {
    border-radius: 16px;

    .text-danger {
      color: $danger-color;
      font-weight: 600;
    }
  }
}
</style>

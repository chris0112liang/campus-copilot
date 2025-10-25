<template>
  <div class="book-container">
    <!-- 搜索表单 -->
    <el-card class="search-card glass-morphism">
      <el-form :model="queryForm" inline>
        <el-form-item label="书名">
          <el-input 
            v-model="queryForm.title" 
            placeholder="请输入书名"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="作者">
          <el-input 
            v-model="queryForm.author" 
            placeholder="请输入作者"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="ISBN">
          <el-input 
            v-model="queryForm.isbn" 
            placeholder="请输入ISBN"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryForm.category" placeholder="全部分类" clearable>
            <el-option label="文学" value="文学" />
            <el-option label="科技" value="科技" />
            <el-option label="历史" value="历史" />
            <el-option label="哲学" value="哲学" />
            <el-option label="艺术" value="艺术" />
            <el-option label="教育" value="教育" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="全部状态" clearable>
            <el-option label="可借" value="0" />
            <el-option label="在借" value="1" />
            <el-option label="维护" value="2" />
          </el-select>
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
      <el-button type="primary" @click="handleAdd" class="neon-glow">
        <el-icon><Plus /></el-icon>
        新增图书
      </el-button>
      <el-button type="success" @click="handleImport">
        <el-icon><Upload /></el-icon>
        批量导入
      </el-button>
      <el-button type="warning" @click="handleExport">
        <el-icon><Download /></el-icon>
        导出数据
      </el-button>
    </div>

    <!-- 数据表格 -->
    <el-card class="table-card tilt-3d">
      <el-table 
        v-loading="loading" 
        :data="tableData" 
        stripe
        highlight-current-row
        class="custom-table"
      >
        <el-table-column label="封面" width="80">
          <template #default="{ row }">
            <el-image 
              :src="row.coverUrl || '/default-book-cover.png'" 
              fit="cover"
              style="width: 60px; height: 80px; border-radius: 4px;"
              lazy
            />
          </template>
        </el-table-column>
        <el-table-column prop="isbn" label="ISBN" width="140" />
        <el-table-column prop="title" label="书名" min-width="180" show-overflow-tooltip />
        <el-table-column prop="author" label="作者" width="120" show-overflow-tooltip />
        <el-table-column prop="publisher" label="出版社" width="150" show-overflow-tooltip />
        <el-table-column prop="category" label="分类" width="80">
          <template #default="{ row }">
            <el-tag size="small" effect="dark">{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="位置" width="100" />
        <el-table-column label="库存" width="120">
          <template #default="{ row }">
            <div class="stock-info">
              <span class="available">{{ row.availableCount }}</span>
              <span class="divider">/</span>
              <span class="total">{{ row.totalCount }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="80">
          <template #default="{ row }">
            <span class="price-tag">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag 
              :type="row.availableCount > 0 ? 'success' : 'danger'" 
              size="small"
              class="floating"
            >
              {{ row.availableCount > 0 ? '可借' : '已借完' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button type="primary" size="small" text @click="handleView(row)">
                查看
              </el-button>
              <el-button type="warning" size="small" text @click="handleEdit(row)">
                编辑
              </el-button>
              <el-button type="danger" size="small" text @click="handleDelete(row)">
                删除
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="650px"
      class="book-dialog"
      destroy-on-close
    >
      <el-form 
        ref="formRef" 
        :model="formData" 
        :rules="rules" 
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="ISBN" prop="isbn">
              <el-input v-model="formData.isbn" placeholder="请输入ISBN" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="书名" prop="title">
              <el-input v-model="formData.title" placeholder="请输入书名" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="作者" prop="author">
              <el-input v-model="formData.author" placeholder="请输入作者" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出版社" prop="publisher">
              <el-input v-model="formData.publisher" placeholder="请输入出版社" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="出版日期" prop="publishDate">
              <el-date-picker
                v-model="formData.publishDate"
                type="date"
                placeholder="选择出版日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-select v-model="formData.category" placeholder="请选择分类">
                <el-option label="文学" value="文学" />
                <el-option label="科技" value="科技" />
                <el-option label="历史" value="历史" />
                <el-option label="哲学" value="哲学" />
                <el-option label="艺术" value="艺术" />
                <el-option label="教育" value="教育" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="馆藏位置" prop="location">
              <el-input v-model="formData.location" placeholder="如：A区3楼12架" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number 
                v-model="formData.price" 
                :min="0" 
                :precision="2"
                placeholder="请输入价格"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="总数量" prop="totalCount">
              <el-input-number 
                v-model="formData.totalCount" 
                :min="1"
                placeholder="请输入总数量"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="可借数量" prop="availableCount">
              <el-input-number 
                v-model="formData.availableCount" 
                :min="0"
                :max="formData.totalCount"
                placeholder="请输入可借数量"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="封面URL" prop="coverUrl">
          <el-input v-model="formData.coverUrl" placeholder="请输入封面图片URL" />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input 
            v-model="formData.description" 
            type="textarea"
            :rows="3"
            placeholder="请输入图书简介"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="图书详情"
      width="700px"
      class="detail-dialog"
    >
      <div class="book-detail" v-if="currentBook">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-image 
              :src="currentBook.coverUrl || '/default-book-cover.png'"
              fit="cover"
              style="width: 100%; height: 300px; border-radius: 8px;"
            />
          </el-col>
          <el-col :span="16">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="ISBN">{{ currentBook.isbn }}</el-descriptions-item>
              <el-descriptions-item label="书名">{{ currentBook.title }}</el-descriptions-item>
              <el-descriptions-item label="作者">{{ currentBook.author }}</el-descriptions-item>
              <el-descriptions-item label="出版社">{{ currentBook.publisher }}</el-descriptions-item>
              <el-descriptions-item label="出版日期">{{ currentBook.publishDate }}</el-descriptions-item>
              <el-descriptions-item label="分类">
                <el-tag>{{ currentBook.category }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="位置">{{ currentBook.location }}</el-descriptions-item>
              <el-descriptions-item label="价格">¥{{ currentBook.price }}</el-descriptions-item>
              <el-descriptions-item label="库存">
                {{ currentBook.availableCount }} / {{ currentBook.totalCount }}
              </el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="currentBook.availableCount > 0 ? 'success' : 'danger'">
                  {{ currentBook.availableCount > 0 ? '可借' : '已借完' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="简介" :span="2">
                {{ currentBook.description || '暂无简介' }}
              </el-descriptions-item>
            </el-descriptions>
          </el-col>
        </el-row>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance, FormRules } from 'element-plus'
import { 
  Search, Refresh, Plus, Upload, Download
} from '@element-plus/icons-vue'
import { 
  getBookList, 
  createBook, 
  updateBook, 
  deleteBook,
  getBookById,
  type Book,
  type BookQuery 
} from '@/api/library'

// 数据定义
const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<Book[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref<FormInstance>()
const currentBook = ref<Book>()

// 查询表单
const queryForm = reactive<BookQuery>({
  title: '',
  author: '',
  isbn: '',
  category: undefined,
  status: undefined,
  pageNum: 1,
  pageSize: 20
})

// 表单数据
const formData = reactive<Partial<Book>>({
  isbn: '',
  title: '',
  author: '',
  publisher: '',
  publishDate: '',
  category: '',
  location: '',
  totalCount: 1,
  availableCount: 1,
  price: 0,
  coverUrl: '',
  description: ''
})

// 表单验证规则
const rules: FormRules = {
  isbn: [{ required: true, message: '请输入ISBN', trigger: 'blur' }],
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }],
  publisher: [{ required: true, message: '请输入出版社', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  location: [{ required: true, message: '请输入馆藏位置', trigger: 'blur' }],
  totalCount: [{ required: true, message: '请输入总数量', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

// 查询列表
const handleQuery = async () => {
  loading.value = true
  try {
    const res = await getBookList(queryForm)
    tableData.value = res.list
    total.value = res.total
  } catch (error) {
    console.error('查询失败:', error)
    // 使用模拟数据
    tableData.value = [
      {
        id: 1,
        isbn: '978-7-115-42802-4',
        title: 'JavaScript高级程序设计',
        author: 'Nicholas C.Zakas',
        publisher: '人民邮电出版社',
        publishDate: '2022-01-01',
        category: '科技',
        location: 'A区3楼12架',
        totalCount: 5,
        availableCount: 3,
        price: 129.00,
        coverUrl: '',
        description: 'JavaScript经典教程',
        status: 0,
        createTime: '2024-01-01'
      }
    ]
    total.value = 1
  } finally {
    loading.value = false
  }
}

// 重置查询
const handleReset = () => {
  queryForm.title = ''
  queryForm.author = ''
  queryForm.isbn = ''
  queryForm.category = undefined
  queryForm.status = undefined
  queryForm.pageNum = 1
  handleQuery()
}

// 新增图书
const handleAdd = () => {
  dialogTitle.value = '新增图书'
  dialogVisible.value = true
  Object.keys(formData).forEach(key => {
    (formData as any)[key] = ''
  })
  formData.totalCount = 1
  formData.availableCount = 1
  formData.price = 0
}

// 编辑图书
const handleEdit = (row: Book) => {
  dialogTitle.value = '编辑图书'
  dialogVisible.value = true
  Object.assign(formData, row)
}

// 查看详情
const handleView = async (row: Book) => {
  try {
    const data = await getBookById(row.id)
    currentBook.value = data
    detailVisible.value = true
  } catch (error) {
    currentBook.value = row
    detailVisible.value = true
  }
}

// 删除图书
const handleDelete = (row: Book) => {
  ElMessageBox.confirm(
    `确定要删除图书《${row.title}》吗？`,
    '删除确认',
    {
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteBook(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 提交表单
const handleSubmit = async () => {
  await formRef.value?.validate()
  submitLoading.value = true
  try {
    if (formData.id) {
      await updateBook(formData.id, formData)
      ElMessage.success('更新成功')
    } else {
      await createBook(formData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    handleQuery()
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    submitLoading.value = false
  }
}

// 批量导入
const handleImport = () => {
  ElMessage.info('批量导入功能开发中...')
}

// 导出数据
const handleExport = () => {
  ElMessage.info('数据导出功能开发中...')
}

onMounted(() => {
  handleQuery()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.book-container {
  padding: 20px;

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
    
    .stock-info {
      display: flex;
      align-items: center;
      gap: 4px;
      
      .available {
        color: $success-color;
        font-weight: 600;
      }
      
      .divider {
        color: #999;
      }
      
      .total {
        color: #666;
      }
    }

    .price-tag {
      color: $danger-color;
      font-weight: 600;
    }
  }

  .book-detail {
    padding: 20px;
  }

  .detail-dialog {
    :deep(.el-dialog__body) {
      padding: 30px;
    }
  }
}
</style>

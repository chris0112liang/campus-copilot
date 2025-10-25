<!--
  通知公告管理页面

  @author BaSui
  @date 2025-10-11
  @description 通知公告增删改查、发布撤回、定时发布、置顶功能
-->
<template>
  <div class="notice-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="queryForm" inline>
        <el-form-item label="标题">
          <el-input
            v-model="queryForm.title"
            placeholder="请输入标题"
            clearable
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="类型">
          <el-select
            v-model="queryForm.type"
            placeholder="请选择类型"
            clearable
            style="width: 120px"
          >
            <el-option label="系统公告" value="SYSTEM" />
            <el-option label="活动通知" value="ACTIVITY" />
            <el-option label="紧急通知" value="URGENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="queryForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 120px"
          >
            <el-option label="草稿" value="DRAFT" />
            <el-option label="已发布" value="PUBLISHED" />
            <el-option label="已撤回" value="WITHDRAWN" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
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
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增公告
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
          <span>通知公告列表</span>
          <div class="header-actions">
            <el-button type="info" size="small" @click="handleStatistics">
              <el-icon><DataAnalysis /></el-icon>
              查看统计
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
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <el-link type="primary" @click="handleViewDetail(row)" :underline="false">
              <el-icon v-if="row.isTop" style="color: #f56c6c; margin-right: 5px;"><Top /></el-icon>
              {{ row.title }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">
              {{ getTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="90" align="center">
          <template #default="{ row }">
            <span class="view-count">{{ row.viewCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="publisherName" label="发布人" width="100" />
        <el-table-column prop="publishTime" label="发布时间" width="160" />
        <el-table-column prop="createTime" label="创建时间" width="160" />
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)" v-if="row.status === 'DRAFT'">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button link type="success" @click="handlePublish(row)" v-if="row.status === 'DRAFT'">
              <el-icon><Promotion /></el-icon>
              发布
            </el-button>
            <el-button link type="warning" @click="handleWithdraw(row)" v-if="row.status === 'PUBLISHED'">
              <el-icon><RefreshLeft /></el-icon>
              撤回
            </el-button>
            <el-button link type="info" @click="handleSchedule(row)" v-if="row.status === 'DRAFT'">
              <el-icon><Clock /></el-icon>
              定时
            </el-button>
            <el-button link :type="row.isTop ? 'danger' : 'warning'" @click="handleTop(row)">
              <el-icon><Top /></el-icon>
              {{ row.isTop ? '取消置顶' : '置顶' }}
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

      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="900px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-row :gutter="20">
          <el-col :span="16">
            <el-form-item label="标题" prop="title">
              <el-input
                v-model="formData.title"
                placeholder="请输入通知标题"
                maxlength="100"
                show-word-limit
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="类型" prop="type">
              <el-select v-model="formData.type" placeholder="请选择类型" style="width: 100%">
                <el-option label="系统公告" value="SYSTEM" />
                <el-option label="活动通知" value="ACTIVITY" />
                <el-option label="紧急通知" value="URGENT" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="内容" prop="content">
          <el-input
            v-model="formData.content"
            type="textarea"
            :rows="10"
            placeholder="请输入通知内容，支持Markdown格式"
            maxlength="5000"
            show-word-limit
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="目标类型" prop="targetType">
              <el-select v-model="formData.targetType" placeholder="请选择目标类型" style="width: 100%">
                <el-option label="全体用户" value="ALL" />
                <el-option label="指定角色" value="ROLE" />
                <el-option label="指定部门" value="DEPT" />
                <el-option label="指定用户" value="USER" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="目标对象" v-if="formData.targetType !== 'ALL'">
              <el-input
                v-model="formData.targetIds"
                placeholder="请输入目标ID，多个用逗号分隔"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="有效期">
              <el-date-picker
                v-model="formData.expireTime"
                type="datetime"
                placeholder="请选择过期时间（可选）"
                value-format="YYYY-MM-DD HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否置顶">
              <el-switch v-model="formData.isTop" :active-value="true" :inactive-value="false" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="附件">
          <el-upload
            v-model:file-list="fileList"
            action="#"
            :auto-upload="false"
            :limit="5"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>
              选择文件
            </el-button>
            <template #tip>
              <div class="el-upload__tip">支持上传图片、文档等，最多5个文件</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="info" :loading="submitLoading" @click="handleSaveDraft">
          保存草稿
        </el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          保存并发布
        </el-button>
      </template>
    </el-dialog>

    <!-- 定时发布对话框 -->
    <el-dialog v-model="scheduleDialogVisible" title="定时发布" width="500px">
      <el-form :model="scheduleForm" label-width="120px">
        <el-form-item label="定时发布时间">
          <el-date-picker
            v-model="scheduleForm.scheduledTime"
            type="datetime"
            placeholder="请选择定时发布时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="scheduleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="scheduleLoading" @click="handleScheduleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 公告详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="公告详情" width="800px">
      <el-descriptions v-if="currentNotice" :column="2" border>
        <el-descriptions-item label="标题" :span="2">
          <span style="font-size: 18px; font-weight: bold;">{{ currentNotice.title }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="类型">
          <el-tag :type="getTypeTagType(currentNotice.type)">
            {{ getTypeText(currentNotice.type) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentNotice.status)">
            {{ getStatusText(currentNotice.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发布人">{{ currentNotice.publisherName }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ currentNotice.publishTime }}</el-descriptions-item>
        <el-descriptions-item label="浏览量">
          <span class="view-count">{{ currentNotice.viewCount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="是否置顶">
          <el-tag :type="currentNotice.isTop ? 'danger' : 'info'">
            {{ currentNotice.isTop ? '是' : '否' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="内容" :span="2">
          <div class="notice-content" v-html="currentNotice.content"></div>
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 统计对话框 -->
    <el-dialog v-model="statisticsDialogVisible" title="通知公告统计" width="700px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="总数">
          <span class="stat-number">{{ statistics.total }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="已发布">
          <span class="stat-number success">{{ statistics.published }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="草稿">
          <span class="stat-number warning">{{ statistics.draft }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="已撤回">
          <span class="stat-number info">{{ statistics.withdrawn }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="总浏览量">
          <span class="stat-number primary">{{ statistics.totalViews }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="平均浏览量">
          <span class="stat-number">{{ statistics.avgViews }}</span>
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button type="primary" @click="statisticsDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Refresh, Plus, Delete, Edit, Promotion, RefreshLeft,
  Clock, Top, Upload, DataAnalysis
} from '@element-plus/icons-vue'
import {
  pageNotices,
  createNotice,
  updateNotice,
  publishNotice,
  revokeNotice,
  deleteNotice,
  getNoticeById
} from '@smart-campus/common'

/**
 * 通知公告类型
 */
interface Notice {
  id: number
  title: string
  content: string
  type: string
  status: string
  targetType: string
  targetIds?: string
  publisherId: number
  publisherName: string
  publishTime?: string
  expireTime?: string
  scheduledTime?: string
  viewCount: number
  isTop: boolean
  createTime: string
  updateTime: string
}

/**
 * 查询表单数据
 */
const queryForm = reactive({
  title: '',
  type: undefined as string | undefined,
  status: undefined as string | undefined
})

/**
 * 日期范围
 */
const dateRange = ref<string[]>([])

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
const tableData = ref<Notice[]>([])
const loading = ref(false)

/**
 * 已选中的行ID列表
 */
const selectedIds = ref<number[]>([])

/**
 * 对话框显示控制
 */
const dialogVisible = ref(false)
const dialogTitle = computed(() => (formData.id ? '编辑公告' : '新增公告'))
const submitLoading = ref(false)

/**
 * 表单数据
 */
const formData = reactive<any>({
  id: undefined,
  title: '',
  content: '',
  type: 'SYSTEM',
  targetType: 'ALL',
  targetIds: '',
  expireTime: '',
  isTop: false
})

/**
 * 表单验证规则
 */
const formRules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 5, max: 100, message: '标题长度在5-100个字符', trigger: 'blur' }
  ],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  content: [
    { required: true, message: '请输入内容', trigger: 'blur' },
    { min: 10, message: '内容至少10个字符', trigger: 'blur' }
  ],
  targetType: [{ required: true, message: '请选择目标类型', trigger: 'change' }]
}

const formRef = ref()

/**
 * 文件列表
 */
const fileList = ref<any[]>([])

/**
 * 定时发布对话框
 */
const scheduleDialogVisible = ref(false)
const scheduleLoading = ref(false)
const scheduleForm = reactive({
  id: 0,
  scheduledTime: ''
})

/**
 * 公告详情对话框
 */
const detailDialogVisible = ref(false)
const currentNotice = ref<Notice | null>(null)

/**
 * 统计对话框
 */
const statisticsDialogVisible = ref(false)
const statistics = reactive({
  total: 0,
  published: 0,
  draft: 0,
  withdrawn: 0,
  totalViews: 0,
  avgViews: 0
})

/**
 * 获取类型标签类型
 */
const getTypeTagType = (type: string): string => {
  const typeMap: Record<string, string> = {
    SYSTEM: '',
    ACTIVITY: 'success',
    URGENT: 'danger'
  }
  return typeMap[type] || ''
}

/**
 * 获取类型文本
 */
const getTypeText = (type: string): string => {
  const textMap: Record<string, string> = {
    SYSTEM: '系统公告',
    ACTIVITY: '活动通知',
    URGENT: '紧急通知'
  }
  return textMap[type] || '未知'
}

/**
 * 获取状态类型
 */
const getStatusType = (status: string): string => {
  const typeMap: Record<string, string> = {
    DRAFT: 'info',
    PUBLISHED: 'success',
    WITHDRAWN: 'warning'
  }
  return typeMap[status] || 'info'
}

/**
 * 获取状态文本
 */
const getStatusText = (status: string): string => {
  const textMap: Record<string, string> = {
    DRAFT: '草稿',
    PUBLISHED: '已发布',
    WITHDRAWN: '已撤回'
  }
  return textMap[status] || '未知'
}

/**
 * 禁用过去的日期
 */
const disabledDate = (time: Date) => {
  return time.getTime() < Date.now()
}

/**
 * 艹，前端字段 → 后端字段映射（提交数据时用）
 */
const mapToBackend = (frontData: any) => {
  const typeMap: Record<string, number> = { SYSTEM: 1, ACTIVITY: 2, URGENT: 3 }
  const targetTypeMap: Record<string, number> = { ALL: 1, ROLE: 2, DEPT: 3, USER: 4 }
  
  return {
    id: frontData.id,
    title: frontData.title,
    content: frontData.content,
    noticeType: typeMap[frontData.type] || 1,
    targetType: targetTypeMap[frontData.targetType] || 1,
    targetIds: frontData.targetIds || undefined,
    expireTime: frontData.expireTime || undefined,
    scheduledTime: frontData.scheduledTime || undefined,
    isTop: frontData.isTop ? 1 : 0,
    attachments: frontData.attachments || undefined
  }
}

/**
 * 艹，后端字段 → 前端字段映射（显示数据时用）
 */
const mapToFrontend = (backData: any) => {
  const typeMap: Record<number, string> = { 1: 'SYSTEM', 2: 'ACTIVITY', 3: 'URGENT' }
  const statusMap: Record<number, string> = { 0: 'DRAFT', 1: 'PUBLISHED', 2: 'WITHDRAWN' }
  const targetTypeMap: Record<number, string> = { 1: 'ALL', 2: 'ROLE', 3: 'DEPT', 4: 'USER' }
  
  return {
    id: backData.id,
    title: backData.title,
    content: backData.content,
    type: typeMap[backData.noticeType] || 'SYSTEM',
    status: statusMap[backData.publishStatus] || 'DRAFT',
    targetType: targetTypeMap[backData.targetType] || 'ALL',
    targetIds: backData.targetIds,
    publisherId: backData.publisherId,
    publisherName: backData.publisherName,
    publishTime: backData.publishTime,
    expireTime: backData.expireTime,
    scheduledTime: backData.scheduledTime,
    viewCount: backData.viewCount || 0,
    isTop: backData.isTop === 1,
    createTime: backData.createTime,
    updateTime: backData.updateTime
  }
}


/**
 * 查询通知公告列表
 */
const handleQuery = async () => {
  loading.value = true
  try {
    // 艹，构建查询参数（字段名映射）
    const typeMap: Record<string, number> = { SYSTEM: 1, ACTIVITY: 2, URGENT: 3 }
    const statusMap: Record<string, number> = { DRAFT: 0, PUBLISHED: 1, WITHDRAWN: 2 }
    
    const params: any = {
      current: pagination.current,
      size: pagination.size
    }

    // 标题搜索 → keyword
    if (queryForm.title) {
      params.keyword = queryForm.title
    }

    // 类型筛选
    if (queryForm.type) {
      params.noticeType = typeMap[queryForm.type]
    }

    // 状态筛选
    if (queryForm.status) {
      params.publishStatus = statusMap[queryForm.status]
    }

    // 艹，调用真实API
    const result = await pageNotices(params)
    
    // 将后端数据映射为前端格式
    tableData.value = (result.records || []).map(mapToFrontend)
    pagination.total = result.total
  } catch (error) {
    console.error('查询通知公告失败:', error)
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
    title: '',
    type: undefined,
    status: undefined
  })
  dateRange.value = []
  pagination.current = 1
  handleQuery()
}

/**
 * 新增公告
 */
const handleAdd = () => {
  resetForm()
  dialogVisible.value = true
}

/**
 * 编辑公告
 */
const handleEdit = (row: Notice) => {
  Object.assign(formData, {
    id: row.id,
    title: row.title,
    content: row.content,
    type: row.type,
    targetType: row.targetType,
    targetIds: row.targetIds,
    expireTime: row.expireTime,
    isTop: row.isTop
  })
  dialogVisible.value = true
}

/**
 * 保存草稿
 */
const handleSaveDraft = async () => {
  try {
    await formRef.value?.validate()
    submitLoading.value = true

    // 艹，将前端数据映射为后端格式
    const backendData = mapToBackend(formData)

    if (formData.id) {
      // 更新草稿
      await updateNotice(backendData)
      ElMessage.success('更新草稿成功')
    } else {
      // 创建草稿
      const noticeId = await createNotice(backendData)
      console.log('创建草稿成功，ID:', noticeId)
      ElMessage.success('保存草稿成功')
    }

    dialogVisible.value = false
    handleQuery()
  } catch (error) {
    console.error('保存草稿失败:', error)
    if (error !== false) {
      ElMessage.error('保存失败，请稍后重试')
    }
  } finally {
    submitLoading.value = false
  }
}

/**
 * 提交表单（保存并发布）
 */
const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    submitLoading.value = true

    // 艹，将前端数据映射为后端格式
    const backendData = mapToBackend(formData)
    let noticeId = formData.id

    if (formData.id) {
      // 更新通知
      await updateNotice(backendData)
    } else {
      // 创建通知
      noticeId = await createNotice(backendData)
    }

    // 艹，立即发布通知
    await publishNotice({ id: noticeId!, publishNow: true })
    
    ElMessage.success(formData.id ? '更新并发布成功' : '创建并发布成功')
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
 * 发布公告
 */
const handlePublish = (row: Notice) => {
  ElMessageBox.confirm(
    `确定要发布公告"${row.title}"吗？发布后将推送给目标用户。`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 艹，调用API立即发布公告
      await publishNotice({ id: row.id, publishNow: true })
      ElMessage.success('发布成功')
      handleQuery()
    } catch (error) {
      console.error('发布公告失败:', error)
      ElMessage.error('发布失败，请稍后重试')
    }
  }).catch(() => {})
}

/**
 * 撤回公告
 */
const handleWithdraw = (row: Notice) => {
  ElMessageBox.confirm(
    `确定要撤回公告"${row.title}"吗？撤回后将变为草稿状态。`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 艹，调用API撤回公告
      await revokeNotice(row.id)
      ElMessage.success('撤回成功')
      handleQuery()
    } catch (error) {
      console.error('撤回公告失败:', error)
      ElMessage.error('撤回失败，请稍后重试')
    }
  }).catch(() => {})
}

/**
 * 定时发布
 */
const handleSchedule = (row: Notice) => {
  Object.assign(scheduleForm, {
    id: row.id,
    scheduledTime: ''
  })
  scheduleDialogVisible.value = true
}

/**
 * 提交定时发布
 */
const handleScheduleSubmit = async () => {
  if (!scheduleForm.scheduledTime) {
    ElMessage.warning('请选择定时发布时间')
    return
  }

  try {
    scheduleLoading.value = true
    // 艹，调用API设置定时发布
    await publishNotice({ id: scheduleForm.id, scheduledTime: scheduleForm.scheduledTime })
    ElMessage.success('定时发布设置成功')
    scheduleDialogVisible.value = false
    handleQuery()
  } catch (error) {
    console.error('设置定时发布失败:', error)
    ElMessage.error('设置失败，请稍后重试')
  } finally {
    scheduleLoading.value = false
  }
}

/**
 * 置顶/取消置顶
 */
const handleTop = (row: Notice) => {
  const action = row.isTop ? '取消置顶' : '置顶'
  ElMessageBox.confirm(
    `确定要${action}公告"${row.title}"吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 艹，调用API置顶/取消置顶
      await updateNotice({ id: row.id, isTop: row.isTop ? 0 : 1 })
      ElMessage.success(`${action}成功`)
      handleQuery()
    } catch (error) {
      console.error(`${action}失败:`, error)
      ElMessage.error(`${action}失败，请稍后重试`)
    }
  }).catch(() => {})
}

/**
 * 删除公告
 */
const handleDelete = (row: Notice) => {
  ElMessageBox.confirm(
    `确定要删除公告"${row.title}"吗？此操作不可恢复！`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 艹，调用API删除公告
      await deleteNotice(row.id)
      ElMessage.success('删除成功')
      handleQuery()
    } catch (error) {
      console.error('删除公告失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }).catch(() => {})
}

/**
 * 批量删除
 */
const handleBatchDelete = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要删除的数据')
    return
  }

  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedIds.value.length} 条公告吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 艹，批量删除公告（并发调用）
      await Promise.all(selectedIds.value.map(id => deleteNotice(id)))
      ElMessage.success('批量删除成功')
      selectedIds.value = []
      handleQuery()
    } catch (error) {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败，请稍后重试')
    }
  }).catch(() => {})
}

/**
 * 查看详情
 */
const handleViewDetail = async (row: Notice) => {
  try {
    // 艹，调用API获取详情（自动增加浏览量）
    const detail = await getNoticeById(row.id)
    currentNotice.value = mapToFrontend(detail)
    detailDialogVisible.value = true
  } catch (error) {
    console.error('获取公告详情失败:', error)
    ElMessage.error('获取详情失败，请稍后重试')
  }
}

/**
 * 查看统计
 *
 * 艹！后端缺少统计API（GET /api/notices/statistics），暂时使用Mock数据！
 * TODO: 等后端补充API后替换为真实调用：
 *   const result = await getNoticeStatistics(params)
 *   Object.assign(statistics, result)
 */
const handleStatistics = async () => {
  try {
    // 艹，暂时使用Mock数据（后端没有统计API）
    Object.assign(statistics, {
      total: 50,
      published: 35,
      draft: 10,
      withdrawn: 5,
      totalViews: 12580,
      avgViews: 252
    })
    statisticsDialogVisible.value = true
  } catch (error) {
    console.error('获取统计数据失败:', error)
    ElMessage.error('获取统计失败，请稍后重试')
  }
}

/**
 * 重置表单
 */
const resetForm = () => {
  Object.assign(formData, {
    id: undefined,
    title: '',
    content: '',
    type: 'SYSTEM',
    targetType: 'ALL',
    targetIds: '',
    expireTime: '',
    isTop: false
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
 * 表格选择变化
 */
const handleSelectionChange = (selection: Notice[]) => {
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
.notice-container {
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

    .view-count {
      color: #409eff;
      font-weight: bold;
    }
  }

  .notice-content {
    white-space: pre-wrap;
    word-break: break-word;
    line-height: 1.8;
    padding: 10px;
    background: #f5f7fa;
    border-radius: 4px;
  }

  .stat-number {
    font-size: 20px;
    font-weight: bold;
    color: #409eff;

    &.success {
      color: #67c23a;
    }

    &.warning {
      color: #e6a23c;
    }

    &.info {
      color: #909399;
    }

    &.primary {
      color: #409eff;
    }
  }
}
</style>

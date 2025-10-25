<!--
  站内消息管理页面

  @author BaSui
  @date 2025-10-11
  @description 站内消息查询、已读标记、批量操作功能
-->
<template>
  <div class="message-container">
    <!-- 消息类型标签页 -->
    <el-card class="tabs-card">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部消息" name="all">
          <template #label>
            <span class="tab-label">
              全部消息
              <el-badge :value="messageCounts.all" :max="99" v-if="messageCounts.all > 0" />
            </span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="未读消息" name="unread">
          <template #label>
            <span class="tab-label">
              未读消息
              <el-badge :value="messageCounts.unread" :max="99" type="danger" v-if="messageCounts.unread > 0" />
            </span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="已读消息" name="read">
          <template #label>
            <span class="tab-label">
              已读消息
              <el-badge :value="messageCounts.read" :max="99" type="info" v-if="messageCounts.read > 0" />
            </span>
          </template>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="queryForm" inline>
        <el-form-item label="关键词">
          <el-input
            v-model="queryForm.keyword"
            placeholder="搜索标题或内容"
            clearable
            style="width: 200px"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="消息类型">
          <el-select
            v-model="queryForm.messageType"
            placeholder="请选择类型"
            clearable
            style="width: 150px"
          >
            <el-option label="系统消息" value="SYSTEM" />
            <el-option label="通知公告" value="NOTICE" />
            <el-option label="审批消息" value="APPROVAL" />
            <el-option label="提醒消息" value="REMINDER" />
          </el-select>
        </el-form-item>
        <el-form-item label="接收时间">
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
          <el-button
            type="success"
            :disabled="selectedIds.length === 0"
            @click="handleBatchRead"
          >
            <el-icon><Check /></el-icon>
            批量已读
          </el-button>
          <el-button
            type="danger"
            :disabled="selectedIds.length === 0"
            @click="handleBatchDelete"
          >
            <el-icon><Delete /></el-icon>
            批量删除
          </el-button>
          <el-button type="warning" @click="handleReadAll">
            <el-icon><Select /></el-icon>
            全部已读
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 消息列表 -->
    <el-card class="message-list-card">
      <template #header>
        <div class="card-header">
          <span>消息列表</span>
          <div class="header-info">
            <span style="color: #909399; font-size: 14px;">
              未读消息：<span style="color: #f56c6c; font-weight: bold;">{{ messageCounts.unread }}</span> 条
            </span>
          </div>
        </div>
      </template>

      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        @selection-change="handleSelectionChange"
        @row-click="handleRowClick"
        :row-class-name="tableRowClassName"
      >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="title" label="标题" min-width="250">
          <template #default="{ row }">
            <div class="message-title">
              <el-tag :type="getMessageTypeTagType(row.messageType)" size="small" style="margin-right: 8px;">
                {{ getMessageTypeText(row.messageType) }}
              </el-tag>
              <span :class="{ 'unread-text': !row.isRead }">
                {{ row.title }}
              </span>
              <el-badge is-dot v-if="!row.isRead" style="margin-left: 8px;" />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容摘要" min-width="300" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.content.substring(0, 50) }}{{ row.content.length > 50 ? '...' : '' }}
          </template>
        </el-table-column>
        <el-table-column prop="senderName" label="发送人" width="100" />
        <el-table-column prop="sendTime" label="发送时间" width="160" />
        <el-table-column prop="readTime" label="读取时间" width="160">
          <template #default="{ row }">
            {{ row.readTime || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click.stop="handleViewDetail(row)">
              <el-icon><View /></el-icon>
              查看
            </el-button>
            <el-button
              link
              type="success"
              @click.stop="handleMarkRead(row)"
              v-if="!row.isRead"
            >
              <el-icon><Check /></el-icon>
              标为已读
            </el-button>
            <el-button link type="danger" @click.stop="handleDelete(row)">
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

    <!-- 消息详情抽屉 -->
    <el-drawer
      v-model="detailDrawerVisible"
      :title="currentMessage?.title"
      direction="rtl"
      size="600px"
      @close="handleDrawerClose"
    >
      <div v-if="currentMessage" class="message-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="消息类型">
            <el-tag :type="getMessageTypeTagType(currentMessage.messageType)">
              {{ getMessageTypeText(currentMessage.messageType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="发送人">
            {{ currentMessage.senderName }}
          </el-descriptions-item>
          <el-descriptions-item label="发送时间">
            {{ currentMessage.sendTime }}
          </el-descriptions-item>
          <el-descriptions-item label="阅读状态">
            <el-tag :type="currentMessage.isRead ? 'success' : 'danger'">
              {{ currentMessage.isRead ? '已读' : '未读' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="读取时间" v-if="currentMessage.isRead">
            {{ currentMessage.readTime }}
          </el-descriptions-item>
        </el-descriptions>

        <el-divider>消息内容</el-divider>

        <div class="message-content" v-html="currentMessage.content"></div>

        <div class="message-actions">
          <el-button
            type="success"
            @click="handleMarkRead(currentMessage)"
            v-if="!currentMessage.isRead"
          >
            <el-icon><Check /></el-icon>
            标为已读
          </el-button>
          <el-button type="danger" @click="handleDelete(currentMessage)">
            <el-icon><Delete /></el-icon>
            删除消息
          </el-button>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Check, Delete, View, Select } from '@element-plus/icons-vue'
import {
  pageMessages,
  getMessageById,
  getUnreadCount,
  markMessageAsRead,
  batchMarkMessagesAsRead,
  markAllMessagesAsRead,
  deleteMessage,
  batchDeleteMessages
} from '@smart-campus/common'

/**
 * 消息类型
 */
interface Message {
  id: number
  title: string
  content: string
  messageType: string
  senderId: number
  senderName: string
  sendTime: string
  isRead: boolean
  readTime?: string
}

/**
 * 当前激活的标签页
 */
const activeTab = ref('all')

/**
 * 消息数量统计
 */
const messageCounts = reactive({
  all: 0,
  unread: 0,
  read: 0
})

/**
 * 查询表单数据
 */
const queryForm = reactive({
  keyword: '',
  messageType: undefined as string | undefined,
  isRead: undefined as boolean | undefined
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
const tableData = ref<Message[]>([])
const loading = ref(false)

/**
 * 已选中的行ID列表
 */
const selectedIds = ref<number[]>([])

/**
 * 消息详情抽屉
 */
const detailDrawerVisible = ref(false)
const currentMessage = ref<Message | null>(null)

/**
 * 艹，后端字段 → 前端字段映射（显示数据时用）
 */
const mapToFrontend = (backData: any) => {
  return {
    ...backData,
    isRead: backData.isRead === 1, // number → boolean
    messageType: backData.messageType || 'SYSTEM', // 默认系统消息
    sendTime: backData.createTime // 使用createTime作为sendTime
  }
}

/**
 * 获取消息类型标签类型
 */
const getMessageTypeTagType = (type: string): string => {
  const typeMap: Record<string, string> = {
    SYSTEM: '',
    NOTICE: 'success',
    APPROVAL: 'warning',
    REMINDER: 'info'
  }
  return typeMap[type] || ''
}

/**
 * 获取消息类型文本
 */
const getMessageTypeText = (type: string): string => {
  const textMap: Record<string, string> = {
    SYSTEM: '系统消息',
    NOTICE: '通知公告',
    APPROVAL: '审批消息',
    REMINDER: '提醒消息'
  }
  return textMap[type] || '未知'
}

/**
 * 表格行样式
 */
const tableRowClassName = ({ row }: { row: Message }): string => {
  return row.isRead ? '' : 'unread-row'
}

/**
 * 标签页切换
 */
const handleTabChange = (tabName: string) => {
  if (tabName === 'all') {
    queryForm.isRead = undefined
  } else if (tabName === 'unread') {
    queryForm.isRead = false
  } else if (tabName === 'read') {
    queryForm.isRead = true
  }
  pagination.current = 1
  handleQuery()
}

/**
 * 查询消息列表
 */
const handleQuery = async () => {
  loading.value = true
  try {
    // 艹，构建查询参数
    const params: any = {
      current: pagination.current,
      size: pagination.size
    }

    // 已读/未读筛选
    if (queryForm.isRead !== undefined) {
      params.isRead = queryForm.isRead ? 1 : 0
    }

    // 调用真实API
    const result = await pageMessages(params)
    
    // 将后端数据映射为前端格式
    tableData.value = (result.records || []).map(mapToFrontend)
    pagination.total = result.total

    // 艹，获取未读数量
    const unreadCount = await getUnreadCount()
    messageCounts.unread = unreadCount
    messageCounts.read = pagination.total - unreadCount
    messageCounts.all = pagination.total
  } catch (error) {
    console.error('查询消息列表失败:', error)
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
    keyword: '',
    messageType: undefined,
    isRead: undefined
  })
  dateRange.value = []
  pagination.current = 1
  activeTab.value = 'all'
  handleQuery()
}

/**
 * 表格行点击
 */
const handleRowClick = (row: Message) => {
  handleViewDetail(row)
}

/**
 * 查看详情
 */
const handleViewDetail = async (row: Message) => {
  try {
    // 艹，调用API获取详情
    const detail = await getMessageById(row.id)
    currentMessage.value = mapToFrontend(detail)

    // 如果是未读消息，自动标记为已读
    if (!row.isRead) {
      await markAsRead(row.id)
      row.isRead = true
      row.readTime = new Date().toISOString()
      messageCounts.unread--
      messageCounts.read++
    }

    detailDrawerVisible.value = true
  } catch (error) {
    console.error('获取消息详情失败:', error)
    ElMessage.error('获取详情失败，请稍后重试')
  }
}

/**
 * 标记为已读（内部方法）
 */
const markAsRead = async (messageId: number) => {
  // 艹，调用API标记已读
  await markMessageAsRead(messageId)
}

/**
 * 标为已读
 */
const handleMarkRead = async (row: Message) => {
  if (row.isRead) return

  try {
    await markAsRead(row.id)
    row.isRead = true
    row.readTime = new Date().toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    })
    messageCounts.unread--
    messageCounts.read++
    ElMessage.success('已标记为已读')
  } catch (error) {
    console.error('标记已读失败:', error)
    ElMessage.error('标记失败，请稍后重试')
  }
}

/**
 * 批量已读
 */
const handleBatchRead = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要标记的消息')
    return
  }

  ElMessageBox.confirm(
    `确定要将选中的 ${selectedIds.value.length} 条消息标为已读吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(async () => {
    try {
      // 艹，调用API批量已读
      await batchMarkMessagesAsRead(selectedIds.value)
      ElMessage.success('批量标记成功')
      selectedIds.value = []
      handleQuery()
    } catch (error) {
      console.error('批量标记失败:', error)
      ElMessage.error('批量标记失败，请稍后重试')
    }
  }).catch(() => {})
}

/**
 * 全部已读
 */
const handleReadAll = () => {
  if (messageCounts.unread === 0) {
    ElMessage.info('暂无未读消息')
    return
  }

  ElMessageBox.confirm(
    `确定要将所有 ${messageCounts.unread} 条未读消息标为已读吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(async () => {
    try {
      // 艹，调用API全部已读
      await markAllMessagesAsRead()
      ElMessage.success('全部标记为已读')
      handleQuery()
    } catch (error) {
      console.error('全部已读失败:', error)
      ElMessage.error('操作失败，请稍后重试')
    }
  }).catch(() => {})
}

/**
 * 删除消息
 */
const handleDelete = (row: Message) => {
  ElMessageBox.confirm(
    `确定要删除消息"${row.title}"吗？此操作不可恢复！`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 艹，调用API删除消息
      await deleteMessage(row.id)
      ElMessage.success('删除成功')
      if (detailDrawerVisible.value) {
        detailDrawerVisible.value = false
      }
      handleQuery()
    } catch (error) {
      console.error('删除消息失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }).catch(() => {})
}

/**
 * 批量删除
 */
const handleBatchDelete = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要删除的消息')
    return
  }

  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedIds.value.length} 条消息吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 艹，调用API批量删除
      await batchDeleteMessages(selectedIds.value)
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
 * 抽屉关闭
 */
const handleDrawerClose = () => {
  currentMessage.value = null
}

/**
 * 表格选择变化
 */
const handleSelectionChange = (selection: Message[]) => {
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
.message-container {
  .tabs-card {
    margin-bottom: 20px;

    .tab-label {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }

  .search-card {
    margin-bottom: 20px;
  }

  .message-list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .header-info {
        display: flex;
        gap: 20px;
      }
    }

    .el-pagination {
      margin-top: 20px;
      justify-content: flex-end;
    }

    .message-title {
      display: flex;
      align-items: center;

      .unread-text {
        font-weight: bold;
        color: #303133;
      }
    }

    :deep(.unread-row) {
      background-color: #ecf5ff;
    }
  }

  .message-detail {
    .message-content {
      white-space: pre-wrap;
      word-break: break-word;
      line-height: 1.8;
      padding: 20px;
      background: #f5f7fa;
      border-radius: 4px;
      margin: 20px 0;
    }

    .message-actions {
      display: flex;
      gap: 10px;
      justify-content: center;
      margin-top: 20px;
    }
  }
}
</style>

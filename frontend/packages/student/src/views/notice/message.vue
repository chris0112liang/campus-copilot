<template>
  <div class="message-container">
    <!-- 顶部统计 -->
    <div class="statistics-header">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="全部消息" :value="statistics.total">
              <template #prefix>
                <el-icon color="#409EFF"><Message /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="未读消息" :value="statistics.unread">
              <template #prefix>
                <el-icon color="#E6A23C"><MessageBox /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="系统消息" :value="statistics.system">
              <template #prefix>
                <el-icon color="#67C23A"><Setting /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="今日新消息" :value="statistics.today">
              <template #prefix>
                <el-icon color="#F56C6C"><Calendar /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 主体内容 -->
    <el-row :gutter="20">
      <!-- 左侧消息类型列表 -->
      <el-col :xs="24" :sm="6">
        <el-card class="category-card">
          <template #header>
            <span>消息分类</span>
          </template>
          <el-menu
            :default-active="activeCategory"
            @select="handleCategorySelect"
          >
            <el-menu-item index="all">
              <el-icon><Grid /></el-icon>
              <span>全部消息</span>
              <el-badge :value="categoryStats.all" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="system">
              <el-icon><Setting /></el-icon>
              <span>系统消息</span>
              <el-badge :value="categoryStats.system" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="notification">
              <el-icon><Bell /></el-icon>
              <span>通知消息</span>
              <el-badge :value="categoryStats.notification" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="task">
              <el-icon><DocumentChecked /></el-icon>
              <span>任务提醒</span>
              <el-badge :value="categoryStats.task" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="interactive">
              <el-icon><ChatLineSquare /></el-icon>
              <span>互动消息</span>
              <el-badge :value="categoryStats.interactive" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="private">
              <el-icon><User /></el-icon>
              <span>私信</span>
              <el-badge :value="categoryStats.private" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="starred">
              <el-icon><Star /></el-icon>
              <span>标记消息</span>
              <el-badge :value="categoryStats.starred" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="trash">
              <el-icon><Delete /></el-icon>
              <span>回收站</span>
              <el-badge :value="categoryStats.trash" class="menu-badge" />
            </el-menu-item>
          </el-menu>

          <!-- 快捷筛选 -->
          <div class="quick-filter">
            <h4>快捷筛选</h4>
            <el-space wrap>
              <el-tag
                v-for="tag in quickTags"
                :key="tag.value"
                :type="selectedTag === tag.value ? 'primary' : 'info'"
                effect="plain"
                @click="handleTagClick(tag)"
                style="cursor: pointer"
              >
                {{ tag.label }}
              </el-tag>
            </el-space>
          </div>
        </el-card>
      </el-col>

      <!-- 中间消息列表 -->
      <el-col :xs="24" :sm="10">
        <el-card class="message-list-card">
          <!-- 搜索和操作栏 -->
          <div class="message-header">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索消息内容..."
              clearable
              @keyup.enter="handleSearch"
              style="width: 300px"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>

            <div class="batch-actions">
              <el-checkbox
                v-model="selectAll"
                :indeterminate="isIndeterminate"
                @change="handleSelectAll"
              >
                全选
              </el-checkbox>

              <el-button-group v-show="selectedMessages.length > 0">
                <el-button size="small" @click="batchMarkAsRead">
                  <el-icon><Check /></el-icon>标记已读
                </el-button>
                <el-button size="small" @click="batchDelete">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </el-button-group>

              <el-dropdown trigger="click" style="margin-left: 10px">
                <el-button size="small" text>
                  {{ getSortText() }}
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="sortBy = 'time'">时间排序</el-dropdown-item>
                    <el-dropdown-item @click="sortBy = 'unread'">未读优先</el-dropdown-item>
                    <el-dropdown-item @click="sortBy = 'starred'">标记优先</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>

          <!-- 消息列表 -->
          <div v-loading="loading" class="message-list">
            <div v-if="messageList.length > 0">
              <div
                v-for="message in messageList"
                :key="message.id"
                class="message-item"
                :class="{
                  'is-unread': !message.isRead,
                  'is-selected': selectedMessages.includes(message.id),
                  'is-active': currentMessage?.id === message.id
                }"
                @click="showMessageDetail(message)"
              >
                <div class="message-checkbox">
                  <el-checkbox
                    v-model="selectedMessages"
                    :label="message.id"
                    @click.stop
                  />
                </div>

                <div class="message-content">
                  <div class="message-header-info">
                    <div class="message-sender">
                      <el-avatar :size="32" :src="message.avatar">
                        {{ message.senderName.slice(0, 1) }}
                      </el-avatar>
                      <span class="sender-name">{{ message.senderName }}</span>
                      <el-tag v-if="message.isStarred" type="warning" size="small">
                        <el-icon><Star /></el-icon>
                      </el-tag>
                    </div>
                    <div class="message-time">
                      {{ formatTime(message.sendTime) }}
                    </div>
                  </div>

                  <div class="message-title">
                    <el-badge v-if="!message.isRead" is-dot>
                      <span>{{ message.title }}</span>
                    </el-badge>
                    <span v-else>{{ message.title }}</span>
                  </div>

                  <div class="message-summary">
                    {{ message.summary }}
                  </div>

                  <div class="message-footer">
                    <el-tag
                      :type="getTypeTagType(message.type)"
                      size="small"
                      effect="plain"
                    >
                      {{ getTypeText(message.type) }}
                    </el-tag>
                    <span v-if="message.hasAttachment" class="attachment-indicator">
                      <el-icon><Paperclip /></el-icon>附件
                    </span>
                  </div>
                </div>
              </div>

              <!-- 分页 -->
              <div class="pagination-container">
                <el-pagination
                  v-model:current-page="currentPage"
                  v-model:page-size="pageSize"
                  :total="total"
                  :page-sizes="[10, 20, 50]"
                  layout="total, sizes, prev, pager, next, jumper"
                  small
                  @size-change="handleSizeChange"
                  @current-change="handlePageChange"
                />
              </div>
            </div>

            <el-empty v-else description="暂无消息" />
          </div>
        </el-card>
      </el-col>

      <!-- 右侧消息详情 -->
      <el-col :xs="24" :sm="8">
        <el-card v-if="currentMessage" class="message-detail-card">
          <template #header>
            <div class="detail-header">
              <span>消息详情</span>
              <div class="detail-actions">
                <el-button
                  text
                  :icon="currentMessage.isStarred ? StarFilled : Star"
                  @click="toggleStar(currentMessage)"
                />
                <el-button
                  text
                  :icon="Delete"
                  @click="deleteMessage(currentMessage)"
                />
              </div>
            </div>
          </template>

          <div class="detail-content">
            <!-- 发送者信息 -->
            <div class="sender-info">
              <el-avatar :size="48" :src="currentMessage.avatar">
                {{ currentMessage.senderName.slice(0, 1) }}
              </el-avatar>
              <div class="sender-detail">
                <div class="sender-name">{{ currentMessage.senderName }}</div>
                <div class="send-time">{{ currentMessage.sendTime }}</div>
              </div>
            </div>

            <!-- 消息标题 -->
            <h3 class="detail-title">{{ currentMessage.title }}</h3>

            <!-- 消息内容 -->
            <div class="detail-body" v-html="currentMessage.content"></div>

            <!-- 附件列表 -->
            <div v-if="currentMessage.attachments && currentMessage.attachments.length > 0" class="detail-attachments">
              <h4>附件</h4>
              <div class="attachment-list">
                <div
                  v-for="file in currentMessage.attachments"
                  :key="file.id"
                  class="attachment-item"
                >
                  <el-icon><Document /></el-icon>
                  <span>{{ file.name }}</span>
                  <el-button text type="primary" @click="downloadAttachment(file)">
                    下载
                  </el-button>
                </div>
              </div>
            </div>

            <!-- 相关操作 -->
            <div class="detail-operations">
              <el-button v-if="currentMessage.canReply" type="primary" @click="showReplyDialog">
                <el-icon><EditPen /></el-icon>回复
              </el-button>
              <el-button @click="forwardMessage">
                <el-icon><Share /></el-icon>转发
              </el-button>
              <el-button v-if="!currentMessage.isRead" @click="markAsRead(currentMessage)">
                标记已读
              </el-button>
            </div>

            <!-- 回复历史 -->
            <div v-if="currentMessage.replies && currentMessage.replies.length > 0" class="reply-history">
              <h4>回复记录</h4>
              <el-timeline>
                <el-timeline-item
                  v-for="reply in currentMessage.replies"
                  :key="reply.id"
                  :timestamp="reply.time"
                  placement="top"
                >
                  <div class="reply-item">
                    <div class="reply-sender">{{ reply.sender }}</div>
                    <div class="reply-content">{{ reply.content }}</div>
                  </div>
                </el-timeline-item>
              </el-timeline>
            </div>
          </div>
        </el-card>

        <el-card v-else class="empty-detail">
          <el-empty description="请选择一条消息查看详情" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 回复对话框 -->
    <el-dialog
      v-model="replyDialogVisible"
      title="回复消息"
      width="600px"
    >
      <el-form
        ref="replyFormRef"
        :model="replyForm"
        :rules="replyRules"
        label-width="80px"
      >
        <el-form-item label="收件人">
          <el-input v-model="replyForm.recipient" disabled />
        </el-form-item>

        <el-form-item label="主题">
          <el-input v-model="replyForm.subject" disabled />
        </el-form-item>

        <el-form-item label="回复内容" prop="content">
          <el-input
            v-model="replyForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入回复内容..."
            show-word-limit
            maxlength="500"
          />
        </el-form-item>

        <el-form-item label="添加附件">
          <el-upload
            v-model:file-list="replyForm.attachments"
            action="#"
            :auto-upload="false"
            :limit="3"
            accept=".doc,.docx,.pdf,.jpg,.png"
          >
            <el-button type="primary">选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持 doc/docx/pdf/jpg/png 格式，单个文件不超过10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply">
          发送回复
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 个人消息页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生查看个人消息、系统通知、标记已读、批量操作等功能
 */

import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { noticeApi, fileApi } from '@smart-campus/common'
import {
  Message,
  MessageBox,
  Setting,
  Calendar,
  Grid,
  Bell,
  DocumentChecked,
  ChatLineSquare,
  User,
  Star,
  StarFilled,
  Delete,
  Search,
  Check,
  ArrowDown,
  Paperclip,
  Document,
  EditPen,
  Share
} from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'

// 表单引用
const replyFormRef = ref<FormInstance>()

// 响应式状态
const loading = ref(false)
const replyDialogVisible = ref(false)
const activeCategory = ref('all')
const searchKeyword = ref('')
const sortBy = ref('time')
const selectedTag = ref('')
const selectAll = ref(false)
const isIndeterminate = ref(false)
const selectedMessages = ref<string[]>([])
const currentMessage = ref<any>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 统计数据
const statistics = reactive({
  total: 237,
  unread: 42,
  system: 58,
  today: 12
})

// 分类统计
const categoryStats = reactive({
  all: 237,
  system: 58,
  notification: 82,
  task: 35,
  interactive: 26,
  private: 18,
  starred: 15,
  trash: 3
})

// 快捷标签
const quickTags = ref([
  { label: '未读', value: 'unread' },
  { label: '今日', value: 'today' },
  { label: '本周', value: 'week' },
  { label: '重要', value: 'important' },
  { label: '紧急', value: 'urgent' }
])

// 回复表单
const replyForm = reactive({
  recipient: '',
  subject: '',
  content: '',
  attachments: []
})

// 回复表单验证规则
const replyRules: FormRules = {
  content: [
    { required: true, message: '请输入回复内容', trigger: 'blur' },
    { min: 5, message: '回复内容不少于5个字', trigger: 'blur' }
  ]
}

// 消息列表
const messageList = ref<any[]>([])

// 获取消息列表
async function fetchMessageList() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      category: activeCategory.value === 'all' ? undefined : activeCategory.value,
      keyword: searchKeyword.value,
      sortBy: sortBy.value,
      tag: selectedTag.value
    }

    const response = await noticeApi.getMyMessages(params)

    if (response.code === 200) {
      messageList.value = response.data.records || []
      total.value = response.data.total || 0

      // 模拟数据
      if (messageList.value.length === 0) {
        messageList.value = [
          {
            id: '1',
            senderName: '教务处',
            avatar: '',
            title: '关于2025-2026学年第一学期选课结果的通知',
            summary: '您的选课申请已通过审核，请登录系统查看详细选课结果...',
            content: `
              <h3>亲爱的同学：</h3>
              <p>您好！您在2025-2026学年第一学期的选课申请已经完成审核。</p>
              <h4>选课结果如下：</h4>
              <ul>
                <li>高等数学（必修）- 已选中</li>
                <li>大学英语（必修）- 已选中</li>
                <li>数据结构（必修）- 已选中</li>
                <li>人工智能基础（选修）- 已选中</li>
                <li>音乐鉴赏（选修）- 候补第3位</li>
              </ul>
              <p>请及时查看您的课表，并按时参加课程学习。</p>
              <p>如有疑问，请联系教务处。</p>
            `,
            type: 'system',
            sendTime: '2025-10-12 14:30',
            isRead: false,
            isStarred: true,
            canReply: false,
            hasAttachment: true,
            attachments: [
              { id: '1', name: '选课结果.pdf' }
            ]
          },
          {
            id: '2',
            senderName: '张老师',
            avatar: '',
            title: '作业批改完成通知',
            summary: '您提交的《数据结构》第三次作业已批改完成，成绩为92分...',
            content: `
              <p>同学你好：</p>
              <p>你提交的《数据结构》第三次作业已经批改完成。</p>
              <p><strong>成绩：92分</strong></p>
              <p><strong>评语：</strong>代码实现规范，算法思路清晰，但在时间复杂度分析部分还可以更详细一些。</p>
              <p>继续加油！</p>
            `,
            type: 'notification',
            sendTime: '2025-10-12 10:00',
            isRead: true,
            isStarred: false,
            canReply: true,
            hasAttachment: false,
            replies: [
              {
                id: '1',
                sender: '学生',
                content: '谢谢老师的批改，我会继续努力的！',
                time: '2025-10-12 11:00'
              }
            ]
          },
          {
            id: '3',
            senderName: '宿管中心',
            avatar: '',
            title: '宿舍报修处理进度通知',
            summary: '您提交的报修申请（编号：BX202510120001）正在处理中...',
            content: `
              <p>您提交的报修申请正在处理中，维修人员将于今天下午3点到达。</p>
              <p>请保持电话畅通。</p>
            `,
            type: 'task',
            sendTime: '2025-10-12 09:00',
            isRead: false,
            isStarred: false,
            canReply: false,
            hasAttachment: false
          },
          {
            id: '4',
            senderName: '李同学',
            avatar: '',
            title: '关于周末聚餐的安排',
            summary: '这周六晚上6点在学校北门集合，一起去聚餐...',
            content: `
              <p>嗨，周六晚上有空吗？</p>
              <p>我们几个同学打算一起聚餐，地点定在学校北门的那家火锅店。</p>
              <p>时间：周六晚上6点</p>
              <p>地点：学校北门集合</p>
              <p>记得准时哦！</p>
            `,
            type: 'private',
            sendTime: '2025-10-11 20:00',
            isRead: true,
            isStarred: false,
            canReply: true,
            hasAttachment: false
          },
          {
            id: '5',
            senderName: '学生会',
            avatar: '',
            title: '校园文化节志愿者招募',
            summary: '第十届校园文化节即将开幕，现招募志愿者50名...',
            content: `
              <p>为了更好地举办第十届校园文化节，现面向全校招募志愿者。</p>
              <p>招募人数：50名</p>
              <p>工作时间：10月20日-11月20日</p>
              <p>工作内容：活动组织、现场服务、宣传推广等</p>
              <p>有意者请填写报名表。</p>
            `,
            type: 'interactive',
            sendTime: '2025-10-11 15:00',
            isRead: false,
            isStarred: false,
            canReply: true,
            hasAttachment: true,
            attachments: [
              { id: '2', name: '志愿者报名表.docx' }
            ]
          }
        ]
      }
    }
  } catch (error) {
    console.error('获取消息列表失败:', error)
    ElMessage.error('获取消息列表失败')
  } finally {
    loading.value = false
  }
}

// 显示消息详情
async function showMessageDetail(message: any) {
  currentMessage.value = message

  // 标记为已读
  if (!message.isRead) {
    await markAsRead(message)
  }

  // 获取完整消息内容（如果需要）
  try {
    const response = await noticeApi.getMessageDetail(message.id)
    if (response.code === 200) {
      currentMessage.value = { ...currentMessage.value, ...response.data }
    }
  } catch (error) {
    // 使用当前消息内容
  }
}

// 标记为已读
async function markAsRead(message: any) {
  try {
    const response = await noticeApi.markMessageAsRead([message.id])

    if (response.code === 200) {
      message.isRead = true
      statistics.unread--
      updateCategoryStats()
    }
  } catch (error) {
    console.error('标记已读失败:', error)
  }
}

// 批量标记已读
async function batchMarkAsRead() {
  if (selectedMessages.value.length === 0) return

  try {
    const response = await noticeApi.markMessageAsRead(selectedMessages.value)

    if (response.code === 200) {
      messageList.value.forEach(msg => {
        if (selectedMessages.value.includes(msg.id) && !msg.isRead) {
          msg.isRead = true
          statistics.unread--
        }
      })
      selectedMessages.value = []
      selectAll.value = false
      isIndeterminate.value = false
      updateCategoryStats()
      ElMessage.success('批量标记已读成功')
    }
  } catch (error) {
    ElMessage.error('批量标记已读失败')
  }
}

// 删除消息
function deleteMessage(message: any) {
  ElMessageBox.confirm(
    '确定要删除这条消息吗？',
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await noticeApi.deleteMessages([message.id])

      if (response.code === 200) {
        ElMessage.success('消息已删除')
        fetchMessageList()
        if (currentMessage.value?.id === message.id) {
          currentMessage.value = null
        }
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 批量删除
function batchDelete() {
  if (selectedMessages.value.length === 0) return

  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedMessages.value.length} 条消息吗？`,
    '批量删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await noticeApi.deleteMessages(selectedMessages.value)

      if (response.code === 200) {
        ElMessage.success('批量删除成功')
        selectedMessages.value = []
        selectAll.value = false
        isIndeterminate.value = false
        fetchMessageList()

        // 如果当前消息被删除，清空详情
        if (currentMessage.value && selectedMessages.value.includes(currentMessage.value.id)) {
          currentMessage.value = null
        }
      }
    } catch (error) {
      ElMessage.error('批量删除失败')
    }
  }).catch(() => {})
}

// 切换星标
async function toggleStar(message: any) {
  try {
    // 调用API切换星标状态
    const response = await noticeApi.toggleMessageStar(message.id)

    if (response.code === 200) {
      message.isStarred = !message.isStarred
      updateCategoryStats()
      ElMessage.success(message.isStarred ? '已标记' : '已取消标记')
    }
  } catch (error) {
    // 模拟切换
    message.isStarred = !message.isStarred
    updateCategoryStats()
    ElMessage.success(message.isStarred ? '已标记' : '已取消标记')
  }
}

// 显示回复对话框
function showReplyDialog() {
  if (!currentMessage.value || !currentMessage.value.canReply) return

  replyForm.recipient = currentMessage.value.senderName
  replyForm.subject = `Re: ${currentMessage.value.title}`
  replyForm.content = ''
  replyForm.attachments = []
  replyDialogVisible.value = true
}

// 提交回复
async function submitReply() {
  if (!replyFormRef.value) return

  await replyFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      // 处理附件上传
      const attachmentIds = []
      for (const file of replyForm.attachments) {
        if (file.raw) {
          const uploadResponse = await fileApi.uploadFile(file.raw)
          if (uploadResponse.code === 200) {
            attachmentIds.push(uploadResponse.data.id)
          }
        }
      }

      // 提交回复
      const response = await noticeApi.replyMessage({
        messageId: currentMessage.value.id,
        content: replyForm.content,
        attachmentIds
      })

      if (response.code === 200) {
        ElMessage.success('回复发送成功')
        replyDialogVisible.value = false

        // 刷新消息详情
        showMessageDetail(currentMessage.value)
      }
    } catch (error) {
      ElMessage.error('回复发送失败')
    }
  })
}

// 转发消息
function forwardMessage() {
  ElMessage.info('转发功能开发中...')
  // TODO: 实现转发功能
}

// 下载附件
async function downloadAttachment(file: any) {
  try {
    ElMessage.info(`正在下载 ${file.name}...`)
    await fileApi.downloadFile(file.id)
  } catch (error) {
    ElMessage.error('下载失败')
  }
}

// 分类选择
function handleCategorySelect(category: string) {
  activeCategory.value = category
  currentPage.value = 1
  fetchMessageList()
}

// 标签点击
function handleTagClick(tag: any) {
  selectedTag.value = selectedTag.value === tag.value ? '' : tag.value
  currentPage.value = 1
  fetchMessageList()
}

// 搜索
function handleSearch() {
  currentPage.value = 1
  fetchMessageList()
}

// 全选操作
function handleSelectAll(val: boolean) {
  if (val) {
    selectedMessages.value = messageList.value.map(msg => msg.id)
  } else {
    selectedMessages.value = []
  }
  isIndeterminate.value = false
}

// 监听选中状态变化
watch(selectedMessages, (val) => {
  const checkedCount = val.length
  selectAll.value = checkedCount === messageList.value.length && messageList.value.length > 0
  isIndeterminate.value = checkedCount > 0 && checkedCount < messageList.value.length
})

// 获取排序文本
function getSortText() {
  const texts: Record<string, string> = {
    time: '时间排序',
    unread: '未读优先',
    starred: '标记优先'
  }
  return texts[sortBy.value] || '时间排序'
}

// 分页变化
function handleSizeChange(val: number) {
  pageSize.value = val
  currentPage.value = 1
  fetchMessageList()
}

function handlePageChange(val: number) {
  currentPage.value = val
  fetchMessageList()
}

// 格式化时间
function formatTime(time: string) {
  const now = new Date()
  const msgTime = new Date(time)
  const diff = now.getTime() - msgTime.getTime()

  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return Math.floor(diff / minute) + '分钟前'
  } else if (diff < day) {
    return Math.floor(diff / hour) + '小时前'
  } else if (diff < 2 * day) {
    return '昨天'
  } else {
    return time.split(' ')[0]
  }
}

// 获取类型标签类型
function getTypeTagType(type: string) {
  const types: Record<string, string> = {
    system: '',
    notification: 'warning',
    task: 'success',
    interactive: 'primary',
    private: 'info'
  }
  return types[type] || 'info'
}

// 获取类型文本
function getTypeText(type: string) {
  const texts: Record<string, string> = {
    system: '系统',
    notification: '通知',
    task: '任务',
    interactive: '互动',
    private: '私信'
  }
  return texts[type] || type
}

// 更新分类统计
function updateCategoryStats() {
  // TODO: 根据实际数据更新统计
}

// 组件挂载
onMounted(() => {
  fetchMessageList()
})
</script>

<style lang="scss" scoped>
.message-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

// 统计头部
.statistics-header {
  margin-bottom: 20px;

  .stat-card {
    height: 100%;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.1);
    }
  }
}

// 分类卡片
.category-card {
  .el-menu {
    border: none;

    .menu-badge {
      margin-left: auto;
    }
  }

  .quick-filter {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;

    h4 {
      font-size: 14px;
      color: #909399;
      margin-bottom: 10px;
    }
  }
}

// 消息列表卡片
.message-list-card {
  .message-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    flex-wrap: wrap;
    gap: 10px;

    .batch-actions {
      display: flex;
      align-items: center;
      gap: 10px;
    }
  }

  .message-list {
    .message-item {
      display: flex;
      padding: 12px;
      margin-bottom: 10px;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;

      &.is-unread {
        background: #f0f9ff;
        border-color: #409eff;
      }

      &.is-selected {
        background: #f5f7fa;
      }

      &.is-active {
        border-color: #409eff;
        box-shadow: 0 2px 12px 0 rgba(64, 158, 255, 0.1);
      }

      &:hover {
        transform: translateX(5px);
        box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
      }

      .message-checkbox {
        display: flex;
        align-items: center;
        margin-right: 12px;
      }

      .message-content {
        flex: 1;
        min-width: 0;

        .message-header-info {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 8px;

          .message-sender {
            display: flex;
            align-items: center;
            gap: 8px;

            .sender-name {
              font-weight: 600;
              color: #303133;
            }
          }

          .message-time {
            font-size: 12px;
            color: #909399;
          }
        }

        .message-title {
          font-size: 15px;
          font-weight: 500;
          color: #303133;
          margin-bottom: 6px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .message-summary {
          font-size: 14px;
          color: #606266;
          line-height: 1.5;
          margin-bottom: 8px;
          overflow: hidden;
          text-overflow: ellipsis;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
        }

        .message-footer {
          display: flex;
          align-items: center;
          gap: 10px;

          .attachment-indicator {
            display: flex;
            align-items: center;
            gap: 4px;
            font-size: 12px;
            color: #909399;
          }
        }
      }
    }

    .pagination-container {
      margin-top: 20px;
      display: flex;
      justify-content: center;
    }
  }
}

// 消息详情卡片
.message-detail-card {
  .detail-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .detail-actions {
      display: flex;
      gap: 5px;
    }
  }

  .detail-content {
    .sender-info {
      display: flex;
      align-items: center;
      gap: 15px;
      padding: 15px;
      background: #f5f7fa;
      border-radius: 8px;
      margin-bottom: 20px;

      .sender-detail {
        .sender-name {
          font-size: 16px;
          font-weight: 600;
          color: #303133;
        }

        .send-time {
          font-size: 14px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }

    .detail-title {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 20px;
    }

    .detail-body {
      line-height: 1.8;
      color: #606266;
      margin-bottom: 20px;

      :deep(h3), :deep(h4) {
        margin: 15px 0 10px;
      }

      :deep(p) {
        margin: 10px 0;
      }

      :deep(ul), :deep(ol) {
        margin: 10px 0;
        padding-left: 30px;
      }
    }

    .detail-attachments {
      padding: 15px;
      background: #f5f7fa;
      border-radius: 8px;
      margin-bottom: 20px;

      h4 {
        font-size: 16px;
        margin-bottom: 10px;
      }

      .attachment-list {
        .attachment-item {
          display: flex;
          align-items: center;
          gap: 10px;
          padding: 8px 0;
          border-bottom: 1px solid #ebeef5;

          &:last-child {
            border-bottom: none;
          }

          span {
            flex: 1;
          }
        }
      }
    }

    .detail-operations {
      display: flex;
      gap: 10px;
      padding: 20px 0;
      border-top: 1px solid #ebeef5;
    }

    .reply-history {
      margin-top: 20px;
      padding-top: 20px;
      border-top: 1px solid #ebeef5;

      h4 {
        font-size: 16px;
        margin-bottom: 15px;
      }

      .reply-item {
        .reply-sender {
          font-weight: 600;
          color: #303133;
          margin-bottom: 5px;
        }

        .reply-content {
          color: #606266;
          line-height: 1.6;
        }
      }
    }
  }
}

// 空详情
.empty-detail {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

// 响应式
@media screen and (max-width: 768px) {
  .message-container {
    padding: 10px;
  }

  .category-card {
    margin-bottom: 20px;
  }

  .message-list-card {
    margin-bottom: 20px;
  }

  .message-header {
    flex-direction: column;
    align-items: flex-start !important;

    .batch-actions {
      width: 100%;
      flex-wrap: wrap;
    }
  }
}
</style>
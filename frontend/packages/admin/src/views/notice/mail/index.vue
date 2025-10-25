<!--
  邮件发送管理页面

  @author BaSui
  @date 2025-10-11
  @description 邮件发送、模板选择、批量发送功能
-->
<template>
  <div class="mail-container">
    <!-- 操作卡片 -->
    <el-card class="action-card">
      <el-button type="primary" size="large" @click="handleCompose">
        <el-icon><Edit /></el-icon>
        发送邮件
      </el-button>
      <el-button type="success" size="large" @click="handleBatchSend">
        <el-icon><Promotion /></el-icon>
        批量发送
      </el-button>
      <el-button type="info" size="large" @click="handleTestMail">
        <el-icon><CircleCheck /></el-icon>
        测试邮件
      </el-button>
      <el-divider direction="vertical" />
      <span style="color: #909399; font-size: 14px;">
        提示：支持简单文本、HTML格式、附件发送
      </span>
    </el-card>

    <!-- 快速模板 -->
    <el-card class="template-card">
      <template #header>
        <div class="card-header">
          <span>快速模板</span>
          <el-button type="primary" link @click="handleManageTemplates">
            管理模板
          </el-button>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col
          v-for="template in quickTemplates"
          :key="template.id"
          :xs="24"
          :sm="12"
          :md="8"
          :lg="6"
          style="margin-bottom: 15px;"
        >
          <el-card class="template-item" shadow="hover" @click="handleUseTemplate(template)">
            <div class="template-icon">
              <el-icon :size="40" :color="template.color">
                <component :is="template.icon" />
              </el-icon>
            </div>
            <div class="template-name">{{ template.name }}</div>
            <div class="template-desc">{{ template.description }}</div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <!-- 发送历史 -->
    <el-card class="history-card">
      <template #header>
        <div class="card-header">
          <span>发送历史</span>
          <el-button type="info" size="small" @click="handleRefreshHistory">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <el-table v-loading="historyLoading" :data="historyData" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="subject" label="主题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="recipients" label="收件人" min-width="150" show-overflow-tooltip />
        <el-table-column prop="mailType" label="邮件类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.mailType === 'HTML' ? 'success' : ''">
              {{ row.mailType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sendTime" label="发送时间" width="160" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewMail(row)">
              <el-icon><View /></el-icon>
              查看
            </el-button>
            <el-button link type="success" @click="handleResend(row)" v-if="row.status === 'FAILED'">
              <el-icon><RefreshRight /></el-icon>
              重发
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="historyPagination.current"
        v-model:page-size="historyPagination.size"
        :total="historyPagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleRefreshHistory"
        @current-change="handleRefreshHistory"
      />
    </el-card>

    <!-- 发送邮件对话框 -->
    <el-dialog
      v-model="composeDialogVisible"
      title="发送邮件"
      width="900px"
      @close="handleComposeDialogClose"
    >
      <el-form
        ref="composeFormRef"
        :model="composeForm"
        :rules="composeFormRules"
        label-width="100px"
      >
        <el-form-item label="收件人" prop="to">
          <el-input
            v-model="composeForm.to"
            placeholder="请输入收件人邮箱，多个用逗号或分号分隔"
            type="textarea"
            :rows="2"
          />
          <div style="color: #909399; font-size: 12px; margin-top: 5px;">
            示例：user1@example.com, user2@example.com
          </div>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="抄送">
              <el-input
                v-model="composeForm.cc"
                placeholder="抄送邮箱（可选）"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="密送">
              <el-input
                v-model="composeForm.bcc"
                placeholder="密送邮箱（可选）"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="主题" prop="subject">
          <el-input
            v-model="composeForm.subject"
            placeholder="请输入邮件主题"
            maxlength="200"
          />
        </el-form-item>

        <el-form-item label="邮件类型" prop="mailType">
          <el-radio-group v-model="composeForm.mailType">
            <el-radio label="SIMPLE">纯文本</el-radio>
            <el-radio label="HTML">HTML格式</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="内容" prop="content">
          <el-input
            v-model="composeForm.content"
            type="textarea"
            :rows="12"
            placeholder="请输入邮件内容"
          />
          <div style="color: #909399; font-size: 12px; margin-top: 5px;" v-if="composeForm.mailType === 'HTML'">
            支持HTML标签，如：&lt;h1&gt;标题&lt;/h1&gt;、&lt;p&gt;段落&lt;/p&gt;、&lt;a href=""&gt;链接&lt;/a&gt;等
          </div>
        </el-form-item>

        <el-form-item label="附件">
          <el-upload
            v-model:file-list="attachments"
            action="#"
            :auto-upload="false"
            multiple
            :limit="5"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>
              选择附件
            </el-button>
            <template #tip>
              <div class="el-upload__tip">最多上传5个附件，单个文件不超过10MB</div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="发送方式">
          <el-radio-group v-model="composeForm.async">
            <el-radio :label="false">同步发送（立即发送）</el-radio>
            <el-radio :label="true">异步发送（后台发送）</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="composeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="sendLoading" @click="handleSendMail">
          <el-icon><Promotion /></el-icon>
          发送邮件
        </el-button>
      </template>
    </el-dialog>

    <!-- 批量发送对话框 -->
    <el-dialog
      v-model="batchDialogVisible"
      title="批量发送邮件"
      width="700px"
      @close="handleBatchDialogClose"
    >
      <el-form
        ref="batchFormRef"
        :model="batchForm"
        :rules="batchFormRules"
        label-width="100px"
      >
        <el-form-item label="目标用户" prop="targetType">
          <el-select v-model="batchForm.targetType" placeholder="请选择目标用户类型" style="width: 100%">
            <el-option label="全体用户" value="ALL" />
            <el-option label="指定角色" value="ROLE" />
            <el-option label="指定部门" value="DEPT" />
            <el-option label="导入邮箱列表" value="IMPORT" />
          </el-select>
        </el-form-item>

        <el-form-item label="目标对象" v-if="batchForm.targetType !== 'ALL' && batchForm.targetType !== 'IMPORT'">
          <el-input
            v-model="batchForm.targetIds"
            placeholder="请输入目标ID，多个用逗号分隔"
          />
        </el-form-item>

        <el-form-item label="邮箱列表" v-if="batchForm.targetType === 'IMPORT'">
          <el-input
            v-model="batchForm.emails"
            type="textarea"
            :rows="4"
            placeholder="每行一个邮箱地址"
          />
        </el-form-item>

        <el-form-item label="邮件模板" prop="templateId">
          <el-select v-model="batchForm.templateId" placeholder="请选择邮件模板" style="width: 100%">
            <el-option
              v-for="template in quickTemplates"
              :key="template.id"
              :label="template.name"
              :value="template.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="主题" prop="subject">
          <el-input v-model="batchForm.subject" placeholder="请输入邮件主题" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="batchDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="batchSendLoading" @click="handleBatchSendSubmit">
          <el-icon><Promotion /></el-icon>
          批量发送
        </el-button>
      </template>
    </el-dialog>

    <!-- 邮件详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="邮件详情" width="800px">
      <el-descriptions v-if="currentMail" :column="2" border>
        <el-descriptions-item label="主题" :span="2">
          <span style="font-size: 16px; font-weight: bold;">{{ currentMail.subject }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="收件人" :span="2">
          {{ currentMail.recipients }}
        </el-descriptions-item>
        <el-descriptions-item label="抄送" :span="2" v-if="currentMail.cc">
          {{ currentMail.cc }}
        </el-descriptions-item>
        <el-descriptions-item label="邮件类型">
          <el-tag :type="currentMail.mailType === 'HTML' ? 'success' : ''">
            {{ currentMail.mailType }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentMail.status)">
            {{ getStatusText(currentMail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发送时间" :span="2">
          {{ currentMail.sendTime }}
        </el-descriptions-item>
        <el-descriptions-item label="内容" :span="2">
          <div class="mail-content" v-if="currentMail.mailType === 'HTML'" v-html="currentMail.content"></div>
          <div class="mail-content" v-else>{{ currentMail.content }}</div>
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button type="primary" @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, markRaw } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Edit, Promotion, CircleCheck, Refresh, View, RefreshRight,
  Upload, Message, Bell, Warning, Tickets
} from '@element-plus/icons-vue'
import {
  sendSimpleMail,
  sendHtmlMail,
  sendSimpleMailAsync,
  sendHtmlMailAsync,
  testMailConfig
} from '@smart-campus/common'

/**
 * 邮件历史记录类型
 */
interface MailHistory {
  id: number
  subject: string
  recipients: string
  cc?: string
  bcc?: string
  mailType: string
  content: string
  sendTime: string
  status: string
}

/**
 * 快速模板
 */
const quickTemplates = ref([
  {
    id: 1,
    name: '系统通知',
    description: '系统维护、更新通知',
    icon: markRaw(Message),
    color: '#409eff',
    subject: '【系统通知】',
    content: '尊敬的用户：\n\n{content}\n\n智慧校园管理系统\n{date}'
  },
  {
    id: 2,
    name: '活动邀请',
    description: '校园活动、讲座邀请',
    icon: markRaw(Bell),
    color: '#67c23a',
    subject: '【活动邀请】',
    content: '尊敬的同学：\n\n诚挚邀请您参加{activity}，期待您的到来！\n\n时间：{time}\n地点：{location}\n\n智慧校园管理系统'
  },
  {
    id: 3,
    name: '紧急提醒',
    description: '紧急事件、重要通知',
    icon: markRaw(Warning),
    color: '#f56c6c',
    subject: '【紧急提醒】',
    content: '紧急通知：\n\n{content}\n\n请及时关注！\n\n智慧校园管理系统'
  },
  {
    id: 4,
    name: '成绩通知',
    description: '考试成绩、学分提醒',
    icon: markRaw(Tickets),
    color: '#e6a23c',
    subject: '【成绩通知】',
    content: '尊敬的同学：\n\n您的{course}成绩已公布，请登录系统查看。\n\n智慧校园管理系统'
  }
])

/**
 * 发送历史数据
 */
const historyData = ref<MailHistory[]>([])
const historyLoading = ref(false)
const historyPagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

/**
 * 发送邮件对话框
 */
const composeDialogVisible = ref(false)
const sendLoading = ref(false)
const composeForm = reactive({
  to: '',
  cc: '',
  bcc: '',
  subject: '',
  content: '',
  mailType: 'SIMPLE',
  async: false
})

const composeFormRules = {
  to: [
    { required: true, message: '请输入收件人邮箱', trigger: 'blur' },
    { pattern: /^[\w\-\.]+@[\w\-]+(\.\w+)+/, message: '请输入有效的邮箱地址', trigger: 'blur' }
  ],
  subject: [{ required: true, message: '请输入邮件主题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入邮件内容', trigger: 'blur' }],
  mailType: [{ required: true, message: '请选择邮件类型', trigger: 'change' }]
}

const composeFormRef = ref()

/**
 * 附件列表
 */
const attachments = ref<any[]>([])

/**
 * 批量发送对话框
 */
const batchDialogVisible = ref(false)
const batchSendLoading = ref(false)
const batchForm = reactive({
  targetType: 'ALL',
  targetIds: '',
  emails: '',
  templateId: 1,
  subject: ''
})

const batchFormRules = {
  targetType: [{ required: true, message: '请选择目标用户类型', trigger: 'change' }],
  templateId: [{ required: true, message: '请选择邮件模板', trigger: 'change' }],
  subject: [{ required: true, message: '请输入邮件主题', trigger: 'blur' }]
}

const batchFormRef = ref()

/**
 * 邮件详情对话框
 */
const detailDialogVisible = ref(false)
const currentMail = ref<MailHistory | null>(null)

/**
 * 获取状态类型
 */
const getStatusType = (status: string): string => {
  const typeMap: Record<string, string> = {
    SUCCESS: 'success',
    FAILED: 'danger',
    PENDING: 'warning'
  }
  return typeMap[status] || 'info'
}

/**
 * 获取状态文本
 */
const getStatusText = (status: string): string => {
  const textMap: Record<string, string> = {
    SUCCESS: '成功',
    FAILED: '失败',
    PENDING: '发送中'
  }
  return textMap[status] || '未知'
}

/**
 * 发送邮件
 */
const handleCompose = () => {
  resetComposeForm()
  composeDialogVisible.value = true
}

/**
 * 使用模板
 */
const handleUseTemplate = (template: any) => {
  composeForm.subject = template.subject
  composeForm.content = template.content
  composeForm.mailType = 'SIMPLE'
  composeDialogVisible.value = true
  ElMessage.success('已应用模板')
}

/**
 * 提交发送邮件
 */
const handleSendMail = async () => {
  try {
    await composeFormRef.value?.validate()
    sendLoading.value = true

    // 根据mailType和async选择对应的API
    const apiFunc = composeForm.async
      ? (composeForm.mailType === 'HTML' ? sendHtmlMailAsync : sendSimpleMailAsync)
      : (composeForm.mailType === 'HTML' ? sendHtmlMail : sendSimpleMail)

    await apiFunc({
      to: composeForm.to,
      subject: composeForm.subject,
      content: composeForm.content,
      cc: composeForm.cc || undefined,
      bcc: composeForm.bcc || undefined
    })

    ElMessage.success('邮件发送成功')
    composeDialogVisible.value = false
    handleRefreshHistory()
  } catch (error) {
    console.error('发送邮件失败:', error)
    if (error !== false) {
      ElMessage.error('发送失败，请检查邮箱配置')
    }
  } finally {
    sendLoading.value = false
  }
}

/**
 * 批量发送
 */
const handleBatchSend = () => {
  resetBatchForm()
  batchDialogVisible.value = true
}

/**
 * 提交批量发送
 */
const handleBatchSendSubmit = async () => {
  try {
    await batchFormRef.value?.validate()
    batchSendLoading.value = true

    // TODO: 调用API批量发送
    ElMessage.success('批量发送任务已提交')
    batchDialogVisible.value = false
    handleRefreshHistory()
  } catch (error) {
    console.error('批量发送失败:', error)
    if (error !== false) {
      ElMessage.error('批量发送失败，请稍后重试')
    }
  } finally {
    batchSendLoading.value = false
  }
}

/**
 * 测试邮件
 */
const handleTestMail = async () => {
  try {
    const result = await ElMessageBox.prompt('请输入测试邮箱地址', '测试邮件', {
      confirmButtonText: '发送',
      cancelButtonText: '取消',
      inputPattern: /^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/,
      inputErrorMessage: '请输入有效的邮箱地址'
    })

    if (result.value) {
      await testMailConfig(result.value)
      ElMessage.success('测试邮件发送成功，请检查邮箱')
    }
  } catch (error) {
    console.error('测试邮件失败:', error)
    if (error !== 'cancel' && error !== false) {
      ElMessage.error('测试邮件发送失败，请检查邮件配置')
    }
  }
}

/**
 * 管理模板
 */
const handleManageTemplates = () => {
  ElMessage.info('模板管理功能开发中...')
  // TODO: 跳转到模板管理页面
}

/**
 * 刷新发送历史
 */
const handleRefreshHistory = async () => {
  historyLoading.value = true
  try {
    // TODO: 调用API查询发送历史
    // Mock数据
    historyData.value = [
      {
        id: 1,
        subject: '【系统通知】2025年春季学期开学通知',
        recipients: 'student@example.com, teacher@example.com',
        mailType: 'HTML',
        content: '<h1>开学通知</h1><p>春季学期将于2月20日开学...</p>',
        sendTime: '2025-10-11 10:30:00',
        status: 'SUCCESS'
      }
    ]
    historyPagination.total = 1
  } catch (error) {
    console.error('查询发送历史失败:', error)
    ElMessage.error('查询失败，请稍后重试')
  } finally {
    historyLoading.value = false
  }
}

/**
 * 查看邮件详情
 */
const handleViewMail = (row: MailHistory) => {
  currentMail.value = row
  detailDialogVisible.value = true
}

/**
 * 重发邮件
 */
const handleResend = (row: MailHistory) => {
  ElMessageBox.confirm(
    `确定要重新发送邮件"${row.subject}"吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // TODO: 调用API重发邮件
      ElMessage.success('重发成功')
      handleRefreshHistory()
    } catch (error) {
      console.error('重发邮件失败:', error)
      ElMessage.error('重发失败，请稍后重试')
    }
  }).catch(() => {})
}

/**
 * 重置发送表单
 */
const resetComposeForm = () => {
  Object.assign(composeForm, {
    to: '',
    cc: '',
    bcc: '',
    subject: '',
    content: '',
    mailType: 'SIMPLE',
    async: false
  })
  attachments.value = []
}

/**
 * 发送对话框关闭
 */
const handleComposeDialogClose = () => {
  composeFormRef.value?.resetFields()
}

/**
 * 重置批量发送表单
 */
const resetBatchForm = () => {
  Object.assign(batchForm, {
    targetType: 'ALL',
    targetIds: '',
    emails: '',
    templateId: 1,
    subject: ''
  })
}

/**
 * 批量发送对话框关闭
 */
const handleBatchDialogClose = () => {
  batchFormRef.value?.resetFields()
}

/**
 * 页面初始化
 */
onMounted(() => {
  handleRefreshHistory()
})
</script>

<style scoped lang="scss">
.mail-container {
  .action-card {
    margin-bottom: 20px;
  }

  .template-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .template-item {
      text-align: center;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      }

      .template-icon {
        margin-bottom: 10px;
      }

      .template-name {
        font-size: 16px;
        font-weight: bold;
        color: #303133;
        margin-bottom: 5px;
      }

      .template-desc {
        font-size: 12px;
        color: #909399;
      }
    }
  }

  .history-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .el-pagination {
      margin-top: 20px;
      justify-content: flex-end;
    }
  }

  .mail-content {
    white-space: pre-wrap;
    word-break: break-word;
    line-height: 1.8;
    padding: 10px;
    background: #f5f7fa;
    border-radius: 4px;
  }
}
</style>

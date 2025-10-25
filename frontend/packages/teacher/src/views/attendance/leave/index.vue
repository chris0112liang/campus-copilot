<template>
  <div class="leave-approval-container">
    <!-- 顶部操作区 -->
    <el-card class="action-card">
      <div class="action-header">
        <div class="header-left">
          <h3 class="page-title">请假审批</h3>
          <p class="page-desc">审批学生的请假申请</p>
        </div>
        <div class="header-right">
          <el-badge :value="pendingCount" class="item">
            <el-button @click="handleRefresh" :icon="Refresh">
              刷新
            </el-button>
          </el-badge>
        </div>
      </div>

      <!-- 筛选条件 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="审批状态">
          <el-select v-model="searchForm.status" placeholder="全部" @change="handleStatusChange">
            <el-option label="全部" value="" />
            <el-option label="待审批" value="pending" />
            <el-option label="已批准" value="approved" />
            <el-option label="已拒绝" value="rejected" />
            <el-option label="已撤回" value="cancelled" />
          </el-select>
        </el-form-item>
        <el-form-item label="请假类型">
          <el-select v-model="searchForm.leaveType" placeholder="全部" clearable>
            <el-option label="事假" value="personal" />
            <el-option label="病假" value="sick" />
            <el-option label="公假" value="official" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="学生姓名">
          <el-input
            v-model="searchForm.studentName"
            placeholder="请输入学生姓名"
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :icon="Search">
            查询
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 请假申请列表 -->
    <div class="leave-list">
      <el-card
        v-for="leave in leaveList"
        :key="leave.id"
        class="leave-card"
        :class="{ pending: leave.status === 'pending' }"
      >
        <!-- 头部信息 -->
        <div class="leave-header">
          <div class="student-info">
            <el-avatar :size="40">
              {{ getAvatarText(leave.studentName) }}
            </el-avatar>
            <div class="info-detail">
              <div class="student-name">{{ leave.studentName }}</div>
              <div class="student-meta">
                {{ leave.studentNo }} | {{ leave.className }}
              </div>
            </div>
          </div>
          <el-tag :type="getStatusType(leave.status)">
            {{ getStatusLabel(leave.status) }}
          </el-tag>
        </div>

        <!-- 请假详情 -->
        <div class="leave-content">
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="请假类型">
              <el-tag size="small" type="info">{{ getLeaveTypeLabel(leave.leaveType) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="涉及课程">
              {{ leave.courseName }}
            </el-descriptions-item>
            <el-descriptions-item label="开始时间">
              {{ leave.startTime }}
            </el-descriptions-item>
            <el-descriptions-item label="结束时间">
              {{ leave.endTime }}
            </el-descriptions-item>
            <el-descriptions-item label="请假天数" :span="2">
              {{ leave.leaveDays }}天
            </el-descriptions-item>
            <el-descriptions-item label="请假事由" :span="2">
              {{ leave.reason }}
            </el-descriptions-item>
            <el-descriptions-item label="附件" :span="2" v-if="leave.attachments">
              <div class="attachments">
                <el-button
                  v-for="(file, index) in leave.attachments"
                  :key="index"
                  type="primary"
                  link
                  size="small"
                  @click="handleViewAttachment(file)"
                >
                  <el-icon><Document /></el-icon>
                  {{ file.name }}
                </el-button>
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 审批信息 -->
        <div class="approval-info" v-if="leave.status !== 'pending'">
          <el-divider />
          <div class="info-row">
            <span class="label">审批人：</span>
            <span>{{ leave.approverName }}</span>
          </div>
          <div class="info-row">
            <span class="label">审批时间：</span>
            <span>{{ leave.approvalTime }}</span>
          </div>
          <div class="info-row" v-if="leave.approvalRemark">
            <span class="label">审批意见：</span>
            <span>{{ leave.approvalRemark }}</span>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons" v-if="leave.status === 'pending'">
          <el-button
            type="success"
            size="small"
            @click="handleApprove(leave)"
            :icon="Check"
          >
            批准
          </el-button>
          <el-button
            type="danger"
            size="small"
            @click="handleReject(leave)"
            :icon="Close"
          >
            拒绝
          </el-button>
          <el-button
            size="small"
            @click="handleDetail(leave)"
            :icon="View"
          >
            查看详情
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- 分页 -->
    <div class="pagination-container" v-if="pagination.total > pagination.size">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 30, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <!-- 空状态 -->
    <el-empty
      v-if="leaveList.length === 0 && !loading"
      description="暂无请假申请"
      :image-size="200"
    />

    <!-- 审批对话框 -->
    <el-dialog
      v-model="approvalDialog"
      :title="approvalType === 'approve' ? '批准请假' : '拒绝请假'"
      width="500px"
    >
      <el-form
        ref="approvalFormRef"
        :model="approvalForm"
        label-width="100px"
      >
        <el-form-item label="学生姓名">
          <el-input v-model="currentLeave.studentName" disabled />
        </el-form-item>
        <el-form-item label="请假类型">
          <el-input v-model="currentLeave.leaveTypeLabel" disabled />
        </el-form-item>
        <el-form-item label="请假时间">
          <el-input :value="`${currentLeave.startTime} 至 ${currentLeave.endTime}`" disabled />
        </el-form-item>
        <el-form-item label="审批意见" prop="remark">
          <el-input
            v-model="approvalForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入审批意见（选填）"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="approvalDialog = false">取消</el-button>
        <el-button
          :type="approvalType === 'approve' ? 'success' : 'danger'"
          @click="submitApproval"
        >
          确定{{ approvalType === 'approve' ? '批准' : '拒绝' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { attendanceApi, useUserStore } from '@smart-campus/common'
import {
  Search,
  Refresh,
  Check,
  Close,
  View,
  Document
} from '@element-plus/icons-vue'

const userStore = useUserStore()

// 搜索表单
const searchForm = reactive({
  status: 'pending', // 默认显示待审批
  leaveType: '',
  studentName: ''
})

// 分页参数
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 请假列表
const leaveList = ref<any[]>([])
const loading = ref(false)

// 待审批数量
const pendingCount = computed(() => {
  return leaveList.value.filter(l => l.status === 'pending').length
})

// 审批对话框
const approvalDialog = ref(false)
const approvalFormRef = ref()
const approvalType = ref<'approve' | 'reject'>('approve')
const currentLeave = ref<any>({})
const approvalForm = reactive({
  remark: ''
})

// 获取头像文字
const getAvatarText = (name: string) => {
  return name ? name.charAt(name.length - 1) : ''
}

// 获取状态类型
const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    pending: 'warning',
    approved: 'success',
    rejected: 'danger',
    cancelled: 'info'
  }
  return map[status] || 'info'
}

// 获取状态标签
const getStatusLabel = (status: string) => {
  const map: Record<string, string> = {
    pending: '待审批',
    approved: '已批准',
    rejected: '已拒绝',
    cancelled: '已撤回'
  }
  return map[status] || status
}

// 获取请假类型标签
const getLeaveTypeLabel = (type: string) => {
  const map: Record<string, string> = {
    personal: '事假',
    sick: '病假',
    official: '公假',
    other: '其他'
  }
  return map[type] || type
}

// 获取请假申请列表
const fetchLeaveList = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size,
      teacherId: userStore.userInfo?.id
    }

    // 添加搜索条件
    if (searchForm.status) {
      params.status = searchForm.status
    }
    if (searchForm.leaveType) {
      params.leaveType = searchForm.leaveType
    }
    if (searchForm.studentName) {
      params.studentName = searchForm.studentName
    }

    const response = await attendanceApi.pageLeaveApplications(params)

    if (response.code === 200 && response.data) {
      leaveList.value = response.data.records.map((leave: any) => ({
        ...leave,
        leaveTypeLabel: getLeaveTypeLabel(leave.leaveType)
      }))
      pagination.total = response.data.total
    }
  } catch (error) {
    console.error('获取请假列表失败:', error)
    ElMessage.error('获取请假列表失败')
  } finally {
    loading.value = false
  }
}

// 状态改变
const handleStatusChange = () => {
  pagination.page = 1
  fetchLeaveList()
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchLeaveList()
}

// 刷新
const handleRefresh = () => {
  fetchLeaveList()
}

// 批准请假
const handleApprove = (leave: any) => {
  approvalType.value = 'approve'
  currentLeave.value = leave
  approvalForm.remark = ''
  approvalDialog.value = true
}

// 拒绝请假
const handleReject = (leave: any) => {
  approvalType.value = 'reject'
  currentLeave.value = leave
  approvalForm.remark = ''
  approvalDialog.value = true
}

// 提交审批
const submitApproval = async () => {
  try {
    const response = await attendanceApi.approveLeave(currentLeave.value.id, {
      status: approvalType.value === 'approve' ? 'approved' : 'rejected',
      approvalRemark: approvalForm.remark,
      approverId: userStore.userInfo?.id,
      approverName: userStore.userInfo?.nickname || userStore.userInfo?.username
    })

    if (response.code === 200) {
      ElMessage.success(`${approvalType.value === 'approve' ? '批准' : '拒绝'}成功`)
      approvalDialog.value = false
      fetchLeaveList()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 查看详情
const handleDetail = (leave: any) => {
  ElMessage.info('查看详情功能开发中')
}

// 查看附件
const handleViewAttachment = (file: any) => {
  ElMessage.info(`查看附件：${file.name}`)
  // TODO: 实现附件查看功能
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.size = size
  fetchLeaveList()
}

// 页码改变
const handlePageChange = (page: number) => {
  pagination.page = page
  fetchLeaveList()
}

// 初始化
onMounted(() => {
  fetchLeaveList()
})
</script>

<style scoped lang="scss">
.leave-approval-container {
  padding: 20px;

  .action-card {
    margin-bottom: 20px;

    .action-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 20px;

      .header-left {
        .page-title {
          font-size: 20px;
          font-weight: 600;
          margin-bottom: 5px;
        }

        .page-desc {
          font-size: 14px;
          color: #909399;
        }
      }
    }

    .search-form {
      .el-form-item {
        margin-bottom: 0;
      }
    }
  }

  .leave-list {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(500px, 1fr));
    gap: 20px;
    margin-bottom: 20px;

    .leave-card {
      transition: all 0.3s;

      &.pending {
        border-left: 3px solid #e6a23c;
      }

      &:hover {
        box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
      }

      .leave-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 15px;

        .student-info {
          display: flex;
          align-items: center;
          gap: 12px;

          .info-detail {
            .student-name {
              font-size: 16px;
              font-weight: 500;
              margin-bottom: 2px;
            }

            .student-meta {
              font-size: 13px;
              color: #909399;
            }
          }
        }
      }

      .leave-content {
        margin-bottom: 15px;

        .attachments {
          display: flex;
          flex-wrap: wrap;
          gap: 8px;
        }
      }

      .approval-info {
        .info-row {
          display: flex;
          margin-bottom: 8px;
          font-size: 14px;

          .label {
            color: #909399;
            margin-right: 8px;
            min-width: 80px;
          }
        }
      }

      .action-buttons {
        display: flex;
        justify-content: flex-end;
        gap: 10px;
        padding-top: 15px;
        border-top: 1px solid #ebeef5;
      }
    }
  }

  .pagination-container {
    display: flex;
    justify-content: center;
    padding: 20px 0;
  }
}

// 响应式布局
@media screen and (max-width: 768px) {
  .leave-approval-container {
    padding: 10px;

    .leave-list {
      grid-template-columns: 1fr;
      gap: 10px;
    }

    .action-card {
      .action-header {
        flex-direction: column;
        gap: 15px;
      }
    }
  }
}</style>
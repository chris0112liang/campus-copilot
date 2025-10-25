<template>
  <div class="leave-container">
    <!-- 快速操作 -->
    <div class="quick-actions">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12">
          <el-card class="action-card" @click="showLeaveDialog">
            <div class="action-content">
              <el-icon :size="40" color="#409EFF">
                <DocumentAdd />
              </el-icon>
              <div class="action-info">
                <h3>申请请假</h3>
                <p>提交新的请假申请</p>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12">
          <el-card class="action-card">
            <div class="action-content">
              <el-icon :size="40" color="#67C23A">
                <Calendar />
              </el-icon>
              <div class="action-info">
                <h3>本月请假</h3>
                <p>{{ monthStats.total }}天 / 上限{{ monthStats.limit }}天</p>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 请假记录列表 -->
    <el-card class="leave-list-card">
      <template #header>
        <div class="card-header">
          <span>我的请假记录</span>
          <div class="header-actions">
            <el-select
              v-model="filterStatus"
              placeholder="全部状态"
              clearable
              style="width: 120px"
              @change="handleFilterChange"
            >
              <el-option label="全部状态" value="" />
              <el-option label="待审批" value="pending" />
              <el-option label="已批准" value="approved" />
              <el-option label="已驳回" value="rejected" />
              <el-option label="已撤销" value="cancelled" />
            </el-select>
          </div>
        </div>
      </template>

      <div v-loading="loading">
        <el-table :data="leaveList" stripe>
          <el-table-column type="expand">
            <template #default="{ row }">
              <div class="leave-expand">
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="请假原因" :span="2">
                    {{ row.reason }}
                  </el-descriptions-item>
                  <el-descriptions-item label="申请时间">
                    {{ row.applyTime }}
                  </el-descriptions-item>
                  <el-descriptions-item label="审批时间">
                    {{ row.approveTime || '未审批' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="审批人">
                    {{ row.approver || '待审批' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="审批意见">
                    {{ row.comment || '暂无' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="附件" :span="2">
                    <div v-if="row.attachments && row.attachments.length > 0">
                      <el-button
                        v-for="file in row.attachments"
                        :key="file.id"
                        text
                        type="primary"
                        @click="downloadAttachment(file)"
                      >
                        <el-icon><Document /></el-icon>
                        {{ file.name }}
                      </el-button>
                    </div>
                    <span v-else>无附件</span>
                  </el-descriptions-item>
                </el-descriptions>

                <!-- 审批流程 -->
                <div v-if="row.approvalFlow" class="approval-flow">
                  <h4>审批流程</h4>
                  <el-timeline>
                    <el-timeline-item
                      v-for="step in row.approvalFlow"
                      :key="step.id"
                      :timestamp="step.time"
                      :color="getFlowColor(step.status)"
                      placement="top"
                    >
                      <div class="flow-content">
                        <span class="flow-user">{{ step.user }}</span>
                        <el-tag :type="getFlowTagType(step.status)" size="small">
                          {{ step.statusText }}
                        </el-tag>
                        <p v-if="step.comment" class="flow-comment">{{ step.comment }}</p>
                      </div>
                    </el-timeline-item>
                  </el-timeline>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="leaveType" label="请假类型" width="100">
            <template #default="{ row }">
              <el-tag :type="getLeaveTypeTag(row.leaveType)">
                {{ getLeaveTypeText(row.leaveType) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="请假时间" min-width="200">
            <template #default="{ row }">
              <div class="leave-time">
                <span>{{ row.startTime }}</span>
                <span class="separator">至</span>
                <span>{{ row.endTime }}</span>
              </div>
              <div class="leave-duration">
                <el-tag size="small">{{ row.duration }}</el-tag>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="courses" label="影响课程" width="150">
            <template #default="{ row }">
              <el-tooltip v-if="row.affectedCourses.length > 0" placement="top">
                <template #content>
                  <div v-for="course in row.affectedCourses" :key="course">
                    {{ course }}
                  </div>
                </template>
                <el-tag type="warning">
                  {{ row.affectedCourses.length }}门课程
                </el-tag>
              </el-tooltip>
              <span v-else>-</span>
            </template>
          </el-table-column>

          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-badge :is-dot="row.status === 'pending'">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </el-badge>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button
                size="small"
                text
                type="primary"
                @click="showLeaveDetail(row)"
              >
                详情
              </el-button>
              <el-button
                v-if="row.status === 'pending'"
                size="small"
                text
                type="warning"
                @click="cancelLeave(row)"
              >
                撤销
              </el-button>
              <el-button
                v-if="row.status === 'approved'"
                size="small"
                text
                @click="printLeave(row)"
              >
                打印
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </div>
      </div>
    </el-card>

    <!-- 请假申请对话框 -->
    <el-dialog
      v-model="leaveDialogVisible"
      title="请假申请"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="leaveFormRef"
        :model="leaveForm"
        :rules="leaveRules"
        label-width="100px"
      >
        <el-form-item label="请假类型" prop="leaveType">
          <el-radio-group v-model="leaveForm.leaveType">
            <el-radio value="sick">病假</el-radio>
            <el-radio value="personal">事假</el-radio>
            <el-radio value="family">家庭紧急</el-radio>
            <el-radio value="competition">比赛活动</el-radio>
            <el-radio value="other">其他</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="leaveForm.startTime"
            type="datetime"
            placeholder="选择开始时间"
            :disabled-date="disabledStartDate"
            @change="handleStartTimeChange"
          />
        </el-form-item>

        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="leaveForm.endTime"
            type="datetime"
            placeholder="选择结束时间"
            :disabled-date="disabledEndDate"
          />
        </el-form-item>

        <el-form-item label="请假时长">
          <el-tag type="primary" size="large">
            {{ calculateDuration() }}
          </el-tag>
        </el-form-item>

        <el-form-item label="请假原因" prop="reason">
          <el-input
            v-model="leaveForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请详细说明请假原因..."
            show-word-limit
            maxlength="200"
          />
        </el-form-item>

        <el-form-item label="影响课程">
          <div v-if="affectedCourses.length > 0" class="affected-courses">
            <el-tag
              v-for="course in affectedCourses"
              :key="course.id"
              type="warning"
              style="margin-right: 10px; margin-bottom: 10px"
            >
              {{ course.name }}
            </el-tag>
          </div>
          <span v-else class="no-courses">无影响课程</span>
        </el-form-item>

        <el-form-item label="紧急联系">
          <el-input
            v-model="leaveForm.emergencyContact"
            placeholder="紧急联系人电话（选填）"
          />
        </el-form-item>

        <el-form-item label="附件材料">
          <el-upload
            v-model:file-list="leaveForm.attachments"
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            :limit="5"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">
                病假需上传病假条等证明材料，最多5个文件
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <el-form-item label="审批人">
          <el-select
            v-model="leaveForm.approver"
            placeholder="选择审批人"
            disabled
          >
            <el-option label="辅导员 - 张老师" value="counselor" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="leaveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitLeaveApplication">
          提交申请
        </el-button>
      </template>
    </el-dialog>

    <!-- 请假详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="请假详情"
      width="700px"
    >
      <div v-if="currentLeave" class="leave-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="请假类型">
            <el-tag :type="getLeaveTypeTag(currentLeave.leaveType)">
              {{ getLeaveTypeText(currentLeave.leaveType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="申请状态">
            <el-tag :type="getStatusType(currentLeave.status)">
              {{ getStatusText(currentLeave.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">
            {{ currentLeave.startTime }}
          </el-descriptions-item>
          <el-descriptions-item label="结束时间">
            {{ currentLeave.endTime }}
          </el-descriptions-item>
          <el-descriptions-item label="请假时长">
            {{ currentLeave.duration }}
          </el-descriptions-item>
          <el-descriptions-item label="申请时间">
            {{ currentLeave.applyTime }}
          </el-descriptions-item>
          <el-descriptions-item label="请假原因" :span="2">
            {{ currentLeave.reason }}
          </el-descriptions-item>
          <el-descriptions-item label="审批人">
            {{ currentLeave.approver || '待审批' }}
          </el-descriptions-item>
          <el-descriptions-item label="审批时间">
            {{ currentLeave.approveTime || '未审批' }}
          </el-descriptions-item>
          <el-descriptions-item label="审批意见" :span="2">
            {{ currentLeave.comment || '暂无' }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 操作按钮 -->
        <div v-if="currentLeave.status === 'pending'" class="detail-actions">
          <el-button type="warning" @click="cancelLeave(currentLeave)">
            撤销申请
          </el-button>
        </div>

        <div v-if="currentLeave.status === 'approved'" class="detail-actions">
          <el-button type="primary" @click="printLeave(currentLeave)">
            <el-icon><Printer /></el-icon>
            打印请假条
          </el-button>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 请假申请页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生请假申请，包括请假申请、审批状态查看、请假记录等
 */

import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { attendanceApi } from '@smart-campus/common'
import {
  DocumentAdd,
  Calendar,
  Document,
  Plus,
  Printer
} from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'

// 表单引用
const leaveFormRef = ref<FormInstance>()

// 响应式状态
const loading = ref(false)
const leaveDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const filterStatus = ref('')
const currentLeave = ref<any>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 月度统计
const monthStats = reactive({
  total: 3,
  limit: 10
})

// 请假表单
const leaveForm = reactive({
  leaveType: 'sick',
  startTime: '',
  endTime: '',
  reason: '',
  emergencyContact: '',
  attachments: [],
  approver: 'counselor'
})

// 表单验证规则
const leaveRules: FormRules = {
  leaveType: [
    { required: true, message: '请选择请假类型', trigger: 'change' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请输入请假原因', trigger: 'blur' },
    { min: 10, message: '请假原因不少于10个字', trigger: 'blur' }
  ]
}

// 请假记录列表
const leaveList = ref<any[]>([])

// 影响的课程
const affectedCourses = ref<any[]>([])

// 获取请假记录列表
async function fetchLeaveList() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      status: filterStatus.value
    }

    const response = await attendanceApi.getMyLeaves(params)

    if (response.code === 200) {
      leaveList.value = response.data.records || []
      total.value = response.data.total || 0

      // 模拟数据
      if (leaveList.value.length === 0) {
        leaveList.value = [
          {
            id: '1',
            leaveType: 'sick',
            startTime: '2025-10-12 08:00',
            endTime: '2025-10-12 18:00',
            duration: '1天',
            reason: '发烧，需要去医院就诊',
            status: 'approved',
            applyTime: '2025-10-11 20:00',
            approveTime: '2025-10-11 21:00',
            approver: '张老师',
            comment: '注意身体，早日康复',
            affectedCourses: ['数据结构', '操作系统'],
            attachments: [
              { id: '1', name: '病假条.jpg' }
            ],
            approvalFlow: [
              { id: '1', user: '学生提交', time: '2025-10-11 20:00', status: 'submit', statusText: '已提交' },
              { id: '2', user: '辅导员审批', time: '2025-10-11 21:00', status: 'approved', statusText: '已批准', comment: '注意身体，早日康复' }
            ]
          },
          {
            id: '2',
            leaveType: 'personal',
            startTime: '2025-10-15 14:00',
            endTime: '2025-10-15 18:00',
            duration: '半天',
            reason: '家里有急事需要处理',
            status: 'pending',
            applyTime: '2025-10-12 10:00',
            affectedCourses: ['计算机网络'],
            attachments: []
          },
          {
            id: '3',
            leaveType: 'competition',
            startTime: '2025-10-08 08:00',
            endTime: '2025-10-09 18:00',
            duration: '2天',
            reason: '参加ACM程序设计竞赛',
            status: 'approved',
            applyTime: '2025-10-05 15:00',
            approveTime: '2025-10-05 16:00',
            approver: '张老师',
            comment: '预祝比赛取得好成绩',
            affectedCourses: ['软件工程', '数据库原理', '编译原理'],
            attachments: [
              { id: '2', name: '参赛证明.pdf' }
            ]
          }
        ]
      }
    }
  } catch (error) {
    console.error('获取请假记录失败:', error)
    ElMessage.error('获取请假记录失败')
  } finally {
    loading.value = false
  }
}

// 显示请假申请对话框
function showLeaveDialog() {
  leaveDialogVisible.value = true
  // 重置表单
  leaveFormRef.value?.resetFields()
  leaveForm.attachments = []
  affectedCourses.value = []
}

// 提交请假申请
async function submitLeaveApplication() {
  if (!leaveFormRef.value) return

  await leaveFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      const response = await attendanceApi.createLeave(leaveForm)

      if (response.code === 200) {
        ElMessage.success('请假申请提交成功，请等待审批')
        leaveDialogVisible.value = false
        fetchLeaveList()
      } else {
        ElMessage.error(response.message || '提交失败')
      }
    } catch (error) {
      ElMessage.error('提交失败，请重试')
    }
  })
}

// 显示请假详情
function showLeaveDetail(leave: any) {
  currentLeave.value = leave
  detailDialogVisible.value = true
}

// 撤销请假
function cancelLeave(leave: any) {
  ElMessageBox.confirm(
    '确定要撤销这条请假申请吗？撤销后不可恢复。',
    '撤销确认',
    {
      confirmButtonText: '确定撤销',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await attendanceApi.cancelLeave(leave.id)

      if (response.code === 200) {
        ElMessage.success('请假申请已撤销')
        fetchLeaveList()
        detailDialogVisible.value = false
      } else {
        ElMessage.error(response.message || '撤销失败')
      }
    } catch (error) {
      ElMessage.error('撤销失败，请重试')
    }
  }).catch(() => {})
}

// 打印请假条
function printLeave(leave: any) {
  ElMessage.info('正在生成请假条...')
  // TODO: 生成PDF并打印
  window.print()
}

// 下载附件
function downloadAttachment(file: any) {
  ElMessage.info(`下载文件: ${file.name}`)
  // TODO: 实现文件下载
}

// 计算请假时长
function calculateDuration() {
  if (!leaveForm.startTime || !leaveForm.endTime) {
    return '请选择时间'
  }

  const start = new Date(leaveForm.startTime).getTime()
  const end = new Date(leaveForm.endTime).getTime()
  const diff = end - start

  if (diff <= 0) {
    return '时间选择错误'
  }

  const hours = diff / (1000 * 60 * 60)
  const days = Math.floor(hours / 24)
  const remainHours = hours % 24

  if (days > 0) {
    return remainHours > 0 ? `${days}天${remainHours}小时` : `${days}天`
  } else {
    return `${hours}小时`
  }
}

// 开始时间变化
async function handleStartTimeChange() {
  if (!leaveForm.startTime || !leaveForm.endTime) return

  // 获取影响的课程
  try {
    const response = await attendanceApi.getAffectedCourses({
      startTime: leaveForm.startTime,
      endTime: leaveForm.endTime
    })

    if (response.code === 200) {
      affectedCourses.value = response.data || []
    }
  } catch (error) {
    console.error('获取影响课程失败:', error)
  }
}

// 禁用开始日期
function disabledStartDate(date: Date) {
  // 不能选择过去的日期
  return date < new Date(new Date().setHours(0, 0, 0, 0))
}

// 禁用结束日期
function disabledEndDate(date: Date) {
  if (!leaveForm.startTime) {
    return date < new Date(new Date().setHours(0, 0, 0, 0))
  }
  return date < new Date(leaveForm.startTime)
}

// 筛选变化
function handleFilterChange() {
  currentPage.value = 1
  fetchLeaveList()
}

// 分页变化
function handleSizeChange(val: number) {
  pageSize.value = val
  currentPage.value = 1
  fetchLeaveList()
}

function handlePageChange(val: number) {
  currentPage.value = val
  fetchLeaveList()
}

// 获取请假类型标签
function getLeaveTypeTag(type: string) {
  const tags: Record<string, string> = {
    sick: 'danger',
    personal: 'warning',
    family: 'danger',
    competition: 'success',
    other: 'info'
  }
  return tags[type] || 'info'
}

// 获取请假类型文本
function getLeaveTypeText(type: string) {
  const texts: Record<string, string> = {
    sick: '病假',
    personal: '事假',
    family: '家庭紧急',
    competition: '比赛活动',
    other: '其他'
  }
  return texts[type] || type
}

// 获取状态类型
function getStatusType(status: string) {
  const types: Record<string, string> = {
    pending: 'warning',
    approved: 'success',
    rejected: 'danger',
    cancelled: 'info'
  }
  return types[status] || 'info'
}

// 获取状态文本
function getStatusText(status: string) {
  const texts: Record<string, string> = {
    pending: '待审批',
    approved: '已批准',
    rejected: '已驳回',
    cancelled: '已撤销'
  }
  return texts[status] || status
}

// 获取流程颜色
function getFlowColor(status: string) {
  const colors: Record<string, string> = {
    submit: '#409EFF',
    approved: '#67C23A',
    rejected: '#F56C6C',
    pending: '#E6A23C'
  }
  return colors[status] || '#909399'
}

// 获取流程标签类型
function getFlowTagType(status: string) {
  const types: Record<string, string> = {
    submit: 'primary',
    approved: 'success',
    rejected: 'danger',
    pending: 'warning'
  }
  return types[status] || 'info'
}

// 组件挂载
onMounted(() => {
  fetchLeaveList()
})
</script>

<style lang="scss" scoped>
.leave-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

// 快速操作
.quick-actions {
  margin-bottom: 20px;

  .action-card {
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.1);
    }

    .action-content {
      display: flex;
      align-items: center;
      gap: 20px;
      padding: 10px 0;

      .action-info {
        h3 {
          font-size: 18px;
          margin: 0 0 5px 0;
        }

        p {
          margin: 0;
          color: #909399;
          font-size: 14px;
        }
      }
    }
  }
}

// 请假列表卡片
.leave-list-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-actions {
      display: flex;
      gap: 10px;
    }
  }

  .leave-time {
    display: flex;
    align-items: center;
    gap: 5px;

    .separator {
      color: #909399;
    }
  }

  .leave-duration {
    margin-top: 5px;
  }

  .leave-expand {
    padding: 20px;

    .approval-flow {
      margin-top: 20px;
      padding-top: 20px;
      border-top: 1px solid #ebeef5;

      h4 {
        font-size: 16px;
        margin-bottom: 15px;
      }

      .flow-content {
        .flow-user {
          font-weight: 600;
          margin-right: 10px;
        }

        .flow-comment {
          margin-top: 5px;
          color: #909399;
          font-size: 14px;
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

// 申请对话框
.affected-courses {
  padding: 10px;
  background: #fef0f0;
  border-radius: 4px;
}

.no-courses {
  color: #909399;
}

// 详情对话框
.leave-detail {
  .detail-actions {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;
    text-align: center;
  }
}

// 响应式
@media screen and (max-width: 768px) {
  .leave-container {
    padding: 10px;
  }

  .quick-actions {
    .el-col {
      margin-bottom: 10px;
    }
  }
}
</style>
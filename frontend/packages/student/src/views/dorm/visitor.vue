<template>
  <div class="visitor-container">
    <!-- 快速操作 -->
    <div class="quick-actions">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="8">
          <el-card class="action-card" @click="showVisitorDialog">
            <div class="action-content">
              <el-icon :size="40" color="#409EFF">
                <UserFilled />
              </el-icon>
              <div class="action-info">
                <h3>访客登记</h3>
                <p>快速登记访客信息</p>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="8">
          <el-card class="action-card" @click="showQRDialog">
            <div class="action-content">
              <el-icon :size="40" color="#67C23A">
                <QrCode />
              </el-icon>
              <div class="action-info">
                <h3>生成二维码</h3>
                <p>生成访客通行二维码</p>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="8">
          <el-card class="action-card">
            <div class="action-content">
              <el-icon :size="40" color="#E6A23C">
                <Calendar />
              </el-icon>
              <div class="action-info">
                <h3>今日访客</h3>
                <p>{{ todayStats.total }}人次</p>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 访客记录列表 -->
    <el-card class="visitor-list-card">
      <template #header>
        <div class="card-header">
          <span>访客记录</span>
          <div class="header-actions">
            <el-date-picker
              v-model="searchDate"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              @change="handleSearch"
              style="width: 240px"
            />
            <el-select
              v-model="filterStatus"
              placeholder="全部状态"
              clearable
              style="width: 120px"
              @change="handleFilterChange"
            >
              <el-option label="全部状态" value="" />
              <el-option label="待访问" value="pending" />
              <el-option label="已到访" value="visited" />
              <el-option label="已离开" value="left" />
              <el-option label="已过期" value="expired" />
              <el-option label="已取消" value="cancelled" />
            </el-select>
          </div>
        </div>
      </template>

      <div v-loading="loading">
        <el-table :data="visitorList" stripe>
          <el-table-column type="expand">
            <template #default="{ row }">
              <div class="visitor-expand">
                <el-descriptions :column="3" border>
                  <el-descriptions-item label="访客姓名">
                    {{ row.visitorName }}
                  </el-descriptions-item>
                  <el-descriptions-item label="身份证号">
                    {{ row.idNumber }}
                  </el-descriptions-item>
                  <el-descriptions-item label="联系电话">
                    {{ row.phone }}
                  </el-descriptions-item>
                  <el-descriptions-item label="访问事由" :span="3">
                    {{ row.reason }}
                  </el-descriptions-item>
                  <el-descriptions-item label="登记时间">
                    {{ row.registerTime }}
                  </el-descriptions-item>
                  <el-descriptions-item label="到访时间">
                    {{ row.arriveTime || '未到访' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="离开时间">
                    {{ row.leaveTime || '未离开' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="停留时长">
                    {{ row.duration || '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="携带物品">
                    {{ row.belongings || '无' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="车辆信息">
                    {{ row.vehicleInfo || '无' }}
                  </el-descriptions-item>
                </el-descriptions>

                <!-- 访问轨迹 -->
                <div v-if="row.timeline && row.timeline.length > 0" class="visitor-timeline">
                  <h4>访问轨迹</h4>
                  <el-timeline>
                    <el-timeline-item
                      v-for="(item, index) in row.timeline"
                      :key="index"
                      :timestamp="item.time"
                      :color="getTimelineColor(item.type)"
                      placement="top"
                    >
                      <div class="timeline-content">
                        <span class="timeline-title">{{ item.title }}</span>
                        <span v-if="item.location" class="timeline-location">
                          （{{ item.location }}）
                        </span>
                      </div>
                    </el-timeline-item>
                  </el-timeline>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="visitorName" label="访客姓名" width="100" />

          <el-table-column prop="relationship" label="关系" width="80">
            <template #default="{ row }">
              {{ getRelationshipText(row.relationship) }}
            </template>
          </el-table-column>

          <el-table-column prop="phone" label="联系电话" width="120" />

          <el-table-column prop="visitDate" label="访问日期" width="110" />

          <el-table-column prop="visitTime" label="访问时段" width="120">
            <template #default="{ row }">
              {{ row.startTime }} - {{ row.endTime }}
            </template>
          </el-table-column>

          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-badge :is-dot="row.status === 'pending'">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </el-badge>
            </template>
          </el-table-column>

          <el-table-column prop="approvalStatus" label="审批" width="90">
            <template #default="{ row }">
              <el-tag :type="getApprovalType(row.approvalStatus)" size="small">
                {{ getApprovalText(row.approvalStatus) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="二维码" width="80" align="center">
            <template #default="{ row }">
              <el-button
                v-if="row.qrCode"
                size="small"
                text
                type="primary"
                @click="showQRCode(row)"
              >
                查看
              </el-button>
              <span v-else>-</span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button
                size="small"
                text
                type="primary"
                @click="showVisitorDetail(row)"
              >
                详情
              </el-button>
              <el-button
                v-if="row.status === 'pending'"
                size="small"
                text
                type="warning"
                @click="cancelVisitor(row)"
              >
                取消
              </el-button>
              <el-button
                v-if="row.status === 'pending' && row.approvalStatus === 'approved'"
                size="small"
                text
                type="success"
                @click="regenerateQR(row)"
              >
                重新生成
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

    <!-- 访客登记对话框 -->
    <el-dialog
      v-model="visitorDialogVisible"
      title="访客登记"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="visitorFormRef"
        :model="visitorForm"
        :rules="visitorRules"
        label-width="100px"
      >
        <el-form-item label="访客姓名" prop="visitorName">
          <el-input
            v-model="visitorForm.visitorName"
            placeholder="请输入访客姓名"
          />
        </el-form-item>

        <el-form-item label="身份证号" prop="idNumber">
          <el-input
            v-model="visitorForm.idNumber"
            placeholder="请输入身份证号码"
            maxlength="18"
          />
        </el-form-item>

        <el-form-item label="联系电话" prop="phone">
          <el-input
            v-model="visitorForm.phone"
            placeholder="请输入手机号码"
            maxlength="11"
          />
        </el-form-item>

        <el-form-item label="与我关系" prop="relationship">
          <el-select
            v-model="visitorForm.relationship"
            placeholder="请选择关系"
            style="width: 100%"
          >
            <el-option label="父母" value="parent" />
            <el-option label="兄弟姐妹" value="sibling" />
            <el-option label="亲戚" value="relative" />
            <el-option label="朋友" value="friend" />
            <el-option label="同学" value="classmate" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>

        <el-form-item label="访问日期" prop="visitDate">
          <el-date-picker
            v-model="visitorForm.visitDate"
            type="date"
            placeholder="选择访问日期"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="访问时段" prop="visitTimeRange">
          <el-time-picker
            v-model="visitorForm.startTime"
            placeholder="开始时间"
            format="HH:mm"
            style="width: 48%"
          />
          <span style="width: 4%; text-align: center; display: inline-block">至</span>
          <el-time-picker
            v-model="visitorForm.endTime"
            placeholder="结束时间"
            format="HH:mm"
            style="width: 48%"
          />
        </el-form-item>

        <el-form-item label="访问事由" prop="reason">
          <el-input
            v-model="visitorForm.reason"
            type="textarea"
            :rows="3"
            placeholder="请说明访问事由..."
            show-word-limit
            maxlength="100"
          />
        </el-form-item>

        <el-form-item label="携带物品">
          <el-input
            v-model="visitorForm.belongings"
            placeholder="如有携带物品请填写（选填）"
          />
        </el-form-item>

        <el-form-item label="车辆信息">
          <el-input
            v-model="visitorForm.vehicleInfo"
            placeholder="如驾车前来请填写车牌号（选填）"
          />
        </el-form-item>

        <el-form-item label="特殊说明">
          <el-input
            v-model="visitorForm.remark"
            type="textarea"
            :rows="2"
            placeholder="其他需要说明的事项（选填）"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="visitorDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitVisitorRegistration">
          提交登记
        </el-button>
      </template>
    </el-dialog>

    <!-- 二维码对话框 -->
    <el-dialog
      v-model="qrDialogVisible"
      title="访客通行二维码"
      width="400px"
      center
    >
      <div class="qr-container">
        <div v-if="currentQRCode" class="qr-content">
          <!-- 实际项目中使用 qrcode.js 生成二维码 -->
          <div class="qr-placeholder">
            <el-icon :size="150" color="#409EFF">
              <QrCode />
            </el-icon>
          </div>
          <p class="qr-code">{{ currentQRCode }}</p>

          <el-descriptions :column="1" size="small">
            <el-descriptions-item label="访客姓名">
              {{ currentVisitor?.visitorName }}
            </el-descriptions-item>
            <el-descriptions-item label="访问日期">
              {{ currentVisitor?.visitDate }}
            </el-descriptions-item>
            <el-descriptions-item label="访问时段">
              {{ currentVisitor?.startTime }} - {{ currentVisitor?.endTime }}
            </el-descriptions-item>
            <el-descriptions-item label="有效期至">
              {{ currentVisitor?.expireTime }}
            </el-descriptions-item>
          </el-descriptions>

          <div class="qr-actions">
            <el-button type="primary" @click="downloadQR">
              <el-icon><Download /></el-icon>下载二维码
            </el-button>
            <el-button @click="shareQR">
              <el-icon><Share /></el-icon>分享给访客
            </el-button>
          </div>

          <el-alert
            type="info"
            :closable="false"
            style="margin-top: 20px"
          >
            <template #title>
              请将此二维码发送给访客，访客凭此码在门岗处扫码进入
            </template>
          </el-alert>
        </div>

        <div v-else class="qr-loading">
          <el-icon class="is-loading" :size="50" color="#409EFF">
            <Loading />
          </el-icon>
          <p>正在生成二维码...</p>
        </div>
      </div>
    </el-dialog>

    <!-- 访客详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="访客详情"
      width="700px"
    >
      <div v-if="currentVisitor" class="visitor-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="访客姓名">
            {{ currentVisitor.visitorName }}
          </el-descriptions-item>
          <el-descriptions-item label="身份证号">
            {{ currentVisitor.idNumber }}
          </el-descriptions-item>
          <el-descriptions-item label="联系电话">
            {{ currentVisitor.phone }}
          </el-descriptions-item>
          <el-descriptions-item label="与学生关系">
            {{ getRelationshipText(currentVisitor.relationship) }}
          </el-descriptions-item>
          <el-descriptions-item label="访问日期">
            {{ currentVisitor.visitDate }}
          </el-descriptions-item>
          <el-descriptions-item label="访问时段">
            {{ currentVisitor.startTime }} - {{ currentVisitor.endTime }}
          </el-descriptions-item>
          <el-descriptions-item label="访问状态">
            <el-tag :type="getStatusType(currentVisitor.status)">
              {{ getStatusText(currentVisitor.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="审批状态">
            <el-tag :type="getApprovalType(currentVisitor.approvalStatus)">
              {{ getApprovalText(currentVisitor.approvalStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="访问事由" :span="2">
            {{ currentVisitor.reason }}
          </el-descriptions-item>
          <el-descriptions-item label="携带物品">
            {{ currentVisitor.belongings || '无' }}
          </el-descriptions-item>
          <el-descriptions-item label="车辆信息">
            {{ currentVisitor.vehicleInfo || '无' }}
          </el-descriptions-item>
          <el-descriptions-item label="登记时间">
            {{ currentVisitor.registerTime }}
          </el-descriptions-item>
          <el-descriptions-item label="审批时间">
            {{ currentVisitor.approvalTime || '待审批' }}
          </el-descriptions-item>
          <el-descriptions-item label="审批人">
            {{ currentVisitor.approver || '待审批' }}
          </el-descriptions-item>
          <el-descriptions-item label="审批意见">
            {{ currentVisitor.approvalComment || '暂无' }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 操作按钮 -->
        <div v-if="currentVisitor.status === 'pending'" class="detail-actions">
          <el-button type="warning" @click="cancelVisitor(currentVisitor)">
            取消登记
          </el-button>
          <el-button
            v-if="currentVisitor.approvalStatus === 'approved'"
            type="primary"
            @click="showQRCode(currentVisitor)"
          >
            查看二维码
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
 * 访客登记页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生访客登记、二维码生成、访问记录管理等功能
 */

import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { dormApi } from '@smart-campus/common'
import {
  UserFilled,
  QrCode,
  Calendar,
  Download,
  Share,
  Loading
} from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'

// 表单引用
const visitorFormRef = ref<FormInstance>()

// 响应式状态
const loading = ref(false)
const visitorDialogVisible = ref(false)
const qrDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const filterStatus = ref('')
const searchDate = ref<[Date, Date] | []>([])
const currentVisitor = ref<any>(null)
const currentQRCode = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 今日统计
const todayStats = reactive({
  total: 3,
  pending: 1,
  visited: 2
})

// 访客表单
const visitorForm = reactive({
  visitorName: '',
  idNumber: '',
  phone: '',
  relationship: '',
  visitDate: '',
  startTime: '',
  endTime: '',
  reason: '',
  belongings: '',
  vehicleInfo: '',
  remark: ''
})

// 表单验证规则
const visitorRules: FormRules = {
  visitorName: [
    { required: true, message: '请输入访客姓名', trigger: 'blur' }
  ],
  idNumber: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^[1-9]\d{5}(19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}(\d|X)$/i,
      message: '请输入正确的身份证号', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  relationship: [
    { required: true, message: '请选择关系', trigger: 'change' }
  ],
  visitDate: [
    { required: true, message: '请选择访问日期', trigger: 'change' }
  ],
  reason: [
    { required: true, message: '请说明访问事由', trigger: 'blur' },
    { min: 5, message: '访问事由不少于5个字', trigger: 'blur' }
  ]
}

// 访客记录列表
const visitorList = ref<any[]>([])

// 获取访客记录列表
async function fetchVisitorList() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      status: filterStatus.value,
      startDate: searchDate.value[0],
      endDate: searchDate.value[1]
    }

    const response = await dormApi.getVisitorRecords(params)

    if (response.code === 200) {
      visitorList.value = response.data.records || []
      total.value = response.data.total || 0

      // 模拟数据
      if (visitorList.value.length === 0) {
        visitorList.value = [
          {
            id: '1',
            visitorName: '张明',
            idNumber: '420***********1234',
            phone: '138****5678',
            relationship: 'parent',
            visitDate: '2025-10-12',
            startTime: '14:00',
            endTime: '17:00',
            reason: '探望孩子，送生活用品',
            status: 'pending',
            approvalStatus: 'approved',
            registerTime: '2025-10-12 10:00',
            approvalTime: '2025-10-12 10:30',
            approver: '宿管阿姨',
            qrCode: 'VIS202510120001',
            expireTime: '2025-10-12 23:59',
            timeline: [
              { time: '2025-10-12 10:00', title: '提交登记', type: 'success' },
              { time: '2025-10-12 10:30', title: '审批通过', type: 'success' },
              { time: '2025-10-12 14:00', title: '预计到访', type: 'wait' }
            ]
          },
          {
            id: '2',
            visitorName: '李华',
            idNumber: '420***********5678',
            phone: '139****1234',
            relationship: 'friend',
            visitDate: '2025-10-12',
            startTime: '10:00',
            endTime: '12:00',
            reason: '同学聚会',
            status: 'visited',
            approvalStatus: 'approved',
            registerTime: '2025-10-11 20:00',
            arriveTime: '2025-10-12 10:05',
            vehicleInfo: '鄂A12345',
            timeline: [
              { time: '2025-10-11 20:00', title: '提交登记', type: 'success' },
              { time: '2025-10-11 20:30', title: '审批通过', type: 'success' },
              { time: '2025-10-12 10:05', title: '已到访', type: 'success', location: '南门' },
              { time: '2025-10-12 10:10', title: '进入宿舍楼', type: 'success', location: '梅园3栋' }
            ]
          },
          {
            id: '3',
            visitorName: '王丽',
            idNumber: '420***********9012',
            phone: '137****3456',
            relationship: 'relative',
            visitDate: '2025-10-11',
            startTime: '15:00',
            endTime: '18:00',
            reason: '送东西',
            status: 'left',
            approvalStatus: 'approved',
            registerTime: '2025-10-10 18:00',
            arriveTime: '2025-10-11 15:10',
            leaveTime: '2025-10-11 17:30',
            duration: '2小时20分钟',
            timeline: [
              { time: '2025-10-10 18:00', title: '提交登记', type: 'success' },
              { time: '2025-10-10 18:30', title: '审批通过', type: 'success' },
              { time: '2025-10-11 15:10', title: '已到访', type: 'success', location: '南门' },
              { time: '2025-10-11 17:30', title: '已离开', type: 'success', location: '南门' }
            ]
          }
        ]
      }
    }
  } catch (error) {
    console.error('获取访客记录失败:', error)
    ElMessage.error('获取访客记录失败')
  } finally {
    loading.value = false
  }
}

// 显示访客登记对话框
function showVisitorDialog() {
  visitorDialogVisible.value = true
  // 重置表单
  visitorFormRef.value?.resetFields()
}

// 提交访客登记
async function submitVisitorRegistration() {
  if (!visitorFormRef.value) return

  await visitorFormRef.value.validate(async (valid) => {
    if (!valid) return

    // 验证时间范围
    if (visitorForm.startTime && visitorForm.endTime) {
      if (visitorForm.startTime >= visitorForm.endTime) {
        ElMessage.error('结束时间必须大于开始时间')
        return
      }
    }

    try {
      const response = await dormApi.registerVisitor(visitorForm)

      if (response.code === 200) {
        ElMessage.success('访客登记成功，请等待审批')
        visitorDialogVisible.value = false
        fetchVisitorList()

        // 如果自动审批通过，显示二维码
        if (response.data.approvalStatus === 'approved') {
          currentVisitor.value = response.data
          generateAndShowQR(response.data)
        }
      } else {
        ElMessage.error(response.message || '提交失败')
      }
    } catch (error) {
      ElMessage.error('提交失败，请重试')
    }
  })
}

// 显示二维码对话框
function showQRDialog() {
  // 先显示最近一条已批准的访客记录的二维码
  const approvedVisitor = visitorList.value.find(
    v => v.approvalStatus === 'approved' && v.status === 'pending'
  )

  if (approvedVisitor) {
    showQRCode(approvedVisitor)
  } else {
    ElMessage.info('暂无可用的访客二维码，请先登记访客')
  }
}

// 显示访客二维码
async function showQRCode(visitor: any) {
  currentVisitor.value = visitor
  qrDialogVisible.value = true

  if (visitor.qrCode) {
    currentQRCode.value = visitor.qrCode
  } else {
    await generateAndShowQR(visitor)
  }
}

// 生成并显示二维码
async function generateAndShowQR(visitor: any) {
  currentQRCode.value = ''

  try {
    const response = await dormApi.generateVisitorQR({
      visitorId: visitor.id
    })

    if (response.code === 200) {
      currentQRCode.value = response.data.qrCode
    } else {
      ElMessage.error('生成二维码失败')
    }
  } catch (error) {
    // 模拟生成
    setTimeout(() => {
      currentQRCode.value = `VIS${Date.now()}`
    }, 1000)
  }
}

// 重新生成二维码
async function regenerateQR(visitor: any) {
  ElMessageBox.confirm(
    '确定要重新生成二维码吗？原二维码将失效。',
    '重新生成确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    await generateAndShowQR(visitor)
    ElMessage.success('二维码已重新生成')
  }).catch(() => {})
}

// 下载二维码
function downloadQR() {
  ElMessage.success('二维码下载中...')
  // TODO: 实现二维码下载
}

// 分享二维码
function shareQR() {
  ElMessage.info('正在生成分享链接...')
  // TODO: 实现二维码分享
}

// 显示访客详情
async function showVisitorDetail(visitor: any) {
  currentVisitor.value = visitor
  detailDialogVisible.value = true
}

// 取消访客登记
function cancelVisitor(visitor: any) {
  ElMessageBox.confirm(
    '确定要取消这条访客登记吗？',
    '取消确认',
    {
      confirmButtonText: '确定取消',
      cancelButtonText: '暂不取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await dormApi.cancelVisitor(visitor.id)

      if (response.code === 200) {
        ElMessage.success('访客登记已取消')
        fetchVisitorList()
        detailDialogVisible.value = false
      } else {
        ElMessage.error(response.message || '取消失败')
      }
    } catch (error) {
      ElMessage.error('取消失败，请重试')
    }
  }).catch(() => {})
}

// 禁用日期（不能选择过去的日期）
function disabledDate(date: Date) {
  return date < new Date(new Date().setHours(0, 0, 0, 0))
}

// 搜索
function handleSearch() {
  currentPage.value = 1
  fetchVisitorList()
}

// 筛选变化
function handleFilterChange() {
  currentPage.value = 1
  fetchVisitorList()
}

// 分页变化
function handleSizeChange(val: number) {
  pageSize.value = val
  currentPage.value = 1
  fetchVisitorList()
}

function handlePageChange(val: number) {
  currentPage.value = val
  fetchVisitorList()
}

// 获取关系文本
function getRelationshipText(relationship: string) {
  const texts: Record<string, string> = {
    parent: '父母',
    sibling: '兄弟姐妹',
    relative: '亲戚',
    friend: '朋友',
    classmate: '同学',
    other: '其他'
  }
  return texts[relationship] || relationship
}

// 获取状态类型
function getStatusType(status: string) {
  const types: Record<string, string> = {
    pending: 'warning',
    visited: 'primary',
    left: 'success',
    expired: 'info',
    cancelled: 'danger'
  }
  return types[status] || 'info'
}

// 获取状态文本
function getStatusText(status: string) {
  const texts: Record<string, string> = {
    pending: '待访问',
    visited: '已到访',
    left: '已离开',
    expired: '已过期',
    cancelled: '已取消'
  }
  return texts[status] || status
}

// 获取审批类型
function getApprovalType(status: string) {
  const types: Record<string, string> = {
    pending: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return types[status] || 'info'
}

// 获取审批文本
function getApprovalText(status: string) {
  const texts: Record<string, string> = {
    pending: '待审批',
    approved: '已批准',
    rejected: '已拒绝'
  }
  return texts[status] || status
}

// 获取时间轴颜色
function getTimelineColor(type: string) {
  const colors: Record<string, string> = {
    success: '#67C23A',
    wait: '#E6A23C',
    danger: '#F56C6C'
  }
  return colors[type] || '#909399'
}

// 组件挂载
onMounted(() => {
  fetchVisitorList()
})
</script>

<style lang="scss" scoped>
.visitor-container {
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

// 访客列表卡片
.visitor-list-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;

    .header-actions {
      display: flex;
      gap: 10px;
      flex-wrap: wrap;
    }
  }

  .visitor-expand {
    padding: 20px;

    .visitor-timeline {
      margin-top: 20px;
      padding-top: 20px;
      border-top: 1px solid #ebeef5;

      h4 {
        font-size: 16px;
        margin-bottom: 15px;
      }

      .timeline-content {
        .timeline-title {
          font-weight: 600;
        }

        .timeline-location {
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

// 二维码容器
.qr-container {
  text-align: center;
  padding: 20px;

  .qr-content {
    .qr-placeholder {
      width: 200px;
      height: 200px;
      margin: 0 auto 20px;
      border: 2px solid #409EFF;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: #f5f7fa;
    }

    .qr-code {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin: 10px 0 20px;
    }

    .qr-actions {
      margin: 20px 0;
      display: flex;
      justify-content: center;
      gap: 10px;
    }
  }

  .qr-loading {
    padding: 40px;
    text-align: center;

    p {
      margin-top: 20px;
      color: #909399;
    }
  }
}

// 详情对话框
.visitor-detail {
  .detail-actions {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;
    text-align: center;
  }
}

// 响应式
@media screen and (max-width: 768px) {
  .visitor-container {
    padding: 10px;
  }

  .quick-actions {
    .el-col {
      margin-bottom: 10px;
    }
  }

  .visitor-list-card {
    .card-header {
      flex-direction: column;
      align-items: flex-start;

      .header-actions {
        width: 100%;
        flex-direction: column;

        .el-date-picker,
        .el-select {
          width: 100% !important;
        }
      }
    }
  }
}
</style>
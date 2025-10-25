<template>
  <div class="payment-container">
    <!-- 顶部统计 -->
    <div class="statistics-header">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="累计缴费" :value="statistics.totalAmount">
              <template #prefix>￥</template>
              <template #suffix>元</template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="本年缴费" :value="statistics.yearAmount">
              <template #prefix>￥</template>
              <template #suffix>元</template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="本月缴费" :value="statistics.monthAmount">
              <template #prefix>￥</template>
              <template #suffix>元</template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="缴费次数" :value="statistics.count">
              <template #suffix>次</template>
            </el-statistic>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 缴费记录列表 -->
    <el-card class="payment-list-card">
      <template #header>
        <div class="card-header">
          <span>缴费记录</span>
          <div class="header-actions">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              @change="handleDateChange"
              style="width: 240px"
            />
            <el-select
              v-model="filterType"
              placeholder="缴费类型"
              clearable
              style="width: 120px"
              @change="handleFilterChange"
            >
              <el-option label="全部类型" value="" />
              <el-option label="学费" value="tuition" />
              <el-option label="住宿费" value="accommodation" />
              <el-option label="教材费" value="textbook" />
              <el-option label="考试费" value="exam" />
              <el-option label="其他" value="other" />
            </el-select>
            <el-select
              v-model="filterStatus"
              placeholder="支付状态"
              clearable
              style="width: 120px"
              @change="handleFilterChange"
            >
              <el-option label="全部状态" value="" />
              <el-option label="支付成功" value="success" />
              <el-option label="处理中" value="pending" />
              <el-option label="支付失败" value="failed" />
              <el-option label="已退款" value="refunded" />
            </el-select>
            <el-button type="primary" @click="exportPayments">
              <el-icon><Download /></el-icon>导出记录
            </el-button>
          </div>
        </div>
      </template>

      <div v-loading="loading">
        <el-table :data="paymentList" stripe>
          <el-table-column type="expand">
            <template #default="{ row }">
              <div class="payment-expand">
                <el-descriptions :column="3" border>
                  <el-descriptions-item label="交易流水号">
                    {{ row.transactionNo }}
                  </el-descriptions-item>
                  <el-descriptions-item label="账单编号">
                    {{ row.billNo }}
                  </el-descriptions-item>
                  <el-descriptions-item label="学年学期">
                    {{ row.academicYear }} {{ row.semester }}
                  </el-descriptions-item>
                  <el-descriptions-item label="缴费项目" :span="3">
                    {{ row.items }}
                  </el-descriptions-item>
                  <el-descriptions-item label="支付账号">
                    {{ row.payAccount }}
                  </el-descriptions-item>
                  <el-descriptions-item label="收款账号">
                    {{ row.receiveAccount }}
                  </el-descriptions-item>
                  <el-descriptions-item label="手续费">
                    ￥{{ row.fee || 0 }}
                  </el-descriptions-item>
                  <el-descriptions-item label="备注" :span="3">
                    {{ row.remark || '无' }}
                  </el-descriptions-item>
                </el-descriptions>

                <!-- 退款信息 -->
                <div v-if="row.refundInfo" class="refund-info">
                  <h4>退款信息</h4>
                  <el-descriptions :column="2" border size="small">
                    <el-descriptions-item label="退款金额">
                      ￥{{ row.refundInfo.amount }}
                    </el-descriptions-item>
                    <el-descriptions-item label="退款时间">
                      {{ row.refundInfo.time }}
                    </el-descriptions-item>
                    <el-descriptions-item label="退款原因" :span="2">
                      {{ row.refundInfo.reason }}
                    </el-descriptions-item>
                  </el-descriptions>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="paymentNo" label="缴费编号" width="160" />

          <el-table-column prop="paymentTime" label="缴费时间" width="160">
            <template #default="{ row }">
              {{ formatDateTime(row.paymentTime) }}
            </template>
          </el-table-column>

          <el-table-column prop="type" label="缴费类型" width="100">
            <template #default="{ row }">
              <el-tag :type="getTypeTagType(row.type)">
                {{ getTypeText(row.type) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="amount" label="缴费金额" width="120">
            <template #default="{ row }">
              <span style="font-weight: 600; color: #F56C6C">￥{{ row.amount }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="method" label="支付方式" width="120">
            <template #default="{ row }">
              <div class="payment-method">
                <el-icon v-if="row.method === 'alipay'" color="#1677FF" :size="20">
                  <AlipayCircleFilled />
                </el-icon>
                <el-icon v-else-if="row.method === 'wechat'" color="#07C160" :size="20">
                  <WechatFilled />
                </el-icon>
                <el-icon v-else color="#409EFF" :size="20">
                  <CreditCard />
                </el-icon>
                <span>{{ getMethodText(row.method) }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="status" label="支付状态" width="100">
            <template #default="{ row }">
              <el-badge :is-dot="row.status === 'pending'">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </el-badge>
            </template>
          </el-table-column>

          <el-table-column prop="operator" label="操作人" width="100" />

          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button
                size="small"
                text
                type="primary"
                @click="showPaymentDetail(row)"
              >
                详情
              </el-button>
              <el-button
                v-if="row.status === 'success'"
                size="small"
                text
                @click="viewReceipt(row)"
              >
                凭证
              </el-button>
              <el-button
                v-if="row.status === 'success' && !row.hasInvoice"
                size="small"
                text
                @click="applyInvoice(row)"
              >
                开票
              </el-button>
              <el-button
                v-if="canRefund(row)"
                size="small"
                text
                type="warning"
                @click="applyRefund(row)"
              >
                退款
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

    <!-- 缴费详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="缴费详情"
      width="700px"
    >
      <div v-if="currentPayment" class="payment-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="缴费编号">
            {{ currentPayment.paymentNo }}
          </el-descriptions-item>
          <el-descriptions-item label="交易流水号">
            {{ currentPayment.transactionNo }}
          </el-descriptions-item>
          <el-descriptions-item label="账单编号">
            {{ currentPayment.billNo }}
          </el-descriptions-item>
          <el-descriptions-item label="学年学期">
            {{ currentPayment.academicYear }} {{ currentPayment.semester }}
          </el-descriptions-item>
          <el-descriptions-item label="缴费时间">
            {{ currentPayment.paymentTime }}
          </el-descriptions-item>
          <el-descriptions-item label="完成时间">
            {{ currentPayment.completeTime || '处理中' }}
          </el-descriptions-item>
          <el-descriptions-item label="缴费类型">
            {{ getTypeText(currentPayment.type) }}
          </el-descriptions-item>
          <el-descriptions-item label="缴费金额">
            <span style="color: #F56C6C; font-size: 18px; font-weight: 600">
              ￥{{ currentPayment.amount }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="支付方式">
            {{ getMethodText(currentPayment.method) }}
          </el-descriptions-item>
          <el-descriptions-item label="支付状态">
            <el-tag :type="getStatusType(currentPayment.status)">
              {{ getStatusText(currentPayment.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="缴费项目" :span="2">
            {{ currentPayment.items }}
          </el-descriptions-item>
        </el-descriptions>

        <div v-if="currentPayment.voucher" class="payment-voucher">
          <h4>支付凭证</h4>
          <el-image
            :src="currentPayment.voucher"
            :preview-src-list="[currentPayment.voucher]"
            fit="contain"
            style="width: 100%; max-height: 300px"
          />
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="printReceipt">
          打印凭证
        </el-button>
      </template>
    </el-dialog>

    <!-- 电子凭证对话框 -->
    <el-dialog
      v-model="receiptDialogVisible"
      title="电子缴费凭证"
      width="800px"
    >
      <div class="receipt-container">
        <div class="receipt-content">
          <div class="receipt-header">
            <h2>智慧校园缴费凭证</h2>
            <p>SMART CAMPUS PAYMENT RECEIPT</p>
          </div>

          <div class="receipt-body">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="学生姓名">
                {{ receiptData.studentName }}
              </el-descriptions-item>
              <el-descriptions-item label="学号">
                {{ receiptData.studentNo }}
              </el-descriptions-item>
              <el-descriptions-item label="缴费编号">
                {{ receiptData.paymentNo }}
              </el-descriptions-item>
              <el-descriptions-item label="交易流水号">
                {{ receiptData.transactionNo }}
              </el-descriptions-item>
              <el-descriptions-item label="缴费时间">
                {{ receiptData.paymentTime }}
              </el-descriptions-item>
              <el-descriptions-item label="缴费金额">
                <span style="color: #F56C6C; font-size: 20px; font-weight: 600">
                  ￥{{ receiptData.amount }}
                </span>
              </el-descriptions-item>
              <el-descriptions-item label="大写金额" :span="2">
                {{ convertToChineseAmount(receiptData.amount) }}
              </el-descriptions-item>
              <el-descriptions-item label="缴费项目" :span="2">
                {{ receiptData.items }}
              </el-descriptions-item>
              <el-descriptions-item label="支付方式">
                {{ getMethodText(receiptData.method) }}
              </el-descriptions-item>
              <el-descriptions-item label="操作员">
                {{ receiptData.operator }}
              </el-descriptions-item>
            </el-descriptions>
          </div>

          <div class="receipt-footer">
            <div class="receipt-qrcode">
              <el-icon :size="80" color="#909399">
                <QrCode />
              </el-icon>
              <p>验证码：{{ receiptData.verifyCode }}</p>
            </div>
            <div class="receipt-seal">
              <div class="seal-placeholder">
                财务专用章
              </div>
            </div>
          </div>

          <div class="receipt-notice">
            <p>注意事项：</p>
            <ol>
              <li>本凭证为电子凭证，与纸质凭证具有同等效力</li>
              <li>请妥善保管凭证验证码，用于查验凭证真伪</li>
              <li>如需报销，请下载打印本凭证</li>
            </ol>
          </div>
        </div>
      </div>

      <template #footer>
        <el-button @click="receiptDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="downloadReceipt">
          <el-icon><Download /></el-icon>下载凭证
        </el-button>
        <el-button type="success" @click="printReceipt">
          <el-icon><Printer /></el-icon>打印凭证
        </el-button>
      </template>
    </el-dialog>

    <!-- 申请发票对话框 -->
    <el-dialog
      v-model="invoiceDialogVisible"
      title="申请电子发票"
      width="600px"
    >
      <el-form
        ref="invoiceFormRef"
        :model="invoiceForm"
        :rules="invoiceRules"
        label-width="100px"
      >
        <el-form-item label="发票抬头" prop="title">
          <el-radio-group v-model="invoiceForm.titleType" @change="handleTitleTypeChange">
            <el-radio value="personal">个人</el-radio>
            <el-radio value="company">单位</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item
          v-if="invoiceForm.titleType === 'company'"
          label="单位名称"
          prop="companyName"
        >
          <el-input v-model="invoiceForm.companyName" placeholder="请输入单位名称" />
        </el-form-item>

        <el-form-item
          v-if="invoiceForm.titleType === 'company'"
          label="纳税人识别号"
          prop="taxNo"
        >
          <el-input v-model="invoiceForm.taxNo" placeholder="请输入纳税人识别号" />
        </el-form-item>

        <el-form-item label="接收邮箱" prop="email">
          <el-input v-model="invoiceForm.email" placeholder="请输入接收电子发票的邮箱" />
        </el-form-item>

        <el-form-item label="发票金额">
          <span style="color: #F56C6C; font-size: 18px; font-weight: 600">
            ￥{{ invoicePayment?.amount }}
          </span>
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model="invoiceForm.remark"
            type="textarea"
            :rows="3"
            placeholder="选填"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="invoiceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitInvoiceApplication">
          提交申请
        </el-button>
      </template>
    </el-dialog>

    <!-- 退款申请对话框 -->
    <el-dialog
      v-model="refundDialogVisible"
      title="退款申请"
      width="600px"
    >
      <el-form
        ref="refundFormRef"
        :model="refundForm"
        :rules="refundRules"
        label-width="100px"
      >
        <el-form-item label="缴费编号">
          {{ refundPayment?.paymentNo }}
        </el-form-item>

        <el-form-item label="缴费金额">
          ￥{{ refundPayment?.amount }}
        </el-form-item>

        <el-form-item label="退款金额" prop="amount">
          <el-input-number
            v-model="refundForm.amount"
            :min="0.01"
            :max="refundPayment?.amount"
            :precision="2"
            style="width: 200px"
          />
        </el-form-item>

        <el-form-item label="退款原因" prop="reason">
          <el-select v-model="refundForm.reason" placeholder="请选择退款原因">
            <el-option label="重复缴费" value="duplicate" />
            <el-option label="金额错误" value="wrong_amount" />
            <el-option label="退学" value="dropout" />
            <el-option label="休学" value="suspension" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>

        <el-form-item label="详细说明" prop="description">
          <el-input
            v-model="refundForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细说明退款原因..."
            show-word-limit
            maxlength="200"
          />
        </el-form-item>

        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="refundForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="refundDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRefundApplication">
          提交申请
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 缴费记录页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生查看缴费记录、电子凭证、申请发票、退款申请等功能
 */

import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { financeApi, fileApi } from '@smart-campus/common'
import {
  Download,
  Printer,
  AlipayCircleFilled,
  WechatFilled,
  CreditCard,
  QrCode
} from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'

// 表单引用
const invoiceFormRef = ref<FormInstance>()
const refundFormRef = ref<FormInstance>()

// 响应式状态
const loading = ref(false)
const detailDialogVisible = ref(false)
const receiptDialogVisible = ref(false)
const invoiceDialogVisible = ref(false)
const refundDialogVisible = ref(false)
const dateRange = ref<[Date, Date] | []>([])
const filterType = ref('')
const filterStatus = ref('')
const currentPayment = ref<any>(null)
const invoicePayment = ref<any>(null)
const refundPayment = ref<any>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 统计数据
const statistics = reactive({
  totalAmount: 128500,
  yearAmount: 23200,
  monthAmount: 12800,
  count: 28
})

// 电子凭证数据
const receiptData = reactive({
  studentName: '张三',
  studentNo: '2022010101',
  paymentNo: '',
  transactionNo: '',
  paymentTime: '',
  amount: 0,
  items: '',
  method: '',
  operator: '系统',
  verifyCode: ''
})

// 发票表单
const invoiceForm = reactive({
  titleType: 'personal',
  companyName: '',
  taxNo: '',
  email: '',
  remark: ''
})

// 发票表单验证规则
const invoiceRules: FormRules = {
  companyName: [
    { required: true, message: '请输入单位名称', trigger: 'blur' }
  ],
  taxNo: [
    { required: true, message: '请输入纳税人识别号', trigger: 'blur' },
    { pattern: /^[A-Z0-9]{15,20}$/, message: '请输入正确的纳税人识别号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

// 退款表单
const refundForm = reactive({
  amount: 0,
  reason: '',
  description: '',
  phone: ''
})

// 退款表单验证规则
const refundRules: FormRules = {
  amount: [
    { required: true, message: '请输入退款金额', trigger: 'blur' }
  ],
  reason: [
    { required: true, message: '请选择退款原因', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请详细说明退款原因', trigger: 'blur' },
    { min: 10, message: '说明不少于10个字', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

// 缴费记录列表
const paymentList = ref<any[]>([])

// 获取缴费记录列表
async function fetchPaymentList() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      startDate: dateRange.value[0],
      endDate: dateRange.value[1],
      type: filterType.value,
      status: filterStatus.value
    }

    const response = await financeApi.getPaymentHistory(params)

    if (response.code === 200) {
      paymentList.value = response.data.records || []
      total.value = response.data.total || 0

      // 模拟数据
      if (paymentList.value.length === 0) {
        paymentList.value = [
          {
            id: '1',
            paymentNo: 'PAY202510120001',
            transactionNo: 'ALI202510120945231234',
            billNo: 'SF202509001234',
            academicYear: '2025-2026学年',
            semester: '第一学期',
            paymentTime: '2025-10-12 09:45:23',
            completeTime: '2025-10-12 09:45:35',
            type: 'tuition',
            amount: 3000,
            method: 'alipay',
            status: 'success',
            operator: '张三',
            items: '本科生学费（部分）',
            payAccount: '138****1234',
            receiveAccount: '学校财务账户',
            fee: 0,
            hasInvoice: false
          },
          {
            id: '2',
            paymentNo: 'PAY202509200001',
            transactionNo: 'WX202509201520567890',
            billNo: 'SF202509001234',
            academicYear: '2025-2026学年',
            semester: '第一学期',
            paymentTime: '2025-09-20 15:20:56',
            completeTime: '2025-09-20 15:21:02',
            type: 'tuition',
            amount: 5000,
            method: 'wechat',
            status: 'success',
            operator: '张三',
            items: '本科生学费（部分）',
            payAccount: '微信用户****',
            receiveAccount: '学校财务账户',
            fee: 0,
            hasInvoice: true
          },
          {
            id: '3',
            paymentNo: 'PAY202509050001',
            transactionNo: 'BANK202509051030456789',
            billNo: 'SF202509001234',
            academicYear: '2025-2026学年',
            semester: '第一学期',
            paymentTime: '2025-09-05 10:30:45',
            completeTime: '2025-09-05 10:31:20',
            type: 'accommodation',
            amount: 1200,
            method: 'bank',
            status: 'success',
            operator: '张三',
            items: '4人间住宿费',
            payAccount: '6217****1234',
            receiveAccount: '学校财务账户',
            fee: 2,
            hasInvoice: false
          },
          {
            id: '4',
            paymentNo: 'PAY202508280001',
            transactionNo: 'ALI202508281445678901',
            billNo: 'BK202508001234',
            academicYear: '2025-2026学年',
            semester: '第一学期',
            paymentTime: '2025-08-28 14:45:12',
            type: 'textbook',
            amount: 800,
            method: 'alipay',
            status: 'refunded',
            operator: '张三',
            items: '教材费（预收）',
            refundInfo: {
              amount: 200,
              time: '2025-09-10 10:00:00',
              reason: '部分教材未使用，申请退款'
            }
          },
          {
            id: '5',
            paymentNo: 'PAY202506150001',
            transactionNo: 'WX202506151630234567',
            billNo: 'EX202506001234',
            academicYear: '2024-2025学年',
            semester: '第二学期',
            paymentTime: '2025-06-15 16:30:23',
            type: 'exam',
            amount: 200,
            method: 'wechat',
            status: 'success',
            operator: '张三',
            items: '英语四级考试报名费',
            hasInvoice: true
          }
        ]
      }
    }
  } catch (error) {
    console.error('获取缴费记录失败:', error)
    ElMessage.error('获取缴费记录失败')
  } finally {
    loading.value = false
  }
}

// 显示缴费详情
async function showPaymentDetail(payment: any) {
  try {
    const response = await financeApi.getPaymentDetail(payment.id)

    if (response.code === 200) {
      currentPayment.value = response.data
      detailDialogVisible.value = true
    }
  } catch (error) {
    // 使用当前数据
    currentPayment.value = payment
    detailDialogVisible.value = true
  }
}

// 查看电子凭证
function viewReceipt(payment: any) {
  Object.assign(receiptData, {
    paymentNo: payment.paymentNo,
    transactionNo: payment.transactionNo,
    paymentTime: payment.paymentTime,
    amount: payment.amount,
    items: payment.items,
    method: payment.method,
    verifyCode: generateVerifyCode()
  })
  receiptDialogVisible.value = true
}

// 下载凭证
async function downloadReceipt() {
  try {
    ElMessage.info('正在生成电子凭证...')
    const response = await financeApi.getPaymentReceipt(receiptData.paymentNo)

    if (response.code === 200) {
      // 下载文件
      const link = document.createElement('a')
      link.href = response.data.url
      link.download = `缴费凭证_${receiptData.paymentNo}.pdf`
      link.click()
    }
  } catch (error) {
    ElMessage.error('下载凭证失败')
  }
}

// 打印凭证
function printReceipt() {
  window.print()
  // TODO: 实现打印功能
}

// 申请发票
function applyInvoice(payment: any) {
  invoicePayment.value = payment
  invoiceForm.titleType = 'personal'
  invoiceForm.companyName = ''
  invoiceForm.taxNo = ''
  invoiceForm.email = ''
  invoiceForm.remark = ''
  invoiceDialogVisible.value = true
}

// 提交发票申请
async function submitInvoiceApplication() {
  if (!invoiceFormRef.value) return

  await invoiceFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      const response = await financeApi.applyInvoice({
        paymentId: invoicePayment.value.id,
        ...invoiceForm
      })

      if (response.code === 200) {
        ElMessage.success('发票申请已提交，将发送至您的邮箱')
        invoiceDialogVisible.value = false

        // 更新状态
        invoicePayment.value.hasInvoice = true
        fetchPaymentList()
      } else {
        ElMessage.error(response.message || '申请失败')
      }
    } catch (error) {
      ElMessage.error('申请失败，请重试')
    }
  })
}

// 申请退款
function applyRefund(payment: any) {
  refundPayment.value = payment
  refundForm.amount = payment.amount
  refundForm.reason = ''
  refundForm.description = ''
  refundForm.phone = ''
  refundDialogVisible.value = true
}

// 提交退款申请
async function submitRefundApplication() {
  if (!refundFormRef.value) return

  await refundFormRef.value.validate(async (valid) => {
    if (!valid) return

    ElMessageBox.confirm(
      '确定要申请退款吗？退款预计3-7个工作日到账。',
      '退款确认',
      {
        confirmButtonText: '确定申请',
        cancelButtonText: '取消',
        type: 'warning'
      }
    ).then(async () => {
      try {
        const response = await financeApi.applyRefund({
          paymentId: refundPayment.value.id,
          ...refundForm
        })

        if (response.code === 200) {
          ElMessage.success('退款申请已提交，请耐心等待审核')
          refundDialogVisible.value = false
          fetchPaymentList()
        } else {
          ElMessage.error(response.message || '申请失败')
        }
      } catch (error) {
        ElMessage.error('申请失败，请重试')
      }
    }).catch(() => {})
  })
}

// 导出缴费记录
async function exportPayments() {
  try {
    ElMessage.info('正在导出缴费记录...')
    const response = await financeApi.exportPayments({
      startDate: dateRange.value[0],
      endDate: dateRange.value[1],
      type: filterType.value,
      status: filterStatus.value
    })

    if (response.code === 200) {
      // 下载Excel文件
      const link = document.createElement('a')
      link.href = response.data.url
      link.download = `缴费记录_${new Date().toLocaleDateString()}.xlsx`
      link.click()
      ElMessage.success('导出成功')
    }
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

// 处理抬头类型变化
function handleTitleTypeChange(val: string) {
  if (val === 'personal') {
    invoiceForm.companyName = ''
    invoiceForm.taxNo = ''
  }
}

// 日期变化
function handleDateChange() {
  currentPage.value = 1
  fetchPaymentList()
}

// 筛选变化
function handleFilterChange() {
  currentPage.value = 1
  fetchPaymentList()
}

// 分页变化
function handleSizeChange(val: number) {
  pageSize.value = val
  currentPage.value = 1
  fetchPaymentList()
}

function handlePageChange(val: number) {
  currentPage.value = val
  fetchPaymentList()
}

// 格式化日期时间
function formatDateTime(dateTime: string) {
  return dateTime.replace('T', ' ')
}

// 判断是否可退款
function canRefund(payment: any) {
  // 成功支付且未退款，且在30天内
  if (payment.status !== 'success' || payment.refundInfo) return false

  const payTime = new Date(payment.paymentTime)
  const now = new Date()
  const days = (now.getTime() - payTime.getTime()) / (1000 * 60 * 60 * 24)

  return days <= 30
}

// 生成验证码
function generateVerifyCode() {
  return Math.random().toString(36).substring(2, 12).toUpperCase()
}

// 金额转大写
function convertToChineseAmount(amount: number) {
  const digits = ['零', '壹', '贰', '叁', '肆', '伍', '陆', '柒', '捌', '玖']
  const units = ['', '拾', '佰', '仟', '万', '拾', '佰', '仟', '亿']
  const str = amount.toFixed(2).replace('.', '')
  let result = ''

  for (let i = 0; i < str.length - 2; i++) {
    const digit = parseInt(str[i])
    result += digits[digit] + (digit !== 0 ? units[str.length - 3 - i] : '')
  }

  result += '元'
  const jiao = parseInt(str[str.length - 2])
  const fen = parseInt(str[str.length - 1])

  if (jiao > 0) result += digits[jiao] + '角'
  if (fen > 0) result += digits[fen] + '分'
  if (jiao === 0 && fen === 0) result += '整'

  return result
}

// 获取类型标签类型
function getTypeTagType(type: string) {
  const types: Record<string, string> = {
    tuition: '',
    accommodation: 'warning',
    textbook: 'success',
    exam: 'primary',
    other: 'info'
  }
  return types[type] || 'info'
}

// 获取类型文本
function getTypeText(type: string) {
  const texts: Record<string, string> = {
    tuition: '学费',
    accommodation: '住宿费',
    textbook: '教材费',
    exam: '考试费',
    other: '其他'
  }
  return texts[type] || type
}

// 获取支付方式文本
function getMethodText(method: string) {
  const texts: Record<string, string> = {
    alipay: '支付宝',
    wechat: '微信',
    bank: '银行卡'
  }
  return texts[method] || method
}

// 获取状态类型
function getStatusType(status: string) {
  const types: Record<string, string> = {
    success: 'success',
    pending: 'warning',
    failed: 'danger',
    refunded: 'info'
  }
  return types[status] || 'info'
}

// 获取状态文本
function getStatusText(status: string) {
  const texts: Record<string, string> = {
    success: '支付成功',
    pending: '处理中',
    failed: '支付失败',
    refunded: '已退款'
  }
  return texts[status] || status
}

// 组件挂载
onMounted(() => {
  fetchPaymentList()
})
</script>

<style lang="scss" scoped>
.payment-container {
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

// 缴费记录列表卡片
.payment-list-card {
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
      align-items: center;
    }
  }

  .payment-expand {
    padding: 20px;

    .refund-info {
      margin-top: 20px;
      padding: 15px;
      background: #fff4e6;
      border-radius: 8px;

      h4 {
        font-size: 16px;
        margin-bottom: 10px;
        color: #e6a23c;
      }
    }
  }

  .payment-method {
    display: flex;
    align-items: center;
    gap: 5px;
  }

  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}

// 缴费详情
.payment-detail {
  .payment-voucher {
    margin-top: 20px;
    padding: 15px;
    background: #f5f7fa;
    border-radius: 8px;

    h4 {
      font-size: 16px;
      margin-bottom: 10px;
    }
  }
}

// 电子凭证
.receipt-container {
  .receipt-content {
    padding: 30px;
    background: #fff;
    border: 2px solid #303133;

    .receipt-header {
      text-align: center;
      margin-bottom: 30px;
      padding-bottom: 20px;
      border-bottom: 2px solid #303133;

      h2 {
        font-size: 24px;
        margin-bottom: 10px;
      }

      p {
        color: #909399;
        font-size: 14px;
      }
    }

    .receipt-body {
      margin-bottom: 30px;
    }

    .receipt-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin: 30px 0;

      .receipt-qrcode {
        text-align: center;

        p {
          margin-top: 10px;
          color: #909399;
        }
      }

      .receipt-seal {
        .seal-placeholder {
          width: 120px;
          height: 120px;
          border: 3px solid #F56C6C;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 18px;
          font-weight: 600;
          color: #F56C6C;
          transform: rotate(-15deg);
        }
      }
    }

    .receipt-notice {
      padding: 15px;
      background: #f5f7fa;
      border-radius: 8px;
      font-size: 14px;
      color: #606266;

      p {
        margin-bottom: 10px;
        font-weight: 600;
      }

      ol {
        margin: 0;
        padding-left: 20px;

        li {
          margin: 5px 0;
        }
      }
    }
  }
}

// 响应式
@media screen and (max-width: 768px) {
  .payment-container {
    padding: 10px;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start !important;

    .header-actions {
      width: 100%;
      flex-direction: column;

      .el-date-picker,
      .el-select {
        width: 100% !important;
        margin-bottom: 10px;
      }
    }
  }
}

// 打印样式
@media print {
  .receipt-container {
    .receipt-content {
      border: 1px solid #000;
    }
  }
}
</style>
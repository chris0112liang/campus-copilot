<template>
  <div class="bill-container">
    <!-- 顶部统计 -->
    <div class="statistics-header">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="本学期应缴" :value="statistics.currentSemester">
              <template #prefix>￥</template>
              <template #suffix>元</template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic title="已缴金额" :value="statistics.paid">
              <template #prefix>￥</template>
              <template #suffix>元</template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <el-statistic
              title="欠费金额"
              :value="statistics.unpaid"
              :value-style="{ color: statistics.unpaid > 0 ? '#f56c6c' : '#67c23a' }"
            >
              <template #prefix>￥</template>
              <template #suffix>元</template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="6">
          <el-card class="stat-card">
            <div class="payment-status">
              <div class="status-title">缴费状态</div>
              <el-tag
                :type="statistics.status === 'paid' ? 'success' : statistics.status === 'partial' ? 'warning' : 'danger'"
                size="large"
                effect="dark"
              >
                {{ getStatusText(statistics.status) }}
              </el-tag>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 快速操作 -->
    <div v-if="statistics.unpaid > 0" class="quick-actions">
      <el-alert
        title="您有待缴费账单"
        type="warning"
        :closable="false"
        show-icon
      >
        <template #default>
          <div class="alert-content">
            <span>您本学期还有 {{ statistics.unpaid }} 元学费未缴纳，请及时缴费以免影响正常学习。</span>
            <el-button type="primary" size="small" @click="quickPayment">
              立即缴费
            </el-button>
          </div>
        </template>
      </el-alert>
    </div>

    <!-- 账单列表 -->
    <el-card class="bill-list-card">
      <template #header>
        <div class="card-header">
          <span>学费账单</span>
          <div class="header-actions">
            <el-select
              v-model="filterYear"
              placeholder="选择学年"
              clearable
              style="width: 150px"
              @change="handleFilterChange"
            >
              <el-option
                v-for="year in academicYears"
                :key="year"
                :label="year"
                :value="year"
              />
            </el-select>
            <el-select
              v-model="filterStatus"
              placeholder="缴费状态"
              clearable
              style="width: 120px"
              @change="handleFilterChange"
            >
              <el-option label="全部" value="" />
              <el-option label="已缴清" value="paid" />
              <el-option label="部分缴费" value="partial" />
              <el-option label="未缴费" value="unpaid" />
              <el-option label="已逾期" value="overdue" />
            </el-select>
          </div>
        </div>
      </template>

      <div v-loading="loading">
        <el-table :data="billList" stripe>
          <el-table-column type="expand">
            <template #default="{ row }">
              <div class="bill-expand">
                <h4>费用明细</h4>
                <el-table :data="row.items" size="small">
                  <el-table-column prop="name" label="收费项目" width="200" />
                  <el-table-column prop="standard" label="收费标准">
                    <template #default="{ row: item }">
                      {{ item.standard }}{{ item.unit }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="quantity" label="数量" width="80" />
                  <el-table-column prop="amount" label="金额（元）" width="120">
                    <template #default="{ row: item }">
                      <span style="font-weight: 600">{{ item.amount }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="remark" label="备注" />
                </el-table>

                <div v-if="row.payments && row.payments.length > 0" class="payment-history">
                  <h4>缴费记录</h4>
                  <el-timeline>
                    <el-timeline-item
                      v-for="payment in row.payments"
                      :key="payment.id"
                      :timestamp="payment.time"
                      :color="payment.status === 'success' ? '#67C23A' : '#E6A23C'"
                      placement="top"
                    >
                      <div class="payment-item">
                        <span>{{ payment.method }} 缴费 {{ payment.amount }} 元</span>
                        <el-tag :type="payment.status === 'success' ? 'success' : 'warning'" size="small">
                          {{ payment.status === 'success' ? '成功' : '处理中' }}
                        </el-tag>
                      </div>
                    </el-timeline-item>
                  </el-timeline>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="billNo" label="账单编号" width="150" />

          <el-table-column prop="academicYear" label="学年学期" width="150">
            <template #default="{ row }">
              {{ row.academicYear }}<br/>
              <el-tag size="small">{{ row.semester }}</el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="totalAmount" label="应缴金额" width="120">
            <template #default="{ row }">
              <span style="font-weight: 600; color: #303133">￥{{ row.totalAmount }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="paidAmount" label="已缴金额" width="120">
            <template #default="{ row }">
              <span style="color: #67C23A">￥{{ row.paidAmount }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="unpaidAmount" label="欠费金额" width="120">
            <template #default="{ row }">
              <span :style="{ color: row.unpaidAmount > 0 ? '#F56C6C' : '#909399' }">
                ￥{{ row.unpaidAmount }}
              </span>
            </template>
          </el-table-column>

          <el-table-column prop="dueDate" label="缴费期限" width="110" />

          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag
                :type="getBillStatusType(row.status)"
                effect="dark"
              >
                {{ getBillStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button
                size="small"
                text
                type="primary"
                @click="showBillDetail(row)"
              >
                详情
              </el-button>
              <el-button
                v-if="row.status === 'unpaid' || row.status === 'partial'"
                size="small"
                text
                type="success"
                @click="payBill(row)"
              >
                缴费
              </el-button>
              <el-button
                v-if="row.status === 'paid'"
                size="small"
                text
                @click="downloadInvoice(row)"
              >
                发票
              </el-button>
              <el-button
                v-if="row.unpaidAmount > 5000"
                size="small"
                text
                type="warning"
                @click="applyInstallment(row)"
              >
                分期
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

    <!-- 账单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="账单详情"
      width="800px"
    >
      <div v-if="currentBill" class="bill-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="账单编号">
            {{ currentBill.billNo }}
          </el-descriptions-item>
          <el-descriptions-item label="学年学期">
            {{ currentBill.academicYear }} {{ currentBill.semester }}
          </el-descriptions-item>
          <el-descriptions-item label="学生姓名">
            {{ currentBill.studentName }}
          </el-descriptions-item>
          <el-descriptions-item label="学号">
            {{ currentBill.studentNo }}
          </el-descriptions-item>
          <el-descriptions-item label="专业班级">
            {{ currentBill.className }}
          </el-descriptions-item>
          <el-descriptions-item label="生成时间">
            {{ currentBill.createTime }}
          </el-descriptions-item>
          <el-descriptions-item label="缴费期限">
            {{ currentBill.dueDate }}
          </el-descriptions-item>
          <el-descriptions-item label="缴费状态">
            <el-tag :type="getBillStatusType(currentBill.status)">
              {{ getBillStatusText(currentBill.status) }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <div class="detail-items">
          <h4>收费项目明细</h4>
          <el-table :data="currentBill.items" show-summary :summary-method="getSummaries">
            <el-table-column prop="category" label="类别" width="100" />
            <el-table-column prop="name" label="收费项目" />
            <el-table-column prop="standard" label="收费标准">
              <template #default="{ row }">
                {{ row.standard }}{{ row.unit }}
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="amount" label="金额（元）" width="120" />
            <el-table-column prop="discount" label="减免" width="100">
              <template #default="{ row }">
                <span v-if="row.discount > 0" style="color: #E6A23C">
                  -{{ row.discount }}
                </span>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="actualAmount" label="实收（元）" width="120">
              <template #default="{ row }">
                <span style="font-weight: 600; color: #F56C6C">
                  {{ row.actualAmount }}
                </span>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div v-if="currentBill.remarks" class="detail-remarks">
          <h4>备注说明</h4>
          <p>{{ currentBill.remarks }}</p>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button
          v-if="currentBill?.status !== 'paid'"
          type="primary"
          @click="payBill(currentBill)"
        >
          立即缴费
        </el-button>
      </template>
    </el-dialog>

    <!-- 缴费对话框 -->
    <el-dialog
      v-model="paymentDialogVisible"
      title="在线缴费"
      width="700px"
      :close-on-click-modal="false"
    >
      <div v-if="paymentBill" class="payment-dialog">
        <el-alert
          title="缴费信息"
          type="info"
          :closable="false"
        >
          <template #default>
            <div>账单编号：{{ paymentBill.billNo }}</div>
            <div>应缴金额：<span style="color: #F56C6C; font-size: 18px; font-weight: 600">￥{{ paymentBill.unpaidAmount }}</span></div>
          </template>
        </el-alert>

        <el-form
          ref="paymentFormRef"
          :model="paymentForm"
          :rules="paymentRules"
          label-width="100px"
          style="margin-top: 20px"
        >
          <el-form-item label="缴费金额" prop="amount">
            <el-input-number
              v-model="paymentForm.amount"
              :min="0.01"
              :max="paymentBill.unpaidAmount"
              :precision="2"
              :step="100"
              style="width: 200px"
            />
            <el-button
              type="text"
              @click="paymentForm.amount = paymentBill.unpaidAmount"
              style="margin-left: 10px"
            >
              全额缴费
            </el-button>
          </el-form-item>

          <el-form-item label="支付方式" prop="method">
            <el-radio-group v-model="paymentForm.method">
              <el-radio value="alipay">
                <el-icon><AlipayCircleFilled /></el-icon>
                支付宝
              </el-radio>
              <el-radio value="wechat">
                <el-icon><WechatFilled /></el-icon>
                微信支付
              </el-radio>
              <el-radio value="bank">
                <el-icon><CreditCard /></el-icon>
                银行卡
              </el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item v-if="paymentForm.method" label="支付二维码">
            <div class="payment-qrcode">
              <div class="qrcode-placeholder">
                <el-icon :size="120" color="#409EFF">
                  <QrCode />
                </el-icon>
              </div>
              <p>请使用 {{ getPaymentMethodText(paymentForm.method) }} 扫码支付</p>
              <p style="color: #909399; font-size: 12px">支付完成后请等待系统确认</p>
            </div>
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="paymentDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPayment">
          确认支付
        </el-button>
      </template>
    </el-dialog>

    <!-- 分期申请对话框 -->
    <el-dialog
      v-model="installmentDialogVisible"
      title="分期付款申请"
      width="600px"
    >
      <el-form
        ref="installmentFormRef"
        :model="installmentForm"
        :rules="installmentRules"
        label-width="100px"
      >
        <el-form-item label="账单金额">
          <span style="color: #F56C6C; font-size: 18px; font-weight: 600">
            ￥{{ installmentBill?.unpaidAmount }}
          </span>
        </el-form-item>

        <el-form-item label="分期期数" prop="periods">
          <el-radio-group v-model="installmentForm.periods" @change="calculateInstallment">
            <el-radio :value="3">3期（免手续费）</el-radio>
            <el-radio :value="6">6期（手续费1%）</el-radio>
            <el-radio :value="12">12期（手续费2%）</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="每期金额">
          <span style="color: #409EFF; font-size: 16px; font-weight: 600">
            ￥{{ installmentAmount }}
          </span>
          <span style="color: #909399; margin-left: 10px">
            （含手续费）
          </span>
        </el-form-item>

        <el-form-item label="首期缴纳" prop="firstPayment">
          <el-input-number
            v-model="installmentForm.firstPayment"
            :min="installmentAmount"
            :max="installmentBill?.unpaidAmount"
            :precision="2"
            style="width: 200px"
          />
        </el-form-item>

        <el-form-item label="申请理由" prop="reason">
          <el-input
            v-model="installmentForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请说明申请分期付款的理由..."
            show-word-limit
            maxlength="200"
          />
        </el-form-item>

        <el-form-item label="家长电话" prop="parentPhone">
          <el-input
            v-model="installmentForm.parentPhone"
            placeholder="请输入家长联系电话"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="installmentDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitInstallment">
          提交申请
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 学费账单页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生查看学费账单、在线缴费、分期申请、发票下载等功能
 */

import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { financeApi, fileApi } from '@smart-campus/common'
import {
  AlipayCircleFilled,
  WechatFilled,
  CreditCard,
  QrCode
} from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'

// 表单引用
const paymentFormRef = ref<FormInstance>()
const installmentFormRef = ref<FormInstance>()

// 响应式状态
const loading = ref(false)
const detailDialogVisible = ref(false)
const paymentDialogVisible = ref(false)
const installmentDialogVisible = ref(false)
const filterYear = ref('')
const filterStatus = ref('')
const currentBill = ref<any>(null)
const paymentBill = ref<any>(null)
const installmentBill = ref<any>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 统计数据
const statistics = reactive({
  currentSemester: 12800,
  paid: 8000,
  unpaid: 4800,
  status: 'partial' // paid/partial/unpaid
})

// 学年列表
const academicYears = ref([
  '2025-2026学年',
  '2024-2025学年',
  '2023-2024学年',
  '2022-2023学年'
])

// 缴费表单
const paymentForm = reactive({
  amount: 0,
  method: 'alipay'
})

// 缴费表单验证规则
const paymentRules: FormRules = {
  amount: [
    { required: true, message: '请输入缴费金额', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '缴费金额必须大于0', trigger: 'blur' }
  ],
  method: [
    { required: true, message: '请选择支付方式', trigger: 'change' }
  ]
}

// 分期表单
const installmentForm = reactive({
  periods: 3,
  firstPayment: 0,
  reason: '',
  parentPhone: ''
})

// 分期表单验证规则
const installmentRules: FormRules = {
  periods: [
    { required: true, message: '请选择分期期数', trigger: 'change' }
  ],
  firstPayment: [
    { required: true, message: '请输入首期缴纳金额', trigger: 'blur' }
  ],
  reason: [
    { required: true, message: '请说明申请理由', trigger: 'blur' },
    { min: 20, message: '申请理由不少于20个字', trigger: 'blur' }
  ],
  parentPhone: [
    { required: true, message: '请输入家长电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

// 账单列表
const billList = ref<any[]>([])

// 计算分期金额
const installmentAmount = computed(() => {
  if (!installmentBill.value) return 0

  const total = installmentBill.value.unpaidAmount
  const periods = installmentForm.periods
  let fee = 0

  if (periods === 6) fee = total * 0.01
  if (periods === 12) fee = total * 0.02

  return ((total + fee) / periods).toFixed(2)
})

// 获取账单列表
async function fetchBillList() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      academicYear: filterYear.value,
      status: filterStatus.value
    }

    const response = await financeApi.getMyBills(params)

    if (response.code === 200) {
      billList.value = response.data.records || []
      total.value = response.data.total || 0

      // 模拟数据
      if (billList.value.length === 0) {
        billList.value = [
          {
            id: '1',
            billNo: 'SF202509001234',
            academicYear: '2025-2026学年',
            semester: '第一学期',
            totalAmount: 12800,
            paidAmount: 8000,
            unpaidAmount: 4800,
            dueDate: '2025-10-31',
            status: 'partial',
            createTime: '2025-09-01',
            studentName: '张三',
            studentNo: '2022010101',
            className: '计算机科学与技术2201班',
            items: [
              { category: '学费', name: '本科生学费', standard: '5900元/', unit: '学期', quantity: 1, amount: 5900, discount: 0, actualAmount: 5900 },
              { category: '学费', name: '专业学费', standard: '2000元/', unit: '学期', quantity: 1, amount: 2000, discount: 0, actualAmount: 2000 },
              { category: '住宿费', name: '4人间住宿费', standard: '1200元/', unit: '学期', quantity: 1, amount: 1200, discount: 0, actualAmount: 1200 },
              { category: '教材费', name: '教材费（预收）', standard: '800元/', unit: '学期', quantity: 1, amount: 800, discount: 0, actualAmount: 800 },
              { category: '保险费', name: '学生平安保险', standard: '200元/', unit: '年', quantity: 1, amount: 200, discount: 0, actualAmount: 200 },
              { category: '其他', name: '军训服装费', standard: '200元/', unit: '套', quantity: 1, amount: 200, discount: 0, actualAmount: 200 },
              { category: '其他', name: '体检费', standard: '100元/', unit: '次', quantity: 1, amount: 100, discount: 0, actualAmount: 100 },
              { category: '减免', name: '助学金减免', standard: '-2000元', unit: '', quantity: 1, amount: 0, discount: 2000, actualAmount: -2000 }
            ],
            payments: [
              { id: '1', time: '2025-09-05 10:30', method: '支付宝', amount: 5000, status: 'success' },
              { id: '2', time: '2025-09-20 15:20', method: '微信支付', amount: 3000, status: 'success' }
            ],
            remarks: '助学金减免2000元，请在10月31日前缴清剩余费用'
          },
          {
            id: '2',
            billNo: 'SF202502001234',
            academicYear: '2024-2025学年',
            semester: '第二学期',
            totalAmount: 10400,
            paidAmount: 10400,
            unpaidAmount: 0,
            dueDate: '2025-03-31',
            status: 'paid',
            createTime: '2025-02-01',
            items: [
              { category: '学费', name: '本科生学费', standard: '5900元/', unit: '学期', quantity: 1, amount: 5900, discount: 0, actualAmount: 5900 },
              { category: '学费', name: '专业学费', standard: '2000元/', unit: '学期', quantity: 1, amount: 2000, discount: 0, actualAmount: 2000 },
              { category: '住宿费', name: '4人间住宿费', standard: '1200元/', unit: '学期', quantity: 1, amount: 1200, discount: 0, actualAmount: 1200 },
              { category: '教材费', name: '教材费（预收）', standard: '800元/', unit: '学期', quantity: 1, amount: 800, discount: 0, actualAmount: 800 },
              { category: '其他', name: '补考费', standard: '50元/', unit: '科', quantity: 1, amount: 50, discount: 0, actualAmount: 50 }
            ],
            payments: [
              { id: '3', time: '2025-02-28 09:15', method: '银行卡', amount: 10400, status: 'success' }
            ]
          },
          {
            id: '3',
            billNo: 'SF202409001234',
            academicYear: '2024-2025学年',
            semester: '第一学期',
            totalAmount: 10400,
            paidAmount: 10400,
            unpaidAmount: 0,
            dueDate: '2024-10-31',
            status: 'paid',
            createTime: '2024-09-01',
            items: [
              { category: '学费', name: '本科生学费', standard: '5900元/', unit: '学期', quantity: 1, amount: 5900, discount: 0, actualAmount: 5900 },
              { category: '学费', name: '专业学费', standard: '2000元/', unit: '学期', quantity: 1, amount: 2000, discount: 0, actualAmount: 2000 },
              { category: '住宿费', name: '4人间住宿费', standard: '1200元/', unit: '学期', quantity: 1, amount: 1200, discount: 0, actualAmount: 1200 },
              { category: '教材费', name: '教材费（预收）', standard: '800元/', unit: '学期', quantity: 1, amount: 800, discount: 0, actualAmount: 800 },
              { category: '保险费', name: '学生平安保险', standard: '200元/', unit: '年', quantity: 1, amount: 200, discount: 0, actualAmount: 200 }
            ]
          }
        ]
      }
    }
  } catch (error) {
    console.error('获取账单列表失败:', error)
    ElMessage.error('获取账单列表失败')
  } finally {
    loading.value = false
  }
}

// 快速缴费
function quickPayment() {
  const unpaidBill = billList.value.find(b => b.status === 'partial' || b.status === 'unpaid')
  if (unpaidBill) {
    payBill(unpaidBill)
  }
}

// 显示账单详情
async function showBillDetail(bill: any) {
  try {
    const response = await financeApi.getBillDetail(bill.id)

    if (response.code === 200) {
      currentBill.value = response.data
      detailDialogVisible.value = true
    }
  } catch (error) {
    // 使用当前数据
    currentBill.value = bill
    detailDialogVisible.value = true
  }
}

// 缴费
function payBill(bill: any) {
  paymentBill.value = bill
  paymentForm.amount = bill.unpaidAmount
  paymentDialogVisible.value = true
}

// 确认支付
async function confirmPayment() {
  if (!paymentFormRef.value) return

  await paymentFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      const response = await financeApi.createPayment({
        billId: paymentBill.value.id,
        amount: paymentForm.amount,
        method: paymentForm.method
      })

      if (response.code === 200) {
        ElMessage.success('支付成功，请等待系统确认')
        paymentDialogVisible.value = false

        // 刷新账单列表
        fetchBillList()

        // 更新统计
        statistics.paid += paymentForm.amount
        statistics.unpaid -= paymentForm.amount
        if (statistics.unpaid <= 0) {
          statistics.status = 'paid'
        }
      } else {
        ElMessage.error(response.message || '支付失败')
      }
    } catch (error) {
      ElMessage.error('支付失败，请重试')
    }
  })
}

// 下载发票
async function downloadInvoice(bill: any) {
  try {
    ElMessage.info('正在下载电子发票...')
    const response = await financeApi.downloadInvoice(bill.id)

    if (response.code === 200) {
      // 下载文件
      const link = document.createElement('a')
      link.href = response.data.url
      link.download = `发票_${bill.billNo}.pdf`
      link.click()
    }
  } catch (error) {
    ElMessage.error('下载发票失败')
  }
}

// 申请分期
function applyInstallment(bill: any) {
  installmentBill.value = bill
  installmentForm.firstPayment = installmentAmount.value
  installmentDialogVisible.value = true
}

// 计算分期
function calculateInstallment() {
  installmentForm.firstPayment = Number(installmentAmount.value)
}

// 提交分期申请
async function submitInstallment() {
  if (!installmentFormRef.value) return

  await installmentFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      const response = await financeApi.applyInstallment({
        billId: installmentBill.value.id,
        ...installmentForm
      })

      if (response.code === 200) {
        ElMessage.success('分期申请已提交，请等待审核')
        installmentDialogVisible.value = false
      } else {
        ElMessage.error(response.message || '申请失败')
      }
    } catch (error) {
      ElMessage.error('申请失败，请重试')
    }
  })
}

// 筛选变化
function handleFilterChange() {
  currentPage.value = 1
  fetchBillList()
}

// 分页变化
function handleSizeChange(val: number) {
  pageSize.value = val
  currentPage.value = 1
  fetchBillList()
}

function handlePageChange(val: number) {
  currentPage.value = val
  fetchBillList()
}

// 获取合计
function getSummaries(param: any) {
  const { columns, data } = param
  const sums: string[] = []

  columns.forEach((column: any, index: number) => {
    if (index === 0) {
      sums[index] = '合计'
      return
    }

    if (column.property === 'amount' || column.property === 'actualAmount') {
      const values = data.map((item: any) => Number(item[column.property]))
      if (!values.every((value: number) => isNaN(value))) {
        sums[index] = values.reduce((prev: number, curr: number) => {
          const value = Number(curr)
          if (!isNaN(value)) {
            return prev + curr
          } else {
            return prev
          }
        }, 0).toFixed(2)
      }
    }
  })

  return sums
}

// 获取状态文本
function getStatusText(status: string) {
  const texts: Record<string, string> = {
    paid: '已缴清',
    partial: '部分缴费',
    unpaid: '未缴费'
  }
  return texts[status] || status
}

// 获取账单状态类型
function getBillStatusType(status: string) {
  const types: Record<string, string> = {
    paid: 'success',
    partial: 'warning',
    unpaid: 'danger',
    overdue: 'danger'
  }
  return types[status] || 'info'
}

// 获取账单状态文本
function getBillStatusText(status: string) {
  const texts: Record<string, string> = {
    paid: '已缴清',
    partial: '部分缴费',
    unpaid: '未缴费',
    overdue: '已逾期'
  }
  return texts[status] || status
}

// 获取支付方式文本
function getPaymentMethodText(method: string) {
  const texts: Record<string, string> = {
    alipay: '支付宝',
    wechat: '微信',
    bank: '银行卡'
  }
  return texts[method] || method
}

// 组件挂载
onMounted(() => {
  fetchBillList()
})
</script>

<style lang="scss" scoped>
.bill-container {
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

    .payment-status {
      text-align: center;
      padding: 10px 0;

      .status-title {
        font-size: 14px;
        color: #909399;
        margin-bottom: 10px;
      }
    }
  }
}

// 快速操作
.quick-actions {
  margin-bottom: 20px;

  .alert-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

// 账单列表卡片
.bill-list-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;

    .header-actions {
      display: flex;
      gap: 10px;
    }
  }

  .bill-expand {
    padding: 20px;

    h4 {
      font-size: 16px;
      margin: 20px 0 15px;

      &:first-child {
        margin-top: 0;
      }
    }

    .payment-history {
      margin-top: 20px;

      .payment-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }
    }
  }

  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}

// 账单详情
.bill-detail {
  .detail-items {
    margin: 20px 0;

    h4 {
      font-size: 16px;
      margin-bottom: 15px;
    }
  }

  .detail-remarks {
    padding: 15px;
    background: #f5f7fa;
    border-radius: 8px;

    h4 {
      font-size: 16px;
      margin-bottom: 10px;
    }

    p {
      color: #606266;
      line-height: 1.6;
      margin: 0;
    }
  }
}

// 缴费对话框
.payment-dialog {
  .payment-qrcode {
    text-align: center;

    .qrcode-placeholder {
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

    p {
      margin: 10px 0;
    }
  }
}

// 响应式
@media screen and (max-width: 768px) {
  .bill-container {
    padding: 10px;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start !important;

    .header-actions {
      width: 100%;
      flex-direction: column;

      .el-select {
        width: 100% !important;
        margin-bottom: 10px;
      }
    }
  }
}
</style>
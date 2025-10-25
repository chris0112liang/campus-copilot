<template>
  <div class="dorm-info-container">
    <!-- 宿舍信息卡片 -->
    <el-card class="dorm-card">
      <template #header>
        <div class="card-header">
          <span><el-icon><House /></el-icon> 我的宿舍</span>
          <el-tag type="primary">{{ dormInfo.status }}</el-tag>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8">
          <div class="info-item">
            <el-icon><OfficeBuilding /></el-icon>
            <span class="info-label">宿舍楼：</span>
            <span class="info-value">{{ dormInfo.buildingName }}</span>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8">
          <div class="info-item">
            <el-icon><House /></el-icon>
            <span class="info-label">房间号：</span>
            <span class="info-value">{{ dormInfo.roomNumber }}</span>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8">
          <div class="info-item">
            <el-icon><Position /></el-icon>
            <span class="info-label">床位号：</span>
            <span class="info-value">{{ dormInfo.bedNumber }}号床</span>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8">
          <div class="info-item">
            <el-icon><User /></el-icon>
            <span class="info-label">房间类型：</span>
            <span class="info-value">{{ dormInfo.roomType }}</span>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8">
          <div class="info-item">
            <el-icon><Calendar /></el-icon>
            <span class="info-label">入住时间：</span>
            <span class="info-value">{{ dormInfo.checkInDate }}</span>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8">
          <div class="info-item">
            <el-icon><Phone /></el-icon>
            <span class="info-label">宿管电话：</span>
            <span class="info-value">{{ dormInfo.managerPhone }}</span>
          </div>
        </el-col>
      </el-row>

      <!-- 设施情况 -->
      <div class="facilities">
        <h4>设施配置</h4>
        <div class="facility-tags">
          <el-tag v-for="facility in dormInfo.facilities" :key="facility">
            {{ facility }}
          </el-tag>
        </div>
      </div>
    </el-card>

    <!-- 舍友列表 -->
    <el-card class="roommates-card">
      <template #header>
        <div class="card-header">
          <span><el-icon><UserFilled /></el-icon> 我的舍友</span>
          <el-tag>{{ roommates.length }}/{{ dormInfo.capacity }}人</el-tag>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col
          v-for="roommate in roommates"
          :key="roommate.id"
          :xs="24"
          :sm="12"
          :md="8"
          :lg="6"
        >
          <div class="roommate-item" :class="{ 'is-me': roommate.isMe }">
            <el-avatar :size="60" :src="roommate.avatar">
              <template #default>
                {{ roommate.name.substring(0, 1) }}
              </template>
            </el-avatar>
            <div class="roommate-info">
              <div class="roommate-name">
                {{ roommate.name }}
                <el-tag v-if="roommate.isLeader" type="warning" size="small">
                  舍长
                </el-tag>
                <el-tag v-if="roommate.isMe" type="success" size="small">
                  我
                </el-tag>
              </div>
              <div class="roommate-details">
                <p><el-icon><Position /></el-icon> {{ roommate.bedNumber }}号床</p>
                <p><el-icon><School /></el-icon> {{ roommate.className }}</p>
                <p><el-icon><Phone /></el-icon> {{ roommate.phone }}</p>
              </div>
              <div class="roommate-status">
                <el-tag :type="roommate.online ? 'success' : 'info'" size="small">
                  {{ roommate.online ? '在宿舍' : '外出' }}
                </el-tag>
              </div>
            </div>
          </div>
        </el-col>

        <!-- 空床位 -->
        <el-col
          v-for="i in emptyBeds"
          :key="`empty-${i}`"
          :xs="24"
          :sm="12"
          :md="8"
          :lg="6"
        >
          <div class="roommate-item empty">
            <el-avatar :size="60">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div class="roommate-info">
              <div class="roommate-name">空床位</div>
              <div class="roommate-details">
                <p>暂无室友</p>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- Tab切换内容 -->
    <el-tabs v-model="activeTab">
      <!-- 宿舍公约 -->
      <el-tab-pane label="宿舍公约" name="rules">
        <el-card>
          <div class="dorm-rules">
            <el-timeline>
              <el-timeline-item
                v-for="(rule, index) in dormRules"
                :key="index"
                :timestamp="`第${index + 1}条`"
                placement="top"
              >
                <el-card>
                  <h4>{{ rule.title }}</h4>
                  <p>{{ rule.content }}</p>
                </el-card>
              </el-timeline-item>
            </el-timeline>

            <!-- 自定义公约 -->
            <div class="custom-rules">
              <h4>宿舍自定义公约</h4>
              <el-input
                v-model="customRules"
                type="textarea"
                :rows="6"
                placeholder="添加你们宿舍的自定义公约..."
                :disabled="!canEditRules"
              />
              <div class="rules-actions">
                <el-button
                  v-if="canEditRules"
                  type="primary"
                  @click="saveCustomRules"
                >
                  保存公约
                </el-button>
                <el-button
                  v-else
                  type="warning"
                  @click="requestEditRules"
                >
                  申请编辑
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 值日安排 -->
      <el-tab-pane label="值日安排" name="duty">
        <el-card>
          <div class="duty-schedule">
            <!-- 本周值日 -->
            <div class="current-duty">
              <el-alert
                :title="`本周值日生：${currentDuty.name}`"
                type="info"
                :description="`负责时间：${currentDuty.startDate} - ${currentDuty.endDate}`"
                show-icon
                :closable="false"
              />
            </div>

            <!-- 值日表 -->
            <el-table :data="dutySchedule" stripe style="margin-top: 20px">
              <el-table-column prop="week" label="周次" width="100">
                <template #default="{ row }">
                  第{{ row.week }}周
                  <el-tag
                    v-if="row.isCurrent"
                    type="primary"
                    size="small"
                    style="margin-left: 5px"
                  >
                    本周
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="dateRange" label="日期范围" />
              <el-table-column prop="name" label="值日生">
                <template #default="{ row }">
                  <div class="duty-person">
                    <el-avatar :size="30" :src="row.avatar">
                      <template #default>
                        {{ row.name.substring(0, 1) }}
                      </template>
                    </el-avatar>
                    <span>{{ row.name }}</span>
                    <el-tag
                      v-if="row.isMe"
                      type="success"
                      size="small"
                      style="margin-left: 10px"
                    >
                      我
                    </el-tag>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="完成情况" width="120">
                <template #default="{ row }">
                  <el-tag :type="getDutyStatusType(row.status)">
                    {{ getDutyStatusText(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="评价" width="150">
                <template #default="{ row }">
                  <el-rate
                    v-if="row.status === 'completed'"
                    v-model="row.rating"
                    disabled
                    show-score
                    text-color="#ff9900"
                  />
                  <span v-else>-</span>
                </template>
              </el-table-column>
            </el-table>

            <!-- 值日任务 -->
            <div class="duty-tasks">
              <h4>值日任务清单</h4>
              <el-checkbox-group v-model="completedTasks" :disabled="!isMyDuty">
                <el-checkbox
                  v-for="task in dutyTasks"
                  :key="task.id"
                  :label="task.id"
                >
                  {{ task.name }}
                </el-checkbox>
              </el-checkbox-group>
              <div v-if="isMyDuty" class="task-actions">
                <el-button type="primary" @click="submitDutyCompletion">
                  提交完成情况
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <!-- 水电费 -->
      <el-tab-pane label="水电费" name="utilities">
        <el-card>
          <!-- 当月费用概览 -->
          <div class="utilities-overview">
            <el-row :gutter="20">
              <el-col :xs="24" :sm="8">
                <el-statistic title="本月电费" :value="utilities.electricity.current">
                  <template #suffix>元</template>
                  <template #prefix>
                    <el-icon color="#E6A23C"><Lightning /></el-icon>
                  </template>
                </el-statistic>
              </el-col>
              <el-col :xs="24" :sm="8">
                <el-statistic title="本月水费" :value="utilities.water.current">
                  <template #suffix>元</template>
                  <template #prefix>
                    <el-icon color="#409EFF"><Pouring /></el-icon>
                  </template>
                </el-statistic>
              </el-col>
              <el-col :xs="24" :sm="8">
                <el-statistic title="待缴费用" :value="utilities.unpaid">
                  <template #suffix>元</template>
                  <template #prefix>
                    <el-icon color="#F56C6C"><Wallet /></el-icon>
                  </template>
                </el-statistic>
              </el-col>
            </el-row>
          </div>

          <!-- 余额信息 -->
          <div class="balance-info">
            <el-alert
              :type="utilities.electricity.balance > 10 ? 'success' : 'warning'"
              :closable="false"
            >
              <template #title>
                电费余额：{{ utilities.electricity.balance }}度
                <span v-if="utilities.electricity.balance <= 10">（余额不足，请及时充值）</span>
              </template>
            </el-alert>

            <el-alert
              :type="utilities.water.balance > 5 ? 'success' : 'warning'"
              :closable="false"
              style="margin-top: 10px"
            >
              <template #title>
                水费余额：{{ utilities.water.balance }}吨
                <span v-if="utilities.water.balance <= 5">（余额不足，请及时充值）</span>
              </template>
            </el-alert>
          </div>

          <!-- 历史账单 -->
          <div class="utilities-history">
            <h4>历史账单</h4>
            <el-table :data="utilitiesHistory" stripe>
              <el-table-column prop="month" label="月份" width="120" />
              <el-table-column prop="electricity" label="电费(元)" width="120">
                <template #default="{ row }">
                  <span :style="{ color: row.electricity > 100 ? '#F56C6C' : '#67C23A' }">
                    ¥{{ row.electricity }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="water" label="水费(元)" width="120">
                <template #default="{ row }">
                  <span :style="{ color: row.water > 50 ? '#F56C6C' : '#67C23A' }">
                    ¥{{ row.water }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="total" label="总计(元)" width="120">
                <template #default="{ row }">
                  <strong>¥{{ row.electricity + row.water }}</strong>
                </template>
              </el-table-column>
              <el-table-column prop="perPerson" label="人均(元)" width="120">
                <template #default="{ row }">
                  ¥{{ ((row.electricity + row.water) / 4).toFixed(2) }}
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.paid ? 'success' : 'danger'">
                    {{ row.paid ? '已缴' : '未缴' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120">
                <template #default="{ row }">
                  <el-button
                    v-if="!row.paid"
                    type="primary"
                    size="small"
                    text
                    @click="payUtilities(row)"
                  >
                    去缴费
                  </el-button>
                  <el-button
                    v-else
                    size="small"
                    text
                    @click="viewReceipt(row)"
                  >
                    查看凭证
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 充值按钮 -->
          <div class="recharge-actions">
            <el-button type="primary" @click="showRechargeDialog('electricity')">
              <el-icon><Lightning /></el-icon>充值电费
            </el-button>
            <el-button type="primary" @click="showRechargeDialog('water')">
              <el-icon><Pouring /></el-icon>充值水费
            </el-button>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 充值对话框 -->
    <el-dialog
      v-model="rechargeDialogVisible"
      :title="`充值${rechargeType === 'electricity' ? '电费' : '水费'}`"
      width="500px"
    >
      <el-form ref="rechargeFormRef" :model="rechargeForm" label-width="100px">
        <el-form-item label="充值金额" prop="amount">
          <el-input-number
            v-model="rechargeForm.amount"
            :min="10"
            :max="1000"
            :step="10"
            placeholder="请输入充值金额"
          />
          <span style="margin-left: 10px">元</span>
        </el-form-item>

        <el-form-item label="快速充值">
          <el-button-group>
            <el-button @click="rechargeForm.amount = 50">50元</el-button>
            <el-button @click="rechargeForm.amount = 100">100元</el-button>
            <el-button @click="rechargeForm.amount = 200">200元</el-button>
            <el-button @click="rechargeForm.amount = 500">500元</el-button>
          </el-button-group>
        </el-form-item>

        <el-form-item label="支付方式">
          <el-radio-group v-model="rechargeForm.paymentMethod">
            <el-radio value="alipay">支付宝</el-radio>
            <el-radio value="wechat">微信支付</el-radio>
            <el-radio value="card">校园卡</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="rechargeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRecharge">
          确认充值
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 我的宿舍页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 宿舍信息展示、舍友列表、值日安排、水电费管理等
 */

import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { dormApi } from '@smart-campus/common'
import {
  House,
  OfficeBuilding,
  Position,
  User,
  Calendar,
  Phone,
  UserFilled,
  School,
  Lightning,
  Pouring,
  Wallet
} from '@element-plus/icons-vue'
import type { FormInstance } from 'element-plus'

// 表单引用
const rechargeFormRef = ref<FormInstance>()

// 响应式状态
const activeTab = ref('rules')
const canEditRules = ref(false)
const rechargeDialogVisible = ref(false)
const rechargeType = ref('electricity')

// 宿舍信息
const dormInfo = reactive({
  buildingName: '梅园3栋',
  roomNumber: '301',
  bedNumber: 2,
  roomType: '四人间',
  capacity: 4,
  checkInDate: '2023-09-01',
  managerPhone: '021-12345678',
  status: '正常入住',
  facilities: ['空调', '独立卫浴', '阳台', 'WiFi', '热水器', '书桌']
})

// 舍友列表
const roommates = ref<any[]>([])

// 空床位数量
const emptyBeds = computed(() => {
  return dormInfo.capacity - roommates.value.length
})

// 宿舍公约
const dormRules = ref([
  {
    title: '作息时间',
    content: '晚上11点后保持安静，早上7点前不得发出噪音影响他人休息'
  },
  {
    title: '卫生清洁',
    content: '每周进行一次大扫除，日常保持个人区域整洁，垃圾及时清理'
  },
  {
    title: '访客管理',
    content: '访客需在晚上10点前离开，不得留宿外人'
  },
  {
    title: '公共物品',
    content: '爱护公共设施，损坏需照价赔偿，共同维护宿舍环境'
  },
  {
    title: '安全用电',
    content: '禁止使用大功率电器，离开宿舍时关闭所有电源'
  }
])

// 自定义公约
const customRules = ref('')

// 当前值日生
const currentDuty = reactive({
  name: '李明',
  startDate: '2025-10-12',
  endDate: '2025-10-18'
})

// 值日安排
const dutySchedule = ref<any[]>([])

// 是否是我的值日周
const isMyDuty = ref(false)

// 值日任务
const dutyTasks = ref([
  { id: 'sweep', name: '扫地拖地' },
  { id: 'trash', name: '倒垃圾' },
  { id: 'toilet', name: '清洁卫生间' },
  { id: 'balcony', name: '整理阳台' },
  { id: 'desk', name: '整理公共区域' }
])

// 已完成的任务
const completedTasks = ref<string[]>([])

// 水电费信息
const utilities = reactive({
  electricity: {
    current: 85.5,
    balance: 23.5
  },
  water: {
    current: 42.3,
    balance: 8.2
  },
  unpaid: 0
})

// 水电费历史
const utilitiesHistory = ref<any[]>([])

// 充值表单
const rechargeForm = reactive({
  amount: 100,
  paymentMethod: 'alipay'
})

// 获取宿舍信息
async function fetchDormInfo() {
  try {
    const response = await dormApi.getMyDorm()

    if (response.code === 200) {
      Object.assign(dormInfo, response.data)
    }
  } catch (error) {
    console.error('获取宿舍信息失败:', error)
  }
}

// 获取舍友列表
async function fetchRoommates() {
  try {
    const response = await dormApi.getRoommates()

    if (response.code === 200) {
      roommates.value = response.data || []

      // 模拟数据
      if (roommates.value.length === 0) {
        roommates.value = [
          {
            id: '1',
            name: '张三',
            bedNumber: 1,
            className: '计科2101',
            phone: '138****1234',
            avatar: '',
            isLeader: true,
            online: true,
            isMe: false
          },
          {
            id: '2',
            name: '我',
            bedNumber: 2,
            className: '计科2101',
            phone: '139****5678',
            avatar: '',
            isLeader: false,
            online: true,
            isMe: true
          },
          {
            id: '3',
            name: '李明',
            bedNumber: 3,
            className: '计科2102',
            phone: '137****9012',
            avatar: '',
            isLeader: false,
            online: false,
            isMe: false
          }
        ]
      }
    }
  } catch (error) {
    console.error('获取舍友列表失败:', error)
  }
}

// 获取值日安排
async function fetchDutySchedule() {
  try {
    const response = await dormApi.getDutySchedule()

    if (response.code === 200) {
      dutySchedule.value = response.data || []

      // 模拟数据
      if (dutySchedule.value.length === 0) {
        dutySchedule.value = [
          {
            week: 6,
            dateRange: '2025-10-05 ~ 2025-10-11',
            name: '张三',
            avatar: '',
            isMe: false,
            status: 'completed',
            rating: 4.5,
            isCurrent: false
          },
          {
            week: 7,
            dateRange: '2025-10-12 ~ 2025-10-18',
            name: '李明',
            avatar: '',
            isMe: false,
            status: 'in_progress',
            rating: 0,
            isCurrent: true
          },
          {
            week: 8,
            dateRange: '2025-10-19 ~ 2025-10-25',
            name: '我',
            avatar: '',
            isMe: true,
            status: 'pending',
            rating: 0,
            isCurrent: false
          }
        ]

        // 检查是否是我的值日周
        const myDuty = dutySchedule.value.find(d => d.isMe && d.isCurrent)
        isMyDuty.value = !!myDuty
      }
    }
  } catch (error) {
    console.error('获取值日安排失败:', error)
  }
}

// 获取水电费历史
async function fetchUtilitiesHistory() {
  try {
    const response = await dormApi.getUtilitiesHistory()

    if (response.code === 200) {
      utilitiesHistory.value = response.data || []

      // 模拟数据
      if (utilitiesHistory.value.length === 0) {
        utilitiesHistory.value = [
          { month: '2025-10', electricity: 85.5, water: 42.3, paid: false },
          { month: '2025-09', electricity: 92.0, water: 38.5, paid: true },
          { month: '2025-08', electricity: 105.5, water: 45.0, paid: true },
          { month: '2025-07', electricity: 120.0, water: 50.5, paid: true }
        ]
      }
    }
  } catch (error) {
    console.error('获取水电费历史失败:', error)
  }
}

// 保存自定义公约
async function saveCustomRules() {
  try {
    const response = await dormApi.updateDormRules({
      customRules: customRules.value
    })

    if (response.code === 200) {
      ElMessage.success('公约保存成功')
      canEditRules.value = false
    }
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

// 申请编辑权限
function requestEditRules() {
  ElMessageBox.confirm(
    '需要舍长权限才能编辑宿舍公约，是否申请？',
    '权限申请',
    {
      confirmButtonText: '申请',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(() => {
    ElMessage.info('已向舍长发送编辑申请')
  }).catch(() => {})
}

// 提交值日完成情况
async function submitDutyCompletion() {
  try {
    const response = await dormApi.submitDutyTasks({
      tasks: completedTasks.value
    })

    if (response.code === 200) {
      ElMessage.success('值日任务已提交')
    }
  } catch (error) {
    ElMessage.error('提交失败')
  }
}

// 显示充值对话框
function showRechargeDialog(type: string) {
  rechargeType.value = type
  rechargeDialogVisible.value = true
  rechargeForm.amount = 100
  rechargeForm.paymentMethod = 'alipay'
}

// 提交充值
async function submitRecharge() {
  try {
    const response = await dormApi.rechargeUtilities({
      type: rechargeType.value,
      ...rechargeForm
    })

    if (response.code === 200) {
      ElMessage.success('充值成功')
      rechargeDialogVisible.value = false

      // 更新余额
      if (rechargeType.value === 'electricity') {
        utilities.electricity.balance += rechargeForm.amount / 0.5 // 假设0.5元/度
      } else {
        utilities.water.balance += rechargeForm.amount / 5 // 假设5元/吨
      }
    }
  } catch (error) {
    ElMessage.error('充值失败，请重试')
  }
}

// 缴纳水电费
function payUtilities(row: any) {
  ElMessageBox.confirm(
    `确认缴纳${row.month}的水电费共计¥${row.electricity + row.water}？`,
    '缴费确认',
    {
      confirmButtonText: '确认缴费',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(async () => {
    // TODO: 调用缴费API
    ElMessage.success('缴费成功')
    row.paid = true
  }).catch(() => {})
}

// 查看缴费凭证
function viewReceipt(row: any) {
  ElMessage.info('正在生成缴费凭证...')
  // TODO: 下载或查看凭证
}

// 获取值日状态类型
function getDutyStatusType(status: string) {
  const types: Record<string, string> = {
    completed: 'success',
    in_progress: 'warning',
    pending: 'info'
  }
  return types[status] || 'info'
}

// 获取值日状态文本
function getDutyStatusText(status: string) {
  const texts: Record<string, string> = {
    completed: '已完成',
    in_progress: '进行中',
    pending: '待执行'
  }
  return texts[status] || status
}

// 组件挂载
onMounted(() => {
  fetchDormInfo()
  fetchRoommates()
  fetchDutySchedule()
  fetchUtilitiesHistory()
})
</script>

<style lang="scss" scoped>
.dorm-info-container {
  padding: 20px;
  min-height: calc(100vh - 120px);
}

// 宿舍信息卡片
.dorm-card {
  margin-bottom: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }

  .info-item {
    display: flex;
    align-items: center;
    padding: 10px 0;

    .el-icon {
      margin-right: 8px;
      color: #409EFF;
    }

    .info-label {
      color: #909399;
      margin-right: 5px;
    }

    .info-value {
      font-weight: 600;
      color: #303133;
    }
  }

  .facilities {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;

    h4 {
      font-size: 16px;
      margin-bottom: 10px;
    }

    .facility-tags {
      display: flex;
      flex-wrap: wrap;
      gap: 10px;
    }
  }
}

// 舍友列表卡片
.roommates-card {
  margin-bottom: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    span {
      display: flex;
      align-items: center;
      gap: 5px;
    }
  }

  .roommate-item {
    display: flex;
    align-items: center;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 10px;
    transition: all 0.3s;

    &.is-me {
      background: #e6f7ff;
      border: 1px solid #91d5ff;
    }

    &.empty {
      opacity: 0.5;
    }

    &:hover:not(.empty) {
      transform: translateY(-2px);
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    }

    .roommate-info {
      margin-left: 15px;
      flex: 1;

      .roommate-name {
        font-size: 16px;
        font-weight: 600;
        margin-bottom: 8px;
        display: flex;
        align-items: center;
        gap: 8px;
      }

      .roommate-details {
        p {
          margin: 4px 0;
          font-size: 14px;
          color: #606266;
          display: flex;
          align-items: center;

          .el-icon {
            margin-right: 5px;
            color: #909399;
          }
        }
      }

      .roommate-status {
        margin-top: 8px;
      }
    }
  }
}

// 宿舍公约
.dorm-rules {
  .custom-rules {
    margin-top: 30px;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;

    h4 {
      font-size: 16px;
      margin-bottom: 15px;
    }

    .rules-actions {
      margin-top: 10px;
      text-align: right;
    }
  }
}

// 值日安排
.duty-schedule {
  .current-duty {
    margin-bottom: 20px;
  }

  .duty-person {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .duty-tasks {
    margin-top: 30px;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;

    h4 {
      font-size: 16px;
      margin-bottom: 15px;
    }

    .el-checkbox-group {
      display: flex;
      flex-direction: column;
      gap: 10px;
    }

    .task-actions {
      margin-top: 15px;
      text-align: center;
    }
  }
}

// 水电费
.utilities-overview {
  margin-bottom: 20px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.balance-info {
  margin: 20px 0;
}

.utilities-history {
  margin-top: 30px;

  h4 {
    font-size: 16px;
    margin-bottom: 15px;
  }
}

.recharge-actions {
  margin-top: 20px;
  text-align: center;

  .el-button {
    margin: 0 10px;
  }
}

// 响应式
@media screen and (max-width: 768px) {
  .dorm-info-container {
    padding: 10px;
  }

  .roommate-item {
    flex-direction: column;
    text-align: center;

    .roommate-info {
      margin-left: 0;
      margin-top: 10px;
    }
  }
}
</style>
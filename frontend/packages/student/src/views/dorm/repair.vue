<template>
  <div class="repair-container">
    <!-- 快速操作 -->
    <div class="quick-actions">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12">
          <el-card class="action-card" @click="showRepairDialog">
            <div class="action-content">
              <el-icon :size="40" color="#409EFF">
                <Tools />
              </el-icon>
              <div class="action-info">
                <h3>提交报修</h3>
                <p>快速提交宿舍报修申请</p>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12">
          <el-card class="action-card">
            <div class="action-content">
              <el-icon :size="40" color="#67C23A">
                <Clock />
              </el-icon>
              <div class="action-info">
                <h3>处理进度</h3>
                <p>{{ repairStats.processing }}个报修正在处理</p>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 报修记录列表 -->
    <el-card class="repair-list-card">
      <template #header>
        <div class="card-header">
          <span>我的报修记录</span>
          <div class="header-actions">
            <el-select
              v-model="filterStatus"
              placeholder="全部状态"
              clearable
              style="width: 120px"
              @change="handleFilterChange"
            >
              <el-option label="全部状态" value="" />
              <el-option label="待处理" value="pending" />
              <el-option label="处理中" value="processing" />
              <el-option label="已完成" value="completed" />
              <el-option label="已评价" value="evaluated" />
              <el-option label="已取消" value="cancelled" />
            </el-select>
          </div>
        </div>
      </template>

      <div v-loading="loading">
        <el-table :data="repairList" stripe>
          <el-table-column type="expand">
            <template #default="{ row }">
              <div class="repair-expand">
                <el-descriptions :column="2" border>
                  <el-descriptions-item label="报修描述" :span="2">
                    {{ row.description }}
                  </el-descriptions-item>
                  <el-descriptions-item label="申请时间">
                    {{ row.createTime }}
                  </el-descriptions-item>
                  <el-descriptions-item label="处理时间">
                    {{ row.processTime || '未处理' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="维修人员">
                    {{ row.repairman || '待分配' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="联系电话">
                    {{ row.repairmanPhone || '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="维修反馈" :span="2">
                    {{ row.feedback || '暂无反馈' }}
                  </el-descriptions-item>
                  <el-descriptions-item label="报修图片" :span="2">
                    <div v-if="row.images && row.images.length > 0" class="repair-images">
                      <el-image
                        v-for="(img, index) in row.images"
                        :key="index"
                        :src="img.url"
                        :preview-src-list="row.images.map(i => i.url)"
                        :initial-index="index"
                        fit="cover"
                        style="width: 100px; height: 100px; margin-right: 10px"
                      />
                    </div>
                    <span v-else>无图片</span>
                  </el-descriptions-item>
                </el-descriptions>

                <!-- 处理流程 -->
                <div v-if="row.timeline && row.timeline.length > 0" class="repair-timeline">
                  <h4>处理流程</h4>
                  <el-timeline>
                    <el-timeline-item
                      v-for="(item, index) in row.timeline"
                      :key="index"
                      :timestamp="item.time"
                      :color="getTimelineColor(item.status)"
                      placement="top"
                    >
                      <div class="timeline-content">
                        <span class="timeline-title">{{ item.title }}</span>
                        <span v-if="item.operator" class="timeline-operator">
                          （{{ item.operator }}）
                        </span>
                        <p v-if="item.content" class="timeline-detail">{{ item.content }}</p>
                      </div>
                    </el-timeline-item>
                  </el-timeline>
                </div>

                <!-- 评价信息 -->
                <div v-if="row.status === 'evaluated'" class="repair-evaluation">
                  <h4>服务评价</h4>
                  <el-descriptions :column="1">
                    <el-descriptions-item label="评价星级">
                      <el-rate
                        v-model="row.rating"
                        disabled
                        show-score
                        text-color="#ff9900"
                      />
                    </el-descriptions-item>
                    <el-descriptions-item label="评价内容">
                      {{ row.comment }}
                    </el-descriptions-item>
                  </el-descriptions>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="repairNo" label="报修编号" width="120" />

          <el-table-column prop="category" label="报修类别" width="100">
            <template #default="{ row }">
              <el-tag :type="getCategoryTagType(row.category)">
                {{ getCategoryText(row.category) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="item" label="报修项目" width="120">
            <template #default="{ row }">
              {{ getItemText(row.category, row.item) }}
            </template>
          </el-table-column>

          <el-table-column prop="location" label="报修位置" width="150">
            <template #default="{ row }">
              {{ row.buildingName }} {{ row.roomNumber }}
            </template>
          </el-table-column>

          <el-table-column prop="urgency" label="紧急程度" width="100">
            <template #default="{ row }">
              <el-tag :type="getUrgencyTagType(row.urgency)" effect="dark">
                {{ getUrgencyText(row.urgency) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="createTime" label="报修时间" width="160" />

          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-badge :is-dot="row.status === 'processing'">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </el-badge>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button
                size="small"
                text
                type="primary"
                @click="showRepairDetail(row)"
              >
                详情
              </el-button>
              <el-button
                v-if="row.status === 'pending'"
                size="small"
                text
                type="warning"
                @click="cancelRepair(row)"
              >
                取消
              </el-button>
              <el-button
                v-if="row.status === 'completed'"
                size="small"
                text
                type="success"
                @click="evaluateRepair(row)"
              >
                评价
              </el-button>
              <el-button
                v-if="row.status === 'processing'"
                size="small"
                text
                @click="催办报修(row)"
              >
                催办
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

    <!-- 报修申请对话框 -->
    <el-dialog
      v-model="repairDialogVisible"
      title="提交报修申请"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="repairFormRef"
        :model="repairForm"
        :rules="repairRules"
        label-width="100px"
      >
        <el-form-item label="报修类别" prop="category">
          <el-radio-group v-model="repairForm.category" @change="handleCategoryChange">
            <el-radio value="facility">设施损坏</el-radio>
            <el-radio value="electric">电器故障</el-radio>
            <el-radio value="plumbing">水暖问题</el-radio>
            <el-radio value="door">门窗损坏</el-radio>
            <el-radio value="other">其他</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="报修项目" prop="item">
          <el-select
            v-model="repairForm.item"
            placeholder="请选择报修项目"
            style="width: 100%"
          >
            <el-option
              v-for="item in repairItems"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="报修位置" prop="location">
          <el-input
            v-model="repairForm.location"
            placeholder="如：梅园3栋 301"
            disabled
          />
        </el-form-item>

        <el-form-item label="紧急程度" prop="urgency">
          <el-radio-group v-model="repairForm.urgency">
            <el-radio value="normal">一般</el-radio>
            <el-radio value="urgent">紧急</el-radio>
            <el-radio value="very_urgent">非常紧急</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="问题描述" prop="description">
          <el-input
            v-model="repairForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述需要维修的问题..."
            show-word-limit
            maxlength="200"
          />
        </el-form-item>

        <el-form-item label="联系电话" prop="contactPhone">
          <el-input
            v-model="repairForm.contactPhone"
            placeholder="请输入您的联系电话"
          />
        </el-form-item>

        <el-form-item label="希望维修时间">
          <el-date-picker
            v-model="repairForm.preferredTime"
            type="datetime"
            placeholder="选择希望的维修时间"
            :disabled-date="disabledDate"
          />
        </el-form-item>

        <el-form-item label="现场图片">
          <el-upload
            v-model:file-list="repairForm.images"
            action="#"
            list-type="picture-card"
            :auto-upload="false"
            :limit="5"
            accept="image/*"
            :on-preview="handlePreview"
            :on-remove="handleRemove"
            :before-upload="beforeUpload"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">
                请上传问题现场照片，最多5张，每张不超过5MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="repairDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRepairApplication">
          提交申请
        </el-button>
      </template>
    </el-dialog>

    <!-- 报修详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="报修详情"
      width="700px"
    >
      <div v-if="currentRepair" class="repair-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="报修编号">
            {{ currentRepair.repairNo }}
          </el-descriptions-item>
          <el-descriptions-item label="申请状态">
            <el-tag :type="getStatusType(currentRepair.status)">
              {{ getStatusText(currentRepair.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="报修类别">
            {{ getCategoryText(currentRepair.category) }}
          </el-descriptions-item>
          <el-descriptions-item label="报修项目">
            {{ getItemText(currentRepair.category, currentRepair.item) }}
          </el-descriptions-item>
          <el-descriptions-item label="报修位置">
            {{ currentRepair.buildingName }} {{ currentRepair.roomNumber }}
          </el-descriptions-item>
          <el-descriptions-item label="紧急程度">
            <el-tag :type="getUrgencyTagType(currentRepair.urgency)" effect="dark">
              {{ getUrgencyText(currentRepair.urgency) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="申请时间">
            {{ currentRepair.createTime }}
          </el-descriptions-item>
          <el-descriptions-item label="预计完成">
            {{ currentRepair.expectedTime || '待确定' }}
          </el-descriptions-item>
          <el-descriptions-item label="维修人员">
            {{ currentRepair.repairman || '待分配' }}
          </el-descriptions-item>
          <el-descriptions-item label="联系电话">
            {{ currentRepair.repairmanPhone || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="问题描述" :span="2">
            {{ currentRepair.description }}
          </el-descriptions-item>
          <el-descriptions-item label="维修反馈" :span="2">
            {{ currentRepair.feedback || '暂无反馈' }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 操作按钮 -->
        <div v-if="currentRepair.status === 'pending'" class="detail-actions">
          <el-button type="warning" @click="cancelRepair(currentRepair)">
            取消报修
          </el-button>
        </div>

        <div v-if="currentRepair.status === 'processing'" class="detail-actions">
          <el-button type="primary" @click="催办报修(currentRepair)">
            催办
          </el-button>
          <el-tag type="info" style="margin-left: 10px">
            维修人员电话：{{ currentRepair.repairmanPhone }}
          </el-tag>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 评价对话框 -->
    <el-dialog
      v-model="evaluationDialogVisible"
      title="服务评价"
      width="600px"
    >
      <el-form
        ref="evaluationFormRef"
        :model="evaluationForm"
        :rules="evaluationRules"
        label-width="100px"
      >
        <el-form-item label="服务评分" prop="rating">
          <el-rate
            v-model="evaluationForm.rating"
            :texts="['很差', '失望', '一般', '满意', '非常满意']"
            show-text
          />
        </el-form-item>

        <el-form-item label="维修速度">
          <el-rate v-model="evaluationForm.speed" />
        </el-form-item>

        <el-form-item label="服务态度">
          <el-rate v-model="evaluationForm.attitude" />
        </el-form-item>

        <el-form-item label="维修质量">
          <el-rate v-model="evaluationForm.quality" />
        </el-form-item>

        <el-form-item label="评价内容" prop="comment">
          <el-input
            v-model="evaluationForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请对本次维修服务进行评价..."
            show-word-limit
            maxlength="200"
          />
        </el-form-item>

        <el-form-item label="改进建议">
          <el-input
            v-model="evaluationForm.suggestion"
            type="textarea"
            :rows="3"
            placeholder="您的建议将帮助我们改进服务..."
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="evaluationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEvaluation">
          提交评价
        </el-button>
      </template>
    </el-dialog>

    <!-- 图片预览对话框 -->
    <el-dialog v-model="previewDialogVisible" width="800px">
      <img :src="previewImageUrl" style="width: 100%" />
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
/**
 * 报修申请页面
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 学生宿舍报修申请、处理进度跟踪、服务评价等功能
 */

import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { dormApi, fileApi } from '@smart-campus/common'
import {
  Tools,
  Clock,
  Plus
} from '@element-plus/icons-vue'
import type { FormInstance, FormRules, UploadProps, UploadUserFile } from 'element-plus'

// 表单引用
const repairFormRef = ref<FormInstance>()
const evaluationFormRef = ref<FormInstance>()

// 响应式状态
const loading = ref(false)
const repairDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const evaluationDialogVisible = ref(false)
const previewDialogVisible = ref(false)
const previewImageUrl = ref('')
const filterStatus = ref('')
const currentRepair = ref<any>(null)

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 统计数据
const repairStats = reactive({
  processing: 2,
  total: 8
})

// 报修表单
const repairForm = reactive({
  category: 'facility',
  item: '',
  location: '梅园3栋 301',
  urgency: 'normal',
  description: '',
  contactPhone: '',
  preferredTime: '',
  images: [] as UploadUserFile[]
})

// 表单验证规则
const repairRules: FormRules = {
  category: [
    { required: true, message: '请选择报修类别', trigger: 'change' }
  ],
  item: [
    { required: true, message: '请选择报修项目', trigger: 'change' }
  ],
  urgency: [
    { required: true, message: '请选择紧急程度', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请描述问题', trigger: 'blur' },
    { min: 10, message: '问题描述不少于10个字', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

// 评价表单
const evaluationForm = reactive({
  repairId: '',
  rating: 5,
  speed: 5,
  attitude: 5,
  quality: 5,
  comment: '',
  suggestion: ''
})

// 评价验证规则
const evaluationRules: FormRules = {
  rating: [
    { required: true, message: '请评分', trigger: 'change' }
  ],
  comment: [
    { required: true, message: '请输入评价内容', trigger: 'blur' },
    { min: 5, message: '评价内容不少于5个字', trigger: 'blur' }
  ]
}

// 报修项目列表（根据类别动态变化）
const repairItems = computed(() => {
  const itemsMap: Record<string, any[]> = {
    facility: [
      { label: '床铺损坏', value: 'bed' },
      { label: '桌椅损坏', value: 'desk' },
      { label: '柜子损坏', value: 'cabinet' },
      { label: '墙面损坏', value: 'wall' }
    ],
    electric: [
      { label: '灯具故障', value: 'light' },
      { label: '插座故障', value: 'socket' },
      { label: '空调故障', value: 'ac' },
      { label: '风扇故障', value: 'fan' }
    ],
    plumbing: [
      { label: '水龙头漏水', value: 'faucet' },
      { label: '下水道堵塞', value: 'drain' },
      { label: '马桶故障', value: 'toilet' },
      { label: '热水器故障', value: 'heater' }
    ],
    door: [
      { label: '门锁损坏', value: 'lock' },
      { label: '门把手损坏', value: 'handle' },
      { label: '窗户损坏', value: 'window' },
      { label: '纱窗损坏', value: 'screen' }
    ],
    other: [
      { label: '其他问题', value: 'other' }
    ]
  }
  return itemsMap[repairForm.category] || []
})

// 报修记录列表
const repairList = ref<any[]>([])

// 获取报修记录列表
async function fetchRepairList() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      status: filterStatus.value
    }

    const response = await dormApi.getMyRepairs(params)

    if (response.code === 200) {
      repairList.value = response.data.records || []
      total.value = response.data.total || 0

      // 模拟数据
      if (repairList.value.length === 0) {
        repairList.value = [
          {
            id: '1',
            repairNo: 'BX202510120001',
            category: 'electric',
            item: 'light',
            buildingName: '梅园3栋',
            roomNumber: '301',
            urgency: 'urgent',
            description: '宿舍的日光灯不亮了，影响晚上学习',
            createTime: '2025-10-12 14:30',
            processTime: '2025-10-12 16:00',
            status: 'processing',
            repairman: '李师傅',
            repairmanPhone: '13800138001',
            expectedTime: '2025-10-12 18:00',
            images: [
              { url: 'https://via.placeholder.com/200x200' }
            ],
            timeline: [
              { time: '2025-10-12 14:30', title: '提交报修', status: 'success', operator: '学生' },
              { time: '2025-10-12 15:00', title: '已接单', status: 'success', operator: '维修中心' },
              { time: '2025-10-12 16:00', title: '维修中', status: 'process', operator: '李师傅', content: '正在前往维修' }
            ]
          },
          {
            id: '2',
            repairNo: 'BX202510110002',
            category: 'plumbing',
            item: 'faucet',
            buildingName: '梅园3栋',
            roomNumber: '301',
            urgency: 'normal',
            description: '洗手台水龙头漏水，需要更换',
            createTime: '2025-10-11 10:00',
            processTime: '2025-10-11 14:00',
            completedTime: '2025-10-11 16:00',
            status: 'completed',
            repairman: '王师傅',
            repairmanPhone: '13800138002',
            feedback: '水龙头已更换，问题已解决',
            images: [
              { url: 'https://via.placeholder.com/200x200' },
              { url: 'https://via.placeholder.com/200x200' }
            ],
            timeline: [
              { time: '2025-10-11 10:00', title: '提交报修', status: 'success', operator: '学生' },
              { time: '2025-10-11 11:00', title: '已接单', status: 'success', operator: '维修中心' },
              { time: '2025-10-11 14:00', title: '维修中', status: 'success', operator: '王师傅' },
              { time: '2025-10-11 16:00', title: '已完成', status: 'success', operator: '王师傅', content: '水龙头已更换' }
            ]
          },
          {
            id: '3',
            repairNo: 'BX202510100003',
            category: 'facility',
            item: 'desk',
            buildingName: '梅园3栋',
            roomNumber: '301',
            urgency: 'normal',
            description: '书桌抽屉损坏，无法正常使用',
            createTime: '2025-10-10 09:00',
            status: 'evaluated',
            repairman: '张师傅',
            rating: 5,
            comment: '维修及时，服务态度很好',
            images: []
          }
        ]
      }
    }
  } catch (error) {
    console.error('获取报修记录失败:', error)
    ElMessage.error('获取报修记录失败')
  } finally {
    loading.value = false
  }
}

// 显示报修申请对话框
function showRepairDialog() {
  repairDialogVisible.value = true
  // 重置表单
  repairFormRef.value?.resetFields()
  repairForm.images = []
  repairForm.location = '梅园3栋 301' // 从用户宿舍信息获取
  repairForm.contactPhone = '13800138000' // 从用户信息获取
}

// 处理类别变化
function handleCategoryChange() {
  repairForm.item = '' // 清空已选项目
}

// 提交报修申请
async function submitRepairApplication() {
  if (!repairFormRef.value) return

  await repairFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      // 先上传图片
      const imageUrls = []
      for (const file of repairForm.images) {
        if (file.raw) {
          const uploadResponse = await fileApi.uploadImage(file.raw)
          if (uploadResponse.code === 200) {
            imageUrls.push(uploadResponse.data.url)
          }
        }
      }

      // 提交报修申请
      const response = await dormApi.createRepair({
        ...repairForm,
        images: imageUrls
      })

      if (response.code === 200) {
        ElMessage.success('报修申请提交成功')
        repairDialogVisible.value = false
        fetchRepairList()
      } else {
        ElMessage.error(response.message || '提交失败')
      }
    } catch (error) {
      ElMessage.error('提交失败，请重试')
    }
  })
}

// 显示报修详情
async function showRepairDetail(repair: any) {
  try {
    const response = await dormApi.getRepairDetail(repair.id)

    if (response.code === 200) {
      currentRepair.value = response.data
      detailDialogVisible.value = true
    }
  } catch (error) {
    // 使用当前数据
    currentRepair.value = repair
    detailDialogVisible.value = true
  }
}

// 取消报修
function cancelRepair(repair: any) {
  ElMessageBox.confirm(
    '确定要取消这条报修申请吗？',
    '取消确认',
    {
      confirmButtonText: '确定取消',
      cancelButtonText: '暂不取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const response = await dormApi.cancelRepair(repair.id)

      if (response.code === 200) {
        ElMessage.success('报修已取消')
        fetchRepairList()
        detailDialogVisible.value = false
      } else {
        ElMessage.error(response.message || '取消失败')
      }
    } catch (error) {
      ElMessage.error('取消失败，请重试')
    }
  }).catch(() => {})
}

// 催办报修
function 催办报修(repair: any) {
  ElMessage.info('已发送催办通知，维修人员会尽快处理')
  // TODO: 调用催办API
}

// 评价报修
function evaluateRepair(repair: any) {
  evaluationForm.repairId = repair.id
  evaluationDialogVisible.value = true
  // 重置评价表单
  evaluationFormRef.value?.resetFields()
  evaluationForm.rating = 5
  evaluationForm.speed = 5
  evaluationForm.attitude = 5
  evaluationForm.quality = 5
}

// 提交评价
async function submitEvaluation() {
  if (!evaluationFormRef.value) return

  await evaluationFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      const response = await dormApi.evaluateRepair(
        evaluationForm.repairId,
        evaluationForm
      )

      if (response.code === 200) {
        ElMessage.success('评价提交成功')
        evaluationDialogVisible.value = false
        fetchRepairList()
      } else {
        ElMessage.error(response.message || '提交失败')
      }
    } catch (error) {
      ElMessage.error('提交失败，请重试')
    }
  })
}

// 图片上传前的钩子
const beforeUpload: UploadProps['beforeUpload'] = (rawFile) => {
  if (rawFile.size / 1024 / 1024 > 5) {
    ElMessage.error('图片大小不能超过5MB')
    return false
  }
  return true
}

// 预览图片
const handlePreview: UploadProps['onPreview'] = (uploadFile) => {
  previewImageUrl.value = uploadFile.url!
  previewDialogVisible.value = true
}

// 移除图片
const handleRemove: UploadProps['onRemove'] = (uploadFile) => {
  // 移除操作已由v-model自动处理
  console.log('图片已移除:', uploadFile)
}

// 禁用日期（不能选择过去的时间）
function disabledDate(date: Date) {
  return date < new Date()
}

// 筛选变化
function handleFilterChange() {
  currentPage.value = 1
  fetchRepairList()
}

// 分页变化
function handleSizeChange(val: number) {
  pageSize.value = val
  currentPage.value = 1
  fetchRepairList()
}

function handlePageChange(val: number) {
  currentPage.value = val
  fetchRepairList()
}

// 获取类别标签类型
function getCategoryTagType(category: string) {
  const types: Record<string, string> = {
    facility: '',
    electric: 'warning',
    plumbing: 'primary',
    door: 'success',
    other: 'info'
  }
  return types[category] || 'info'
}

// 获取类别文本
function getCategoryText(category: string) {
  const texts: Record<string, string> = {
    facility: '设施',
    electric: '电器',
    plumbing: '水暖',
    door: '门窗',
    other: '其他'
  }
  return texts[category] || category
}

// 获取项目文本
function getItemText(category: string, item: string) {
  const itemsMap: Record<string, Record<string, string>> = {
    facility: {
      bed: '床铺损坏',
      desk: '桌椅损坏',
      cabinet: '柜子损坏',
      wall: '墙面损坏'
    },
    electric: {
      light: '灯具故障',
      socket: '插座故障',
      ac: '空调故障',
      fan: '风扇故障'
    },
    plumbing: {
      faucet: '水龙头漏水',
      drain: '下水道堵塞',
      toilet: '马桶故障',
      heater: '热水器故障'
    },
    door: {
      lock: '门锁损坏',
      handle: '门把手损坏',
      window: '窗户损坏',
      screen: '纱窗损坏'
    },
    other: {
      other: '其他问题'
    }
  }
  return itemsMap[category]?.[item] || item
}

// 获取紧急程度标签类型
function getUrgencyTagType(urgency: string) {
  const types: Record<string, string> = {
    normal: 'info',
    urgent: 'warning',
    very_urgent: 'danger'
  }
  return types[urgency] || 'info'
}

// 获取紧急程度文本
function getUrgencyText(urgency: string) {
  const texts: Record<string, string> = {
    normal: '一般',
    urgent: '紧急',
    very_urgent: '非常紧急'
  }
  return texts[urgency] || urgency
}

// 获取状态类型
function getStatusType(status: string) {
  const types: Record<string, string> = {
    pending: 'warning',
    processing: 'primary',
    completed: 'success',
    evaluated: 'success',
    cancelled: 'info'
  }
  return types[status] || 'info'
}

// 获取状态文本
function getStatusText(status: string) {
  const texts: Record<string, string> = {
    pending: '待处理',
    processing: '处理中',
    completed: '已完成',
    evaluated: '已评价',
    cancelled: '已取消'
  }
  return texts[status] || status
}

// 获取时间轴颜色
function getTimelineColor(status: string) {
  const colors: Record<string, string> = {
    success: '#67C23A',
    process: '#409EFF',
    wait: '#909399'
  }
  return colors[status] || '#909399'
}

// 组件挂载
onMounted(() => {
  fetchRepairList()
})
</script>

<style lang="scss" scoped>
.repair-container {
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

// 报修列表卡片
.repair-list-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-actions {
      display: flex;
      gap: 10px;
    }
  }

  .repair-expand {
    padding: 20px;

    .repair-images {
      display: flex;
      gap: 10px;
      flex-wrap: wrap;
    }

    .repair-timeline {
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

        .timeline-operator {
          color: #909399;
          font-size: 14px;
        }

        .timeline-detail {
          margin-top: 5px;
          color: #606266;
          font-size: 14px;
        }
      }
    }

    .repair-evaluation {
      margin-top: 20px;
      padding-top: 20px;
      border-top: 1px solid #ebeef5;

      h4 {
        font-size: 16px;
        margin-bottom: 15px;
      }
    }
  }

  .pagination-container {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }
}

// 详情对话框
.repair-detail {
  .detail-actions {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #ebeef5;
    text-align: center;
  }
}

// 响应式
@media screen and (max-width: 768px) {
  .repair-container {
    padding: 10px;
  }

  .quick-actions {
    .el-col {
      margin-bottom: 10px;
    }
  }

  .repair-list-card {
    :deep(.el-table) {
      .el-table__cell {
        padding: 8px 0;
      }
    }
  }
}
</style>
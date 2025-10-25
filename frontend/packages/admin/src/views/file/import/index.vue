<!--
  用户批量导入页面

  @author BaSui
  @date 2025-10-11
  @description Excel批量导入用户、下载模板、导入结果展示
-->
<template>
  <div class="import-container">
    <!-- 操作指引卡片 -->
    <el-card class="guide-card">
      <template #header>
        <div class="card-header">
          <el-icon><InfoFilled /></el-icon>
          <span>批量导入操作指引</span>
        </div>
      </template>

      <el-steps :active="currentStep" finish-status="success" align-center>
        <el-step title="下载模板" description="下载Excel导入模板" />
        <el-step title="填写数据" description="按模板格式填写用户信息" />
        <el-step title="上传文件" description="上传填写好的Excel文件" />
        <el-step title="查看结果" description="查看导入结果和错误信息" />
      </el-steps>

      <div class="guide-actions">
        <el-button type="primary" size="large" @click="handleDownloadTemplate">
          <el-icon><Download /></el-icon>
          下载导入模板
        </el-button>
        <el-button type="success" size="large" @click="handleShowUpload">
          <el-icon><Upload /></el-icon>
          上传Excel文件
        </el-button>
      </div>
    </el-card>

    <!-- 模板说明卡片 -->
    <el-card class="template-card">
      <template #header>
        <div class="card-header">
          <el-icon><Document /></el-icon>
          <span>模板说明</span>
        </div>
      </template>

      <el-alert
        title="重要提示"
        type="warning"
        :closable="false"
        style="margin-bottom: 20px;"
      >
        <ul style="margin: 5px 0; padding-left: 20px;">
          <li>请严格按照模板格式填写，不要修改表头</li>
          <li>必填字段不能为空，否则导入失败</li>
          <li>用户名必须唯一，重复会导致导入失败</li>
          <li>支持xlsx和xls格式，单次最多导入1000条</li>
          <li>导入大量数据时请耐心等待，不要刷新页面</li>
        </ul>
      </el-alert>

      <el-table :data="templateFields" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="field" label="字段名" width="150" />
        <el-table-column prop="description" label="说明" min-width="200" />
        <el-table-column prop="required" label="是否必填" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.required ? 'danger' : 'info'" size="small">
              {{ row.required ? '必填' : '选填' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="example" label="示例" width="180" />
        <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
      </el-table>
    </el-card>

    <!-- 上传文件卡片 -->
    <el-card class="upload-card" v-if="showUpload">
      <template #header>
        <div class="card-header">
          <el-icon><Upload /></el-icon>
          <span>上传Excel文件</span>
        </div>
      </template>

      <el-upload
        v-model:file-list="fileList"
        class="upload-demo"
        drag
        action="#"
        :auto-upload="false"
        :limit="1"
        :on-exceed="handleExceed"
        :on-change="handleFileChange"
        accept=".xlsx,.xls"
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          将Excel文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            仅支持xlsx、xls格式文件，单次最多导入1000条数据
          </div>
        </template>
      </el-upload>

      <div class="upload-actions" v-if="fileList.length > 0">
        <el-button @click="handleCancelUpload">取消上传</el-button>
        <el-button type="primary" :loading="importLoading" @click="handleImport">
          <el-icon><CircleCheck /></el-icon>
          开始导入
        </el-button>
      </div>
    </el-card>

    <!-- 导入结果卡片 -->
    <el-card class="result-card" v-if="importResult">
      <template #header>
        <div class="card-header">
          <el-icon><DataAnalysis /></el-icon>
          <span>导入结果</span>
        </div>
      </template>

      <el-result
        :icon="importResult.success ? 'success' : 'warning'"
        :title="importResult.success ? '导入成功！' : '导入部分成功'"
        :sub-title="getResultSubTitle()"
      >
        <template #extra>
          <el-button type="primary" @click="handleQuery">刷新用户列表</el-button>
          <el-button @click="handleResetImport">重新导入</el-button>
        </template>
      </el-result>

      <el-divider />

      <el-descriptions :column="3" border>
        <el-descriptions-item label="总计">
          <span class="stat-number">{{ importResult.total }}</span> 条
        </el-descriptions-item>
        <el-descriptions-item label="成功">
          <span class="stat-number success">{{ importResult.successCount }}</span> 条
        </el-descriptions-item>
        <el-descriptions-item label="失败">
          <span class="stat-number danger">{{ importResult.failCount }}</span> 条
        </el-descriptions-item>
      </el-descriptions>

      <!-- 错误详情 -->
      <div v-if="importResult.errors && importResult.errors.length > 0" style="margin-top: 20px;">
        <el-divider content-position="left">
          <span style="color: #f56c6c; font-weight: bold;">错误详情</span>
        </el-divider>

        <el-alert
          title="以下数据导入失败，请修改后重新导入"
          type="error"
          :closable="false"
          style="margin-bottom: 15px;"
        />

        <el-table :data="importResult.errors" border stripe max-height="400">
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="row" label="行号" width="80" align="center">
            <template #default="{ row }">
              <el-tag type="danger" size="small">第{{ row.row }}行</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="data" label="数据内容" min-width="200" show-overflow-tooltip />
          <el-table-column prop="reason" label="失败原因" min-width="250" show-overflow-tooltip>
            <template #default="{ row }">
              <span style="color: #f56c6c;">{{ row.reason }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 成功数据预览 -->
      <div v-if="importResult.successData && importResult.successData.length > 0" style="margin-top: 20px;">
        <el-divider content-position="left">
          <span style="color: #67c23a; font-weight: bold;">成功导入数据预览</span>
        </el-divider>

        <el-table :data="importResult.successData.slice(0, 10)" border stripe max-height="400">
          <el-table-column type="index" label="序号" width="60" align="center" />
          <el-table-column prop="username" label="用户名" width="120" />
          <el-table-column prop="realName" label="姓名" width="100" />
          <el-table-column prop="gender" label="性别" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.gender === '男' ? 'primary' : 'danger'" size="small">
                {{ row.gender }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="120" />
          <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
          <el-table-column prop="departmentName" label="部门" width="120" />
        </el-table>

        <div v-if="importResult.successData.length > 10" style="margin-top: 10px; text-align: center; color: #909399;">
          仅显示前10条数据，共成功导入{{ importResult.successCount }}条
        </div>
      </div>
    </el-card>

    <!-- 历史导入记录 -->
    <el-card class="history-card">
      <template #header>
        <div class="card-header">
          <el-icon><Clock /></el-icon>
          <span>导入历史记录</span>
          <el-button type="info" size="small" @click="handleRefreshHistory" style="margin-left: auto;">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>

      <el-table v-loading="historyLoading" :data="historyData" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="fileName" label="文件名" min-width="200" show-overflow-tooltip />
        <el-table-column prop="total" label="总计" width="80" align="center" />
        <el-table-column prop="successCount" label="成功" width="80" align="center">
          <template #default="{ row }">
            <span class="success-text">{{ row.successCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="failCount" label="失败" width="80" align="center">
          <template #default="{ row }">
            <span class="danger-text">{{ row.failCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="100" />
        <el-table-column prop="importTime" label="导入时间" width="160" />
        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleViewHistory(row)">
              <el-icon><View /></el-icon>
              查看详情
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import {
  InfoFilled, Download, Upload, Document, CircleCheck,
  DataAnalysis, Clock, Refresh, View, UploadFilled
} from '@element-plus/icons-vue'
import type { UploadProps, UploadUserFile } from 'element-plus'
import { downloadTemplate, importUsers, type ImportResult } from '@smart-campus/common'  // 艹，用户导入API

/**
 * 当前步骤
 */
const currentStep = ref(0)

/**
 * 是否显示上传区域
 */
const showUpload = ref(false)

/**
 * 文件列表
 */
const fileList = ref<UploadUserFile[]>([])

/**
 * 导入加载状态
 */
const importLoading = ref(false)

/**
 * 导入结果
 */
interface ImportResult {
  success: boolean
  total: number
  successCount: number
  failCount: number
  errors?: Array<{
    row: number
    data: string
    reason: string
  }>
  successData?: Array<{
    username: string
    realName: string
    gender: string
    phone: string
    email: string
    departmentName: string
  }>
}

const importResult = ref<ImportResult | null>(null)

/**
 * 模板字段说明
 */
const templateFields = [
  {
    field: '用户名',
    description: '登录系统使用的用户名',
    required: true,
    example: 'zhangsan',
    remark: '英文+数字，长度3-20字符，系统内唯一'
  },
  {
    field: '姓名',
    description: '用户真实姓名',
    required: true,
    example: '张三',
    remark: '中文或英文，长度2-50字符'
  },
  {
    field: '性别',
    description: '用户性别',
    required: true,
    example: '男',
    remark: '只能填写"男"或"女"'
  },
  {
    field: '手机号',
    description: '联系手机号码',
    required: true,
    example: '13800138000',
    remark: '11位数字，必须是有效的手机号'
  },
  {
    field: '邮箱',
    description: '电子邮箱地址',
    required: false,
    example: 'zhangsan@example.com',
    remark: '必须是有效的邮箱格式'
  },
  {
    field: '部门',
    description: '所属部门名称',
    required: false,
    example: '技术部',
    remark: '填写系统中已存在的部门名称'
  },
  {
    field: '角色',
    description: '用户角色',
    required: false,
    example: '教师',
    remark: '填写系统中已存在的角色名称，多个角色用逗号分隔'
  },
  {
    field: '初始密码',
    description: '用户初始登录密码',
    required: false,
    example: '123456',
    remark: '不填写则默认为123456'
  }
]

/**
 * 历史记录数据
 */
const historyData = ref<any[]>([])
const historyLoading = ref(false)
const historyPagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

/**
 * 下载模板
 */
const handleDownloadTemplate = () => {
  try {
    const templateUrl = downloadTemplate()
    window.open(templateUrl, '_blank')
    ElMessage.success('模板下载成功，请按照模板格式填写数据')
    currentStep.value = 1
  } catch (error) {
    console.error('下载模板失败:', error)
    ElMessage.error('下载失败，请稍后重试')
  }
}

/**
 * 显示上传区域
 */
const handleShowUpload = () => {
  showUpload.value = true
  currentStep.value = 2
}

/**
 * 文件超出限制
 */
const handleExceed: UploadProps['onExceed'] = () => {
  ElMessage.warning('最多只能上传1个文件')
}

/**
 * 文件变化
 */
const handleFileChange = () => {
  if (fileList.value.length > 0) {
    currentStep.value = 2
  }
}

/**
 * 取消上传
 */
const handleCancelUpload = () => {
  fileList.value = []
  currentStep.value = 1
}

/**
 * 开始导入
 */
const handleImport = async () => {
  if (fileList.value.length === 0) {
    ElMessage.warning('请选择要导入的Excel文件')
    return
  }

  try {
    importLoading.value = true
    currentStep.value = 3

    // 调用真实API导入用户
    const result = await importUsers(fileList.value[0].raw!)

    // 转换ImportResult为页面需要的格式
    importResult.value = {
      success: result.failCount === 0,
      total: result.totalCount,
      successCount: result.successCount,
      failCount: result.failCount,
      errors: result.errors.map((error, index) => ({
        row: index + 1,
        data: '',
        reason: error
      })),
      successData: []  // 艹，后端没返回成功数据列表，保持空数组
    }

    currentStep.value = 3
    ElMessage.success(`导入完成！成功导入${result.successCount}条数据，失败${result.failCount}条`)
  } catch (error) {
    console.error('导入失败:', error)
    ElMessage.error('导入失败，请检查文件格式是否正确')
  } finally {
    importLoading.value = false
  }
}

/**
 * 获取结果副标题
 */
const getResultSubTitle = (): string => {
  if (!importResult.value) return ''
  const { total, successCount, failCount } = importResult.value
  return `共${total}条数据，成功${successCount}条，失败${failCount}条`
}

/**
 * 重新导入
 */
const handleResetImport = () => {
  importResult.value = null
  fileList.value = []
  currentStep.value = 0
  showUpload.value = false
}

/**
 * 刷新用户列表
 */
const handleQuery = () => {
  ElMessage.info('请前往用户管理页面查看导入的用户')
  // TODO: 跳转到用户管理页面或刷新用户列表
}

/**
 * 刷新历史记录
 */
const handleRefreshHistory = async () => {
  historyLoading.value = true
  try {
    // TODO: 调用API查询历史记录
    // Mock数据
    historyData.value = [
      {
        id: 1,
        fileName: '教师信息导入_2025-10-11.xlsx',
        total: 50,
        successCount: 45,
        failCount: 5,
        status: 'PARTIAL',
        operatorName: '管理员',
        importTime: '2025-10-11 10:30:00'
      },
      {
        id: 2,
        fileName: '学生信息导入_2025-10-10.xlsx',
        total: 100,
        successCount: 100,
        failCount: 0,
        status: 'SUCCESS',
        operatorName: '管理员',
        importTime: '2025-10-10 15:20:00'
      },
      {
        id: 3,
        fileName: '用户信息导入_2025-10-09.xlsx',
        total: 30,
        successCount: 0,
        failCount: 30,
        status: 'FAILED',
        operatorName: '管理员',
        importTime: '2025-10-09 09:00:00'
      }
    ]
    historyPagination.total = 3
  } catch (error) {
    console.error('查询历史记录失败:', error)
    ElMessage.error('查询失败，请稍后重试')
  } finally {
    historyLoading.value = false
  }
}

/**
 * 获取状态类型
 */
const getStatusType = (status: string): string => {
  const typeMap: Record<string, string> = {
    SUCCESS: 'success',
    PARTIAL: 'warning',
    FAILED: 'danger'
  }
  return typeMap[status] || 'info'
}

/**
 * 获取状态文本
 */
const getStatusText = (status: string): string => {
  const textMap: Record<string, string> = {
    SUCCESS: '全部成功',
    PARTIAL: '部分成功',
    FAILED: '全部失败'
  }
  return textMap[status] || '未知'
}

/**
 * 查看历史详情
 */
const handleViewHistory = (row: any) => {
  ElMessage.info('查看导入详情功能开发中...')
  // TODO: 显示历史导入详情
}

/**
 * 页面初始化
 */
import { onMounted } from 'vue'
onMounted(() => {
  handleRefreshHistory()
})
</script>

<style scoped lang="scss">
.import-container {
  .guide-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: bold;
    }

    .el-steps {
      margin: 30px 0;
    }

    .guide-actions {
      display: flex;
      justify-content: center;
      gap: 20px;
      margin-top: 30px;
    }
  }

  .template-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: bold;
    }
  }

  .upload-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: bold;
    }

    .upload-demo {
      margin-bottom: 20px;
    }

    .upload-actions {
      display: flex;
      justify-content: center;
      gap: 10px;
    }
  }

  .result-card {
    margin-bottom: 20px;

    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: bold;
    }

    .stat-number {
      font-size: 24px;
      font-weight: bold;
      color: #409eff;

      &.success {
        color: #67c23a;
      }

      &.danger {
        color: #f56c6c;
      }
    }
  }

  .history-card {
    .card-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: bold;
    }

    .el-pagination {
      margin-top: 20px;
      justify-content: flex-end;
    }

    .success-text {
      color: #67c23a;
      font-weight: bold;
    }

    .danger-text {
      color: #f56c6c;
      font-weight: bold;
    }
  }
}
</style>

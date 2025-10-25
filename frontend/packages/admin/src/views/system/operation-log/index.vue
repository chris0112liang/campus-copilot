<template>
  <div class="operation-log-container">
    <h2 class="page-title">操作日志</h2>

    <!-- 搜索表单 -->
    <el-card class="search-card">
      <el-form :model="searchForm" :inline="true">
        <el-form-item label="模块名称">
          <el-input v-model="searchForm.module" placeholder="请输入模块名称" clearable />
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select v-model="searchForm.operationType" placeholder="请选择操作类型" clearable>
            <el-option label="创建" value="CREATE" />
            <el-option label="更新" value="UPDATE" />
            <el-option label="删除" value="DELETE" />
            <el-option label="查询" value="QUERY" />
            <el-option label="登录" value="LOGIN" />
            <el-option label="登出" value="LOGOUT" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作用户">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="操作状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="danger" @click="handleClear">清空日志</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" border stripe>
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="module" label="模块名称" width="120" />
        <el-table-column prop="operationType" label="操作类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getOperationTypeTag(row.operationType)">
              {{ getOperationTypeLabel(row.operationType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="操作描述" width="200" show-overflow-tooltip />
        <el-table-column prop="method" label="请求方法" width="100" />
        <el-table-column prop="requestUrl" label="请求URL" width="200" show-overflow-tooltip />
        <el-table-column prop="username" label="操作用户" width="120" />
        <el-table-column prop="ipAddress" label="IP地址" width="150" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="执行时长" width="100" align="center">
          <template #default="{ row }">
            <span v-if="row.duration !== undefined">{{ row.duration }}ms</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="操作时间" width="180" />
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">详情</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="fetchData"
        @size-change="fetchData"
      />
    </el-card>

    <!-- 详情抽屉 -->
    <el-drawer
      v-model="drawerVisible"
      title="操作日志详情"
      size="50%"
      direction="rtl"
    >
      <div v-if="currentLog" class="log-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="日志ID">{{ currentLog.id }}</el-descriptions-item>
          <el-descriptions-item label="模块名称">{{ currentLog.module }}</el-descriptions-item>
          <el-descriptions-item label="操作类型">
            <el-tag :type="getOperationTypeTag(currentLog.operationType)">
              {{ getOperationTypeLabel(currentLog.operationType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作描述">{{ currentLog.description || '-' }}</el-descriptions-item>
          <el-descriptions-item label="请求方法">{{ currentLog.method }}</el-descriptions-item>
          <el-descriptions-item label="请求URL">{{ currentLog.requestUrl }}</el-descriptions-item>
          <el-descriptions-item label="操作用户">{{ currentLog.username || '-' }}</el-descriptions-item>
          <el-descriptions-item label="IP地址">{{ currentLog.ipAddress || '-' }}</el-descriptions-item>
          <el-descriptions-item label="操作状态">
            <el-tag :type="currentLog.status === 1 ? 'success' : 'danger'">
              {{ currentLog.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="执行时长">
            {{ currentLog.duration !== undefined ? `${currentLog.duration}ms` : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="操作时间">{{ currentLog.createdAt || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <h3>请求参数</h3>
        <el-input
          v-model="currentLog.requestParams"
          type="textarea"
          :rows="6"
          readonly
          placeholder="无请求参数"
        />

        <el-divider />

        <h3>响应结果</h3>
        <el-input
          v-model="currentLog.responseResult"
          type="textarea"
          :rows="6"
          readonly
          placeholder="无响应结果"
        />

        <template v-if="currentLog.status === 0 && currentLog.errorMessage">
          <el-divider />
          <h3>错误信息</h3>
          <el-alert
            :title="currentLog.errorMessage"
            type="error"
            :closable="false"
            show-icon
          />
        </template>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { operationLogApi, type PageResult } from '@smart-campus/common'
import type { OperationLog } from '@smart-campus/common/api/modules/operation-log'
import { ElMessage, ElMessageBox } from 'element-plus'

const searchForm = reactive({
  module: '',
  operationType: '',
  username: '',
  status: undefined as 0 | 1 | undefined
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const tableData = ref<OperationLog[]>([])
const drawerVisible = ref(false)
const currentLog = ref<OperationLog | null>(null)

// 操作类型标签
const getOperationTypeTag = (type: string) => {
  const map: Record<string, string> = {
    CREATE: 'success',
    UPDATE: 'warning',
    DELETE: 'danger',
    QUERY: 'info',
    LOGIN: 'primary',
    LOGOUT: ''
  }
  return map[type] || 'info'
}

// 操作类型文本
const getOperationTypeLabel = (type: string) => {
  const map: Record<string, string> = {
    CREATE: '创建',
    UPDATE: '更新',
    DELETE: '删除',
    QUERY: '查询',
    LOGIN: '登录',
    LOGOUT: '登出'
  }
  return map[type] || type
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

// 重置
const handleReset = () => {
  searchForm.module = ''
  searchForm.operationType = ''
  searchForm.username = ''
  searchForm.status = undefined
  pagination.current = 1
  fetchData()
}

// 查看详情
const handleView = async (row: OperationLog) => {
  try {
    currentLog.value = await operationLogApi.getOperationLogById(row.id)
    drawerVisible.value = true
  } catch (error: any) {
    ElMessage.error(error.message || '获取详情失败')
  }
}

// 删除
const handleDelete = async (row: OperationLog) => {
  await ElMessageBox.confirm('确认删除该日志记录吗？', '提示', {
    type: 'warning'
  })

  try {
    await operationLogApi.deleteOperationLog(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error: any) {
    ElMessage.error(error.message || '删除失败')
  }
}

// 清空日志
const handleClear = async () => {
  await ElMessageBox.confirm('确认清空所有操作日志吗？此操作不可恢复！', '警告', {
    type: 'warning',
    confirmButtonText: '确认清空',
    confirmButtonClass: 'el-button--danger'
  })

  try {
    await operationLogApi.clearOperationLogs()
    ElMessage.success('清空成功')
    fetchData()
  } catch (error: any) {
    ElMessage.error(error.message || '清空失败')
  }
}

// 获取数据
const fetchData = async () => {
  try {
    const result: PageResult<OperationLog> = await operationLogApi.getOperationLogList({
      current: pagination.current,
      size: pagination.size,
      module: searchForm.module || undefined,
      operationType: searchForm.operationType || undefined,
      username: searchForm.username || undefined,
      status: searchForm.status
    })

    tableData.value = result.records
    pagination.total = result.total
  } catch (error: any) {
    ElMessage.error(error.message || '获取数据失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.operation-log-container {
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 20px;
  }

  .search-card {
    margin-bottom: 20px;
  }

  .table-card {
    .el-pagination {
      margin-top: 20px;
      justify-content: flex-end;
    }
  }

  .log-detail {
    padding: 0 20px 20px;

    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #303133;
      margin: 20px 0 10px;
    }

    .el-divider {
      margin: 20px 0;
    }

    .el-descriptions {
      margin-bottom: 20px;
    }

    .el-textarea {
      :deep(textarea) {
        font-family: 'Courier New', monospace;
        font-size: 12px;
      }
    }
  }
}
</style>

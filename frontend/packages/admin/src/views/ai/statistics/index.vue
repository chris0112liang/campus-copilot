<template>
  <div class="statistics-container">
    <h2 class="page-title">AI使用统计</h2>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-cards">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409eff;">
              <el-icon :size="32"><ChatDotRound /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ totalRequests }}</div>
              <div class="stat-label">总请求次数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67c23a;">
              <el-icon :size="32"><Coin /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ totalTokens.toLocaleString() }}</div>
              <div class="stat-label">总Token消耗</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6a23c;">
              <el-icon :size="32"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ avgResponseTime }}ms</div>
              <div class="stat-label">平均响应时间</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f56c6c;">
              <el-icon :size="32"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ successRate }}%</div>
              <div class="stat-label">成功率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-section">
      <!-- 模型使用分布 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>AI模型使用分布</span>
          </template>
          <div class="chart-wrapper">
            <div class="model-stats">
              <div
                v-for="model in modelStats"
                :key="model.name"
                class="model-item"
              >
                <div class="model-header">
                  <span class="model-name">{{ model.name }}</span>
                  <span class="model-count">{{ model.count }}次</span>
                </div>
                <el-progress
                  :percentage="model.percentage"
                  :color="model.color"
                  :stroke-width="16"
                />
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 功能使用统计 -->
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <span>功能使用统计</span>
          </template>
          <div class="chart-wrapper">
            <div class="function-stats">
              <div
                v-for="func in functionStats"
                :key="func.name"
                class="function-item"
              >
                <div class="function-info">
                  <el-icon :size="24" :style="{ color: func.color }">
                    <component :is="func.icon" />
                  </el-icon>
                  <div class="function-text">
                    <div class="function-name">{{ func.name }}</div>
                    <div class="function-count">{{ func.count }}次使用</div>
                  </div>
                </div>
                <div class="function-percentage">{{ func.percentage }}%</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 使用趋势 -->
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>使用趋势（最近7天）</span>
              <el-radio-group v-model="trendType" size="small">
                <el-radio-button label="requests">请求次数</el-radio-button>
                <el-radio-button label="tokens">Token消耗</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div class="chart-wrapper trend-chart">
            <div class="trend-line">
              <div
                v-for="(item, index) in trendData"
                :key="index"
                class="trend-point"
              >
                <div
                  class="trend-bar"
                  :style="{ height: `${item.value}%` }"
                ></div>
                <div class="trend-label">
                  <div class="trend-date">{{ item.date }}</div>
                  <div class="trend-value">{{ item.rawValue }}</div>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 详细记录 -->
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="table-card">
          <template #header>
            <div class="card-header">
              <span>最近使用记录</span>
              <el-button type="primary" size="small" @click="handleExport">
                导出报表
              </el-button>
            </div>
          </template>

          <el-table :data="recentRecords" border stripe>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="model" label="模型" width="120">
              <template #default="{ row }">
                <el-tag :type="getModelTagType(row.model)" size="small">
                  {{ row.model }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="function" label="功能" width="120" />
            <el-table-column prop="user" label="用户" width="120" />
            <el-table-column prop="tokens" label="Token消耗" width="120" align="center" />
            <el-table-column prop="responseTime" label="响应时间(ms)" width="140" align="center" />
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 'success' ? 'success' : 'danger'" size="small">
                  {{ row.status === 'success' ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="timestamp" label="请求时间" width="180" />
          </el-table>

          <el-pagination
            v-model:current-page="pagination.current"
            v-model:page-size="pagination.size"
            :total="pagination.total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @current-change="fetchRecords"
            @size-change="fetchRecords"
          />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  ChatDotRound,
  Coin,
  Clock,
  CircleCheck,
  ChatLineRound,
  DocumentChecked,
  DataAnalysis
} from '@element-plus/icons-vue'
import { aiApi } from '@smart-campus/common'
const { getAiUsageStatistics } = aiApi

const totalRequests = ref(1234)
const totalTokens = ref(456789)
const avgResponseTime = ref(850)
const successRate = ref(98.5)
const trendType = ref('requests')

const pagination = reactive({
  current: 1,
  size: 10,
  total: 50
})

const modelStats = ref([
  { name: 'GPT-4', count: 580, percentage: 47, color: '#409eff' },
  { name: 'DeepSeek', count: 420, percentage: 34, color: '#67c23a' },
  { name: 'Gemini', count: 154, percentage: 12.5, color: '#e6a23c' },
  { name: 'z.ai', count: 80, percentage: 6.5, color: '#f56c6c' }
])

const functionStats = ref([
  { name: 'AI对话', count: 680, percentage: 55, icon: 'ChatLineRound', color: '#409eff' },
  { name: '作业批改', count: 420, percentage: 34, icon: 'DocumentChecked', color: '#67c23a' },
  { name: '数据分析', count: 134, percentage: 11, icon: 'DataAnalysis', color: '#e6a23c' }
])

const trendData = computed(() => {
  const baseData = trendType.value === 'requests'
    ? [120, 156, 189, 145, 178, 210, 236]
    : [15000, 19500, 23500, 18000, 22000, 26000, 29000]

  const max = Math.max(...baseData)

  return baseData.map((value, index) => ({
    date: `10-${String(3 + index).padStart(2, '0')}`,
    value: (value / max) * 100,
    rawValue: value.toLocaleString()
  }))
})

const recentRecords = ref([
  {
    id: 1,
    model: 'GPT-4',
    function: 'AI对话',
    user: '张三',
    tokens: 1250,
    responseTime: 850,
    status: 'success',
    timestamp: '2025-10-09 14:30:25'
  },
  {
    id: 2,
    model: 'DeepSeek',
    function: '作业批改',
    user: '李四',
    tokens: 3200,
    responseTime: 1200,
    status: 'success',
    timestamp: '2025-10-09 14:28:10'
  },
  {
    id: 3,
    model: 'Gemini',
    function: 'AI对话',
    user: '王五',
    tokens: 980,
    responseTime: 750,
    status: 'success',
    timestamp: '2025-10-09 14:25:45'
  }
])

const getModelTagType = (model: string) => {
  const typeMap: Record<string, any> = {
    'GPT-4': 'primary',
    'DeepSeek': 'success',
    'Gemini': 'warning',
    'z.ai': 'danger'
  }
  return typeMap[model] || 'info'
}

const fetchRecords = async () => {
  try {
    // 调用API获取记录
    // const response = await getAiUsageStatistics({ current: pagination.current, size: pagination.size })
    // recentRecords.value = response.data.records
    // pagination.total = response.data.total
  } catch (error: any) {
    ElMessage.error(error.message || '获取记录失败')
  }
}

const handleExport = () => {
  ElMessage.success('导出功能开发中...')
}
</script>

<style lang="scss" scoped>
.statistics-container {
  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 20px;
  }

  .stats-cards {
    margin-bottom: 20px;

    .stat-card {
      .stat-content {
        display: flex;
        align-items: center;
        gap: 16px;

        .stat-icon {
          width: 60px;
          height: 60px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          color: white;
        }

        .stat-info {
          flex: 1;

          .stat-value {
            font-size: 28px;
            font-weight: 600;
            color: #303133;
            margin-bottom: 4px;
          }

          .stat-label {
            font-size: 14px;
            color: #909399;
          }
        }
      }
    }
  }

  .charts-section {
    margin-bottom: 20px;
  }

  .chart-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .chart-wrapper {
      min-height: 300px;
      padding: 20px 0;

      .model-stats {
        .model-item {
          margin-bottom: 24px;

          &:last-child {
            margin-bottom: 0;
          }

          .model-header {
            display: flex;
            justify-content: space-between;
            margin-bottom: 8px;

            .model-name {
              font-weight: 600;
              color: #303133;
            }

            .model-count {
              color: #909399;
              font-size: 14px;
            }
          }
        }
      }

      .function-stats {
        .function-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 16px;
          border-radius: 8px;
          margin-bottom: 12px;
          background: #f5f7fa;
          transition: all 0.3s;

          &:hover {
            background: #ecf5ff;
            transform: translateX(4px);
          }

          .function-info {
            display: flex;
            align-items: center;
            gap: 12px;

            .function-text {
              .function-name {
                font-weight: 600;
                font-size: 16px;
                color: #303133;
                margin-bottom: 4px;
              }

              .function-count {
                font-size: 14px;
                color: #909399;
              }
            }
          }

          .function-percentage {
            font-size: 24px;
            font-weight: 600;
            color: #409eff;
          }
        }
      }

      &.trend-chart {
        .trend-line {
          display: flex;
          justify-content: space-around;
          align-items: flex-end;
          height: 280px;
          padding: 20px 0;

          .trend-point {
            flex: 1;
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 12px;

            .trend-bar {
              width: 40px;
              background: linear-gradient(180deg, #409eff 0%, #66b1ff 100%);
              border-radius: 4px 4px 0 0;
              min-height: 10px;
              transition: all 0.3s;

              &:hover {
                background: linear-gradient(180deg, #66b1ff 0%, #409eff 100%);
                transform: scaleY(1.05);
              }
            }

            .trend-label {
              text-align: center;

              .trend-date {
                font-size: 12px;
                color: #909399;
                margin-bottom: 4px;
              }

              .trend-value {
                font-size: 14px;
                font-weight: 600;
                color: #303133;
              }
            }
          }
        }
      }
    }
  }

  .table-card {
    .el-pagination {
      margin-top: 20px;
      justify-content: flex-end;
    }
  }
}
</style>

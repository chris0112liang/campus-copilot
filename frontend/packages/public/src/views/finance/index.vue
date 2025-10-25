<template>
  <PublicLayout>
    <div class="finance-page">
      <!-- 页面头部 - 渐变背景 -->
      <div class="page-header">
        <h1 class="page-title animate-fade-in-up">
          <span class="title-icon">💰</span>
          财务公开
        </h1>
        <p class="page-subtitle animate-fade-in-up-delay">
          预算决算 · 收费标准 · 财务透明
        </p>
      </div>

      <!-- 财务统计卡片 -->
      <div class="stats-section">
        <div
          v-for="(stat, index) in stats"
          :key="stat.label"
          class="stat-card animate-slide-in"
          :style="{ animationDelay: `${index * 100}ms` }"
        >
          <div class="stat-icon" :style="{ background: stat.color }">
            {{ stat.icon }}
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </div>

      <!-- 筛选区 - 美化版 -->
      <el-card class="filter-card animate-slide-down" shadow="never">
        <div class="filter-header">
          <span class="filter-title">🔍 筛选条件</span>
        </div>
        <el-form :model="queryParams" inline class="filter-form">
          <el-form-item label="关键词">
            <el-input
              v-model="queryParams.title"
              placeholder="请输入标题关键词"
              clearable
              style="width: 240px"
              prefix-icon="Search"
            />
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="queryParams.type" placeholder="全部类型" clearable style="width: 160px">
              <el-option label="预算" value="预算" />
              <el-option label="决算" value="决算" />
              <el-option label="收费标准" value="收费标准" />
            </el-select>
          </el-form-item>
          <el-form-item label="年度">
            <el-select v-model="queryParams.year" placeholder="全部年度" clearable style="width: 140px">
              <el-option
                v-for="year in years"
                :key="year"
                :label="year + '年'"
                :value="year"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch" :icon="Search" class="search-btn">
              查询
            </el-button>
            <el-button @click="handleReset" :icon="Refresh" class="reset-btn">
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 财务信息列表 -->
      <div class="list-section">
        <div class="list-header">
          <h3 class="section-title">
            <span class="list-icon">📋</span>
            财务信息
            <span class="count-badge">{{ total }}</span>
          </h3>
          <div class="view-switcher">
            <el-button-group>
              <el-button
                :type="viewMode === 'table' ? 'primary' : ''"
                size="small"
                @click="viewMode = 'table'"
              >
                表格视图
              </el-button>
              <el-button
                :type="viewMode === 'card' ? 'primary' : ''"
                size="small"
                @click="viewMode = 'card'"
              >
                卡片视图
              </el-button>
            </el-button-group>
          </div>
        </div>

        <el-card class="list-card" v-loading="loading" shadow="never">
          <el-empty v-if="tableData.length === 0" description="暂无数据" />

          <!-- 表格视图 -->
          <div v-else-if="viewMode === 'table'" class="table-view">
            <el-table
              :data="tableData"
              stripe
              style="width: 100%"
              @row-click="goToDetail"
              class="finance-table"
            >
              <el-table-column prop="title" label="标题" min-width="300">
                <template #default="{ row }">
                  <div class="title-cell">
                    <el-tag :type="getTypeTag(row.type)" size="small" class="type-tag">
                      {{ row.type }}
                    </el-tag>
                    <span class="title-text">{{ row.title }}</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="year" label="年度" width="120" align="center">
                <template #default="{ row }">
                  <span class="year-badge">{{ row.year }}年</span>
                </template>
              </el-table-column>
              <el-table-column prop="publishDate" label="发布日期" width="180" align="center">
                <template #default="{ row }">
                  <span class="date-text">📅 {{ formatDate(row.publishDate) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="viewCount" label="浏览次数" width="120" align="center">
                <template #default="{ row }">
                  <span class="view-count">👁️ {{ row.viewCount }}</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" align="center" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" link @click.stop="goToDetail(row.id)">
                    查看详情
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 卡片视图 -->
          <div v-else class="card-grid">
            <div
              v-for="(item, index) in tableData"
              :key="item.id"
              class="finance-card animate-fade-in-up"
              :style="{ animationDelay: `${index * 50}ms` }"
              @click="goToDetail(item.id)"
            >
              <div class="card-header">
                <div class="card-icon" :style="{ background: getTypeColor(item.type) }">
                  {{ getTypeIcon(item.type) }}
                </div>
                <el-tag :type="getTypeTag(item.type)" size="small">
                  {{ item.type }}
                </el-tag>
              </div>
              <div class="card-body">
                <h4 class="card-title">{{ item.title }}</h4>
                <div class="card-meta">
                  <div class="meta-row">
                    <span class="meta-item">
                      <i class="icon">📅</i>
                      {{ formatDate(item.publishDate) }}
                    </span>
                    <span class="year-tag">{{ item.year }}年</span>
                  </div>
                  <div class="meta-row">
                    <span class="meta-item">
                      <i class="icon">👁️</i>
                      {{ item.viewCount }} 次浏览
                    </span>
                  </div>
                </div>
              </div>
              <div class="card-footer">
                <span class="view-link">查看详情 →</span>
              </div>
            </div>
          </div>

          <!-- 分页 -->
          <div v-if="tableData.length > 0" class="pagination-wrapper">
            <el-pagination
              v-model:current-page="queryParams.page"
              v-model:page-size="queryParams.size"
              :total="total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              background
              @size-change="handlePageChange"
              @current-change="handlePageChange"
            />
          </div>
        </el-card>
      </div>
    </div>
  </PublicLayout>
</template>

<script setup lang="ts">
/**
 * 财务公开页 - 超级美化版 💫
 *
 * @author BaSui 😎
 * @date 2025-10-24
 * @description 添加了统计卡片、表格/卡片双视图、动画效果、渐变背景
 */
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Refresh } from '@element-plus/icons-vue'
import { financePublicApi, FinancePublic, FinancePublicQueryDTO } from '@smart-campus/common'
import PublicLayout from '@/components/layout/PublicLayout.vue'

const router = useRouter()

// 视图模式
const viewMode = ref<'table' | 'card'>('table')

// 财务统计数据
const stats = ref([
  { icon: '📊', label: '年度预算', value: '¥ 2.5亿', color: 'linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%)' },
  { icon: '💳', label: '年度决算', value: '¥ 2.3亿', color: 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)' },
  { icon: '📈', label: '执行率', value: '92%', color: 'linear-gradient(135deg, #f2994a 0%, #f2c94c 100%)' },
  { icon: '🏫', label: '学费标准', value: '¥ 8000/年', color: 'linear-gradient(135deg, #ee0979 0%, #ff6a00 100%)' }
])

// 查询参数
const queryParams = reactive<FinancePublicQueryDTO>({
  page: 1,
  size: 10,
  title: '',
  type: '',
  year: undefined
})

// 数据
const tableData = ref<FinancePublic[]>([])
const total = ref(0)
const loading = ref(false)

// 年份选项（最近10年）
const currentYear = new Date().getFullYear()
const years = Array.from({ length: 10 }, (_, i) => currentYear - i)

// 加载列表
const loadData = async () => {
  loading.value = true
  try {
    const res = await financePublicApi.page(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  queryParams.page = 1
  loadData()
}

// 重置
const handleReset = () => {
  queryParams.title = ''
  queryParams.type = ''
  queryParams.year = undefined
  queryParams.page = 1
  loadData()
}

// 分页变化
const handlePageChange = () => {
  loadData()
}

// 跳转详情
const goToDetail = (id: number | { id: number }) => {
  const targetId = typeof id === 'number' ? id : id.id
  router.push(`/finance/${targetId}`)
}

// 获取类型标签类型
const getTypeTag = (type: string) => {
  const typeMap: Record<string, any> = {
    '预算': 'warning',
    '决算': 'success',
    '收费标准': 'info'
  }
  return typeMap[type] || 'info'
}

// 获取类型颜色
const getTypeColor = (type: string) => {
  const colorMap: Record<string, string> = {
    '预算': 'linear-gradient(135deg, #f2994a 0%, #f2c94c 100%)',
    '决算': 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)',
    '收费标准': 'linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%)'
  }
  return colorMap[type] || 'linear-gradient(135deg, #95a5a6 0%, #bdc3c7 100%)'
}

// 获取类型图标
const getTypeIcon = (type: string) => {
  const iconMap: Record<string, string> = {
    '预算': '📊',
    '决算': '💳',
    '收费标准': '💰'
  }
  return iconMap[type] || '📄'
}

// 格式化日期
const formatDate = (date: string) => {
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
// ==================== 动画定义 ====================
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

// ==================== 全局样式 ====================
.finance-page {
  // 动画类
  .animate-fade-in-up {
    animation: fadeInUp 0.8s ease-out forwards;
  }

  .animate-fade-in-up-delay {
    animation: fadeInUp 0.8s ease-out 0.2s forwards;
    opacity: 0;
  }

  .animate-slide-down {
    animation: slideDown 0.5s ease-out;
  }

  .animate-slide-in {
    animation: slideIn 0.6s ease-out forwards;
    opacity: 0;
  }

  // ==================== 页面头部 ====================
  .page-header {
    text-align: center;
    padding: 50px 20px;
    background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
    border-radius: 16px;
    margin-bottom: 30px;
    color: #fff;

    .page-title {
      font-size: 42px;
      font-weight: 700;
      margin: 0 0 12px 0;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 12px;

      .title-icon {
        font-size: 48px;
      }
    }

    .page-subtitle {
      font-size: 16px;
      opacity: 0.9;
      letter-spacing: 2px;
    }
  }

  // ==================== 统计卡片 ====================
  .stats-section {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
    gap: 20px;
    margin-bottom: 30px;

    .stat-card {
      background: #fff;
      border-radius: 12px;
      padding: 24px;
      display: flex;
      align-items: center;
      gap: 20px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
      transition: all 0.3s;

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 8px 30px rgba(33, 147, 176, 0.15);
      }

      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 28px;
        flex-shrink: 0;
      }

      .stat-content {
        flex: 1;

        .stat-value {
          font-size: 24px;
          font-weight: 700;
          color: #2c3e50;
          margin-bottom: 4px;
        }

        .stat-label {
          font-size: 14px;
          color: #7f8c8d;
        }
      }
    }
  }

  // ==================== 筛选卡片 ====================
  .filter-card {
    margin-bottom: 30px;
    border-radius: 12px;
    border: none;

    .filter-header {
      margin-bottom: 20px;

      .filter-title {
        font-size: 18px;
        font-weight: 600;
        color: #2c3e50;
      }
    }

    .filter-form {
      :deep(.el-form-item) {
        margin-bottom: 16px;
      }

      .search-btn {
        background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
        border: none;

        &:hover {
          opacity: 0.9;
          transform: translateY(-1px);
        }
      }

      .reset-btn {
        &:hover {
          transform: translateY(-1px);
        }
      }
    }
  }

  // ==================== 列表区域 ====================
  .list-section {
    .list-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;

      .section-title {
        font-size: 26px;
        font-weight: 700;
        color: #2c3e50;
        display: flex;
        align-items: center;
        gap: 10px;
        margin: 0;

        .list-icon {
          font-size: 28px;
        }

        .count-badge {
          display: inline-block;
          padding: 2px 12px;
          background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
          color: #fff;
          font-size: 14px;
          border-radius: 12px;
          margin-left: 10px;
        }
      }

      .view-switcher {
        :deep(.el-button-group) {
          .el-button {
            transition: all 0.3s;

            &.el-button--primary {
              background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
              border-color: transparent;
            }
          }
        }
      }
    }

    .list-card {
      border-radius: 12px;
      border: none;
    }

    // 表格视图
    .table-view {
      .finance-table {
        :deep(.el-table__header) {
          th {
            background: linear-gradient(135deg, #f8f9ff 0%, #fff 100%);
            color: #2c3e50;
            font-weight: 600;
          }
        }

        :deep(.el-table__body) {
          tr {
            cursor: pointer;
            transition: all 0.3s;

            &:hover {
              background: #f8f9ff !important;
            }
          }
        }

        .title-cell {
          display: flex;
          align-items: center;
          gap: 12px;

          .type-tag {
            flex-shrink: 0;
          }

          .title-text {
            font-weight: 500;
            color: #2c3e50;
            flex: 1;
          }
        }

        .year-badge {
          display: inline-block;
          padding: 4px 12px;
          background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
          color: #fff;
          border-radius: 12px;
          font-size: 13px;
          font-weight: 500;
        }

        .date-text {
          color: #7f8c8d;
          font-size: 14px;
        }

        .view-count {
          color: #95a5a6;
          font-size: 14px;
        }
      }
    }

    // 卡片视图
    .card-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
      gap: 20px;
      margin-bottom: 30px;

      .finance-card {
        background: #fff;
        border-radius: 12px;
        overflow: hidden;
        cursor: pointer;
        transition: all 0.3s;
        border: 1px solid #e8ecf0;

        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
          border-color: #2193b0;

          .card-icon {
            transform: scale(1.1) rotate(5deg);
          }

          .view-link {
            transform: translateX(5px);
          }
        }

        .card-header {
          padding: 20px 20px 12px;
          display: flex;
          justify-content: space-between;
          align-items: center;
          background: linear-gradient(135deg, #f8f9ff 0%, #fff 100%);

          .card-icon {
            width: 48px;
            height: 48px;
            border-radius: 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 24px;
            transition: transform 0.3s;
          }
        }

        .card-body {
          padding: 0 20px 16px;

          .card-title {
            font-size: 16px;
            font-weight: 600;
            color: #2c3e50;
            margin: 0 0 12px 0;
            line-height: 1.5;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
          }

          .card-meta {
            display: flex;
            flex-direction: column;
            gap: 8px;

            .meta-row {
              display: flex;
              justify-content: space-between;
              align-items: center;

              .meta-item {
                display: flex;
                align-items: center;
                gap: 4px;
                font-size: 13px;
                color: #95a5a6;

                .icon {
                  font-size: 14px;
                }
              }

              .year-tag {
                padding: 2px 10px;
                background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
                color: #fff;
                border-radius: 10px;
                font-size: 12px;
                font-weight: 500;
              }
            }
          }
        }

        .card-footer {
          padding: 12px 20px;
          border-top: 1px solid #f0f2f5;
          text-align: right;

          .view-link {
            color: #2193b0;
            font-size: 14px;
            font-weight: 500;
            transition: transform 0.3s;
            display: inline-block;
          }
        }
      }
    }

    // 分页
    .pagination-wrapper {
      display: flex;
      justify-content: center;
      padding: 30px 0 10px;
    }
  }
}

// ==================== 响应式布局 ====================
@media (max-width: 768px) {
  .finance-page {
    .page-header {
      padding: 40px 20px;

      .page-title {
        font-size: 32px;

        .title-icon {
          font-size: 36px;
        }
      }

      .page-subtitle {
        font-size: 14px;
      }
    }

    .stats-section {
      grid-template-columns: 1fr;
    }

    .filter-card {
      .filter-form {
        :deep(.el-form-item) {
          display: block;
          margin-bottom: 12px;

          .el-input,
          .el-select {
            width: 100% !important;
          }
        }
      }
    }

    .list-section {
      .list-header {
        flex-direction: column;
        align-items: flex-start;
        gap: 16px;
      }

      .card-grid {
        grid-template-columns: 1fr;
      }

      .pagination-wrapper {
        :deep(.el-pagination) {
          justify-content: center;
          flex-wrap: wrap;
        }
      }
    }
  }
}
</style>

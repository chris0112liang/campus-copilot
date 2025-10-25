<template>
  <PublicLayout>
    <div class="documents-page">
      <!-- 页面头部 - 渐变背景 -->
      <div class="page-header">
        <h1 class="page-title animate-fade-in">
          <span class="title-icon">📄</span>
          公开文件
        </h1>
        <p class="page-subtitle animate-fade-in-delay">
          政策文件 · 规章制度 · 年度报告
        </p>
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
          <el-form-item label="类别">
            <el-select v-model="queryParams.category" placeholder="全部类别" clearable style="width: 160px">
              <el-option label="政策文件" value="政策文件" />
              <el-option label="规章制度" value="规章制度" />
              <el-option label="年度报告" value="年度报告" />
            </el-select>
          </el-form-item>
          <el-form-item label="年份">
            <el-select v-model="queryParams.year" placeholder="全部年份" clearable style="width: 140px">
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

      <!-- 置顶文件 - 特殊样式 -->
      <div v-if="topDocuments.length > 0" class="top-section">
        <h3 class="section-title">
          <span class="pin-icon">📌</span>
          置顶文件
        </h3>
        <div class="top-grid">
          <div
            v-for="(doc, index) in topDocuments"
            :key="doc.id"
            class="top-doc-card animate-zoom-in"
            :style="{ animationDelay: `${index * 100}ms` }"
            @click="goToDetail(doc.id)"
          >
            <div class="top-badge">置顶</div>
            <div class="doc-icon-wrapper">
              <span class="doc-icon">📃</span>
            </div>
            <div class="doc-content">
              <el-tag :type="getCategoryType(doc.category)" size="small" class="category-tag">
                {{ doc.category }}
              </el-tag>
              <h4 class="doc-title">{{ doc.title }}</h4>
              <div class="doc-meta">
                <span class="meta-item">
                  <i class="icon">📅</i>
                  {{ formatDate(doc.publishDate) }}
                </span>
                <span class="meta-item">
                  <i class="icon">👁️</i>
                  {{ doc.viewCount }}
                </span>
                <span class="meta-item">
                  <i class="icon">⬇️</i>
                  {{ doc.downloadCount }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 文件列表 - 卡片网格 -->
      <div class="list-section">
        <div class="list-header">
          <h3 class="section-title">
            <span class="list-icon">📋</span>
            全部文件
            <span class="count-badge">{{ total }}</span>
          </h3>
          <div class="view-switcher">
            <el-button-group>
              <el-button
                :type="viewMode === 'grid' ? 'primary' : ''"
                size="small"
                @click="viewMode = 'grid'"
              >
                网格视图
              </el-button>
              <el-button
                :type="viewMode === 'list' ? 'primary' : ''"
                size="small"
                @click="viewMode = 'list'"
              >
                列表视图
              </el-button>
            </el-button-group>
          </div>
        </div>

        <el-card class="list-card" v-loading="loading" shadow="never">
          <el-empty v-if="tableData.length === 0" description="暂无数据" />

          <!-- 网格视图 -->
          <div v-else-if="viewMode === 'grid'" class="doc-grid">
            <div
              v-for="(doc, index) in tableData"
              :key="doc.id"
              class="doc-grid-card animate-fade-in-up"
              :style="{ animationDelay: `${index * 50}ms` }"
              @click="goToDetail(doc.id)"
            >
              <div class="grid-card-header">
                <div class="doc-type-icon">📄</div>
                <el-tag :type="getCategoryType(doc.category)" size="small">
                  {{ doc.category }}
                </el-tag>
              </div>
              <div class="grid-card-body">
                <h4 class="grid-doc-title">{{ doc.title }}</h4>
                <div class="grid-doc-meta">
                  <span class="meta-item">
                    <i class="icon">📅</i>
                    {{ formatDate(doc.publishDate) }}
                  </span>
                  <div class="meta-stats">
                    <span class="stat-item">
                      <i class="icon">👁️</i>
                      {{ doc.viewCount }}
                    </span>
                    <span class="stat-item">
                      <i class="icon">⬇️</i>
                      {{ doc.downloadCount }}
                    </span>
                  </div>
                </div>
              </div>
              <div class="grid-card-footer">
                <span class="view-link">查看详情 →</span>
              </div>
            </div>
          </div>

          <!-- 列表视图 -->
          <div v-else class="doc-list">
            <div
              v-for="(doc, index) in tableData"
              :key="doc.id"
              class="doc-list-item animate-slide-in-left"
              :style="{ animationDelay: `${index * 30}ms` }"
              @click="goToDetail(doc.id)"
            >
              <div class="list-item-left">
                <div class="list-doc-icon">📄</div>
                <div class="list-doc-info">
                  <div class="list-doc-header">
                    <el-tag :type="getCategoryType(doc.category)" size="small">
                      {{ doc.category }}
                    </el-tag>
                    <h4 class="list-doc-title">{{ doc.title }}</h4>
                  </div>
                  <div class="list-doc-meta">
                    <span class="meta-item">
                      <i class="icon">📅</i>
                      {{ formatDate(doc.publishDate) }}
                    </span>
                    <span class="meta-item">
                      <i class="icon">👁️</i>
                      {{ doc.viewCount }} 次浏览
                    </span>
                    <span class="meta-item">
                      <i class="icon">⬇️</i>
                      {{ doc.downloadCount }} 次下载
                    </span>
                  </div>
                </div>
              </div>
              <div class="list-item-right">
                <span class="view-btn">查看 →</span>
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
 * 公开文件列表页 - 超级美化版 💫
 *
 * @author BaSui 😎
 * @date 2025-10-24
 * @description 添加了网格/列表视图切换、动画效果、现代化卡片设计
 */
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Refresh } from '@element-plus/icons-vue'
import { publicDocumentApi, PublicDocument, PublicDocumentQueryDTO } from '@smart-campus/common'
import PublicLayout from '@/components/layout/PublicLayout.vue'

const router = useRouter()

// 视图模式
const viewMode = ref<'grid' | 'list'>('grid')

// 查询参数
const queryParams = reactive<PublicDocumentQueryDTO>({
  page: 1,
  size: 10,
  title: '',
  category: '',
  year: undefined
})

// 数据
const tableData = ref<PublicDocument[]>([])
const topDocuments = ref<PublicDocument[]>([])
const total = ref(0)
const loading = ref(false)

// 年份选项（最近10年）
const currentYear = new Date().getFullYear()
const years = Array.from({ length: 10 }, (_, i) => currentYear - i)

// 加载列表
const loadData = async () => {
  loading.value = true
  try {
    const res = await publicDocumentApi.page(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载置顶文件
const loadTopDocuments = async () => {
  try {
    const res = await publicDocumentApi.top()
    topDocuments.value = res.data || []
  } catch (error) {
    console.error('加载置顶文件失败:', error)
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
  queryParams.category = ''
  queryParams.year = undefined
  queryParams.page = 1
  loadData()
}

// 分页变化
const handlePageChange = () => {
  loadData()
}

// 跳转详情
const goToDetail = (id: number) => {
  router.push(`/documents/${id}`)
}

// 获取类别标签类型
const getCategoryType = (category: string) => {
  const typeMap: Record<string, any> = {
    '政策文件': 'danger',
    '规章制度': 'warning',
    '年度报告': 'success'
  }
  return typeMap[category] || 'info'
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
  loadTopDocuments()
  loadData()
})
</script>

<style lang="scss" scoped>
// ==================== 动画定义 ====================
@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes fadeInDelay {
  0% {
    opacity: 0;
  }
  50% {
    opacity: 0;
  }
  100% {
    opacity: 1;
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

@keyframes zoomIn {
  from {
    opacity: 0;
    transform: scale(0.9);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-15px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

// ==================== 全局样式 ====================
.documents-page {
  // 动画类
  .animate-fade-in {
    animation: fadeIn 0.6s ease-out;
  }

  .animate-fade-in-delay {
    animation: fadeInDelay 1.2s ease-out;
  }

  .animate-slide-down {
    animation: slideDown 0.5s ease-out;
  }

  .animate-zoom-in {
    animation: zoomIn 0.5s ease-out forwards;
    opacity: 0;
  }

  .animate-fade-in-up {
    animation: fadeInUp 0.5s ease-out forwards;
    opacity: 0;
  }

  .animate-slide-in-left {
    animation: slideInLeft 0.4s ease-out forwards;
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

  // ==================== 通用区域标题 ====================
  .section-title {
    font-size: 26px;
    font-weight: 700;
    margin-bottom: 20px;
    color: #2c3e50;
    display: flex;
    align-items: center;
    gap: 10px;

    .pin-icon,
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

  // ==================== 置顶区域 ====================
  .top-section {
    margin-bottom: 40px;

    .top-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
      gap: 20px;

      .top-doc-card {
        position: relative;
        background: linear-gradient(135deg, #fff 0%, #f8f9ff 100%);
        border-radius: 16px;
        padding: 24px;
        cursor: pointer;
        transition: all 0.3s;
        box-shadow: 0 4px 20px rgba(102, 126, 234, 0.15);
        border: 2px solid rgba(102, 126, 234, 0.2);
        overflow: hidden;

        &::before {
          content: '';
          position: absolute;
          top: 0;
          left: 0;
          right: 0;
          height: 4px;
          background: linear-gradient(90deg, #2193b0 0%, #6dd5ed 100%);
        }

        &:hover {
          transform: translateY(-6px) scale(1.02);
          box-shadow: 0 8px 30px rgba(102, 126, 234, 0.25);

          .doc-icon {
            transform: scale(1.2) rotate(5deg);
          }
        }

        .top-badge {
          position: absolute;
          top: 20px;
          right: 20px;
          padding: 4px 12px;
          background: linear-gradient(135deg, #f2994a 0%, #f2c94c 100%);
          color: #fff;
          font-size: 12px;
          font-weight: 600;
          border-radius: 20px;
        }

        .doc-icon-wrapper {
          margin-bottom: 16px;

          .doc-icon {
            font-size: 52px;
            transition: transform 0.3s;
          }
        }

        .doc-content {
          .category-tag {
            margin-bottom: 12px;
          }

          .doc-title {
            font-size: 18px;
            font-weight: 600;
            color: #2c3e50;
            margin: 0 0 12px 0;
            line-height: 1.5;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
          }

          .doc-meta {
            display: flex;
            flex-wrap: wrap;
            gap: 16px;
            font-size: 13px;
            color: #7f8c8d;

            .meta-item {
              display: flex;
              align-items: center;
              gap: 4px;

              .icon {
                font-size: 14px;
              }
            }
          }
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

    // 网格视图
    .doc-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      gap: 20px;
      margin-bottom: 30px;

      .doc-grid-card {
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

          .doc-type-icon {
            transform: scale(1.1) rotate(5deg);
          }

          .view-link {
            transform: translateX(5px);
          }
        }

        .grid-card-header {
          padding: 20px 20px 12px;
          display: flex;
          justify-content: space-between;
          align-items: center;
          background: linear-gradient(135deg, #f8f9ff 0%, #fff 100%);

          .doc-type-icon {
            font-size: 36px;
            transition: transform 0.3s;
          }
        }

        .grid-card-body {
          padding: 0 20px 16px;

          .grid-doc-title {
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

          .grid-doc-meta {
            .meta-item {
              display: flex;
              align-items: center;
              gap: 4px;
              font-size: 13px;
              color: #95a5a6;
              margin-bottom: 8px;

              .icon {
                font-size: 14px;
              }
            }

            .meta-stats {
              display: flex;
              gap: 16px;

              .stat-item {
                display: flex;
                align-items: center;
                gap: 4px;
                font-size: 13px;
                color: #95a5a6;

                .icon {
                  font-size: 14px;
                }
              }
            }
          }
        }

        .grid-card-footer {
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

    // 列表视图
    .doc-list {
      .doc-list-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 20px;
        border-bottom: 1px solid #f0f2f5;
        cursor: pointer;
        transition: all 0.3s;

        &:last-child {
          border-bottom: none;
        }

        &:hover {
          background: #f8f9ff;
          transform: translateX(4px);

          .list-doc-title {
            color: #2193b0;
          }

          .view-btn {
            transform: translateX(5px);
          }
        }

        .list-item-left {
          display: flex;
          gap: 16px;
          flex: 1;

          .list-doc-icon {
            font-size: 36px;
            flex-shrink: 0;
          }

          .list-doc-info {
            flex: 1;
            min-width: 0;

            .list-doc-header {
              display: flex;
              align-items: center;
              gap: 12px;
              margin-bottom: 8px;

              .list-doc-title {
                font-size: 16px;
                font-weight: 600;
                color: #2c3e50;
                margin: 0;
                transition: color 0.3s;
                white-space: nowrap;
                overflow: hidden;
                text-overflow: ellipsis;
              }
            }

            .list-doc-meta {
              display: flex;
              flex-wrap: wrap;
              gap: 16px;
              font-size: 13px;
              color: #95a5a6;

              .meta-item {
                display: flex;
                align-items: center;
                gap: 4px;

                .icon {
                  font-size: 14px;
                }
              }
            }
          }
        }

        .list-item-right {
          flex-shrink: 0;
          margin-left: 20px;

          .view-btn {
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
  .documents-page {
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

    .top-section {
      .top-grid {
        grid-template-columns: 1fr;
      }
    }

    .list-section {
      .list-header {
        flex-direction: column;
        align-items: flex-start;
        gap: 16px;
      }

      .doc-grid {
        grid-template-columns: 1fr;
      }

      .doc-list {
        .doc-list-item {
          flex-direction: column;
          align-items: flex-start;

          .list-item-left {
            width: 100%;
          }

          .list-item-right {
            width: 100%;
            margin-left: 0;
            margin-top: 12px;
            text-align: right;
          }
        }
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

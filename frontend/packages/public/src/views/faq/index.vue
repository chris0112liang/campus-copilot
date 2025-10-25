<template>
  <PublicLayout>
    <div class="faq-page">
      <!-- 页面头部 - 渐变背景 -->
      <div class="page-header">
        <h1 class="page-title animate-fade-in-up">
          <span class="title-icon">❓</span>
          常见问题
        </h1>
        <p class="page-subtitle animate-fade-in-up-delay">
          招生 · 教学 · 生活 · 就业
        </p>
      </div>

      <!-- 分类快捷导航 -->
      <div class="category-nav animate-slide-down">
        <div
          v-for="(cat, index) in categories"
          :key="cat.value"
          class="category-item"
          :class="{ active: queryParams.category === cat.value }"
          :style="{ animationDelay: `${index * 100}ms` }"
          @click="handleCategoryClick(cat.value)"
        >
          <div class="category-icon" :style="{ background: cat.color }">
            {{ cat.icon }}
          </div>
          <div class="category-content">
            <div class="category-label">{{ cat.label }}</div>
            <div class="category-count">{{ cat.count }} 个问题</div>
          </div>
        </div>
      </div>

      <!-- 搜索区 - 增强版 -->
      <el-card class="search-card animate-slide-down" shadow="never">
        <el-input
          v-model="queryParams.keyword"
          placeholder="🔍 输入关键词搜索问题..."
          size="large"
          clearable
          @keyup.enter="handleSearch"
          class="search-input"
        >
          <template #append>
            <el-button type="primary" @click="handleSearch" :icon="Search">
              搜索
            </el-button>
          </template>
        </el-input>
      </el-card>

      <!-- 热门问题 -->
      <div v-if="hotFaqs.length > 0" class="hot-section">
        <h3 class="section-title">
          <span class="fire-icon">🔥</span>
          热门问题
        </h3>
        <div class="hot-grid">
          <div
            v-for="(faq, index) in hotFaqs"
            :key="faq.id"
            class="hot-faq-card animate-zoom-in"
            :style="{ animationDelay: `${index * 100}ms` }"
            @click="goToDetail(faq.id)"
          >
            <div class="hot-badge">HOT</div>
            <div class="faq-icon">💡</div>
            <el-tag :type="getCategoryType(faq.category)" size="small" class="category-tag">
              {{ faq.category }}
            </el-tag>
            <h4 class="faq-question">{{ faq.question }}</h4>
            <div class="faq-meta">
              <span class="meta-item">
                <i class="icon">👁️</i>
                {{ faq.viewCount }}
              </span>
              <span class="meta-item">
                <i class="icon">👍</i>
                {{ faq.helpfulCount }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <!-- FAQ列表 - 手风琴样式 -->
      <div class="list-section">
        <div class="list-header">
          <h3 class="section-title">
            <span class="list-icon">📋</span>
            全部问题
            <span class="count-badge">{{ total }}</span>
          </h3>
        </div>

        <el-card class="list-card" v-loading="loading" shadow="never">
          <el-empty v-if="tableData.length === 0" description="暂无数据" />
          <div v-else class="faq-accordion">
            <div
              v-for="(faq, index) in tableData"
              :key="faq.id"
              class="faq-item animate-slide-in-left"
              :class="{ active: activeId === faq.id }"
              :style="{ animationDelay: `${index * 30}ms` }"
            >
              <div class="faq-header" @click="toggleFaq(faq.id)">
                <div class="header-left">
                  <el-tag :type="getCategoryType(faq.category)" size="small">
                    {{ faq.category }}
                  </el-tag>
                  <span class="question-text">{{ faq.question }}</span>
                </div>
                <div class="header-right">
                  <span class="view-count">
                    <i class="icon">👁️</i>
                    {{ faq.viewCount }}
                  </span>
                  <i class="arrow-icon" :class="{ active: activeId === faq.id }">▼</i>
                </div>
              </div>
              <transition name="accordion">
                <div v-show="activeId === faq.id" class="faq-body">
                  <div class="answer-content" v-html="faq.answer"></div>
                  <el-divider />
                  <div class="faq-actions">
                    <div class="meta-info">
                      <span class="meta-item">
                        <i class="icon">👁️</i>
                        {{ faq.viewCount }} 次浏览
                      </span>
                      <span class="meta-item">
                        <i class="icon">👍</i>
                        {{ faq.helpfulCount }} 人觉得有帮助
                      </span>
                    </div>
                    <el-button
                      type="primary"
                      size="small"
                      @click.stop="markHelpful(faq.id)"
                      class="helpful-btn"
                    >
                      👍 这个回答有帮助
                    </el-button>
                  </div>
                </div>
              </transition>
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
 * FAQ页 - 超级美化版 💫
 *
 * @author BaSui 😎
 * @date 2025-10-24
 * @description 添加了分类导航、增强搜索、手风琴展开、热门问题卡片
 */
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { publicFaqApi, PublicFaq, PublicFaqQueryDTO } from '@smart-campus/common'
import PublicLayout from '@/components/layout/PublicLayout.vue'

const router = useRouter()

// 分类配置
const categories = ref([
  { label: '招生', value: '招生', icon: '🎓', count: 25, color: 'linear-gradient(135deg, #ee0979 0%, #ff6a00 100%)' },
  { label: '教学', value: '教学', icon: '📚', count: 32, color: 'linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%)' },
  { label: '生活', value: '生活', icon: '🏠', count: 18, color: 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)' },
  { label: '就业', value: '就业', icon: '💼', count: 15, color: 'linear-gradient(135deg, #f2994a 0%, #f2c94c 100%)' }
])

// 查询参数
const queryParams = reactive<PublicFaqQueryDTO>({
  page: 1,
  size: 10,
  keyword: '',
  category: ''
})

// 数据
const tableData = ref<PublicFaq[]>([])
const hotFaqs = ref<PublicFaq[]>([])
const total = ref(0)
const loading = ref(false)
const activeId = ref<number | null>(null)

// 加载列表
const loadData = async () => {
  loading.value = true
  try {
    const res = await publicFaqApi.page(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载热门FAQ
const loadHotFaqs = async () => {
  try {
    const res = await publicFaqApi.hot(4)
    hotFaqs.value = res.data || []
  } catch (error) {
    console.error('加载热门FAQ失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  queryParams.page = 1
  loadData()
}

// 分类点击
const handleCategoryClick = (category: string) => {
  queryParams.category = queryParams.category === category ? '' : category
  queryParams.page = 1
  loadData()
}

// 分页变化
const handlePageChange = () => {
  loadData()
}

// 切换FAQ展开
const toggleFaq = (id: number) => {
  activeId.value = activeId.value === id ? null : id
}

// 跳转详情
const goToDetail = (id: number) => {
  router.push(`/faq/${id}`)
}

// 获取类别标签类型
const getCategoryType = (category: string) => {
  const typeMap: Record<string, any> = {
    '招生': 'danger',
    '教学': 'primary',
    '生活': 'success',
    '就业': 'warning'
  }
  return typeMap[category] || 'info'
}

// 标记有帮助
const markHelpful = async (id: number) => {
  try {
    await publicFaqApi.markHelpful(id)
    ElMessage.success('感谢您的反馈！')
    loadData()
  } catch (error) {
    console.error('操作失败:', error)
  }
}

onMounted(() => {
  loadHotFaqs()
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

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

// ==================== 全局样式 ====================
.faq-page {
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

  .animate-zoom-in {
    animation: zoomIn 0.5s ease-out forwards;
    opacity: 0;
  }

  .animate-slide-in-left {
    animation: slideInLeft 0.6s ease-out forwards;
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

  // ==================== 分类导航 ====================
  .category-nav {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 16px;
    margin-bottom: 30px;

    .category-item {
      background: #fff;
      border-radius: 12px;
      padding: 20px;
      display: flex;
      align-items: center;
      gap: 16px;
      cursor: pointer;
      transition: all 0.3s;
      border: 2px solid transparent;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

      &:hover, &.active {
        transform: translateY(-4px);
        box-shadow: 0 8px 24px rgba(33, 147, 176, 0.15);
        border-color: #2193b0;
      }

      .category-icon {
        width: 56px;
        height: 56px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 28px;
        flex-shrink: 0;
      }

      .category-content {
        flex: 1;

        .category-label {
          font-size: 18px;
          font-weight: 600;
          color: #2c3e50;
          margin-bottom: 4px;
        }

        .category-count {
          font-size: 13px;
          color: #7f8c8d;
        }
      }
    }
  }

  // ==================== 搜索卡片 ====================
  .search-card {
    margin-bottom: 30px;
    border-radius: 12px;
    border: none;

    .search-input {
      :deep(.el-input__wrapper) {
        box-shadow: 0 0 0 1px #e8ecf0 inset;
        border-radius: 8px;

        &:focus-within {
          box-shadow: 0 0 0 1px #2193b0 inset;
        }
      }

      :deep(.el-input-group__append) {
        background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
        border: none;
        border-radius: 0 8px 8px 0;

        .el-button {
          color: #fff;
          background: transparent;
          border: none;

          &:hover {
            opacity: 0.9;
          }
        }
      }
    }
  }

  // ==================== 热门问题 ====================
  .hot-section {
    margin-bottom: 40px;

    .section-title {
      font-size: 26px;
      font-weight: 700;
      margin-bottom: 20px;
      color: #2c3e50;
      display: flex;
      align-items: center;
      gap: 10px;

      .fire-icon {
        font-size: 28px;
      }
    }

    .hot-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
      gap: 20px;

      .hot-faq-card {
        position: relative;
        background: linear-gradient(135deg, #fff 0%, #f8f9ff 100%);
        border-radius: 16px;
        padding: 24px;
        cursor: pointer;
        transition: all 0.3s;
        box-shadow: 0 4px 20px rgba(33, 147, 176, 0.15);
        border: 2px solid rgba(33, 147, 176, 0.2);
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
          box-shadow: 0 8px 30px rgba(33, 147, 176, 0.25);

          .faq-icon {
            transform: scale(1.2) rotate(10deg);
          }
        }

        .hot-badge {
          position: absolute;
          top: 20px;
          right: 20px;
          padding: 4px 12px;
          background: linear-gradient(135deg, #ee0979 0%, #ff6a00 100%);
          color: #fff;
          font-size: 11px;
          font-weight: 600;
          border-radius: 20px;
          letter-spacing: 1px;
        }

        .faq-icon {
          font-size: 48px;
          margin-bottom: 16px;
          transition: transform 0.3s;
        }

        .category-tag {
          margin-bottom: 12px;
        }

        .faq-question {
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

        .faq-meta {
          display: flex;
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

  // ==================== 列表区域 ====================
  .list-section {
    .list-header {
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
    }

    .list-card {
      border-radius: 12px;
      border: none;
    }

    // 手风琴FAQ
    .faq-accordion {
      .faq-item {
        background: #fff;
        border-radius: 12px;
        margin-bottom: 16px;
        border: 1px solid #e8ecf0;
        overflow: hidden;
        transition: all 0.3s;

        &:hover {
          border-color: #2193b0;
          box-shadow: 0 4px 16px rgba(33, 147, 176, 0.1);
        }

        &.active {
          border-color: #2193b0;
          box-shadow: 0 4px 16px rgba(33, 147, 176, 0.15);

          .arrow-icon {
            transform: rotate(180deg);
          }
        }

        .faq-header {
          padding: 20px 24px;
          display: flex;
          justify-content: space-between;
          align-items: center;
          cursor: pointer;
          transition: background 0.3s;

          &:hover {
            background: #f8f9ff;
          }

          .header-left {
            display: flex;
            align-items: center;
            gap: 12px;
            flex: 1;

            .question-text {
              font-size: 16px;
              font-weight: 500;
              color: #2c3e50;
              flex: 1;
            }
          }

          .header-right {
            display: flex;
            align-items: center;
            gap: 16px;

            .view-count {
              display: flex;
              align-items: center;
              gap: 4px;
              font-size: 14px;
              color: #95a5a6;

              .icon {
                font-size: 16px;
              }
            }

            .arrow-icon {
              font-size: 12px;
              color: #95a5a6;
              transition: transform 0.3s;

              &.active {
                transform: rotate(180deg);
              }
            }
          }
        }

        .faq-body {
          border-top: 1px solid #f0f2f5;
          padding: 24px;
          background: #f8f9ff;

          .answer-content {
            font-size: 15px;
            line-height: 1.8;
            color: #2c3e50;

            :deep(p) {
              margin-bottom: 12px;
            }

            :deep(ul), :deep(ol) {
              margin-left: 20px;
              margin-bottom: 12px;
            }
          }

          .faq-actions {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-top: 16px;

            .meta-info {
              display: flex;
              gap: 24px;

              .meta-item {
                display: flex;
                align-items: center;
                gap: 6px;
                font-size: 14px;
                color: #7f8c8d;

                .icon {
                  font-size: 16px;
                }
              }
            }

            .helpful-btn {
              background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
              border: none;

              &:hover {
                opacity: 0.9;
                transform: translateY(-1px);
              }
            }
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

// ==================== 手风琴过渡动画 ====================
.accordion-enter-active {
  transition: all 0.3s ease-out;
}

.accordion-leave-active {
  transition: all 0.3s ease-in;
}

.accordion-enter-from,
.accordion-leave-to {
  max-height: 0;
  opacity: 0;
}

.accordion-enter-to,
.accordion-leave-from {
  max-height: 1000px;
  opacity: 1;
}

// ==================== 响应式布局 ====================
@media (max-width: 768px) {
  .faq-page {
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

    .category-nav {
      grid-template-columns: 1fr;
    }

    .hot-section {
      .hot-grid {
        grid-template-columns: 1fr;
      }
    }

    .list-section {
      .faq-accordion {
        .faq-item {
          .faq-header {
            padding: 16px;

            .header-left {
              flex-direction: column;
              align-items: flex-start;
              gap: 8px;
            }

            .header-right {
              flex-direction: column;
              gap: 8px;
            }
          }

          .faq-body {
            padding: 16px;

            .faq-actions {
              flex-direction: column;
              align-items: flex-start;
              gap: 16px;

              .meta-info {
                flex-direction: column;
                gap: 8px;
              }
            }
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

<template>
  <PublicLayout>
    <div class="home-page">
      <!-- Hero横幅 - 超级炫酷版 -->
      <section class="hero">
        <!-- 背景装饰圆圈 -->
        <div class="hero-bg">
          <div class="circle circle-1"></div>
          <div class="circle circle-2"></div>
          <div class="circle circle-3"></div>
        </div>

        <div class="hero-content">
          <h1 class="hero-title animate-fade-in-up">
            欢迎来到智慧校园 🎉
          </h1>
          <p class="hero-subtitle animate-fade-in-up-delay">
            公开透明 · 信息共享 · 服务师生
          </p>

          <!-- 数据统计看板 -->
          <div class="stats-board animate-fade-in-up-delay-2">
            <div class="stat-item" v-for="stat in stats" :key="stat.label">
              <div class="stat-number">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </div>
      </section>

      <!-- 快速入口 - 增强版 -->
      <section class="quick-links">
        <h2 class="section-title animate-fade-in">
          <span class="title-icon">🚀</span>
          快速入口
        </h2>
        <el-row :gutter="24">
          <el-col
            :xs="24"
            :sm="12"
            :md="6"
            v-for="(link, index) in quickLinks"
            :key="link.path"
          >
            <router-link
              :to="link.path"
              class="quick-link-card animate-slide-in"
              :style="{ animationDelay: `${index * 100}ms` }"
            >
              <div class="card-header">
                <div class="icon-wrapper">
                  <div class="icon">{{ link.icon }}</div>
                </div>
              </div>
              <div class="card-body">
                <h3>{{ link.title }}</h3>
                <p>{{ link.desc }}</p>
              </div>
              <div class="card-footer">
                <span class="link-text">了解更多 →</span>
              </div>
            </router-link>
          </el-col>
        </el-row>
      </section>

      <!-- 最新公告 - 时间线样式 -->
      <section class="latest-section">
        <h2 class="section-title">
          <span class="title-icon">📄</span>
          最新公开文件
        </h2>
        <el-card class="modern-card" v-loading="documentsLoading">
          <el-empty v-if="latestDocuments.length === 0" description="暂无数据" />
          <div v-else class="timeline-list">
            <div
              v-for="(doc, index) in latestDocuments"
              :key="doc.id"
              class="timeline-item animate-slide-in-left"
              :style="{ animationDelay: `${index * 80}ms` }"
              @click="goToDetail('documents', doc.id)"
            >
              <div class="timeline-dot"></div>
              <div class="timeline-content">
                <h4 class="item-title">{{ doc.title }}</h4>
                <div class="item-meta">
                  <span class="item-date">
                    <i class="calendar-icon">📅</i>
                    {{ formatDate(doc.publishDate) }}
                  </span>
                  <span class="item-badge">最新</span>
                </div>
              </div>
            </div>
          </div>
          <div class="more-link">
            <router-link to="/documents" class="gradient-link">
              查看全部文件 →
            </router-link>
          </div>
        </el-card>
      </section>

      <!-- 热门FAQ - 卡片网格 -->
      <section class="latest-section">
        <h2 class="section-title">
          <span class="title-icon">❓</span>
          常见问题
        </h2>
        <div class="faq-grid">
          <el-empty v-if="hotFaqs.length === 0" description="暂无数据" />
          <div
            v-else
            v-for="(faq, index) in hotFaqs"
            :key="faq.id"
            class="faq-card animate-slide-in-up"
            :style="{ animationDelay: `${index * 80}ms` }"
            @click="goToDetail('faq', faq.id)"
          >
            <div class="faq-icon">💡</div>
            <div class="faq-content">
              <h4 class="faq-question">{{ faq.question }}</h4>
              <div class="faq-meta">
                <span class="view-count">
                  <i class="eye-icon">👁️</i>
                  {{ faq.viewCount }} 次浏览
                </span>
              </div>
            </div>
          </div>
        </div>
        <div class="more-link">
          <router-link to="/faq" class="gradient-link">
            查看全部问题 →
          </router-link>
        </div>
      </section>
    </div>
  </PublicLayout>
</template>

<script setup lang="ts">
/**
 * 首页 - 超级美化版 💫
 *
 * @author BaSui 😎
 * @date 2025-10-24
 * @description 添加了顶级视觉效果：动画、渐变、阴影、装饰元素
 */
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { publicDocumentApi, publicFaqApi, PublicDocument, PublicFaq } from '@smart-campus/common'
import PublicLayout from '@/components/layout/PublicLayout.vue'

const router = useRouter()

// 数据统计
const stats = ref([
  { value: '1000+', label: '在校学生' },
  { value: '200+', label: '教职工' },
  { value: '50+', label: '专业方向' },
  { value: '100%', label: '信息公开' }
])

// 快速入口配置
const quickLinks = [
  { path: '/documents', icon: '📄', title: '公开文件', desc: '政策文件、规章制度、年度报告' },
  { path: '/recruitment', icon: '🎓', title: '招生信息', desc: '招生计划、录取结果、咨询渠道' },
  { path: '/finance', icon: '💰', title: '财务公开', desc: '预算决算、收费标准' },
  { path: '/faq', icon: '❓', title: '常见问题', desc: '招生、教学、生活、就业相关问题' }
]

// 最新文件
const latestDocuments = ref<PublicDocument[]>([])
const documentsLoading = ref(false)

// 热门FAQ
const hotFaqs = ref<PublicFaq[]>([])
const faqLoading = ref(false)

// 加载最新文件
const loadLatestDocuments = async () => {
  documentsLoading.value = true
  try {
    const res = await publicDocumentApi.latest(5)
    latestDocuments.value = res.data || []
  } catch (error) {
    console.error('加载最新文件失败:', error)
  } finally {
    documentsLoading.value = false
  }
}

// 加载热门FAQ
const loadHotFaqs = async () => {
  faqLoading.value = true
  try {
    const res = await publicFaqApi.hot(5)
    hotFaqs.value = res.data || []
  } catch (error) {
    console.error('加载热门FAQ失败:', error)
  } finally {
    faqLoading.value = false
  }
}

// 格式化日期
const formatDate = (date: string) => {
  return new Date(date).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

// 跳转详情页
const goToDetail = (type: string, id: number) => {
  router.push(`/${type}/${id}`)
}

onMounted(() => {
  loadLatestDocuments()
  loadHotFaqs()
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

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-20px);
  }
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.3;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.5;
  }
}

// ==================== 全局样式 ====================
.home-page {
  min-height: 100vh;

  // 动画类
  .animate-fade-in-up {
    animation: fadeInUp 0.8s ease-out forwards;
  }

  .animate-fade-in-up-delay {
    animation: fadeInUp 0.8s ease-out 0.2s forwards;
    opacity: 0;
  }

  .animate-fade-in-up-delay-2 {
    animation: fadeInUp 0.8s ease-out 0.4s forwards;
    opacity: 0;
  }

  .animate-slide-in {
    animation: slideIn 0.6s ease-out forwards;
    opacity: 0;
  }

  .animate-slide-in-left {
    animation: slideInLeft 0.6s ease-out forwards;
    opacity: 0;
  }

  .animate-slide-in-up {
    animation: slideInUp 0.6s ease-out forwards;
    opacity: 0;
  }

  // ==================== Hero 区域 ====================
  .hero {
    position: relative;
    min-height: 450px;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 80px 20px;
    background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
    border-radius: 16px;
    margin-bottom: 50px;
    overflow: hidden;
    box-shadow: 0 20px 60px rgba(102, 126, 234, 0.3);

    // 背景装饰
    .hero-bg {
      position: absolute;
      width: 100%;
      height: 100%;
      top: 0;
      left: 0;
      pointer-events: none;

      .circle {
        position: absolute;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.1);

        &.circle-1 {
          width: 300px;
          height: 300px;
          top: -100px;
          right: -100px;
          animation: pulse 6s ease-in-out infinite;
        }

        &.circle-2 {
          width: 200px;
          height: 200px;
          bottom: -50px;
          left: 10%;
          animation: pulse 8s ease-in-out infinite;
        }

        &.circle-3 {
          width: 150px;
          height: 150px;
          top: 50%;
          left: -50px;
          animation: pulse 10s ease-in-out infinite;
        }
      }
    }

    .hero-content {
      position: relative;
      z-index: 1;
      text-align: center;
      color: #fff;

      .hero-title {
        font-size: 56px;
        font-weight: 800;
        margin: 0 0 20px 0;
        text-shadow: 2px 4px 8px rgba(0, 0, 0, 0.2);
        letter-spacing: -1px;
      }

      .hero-subtitle {
        font-size: 22px;
        opacity: 0.95;
        margin-bottom: 40px;
        font-weight: 300;
        letter-spacing: 2px;
      }

      // 统计看板
      .stats-board {
        display: flex;
        justify-content: center;
        gap: 60px;
        margin-top: 50px;

        .stat-item {
          text-align: center;

          .stat-number {
            font-size: 42px;
            font-weight: 700;
            margin-bottom: 8px;
            background: linear-gradient(to right, #fff, rgba(255, 255, 255, 0.8));
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            background-clip: text;
          }

          .stat-label {
            font-size: 14px;
            opacity: 0.9;
            text-transform: uppercase;
            letter-spacing: 1px;
          }
        }
      }
    }
  }

  // ==================== 通用区域标题 ====================
  .section-title {
    font-size: 32px;
    font-weight: 700;
    margin-bottom: 30px;
    color: #2c3e50;
    display: flex;
    align-items: center;
    gap: 12px;

    .title-icon {
      font-size: 36px;
    }
  }

  // ==================== 快速入口 ====================
  .quick-links {
    margin-bottom: 60px;

    .quick-link-card {
      display: block;
      height: 100%;
      background: #fff;
      border-radius: 16px;
      text-decoration: none;
      color: inherit;
      transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
      overflow: hidden;
      border: 1px solid rgba(102, 126, 234, 0.1);

      &:hover {
        transform: translateY(-8px) scale(1.02);
        box-shadow: 0 12px 40px rgba(102, 126, 234, 0.2);
        border-color: rgba(102, 126, 234, 0.3);

        .icon-wrapper {
          transform: scale(1.1) rotate(5deg);
          background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
        }

        .icon {
          transform: scale(1.2);
        }

        .link-text {
          transform: translateX(5px);
        }
      }

      .card-header {
        padding: 30px 20px 10px;
        text-align: center;

        .icon-wrapper {
          display: inline-block;
          width: 100px;
          height: 100px;
          border-radius: 20px;
          background: linear-gradient(135deg, #f5f7fa 0%, #e4e7eb 100%);
          display: flex;
          align-items: center;
          justify-content: center;
          transition: all 0.4s;

          .icon {
            font-size: 52px;
            transition: transform 0.4s;
          }
        }
      }

      .card-body {
        padding: 20px 24px;
        text-align: center;

        h3 {
          font-size: 22px;
          margin: 0 0 12px 0;
          color: #2c3e50;
          font-weight: 600;
        }

        p {
          font-size: 14px;
          color: #7f8c8d;
          margin: 0;
          line-height: 1.6;
        }
      }

      .card-footer {
        padding: 0 24px 24px;
        text-align: center;

        .link-text {
          color: #2193b0;
          font-weight: 500;
          font-size: 15px;
          transition: transform 0.3s;
          display: inline-block;
        }
      }
    }
  }

  // ==================== 最新内容区 ====================
  .latest-section {
    margin-bottom: 50px;

    .modern-card {
      border-radius: 16px;
      border: none;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
      overflow: hidden;
    }

    // 时间线样式
    .timeline-list {
      padding: 20px 0;

      .timeline-item {
        position: relative;
        padding: 20px 0 20px 40px;
        border-left: 2px solid #e8ecf0;
        cursor: pointer;
        transition: all 0.3s;

        &:last-child {
          border-left-color: transparent;
        }

        &:hover {
          .timeline-dot {
            transform: scale(1.5);
            background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
            box-shadow: 0 0 0 8px rgba(102, 126, 234, 0.1);
          }

          .timeline-content {
            transform: translateX(5px);

            .item-title {
              color: #2193b0;
            }
          }
        }

        .timeline-dot {
          position: absolute;
          left: -7px;
          top: 28px;
          width: 12px;
          height: 12px;
          border-radius: 50%;
          background: #95a5a6;
          transition: all 0.3s;
          box-shadow: 0 0 0 4px #fff;
        }

        .timeline-content {
          transition: transform 0.3s;

          .item-title {
            font-size: 18px;
            font-weight: 500;
            margin-bottom: 10px;
            color: #2c3e50;
            transition: color 0.3s;
            line-height: 1.6;
          }

          .item-meta {
            display: flex;
            align-items: center;
            gap: 16px;

            .item-date {
              font-size: 14px;
              color: #95a5a6;
              display: flex;
              align-items: center;
              gap: 6px;

              .calendar-icon {
                font-size: 16px;
              }
            }

            .item-badge {
              display: inline-block;
              padding: 4px 12px;
              background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
              color: #fff;
              font-size: 12px;
              border-radius: 20px;
              font-weight: 500;
            }
          }
        }
      }
    }

    // FAQ 网格
    .faq-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
      gap: 20px;
      margin-bottom: 30px;

      .faq-card {
        background: #fff;
        border-radius: 12px;
        padding: 24px;
        cursor: pointer;
        transition: all 0.3s;
        border: 2px solid transparent;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);

        &:hover {
          transform: translateY(-4px);
          box-shadow: 0 8px 24px rgba(102, 126, 234, 0.15);
          border-color: #2193b0;

          .faq-icon {
            transform: scale(1.2) rotate(10deg);
          }
        }

        .faq-icon {
          font-size: 40px;
          margin-bottom: 16px;
          transition: transform 0.3s;
        }

        .faq-content {
          .faq-question {
            font-size: 16px;
            font-weight: 500;
            margin: 0 0 12px 0;
            color: #2c3e50;
            line-height: 1.5;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
          }

          .faq-meta {
            .view-count {
              font-size: 13px;
              color: #95a5a6;
              display: flex;
              align-items: center;
              gap: 6px;

              .eye-icon {
                font-size: 14px;
              }
            }
          }
        }
      }
    }

    // 查看更多链接
    .more-link {
      text-align: center;
      margin-top: 30px;

      .gradient-link {
        display: inline-block;
        padding: 12px 32px;
        background: linear-gradient(135deg, #2193b0 0%, #6dd5ed 100%);
        color: #fff;
        text-decoration: none;
        border-radius: 25px;
        font-size: 16px;
        font-weight: 500;
        transition: all 0.3s;
        box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);

        &:hover {
          transform: translateY(-2px);
          box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
        }
      }
    }
  }
}

// ==================== 响应式布局 ====================
@media (max-width: 768px) {
  .home-page {
    .hero {
      min-height: 400px;
      padding: 60px 20px;

      .hero-content {
        .hero-title {
          font-size: 36px;
        }

        .hero-subtitle {
          font-size: 16px;
        }

        .stats-board {
          flex-wrap: wrap;
          gap: 30px;

          .stat-item {
            flex: 0 0 calc(50% - 15px);

            .stat-number {
              font-size: 32px;
            }
          }
        }
      }
    }

    .section-title {
      font-size: 24px;

      .title-icon {
        font-size: 28px;
      }
    }

    .quick-links {
      .quick-link-card {
        margin-bottom: 20px;
      }
    }

    .latest-section {
      .timeline-list {
        .timeline-item {
          .timeline-content {
            .item-meta {
              flex-direction: column;
              align-items: flex-start;
              gap: 8px;
            }
          }
        }
      }

      .faq-grid {
        grid-template-columns: 1fr;
      }
    }
  }
}
</style>

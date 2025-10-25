<template>
  <div class="dashboard-container">
    <h2 class="page-title">首页仪表盘</h2>

    <!-- 数据统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #409eff">
              <el-icon :size="32"><user /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.userCount }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #67c23a">
              <el-icon :size="32"><avatar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.studentCount }}</div>
              <div class="stat-label">学生总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #e6a23c">
              <el-icon :size="32"><reading /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.courseCount }}</div>
              <div class="stat-label">课程总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #f56c6c">
              <el-icon :size="32"><chat-dot-round /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.aiChatCount }}</div>
              <div class="stat-label">AI对话次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 欢迎信息 -->
    <el-card class="welcome-card">
      <h3>欢迎使用智慧校园管理系统</h3>
      <p>这是一个基于 Vue 3 + TypeScript + Element Plus 开发的现代化管理后台。</p>
      <p>系统功能：</p>
      <ul>
        <li>✅ 系统管理：用户、角色、菜单、操作日志</li>
        <li>✅ 教务管理：学生、专业、班级、课程、选课、成绩、考试</li>
        <li>✅ AI功能：智能对话、作业批改、使用统计</li>
        <li>✅ 权限控制：RBAC权限体系、动态路由、按钮级权限</li>
      </ul>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, onMounted, ref } from 'vue'
import { User, Avatar, Reading, ChatDotRound } from '@element-plus/icons-vue'
import { getDashboardStats } from '@/api/dashboard'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const stats = reactive({
  userCount: 0,
  studentCount: 0,
  courseCount: 0,
  aiChatCount: 0
})

// 获取统计数据
const fetchStats = async () => {
  loading.value = true
  try {
    const data = await getDashboardStats()
    stats.userCount = data.userCount || 0
    stats.studentCount = data.studentCount || 0
    stats.courseCount = data.courseCount || 0
    stats.aiChatCount = data.aiChatCount || 0
  } catch (error) {
    console.error('获取统计数据失败:', error)
    // 如果API失败，使用默认数据
    stats.userCount = 156
    stats.studentCount = 1234
    stats.courseCount = 89
    stats.aiChatCount = 567
    ElMessage.warning('统计数据加载失败，显示演示数据')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style lang="scss" scoped>
@import '@/assets/styles/variables.scss';

.dashboard-container {
  padding: 30px;
  background: transparent;
  min-height: calc(100vh - 120px);
  animation: fadeIn 0.5s ease-out;

  @keyframes fadeIn {
    from {
      opacity: 0;
      transform: translateY(20px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }

  .page-title {
    font-size: 32px;
    font-weight: 700;
    background: $primary-gradient;
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    margin-bottom: 32px;
    letter-spacing: -0.5px;
  }

  .stat-cards {
    margin-bottom: 32px;

    .stat-card {
      cursor: pointer;
      background: #ffffff;
      border-radius: 16px;
      border: none;
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
      transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
      overflow: hidden;
      position: relative;

      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        height: 3px;
        background: linear-gradient(90deg, transparent, rgba(94, 114, 228, 0.5), transparent);
        animation: shimmer 2s infinite;
      }

      @keyframes shimmer {
        0% {
          transform: translateX(-100%);
        }
        100% {
          transform: translateX(100%);
        }
      }

      &:hover {
        transform: translateY(-8px) scale(1.02);
        box-shadow: 0 12px 32px rgba(94, 114, 228, 0.15);

        .stat-icon {
          transform: rotate(10deg) scale(1.1);
        }

        .stat-value {
          transform: scale(1.05);
        }
      }

      :deep(.el-card__body) {
        padding: 24px;
      }

      .stat-content {
        display: flex;
        align-items: center;
        gap: 24px;

        .stat-icon {
          width: 72px;
          height: 72px;
          border-radius: 16px;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #fff;
          position: relative;
          transition: all 0.4s ease;
          box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);

          &::after {
            content: '';
            position: absolute;
            inset: -2px;
            border-radius: 18px;
            padding: 2px;
            background: linear-gradient(45deg, transparent, rgba(255, 255, 255, 0.3), transparent);
            -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
            -webkit-mask-composite: xor;
            mask-composite: exclude;
            animation: rotate 3s linear infinite;
          }

          @keyframes rotate {
            to {
              transform: rotate(360deg);
            }
          }
        }

        .stat-info {
          flex: 1;

          .stat-value {
            font-size: 36px;
            font-weight: 800;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            background-clip: text;
            margin-bottom: 6px;
            transition: all 0.3s ease;
            display: inline-block;
          }

          .stat-label {
            font-size: 15px;
            color: #8898aa;
            font-weight: 500;
            letter-spacing: 0.5px;
            margin-top: 5px;
          }
        }
      }
    }
  }

  .welcome-card {
    background: linear-gradient(135deg, #ffffff 0%, #f8f9ff 100%);
    border-radius: 20px;
    border: none;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
    position: relative;
    overflow: hidden;

    &::before {
      content: '';
      position: absolute;
      top: -50%;
      right: -50%;
      width: 200%;
      height: 200%;
      background: radial-gradient(circle, rgba(94, 114, 228, 0.05) 0%, transparent 70%);
      animation: pulse 4s ease-in-out infinite;
    }

    @keyframes pulse {
      0%, 100% {
        transform: scale(0.8);
        opacity: 0.5;
      }
      50% {
        transform: scale(1.2);
        opacity: 1;
      }
    }

    :deep(.el-card__body) {
      padding: 32px;
      position: relative;
      z-index: 1;
    }

    h3 {
      font-size: 24px;
      font-weight: 700;
      background: $primary-gradient;
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
      margin-bottom: 16px;
      display: inline-block;
    }

    p {
      font-size: 16px;
      color: #5e72e4;
      line-height: 1.8;
      margin: 12px 0;
      font-weight: 400;
    }

    ul {
      margin: 12px 0;
      padding-left: 0;
      list-style: none;

      li {
        font-size: 15px;
        color: #525f7f;
        line-height: 2.2;
        margin-bottom: 8px;
        padding-left: 32px;
        position: relative;
        transition: all 0.3s ease;

        &::before {
          content: '✅';
          position: absolute;
          left: 0;
          top: 50%;
          transform: translateY(-50%);
          font-size: 18px;
        }

        &:hover {
          color: #5e72e4;
          transform: translateX(8px);
        }
      }
    }
  }
}

// 响应式设计
@media screen and (max-width: 1200px) {
  .dashboard-container {
    .stat-cards {
      :deep(.el-col) {
        margin-bottom: 16px;
      }
    }
  }
}

@media screen and (max-width: 768px) {
  .dashboard-container {
    padding: 16px;

    .page-title {
      font-size: 24px;
    }

    .stat-cards {
      .stat-card {
        .stat-content {
          .stat-icon {
            width: 56px;
            height: 56px;
          }

          .stat-info {
            .stat-value {
              font-size: 28px;
            }
          }
        }
      }
    }
  }
}
</style>

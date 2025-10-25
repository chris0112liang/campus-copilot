<template>
  <PublicLayout>
    <div class="document-detail" v-loading="loading">
      <el-card v-if="document">
        <!-- 头部信息 -->
        <div class="detail-header">
          <h1 class="detail-title">{{ document.title }}</h1>
          <div class="detail-meta">
            <el-tag :type="getCategoryType(document.category)">{{ document.category }}</el-tag>
            <el-tag v-if="document.isTop" type="danger">置顶</el-tag>
            <span class="meta-item">📅 发布时间: {{ formatDate(document.publishDate) }}</span>
            <span class="meta-item">👁 浏览: {{ document.viewCount }}</span>
            <span class="meta-item">⬇️ 下载: {{ document.downloadCount }}</span>
          </div>
        </div>

        <el-divider />

        <!-- 正文内容 -->
        <div class="detail-content" v-html="document.content"></div>

        <!-- 附件下载 -->
        <div v-if="document.fileUrl || document.attachments" class="attachments mt-30">
          <h3>📎 附件下载</h3>
          <el-button
            v-if="document.fileUrl"
            type="primary"
            link
            @click="handleDownload(document.fileUrl, document.id)"
          >
            📥 下载文件
          </el-button>
          <div v-if="document.attachments">
            <p>{{ document.attachments }}</p>
          </div>
        </div>

        <el-divider />

        <!-- 操作按钮 -->
        <div class="actions">
          <el-button @click="goBack">← 返回列表</el-button>
        </div>
      </el-card>

      <el-empty v-else description="文件不存在" />
    </div>
  </PublicLayout>
</template>

<script setup lang="ts">
/**
 * 公开文件详情页
 *
 * @author BaSui 😎
 * @date 2025-10-23
 */
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { publicDocumentApi, PublicDocument } from '@smart-campus/common'
import { ElMessage } from 'element-plus'
import PublicLayout from '@/components/layout/PublicLayout.vue'

const route = useRoute()
const router = useRouter()

const document = ref<PublicDocument | null>(null)
const loading = ref(false)

// 加载详情
const loadDetail = async () => {
  loading.value = true
  try {
    const id = Number(route.params.id)
    const res = await publicDocumentApi.detail(id)
    document.value = res.data
  } catch (error) {
    console.error('加载详情失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 下载文件
const handleDownload = async (fileUrl: string, id: number) => {
  try {
    // 记录下载次数
    await publicDocumentApi.download(id)
    // 打开下载链接
    window.open(fileUrl, '_blank')
    ElMessage.success('开始下载')
  } catch (error) {
    console.error('下载失败:', error)
    ElMessage.error('下载失败')
  }
}

// 返回列表
const goBack = () => {
  router.back()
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
  loadDetail()
})
</script>

<style lang="scss" scoped>
.document-detail {
  .detail-header {
    .detail-title {
      font-size: 32px;
      margin: 0 0 20px 0;
      line-height: 1.4;
    }

    .detail-meta {
      display: flex;
      flex-wrap: wrap;
      gap: 16px;
      align-items: center;
      color: var(--text-secondary);

      .meta-item {
        font-size: 14px;
      }
    }
  }

  .detail-content {
    font-size: 16px;
    line-height: 1.8;
    color: var(--text-primary);
    min-height: 300px;

    :deep(p) {
      margin: 16px 0;
    }

    :deep(img) {
      max-width: 100%;
      height: auto;
    }
  }

  .attachments {
    background: var(--bg-page);
    padding: 20px;
    border-radius: 4px;

    h3 {
      margin: 0 0 16px 0;
      font-size: 18px;
    }
  }

  .actions {
    text-align: center;
  }
}

@media (max-width: 768px) {
  .document-detail {
    .detail-header {
      .detail-title {
        font-size: 24px;
      }

      .detail-meta {
        flex-direction: column;
        align-items: flex-start;
        gap: 8px;
      }
    }

    .detail-content {
      font-size: 14px;
    }
  }
}
</style>

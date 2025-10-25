<template>
  <PublicLayout>
    <div class="faq-detail" v-loading="loading">
      <el-card v-if="faq">
        <div class="detail-header">
          <el-tag :type="getCategoryType(faq.category)">{{ faq.category }}</el-tag>
          <h1 class="detail-title">{{ faq.question }}</h1>
          <div class="detail-meta">
            <span>👁 {{ faq.viewCount }} 次浏览</span>
            <span>👍 {{ faq.helpfulCount }} 人觉得有帮助</span>
          </div>
        </div>

        <el-divider />

        <div class="detail-answer" v-html="faq.answer"></div>

        <el-divider />

        <div class="actions">
          <el-button @click="$router.back()">← 返回列表</el-button>
          <el-button type="primary" @click="markHelpful">👍 这个回答有帮助</el-button>
        </div>
      </el-card>
    </div>
  </PublicLayout>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { publicFaqApi, PublicFaq } from '@smart-campus/common'
import PublicLayout from '@/components/layout/PublicLayout.vue'

const route = useRoute()
const faq = ref<PublicFaq | null>(null)
const loading = ref(false)

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await publicFaqApi.detail(Number(route.params.id))
    faq.value = res.data
  } finally {
    loading.value = false
  }
}

const markHelpful = async () => {
  if (!faq.value) return
  try {
    await publicFaqApi.markHelpful(faq.value.id)
    ElMessage.success('感谢您的反馈！')
    faq.value.helpfulCount++
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const getCategoryType = (category: string) => ({ '招生': 'danger', '教学': 'primary', '生活': 'success', '就业': 'warning' }[category] || 'info')

onMounted(() => loadDetail())
</script>

<style lang="scss" scoped>
.faq-detail {
  .detail-header {
    .detail-title { font-size: 28px; margin: 16px 0; }
    .detail-meta { display: flex; gap: 24px; color: var(--text-secondary); font-size: 14px; }
  }
  .detail-answer { font-size: 16px; line-height: 1.8; min-height: 200px; }
  .actions { display: flex; gap: 16px; justify-content: center; }
}
</style>

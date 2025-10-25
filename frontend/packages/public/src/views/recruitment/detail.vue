<template>
  <PublicLayout>
    <div class="detail" v-loading="loading">
      <el-card v-if="data">
        <div class="detail-header">
          <h1 class="detail-title">{{ data.title }}</h1>
          <div class="detail-meta">
            <el-tag type="primary">{{ data.category }}</el-tag>
            <el-tag v-if="data.isTop" type="danger">置顶</el-tag>
            <span>📅 {{ formatDate(data.publishDate) }}</span>
            <span>👁 {{ data.viewCount }}</span>
          </div>
        </div>
        <el-divider />
        <div class="detail-content" v-html="data.content"></div>
        <el-divider />
        <el-button @click="$router.back()">← 返回列表</el-button>
      </el-card>
    </div>
  </PublicLayout>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { recruitmentInfoApi } from '@smart-campus/common'
import PublicLayout from '@/components/layout/PublicLayout.vue'

const route = useRoute()
const data = ref<any>(null)
const loading = ref(false)

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await recruitmentInfoApi.detail(Number(route.params.id))
    data.value = res.data
  } finally {
    loading.value = false
  }
}

const formatDate = (date: string) => new Date(date).toLocaleDateString('zh-CN')
onMounted(() => loadDetail())
</script>

<style lang="scss" scoped>
.detail {
  .detail-header {
    .detail-title { font-size: 32px; margin: 0 0 20px 0; }
    .detail-meta { display: flex; gap: 16px; align-items: center; }
  }
  .detail-content { font-size: 16px; line-height: 1.8; min-height: 300px; }
}
</style>

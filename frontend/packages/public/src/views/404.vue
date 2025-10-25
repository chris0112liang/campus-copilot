<template>
  <PublicLayout>
    <div class="not-found">
      <el-result
        icon="warning"
        title="404"
        sub-title="抱歉，您访问的页面不存在"
      >
        <template #extra>
          <el-button type="primary" @click="goHome">返回首页</el-button>
          <el-button @click="goBack">返回上一页</el-button>
        </template>
      </el-result>
    </div>
  </PublicLayout>
</template>

<script setup lang="ts">
/**
 * 404页面
 *
 * @author BaSui 😎
 * @date 2025-10-23
 */
import { useRouter } from 'vue-router'
import PublicLayout from '@/components/layout/PublicLayout.vue'

const router = useRouter()

const goHome = () => {
  router.push('/')
}

const goBack = () => {
  router.back()
}
</script>

<style lang="scss" scoped>
.not-found {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>

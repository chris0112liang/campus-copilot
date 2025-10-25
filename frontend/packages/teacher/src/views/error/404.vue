<template>
  <div class="error-page">
    <div class="error-content">
      <div class="error-icon">
        <el-icon :size="120"><DocumentDelete /></el-icon>
      </div>
      <h1 class="error-title">404</h1>
      <p class="error-desc">抱歉，您访问的页面不存在</p>
      <div class="error-actions">
        <el-button type="primary" @click="handleBack">
          返回上一页
        </el-button>
        <el-button @click="handleHome">
          返回首页
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { DocumentDelete } from '@element-plus/icons-vue'

const router = useRouter()

// 返回上一页
const handleBack = () => {
  router.back()
}

// 返回首页
const handleHome = () => {
  router.push('/dashboard')
}
</script>

<style scoped lang="scss">
.error-page {
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);

  .error-content {
    text-align: center;
    color: #ffffff;

    .error-icon {
      margin-bottom: 20px;
      opacity: 0.8;
    }

    .error-title {
      font-size: 120px;
      font-weight: 700;
      margin: 0;
      line-height: 1;
      text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
    }

    .error-desc {
      font-size: 20px;
      margin: 20px 0 40px;
      opacity: 0.9;
    }

    .error-actions {
      display: flex;
      gap: 20px;
      justify-content: center;
    }
  }
}</style>
 <template>
    <router-view />
  </template>

  <script setup lang="ts">
  import { onMounted } from 'vue'
  import { useAppStore } from '@smart-campus/common'

  const appStore = useAppStore()

  onMounted(() => {
    // 恢复主题配置
    appStore.restoreFromLocalStorage()

    // 设置页面标题
    appStore.setPageTitle('管理后台')
  })
  </script>

  <style lang="scss">
  * {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
  }

  html,
  body,
  #app {
    width: 100%;
    height: 100%;
    overflow: hidden;
    font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto,
      'Helvetica Neue', Arial, 'Noto Sans', sans-serif;
  }
  </style>
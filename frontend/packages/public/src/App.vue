<template>
  <div id="app" class="public-portal">
    <router-view />
  </div>
</template>

<script setup lang="ts">
/**
 * 根组件
 *
 * @author BaSui 😎
 * @date 2025-10-23
 * @description 公共门户根组件 - 无需登录验证
 */
</script>

<style lang="scss">
// 全局样式
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html,
body {
  width: 100%;
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

#app {
  width: 100%;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.public-portal {
  display: flex;
  flex-direction: column;
}
</style>

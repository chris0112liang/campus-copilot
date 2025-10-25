<template>
  <!-- 如果没有子菜单，显示单个菜单项 -->
  <el-menu-item v-if="!hasChildren" :index="resolvePath">
    <el-icon v-if="item.meta?.icon">
      <component :is="item.meta.icon" />
    </el-icon>
    <template #title>
      <span>{{ item.meta?.title }}</span>
    </template>
  </el-menu-item>

  <!-- 如果有子菜单，显示子菜单组 -->
  <el-sub-menu v-else :index="resolvePath">
    <template #title>
      <el-icon v-if="item.meta?.icon">
        <component :is="item.meta.icon" />
      </el-icon>
      <span>{{ item.meta?.title }}</span>
    </template>

    <!-- 递归渲染子菜单 -->
    <sidebar-item
      v-for="child in visibleChildren"
      :key="child.path"
      :item="child"
      :base-path="resolvePath"
    />
  </el-sub-menu>
</template>

<script setup lang="ts">
/**
 * 侧边栏菜单项组件
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 递归渲染侧边栏菜单项
 */

import { computed } from 'vue'
import { RouteRecordRaw } from 'vue-router'
import path from 'path-browserify'

// Props定义
interface Props {
  item: RouteRecordRaw
  basePath?: string
}

const props = withDefaults(defineProps<Props>(), {
  basePath: ''
})

// 计算完整路径
const resolvePath = computed(() => {
  if (isExternalLink(props.item.path)) {
    return props.item.path
  }
  if (isExternalLink(props.basePath)) {
    return props.basePath
  }
  return path.resolve(props.basePath, props.item.path)
})

// 过滤隐藏的子菜单
const visibleChildren = computed(() => {
  return props.item.children?.filter(child => !child.meta?.hidden) || []
})

// 判断是否有可见的子菜单
const hasChildren = computed(() => {
  return visibleChildren.value.length > 0
})

// 判断是否是外部链接
function isExternalLink(path: string) {
  return /^(https?:|mailto:|tel:)/.test(path)
}
</script>

<style lang="scss" scoped>
// 菜单项样式已在父组件中定义
</style>
<template>
  <div v-if="!item.meta?.hidden">
    <!-- 没有子菜单的菜单项 -->
    <el-menu-item
      v-if="!hasChildren"
      :index="resolvePath(onlyOneChild?.path || item.path)"
    >
      <el-icon v-if="menuIcon">
        <component :is="menuIcon" />
      </el-icon>
      <template #title>
        <span>{{ menuTitle }}</span>
      </template>
    </el-menu-item>

    <!-- 有子菜单的菜单项 -->
    <el-sub-menu v-else :index="resolvePath(item.path)">
      <template #title>
        <el-icon v-if="item.meta?.icon">
          <component :is="item.meta.icon" />
        </el-icon>
        <span>{{ item.meta?.title }}</span>
      </template>

      <template v-for="child in item.children" :key="child.path">
        <sidebar-item
          v-if="!child.meta?.hidden"
          :item="child"
          :base-path="resolvePath(child.path)"
        />
      </template>
    </el-sub-menu>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { RouteRecordRaw } from 'vue-router'
import path from 'path-browserify'

interface Props {
  item: RouteRecordRaw
  basePath?: string
}

const props = withDefaults(defineProps<Props>(), {
  basePath: ''
})

// 单个子路由
const onlyOneChild = ref<RouteRecordRaw | null>(null)

// 判断是否有可显示的子路由
const hasChildren = computed(() => {
  const children = props.item.children?.filter(child => !child.meta?.hidden) || []

  if (children.length === 0) {
    onlyOneChild.value = null
    return false
  }

  if (children.length === 1) {
    onlyOneChild.value = children[0]
    return false
  }

  return true
})

// 获取菜单图标
const menuIcon = computed(() => {
  if (!hasChildren.value) {
    return onlyOneChild.value?.meta?.icon || props.item.meta?.icon
  }
  return props.item.meta?.icon
})

// 获取菜单标题
const menuTitle = computed(() => {
  if (!hasChildren.value) {
    return onlyOneChild.value?.meta?.title || props.item.meta?.title
  }
  return props.item.meta?.title
})

// 解析路径
const resolvePath = (routePath: string) => {
  if (isExternal(routePath)) {
    return routePath
  }
  if (isExternal(props.basePath)) {
    return props.basePath
  }
  return path.resolve(props.basePath, routePath)
}

// 判断是否为外部链接
const isExternal = (path: string) => {
  return /^(https?:|mailto:|tel:)/.test(path)
}
</script>
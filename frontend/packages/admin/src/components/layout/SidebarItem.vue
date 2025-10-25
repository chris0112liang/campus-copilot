<template>
  <template v-if="!route.meta?.hidden">
    <!-- 有子菜单 -->
    <el-sub-menu v-if="hasChildren" :index="route.path">
      <template #title>
        <el-icon v-if="route.meta?.icon">
          <component :is="route.meta.icon" />
        </el-icon>
        <span>{{ route.meta?.title }}</span>
      </template>
      <sidebar-item
        v-for="child in route.children"
        :key="child.path"
        :route="child"
        :base-path="resolvePath(route.path, child.path)"
      />
    </el-sub-menu>

    <!-- 无子菜单 -->
    <el-menu-item v-else :index="menuPath">
      <el-icon v-if="route.meta?.icon">
        <component :is="route.meta.icon" />
      </el-icon>
      <template #title>{{ route.meta?.title }}</template>
    </el-menu-item>
  </template>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { RouteRecordRaw } from 'vue-router'

interface Props {
  route: RouteRecordRaw
  basePath?: string
}

const props = withDefaults(defineProps<Props>(), {
  basePath: ''
})

// 是否有子菜单
const hasChildren = computed(() => {
  const children = props.route.children
  return children && children.length > 0 && children.some(child => !child.meta?.hidden)
})

// 解析完整路径
const resolvePath = (basePath: string, path: string) => {
  if (path.startsWith('/')) {
    return path
  }
  return `${basePath}/${path}`.replace(/\/+/g, '/')
}

// 菜单路径
const menuPath = computed(() => {
  if (props.basePath) {
    return props.basePath
  }
  if (props.route.children && props.route.children.length > 0) {
    const firstChild = props.route.children[0]
    return resolvePath(props.route.path, firstChild.path)
  }
  return props.route.path
})
</script>

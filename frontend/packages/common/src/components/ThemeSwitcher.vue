<!--
  主题切换器组件

  @author BaSui
  @date 2025-10-23
  @description 支持亮色/暗色/自动主题切换，带过渡动画

  使用示例:
  <ThemeSwitcher />
-->
<template>
  <div class="theme-switcher">
    <!-- 切换按钮 -->
    <button
      :class="['theme-btn', currentTheme]"
      :title="`当前主题: ${themeLabel}`"
      @click="toggleTheme"
    >
      <Transition name="icon-fade" mode="out-in">
        <component :is="currentIcon" :key="currentTheme" class="theme-icon" />
      </Transition>

      <span v-if="showLabel" class="theme-label">{{ themeLabel }}</span>
    </button>

    <!-- 下拉菜单（可选） -->
    <Transition name="menu-slide">
      <div v-if="showMenu && menuVisible" class="theme-menu">
        <div
          v-for="theme in themes"
          :key="theme.value"
          :class="['theme-option', { active: currentTheme === theme.value }]"
          @click="setTheme(theme.value)"
        >
          <component :is="theme.icon" class="option-icon" />
          <span class="option-label">{{ theme.label }}</span>
          <span v-if="currentTheme === theme.value" class="check-icon">✓</span>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch, h } from 'vue'
import { useThemeStore } from '../stores/theme'

/**
 * 主题类型
 */
type ThemeMode = 'light' | 'dark' | 'auto'

/**
 * 组件属性
 */
interface Props {
  /** 是否显示文字标签 */
  showLabel?: boolean
  /** 是否显示下拉菜单 */
  showMenu?: boolean
  /** 默认主题 */
  defaultTheme?: ThemeMode
}

const props = withDefaults(defineProps<Props>(), {
  showLabel: false,
  showMenu: false,
  defaultTheme: 'auto'
})

const themeStore = useThemeStore()

// 当前主题
const currentTheme = ref<ThemeMode>(props.defaultTheme)
const menuVisible = ref(false)

// 主题配置
const themes = [
  { value: 'light' as ThemeMode, label: '亮色', icon: SunIcon },
  { value: 'dark' as ThemeMode, label: '暗色', icon: MoonIcon },
  { value: 'auto' as ThemeMode, label: '自动', icon: SystemIcon }
]

// 当前图标
const currentIcon = computed(() => {
  const theme = themes.find(t => t.value === currentTheme.value)
  return theme?.icon || SunIcon
})

// 当前标签
const themeLabel = computed(() => {
  const theme = themes.find(t => t.value === currentTheme.value)
  return theme?.label || '未知'
})

/**
 * 切换主题（循环切换）
 */
const toggleTheme = () => {
  if (props.showMenu) {
    menuVisible.value = !menuVisible.value
    return
  }

  const currentIndex = themes.findIndex(t => t.value === currentTheme.value)
  const nextIndex = (currentIndex + 1) % themes.length
  currentTheme.value = themes[nextIndex].value
}

/**
 * 设置主题
 */
const setTheme = (theme: ThemeMode) => {
  currentTheme.value = theme
  menuVisible.value = false
}

/**
 * 应用主题到DOM
 */
const applyTheme = (theme: ThemeMode) => {
  let finalTheme: 'light' | 'dark' = 'light'

  if (theme === 'auto') {
    // 自动模式：根据系统偏好
    const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
    finalTheme = prefersDark ? 'dark' : 'light'
  } else {
    finalTheme = theme
  }

  // 应用到 HTML 根元素
  const html = document.documentElement
  html.setAttribute('data-theme', finalTheme)
  html.classList.remove('light', 'dark')
  html.classList.add(finalTheme)

  // 同步到 ThemeStore
  themeStore.setTheme(finalTheme)

  console.log(`[ThemeSwitcher] 主题已切换: ${theme} (实际应用: ${finalTheme})`)
}

/**
 * 监听系统主题变化（auto模式）
 */
const watchSystemTheme = () => {
  const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')

  const handleChange = (e: MediaQueryListEvent) => {
    if (currentTheme.value === 'auto') {
      applyTheme('auto')
    }
  }

  mediaQuery.addEventListener('change', handleChange)

  // 清理函数（组件卸载时移除监听）
  return () => mediaQuery.removeEventListener('change', handleChange)
}

// 监听主题变化
watch(currentTheme, (newTheme) => {
  applyTheme(newTheme)
  localStorage.setItem('theme-mode', newTheme)
})

// 初始化
onMounted(() => {
  // 从 localStorage 读取
  const savedTheme = localStorage.getItem('theme-mode') as ThemeMode | null
  if (savedTheme && themes.some(t => t.value === savedTheme)) {
    currentTheme.value = savedTheme
  }

  // 应用初始主题
  applyTheme(currentTheme.value)

  // 监听系统主题变化
  const cleanup = watchSystemTheme()

  // 组件卸载时清理
  return cleanup
})
</script>

<script lang="ts">
/**
 * SVG 图标组件
 */
const SunIcon = {
  render: () =>
    h('svg', { viewBox: '0 0 24 24', width: '20', height: '20', fill: 'currentColor' }, [
      h('path', { d: 'M12 18a6 6 0 100-12 6 6 0 000 12zM12 2v2m0 16v2M4.22 4.22l1.42 1.42m12.72 12.72l1.42 1.42M2 12h2m16 0h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42' })
    ])
}

const MoonIcon = {
  render: () =>
    h('svg', { viewBox: '0 0 24 24', width: '20', height: '20', fill: 'currentColor' }, [
      h('path', { d: 'M21 12.79A9 9 0 1111.21 3 7 7 0 0021 12.79z' })
    ])
}

const SystemIcon = {
  render: () =>
    h('svg', { viewBox: '0 0 24 24', width: '20', height: '20', fill: 'currentColor' }, [
      h('rect', { x: '2', y: '3', width: '20', height: '14', rx: '2', ry: '2' }),
      h('line', { x1: '8', y1: '21', x2: '16', y2: '21' }),
      h('line', { x1: '12', y1: '17', x2: '12', y2: '21' })
    ])
}
</script>

<style scoped>
/* 容器 */
.theme-switcher {
  position: relative;
  display: inline-block;
}

/* 切换按钮 */
.theme-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background-color: var(--bg-color, #f5f5f5);
  border: 1px solid var(--border-color, #dcdfe6);
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: var(--text-color, #606266);
  font-size: 14px;
  font-weight: 500;
  outline: none;
}

.theme-btn:hover {
  background-color: var(--bg-hover, #e9e9eb);
  border-color: var(--border-hover, #c0c4cc);
}

.theme-btn:active {
  transform: scale(0.95);
}

/* 图标 */
.theme-icon {
  flex-shrink: 0;
  transition: transform 0.3s ease;
}

.theme-btn:hover .theme-icon {
  transform: rotate(15deg);
}

/* 图标淡入淡出动画 */
.icon-fade-enter-active,
.icon-fade-leave-active {
  transition: opacity 0.2s ease;
}

.icon-fade-enter-from,
.icon-fade-leave-to {
  opacity: 0;
}

/* 文字标签 */
.theme-label {
  white-space: nowrap;
}

/* 下拉菜单 */
.theme-menu {
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  min-width: 140px;
  background-color: white;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  z-index: 100;
}

.theme-option {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 14px;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.theme-option:hover {
  background-color: #f5f7fa;
}

.theme-option.active {
  background-color: #ecf5ff;
  color: #409eff;
}

.option-icon {
  flex-shrink: 0;
}

.option-label {
  flex: 1;
  font-size: 14px;
}

.check-icon {
  font-size: 16px;
  font-weight: bold;
}

/* 菜单下拉动画 */
.menu-slide-enter-active,
.menu-slide-leave-active {
  transition: all 0.2s ease;
}

.menu-slide-enter-from,
.menu-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* 暗色主题样式 */
:global([data-theme='dark']) .theme-btn {
  --bg-color: #2c2c2c;
  --bg-hover: #3a3a3a;
  --border-color: #4c4d4f;
  --border-hover: #606266;
  --text-color: #e0e0e0;
}

:global([data-theme='dark']) .theme-menu {
  background-color: #2c2c2c;
  border-color: #4c4d4f;
}

:global([data-theme='dark']) .theme-option:hover {
  background-color: #3a3a3a;
}

:global([data-theme='dark']) .theme-option.active {
  background-color: #263445;
  color: #66b1ff;
}
</style>

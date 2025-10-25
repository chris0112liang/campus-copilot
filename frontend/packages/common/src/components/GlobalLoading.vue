<!--
  全局加载组件

  @author BaSui
  @date 2025-10-23
  @description 全局Loading遮罩层（支持文本、进度条、全屏/局部）

  使用示例:
  <GlobalLoading :visible="loading" text="加载中..." />
-->
<template>
  <Transition name="loading-fade">
    <div
      v-if="visible"
      :class="['global-loading', { fullscreen: fullscreen }]"
      @click="handleClickMask"
    >
      <div class="loading-content">
        <!-- Spinner动画 -->
        <div class="spinner" :style="{ width: size + 'px', height: size + 'px' }">
          <div class="spinner-blade" v-for="i in 12" :key="i"></div>
        </div>

        <!-- 加载文本 -->
        <p v-if="text" class="loading-text">{{ text }}</p>

        <!-- 进度条（可选） -->
        <div v-if="showProgress && progress !== null" class="progress-bar">
          <div class="progress-fill" :style="{ width: progress + '%' }"></div>
          <span class="progress-text">{{ Math.round(progress) }}%</span>
        </div>
      </div>
    </div>
  </Transition>
</template>

<script setup lang="ts">
import { computed } from 'vue'

/**
 * 组件属性
 */
interface Props {
  /** 是否显示 */
  visible?: boolean
  /** 加载文本 */
  text?: string
  /** 是否全屏（默认true） */
  fullscreen?: boolean
  /** Spinner大小（px） */
  size?: number
  /** 是否显示进度条 */
  showProgress?: boolean
  /** 进度值（0-100） */
  progress?: number | null
  /** 点击遮罩是否关闭 */
  closeOnClickMask?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  text: '',
  fullscreen: true,
  size: 48,
  showProgress: false,
  progress: null,
  closeOnClickMask: false
})

const emit = defineEmits<{
  (e: 'update:visible', value: boolean): void
  (e: 'close'): void
}>()

/**
 * 点击遮罩层
 */
const handleClickMask = () => {
  if (props.closeOnClickMask) {
    emit('update:visible', false)
    emit('close')
  }
}
</script>

<style scoped>
/* 遮罩层 */
.global-loading {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(2px);
  z-index: 1000;
}

.global-loading.fullscreen {
  position: fixed;
  z-index: 9999;
}

/* 内容容器 */
.loading-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

/* Spinner动画（12叶片旋转） */
.spinner {
  position: relative;
  display: inline-block;
}

.spinner-blade {
  position: absolute;
  left: 50%;
  top: 0;
  width: 6%;
  height: 25%;
  margin-left: -3%;
  background-color: #409eff;
  border-radius: 3px;
  opacity: 0;
  animation: spinner-fade 1.2s linear infinite;
  transform-origin: center 100%;
}

/* 12叶片的旋转角度和动画延迟 */
.spinner-blade:nth-child(1) {
  transform: rotate(0deg);
  animation-delay: -1.2s;
}
.spinner-blade:nth-child(2) {
  transform: rotate(30deg);
  animation-delay: -1.1s;
}
.spinner-blade:nth-child(3) {
  transform: rotate(60deg);
  animation-delay: -1s;
}
.spinner-blade:nth-child(4) {
  transform: rotate(90deg);
  animation-delay: -0.9s;
}
.spinner-blade:nth-child(5) {
  transform: rotate(120deg);
  animation-delay: -0.8s;
}
.spinner-blade:nth-child(6) {
  transform: rotate(150deg);
  animation-delay: -0.7s;
}
.spinner-blade:nth-child(7) {
  transform: rotate(180deg);
  animation-delay: -0.6s;
}
.spinner-blade:nth-child(8) {
  transform: rotate(210deg);
  animation-delay: -0.5s;
}
.spinner-blade:nth-child(9) {
  transform: rotate(240deg);
  animation-delay: -0.4s;
}
.spinner-blade:nth-child(10) {
  transform: rotate(270deg);
  animation-delay: -0.3s;
}
.spinner-blade:nth-child(11) {
  transform: rotate(300deg);
  animation-delay: -0.2s;
}
.spinner-blade:nth-child(12) {
  transform: rotate(330deg);
  animation-delay: -0.1s;
}

@keyframes spinner-fade {
  0%, 40% {
    opacity: 0.1;
  }
  50% {
    opacity: 1;
  }
  100% {
    opacity: 0.1;
  }
}

/* 加载文本 */
.loading-text {
  margin: 0;
  font-size: 14px;
  color: #606266;
  font-weight: 500;
  white-space: nowrap;
}

/* 进度条 */
.progress-bar {
  position: relative;
  width: 240px;
  height: 6px;
  background-color: #e4e7ed;
  border-radius: 3px;
  overflow: hidden;
}

.progress-fill {
  position: absolute;
  top: 0;
  left: 0;
  height: 100%;
  background: linear-gradient(90deg, #409eff, #66b1ff);
  border-radius: 3px;
  transition: width 0.3s ease;
}

.progress-text {
  position: absolute;
  top: -22px;
  right: 0;
  font-size: 12px;
  color: #909399;
  font-weight: 600;
}

/* 淡入淡出动画 */
.loading-fade-enter-active,
.loading-fade-leave-active {
  transition: opacity 0.3s ease;
}

.loading-fade-enter-from,
.loading-fade-leave-to {
  opacity: 0;
}
</style>

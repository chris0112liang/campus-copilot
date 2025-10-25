/**
 * 公共组件导出
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 统一导出所有公共Vue组件
 */

// 错误边界
export { default as ErrorBoundary } from './ErrorBoundary.vue'

// 全局加载
export { default as GlobalLoading } from './GlobalLoading.vue'

// 主题切换器
export { default as ThemeSwitcher } from './ThemeSwitcher.vue'

/**
 * 组件使用说明
 *
 * @example ErrorBoundary - 错误边界（捕获子组件错误）
 * ```vue
 * <ErrorBoundary @error="handleError">
 *   <YourComponent />
 * </ErrorBoundary>
 * ```
 *
 * @example GlobalLoading - 全局加载（遮罩层）
 * ```vue
 * <GlobalLoading :visible="loading" text="加载中..." :progress="50" />
 * ```
 *
 * @example ThemeSwitcher - 主题切换器
 * ```vue
 * <ThemeSwitcher show-label show-menu />
 * ```
 */

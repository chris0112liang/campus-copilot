/**
 * 菜单状态管理
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 管理菜单树、动态路由、面包屑导航等
 */

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Menu } from '../types'
import { buildTree, findNode, findNodePath, filterTree } from '../utils/tree'
import { getUserMenuTree } from '../api/modules/menu'

/**
 * 路由元信息
 */
export interface RouteMeta {
  /** 标题 */
  title: string
  /** 图标 */
  icon?: string
  /** 是否隐藏 */
  hidden?: boolean
  /** 是否缓存 */
  keepAlive?: boolean
  /** 是否固定在标签栏 */
  affix?: boolean
  /** 权限标识 */
  permission?: string
}

/**
 * 路由配置
 */
export interface RouteConfig {
  /** 路由路径 */
  path: string
  /** 路由名称 */
  name?: string
  /** 组件路径 */
  component?: string
  /** 重定向 */
  redirect?: string
  /** 元信息 */
  meta?: RouteMeta
  /** 子路由 */
  children?: RouteConfig[]
}

export const useMenuStore = defineStore('menu', () => {
  // ========== State ==========
  /**
   * 原始菜单列表(扁平)
   */
  const menuList = ref<Menu[]>([])

  /**
   * 菜单树(已构建)
   */
  const menuTree = ref<Menu[]>([])

  /**
   * 动态路由配置
   */
  const routes = ref<RouteConfig[]>([])

  /**
   * 是否已加载菜单
   */
  const isLoaded = ref(false)

  /**
   * 当前激活的菜单ID
   */
  const activeMenuId = ref<number>(0)

  /**
   * 菜单加载中状态
   */
  const loading = ref(false)

  // ========== Getters ==========
  /**
   * 可见的菜单树(过滤掉hidden的)
   */
  const visibleMenuTree = computed(() => {
    return filterTree(menuTree.value, (node: Menu) => node.visible === 1)
  })

  /**
   * 当前激活的菜单
   */
  const activeMenu = computed(() => {
    if (!activeMenuId.value) return null
    return findNode(menuTree.value, (node: Menu) => node.id === activeMenuId.value)
  })

  /**
   * 面包屑导航
   */
  const breadcrumbs = computed(() => {
    if (!activeMenuId.value) return []
    const path = findNodePath(menuTree.value, (node: Menu) => node.id === activeMenuId.value)
    return path.map((node: Menu) => ({
      id: node.id,
      name: node.name,
      path: node.path
    }))
  })

  /**
   * 所有菜单路径映射(path -> Menu)
   */
  const menuPathMap = computed(() => {
    const map = new Map<string, Menu>()
    menuList.value.forEach(menu => {
      if (menu.path) {
        map.set(menu.path, menu)
      }
    })
    return map
  })

  // ========== Actions ==========
  /**
   * 加载用户菜单
   *
   * @param userId 用户ID
   * @returns 菜单树
   */
  async function loadUserMenu(userId: number): Promise<Menu[]> {
    if (isLoaded.value) {
      return menuTree.value
    }

    try {
      loading.value = true

      // 调用API获取用户菜单
      const data = await getUserMenuTree(userId)

      // 保存原始列表
      menuList.value = data

      // 构建树形结构
      menuTree.value = buildTree<Menu>(data, {
        idKey: 'id',
        parentIdKey: 'parentId',
        childrenKey: 'children',
        rootValue: 0
      })

      // 生成动态路由
      routes.value = menuToRoutes(menuTree.value)

      isLoaded.value = true
      return menuTree.value
    } catch (error) {
      console.error('加载菜单失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  /**
   * 将菜单树转换为路由配置
   *
   * @param menus 菜单树
   * @returns 路由配置
   */
  function menuToRoutes(menus: Menu[]): RouteConfig[] {
    return menus
      .filter(menu => menu.type !== 'B') // 过滤掉按钮类型
      .map(menu => {
        const route: RouteConfig = {
          path: menu.path,
          name: menu.path.replace(/\//g, '-').replace(/^-/, ''),
          component: menu.component,
          meta: {
            title: menu.name,
            icon: menu.icon,
            hidden: menu.visible === 0,
            permission: menu.permission
          }
        }

        // 递归处理子菜单
        if (menu.children && menu.children.length > 0) {
          route.children = menuToRoutes(menu.children)
        }

        return route
      })
  }

  /**
   * 设置当前激活的菜单
   *
   * @param menuId 菜单ID
   */
  function setActiveMenu(menuId: number) {
    activeMenuId.value = menuId
  }

  /**
   * 通过路径设置激活菜单
   *
   * @param path 路由路径
   */
  function setActiveMenuByPath(path: string) {
    const menu = menuPathMap.value.get(path)
    if (menu) {
      activeMenuId.value = menu.id
    }
  }

  /**
   * 清空菜单数据
   */
  function clear() {
    menuList.value = []
    menuTree.value = []
    routes.value = []
    isLoaded.value = false
    activeMenuId.value = 0
  }

  /**
   * 重新加载菜单
   *
   * @param userId 用户ID
   * @returns 菜单树
   */
  async function reload(userId: number): Promise<Menu[]> {
    clear()
    return loadUserMenu(userId)
  }

  /**
   * 根据权限过滤菜单
   *
   * @param permissions 权限列表
   * @returns 过滤后的菜单树
   */
  function filterByPermissions(permissions: string[]): Menu[] {
    return filterTree(menuTree.value, (node: Menu) => {
      // 没有权限标识的菜单默认显示
      if (!node.permission) {
        return true
      }
      // 检查是否有权限
      return permissions.includes(node.permission)
    })
  }

  /**
   * 查找菜单
   *
   * @param predicate 查找条件
   * @returns 菜单节点
   */
  function findMenu(predicate: (menu: Menu) => boolean): Menu | undefined {
    return findNode(menuTree.value, predicate)
  }

  /**
   * 获取菜单路径
   *
   * @param menuId 菜单ID
   * @returns 菜单路径数组
   */
  function getMenuPath(menuId: number): Menu[] {
    return findNodePath(menuTree.value, (node: Menu) => node.id === menuId)
  }

  // ========== Return ==========
  return {
    // State
    menuList,
    menuTree,
    routes,
    isLoaded,
    activeMenuId,
    loading,

    // Getters
    visibleMenuTree,
    activeMenu,
    breadcrumbs,
    menuPathMap,

    // Actions
    loadUserMenu,
    setActiveMenu,
    setActiveMenuByPath,
    clear,
    reload,
    filterByPermissions,
    findMenu,
    getMenuPath
  }
})

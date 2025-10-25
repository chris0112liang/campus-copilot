/**
 * 树形数据处理工具
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 提供树形数据的构建、扁平化、查找、遍历等通用操作
 */

/**
 * 树节点接口
 */
export interface TreeNode<T = any> {
  /** 节点ID */
  id: number | string
  /** 父节点ID */
  parentId?: number | string | null
  /** 子节点列表 */
  children?: TreeNode<T>[]
  /** 其他数据 */
  [key: string]: any
}

/**
 * 树构建配置
 */
export interface TreeConfig {
  /** ID字段名,默认'id' */
  idKey?: string
  /** 父ID字段名,默认'parentId' */
  parentIdKey?: string
  /** 子节点字段名,默认'children' */
  childrenKey?: string
  /** 根节点的父ID值,默认0 */
  rootValue?: number | string | null
}

/**
 * 默认树配置
 */
const DEFAULT_CONFIG: Required<TreeConfig> = {
  idKey: 'id',
  parentIdKey: 'parentId',
  childrenKey: 'children',
  rootValue: 0
}

/**
 * 构建树形结构
 *
 * @param list 扁平列表
 * @param config 配置项
 * @returns 树形结构数组
 * @example
 * const list = [
 *   { id: 1, parentId: 0, name: '系统管理' },
 *   { id: 2, parentId: 1, name: '用户管理' },
 *   { id: 3, parentId: 1, name: '角色管理' }
 * ]
 * const tree = buildTree(list)
 * // [{ id: 1, parentId: 0, name: '系统管理', children: [...] }]
 */
export function buildTree<T = any>(
  list: T[],
  config: TreeConfig = {}
): TreeNode<T>[] {
  const cfg = { ...DEFAULT_CONFIG, ...config }
  const { idKey, parentIdKey, childrenKey, rootValue } = cfg

  // 创建ID映射表,提升查找性能
  const nodeMap = new Map<number | string, TreeNode<T>>()
  const result: TreeNode<T>[] = []

  // 第一遍遍历:创建所有节点的副本
  list.forEach(item => {
    const node = { ...item } as TreeNode<T>
    nodeMap.set(node[idKey], node)
  })

  // 第二遍遍历:构建父子关系
  list.forEach(item => {
    const node = nodeMap.get(item[idKey])!
    const parentId = item[parentIdKey]

    if (parentId === rootValue || parentId === null || parentId === undefined) {
      // 根节点
      result.push(node)
    } else {
      // 子节点
      const parent = nodeMap.get(parentId)
      if (parent) {
        if (!parent[childrenKey]) {
          parent[childrenKey] = []
        }
        parent[childrenKey].push(node)
      } else {
        // 找不到父节点,当作根节点处理
        result.push(node)
      }
    }
  })

  return result
}

/**
 * 扁平化树形结构
 *
 * @param tree 树形数据
 * @param config 配置项
 * @returns 扁平列表
 * @example
 * const tree = [{ id: 1, children: [{ id: 2 }] }]
 * const list = flattenTree(tree)
 * // [{ id: 1 }, { id: 2 }]
 */
export function flattenTree<T = any>(
  tree: TreeNode<T>[],
  config: TreeConfig = {}
): T[] {
  const cfg = { ...DEFAULT_CONFIG, ...config }
  const { childrenKey } = cfg
  const result: T[] = []

  /**
   * 递归扁平化
   */
  function flatten(nodes: TreeNode<T>[]) {
    nodes.forEach(node => {
      const children = node[childrenKey]
      // 删除children属性后添加到结果
      const { [childrenKey]: _, ...rest } = node
      result.push(rest as T)

      // 递归处理子节点
      if (children && children.length > 0) {
        flatten(children)
      }
    })
  }

  flatten(tree)
  return result
}

/**
 * 查找树节点(深度优先)
 *
 * @param tree 树形数据
 * @param predicate 查找条件函数
 * @param config 配置项
 * @returns 找到的节点或undefined
 * @example
 * const node = findNode(tree, node => node.id === 2)
 */
export function findNode<T = any>(
  tree: TreeNode<T>[],
  predicate: (node: TreeNode<T>) => boolean,
  config: TreeConfig = {}
): TreeNode<T> | undefined {
  const cfg = { ...DEFAULT_CONFIG, ...config }
  const { childrenKey } = cfg

  for (const node of tree) {
    if (predicate(node)) {
      return node
    }

    const children = node[childrenKey]
    if (children && children.length > 0) {
      const found = findNode(children, predicate, config)
      if (found) {
        return found
      }
    }
  }

  return undefined
}

/**
 * 查找所有匹配的节点
 *
 * @param tree 树形数据
 * @param predicate 查找条件函数
 * @param config 配置项
 * @returns 所有匹配的节点
 */
export function findAllNodes<T = any>(
  tree: TreeNode<T>[],
  predicate: (node: TreeNode<T>) => boolean,
  config: TreeConfig = {}
): TreeNode<T>[] {
  const cfg = { ...DEFAULT_CONFIG, ...config }
  const { childrenKey } = cfg
  const result: TreeNode<T>[] = []

  function traverse(nodes: TreeNode<T>[]) {
    nodes.forEach(node => {
      if (predicate(node)) {
        result.push(node)
      }

      const children = node[childrenKey]
      if (children && children.length > 0) {
        traverse(children)
      }
    })
  }

  traverse(tree)
  return result
}

/**
 * 查找节点路径
 *
 * @param tree 树形数据
 * @param predicate 查找条件函数
 * @param config 配置项
 * @returns 从根节点到目标节点的路径数组
 * @example
 * const path = findNodePath(tree, node => node.id === 3)
 * // [{ id: 1, ... }, { id: 2, ... }, { id: 3, ... }]
 */
export function findNodePath<T = any>(
  tree: TreeNode<T>[],
  predicate: (node: TreeNode<T>) => boolean,
  config: TreeConfig = {}
): TreeNode<T>[] {
  const cfg = { ...DEFAULT_CONFIG, ...config }
  const { childrenKey } = cfg

  function findPath(nodes: TreeNode<T>[], path: TreeNode<T>[] = []): TreeNode<T>[] | null {
    for (const node of nodes) {
      const currentPath = [...path, node]

      if (predicate(node)) {
        return currentPath
      }

      const children = node[childrenKey]
      if (children && children.length > 0) {
        const found = findPath(children, currentPath)
        if (found) {
          return found
        }
      }
    }

    return null
  }

  return findPath(tree) || []
}

/**
 * 遍历树形结构(深度优先)
 *
 * @param tree 树形数据
 * @param callback 回调函数
 * @param config 配置项
 * @example
 * traverseTree(tree, (node, level, parent) => {
 *   console.log(`Level ${level}:`, node.name)
 * })
 */
export function traverseTree<T = any>(
  tree: TreeNode<T>[],
  callback: (node: TreeNode<T>, level: number, parent: TreeNode<T> | null) => void,
  config: TreeConfig = {}
): void {
  const cfg = { ...DEFAULT_CONFIG, ...config }
  const { childrenKey } = cfg

  function traverse(nodes: TreeNode<T>[], level: number, parent: TreeNode<T> | null) {
    nodes.forEach(node => {
      callback(node, level, parent)

      const children = node[childrenKey]
      if (children && children.length > 0) {
        traverse(children, level + 1, node)
      }
    })
  }

  traverse(tree, 0, null)
}

/**
 * 过滤树节点(保留符合条件的节点及其父节点链)
 *
 * @param tree 树形数据
 * @param predicate 过滤条件函数
 * @param config 配置项
 * @returns 过滤后的树
 * @example
 * const filtered = filterTree(tree, node => node.visible === 1)
 */
export function filterTree<T = any>(
  tree: TreeNode<T>[],
  predicate: (node: TreeNode<T>) => boolean,
  config: TreeConfig = {}
): TreeNode<T>[] {
  const cfg = { ...DEFAULT_CONFIG, ...config }
  const { childrenKey } = cfg

  function filter(nodes: TreeNode<T>[]): TreeNode<T>[] {
    return nodes.reduce((acc: TreeNode<T>[], node) => {
      const children = node[childrenKey]
      const newNode = { ...node }

      // 递归过滤子节点
      if (children && children.length > 0) {
        const filteredChildren = filter(children)
        if (filteredChildren.length > 0) {
          newNode[childrenKey] = filteredChildren
        }
      }

      // 如果节点本身符合条件,或有符合条件的子节点,则保留
      if (predicate(node) || (newNode[childrenKey] && newNode[childrenKey].length > 0)) {
        acc.push(newNode)
      }

      return acc
    }, [])
  }

  return filter(tree)
}

/**
 * 树节点映射转换
 *
 * @param tree 树形数据
 * @param mapper 映射函数
 * @param config 配置项
 * @returns 转换后的树
 * @example
 * const mapped = mapTree(tree, node => ({
 *   ...node,
 *   label: node.name,
 *   value: node.id
 * }))
 */
export function mapTree<T = any, R = any>(
  tree: TreeNode<T>[],
  mapper: (node: TreeNode<T>) => R,
  config: TreeConfig = {}
): TreeNode<R>[] {
  const cfg = { ...DEFAULT_CONFIG, ...config }
  const { childrenKey } = cfg

  function map(nodes: TreeNode<T>[]): TreeNode<R>[] {
    return nodes.map(node => {
      const children = node[childrenKey]
      const newNode = mapper(node) as TreeNode<R>

      // 递归映射子节点
      if (children && children.length > 0) {
        newNode[childrenKey] = map(children)
      }

      return newNode
    })
  }

  return map(tree)
}

/**
 * 获取树的最大深度
 *
 * @param tree 树形数据
 * @param config 配置项
 * @returns 最大深度(根节点为1)
 */
export function getTreeDepth<T = any>(tree: TreeNode<T>[], config: TreeConfig = {}): number {
  const cfg = { ...DEFAULT_CONFIG, ...config }
  const { childrenKey } = cfg

  function getDepth(nodes: TreeNode<T>[]): number {
    if (!nodes || nodes.length === 0) {
      return 0
    }

    let maxDepth = 1
    nodes.forEach(node => {
      const children = node[childrenKey]
      if (children && children.length > 0) {
        const depth = 1 + getDepth(children)
        maxDepth = Math.max(maxDepth, depth)
      }
    })

    return maxDepth
  }

  return getDepth(tree)
}

/**
 * 获取树的所有叶子节点
 *
 * @param tree 树形数据
 * @param config 配置项
 * @returns 所有叶子节点
 */
export function getLeafNodes<T = any>(tree: TreeNode<T>[], config: TreeConfig = {}): TreeNode<T>[] {
  const cfg = { ...DEFAULT_CONFIG, ...config }
  const { childrenKey } = cfg
  const result: TreeNode<T>[] = []

  function traverse(nodes: TreeNode<T>[]) {
    nodes.forEach(node => {
      const children = node[childrenKey]
      if (!children || children.length === 0) {
        // 叶子节点
        result.push(node)
      } else {
        // 递归处理子节点
        traverse(children)
      }
    })
  }

  traverse(tree)
  return result
}

/**
 * 树形数据工具单元测试
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 测试tree.ts中的树形数据处理函数
 */

import { describe, it, expect } from 'vitest'
import {
  buildTree,
  flattenTree,
  findNode,
  traverseTree,
  filterTree,
  mapTree,
  getTreeDepth,
  getLeafNodes,
  getParentNodes
} from '@/utils/tree'

describe('树形数据工具测试', () => {
  // 测试数据
  const flatList = [
    { id: 1, pid: 0, name: '根节点1' },
    { id: 2, pid: 1, name: '子节点1-1' },
    { id: 3, pid: 1, name: '子节点1-2' },
    { id: 4, pid: 2, name: '子节点1-1-1' },
    { id: 5, pid: 0, name: '根节点2' },
    { id: 6, pid: 5, name: '子节点2-1' }
  ]

  const treeData = [
    {
      id: 1,
      name: '根节点1',
      children: [
        {
          id: 2,
          name: '子节点1-1',
          children: [
            { id: 4, name: '子节点1-1-1' }
          ]
        },
        { id: 3, name: '子节点1-2' }
      ]
    },
    {
      id: 5,
      name: '根节点2',
      children: [
        { id: 6, name: '子节点2-1' }
      ]
    }
  ]

  describe('buildTree - 构建树形结构', () => {
    it('应该从扁平数组构建树', () => {
      const tree = buildTree(flatList, 'id', 'pid')
      expect(tree).toHaveLength(2) // 两个根节点
      expect(tree[0].children).toHaveLength(2) // 根节点1有2个子节点
      expect(tree[0].children[0].children).toHaveLength(1) // 子节点1-1有1个子节点
    })

    it('应该正确设置子节点关系', () => {
      const tree = buildTree(flatList, 'id', 'pid')
      const root1 = tree.find(node => node.id === 1)
      expect(root1?.children?.[0]?.name).toBe('子节点1-1')
      expect(root1?.children?.[0]?.children?.[0]?.name).toBe('子节点1-1-1')
    })

    it('应该处理空数组', () => {
      const tree = buildTree([], 'id', 'pid')
      expect(tree).toEqual([])
    })
  })

  describe('flattenTree - 扁平化树形结构', () => {
    it('应该将树结构扁平化', () => {
      const flat = flattenTree(treeData, 'children')
      expect(flat).toHaveLength(6) // 总共6个节点
    })

    it('应该保持节点顺序', () => {
      const flat = flattenTree(treeData, 'children')
      expect(flat[0].id).toBe(1)
      expect(flat[1].id).toBe(2)
      expect(flat[2].id).toBe(4)
    })

    it('应该处理空数组', () => {
      const flat = flattenTree([], 'children')
      expect(flat).toEqual([])
    })
  })

  describe('findNode - 查找节点', () => {
    it('应该根据条件查找节点', () => {
      const node = findNode(treeData, (n: any) => n.id === 4)
      expect(node).toBeDefined()
      expect(node?.name).toBe('子节点1-1-1')
    })

    it('应该在根节点查找', () => {
      const node = findNode(treeData, (n: any) => n.id === 1)
      expect(node).toBeDefined()
      expect(node?.name).toBe('根节点1')
    })

    it('应该在深层节点查找', () => {
      const node = findNode(treeData, (n: any) => n.name === '子节点1-1-1')
      expect(node).toBeDefined()
      expect(node?.id).toBe(4)
    })

    it('应该返回null当找不到节点', () => {
      const node = findNode(treeData, (n: any) => n.id === 999)
      expect(node).toBeNull()
    })
  })

  describe('traverseTree - 遍历树', () => {
    it('应该遍历所有节点', () => {
      const ids: number[] = []
      traverseTree(treeData, (node: any) => {
        ids.push(node.id)
      })
      expect(ids).toHaveLength(6)
      expect(ids).toContain(1)
      expect(ids).toContain(4)
    })

    it('应该按深度优先遍历', () => {
      const ids: number[] = []
      traverseTree(treeData, (node: any) => {
        ids.push(node.id)
      })
      expect(ids[0]).toBe(1) // 根节点1
      expect(ids[1]).toBe(2) // 子节点1-1
      expect(ids[2]).toBe(4) // 子节点1-1-1
    })
  })

  describe('filterTree - 过滤树节点', () => {
    it('应该保留符合条件的节点', () => {
      const filtered = filterTree(treeData, (node: any) => node.id !== 3)
      const flat = flattenTree(filtered, 'children')
      expect(flat).toHaveLength(5) // 过滤掉id=3的节点
      expect(flat.find((n: any) => n.id === 3)).toBeUndefined()
    })

    it('应该保留父节点当子节点符合条件', () => {
      const filtered = filterTree(treeData, (node: any) => node.id === 4)
      expect(filtered).toHaveLength(1) // 保留根节点1
      expect(filtered[0].id).toBe(1)
    })

    it('应该处理空数组', () => {
      const filtered = filterTree([], () => true)
      expect(filtered).toEqual([])
    })
  })

  describe('mapTree - 映射树节点', () => {
    it('应该转换所有节点', () => {
      const mapped = mapTree(treeData, (node: any) => ({
        ...node,
        label: node.name,
        value: node.id
      }))

      const firstNode = mapped[0] as any
      expect(firstNode.label).toBe('根节点1')
      expect(firstNode.value).toBe(1)
    })

    it('应该保留树形结构', () => {
      const mapped = mapTree(treeData, (node: any) => ({
        ...node,
        newProp: 'test'
      }))

      expect(mapped[0].children).toHaveLength(2)
    })
  })

  describe('getTreeDepth - 获取树深度', () => {
    it('应该计算正确的树深度', () => {
      const depth = getTreeDepth(treeData)
      expect(depth).toBe(3) // 根节点1 -> 子节点1-1 -> 子节点1-1-1
    })

    it('应该处理单层树', () => {
      const singleLevel = [{ id: 1, name: 'root' }]
      const depth = getTreeDepth(singleLevel)
      expect(depth).toBe(1)
    })

    it('应该处理空数组', () => {
      const depth = getTreeDepth([])
      expect(depth).toBe(0)
    })
  })

  describe('getLeafNodes - 获取叶子节点', () => {
    it('应该获取所有叶子节点', () => {
      const leaves = getLeafNodes(treeData)
      expect(leaves).toHaveLength(3) // id=4, 3, 6
      expect(leaves.find((n: any) => n.id === 4)).toBeDefined()
      expect(leaves.find((n: any) => n.id === 3)).toBeDefined()
      expect(leaves.find((n: any) => n.id === 6)).toBeDefined()
    })

    it('应该排除有子节点的节点', () => {
      const leaves = getLeafNodes(treeData)
      expect(leaves.find((n: any) => n.id === 1)).toBeUndefined()
      expect(leaves.find((n: any) => n.id === 2)).toBeUndefined()
    })
  })

  describe('getParentNodes - 获取父节点路径', () => {
    it('应该获取节点的所有父节点', () => {
      const parents = getParentNodes(treeData, 4)
      expect(parents).toHaveLength(2) // id=1, id=2
      expect(parents[0].id).toBe(1)
      expect(parents[1].id).toBe(2)
    })

    it('应该返回空数组当节点是根节点', () => {
      const parents = getParentNodes(treeData, 1)
      expect(parents).toEqual([])
    })

    it('应该返回空数组当节点不存在', () => {
      const parents = getParentNodes(treeData, 999)
      expect(parents).toEqual([])
    })
  })
})

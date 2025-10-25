/**
 * 数据字典状态管理
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 管理数据字典缓存、转换、刷新等
 */

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { DictType, DictItem } from '../types'
import { getDictItems } from '../api/modules/dict'

/**
 * 字典项映射表
 */
interface DictItemMap {
  [dictCode: string]: DictItem[]
}

/**
 * 字典标签映射表(用于快速查找)
 */
interface DictLabelMap {
  [dictCode: string]: {
    [dictValue: string]: string
  }
}

export const useDictStore = defineStore('dict', () => {
  // ========== State ==========
  /**
   * 字典项缓存(按字典编码分组)
   */
  const dictItems = ref<DictItemMap>({})

  /**
   * 字典标签缓存(用于快速value→label转换)
   */
  const dictLabels = ref<DictLabelMap>({})

  /**
   * 加载中的字典编码列表
   */
  const loading = ref<Set<string>>(new Set())

  /**
   * 缓存时间戳(用于判断是否过期)
   */
  const cacheTimestamps = ref<{ [dictCode: string]: number }>({})

  /**
   * 缓存有效期(默认30分钟)
   */
  const CACHE_DURATION = 30 * 60 * 1000

  // ========== Getters ==========
  /**
   * 检查字典是否已缓存
   *
   * @param dictCode 字典编码
   * @returns 是否已缓存
   */
  const isCached = computed(() => {
    return (dictCode: string) => {
      return !!dictItems.value[dictCode] && dictItems.value[dictCode].length > 0
    }
  })

  /**
   * 检查字典缓存是否过期
   *
   * @param dictCode 字典编码
   * @returns 是否过期
   */
  const isExpired = computed(() => {
    return (dictCode: string) => {
      const timestamp = cacheTimestamps.value[dictCode]
      if (!timestamp) return true
      return Date.now() - timestamp > CACHE_DURATION
    }
  })

  /**
   * 检查字典是否正在加载
   *
   * @param dictCode 字典编码
   * @returns 是否加载中
   */
  const isLoading = computed(() => {
    return (dictCode: string) => {
      return loading.value.has(dictCode)
    }
  })

  // ========== Actions ==========
  /**
   * 加载字典项
   *
   * @param dictCode 字典编码
   * @param force 是否强制刷新(忽略缓存)
   * @returns 字典项列表
   */
  async function loadDictItems(dictCode: string, force = false): Promise<DictItem[]> {
    // 检查缓存
    if (!force && isCached.value(dictCode) && !isExpired.value(dictCode)) {
      return dictItems.value[dictCode]
    }

    // 正在加载中,等待
    if (isLoading.value(dictCode)) {
      return new Promise((resolve) => {
        const timer = setInterval(() => {
          if (!isLoading.value(dictCode)) {
            clearInterval(timer)
            resolve(dictItems.value[dictCode] || [])
          }
        }, 100)
      })
    }

    try {
      loading.value.add(dictCode)

      // 调用API获取字典项
      const items = await getDictItems(dictCode)

      // 保存到缓存
      dictItems.value[dictCode] = items

      // 构建标签映射表
      buildLabelMap(dictCode, items)

      // 更新时间戳
      cacheTimestamps.value[dictCode] = Date.now()

      return items
    } catch (error) {
      console.error(`加载字典${dictCode}失败:`, error)
      return []
    } finally {
      loading.value.delete(dictCode)
    }
  }

  /**
   * 批量加载字典
   *
   * @param dictCodes 字典编码数组
   * @param force 是否强制刷新
   * @returns 所有字典项
   */
  async function loadMultipleDicts(
    dictCodes: string[],
    force = false
  ): Promise<{ [dictCode: string]: DictItem[] }> {
    const promises = dictCodes.map(code => loadDictItems(code, force))
    const results = await Promise.all(promises)

    const dictMap: { [dictCode: string]: DictItem[] } = {}
    dictCodes.forEach((code, index) => {
      dictMap[code] = results[index]
    })

    return dictMap
  }

  /**
   * 构建标签映射表
   *
   * @param dictCode 字典编码
   * @param items 字典项列表
   */
  function buildLabelMap(dictCode: string, items: DictItem[]) {
    const labelMap: { [dictValue: string]: string } = {}
    items.forEach(item => {
      labelMap[item.dictValue] = item.dictLabel
    })
    dictLabels.value[dictCode] = labelMap
  }

  /**
   * 获取字典标签
   *
   * @param dictCode 字典编码
   * @param dictValue 字典值
   * @param defaultLabel 默认标签(找不到时返回)
   * @returns 字典标签
   */
  function getLabel(dictCode: string, dictValue: string | number, defaultLabel = ''): string {
    const labelMap = dictLabels.value[dictCode]
    if (!labelMap) {
      return defaultLabel
    }
    return labelMap[String(dictValue)] || defaultLabel
  }

  /**
   * 批量获取字典标签
   *
   * @param dictCode 字典编码
   * @param dictValues 字典值数组
   * @param separator 分隔符
   * @returns 字典标签字符串
   */
  function getLabels(
    dictCode: string,
    dictValues: (string | number)[],
    separator = ','
  ): string {
    const labels = dictValues.map(value => getLabel(dictCode, value))
    return labels.filter(label => label).join(separator)
  }

  /**
   * 根据标签查找字典值
   *
   * @param dictCode 字典编码
   * @param dictLabel 字典标签
   * @returns 字典值(找不到返回undefined)
   */
  function getValue(dictCode: string, dictLabel: string): string | undefined {
    const items = dictItems.value[dictCode]
    if (!items) return undefined

    const item = items.find(item => item.dictLabel === dictLabel)
    return item?.dictValue
  }

  /**
   * 获取字典项列表
   *
   * @param dictCode 字典编码
   * @returns 字典项列表
   */
  function getItems(dictCode: string): DictItem[] {
    return dictItems.value[dictCode] || []
  }

  /**
   * 获取启用的字典项列表
   *
   * @param dictCode 字典编码
   * @returns 启用的字典项列表
   */
  function getEnabledItems(dictCode: string): DictItem[] {
    const items = dictItems.value[dictCode]
    if (!items) return []
    return items.filter(item => item.status === 1)
  }

  /**
   * 刷新字典缓存
   *
   * @param dictCode 字典编码(不传则刷新所有)
   */
  async function refresh(dictCode?: string): Promise<void> {
    if (dictCode) {
      // 刷新单个字典
      await loadDictItems(dictCode, true)
    } else {
      // 刷新所有已缓存的字典
      const dictCodes = Object.keys(dictItems.value)
      await Promise.all(dictCodes.map(code => loadDictItems(code, true)))
    }
  }

  /**
   * 清空所有缓存
   */
  function clear() {
    dictItems.value = {}
    dictLabels.value = {}
    cacheTimestamps.value = {}
    loading.value.clear()
  }

  /**
   * 清空指定字典缓存
   *
   * @param dictCode 字典编码
   */
  function clearDict(dictCode: string) {
    delete dictItems.value[dictCode]
    delete dictLabels.value[dictCode]
    delete cacheTimestamps.value[dictCode]
    loading.value.delete(dictCode)
  }

  /**
   * 预加载常用字典
   *
   * @param dictCodes 字典编码数组
   */
  async function preload(dictCodes: string[]): Promise<void> {
    await loadMultipleDicts(dictCodes)
  }

  // ========== Return ==========
  return {
    // State
    dictItems,
    dictLabels,
    loading,

    // Getters
    isCached,
    isExpired,
    isLoading,

    // Actions
    loadDictItems,
    loadMultipleDicts,
    getLabel,
    getLabels,
    getValue,
    getItems,
    getEnabledItems,
    refresh,
    clear,
    clearDict,
    preload
  }
})

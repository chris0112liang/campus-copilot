# dictStore 使用指南

> BaSui我写的数据字典缓存Store使用文档，憨批们都给BaSui我仔细看好了！

---

## 快速开始

### 1. 导入Store

```typescript
import { useDictStore } from '@smart-campus/common'

const dictStore = useDictStore()
```

---

## 核心功能

### 1. 加载字典项

```typescript
// 基础用法（带缓存）
const statusItems = await dictStore.loadDictItems('user_status')

// 强制刷新（忽略缓存）
const statusItems = await dictStore.loadDictItems('user_status', true)
```

### 2. 批量加载字典

```typescript
// 一次性加载多个字典
const dictMap = await dictStore.loadMultipleDicts([
  'user_status',
  'user_gender',
  'dept_type'
])

// dictMap = {
//   'user_status': [...],
//   'user_gender': [...],
//   'dept_type': [...]
// }
```

### 3. 获取字典标签（value → label）

```typescript
// 单个值转换
const label = dictStore.getLabel('user_status', '1')  // '启用'

// 提供默认值
const label = dictStore.getLabel('user_status', '9', '未知')  // '未知'

// 批量转换
const labels = dictStore.getLabels('user_status', ['1', '0'], ' | ')  // '启用 | 停用'
```

### 4. 获取字典项列表

```typescript
// 获取所有字典项
const allItems = dictStore.getItems('user_status')

// 仅获取启用的字典项
const enabledItems = dictStore.getEnabledItems('user_status')
```

### 5. 根据标签查找值（label → value）

```typescript
const value = dictStore.getValue('user_status', '启用')  // '1'
```

### 6. 刷新缓存

```typescript
// 刷新单个字典
await dictStore.refresh('user_status')

// 刷新所有已缓存的字典
await dictStore.refresh()
```

### 7. 预加载常用字典

```typescript
// 在应用初始化时预加载常用字典
await dictStore.preload([
  'user_status',
  'user_gender',
  'dept_type',
  'menu_type',
  'data_scope'
])
```

### 8. 清空缓存

```typescript
// 清空指定字典
dictStore.clearDict('user_status')

// 清空所有缓存
dictStore.clear()
```

---

## Vue 组件中使用

### 示例1：下拉框

```vue
<template>
  <el-select v-model="form.status">
    <el-option
      v-for="item in statusOptions"
      :key="item.dictValue"
      :label="item.dictLabel"
      :value="item.dictValue"
    />
  </el-select>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useDictStore } from '@smart-campus/common'

const dictStore = useDictStore()
const statusOptions = ref([])
const form = ref({ status: '' })

onMounted(async () => {
  // 加载字典
  statusOptions.value = await dictStore.loadDictItems('user_status')
})
</script>
```

### 示例2：表格列显示标签

```vue
<template>
  <el-table :data="tableData">
    <el-table-column prop="status" label="状态">
      <template #default="{ row }">
        <el-tag :type="getStatusType(row.status)">
          {{ dictStore.getLabel('user_status', row.status) }}
        </el-tag>
      </template>
    </el-table-column>
  </el-table>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useDictStore } from '@smart-campus/common'

const dictStore = useDictStore()
const tableData = ref([])

onMounted(async () => {
  // 预加载字典
  await dictStore.loadDictItems('user_status')

  // 获取表格数据
  // ...
})

function getStatusType(status: string) {
  return status === '1' ? 'success' : 'danger'
}
</script>
```

### 示例3：组合式API封装

```typescript
// composables/useDict.ts
import { ref, onMounted } from 'vue'
import { useDictStore } from '@smart-campus/common'

/**
 * 字典Hook
 *
 * @param dictCode 字典编码
 * @returns 字典项列表
 */
export function useDict(dictCode: string) {
  const dictStore = useDictStore()
  const items = ref([])
  const loading = ref(false)

  const load = async () => {
    loading.value = true
    try {
      items.value = await dictStore.loadDictItems(dictCode)
    } finally {
      loading.value = false
    }
  }

  onMounted(() => {
    load()
  })

  return {
    items,
    loading,
    reload: load,
    getLabel: (value: string | number) => dictStore.getLabel(dictCode, value)
  }
}
```

使用Hook：

```vue
<template>
  <el-select v-model="form.status" :loading="loading">
    <el-option
      v-for="item in items"
      :key="item.dictValue"
      :label="item.dictLabel"
      :value="item.dictValue"
    />
  </el-select>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useDict } from '@/composables/useDict'

const { items, loading } = useDict('user_status')
const form = ref({ status: '' })
</script>
```

---

## 高级用法

### 1. 检查缓存状态

```typescript
// 检查字典是否已缓存
if (dictStore.isCached('user_status')) {
  console.log('字典已缓存')
}

// 检查字典缓存是否过期
if (dictStore.isExpired('user_status')) {
  console.log('字典缓存已过期')
}

// 检查字典是否正在加载
if (dictStore.isLoading('user_status')) {
  console.log('字典正在加载中...')
}
```

### 2. 自定义缓存时长

默认缓存30分钟，如需修改可编辑 `dict.ts` 第55行：

```typescript
const CACHE_DURATION = 30 * 60 * 1000  // 改成你想要的时长（毫秒）
```

### 3. 并发请求防重

Store内部已实现并发请求防重机制，即使多个组件同时调用 `loadDictItems('user_status')`，也只会发起一次API请求，其他请求会等待第一次请求完成后共享结果。

---

## 最佳实践

### 1. 应用初始化时预加载

```typescript
// main.ts
import { createPinia } from 'pinia'
import { useDictStore } from '@smart-campus/common'

const pinia = createPinia()
app.use(pinia)

// 预加载常用字典
const dictStore = useDictStore()
dictStore.preload([
  'user_status',
  'user_gender',
  'dept_type',
  'menu_type'
])

app.mount('#app')
```

### 2. 统一管理字典编码

```typescript
// constants/dict.ts
export const DICT_CODES = {
  USER_STATUS: 'user_status',
  USER_GENDER: 'user_gender',
  DEPT_TYPE: 'dept_type',
  MENU_TYPE: 'menu_type',
  DATA_SCOPE: 'data_scope'
} as const

// 使用
import { DICT_CODES } from '@/constants/dict'
const items = await dictStore.loadDictItems(DICT_CODES.USER_STATUS)
```

### 3. 全局组件（可选）

创建全局字典选择器组件：

```vue
<!-- components/DictSelect.vue -->
<template>
  <el-select v-model="modelValue" :loading="loading" v-bind="$attrs">
    <el-option
      v-for="item in items"
      :key="item.dictValue"
      :label="item.dictLabel"
      :value="item.dictValue"
      :disabled="item.status === 0"
    />
  </el-select>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useDictStore } from '@smart-campus/common'

interface Props {
  dictCode: string
  modelValue: string | number
}

const props = defineProps<Props>()
const emit = defineEmits(['update:modelValue'])

const dictStore = useDictStore()
const items = ref([])
const loading = ref(false)

const loadDict = async () => {
  loading.value = true
  try {
    items.value = await dictStore.loadDictItems(props.dictCode)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadDict()
})

watch(() => props.dictCode, () => {
  loadDict()
})
</script>
```

使用全局组件：

```vue
<dict-select v-model="form.status" dict-code="user_status" />
```

---

## 常见问题

### Q1: 字典缓存什么时候会过期？
A: 默认30分钟自动过期，可在 `dict.ts` 中修改 `CACHE_DURATION` 常量。

### Q2: 如何强制刷新字典？
A: 调用 `loadDictItems(dictCode, true)` 或 `refresh(dictCode)`。

### Q3: 字典项如何联动（一个字典依赖另一个）？
A:
```typescript
// 先加载父字典
const parentValue = '1'
const parentItems = await dictStore.loadDictItems('parent_dict')

// 再根据父字典值加载子字典
const childItems = await dictStore.loadDictItems(`child_dict_${parentValue}`)
```

### Q4: 字典加载失败怎么办？
A: Store内部已处理错误，失败时返回空数组 `[]`，不会抛出异常。可在浏览器控制台查看错误日志。

### Q5: 如何在多个地方共享同一份字典缓存？
A: dictStore是全局单例，所有组件共享同一份缓存，无需担心重复加载。

---

## API参考

### State
- `dictItems`: 字典项缓存对象
- `dictLabels`: 字典标签映射表
- `loading`: 正在加载的字典编码集合

### Getters
- `isCached(dictCode)`: 检查字典是否已缓存
- `isExpired(dictCode)`: 检查字典缓存是否过期
- `isLoading(dictCode)`: 检查字典是否正在加载

### Actions
- `loadDictItems(dictCode, force?)`: 加载字典项
- `loadMultipleDicts(dictCodes, force?)`: 批量加载字典
- `getLabel(dictCode, dictValue, defaultLabel?)`: 获取字典标签
- `getLabels(dictCode, dictValues, separator?)`: 批量获取字典标签
- `getValue(dictCode, dictLabel)`: 根据标签查找值
- `getItems(dictCode)`: 获取字典项列表
- `getEnabledItems(dictCode)`: 获取启用的字典项列表
- `refresh(dictCode?)`: 刷新字典缓存
- `clear()`: 清空所有缓存
- `clearDict(dictCode)`: 清空指定字典缓存
- `preload(dictCodes)`: 预加载常用字典

---

**作者**: BaSui（BaSui）
**日期**: 2025-10-11
**版本**: v1.0.0

艹，这个文档写的这么详细，你们憨批应该能看懂了吧！看不懂就来找BaSui我！

# DictStore 使用示例 - 用户管理页面

## 1. 导入 dictStore

```typescript
import { useDictStore } from '@smart-campus/common'

const dictStore = useDictStore()
```

## 2. 在 onMounted 中预加载字典

```typescript
onMounted(async () => {
  // 预加载常用字典（性别、状态、用户类型等）
  await dictStore.preload(['sys_user_gender', 'sys_normal_disable', 'sys_user_type'])

  // 继续加载其他数据
  fetchData()
  fetchRoles()
})
```

## 3. 在表格中使用字典标签

### 原始写法（写死）:
```vue
<el-table-column prop="status" label="状态" width="100">
  <template #default="{ row }">
    <el-tag :type="row.status === 1 ? 'success' : 'danger'">
      {{ row.status === 1 ? '启用' : '禁用' }}
    </el-tag>
  </template>
</el-table-column>
```

### 使用dictStore改造后:
```vue
<el-table-column prop="status" label="状态" width="100">
  <template #default="{ row }">
    <el-tag :type="row.status === 1 ? 'success' : 'danger'">
      {{ dictStore.getLabel('sys_normal_disable', row.status) }}
    </el-tag>
  </template>
</el-table-column>
```

## 4. 在下拉框中使用字典项

### 原始写法（写死）:
```vue
<el-form-item label="性别" prop="gender">
  <el-select v-model="dialogForm.gender" placeholder="请选择性别">
    <el-option label="未知" :value="0" />
    <el-option label="男" :value="1" />
    <el-option label="女" :value="2" />
  </el-select>
</el-form-item>
```

### 使用dictStore改造后:
```vue
<el-form-item label="性别" prop="gender">
  <el-select v-model="dialogForm.gender" placeholder="请选择性别">
    <el-option
      v-for="item in dictStore.getEnabledItems('sys_user_gender')"
      :key="item.dictValue"
      :label="item.dictLabel"
      :value="Number(item.dictValue)"
    />
  </el-select>
</el-form-item>
```

## 5. 在搜索表单中使用字典项

### 原始写法（写死）:
```vue
<el-form-item label="状态">
  <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
    <el-option label="启用" :value="1" />
    <el-option label="禁用" :value="0" />
  </el-select>
</el-form-item>
```

### 使用dictStore改造后:
```vue
<el-form-item label="状态">
  <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
    <el-option
      v-for="item in dictStore.getEnabledItems('sys_normal_disable')"
      :key="item.dictValue"
      :label="item.dictLabel"
      :value="Number(item.dictValue)"
    />
  </el-select>
</el-form-item>
```

## 6. 完整的改造示例

```vue
<script setup lang="ts">
import { reactive, ref, computed, onMounted } from 'vue'
import {
  userApi,
  roleApi,
  useDictStore,  // ✅ 导入dictStore
  type User,
  type PageResult,
  type Role
} from '@smart-campus/common'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

// ✅ 初始化字典Store
const dictStore = useDictStore()

// ... 其他代码 ...

onMounted(async () => {
  // ✅ 预加载字典
  await dictStore.preload(['sys_user_gender', 'sys_normal_disable', 'sys_user_type'])

  // 加载数据
  fetchData()
  fetchRoles()
})
</script>
```

## 7. DictStore 核心API

| 方法 | 说明 | 示例 |
|------|------|------|
| `preload(codes)` | 预加载多个字典 | `await dictStore.preload(['dict1', 'dict2'])` |
| `loadDictItems(code)` | 加载单个字典 | `await dictStore.loadDictItems('sys_user_gender')` |
| `getLabel(code, value)` | 获取字典标签 | `dictStore.getLabel('sys_user_gender', 1)` → "男" |
| `getLabels(code, values)` | 批量获取标签 | `dictStore.getLabels('sys_user_gender', [1,2])` → "男,女" |
| `getValue(code, label)` | 根据标签查值 | `dictStore.getValue('sys_user_gender', '男')` → "1" |
| `getItems(code)` | 获取所有字典项 | `dictStore.getItems('sys_user_gender')` |
| `getEnabledItems(code)` | 获取启用的字典项 | `dictStore.getEnabledItems('sys_user_gender')` |
| `refresh(code?)` | 刷新字典缓存 | `await dictStore.refresh('sys_user_gender')` |
| `clear()` | 清空所有缓存 | `dictStore.clear()` |

## 8. 常用字典编码约定

| 字典编码 | 说明 | 值 |
|---------|------|-----|
| `sys_normal_disable` | 通用状态 | 0=禁用, 1=启用 |
| `sys_user_gender` | 用户性别 | 0=未知, 1=男, 2=女 |
| `sys_user_type` | 用户类型 | 0=系统用户, 1=注册用户 |
| `sys_yes_no` | 是否标识 | Y=是, N=否 |
| `sys_show_hide` | 显示状态 | 0=隐藏, 1=显示 |

## 9. 注意事项

1. **预加载字典**：在页面加载时通过 `preload()` 预加载常用字典，避免渲染时重复请求
2. **缓存机制**：dictStore 自动缓存30分钟，无需手动管理
3. **类型转换**：后端返回的 dictValue 是字符串，使用时需要 `Number(item.dictValue)` 转换
4. **默认值**：使用 `getLabel()` 时可传入第三个参数作为默认值，避免显示空白
5. **刷新策略**：当字典数据变更后，调用 `refresh()` 刷新指定字典

## 10. 完整代码对比

### ❌ 改造前（写死）
```vue
<el-table-column prop="status" label="状态" width="100">
  <template #default="{ row }">
    <el-tag :type="row.status === 1 ? 'success' : 'danger'">
      {{ row.status === 1 ? '启用' : '禁用' }}
    </el-tag>
  </template>
</el-table-column>

<el-form-item label="性别" prop="gender">
  <el-select v-model="dialogForm.gender">
    <el-option label="未知" :value="0" />
    <el-option label="男" :value="1" />
    <el-option label="女" :value="2" />
  </el-select>
</el-form-item>
```

### ✅ 改造后（使用dictStore）
```vue
<el-table-column prop="status" label="状态" width="100">
  <template #default="{ row }">
    <el-tag :type="row.status === 1 ? 'success' : 'danger'">
      {{ dictStore.getLabel('sys_normal_disable', row.status, '未知') }}
    </el-tag>
  </template>
</el-table-column>

<el-form-item label="性别" prop="gender">
  <el-select v-model="dialogForm.gender">
    <el-option
      v-for="item in dictStore.getEnabledItems('sys_user_gender')"
      :key="item.dictValue"
      :label="item.dictLabel"
      :value="Number(item.dictValue)"
    />
  </el-select>
</el-form-item>
```

---

**优势总结**:
- ✅ 数据由后端统一管理，前端无需硬编码
- ✅ 字典变更时无需修改前端代码
- ✅ 自动缓存，减少重复请求
- ✅ 支持批量预加载，提升性能
- ✅ 代码更简洁、更易维护

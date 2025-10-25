# v-permission 权限指令使用指南

> BaSui我写的权限控制指令使用文档，憨批们都给BaSui我仔细看好了！

---

## 快速开始

### 1. 自动注册（已完成）

权限指令已在`main.ts`中全局注册：

```typescript
import { setupDirectives } from '@smart-campus/common'

setupDirectives(app)
```

注册后会自动添加以下全局指令：
- `v-permission` - 权限控制指令
- `v-permission-disabled` - 禁用控制指令

---

## 核心功能

### 1. v-permission（移除元素）

没有权限时，元素会从DOM中移除。

#### 用法1：单个权限

```vue
<template>
  <!-- 只有拥有 'system:user:create' 权限的用户才能看到此按钮 -->
  <el-button v-permission="'system:user:create'">新增用户</el-button>
</template>
```

#### 用法2：多个权限（或关系）

```vue
<template>
  <!-- 拥有任意一个权限即可看到此按钮 -->
  <el-button v-permission="['system:user:create', 'system:user:update']">
    编辑用户
  </el-button>
</template>
```

#### 用法3：多个权限（且关系）

```vue
<template>
  <!-- 必须同时拥有所有权限才能看到此按钮 -->
  <el-button v-permission="{ permission: ['system:user:create', 'system:user:update'], mode: 'every' }">
    批量操作
  </el-button>
</template>
```

#### 用法4：动态权限

```vue
<template>
  <el-button v-permission="dynamicPermission">动态按钮</el-button>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const dynamicPermission = ref('system:user:delete')

// 动态修改权限
setTimeout(() => {
  dynamicPermission.value = 'system:user:create'
}, 3000)
</script>
```

---

### 2. v-permission-disabled（禁用元素）

没有权限时，元素会被禁用，但仍然可见（保留UI结构）。

#### 基础用法

```vue
<template>
  <!-- 没有删除权限时，按钮会被禁用 -->
  <el-button v-permission-disabled="'system:user:delete'">删除用户</el-button>

  <!-- 多个权限（或关系） -->
  <el-button v-permission-disabled="['system:user:delete', 'system:user:update']">
    批量删除
  </el-button>
</template>
```

#### 禁用效果

- 元素添加 `disabled` 属性
- 元素添加 `is-disabled` 类名
- 按钮样式：`cursor: not-allowed`, `opacity: 0.6`
- 点击事件被拦截（阻止冒泡）

---

## 编程式权限检查

除了指令，还可以在JS/TS代码中检查权限。

### 1. 单个权限检查

```typescript
import { checkPermission } from '@smart-campus/common'

if (checkPermission('system:user:create')) {
  // 有权限，执行操作
  console.log('有权限创建用户')
} else {
  // 没有权限
  console.log('没有权限创建用户')
}
```

### 2. 批量权限检查（或关系）

```typescript
import { checkPermissions } from '@smart-campus/common'

// 拥有任意一个权限即可
if (checkPermissions(['system:user:create', 'system:user:update'])) {
  console.log('有权限编辑用户')
}
```

### 3. 批量权限检查（且关系）

```typescript
import { checkAllPermissions } from '@smart-campus/common'

// 必须同时拥有所有权限
if (checkAllPermissions(['system:user:create', 'system:user:update'])) {
  console.log('有权限批量操作')
}
```

---

## 实战示例

### 示例1：表格操作列

```vue
<template>
  <el-table :data="tableData">
    <el-table-column label="操作" width="250">
      <template #default="{ row }">
        <!-- 编辑按钮：需要编辑权限 -->
        <el-button
          link
          type="primary"
          v-permission="'system:user:update'"
          @click="handleEdit(row)"
        >
          编辑
        </el-button>

        <!-- 删除按钮：需要删除权限 -->
        <el-button
          link
          type="danger"
          v-permission="'system:user:delete'"
          @click="handleDelete(row)"
        >
          删除
        </el-button>

        <!-- 重置密码：需要重置密码权限 -->
        <el-button
          link
          v-permission="'system:user:reset-password'"
          @click="handleResetPassword(row)"
        >
          重置密码
        </el-button>
      </template>
    </el-table-column>
  </el-table>
</template>

<script setup lang="ts">
const handleEdit = (row: any) => {
  console.log('编辑用户', row)
}

const handleDelete = (row: any) => {
  console.log('删除用户', row)
}

const handleResetPassword = (row: any) => {
  console.log('重置密码', row)
}
</script>
```

### 示例2：批量操作工具栏

```vue
<template>
  <div class="toolbar">
    <!-- 新增按钮：需要创建权限 -->
    <el-button
      type="primary"
      v-permission="'system:user:create'"
      @click="handleAdd"
    >
      <el-icon><Plus /></el-icon>
      新增
    </el-button>

    <!-- 批量删除：需要删除权限 + 至少选中一条数据 -->
    <el-button
      type="danger"
      v-permission="'system:user:delete'"
      :disabled="selectedRows.length === 0"
      @click="handleBatchDelete"
    >
      <el-icon><Delete /></el-icon>
      批量删除
    </el-button>

    <!-- 导出：需要导出权限 -->
    <el-button
      v-permission="'system:user:export'"
      @click="handleExport"
    >
      <el-icon><Download /></el-icon>
      导出
    </el-button>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Plus, Delete, Download } from '@element-plus/icons-vue'

const selectedRows = ref([])

const handleAdd = () => {
  console.log('新增用户')
}

const handleBatchDelete = () => {
  console.log('批量删除', selectedRows.value)
}

const handleExport = () => {
  console.log('导出用户列表')
}
</script>
```

### 示例3：表单提交按钮

```vue
<template>
  <el-form :model="form" ref="formRef">
    <el-form-item label="用户名">
      <el-input v-model="form.username" />
    </el-form-item>
    <el-form-item label="邮箱">
      <el-input v-model="form.email" />
    </el-form-item>

    <!-- 保存按钮：需要创建或编辑权限 -->
    <el-form-item>
      <el-button
        type="primary"
        v-permission="['system:user:create', 'system:user:update']"
        @click="handleSubmit"
      >
        保存
      </el-button>
      <el-button @click="handleCancel">取消</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const form = ref({
  username: '',
  email: ''
})

const handleSubmit = () => {
  console.log('提交表单', form.value)
}

const handleCancel = () => {
  console.log('取消')
}
</script>
```

### 示例4：条件渲染（编程式检查）

```vue
<template>
  <div>
    <!-- 管理员可见的功能 -->
    <div v-if="canManageUsers">
      <h3>用户管理</h3>
      <el-button @click="handleManage">管理用户</el-button>
    </div>

    <!-- 普通用户可见的功能 -->
    <div v-else>
      <h3>个人中心</h3>
      <el-button @click="handleProfile">查看资料</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { checkPermission } from '@smart-campus/common'

const canManageUsers = computed(() => {
  return checkPermission('system:user:manage')
})

const handleManage = () => {
  console.log('管理用户')
}

const handleProfile = () => {
  console.log('查看资料')
}
</script>
```

### 示例5：复杂权限控制

```vue
<template>
  <div>
    <!-- 方案1：指令控制（推荐） -->
    <el-button v-permission="submitPermission">提交</el-button>

    <!-- 方案2：条件渲染 -->
    <el-button v-if="canSubmit" @click="handleSubmit">提交</el-button>

    <!-- 方案3：禁用控制 -->
    <el-button :disabled="!canSubmit" @click="handleSubmit">提交</el-button>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { checkAllPermissions } from '@smart-campus/common'

const submitPermission = ref({
  permission: ['system:user:create', 'system:user:update'],
  mode: 'every' as const
})

const canSubmit = computed(() => {
  return checkAllPermissions(['system:user:create', 'system:user:update'])
})

const handleSubmit = () => {
  if (!canSubmit.value) {
    console.warn('没有提交权限')
    return
  }
  console.log('提交数据')
}
</script>
```

---

## 权限标识规范

后端权限标识采用**三段式**格式：`模块:资源:操作`

### 常见权限标识

**系统管理**:
- `system:user:create` - 创建用户
- `system:user:update` - 更新用户
- `system:user:delete` - 删除用户
- `system:user:view` - 查看用户
- `system:user:export` - 导出用户
- `system:role:assign` - 分配角色
- `system:menu:manage` - 菜单管理

**教务管理**:
- `edu:course:create` - 创建课程
- `edu:course:update` - 更新课程
- `edu:enrollment:approve` - 审批选课
- `edu:score:import` - 导入成绩
- `edu:exam:arrange` - 安排考试

**宿舍管理**:
- `dorm:building:create` - 创建楼栋
- `dorm:room:assign` - 分配房间
- `dorm:repair:handle` - 处理报修

**学费管理**:
- `finance:tuition:create` - 创建学费标准
- `finance:fee:generate` - 生成账单
- `finance:payment:verify` - 核对缴费

**超级管理员**:
- `*:*:*` - 拥有所有权限

---

## 最佳实践

### 1. 优先使用指令

```vue
<!-- ✅ 推荐：使用指令 -->
<el-button v-permission="'system:user:create'">新增</el-button>

<!-- ❌ 不推荐：手动条件渲染 -->
<el-button v-if="userStore.permissions.includes('system:user:create')">新增</el-button>
```

### 2. 选择合适的指令

```vue
<!-- 场景1：完全隐藏功能 -->
<el-button v-permission="'system:user:delete'">删除</el-button>

<!-- 场景2：保留UI结构但禁用 -->
<el-button v-permission-disabled="'system:user:delete'">删除</el-button>
```

### 3. 统一管理权限常量

```typescript
// constants/permissions.ts
export const PERMISSIONS = {
  SYSTEM: {
    USER_CREATE: 'system:user:create',
    USER_UPDATE: 'system:user:update',
    USER_DELETE: 'system:user:delete',
    USER_VIEW: 'system:user:view',
    USER_EXPORT: 'system:user:export'
  },
  EDU: {
    COURSE_CREATE: 'edu:course:create',
    COURSE_UPDATE: 'edu:course:update',
    SCORE_IMPORT: 'edu:score:import'
  }
} as const

// 使用
import { PERMISSIONS } from '@/constants/permissions'

<el-button v-permission="PERMISSIONS.SYSTEM.USER_CREATE">新增</el-button>
```

### 4. 复杂权限逻辑抽取

```typescript
// composables/useUserPermission.ts
import { computed } from 'vue'
import { checkPermission, checkAllPermissions } from '@smart-campus/common'

export function useUserPermission() {
  const canCreateUser = computed(() => checkPermission('system:user:create'))
  const canEditUser = computed(() => checkPermission('system:user:update'))
  const canDeleteUser = computed(() => checkPermission('system:user:delete'))
  const canManageUser = computed(() => checkAllPermissions([
    'system:user:create',
    'system:user:update',
    'system:user:delete'
  ]))

  return {
    canCreateUser,
    canEditUser,
    canDeleteUser,
    canManageUser
  }
}

// 使用
<script setup lang="ts">
import { useUserPermission } from '@/composables/useUserPermission'

const { canCreateUser, canEditUser, canDeleteUser } = useUserPermission()
</script>

<template>
  <el-button :disabled="!canCreateUser" @click="handleAdd">新增</el-button>
  <el-button :disabled="!canEditUser" @click="handleEdit">编辑</el-button>
  <el-button :disabled="!canDeleteUser" @click="handleDelete">删除</el-button>
</template>
```

---

## 常见问题

### Q1: 指令不生效怎么办？
A: 检查以下几点：
1. 确认 `setupDirectives(app)` 已在 `main.ts` 中调用
2. 确认用户已登录且有 `permissions` 数组
3. 权限标识是否正确（大小写敏感）
4. 浏览器控制台是否有警告信息

### Q2: 如何调试权限问题？
A:
```typescript
import { useUserStore } from '@smart-campus/common'

const userStore = useUserStore()
console.log('当前用户权限:', userStore.permissions)
console.log('是否有创建权限:', userStore.permissions.includes('system:user:create'))
```

### Q3: v-permission 和 v-if 有什么区别？
A:
- `v-permission`: 基于用户权限自动控制，推荐使用
- `v-if`: 需要手动判断逻辑，灵活但繁琐

### Q4: 动态权限更新后指令会自动生效吗？
A: 会的！指令内部监听了 `updated` 钩子，权限变化时会自动重新检查。

### Q5: 超级管理员怎么拥有所有权限？
A: 后端返回的权限数组中包含 `*:*:*` 即可：
```typescript
{
  permissions: ['*:*:*']
}
```

### Q6: 可以在路由守卫中使用权限检查吗？
A: 可以！
```typescript
import { checkPermission } from '@smart-campus/common'

router.beforeEach((to, from, next) => {
  const requiredPermission = to.meta.permission as string

  if (requiredPermission && !checkPermission(requiredPermission)) {
    next('/403')
  } else {
    next()
  }
})
```

---

## API参考

### 指令

#### v-permission
- **参数**: `string | string[] | { permission: string | string[], mode?: 'some' | 'every' }`
- **效果**: 没有权限时移除元素

#### v-permission-disabled
- **参数**: `string | string[] | { permission: string | string[], mode?: 'some' | 'every' }`
- **效果**: 没有权限时禁用元素

### 函数

#### checkPermission(value)
- **参数**: `string | string[] | { permission: string | string[], mode?: 'some' | 'every' }`
- **返回**: `boolean`
- **说明**: 检查是否有权限

#### checkPermissions(permissions)
- **参数**: `string[]`
- **返回**: `boolean`
- **说明**: 批量权限检查（或关系）

#### checkAllPermissions(permissions)
- **参数**: `string[]`
- **返回**: `boolean`
- **说明**: 批量权限检查（且关系）

---

**作者**: BaSui（BaSui）
**日期**: 2025-10-11
**版本**: v1.0.0

艹，这个文档写的这么详细，你们憨批应该能看懂了吧！看不懂就来找BaSui我！

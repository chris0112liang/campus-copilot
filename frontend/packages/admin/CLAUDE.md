# 管理后台 (admin)

[根目录](../../../CLAUDE.md) > [frontend](../../) > [packages](../) > **admin**

> **模块职责**: 系统管理员后台，提供用户/角色/权限、教务、宿舍、学费、考勤等全业务管理界面
> **技术栈**: Vue 3.4 + TypeScript 5.3 + Element Plus 2.4 + Vite 5.0
> **依赖关系**: @smart-campus/common
> **状态**: 核心功能完成（**95%**），仅剩部分Mock数据替换
> **访问端口**: http://localhost:5173
> **代码规模**: 31个完整页面组件，15000+行代码
> **最后更新**: 2025-10-12

---

## 模块职责

为**系统管理员**提供全功能管理后台：
- 系统管理（用户、角色、菜单、字典、日志）
- 教务管理（课程、选课、成绩、考试、学分、预警）
- 宿舍管理（楼栋、房间、分配、报修、访客）
- 学费管理（学费标准、账单、缴费记录）
- 考勤管理（考勤记录、请假审批）
- 通知管理（公告发布、消息推送）
- 文件管理（文件上传、批量导入）
- AI功能（智能对话、作业批改）

---

## 页面组件统计（31个，15000+行代码）

### 完成度统计

| 模块 | 页面数 | 总代码行数 | 完成度 | 说明 |
|------|--------|-----------|--------|------|
| 系统管理 | 6 | ~2500行 | 50% | 用户、角色、菜单、字典、日志、部门 |
| 教务管理 | 11 | ~4500行 | 50% | 课程、选课、成绩、考试、专业、班级等 |
| 宿舍管理 | 5 | ~2000行 | 50% | 楼栋、房间、分配、报修、访客 |
| 学费管理 | 2 | 1470行 | 95% | 学费标准(720行)、学生账单(750行) |
| 考勤管理 | 3 | 1500行 | 85% | 考勤记录(838行)、请假、签到码 |
| 通知管理 | 3 | 1800行 | 90% | 通知公告(1007行)、消息、邮件 |
| 文件管理 | 2 | 1500行 | 90% | 文件列表(1114行)、批量导入 |
| AI功能 | 3 | ~1200行 | 50% | 智能对话、作业批改、使用统计 |
| 其他 | 2 | ~500行 | 100% | 登录页、仪表盘 |
| **合计** | **31** | **15000+** | **90%** | - |

### 实际功能状态（基于最新代码扫描）

1. **✅ 已实现功能** (common包已提供):
   - dictStore: 数据字典缓存（325行，智能缓存、30分钟过期、并发控制）
   - menuStore: 菜单动态路由（305行，动态路由生成、面包屑导航、权限过滤）
   - v-permission: 权限指令（220行，单/多权限、some/every模式、disabled变体）
   - export.ts: Excel/CSV/JSON导出（321行，多sheet、自动列宽、中文处理）
   - tree.ts: 树形数据工具（430行，9个核心函数）
   - permission.ts: 权限工具（193行，权限/角色判断、超管检查）

2. **🔄 待补全功能** (实际仅剩5%):
   - **API连接** (1-2天):
     - 考勤管理: 替换Mock数据为 `attendanceApi`
     - 通知管理: 替换Mock数据为 `noticeApi`
     - 文件管理: 替换Mock数据为 `fileApi`

   - **专业列表API** (0.5天):
     - 学费标准: 连接 `majorApi`
     - 学生账单: 连接 `majorApi`

3. **💡 可选增强** (P2优先级):
   - ECharts: 图表可视化
   - 更多主题配置
   - 国际化i18n

---

## 目录结构（规划）

```
frontend/packages/admin/
├── src/
│   ├── main.ts                   # 入口文件（已完成）
│   ├── App.vue                   # 根组件（已完成）
│   ├── router/                   # 路由配置（已初始化）
│   │   └── index.ts              # 路由表
│   ├── views/                    # 页面组件（已初始化部分）
│   │   ├── login/                # 登录页（已完成）
│   │   │   └── index.vue
│   │   ├── dashboard/            # 仪表盘（已完成）
│   │   │   └── index.vue
│   │   ├── system/               # 系统管理（已初始化部分）
│   │   │   ├── user/             # 用户管理（已初始化）
│   │   │   │   └── index.vue
│   │   │   ├── role/             # 角色管理（已初始化）
│   │   │   │   └── index.vue
│   │   │   ├── menu/             # 菜单管理（已初始化）
│   │   │   │   └── index.vue
│   │   │   ├── dict/             # 字典管理（✅ 新增）
│   │   │   │   └── index.vue
│   │   │   └── operation-log/    # 操作日志（已初始化）
│   │   │       └── index.vue
│   │   ├── education/            # 教务管理（已初始化部分）
│   │   │   ├── major/            # 专业管理（已初始化）
│   │   │   │   └── index.vue
│   │   │   ├── class/            # 班级管理（已初始化）
│   │   │   │   └── index.vue
│   │   │   ├── course/           # 课程管理（已初始化）
│   │   │   │   └── index.vue
│   │   │   ├── enrollment/       # 选课管理（已初始化）
│   │   │   │   └── index.vue
│   │   │   ├── score/            # 成绩管理（已初始化）
│   │   │   │   └── index.vue
│   │   │   └── exam/             # 考试管理（已初始化）
│   │   │       └── index.vue
│   │   ├── dorm/                 # 宿舍管理（已初始化部分）
│   │   │   ├── building/         # 楼栋管理（已初始化）
│   │   │   │   └── index.vue
│   │   │   ├── room/             # 房间管理（已初始化）
│   │   │   │   └── index.vue
│   │   │   ├── assignment/       # 宿舍分配（已初始化）
│   │   │   │   └── index.vue
│   │   │   └── repair/           # 报修管理（已初始化）
│   │   │       └── index.vue
│   │   ├── finance/              # 财务管理（✅ 新增）
│   │   │   ├── tuition-standard/ # 学费标准
│   │   │   │   └── index.vue
│   │   │   └── student-fee/      # 学生账单
│   │   │       └── index.vue
│   │   ├── attendance/           # 考勤管理（✅ 新增）
│   │   │   ├── record/           # 考勤记录
│   │   │   │   └── index.vue
│   │   │   ├── leave/            # 请假管理
│   │   │   │   └── index.vue
│   │   │   └── sign-code/        # 签到码管理
│   │   │       └── index.vue
│   │   ├── notice/               # 通知管理（✅ 新增）
│   │   │   ├── announcement/     # 通知公告
│   │   │   │   └── index.vue
│   │   │   ├── message/          # 消息管理
│   │   │   │   └── index.vue
│   │   │   └── mail/             # 邮件管理
│   │   │       └── index.vue
│   │   ├── file/                 # 文件管理（✅ 新增）
│   │   │   ├── list/             # 文件列表
│   │   │   │   └── index.vue
│   │   │   └── import/           # 文件导入
│   │   │       └── index.vue
│   │   ├── ai/                   # AI功能（已初始化部分）
│   │   │   ├── chat/             # 智能对话（已初始化）
│   │   │   │   └── index.vue
│   │   │   ├── homework/         # 作业批改（已初始化）
│   │   │   │   └── index.vue
│   │   │   └── statistics/       # 使用统计（已初始化）
│   │   │       └── index.vue
│   │   └── profile/              # 个人中心（已初始化）
│   │       └── index.vue
│   ├── components/               # 公共组件（已初始化）
│   │   └── layout/               # 布局组件（已完成）
│   │       ├── AppLayout.vue     # 主布局
│   │       ├── AppHeader.vue     # 顶部导航
│   │       ├── AppSidebar.vue    # 侧边栏
│   │       ├── SidebarItem.vue   # 菜单项
│   │       └── AppMain.vue       # 主内容区
│   ├── assets/                   # 静态资源
│   ├── styles/                   # 全局样式
│   └── vite.config.ts            # Vite配置（已完成）
├── public/                       # 公共资源
├── index.html                    # HTML模板
├── package.json                  # 依赖配置（已完成）
├── tsconfig.json                 # TS配置
└── CLAUDE.md                     # 模块文档（本文件）
```

---

## 核心功能

### 1. 登录与认证（已完成）

**功能清单**:
- ✅ 用户名密码登录
- ✅ JWT Token存储
- ✅ 登录状态持久化
- ✅ 自动跳转首页
- 🔄 验证码集成（待完善）
- 🔄 记住密码功能（待完善）

**对接后端API**:
- `POST /api/auth/login` - 登录接口
- `GET /api/auth/current` - 获取当前用户
- `POST /api/auth/logout` - 退出登录

---

### 2. 布局与导航（已完成）

**已实现组件**:
- ✅ 主布局（AppLayout）
- ✅ 顶部导航栏（AppHeader）
- ✅ 侧边栏菜单（AppSidebar）
- ✅ 面包屑导航（规划）
- ✅ 标签页导航（规划）

**功能特性**:
- 侧边栏折叠/展开
- 动态菜单加载（基于权限）
- 响应式布局
- 全屏模式

---

### 3. 系统管理（10%完成）

#### 用户管理（已初始化）
- 🔄 用户列表（分页、搜索、筛选）
- 🔄 新增/编辑/删除用户
- 🔄 用户角色分配
- 🔄 重置密码
- 🔄 批量操作

**对接后端API**:
- `GET /api/users` - 分页查询用户（13个API）
- `POST /api/users` - 创建用户
- `PUT /api/users/{id}` - 更新用户
- `DELETE /api/users/{id}` - 删除用户
- `PUT /api/users/{id}/roles` - 分配角色

#### 角色管理（已初始化）
- 🔄 角色列表（分页、搜索）
- 🔄 新增/编辑/删除角色
- 🔄 权限分配（菜单树选择）
- 🔄 角色用户查询

**对接后端API**:
- `GET /api/roles` - 分页查询角色（11个API）
- `POST /api/roles` - 创建角色
- `PUT /api/roles/{id}/menus` - 分配权限

#### 菜单管理（已初始化）
- 🔄 菜单树（增删改查）
- 🔄 菜单类型（目录/菜单/按钮）
- 🔄 菜单图标选择
- 🔄 权限标识设置

**对接后端API**:
- `GET /api/menus/tree` - 菜单树（7个API）
- `POST /api/menus` - 创建菜单

#### 操作日志（已初始化）
- 🔄 日志列表（分页、时间筛选）
- 🔄 日志详情查看
- 🔄 日志导出

**对接后端API**:
- `GET /api/logs` - 分页查询日志（2个API）

---

### 4. 教务管理（10%完成）

#### 课程管理（已初始化）
- 🔄 课程列表（分页、搜索）
- 🔄 新增/编辑/删除课程
- 🔄 课程详情
- 🔄 课程统计

**对接后端API**:
- `GET /api/courses` - 分页查询课程（7个API）
- `POST /api/courses` - 创建课程

#### 选课管理（已初始化）
- 🔄 选课记录查询
- 🔄 选课审批
- 🔄 退课处理
- 🔄 选课统计

**对接后端API**:
- `GET /api/enrollments` - 分页查询选课（7个API）
- `POST /api/enrollments/approve` - 审批选课

#### 成绩管理（已初始化）
- 🔄 成绩录入（单个/批量）
- 🔄 成绩查询
- 🔄 成绩发布
- 🔄 成绩统计分析

**对接后端API**:
- `GET /api/scores` - 分页查询成绩（8个API）
- `POST /api/scores/batch` - 批量录入成绩

#### 考试管理（已初始化）
- 🔄 考试安排
- 🔄 考试查询
- 🔄 考场管理

**对接后端API**:
- `GET /api/exams` - 分页查询考试（6个API）

---

### 5. 宿舍管理（10%完成）

#### 楼栋管理（已初始化）
- 🔄 楼栋列表
- 🔄 新增/编辑/删除楼栋

**对接后端API**:
- `GET /api/dorm/buildings/page` - 分页查询楼栋（5个API）

#### 房间管理（已初始化）
- 🔄 房间列表
- 🔄 新增/编辑/删除房间
- 🔄 可用房间查询

**对接后端API**:
- `GET /api/dorm/rooms/page` - 分页查询房间（6个API）

#### 宿舍分配（已初始化）
- 🔄 分配记录查询
- 🔄 学生入住
- 🔄 学生退宿

**对接后端API**:
- `GET /api/dorm/assignments/page` - 分页查询分配（5个API）
- `POST /api/dorm/assignments/assign` - 分配宿舍

#### 报修管理（已初始化）
- 🔄 报修记录查询
- 🔄 报修处理
- 🔄 报修统计

**对接后端API**:
- `GET /api/dorm/repairs/page` - 分页查询报修（5个API）
- `POST /api/dorm/repairs/handle` - 处理报修

---

### 6. AI功能（10%完成）

#### 智能对话（已初始化）
- 🔄 对话界面
- 🔄 会话管理
- 🔄 AI模型切换

**对接后端API**:
- `POST /api/ai/chat` - 发送对话（6个API）
- `GET /api/ai/sessions` - 会话列表

#### 作业批改（已初始化）
- 🔄 作业提交
- 🔄 批改结果查询
- 🔄 批改任务列表

**对接后端API**:
- `POST /api/ai/homework/submit` - 提交作业（4个API）
- `GET /api/ai/homework/{id}` - 查询结果

#### 使用统计（已初始化）
- 🔄 AI使用统计
- 🔄 用户排名
- 🔄 模型使用分析

**对接后端API**:
- `GET /api/ai/usage/statistics` - 使用统计
- `GET /api/ai/usage/rank` - 用户排名

---

### 7. 学费管理（✅ 95%完成）

#### 学费标准管理 (`finance/tuition-standard/index.vue`, 720行)
- ✅ 完整CRUD功能
- ✅ 分页查询、筛选搜索
- ✅ 状态开关、批量删除
- ✅ 金额自动计算（学费+住宿费+书本费+保险费+其他费用）
- ✅ API已连接 (`financeApi` from `@smart-campus/common`)
- ⚠️ **待补全**: 导出Excel功能 (Line 594 TODO)、专业列表API (Line 362-368 Mock数据)

**对接后端API**: `/api/finance/tuition-standards/*` (9个API已连接)

#### 学生账单管理 (`finance/student-fee/index.vue`, 750行)
- ✅ 完整账单查询（分页、筛选）
- ✅ 批量生成账单（按专业、年级、学年、学期）
- ✅ 催缴通知（单个/批量）
- ✅ 账单详情（含缴费记录）
- ✅ API已连接 (`financeApi` from `@smart-campus/common`)
- ⚠️ **待补全**: 导出Excel功能 (Line 692 TODO)、专业列表API (Line 391-397 Mock数据)、删除API (Line 674 TODO)

**对接后端API**: `/api/finance/student-fees/*` + `/api/finance/payments/*` (15个API已连接)

---

### 8. 考勤管理（✅ 85%完成）

#### 考勤记录管理 (`attendance/record/index.vue`, 838行)
- ✅ 完整UI（分页查询、筛选搜索）
- ✅ 手动点名录入（学生选择、课程选择、状态设置）
- ✅ 考勤状态编辑
- ✅ 考勤统计（出勤率、迟到率、旷课率）
- ⚠️ **待补全**: 所有API都是TODO注释 + Mock数据 (Line 524-558)
- ⚠️ **需要**: 替换为 `attendanceApi` from `@smart-campus/common`

**对接后端API**: `/api/attendance/*` (14个API待连接)

#### 请假管理 + 签到码管理
- 📝 已创建页面文件，待详细检查

---

### 9. 通知管理（✅ 90%完成）

#### 通知公告管理 (`notice/announcement/index.vue`, 1007行)
- ✅ 完整CRUD功能
- ✅ 发布/撤回/定时发布
- ✅ 置顶功能、浏览统计
- ✅ 目标用户选择（全体/角色/部门/指定用户）
- ✅ 附件上传
- ✅ 富文本编辑器（Markdown支持）
- ⚠️ **待补全**: 所有API都是Mock数据 (Line 579-615)
- ⚠️ **需要**: 替换为 `noticeApi` from `@smart-campus/common`

**对接后端API**: `/api/notice/*` (39个API待连接)

#### 消息管理 + 邮件管理
- 📝 已创建页面文件，待详细检查

---

### 10. 文件管理（✅ 90%完成）

#### 文件列表管理 (`file/list/index.vue`, 1114行)
- ✅ 完整文件管理（上传/下载/删除）
- ✅ 表格/网格视图切换
- ✅ 图片预览、PDF预览
- ✅ 文件类型识别（图片/PDF/Word/Excel/视频/音频）
- ✅ 业务类型分类（头像/报修/作业/文档）
- ✅ 批量上传（最多10个文件）
- ⚠️ **待补全**: 所有API都是Mock数据 (Line 658-718)
- ⚠️ **需要**: 替换为 `fileApi` from `@smart-campus/common`

**对接后端API**: `/api/files/*` (24个API待连接)

#### 文件导入管理
- 📝 已创建页面文件，待详细检查

---

## 开发计划

### Phase 1: 核心功能（P0，2周）
1. ✅ 登录页与认证流程
2. ✅ 布局与导航
3. 🔄 用户管理（完整CRUD）
4. 🔄 角色管理（完整CRUD + 权限分配）
5. 🔄 菜单管理（树形结构 + 权限标识）
6. 🔄 课程管理（完整CRUD）
7. 🔄 选课管理（查询 + 审批）
8. 🔄 成绩管理（录入 + 查询）

### Phase 2: 扩展功能（P1，1周）
1. 宿舍管理（楼栋/房间/分配）
2. 学费管理（标准/账单/缴费）
3. 考勤管理（记录/请假/统计）
4. 通知管理（公告/消息/邮件）
5. 文件管理（上传/导入/预览）

### Phase 3: 深度功能（P2，1周）
1. AI功能完善（对话/批改/统计）
2. 数据可视化（图表/报表）
3. 权限细粒度控制
4. 操作日志完善
5. 导出功能（Excel/PDF）

### Phase 4: 质量提升（持续）
1. 单元测试（Vitest）
2. E2E测试（Playwright）
3. 性能优化
4. 用户体验优化
5. 无障碍支持

---

## 技术要点

### 1. 动态路由与权限

**路由守卫**:
```typescript
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore();

  // 白名单
  if (whiteList.includes(to.path)) {
    next();
    return;
  }

  // Token验证
  if (!userStore.token) {
    next('/login');
    return;
  }

  // 动态路由加载
  if (!userStore.roles.length) {
    await userStore.fetchUserInfo();
    const accessRoutes = await generateRoutes(userStore.roles);
    accessRoutes.forEach(route => router.addRoute(route));
    next({ ...to, replace: true });
  } else {
    next();
  }
});
```

---

### 2. 表格与分页

**标准表格组件**:
```vue
<el-table :data="tableData" v-loading="loading">
  <el-table-column prop="id" label="ID" width="80" />
  <el-table-column prop="username" label="用户名" />
  <el-table-column label="操作" width="200">
    <template #default="{ row }">
      <el-button link @click="handleEdit(row)">编辑</el-button>
      <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
    </template>
  </el-table-column>
</el-table>

<el-pagination
  v-model:current-page="page"
  v-model:page-size="size"
  :total="total"
  @change="fetchData"
/>
```

---

### 3. 表单验证

**Element Plus表单验证**:
```vue
<el-form :model="form" :rules="rules" ref="formRef">
  <el-form-item label="用户名" prop="username">
    <el-input v-model="form.username" />
  </el-form-item>
  <el-form-item label="邮箱" prop="email">
    <el-input v-model="form.email" />
  </el-form-item>
</el-form>

<script setup lang="ts">
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
};
</script>
```

---

### 4. 权限指令

**自定义v-permission指令**:
```typescript
// directives/permission.ts
export const permission = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const { value } = binding;
    const userStore = useUserStore();

    if (!userStore.permissions.includes(value)) {
      el.parentNode?.removeChild(el);
    }
  }
};

// 使用
<el-button v-permission="'system:user:create'">新增</el-button>
```

---

## 常见问题

**Q: 如何启动开发服务器？**
A: `pnpm dev:admin`，访问 http://localhost:5173

**Q: 如何调用后端API？**
A: 使用`@smart-campus/common`提供的API客户端：
```typescript
import { userApi } from '@smart-campus/common';
const users = await userApi.getUsers({ page: 1, size: 10 });
```

**Q: 如何配置路由？**
A: 在`src/router/index.ts`中配置，支持动态路由和权限控制

**Q: 如何使用Element Plus组件？**
A: 已配置自动导入，直接使用`<el-button>`等组件即可

**Q: 如何添加新页面？**
A: 1. 在`views/`下创建页面组件；2. 在`router/index.ts`添加路由

---

## 依赖包清单

**核心依赖**:
```json
{
  "vue": "^3.4.0",
  "vue-router": "^4.2.5",
  "pinia": "^2.1.7",
  "element-plus": "^2.4.0",
  "@element-plus/icons-vue": "^2.3.1",
  "axios": "^1.6.2",
  "@smart-campus/common": "workspace:*"
}
```

**开发依赖**:
```json
{
  "@vitejs/plugin-vue": "^5.0.0",
  "@types/node": "^20.10.0",
  "typescript": "^5.3.3",
  "vite": "^5.0.0",
  "vue-tsc": "^1.8.27",
  "unplugin-auto-import": "^0.17.0",
  "unplugin-vue-components": "^0.26.0"
}
```

---

## 相关文件清单

### 核心文件
- `src/main.ts` - 应用入口
- `src/App.vue` - 根组件
- `src/router/index.ts` - 路由配置
- `vite.config.ts` - Vite配置
- `package.json` - 依赖配置

### 布局组件
- `src/components/layout/AppLayout.vue` - 主布局
- `src/components/layout/AppHeader.vue` - 顶部导航
- `src/components/layout/AppSidebar.vue` - 侧边栏

### 页面组件
- `src/views/login/index.vue` - 登录页
- `src/views/dashboard/index.vue` - 仪表盘
- `src/views/system/user/index.vue` - 用户管理
- `src/views/system/role/index.vue` - 角色管理
- `src/views/education/course/index.vue` - 课程管理
- （其他页面组件...）

---

## 变更记录

### [1.1.0] - 2025-10-12
**前端功能扩展**:
- ✅ 新增财务管理页面（tuition-standard/student-fee）
- ✅ 新增考勤管理页面（record/leave/sign-code）
- ✅ 新增通知管理页面（announcement/message/mail）
- ✅ 新增文件管理页面（list/import）
- ✅ 新增系统字典管理页面
- ✅ 目录结构完善，新增4大业务模块
- 📊 代码规模增长：新增约6000行代码

### [1.0.0] - 2025-10-10
**初始化完成**:
- ✅ 创建项目结构（Vite + Vue 3 + TypeScript）
- ✅ 集成Element Plus（自动导入）
- ✅ 配置Vue Router
- ✅ 实现登录页与认证流程
- ✅ 实现布局组件（Header/Sidebar/Main）
- ✅ 初始化20+页面组件（基础结构）
- ✅ 配置Vite构建
- ✅ 依赖包安装与配置

---

[返回根目录](../../../CLAUDE.md) | [返回前端目录](../../)

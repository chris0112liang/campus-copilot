# @smart-campus/admin - 智慧校园管理后台

> **版本**: 1.0.0
> **作者**: BaSui
> **技术栈**: Vue 3 + TypeScript + Vite + Element Plus + Pinia
> **端口**: 5173

---

## 📦 项目说明

智慧校园管理系统的**管理后台**应用,面向系统管理员和教务管理员,提供完整的后台管理功能。

### 核心功能

- **系统管理**: 用户、角色、菜单、操作日志
- **教务管理**: 学生、专业、班级、课程、选课、成绩、考试
- **AI功能**: 智能对话、作业批改、使用统计
- **权限控制**: RBAC权限体系、动态路由、按钮级权限
- **个人中心**: 个人信息、密码修改、主题切换

---

## 🚀 快速开始

### 1. 安装依赖

```bash
# 在项目根目录
cd frontend
pnpm install
```

### 2. 启动开发服务器

```bash
# 方式1: 在项目根目录
cd frontend
pnpm dev:admin

# 方式2: 在admin目录
cd frontend/packages/admin
pnpm dev
```

访问: http://localhost:5173

### 3. 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 教师 | teacher | teacher123 |

---

## 📁 项目结构

```
src/
├── assets/              # 静态资源
│   ├── images/         # 图片
│   ├── icons/          # 图标
│   └── styles/         # 样式
│       ├── index.scss
│       ├── variables.scss
│       └── element-plus.scss
│
├── components/          # 公共组件
│   ├── layout/         # 布局组件
│   │   ├── AppLayout.vue
│   │   ├── AppHeader.vue
│   │   ├── AppSidebar.vue
│   │   ├── AppMain.vue
│   │   └── SidebarItem.vue
│   └── common/         # 通用组件
│
├── views/              # 页面视图
│   ├── login/          # 登录页
│   ├── dashboard/      # 首页
│   ├── system/         # 系统管理
│   │   ├── user/       # 用户管理
│   │   ├── role/       # 角色管理
│   │   ├── menu/       # 菜单管理
│   │   └── operation-log/  # 操作日志
│   ├── education/      # 教务管理
│   │   ├── student/    # 学生管理
│   │   ├── major/      # 专业管理
│   │   ├── class/      # 班级管理
│   │   ├── course/     # 课程管理
│   │   ├── enrollment/ # 选课管理
│   │   ├── score/      # 成绩管理
│   │   └── exam/       # 考试管理
│   ├── ai/             # AI功能
│   │   ├── chat/       # AI对话
│   │   ├── homework/   # 作业批改
│   │   └── statistics/ # 使用统计
│   └── profile/        # 个人中心
│
├── router/             # 路由配置
│   └── index.ts
│
├── App.vue             # 根组件
├── main.ts             # 入口文件
└── env.d.ts            # 环境变量类型

---

## 🛠️ 技术实现

### 1. 路由配置

- **静态路由**: 登录页等不需要权限的页面
- **动态路由**: 根据用户权限动态加载的页面
- **路由守卫**: 验证登录状态、检查权限

### 2. 状态管理

复用 `@smart-campus/common` 的 Pinia Store:
- `useUserStore`: 用户登录状态、权限管理
- `useAppStore`: 应用全局状态（主题、侧边栏）

### 3. API调用

所有API接口从 `@smart-campus/common` 导入:

```typescript
import { userApi, roleApi, courseApi } from '@smart-campus/common'

// 使用示例
const users = await userApi.getUserList({ current: 1, size: 10 })
```

### 4. 组件自动导入

使用 `unplugin-auto-import` 和 `unplugin-vue-components`:
- Vue API 自动导入（ref、reactive、computed等）
- Element Plus 组件自动导入

---

## 📝 开发规范

### 1. 文件命名

- 组件: 大驼峰 `UserManagement.vue`
- 工具函数: 小驼峰 `formatDate.ts`
- 样式文件: 小写 `index.scss`

### 2. 代码风格

- 使用 TypeScript 严格模式
- 组件使用 Composition API (`<script setup>`)
- 接口使用 `@smart-campus/common` 导出的类型

### 3. 提交规范

遵循 Conventional Commits:
- `feat`: 新功能
- `fix`: Bug修复
- `refactor`: 重构
- `style`: 样式调整

---

## 📖 相关文档

- [前端公共包文档](../common/README.md)
- [API接口文档](/docs/03-API接口文档.md)
- [后端开发指南](/docs/01-后端开发指南.md)

---

## 🐛 常见问题

### Q1: 启动时报错"找不到模块"?
A: 确保已在项目根目录执行 `pnpm install`

### Q2: 登录后无法访问页面?
A: 检查后端服务是否启动(`http://localhost:8100`)

### Q3: 如何添加新页面?
A:
1. 在 `src/views/` 创建页面组件
2. 在 `src/router/index.ts` 添加路由配置
3. 重启开发服务器

---

**维护者**: BaSui
**最后更新**: 2025-10-09

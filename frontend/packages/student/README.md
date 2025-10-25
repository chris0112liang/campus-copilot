# 智慧校园学生门户

## 项目概述

学生门户是智慧校园系统的核心模块之一，为学生提供课程管理、成绩查询、考勤签到、宿舍服务、学费缴纳等一站式服务。

## 技术栈

- **框架**: Vue 3.4 + TypeScript 5.3
- **UI组件**: Element Plus 2.4
- **状态管理**: Pinia 2.1
- **路由**: Vue Router 4.2
- **HTTP客户端**: Axios (通过 @smart-campus/common)
- **构建工具**: Vite 5.0

## 快速开始

### 安装依赖

```bash
# 进入项目目录
cd frontend/packages/student

# 安装依赖
pnpm install
```

### 启动开发服务器

```bash
# 开发模式
pnpm dev

# 访问地址
http://localhost:5175
```

### 构建生产版本

```bash
# 构建
pnpm build

# 预览构建结果
pnpm preview
```

## 项目结构

```
student/
├── src/
│   ├── main.ts                 # 应用入口
│   ├── App.vue                 # 根组件
│   ├── router/                 # 路由配置
│   │   └── index.ts
│   ├── stores/                 # 状态管理
│   │   └── user.ts
│   ├── styles/                 # 全局样式
│   │   └── index.scss
│   ├── components/             # 公共组件
│   │   └── layout/            # 布局组件
│   │       ├── index.vue      # 主布局
│   │       └── SidebarItem.vue
│   └── views/                  # 页面组件
│       ├── login/             # 登录
│       ├── dashboard/         # 首页
│       ├── profile/           # 个人中心
│       ├── course/            # 课程管理
│       ├── score/             # 成绩查询
│       ├── attendance/        # 考勤管理
│       ├── dorm/              # 宿舍管理
│       ├── notice/            # 通知消息
│       ├── finance/           # 学费管理
│       └── error/             # 错误页面
```

## 功能模块

### ✅ 已完成功能

- [x] 登录认证（JWT Token）
- [x] 首页仪表盘
- [x] 个人中心（信息修改、密码修改、学籍查看）
- [x] 主布局框架（侧边栏、顶部导航、面包屑）
- [x] 路由守卫和权限控制

### 🔄 开发中功能

- [ ] 课程中心（课程列表、选课管理、我的课表）
- [ ] 成绩管理（成绩查询、成绩分析、学分统计）
- [ ] 考勤管理（考勤签到、请假申请、考勤记录）
- [ ] 宿舍管理（宿舍信息、报修申请、访客登记）
- [ ] 通知消息（通知公告、个人消息）
- [ ] 学费管理（学费账单、缴费记录）

## API对接

所有API都已在 `@smart-campus/common` 模块中封装，禁止使用Mock数据。

### API导入示例

```typescript
// 导入所需的API
import {
  courseApi,      // 课程相关
  enrollmentApi,  // 选课相关
  scoreApi,       // 成绩相关
  attendanceApi,  // 考勤相关
  dormApi,        // 宿舍相关
  noticeApi,      // 通知相关
  financeApi      // 财务相关
} from '@smart-campus/common'

// 使用示例
async function fetchCourses() {
  try {
    const response = await courseApi.pageCourses({
      page: 1,
      size: 10
    })

    if (response.code === 200) {
      // 处理数据
      console.log(response.data)
    }
  } catch (error) {
    console.error('获取课程失败:', error)
  }
}
```

## 开发规范

### 命名规范

- **组件文件**: PascalCase，如 `CourseList.vue`
- **路由名称**: PascalCase，如 `CourseList`
- **路由路径**: kebab-case，如 `/course/list`
- **文件夹**: kebab-case，如 `course-list/`

### 代码规范

1. 使用 Composition API
2. 使用 `<script setup>` 语法
3. 使用 TypeScript 类型定义
4. 统一使用 try-catch 处理异步错误
5. 使用 ElMessage 进行用户提示

### Git提交规范

```
feat: 新增功能
fix: 修复问题
docs: 文档更新
style: 代码格式
refactor: 代码重构
test: 测试相关
chore: 构建或辅助工具变动
```

## 环境变量

### 开发环境 (.env.development)

```
VITE_APP_TITLE=智慧校园学生门户
VITE_APP_BASE_API=/api
VITE_APP_MODE=development
```

### 生产环境 (.env.production)

```
VITE_APP_TITLE=智慧校园学生门户
VITE_APP_BASE_API=/api
VITE_APP_MODE=production
```

## 常见问题

### 1. 如何调用后端API？

所有API都在 `@smart-campus/common` 中封装好了，直接导入使用即可。

### 2. 如何添加新页面？

1. 在 `src/views/` 对应模块下创建 `.vue` 文件
2. 在 `src/router/index.ts` 中添加路由配置
3. 如需在菜单显示，确保路由 meta 中包含 title 和 icon

### 3. 如何处理权限？

使用 `useUserStore` 中的 `hasPermission` 和 `hasRole` 方法进行权限判断。

### 4. 图标从哪里来？

使用 Element Plus 的图标库 `@element-plus/icons-vue`，已全局注册。

## 相关文档

- [开发状态文档](./DEVELOPMENT_STATUS.md)
- [API文档](http://localhost:8100/doc.html)
- [Element Plus文档](https://element-plus.org/zh-CN/)
- [Vue 3文档](https://cn.vuejs.org/)

## 联系方式

- 作者: BaSui
- 创建时间: 2025-10-12

---

> 💡 **提示**: 开发时请确保后端服务运行在 http://localhost:8100
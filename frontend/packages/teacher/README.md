# 智慧校园教师门户

## 项目简介

智慧校园教师门户是专为教师打造的教学管理平台，提供课程管理、成绩录入、考勤管理、作业批改、学生信息管理等功能。

## 技术栈

- **框架**: Vue 3.4 + TypeScript 5.3
- **UI库**: Element Plus 2.4
- **构建工具**: Vite 5.0
- **路由**: Vue Router 4.2
- **状态管理**: Pinia 2.1
- **HTTP客户端**: Axios 1.6
- **图表**: ECharts 5.4 + Vue-ECharts 6.6

## 功能特性

- 📚 **课程管理**: 查看课程列表、课程详情、课表查询
- 📝 **成绩管理**: 成绩录入、查询、统计分析、发布
- 📅 **考勤管理**: 签到码生成、考勤记录、请假审批、考勤统计
- ✍️ **作业管理**: 作业发布、批改、AI辅助批改、统计
- 👥 **学生管理**: 学生名单、学生信息、学生表现
- ⭐ **教学评价**: 查看教学评价、教学反馈
- 👤 **个人中心**: 个人信息、修改密码、工作量统计

## 快速开始

### 安装依赖

```bash
# 切换到教师门户目录
cd frontend/packages/teacher

# 安装依赖（需要先安装 path-browserify）
pnpm install path-browserify dayjs
pnpm install
```

### 启动开发服务器

```bash
# 方式1：在教师门户目录下启动
pnpm dev

# 方式2：在前端根目录下启动
cd frontend
pnpm dev:teacher
```

访问地址：http://localhost:5174

### 构建生产版本

```bash
# 构建
pnpm build

# 预览构建结果
pnpm preview
```

## 默认账号

- 用户名：teacher001
- 密码：123456

## 目录结构

```
teacher/
├── src/
│   ├── assets/            # 静态资源
│   ├── components/        # 公共组件
│   │   └── layout/        # 布局组件
│   ├── router/            # 路由配置
│   ├── styles/            # 全局样式
│   ├── views/             # 页面组件
│   │   ├── login/         # 登录页
│   │   ├── dashboard/     # 工作台
│   │   ├── course/        # 课程管理
│   │   ├── score/         # 成绩管理
│   │   ├── attendance/    # 考勤管理
│   │   ├── homework/      # 作业管理
│   │   ├── student/       # 学生管理
│   │   ├── evaluation/    # 教学评价
│   │   ├── profile/       # 个人中心
│   │   └── error/         # 错误页面
│   ├── App.vue            # 根组件
│   ├── main.ts            # 入口文件
│   └── env.d.ts           # 类型声明
├── public/                # 公共资源
├── .env.development       # 开发环境配置
├── .env.production        # 生产环境配置
├── index.html             # HTML模板
├── package.json           # 项目配置
├── tsconfig.json          # TypeScript配置
├── vite.config.ts         # Vite配置
└── README.md              # 项目说明
```

## 开发进度

- ✅ 基础架构搭建
- ✅ 登录认证功能
- ✅ 布局组件（Header/Sidebar/Main）
- ✅ 路由配置与守卫
- ✅ 工作台页面
- 🚧 课程管理模块
- 🚧 成绩管理模块
- 🚧 考勤管理模块
- 🚧 作业管理模块
- 🚧 学生管理模块
- 🚧 教学评价模块
- 🚧 个人中心模块

## 注意事项

1. 确保后端服务已启动（默认端口：8100）
2. 开发环境会自动代理 `/api` 请求到后端服务
3. 使用 `@smart-campus/common` 包提供的API客户端和工具函数
4. 遵循Vue 3 Composition API编码规范
5. 使用TypeScript进行类型安全开发

## 常见问题

### 1. 启动失败

- 检查Node.js版本是否 >= 18
- 检查pnpm是否已安装
- 清理node_modules重新安装：`pnpm clean && pnpm install`

### 2. 登录失败

- 检查后端服务是否已启动
- 检查代理配置是否正确（vite.config.ts）
- 查看控制台错误信息

### 3. 页面样式异常

- 清理浏览器缓存
- 检查Element Plus是否正确引入
- 查看样式文件是否正确加载

## 联系方式

- 作者：BaSui
- 创建时间：2025-10-14

## License

MIT
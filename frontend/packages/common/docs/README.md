# 智慧校园API文档说明

> 本目录存放后端API接口文档，供前端开发人员参考使用

---

## 📄 文档列表

### [API-DOCUMENTATION.md](./API-DOCUMENTATION.md)
**完整的后端API接口文档**

- **文档版本**: v1.8.0
- **最后更新**: 2025-10-10
- **接口总数**: 466个API
- **Controller数量**: 57个

**涵盖模块**:
1. **auth** (认证模块) - 2个Controller / 3个API
2. **system** (系统管理) - 7个Controller / 74个API
3. **edu** (教务管理) - 17个Controller / 154个API
4. **dorm** (宿舍管理) - 9个Controller / 52个API
5. **ai** (AI功能) - 6个Controller / 85个API
6. **file** (文件管理) - 5个Controller / 24个API
7. **finance** (学费管理) - 3个Controller / 21个API
8. **notice** (通知管理) - 5个Controller / 39个API
9. **attendance** (考勤管理) - 3个Controller / 14个API

---

## 🚀 使用指南

### 1. 快速查找API接口

文档按模块组织，每个模块包含：
- Controller列表及路径前缀
- 详细的API列表（方法、路径、描述、权限）
- 请求参数示例
- 响应数据格式

**示例**：需要实现用户登录功能
1. 查看"一、认证模块 (smart-campus-auth)"
2. 找到`AuthController`下的`POST /api/auth/login`
3. 查看请求示例和响应格式
4. 在`src/api/`目录下创建对应的API调用函数

### 2. 理解接口权限

每个API都标注了所需权限标识，格式为：`模块:功能:操作`

**权限示例**:
- `system:user:list` - 查询用户列表
- `edu:course:add` - 新增课程
- `dorm:room:edit` - 编辑宿舍房间

**前端处理**:
- 登录后获取用户权限列表
- 根据权限控制菜单显示和按钮状态
- API调用失败时检查是否为403权限不足

### 3. 统一响应格式

所有API采用统一响应结构（详见附录A）：

```typescript
interface ApiResult<T> {
  code: number;      // 200=成功, 400=参数错误, 401=未授权, 403=无权限, 404=不存在, 500=服务器错误
  message: string;   // 提示信息
  data: T;           // 业务数据
  timestamp: number; // 时间戳
}
```

### 4. 分页查询参数

所有分页接口支持统一参数（详见附录B）：

```typescript
interface PageQuery {
  page?: number;      // 页码（从1开始），默认1
  size?: number;      // 每页数量，默认10
  sortBy?: string;    // 排序字段，默认createTime
  sortOrder?: 'asc' | 'desc';  // 排序方向，默认desc
}

interface PageResult<T> {
  records: T[];    // 当前页数据
  total: number;   // 总记录数
  size: number;    // 每页数量
  current: number; // 当前页码
  pages: number;   // 总页数
}
```

---

## 🔗 相关资源

### 在线API文档 (推荐)
- **URL**: http://localhost:8100/doc.html
- **工具**: Knife4j (OpenAPI 3)
- **优势**:
  - 实时同步最新接口
  - 在线测试API调用
  - 查看数据模型定义
  - 导出离线文档

### 后端源码位置
- **路径**: `../../../backend/`
- **Controller目录**: 各模块的`src/main/java/com/smartcampus/*/controller/`
- **实体类**: 各模块的`src/main/java/com/smartcampus/*/entity/`

### 前端API封装建议

在`src/api/`目录下按模块创建API函数：

```typescript
// src/api/auth.ts
import request from '@/utils/request'

/**
 * 用户登录
 * @see API-DOCUMENTATION.md#1.1-AuthController
 */
export function login(data: LoginRequest) {
  return request<LoginResponse>({
    url: '/api/auth/login',
    method: 'post',
    data
  })
}

/**
 * 用户登出
 */
export function logout() {
  return request({
    url: '/api/auth/logout',
    method: 'post'
  })
}
```

---

## 📝 文档更新说明

### 更新频率
- **定期更新**: 后端接口变更时同步更新
- **版本标识**: 文档顶部标注版本号和更新日期
- **变更记录**: 查看后端CLAUDE.md的变更记录章节

### 同步方法
1. **自动生成**: 后端通过代码扫描自动生成
2. **手动同步**: 运行后端文档生成脚本
3. **校验一致性**: 对比Knife4j在线文档

### 文档错误反馈
如发现文档与实际接口不一致：
1. 优先查看Knife4j在线文档确认
2. 检查后端源码Controller定义
3. 反馈给后端开发人员更新

---

## ⚠️ 重要提示

1. **认证机制**: 除登录/验证码等匿名接口外，所有请求必须携带JWT Token
   ```
   Authorization: Bearer <token>
   ```

2. **Token获取**: 通过`POST /api/auth/login`接口登录后获取

3. **Token过期**: 默认24小时，过期后需重新登录

4. **跨域处理**: 开发环境已配置CORS，生产环境需Nginx反向代理

5. **接口基础路径**:
   - 开发环境: `http://localhost:8100`
   - 生产环境: 根据实际部署配置

---

## 🎯 前端开发优先级

根据项目规划，建议按以下顺序实现：

### P0 - 核心功能（必须）
1. **认证模块**: 登录、登出、Token管理
2. **系统管理**: 用户、角色、菜单管理
3. **教务管理**: 课程列表、选课、成绩查询

### P1 - 重要功能
4. **宿舍管理**: 宿舍分配、报修
5. **通知管理**: 系统通知、站内消息
6. **个人中心**: 个人信息、头像上传

### P2 - 辅助功能
7. **学费管理**: 账单查询、缴费记录
8. **考勤管理**: 签到、请假
9. **文件管理**: 文件上传下载

### P3 - 扩展功能
10. **AI功能**: 智能对话、作业批改
11. **数据统计**: 各类报表和数据可视化

---

**文档维护**: BaSui
**最后更新**: 2025-10-11
**项目地址**: F:\code\smart-campus
**在线文档**: http://localhost:8100/doc.html

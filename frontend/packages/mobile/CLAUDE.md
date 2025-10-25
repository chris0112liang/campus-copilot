# 移动端H5 (mobile)

[根目录](../../../CLAUDE.md) > [frontend](../../) > [packages](../) > **mobile**

> **模块职责**: 移动端H5应用，提供学生和教师在手机端的核心功能
> **技术栈**: Vue 3.4 + TypeScript 5.3 + Vant UI 4.0 + Vite 5.0
> **依赖关系**: @smart-campus/common
> **状态**: 规划中（0%）
> **访问端口**: http://localhost:5176
> **最后更新**: 2025-10-10

---

## 模块职责

为**移动端用户**（学生+教师）提供核心功能：
- 快速签到（扫码签到、输入签到码）
- 成绩查询（快速查成绩）
- 课表查询（今日课表、周课表）
- 通知消息（推送通知、消息查看）
- 宿舍报修（快速报修、拍照上传）
- 学费查询（查看账单、缴费提醒）
- 个人中心（个人信息、设置）

---

## 核心功能规划

### 学生端功能

1. **快速签到**（优先级P0）
   - 扫码签到（扫描教师二维码）
   - 输入签到码
   - 签到记录查询
   - 定位签到（GPS，可选）

2. **成绩查询**（优先级P0）
   - 成绩列表
   - 成绩详情
   - 学分统计

3. **课表查询**（优先级P0）
   - 今日课表
   - 周课表
   - 课程提醒

4. **宿舍报修**（优先级P1）
   - 快速报修
   - 拍照上传
   - 报修进度查询

5. **学费查询**（优先级P1）
   - 学费账单
   - 缴费记录
   - 欠费提醒

### 教师端功能

1. **签到管理**（优先级P0）
   - 生成签到码
   - 签到二维码
   - 签到统计

2. **成绩录入**（优先级P1）
   - 快速录入成绩
   - 成绩统计

3. **课表查询**（优先级P0）
   - 今日课表
   - 周课表

---

## 技术选型

### UI组件库: Vant UI
- **轻量级**: 适合移动端
- **组件丰富**: 表单、列表、弹窗等
- **触摸友好**: 手势操作体验好

### 核心特性
- **响应式设计**: 适配各种手机屏幕
- **PWA支持**: 可添加到主屏幕
- **离线缓存**: Service Worker缓存
- **推送通知**: Web Push API
- **扫码功能**: 调用摄像头扫码
- **地理定位**: GPS定位签到

---

## 对接后端API清单

| 模块 | 后端接口 | API数量 |
|------|---------|--------|
| 签到打卡 | /api/attendance, /api/sign-code | 7 |
| 成绩查询 | /api/scores, /api/credits | 10 |
| 课表查询 | /api/schedules | 3 |
| 宿舍报修 | /api/dorm/repairs | 5 |
| 学费查询 | /api/finance/student-fees | 8 |
| 通知消息 | /api/notices, /api/messages | 15 |

---

## 开发计划

### Phase 1: 核心功能（P2，1周）
1. 登录页与认证流程
2. 首页与导航
3. 快速签到（扫码+输入码）
4. 成绩查询
5. 课表查询

### Phase 2: 扩展功能（P2，1周）
1. 宿舍报修（拍照上传）
2. 学费查询
3. 通知消息
4. 个人中心

### Phase 3: 高级功能（持续）
1. PWA支持
2. 推送通知
3. 离线缓存
4. 性能优化

---

## 技术要点

### 1. Vant UI组件使用

```vue
<template>
  <van-nav-bar title="签到" left-arrow @click-left="onClickLeft" />

  <van-form @submit="onSubmit">
    <van-field
      v-model="signCode"
      name="signCode"
      label="签到码"
      placeholder="请输入签到码"
      :rules="[{ required: true, message: '请输入签到码' }]"
    />
    <div style="margin: 16px;">
      <van-button round block type="primary" native-type="submit">
        提交签到
      </van-button>
    </div>
  </van-form>
</template>
```

### 2. 扫码功能

```typescript
import { scanQRCode } from '@/utils/scan';

const handleScan = async () => {
  try {
    const code = await scanQRCode();
    await submitSignCode(code);
  } catch (error) {
    showToast('扫码失败');
  }
};
```

### 3. 地理定位

```typescript
import { getCurrentPosition } from '@/utils/location';

const handleSignIn = async () => {
  const position = await getCurrentPosition();
  await submitSignIn({
    signCode: code,
    latitude: position.latitude,
    longitude: position.longitude
  });
};
```

---

## 相关文件清单

**规划中的文件**:
- `src/main.ts` - 应用入口
- `src/App.vue` - 根组件
- `src/router/index.ts` - 路由配置
- `src/views/signin/index.vue` - 签到页面
- `src/views/score/index.vue` - 成绩查询
- `src/views/schedule/index.vue` - 课表查询
- `src/views/repair/index.vue` - 宿舍报修
- `src/views/finance/index.vue` - 学费查询
- `src/views/notice/index.vue` - 通知消息

---

## 常见问题

**Q: 移动端与PC端有什么区别？**
A: 移动端使用Vant UI，更轻量、触摸友好；PC端使用Element Plus，功能更全面

**Q: 是否支持微信浏览器？**
A: 支持，可在微信浏览器中正常使用

**Q: 是否需要安装APP？**
A: 不需要，可通过浏览器访问，也可添加到主屏幕（PWA）

**Q: 扫码功能如何实现？**
A: 使用HTML5的getUserMedia API调用摄像头，或集成第三方扫码库

---

## 变更记录

### [规划中] - 2025-10-10
**模块规划**:
- 文档结构创建
- 核心功能规划
- 技术选型确定
- API清单整理
- 开发计划制定

---

[返回根目录](../../../CLAUDE.md) | [返回前端目录](../../)

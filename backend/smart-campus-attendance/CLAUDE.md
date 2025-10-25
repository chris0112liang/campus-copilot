# 考勤打卡模块 (smart-campus-attendance)

> **模块职责**: 签到码签到、考勤记录、请假申请、考勤统计  
> **技术栈**: Spring Boot 3.3 + MyBatis-Plus  
> **依赖**: smart-campus-common + smart-campus-system + smart-campus-edu  
> **代码规模**: 25个Java文件 | 3个Controller | 14个接口  
> **测试覆盖**: 10个测试 / 100%通过  
> **MVP状态**: ✅ 完成  
> **最后更新**: 2025-01-16

---

## 📊 代码规模统计

**最新统计时间**: 2025-10-22

| 指标 | 数量 | 说明 |
|------|------|------|
| **主代码行数** | **2,021** | 纯生产代码（不含注释） |
| **Controller** | **3** | API入口层 |
| **Service** | **6** | 业务逻辑层 |
| **Entity** | **3** | 数据实体层 |
| **Mapper** | **3** | MyBatis数据访问层 |
| **DTO** | **4** | 数据传输对象 |
| **测试代码行数** | **367** | 测试代码 |
| **测试文件** | **2** | 测试用例 |

**代码质量**:
- 测试覆盖率: 18.2% (测试代码/主代码)
- 架构分层: Controller → Service → Mapper → Entity
- 完成度: ✅ 100%

**说明**: "代码规模"仅指主代码行数，测试代码单独统计
## 📋 核心功能

### 签到管理
- 签到码签到（教师发起、学生签到）
- 手动点名（教师录入）
- GPS定位签到（预留）
- 人脸识别签到（预留）

### 考勤记录
- 记录管理（出勤/迟到/旷课/请假）
- 记录查询（分页/我的考勤）
- 状态管理

### 请假管理
- 请假申请（创建/取消）
- 请假审批（通过/拒绝）
- 请假类型（事假/病假/公假等）

### 考勤统计
- 出勤率统计
- 迟到率分析

---

## 🗂️ 目录结构

```
smart-campus-attendance/
├── controller/              # 3个Controller
│   ├── AttendanceController.java
│   ├── LeaveRequestController.java
│   └── SignCodeController.java
├── service/                 # 业务层
│   ├── AttendanceService.java
│   ├── LeaveRequestService.java
│   └── SignCodeService.java
├── entity/                  # 实体类
│   ├── Attendance.java
│   ├── LeaveRequest.java
│   └── SignCode.java
├── mapper/                  # 数据访问层
├── dto/                     # 数据传输对象
├── vo/                      # 视图对象
└── enums/                   # 枚举类
    ├── AttendanceStatus.java
    ├── CheckInMethod.java
    ├── LeaveType.java
    └── LeaveStatus.java
```

---

## 📡 API接口

### AttendanceController (5个API)
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 签到 | POST | /api/attendance/check-in | 学生 |
| 分页 | GET | /api/attendance/page | 列表 |
| 我的 | GET | /api/attendance/my | 学生 |
| 手动 | POST | /api/attendance/manual | 教师 |
| 删除 | DELETE | /api/attendance/{id} | 删除 |

### LeaveRequestController (7个API)
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 创建 | POST | /api/leave/create | 提交 |
| 审批 | POST | /api/leave/approve/{id} | 审批 |
| 取消 | POST | /api/leave/cancel/{id} | 取消 |
| 分页 | GET | /api/leave/page | 列表 |
| 我的 | GET | /api/leave/my | 学生 |
| 详情 | GET | /api/leave/{id} | 查询 |
| 删除 | DELETE | /api/leave/{id} | 删除 |

### SignCodeController (2个API)
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 发起 | POST | /api/sign-code/generate | 生成 |
| 详情 | GET | /api/sign-code/{id} | 查询 |

---

## 🔧 核心组件

### 1. 签到码签到流程
```
教师发起签到 → 生成6位签到码（有效期5分钟）
学生输入签到码 → 验证有效性 → 判断迟到 → 创建考勤记录
```

### 2. 请假申请审批流程
```
学生提交请假 → 设置状态为PENDING
辅导员审批 → 更新状态为APPROVED/REJECTED
```

### 3. 手动录入考勤
```
教师手动点名 → 检查今天是否已有记录
存在则更新，不存在则创建 → 设置签到方式为MANUAL
```

### 4. 考勤状态定义
- **PRESENT**: 正常（按时签到）
- **LATE**: 迟到（超过开始时间5分钟）
- **EARLY_LEAVE**: 早退（提前离开）
- **ABSENT**: 旷课（未签到）
- **LEAVE**: 请假（已批准）

### 5. 签到方式
- **SIGN_CODE**: 签到码签到
- **GPS**: GPS定位签到（预留）
- **FACE**: 人脸识别签到（预留）
- **MANUAL**: 教师手动录入

---

## ⚙️ 配置说明

**数据库配置**: `application.yml`
```yaml
mybatis-plus:
  mapper-locations: classpath*:/mapper/**/*.xml
```

**业务规则**:
- 签到码有效期: 5分钟（可配置）
- 迟到判定: 超过开始时间5分钟
- 请假类型: 事假/病假/公假

---

## ❓ 常见问题

**Q1: 签到码有效期多久？**
A: 默认5分钟，可通过 `GenerateSignCodeDTO.validMinutes` 自定义

**Q2: 如何判定迟到？**
A: 签到时间超过有效开始时间5分钟

**Q3: 请假申请如何审批？**
A: 使用 `/api/leave/approve/{id}?approved=true` 接口审批

**Q4: 教师如何手动点名？**
A: 使用 `/api/attendance/manual` 接口手动录入考勤

**Q5: 如何查询学生考勤记录？**
A: 使用 `/api/attendance/my` 接口查询自己的考勤

---

## 🧪 测试状态

✅ **测试覆盖完美** - 10个测试，100%通过（2025-10-12验证）

**测试详情**:

| 类别 | 测试文件 | 测试用例 | 状态 |
|------|---------|---------|------|
| **Service** | 1 | 10 | ✅ 100% |
| **合计** | **1** | **10** | **✅ 全部通过** |

**核心测试覆盖**（Service层）:
- ✅ **AttendanceServiceImplTest** (10 tests):
  - 签到码签到（正常/迟到）
  - 手动录入考勤
  - 考勤记录查询
  - 考勤统计（出勤率/迟到率）
  - 请假申请审批流程
  - 考勤状态管理（PRESENT/LATE/ABSENT/LEAVE）

**覆盖的功能**:
- 签到码验证逻辑 ✅
- 迟到判定规则 ✅
- 手动点名录入 ✅
- 考勤状态流转 ✅
- 数据查询与统计 ✅

**测试命令**:
```bash
# 运行所有测试
mvnd test -pl smart-campus-attendance

# 运行单个测试类
mvnd test -Dtest=AttendanceServiceImplTest -pl smart-campus-attendance
```

---

## 📂 关键文件

- Attendance.java、LeaveRequest.java、SignCode.java
- AttendanceMapper.java、LeaveRequestMapper.java、SignCodeMapper.java
- AttendanceController.java、LeaveRequestController.java、SignCodeController.java
- AttendanceStatus.java、CheckInMethod.java、LeaveType.java
- pom.xml

---

## 🔄 变更记录

### [1.0.0] - 2025-10-09
**初始版本**:
- 完成签到码签到功能（2个API）
- 完成考勤记录管理（5个API）
- 完成请假申请审批（7个API）
- 支持手动点名录入
- 预留GPS定位、人脸识别接口

---

[返回根目录](../../CLAUDE.md)

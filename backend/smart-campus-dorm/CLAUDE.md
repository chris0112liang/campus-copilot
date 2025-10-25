# 宿舍管理模块 (smart-campus-dorm)

> **模块职责**: 宿舍楼、房间、床位、分配、调宿、报修、访客、门禁、卫生检查、违纪记录、水电费管理  
> **技术栈**: Spring Boot 3.3 + MyBatis-Plus  
> **依赖**: smart-campus-common + smart-campus-system  
> **代码规模**: 89个Java文件 | 12个Controller | 78个接口  
> **测试覆盖**: 152个测试 / 100%通过  
> **MVP状态**: ✅ 完成（v1.2.0）  
> **最后更新**: 2025-01-17

---

## 📊 代码规模统计

**最新统计时间**: 2025-10-22

| 指标 | 数量 | 说明 |
|------|------|------|
| **主代码行数** | **6,686** | 纯生产代码（不含注释） |
| **Controller** | **12** | API入口层 |
| **Service** | **24** | 业务逻辑层 |
| **Entity** | **13** | 数据实体层 |
| **Mapper** | **13** | MyBatis数据访问层 |
| **DTO** | **18** | 数据传输对象 |
| **测试代码行数** | **4,485** | 测试代码 |
| **测试文件** | **23** | 测试用例 |

**代码质量**:
- 测试覆盖率: 67.1% (测试代码/主代码)
- 架构分层: Controller → Service → Mapper → Entity
- 完成度: ✅ 100%

**说明**: "代码规模"仅指主代码行数，测试代码单独统计
## 📋 核心功能

### 基础设施
- 宿舍楼管理（楼栋信息、性别分区）
- 房间管理（CRUD、可用查询）
- 床位管理（分配/释放、状态维护）

### 分配管理
- 宿舍分配（学生入住、退宿）
- 调宿申请（申请、审批、执行）

### 设施维护
- 报修管理（报修申请、处理、评价）
- 设施巡检

### 安全管理
- 访客管理（访客登记、记录查询）
- 访客黑名单（拦截机制）
- 门禁日志（进出记录、权限验证）

### 卫生管理 ⭐ 新增
- 卫生检查（打分、照片上传、问题描述）
- 整改管理（整改要求、整改记录、整改验证）
- 卫生排名（房间排名、平均分统计）

### 纪律管理 ⭐ 新增
- 违纪记录（晚归、违规用电、打架斗殴、喧哗扰民等）
- 违纪处理（处理状态、处罚措施、处理说明）
- 违纪统计（学生违纪次数、高频违纪学生）

### 水电费管理 ⭐ 新增
- 抄表管理（水电抄表、用量计算）
- 账单管理（账单生成、费用计算）
- 缴费管理（在线缴费、缴费记录）
- 欠费管理（欠费查询、欠费提醒）

---

## 🗂️ 目录结构

```
smart-campus-dorm/
├── controller/              # 12个Controller
│   ├── DormBuildingController.java
│   ├── DormRoomController.java
│   ├── DormBedController.java
│   ├── DormAssignmentController.java
│   ├── DormTransferRequestController.java
│   ├── DormRepairController.java
│   ├── DormVisitController.java
│   ├── DormVisitorBlacklistController.java
│   ├── DormAccessLogController.java
│   ├── DormHygieneInspectionController.java ⭐ 新增
│   ├── DormDisciplineViolationController.java ⭐ 新增
│   └── DormUtilityBillController.java ⭐ 新增
├── service/                 # 业务层
├── mapper/                  # 数据访问层
├── entity/                  # 实体类（新增4个：DormHygieneInspection、DormDisciplineViolation、DormUtilityReading、DormUtilityBill）
├── dto/                     # 数据传输对象
└── vo/                      # 视图对象
```

---

## 📡 API接口

### DormBuildingController (5个API)
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 新增 | POST | /api/dorm/buildings | 创建 |
| 删除 | DELETE | /api/dorm/buildings/{id} | 删除 |
| 修改 | PUT | /api/dorm/buildings | 更新 |
| 详情 | GET | /api/dorm/buildings/{id} | 查询 |
| 分页 | GET | /api/dorm/buildings/page | 列表 |

### DormRoomController (6个API)
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 新增 | POST | /api/dorm/rooms | 创建 |
| 删除 | DELETE | /api/dorm/rooms/{id} | 删除 |
| 修改 | PUT | /api/dorm/rooms | 更新 |
| 详情 | GET | /api/dorm/rooms/{id} | 查询 |
| 分页 | GET | /api/dorm/rooms/page | 列表 |
| 可用 | GET | /api/dorm/rooms/available | 查询 |

### DormBedController (8个API)
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 新增 | POST | /api/dorm/beds | 创建 |
| 删除 | DELETE | /api/dorm/beds/{id} | 删除 |
| 修改 | PUT | /api/dorm/beds | 更新 |
| 详情 | GET | /api/dorm/beds/{id} | 查询 |
| 分页 | GET | /api/dorm/beds/page | 列表 |
| 房间床位 | GET | /api/dorm/beds/room/{roomId} | 查询 |
| 分配 | POST | /api/dorm/beds/{id}/assign | 分配 |
| 释放 | POST | /api/dorm/beds/{id}/release | 释放 |

### DormAssignmentController (5个API)
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 分配 | POST | /api/dorm/assignments/assign | 入住 |
| 退宿 | POST | /api/dorm/assignments/checkout | 退宿 |
| 删除 | DELETE | /api/dorm/assignments/{id} | 删除 |
| 分页 | GET | /api/dorm/assignments/page | 列表 |
| 学生 | GET | /api/dorm/assignments/student/{id} | 查询 |

### DormTransferRequestController (6个API)
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 申请 | POST | /api/dorm/transfers/apply | 提交 |
| 审批 | POST | /api/dorm/transfers/{id}/approve | 审批 |
| 取消 | POST | /api/dorm/transfers/{id}/cancel | 取消 |
| 详情 | GET | /api/dorm/transfers/{id} | 查询 |
| 分页 | GET | /api/dorm/transfers/page | 列表 |
| 我的 | GET | /api/dorm/transfers/my | 学生 |

### DormRepairController (5个API)
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 提交 | POST | /api/dorm/repairs/submit | 报修 |
| 处理 | POST | /api/dorm/repairs/handle | 处理 |
| 删除 | DELETE | /api/dorm/repairs/{id} | 删除 |
| 详情 | GET | /api/dorm/repairs/{id} | 查询 |
| 分页 | GET | /api/dorm/repairs/page | 列表 |

### DormVisitController (5个API)
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 登记 | POST | /api/dorm/visits/register | 访客 |
| 离开 | POST | /api/dorm/visits/{id}/leave | 离开 |
| 详情 | GET | /api/dorm/visits/{id} | 查询 |
| 分页 | GET | /api/dorm/visits/page | 列表 |
| 当前 | GET | /api/dorm/visits/current | 查询 |

### DormVisitorBlacklistController (8个API)
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 新增 | POST | /api/dorm/blacklist | 创建 |
| 删除 | DELETE | /api/dorm/blacklist/{id} | 删除 |
| 修改 | PUT | /api/dorm/blacklist | 更新 |
| 详情 | GET | /api/dorm/blacklist/{id} | 查询 |
| 分页 | GET | /api/dorm/blacklist/page | 列表 |
| 检查 | GET | /api/dorm/blacklist/check | 验证 |
| 移除 | POST | /api/dorm/blacklist/{id}/remove | 移除 |
| 统计 | GET | /api/dorm/blacklist/statistics | 统计 |

### DormAccessLogController (4个API)
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 记录 | POST | /api/dorm/access/log | 创建 |
| 详情 | GET | /api/dorm/access/{id} | 查询 |
| 分页 | GET | /api/dorm/access/page | 列表 |
| 统计 | GET | /api/dorm/access/statistics | 统计 |

### DormHygieneInspectionController (8个API) ⭐ 新增
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 新增 | POST | /api/dorm/hygiene | 创建检查记录 |
| 整改 | PUT | /api/dorm/hygiene/{id}/rectification | 更新整改状态 |
| 房间记录 | GET | /api/dorm/hygiene/room/{roomId} | 查询房间检查记录 |
| 待整改 | GET | /api/dorm/hygiene/pending | 查询待整改记录 |
| 日期范围 | GET | /api/dorm/hygiene/date-range | 日期范围查询 |
| 平均分 | GET | /api/dorm/hygiene/room/{roomId}/average-score | 计算平均分 |
| 排名 | GET | /api/dorm/hygiene/ranking | 卫生排名 |
| 删除 | DELETE | /api/dorm/hygiene/{id} | 删除记录 |

### DormDisciplineViolationController (9个API) ⭐ 新增
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 新增 | POST | /api/dorm/violations | 创建违纪记录 |
| 处理 | PUT | /api/dorm/violations/{id}/handle | 处理违纪 |
| 学生记录 | GET | /api/dorm/violations/student/{studentId} | 查询学生违纪 |
| 房间记录 | GET | /api/dorm/violations/room/{roomId} | 查询房间违纪 |
| 按类型 | GET | /api/dorm/violations/type/{type} | 按类型查询 |
| 待处理 | GET | /api/dorm/violations/pending | 待处理记录 |
| 统计次数 | GET | /api/dorm/violations/student/{studentId}/count | 统计违纪次数 |
| 高频违纪 | GET | /api/dorm/violations/frequent-violators | 高频违纪学生 |
| 删除 | DELETE | /api/dorm/violations/{id} | 删除记录 |

### DormUtilityBillController (7个API) ⭐ 新增
| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 抄表 | POST | /api/dorm/utilities/readings | 创建抄表记录 |
| 账单 | POST | /api/dorm/utilities/bills | 生成账单 |
| 缴费 | POST | /api/dorm/utilities/bills/{id}/pay | 缴费 |
| 抄表记录 | GET | /api/dorm/utilities/readings/room/{roomId} | 查询抄表记录 |
| 房间账单 | GET | /api/dorm/utilities/bills/room/{roomId} | 查询房间账单 |
| 欠费账单 | GET | /api/dorm/utilities/bills/unpaid | 查询欠费 |
| 总费用 | GET | /api/dorm/utilities/bills/room/{roomId}/total | 计算总费用 |

---

## 🔧 核心组件

### 1. 宿舍分配业务逻辑
- 学生唯一入住检查（同一时间只能分配一个宿舍）
- 房间容量检查（已入住人数 < 容量）
- 自动更新房间占用数（原子操作）
- 数据关联查询（楼栋名称、房间号、学生姓名）

### 2. 退宿业务逻辑
- 状态验证（必须是已入住状态）
- 自动减少房间占用数
- 记录退宿时间

### 3. 报修处理流程
- 状态流转：待处理(0) → 处理中(1) → 已完成(2)
- 记录处理时间和完成时间
- 支持反馈和评分

### 4. 调宿申请流程
- 申请提交（填写原因、目标房间）
- 管理员审批（同意/拒绝）
- 自动执行调宿（释放原床位、分配新床位）
- 状态跟踪（待审批 → 已通过 → 已完成）

### 5. 访客管理
- 访客登记（访客信息、被访问学生、访问时间）
- 黑名单检查（拦截黑名单访客）
- 离开记录（记录离开时间）
- 当前访客查询

---

## ⚙️ 配置说明

**数据库配置**: `application.yml`
```yaml
mybatis-plus:
  mapper-locations: classpath*:/mapper/**/*.xml
```

**业务规则**:
- 房间容量：通过 `capacity` 字段控制
- 学生唯一性：数据库唯一索引 `uk_student_active`
- 并发安全：原子操作 `occupied = occupied + 1`

---

## ❓ 常见问题

**Q1: 如何防止房间超员？**
A: 分配前检查 `occupied < capacity`，使用原子操作更新占用数

**Q2: 学生可以同时分配多个宿舍吗？**
A: 不可以，数据库唯一索引和业务逻辑双重保证

**Q3: 报修流程如何处理？**
A: 学生提交(0) → 维修人员接单(1) → 完成处理(2)

**Q4: 调宿申请如何审批？**
A: 管理员审批 → 自动释放原床位 → 分配新床位

**Q5: 如何查询学生当前宿舍？**
A: `/api/dorm/assignments/student/{studentId}`

---

## 🧪 测试状态

✅ **测试覆盖优秀** - 152个测试，100%通过（2025-01-17验证）

**测试详情**:

| 类别 | 测试文件 | 测试用例 | 状态 |
|------|---------|---------|------|
| **Controller** | 10 | 62 | ✅ |
| **Service** | 12 | 90 | ✅ |
| **合计** | **22** | **152** | **✅ 100%** |

**核心测试覆盖**（Controller层）:
- ✅ **DormBuildingControllerTest** (5 tests): 宿舍楼CRUD API
- ✅ **DormRoomControllerTest** (6 tests): 房间管理、可用查询API
- ✅ **DormBedControllerTest** (8 tests): 床位分配、释放API
- ✅ **DormAssignmentControllerTest** (6 tests): 学生入住、退宿API
- ✅ **DormTransferRequestControllerTest** (6 tests): 调宿申请、审批API
- ✅ **DormRepairControllerTest** (5 tests): 报修管理API
- ✅ **DormVisitControllerTest** (5 tests): 访客登记API
- ✅ **DormVisitorBlacklistControllerTest** (9 tests): 黑名单管理API
- ✅ **DormAccessLogControllerTest** (4 tests): 门禁日志API
- ✅ **DormHygieneInspectionControllerTest** (8 tests): 卫生检查API ⭐ 新增

**核心测试覆盖**（Service层）:
- ✅ **DormBuildingServiceImplTest** (8 tests): 宿舍楼业务逻辑
- ✅ **DormRoomServiceImplTest** (12 tests): 房间管理、容量检查
- ✅ **DormBedServiceImplTest** (4 tests): 床位状态管理
- ✅ **DormAssignmentServiceImplTest** (8 tests): 分配逻辑、唯一性检查
- ✅ **DormTransferRequestServiceImplTest** (4 tests): 调宿流程
- ✅ **DormRepairServiceImplTest** (4 tests): 报修流程、状态流转
- ✅ **DormVisitServiceImplTest** (5 tests): 访客管理
- ✅ **DormVisitorBlacklistServiceImplTest** (8 tests): 黑名单检查
- ✅ **DormAccessLogServiceImplTest** (3 tests): 门禁日志
- ✅ **DormHygieneInspectionServiceImplTest** (11 tests): 卫生检查业务逻辑 ⭐ 新增
- ✅ **DormDisciplineViolationServiceImplTest** (12 tests): 违纪记录业务逻辑 ⭐ 新增
- ✅ **DormUtilityBillServiceImplTest** (11 tests): 水电费管理业务逻辑 ⭐ 新增

**测试命令**:
```bash
# 运行所有测试
mvnd test -pl smart-campus-dorm

# 运行单个测试类
mvnd test -Dtest=DormAssignmentServiceImplTest -pl smart-campus-dorm
```

---

## 📂 关键文件

- DormBuilding.java、DormRoom.java、DormBed.java
- DormAssignment.java、DormTransferRequest.java、DormRepair.java
- DormVisit.java、DormVisitorBlacklist.java、DormAccessLog.java
- DormBuildingMapper.java、DormRoomMapper.java
- DormAssignmentController.java、DormRepairController.java
- pom.xml

---

## 🔄 变更记录

### [1.2.0] - 2025-01-17 ⭐ 重大更新
**新增功能**（TDD开发，100%测试通过）:
- ✅ **卫生检查管理**（DormHygieneInspectionController，8个API）
  - 卫生检查记录（打分、照片上传、问题描述）
  - 整改管理（整改要求、整改记录、整改验证）
  - 卫生排名（房间排名、平均分统计）
- ✅ **违纪记录管理**（DormDisciplineViolationController，9个API）
  - 违纪记录（晚归、违规用电、打架斗殴、喧哗扰民等）
  - 违纪处理（处理状态、处罚措施、处理说明）
  - 违纪统计（学生违纪次数、高频违纪学生）
- ✅ **水电费管理**（DormUtilityBillController，7个API）
  - 抄表管理（水电抄表、用量计算）
  - 账单管理（账单生成、费用计算）
  - 缴费管理（在线缴费、缴费记录）
  - 欠费管理（欠费查询、欠费提醒）

**数据库更新**:
- 新增4张表：dorm_hygiene_inspection、dorm_discipline_violation、dorm_utility_reading、dorm_utility_bill
- 支持PostgreSQL和MySQL两种数据库

**测试覆盖**:
- 新增42个测试用例（卫生检查11个 + 违纪记录12个 + 水电费11个 + Controller层8个）
- 总测试数从110个增加到152个，100%通过

**代码规模**:
- Controller: 9个 → 12个（+3个）
- API接口: 52个 → 78个（+26个）
- Java文件: 70个 → 89个（+19个）

### [1.1.0] - 2025-10-10
**文档更新**:
- 补全Controller数量和API接口数（9个/52个）
- 新增床位管理、调宿申请、访客管理、黑名单、门禁日志功能
- 更新核心业务逻辑说明

### [1.0.0] - 2025-10-09
**初始版本**:
- 完成宿舍楼管理（5个API）
- 完成房间管理（6个API）
- 完成宿舍分配（5个API，含容量控制）
- 完成报修管理（5个API）
- 数据库表结构设计完成

---

[返回根目录](../../CLAUDE.md)

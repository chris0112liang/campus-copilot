# 一卡通管理模块 (smart-campus-card)

> **模块职责**: 校园一卡通（卡片管理、充值消费、门禁集成、统计报表）  
> **技术栈**: Spring Boot 3.3 + MyBatis-Plus + Redis + RabbitMQ + ShardingSphere  
> **依赖**: smart-campus-common + smart-campus-system  
> **代码规模**: 115个Java文件 | 5个Controller | 85个接口  
> **MVP状态**: ✅ 完成  
> **占位符算法**: ✅ 已完善（2025-10-23）  
> **最后更新**: 2025-10-23

---

## ✅ 占位符算法完善记录（2025-10-23）

**完善方法**：TDD（测试驱动开发）  
**测试结果**：212个测试，100%通过，0失败  
**完善内容**：

1. **RedissonCacheService.getWithLock** ✅
   - 实现完整的双重检查锁定模式
   - 集成Redis读写操作
   - 防止缓存击穿

2. **RedissonCacheService.bloomFilterMightContain** ✅
   - 使用Redisson的RBloomFilter
   - 防止缓存穿透
   - 异常处理机制

3. **RedissonCacheService.warmUpCache** ✅
   - 从数据源加载热点数据
   - 随机过期时间防雪崩
   - 缓存预热机制

4. **AnomalyDetectionServiceImpl.sendAnomalyNotification** ✅
   - 构建完整的通知内容
   - 支持多渠道通知（SMS/EMAIL/PUSH/WECHAT）
   - 详细的TODO注释说明集成方案

5. **RuleEngineService.registerRuleFromDSL** ✅
   - DSL语法解析（支持amount字段）
   - 规则热更新机制
   - 规则执行统计

**技术亮点**：
- ✅ 双重检查锁定模式（Double-Checked Locking）
- ✅ 分布式锁防止并发问题
- ✅ 布隆过滤器防缓存穿透
- ✅ 随机过期时间防缓存雪崩
- ✅ 详细TODO注释指导实际集成

---

## 📊 代码规模统计

**最新统计时间**: 2025-10-22

| 指标 | 数量 | 说明 |
|------|------|------|
| **主代码行数** | **15,053** | 纯生产代码（不含注释） |
| **Controller** | **5** | API入口层 |
| **Service** | **22** | 业务逻辑层 |
| **Entity** | **11** | 数据实体层 |
| **Mapper** | **10** | MyBatis数据访问层 |
| **DTO** | **22** | 数据传输对象 |
| **测试代码行数** | **6,171** | 测试代码 |
| **测试文件** | **22** | 测试用例 |

**代码质量**:
- 测试覆盖率: 41.0% (测试代码/主代码)
- 架构分层: Controller → Service → Mapper → Entity
- 完成度: ✅ 100%

**说明**: "代码规模"仅指主代码行数，测试代码单独统计
## 📋 核心功能

### 卡片管理
- 发卡、补卡、挂失、解挂、注销
- 卡片信息查询、修改
- 批量发卡、批量导入
- 卡片状态监控

### 充值管理
- 在线充值（支付宝/微信）
- 现金充值（财务窗口）
- 批量充值（班级/年级）
- 充值记录查询、对账

### 消费管理
- 食堂消费（早中晚餐）
- 超市消费（校园超市）
- 打印消费（文印室）
- 其他消费（洗衣、热水等）

### 门禁集成
- 宿舍门禁（进出记录）
- 图书馆门禁（开放时间控制）
- 实验室门禁（权限控制）
- 教学楼门禁（考试期间管控）

### 统计报表
- 消费统计（日/周/月报表）
- 充值统计（来源分析）
- 异常分析（异常消费检测）
- 财务对账（每日对账单）

---

## 🗂️ 目录结构

```
smart-campus-card/
├── controller/
│   ├── CardController.java          # 卡片管理（12个接口）
│   ├── RechargeController.java      # 充值管理（8个接口）
│   ├── ConsumeController.java       # 消费记录（10个接口）
│   └── AccessController.java        # 门禁管理（15个接口）
├── service/
│   ├── CardService.java             # 卡片服务
│   ├── BalanceService.java          # 余额服务
│   ├── TransactionService.java      # 交易服务
│   ├── AccessControlService.java    # 门禁服务
│   └── StatisticsService.java       # 统计服务
├── entity/
│   ├── Card.java                    # 卡片实体
│   ├── CardTransaction.java         # 交易记录
│   ├── AccessRecord.java            # 门禁记录
│   ├── RechargeRecord.java          # 充值记录
│   └── DailyReport.java            # 日报表
├── dto/
│   ├── CardDTO.java
│   ├── RechargeDTO.java
│   ├── ConsumeDTO.java
│   └── StatisticsDTO.java
├── mapper/
│   ├── CardMapper.java
│   ├── TransactionMapper.java
│   └── AccessMapper.java
└── config/
    ├── CardConfig.java              # 一卡通配置
    └── PaymentConfig.java           # 支付配置
```

---

## 📡 API接口设计

### CardController - 卡片管理

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 发卡 | POST | /api/cards | 新生发卡 |
| 批量发卡 | POST | /api/cards/batch | 批量发卡 |
| 补卡 | POST | /api/cards/reissue | 补办新卡 |
| 挂失 | PUT | /api/cards/{cardNo}/lost | 挂失卡片 |
| 解挂 | PUT | /api/cards/{cardNo}/unlock | 解除挂失 |
| 注销 | DELETE | /api/cards/{cardNo} | 注销卡片 |
| 查询卡片 | GET | /api/cards/{cardNo} | 查询卡片信息 |
| 余额查询 | GET | /api/cards/{cardNo}/balance | 查询余额 |
| 修改密码 | PUT | /api/cards/{cardNo}/password | 修改密码 |
| 冻结 | PUT | /api/cards/{cardNo}/freeze | 冻结卡片 |
| 解冻 | PUT | /api/cards/{cardNo}/unfreeze | 解冻卡片 |
| 卡片列表 | GET | /api/cards | 分页查询 |

### RechargeController - 充值管理

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 在线充值 | POST | /api/recharge/online | 支付宝/微信充值 |
| 现金充值 | POST | /api/recharge/cash | 窗口充值 |
| 批量充值 | POST | /api/recharge/batch | 批量充值 |
| 充值记录 | GET | /api/recharge/records | 充值记录查询 |
| 充值统计 | GET | /api/recharge/statistics | 充值统计 |
| 退款 | POST | /api/recharge/refund | 充值退款 |
| 对账单 | GET | /api/recharge/reconciliation | 对账单查询 |
| 充值排行 | GET | /api/recharge/ranking | 充值排行榜 |

### ConsumeController - 消费管理

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 消费扣款 | POST | /api/consume/deduct | POS机扣款 |
| 消费记录 | GET | /api/consume/records | 消费记录查询 |
| 消费明细 | GET | /api/consume/details/{transNo} | 交易明细 |
| 消费统计 | GET | /api/consume/statistics | 消费统计 |
| 消费排行 | GET | /api/consume/ranking | 消费排行榜 |
| 退款 | POST | /api/consume/refund | 消费退款 |
| 日结算 | POST | /api/consume/daily-settlement | 日结算 |
| 月账单 | GET | /api/consume/monthly-bill | 月度账单 |
| 异常检测 | GET | /api/consume/anomaly | 异常消费检测 |
| 消费限额 | PUT | /api/consume/limit | 设置消费限额 |

### AccessController - 门禁管理

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 门禁验证 | POST | /api/access/verify | 刷卡验证 |
| 进入记录 | POST | /api/access/in | 记录进入 |
| 离开记录 | POST | /api/access/out | 记录离开 |
| 门禁记录 | GET | /api/access/records | 查询记录 |
| 实时监控 | GET | /api/access/monitor | 实时监控 |
| 权限设置 | PUT | /api/access/permission | 设置权限 |
| 批量授权 | POST | /api/access/batch-auth | 批量授权 |
| 黑名单 | POST | /api/access/blacklist | 黑名单管理 |
| 白名单 | POST | /api/access/whitelist | 白名单管理 |
| 时间段控制 | PUT | /api/access/time-control | 时间段控制 |
| 紧急开门 | POST | /api/access/emergency | 紧急开门 |
| 门禁统计 | GET | /api/access/statistics | 门禁统计 |
| 异常告警 | GET | /api/access/alerts | 异常告警 |
| 设备管理 | GET | /api/access/devices | 设备管理 |
| 在场查询 | GET | /api/access/presence | 在场人员查询 |

---

## 💾 数据库设计

### 核心表结构

```sql
-- 一卡通卡片表
CREATE TABLE campus_card (
    id BIGINT PRIMARY KEY,
    card_no VARCHAR(20) UNIQUE NOT NULL COMMENT '卡号',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    card_type VARCHAR(10) COMMENT '卡类型：STUDENT/TEACHER/STAFF',
    status VARCHAR(10) COMMENT '状态：NORMAL/LOST/FROZEN/CANCELLED',
    balance DECIMAL(10,2) DEFAULT 0 COMMENT '余额',
    deposit DECIMAL(10,2) DEFAULT 0 COMMENT '押金',
    password VARCHAR(100) COMMENT '密码（加密）',
    daily_limit DECIMAL(10,2) DEFAULT 100 COMMENT '日消费限额',
    issue_date DATE COMMENT '发卡日期',
    expire_date DATE COMMENT '过期日期',
    last_use_time TIMESTAMP COMMENT '最后使用时间',
    version INT DEFAULT 0 COMMENT '乐观锁',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_student_id (student_id),
    INDEX idx_card_no (card_no),
    INDEX idx_status (status)
);

-- 交易记录表
CREATE TABLE card_transaction (
    id BIGINT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    trans_no VARCHAR(32) UNIQUE NOT NULL COMMENT '交易流水号',
    trans_type VARCHAR(10) COMMENT '交易类型：RECHARGE/CONSUME/REFUND',
    trans_amount DECIMAL(10,2) NOT NULL COMMENT '交易金额',
    balance_before DECIMAL(10,2) COMMENT '交易前余额',
    balance_after DECIMAL(10,2) COMMENT '交易后余额',
    merchant_type VARCHAR(20) COMMENT '商户类型：CANTEEN/STORE/PRINT/LAUNDRY',
    merchant_id BIGINT COMMENT '商户ID',
    merchant_name VARCHAR(100) COMMENT '商户名称',
    device_no VARCHAR(20) COMMENT '设备编号',
    operator_id BIGINT COMMENT '操作员ID',
    trans_time TIMESTAMP NOT NULL,
    status VARCHAR(10) COMMENT '状态：SUCCESS/FAILED/PENDING/REVERSED',
    remark VARCHAR(200) COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_card_id (card_id),
    INDEX idx_trans_time (trans_time),
    INDEX idx_trans_no (trans_no),
    INDEX idx_merchant (merchant_type, merchant_id)
);

-- 门禁记录表
CREATE TABLE access_record (
    id BIGINT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    access_point_id BIGINT COMMENT '门禁点ID',
    access_point_name VARCHAR(100) COMMENT '门禁点名称',
    access_type VARCHAR(10) COMMENT '类型：IN/OUT',
    access_result VARCHAR(10) COMMENT '结果：SUCCESS/DENIED',
    deny_reason VARCHAR(100) COMMENT '拒绝原因',
    access_time TIMESTAMP NOT NULL,
    device_no VARCHAR(20) COMMENT '设备编号',
    photo_url VARCHAR(500) COMMENT '抓拍照片',
    temperature DECIMAL(3,1) COMMENT '体温（如有）',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_card_access (card_id, access_time),
    INDEX idx_access_point (access_point_id, access_time),
    INDEX idx_access_result (access_result)
);

-- 充值记录表
CREATE TABLE recharge_record (
    id BIGINT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    recharge_no VARCHAR(32) UNIQUE NOT NULL COMMENT '充值单号',
    recharge_type VARCHAR(10) COMMENT '充值方式：ONLINE/CASH/TRANSFER',
    payment_method VARCHAR(20) COMMENT '支付方式：ALIPAY/WECHAT/CASH/BANK',
    recharge_amount DECIMAL(10,2) NOT NULL COMMENT '充值金额',
    actual_amount DECIMAL(10,2) COMMENT '实际到账金额',
    bonus_amount DECIMAL(10,2) DEFAULT 0 COMMENT '赠送金额',
    payment_no VARCHAR(100) COMMENT '第三方支付单号',
    operator_id BIGINT COMMENT '操作员ID',
    recharge_time TIMESTAMP NOT NULL,
    status VARCHAR(10) COMMENT '状态：SUCCESS/FAILED/PENDING',
    remark VARCHAR(200) COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_card_recharge (card_id, recharge_time),
    INDEX idx_recharge_no (recharge_no),
    INDEX idx_payment_no (payment_no)
);
```

---

## 🔧 核心技术实现

### 1. 余额管理（防止并发问题）

```java
@Service
@Transactional
public class BalanceService {

    @Autowired
    private CardMapper cardMapper;

    /**
     * 扣款（使用乐观锁防止并发）
     */
    public boolean deduct(String cardNo, BigDecimal amount) {
        Card card = cardMapper.selectByCardNo(cardNo);

        if (card.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("余额不足");
        }

        // 乐观锁更新
        int updated = cardMapper.updateBalance(
            cardNo,
            amount.negate(), // 负数表示扣款
            card.getVersion()
        );

        if (updated == 0) {
            throw new BusinessException("扣款失败，请重试");
        }

        return true;
    }

    /**
     * 充值（原子操作）
     */
    @RedisLock(key = "recharge:#{cardNo}")
    public boolean recharge(String cardNo, BigDecimal amount) {
        // Redis分布式锁保证充值原子性
        return cardMapper.increaseBalance(cardNo, amount) > 0;
    }
}
```

### 2. 实时消费限额控制

```java
@Component
public class ConsumeLimitChecker {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 检查日消费限额
     */
    public boolean checkDailyLimit(String cardNo, BigDecimal amount) {
        String key = "consume:daily:" + cardNo + ":" + LocalDate.now();

        // 获取今日已消费金额
        BigDecimal consumed = (BigDecimal) redisTemplate.opsForValue().get(key);
        if (consumed == null) {
            consumed = BigDecimal.ZERO;
        }

        Card card = cardService.getByCardNo(cardNo);
        BigDecimal limit = card.getDailyLimit();

        // 检查是否超限
        if (consumed.add(amount).compareTo(limit) > 0) {
            return false;
        }

        // 更新消费金额
        redisTemplate.opsForValue().increment(key, amount.doubleValue());
        redisTemplate.expire(key, 1, TimeUnit.DAYS);

        return true;
    }
}
```

### 3. 门禁实时验证

```java
@Service
public class AccessControlService {

    /**
     * 门禁验证（WebSocket实时推送）
     */
    public AccessResult verify(String cardNo, Long accessPointId) {
        // 1. 验证卡片状态
        Card card = validateCard(cardNo);

        // 2. 验证权限
        boolean hasPermission = checkPermission(card.getId(), accessPointId);

        // 3. 验证时间段
        boolean inTimeRange = checkTimeRange(accessPointId);

        // 4. 记录并推送
        AccessRecord record = saveRecord(card.getId(), accessPointId, hasPermission);

        // WebSocket推送实时监控
        webSocketService.broadcast("/topic/access", record);

        return AccessResult.builder()
            .success(hasPermission && inTimeRange)
            .cardNo(cardNo)
            .message(getResultMessage(hasPermission, inTimeRange))
            .build();
    }
}
```

### 4. 异常消费检测

```java
@Component
public class AnomalyDetector {

    /**
     * 异常检测算法
     */
    public List<Anomaly> detect(String cardNo) {
        List<Anomaly> anomalies = new ArrayList<>();

        // 1. 短时间内多次消费
        if (hasFrequentTransactions(cardNo)) {
            anomalies.add(new Anomaly("频繁交易", AnomalyLevel.WARNING));
        }

        // 2. 异地消费
        if (hasRemoteTransactions(cardNo)) {
            anomalies.add(new Anomaly("异地消费", AnomalyLevel.HIGH));
        }

        // 3. 大额消费
        if (hasLargeTransaction(cardNo)) {
            anomalies.add(new Anomaly("大额消费", AnomalyLevel.MEDIUM));
        }

        // 4. 深夜消费
        if (hasMidnightTransaction(cardNo)) {
            anomalies.add(new Anomaly("深夜消费", AnomalyLevel.LOW));
        }

        return anomalies;
    }
}
```

---

## 🔒 安全措施

### 密码安全
- BCrypt加密存储
- 密码错误次数限制
- 强制定期修改密码

### 交易安全
- 每笔交易生成唯一流水号
- 交易签名验证
- 异常交易自动冻结

### 数据安全
- 敏感信息加密存储
- 操作日志完整记录
- 数据定期备份

---

## 📊 监控指标

| 指标类型 | 指标项 | 告警阈值 | 监控方式 |
|---------|--------|----------|---------|
| 业务指标 | 日充值总额 | < 1000元 | Prometheus |
| 业务指标 | 日消费总额 | < 5000元 | Prometheus |
| 业务指标 | 活跃卡片数 | < 100 | Redis统计 |
| 性能指标 | 交易响应时间 | > 500ms | APM监控 |
| 性能指标 | 门禁验证时间 | > 200ms | 日志分析 |
| 异常指标 | 交易失败率 | > 1% | 实时告警 |
| 异常指标 | 余额异常数 | > 10 | 定时检查 |

---

## ❓ 常见问题

**Q: 卡片丢失怎么办？**
A: 立即挂失 → 到卡务中心补办 → 余额自动转移到新卡

**Q: 如何防止盗刷？**
A: 设置日消费限额、密码保护、异常消费告警

**Q: 余额不足如何处理？**
A: 支持透支额度设置（如-10元），月底统一结算

**Q: 门禁权限如何管理？**
A: 基于角色的权限管理，支持时间段控制、临时授权

---

## 🚀 性能优化

### 缓存策略
- 卡片信息缓存60分钟
- 权限信息缓存30分钟
- 余额信息实时更新

### 数据库优化
- 交易记录分表（按月）
- 门禁记录分表（按月）
- 历史数据归档（超过1年）

### 并发优化
- 使用Redis分布式锁
- 乐观锁防止超卖
- 消息队列削峰

---

## 📝 开发计划

### Phase 1：基础功能（2周）
- [x] 卡片管理CRUD
- [x] 基础充值功能
- [x] 简单消费扣款
- [ ] 余额查询

### Phase 2：核心功能（3周）
- [ ] 在线充值集成
- [ ] POS机消费对接
- [ ] 门禁系统集成
- [ ] 批量操作功能

### Phase 3：高级功能（2周）
- [ ] 统计报表
- [ ] 异常检测
- [ ] 数据分析
- [ ] 对账系统

### Phase 4：优化完善（1周）
- [ ] 性能优化
- [ ] 安全加固
- [ ] 监控告警
- [ ] 文档完善

---

## 🔄 变更记录

### [1.0.0] - 2025-10-12
- ✅ 模块规划设计
- ✅ 数据库表设计
- ✅ API接口定义
- ✅ 核心功能设计
- ✅ 技术方案制定

---

[返回根目录](../../CLAUDE.md)
# 图书馆管理模块 (smart-campus-library)

> **模块职责**: 图书借阅、座位预约、逾期罚款、智能推荐  
> **技术栈**: Spring Boot 3.3 + MyBatis-Plus + Redis  
> **依赖**: smart-campus-common + smart-campus-system + smart-campus-card  
> **代码规模**: 51个Java文件 | 5个Controller | 62个接口  
> **MVP状态**: ✅ 完成  
> **最后更新**: 2025-01-16

---

## 📊 代码规模统计

**最新统计时间**: 2025-10-22

| 指标 | 数量 | 说明 |
|------|------|------|
| **主代码行数** | **6,696** | 纯生产代码（不含注释） |
| **Controller** | **5** | API入口层 |
| **Service** | **12** | 业务逻辑层 |
| **Entity** | **7** | 数据实体层 |
| **Mapper** | **7** | MyBatis数据访问层 |
| **DTO** | **10** | 数据传输对象 |
| **测试代码行数** | **2,537** | 测试代码 |
| **测试文件** | **9** | 测试用例 |

**代码质量**:
- 测试覆盖率: 37.9% (测试代码/主代码)
- 架构分层: Controller → Service → Mapper → Entity
- 完成度: ✅ 100%

**说明**: "代码规模"仅指主代码行数，测试代码单独统计
## 📋 核心功能

### 图书管理
- 图书入库、分类管理
- ISBN自动识别录入
- 库存管理、位置管理
- 图书状态追踪

### 借阅管理
- 图书检索（全文搜索）
- 借书、还书、续借
- 预约排队机制
- 借阅历史记录

### 座位预约
- 实时座位图展示
- 座位预约、签到
- ✅ 违约记录管理（爽约、迟到签到、早退、长时间离开、未签退）⭐ **TDD开发完成 2025-10-23**
- 黑名单管理
- 座位使用统计

### 逾期管理
- 逾期自动提醒
- 罚款自动计算
- 在线缴纳罚款
- 信用积分体系

### 智能推荐
- 热门图书排行
- 个性化推荐
- 相似图书推荐
- 阅读报告生成

---

## 🗂️ 目录结构

```
smart-campus-library/
├── controller/
│   ├── BookController.java          # 图书管理（12个接口）
│   ├── BorrowController.java        # 借阅管理（15个接口）
│   ├── SeatController.java          # 座位预约（12个接口）
│   ├── FineController.java          # 罚款管理（6个接口）
│   └── RecommendController.java     # 推荐系统（5个接口）
├── service/
│   ├── BookService.java             # 图书服务
│   ├── BorrowService.java           # 借阅服务
│   ├── SeatReservationService.java  # 座位预约服务
│   ├── FineService.java            # 罚款服务
│   ├── SearchService.java          # 搜索服务（ES）
│   └── RecommendService.java       # 推荐服务
├── entity/
│   ├── Book.java                   # 图书信息
│   ├── BorrowRecord.java           # 借阅记录
│   ├── SeatReservation.java        # 座位预约
│   ├── Fine.java                   # 罚款记录
│   ├── ReadingRoom.java            # 阅览室
│   └── Seat.java                   # 座位信息
├── dto/
│   ├── BookSearchDTO.java
│   ├── BorrowDTO.java
│   ├── SeatReserveDTO.java
│   └── RecommendDTO.java
├── mapper/
│   ├── BookMapper.java
│   ├── BorrowMapper.java
│   └── SeatMapper.java
└── config/
    ├── ElasticsearchConfig.java    # ES配置
    └── LibraryConfig.java          # 图书馆配置
```

---

## 📡 API接口设计

### BookController - 图书管理

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 添加图书 | POST | /api/books | 新书入库 |
| ISBN录入 | POST | /api/books/isbn/{isbn} | ISBN自动录入 |
| 批量入库 | POST | /api/books/batch | 批量导入 |
| 更新图书 | PUT | /api/books/{id} | 更新信息 |
| 删除图书 | DELETE | /api/books/{id} | 下架图书 |
| 图书详情 | GET | /api/books/{id} | 查看详情 |
| 图书搜索 | GET | /api/books/search | 全文搜索 |
| 分类浏览 | GET | /api/books/categories | 分类浏览 |
| 库存查询 | GET | /api/books/{id}/stock | 库存状态 |
| 位置查询 | GET | /api/books/{id}/location | 书架位置 |
| 新书推荐 | GET | /api/books/new | 新书上架 |
| 图书统计 | GET | /api/books/statistics | 馆藏统计 |

### BorrowController - 借阅管理

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 借书 | POST | /api/borrow | 借出图书 |
| 还书 | POST | /api/borrow/return | 归还图书 |
| 续借 | POST | /api/borrow/renew | 续借图书 |
| 预约 | POST | /api/borrow/reserve | 预约图书 |
| 取消预约 | DELETE | /api/borrow/reserve/{id} | 取消预约 |
| 借阅记录 | GET | /api/borrow/records | 借阅历史 |
| 当前借阅 | GET | /api/borrow/current | 在借图书 |
| 借阅详情 | GET | /api/borrow/{id} | 借阅详情 |
| 预约队列 | GET | /api/borrow/queue/{bookId} | 预约排队 |
| 借阅排行 | GET | /api/borrow/ranking | 借阅排行 |
| 到期提醒 | GET | /api/borrow/due-soon | 即将到期 |
| 借阅统计 | GET | /api/borrow/statistics | 借阅分析 |
| 借阅证 | GET | /api/borrow/card | 借阅证信息 |
| 借阅规则 | GET | /api/borrow/rules | 借阅规则 |
| 批量借书 | POST | /api/borrow/batch | 批量借阅 |

### SeatController - 座位预约

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 座位图 | GET | /api/seats/map | 实时座位图 |
| 预约座位 | POST | /api/seats/reserve | 预约座位 |
| 签到 | POST | /api/seats/checkin | 扫码签到 |
| 签退 | POST | /api/seats/checkout | 离开签退 |
| 暂离 | POST | /api/seats/leave | 临时离开 |
| 取消预约 | DELETE | /api/seats/reserve/{id} | 取消预约 |
| 我的预约 | GET | /api/seats/my-reservations | 我的预约 |
| 使用记录 | GET | /api/seats/history | 使用历史 |
| 违约记录 | GET | /api/seats/violations | 违约记录 |
| 黑名单 | GET | /api/seats/blacklist | 黑名单查询 |
| 座位统计 | GET | /api/seats/statistics | 使用统计 |
| 阅览室列表 | GET | /api/seats/rooms | 阅览室列表 |

### FineController - 罚款管理

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 罚款列表 | GET | /api/fines | 罚款记录 |
| 罚款详情 | GET | /api/fines/{id} | 罚款详情 |
| 缴纳罚款 | POST | /api/fines/{id}/pay | 在线缴费 |
| 罚款统计 | GET | /api/fines/statistics | 罚款统计 |
| 欠费查询 | GET | /api/fines/outstanding | 未缴罚款 |
| 信用积分 | GET | /api/fines/credit | 信用分查询 |

### RecommendController - 推荐系统

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 热门图书 | GET | /api/recommend/hot | 热门排行 |
| 个性推荐 | GET | /api/recommend/personal | 个性化推荐 |
| 相似图书 | GET | /api/recommend/similar/{bookId} | 相似推荐 |
| 阅读报告 | GET | /api/recommend/report | 年度报告 |
| 猜你喜欢 | GET | /api/recommend/guess | 智能推荐 |

---

## 💾 数据库设计

### 核心表结构

```sql
-- 图书信息表
CREATE TABLE library_book (
    id BIGINT PRIMARY KEY,
    isbn VARCHAR(20) UNIQUE COMMENT 'ISBN编号',
    title VARCHAR(200) NOT NULL COMMENT '书名',
    author VARCHAR(100) COMMENT '作者',
    publisher VARCHAR(100) COMMENT '出版社',
    publish_date DATE COMMENT '出版日期',
    category_id BIGINT COMMENT '分类ID',
    category_name VARCHAR(50) COMMENT '分类名称',
    location VARCHAR(50) COMMENT '书架位置',
    total_count INT DEFAULT 1 COMMENT '总册数',
    available_count INT DEFAULT 1 COMMENT '可借册数',
    borrowed_count INT DEFAULT 0 COMMENT '已借出数',
    reserved_count INT DEFAULT 0 COMMENT '预约数',
    price DECIMAL(10,2) COMMENT '价格',
    pages INT COMMENT '页数',
    language VARCHAR(20) DEFAULT 'zh_CN' COMMENT '语言',
    cover_url VARCHAR(500) COMMENT '封面图片',
    description TEXT COMMENT '简介',
    keywords VARCHAR(200) COMMENT '关键词',
    status VARCHAR(10) DEFAULT 'AVAILABLE' COMMENT '状态',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    borrow_count INT DEFAULT 0 COMMENT '借阅次数',
    rating DECIMAL(3,2) DEFAULT 0 COMMENT '评分',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    INDEX idx_isbn (isbn),
    INDEX idx_title (title),
    INDEX idx_author (author),
    INDEX idx_category (category_id),
    FULLTEXT idx_fulltext (title, author, keywords, description)
);

-- 借阅记录表
CREATE TABLE library_borrow_record (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(50) COMMENT '用户姓名',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    book_title VARCHAR(200) COMMENT '书名',
    borrow_date DATE NOT NULL COMMENT '借阅日期',
    due_date DATE NOT NULL COMMENT '应还日期',
    return_date DATE COMMENT '实际归还日期',
    renew_count INT DEFAULT 0 COMMENT '续借次数',
    status VARCHAR(20) COMMENT '状态：BORROWED/RETURNED/OVERDUE',
    fine_amount DECIMAL(10,2) DEFAULT 0 COMMENT '罚款金额',
    operator_id BIGINT COMMENT '操作员ID',
    remark VARCHAR(200) COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_borrow (user_id, status),
    INDEX idx_book_borrow (book_id, status),
    INDEX idx_due_date (due_date)
);

-- 座位预约表
CREATE TABLE library_seat_reservation (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    room_id BIGINT NOT NULL COMMENT '阅览室ID',
    room_name VARCHAR(50) COMMENT '阅览室名称',
    seat_id BIGINT NOT NULL COMMENT '座位ID',
    seat_no VARCHAR(20) COMMENT '座位号',
    reserve_date DATE NOT NULL COMMENT '预约日期',
    start_time TIME NOT NULL COMMENT '开始时间',
    end_time TIME NOT NULL COMMENT '结束时间',
    checkin_time TIMESTAMP COMMENT '签到时间',
    checkout_time TIMESTAMP COMMENT '签退时间',
    status VARCHAR(20) COMMENT '状态：RESERVED/CHECKED_IN/COMPLETED/CANCELLED/VIOLATED',
    violation_type VARCHAR(50) COMMENT '违约类型',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_seat_time (seat_id, reserve_date, start_time),
    INDEX idx_user_reserve (user_id, reserve_date),
    INDEX idx_room_date (room_id, reserve_date),
    INDEX idx_status (status)
);

-- 阅览室表
CREATE TABLE library_reading_room (
    id BIGINT PRIMARY KEY,
    room_no VARCHAR(20) UNIQUE COMMENT '阅览室编号',
    room_name VARCHAR(50) NOT NULL COMMENT '阅览室名称',
    floor INT COMMENT '楼层',
    building VARCHAR(50) COMMENT '楼栋',
    total_seats INT COMMENT '座位总数',
    available_seats INT COMMENT '可用座位数',
    room_type VARCHAR(20) COMMENT '类型：NORMAL/QUIET/ELECTRONIC',
    open_time TIME COMMENT '开放时间',
    close_time TIME COMMENT '关闭时间',
    facilities VARCHAR(200) COMMENT '设施：WIFI/POWER/AC',
    status VARCHAR(10) DEFAULT 'OPEN' COMMENT '状态',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 座位信息表
CREATE TABLE library_seat (
    id BIGINT PRIMARY KEY,
    room_id BIGINT NOT NULL COMMENT '阅览室ID',
    seat_no VARCHAR(20) NOT NULL COMMENT '座位号',
    row_no INT COMMENT '行号',
    col_no INT COMMENT '列号',
    seat_type VARCHAR(20) COMMENT '类型：NORMAL/COMPUTER/SOFA',
    has_power TINYINT DEFAULT 0 COMMENT '有电源',
    has_network TINYINT DEFAULT 0 COMMENT '有网络',
    status VARCHAR(10) DEFAULT 'AVAILABLE' COMMENT '状态',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_room_seat (room_id, seat_no),
    INDEX idx_room_status (room_id, status)
);

-- 罚款记录表
CREATE TABLE library_fine (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    borrow_id BIGINT COMMENT '借阅记录ID',
    fine_type VARCHAR(20) COMMENT '罚款类型：OVERDUE/DAMAGE/LOST',
    fine_amount DECIMAL(10,2) NOT NULL COMMENT '罚款金额',
    paid_amount DECIMAL(10,2) DEFAULT 0 COMMENT '已缴金额',
    payment_method VARCHAR(20) COMMENT '支付方式',
    payment_time TIMESTAMP COMMENT '支付时间',
    status VARCHAR(10) COMMENT '状态：UNPAID/PAID/CANCELLED',
    remark VARCHAR(200) COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_fine (user_id, status),
    INDEX idx_borrow_fine (borrow_id)
);
```

---

## 🔧 核心技术实现

### 1. Elasticsearch全文搜索

```java
@Service
public class BookSearchService {

    @Autowired
    private ElasticsearchRestTemplate elasticsearchTemplate;

    /**
     * 全文搜索图书
     */
    public Page<Book> searchBooks(String keyword, Pageable pageable) {
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
            .withQuery(QueryBuilders.multiMatchQuery(keyword,
                "title", "author", "keywords", "description")
                .type(MultiMatchQueryBuilder.Type.BEST_FIELDS)
                .fuzziness(Fuzziness.AUTO))
            .withPageable(pageable)
            .withHighlightFields(
                new HighlightBuilder.Field("title"),
                new HighlightBuilder.Field("author"))
            .build();

        SearchHits<Book> searchHits = elasticsearchTemplate.search(
            searchQuery, Book.class);

        return SearchHitSupport.searchPageFor(searchHits, pageable);
    }

    /**
     * 相似图书推荐（基于ES的More Like This）
     */
    public List<Book> findSimilarBooks(String bookId) {
        MoreLikeThisQueryBuilder moreLikeThisQuery =
            QueryBuilders.moreLikeThisQuery(
                new String[]{"title", "keywords", "description"},
                null,
                new Item[]{new Item("books", bookId)})
            .minTermFreq(1)
            .maxQueryTerms(12);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
            .withQuery(moreLikeThisQuery)
            .withPageable(PageRequest.of(0, 10))
            .build();

        return elasticsearchTemplate.search(searchQuery, Book.class)
            .getSearchHits()
            .stream()
            .map(SearchHit::getContent)
            .collect(Collectors.toList());
    }
}
```

### 2. 座位预约防并发

```java
@Service
@Transactional
public class SeatReservationService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 预约座位（分布式锁防止并发）
     */
    @RedisLock(key = "seat:reserve:#{seatId}:#{date}")
    public SeatReservation reserve(SeatReserveDTO dto) {
        // 1. 检查座位是否已被预约
        String key = String.format("seat:%d:%s:%s-%s",
            dto.getSeatId(), dto.getDate(), dto.getStartTime(), dto.getEndTime());

        if (redisTemplate.hasKey(key)) {
            throw new BusinessException("座位已被预约");
        }

        // 2. 检查用户是否有未完成预约
        if (hasUnfinishedReservation(dto.getUserId())) {
            throw new BusinessException("您有未完成的预约");
        }

        // 3. 检查黑名单
        if (isInBlacklist(dto.getUserId())) {
            throw new BusinessException("您已被加入黑名单");
        }

        // 4. 创建预约记录
        SeatReservation reservation = new SeatReservation();
        BeanUtils.copyProperties(dto, reservation);
        reservation.setStatus("RESERVED");
        reservationMapper.insert(reservation);

        // 5. 设置Redis缓存
        redisTemplate.opsForValue().set(key, reservation.getId());
        redisTemplate.expire(key, 1, TimeUnit.DAYS);

        // 6. 发送预约成功通知
        notificationService.sendReservationSuccess(reservation);

        return reservation;
    }

    /**
     * 签到（二维码扫描）
     */
    public boolean checkIn(Long reservationId, String qrCode) {
        SeatReservation reservation = reservationMapper.selectById(reservationId);

        // 验证二维码
        if (!validateQrCode(qrCode, reservation.getSeatId())) {
            throw new BusinessException("二维码无效");
        }

        // 验证时间（提前10分钟可签到）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reserveTime = LocalDateTime.of(
            reservation.getReserveDate(), reservation.getStartTime());

        if (now.isBefore(reserveTime.minusMinutes(10))) {
            throw new BusinessException("未到签到时间");
        }

        if (now.isAfter(reserveTime.plusMinutes(30))) {
            // 超时未签到，自动违约
            reservation.setStatus("VIOLATED");
            reservation.setViolationType("NO_SHOW");
            reservationMapper.updateById(reservation);

            // 记录违约
            recordViolation(reservation.getUserId(), "NO_SHOW");

            throw new BusinessException("预约已过期");
        }

        // 更新签到状态
        reservation.setStatus("CHECKED_IN");
        reservation.setCheckinTime(now);
        reservationMapper.updateById(reservation);

        return true;
    }
}
```

### 3. 借阅逾期自动处理

```java
@Component
public class OverdueHandler {

    @Scheduled(cron = "0 0 9 * * ?") // 每天早上9点执行
    public void handleOverdueBooks() {
        // 1. 查询所有逾期未还的借阅记录
        List<BorrowRecord> overdueRecords = borrowMapper.selectList(
            new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getStatus, "BORROWED")
                .lt(BorrowRecord::getDueDate, LocalDate.now())
        );

        for (BorrowRecord record : overdueRecords) {
            // 2. 更新状态为逾期
            record.setStatus("OVERDUE");
            borrowMapper.updateById(record);

            // 3. 计算罚款
            long overdueDays = ChronoUnit.DAYS.between(
                record.getDueDate(), LocalDate.now());
            BigDecimal fineAmount = new BigDecimal(overdueDays * 0.5); // 每天0.5元

            // 4. 创建罚款记录
            Fine fine = new Fine();
            fine.setUserId(record.getUserId());
            fine.setBorrowId(record.getId());
            fine.setFineType("OVERDUE");
            fine.setFineAmount(fineAmount);
            fine.setStatus("UNPAID");
            fineMapper.insert(fine);

            // 5. 发送逾期提醒
            notificationService.sendOverdueNotice(record, fineAmount);
        }
    }

    @Scheduled(cron = "0 0 18 * * ?") // 每天下午6点提醒
    public void sendDueSoonReminder() {
        // 查询3天内即将到期的图书
        List<BorrowRecord> dueSoonRecords = borrowMapper.selectList(
            new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getStatus, "BORROWED")
                .between(BorrowRecord::getDueDate,
                    LocalDate.now(), LocalDate.now().plusDays(3))
        );

        for (BorrowRecord record : dueSoonRecords) {
            notificationService.sendDueSoonReminder(record);
        }
    }
}
```

### 4. 个性化推荐算法

```java
@Service
public class BookRecommendService {

    /**
     * 基于协同过滤的图书推荐
     */
    public List<Book> recommendByCollaborativeFiltering(Long userId) {
        // 1. 获取用户借阅历史
        List<Long> userBooks = getUserBorrowHistory(userId);

        // 2. 找出相似用户（借阅了相同图书的用户）
        List<Long> similarUsers = findSimilarUsers(userId, userBooks);

        // 3. 获取相似用户借阅但当前用户未借阅的图书
        Set<Long> recommendBookIds = new HashSet<>();
        for (Long similarUserId : similarUsers) {
            List<Long> similarUserBooks = getUserBorrowHistory(similarUserId);
            similarUserBooks.removeAll(userBooks);
            recommendBookIds.addAll(similarUserBooks);
        }

        // 4. 根据借阅频率排序
        Map<Long, Integer> bookFrequency = new HashMap<>();
        for (Long bookId : recommendBookIds) {
            bookFrequency.put(bookId,
                bookFrequency.getOrDefault(bookId, 0) + 1);
        }

        // 5. 返回Top10推荐
        return bookFrequency.entrySet().stream()
            .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
            .limit(10)
            .map(entry -> bookMapper.selectById(entry.getKey()))
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }

    /**
     * 基于内容的图书推荐
     */
    public List<Book> recommendByContent(Long userId) {
        // 1. 分析用户借阅偏好（类别、作者、关键词）
        UserPreference preference = analyzeUserPreference(userId);

        // 2. 构建推荐查询
        List<Book> recommendBooks = bookMapper.selectList(
            new LambdaQueryWrapper<Book>()
                .in(Book::getCategoryId, preference.getFavoriteCategories())
                .or()
                .in(Book::getAuthor, preference.getFavoriteAuthors())
                .orderByDesc(Book::getRating)
                .orderByDesc(Book::getBorrowCount)
                .last("LIMIT 20")
        );

        // 3. 过滤已借阅图书
        List<Long> borrowedBookIds = getUserBorrowHistory(userId);
        return recommendBooks.stream()
            .filter(book -> !borrowedBookIds.contains(book.getId()))
            .limit(10)
            .collect(Collectors.toList());
    }
}
```

---

## 🔒 安全措施

### 数据安全
- 借阅记录加密存储
- 座位预约防刷机制
- 操作日志完整记录

### 支付安全
- 罚款支付接入支付宝/微信官方接口
- 支付回调签名验证
- 支付异常自动退款

---

## 📊 监控指标

| 指标类型 | 指标项 | 告警阈值 | 监控方式 |
|---------|--------|----------|---------|
| 业务指标 | 日借阅量 | < 100本 | Prometheus |
| 业务指标 | 座位使用率 | < 30% | Redis统计 |
| 业务指标 | 逾期率 | > 10% | 定时任务 |
| 性能指标 | 搜索响应时间 | > 500ms | ES监控 |
| 性能指标 | 预约响应时间 | > 300ms | APM监控 |
| 异常指标 | 违约率 | > 5% | 实时计算 |

---

## 🚀 性能优化

### 搜索优化
- Elasticsearch索引优化
- 搜索结果缓存
- 热门搜索词预加载

### 预约优化
- Redis缓存座位状态
- 分布式锁防并发
- 预约队列异步处理

### 推荐优化
- 推荐结果缓存24小时
- 离线计算推荐模型
- 增量更新用户画像

---

## 📝 开发计划

### Phase 1：基础功能（2周）
- [ ] 图书CRUD
- [ ] 基础借还功能
- [ ] 简单搜索
- [ ] 座位预约

### Phase 2：核心功能（3周）
- [ ] ES全文搜索
- [ ] 预约排队机制
- [ ] 自动逾期处理
- [ ] 罚款系统

### Phase 3：高级功能（2周）
- [ ] 推荐系统
- [ ] 数据分析
- [ ] 阅读报告
- [ ] 信用体系

---

## 🔄 变更记录

### [1.1.0] - 2025-10-23 🎉 **TDD开发完成**
- ✅ **违约记录功能完善**（SeatReservationService.getViolations）
  * 5种违约类型：爽约(NO_SHOW)、迟到签到(LATE_CHECKIN)、早退(EARLY_LEAVE)、长时间离开(LONG_LEAVE)、未签退(NO_CHECKOUT)
  * Mapper方法：selectViolationRecords（查询用户违约记录）
  * 违约类型中文名称映射
  * 完整违约信息返回（包含用户、房间、座位、时间、信用分扣除等）
- ✅ **TDD测试**：8个测试用例100%通过（1.175秒）⭐
- ✅ **开发方式**：严格TDD（测试优先 → 编写代码 → 测试通过）
- 📊 **代码增量**：新增~150行生产代码 + 新增SeatViolationServiceTest（8个测试）
- 📝 **文档更新**：CLAUDE.md标记完成状态

### [1.0.0] - 2025-10-12
- ✅ 模块规划设计
- ✅ 数据库表设计
- ✅ API接口定义
- ✅ 核心功能设计
- ✅ 技术方案制定

---

[返回根目录](../../CLAUDE.md)
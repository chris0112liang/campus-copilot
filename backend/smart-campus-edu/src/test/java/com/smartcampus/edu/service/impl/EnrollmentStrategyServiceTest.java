package com.smartcampus.edu.service.impl;
import com.smartcampus.edu.BaseTest;

import com.smartcampus.edu.dto.EnrollmentApplicationDTO;
import com.smartcampus.edu.enums.EnrollmentStrategyType;
import com.smartcampus.edu.service.EnrollmentStrategyService;
import com.smartcampus.edu.strategy.*;
import com.smartcampus.edu.vo.EnrollmentResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 选课策略服务测试
 *
 * @author BaSui
 * @date 2025-10-18
 * @description TDD测试驱动开发 - Phase 2: 选课策略配置
 */
@DisplayName("选课策略服务测试")
class EnrollmentStrategyServiceTest extends BaseTest {

    private EnrollmentStrategyService strategyService;

    private Long courseId;
    private Integer capacity;
    private List<EnrollmentApplicationDTO> applications;

    @BeforeEach
    public void setUp() {
        super.setUp();
        courseId = 2001L;
        capacity = 5; // 课程容量为5，用于测试策略选择
        applications = new ArrayList<>();
        
        // 手动初始化策略服务和策略实现
        PriorityEnrollmentStrategy priorityStrategy = new PriorityEnrollmentStrategy();
        LotteryEnrollmentStrategy lotteryStrategy = new LotteryEnrollmentStrategy();
        FcfsEnrollmentStrategy fcfsStrategy = new FcfsEnrollmentStrategy();
        MixedEnrollmentStrategy mixedStrategy = new MixedEnrollmentStrategy(
                priorityStrategy, lotteryStrategy, fcfsStrategy);
        
        EnrollmentStrategyServiceImpl serviceImpl = new EnrollmentStrategyServiceImpl(
                priorityStrategy, lotteryStrategy, fcfsStrategy, mixedStrategy);
        
        // 手动调用init方法（模拟@PostConstruct）
        serviceImpl.init();
        
        strategyService = serviceImpl;
    }

    // ==================== 优先级策略测试（5个） ====================

    @Test
    @DisplayName("01. 优先级策略 - 按年级优先（高年级优先）")
    void testPriorityStrategy_ByGrade() {
        // 准备申请列表（年级不同）
        applications.add(createApplication(1001L, 2024, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1002L, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1003L, 2022, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1004L, 2021, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1005L, 2020, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1006L, 2024, 40, new BigDecimal("3.0"), LocalDateTime.now()));

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略（按年级优先，降序）
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.PRIORITY,
                courseId,
                capacity,
                applications,
                "{\"priorityRules\": [{\"type\": \"grade\", \"order\": \"asc\", \"weight\": 1}]}");

        // 断言：年级越低（入学年份越早）优先级越高
        assertNotNull(result);
        assertEquals(5, result.getSelectedStudents().size());
        assertTrue(result.getSelectedStudents().contains(1004L)); // 2021级
        assertTrue(result.getSelectedStudents().contains(1005L)); // 2020级
        assertEquals(1, result.getWaitlistStudents().size());
        assertTrue(result.getWaitlistStudents().contains(1001L) || 
                   result.getWaitlistStudents().contains(1006L)); // 2024级（年级最低）
    }

    @Test
    @DisplayName("02. 优先级策略 - 按学分优先（学分少的优先）")
    void testPriorityStrategy_ByCredits() {
        // 准备申请列表（学分不同）
        applications.add(createApplication(1001L, 2023, 80, new BigDecimal("3.0"), LocalDateTime.now())); // 学分多
        applications.add(createApplication(1002L, 2023, 30, new BigDecimal("3.0"), LocalDateTime.now())); // 学分少
        applications.add(createApplication(1003L, 2023, 50, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1004L, 2023, 20, new BigDecimal("3.0"), LocalDateTime.now())); // 学分最少
        applications.add(createApplication(1005L, 2023, 60, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1006L, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now()));

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略（按学分优先，升序）
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.PRIORITY,
                courseId,
                capacity,
                applications,
                "{\"priorityRules\": [{\"type\": \"credits\", \"order\": \"asc\", \"weight\": 1}]}");

        // 断言：学分少的优先
        assertNotNull(result);
        assertEquals(5, result.getSelectedStudents().size());
        assertTrue(result.getSelectedStudents().contains(1004L)); // 20学分（最少）
        assertTrue(result.getSelectedStudents().contains(1002L)); // 30学分
        assertEquals(1, result.getWaitlistStudents().size());
        assertTrue(result.getWaitlistStudents().contains(1001L)); // 80学分（最多）
    }

    @Test
    @DisplayName("03. 优先级策略 - 按GPA优先（GPA高的优先）")
    void testPriorityStrategy_ByGPA() {
        // 准备申请列表（GPA不同）
        applications.add(createApplication(1001L, 2023, 40, new BigDecimal("3.8"), LocalDateTime.now())); // GPA高
        applications.add(createApplication(1002L, 2023, 40, new BigDecimal("3.2"), LocalDateTime.now()));
        applications.add(createApplication(1003L, 2023, 40, new BigDecimal("3.5"), LocalDateTime.now()));
        applications.add(createApplication(1004L, 2023, 40, new BigDecimal("2.8"), LocalDateTime.now())); // GPA低
        applications.add(createApplication(1005L, 2023, 40, new BigDecimal("3.9"), LocalDateTime.now())); // GPA最高
        applications.add(createApplication(1006L, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now()));

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略（按GPA优先，降序）
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.PRIORITY,
                courseId,
                capacity,
                applications,
                "{\"priorityRules\": [{\"type\": \"gpa\", \"order\": \"desc\", \"weight\": 1}]}");

        // 断言：GPA高的优先
        assertNotNull(result);
        assertEquals(5, result.getSelectedStudents().size());
        assertTrue(result.getSelectedStudents().contains(1005L)); // GPA 3.9（最高）
        assertTrue(result.getSelectedStudents().contains(1001L)); // GPA 3.8
        assertEquals(1, result.getWaitlistStudents().size());
        assertTrue(result.getWaitlistStudents().contains(1004L)); // GPA 2.8（最低）
    }

    @Test
    @DisplayName("04. 优先级策略 - 多条件组合（年级+学分+GPA）")
    void testPriorityStrategy_MultipleRules() {
        // 准备申请列表（多维度不同）
        applications.add(createApplication(1001L, 2024, 80, new BigDecimal("3.8"), LocalDateTime.now())); // 低年级，学分多，GPA高
        applications.add(createApplication(1002L, 2023, 30, new BigDecimal("3.2"), LocalDateTime.now())); // 高年级，学分少，GPA中
        applications.add(createApplication(1003L, 2024, 50, new BigDecimal("3.5"), LocalDateTime.now())); // 低年级，学分中，GPA中
        applications.add(createApplication(1004L, 2022, 20, new BigDecimal("2.8"), LocalDateTime.now())); // 最高年级，学分最少，GPA低
        applications.add(createApplication(1005L, 2023, 60, new BigDecimal("3.9"), LocalDateTime.now())); // 高年级，学分多，GPA最高
        applications.add(createApplication(1006L, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now())); // 高年级，学分中，GPA中

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略（年级权重3，学分权重2，GPA权重1）
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.PRIORITY,
                courseId,
                capacity,
                applications,
                "{\"priorityRules\": [" +
                        "{\"type\": \"grade\", \"order\": \"asc\", \"weight\": 3}," +
                        "{\"type\": \"credits\", \"order\": \"asc\", \"weight\": 2}," +
                        "{\"type\": \"gpa\", \"order\": \"desc\", \"weight\": 1}" +
                        "]}");

        // 断言：按综合权重排序
        assertNotNull(result);
        assertEquals(5, result.getSelectedStudents().size());
        // 最高年级且学分最少的应该优先
        assertTrue(result.getSelectedStudents().contains(1004L)); // 2022级，20学分
    }

    @Test
    @DisplayName("05. 优先级策略 - 申请人数少于容量（全部通过）")
    void testPriorityStrategy_LessThanCapacity() {
        // 准备申请列表（只有3人申请，容量5）
        applications.add(createApplication(1001L, 2023, 40, new BigDecimal("3.5"), LocalDateTime.now()));
        applications.add(createApplication(1002L, 2023, 50, new BigDecimal("3.2"), LocalDateTime.now()));
        applications.add(createApplication(1003L, 2023, 60, new BigDecimal("3.8"), LocalDateTime.now()));

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.PRIORITY,
                courseId,
                capacity,
                applications,
                "{\"priorityRules\": [{\"type\": \"gpa\", \"order\": \"desc\", \"weight\": 1}]}");

        // 断言：全部通过，无候补
        assertNotNull(result);
        assertEquals(3, result.getSelectedStudents().size());
        assertEquals(0, result.getWaitlistStudents().size());
    }

    // ==================== 抽签策略测试（5个） ====================

    @Test
    @DisplayName("06. 抽签策略 - 随机抽取（容量5，申请10人）")
    void testLotteryStrategy_RandomSelection() {
        // 准备10个申请
        for (int i = 1; i <= 10; i++) {
            applications.add(createApplication(1000L + i, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        }

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.LOTTERY,
                courseId,
                capacity,
                applications,
                "{\"winRate\": 1.0}");

        // 断言：抽取5人，候补5人
        assertNotNull(result);
        assertEquals(5, result.getSelectedStudents().size());
        assertEquals(5, result.getWaitlistStudents().size());
        
        // 抽取的人不应该在候补列表中
        result.getSelectedStudents().forEach(studentId -> {
            assertFalse(result.getWaitlistStudents().contains(studentId));
        });
    }

    @Test
    @DisplayName("07. 抽签策略 - 中签率50%（容量10，申请20人，中签率0.5）")
    void testLotteryStrategy_WinRate() {
        // 准备20个申请
        for (int i = 1; i <= 20; i++) {
            applications.add(createApplication(1000L + i, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        }

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略（中签率50%，实际名额=容量*中签率=10*0.5=5）
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.LOTTERY,
                courseId,
                10, // 容量10
                applications,
                "{\"winRate\": 0.5}");

        // 断言：抽取5人（10*0.5），候补15人
        assertNotNull(result);
        assertEquals(5, result.getSelectedStudents().size());
        assertEquals(15, result.getWaitlistStudents().size());
    }

    @Test
    @DisplayName("08. 抽签策略 - 多次抽签结果不同（验证随机性）")
    void testLotteryStrategy_Randomness() {
        // 准备10个申请
        for (int i = 1; i <= 10; i++) {
            applications.add(createApplication(1000L + i, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        }

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行2次抽签
        EnrollmentResult result1 = strategyService.applyStrategy(
                EnrollmentStrategyType.LOTTERY,
                courseId,
                capacity,
                applications,
                "{\"winRate\": 1.0}");

        EnrollmentResult result2 = strategyService.applyStrategy(
                EnrollmentStrategyType.LOTTERY,
                courseId,
                capacity,
                applications,
                "{\"winRate\": 1.0}");

        // 断言：两次结果应该不同（随机性）
        assertNotEquals(result1.getSelectedStudents(), result2.getSelectedStudents(),
                "两次抽签结果应该不同（随机性验证）");
    }

    @Test
    @DisplayName("09. 抽签策略 - 申请人数少于容量（全部通过）")
    void testLotteryStrategy_LessThanCapacity() {
        // 准备3个申请（容量5）
        applications.add(createApplication(1001L, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1002L, 2023, 50, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1003L, 2023, 60, new BigDecimal("3.0"), LocalDateTime.now()));

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.LOTTERY,
                courseId,
                capacity,
                applications,
                "{\"winRate\": 1.0}");

        // 断言：全部通过，无候补
        assertNotNull(result);
        assertEquals(3, result.getSelectedStudents().size());
        assertEquals(0, result.getWaitlistStudents().size());
    }

    @Test
    @DisplayName("10. 抽签策略 - 候补机制验证")
    void testLotteryStrategy_Waitlist() {
        // 准备10个申请
        for (int i = 1; i <= 10; i++) {
            applications.add(createApplication(1000L + i, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        }

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.LOTTERY,
                courseId,
                capacity,
                applications,
                "{\"winRate\": 1.0, \"waitlistEnabled\": true}");

        // 断言：候补队列存在
        assertNotNull(result);
        assertTrue(result.getWaitlistEnabled());
        assertEquals(5, result.getWaitlistStudents().size());
    }

    // ==================== 先到先得策略测试（5个） ====================

    @Test
    @DisplayName("11. 先到先得策略 - 按提交时间排序")
    void testFcfsStrategy_OrderByTime() {
        // 准备申请列表（提交时间不同）
        LocalDateTime baseTime = LocalDateTime.now();
        applications.add(createApplication(1001L, 2023, 40, new BigDecimal("3.0"), baseTime.plusSeconds(5)));
        applications.add(createApplication(1002L, 2023, 40, new BigDecimal("3.0"), baseTime.plusSeconds(2)));
        applications.add(createApplication(1003L, 2023, 40, new BigDecimal("3.0"), baseTime.plusSeconds(8)));
        applications.add(createApplication(1004L, 2023, 40, new BigDecimal("3.0"), baseTime.plusSeconds(1))); // 最早
        applications.add(createApplication(1005L, 2023, 40, new BigDecimal("3.0"), baseTime.plusSeconds(3)));
        applications.add(createApplication(1006L, 2023, 40, new BigDecimal("3.0"), baseTime.plusSeconds(10))); // 最晚

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.FCFS,
                courseId,
                capacity,
                applications,
                "{}");

        // 断言：按提交时间排序，最早的5个通过
        assertNotNull(result);
        assertEquals(5, result.getSelectedStudents().size());
        assertTrue(result.getSelectedStudents().contains(1004L)); // 1秒（最早）
        assertTrue(result.getSelectedStudents().contains(1002L)); // 2秒
        assertEquals(1, result.getWaitlistStudents().size());
        assertTrue(result.getWaitlistStudents().contains(1006L)); // 10秒（最晚）
    }

    @Test
    @DisplayName("12. 先到先得策略 - 容量满后自动拒绝")
    void testFcfsStrategy_CapacityFull() {
        // 准备10个申请
        LocalDateTime baseTime = LocalDateTime.now();
        for (int i = 1; i <= 10; i++) {
            applications.add(createApplication(1000L + i, 2023, 40, new BigDecimal("3.0"), 
                    baseTime.plusSeconds(i)));
        }

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.FCFS,
                courseId,
                capacity,
                applications,
                "{}");

        // 断言：前5个通过，后5个进入候补
        assertNotNull(result);
        assertEquals(5, result.getSelectedStudents().size());
        assertEquals(5, result.getWaitlistStudents().size());
        
        // 验证顺序：前5个应该是1001-1005
        for (int i = 1; i <= 5; i++) {
            assertTrue(result.getSelectedStudents().contains(1000L + i));
        }
    }

    @Test
    @DisplayName("13. 先到先得策略 - 相同时间提交（毫秒级别）")
    void testFcfsStrategy_SameTime() {
        // 准备申请列表（相同时间提交）
        LocalDateTime sameTime = LocalDateTime.now();
        for (int i = 1; i <= 6; i++) {
            applications.add(createApplication(1000L + i, 2023, 40, new BigDecimal("3.0"), sameTime));
        }

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.FCFS,
                courseId,
                capacity,
                applications,
                "{}");

        // 断言：5个通过，1个候补（顺序随机）
        assertNotNull(result);
        assertEquals(5, result.getSelectedStudents().size());
        assertEquals(1, result.getWaitlistStudents().size());
    }

    @Test
    @DisplayName("14. 先到先得策略 - 申请人数少于容量")
    void testFcfsStrategy_LessThanCapacity() {
        // 准备3个申请
        LocalDateTime baseTime = LocalDateTime.now();
        applications.add(createApplication(1001L, 2023, 40, new BigDecimal("3.0"), baseTime));
        applications.add(createApplication(1002L, 2023, 40, new BigDecimal("3.0"), baseTime.plusSeconds(1)));
        applications.add(createApplication(1003L, 2023, 40, new BigDecimal("3.0"), baseTime.plusSeconds(2)));

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.FCFS,
                courseId,
                capacity,
                applications,
                "{}");

        // 断言：全部通过
        assertNotNull(result);
        assertEquals(3, result.getSelectedStudents().size());
        assertEquals(0, result.getWaitlistStudents().size());
    }

    @Test
    @DisplayName("15. 先到先得策略 - 候补机制验证")
    void testFcfsStrategy_Waitlist() {
        // 准备10个申请
        LocalDateTime baseTime = LocalDateTime.now();
        for (int i = 1; i <= 10; i++) {
            applications.add(createApplication(1000L + i, 2023, 40, new BigDecimal("3.0"), 
                    baseTime.plusSeconds(i)));
        }

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 执行策略
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.FCFS,
                courseId,
                capacity,
                applications,
                "{\"waitlistEnabled\": true}");

        // 断言：候补队列存在
        assertNotNull(result);
        assertTrue(result.getWaitlistEnabled());
        assertEquals(5, result.getWaitlistStudents().size());
        
        // 验证候补队列顺序：应该是1006-1010
        for (int i = 6; i <= 10; i++) {
            assertTrue(result.getWaitlistStudents().contains(1000L + i));
        }
    }

    // ==================== 混合策略测试（5个） ====================

    @Test
    @DisplayName("16. 混合策略 - 第一阶段（优先级策略）")
    void testMixedStrategy_Phase1Priority() {
        // 准备6个申请
        applications.add(createApplication(1001L, 2024, 40, new BigDecimal("3.8"), LocalDateTime.now()));
        applications.add(createApplication(1002L, 2023, 30, new BigDecimal("3.2"), LocalDateTime.now()));
        applications.add(createApplication(1003L, 2024, 50, new BigDecimal("3.5"), LocalDateTime.now()));
        applications.add(createApplication(1004L, 2022, 20, new BigDecimal("2.8"), LocalDateTime.now()));
        applications.add(createApplication(1005L, 2023, 60, new BigDecimal("3.9"), LocalDateTime.now()));
        applications.add(createApplication(1006L, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now()));

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 构造混合策略配置（当前在第一阶段：优先级策略）
        LocalDateTime now = LocalDateTime.now();
        String config = String.format("{\"phases\": [" +
                "{\"strategy\": \"priority\", \"startTime\": \"%s\", \"endTime\": \"%s\", " +
                "\"strategyConfig\": \"{\\\"priorityRules\\\": [{\\\"type\\\": \\\"grade\\\", \\\"order\\\": \\\"asc\\\", \\\"weight\\\": 1}]}\"}" +
                "]}", 
                now.minusHours(1).toString(), 
                now.plusHours(1).toString());

        // 执行策略
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.MIXED,
                courseId,
                capacity,
                applications,
                config);

        // 断言：应该使用优先级策略（按年级排序）
        assertNotNull(result);
        assertEquals(5, result.getSelectedStudents().size());
        assertTrue(result.getSelectedStudents().contains(1004L)); // 2022级（最高年级）
    }

    @Test
    @DisplayName("17. 混合策略 - 第二阶段（抽签策略）")
    void testMixedStrategy_Phase2Lottery() {
        // 准备10个申请
        for (int i = 1; i <= 10; i++) {
            applications.add(createApplication(1000L + i, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        }

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 构造混合策略配置（当前在第二阶段：抽签策略）
        LocalDateTime now = LocalDateTime.now();
        String config = String.format("{\"phases\": [" +
                "{\"strategy\": \"priority\", \"startTime\": \"%s\", \"endTime\": \"%s\"}," +
                "{\"strategy\": \"lottery\", \"startTime\": \"%s\", \"endTime\": \"%s\", " +
                "\"strategyConfig\": \"{\\\"winRate\\\": 1.0}\"}" +
                "]}", 
                now.minusHours(3).toString(), 
                now.minusHours(2).toString(),
                now.minusHours(1).toString(), 
                now.plusHours(1).toString());

        // 执行策略
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.MIXED,
                courseId,
                capacity,
                applications,
                config);

        // 断言：应该使用抽签策略
        assertNotNull(result);
        assertEquals(5, result.getSelectedStudents().size());
        assertEquals(5, result.getWaitlistStudents().size());
    }

    @Test
    @DisplayName("18. 混合策略 - 第三阶段（先到先得）")
    void testMixedStrategy_Phase3Fcfs() {
        // 准备10个申请
        LocalDateTime baseTime = LocalDateTime.now();
        for (int i = 1; i <= 10; i++) {
            applications.add(createApplication(1000L + i, 2023, 40, new BigDecimal("3.0"), 
                    baseTime.plusSeconds(i)));
        }

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 构造混合策略配置（当前在第三阶段：先到先得）
        LocalDateTime now = LocalDateTime.now();
        String config = String.format("{\"phases\": [" +
                "{\"strategy\": \"priority\", \"startTime\": \"%s\", \"endTime\": \"%s\"}," +
                "{\"strategy\": \"lottery\", \"startTime\": \"%s\", \"endTime\": \"%s\"}," +
                "{\"strategy\": \"fcfs\", \"startTime\": \"%s\", \"endTime\": \"%s\"}" +
                "]}", 
                now.minusHours(5).toString(), 
                now.minusHours(4).toString(),
                now.minusHours(3).toString(), 
                now.minusHours(2).toString(),
                now.minusHours(1).toString(), 
                now.plusHours(1).toString());

        // 执行策略
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.MIXED,
                courseId,
                capacity,
                applications,
                config);

        // 断言：应该使用先到先得策略
        assertNotNull(result);
        assertEquals(5, result.getSelectedStudents().size());
        // 验证顺序：前5个应该是1001-1005
        for (int i = 1; i <= 5; i++) {
            assertTrue(result.getSelectedStudents().contains(1000L + i));
        }
    }

    @Test
    @DisplayName("19. 混合策略 - 阶段切换验证")
    void testMixedStrategy_PhaseSwitch() {
        // 准备6个申请
        applications.add(createApplication(1001L, 2022, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1002L, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1003L, 2024, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1004L, 2022, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1005L, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        applications.add(createApplication(1006L, 2024, 40, new BigDecimal("3.0"), LocalDateTime.now()));

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 构造混合策略配置（当前在第一阶段）
        LocalDateTime now = LocalDateTime.now();
        String config = String.format("{\"phases\": [" +
                "{\"strategy\": \"priority\", \"startTime\": \"%s\", \"endTime\": \"%s\", " +
                "\"strategyConfig\": \"{\\\"priorityRules\\\": [{\\\"type\\\": \\\"grade\\\", \\\"order\\\": \\\"asc\\\", \\\"weight\\\": 1}]}\"}" +
                "]}", 
                now.minusHours(1).toString(), 
                now.plusHours(1).toString());

        // 执行策略
        EnrollmentResult result = strategyService.applyStrategy(
                EnrollmentStrategyType.MIXED,
                courseId,
                capacity,
                applications,
                config);

        // 断言：当前阶段为priority
        assertNotNull(result);
        assertEquals("priority", result.getCurrentPhase());
    }

    @Test
    @DisplayName("20. 混合策略 - 无当前阶段（时间不在任何阶段内）")
    void testMixedStrategy_NoCurrentPhase() {
        // 准备6个申请
        for (int i = 1; i <= 6; i++) {
            applications.add(createApplication(1000L + i, 2023, 40, new BigDecimal("3.0"), LocalDateTime.now()));
        }

        // Mock学生档案数据
        // mockStudentProfiles(applications); // Mock已弃用

        // 构造混合策略配置（所有阶段都已过期）
        LocalDateTime now = LocalDateTime.now();
        String config = String.format("{\"phases\": [" +
                "{\"strategy\": \"priority\", \"startTime\": \"%s\", \"endTime\": \"%s\"}," +
                "{\"strategy\": \"lottery\", \"startTime\": \"%s\", \"endTime\": \"%s\"}" +
                "]}", 
                now.minusHours(5).toString(), 
                now.minusHours(4).toString(),
                now.minusHours(3).toString(), 
                now.minusHours(2).toString());

        // 执行策略时应该抛出异常
        assertThrows(RuntimeException.class, () -> {
            strategyService.applyStrategy(
                    EnrollmentStrategyType.MIXED,
                    courseId,
                    capacity,
                    applications,
                    config);
        }, "当前时间不在任何选课阶段内");
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建选课申请DTO
     */
    private EnrollmentApplicationDTO createApplication(Long studentId, Integer grade, 
                                                      Integer credits, BigDecimal gpa, 
                                                      LocalDateTime applyTime) {
        EnrollmentApplicationDTO dto = new EnrollmentApplicationDTO();
        dto.setStudentId(studentId);
        dto.setGrade(grade);
        dto.setTotalCredits(credits);
        dto.setGpa(gpa);
        dto.setApplyTime(applyTime);
        return dto;
    }

    /**
     * Mock学生档案数据
     */
    // Mock方法已弃用（改为纯单元测试）
    // private void mockStudentProfiles(List<EnrollmentApplicationDTO> applications) {
    //     for (EnrollmentApplicationDTO app : applications) {
    //         StudentProfile profile = new StudentProfile();
    //         profile.setStudentId(app.getStudentId());
    //         profile.setGrade(app.getGrade());
    //         when(studentProfileMapper.selectByStudentId(eq(app.getStudentId())))
    //                 .thenReturn(profile);
    //     }
    // }
}

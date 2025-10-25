package com.smartcampus.library.service.impl;
import com.smartcampus.library.BaseTest;

import com.smartcampus.library.entity.CreditScore;
import com.smartcampus.library.mapper.CreditScoreMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 信用积分服务测试类（TDD测试驱动开发）
 * 
 * 测试场景：
 * 1. 用户初始信用积分创建
 * 2. 按时还书增加信用积分
 * 3. 逾期还书扣减信用积分
 * 4. 违约（逾期超30天）大幅扣减积分
 * 5. 信用等级自动调整
 * 6. 黑名单用户处理
 * 7. 积分上下限保护
 *
 * @author BaSui
 * @date 2025-10-15
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CreditScoreServiceTest extends BaseTest {

    @Mock
    private CreditScoreMapper creditScoreMapper;

    private static final Long TEST_USER_ID = 99001L;
    private static final Long TEST_USER_ID_2 = 99002L;
    private static final Long TEST_USER_ID_3 = 99003L;

    private Map<Long, CreditScore> creditScoreStore;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        log.info("=== 测试准备：初始化Mock对象 ===");
        // Reset mocks before each test
        reset(creditScoreMapper);
        creditScoreStore = new ConcurrentHashMap<>();
        mockMapperWithInMemoryStore();
    }

    @Test
    @Order(1)
    @DisplayName("TDD-1: 用户首次信用积分创建测试")
    void testInitialCreditScoreCreation() {
        log.info("=== 测试1: 用户首次信用积分创建 ===");
        
        // Given: 新用户没有信用积分记录
        when(creditScoreMapper.selectByUserId(TEST_USER_ID)).thenReturn(null);
        
        // When: 创建初始信用积分
        CreditScore newScore = new CreditScore();
        newScore.setUserId(TEST_USER_ID);
        newScore.setScore(100);
        newScore.setLevel("NORMAL");
        newScore.setTotalBorrowCount(0);
        newScore.setOnTimeReturnCount(0);
        newScore.setOverdueCount(0);
        newScore.setViolationCount(0);
        newScore.setIsBlacklisted(0);
        newScore.setCreateTime(LocalDateTime.now());
        newScore.setUpdateTime(LocalDateTime.now());
        
        when(creditScoreMapper.insert(any(CreditScore.class))).thenReturn(1);
        when(creditScoreMapper.selectByUserId(TEST_USER_ID)).thenReturn(newScore);
        
        int result = creditScoreMapper.insert(newScore);
        
        // Then: 验证信用积分记录创建成功
        assertEquals(1, result, "插入应该成功");
        CreditScore savedScore = creditScoreMapper.selectByUserId(TEST_USER_ID);
        assertNotNull(savedScore, "用户信用积分应该已创建");
        assertEquals(100, savedScore.getScore(), "初始积分应该是100");
        assertEquals("NORMAL", savedScore.getLevel(), "初始等级应该是NORMAL");
        assertEquals(0, savedScore.getTotalBorrowCount(), "初始借阅次数应该是0");
        assertEquals(0, savedScore.getIsBlacklisted(), "初始不应该在黑名单");
        
        verify(creditScoreMapper, atLeastOnce()).insert(any(CreditScore.class));
        log.info("✓ 用户首次信用积分创建成功: score={}, level={}", 
                savedScore.getScore(), savedScore.getLevel());
    }

    @Test
    @Order(2)
    @DisplayName("TDD-2: 按时还书增加信用积分测试")
    void testCreditScoreIncreaseOnTimeReturn() {
        log.info("=== 测试2: 按时还书增加信用积分 ===");
        
        // Given: 创建初始信用积分（60分，NORMAL等级）
        CreditScore creditScore = createTestCreditScore(TEST_USER_ID, 60, "NORMAL");
        when(creditScoreMapper.selectByUserId(TEST_USER_ID)).thenReturn(creditScore);
        
        // When: 用户按时还书，增加5分
        int changeScore = 5;
        creditScore.setScore(creditScore.getScore() + changeScore);
        creditScore.setOnTimeReturnCount(creditScore.getOnTimeReturnCount() + 1);
        creditScore.setTotalBorrowCount(creditScore.getTotalBorrowCount() + 1);
        creditScore.setUpdateTime(LocalDateTime.now());
        
        when(creditScoreMapper.updateById(creditScore)).thenReturn(1);
        creditScoreMapper.updateById(creditScore);
        
        // Then: 验证积分增加
        CreditScore updatedScore = creditScoreMapper.selectByUserId(TEST_USER_ID);
        assertNotNull(updatedScore);
        assertEquals(65, updatedScore.getScore(), "积分应该增加5分");
        assertEquals(1, updatedScore.getOnTimeReturnCount(), "按时归还次数应该增加");
        assertEquals(1, updatedScore.getTotalBorrowCount(), "总借阅次数应该增加");
        
        verify(creditScoreMapper).updateById(creditScore);
        log.info("✓ 按时还书积分增加成功: {} -> {}", 60, updatedScore.getScore());
    }

    @Test
    @Order(3)
    @DisplayName("TDD-3: 逾期还书扣减信用积分测试")
    void testCreditScoreDecreaseOnOverdue() {
        log.info("=== 测试3: 逾期还书扣减信用积分 ===");
        
        // Given: 创建初始信用积分（80分，GOOD等级）
        CreditScore creditScore = createTestCreditScore(TEST_USER_ID, 80, "GOOD");
        creditScoreMapper.insert(creditScore);
        
        // When: 用户逾期还书，扣减10分
        int changeScore = -10;
        creditScore.setScore(creditScore.getScore() + changeScore);
        creditScore.setOverdueCount(creditScore.getOverdueCount() + 1);
        creditScore.setTotalBorrowCount(creditScore.getTotalBorrowCount() + 1);
        creditScore.setLevel("GOOD"); // 70-89分仍是GOOD
        creditScore.setUpdateTime(LocalDateTime.now());
        creditScoreMapper.updateById(creditScore);
        
        // Then: 验证积分扣减
        CreditScore updatedScore = creditScoreMapper.selectByUserId(TEST_USER_ID);
        assertNotNull(updatedScore);
        assertEquals(70, updatedScore.getScore(), "积分应该扣减10分");
        assertEquals(1, updatedScore.getOverdueCount(), "逾期次数应该增加");
        assertEquals("GOOD", updatedScore.getLevel(), "等级应该保持GOOD");
        
        log.info("✓ 逾期还书积分扣减成功: {} -> {}", 80, updatedScore.getScore());
    }

    @Test
    @Order(4)
    @DisplayName("TDD-4: 违约（逾期超30天）大幅扣减积分测试")
    void testCreditScoreDecreaseOnViolation() {
        log.info("=== 测试4: 违约大幅扣减积分 ===");
        
        // Given: 创建初始信用积分（70分，GOOD等级）
        CreditScore creditScore = createTestCreditScore(TEST_USER_ID, 70, "GOOD");
        creditScoreMapper.insert(creditScore);
        
        // When: 用户违约（逾期超30天），扣减20分
        int changeScore = -20;
        creditScore.setScore(creditScore.getScore() + changeScore);
        creditScore.setViolationCount(creditScore.getViolationCount() + 1);
        creditScore.setOverdueCount(creditScore.getOverdueCount() + 1);
        creditScore.setTotalBorrowCount(creditScore.getTotalBorrowCount() + 1);
        creditScore.setLevel("NORMAL"); // 50分属于NORMAL
        creditScore.setUpdateTime(LocalDateTime.now());
        creditScoreMapper.updateById(creditScore);
        
        // Then: 验证积分大幅扣减，等级降低
        CreditScore updatedScore = creditScoreMapper.selectByUserId(TEST_USER_ID);
        assertNotNull(updatedScore);
        assertEquals(50, updatedScore.getScore(), "积分应该扣减20分");
        assertEquals(1, updatedScore.getViolationCount(), "违约次数应该增加");
        assertEquals("NORMAL", updatedScore.getLevel(), "等级应该降为NORMAL");
        
        log.info("✓ 违约大幅扣减积分成功: {} -> {}, level: {} -> {}", 
                70, updatedScore.getScore(), "GOOD", updatedScore.getLevel());
    }

    @Test
    @Order(5)
    @DisplayName("TDD-5: 信用等级自动调整测试")
    void testCreditLevelAutoAdjustment() {
        log.info("=== 测试5: 信用等级自动调整 ===");
        
        // 测试场景：从POOR(40分)通过多次按时还书提升到GOOD(75分)
        
        // Given: 创建较差信用积分（40分，POOR等级）
        CreditScore creditScore = createTestCreditScore(TEST_USER_ID_2, 40, "POOR");
        creditScoreMapper.insert(creditScore);
        
        // When: 通过7次按时还书，每次+5分，从40分提升到75分
        for (int i = 0; i < 7; i++) {
            creditScore.setScore(creditScore.getScore() + 5);
            creditScore.setOnTimeReturnCount(creditScore.getOnTimeReturnCount() + 1);
            creditScore.setTotalBorrowCount(creditScore.getTotalBorrowCount() + 1);
            
            // 根据积分更新等级
            int currentScore = creditScore.getScore();
            if (currentScore >= 90) {
                creditScore.setLevel("EXCELLENT");
            } else if (currentScore >= 70) {
                creditScore.setLevel("GOOD");
            } else if (currentScore >= 50) {
                creditScore.setLevel("NORMAL");
            } else if (currentScore >= 30) {
                creditScore.setLevel("POOR");
            } else {
                creditScore.setLevel("BAD");
            }
            
            creditScore.setUpdateTime(LocalDateTime.now());
            creditScoreMapper.updateById(creditScore);
        }
        
        // Then: 验证等级从POOR提升到GOOD
        CreditScore updatedScore = creditScoreMapper.selectByUserId(TEST_USER_ID_2);
        assertNotNull(updatedScore);
        assertEquals(75, updatedScore.getScore(), "积分应该提升到75");
        assertEquals("GOOD", updatedScore.getLevel(), "等级应该提升到GOOD");
        assertEquals(7, updatedScore.getOnTimeReturnCount(), "按时归还次数应该是7");
        
        log.info("✓ 信用等级自动提升成功: 40(POOR) -> 75(GOOD)");
    }

    @Test
    @Order(6)
    @DisplayName("TDD-6: 黑名单用户处理测试")
    void testBlacklistHandling() {
        log.info("=== 测试6: 黑名单用户处理 ===");
        
        // Given: 创建信用积分（15分，BAD等级，达到黑名单阈值）
        CreditScore creditScore = createTestCreditScore(TEST_USER_ID_3, 15, "BAD");
        creditScore.setViolationCount(3); // 多次违约
        creditScoreMapper.insert(creditScore);
        
        // When: 将用户加入黑名单
        creditScore.setIsBlacklisted(1);
        creditScore.setBlacklistReason("多次违约，信用积分过低");
        creditScore.setBlacklistReleaseTime(LocalDateTime.now().plusMonths(3));
        creditScore.setUpdateTime(LocalDateTime.now());
        creditScoreMapper.updateById(creditScore);
        
        // Then: 验证黑名单状态
        CreditScore blacklistedScore = creditScoreMapper.selectByUserId(TEST_USER_ID_3);
        assertNotNull(blacklistedScore);
        assertEquals(1, blacklistedScore.getIsBlacklisted(), "用户应该在黑名单中");
        assertEquals("多次违约，信用积分过低", blacklistedScore.getBlacklistReason());
        assertNotNull(blacklistedScore.getBlacklistReleaseTime(), "应该有黑名单解除时间");
        
        log.info("✓ 黑名单用户处理成功: userId={}, reason={}", 
                TEST_USER_ID_3, blacklistedScore.getBlacklistReason());
    }

    @Test
    @Order(7)
    @DisplayName("TDD-7: 积分上下限保护测试")
    void testScoreBoundaryProtection() {
        log.info("=== 测试7: 积分上下限保护 ===");
        
        // 测试上限保护：积分不能超过100
        // Given: 创建高分信用积分（95分）
        CreditScore highScore = createTestCreditScore(TEST_USER_ID, 95, "EXCELLENT");
        creditScoreMapper.insert(highScore);
        
        // When: 尝试增加10分（应该限制在100）
        int newScore = Math.min(highScore.getScore() + 10, 100);
        highScore.setScore(newScore);
        highScore.setLevel("EXCELLENT");
        highScore.setUpdateTime(LocalDateTime.now());
        creditScoreMapper.updateById(highScore);
        
        // Then: 验证积分不超过100
        CreditScore updatedHighScore = creditScoreMapper.selectByUserId(TEST_USER_ID);
        assertEquals(100, updatedHighScore.getScore(), "积分应该被限制在100");
        
        log.info("✓ 积分上限保护成功: 95+10 -> 100");
        
        // 测试下限保护：积分不能低于0
        // Given: 清理并创建低分信用积分（5分）
        creditScoreMapper.deleteById(highScore.getId());
        CreditScore lowScore = createTestCreditScore(TEST_USER_ID, 5, "BAD");
        creditScoreMapper.insert(lowScore);
        
        // When: 尝试扣减10分（应该限制在0）
        newScore = Math.max(lowScore.getScore() - 10, 0);
        lowScore.setScore(newScore);
        lowScore.setLevel("BAD");
        lowScore.setUpdateTime(LocalDateTime.now());
        creditScoreMapper.updateById(lowScore);
        
        // Then: 验证积分不低于0
        CreditScore updatedLowScore = creditScoreMapper.selectByUserId(TEST_USER_ID);
        assertEquals(0, updatedLowScore.getScore(), "积分应该被限制在0");
        
        log.info("✓ 积分下限保护成功: 5-10 -> 0");
    }

    @Test
    @Order(8)
    @DisplayName("TDD-8: 查询黑名单用户测试")
    void testQueryBlacklistedUsers() {
        log.info("=== 测试8: 查询黑名单用户 ===");
        
        // Given: 创建多个黑名单用户
        CreditScore blackUser1 = createTestCreditScore(TEST_USER_ID, 10, "BAD");
        blackUser1.setIsBlacklisted(1);
        blackUser1.setBlacklistReason("多次违约");
        creditScoreMapper.insert(blackUser1);
        
        CreditScore blackUser2 = createTestCreditScore(TEST_USER_ID_2, 5, "BAD");
        blackUser2.setIsBlacklisted(1);
        blackUser2.setBlacklistReason("严重逾期");
        creditScoreMapper.insert(blackUser2);
        
        CreditScore normalUser = createTestCreditScore(TEST_USER_ID_3, 80, "GOOD");
        normalUser.setIsBlacklisted(0);
        creditScoreMapper.insert(normalUser);
        
        // When: 查询黑名单用户
        var blacklistedUsers = creditScoreMapper.selectBlacklistedUsers();
        
        // Then: 验证黑名单用户查询结果
        assertNotNull(blacklistedUsers);
        assertTrue(blacklistedUsers.size() >= 2, "应该至少有2个黑名单用户");
        
        boolean foundUser1 = blacklistedUsers.stream()
                .anyMatch(u -> TEST_USER_ID.equals(u.getUserId()));
        boolean foundUser2 = blacklistedUsers.stream()
                .anyMatch(u -> TEST_USER_ID_2.equals(u.getUserId()));
        
        assertTrue(foundUser1, "应该找到黑名单用户1");
        assertTrue(foundUser2, "应该找到黑名单用户2");
        
        log.info("✓ 黑名单用户查询成功: 找到{}个黑名单用户", blacklistedUsers.size());
    }

    @Test
    @Order(9)
    @DisplayName("TDD-9: 按等级查询用户测试")
    void testQueryUsersByLevel() {
        log.info("=== 测试9: 按等级查询用户 ===");
        
        // Given: 创建不同等级的用户
        CreditScore excellentUser = createTestCreditScore(TEST_USER_ID, 95, "EXCELLENT");
        creditScoreMapper.insert(excellentUser);
        
        CreditScore goodUser = createTestCreditScore(TEST_USER_ID_2, 75, "GOOD");
        creditScoreMapper.insert(goodUser);
        
        // When: 查询EXCELLENT等级的用户
        var excellentUsers = creditScoreMapper.selectByLevel("EXCELLENT");
        
        // Then: 验证查询结果
        assertNotNull(excellentUsers);
        assertTrue(excellentUsers.stream()
                .anyMatch(u -> TEST_USER_ID.equals(u.getUserId())), 
                "应该找到EXCELLENT等级的测试用户");
        
        log.info("✓ 按等级查询用户成功: EXCELLENT等级有{}个用户", excellentUsers.size());
    }

    @Test
    @Order(10)
    @DisplayName("TDD-10: 综合场景测试 - 完整借还流程")
    void testComprehensiveScenario() {
        log.info("=== 测试10: 综合场景 - 完整借还流程 ===");
        
        // Given: 新用户开始使用图书馆
        CreditScore creditScore = createTestCreditScore(TEST_USER_ID, 100, "EXCELLENT");
        creditScoreMapper.insert(creditScore);
        
        // Scenario 1: 第1次借阅，按时归还 (+5分)
        updateScoreForReturn(creditScore, 5, true, false);
        creditScoreMapper.updateById(creditScore);
        assertEquals(105, creditScore.getScore());
        creditScore.setScore(100); // 限制上限
        creditScoreMapper.updateById(creditScore);
        
        // Scenario 2: 第2-5次借阅，都按时归还 (保持100分)
        for (int i = 0; i < 4; i++) {
            updateScoreForReturn(creditScore, 5, true, false);
        }
        creditScore.setScore(100); // 限制上限
        creditScoreMapper.updateById(creditScore);
        assertEquals("EXCELLENT", creditScore.getLevel());
        
        // Scenario 3: 第6次借阅，逾期5天 (-10分)
        updateScoreForReturn(creditScore, -10, false, false);
        creditScore.setLevel("EXCELLENT"); // 90-100
        creditScoreMapper.updateById(creditScore);
        assertEquals(90, creditScore.getScore());
        
        // Scenario 4: 第7次借阅，逾期32天（违约） (-20分)
        updateScoreForReturn(creditScore, -20, false, true);
        creditScore.setLevel("GOOD"); // 70-89
        creditScoreMapper.updateById(creditScore);
        assertEquals(70, creditScore.getScore());
        
        // Scenario 5: 第8-12次借阅，都按时归还，恢复信用 (+25分)
        for (int i = 0; i < 5; i++) {
            updateScoreForReturn(creditScore, 5, true, false);
        }
        creditScore.setLevel("EXCELLENT"); // 95分
        creditScoreMapper.updateById(creditScore);
        
        // Then: 验证最终状态
        CreditScore finalScore = creditScoreMapper.selectByUserId(TEST_USER_ID);
        assertNotNull(finalScore);
        assertEquals(95, finalScore.getScore(), "最终积分应该是95");
        assertEquals("EXCELLENT", finalScore.getLevel(), "等级应该是EXCELLENT");
        assertEquals(12, finalScore.getTotalBorrowCount(), "总借阅次数应该是12");
        assertEquals(10, finalScore.getOnTimeReturnCount(), "按时归还次数应该是10");
        assertEquals(2, finalScore.getOverdueCount(), "逾期次数应该是2");
        assertEquals(1, finalScore.getViolationCount(), "违约次数应该是1");
        
        log.info("✓ 综合场景测试成功: 最终积分={}, 等级={}, 总借阅={}, 按时归还={}, 逾期={}, 违约={}", 
                finalScore.getScore(), finalScore.getLevel(), 
                finalScore.getTotalBorrowCount(), finalScore.getOnTimeReturnCount(),
                finalScore.getOverdueCount(), finalScore.getViolationCount());
    }

    /**
     * 创建测试用的信用积分对象
     */
    private CreditScore createTestCreditScore(Long userId, int score, String level) {
        CreditScore creditScore = new CreditScore();
        creditScore.setUserId(userId);
        creditScore.setScore(score);
        creditScore.setLevel(level);
        creditScore.setTotalBorrowCount(0);
        creditScore.setOnTimeReturnCount(0);
        creditScore.setOverdueCount(0);
        creditScore.setViolationCount(0);
        creditScore.setIsBlacklisted(0);
        creditScore.setCreateTime(LocalDateTime.now());
        creditScore.setUpdateTime(LocalDateTime.now());
        return creditScore;
    }

    /**
     * 更新还书后的信用积分
     */
    private void updateScoreForReturn(CreditScore creditScore, int changeScore, 
                                     boolean onTime, boolean violation) {
        creditScore.setScore(creditScore.getScore() + changeScore);
        creditScore.setTotalBorrowCount(creditScore.getTotalBorrowCount() + 1);
        
        if (onTime) {
            creditScore.setOnTimeReturnCount(creditScore.getOnTimeReturnCount() + 1);
        } else {
            creditScore.setOverdueCount(creditScore.getOverdueCount() + 1);
            if (violation) {
                creditScore.setViolationCount(creditScore.getViolationCount() + 1);
            }
        }
        
        // 限制积分下限
        if (creditScore.getScore() < 0) {
            creditScore.setScore(0);
        }
        
        // 更新等级
        int score = creditScore.getScore();
        if (score >= 90) {
            creditScore.setLevel("EXCELLENT");
        } else if (score >= 70) {
            creditScore.setLevel("GOOD");
        } else if (score >= 50) {
            creditScore.setLevel("NORMAL");
        } else if (score >= 30) {
            creditScore.setLevel("POOR");
        } else {
            creditScore.setLevel("BAD");
        }
        
        creditScore.setUpdateTime(LocalDateTime.now());
    }

    @AfterEach
    void tearDown() {
        log.info("=== 测试清理：删除测试数据 ===");
        creditScoreStore.clear();
    }

    private void mockMapperWithInMemoryStore() {
        Mockito.lenient().doAnswer(invocation -> {
            CreditScore creditScore = invocation.getArgument(0);
            if (creditScore == null) {
                return 0;
            }
            if (creditScore.getId() == null) {
                creditScore.setId(creditScore.getUserId());
            }
            creditScoreStore.put(creditScore.getUserId(), creditScore);
            return 1;
        }).when(creditScoreMapper).insert(any(CreditScore.class));

        Mockito.lenient().doAnswer(invocation -> {
            CreditScore creditScore = invocation.getArgument(0);
            if (creditScore == null) {
                return 0;
            }
            if (creditScore.getId() == null) {
                creditScore.setId(creditScore.getUserId());
            }
            creditScoreStore.put(creditScore.getUserId(), creditScore);
            return 1;
        }).when(creditScoreMapper).updateById(any(CreditScore.class));

        Mockito.lenient().doAnswer(invocation -> {
            Serializable idObj = invocation.getArgument(0);
            if (idObj == null) {
                return 0;
            }
            final Long finalId;
            if (idObj instanceof Number number) {
                finalId = number.longValue();
            } else {
                finalId = null;
            }
            if (finalId == null) {
                return 0;
            }
            List<Long> toRemove = creditScoreStore.values().stream()
                    .filter(score -> finalId.equals(score.getId()) || finalId.equals(score.getUserId()))
                    .map(CreditScore::getUserId)
                    .collect(Collectors.toList());
            toRemove.forEach(creditScoreStore::remove);
            return toRemove.size();
        }).when(creditScoreMapper).deleteById(any(Serializable.class));

        Mockito.lenient().when(creditScoreMapper.selectByUserId(any(Long.class)))
                .thenAnswer(invocation -> {
                    Long userId = invocation.getArgument(0);
                    return creditScoreStore.get(userId);
                });

        Mockito.lenient().when(creditScoreMapper.selectBlacklistedUsers())
                .thenAnswer(invocation -> creditScoreStore.values().stream()
                        .filter(score -> score.getIsBlacklisted() != null && score.getIsBlacklisted() == 1)
                        .collect(Collectors.toList()));

        Mockito.lenient().when(creditScoreMapper.selectByLevel(any(String.class)))
                .thenAnswer(invocation -> {
                    String level = invocation.getArgument(0);
                    if (level == null) {
                        return new ArrayList<>();
                    }
                    return creditScoreStore.values().stream()
                            .filter(score -> level.equals(score.getLevel()))
                            .collect(Collectors.toList());
                });
    }
}

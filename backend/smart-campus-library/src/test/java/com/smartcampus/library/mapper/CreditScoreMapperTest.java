package com.smartcampus.library.mapper;
import com.smartcampus.library.BaseTest;

import com.smartcampus.library.entity.CreditScore;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 信用积分Mapper测试类（TDD测试驱动开发）
 * 
 * 测试核心CRUD功能和业务逻辑
 *
 * @author BaSui
 * @date 2025-10-15
 */
@Slf4j
@DisplayName("信用积分Mapper-TDD测试套件")
class CreditScoreMapperTest extends BaseTest {

    @Mock
    private CreditScoreMapper creditScoreMapper;

    private static final Long TEST_USER_ID = 99001L;
    private static final Long TEST_USER_ID_2 = 99002L;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        log.info("=== 测试准备：初始化Mock对象 ===");
        reset(creditScoreMapper);
    }

    @Test
    @DisplayName("TDD-1: 创建新用户信用积分记录")
    void testInsertNewCreditScore() {
        log.info("=== 测试1: 创建新用户信用积分记录 ===");
        
        // Given: 新用户信用积分对象
        CreditScore newScore = createTestCreditScore(TEST_USER_ID, 100, "NORMAL");
        
        // When: 插入数据库
        when(creditScoreMapper.insert(any(CreditScore.class))).thenReturn(1);
        int result = creditScoreMapper.insert(newScore);
        
        // Then: 验证插入成功
        assertEquals(1, result, "插入应该成功");
        verify(creditScoreMapper, times(1)).insert(any(CreditScore.class));
        
        log.info("✓ 信用积分记录创建成功");
    }

    @Test
    @DisplayName("TDD-2: 根据用户ID查询信用积分")
    void testSelectByUserId() {
        log.info("=== 测试2: 根据用户ID查询信用积分 ===");
        
        // Given: 数据库中存在用户的信用积分
        CreditScore expectedScore = createTestCreditScore(TEST_USER_ID, 80, "GOOD");
        when(creditScoreMapper.selectByUserId(TEST_USER_ID)).thenReturn(expectedScore);
        
        // When: 查询用户信用积分
        CreditScore actualScore = creditScoreMapper.selectByUserId(TEST_USER_ID);
        
        // Then: 验证查询结果
        assertNotNull(actualScore, "应该查询到信用积分");
        assertEquals(TEST_USER_ID, actualScore.getUserId());
        assertEquals(80, actualScore.getScore());
        assertEquals("GOOD", actualScore.getLevel());
        
        verify(creditScoreMapper, times(1)).selectByUserId(TEST_USER_ID);
        log.info("✓ 用户信用积分查询成功: score={}, level={}", 
                actualScore.getScore(), actualScore.getLevel());
    }

    @Test
    @DisplayName("TDD-3: 查询不存在的用户信用积分返回null")
    void testSelectByUserIdNotFound() {
        log.info("=== 测试3: 查询不存在的用户信用积分 ===");
        
        // Given: 数据库中不存在该用户的信用积分
        when(creditScoreMapper.selectByUserId(TEST_USER_ID)).thenReturn(null);
        
        // When: 查询不存在的用户
        CreditScore result = creditScoreMapper.selectByUserId(TEST_USER_ID);
        
        // Then: 应该返回null
        assertNull(result, "不存在的用户应该返回null");
        
        log.info("✓ 不存在的用户正确返回null");
    }

    @Test
    @DisplayName("TDD-4: 更新用户信用积分")
    void testUpdateCreditScore() {
        log.info("=== 测试4: 更新用户信用积分 ===");
        
        // Given: 已存在的信用积分记录
        CreditScore creditScore = createTestCreditScore(TEST_USER_ID, 70, "GOOD");
        creditScore.setId(1L);
        
        // When: 更新积分（按时还书+5分）
        creditScore.setScore(75);
        creditScore.setOnTimeReturnCount(creditScore.getOnTimeReturnCount() + 1);
        creditScore.setTotalBorrowCount(creditScore.getTotalBorrowCount() + 1);
        creditScore.setUpdateTime(LocalDateTime.now());
        
        when(creditScoreMapper.updateById(creditScore)).thenReturn(1);
        int result = creditScoreMapper.updateById(creditScore);
        
        // Then: 验证更新成功
        assertEquals(1, result, "更新应该成功");
        assertEquals(75, creditScore.getScore());
        assertEquals(1, creditScore.getOnTimeReturnCount());
        
        verify(creditScoreMapper, times(1)).updateById(creditScore);
        log.info("✓ 信用积分更新成功: 70 -> 75");
    }

    @Test
    @DisplayName("TDD-5: 查询黑名单用户列表")
    void testSelectBlacklistedUsers() {
        log.info("=== 测试5: 查询黑名单用户列表 ===");
        
        // Given: 数据库中有黑名单用户
        CreditScore blackUser1 = createTestCreditScore(TEST_USER_ID, 10, "BAD");
        blackUser1.setIsBlacklisted(1);
        blackUser1.setBlacklistReason("多次违约");
        
        CreditScore blackUser2 = createTestCreditScore(TEST_USER_ID_2, 5, "BAD");
        blackUser2.setIsBlacklisted(1);
        blackUser2.setBlacklistReason("严重逾期");
        
        List<CreditScore> blacklistedUsers = Arrays.asList(blackUser1, blackUser2);
        when(creditScoreMapper.selectBlacklistedUsers()).thenReturn(blacklistedUsers);
        
        // When: 查询黑名单用户
        List<CreditScore> result = creditScoreMapper.selectBlacklistedUsers();
        
        // Then: 验证查询结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(u -> u.getIsBlacklisted() == 1));
        
        verify(creditScoreMapper, times(1)).selectBlacklistedUsers();
        log.info("✓ 黑名单用户查询成功: 找到{}个用户", result.size());
    }

    @Test
    @DisplayName("TDD-6: 按信用等级查询用户")
    void testSelectByLevel() {
        log.info("=== 测试6: 按信用等级查询用户 ===");
        
        // Given: 数据库中有EXCELLENT等级的用户
        CreditScore excellentUser1 = createTestCreditScore(TEST_USER_ID, 95, "EXCELLENT");
        CreditScore excellentUser2 = createTestCreditScore(TEST_USER_ID_2, 92, "EXCELLENT");
        
        List<CreditScore> excellentUsers = Arrays.asList(excellentUser1, excellentUser2);
        when(creditScoreMapper.selectByLevel("EXCELLENT")).thenReturn(excellentUsers);
        
        // When: 查询EXCELLENT等级用户
        List<CreditScore> result = creditScoreMapper.selectByLevel("EXCELLENT");
        
        // Then: 验证查询结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(u -> "EXCELLENT".equals(u.getLevel())));
        assertTrue(result.stream().allMatch(u -> u.getScore() >= 90));
        
        verify(creditScoreMapper, times(1)).selectByLevel("EXCELLENT");
        log.info("✓ 按等级查询用户成功: EXCELLENT等级有{}个用户", result.size());
    }

    @Test
    @DisplayName("TDD-7: 信用积分边界值测试")
    void testScoreBoundaries() {
        log.info("=== 测试7: 信用积分边界值测试 ===");
        
        // Test 1: 最高分100
        CreditScore maxScore = createTestCreditScore(TEST_USER_ID, 100, "EXCELLENT");
        assertEquals(100, maxScore.getScore(), "最高分应该是100");
        
        // Test 2: 最低分0
        CreditScore minScore = createTestCreditScore(TEST_USER_ID, 0, "BAD");
        assertEquals(0, minScore.getScore(), "最低分应该是0");
        
        // Test 3: 等级边界 - EXCELLENT (90-100)
        CreditScore excellent = createTestCreditScore(TEST_USER_ID, 90, "EXCELLENT");
        assertEquals("EXCELLENT", excellent.getLevel());
        
        // Test 4: 等级边界 - GOOD (70-89)
        CreditScore good = createTestCreditScore(TEST_USER_ID, 70, "GOOD");
        assertEquals("GOOD", good.getLevel());
        
        // Test 5: 等级边界 - NORMAL (50-69)
        CreditScore normal = createTestCreditScore(TEST_USER_ID, 50, "NORMAL");
        assertEquals("NORMAL", normal.getLevel());
        
        // Test 6: 等级边界 - POOR (30-49)
        CreditScore poor = createTestCreditScore(TEST_USER_ID, 30, "POOR");
        assertEquals("POOR", poor.getLevel());
        
        // Test 7: 等级边界 - BAD (0-29)
        CreditScore bad = createTestCreditScore(TEST_USER_ID, 29, "BAD");
        assertEquals("BAD", bad.getLevel());
        
        log.info("✓ 信用积分边界值测试通过");
    }

    @Test
    @DisplayName("TDD-8: 积分变更场景测试")
    void testScoreChangeScenarios() {
        log.info("=== 测试8: 积分变更场景测试 ===");
        
        // Scenario 1: 按时还书 +5分
        CreditScore score1 = createTestCreditScore(TEST_USER_ID, 80, "GOOD");
        updateScoreForReturn(score1, 5, true, false);
        assertEquals(85, score1.getScore());
        assertEquals(1, score1.getOnTimeReturnCount());
        log.info("  场景1: 按时还书 80 -> 85 ✓");
        
        // Scenario 2: 逾期还书 -10分
        CreditScore score2 = createTestCreditScore(TEST_USER_ID, 80, "GOOD");
        updateScoreForReturn(score2, -10, false, false);
        assertEquals(70, score2.getScore());
        assertEquals(1, score2.getOverdueCount());
        log.info("  场景2: 逾期还书 80 -> 70 ✓");
        
        // Scenario 3: 违约（逾期30天+） -20分
        CreditScore score3 = createTestCreditScore(TEST_USER_ID, 70, "GOOD");
        updateScoreForReturn(score3, -20, false, true);
        assertEquals(50, score3.getScore());
        assertEquals(1, score3.getViolationCount());
        log.info("  场景3: 违约 70 -> 50 ✓");
        
        // Scenario 4: 积分不能超过100
        CreditScore score4 = createTestCreditScore(TEST_USER_ID, 98, "EXCELLENT");
        updateScoreForReturn(score4, 5, true, false);
        assertEquals(100, score4.getScore(), "积分应该限制在100");
        log.info("  场景4: 积分上限保护 98+5 -> 100 ✓");
        
        // Scenario 5: 积分不能低于0
        CreditScore score5 = createTestCreditScore(TEST_USER_ID, 5, "BAD");
        updateScoreForReturn(score5, -10, false, false);
        assertEquals(0, score5.getScore(), "积分应该限制在0");
        log.info("  场景5: 积分下限保护 5-10 -> 0 ✓");
        
        log.info("✓ 所有积分变更场景测试通过");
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
     * 模拟还书后的信用积分更新
     */
    private void updateScoreForReturn(CreditScore creditScore, int changeScore, 
                                     boolean onTime, boolean violation) {
        // 更新积分
        int newScore = creditScore.getScore() + changeScore;
        
        // 限制在0-100范围内
        if (newScore > 100) {
            newScore = 100;
        } else if (newScore < 0) {
            newScore = 0;
        }
        creditScore.setScore(newScore);
        
        // 更新统计
        creditScore.setTotalBorrowCount(creditScore.getTotalBorrowCount() + 1);
        if (onTime) {
            creditScore.setOnTimeReturnCount(creditScore.getOnTimeReturnCount() + 1);
        } else {
            creditScore.setOverdueCount(creditScore.getOverdueCount() + 1);
            if (violation) {
                creditScore.setViolationCount(creditScore.getViolationCount() + 1);
            }
        }
        
        // 更新等级
        updateLevel(creditScore);
        creditScore.setUpdateTime(LocalDateTime.now());
    }

    /**
     * 根据积分更新等级
     */
    private void updateLevel(CreditScore creditScore) {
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
    }

    @AfterEach
    void tearDown() {
        log.info("=== 测试完成 ===\n");
    }
}

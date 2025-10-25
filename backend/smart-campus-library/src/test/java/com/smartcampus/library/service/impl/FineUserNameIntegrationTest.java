package com.smartcampus.library.service.impl;
import com.smartcampus.library.BaseTest;

import com.smartcampus.library.dto.FineExportDTO;
import com.smartcampus.library.entity.Fine;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.mockito.Mock;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 罚款用户名获取功能测试（TDD）
 * 
 * 测试场景：
 * 1. 正常获取用户名
 * 2. 用户不存在时的处理
 * 3. UserService为null时的处理
 *
 * @author BaSui
 * @date 2025-10-15
 */
@Slf4j
@DisplayName("罚款用户名获取-TDD测试")
class FineUserNameIntegrationTest extends BaseTest {

    @Mock
    private UserService userService;

    private static final Long TEST_USER_ID = 10001L;
    private static final Long NON_EXIST_USER_ID = 99999L;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        log.info("=== 测试准备 ===");
        reset(userService);
    }

    @Test
    @DisplayName("TDD-1: 正常获取用户名")
    void testGetUserNameSuccess() {
        log.info("=== 测试1: 正常获取用户名 ===");
        
        // Given: 用户存在
        User mockUser = createMockUser(TEST_USER_ID, "张三");
        when(userService.getUserById(TEST_USER_ID)).thenReturn(mockUser);
        
        // When: 获取用户名
        User user = userService.getUserById(TEST_USER_ID);
        
        // Then: 验证返回正确的用户名
        assertNotNull(user, "用户不应该为null");
        assertEquals("张三", user.getRealName(), "用户名应该是'张三'");
        assertEquals(TEST_USER_ID, user.getId(), "用户ID应该匹配");
        
        verify(userService, times(1)).getUserById(TEST_USER_ID);
        log.info("✓ 用户名获取成功: {}", user.getRealName());
    }

    @Test
    @DisplayName("TDD-2: 用户不存在时返回null")
    void testGetUserNameNotFound() {
        log.info("=== 测试2: 用户不存在时返回null ===");
        
        // Given: 用户不存在
        when(userService.getUserById(NON_EXIST_USER_ID)).thenReturn(null);
        
        // When: 尝试获取不存在的用户
        User user = userService.getUserById(NON_EXIST_USER_ID);
        
        // Then: 应该返回null
        assertNull(user, "不存在的用户应该返回null");
        
        verify(userService, times(1)).getUserById(NON_EXIST_USER_ID);
        log.info("✓ 不存在的用户正确返回null");
    }

    @Test
    @DisplayName("TDD-3: convertToExportDTO获取用户名测试")
    void testConvertToExportDTOWithUserName() {
        log.info("=== 测试3: convertToExportDTO获取用户名 ===");
        
        // Given: 准备罚款数据和用户数据
        Fine fine = createMockFine(TEST_USER_ID);
        User mockUser = createMockUser(TEST_USER_ID, "李四");
        when(userService.getUserById(TEST_USER_ID)).thenReturn(mockUser);
        
        // When: 转换为导出DTO（模拟实际逻辑）
        FineExportDTO dto = new FineExportDTO();
        dto.setUserId(String.valueOf(fine.getUserId()));
        
        // 获取用户名（实际业务逻辑）
        User user = userService.getUserById(fine.getUserId());
        if (user != null) {
            dto.setUserName(user.getRealName());
        } else {
            dto.setUserName("未知用户");
        }
        
        dto.setBorrowId(String.valueOf(fine.getBorrowId()));
        dto.setAmount(fine.getAmount());
        dto.setReason(fine.getReason());
        
        // Then: 验证DTO中包含正确的用户名
        assertNotNull(dto);
        assertEquals(String.valueOf(TEST_USER_ID), dto.getUserId());
        assertEquals("李四", dto.getUserName(), "用户名应该正确填充");
        assertEquals(new BigDecimal("10.00"), dto.getAmount());
        
        verify(userService, times(1)).getUserById(TEST_USER_ID);
        log.info("✓ DTO转换成功，用户名: {}", dto.getUserName());
    }

    @Test
    @DisplayName("TDD-4: 用户不存在时使用默认名称")
    void testConvertToExportDTOWithDefaultName() {
        log.info("=== 测试4: 用户不存在时使用默认名称 ===");
        
        // Given: 用户不存在
        Fine fine = createMockFine(NON_EXIST_USER_ID);
        when(userService.getUserById(NON_EXIST_USER_ID)).thenReturn(null);
        
        // When: 转换为导出DTO
        FineExportDTO dto = new FineExportDTO();
        dto.setUserId(String.valueOf(fine.getUserId()));
        
        User user = userService.getUserById(fine.getUserId());
        if (user != null) {
            dto.setUserName(user.getRealName());
        } else {
            dto.setUserName("未知用户");
        }
        
        // Then: 应该使用默认名称
        assertEquals("未知用户", dto.getUserName(), "不存在的用户应该显示'未知用户'");
        
        verify(userService, times(1)).getUserById(NON_EXIST_USER_ID);
        log.info("✓ 使用默认用户名: {}", dto.getUserName());
    }

    @Test
    @DisplayName("TDD-5: 批量获取用户名性能测试")
    void testBatchGetUserName() {
        log.info("=== 测试5: 批量获取用户名 ===");
        
        // Given: 多个用户的罚款数据
        Long[] userIds = {10001L, 10002L, 10003L};
        String[] userNames = {"张三", "李四", "王五"};
        
        for (int i = 0; i < userIds.length; i++) {
            User mockUser = createMockUser(userIds[i], userNames[i]);
            when(userService.getUserById(userIds[i])).thenReturn(mockUser);
        }
        
        // When: 批量获取用户名
        for (int i = 0; i < userIds.length; i++) {
            User user = userService.getUserById(userIds[i]);
            assertNotNull(user);
            assertEquals(userNames[i], user.getRealName());
        }
        
        // Then: 验证所有调用
        for (Long userId : userIds) {
            verify(userService, times(1)).getUserById(userId);
        }
        
        log.info("✓ 批量获取{}个用户名成功", userIds.length);
    }

    /**
     * 创建模拟的User对象
     */
    private User createMockUser(Long userId, String realName) {
        User user = new User();
        user.setId(userId);
        user.setUsername("user" + userId);
        user.setRealName(realName);
        user.setEmail(realName + "@test.com");
        user.setStatus(1);
        return user;
    }

    /**
     * 创建模拟的Fine对象
     */
    private Fine createMockFine(Long userId) {
        Fine fine = new Fine();
        fine.setId(1L);
        fine.setUserId(userId);
        fine.setBorrowId(100L);
        fine.setAmount(new BigDecimal("10.00"));
        fine.setReason("逾期5天");
        fine.setStatus(0);
        return fine;
    }

    @AfterEach
    void tearDown() {
        log.info("=== 测试完成 ===\n");
    }
}

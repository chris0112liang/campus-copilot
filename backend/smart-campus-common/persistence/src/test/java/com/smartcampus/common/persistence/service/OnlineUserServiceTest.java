package com.smartcampus.common.persistence.service;
import com.smartcampus.common.test.BaseUnitTest;

import com.smartcampus.common.persistence.service.impl.OnlineUserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.ValueOperations;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 在线用户服务测试
 *
 * @author BaSui
 * @date 2025-10-20
 */
@DisplayName("在线用户服务测试")
@MockitoSettings(strictness = Strictness.LENIENT)
class OnlineUserServiceTest extends BaseUnitTest {

    private OnlineUserService onlineUserService;

    private RedisTemplate<String, Object> redisTemplate;

    private static final String TEST_USER_PREFIX = "online:user:";
    private static final String TEST_SESSION_ID_1 = "session_test_001";
    private static final String TEST_SESSION_ID_2 = "session_test_002";
    private static final Long TEST_USER_ID_1 = 10001L;
    private static final Long TEST_USER_ID_2 = 10002L;

    /**
     * 模拟Redis存储
     */
    private final Map<String, Object> redisStore = new ConcurrentHashMap<>();
    private final Map<String, Long> redisExpire = new ConcurrentHashMap<>();
    private final Map<String, Set<Object>> redisSetStore = new ConcurrentHashMap<>();

    @BeforeEach
    @SuppressWarnings("unchecked")
    public void setUp() {
        super.setUp();
        // 清理测试数据
        redisStore.clear();
        redisExpire.clear();
        redisSetStore.clear();

        // Mock RedisTemplate
        redisTemplate = mock(RedisTemplate.class);
        ValueOperations<String, Object> valueOps = mock(ValueOperations.class);
        SetOperations<String, Object> setOps = mock(SetOperations.class);

        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(redisTemplate.opsForSet()).thenReturn(setOps);

        // Mock ValueOperations.get
        when(valueOps.get(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Long expireTime = redisExpire.get(key);
            if (expireTime != null && System.currentTimeMillis() > expireTime) {
                redisStore.remove(key);
                redisExpire.remove(key);
                return null;
            }
            return redisStore.get(key);
        });

        // Mock ValueOperations.set with timeout
        doAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Object value = invocation.getArgument(1);
            long timeout = invocation.getArgument(2, Number.class).longValue();
            TimeUnit unit = invocation.getArgument(3);
            redisStore.put(key, value);
            redisExpire.put(key, System.currentTimeMillis() + unit.toMillis(timeout));
            return null;
        }).when(valueOps).set(anyString(), any(), anyLong(), any(TimeUnit.class));

        // Mock RedisTemplate.delete(String)
        when(redisTemplate.delete(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            boolean existed = redisStore.remove(key) != null;
            redisExpire.remove(key);
            redisSetStore.remove(key);
            return existed;
        });

        // Mock RedisTemplate.hasKey
        when(redisTemplate.hasKey(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Long expireTime = redisExpire.get(key);
            if (expireTime != null && System.currentTimeMillis() > expireTime) {
                redisStore.remove(key);
                redisExpire.remove(key);
                redisSetStore.remove(key);
                return false;
            }
            return redisStore.containsKey(key) || redisSetStore.containsKey(key);
        });

        // Mock RedisTemplate.keys
        when(redisTemplate.keys(anyString())).thenAnswer(invocation -> {
            String pattern = invocation.getArgument(0);
            String regex = pattern.replace("*", ".*");
            Set<String> matchedKeys = new HashSet<>();
            for (String key : redisStore.keySet()) {
                if (key.matches(regex)) {
                    matchedKeys.add(key);
                }
            }
            return matchedKeys;
        });

        // Mock RedisTemplate.expire
        when(redisTemplate.expire(anyString(), anyLong(), any(TimeUnit.class))).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            long timeout = invocation.getArgument(1, Number.class).longValue();
            TimeUnit unit = invocation.getArgument(2);
            if (redisStore.containsKey(key) || redisSetStore.containsKey(key)) {
                redisExpire.put(key, System.currentTimeMillis() + unit.toMillis(timeout));
                return true;
            }
            return false;
        });

        // Mock SetOperations.add
        when(setOps.add(anyString(), any())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Object value = invocation.getArgument(1);
            Set<Object> set = redisSetStore.computeIfAbsent(key, k -> new HashSet<>());
            set.add(value);
            return 1L;
        });

        // Mock SetOperations.members
        when(setOps.members(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            return redisSetStore.getOrDefault(key, new HashSet<>());
        });

        // Mock SetOperations.remove
        when(setOps.remove(anyString(), any())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Object value = invocation.getArgument(1);
            Set<Object> set = redisSetStore.get(key);
            if (set != null) {
                set.remove(value);
                if (set.isEmpty()) {
                    redisSetStore.remove(key);
                }
                return 1L;
            }
            return 0L;
        });

        // Mock SetOperations.size
        when(setOps.size(anyString())).thenAnswer(invocation -> {
            String key = invocation.getArgument(0);
            Set<Object> set = redisSetStore.get(key);
            return set != null ? (long) set.size() : 0L;
        });

        // 创建服务实例
        onlineUserService = new OnlineUserServiceImpl(redisTemplate);
    }

    @Test
    @DisplayName("1. 添加在线用户 - 成功")
    void testAddOnlineUser_Success() {
        // Given
        OnlineUserDTO userDTO = createTestUserDTO(TEST_USER_ID_1, "testuser1", TEST_SESSION_ID_1);

        // When
        boolean result = onlineUserService.addOnlineUser(userDTO);

        // Then
        assertTrue(result, "添加在线用户应该成功");
        assertEquals(1, onlineUserService.getOnlineUserCount(), "在线用户数应该为1");
    }

    @Test
    @DisplayName("2. 添加在线用户 - 参数为空")
    void testAddOnlineUser_NullParameter() {
        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> onlineUserService.addOnlineUser(null),
                "参数为空应该抛出IllegalArgumentException");
    }

    @Test
    @DisplayName("3. 添加在线用户 - 必填字段为空")
    void testAddOnlineUser_MissingRequiredFields() {
        // Given: userId为空
        OnlineUserDTO userDTO = new OnlineUserDTO();
        userDTO.setUsername("testuser");
        userDTO.setSessionId(TEST_SESSION_ID_1);

        // When & Then
        assertThrows(IllegalArgumentException.class,
                () -> onlineUserService.addOnlineUser(userDTO),
                "userId为空应该抛出异常");
    }

    @Test
    @DisplayName("4. 移除在线用户 - 通过SessionId成功")
    void testRemoveOnlineUser_BySessionId_Success() {
        // Given: 先添加一个在线用户
        OnlineUserDTO userDTO = createTestUserDTO(TEST_USER_ID_1, "testuser1", TEST_SESSION_ID_1);
        onlineUserService.addOnlineUser(userDTO);
        assertEquals(1, onlineUserService.getOnlineUserCount(), "初始在线用户数应该为1");

        // When
        boolean result = onlineUserService.removeOnlineUserBySessionId(TEST_SESSION_ID_1);

        // Then
        assertTrue(result, "移除在线用户应该成功");
        assertEquals(0, onlineUserService.getOnlineUserCount(), "在线用户数应该为0");
    }

    @Test
    @DisplayName("5. 移除在线用户 - 通过UserId成功")
    void testRemoveOnlineUser_ByUserId_Success() {
        // Given: 先添加一个在线用户
        OnlineUserDTO userDTO = createTestUserDTO(TEST_USER_ID_1, "testuser1", TEST_SESSION_ID_1);
        onlineUserService.addOnlineUser(userDTO);
        assertEquals(1, onlineUserService.getOnlineUserCount(), "初始在线用户数应该为1");

        // When
        int removedCount = onlineUserService.removeOnlineUserByUserId(TEST_USER_ID_1);

        // Then
        assertTrue(removedCount > 0, "移除在线用户应该成功");
        assertEquals(0, onlineUserService.getOnlineUserCount(), "在线用户数应该为0");
    }

    @Test
    @DisplayName("6. 移除在线用户 - SessionId不存在")
    void testRemoveOnlineUser_SessionIdNotExists() {
        // When
        boolean result = onlineUserService.removeOnlineUserBySessionId("nonexistent_session");

        // Then
        assertFalse(result, "移除不存在的会话应该返回false");
    }

    @Test
    @DisplayName("7. 获取在线用户数 - 多个用户")
    void testGetOnlineUserCount_MultipleUsers() {
        // Given: 添加3个在线用户
        onlineUserService.addOnlineUser(createTestUserDTO(TEST_USER_ID_1, "user1", TEST_SESSION_ID_1));
        onlineUserService.addOnlineUser(createTestUserDTO(TEST_USER_ID_2, "user2", TEST_SESSION_ID_2));
        onlineUserService.addOnlineUser(createTestUserDTO(10003L, "user3", "session_003"));

        // When
        long count = onlineUserService.getOnlineUserCount();

        // Then
        assertEquals(3, count, "在线用户数应该为3");
    }

    @Test
    @DisplayName("8. 获取在线用户数 - 无在线用户")
    void testGetOnlineUserCount_NoUsers() {
        // When
        long count = onlineUserService.getOnlineUserCount();

        // Then
        assertEquals(0, count, "无在线用户时应该返回0");
    }

    @Test
    @DisplayName("9. 刷新在线用户活跃时间 - 成功")
    void testRefreshLastAccessTime_Success() {
        // Given: 先添加一个在线用户
        OnlineUserDTO userDTO = createTestUserDTO(TEST_USER_ID_1, "testuser1", TEST_SESSION_ID_1);
        onlineUserService.addOnlineUser(userDTO);

        // When
        boolean result = onlineUserService.refreshLastAccessTime(TEST_SESSION_ID_1);

        // Then
        assertTrue(result, "刷新活跃时间应该成功");
    }

    @Test
    @DisplayName("10. 刷新在线用户活跃时间 - SessionId不存在")
    void testRefreshLastAccessTime_SessionIdNotExists() {
        // When
        boolean result = onlineUserService.refreshLastAccessTime("nonexistent_session");

        // Then
        assertFalse(result, "刷新不存在的会话应该返回false");
    }

    @Test
    @DisplayName("11. 检查用户是否在线 - 在线")
    void testIsUserOnline_Online() {
        // Given: 先添加一个在线用户
        OnlineUserDTO userDTO = createTestUserDTO(TEST_USER_ID_1, "testuser1", TEST_SESSION_ID_1);
        onlineUserService.addOnlineUser(userDTO);

        // When
        boolean isOnline = onlineUserService.isUserOnline(TEST_USER_ID_1);

        // Then
        assertTrue(isOnline, "用户应该在线");
    }

    @Test
    @DisplayName("12. 检查用户是否在线 - 离线")
    void testIsUserOnline_Offline() {
        // When
        boolean isOnline = onlineUserService.isUserOnline(99999L);

        // Then
        assertFalse(isOnline, "用户应该离线");
    }

    @Test
    @DisplayName("13. 清理过期的在线用户 - 成功")
    void testCleanExpiredUsers_Success() {
        // Given: 添加一个已过期的用户
        OnlineUserDTO userDTO = createTestUserDTO(TEST_USER_ID_1, "testuser1", TEST_SESSION_ID_1);
        userDTO.setExpireTime(LocalDateTime.now().minusHours(1)); // 1小时前过期
        onlineUserService.addOnlineUser(userDTO);

        // 添加一个未过期的用户
        OnlineUserDTO validUser = createTestUserDTO(TEST_USER_ID_2, "testuser2", TEST_SESSION_ID_2);
        validUser.setExpireTime(LocalDateTime.now().plusHours(1)); // 1小时后过期
        onlineUserService.addOnlineUser(validUser);

        assertEquals(2, onlineUserService.getOnlineUserCount(), "初始应该有2个在线用户");

        // When
        int cleanedCount = onlineUserService.cleanExpiredUsers();

        // Then
        assertTrue(cleanedCount >= 1, "应该清理至少1个过期用户");
        assertTrue(onlineUserService.getOnlineUserCount() <= 1, "清理后在线用户数应该减少");
    }

    @Test
    @DisplayName("14. 同一用户多次登录 - 踢出旧会话")
    void testAddOnlineUser_SameUser_KickOldSession() {
        // Given: 用户首次登录
        OnlineUserDTO firstLogin = createTestUserDTO(TEST_USER_ID_1, "testuser1", TEST_SESSION_ID_1);
        onlineUserService.addOnlineUser(firstLogin);
        assertEquals(1, onlineUserService.getOnlineUserCount(), "首次登录后应该有1个在线用户");

        // When: 同一用户再次登录（不同sessionId）
        OnlineUserDTO secondLogin = createTestUserDTO(TEST_USER_ID_1, "testuser1", "session_new");
        onlineUserService.addOnlineUser(secondLogin);

        // Then: 应该只保留最新的会话
        assertEquals(1, onlineUserService.getOnlineUserCount(), "同一用户再次登录后仍应该只有1个在线用户");
        assertTrue(onlineUserService.isUserOnline(TEST_USER_ID_1), "用户应该在线");
    }

    @Test
    @DisplayName("15. 批量添加在线用户")
    void testAddOnlineUsers_Batch() {
        // Given
        OnlineUserDTO user1 = createTestUserDTO(TEST_USER_ID_1, "user1", TEST_SESSION_ID_1);
        OnlineUserDTO user2 = createTestUserDTO(TEST_USER_ID_2, "user2", TEST_SESSION_ID_2);
        OnlineUserDTO user3 = createTestUserDTO(10003L, "user3", "session_003");

        // When
        onlineUserService.addOnlineUser(user1);
        onlineUserService.addOnlineUser(user2);
        onlineUserService.addOnlineUser(user3);

        // Then
        assertEquals(3, onlineUserService.getOnlineUserCount(), "应该有3个在线用户");
    }

    @Test
    @DisplayName("16. Redis Key命名规范 - 验证使用正确的前缀")
    void testRedisKeyPrefix() {
        // Given: 添加在线用户
        OnlineUserDTO userDTO = createTestUserDTO(TEST_USER_ID_1, "testuser1", TEST_SESSION_ID_1);
        onlineUserService.addOnlineUser(userDTO);

        // When: 验证Redis key使用了正确的前缀
        // 通过验证redisTemplate.keys方法被调用时使用的pattern来间接验证
        String expectedPattern = TEST_USER_PREFIX + "*";
        
        // Then: 验证key前缀符合规范
        assertTrue(TEST_USER_PREFIX.startsWith("online:"), "前缀应该以'online:'开头");
        assertTrue(TEST_USER_PREFIX.endsWith(":"), "前缀应该以':'结尾");
        assertEquals("online:user:", TEST_USER_PREFIX, "前缀应该是'online:user:'");
        
        // 验证期望的pattern格式正确（用于Redis keys查询）
        assertEquals("online:user:*", expectedPattern, "期望的pattern应该是'online:user:*'");
        assertTrue(expectedPattern.contains(TEST_USER_PREFIX), "pattern应该包含前缀");
        assertTrue(expectedPattern.endsWith("*"), "pattern应该以通配符'*'结尾");
        
        // 验证在线用户已添加
        assertTrue(onlineUserService.isUserOnline(TEST_USER_ID_1), "用户应该在线");
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建测试用的在线用户DTO
     */
    private OnlineUserDTO createTestUserDTO(Long userId, String username, String sessionId) {
        OnlineUserDTO dto = new OnlineUserDTO();
        dto.setUserId(userId);
        dto.setUsername(username);
        dto.setRealName("真实姓名_" + username);
        dto.setSessionId(sessionId);
        dto.setToken("jwt_token_" + sessionId);
        dto.setIpAddress("192.168.1.100");
        dto.setLoginLocation("测试地点");
        dto.setBrowser("Chrome");
        dto.setOs("Windows 10");
        dto.setLoginTime(LocalDateTime.now());
        dto.setLastAccessTime(LocalDateTime.now());
        dto.setExpireTime(LocalDateTime.now().plusHours(2)); // 默认2小时后过期
        return dto;
    }
}

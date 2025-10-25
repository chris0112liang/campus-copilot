package com.smartcampus.card.service.impl;

import com.smartcampus.card.dto.AccessAuthDTO;
import com.smartcampus.card.dto.AccessVerifyDTO;
import com.smartcampus.card.entity.AccessPoint;
import com.smartcampus.card.entity.AccessRecord;
import com.smartcampus.card.entity.Card;
import com.smartcampus.card.mapper.AccessPointMapper;
import com.smartcampus.card.mapper.AccessRecordMapper;
import com.smartcampus.card.mapper.CardMapper;
import com.smartcampus.card.service.CardService;
import com.smartcampus.card.vo.AccessRecordVO;
import com.smartcampus.card.vo.AccessStatisticsVO;
import com.smartcampus.card.vo.AccessVerifyResultVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.ValueOperations;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.eq;

/**
 * 门禁控制服务测试类
 * 
 * @author BaSui
 * @date 2025-10-14
 * @description 测试驱动开发 - 门禁服务全覆盖测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("门禁控制服务测试")
class AccessControlServiceImplTest {

    @Mock
    private AccessRecordMapper accessRecordMapper;
    
    @Mock
    private CardMapper cardMapper;
    
    @Mock
    private AccessPointMapper accessPointMapper;
    
    @Mock
    private CardService cardService;
    
    @Mock
    private RedisTemplate<String, Object> redisTemplate;
    
    @Mock
    private SetOperations<String, Object> setOperations;
    
    @Mock
    private ValueOperations<String, Object> valueOperations;
    
    private AccessControlServiceImpl accessControlService;
    
    private Card testCard;
    private AccessPoint testAccessPoint;
    private AccessRecord testRecord;
    
    @BeforeEach
    public void setUp() {
        // Manually create service and inject dependencies
        accessControlService = new AccessControlServiceImpl(cardMapper, accessPointMapper);
        ReflectionTestUtils.setField(accessControlService, "baseMapper", accessRecordMapper);
        ReflectionTestUtils.setField(accessControlService, "redisTemplate", redisTemplate);
        // 初始化测试数据
        testCard = new Card();
        testCard.setId(1L);
        testCard.setCardNumber("2025001");
        testCard.setUserId(100L);
        testCard.setStatus("NORMAL");
        testCard.setBalance(new java.math.BigDecimal("100.00"));
        
        testAccessPoint = new AccessPoint();
        testAccessPoint.setId(1L);
        testAccessPoint.setName("Main Gate");
        testAccessPoint.setDeviceNo("DEVICE001");
        testAccessPoint.setStatus(1);
        
        testRecord = new AccessRecord();
        testRecord.setId(1L);
        testRecord.setCardNo("2025001");
        testRecord.setAccessPointId(1L);
        testRecord.setAccessTime(LocalDateTime.now());
    }
    
    @Test
    @DisplayName("门禁验证 - 成功场景")
    void testVerify_Success() {
        // Given
        AccessVerifyDTO verifyDTO = new AccessVerifyDTO();
        verifyDTO.setCardNumber("2025001");
        verifyDTO.setAccessPointId(1L);
        verifyDTO.setDeviceNo("DEVICE001");
        
        when(cardMapper.selectOne(any())).thenReturn(testCard);
        when(accessPointMapper.selectById(1L)).thenReturn(testAccessPoint);
        when(redisTemplate.opsForSet()).thenReturn(setOperations);
        when(setOperations.isMember(anyString(), anyString())).thenReturn(false); // Not in blacklist
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        // Mock permission check (use cardId not cardNumber)
        when(valueOperations.get(eq("access:permission:1"))).thenReturn(Arrays.asList(1L));
        // Mock time control (return null to skip time check)
        when(valueOperations.get(eq("access:timecontrol:1"))).thenReturn(null);
        
        // When
        when(accessRecordMapper.insert(any(AccessRecord.class))).thenReturn(1);
        
        AccessVerifyResultVO result = accessControlService.verify(verifyDTO);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSuccess()).isTrue();
        assertThat(result.getMessage()).isEqualTo("Access granted");
        
        // Verify a record was created
        verify(accessRecordMapper, atLeastOnce()).insert(any(AccessRecord.class));
    }
    
    @Test
    @DisplayName("门禁验证 - 黑名单用户")
    void testVerify_Blacklisted() {
        // Given
        AccessVerifyDTO verifyDTO = new AccessVerifyDTO();
        verifyDTO.setCardNumber("2025001");
        verifyDTO.setAccessPointId(1L);
        verifyDTO.setDeviceNo("DEVICE001");
        
        when(cardMapper.selectOne(any())).thenReturn(testCard);
        when(redisTemplate.opsForSet()).thenReturn(setOperations);
        when(setOperations.isMember("access:blacklist", "2025001")).thenReturn(true);
        
        // When
        AccessVerifyResultVO result = accessControlService.verify(verifyDTO);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSuccess()).isFalse();
        assertThat(result.getMessage()).contains("blacklisted");
    }
    
    @Test
    @DisplayName("门禁验证 - 无效卡片")
    void testVerify_InvalidCard() {
        // Given
        AccessVerifyDTO verifyDTO = new AccessVerifyDTO();
        verifyDTO.setCardNumber("INVALID");
        verifyDTO.setAccessPointId(1L);
        
        when(cardMapper.selectOne(any())).thenReturn(null);
        
        // When
        AccessVerifyResultVO result = accessControlService.verify(verifyDTO);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSuccess()).isFalse();
        assertThat(result.getMessage()).contains("Invalid card");
    }
    
    @Test
    @DisplayName("门禁验证 - 时间限制")
    void testVerify_TimeRestriction() {
        // Given
        AccessVerifyDTO verifyDTO = new AccessVerifyDTO();
        verifyDTO.setCardNumber("2025001");
        verifyDTO.setAccessPointId(1L);
        // Note: AccessVerifyDTO doesn't have setAccessTime, will use current time
        
        when(cardMapper.selectOne(any())).thenReturn(testCard);
        when(accessPointMapper.selectById(1L)).thenReturn(testAccessPoint);
        when(redisTemplate.opsForSet()).thenReturn(setOperations);
        when(setOperations.isMember(anyString(), anyString())).thenReturn(false); // Not in blacklist
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        // Mock permission (use cardId not cardNumber)
        when(valueOperations.get(eq("access:permission:1"))).thenReturn(Arrays.asList(1L));
        
        // Simulate time restriction: 6:00 - 22:00
        Map<String, String> timeControl = new HashMap<>();
        timeControl.put("startTime", "06:00");
        timeControl.put("endTime", "22:00");
        when(valueOperations.get("access:timecontrol:1")).thenReturn(timeControl);
        
        // When
        AccessVerifyResultVO result = accessControlService.verify(verifyDTO);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getSuccess()).isFalse();
        assertThat(result.getMessage()).contains("Outside allowed time");
    }
    
    @Test
    @DisplayName("记录入场")
    void testRecordEntry() {
        // When
        when(accessRecordMapper.insert(any(AccessRecord.class))).thenReturn(1);
        
        Long recordId = accessControlService.recordEntry("2025001", 1L, "DEVICE001");
        
        // Then
        assertThat(recordId).isNotNull();
        verify(accessRecordMapper).insert(argThat((AccessRecord record) -> 
            "ENTRY".equals(record.getDirection()) && 
            "2025001".equals(record.getCardNo())
        ));
    }
    
    @Test
    @DisplayName("记录出场")
    void testRecordExit() {
        // When
        when(accessRecordMapper.insert(any(AccessRecord.class))).thenReturn(1);
        
        Long recordId = accessControlService.recordExit("2025001", 1L, "DEVICE001");
        
        // Then
        assertThat(recordId).isNotNull();
        verify(accessRecordMapper).insert(argThat((AccessRecord record) -> 
            "EXIT".equals(record.getDirection()) && 
            "2025001".equals(record.getCardNo())
        ));
    }
    
    @Test
    @DisplayName("查询最近记录")
    void testGetRecentRecords() {
        // Given
        List<AccessRecord> records = Arrays.asList(testRecord);
        when(accessRecordMapper.selectList(any())).thenReturn(records);
        
        // When
        List<AccessRecordVO> result = accessControlService.getRecentRecords(100L, 10);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        verify(accessRecordMapper, times(1)).selectList(any());
    }
    
    @Test
    @DisplayName("查询在场人员")
    void testGetPresentPersonnel() {
        // Given
        List<AccessRecord> entryRecords = new ArrayList<>();
        AccessRecord entry = new AccessRecord();
        entry.setCardNo("2025001");
        entry.setDirection("ENTRY");
        entry.setAccessTime(LocalDateTime.now().minusHours(1));
        entryRecords.add(entry);
        
        when(accessRecordMapper.selectList(any())).thenReturn(entryRecords);
        
        // When
        List<AccessRecordVO> result = accessControlService.getPresentPersonnel(1L);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
    }
    
    @Test
    @DisplayName("检查权限 - 有权限")
    void testCheckPermission_Authorized() {
        // Given
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("access:permission:1")).thenReturn(Arrays.asList(1L, 2L));
        
        // When
        boolean hasPermission = accessControlService.checkPermission(1L, 1L);
        
        // Then
        assertThat(hasPermission).isTrue();
    }
    
    @Test
    @DisplayName("检查权限 - 无权限")
    void testCheckPermission_Unauthorized() {
        // Given
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("access:permission:1")).thenReturn(Arrays.asList(2L, 3L));
        
        // When
        boolean hasPermission = accessControlService.checkPermission(1L, 1L);
        
        // Then
        assertThat(hasPermission).isFalse();
    }
    
    @Test
    @DisplayName("检查时间范围 - 允许时间内")
    void testCheckTimeRange_WithinAllowedTime() {
        // Given
        LocalDateTime accessTime = LocalDateTime.of(2025, 1, 1, 10, 0);
        
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        Map<String, String> timeControl = new HashMap<>();
        timeControl.put("startTime", "06:00");
        timeControl.put("endTime", "22:00");
        when(valueOperations.get("access:timecontrol:1")).thenReturn(timeControl);
        
        // When
        boolean allowed = accessControlService.checkTimeRange(1L, accessTime);
        
        // Then
        assertThat(allowed).isTrue();
    }
    
    @Test
    @DisplayName("检查时间范围 - 非允许时间")
    void testCheckTimeRange_OutsideAllowedTime() {
        // Given
        LocalDateTime accessTime = LocalDateTime.of(2025, 1, 1, 23, 0);
        
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        Map<String, String> timeControl = new HashMap<>();
        timeControl.put("startTime", "06:00");
        timeControl.put("endTime", "22:00");
        when(valueOperations.get("access:timecontrol:1")).thenReturn(timeControl);
        
        // When
        boolean allowed = accessControlService.checkTimeRange(1L, accessTime);
        
        // Then
        assertThat(allowed).isFalse();
    }
    
    @Test
    @DisplayName("获取统计数据")
    void testGetStatistics() {
        // Given
        LocalDate date = LocalDate.now();
        List<AccessRecord> records = Arrays.asList(testRecord);
        when(accessRecordMapper.selectList(any())).thenReturn(records);
        
        // When
        AccessStatisticsVO statistics = accessControlService.getStatistics(date, 1L);
        
        // Then
        assertThat(statistics).isNotNull();
        assertThat(statistics.getTotalAccess()).isEqualTo(1);
        assertThat(statistics.getDate()).isEqualTo(date);
    }
    
    @Test
    @DisplayName("批量授权")
    void testBatchAuthorize() {
        // Given
        List<Long> cardIds = Arrays.asList(1L, 2L, 3L);
        List<Long> accessPointIds = Arrays.asList(1L, 2L);
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusDays(30);
        
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        
        // When
        int count = accessControlService.batchAuthorize(cardIds, accessPointIds, startTime, endTime);
        
        // Then
        assertThat(count).isEqualTo(cardIds.size());
        verify(valueOperations, times(cardIds.size())).set(anyString(), any(), any());
    }
    
    @Test
    @DisplayName("添加到黑名单")
    void testAddToBlacklist() {
        // Given
        when(redisTemplate.opsForSet()).thenReturn(setOperations);
        when(cardMapper.selectById(1L)).thenReturn(testCard);
        
        // When
        boolean result = accessControlService.addToBlacklist(1L, "Security violation");
        
        // Then
        assertThat(result).isTrue();
        verify(setOperations, times(1)).add(eq("access:blacklist"), eq("2025001"));
    }
    
    @Test
    @DisplayName("从黑名单移除")
    void testRemoveFromBlacklist() {
        // Given
        when(redisTemplate.opsForSet()).thenReturn(setOperations);
        when(cardMapper.selectById(1L)).thenReturn(testCard);
        when(setOperations.remove("access:blacklist", "2025001")).thenReturn(1L);
        
        // When
        boolean result = accessControlService.removeFromBlacklist(1L);
        
        // Then
        assertThat(result).isTrue();
        verify(setOperations, times(1)).remove("access:blacklist", "2025001");
    }
    
    @Test
    @DisplayName("紧急开门")
    void testEmergencyOpen() {
        // Given
        when(accessPointMapper.selectById(1L)).thenReturn(testAccessPoint);
        
        // When
        boolean result = accessControlService.emergencyOpen(1L, 100L, "Fire alarm");
        
        // Then
        assertThat(result).isTrue();
        verify(accessRecordMapper).insert(argThat((AccessRecord record) ->
            "EMERGENCY".equals(record.getDirection()) &&
            record.getRemark() != null && record.getRemark().contains("Fire alarm")
        ));
    }
    
    @Test
    @DisplayName("查询异常记录")
    void testGetAbnormalRecords() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().minusDays(1);
        LocalDateTime endTime = LocalDateTime.now();
        
        AccessRecord abnormalRecord = new AccessRecord();
        abnormalRecord.setCardNo("2025001");
        abnormalRecord.setStatus(2); // Abnormal status
        abnormalRecord.setRemark("Multiple failed attempts");
        
        when(accessRecordMapper.selectList(any())).thenReturn(Arrays.asList(abnormalRecord));
        
        // When
        List<AccessRecordVO> result = accessControlService.getAbnormalRecords(startTime, endTime);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRemark()).contains("Multiple failed attempts");
    }
    
    @Test
    @DisplayName("获取监控数据")
    void testGetMonitorData() {
        // Given
        List<AccessRecord> recentRecords = Arrays.asList(testRecord);
        when(accessRecordMapper.selectList(any())).thenReturn(recentRecords);
        
        // When
        Map<String, Object> data = accessControlService.getMonitorData(1L, 10);
        
        // Then
        assertThat(data).isNotNull();
        assertThat(data).containsKeys("accessPointId", "currentCount", "recentRecords", "entryCount", "exitCount");
        assertThat(data.get("accessPointId")).isEqualTo(1L);
        assertThat((Integer) data.get("currentCount")).isGreaterThanOrEqualTo(0);
    }
    
    @Test
    @DisplayName("设置权限")
    void testSetPermission() {
        // Given
        Long cardId = 1L;
        List<Long> accessPointIds = Arrays.asList(1L, 2L, 3L);
        LocalDateTime validFrom = LocalDateTime.now();
        LocalDateTime validTo = validFrom.plusDays(30);
        
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        
        // When
        accessControlService.setPermission(cardId, accessPointIds, validFrom, validTo);
        
        // Then
        verify(valueOperations, times(1)).set(
            eq("access:permission:1"),
            eq(accessPointIds),
            any()
        );
    }
    
    @Test
    @DisplayName("批量认证")
    void testBatchAuth() {
        // Given
        List<AccessAuthDTO> authList = new ArrayList<>();
        AccessAuthDTO auth1 = new AccessAuthDTO();
        auth1.setCardId(1L);
        auth1.setAccessPointIds(Arrays.asList(1L, 2L));
        auth1.setValidFrom(LocalDateTime.now());
        auth1.setValidTo(LocalDateTime.now().plusDays(30));
        authList.add(auth1);
        
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        
        // When
        int count = accessControlService.batchAuth(authList);
        
        // Then
        assertThat(count).isEqualTo(1);
        verify(valueOperations, times(1)).set(anyString(), any(), any());
    }
    
    @Test
    @DisplayName("添加到白名单")
    void testAddToWhitelist() {
        // Given
        when(redisTemplate.opsForSet()).thenReturn(setOperations);
        
        // When
        accessControlService.addToWhitelist("2025001", "VIP access");
        
        // Then
        verify(setOperations, times(1)).add("access:whitelist", "2025001");
    }
    
    @Test
    @DisplayName("从白名单移除")
    void testRemoveFromWhitelist() {
        // Given
        when(redisTemplate.opsForSet()).thenReturn(setOperations);
        
        // When
        accessControlService.removeFromWhitelist("2025001");
        
        // Then
        verify(setOperations, times(1)).remove("access:whitelist", "2025001");
    }
    
    @Test
    @DisplayName("设置时间控制")
    void testSetTimeControl() {
        // Given
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        
        // When
        accessControlService.setTimeControl(1L, "06:00", "22:00", "1,2,3,4,5");
        
        // Then
        verify(valueOperations, times(1)).set(
            eq("access:timecontrol:1"),
            argThat((Map<String, String> map) ->
                "06:00".equals(map.get("startTime")) &&
                "22:00".equals(map.get("endTime")) &&
                "1,2,3,4,5".equals(map.get("weekdays"))
            )
        );
    }
    
    @Test
    @DisplayName("获取日期范围统计")
    void testGetStatisticsDateRange() {
        // Given
        String startDate = "2025-01-01";
        String endDate = "2025-10-31";
        
        when(accessRecordMapper.selectList(any())).thenReturn(Arrays.asList(testRecord));
        
        // When
        AccessStatisticsVO statistics = accessControlService.getStatistics(startDate, endDate, 1L);
        
        // Then
        assertThat(statistics).isNotNull();
        assertThat(statistics.getTotalAccess()).isGreaterThanOrEqualTo(0);
    }
    
    @Test
    @DisplayName("获取警报列表")
    void testGetAlerts() {
        // Given
        AccessRecord alertRecord = new AccessRecord();
        alertRecord.setCardNo("2025001");
        alertRecord.setStatus(3); // Alert status
        alertRecord.setRemark("Suspicious activity");
        alertRecord.setAccessTime(LocalDateTime.now().minusHours(1));
        
        when(accessRecordMapper.selectList(any())).thenReturn(Arrays.asList(alertRecord));
        
        // When
        List<Map<String, Object>> alerts = accessControlService.getAlerts(24);
        
        // Then
        assertThat(alerts).isNotNull();
        assertThat(alerts).hasSize(1);
        assertThat(alerts.get(0)).containsKeys("cardNo", "time", "type", "message");
    }
    
    @Test
    @DisplayName("获取设备列表")
    void testGetDevices() {
        // Given
        List<AccessPoint> devices = new ArrayList<>();
        devices.add(testAccessPoint);
        
        when(accessPointMapper.selectList(any())).thenReturn(devices);
        
        // When
        List<Map<String, Object>> result = accessControlService.getDevices("active");
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).containsKeys("id", "name", "deviceNo", "status");
    }
    
    @Test
    @DisplayName("查询区域在场人员")
    void testQueryPresence() {
        // Given - Mock AccessPoint查询
        List<AccessPoint> accessPoints = new ArrayList<>();
        AccessPoint point = new AccessPoint();
        point.setId(1L);
        point.setLocation("Building A");
        point.setAreaId(1L);
        accessPoints.add(point);
        when(accessPointMapper.selectList(any())).thenReturn(accessPoints);
        
        // Mock AccessRecord查询 - 需要2次调用（入场和出场记录）
        List<AccessRecord> entryRecords = new ArrayList<>();
        AccessRecord entry = new AccessRecord();
        entry.setCardNo("2025001");
        entry.setDirection("ENTRY");
        entry.setAccessTime(LocalDateTime.now().minusHours(1));
        entry.setAccessPointId(1L);
        entryRecords.add(entry);
        
        List<AccessRecord> exitRecords = new ArrayList<>(); // 空的出场记录表示仍在场
        
        // Mock两次selectList调用：先返回入场记录，再返回出场记录
        when(accessRecordMapper.selectList(any()))
                .thenReturn(entryRecords)  // 第一次调用返回入场记录
                .thenReturn(exitRecords);  // 第二次调用返回出场记录
        
        when(cardMapper.selectOne(any())).thenReturn(testCard);
        
        // When
        List<Map<String, Object>> presence = accessControlService.queryPresence(1L, "Building A");
        
        // Then
        assertThat(presence).isNotNull();
        assertThat(presence).hasSize(1);
        assertThat(presence.get(0)).containsKeys("cardNo", "userId", "entryTime", "duration");
    }
}

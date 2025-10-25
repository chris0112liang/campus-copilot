package com.smartcampus.logistics.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.logistics.dto.ExpressCreateDTO;
import com.smartcampus.logistics.entity.ExpressPackage;
import com.smartcampus.logistics.enums.ExpressStatus;
import com.smartcampus.logistics.mapper.ExpressPackageMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * 快递管理服务单元测试
 * 
 * 改为纯单元测试，不依赖Spring Boot上下文
 *
 * @author BaSui
 * @date 2025-10-17
 * @updated 2025-10-20
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("快递管理服务测试")
class ExpressServiceImplTest {

    @Mock
    private ExpressPackageMapper expressMapper;

    @InjectMocks
    private ExpressServiceImpl expressService;

    private ExpressCreateDTO createDTO;
    private ExpressPackage mockExpress;

    @BeforeEach
    public void setUp() {
        // 纯单元测试，不需要调用super.setUp()或手动创建service
        createDTO = new ExpressCreateDTO();
        createDTO.setTrackingNo("SF1234567890");
        createDTO.setCourier("顺丰速运");
        createDTO.setRecipientId(2001L);
        createDTO.setRecipientName("张三");
        createDTO.setRecipientPhone("13800138000");

        mockExpress = new ExpressPackage();
        mockExpress.setId(1L);
        mockExpress.setTrackingNo("SF1234567890");
        mockExpress.setPickupCode("123456");
        mockExpress.setStatus(ExpressStatus.PENDING);
    }

    @Test
    @DisplayName("快递入库 - 成功")
    void testCreateExpress_Success() {
        // Given
        when(expressMapper.selectByTrackingNo("SF1234567890")).thenReturn(null);
        when(expressMapper.insert(any(ExpressPackage.class))).thenAnswer(invocation -> {
            ExpressPackage express = invocation.getArgument(0);
            express.setId(1001L); // 模拟数据库自动生成的ID
            return 1;
        });

        // When
        Long expressId = expressService.createExpress(createDTO);

        // Then
        assertThat(expressId).isNotNull();
        assertThat(expressId).isEqualTo(1001L);
        verify(expressMapper).selectByTrackingNo("SF1234567890");
        verify(expressMapper).insert(any(ExpressPackage.class));
    }

    @Test
    @DisplayName("快递入库 - 快递单号重复")
    void testCreateExpress_DuplicateTrackingNo() {
        // Given
        when(expressMapper.selectByTrackingNo("SF1234567890")).thenReturn(mockExpress);

        // When & Then
        assertThatThrownBy(() -> expressService.createExpress(createDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("快递单号已存在");
    }

    @Test
    @DisplayName("生成取件码 - 6位数字")
    void testGeneratePickupCode() {
        // When
        String pickupCode = expressService.generatePickupCode();

        // Then
        assertThat(pickupCode).hasSize(6);
        assertThat(pickupCode).matches("\\d{6}");
    }

    @Test
    @DisplayName("取件 - 成功")
    void testPickupExpress_Success() {
        // Given
        when(expressMapper.selectByPickupCode("123456")).thenReturn(mockExpress);
        when(expressMapper.updateById(any(ExpressPackage.class))).thenReturn(1);

        // When
        expressService.pickupExpress("123456");

        // Then
        verify(expressMapper).selectByPickupCode("123456");
        verify(expressMapper).updateById(any(ExpressPackage.class));
    }

    @Test
    @DisplayName("取件 - 取件码不存在")
    void testPickupExpress_InvalidCode() {
        // Given
        when(expressMapper.selectByPickupCode("999999")).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> expressService.pickupExpress("999999"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("取件码不存在");
    }

    @Test
    @DisplayName("取件 - 已取件")
    void testPickupExpress_AlreadyPickedUp() {
        // Given
        mockExpress.setStatus(ExpressStatus.PICKED_UP);
        when(expressMapper.selectByPickupCode("123456")).thenReturn(mockExpress);

        // When & Then
        assertThatThrownBy(() -> expressService.pickupExpress("123456"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("快递已取件");
    }

    @Test
    @DisplayName("查询逾期快递")
    void testGetOverduePackages() {
        // Given
        ExpressPackage overdue1 = new ExpressPackage();
        overdue1.setArrivalTime(LocalDateTime.now().minusDays(4));
        overdue1.setStatus(ExpressStatus.PENDING);

        when(expressMapper.selectOverduePackages()).thenReturn(Arrays.asList(overdue1));

        // When
        List<ExpressPackage> overdueList = expressService.getOverduePackages();

        // Then
        assertThat(overdueList).hasSize(1);
        verify(expressMapper).selectOverduePackages();
    }

    @Test
    @DisplayName("逾期提醒")
    void testSendOverdueReminder() {
        // Given
        ExpressPackage overdue = new ExpressPackage();
        overdue.setRecipientId(2001L);
        overdue.setRecipientPhone("13800138000");

        when(expressMapper.selectOverduePackages()).thenReturn(Arrays.asList(overdue));

        // When
        int count = expressService.sendOverdueReminders();

        // Then
        assertThat(count).isEqualTo(1);
        verify(expressMapper).selectOverduePackages();
    }

    @Test
    @DisplayName("快递统计 - 按收件人统计")
    void testExpressStatistics() {
        // Given
        when(expressMapper.countByRecipient(2001L)).thenReturn(10L);

        // When
        Long count = expressService.countByRecipient(2001L);

        // Then
        assertThat(count).isEqualTo(10L);
        verify(expressMapper).countByRecipient(2001L);
    }

}

package com.smartcampus.asset.service.impl;
import com.smartcampus.asset.BaseTest;

import com.smartcampus.asset.dto.MaintenanceCreateDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.entity.AssetMaintenance;
import com.smartcampus.asset.enums.AssetStatus;
import com.smartcampus.asset.enums.MaintenanceStatus;
import com.smartcampus.asset.mapper.AssetMaintenanceMapper;
import com.smartcampus.asset.mapper.AssetMapper;
import com.smartcampus.common.core.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 设备维修管理服务测试
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("设备维修管理服务测试")
class AssetMaintenanceServiceImplTest extends BaseTest {

    @Mock
    private AssetMaintenanceMapper maintenanceMapper;

    @Mock
    private AssetMapper assetMapper;

    @InjectMocks
    private AssetMaintenanceServiceImpl maintenanceService;

    private MaintenanceCreateDTO createDTO;
    private Asset mockAsset;
    private AssetMaintenance mockMaintenance;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        createDTO = new MaintenanceCreateDTO();
        createDTO.setAssetId(1L);
        createDTO.setFaultDescription("电脑无法开机");
        createDTO.setApplicantId(2001L);

        mockAsset = new Asset();
        mockAsset.setId(1L);
        mockAsset.setAssetName("台式电脑");
        mockAsset.setStatus(AssetStatus.IN_USE);

        mockMaintenance = new AssetMaintenance();
        mockMaintenance.setId(1L);
        mockMaintenance.setAssetId(1L);
        mockMaintenance.setStatus(MaintenanceStatus.PENDING);
    }

    @Test
    @DisplayName("创建维修申请 - 成功")
    void testCreateMaintenance_Success() {
        // Given
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(maintenanceMapper.insert(any(AssetMaintenance.class))).thenAnswer(invocation -> {
            AssetMaintenance maintenance = invocation.getArgument(0);
            maintenance.setId(1001L); // 模拟MyBatis-Plus自动回填ID
            return 1;
        });
        when(assetMapper.updateById(any(Asset.class))).thenReturn(1);

        // When
        Long maintenanceId = maintenanceService.createMaintenance(createDTO);

        // Then
        assertThat(maintenanceId).isNotNull();
        assertThat(maintenanceId).isEqualTo(1001L);
        verify(assetMapper).selectById(1L);
        verify(maintenanceMapper).insert(any(AssetMaintenance.class));
        verify(assetMapper).updateById(any(Asset.class));
    }

    @Test
    @DisplayName("创建维修申请 - 资产不存在")
    void testCreateMaintenance_AssetNotFound() {
        // Given
        when(assetMapper.selectById(999L)).thenReturn(null);
        createDTO.setAssetId(999L);

        // When & Then
        assertThatThrownBy(() -> maintenanceService.createMaintenance(createDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("资产不存在");
    }

    @Test
    @DisplayName("派单 - 成功")
    void testAssignMaintenance_Success() {
        // Given
        when(maintenanceMapper.selectById(1L)).thenReturn(mockMaintenance);
        when(maintenanceMapper.updateById(any(AssetMaintenance.class))).thenReturn(1);

        // When
        maintenanceService.assignMaintenance(1L, 3001L);

        // Then
        verify(maintenanceMapper).selectById(1L);
        verify(maintenanceMapper).updateById(any(AssetMaintenance.class));
    }

    @Test
    @DisplayName("派单 - 维修记录不存在")
    void testAssignMaintenance_NotFound() {
        // Given
        when(maintenanceMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> maintenanceService.assignMaintenance(999L, 3001L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("维修记录不存在");
    }

    @Test
    @DisplayName("派单 - 状态不允许派单")
    void testAssignMaintenance_InvalidStatus() {
        // Given
        mockMaintenance.setStatus(MaintenanceStatus.COMPLETED);
        when(maintenanceMapper.selectById(1L)).thenReturn(mockMaintenance);

        // When & Then
        assertThatThrownBy(() -> maintenanceService.assignMaintenance(1L, 3001L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("当前状态不允许派单");
    }

    @Test
    @DisplayName("完成维修 - 成功")
    void testCompleteMaintenance_Success() {
        // Given
        mockMaintenance.setStatus(MaintenanceStatus.IN_PROGRESS);
        when(maintenanceMapper.selectById(1L)).thenReturn(mockMaintenance);
        when(maintenanceMapper.updateById(any(AssetMaintenance.class))).thenReturn(1);

        // When
        maintenanceService.completeMaintenance(1L, new BigDecimal("500.00"), "更换主板");

        // Then
        verify(maintenanceMapper).selectById(1L);
        verify(maintenanceMapper).updateById(any(AssetMaintenance.class));
    }

    @Test
    @DisplayName("验收维修 - 成功")
    void testAcceptMaintenance_Success() {
        // Given
        mockMaintenance.setStatus(MaintenanceStatus.COMPLETED);
        when(maintenanceMapper.selectById(1L)).thenReturn(mockMaintenance);
        when(maintenanceMapper.updateById(any(AssetMaintenance.class))).thenReturn(1);
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(assetMapper.updateById(any(Asset.class))).thenReturn(1);

        // When
        maintenanceService.acceptMaintenance(1L);

        // Then
        verify(maintenanceMapper).selectById(1L);
        verify(maintenanceMapper).updateById(any(AssetMaintenance.class));
        verify(assetMapper).updateById(any(Asset.class));
    }

    @Test
    @DisplayName("查询维修记录 - 按资产ID")
    void testGetMaintenanceRecords() {
        // Given
        AssetMaintenance record1 = new AssetMaintenance();
        record1.setAssetId(1L);
        
        AssetMaintenance record2 = new AssetMaintenance();
        record2.setAssetId(1L);

        when(maintenanceMapper.selectByAssetId(1L)).thenReturn(Arrays.asList(record1, record2));

        // When
        List<AssetMaintenance> records = maintenanceService.getMaintenanceRecords(1L);

        // Then
        assertThat(records).hasSize(2);
        verify(maintenanceMapper).selectByAssetId(1L);
    }

    @Test
    @DisplayName("维修统计 - 按状态统计")
    void testMaintenanceStatistics() {
        // Given
        when(maintenanceMapper.countByStatus(MaintenanceStatus.PENDING)).thenReturn(3L);
        when(maintenanceMapper.countByStatus(MaintenanceStatus.IN_PROGRESS)).thenReturn(5L);

        // When
        Long pendingCount = maintenanceService.countByStatus(MaintenanceStatus.PENDING);
        Long inProgressCount = maintenanceService.countByStatus(MaintenanceStatus.IN_PROGRESS);

        // Then
        assertThat(pendingCount).isEqualTo(3L);
        assertThat(inProgressCount).isEqualTo(5L);
    }

    @Test
    @DisplayName("维修费用统计 - 按月统计")
    void testMaintenanceCostStatistics() {
        // Given
        AssetMaintenance m1 = new AssetMaintenance();
        m1.setCost(new BigDecimal("500.00"));
        
        AssetMaintenance m2 = new AssetMaintenance();
        m2.setCost(new BigDecimal("800.00"));

        when(maintenanceMapper.selectByMonth(2025, 1)).thenReturn(Arrays.asList(m1, m2));

        // When
        BigDecimal totalCost = maintenanceService.getMonthlyCost(2025, 1);

        // Then
        assertThat(totalCost).isEqualByComparingTo(new BigDecimal("1300.00"));
        verify(maintenanceMapper).selectByMonth(2025, 1);
    }
}

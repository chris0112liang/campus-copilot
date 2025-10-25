package com.smartcampus.asset.service.impl;
import com.smartcampus.asset.BaseTest;

import com.smartcampus.asset.dto.DepreciationConfigDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.entity.AssetDepreciation;
import com.smartcampus.asset.enums.DepreciationMethod;
import com.smartcampus.asset.mapper.AssetDepreciationMapper;
import com.smartcampus.asset.mapper.AssetMapper;
import com.smartcampus.asset.vo.DepreciationConfigVO;
import com.smartcampus.common.core.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 资产折旧管理服务测试
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("资产折旧管理服务测试")
class AssetDepreciationServiceImplTest extends BaseTest {

    @Mock
    private AssetDepreciationMapper depreciationMapper;

    @Mock
    private AssetMapper assetMapper;

    @InjectMocks
    private AssetDepreciationServiceImpl depreciationService;

    private Asset mockAsset;
    private DepreciationConfigDTO configDTO;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备测试数据
        mockAsset = new Asset();
        mockAsset.setId(1L);
        mockAsset.setAssetName("服务器");
        mockAsset.setTotalPrice(new BigDecimal("50000.00"));
        mockAsset.setResidualValue(new BigDecimal("5000.00"));
        mockAsset.setServiceLife(5);

        configDTO = new DepreciationConfigDTO();
        configDTO.setAssetId(1L);
        configDTO.setDepreciationMethod(DepreciationMethod.STRAIGHT_LINE);
    }

    @Test
    @DisplayName("配置折旧方法 - 成功")
    void testConfigDepreciation_Success() {
        // Given
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(assetMapper.updateById(any(Asset.class))).thenReturn(1);

        // When
        depreciationService.configDepreciation(configDTO);

        // Then
        verify(assetMapper).selectById(1L);
        verify(assetMapper).updateById(any(Asset.class));
    }

    @Test
    @DisplayName("配置折旧方法 - 资产不存在")
    void testConfigDepreciation_AssetNotFound() {
        // Given
        when(assetMapper.selectById(999L)).thenReturn(null);
        configDTO.setAssetId(999L);

        // When & Then
        assertThatThrownBy(() -> depreciationService.configDepreciation(configDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("资产不存在");
    }

    @Test
    @DisplayName("计算折旧 - 平均年限法")
    void testCalculateDepreciation_StraightLine() {
        // Given
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(depreciationMapper.selectByAssetId(1L)).thenReturn(Arrays.asList()); // 无历史记录
        when(depreciationMapper.insert(any(AssetDepreciation.class))).thenReturn(1);
        when(assetMapper.updateById(any(Asset.class))).thenReturn(1);

        // When
        BigDecimal depreciation = depreciationService.calculateDepreciation(1L, LocalDate.now());

        // Then
        // 年折旧额 = (50000 - 5000) / 5 = 9000
        // 月折旧额 = 9000 / 12 = 750
        assertThat(depreciation).isEqualByComparingTo(new BigDecimal("750.00"));
        verify(assetMapper).selectById(1L);
        verify(depreciationMapper).selectByAssetId(1L);
        verify(depreciationMapper).insert(any(AssetDepreciation.class));
        verify(assetMapper).updateById(any(Asset.class));
    }

    @Test
    @DisplayName("计算折旧 - 资产未配置使用年限")
    void testCalculateDepreciation_NoServiceLife() {
        // Given
        mockAsset.setServiceLife(null);
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);

        // When & Then
        assertThatThrownBy(() -> depreciationService.calculateDepreciation(1L, LocalDate.now()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("资产未配置使用年限");
    }

    @Test
    @DisplayName("查询资产折旧记录")
    void testGetDepreciationRecords() {
        // Given
        AssetDepreciation record1 = new AssetDepreciation();
        record1.setAssetId(1L);
        record1.setDepreciationAmount(new BigDecimal("750.00"));
        
        AssetDepreciation record2 = new AssetDepreciation();
        record2.setAssetId(1L);
        record2.setDepreciationAmount(new BigDecimal("750.00"));

        when(depreciationMapper.selectByAssetId(1L)).thenReturn(Arrays.asList(record1, record2));

        // When
        List<AssetDepreciation> records = depreciationService.getDepreciationRecords(1L);

        // Then
        assertThat(records).hasSize(2);
        assertThat(records.get(0).getDepreciationAmount()).isEqualByComparingTo(new BigDecimal("750.00"));
        verify(depreciationMapper).selectByAssetId(1L);
    }

    @Test
    @DisplayName("月度计提折旧 - 成功")
    void testMonthlyDepreciation_Success() {
        // Given
        when(assetMapper.selectNeedDepreciationAssets()).thenReturn(Arrays.asList(mockAsset));
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(depreciationMapper.selectByAssetId(1L)).thenReturn(Arrays.asList()); // 无历史记录
        when(depreciationMapper.insert(any(AssetDepreciation.class))).thenReturn(1);
        when(assetMapper.updateById(any(Asset.class))).thenReturn(1);

        // When
        int count = depreciationService.monthlyDepreciation(LocalDate.now());

        // Then
        assertThat(count).isEqualTo(1);
        verify(assetMapper).selectNeedDepreciationAssets();
        verify(depreciationMapper).insert(any(AssetDepreciation.class));
    }

    @Test
    @DisplayName("年度计提折旧 - 成功")
    void testYearlyDepreciation_Success() {
        // Given
        when(assetMapper.selectNeedDepreciationAssets()).thenReturn(Arrays.asList(mockAsset));
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(depreciationMapper.selectByAssetId(1L)).thenReturn(Arrays.asList()); // 无历史记录
        when(depreciationMapper.insert(any(AssetDepreciation.class))).thenReturn(1);
        when(assetMapper.updateById(any(Asset.class))).thenReturn(1);

        // When
        int count = depreciationService.yearlyDepreciation(2025);

        // Then
        assertThat(count).isEqualTo(12); // 一年12个月
        verify(assetMapper, times(12)).selectNeedDepreciationAssets();
        verify(depreciationMapper, times(12)).insert(any(AssetDepreciation.class));
    }

    @Test
    @DisplayName("折旧统计 - 按年度统计")
    void testDepreciationStatistics_ByYear() {
        // Given
        AssetDepreciation record1 = new AssetDepreciation();
        record1.setDepreciationAmount(new BigDecimal("9000.00"));
        
        AssetDepreciation record2 = new AssetDepreciation();
        record2.setDepreciationAmount(new BigDecimal("9000.00"));

        when(depreciationMapper.selectByYear(2025)).thenReturn(Arrays.asList(record1, record2));

        // When
        BigDecimal total = depreciationService.getYearlyDepreciationAmount(2025);

        // Then
        assertThat(total).isEqualByComparingTo(new BigDecimal("18000.00"));
        verify(depreciationMapper).selectByYear(2025);
    }

    @Test
    @DisplayName("更新资产净值")
    void testUpdateAssetNetValue() {
        // Given
        mockAsset.setNetValue(new BigDecimal("50000.00"));
        
        AssetDepreciation depreciation = new AssetDepreciation();
        depreciation.setDepreciationAmount(new BigDecimal("750.00"));
        depreciation.setAccumulatedDepreciation(new BigDecimal("750.00"));

        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(assetMapper.updateById(any(Asset.class))).thenReturn(1);

        // When
        depreciationService.updateAssetNetValue(1L, depreciation);

        // Then
        verify(assetMapper).selectById(1L);
        verify(assetMapper).updateById(any(Asset.class));
    }

    @Test
    @DisplayName("查询折旧配置 - 成功")
    void testGetDepreciationConfig_Success() {
        // Given
        mockAsset.setNetValue(new BigDecimal("45000.00"));
        
        AssetDepreciation record1 = new AssetDepreciation();
        record1.setDepreciationAmount(new BigDecimal("750.00"));
        record1.setAccumulatedDepreciation(new BigDecimal("5000.00"));
        
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(depreciationMapper.selectByAssetId(1L)).thenReturn(Arrays.asList(record1));

        // When
        DepreciationConfigVO config = depreciationService.getDepreciationConfig(1L);

        // Then
        assertThat(config).isNotNull();
        assertThat(config.getAssetId()).isEqualTo(1L);
        assertThat(config.getAssetName()).isEqualTo("服务器");
        assertThat(config.getTotalPrice()).isEqualByComparingTo(new BigDecimal("50000.00"));
        assertThat(config.getResidualValue()).isEqualByComparingTo(new BigDecimal("5000.00"));
        assertThat(config.getServiceLife()).isEqualTo(5);
        assertThat(config.getNetValue()).isEqualByComparingTo(new BigDecimal("45000.00"));
        assertThat(config.getAccumulatedDepreciation()).isEqualByComparingTo(new BigDecimal("5000.00"));
        assertThat(config.getDepreciationMethod()).isEqualTo(DepreciationMethod.STRAIGHT_LINE);
        
        verify(assetMapper).selectById(1L);
        verify(depreciationMapper).selectByAssetId(1L);
    }

    @Test
    @DisplayName("查询折旧配置 - 资产不存在")
    void testGetDepreciationConfig_AssetNotFound() {
        // Given
        when(assetMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> depreciationService.getDepreciationConfig(999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("资产不存在");
    }
}

package com.smartcampus.asset.controller;
import com.smartcampus.asset.BaseTest;

import com.smartcampus.asset.enums.DepreciationMethod;
import com.smartcampus.asset.service.AssetDepreciationService;
import com.smartcampus.asset.vo.DepreciationConfigVO;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.ApiResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * 资产折旧管理Controller测试
 *
 * @author BaSui
 * @date 2025-10-19
 */
@DisplayName("资产折旧管理Controller测试")
class AssetDepreciationControllerTest extends BaseTest {

    @Mock
    private AssetDepreciationService depreciationService;

    @InjectMocks
    private AssetDepreciationController controller;

    private DepreciationConfigVO mockConfigVO;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备测试数据
        mockConfigVO = new DepreciationConfigVO();
        mockConfigVO.setAssetId(1L);
        mockConfigVO.setAssetName("服务器");
        mockConfigVO.setDepreciationMethod(DepreciationMethod.STRAIGHT_LINE);
        mockConfigVO.setTotalPrice(new BigDecimal("50000.00"));
        mockConfigVO.setResidualValue(new BigDecimal("5000.00"));
        mockConfigVO.setServiceLife(5);
        mockConfigVO.setNetValue(new BigDecimal("50000.00"));
        mockConfigVO.setAccumulatedDepreciation(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("查询折旧配置 - 成功")
    void testGetDepreciationConfig_Success() {
        // Given
        when(depreciationService.getDepreciationConfig(1L)).thenReturn(mockConfigVO);

        // When
        ApiResult<DepreciationConfigVO> result = controller.getDepreciationConfig(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isNotNull();
        assertThat(result.getData().getAssetId()).isEqualTo(1L);
        assertThat(result.getData().getAssetName()).isEqualTo("服务器");
        assertThat(result.getData().getDepreciationMethod()).isEqualTo(DepreciationMethod.STRAIGHT_LINE);
        assertThat(result.getData().getTotalPrice()).isEqualByComparingTo("50000.00");
        
        verify(depreciationService, times(1)).getDepreciationConfig(1L);
    }

    @Test
    @DisplayName("查询折旧配置 - 资产不存在")
    void testGetDepreciationConfig_AssetNotFound() {
        // Given
        when(depreciationService.getDepreciationConfig(999L))
                .thenThrow(new BusinessException("资产不存在"));

        // When & Then
        assertThatThrownBy(() -> controller.getDepreciationConfig(999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("资产不存在");

        verify(depreciationService, times(1)).getDepreciationConfig(999L);
    }

    @Test
    @DisplayName("查询折旧配置 - 已有折旧记录")
    void testGetDepreciationConfig_WithHistory() {
        // Given
        mockConfigVO.setNetValue(new BigDecimal("41250.00"));
        mockConfigVO.setAccumulatedDepreciation(new BigDecimal("8750.00"));
        when(depreciationService.getDepreciationConfig(1L)).thenReturn(mockConfigVO);

        // When
        ApiResult<DepreciationConfigVO> result = controller.getDepreciationConfig(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isNotNull();
        assertThat(result.getData().getNetValue()).isEqualByComparingTo("41250.00");
        assertThat(result.getData().getAccumulatedDepreciation()).isEqualByComparingTo("8750.00");
        
        verify(depreciationService, times(1)).getDepreciationConfig(1L);
    }
}

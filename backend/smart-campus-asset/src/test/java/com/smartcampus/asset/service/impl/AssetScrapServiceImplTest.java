package com.smartcampus.asset.service.impl;
import com.smartcampus.asset.BaseTest;

import com.smartcampus.asset.dto.ScrapCreateDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.entity.AssetScrap;
import com.smartcampus.asset.enums.AssetStatus;
import com.smartcampus.asset.enums.ScrapStatus;
import com.smartcampus.asset.mapper.AssetMapper;
import com.smartcampus.asset.mapper.AssetScrapMapper;
import com.smartcampus.common.core.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;


import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 资产报废管理服务测试
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("资产报废管理服务测试")
class AssetScrapServiceImplTest extends BaseTest {

    @Mock
    private AssetScrapMapper scrapMapper;

    @Mock
    private AssetMapper assetMapper;

    @InjectMocks
    private AssetScrapServiceImpl scrapService;

    private ScrapCreateDTO createDTO;
    private Asset mockAsset;
    private AssetScrap mockScrap;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        createDTO = new ScrapCreateDTO();
        createDTO.setAssetId(1L);
        createDTO.setScrapReason("设备老化，无法正常使用");
        createDTO.setApplicantId(2001L);

        mockAsset = new Asset();
        mockAsset.setId(1L);
        mockAsset.setAssetName("旧电脑");
        mockAsset.setStatus(AssetStatus.IDLE);

        mockScrap = new AssetScrap();
        mockScrap.setId(1L);
        mockScrap.setAssetId(1L);
        mockScrap.setStatus(ScrapStatus.PENDING);
    }

    @Test
    @DisplayName("创建报废申请 - 成功")
    void testCreateScrap_Success() {
        // Given
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(scrapMapper.insert(any(AssetScrap.class))).thenAnswer(invocation -> {
            AssetScrap scrap = invocation.getArgument(0);
            scrap.setId(1001L); // 模拟MyBatis-Plus自动回填ID
            return 1;
        });

        // When
        Long scrapId = scrapService.createScrap(createDTO);

        // Then
        assertThat(scrapId).isNotNull();
        assertThat(scrapId).isEqualTo(1001L);
        verify(assetMapper).selectById(1L);
        verify(scrapMapper).insert(any(AssetScrap.class));
    }

    @Test
    @DisplayName("创建报废申请 - 资产不存在")
    void testCreateScrap_AssetNotFound() {
        // Given
        when(assetMapper.selectById(999L)).thenReturn(null);
        createDTO.setAssetId(999L);

        // When & Then
        assertThatThrownBy(() -> scrapService.createScrap(createDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("资产不存在");
    }

    @Test
    @DisplayName("创建报废申请 - 资产在用状态不允许报废")
    void testCreateScrap_AssetInUse() {
        // Given
        mockAsset.setStatus(AssetStatus.IN_USE);
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);

        // When & Then
        assertThatThrownBy(() -> scrapService.createScrap(createDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("在用状态的资产不允许报废");
    }

    @Test
    @DisplayName("审批报废申请 - 通过")
    void testApproveScrap_Success() {
        // Given
        when(scrapMapper.selectById(1L)).thenReturn(mockScrap);
        when(scrapMapper.updateById(any(AssetScrap.class))).thenReturn(1);
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(assetMapper.updateById(any(Asset.class))).thenReturn(1);

        // When
        scrapService.approveScrap(1L, "同意报废");

        // Then
        verify(scrapMapper).selectById(1L);
        verify(scrapMapper).updateById(any(AssetScrap.class));
        verify(assetMapper).updateById(any(Asset.class));
    }

    @Test
    @DisplayName("审批报废申请 - 报废申请不存在")
    void testApproveScrap_NotFound() {
        // Given
        when(scrapMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> scrapService.approveScrap(999L, "同意"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("报废申请不存在");
    }

    @Test
    @DisplayName("驳回报废申请 - 成功")
    void testRejectScrap_Success() {
        // Given
        when(scrapMapper.selectById(1L)).thenReturn(mockScrap);
        when(scrapMapper.updateById(any(AssetScrap.class))).thenReturn(1);

        // When
        scrapService.rejectScrap(1L, "不符合报废条件");

        // Then
        verify(scrapMapper).selectById(1L);
        verify(scrapMapper).updateById(any(AssetScrap.class));
    }

    @Test
    @DisplayName("资产处置登记 - 成功")
    void testDisposeScrap_Success() {
        // Given
        mockScrap.setStatus(ScrapStatus.APPROVED);
        when(scrapMapper.selectById(1L)).thenReturn(mockScrap);
        when(scrapMapper.updateById(any(AssetScrap.class))).thenReturn(1);

        // When
        scrapService.disposeScrap(1L, "拍卖", new BigDecimal("1000.00"));

        // Then
        verify(scrapMapper).selectById(1L);
        verify(scrapMapper).updateById(any(AssetScrap.class));
    }

    @Test
    @DisplayName("资产处置登记 - 未审批通过不允许处置")
    void testDisposeScrap_NotApproved() {
        // Given
        when(scrapMapper.selectById(1L)).thenReturn(mockScrap);

        // When & Then
        assertThatThrownBy(() -> scrapService.disposeScrap(1L, "拍卖", new BigDecimal("1000.00")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("未审批通过，不允许处置");
    }

    @Test
    @DisplayName("查询报废记录 - 按资产ID")
    void testGetScrapRecord() {
        // Given
        when(scrapMapper.selectByAssetId(1L)).thenReturn(mockScrap);

        // When
        AssetScrap result = scrapService.getScrapRecord(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getAssetId()).isEqualTo(1L);
        verify(scrapMapper).selectByAssetId(1L);
    }

    @Test
    @DisplayName("报废统计 - 按状态统计")
    void testScrapStatistics() {
        // Given
        when(scrapMapper.countByStatus(ScrapStatus.PENDING)).thenReturn(2L);
        when(scrapMapper.countByStatus(ScrapStatus.APPROVED)).thenReturn(5L);

        // When
        Long pendingCount = scrapService.countByStatus(ScrapStatus.PENDING);
        Long approvedCount = scrapService.countByStatus(ScrapStatus.APPROVED);

        // Then
        assertThat(pendingCount).isEqualTo(2L);
        assertThat(approvedCount).isEqualTo(5L);
    }
}

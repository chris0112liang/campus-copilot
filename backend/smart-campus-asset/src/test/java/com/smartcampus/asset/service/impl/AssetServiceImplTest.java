package com.smartcampus.asset.service.impl;
import com.smartcampus.asset.BaseTest;

import com.smartcampus.asset.dto.AssetCreateDTO;
import com.smartcampus.asset.dto.AssetQueryDTO;
import com.smartcampus.asset.dto.AssetUpdateDTO;
import com.smartcampus.asset.entity.Asset;
import com.smartcampus.asset.enums.AssetCategory;
import com.smartcampus.asset.enums.AssetStatus;
import com.smartcampus.asset.mapper.AssetMapper;

import com.smartcampus.common.core.exception.BusinessException;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
 * 资产台账管理服务测试
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("资产台账管理服务测试")
class AssetServiceImplTest extends BaseTest {

    @Mock
    private AssetMapper assetMapper;

    @InjectMocks
    private AssetServiceImpl assetService;

    private AssetCreateDTO createDTO;
    private Asset mockAsset;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备测试数据
        createDTO = new AssetCreateDTO();
        createDTO.setAssetName("ThinkPad X1 Carbon");
        createDTO.setAssetCode("IT-2025-001");
        createDTO.setCategory(AssetCategory.FIXED_ASSET);
        createDTO.setSpecification("i7-1185G7/16GB/512GB");
        createDTO.setUnit("台");
        createDTO.setQuantity(10);
        createDTO.setUnitPrice(new BigDecimal("8999.00"));
        createDTO.setTotalPrice(new BigDecimal("89990.00"));
        createDTO.setPurchaseDate(LocalDate.now());
        createDTO.setSupplier("联想集团");
        createDTO.setDepartmentId(1001L);
        createDTO.setLocation("信息中心机房");
        createDTO.setServiceLife(5);

        mockAsset = new Asset();
        mockAsset.setId(1L);
        mockAsset.setAssetName("ThinkPad X1 Carbon");
        mockAsset.setAssetCode("IT-2025-001");
        mockAsset.setCategory(AssetCategory.FIXED_ASSET);
        mockAsset.setStatus(AssetStatus.IDLE);
        mockAsset.setQuantity(10);
    }

    @Test
    @DisplayName("新增资产 - 成功")
    void testCreateAsset_Success() {
        // Given
        when(assetMapper.selectByAssetCode(createDTO.getAssetCode())).thenReturn(null);
        when(assetMapper.insert(any(Asset.class))).thenAnswer(invocation -> {
            Asset asset = invocation.getArgument(0);
            asset.setId(1001L); // 模拟MyBatis-Plus自动回填ID
            return 1;
        });

        // When
        Long assetId = assetService.createAsset(createDTO);

        // Then
        assertThat(assetId).isNotNull();
        assertThat(assetId).isEqualTo(1001L);
        verify(assetMapper).selectByAssetCode(createDTO.getAssetCode());
        verify(assetMapper).insert(any(Asset.class));
    }

    @Test
    @DisplayName("新增资产 - 资产编码重复")
    void testCreateAsset_DuplicateCode() {
        // Given
        when(assetMapper.selectByAssetCode(createDTO.getAssetCode())).thenReturn(mockAsset);

        // When & Then
        assertThatThrownBy(() -> assetService.createAsset(createDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("资产编码已存在");

        verify(assetMapper).selectByAssetCode(createDTO.getAssetCode());
        verify(assetMapper, never()).insert(any(Asset.class));
    }

    @Test
    @DisplayName("更新资产 - 成功")
    void testUpdateAsset_Success() {
        // Given
        AssetUpdateDTO updateDTO = new AssetUpdateDTO();
        updateDTO.setAssetName("ThinkPad X1 Carbon Gen 9");
        updateDTO.setSpecification("i7-1185G7/32GB/1TB");
        updateDTO.setLocation("信息中心301");

        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(assetMapper.updateById(any(Asset.class))).thenReturn(1);

        // When
        assetService.updateAsset(1L, updateDTO);

        // Then
        verify(assetMapper).selectById(1L);
        verify(assetMapper).updateById(any(Asset.class));
    }

    @Test
    @DisplayName("更新资产 - 资产不存在")
    void testUpdateAsset_NotFound() {
        // Given
        AssetUpdateDTO updateDTO = new AssetUpdateDTO();
        when(assetMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> assetService.updateAsset(999L, updateDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("资产不存在");

        verify(assetMapper).selectById(999L);
        verify(assetMapper, never()).updateById(any(Asset.class));
    }

    @Test
    @DisplayName("删除资产 - 成功")
    void testDeleteAsset_Success() {
        // Given
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);
        when(assetMapper.deleteById(1L)).thenReturn(1);

        // When
        assetService.deleteAsset(1L);

        // Then
        verify(assetMapper).selectById(1L);
        verify(assetMapper).deleteById(1L);
    }

    @Test
    @DisplayName("删除资产 - 在用状态不允许删除")
    void testDeleteAsset_InUse() {
        // Given
        mockAsset.setStatus(AssetStatus.IN_USE);
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);

        // When & Then
        assertThatThrownBy(() -> assetService.deleteAsset(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("在用状态的资产不允许删除");

        verify(assetMapper).selectById(1L);
        verify(assetMapper, never()).deleteById(1L);
    }

    @Test
    @DisplayName("查询资产详情 - 成功")
    void testGetAssetById_Success() {
        // Given
        when(assetMapper.selectById(1L)).thenReturn(mockAsset);

        // When
        Asset result = assetService.getAssetById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getAssetName()).isEqualTo("ThinkPad X1 Carbon");
        verify(assetMapper).selectById(1L);
    }

    @Test
    @DisplayName("查询资产详情 - 资产不存在")
    void testGetAssetById_NotFound() {
        // Given
        when(assetMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> assetService.getAssetById(999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("资产不存在");

        verify(assetMapper).selectById(999L);
    }

    @Test
    @DisplayName("分页查询资产列表")
    void testQueryAssets() {
        // Given
        AssetQueryDTO queryDTO = new AssetQueryDTO();
        queryDTO.setCategory(AssetCategory.FIXED_ASSET);
        queryDTO.setStatus(AssetStatus.IDLE);

        Page<Asset> page = new Page<>(1, 10);
        List<Asset> assets = Arrays.asList(mockAsset);
        page.setRecords(assets);
        page.setTotal(1);

        when(assetMapper.selectByPage(any(), any())).thenReturn(page);

        // When
        IPage<Asset> result = assetService.queryAssets(page, queryDTO);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
        verify(assetMapper).selectByPage(any(), any());
    }

    @Test
    @DisplayName("按分类统计资产")
    void testStatisticsByCategory() {
        // Given
        when(assetMapper.countByCategory(AssetCategory.FIXED_ASSET)).thenReturn(100L);
        when(assetMapper.countByCategory(AssetCategory.LOW_VALUE_CONSUMABLE)).thenReturn(500L);

        // When
        Long fixedAssetCount = assetService.countByCategory(AssetCategory.FIXED_ASSET);
        Long consumableCount = assetService.countByCategory(AssetCategory.LOW_VALUE_CONSUMABLE);

        // Then
        assertThat(fixedAssetCount).isEqualTo(100L);
        assertThat(consumableCount).isEqualTo(500L);
        verify(assetMapper, times(2)).countByCategory(any());
    }

    @Test
    @DisplayName("资产导出 - 按条件导出")
    void testExportAssets() {
        // Given
        AssetQueryDTO queryDTO = new AssetQueryDTO();
        queryDTO.setCategory(AssetCategory.FIXED_ASSET);

        List<Asset> assets = Arrays.asList(mockAsset);
        when(assetMapper.selectByQuery(queryDTO)).thenReturn(assets);

        // When
        List<Asset> result = assetService.exportAssets(queryDTO);

        // Then
        assertThat(result).hasSize(1);
        verify(assetMapper).selectByQuery(queryDTO);
    }
}

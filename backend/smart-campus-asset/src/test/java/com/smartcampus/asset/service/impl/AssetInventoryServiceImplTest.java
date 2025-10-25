package com.smartcampus.asset.service.impl;
import com.smartcampus.asset.BaseTest;

import com.smartcampus.asset.dto.InventoryCreateDTO;
import com.smartcampus.asset.dto.InventoryDetailDTO;
import com.smartcampus.asset.entity.AssetInventory;
import com.smartcampus.asset.entity.AssetInventoryDetail;
import com.smartcampus.asset.enums.InventoryStatus;
import com.smartcampus.asset.mapper.AssetInventoryDetailMapper;
import com.smartcampus.asset.mapper.AssetInventoryMapper;
import com.smartcampus.asset.mapper.AssetMapper;
import com.smartcampus.common.core.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 资产盘点管理服务测试
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("资产盘点管理服务测试")
class AssetInventoryServiceImplTest extends BaseTest {

    @Mock
    private AssetInventoryMapper inventoryMapper;

    @Mock
    private AssetInventoryDetailMapper detailMapper;

    @Mock
    private AssetMapper assetMapper;

    @InjectMocks
    private AssetInventoryServiceImpl inventoryService;

    private InventoryCreateDTO createDTO;
    private AssetInventory mockInventory;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        createDTO = new InventoryCreateDTO();
        createDTO.setInventoryName("2025年度资产盘点");
        createDTO.setInventoryDate(LocalDate.now());
        createDTO.setDepartmentId(1001L);

        mockInventory = new AssetInventory();
        mockInventory.setId(1L);
        mockInventory.setInventoryNo("INV-2025-001");
        mockInventory.setInventoryName("2025年度资产盘点");
        mockInventory.setStatus(InventoryStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("创建盘点任务 - 成功")
    void testCreateInventory_Success() {
        // Given
        when(inventoryMapper.insert(any(AssetInventory.class))).thenAnswer(invocation -> {
            AssetInventory inventory = invocation.getArgument(0);
            inventory.setId(1001L); // 模拟MyBatis-Plus自动回填ID
            return 1;
        });

        // When
        Long inventoryId = inventoryService.createInventory(createDTO);

        // Then
        assertThat(inventoryId).isNotNull();
        assertThat(inventoryId).isEqualTo(1001L);
        verify(inventoryMapper).insert(any(AssetInventory.class));
    }

    @Test
    @DisplayName("添加盘点明细 - 成功")
    void testAddInventoryDetail_Success() {
        // Given
        InventoryDetailDTO detailDTO = new InventoryDetailDTO();
        detailDTO.setAssetId(100L);
        detailDTO.setExpectedQuantity(10);
        detailDTO.setActualQuantity(9);

        when(inventoryMapper.selectById(1L)).thenReturn(mockInventory);
        when(detailMapper.insert(any(AssetInventoryDetail.class))).thenReturn(1);

        // When
        inventoryService.addInventoryDetail(1L, detailDTO);

        // Then
        verify(inventoryMapper).selectById(1L);
        verify(detailMapper).insert(any(AssetInventoryDetail.class));
    }

    @Test
    @DisplayName("添加盘点明细 - 盘点任务不存在")
    void testAddInventoryDetail_InventoryNotFound() {
        // Given
        InventoryDetailDTO detailDTO = new InventoryDetailDTO();
        when(inventoryMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> inventoryService.addInventoryDetail(999L, detailDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("盘点任务不存在");
    }

    @Test
    @DisplayName("添加盘点明细 - 盘点已完成")
    void testAddInventoryDetail_AlreadyCompleted() {
        // Given
        mockInventory.setStatus(InventoryStatus.COMPLETED);
        InventoryDetailDTO detailDTO = new InventoryDetailDTO();

        when(inventoryMapper.selectById(1L)).thenReturn(mockInventory);

        // When & Then
        assertThatThrownBy(() -> inventoryService.addInventoryDetail(1L, detailDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("盘点已完成，不允许修改");
    }

    @Test
    @DisplayName("处理盘盈盘亏 - 成功")
    void testHandleDifference_Success() {
        // Given
        AssetInventoryDetail detail = new AssetInventoryDetail();
        detail.setAssetId(100L);
        detail.setExpectedQuantity(10);
        detail.setActualQuantity(9);
        detail.setDifference(-1);

        when(inventoryMapper.selectById(1L)).thenReturn(mockInventory);
        when(detailMapper.selectByInventoryId(1L)).thenReturn(Arrays.asList(detail));
        when(assetMapper.selectById(100L)).thenReturn(new com.smartcampus.asset.entity.Asset());

        // When
        inventoryService.handleDifference(1L);

        // Then
        verify(inventoryMapper).selectById(1L);
        verify(detailMapper).selectByInventoryId(1L);
        verify(assetMapper).selectById(100L);
    }

    @Test
    @DisplayName("完成盘点 - 成功")
    void testCompleteInventory_Success() {
        // Given
        when(inventoryMapper.selectById(1L)).thenReturn(mockInventory);
        when(inventoryMapper.updateById(any(AssetInventory.class))).thenReturn(1);

        // When
        inventoryService.completeInventory(1L);

        // Then
        verify(inventoryMapper).selectById(1L);
        verify(inventoryMapper).updateById(any(AssetInventory.class));
    }

    @Test
    @DisplayName("完成盘点 - 盘点任务不存在")
    void testCompleteInventory_NotFound() {
        // Given
        when(inventoryMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> inventoryService.completeInventory(999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("盘点任务不存在");
    }

    @Test
    @DisplayName("完成盘点 - 已完成")
    void testCompleteInventory_AlreadyCompleted() {
        // Given
        mockInventory.setStatus(InventoryStatus.COMPLETED);
        when(inventoryMapper.selectById(1L)).thenReturn(mockInventory);

        // When & Then
        assertThatThrownBy(() -> inventoryService.completeInventory(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("盘点已完成");
    }

    @Test
    @DisplayName("查询盘点详情")
    void testGetInventoryDetail() {
        // Given
        when(inventoryMapper.selectById(1L)).thenReturn(mockInventory);
        when(detailMapper.selectByInventoryId(1L)).thenReturn(Arrays.asList());

        // When
        AssetInventory result = inventoryService.getInventoryDetail(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(inventoryMapper).selectById(1L);
        verify(detailMapper).selectByInventoryId(1L);
    }

    @Test
    @DisplayName("生成盘点报告")
    void testGenerateInventoryReport() {
        // Given
        AssetInventoryDetail detail1 = new AssetInventoryDetail();
        detail1.setDifference(0);
        
        AssetInventoryDetail detail2 = new AssetInventoryDetail();
        detail2.setDifference(-1);
        
        AssetInventoryDetail detail3 = new AssetInventoryDetail();
        detail3.setDifference(1);

        when(inventoryMapper.selectById(1L)).thenReturn(mockInventory);
        when(detailMapper.selectByInventoryId(1L)).thenReturn(Arrays.asList(detail1, detail2, detail3));

        // When
        String report = inventoryService.generateInventoryReport(1L);

        // Then
        assertThat(report).isNotNull();
        assertThat(report).contains("盘点报告");
        verify(inventoryMapper).selectById(1L);
        verify(detailMapper).selectByInventoryId(1L);
    }
}

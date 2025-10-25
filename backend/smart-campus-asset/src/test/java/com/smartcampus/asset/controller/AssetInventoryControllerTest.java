package com.smartcampus.asset.controller;
import com.smartcampus.asset.BaseTest;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.asset.entity.AssetInventory;
import com.smartcampus.asset.enums.InventoryStatus;
import com.smartcampus.asset.service.AssetInventoryService;
import com.smartcampus.common.model.dto.response.ApiResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 资产盘点管理Controller测试
 *
 * @author BaSui
 * @date 2025-10-19
 */
@DisplayName("资产盘点管理Controller测试")
class AssetInventoryControllerTest extends BaseTest {

    @Mock
    private AssetInventoryService inventoryService;

    @InjectMocks
    private AssetInventoryController controller;

    private AssetInventory mockInventory;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备测试数据
        mockInventory = new AssetInventory();
        mockInventory.setId(1L);
        mockInventory.setInventoryNo("INV-20250119-0001");
        mockInventory.setInventoryName("2025年第一季度盘点");
        mockInventory.setInventoryDate(LocalDate.of(2025, 1, 19));
        mockInventory.setDepartmentId(10L);
        mockInventory.setStatus(InventoryStatus.IN_PROGRESS);
        mockInventory.setRemark("测试盘点任务");
    }

    @Test
    @DisplayName("查询盘点任务列表 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus Page 类型擦除
    void testGetInventoryList_Success() {
        // Given
        Page<AssetInventory> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(mockInventory));
        page.setTotal(1);
        
        when(inventoryService.listInventories(any(Page.class))).thenReturn(page);

        // When
        ApiResult<IPage<AssetInventory>> result = controller.getInventoryList(1, 10);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isNotNull();
        assertThat(result.getData().getTotal()).isEqualTo(1);
        assertThat(result.getData().getRecords()).hasSize(1);
        assertThat(result.getData().getRecords().get(0).getId()).isEqualTo(1L);
        assertThat(result.getData().getRecords().get(0).getInventoryNo()).isEqualTo("INV-20250119-0001");

        verify(inventoryService, times(1)).listInventories(any(Page.class));
    }

    @Test
    @DisplayName("查询盘点任务列表 - 空结果")
    @SuppressWarnings("unchecked") // MyBatis-Plus Page 类型擦除
    void testGetInventoryList_EmptyResult() {
        // Given
        Page<AssetInventory> page = new Page<>(1, 10);
        page.setRecords(Collections.emptyList());
        page.setTotal(0);
        
        when(inventoryService.listInventories(any(Page.class))).thenReturn(page);

        // When
        ApiResult<IPage<AssetInventory>> result = controller.getInventoryList(1, 10);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isNotNull();
        assertThat(result.getData().getTotal()).isEqualTo(0);
        assertThat(result.getData().getRecords()).isEmpty();

        verify(inventoryService, times(1)).listInventories(any(Page.class));
    }

    @Test
    @DisplayName("查询盘点任务列表 - 分页测试")
    @SuppressWarnings("unchecked") // MyBatis-Plus Page 类型擦除
    void testGetInventoryList_Pagination() {
        // Given
        AssetInventory inventory2 = new AssetInventory();
        inventory2.setId(2L);
        inventory2.setInventoryNo("INV-20250119-0002");
        inventory2.setInventoryName("2025年第二季度盘点");
        
        Page<AssetInventory> page = new Page<>(2, 5);
        page.setRecords(Arrays.asList(mockInventory, inventory2));
        page.setTotal(15);
        
        when(inventoryService.listInventories(any(Page.class))).thenReturn(page);

        // When
        ApiResult<IPage<AssetInventory>> result = controller.getInventoryList(2, 5);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isNotNull();
        assertThat(result.getData().getTotal()).isEqualTo(15);
        assertThat(result.getData().getCurrent()).isEqualTo(2);
        assertThat(result.getData().getSize()).isEqualTo(5);
        assertThat(result.getData().getRecords()).hasSize(2);

        verify(inventoryService, times(1)).listInventories(any(Page.class));
    }

    @Test
    @DisplayName("查询盘点任务列表 - 默认分页参数")
    @SuppressWarnings("unchecked") // MyBatis-Plus Page 类型擦除
    void testGetInventoryList_DefaultPagination() {
        // Given
        Page<AssetInventory> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(mockInventory));
        page.setTotal(1);
        
        when(inventoryService.listInventories(any(Page.class))).thenReturn(page);

        // When - 使用默认值1和10
        ApiResult<IPage<AssetInventory>> result = controller.getInventoryList(1, 10);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isNotNull();
        assertThat(result.getData().getCurrent()).isEqualTo(1);
        assertThat(result.getData().getSize()).isEqualTo(10);

        verify(inventoryService, times(1)).listInventories(any(Page.class));
    }
}

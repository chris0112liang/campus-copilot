package com.smartcampus.asset.controller;
import com.smartcampus.asset.BaseTest;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.asset.dto.PurchaseQueryDTO;
import com.smartcampus.asset.dto.PurchaseUpdateDTO;
import com.smartcampus.asset.entity.AssetPurchase;
import com.smartcampus.asset.enums.PurchaseStatus;
import com.smartcampus.asset.service.AssetPurchaseService;
import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.ApiResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 采购管理Controller测试
 *
 * @author BaSui
 * @date 2025-10-19
 */
@DisplayName("采购管理Controller测试")
class AssetPurchaseControllerTest extends BaseTest {

    @Mock
    private AssetPurchaseService purchaseService;

    @InjectMocks
    private AssetPurchaseController controller;

    private AssetPurchase mockPurchase;
    private PurchaseUpdateDTO updateDTO;
    private PurchaseQueryDTO queryDTO;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 准备测试数据
        mockPurchase = new AssetPurchase();
        mockPurchase.setId(1L);
        mockPurchase.setPurchaseNo("PUR-2025011900001");
        mockPurchase.setPurchaseName("办公电脑采购");
        mockPurchase.setDepartmentId(10L);
        mockPurchase.setApplicantId(100L);
        mockPurchase.setTotalAmount(new BigDecimal("50000.00"));
        mockPurchase.setStatus(PurchaseStatus.PENDING);
        mockPurchase.setApplyDate(LocalDate.now());
        mockPurchase.setRemark("测试采购");

        updateDTO = new PurchaseUpdateDTO();
        updateDTO.setId(1L);
        updateDTO.setPurchaseName("办公电脑采购（更新）");
        updateDTO.setDepartmentId(10L);
        updateDTO.setTotalAmount(new BigDecimal("55000.00"));
        updateDTO.setRemark("更新后的备注");

        queryDTO = new PurchaseQueryDTO();
    }

    @Test
    @DisplayName("更新采购申请 - 成功")
    void testUpdatePurchase_Success() {
        // Given
        doNothing().when(purchaseService).updatePurchase(any(PurchaseUpdateDTO.class));

        // When
        ApiResult<Void> result = controller.updatePurchase(1L, updateDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        verify(purchaseService, times(1)).updatePurchase(updateDTO);
    }

    @Test
    @DisplayName("更新采购申请 - 采购不存在")
    void testUpdatePurchase_NotFound() {
        // Given
        doThrow(new BusinessException("采购申请不存在"))
                .when(purchaseService).updatePurchase(any(PurchaseUpdateDTO.class));

        // When & Then
        assertThatThrownBy(() -> controller.updatePurchase(999L, updateDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("采购申请不存在");

        verify(purchaseService, times(1)).updatePurchase(updateDTO);
    }

    @Test
    @DisplayName("更新采购申请 - 已审批不允许修改")
    void testUpdatePurchase_AlreadyApproved() {
        // Given
        doThrow(new BusinessException("已审批的申请不允许修改"))
                .when(purchaseService).updatePurchase(any(PurchaseUpdateDTO.class));

        // When & Then
        assertThatThrownBy(() -> controller.updatePurchase(1L, updateDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已审批的申请不允许修改");

        verify(purchaseService, times(1)).updatePurchase(updateDTO);
    }

    @Test
    @DisplayName("查询采购详情 - 成功")
    void testGetPurchaseDetail_Success() {
        // Given
        when(purchaseService.getPurchaseById(1L)).thenReturn(mockPurchase);

        // When
        ApiResult<AssetPurchase> result = controller.getPurchaseDetail(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isNotNull();
        assertThat(result.getData().getId()).isEqualTo(1L);
        assertThat(result.getData().getPurchaseName()).isEqualTo("办公电脑采购");
        assertThat(result.getData().getTotalAmount()).isEqualByComparingTo("50000.00");
        assertThat(result.getData().getStatus()).isEqualTo(PurchaseStatus.PENDING);

        verify(purchaseService, times(1)).getPurchaseById(1L);
    }

    @Test
    @DisplayName("查询采购详情 - 采购不存在")
    void testGetPurchaseDetail_NotFound() {
        // Given
        when(purchaseService.getPurchaseById(999L))
                .thenThrow(new BusinessException("采购申请不存在"));

        // When & Then
        assertThatThrownBy(() -> controller.getPurchaseDetail(999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("采购申请不存在");

        verify(purchaseService, times(1)).getPurchaseById(999L);
    }

    @Test
    @DisplayName("查询采购列表 - 成功")
    @SuppressWarnings("unchecked") // MyBatis-Plus Page 类型擦除
    void testQueryPurchases_Success() {
        // Given
        Page<AssetPurchase> page = new Page<>(1, 10);
        page.setRecords(java.util.Arrays.asList(mockPurchase));
        page.setTotal(1);
        
        when(purchaseService.listPurchases(any(Page.class), any(PurchaseQueryDTO.class)))
                .thenReturn(page);

        // When
        ApiResult<IPage<AssetPurchase>> result = controller.queryPurchases(1, 10, queryDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isNotNull();
        assertThat(result.getData().getTotal()).isEqualTo(1);
        assertThat(result.getData().getRecords()).hasSize(1);
        assertThat(result.getData().getRecords().get(0).getId()).isEqualTo(1L);

        verify(purchaseService, times(1)).listPurchases(any(Page.class), eq(queryDTO));
    }

    @Test
    @DisplayName("查询采购列表 - 空结果")
    @SuppressWarnings("unchecked") // MyBatis-Plus Page 类型擦除
    void testQueryPurchases_EmptyResult() {
        // Given
        Page<AssetPurchase> page = new Page<>(1, 10);
        page.setRecords(java.util.Collections.emptyList());
        page.setTotal(0);
        
        when(purchaseService.listPurchases(any(Page.class), any(PurchaseQueryDTO.class)))
                .thenReturn(page);

        // When
        ApiResult<IPage<AssetPurchase>> result = controller.queryPurchases(1, 10, queryDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isNotNull();
        assertThat(result.getData().getTotal()).isEqualTo(0);
        assertThat(result.getData().getRecords()).isEmpty();

        verify(purchaseService, times(1)).listPurchases(any(Page.class), eq(queryDTO));
    }

    @Test
    @DisplayName("查询采购列表 - 分页测试")
    @SuppressWarnings("unchecked") // MyBatis-Plus Page 类型擦除
    void testQueryPurchases_Pagination() {
        // Given
        Page<AssetPurchase> page = new Page<>(2, 5);
        page.setRecords(java.util.Arrays.asList(mockPurchase));
        page.setTotal(10);
        
        when(purchaseService.listPurchases(any(Page.class), any(PurchaseQueryDTO.class)))
                .thenReturn(page);

        // When
        ApiResult<IPage<AssetPurchase>> result = controller.queryPurchases(2, 5, queryDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getData().getTotal()).isEqualTo(10);
        assertThat(result.getData().getCurrent()).isEqualTo(2);
        assertThat(result.getData().getSize()).isEqualTo(5);

        verify(purchaseService, times(1)).listPurchases(any(Page.class), eq(queryDTO));
    }
}

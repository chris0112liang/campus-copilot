package com.smartcampus.asset.service.impl;
import com.smartcampus.asset.BaseTest;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.asset.dto.PurchaseCreateDTO;
import com.smartcampus.asset.dto.PurchaseQueryDTO;
import com.smartcampus.asset.dto.PurchaseUpdateDTO;
import com.smartcampus.asset.entity.AssetPurchase;
import com.smartcampus.asset.enums.PurchaseStatus;
import com.smartcampus.asset.mapper.AssetPurchaseMapper;
import com.smartcampus.common.core.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 采购管理服务测试
 *
 * @author BaSui
 * @date 2025-10-17
 */
@DisplayName("采购管理服务测试")
class AssetPurchaseServiceImplTest extends BaseTest {

    @Mock
    private AssetPurchaseMapper purchaseMapper;

    @InjectMocks
    private AssetPurchaseServiceImpl purchaseService;

    private PurchaseCreateDTO createDTO;
    private AssetPurchase mockPurchase;

    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        createDTO = new PurchaseCreateDTO();
        createDTO.setPurchaseName("办公设备采购");
        createDTO.setDepartmentId(1001L);
        createDTO.setApplicantId(2001L);
        createDTO.setTotalAmount(new BigDecimal("100000.00"));

        mockPurchase = new AssetPurchase();
        mockPurchase.setId(1L);
        mockPurchase.setPurchaseNo("PUR-2025-001");
        mockPurchase.setStatus(PurchaseStatus.PENDING);
    }

    @Test
    @DisplayName("创建采购申请 - 成功")
    void testCreatePurchase_Success() {
        // Given
        when(purchaseMapper.insert(any(AssetPurchase.class))).thenAnswer(invocation -> {
            AssetPurchase purchase = invocation.getArgument(0);
            purchase.setId(1001L); // 模拟MyBatis-Plus自动回填ID
            return 1;
        });

        // When
        Long purchaseId = purchaseService.createPurchase(createDTO);

        // Then
        assertThat(purchaseId).isNotNull();
        assertThat(purchaseId).isEqualTo(1001L);
        verify(purchaseMapper).insert(any(AssetPurchase.class));
    }

    @Test
    @DisplayName("审批采购申请 - 通过")
    void testApprovePurchase_Success() {
        // Given
        when(purchaseMapper.selectById(1L)).thenReturn(mockPurchase);
        when(purchaseMapper.updateById(any(AssetPurchase.class))).thenReturn(1);

        // When
        purchaseService.approvePurchase(1L, "同意采购");

        // Then
        verify(purchaseMapper).selectById(1L);
        verify(purchaseMapper).updateById(any(AssetPurchase.class));
    }

    @Test
    @DisplayName("审批采购申请 - 采购申请不存在")
    void testApprovePurchase_NotFound() {
        // Given
        when(purchaseMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> purchaseService.approvePurchase(999L, "同意"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("采购申请不存在");
    }

    @Test
    @DisplayName("审批采购申请 - 状态不允许审批")
    void testApprovePurchase_InvalidStatus() {
        // Given
        mockPurchase.setStatus(PurchaseStatus.APPROVED);
        when(purchaseMapper.selectById(1L)).thenReturn(mockPurchase);

        // When & Then
        assertThatThrownBy(() -> purchaseService.approvePurchase(1L, "同意"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("当前状态不允许审批");
    }

    @Test
    @DisplayName("驳回采购申请 - 成功")
    void testRejectPurchase_Success() {
        // Given
        when(purchaseMapper.selectById(1L)).thenReturn(mockPurchase);
        when(purchaseMapper.updateById(any(AssetPurchase.class))).thenReturn(1);

        // When
        purchaseService.rejectPurchase(1L, "不符合预算要求");

        // Then
        verify(purchaseMapper).selectById(1L);
        verify(purchaseMapper).updateById(any(AssetPurchase.class));
    }

    @Test
    @DisplayName("撤回采购申请 - 成功")
    void testWithdrawPurchase_Success() {
        // Given
        when(purchaseMapper.selectById(1L)).thenReturn(mockPurchase);
        when(purchaseMapper.deleteById(1L)).thenReturn(1);

        // When
        purchaseService.withdrawPurchase(1L);

        // Then
        verify(purchaseMapper).selectById(1L);
        verify(purchaseMapper).deleteById(1L);
    }

    @Test
    @DisplayName("撤回采购申请 - 已审批不允许撤回")
    void testWithdrawPurchase_AlreadyApproved() {
        // Given
        mockPurchase.setStatus(PurchaseStatus.APPROVED);
        when(purchaseMapper.selectById(1L)).thenReturn(mockPurchase);

        // When & Then
        assertThatThrownBy(() -> purchaseService.withdrawPurchase(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已审批的申请不允许撤回");
    }

    @Test
    @DisplayName("查询采购申请列表")
    @SuppressWarnings("deprecation")
    void testQueryPurchases() {
        // Given
        when(purchaseMapper.selectByPage(any(), any())).thenReturn(null);

        // When
        purchaseService.queryPurchases(null, null);

        // Then
        verify(purchaseMapper).selectByPage(any(), any());
    }

    @Test
    @DisplayName("采购统计 - 按状态统计")
    void testPurchaseStatistics() {
        // Given
        when(purchaseMapper.countByStatus(PurchaseStatus.PENDING)).thenReturn(5L);
        when(purchaseMapper.countByStatus(PurchaseStatus.APPROVED)).thenReturn(10L);

        // When
        Long pendingCount = purchaseService.countByStatus(PurchaseStatus.PENDING);
        Long approvedCount = purchaseService.countByStatus(PurchaseStatus.APPROVED);

        // Then
        assertThat(pendingCount).isEqualTo(5L);
        assertThat(approvedCount).isEqualTo(10L);
    }

    @Test
    @DisplayName("更新采购申请 - 成功")
    void testUpdatePurchase_Success() {
        // Given
        PurchaseUpdateDTO updateDTO = new PurchaseUpdateDTO();
        updateDTO.setId(1L);
        updateDTO.setPurchaseName("办公设备采购（修改）");
        updateDTO.setTotalAmount(new BigDecimal("120000.00"));
        updateDTO.setRemark("增加采购数量");
        
        when(purchaseMapper.selectById(1L)).thenReturn(mockPurchase);
        when(purchaseMapper.updateById(any(AssetPurchase.class))).thenReturn(1);

        // When
        purchaseService.updatePurchase(updateDTO);

        // Then
        verify(purchaseMapper).selectById(1L);
        verify(purchaseMapper).updateById(any(AssetPurchase.class));
    }

    @Test
    @DisplayName("更新采购申请 - 采购申请不存在")
    void testUpdatePurchase_NotFound() {
        // Given
        PurchaseUpdateDTO updateDTO = new PurchaseUpdateDTO();
        updateDTO.setId(999L);
        updateDTO.setPurchaseName("办公设备采购（修改）");
        
        when(purchaseMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> purchaseService.updatePurchase(updateDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("采购申请不存在");
    }

    @Test
    @DisplayName("更新采购申请 - 已审批不允许修改")
    void testUpdatePurchase_AlreadyApproved() {
        // Given
        PurchaseUpdateDTO updateDTO = new PurchaseUpdateDTO();
        updateDTO.setId(1L);
        updateDTO.setPurchaseName("办公设备采购（修改）");
        
        mockPurchase.setStatus(PurchaseStatus.APPROVED);
        when(purchaseMapper.selectById(1L)).thenReturn(mockPurchase);

        // When & Then
        assertThatThrownBy(() -> purchaseService.updatePurchase(updateDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已审批的申请不允许修改");
    }

    @Test
    @DisplayName("查询采购申请详情 - 成功")
    void testGetPurchaseById_Success() {
        // Given
        when(purchaseMapper.selectById(1L)).thenReturn(mockPurchase);

        // When
        AssetPurchase purchase = purchaseService.getPurchaseById(1L);

        // Then
        assertThat(purchase).isNotNull();
        assertThat(purchase.getId()).isEqualTo(1L);
        assertThat(purchase.getStatus()).isEqualTo(PurchaseStatus.PENDING);
        verify(purchaseMapper).selectById(1L);
    }

    @Test
    @DisplayName("查询采购申请详情 - 不存在")
    void testGetPurchaseById_NotFound() {
        // Given
        when(purchaseMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> purchaseService.getPurchaseById(999L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("采购申请不存在");
    }

    @Test
    @DisplayName("分页查询采购申请列表 - 成功")
    void testListPurchases_Success() {
        // Given
        Page<AssetPurchase> page = new Page<>(1, 10);
        PurchaseQueryDTO queryDTO = new PurchaseQueryDTO();
        queryDTO.setStatus(PurchaseStatus.PENDING);
        
        when(purchaseMapper.selectByPage(ArgumentMatchers.<Page<AssetPurchase>>any(), any(PurchaseQueryDTO.class)))
                .thenReturn(page);

        // When
        Page<AssetPurchase> result = purchaseService.listPurchases(page, queryDTO);

        // Then
        assertThat(result).isNotNull();
        verify(purchaseMapper).selectByPage(ArgumentMatchers.<Page<AssetPurchase>>any(), any(PurchaseQueryDTO.class));
    }
}

package com.smartcampus.logistics.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.logistics.dto.MedicineStockDTO;
import com.smartcampus.logistics.entity.ClinicMedicine;
import com.smartcampus.logistics.mapper.ClinicMedicineMapper;
import com.smartcampus.logistics.mapper.ClinicVisitMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.*;

/**
 * 医务室管理服务单元测试
 * 
 * 改为纯单元测试，不依赖Spring Boot上下文，避免ApplicationContext加载问题
 *
 * @author BaSui
 * @date 2025-10-17
 * @updated 2025-10-20
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("医务室管理服务测试")
class ClinicServiceImplTest {

    @Mock
    private ClinicVisitMapper visitMapper;

    @Mock
    private ClinicMedicineMapper medicineMapper;

    @InjectMocks
    private ClinicServiceImpl clinicService;

    private ClinicMedicine mockMedicine;

    @BeforeEach
    public void setUp() {
        // 纯单元测试，不需要调用super.setUp()
        
        mockMedicine = new ClinicMedicine();
        mockMedicine.setId(1L);
        mockMedicine.setMedicineName("阿莫西林胶囊");
        mockMedicine.setMedicineCode("MED-001");
        mockMedicine.setQuantity(100);
        mockMedicine.setSafetyStock(20);
        mockMedicine.setUnitPrice(new BigDecimal("5.50"));
    }

    @Test
    @DisplayName("药品入库 - 成功")
    void testStockIn_Success() {
        // Given
        MedicineStockDTO stockDTO = new MedicineStockDTO();
        stockDTO.setMedicineId(1L);
        stockDTO.setQuantity(50);

        when(medicineMapper.selectById(1L)).thenReturn(mockMedicine);

        // When
        clinicService.stockIn(stockDTO);

        // Then
        verify(medicineMapper).selectById(1L);
        var stockInCaptor = forClass(ClinicMedicine.class);
        verify(medicineMapper).updateById(stockInCaptor.capture());
        assertThat(stockInCaptor.getValue().getQuantity()).isEqualTo(150);
    }

    @Test
    @DisplayName("药品入库 - 药品不存在")
    void testStockIn_MedicineNotFound() {
        // Given
        MedicineStockDTO stockDTO = new MedicineStockDTO();
        stockDTO.setMedicineId(999L);

        when(medicineMapper.selectById(999L)).thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> clinicService.stockIn(stockDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("药品不存在");
    }

    @Test
    @DisplayName("药品出库 - 成功")
    void testStockOut_Success() {
        // Given
        MedicineStockDTO stockDTO = new MedicineStockDTO();
        stockDTO.setMedicineId(1L);
        stockDTO.setQuantity(30);

        when(medicineMapper.selectById(1L)).thenReturn(mockMedicine);

        // When
        clinicService.stockOut(stockDTO);

        // Then
        var stockOutCaptor = forClass(ClinicMedicine.class);
        verify(medicineMapper).updateById(stockOutCaptor.capture());
        assertThat(stockOutCaptor.getValue().getQuantity()).isEqualTo(70);
    }

    @Test
    @DisplayName("药品出库 - 库存不足")
    void testStockOut_InsufficientStock() {
        // Given
        MedicineStockDTO stockDTO = new MedicineStockDTO();
        stockDTO.setMedicineId(1L);
        stockDTO.setQuantity(150);  // 超过库存100

        when(medicineMapper.selectById(1L)).thenReturn(mockMedicine);

        // When & Then
        assertThatThrownBy(() -> clinicService.stockOut(stockDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("库存不足");
    }

    @Test
    @DisplayName("库存预警 - 低于安全库存")
    void testGetLowStockMedicines() {
        // Given
        ClinicMedicine lowStock1 = new ClinicMedicine();
        lowStock1.setQuantity(10);
        lowStock1.setSafetyStock(20);  // 低于安全库存

        ClinicMedicine lowStock2 = new ClinicMedicine();
        lowStock2.setQuantity(5);
        lowStock2.setSafetyStock(20);

        when(medicineMapper.selectLowStockMedicines()).thenReturn(Arrays.asList(lowStock1, lowStock2));

        // When
        List<ClinicMedicine> lowStockList = clinicService.getLowStockMedicines();

        // Then
        assertThat(lowStockList).hasSize(2);
        verify(medicineMapper).selectLowStockMedicines();
    }

    @Test
    @DisplayName("库存预警提醒 - 有低库存（NoticeService为null时跳过）")
    void testSendStockAlerts_WithLowStock_NoticeServiceNull() {
        // Given
        ClinicMedicine lowStock1 = new ClinicMedicine();
        lowStock1.setMedicineName("阿莫西林胶囊");
        lowStock1.setQuantity(10);
        lowStock1.setSafetyStock(20);

        ClinicMedicine lowStock2 = new ClinicMedicine();
        lowStock2.setMedicineName("布洛芬片");
        lowStock2.setQuantity(5);
        lowStock2.setSafetyStock(15);

        when(medicineMapper.selectLowStockMedicines()).thenReturn(Arrays.asList(lowStock1, lowStock2));

        // When - NoticeService 为 null 时应返回 0
        int count = clinicService.sendStockAlerts();

        // Then
        assertThat(count).isZero();
        verify(medicineMapper).selectLowStockMedicines();
    }

    @Test
    @DisplayName("库存预警提醒 - 无低库存不发送通知")
    void testSendStockAlerts_NoLowStock_ShouldSkipNotice() {
        // Given
        when(medicineMapper.selectLowStockMedicines()).thenReturn(List.of());

        // When
        int count = clinicService.sendStockAlerts();

        // Then
        assertThat(count).isZero();
        verify(medicineMapper).selectLowStockMedicines();
    }

    @Test
    @DisplayName("查询药品库存")
    void testGetMedicineById() {
        // Given
        when(medicineMapper.selectById(1L)).thenReturn(mockMedicine);

        // When
        ClinicMedicine medicine = clinicService.getMedicineById(1L);

        // Then
        assertThat(medicine).isNotNull();
        assertThat(medicine.getMedicineName()).isEqualTo("阿莫西林胶囊");
        verify(medicineMapper).selectById(1L);
    }

    @Test
    @DisplayName("库存统计")
    void testStockStatistics() {
        // Given
        when(medicineMapper.countAll()).thenReturn(50L);
        when(medicineMapper.countLowStock()).thenReturn(5L);

        // When
        Long totalCount = clinicService.getTotalMedicineCount();
        Long lowStockCount = clinicService.getLowStockCount();

        // Then
        assertThat(totalCount).isEqualTo(50L);
        assertThat(lowStockCount).isEqualTo(5L);
    }
}

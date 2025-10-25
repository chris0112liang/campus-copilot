package com.smartcampus.logistics.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.logistics.dto.VehicleDispatchDTO;
import com.smartcampus.logistics.entity.Vehicle;
import com.smartcampus.logistics.entity.VehicleDispatch;
import com.smartcampus.logistics.enums.DispatchStatus;
import com.smartcampus.logistics.enums.VehicleStatus;
import com.smartcampus.logistics.mapper.VehicleDispatchMapper;
import com.smartcampus.logistics.mapper.VehicleMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 车辆管理服务单元测试
 * 
 * 改为纯单元测试，不依赖Spring Boot上下文
 *
 * @author BaSui
 * @date 2025-10-17
 * @updated 2025-10-20
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("车辆管理服务测试")
class VehicleServiceImplTest {

    @Mock
    private VehicleMapper vehicleMapper;

    @Mock
    private VehicleDispatchMapper dispatchMapper;

    @InjectMocks
    private VehicleServiceImpl vehicleService;

    private Vehicle mockVehicle;
    private VehicleDispatchDTO dispatchDTO;
    private VehicleDispatch mockDispatch;

    @BeforeEach
    public void setUp() {
        // 纯单元测试，不需要调用super.setUp()
        mockVehicle = new Vehicle();
        mockVehicle.setId(1L);
        mockVehicle.setVehicleNo("京A12345");
        mockVehicle.setStatus(VehicleStatus.IDLE);
        mockVehicle.setMileage(new BigDecimal("50000"));

        dispatchDTO = new VehicleDispatchDTO();
        dispatchDTO.setVehicleId(1L);
        dispatchDTO.setApplicantId(2001L);
        dispatchDTO.setUsePurpose("前往市区开会");
        dispatchDTO.setStartTime(LocalDateTime.now().plusHours(1));
        dispatchDTO.setEndTime(LocalDateTime.now().plusHours(3));

        mockDispatch = new VehicleDispatch();
        mockDispatch.setId(1L);
        mockDispatch.setVehicleId(1L);
        mockDispatch.setStatus(DispatchStatus.PENDING);
        mockDispatch.setStartTime(LocalDateTime.now().plusHours(1));
        mockDispatch.setEndTime(LocalDateTime.now().plusHours(3));
    }

    @Test
    @DisplayName("创建车辆调度 - 成功")
    void testCreateDispatch_Success() {
        // Given
        when(vehicleMapper.selectById(1L)).thenReturn(mockVehicle);
        when(dispatchMapper.insert(any(VehicleDispatch.class))).thenAnswer(invocation -> {
            VehicleDispatch dispatch = invocation.getArgument(0);
            dispatch.setId(1L);
            return 1;
        });
        when(dispatchMapper.selectById(1L)).thenReturn(mockDispatch);

        // When
        VehicleDispatch dispatch = vehicleService.applyForVehicle(dispatchDTO);

        // Then
        assertThat(dispatch).isNotNull();
        assertThat(dispatch.getId()).isNotNull();
        verify(vehicleMapper).selectById(1L);
        verify(dispatchMapper).insert(any(VehicleDispatch.class));
    }

    @Test
    @DisplayName("创建车辆调度 - 车辆不存在")
    void testCreateDispatch_VehicleNotFound() {
        // Given
        when(vehicleMapper.selectById(999L)).thenReturn(null);
        dispatchDTO.setVehicleId(999L);

        // When & Then
        assertThatThrownBy(() -> vehicleService.applyForVehicle(dispatchDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("车辆不存在");
    }

    @Test
    @DisplayName("创建车辆调度 - 车辆不可用")
    void testCreateDispatch_VehicleNotIdle() {
        // Given
        mockVehicle.setStatus(VehicleStatus.IN_USE);
        when(vehicleMapper.selectById(1L)).thenReturn(mockVehicle);

        // When & Then
        assertThatThrownBy(() -> vehicleService.applyForVehicle(dispatchDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("车辆不可用");
    }

    @Test
    @DisplayName("审批用车申请 - 通过")
    void testApproveDispatch_Success() {
        // Given
        when(dispatchMapper.selectById(1L)).thenReturn(mockDispatch);
        when(dispatchMapper.updateById(any(VehicleDispatch.class))).thenReturn(1);
        when(vehicleMapper.selectById(1L)).thenReturn(mockVehicle);
        when(vehicleMapper.updateById(any(Vehicle.class))).thenReturn(1);

        // When
        VehicleDispatch dispatch = vehicleService.approveDispatch(1L, "批准", 2L, "李司机");

        // Then
        verify(dispatchMapper).selectById(1L);
        verify(dispatchMapper).updateById(any(VehicleDispatch.class));
        verify(vehicleMapper).updateById(any(Vehicle.class));
        assertThat(dispatch.getStatus()).isEqualTo(DispatchStatus.APPROVED);
    }

    @Test
    @DisplayName("派车 - 成功")
    void testAssignVehicle_Success() {
        // Given
        mockDispatch.setStatus(DispatchStatus.PENDING);
        when(dispatchMapper.selectById(1L)).thenReturn(mockDispatch);
        when(dispatchMapper.updateById(any(VehicleDispatch.class))).thenReturn(1);
        when(vehicleMapper.selectById(1L)).thenReturn(mockVehicle);
        when(vehicleMapper.updateById(any(Vehicle.class))).thenReturn(1);

        // When
        VehicleDispatch result = vehicleService.approveDispatch(1L, "同意", 3001L, "王司机");

        // Then
        verify(dispatchMapper).selectById(1L);
        verify(vehicleMapper).updateById(any(Vehicle.class));
        assertThat(result.getStatus()).isEqualTo(DispatchStatus.APPROVED);
    }

    @Test
    @DisplayName("归还车辆 - 成功")
    void testReturnVehicle_Success() {
        // Given
        mockDispatch.setStatus(DispatchStatus.APPROVED);
        when(dispatchMapper.selectById(1L)).thenReturn(mockDispatch);
        when(dispatchMapper.updateById(any(VehicleDispatch.class))).thenReturn(1);
        when(vehicleMapper.selectById(1L)).thenReturn(mockVehicle);
        when(vehicleMapper.updateById(any(Vehicle.class))).thenReturn(1);

        // When
        vehicleService.completeDispatch(1L, new BigDecimal("100"), new BigDecimal("150"));

        // Then
        verify(dispatchMapper).selectById(1L);
        verify(vehicleMapper).updateById(any(Vehicle.class));
    }

    @Test
    @DisplayName("归还车辆 - 更新里程")
    void testReturnVehicle_UpdateMileage() {
        // Given
        BigDecimal initialMileage = new BigDecimal("50000");
        BigDecimal tripMileage = new BigDecimal("100");
        mockVehicle.setMileage(initialMileage);
        mockDispatch.setStatus(DispatchStatus.APPROVED);
        
        when(dispatchMapper.selectById(1L)).thenReturn(mockDispatch);
        when(vehicleMapper.selectById(1L)).thenReturn(mockVehicle);
        when(dispatchMapper.updateById(any(VehicleDispatch.class))).thenReturn(1);
        when(vehicleMapper.updateById(any(Vehicle.class))).thenReturn(1);

        // When
        vehicleService.completeDispatch(1L, tripMileage, new BigDecimal("150"));

        // Then
        verify(vehicleMapper).updateById(argThat((Vehicle vehicle) -> 
            vehicle.getMileage().compareTo(new BigDecimal("150")) == 0
        ));
    }

    @Test
    @DisplayName("车辆统计 - 按状态统计")
    void testVehicleStatistics() {
        // Given
        when(vehicleMapper.countByStatus(VehicleStatus.AVAILABLE.name())).thenReturn(3L);
        when(vehicleMapper.countByStatus(VehicleStatus.IN_USE.name())).thenReturn(2L);

        // When
        Long idleCount = vehicleService.countByStatus(VehicleStatus.AVAILABLE);
        Long inUseCount = vehicleService.countByStatus(VehicleStatus.IN_USE);

        // Then
        assertThat(idleCount).isEqualTo(3L);
        assertThat(inUseCount).isEqualTo(2L);
    }
}

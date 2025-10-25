package com.smartcampus.system.controller;
import com.smartcampus.system.BaseTest;

import com.smartcampus.common.model.dto.response.ApiResult;
import com.smartcampus.common.util.security.SecurityUtils;
import com.smartcampus.system.dto.PermissionDelegationDTO;
import com.smartcampus.system.service.PermissionDelegationService;
import com.smartcampus.system.vo.PermissionDelegationVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 权限委派管理Controller测试
 *
 * @author BaSui
 * @date 2025-10-20
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("权限委派管理Controller测试")
class PermissionDelegationControllerTest extends BaseTest {

    @Mock
    private PermissionDelegationService delegationService;

    @InjectMocks
    private PermissionDelegationController controller;

    private MockedStatic<SecurityUtils> securityUtilsMock;
    private PermissionDelegationVO mockDelegationVO;

    @BeforeEach
    public void setUp() {
        super.setUp();
        // Mock SecurityUtils
        securityUtilsMock = mockStatic(SecurityUtils.class);
        
        // 准备测试数据
        mockDelegationVO = new PermissionDelegationVO();
        mockDelegationVO.setId(1L);
        mockDelegationVO.setDelegatorId(1001L);
        mockDelegationVO.setDelegateeId(1002L);
        mockDelegationVO.setStartTime(LocalDateTime.now());
        mockDelegationVO.setEndTime(LocalDateTime.now().plusDays(7));
        mockDelegationVO.setStatus("ACTIVE");
    }

    @AfterEach
    void tearDown() {
        // 关闭MockedStatic
        if (securityUtilsMock != null) {
            securityUtilsMock.close();
        }
    }

    @Test
    @DisplayName("创建权限委派 - 从SecurityContext获取当前用户")
    void testCreateDelegation_WithSecurityContext() {
        // Given
        securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1001L);
        
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(1002L);
        dto.setReason("请假");
        
        when(delegationService.createDelegation(eq(1001L), any(PermissionDelegationDTO.class)))
                .thenReturn(1L);

        // When
        ApiResult<Long> result = controller.createDelegation(dto);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isEqualTo(1L);
        
        verify(delegationService, times(1)).createDelegation(eq(1001L), any(PermissionDelegationDTO.class));
        securityUtilsMock.verify(SecurityUtils::getCurrentUserId, times(1));
    }

    @Test
    @DisplayName("查询我委派出去的权限 - 使用当前登录用户ID")
    void testGetMyDelegations_WithCurrentUser() {
        // Given
        securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1001L);
        
        List<PermissionDelegationVO> mockList = Arrays.asList(mockDelegationVO);
        when(delegationService.getMyDelegations(1001L)).thenReturn(mockList);

        // When
        ApiResult<List<PermissionDelegationVO>> result = controller.getMyDelegations();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).hasSize(1);
        assertThat(result.getData().get(0).getDelegatorId()).isEqualTo(1001L);
        
        verify(delegationService, times(1)).getMyDelegations(1001L);
        securityUtilsMock.verify(SecurityUtils::getCurrentUserId, times(1));
    }

    @Test
    @DisplayName("查询别人委派给我的权限 - 使用当前登录用户ID")
    void testGetReceivedDelegations_WithCurrentUser() {
        // Given
        securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1002L);
        
        PermissionDelegationVO receivedDelegation = new PermissionDelegationVO();
        receivedDelegation.setId(2L);
        receivedDelegation.setDelegatorId(1001L);
        receivedDelegation.setDelegateeId(1002L);
        
        List<PermissionDelegationVO> mockList = Arrays.asList(receivedDelegation);
        when(delegationService.getReceivedDelegations(1002L)).thenReturn(mockList);

        // When
        ApiResult<List<PermissionDelegationVO>> result = controller.getReceivedDelegations();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).hasSize(1);
        assertThat(result.getData().get(0).getDelegateeId()).isEqualTo(1002L);
        
        verify(delegationService, times(1)).getReceivedDelegations(1002L);
        securityUtilsMock.verify(SecurityUtils::getCurrentUserId, times(1));
    }

    @Test
    @DisplayName("查询当前生效的委派 - 使用当前登录用户ID")
    void testGetActiveDelegations_WithCurrentUser() {
        // Given
        securityUtilsMock.when(SecurityUtils::getCurrentUserId).thenReturn(1002L);
        
        mockDelegationVO.setStatus("ACTIVE");
        List<PermissionDelegationVO> mockList = Arrays.asList(mockDelegationVO);
        when(delegationService.getActiveDelegations(1002L)).thenReturn(mockList);

        // When
        ApiResult<List<PermissionDelegationVO>> result = controller.getActiveDelegations();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).hasSize(1);
        assertThat(result.getData().get(0).getStatus()).isEqualTo("ACTIVE");
        
        verify(delegationService, times(1)).getActiveDelegations(1002L);
        securityUtilsMock.verify(SecurityUtils::getCurrentUserId, times(1));
    }
}

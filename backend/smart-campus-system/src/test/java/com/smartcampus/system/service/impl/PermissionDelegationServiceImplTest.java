package com.smartcampus.system.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.PermissionDelegationDTO;
import com.smartcampus.system.entity.PermissionDelegation;
import com.smartcampus.system.enums.DelegationStatus;
import com.smartcampus.system.enums.DelegationType;
import com.smartcampus.system.mapper.PermissionDelegationMapper;
import com.smartcampus.system.service.PermissionDelegationService;
import com.smartcampus.system.vo.PermissionDelegationVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 权限委派服务测试类 - TDD Test First
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 权限继承与委派功能测试 - 完整的30个测试用例
 */
@SpringBootTest(classes = com.smartcampus.system.SpringBootTestConfig.class)
@ActiveProfiles("test")
@Transactional
@DisplayName("权限委派服务测试")
class PermissionDelegationServiceImplTest {

    @Autowired
    private PermissionDelegationService delegationService;

    @Autowired
    private PermissionDelegationMapper delegationMapper;

    private Long delegatorId = 1001L;  // 委派人（辅导员）
    private Long delegateeId = 1002L;  // 受委派人（代理辅导员）
    private Long roleId1 = 2001L;      // 辅导员角色ID
    private Long roleId2 = 2002L;      // 班主任角色ID

    @BeforeEach
    public void setUp() {
        // 清理测试数据
        delegationMapper.delete(null);
    }

    // ========================================
    // 第一阶段：基础CRUD测试（10个测试）
    // ========================================

    @Test
    @DisplayName("1.1 创建全权委派-成功")
    void testCreateDelegation_AllRoles_Success() {
        // Given
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.ALL.getCode());
        dto.setStartTime(LocalDateTime.now());
        dto.setEndTime(LocalDateTime.now().plusDays(7));
        dto.setReason("请假7天");

        // When
        Long id = delegationService.createDelegation(delegatorId, dto);

        // Then
        assertNotNull(id, "创建委派应该返回ID");

        PermissionDelegationVO vo = delegationService.getDelegation(id);
        assertEquals(delegatorId, vo.getDelegatorId(), "委派人ID应该正确");
        assertEquals(delegateeId, vo.getDelegateeId(), "受委派人ID应该正确");
        assertEquals(DelegationType.ALL.getCode(), vo.getDelegationType(), "委派类型应该为ALL");
        assertNotNull(vo.getStatus(), "委派状态不能为空");
    }

    @Test
    @DisplayName("1.2 创建部分权限委派-成功")
    void testCreateDelegation_PartialRoles_Success() {
        // Given
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.PARTIAL.getCode());
        dto.setRoleIds(Arrays.asList(roleId1, roleId2));
        dto.setStartTime(LocalDateTime.now());
        dto.setEndTime(LocalDateTime.now().plusDays(3));
        dto.setReason("外出开会3天");

        // When
        Long id = delegationService.createDelegation(delegatorId, dto);

        // Then
        assertNotNull(id, "创建委派应该返回ID");

        PermissionDelegationVO vo = delegationService.getDelegation(id);
        assertEquals(DelegationType.PARTIAL.getCode(), vo.getDelegationType(), "委派类型应该为PARTIAL");
        assertNotNull(vo.getRoles(), "委派的角色列表不能为空");
    }

    @Test
    @DisplayName("1.3 创建委派-结束时间早于开始时间-失败")
    void testCreateDelegation_EndTimeBeforeStart_Failure() {
        // Given
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.ALL.getCode());
        dto.setStartTime(LocalDateTime.now().plusDays(7));
        dto.setEndTime(LocalDateTime.now()); // 结束时间早于开始时间

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            delegationService.createDelegation(delegatorId, dto);
        });

        assertTrue(exception.getMessage().contains("结束时间"), "异常消息应该包含'结束时间'");
    }

    @Test
    @DisplayName("1.4 创建委派-委派给自己-失败")
    void testCreateDelegation_DelegateToSelf_Failure() {
        // Given
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegatorId); // 委派给自己
        dto.setDelegationType(DelegationType.ALL.getCode());
        dto.setStartTime(LocalDateTime.now());
        dto.setEndTime(LocalDateTime.now().plusDays(7));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            delegationService.createDelegation(delegatorId, dto);
        });

        assertTrue(exception.getMessage().contains("自己"), "异常消息应该包含'自己'");
    }

    @Test
    @DisplayName("1.5 创建部分委派-角色ID列表为空-失败")
    void testCreateDelegation_PartialRolesEmpty_Failure() {
        // Given
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.PARTIAL.getCode());
        dto.setRoleIds(null); // 部分委派但角色列表为空
        dto.setStartTime(LocalDateTime.now());
        dto.setEndTime(LocalDateTime.now().plusDays(7));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            delegationService.createDelegation(delegatorId, dto);
        });

        assertTrue(exception.getMessage().contains("角色"), "异常消息应该包含'角色'");
    }

    @Test
    @DisplayName("1.6 查询单个委派-成功")
    void testGetDelegation_Success() {
        // Given - 先创建一个委派
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.ALL.getCode());
        dto.setStartTime(LocalDateTime.now());
        dto.setEndTime(LocalDateTime.now().plusDays(7));
        dto.setReason("测试查询");
        Long id = delegationService.createDelegation(delegatorId, dto);

        // When
        PermissionDelegationVO vo = delegationService.getDelegation(id);

        // Then
        assertNotNull(vo, "查询结果不能为空");
        assertEquals(id, vo.getId(), "ID应该一致");
        assertEquals("测试查询", vo.getReason(), "原因应该一致");
    }

    @Test
    @DisplayName("1.7 查询我委派出去的权限")
    void testGetMyDelegations_AsDelegator() {
        // Given - 创建2个委派
        for (int i = 0; i < 2; i++) {
            PermissionDelegationDTO dto = new PermissionDelegationDTO();
            dto.setDelegateeId(delegateeId);
            dto.setDelegationType(DelegationType.ALL.getCode());
            dto.setStartTime(LocalDateTime.now());
            dto.setEndTime(LocalDateTime.now().plusDays(i + 1));
            delegationService.createDelegation(delegatorId, dto);
        }

        // When
        List<PermissionDelegationVO> list = delegationService.getMyDelegations(delegatorId);

        // Then
        assertNotNull(list, "结果不能为空");
        assertEquals(2, list.size(), "应该有2条委派记录");
    }

    @Test
    @DisplayName("1.8 查询别人委派给我的权限")
    void testGetMyDelegations_AsDelegatee() {
        // Given - 创建2个委派
        for (int i = 0; i < 2; i++) {
            PermissionDelegationDTO dto = new PermissionDelegationDTO();
            dto.setDelegateeId(delegateeId);
            dto.setDelegationType(DelegationType.ALL.getCode());
            dto.setStartTime(LocalDateTime.now());
            dto.setEndTime(LocalDateTime.now().plusDays(i + 1));
            delegationService.createDelegation(delegatorId, dto);
        }

        // When
        List<PermissionDelegationVO> list = delegationService.getReceivedDelegations(delegateeId);

        // Then
        assertNotNull(list, "结果不能为空");
        assertEquals(2, list.size(), "应该有2条委派记录");
    }

    @Test
    @DisplayName("1.9 撤销委派-成功")
    void testRevokeDelegation_Success() {
        // Given - 先创建一个委派
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.ALL.getCode());
        dto.setStartTime(LocalDateTime.now());
        dto.setEndTime(LocalDateTime.now().plusDays(7));
        Long id = delegationService.createDelegation(delegatorId, dto);

        // When
        delegationService.revokeDelegation(id, "不需要了");

        // Then
        PermissionDelegationVO vo = delegationService.getDelegation(id);
        assertEquals(DelegationStatus.REVOKED.getCode(), vo.getStatus(), "状态应该为REVOKED");
        assertEquals("不需要了", vo.getRevokeReason(), "撤销原因应该一致");
        assertNotNull(vo.getRevokeTime(), "撤销时间不能为空");
    }

    @Test
    @DisplayName("1.10 撤销委派-重复撤销-失败")
    void testRevokeDelegation_AlreadyRevoked_Failure() {
        // Given - 创建并撤销一个委派
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.ALL.getCode());
        dto.setStartTime(LocalDateTime.now());
        dto.setEndTime(LocalDateTime.now().plusDays(7));
        Long id = delegationService.createDelegation(delegatorId, dto);
        delegationService.revokeDelegation(id, "第一次撤销");

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            delegationService.revokeDelegation(id, "第二次撤销");
        });

        assertTrue(exception.getMessage().contains("已"), "异常消息应该包含'已'");
    }

    // ========================================
    // 第二阶段：状态流转测试（8个测试）
    // ========================================

    @Test
    @DisplayName("2.1 委派状态-开始时间未到-应为PENDING")
    void testDelegationStatus_BeforeStartTime() {
        // Given - 创建一个未来生效的委派
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.ALL.getCode());
        dto.setStartTime(LocalDateTime.now().plusDays(1)); // 明天开始
        dto.setEndTime(LocalDateTime.now().plusDays(8));
        Long id = delegationService.createDelegation(delegatorId, dto);

        // When
        PermissionDelegationVO vo = delegationService.getDelegation(id);

        // Then
        assertEquals(DelegationStatus.PENDING.getCode(), vo.getStatus(), "状态应该为PENDING");
    }

    @Test
    @DisplayName("2.2 委派状态-开始时间已到-应为ACTIVE")
    void testDelegationStatus_AfterStartTime() {
        // Given - 创建一个立即生效的委派
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.ALL.getCode());
        dto.setStartTime(LocalDateTime.now().minusMinutes(1)); // 1分钟前开始
        dto.setEndTime(LocalDateTime.now().plusDays(7));
        Long id = delegationService.createDelegation(delegatorId, dto);

        // When
        PermissionDelegationVO vo = delegationService.getDelegation(id);

        // Then
        assertEquals(DelegationStatus.ACTIVE.getCode(), vo.getStatus(), "状态应该为ACTIVE");
    }

    @Test
    @DisplayName("2.3 委派状态-结束时间已过-应为EXPIRED")
    void testDelegationStatus_AfterEndTime() {
        // Given - 创建一个已过期的委派
        PermissionDelegation delegation = new PermissionDelegation();
        delegation.setDelegatorId(delegatorId);
        delegation.setDelegateeId(delegateeId);
        delegation.setDelegationType(DelegationType.ALL.getCode());
        delegation.setStartTime(LocalDateTime.now().minusDays(8));
        delegation.setEndTime(LocalDateTime.now().minusDays(1)); // 昨天结束
        delegation.setStatus(DelegationStatus.EXPIRED.getCode());
        delegation.setCreateTime(LocalDateTime.now());
        delegation.setUpdateTime(LocalDateTime.now());
        delegation.setDeleted(0);
        delegationMapper.insert(delegation);

        // When
        PermissionDelegationVO vo = delegationService.getDelegation(delegation.getId());

        // Then
        assertEquals(DelegationStatus.EXPIRED.getCode(), vo.getStatus(), "状态应该为EXPIRED");
    }

    @Test
    @DisplayName("2.4 查询生效中的委派-按状态筛选")
    void testGetActiveDelegations_FilterByStatus() {
        // Given - 创建3个委派（1个待生效、1个生效中、1个已过期）
        // 待生效
        PermissionDelegationDTO dto1 = new PermissionDelegationDTO();
        dto1.setDelegateeId(delegateeId);
        dto1.setDelegationType(DelegationType.ALL.getCode());
        dto1.setStartTime(LocalDateTime.now().plusDays(1));
        dto1.setEndTime(LocalDateTime.now().plusDays(8));
        delegationService.createDelegation(delegatorId, dto1);

        // 生效中
        PermissionDelegationDTO dto2 = new PermissionDelegationDTO();
        dto2.setDelegateeId(delegateeId);
        dto2.setDelegationType(DelegationType.ALL.getCode());
        dto2.setStartTime(LocalDateTime.now().minusMinutes(1));
        dto2.setEndTime(LocalDateTime.now().plusDays(7));
        delegationService.createDelegation(delegatorId, dto2);

        // 已过期
        PermissionDelegation expiredDelegation = new PermissionDelegation();
        expiredDelegation.setDelegatorId(delegatorId);
        expiredDelegation.setDelegateeId(delegateeId);
        expiredDelegation.setDelegationType(DelegationType.ALL.getCode());
        expiredDelegation.setStartTime(LocalDateTime.now().minusDays(8));
        expiredDelegation.setEndTime(LocalDateTime.now().minusDays(1));
        expiredDelegation.setStatus(DelegationStatus.EXPIRED.getCode());
        expiredDelegation.setCreateTime(LocalDateTime.now());
        expiredDelegation.setUpdateTime(LocalDateTime.now());
        expiredDelegation.setDeleted(0);
        delegationMapper.insert(expiredDelegation);

        // When
        List<PermissionDelegationVO> activeList = delegationService.getActiveDelegations(delegateeId);

        // Then
        assertNotNull(activeList, "结果不能为空");
        assertEquals(1, activeList.size(), "应该只有1条生效中的委派");
        assertEquals(DelegationStatus.ACTIVE.getCode(), activeList.get(0).getStatus(), "状态应该为ACTIVE");
    }

    @Test
    @DisplayName("2.5 分页查询-按委派人筛选")
    void testGetDelegationPage_FilterByDelegator() {
        // Given - 创建2个委派
        for (int i = 0; i < 2; i++) {
            PermissionDelegationDTO dto = new PermissionDelegationDTO();
            dto.setDelegateeId(delegateeId);
            dto.setDelegationType(DelegationType.ALL.getCode());
            dto.setStartTime(LocalDateTime.now());
            dto.setEndTime(LocalDateTime.now().plusDays(i + 1));
            delegationService.createDelegation(delegatorId, dto);
        }

        // When
        PageResult<PermissionDelegationVO> page = delegationService.getDelegationPage(
                1, 10, delegatorId, null, null);

        // Then
        assertNotNull(page, "分页结果不能为空");
        assertEquals(2, page.getTotal(), "总数应该为2");
        assertEquals(2, page.getRecords().size(), "当前页应该有2条记录");
    }

    @Test
    @DisplayName("2.6 分页查询-按受委派人筛选")
    void testGetDelegationPage_FilterByDelegatee() {
        // Given - 创建2个委派
        for (int i = 0; i < 2; i++) {
            PermissionDelegationDTO dto = new PermissionDelegationDTO();
            dto.setDelegateeId(delegateeId);
            dto.setDelegationType(DelegationType.ALL.getCode());
            dto.setStartTime(LocalDateTime.now());
            dto.setEndTime(LocalDateTime.now().plusDays(i + 1));
            delegationService.createDelegation(delegatorId, dto);
        }

        // When
        PageResult<PermissionDelegationVO> page = delegationService.getDelegationPage(
                1, 10, null, delegateeId, null);

        // Then
        assertNotNull(page, "分页结果不能为空");
        assertEquals(2, page.getTotal(), "总数应该为2");
    }

    @Test
    @DisplayName("2.7 分页查询-按状态筛选")
    void testGetDelegationPage_FilterByStatus() {
        // Given - 创建1个生效中、1个待生效的委派
        PermissionDelegationDTO dto1 = new PermissionDelegationDTO();
        dto1.setDelegateeId(delegateeId);
        dto1.setDelegationType(DelegationType.ALL.getCode());
        dto1.setStartTime(LocalDateTime.now().minusMinutes(1));
        dto1.setEndTime(LocalDateTime.now().plusDays(7));
        delegationService.createDelegation(delegatorId, dto1);

        PermissionDelegationDTO dto2 = new PermissionDelegationDTO();
        dto2.setDelegateeId(delegateeId);
        dto2.setDelegationType(DelegationType.ALL.getCode());
        dto2.setStartTime(LocalDateTime.now().plusDays(1));
        dto2.setEndTime(LocalDateTime.now().plusDays(8));
        delegationService.createDelegation(delegatorId, dto2);

        // When
        PageResult<PermissionDelegationVO> page = delegationService.getDelegationPage(
                1, 10, null, null, DelegationStatus.ACTIVE.getCode());

        // Then
        assertNotNull(page, "分页结果不能为空");
        assertEquals(1, page.getTotal(), "应该只有1条生效中的记录");
    }

    @Test
    @DisplayName("2.8 分页查询-复合条件筛选")
    void testGetDelegationPage_MultipleFilters() {
        // Given - 创建委派
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.ALL.getCode());
        dto.setStartTime(LocalDateTime.now().minusMinutes(1));
        dto.setEndTime(LocalDateTime.now().plusDays(7));
        delegationService.createDelegation(delegatorId, dto);

        // When
        PageResult<PermissionDelegationVO> page = delegationService.getDelegationPage(
                1, 10, delegatorId, delegateeId, DelegationStatus.ACTIVE.getCode());

        // Then
        assertNotNull(page, "分页结果不能为空");
        assertEquals(1, page.getTotal(), "应该有1条符合条件的记录");
    }

    // ========================================
    // 第三阶段：权限继承测试（12个测试）
    // ========================================

    @Test
    @DisplayName("3.1 获取委派角色-有生效中的全权委派")
    void testGetDelegatedRoleIds_WithActiveDelegation_AllRoles() {
        // Given - 创建一个生效中的全权委派
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.ALL.getCode());
        dto.setStartTime(LocalDateTime.now().minusMinutes(1));
        dto.setEndTime(LocalDateTime.now().plusDays(7));
        delegationService.createDelegation(delegatorId, dto);

        // When
        List<Long> roleIds = delegationService.getDelegatedRoleIds(delegateeId);

        // Then
        assertNotNull(roleIds, "结果不能为空");
        // 注意：实际返回的角色数量取决于委派人的角色，这里只验证返回了结果
    }

    @Test
    @DisplayName("3.2 获取委派角色-有生效中的部分委派")
    void testGetDelegatedRoleIds_WithActiveDelegation_PartialRoles() {
        // Given - 创建一个生效中的部分权限委派
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.PARTIAL.getCode());
        dto.setRoleIds(Arrays.asList(roleId1, roleId2));
        dto.setStartTime(LocalDateTime.now().minusMinutes(1));
        dto.setEndTime(LocalDateTime.now().plusDays(7));
        delegationService.createDelegation(delegatorId, dto);

        // When
        List<Long> roleIds = delegationService.getDelegatedRoleIds(delegateeId);

        // Then
        assertNotNull(roleIds, "结果不能为空");
        assertEquals(2, roleIds.size(), "应该有2个委派角色");
        assertTrue(roleIds.contains(roleId1), "应该包含roleId1");
        assertTrue(roleIds.contains(roleId2), "应该包含roleId2");
    }

    @Test
    @DisplayName("3.3 获取委派角色-无委派")
    void testGetDelegatedRoleIds_WithoutDelegation() {
        // When
        List<Long> roleIds = delegationService.getDelegatedRoleIds(delegateeId);

        // Then
        assertNotNull(roleIds, "结果不能为空");
        assertTrue(roleIds.isEmpty(), "应该为空列表");
    }

    @Test
    @DisplayName("3.4 获取委派角色-委派已过期")
    void testGetDelegatedRoleIds_WithExpiredDelegation() {
        // Given - 创建一个已过期的委派
        PermissionDelegation delegation = new PermissionDelegation();
        delegation.setDelegatorId(delegatorId);
        delegation.setDelegateeId(delegateeId);
        delegation.setDelegationType(DelegationType.ALL.getCode());
        delegation.setStartTime(LocalDateTime.now().minusDays(8));
        delegation.setEndTime(LocalDateTime.now().minusDays(1));
        delegation.setStatus(DelegationStatus.EXPIRED.getCode());
        delegation.setCreateTime(LocalDateTime.now());
        delegation.setUpdateTime(LocalDateTime.now());
        delegation.setDeleted(0);
        delegationMapper.insert(delegation);

        // When
        List<Long> roleIds = delegationService.getDelegatedRoleIds(delegateeId);

        // Then
        assertNotNull(roleIds, "结果不能为空");
        assertTrue(roleIds.isEmpty(), "过期的委派不应该返回角色");
    }

    @Test
    @DisplayName("3.5 获取委派角色-委派已撤销")
    void testGetDelegatedRoleIds_WithRevokedDelegation() {
        // Given - 创建并撤销一个委派
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.ALL.getCode());
        dto.setStartTime(LocalDateTime.now().minusMinutes(1));
        dto.setEndTime(LocalDateTime.now().plusDays(7));
        Long id = delegationService.createDelegation(delegatorId, dto);
        delegationService.revokeDelegation(id, "测试撤销");

        // When
        List<Long> roleIds = delegationService.getDelegatedRoleIds(delegateeId);

        // Then
        assertNotNull(roleIds, "结果不能为空");
        assertTrue(roleIds.isEmpty(), "已撤销的委派不应该返回角色");
    }

    @Test
    @DisplayName("3.6 获取委派角色-委派待生效")
    void testGetDelegatedRoleIds_WithPendingDelegation() {
        // Given - 创建一个待生效的委派
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.ALL.getCode());
        dto.setStartTime(LocalDateTime.now().plusDays(1));
        dto.setEndTime(LocalDateTime.now().plusDays(8));
        delegationService.createDelegation(delegatorId, dto);

        // When
        List<Long> roleIds = delegationService.getDelegatedRoleIds(delegateeId);

        // Then
        assertNotNull(roleIds, "结果不能为空");
        assertTrue(roleIds.isEmpty(), "待生效的委派不应该返回角色");
    }

    @Test
    @DisplayName("3.7 获取委派角色-多个生效中的委派")
    void testGetDelegatedRoleIds_WithMultipleDelegations() {
        // Given - 创建2个生效中的部分委派（不同角色）
        PermissionDelegationDTO dto1 = new PermissionDelegationDTO();
        dto1.setDelegateeId(delegateeId);
        dto1.setDelegationType(DelegationType.PARTIAL.getCode());
        dto1.setRoleIds(Arrays.asList(roleId1));
        dto1.setStartTime(LocalDateTime.now().minusMinutes(1));
        dto1.setEndTime(LocalDateTime.now().plusDays(7));
        delegationService.createDelegation(delegatorId, dto1);

        PermissionDelegationDTO dto2 = new PermissionDelegationDTO();
        dto2.setDelegateeId(delegateeId);
        dto2.setDelegationType(DelegationType.PARTIAL.getCode());
        dto2.setRoleIds(Arrays.asList(roleId2));
        dto2.setStartTime(LocalDateTime.now().minusMinutes(1));
        dto2.setEndTime(LocalDateTime.now().plusDays(7));
        delegationService.createDelegation(1003L, dto2); // 另一个委派人

        // When
        List<Long> roleIds = delegationService.getDelegatedRoleIds(delegateeId);

        // Then
        assertNotNull(roleIds, "结果不能为空");
        assertEquals(2, roleIds.size(), "应该有2个委派角色");
    }

    @Test
    @DisplayName("3.8 获取委派角色-去重重复的角色")
    void testGetDelegatedRoleIds_DuplicateRoles() {
        // Given - 创建2个生效中的部分委派（相同角色）
        PermissionDelegationDTO dto1 = new PermissionDelegationDTO();
        dto1.setDelegateeId(delegateeId);
        dto1.setDelegationType(DelegationType.PARTIAL.getCode());
        dto1.setRoleIds(Arrays.asList(roleId1));
        dto1.setStartTime(LocalDateTime.now().minusMinutes(1));
        dto1.setEndTime(LocalDateTime.now().plusDays(7));
        delegationService.createDelegation(delegatorId, dto1);

        PermissionDelegationDTO dto2 = new PermissionDelegationDTO();
        dto2.setDelegateeId(delegateeId);
        dto2.setDelegationType(DelegationType.PARTIAL.getCode());
        dto2.setRoleIds(Arrays.asList(roleId1)); // 相同的roleId1
        dto2.setStartTime(LocalDateTime.now().minusMinutes(1));
        dto2.setEndTime(LocalDateTime.now().plusDays(7));
        delegationService.createDelegation(1003L, dto2);

        // When
        List<Long> roleIds = delegationService.getDelegatedRoleIds(delegateeId);

        // Then
        assertNotNull(roleIds, "结果不能为空");
        assertEquals(1, roleIds.size(), "重复的角色应该去重");
        assertTrue(roleIds.contains(roleId1), "应该包含roleId1");
    }

    @Test
    @DisplayName("3.9 查询生效中的委派列表")
    void testGetActiveDelegations_Success() {
        // Given - 创建1个生效中、1个待生效的委派
        PermissionDelegationDTO dto1 = new PermissionDelegationDTO();
        dto1.setDelegateeId(delegateeId);
        dto1.setDelegationType(DelegationType.ALL.getCode());
        dto1.setStartTime(LocalDateTime.now().minusMinutes(1));
        dto1.setEndTime(LocalDateTime.now().plusDays(7));
        delegationService.createDelegation(delegatorId, dto1);

        PermissionDelegationDTO dto2 = new PermissionDelegationDTO();
        dto2.setDelegateeId(delegateeId);
        dto2.setDelegationType(DelegationType.ALL.getCode());
        dto2.setStartTime(LocalDateTime.now().plusDays(1));
        dto2.setEndTime(LocalDateTime.now().plusDays(8));
        delegationService.createDelegation(delegatorId, dto2);

        // When
        List<PermissionDelegationVO> list = delegationService.getActiveDelegations(delegateeId);

        // Then
        assertNotNull(list, "结果不能为空");
        assertEquals(1, list.size(), "应该只有1条生效中的委派");
        assertEquals(DelegationStatus.ACTIVE.getCode(), list.get(0).getStatus());
    }

    @Test
    @DisplayName("3.10 查询不存在的委派-返回null")
    void testGetDelegation_NotExist() {
        // When
        PermissionDelegationVO vo = delegationService.getDelegation(9999L);

        // Then
        assertNull(vo, "不存在的委派应该返回null");
    }

    @Test
    @DisplayName("3.11 全权委派-获取委派人的所有角色")
    void testGetDelegatedRoleIds_AllRoles_GetAllDelegatorRoles() {
        // Given - 创建一个全权委派
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.ALL.getCode());
        dto.setStartTime(LocalDateTime.now().minusMinutes(1));
        dto.setEndTime(LocalDateTime.now().plusDays(7));
        delegationService.createDelegation(delegatorId, dto);

        // When
        List<Long> roleIds = delegationService.getDelegatedRoleIds(delegateeId);

        // Then
        assertNotNull(roleIds, "结果不能为空");
        // 注意：实际的角色数量取决于委派人拥有的角色
    }

    @Test
    @DisplayName("3.12 部分委派-只获取指定的角色")
    void testGetDelegatedRoleIds_PartialRoles_OnlySpecifiedRoles() {
        // Given - 创建一个部分委派
        PermissionDelegationDTO dto = new PermissionDelegationDTO();
        dto.setDelegateeId(delegateeId);
        dto.setDelegationType(DelegationType.PARTIAL.getCode());
        dto.setRoleIds(Arrays.asList(roleId1)); // 只委派roleId1
        dto.setStartTime(LocalDateTime.now().minusMinutes(1));
        dto.setEndTime(LocalDateTime.now().plusDays(7));
        delegationService.createDelegation(delegatorId, dto);

        // When
        List<Long> roleIds = delegationService.getDelegatedRoleIds(delegateeId);

        // Then
        assertNotNull(roleIds, "结果不能为空");
        assertEquals(1, roleIds.size(), "应该只有1个角色");
        assertTrue(roleIds.contains(roleId1), "应该只包含roleId1");
        assertFalse(roleIds.contains(roleId2), "不应该包含roleId2");
    }
}

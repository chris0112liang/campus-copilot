package com.smartcampus.system.service.impl;

import com.smartcampus.common.core.exception.BusinessException;
import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.PositionDTO;
import com.smartcampus.system.service.PositionService;
import com.smartcampus.system.vo.PositionVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 岗位服务测试类 - TDD Test First
 *
 * @author BaSui
 * @date 2025-10-16
 * @description P1-2岗位管理功能测试 - 完整的CRUD + 关联管理测试
 */
@SpringBootTest(classes = com.smartcampus.system.SpringBootTestConfig.class)
@ActiveProfiles("test")
@Transactional
@DisplayName("岗位服务测试")
class PositionServiceImplTest {

    @Autowired
    private PositionService positionService;

    @Autowired
    private com.smartcampus.system.mapper.DepartmentMapper departmentMapper;

    private Long testDepartmentId;     // 测试部门ID
    private Long counselorPositionId;  // 辅导员岗位ID
    private Long headTeacherPositionId; // 班主任岗位ID

    @BeforeEach
    public void setUp() {
        // 1. 创建测试部门（岗位依赖部门）
        com.smartcampus.system.entity.Department testDept = new com.smartcampus.system.entity.Department();
        testDept.setCode("TEST_DEPT_" + System.currentTimeMillis());
        testDept.setName("测试部门");
        testDept.setType("DEPARTMENT");
        testDept.setParentId(0L);
        testDept.setStatus(1);
        testDept.setSortOrder(1);
        testDept.setDeleted(0);
        testDept.setCreateTime(java.time.LocalDateTime.now());
        testDept.setUpdateTime(java.time.LocalDateTime.now());
        departmentMapper.insert(testDept);
        testDepartmentId = testDept.getId();

        // 2. 创建测试数据：辅导员岗位
        PositionDTO counselor = new PositionDTO();
        counselor.setName("辅导员");
        counselor.setCode("COUNSELOR");
        counselor.setDescription("负责学生思想政治教育、日常管理等工作");
        counselor.setDepartmentId(testDepartmentId); // 使用动态创建的部门
        counselor.setSortOrder(1);
        counselor.setStatus(1);
        counselorPositionId = positionService.createPosition(counselor);

        // 3. 创建测试数据：班主任岗位
        PositionDTO headTeacher = new PositionDTO();
        headTeacher.setName("班主任");
        headTeacher.setCode("HEAD_TEACHER");
        headTeacher.setDescription("负责班级日常管理、学生成绩跟踪等工作");
        headTeacher.setDepartmentId(testDepartmentId);
        headTeacher.setSortOrder(2);
        headTeacher.setStatus(1);
        headTeacherPositionId = positionService.createPosition(headTeacher);
    }

    // ========== 基本CRUD测试 ==========

    @Test
    @DisplayName("1.1 创建岗位-成功")
    void testCreatePosition_Success() {
        PositionDTO dto = new PositionDTO();
        dto.setName("教研室主任");
        dto.setCode("TEACHING_DIRECTOR");
        dto.setDescription("负责教研室工作");
        dto.setDepartmentId(testDepartmentId);
        dto.setSortOrder(3);
        dto.setStatus(1);

        Long id = positionService.createPosition(dto);

        assertNotNull(id, "创建岗位应该返回ID");
        assertTrue(id > 0, "岗位ID应该大于0");

        // 验证创建成功
        PositionVO vo = positionService.getPosition(id);
        assertEquals("教研室主任", vo.getName());
        assertEquals("TEACHING_DIRECTOR", vo.getCode());
    }

    @Test
    @DisplayName("1.2 创建岗位-编码重复失败")
    void testCreatePosition_DuplicateCode_Failure() {
        // 先创建一个岗位
        String duplicateCode = "DUPLICATE_CODE_" + System.currentTimeMillis();
        PositionDTO dto1 = new PositionDTO();
        dto1.setName("测试岗位1");
        dto1.setCode(duplicateCode);
        dto1.setDescription("测试重复编码");
        dto1.setDepartmentId(testDepartmentId);
        dto1.setSortOrder(4);
        dto1.setStatus(1);
        positionService.createPosition(dto1);

        // 尝试创建另一个相同编码的岗位（应该失败）
        PositionDTO dto2 = new PositionDTO();
        dto2.setName("测试岗位2");
        dto2.setCode(duplicateCode); // 使用相同的编码
        dto2.setDescription("测试重复编码");
        dto2.setDepartmentId(testDepartmentId);
        dto2.setSortOrder(5);
        dto2.setStatus(1);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> positionService.createPosition(dto2));
        assertTrue(ex.getMessage().contains("编码已存在"),
                "应该提示编码已存在");
    }

    @Test
    @DisplayName("1.3 创建岗位-部门不存在失败")
    void testCreatePosition_DepartmentNotExist_Failure() {
        PositionDTO dto = new PositionDTO();
        dto.setName("测试岗位");
        dto.setCode("TEST_POSITION");
        dto.setDescription("测试");
        dto.setDepartmentId(999999L); // 不存在的部门
        dto.setSortOrder(1);
        dto.setStatus(1);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> positionService.createPosition(dto));
        assertTrue(ex.getMessage().contains("部门不存在"),
                "应该提示部门不存在");
    }

    @Test
    @DisplayName("2.1 更新岗位-成功")
    void testUpdatePosition_Success() {
        PositionDTO dto = new PositionDTO();
        dto.setId(counselorPositionId);
        dto.setName("辅导员（高级）");
        dto.setDescription("高级辅导员，负责更复杂的学生工作");
        dto.setSortOrder(1);
        dto.setStatus(1);

        assertDoesNotThrow(() -> positionService.updatePosition(dto));

        PositionVO vo = positionService.getPosition(counselorPositionId);
        assertEquals("辅导员（高级）", vo.getName());
        assertEquals("高级辅导员，负责更复杂的学生工作", vo.getDescription());
    }

    @Test
    @DisplayName("2.2 更新岗位-编码重复失败")
    void testUpdatePosition_DuplicateCode_Failure() {
        PositionDTO dto = new PositionDTO();
        dto.setId(counselorPositionId);
        dto.setCode("HEAD_TEACHER"); // 尝试改成班主任的编码（重复）
        dto.setName("辅导员");
        dto.setStatus(1);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> positionService.updatePosition(dto));
        assertTrue(ex.getMessage().contains("编码已存在"));
    }

    @Test
    @DisplayName("3.1 查询岗位-成功")
    void testGetPosition_Success() {
        PositionVO vo = positionService.getPosition(counselorPositionId);

        assertNotNull(vo);
        assertEquals("辅导员", vo.getName());
        assertEquals("COUNSELOR", vo.getCode());
        assertEquals(testDepartmentId, vo.getDepartmentId());
        assertNotNull(vo.getDepartmentName(), "应该包含部门名称");
    }

    @Test
    @DisplayName("3.2 查询岗位-不存在")
    void testGetPosition_NotExist() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> positionService.getPosition(999999L));
        assertTrue(ex.getMessage().contains("岗位不存在"));
    }

    @Test
    @DisplayName("4.1 删除岗位-成功")
    void testDeletePosition_Success() {
        // 创建一个新岗位用于删除
        PositionDTO dto = new PositionDTO();
        dto.setName("临时岗位");
        dto.setCode("TEMP_POSITION");
        dto.setDescription("临时测试岗位");
        dto.setDepartmentId(testDepartmentId);
        dto.setSortOrder(99);
        dto.setStatus(1);
        Long tempId = positionService.createPosition(dto);

        // 删除岗位
        assertDoesNotThrow(() -> positionService.deletePosition(tempId));

        // 验证删除成功
        BusinessException ex = assertThrows(BusinessException.class,
                () -> positionService.getPosition(tempId));
        assertTrue(ex.getMessage().contains("岗位不存在"));
    }

    @Test
    @DisplayName("4.2 删除岗位-有关联用户失败")
    void testDeletePosition_HasUsers_Failure() {
        // 先给辅导员岗位分配用户
        positionService.assignUserToPosition(counselorPositionId, 1001L); // 预置用户ID

        // 尝试删除
        BusinessException ex = assertThrows(BusinessException.class,
                () -> positionService.deletePosition(counselorPositionId));
        assertTrue(ex.getMessage().contains("存在关联用户"),
                "应该提示存在关联用户");
    }

    // ========== 分页查询测试 ==========

    @Test
    @DisplayName("5.1 分页查询-按名称搜索")
    void testGetPositionPage_ByName() {
        PageResult<PositionVO> result = positionService.getPositionPage(
                1, 10, "辅导员", null, null);

        assertNotNull(result);
        assertTrue(result.getTotal() >= 1, "至少应该有1个辅导员岗位");
        assertTrue(result.getRecords().stream()
                        .anyMatch(p -> p.getName().contains("辅导员")),
                "结果应该包含辅导员");
    }

    @Test
    @DisplayName("5.2 分页查询-按部门筛选")
    void testGetPositionPage_ByDepartment() {
        PageResult<PositionVO> result = positionService.getPositionPage(
                1, 10, null, testDepartmentId, null);

        assertNotNull(result);
        assertTrue(result.getTotal() >= 2, "测试部门至少有2个岗位");
        assertTrue(result.getRecords().stream()
                        .allMatch(p -> p.getDepartmentId().equals(testDepartmentId)),
                "所有结果都应该属于测试部门");
    }

    @Test
    @DisplayName("5.3 分页查询-按状态筛选")
    void testGetPositionPage_ByStatus() {
        // 先禁用一个岗位
        PositionDTO dto = new PositionDTO();
        dto.setId(headTeacherPositionId);
        dto.setStatus(0); // 禁用
        positionService.updatePosition(dto);

        // 查询启用的岗位
        PageResult<PositionVO> result = positionService.getPositionPage(
                1, 10, null, null, 1);

        assertNotNull(result);
        assertTrue(result.getRecords().stream()
                        .allMatch(p -> p.getStatus() == 1),
                "所有结果都应该是启用状态");
    }

    // ========== 岗位-角色关联测试 ==========

    @Test
    @DisplayName("6.1 分配角色到岗位-成功")
    void testAssignRoleToPosition_Success() {
        // 假设角色ID: 1=系统管理员, 2=教师
        List<Long> roleIds = Arrays.asList(2L, 3L);

        assertDoesNotThrow(() ->
                positionService.assignRolesToPosition(counselorPositionId, roleIds));

        // 验证关联成功
        List<Long> assignedRoles = positionService.getPositionRoleIds(counselorPositionId);
        assertEquals(2, assignedRoles.size());
        assertTrue(assignedRoles.containsAll(roleIds));
    }

    @Test
    @DisplayName("6.2 移除岗位的角色-成功")
    void testRemoveRoleFromPosition_Success() {
        // 先分配角色
        positionService.assignRolesToPosition(counselorPositionId, Arrays.asList(2L, 3L));

        // 移除一个角色
        assertDoesNotThrow(() ->
                positionService.removeRoleFromPosition(counselorPositionId, 2L));

        // 验证移除成功
        List<Long> remainingRoles = positionService.getPositionRoleIds(counselorPositionId);
        assertEquals(1, remainingRoles.size());
        assertTrue(remainingRoles.contains(3L));
        assertFalse(remainingRoles.contains(2L));
    }

    @Test
    @DisplayName("6.3 清空岗位的所有角色-成功")
    void testClearPositionRoles_Success() {
        // 先分配角色
        positionService.assignRolesToPosition(counselorPositionId, Arrays.asList(2L, 3L));

        // 清空角色
        assertDoesNotThrow(() ->
                positionService.clearPositionRoles(counselorPositionId));

        // 验证清空成功
        List<Long> roles = positionService.getPositionRoleIds(counselorPositionId);
        assertTrue(roles.isEmpty(), "角色列表应该为空");
    }

    // ========== 岗位-用户关联测试 ==========

    @Test
    @DisplayName("7.1 分配用户到岗位-成功")
    void testAssignUserToPosition_Success() {
        assertDoesNotThrow(() ->
                positionService.assignUserToPosition(counselorPositionId, 1001L));

        // 验证关联成功
        List<Long> userIds = positionService.getPositionUserIds(counselorPositionId);
        assertTrue(userIds.contains(1001L), "应该包含用户ID=1001");
    }

    @Test
    @DisplayName("7.2 移除岗位的用户-成功")
    void testRemoveUserFromPosition_Success() {
        // 先分配用户
        positionService.assignUserToPosition(counselorPositionId, 1001L);
        positionService.assignUserToPosition(counselorPositionId, 1002L);

        // 移除一个用户
        assertDoesNotThrow(() ->
                positionService.removeUserFromPosition(counselorPositionId, 1001L));

        // 验证移除成功
        List<Long> userIds = positionService.getPositionUserIds(counselorPositionId);
        assertFalse(userIds.contains(1001L), "不应该包含用户ID=1001");
        assertTrue(userIds.contains(1002L), "应该包含用户ID=1002");
    }

    @Test
    @DisplayName("7.3 批量分配用户到岗位-成功")
    void testBatchAssignUsersToPosition_Success() {
        List<Long> userIds = Arrays.asList(1001L, 1002L, 1003L);

        assertDoesNotThrow(() ->
                positionService.batchAssignUsersToPosition(counselorPositionId, userIds));

        // 验证批量分配成功
        List<Long> assignedUsers = positionService.getPositionUserIds(counselorPositionId);
        assertEquals(3, assignedUsers.size());
        assertTrue(assignedUsers.containsAll(userIds));
    }

    @Test
    @DisplayName("7.4 查询用户的岗位列表-成功")
    void testGetUserPositions_Success() {
        // 给用户分配多个岗位
        positionService.assignUserToPosition(counselorPositionId, 1001L);
        positionService.assignUserToPosition(headTeacherPositionId, 1001L);

        // 查询用户的岗位
        List<PositionVO> positions = positionService.getUserPositions(1001L);

        assertNotNull(positions);
        assertEquals(2, positions.size(), "用户应该有2个岗位");
        assertTrue(positions.stream().anyMatch(p -> p.getName().equals("辅导员")));
        assertTrue(positions.stream().anyMatch(p -> p.getName().equals("班主任")));
    }

    // ========== 启用/禁用测试 ==========

    @Test
    @DisplayName("8.1 启用岗位-成功")
    void testEnablePosition_Success() {
        // 先禁用岗位
        PositionDTO dto = new PositionDTO();
        dto.setId(counselorPositionId);
        dto.setStatus(0);
        positionService.updatePosition(dto);

        // 启用岗位
        assertDoesNotThrow(() -> positionService.enablePosition(counselorPositionId));

        // 验证启用成功
        PositionVO vo = positionService.getPosition(counselorPositionId);
        assertEquals(1, vo.getStatus());
    }

    @Test
    @DisplayName("8.2 禁用岗位-成功")
    void testDisablePosition_Success() {
        assertDoesNotThrow(() -> positionService.disablePosition(counselorPositionId));

        // 验证禁用成功
        PositionVO vo = positionService.getPosition(counselorPositionId);
        assertEquals(0, vo.getStatus());
    }

    // ========== 综合查询测试 ==========

    @Test
    @DisplayName("9.1 查询部门的所有岗位-成功")
    void testGetDepartmentPositions_Success() {
        List<PositionVO> positions = positionService.getDepartmentPositions(testDepartmentId);

        assertNotNull(positions);
        assertTrue(positions.size() >= 2, "测试部门至少有2个岗位");
        assertTrue(positions.stream().allMatch(p -> p.getDepartmentId().equals(testDepartmentId)));
    }

    @Test
    @DisplayName("9.2 查询岗位的用户数量-成功")
    void testGetPositionUserCount_Success() {
        // 分配3个用户
        positionService.batchAssignUsersToPosition(
                counselorPositionId, Arrays.asList(1001L, 1002L, 1003L));

        Long count = positionService.getPositionUserCount(counselorPositionId);
        assertEquals(3L, count, "辅导员岗位应该有3个用户");
    }
}

package com.smartcampus.system.service;

import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.PositionDTO;
import com.smartcampus.system.vo.PositionVO;

import java.util.List;

/**
 * 岗位服务接口
 *
 * @author BaSui
 * @date 2025-10-16
 * @description P1-2岗位管理功能 - 完整的CRUD + 关联管理
 */
public interface PositionService {

    // ========== 基本CRUD操作 ==========

    /**
     * 创建岗位
     */
    Long createPosition(PositionDTO dto);

    /**
     * 更新岗位
     */
    void updatePosition(PositionDTO dto);

    /**
     * 删除岗位（逻辑删除）
     */
    void deletePosition(Long id);

    /**
     * 查询岗位详情
     */
    PositionVO getPosition(Long id);

    /**
     * 分页查询岗位列表
     * @param page 页码
     * @param size 每页大小
     * @param name 岗位名称（模糊搜索）
     * @param departmentId 部门ID
     * @param status 状态
     */
    PageResult<PositionVO> getPositionPage(Integer page, Integer size,
                                            String name, Long departmentId, Integer status);

    // ========== 岗位-角色关联管理 ==========

    /**
     * 分配角色到岗位（批量）
     */
    void assignRolesToPosition(Long positionId, List<Long> roleIds);

    /**
     * 移除岗位的某个角色
     */
    void removeRoleFromPosition(Long positionId, Long roleId);

    /**
     * 清空岗位的所有角色
     */
    void clearPositionRoles(Long positionId);

    /**
     * 查询岗位的角色ID列表
     */
    List<Long> getPositionRoleIds(Long positionId);

    // ========== 岗位-用户关联管理 ==========

    /**
     * 分配用户到岗位（单个）
     */
    void assignUserToPosition(Long positionId, Long userId);

    /**
     * 批量分配用户到岗位
     */
    void batchAssignUsersToPosition(Long positionId, List<Long> userIds);

    /**
     * 移除岗位的某个用户
     */
    void removeUserFromPosition(Long positionId, Long userId);

    /**
     * 查询岗位的用户ID列表
     */
    List<Long> getPositionUserIds(Long positionId);

    /**
     * 查询用户的岗位列表
     */
    List<PositionVO> getUserPositions(Long userId);

    // ========== 启用/禁用操作 ==========

    /**
     * 启用岗位
     */
    void enablePosition(Long id);

    /**
     * 禁用岗位
     */
    void disablePosition(Long id);

    // ========== 综合查询 ==========

    /**
     * 查询部门的所有岗位
     */
    List<PositionVO> getDepartmentPositions(Long departmentId);

    /**
     * 查询岗位的用户数量
     */
    Long getPositionUserCount(Long positionId);
}

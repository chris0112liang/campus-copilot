package com.smartcampus.system.service;

import com.smartcampus.common.model.dto.response.PageResult;
import com.smartcampus.system.dto.PermissionDelegationDTO;
import com.smartcampus.system.vo.PermissionDelegationVO;

import java.util.List;

/**
 * 权限委派服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 */
public interface PermissionDelegationService {
    
    /**
     * 创建权限委派
     *
     * @param delegatorId 委派人ID
     * @param dto 委派信息
     * @return 委派ID
     */
    Long createDelegation(Long delegatorId, PermissionDelegationDTO dto);
    
    /**
     * 撤销权限委派
     *
     * @param id 委派ID
     * @param reason 撤销原因
     */
    void revokeDelegation(Long id, String reason);
    
    /**
     * 查询委派详情
     *
     * @param id 委派ID
     * @return 委派详情
     */
    PermissionDelegationVO getDelegation(Long id);
    
    /**
     * 查询我委派出去的权限
     *
     * @param delegatorId 委派人ID
     * @return 委派列表
     */
    List<PermissionDelegationVO> getMyDelegations(Long delegatorId);
    
    /**
     * 查询别人委派给我的权限
     *
     * @param delegateeId 受委派人ID
     * @return 委派列表
     */
    List<PermissionDelegationVO> getReceivedDelegations(Long delegateeId);
    
    /**
     * 分页查询委派记录
     *
     * @param page 页码
     * @param size 每页大小
     * @param delegatorId 委派人ID（可选）
     * @param delegateeId 受委派人ID（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    PageResult<PermissionDelegationVO> getDelegationPage(Integer page, Integer size,
                                                          Long delegatorId, Long delegateeId, String status);
    
    /**
     * 获取用户通过委派获得的角色ID列表
     *
     * @param userId 用户ID
     * @return 委派角色ID列表
     */
    List<Long> getDelegatedRoleIds(Long userId);
    
    /**
     * 查询用户当前生效的委派（作为受委派人）
     *
     * @param delegateeId 受委派人ID
     * @return 生效的委派列表
     */
    List<PermissionDelegationVO> getActiveDelegations(Long delegateeId);
}

package com.smartcampus.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.system.entity.PermissionDelegation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 权限委派Mapper
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Mapper
public interface PermissionDelegationMapper extends BaseMapper<PermissionDelegation> {
    
    /**
     * 查询用户作为委派人的委派记录
     *
     * @param delegatorId 委派人ID
     * @return 委派记录列表
     */
    List<PermissionDelegation> selectByDelegatorId(@Param("delegatorId") Long delegatorId);
    
    /**
     * 查询用户作为受委派人的委派记录
     *
     * @param delegateeId 受委派人ID
     * @return 委派记录列表
     */
    List<PermissionDelegation> selectByDelegateeId(@Param("delegateeId") Long delegateeId);
    
    /**
     * 查询用户当前生效的委派（作为受委派人）
     * 条件：status=ACTIVE 且 当前时间在开始和结束时间之间
     *
     * @param delegateeId 受委派人ID
     * @return 生效的委派记录列表
     */
    List<PermissionDelegation> selectActiveDelegations(@Param("delegateeId") Long delegateeId);
}

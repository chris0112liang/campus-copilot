package com.smartcampus.edu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartcampus.edu.entity.ApproverConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 审批人配置Mapper接口
 *
 * @author BaSui
 * @date 2025-10-23
 * @description 审批人配置数据访问层
 */
@Mapper
public interface ApproverConfigMapper extends BaseMapper<ApproverConfig> {

    /**
     * 根据用户ID和审批级别查询审批人配置
     *
     * @param userId 用户ID
     * @param approvalLevel 审批级别（1=系主任，2=教务处）
     * @return 审批人配置列表
     */
    List<ApproverConfig> selectByUserIdAndLevel(@Param("userId") Long userId,
                                                 @Param("approvalLevel") Integer approvalLevel);

    /**
     * 根据用户ID查询所有启用的审批人配置
     *
     * @param userId 用户ID
     * @return 审批人配置列表
     */
    List<ApproverConfig> selectActiveByUserId(@Param("userId") Long userId);

    /**
     * 根据审批级别查询所有启用的审批人配置
     *
     * @param approvalLevel 审批级别
     * @return 审批人配置列表
     */
    List<ApproverConfig> selectActiveByLevel(@Param("approvalLevel") Integer approvalLevel);
}

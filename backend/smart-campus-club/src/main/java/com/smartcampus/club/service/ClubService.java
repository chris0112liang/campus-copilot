package com.smartcampus.club.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.Club;

/**
 * 社团服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 社团注册管理服务（申请/审批/年审/信息维护）
 */
public interface ClubService {

    /**
     * 创建社团申请
     *
     * @param club 社团信息
     * @return 是否成功
     */
    boolean createClub(Club club);

    /**
     * 审批社团
     *
     * @param clubId       社团ID
     * @param approved     是否通过
     * @param rejectReason 驳回原因（不通过时必填）
     * @return 是否成功
     */
    boolean approveClub(Long clubId, boolean approved, String rejectReason);

    /**
     * 社团年审
     *
     * @param clubId       社团ID
     * @param passed       是否通过
     * @param rejectReason 不通过原因
     * @return 是否成功
     */
    boolean annualReview(Long clubId, boolean passed, String rejectReason);

    /**
     * 更新社团信息
     *
     * @param clubId     社团ID
     * @param updateData 更新数据
     * @return 是否成功
     */
    boolean updateClub(Long clubId, Club updateData);

    /**
     * 注销社团
     *
     * @param clubId 社团ID
     * @param reason 注销原因
     * @return 是否成功
     */
    boolean deactivateClub(Long clubId, String reason);

    /**
     * 分页查询社团列表
     *
     * @param page      分页参数
     * @param clubLevel 社团级别（可选）
     * @param clubType  社团类型（可选）
     * @param status    社团状态（可选）
     * @return 分页结果
     */
    Page<Club> listClubs(Page<Club> page, Integer clubLevel, Integer clubType, Integer status);

    /**
     * 查询社团详情
     *
     * @param clubId 社团ID
     * @return 社团信息
     */
    Club getClubById(Long clubId);
}

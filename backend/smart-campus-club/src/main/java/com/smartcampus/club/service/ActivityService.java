package com.smartcampus.club.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.Activity;

/**
 * 活动服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动发布管理服务（创建/审批/取消/信息维护）
 */
public interface ActivityService {

    /**
     * 创建活动
     *
     * @param activity 活动信息
     * @return 是否成功
     */
    boolean createActivity(Activity activity);

    /**
     * 审批活动
     *
     * @param activityId   活动ID
     * @param approved     是否通过
     * @param rejectReason 驳回原因（不通过时必填）
     * @return 是否成功
     */
    boolean approveActivity(Long activityId, boolean approved, String rejectReason);

    /**
     * 取消活动
     *
     * @param activityId 活动ID
     * @param reason     取消原因
     * @return 是否成功
     */
    boolean cancelActivity(Long activityId, String reason);

    /**
     * 结束活动
     *
     * @param activityId 活动ID
     * @return 是否成功
     */
    boolean endActivity(Long activityId);

    /**
     * 更新活动信息
     *
     * @param activityId 活动ID
     * @param updateData 更新数据
     * @return 是否成功
     */
    boolean updateActivity(Long activityId, Activity updateData);

    /**
     * 分页查询活动列表
     *
     * @param page         分页参数
     * @param clubId       社团ID（可选）
     * @param activityType 活动类型（可选）
     * @param status       活动状态（可选）
     * @return 分页结果
     */
    Page<Activity> listActivities(Page<Activity> page, Long clubId, Integer activityType, Integer status);

    /**
     * 查询活动详情
     *
     * @param activityId 活动ID
     * @return 活动信息
     */
    Activity getActivityById(Long activityId);
}

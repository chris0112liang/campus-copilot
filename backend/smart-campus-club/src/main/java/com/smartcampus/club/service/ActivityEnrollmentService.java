package com.smartcampus.club.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartcampus.club.entity.ActivityEnrollment;

import java.util.List;

/**
 * 活动报名服务接口
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 活动报名管理服务（报名/审核/取消）
 */
public interface ActivityEnrollmentService {

    /**
     * 学生报名活动
     *
     * @param enrollment 报名信息
     * @return 是否成功
     */
    boolean enrollActivity(ActivityEnrollment enrollment);

    /**
     * 审核报名
     *
     * @param enrollmentId 报名ID
     * @param approved     是否通过
     * @param rejectReason 拒绝原因（不通过时必填）
     * @return 是否成功
     */
    boolean approveEnrollment(Long enrollmentId, boolean approved, String rejectReason);

    /**
     * 学生取消报名
     *
     * @param enrollmentId 报名ID
     * @param studentId    学生ID
     * @return 是否成功
     */
    boolean cancelEnrollment(Long enrollmentId, Long studentId);

    /**
     * 查询学生报名记录
     *
     * @param studentId 学生ID
     * @return 报名记录列表
     */
    List<ActivityEnrollment> listStudentEnrollments(Long studentId);

    /**
     * 分页查询活动报名名单
     *
     * @param page       分页参数
     * @param activityId 活动ID
     * @return 分页结果
     */
    Page<ActivityEnrollment> listActivityEnrollments(Page<ActivityEnrollment> page, Long activityId);

    /**
     * 分页查询待审核报名
     *
     * @param page 分页参数
     * @return 分页结果
     */
    Page<ActivityEnrollment> listPendingEnrollments(Page<ActivityEnrollment> page);

    /**
     * 统计活动报名人数
     *
     * @param activityId 活动ID
     * @return 报名人数
     */
    int countActivityEnrollments(Long activityId);
}

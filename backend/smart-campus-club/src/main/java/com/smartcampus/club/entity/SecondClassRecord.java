package com.smartcampus.club.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 第二课堂记录实体类
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 第二课堂活动记录，包括学生获得的学分、活动信息等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("second_class_record")
public class SecondClassRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 活动ID
     */
    private Long activityId;

    /**
     * 活动名称
     */
    private String activityName;

    /**
     * 活动类型（1-讲座，2-竞赛，3-文艺，4-体育，5-志愿服务）
     *
     * @see com.smartcampus.club.enums.ActivityType
     */
    private Integer activityType;

    /**
     * 获得学分
     */
    private Integer credit;

    /**
     * 获得时间
     */
    private LocalDateTime earnedTime;

    /**
     * 学期
     */
    private Integer semester;

    /**
     * 学年
     */
    private Integer academicYear;

    /**
     * 备注
     */
    private String remark;
}

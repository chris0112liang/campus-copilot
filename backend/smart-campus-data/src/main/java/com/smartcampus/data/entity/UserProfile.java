package com.smartcampus.data.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户画像实体（学生/教师）
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 用户的综合画像数据，包含学习能力、行为特征、兴趣偏好等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("data_user_profile")
public class UserProfile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户类型（STUDENT-学生，TEACHER-教师）
     */
    private String userType;

    /**
     * 学习能力评分（0-100）
     */
    private BigDecimal learningAbility;

    /**
     * 自律性评分（0-100）
     */
    private BigDecimal selfDiscipline;

    /**
     * 活跃度评分（0-100）
     */
    private BigDecimal activityScore;

    /**
     * 社交能力评分（0-100）
     */
    private BigDecimal socialScore;

    /**
     * 兴趣标签（JSON数组，如["编程","数学","体育"]）
     */
    private String interestTags;

    /**
     * 行为特征（JSON格式，记录各种行为模式）
     */
    private String behaviorFeatures;

    /**
     * 学习风格（VISUAL-视觉型，AUDITORY-听觉型，KINESTHETIC-动觉型，READING-阅读型）
     */
    private String learningStyle;

    /**
     * 消费习惯（JSON格式）
     */
    private String consumptionHabits;

    /**
     * 推荐课程列表（JSON数组）
     */
    private String recommendedCourses;

    /**
     * 相似用户列表（JSON数组，存储用户ID）
     */
    private String similarUsers;

    /**
     * 画像更新时间
     */
    private LocalDateTime profileUpdateTime;

    /**
     * 数据来源（CALCULATED-计算得出，MANUAL-手动录入，AI-AI分析）
     */
    private String dataSource;
}

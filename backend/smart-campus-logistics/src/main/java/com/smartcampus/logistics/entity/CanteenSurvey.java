package com.smartcampus.logistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 食堂满意度调查实体
 *
 * @author BaSui
 * @date 2025-10-19
 */
@Data
@TableName("canteen_survey")
public class CanteenSurvey {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    private LocalDate surveyDate;
    private Integer foodRating;
    private Integer serviceRating;
    private Integer hygieneRating;
    private Integer overallRating;
    private String suggestion;
    private LocalDateTime createdAt;
}

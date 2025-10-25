package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 选课记录实体
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 表示学生的选课记录，记录学生选课、退选的状态和时间
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_enrollment")
public class Enrollment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学期（如 "2025-1"）
     */
    private String semester;

    /**
     * 选课状态（0-待审核，1-已选中，2-已退选）
     */
    private Integer status;

    /**
     * 选课时间
     */
    private LocalDateTime enrollTime;

    /**
     * 退选时间
     */
    private LocalDateTime withdrawTime;

    /**
     * 备注
     */
    private String remark;
}

package com.smartcampus.edu.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 教师评价DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于学生提交教师评价的数据传输对象
 */
@Data
public class TeacherEvaluationDTO {

    /**
     * 教师ID
     */
    @NotNull(message = "教师ID不能为空")
    private Long teacherId;

    /**
     * 课程ID
     */
    @NotNull(message = "课程ID不能为空")
    private Long courseId;

    /**
     * 总体评分（1-5分）
     */
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分不能低于1分")
    @Max(value = 5, message = "评分不能高于5分")
    private Integer score;

    /**
     * 教学态度评分（1-5分）
     */
    @Min(value = 1, message = "教学态度评分不能低于1分")
    @Max(value = 5, message = "教学态度评分不能高于5分")
    private Integer attitudeScore;

    /**
     * 教学内容评分（1-5分）
     */
    @Min(value = 1, message = "教学内容评分不能低于1分")
    @Max(value = 5, message = "教学内容评分不能高于5分")
    private Integer contentScore;

    /**
     * 教学方法评分（1-5分）
     */
    @Min(value = 1, message = "教学方法评分不能低于1分")
    @Max(value = 5, message = "教学方法评分不能高于5分")
    private Integer methodScore;

    /**
     * 评价内容
     */
    private String comment;

    /**
     * 学期
     */
    @NotNull(message = "学期不能为空")
    private String semester;

    /**
     * 是否匿名（1-匿名，0-实名）
     */
    private Integer anonymous;

    /**
     * 备注
     */
    private String remark;
}

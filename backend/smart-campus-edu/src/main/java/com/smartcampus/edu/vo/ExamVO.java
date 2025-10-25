package com.smartcampus.edu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 考试安排视图对象
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Data
@Schema(description = "考试安排视图对象")
public class ExamVO {

    @Schema(description = "考试ID")
    private Long id;

    @Schema(description = "考试名称")
    private String examName;

    @Schema(description = "课程ID")
    private Long courseId;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "课程代码")
    private String courseCode;

    @Schema(description = "考试类型（1-期中，2-期末，3-补考）")
    private Integer examType;

    @Schema(description = "考试时间")
    private LocalDateTime examTime;

    @Schema(description = "考试时长（分钟）")
    private Integer duration;

    @Schema(description = "考场")
    private String examRoom;

    @Schema(description = "监考老师ID列表（JSON数组格式的字符串）")
    private String invigilators;

    @Schema(description = "考试状态（0-未开始，1-进行中，2-已结束）")
    private Integer status;
}

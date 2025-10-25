package com.smartcampus.edu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 选课记录视图对象
 *
 * @author BaSui
 * @date 2025-10-08
 */
@Data
@Schema(description = "选课记录视图对象")
public class EnrollmentVO {

    @Schema(description = "选课记录ID")
    private Long id;

    @Schema(description = "课程ID")
    private Long courseId;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "课程代码")
    private String courseCode;

    @Schema(description = "学生ID")
    private Long studentId;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "学期")
    private String semester;

    @Schema(description = "选课状态（0-待审核，1-已选中，2-已退选，3-审核不通过）")
    private Integer status;

    @Schema(description = "选课时间")
    private LocalDateTime enrollTime;
}

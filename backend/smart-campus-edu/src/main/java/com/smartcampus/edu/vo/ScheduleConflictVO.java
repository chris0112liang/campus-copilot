package com.smartcampus.edu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 排课冲突检测结果视图对象
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于返回排课冲突检测的详细结果
 */
@Data
@Schema(description = "排课冲突检测结果视图对象")
public class ScheduleConflictVO {

    @Schema(description = "是否存在冲突")
    private Boolean hasConflict;

    @Schema(description = "冲突描述列表")
    private List<String> conflictMessages;

    @Schema(description = "冲突类型（classroom/teacher/student/capacity/time）")
    private List<String> conflictTypes;

    @Schema(description = "检测通过标识")
    private Boolean passed;

    public ScheduleConflictVO(Boolean hasConflict, List<String> conflictMessages) {
        this.hasConflict = hasConflict;
        this.conflictMessages = conflictMessages;
        this.passed = !hasConflict;
        this.conflictTypes = extractConflictTypes(conflictMessages);
    }

    /**
     * 从冲突信息中提取冲突类型
     */
    private List<String> extractConflictTypes(List<String> messages) {
        return messages.stream()
                .map(msg -> {
                    if (msg.contains("教室冲突")) return "classroom";
                    if (msg.contains("教师冲突")) return "teacher";
                    if (msg.contains("学生冲突")) return "student";
                    if (msg.contains("容量")) return "capacity";
                    return "time";
                })
                .distinct()
                .toList();
    }
}

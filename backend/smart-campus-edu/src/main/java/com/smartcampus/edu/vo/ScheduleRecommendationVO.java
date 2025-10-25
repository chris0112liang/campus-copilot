package com.smartcampus.edu.vo;

import com.smartcampus.edu.entity.Classroom;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalTime;

/**
 * 排课推荐方案视图对象
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于返回智能排课推荐的方案
 */
@Data
@Schema(description = "排课推荐方案视图对象")
public class ScheduleRecommendationVO {

    @Schema(description = "推荐教室信息")
    private ClassroomInfo classroom;

    @Schema(description = "星期几（1-7）")
    private Integer weekDay;

    @Schema(description = "星期名称")
    private String weekDayName;

    @Schema(description = "开始周次")
    private Integer startWeek;

    @Schema(description = "结束周次")
    private Integer endWeek;

    @Schema(description = "开始时间")
    private LocalTime startTime;

    @Schema(description = "结束时间")
    private LocalTime endTime;

    @Schema(description = "推荐分数（越高越好）")
    private Integer score;

    @Schema(description = "推荐理由")
    private String reason;

    @Schema(description = "时间段描述")
    private String timeSlotDescription;

    /**
     * 教室信息内部类
     */
    @Data
    @Schema(description = "教室信息")
    public static class ClassroomInfo {
        @Schema(description = "教室ID")
        private Long id;

        @Schema(description = "教室名称")
        private String name;

        @Schema(description = "楼栋")
        private String building;

        @Schema(description = "楼层")
        private Integer floor;

        @Schema(description = "容量")
        private Integer capacity;

        @Schema(description = "教室类型")
        private Integer type;

        @Schema(description = "优先级")
        private Integer priority;

        public static ClassroomInfo fromEntity(Classroom classroom) {
            ClassroomInfo info = new ClassroomInfo();
            info.setId(classroom.getId());
            info.setName(classroom.getName());
            info.setBuilding(classroom.getBuilding());
            info.setFloor(classroom.getFloor());
            info.setCapacity(classroom.getCapacity());
            info.setType(classroom.getType());
            info.setPriority(classroom.getPriority());
            return info;
        }
    }

    /**
     * 获取星期名称
     */
    public String getWeekDayName() {
        if (weekDay == null) return "";
        String[] names = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        return weekDay >= 1 && weekDay <= 7 ? names[weekDay] : "";
    }

    /**
     * 获取时间段描述
     */
    public String getTimeSlotDescription() {
        if (startTime == null || endTime == null) return "";
        return String.format("%s %s-%s", getWeekDayName(), startTime, endTime);
    }
}

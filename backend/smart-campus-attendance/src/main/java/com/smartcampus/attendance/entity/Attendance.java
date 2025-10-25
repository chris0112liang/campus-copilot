package com.smartcampus.attendance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 考勤记录实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 记录学生课程考勤信息，包括签到、迟到、旷课、请假等状态
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_attendance")
public class Attendance extends BaseEntity {

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名（冗余字段）
     */
    private String studentName;

    /**
     * 任课教师ID
     */
    private Long teacherId;

    /**
     * 课程排课ID（关联课程时间表，预留字段）
     */
    private Long scheduleId;

    /**
     * 考勤日期
     */
    private LocalDate attendanceDate;

    /**
     * 考勤状态: PRESENT(正常), LATE(迟到), EARLY_LEAVE(早退), ABSENT(旷课), LEAVE(请假)
     */
    private String attendanceStatus;

    /**
     * 签到方式: SIGN_CODE(签到码), GPS(GPS定位), FACE(人脸识别), MANUAL(手动点名)
     */
    private String checkInMethod;

    /**
     * 签到时间
     */
    private LocalDateTime checkInTime;

    /**
     * 签到位置（GPS坐标：经度,纬度）
     */
    private String checkInLocation;

    /**
     * 签到码（6位随机码）
     */
    private String signCode;

    /**
     * 请假申请ID（如果是请假状态）
     */
    private Long leaveRequestId;

    /**
     * 迟到分钟数
     */
    private Integer lateMinutes;

    /**
     * 是否已预警（旷课达到阈值）
     */
    private Boolean isWarned;

    /**
     * 备注（迟到原因、旷课说明等）
     */
    private String remark;
}

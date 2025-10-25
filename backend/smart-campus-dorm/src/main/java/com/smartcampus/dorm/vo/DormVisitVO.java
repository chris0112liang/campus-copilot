package com.smartcampus.dorm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 来访登记VO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于来访登记展示的视图对象
 */
@Data
@Schema(description = "来访登记VO")
public class DormVisitVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "来访单号")
    private String visitNo;

    @Schema(description = "访客姓名")
    private String visitorName;

    @Schema(description = "访客电话")
    private String visitorPhone;

    @Schema(description = "访客身份证号")
    private String visitorIdCard;

    @Schema(description = "访客性别（1-男，2-女）")
    private Integer visitorGender;

    @Schema(description = "来访事由")
    private String visitReason;

    @Schema(description = "被访学生ID")
    private Long targetStudentId;

    @Schema(description = "被访学生姓名")
    private String targetStudentName;

    @Schema(description = "被访学生学号")
    private String targetStudentNo;

    @Schema(description = "楼栋ID")
    private Long buildingId;

    @Schema(description = "楼栋名称")
    private String buildingName;

    @Schema(description = "房间ID")
    private Long roomId;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "来访日期")
    private LocalDate visitDate;

    @Schema(description = "进入时间")
    private LocalDateTime startTime;

    @Schema(description = "离开时间")
    private LocalDateTime endTime;

    @Schema(description = "来访状态（1-进行中，2-已结束，3-已取消）")
    private Integer visitStatus;

    @Schema(description = "陪同人数")
    private Integer companionCount;

    @Schema(description = "审批人")
    private String approvedBy;

    @Schema(description = "审批时间")
    private LocalDateTime approveTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

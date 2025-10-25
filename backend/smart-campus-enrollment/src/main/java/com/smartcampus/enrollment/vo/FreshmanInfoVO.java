package com.smartcampus.enrollment.vo;

import com.smartcampus.enrollment.enums.FreshmanStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 新生信息VO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "新生信息VO")
public class FreshmanInfoVO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "身份证号")
    private String idCard;

    @Schema(description = "性别")
    private Integer gender;

    @Schema(description = "性别文本")
    private String genderText;

    @Schema(description = "出生日期")
    private LocalDate birthDate;

    @Schema(description = "高考准考证号")
    private String admissionTicketNo;

    @Schema(description = "录取年份")
    private Integer admissionYear;

    @Schema(description = "专业ID")
    private Long majorId;

    @Schema(description = "专业名称")
    private String majorName;

    @Schema(description = "班级ID")
    private Long classId;

    @Schema(description = "班级名称")
    private String className;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "家庭地址")
    private String homeAddress;

    @Schema(description = "家长姓名")
    private String parentName;

    @Schema(description = "家长电话")
    private String parentPhone;

    @Schema(description = "家长关系")
    private String parentRelation;

    @Schema(description = "是否需要接站")
    private Boolean needPickup;

    @Schema(description = "到达车站")
    private String arrivalStation;

    @Schema(description = "到达日期")
    private LocalDate arrivalDate;

    @Schema(description = "到达时间")
    private LocalTime arrivalTime;

    @Schema(description = "是否已到校")
    private Boolean isArrived;

    @Schema(description = "实际到校时间")
    private LocalDateTime actualArrivalTime;

    @Schema(description = "状态")
    private FreshmanStatus status;

    @Schema(description = "状态文本")
    private String statusText;

    @Schema(description = "审核人ID")
    private Long auditorId;

    @Schema(description = "审核人姓名")
    private String auditorName;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "审核意见")
    private String auditComment;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

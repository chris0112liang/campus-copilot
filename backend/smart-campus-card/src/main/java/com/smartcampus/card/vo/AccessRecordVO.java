package com.smartcampus.card.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 门禁记录VO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 门禁记录视图对象
 */
@Data
@Schema(description = "门禁记录视图对象")

public class AccessRecordVO {

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "卡片ID")
    private Long cardId;

    @Schema(description = "卡号")
    private String cardNo;
    
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "用户类型：STUDENT-学生，TEACHER-教师，STAFF-职工")
    private String userType;
    
    @Schema(description = "方向：IN-进入，OUT-离开")
    private String direction;

    @Schema(description = "门禁点ID")
    private Long accessPointId;

    @Schema(description = "门禁点名称")
    private String accessPointName;

    @Schema(description = "门禁点位置")
    private String accessPointLocation;

    @Schema(description = "进出类型：IN-进入，OUT-离开")
    private String accessType;

    @Schema(description = "验证结果：SUCCESS-成功，DENIED-拒绝")
    private String accessResult;

    @Schema(description = "拒绝原因")
    private String denyReason;

    @Schema(description = "门禁时间")
    private LocalDateTime accessTime;

    @Schema(description = "设备编号")
    private String deviceNo;

    @Schema(description = "人脸照片URL")
    private String photoUrl;

    @Schema(description = "体温")
    private Double temperature;

    @Schema(description = "验证方式：CARD-刷卡，FACE-人脸，FINGER-指纹")
    private String verifyMethod;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
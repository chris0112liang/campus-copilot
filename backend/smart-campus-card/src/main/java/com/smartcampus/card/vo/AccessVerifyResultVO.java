package com.smartcampus.card.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 门禁验证结果VO
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 门禁验证结果视图对象
 */
@Data
@Schema(description = "门禁验证结果视图对象")

public class AccessVerifyResultVO {

    @Schema(description = "验证是否成功")
    private Boolean success;

    @Schema(description = "卡号")
    private String cardNumber;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "用户照片URL")
    private String userPhotoUrl;

    @Schema(description = "门禁点名称")
    private String accessPointName;

    @Schema(description = "验证时间")
    private LocalDateTime verifyTime;

    @Schema(description = "验证结果：PASS-通过，DENY-拒绝，WARNING-警告通过")
    private String result;

    @Schema(description = "结果代码：SUCCESS-成功，CARD_NOT_FOUND-卡片不存在，CARD_DISABLED-卡片禁用，NO_PERMISSION-无权限，TIME_RESTRICTED-时间限制")
    private String resultCode;

    @Schema(description = "结果消息")
    private String message;

    @Schema(description = "拒绝原因（如果拒绝）")
    private String denyReason;

    @Schema(description = "警告信息（如果有）")
    private String warning;

    @Schema(description = "剩余通行次数（如果有限制）")
    private Integer remainingAccess;

    @Schema(description = "开门持续时间（秒）")
    private Integer doorOpenDuration = 5;

    @Schema(description = "是否需要二次验证")
    private Boolean needSecondaryVerify = false;

    @Schema(description = "二次验证方式：FACE-人脸，FINGER-指纹，PASSWORD-密码")
    private String secondaryVerifyMethod;

    @Schema(description = "是否触发告警")
    private Boolean triggerAlert = false;

    @Schema(description = "告警级别：LOW-低，MEDIUM-中，HIGH-高，CRITICAL-严重")
    private String alertLevel;

    @Schema(description = "告警消息")
    private String alertMessage;
}
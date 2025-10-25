package com.smartcampus.dorm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 门禁记录VO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于门禁记录展示的视图对象
 */
@Data
@Schema(description = "门禁记录VO")
public class DormAccessLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "门禁记录ID")
    private String accessId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "学号/工号")
    private String userNo;

    @Schema(description = "用户类型（1-学生，2-教师，3-管理员，4-访客）")
    private Integer userType;

    @Schema(description = "楼栋ID")
    private Long buildingId;

    @Schema(description = "楼栋名称")
    private String buildingName;

    @Schema(description = "房间ID")
    private Long roomId;

    @Schema(description = "房间号")
    private String roomNumber;

    @Schema(description = "进出类型（1-进入，2-离开）")
    private Integer accessType;

    @Schema(description = "门禁时间")
    private LocalDateTime accessTime;

    @Schema(description = "验证结果（1-成功，2-失败）")
    private Integer accessResult;

    @Schema(description = "失败原因")
    private String failureReason;

    @Schema(description = "卡号")
    private String cardNumber;

    @Schema(description = "设备ID")
    private String deviceId;

    @Schema(description = "设备名称")
    private String deviceName;

    @Schema(description = "设备IP")
    private String ipAddress;

    @Schema(description = "抓拍图片路径")
    private String captureImage;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}

package com.smartcampus.card.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 门禁点实体
 *
 * @author BaSui
 * @date 2025-10-14
 * @description 门禁点信息实体类
 */
@Data
@TableName("card_access_point")
@Schema(description = "门禁点实体")

public class AccessPoint {

    @TableId(type = IdType.AUTO)
    @Schema(description = "门禁点ID")
    private Long id;

    @Schema(description = "门禁点名称")
    private String name;

    @Schema(description = "设备编号")
    private String deviceNo;

    @Schema(description = "位置描述")
    private String location;

    @Schema(description = "楼栋ID")
    private Long buildingId;

    @Schema(description = "楼层")
    private Integer floor;

    @Schema(description = "区域ID")
    private Long areaId;

    @Schema(description = "门禁类型：DOOR-门禁，GATE-闸机，TURNSTILE-三辊闸")
    private String type;

    @Schema(description = "状态：1-正常，0-停用")
    private Integer status;

    @Schema(description = "IP地址")
    private String ipAddress;

    @Schema(description = "MAC地址")
    private String macAddress;

    @Schema(description = "开门方式：SINGLE-单向，DOUBLE-双向")
    private String openMode;

    @Schema(description = "开门持续时间（秒）")
    private Integer openDuration;

    @Schema(description = "是否启用时间控制")
    private Boolean timeControlEnabled;

    @Schema(description = "开始时间（HH:mm）")
    private String startTime;

    @Schema(description = "结束时间（HH:mm）")
    private String endTime;

    @Schema(description = "适用星期（1-7，逗号分隔）")
    private String weekdays;

    @Schema(description = "是否启用人脸识别")
    private Boolean faceRecognitionEnabled;

    @Schema(description = "是否启用温度检测")
    private Boolean temperatureCheckEnabled;

    @Schema(description = "温度阈值")
    private Double temperatureThreshold;

    @Schema(description = "最后在线时间")
    private LocalDateTime lastOnlineTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "创建人ID")
    private Long createBy;

    @Schema(description = "更新人ID")
    private Long updateBy;

    @Schema(description = "备注")
    private String remark;
}

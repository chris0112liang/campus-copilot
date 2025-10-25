package com.smartcampus.enrollment.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 宿舍选项VO
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DormOptionVO {

    /**
     * 宿舍楼ID
     */
    private Long buildingId;

    /**
     * 宿舍楼名称
     */
    private String buildingName;

    /**
     * 房间ID
     */
    private Long roomId;

    /**
     * 房间号
     */
    private String roomNo;

    /**
     * 床位号
     */
    private String bedNo;

    /**
     * 楼层
     */
    private Integer floor;

    /**
     * 性别要求 (0-女 1-男)
     */
    private Integer genderReq;

    /**
     * 房间类型
     */
    private String roomType;

    /**
     * 可容纳人数
     */
    private Integer capacity;

    /**
     * 已住人数
     */
    private Integer occupied;

    /**
     * 是否可选
     */
    private Boolean available;

    /**
     * 备注
     */
    private String remark;
}

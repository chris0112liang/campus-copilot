package com.smartcampus.dorm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 宿舍床位实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 表示宿舍床位的详细信息，包括床位号、所属房间、床位状态、床位位置、占用学生等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_bed")
public class DormBed extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 床位号
     */
    private String bedNumber;

    /**
     * 房间ID
     */
    private Long roomId;

    /**
     * 楼栋ID（冗余）
     */
    private Long buildingId;

    /**
     * 床位状态（1-可用，2-已占用，3-维修中，4-停用）
     */
    private Integer bedStatus;

    /**
     * 床位位置（上铺/下铺/左/右）
     */
    private String bedPosition;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名（冗余）
     */
    private String studentName;

    /**
     * 学号
     */
    private String studentNo;

    /**
     * 分配日期
     */
    private LocalDate assignDate;

    /**
     * 释放日期
     */
    private LocalDate releaseDate;

    /**
     * 备注
     */
    private String remark;
}

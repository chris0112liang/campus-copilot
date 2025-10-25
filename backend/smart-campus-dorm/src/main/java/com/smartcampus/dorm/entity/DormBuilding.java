package com.smartcampus.dorm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 宿舍楼实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 表示宿舍楼的基本信息，包括楼栋编号、性别限制、楼层数、房间数、管理员信息等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_building")
public class DormBuilding extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 宿舍楼名称
     */
    private String buildingName;

    /**
     * 楼栋编号（唯一）
     */
    private String buildingCode;

    /**
     * 性别限制（0-不限，1-男生，2-女生）
     */
    private Integer gender;

    /**
     * 楼层数
     */
    private Integer floorCount;

    /**
     * 房间总数
     */
    private Integer roomCount;

    /**
     * 管理员姓名
     */
    private String managerName;

    /**
     * 管理员电话
     */
    private String managerPhone;

    /**
     * 地址
     */
    private String address;

    /**
     * 状态（0-停用，1-启用）
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}

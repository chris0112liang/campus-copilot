package com.smartcampus.dorm.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

/**
 * 宿舍楼DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class DormBuildingDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID（修改时必填）
     */
    private Long id;

    /**
     * 宿舍楼名称
     */
    @NotBlank(message = "宿舍楼名称不能为空")
    private String buildingName;

    /**
     * 楼栋编号
     */
    @NotBlank(message = "楼栋编号不能为空")
    private String buildingCode;

    /**
     * 性别限制（0-不限，1-男生，2-女生）
     */
    @NotNull(message = "性别限制不能为空")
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

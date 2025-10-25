package com.smartcampus.dorm.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

/**
 * 宿舍房间DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class DormRoomDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID（修改时必填）
     */
    private Long id;

    /**
     * 宿舍楼ID
     */
    @NotNull(message = "宿舍楼ID不能为空")
    private Long buildingId;

    /**
     * 房间号
     */
    @NotBlank(message = "房间号不能为空")
    private String roomNumber;

    /**
     * 楼层
     */
    @NotNull(message = "楼层不能为空")
    private Integer floor;

    /**
     * 容纳人数
     */
    @NotNull(message = "容纳人数不能为空")
    private Integer capacity;

    /**
     * 房间类型
     */
    private String roomType;

    /**
     * 设施描述
     */
    private String facilities;

    /**
     * 状态（0-停用，1-可用，2-维修中）
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}

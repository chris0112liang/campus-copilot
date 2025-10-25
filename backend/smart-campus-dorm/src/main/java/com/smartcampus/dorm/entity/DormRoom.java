package com.smartcampus.dorm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 宿舍房间实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 表示宿舍房间的详细信息，包括房间号、楼层、容纳人数、房间类型、设施、状态等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_room")
public class DormRoom extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 宿舍楼ID
     */
    private Long buildingId;

    /**
     * 房间号
     */
    private String roomNumber;

    /**
     * 楼层
     */
    private Integer floor;

    /**
     * 容纳人数
     */
    private Integer capacity;

    /**
     * 已入住人数
     */
    private Integer occupied;

    /**
     * 房间类型（standard-标准，superior-高级，suite-套房）
     */
    private String roomType;

    /**
     * 设施描述（空调、热水器等）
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

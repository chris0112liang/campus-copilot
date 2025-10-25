package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 教室实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 表示教室信息，包括名称、位置、容量、类型等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("edu_classroom")
public class Classroom extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 教室名称（如：A101）
     */
    private String name;

    /**
     * 所在楼栋（如：教学楼A栋）
     */
    private String building;

    /**
     * 楼层
     */
    private Integer floor;

    /**
     * 容量（座位数）
     */
    private Integer capacity;

    /**
     * 教室类型（1-普通教室，2-多媒体教室，3-实验室，4-阶梯教室）
     */
    private Integer type;

    /**
     * 设施设备（JSON格式存储，如：{"投影仪": true, "空调": true}）
     */
    private String facilities;

    /**
     * 状态（0-停用，1-启用）
     */
    private Integer status;

    /**
     * 可用时间（JSON格式，如：{"monday": ["1-2", "3-4"], "tuesday": ["5-6"]}）
     */
    private String availableTime;

    /**
     * 不可用时间段（JSON格式，如：[{"date": "2025-10-15", "periods": ["1-2"]}]）
     */
    private String unavailablePeriods;

    /**
     * 教室优先级（1-10，越大越优先分配）
     */
    private Integer priority;

    /**
     * 教室利用率（%，0.00-100.00）
     */
    private java.math.BigDecimal usageRate;

    /**
     * 备注
     */
    private String remark;
}

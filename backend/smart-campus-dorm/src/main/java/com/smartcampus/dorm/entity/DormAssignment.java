package com.smartcampus.dorm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 宿舍分配实体
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 表示学生宿舍分配记录，包括房间ID、学生ID、床位号、入住/退住日期、状态等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dorm_assignment")
public class DormAssignment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 房间ID
     */
    private Long roomId;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 床位号
     */
    private String bedNumber;

    /**
     * 入住日期
     */
    private LocalDate checkInDate;

    /**
     * 退住日期
     */
    private LocalDate checkOutDate;

    /**
     * 状态（0-已退住，1-已入住，2-待入住）
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}

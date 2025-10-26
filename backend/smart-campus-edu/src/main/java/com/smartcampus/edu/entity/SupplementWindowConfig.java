package com.smartcampus.edu.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 补退选时间窗口配置
 *
 * @author BaSui
 * @date 2025-10-19
 * @description 存储补选/退选开放时间窗口
 */
@Data
@TableName("enrollment_supplement_config")
public class SupplementWindowConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId
    private Long id;

    /**
     * 学期
     */
    private String semester;

    /**
     * 补选开始时间
     */
    private LocalDateTime supplementStartTime;

    /**
     * 补选结束时间
     */
    private LocalDateTime supplementEndTime;

    /**
     * 退选开始时间
     */
    private LocalDateTime withdrawalStartTime;

    /**
     * 退选结束时间
     */
    private LocalDateTime withdrawalEndTime;

    /**
     * 是否自动审批补选
     */
    private Integer autoApproveSupplement;

    /**
     * 是否自动审批退选
     */
    private Integer autoApproveWithdrawal;
}

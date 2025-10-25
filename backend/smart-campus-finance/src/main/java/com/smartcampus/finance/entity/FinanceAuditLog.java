package com.smartcampus.finance.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.FieldFill;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 财务审计日志实体类
 * 所有财务操作的不可篡改记录
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@TableName("finance_audit_log")
public class FinanceAuditLog implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID（自增）
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 操作类型
     * 1-缴费, 2-退费, 3-账单生成, 4-账单修改, 5-账单删除,
     * 6-催缴, 7-发票开具, 8-发票作废, 9-标准创建, 10-标准修改,
     * 11-标准删除, 12-对账, 13-预算创建, 14-预算修改, 15-报表导出, 99-其他
     */
    private Integer operationType;

    /**
     * 操作的表名
     */
    private String tableName;

    /**
     * 业务主键ID
     */
    private Long businessId;

    /**
     * 关联学生ID（如果涉及学生）
     */
    private Long studentId;

    /**
     * 关联学生姓名
     */
    private String studentName;

    /**
     * 操作描述
     */
    private String operationDesc;

    /**
     * 操作前数据（JSON格式）
     */
    @TableField(typeHandler = org.apache.ibatis.type.StringTypeHandler.class)
    private String beforeData;

    /**
     * 操作后数据（JSON格式）
     */
    @TableField(typeHandler = org.apache.ibatis.type.StringTypeHandler.class)
    private String afterData;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 操作人姓名
     */
    private String operatorName;

    /**
     * 操作时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime operationTime;

    /**
     * 操作IP地址
     */
    private String ipAddress;

    /**
     * 用户代理（User-Agent）
     */
    private String userAgent;

    /**
     * 数据哈希值（SHA-256）
     * 用于验证数据完整性，防止篡改
     */
    private String dataHash;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间（不可修改）
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 注意：此表不允许update和delete操作，只能insert
     * 不设置updateTime字段和逻辑删除字段
     */
}

package com.smartcampus.club.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 证书实体类
 *
 * @author BaSui
 * @date 2025-10-20
 * @description 第二课堂证书信息
 */
@Data
@TableName("certificate")
public class Certificate {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 证书编号（唯一标识）
     */
    private String certificateNo;

    /**
     * 证书类型（1-第二课堂）
     */
    private Integer certificateType;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 学生姓名
     */
    private String studentName;

    /**
     * 学生学号
     */
    private String studentNo;

    /**
     * 总学分
     */
    private Integer totalCredit;

    /**
     * 要求学分
     */
    private Integer requiredCredit;

    /**
     * 生成时间
     */
    private LocalDateTime generateTime;

    /**
     * PDF文件路径
     */
    private String pdfFilePath;

    /**
     * 证书状态（0-待生成 1-已生成 2-已作废）
     */
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标记
     */
    @TableLogic
    private Integer deleted;
}

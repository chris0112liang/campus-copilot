package com.smartcampus.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.FieldFill;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 数据字典项实体
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@TableName("sys_dict_item")
public class DictItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 字典项ID
     */
    @TableId(type = IdType.AUTO)
    private Long itemId;

    /**
     * 所属字典ID
     */
    private Long dictId;

    /**
     * 字典项值
     */
    private String itemValue;

    /**
     * 字典项标签
     */
    private String itemLabel;

    /**
     * 英文标签（可选）
     */
    private String itemLabelEn;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态：1-启用、0-禁用
     */
    private Short status;

    /**
     * CSS样式类（前端使用）
     */
    private String cssClass;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建者ID
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新者ID
     */
    private Long updatedBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

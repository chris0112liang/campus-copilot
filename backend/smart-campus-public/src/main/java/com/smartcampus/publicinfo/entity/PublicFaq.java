package com.smartcampus.publicinfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 常见问题实体类
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("public_faq")
public class PublicFaq extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * FAQ类别: 招生/教学/生活/就业
     */
    private String category;

    /**
     * 问题
     */
    private String question;

    /**
     * 答案（富文本）
     */
    private String answer;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 浏览次数
     */
    private Integer views;

    /**
     * 有帮助次数
     */
    private Integer helpfulCount;

    /**
     * 状态: draft/published/withdrawn
     */
    private String status;
}

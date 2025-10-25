package com.smartcampus.notice.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 消息模板实体类
 *
 * <p>用于管理系统中的各类消息模板，支持变量替换功能。
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("message_template")
@Schema(description = "消息模板实体")
public class MessageTemplate extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    @Schema(description = "模板ID")
    private Long id;

    /**
     * 模板编码（唯一标识）
     */
    @Schema(description = "模板编码", example = "COURSE_ENROLLMENT_SUCCESS")
    private String templateCode;

    /**
     * 模板名称
     */
    @Schema(description = "模板名称", example = "选课成功通知")
    private String templateName;

    /**
     * 模板类型
     * NOTICE: 公告通知
     * MESSAGE: 站内消息
     * EMAIL: 邮件
     * SMS: 短信
     * APP_PUSH: APP推送
     */
    @Schema(description = "模板类型", example = "MESSAGE", allowableValues = {"NOTICE", "MESSAGE", "EMAIL", "SMS", "APP_PUSH"})
    private String templateType;

    /**
     * 标题模板
     */
    @Schema(description = "标题模板", example = "选课成功：{{courseName}}")
    private String title;

    /**
     * 内容模板
     */
    @Schema(description = "内容模板", example = "您好，{{username}}！您已成功选修课程《{{courseName}}》，授课教师：{{teacherName}}。")
    private String content;

    /**
     * 变量列表（JSON数组格式）
     * 例如: ["username", "courseName", "teacherName"]
     */
    @Schema(description = "模板变量列表(JSON数组)", example = "[\"username\",\"courseName\",\"teacherName\"]")
    private String variables;

    /**
     * 模板描述
     */
    @Schema(description = "模板描述", example = "学生选课成功后发送的通知消息")
    private String description;

    /**
     * 状态：0-禁用，1-启用
     */
    @Schema(description = "状态(0禁用 1启用)", example = "1")
    private Integer status;
}

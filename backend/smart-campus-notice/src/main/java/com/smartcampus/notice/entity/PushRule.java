package com.smartcampus.notice.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.smartcampus.common.model.entity.base.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 推送规则实体类
 *
 * <p>定义消息推送的规则条件和目标渠道，支持复杂的规则匹配逻辑。
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("push_rule")
@Schema(description = "推送规则实体")
public class PushRule extends BaseEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    @Schema(description = "规则ID")
    private Long id;

    /**
     * 规则名称
     */
    @Schema(description = "规则名称", example = "学生重要通知推送规则")
    private String ruleName;

    /**
     * 规则编码（唯一标识）
     */
    @Schema(description = "规则编码", example = "STUDENT_IMPORTANT_NOTICE")
    private String ruleCode;

    /**
     * 规则描述
     */
    @Schema(description = "规则描述", example = "针对学生用户的重要通知，推送到站内消息、邮件和APP")
    private String description;

    /**
     * 规则条件（JSON格式）
     * 支持的条件字段:
     * - userType: 用户类型（STUDENT/TEACHER/ADMIN）
     * - noticeType: 通知类型（SYSTEM/ACADEMIC/ACTIVITY等）
     * - priority: 优先级（HIGH/MEDIUM/LOW）
     * - grade: 年级
     * - major: 专业
     * - roleId: 角色ID
     *
     * 示例: {"userType": "STUDENT", "noticeType": "ACADEMIC", "priority": "HIGH"}
     */
    @Schema(description = "规则条件(JSON格式)", example = "{\"userType\":\"STUDENT\",\"priority\":\"HIGH\"}")
    private String conditions;

    /**
     * 目标推送渠道（JSON数组）
     * 可选值: SITE_MESSAGE, EMAIL, SMS, APP_PUSH
     *
     * 示例: ["SITE_MESSAGE", "EMAIL", "APP_PUSH"]
     */
    @Schema(description = "目标推送渠道(JSON数组)", example = "[\"SITE_MESSAGE\",\"EMAIL\",\"APP_PUSH\"]")
    private String targetChannels;

    /**
     * 优先级（1-10，数字越大优先级越高）
     * 当多个规则匹配时，优先级高的规则优先执行
     */
    @Schema(description = "优先级(1-10)", example = "5")
    private Integer priority;

    /**
     * 执行顺序（同优先级时按此字段排序）
     */
    @Schema(description = "执行顺序", example = "1")
    private Integer executeOrder;

    /**
     * 状态：0-禁用，1-启用
     */
    @Schema(description = "状态(0禁用 1启用)", example = "1")
    private Integer status;
}

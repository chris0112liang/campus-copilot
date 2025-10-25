package com.smartcampus.notice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/**
 * 创建通知请求DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
@Schema(description = "创建通知请求对象")
public class NoticeCreateDTO {

    @NotBlank(message = "通知标题不能为空")
    @Schema(description = "通知标题", example = "关于2024-2025学年第二学期选课通知")
    private String title;

    @NotBlank(message = "通知内容不能为空")
    @Schema(description = "通知内容（富文本HTML）", example = "<p>各位同学：</p><p>下学期选课将于10月15日开始。</p>")
    private String content;

    @NotBlank(message = "通知类型不能为空")
    @Schema(description = "通知类型: EDUCATION(教务通知), SYSTEM(系统通知), URGENT(紧急通知), PERSONAL(个人消息)", example = "EDUCATION")
    private String noticeType;

    @NotBlank(message = "推送目标类型不能为空")
    @Schema(description = "推送目标类型: ALL(全体), ROLE(按角色), MAJOR(按专业), GRADE(按年级), CLASS(按班级), CUSTOM(手动指定)", example = "ROLE")
    private String targetType;

    @Schema(description = "推送目标值（JSON数组，如角色ID、专业ID等）", example = "[\"STUDENT\"]")
    private String targetValue;

    @Schema(description = "推送渠道（逗号分隔）", example = "SITE_MESSAGE,SMS")
    private String pushChannels;

    @Schema(description = "附件ID列表（逗号分隔）", example = "1,2,3")
    private String attachmentIds;

    @Schema(description = "发布部门", example = "教务处")
    private String publishDept;

    @Schema(description = "备注")
    private String remark;
}

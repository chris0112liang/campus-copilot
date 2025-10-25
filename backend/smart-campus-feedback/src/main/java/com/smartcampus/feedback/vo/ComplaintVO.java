package com.smartcampus.feedback.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 投诉建议响应VO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
@Schema(description = "投诉建议响应")
public class ComplaintVO {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "查询码")
    private String queryCode;

    @Schema(description = "类型（投诉/建议）")
    private String type;

    @Schema(description = "类别")
    private String category;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "提交人姓名（匿名时为空）")
    private String submitterName;

    @Schema(description = "提交人联系方式（匿名时为空）")
    private String submitterContact;

    @Schema(description = "是否匿名")
    private Boolean isAnonymous;

    @Schema(description = "状态（待处理/处理中/已处理/已关闭）")
    private String status;

    @Schema(description = "处理结果")
    private String handleResult;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}

package com.smartcampus.edu.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 专业信息VO（视图对象）
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 专业信息展示对象，用于返回给前端
 */
@Data
@Schema(description = "专业信息VO")
public class MajorVO {

    @Schema(description = "专业ID")
    private Long id;

    @Schema(description = "专业编码")
    private String majorCode;

    @Schema(description = "专业名称")
    private String majorName;

    @Schema(description = "所属院系")
    private String faculty;

    @Schema(description = "学位类型")
    private String degreeType;

    @Schema(description = "学制（年）")
    private Integer duration;

    @Schema(description = "专业简介")
    private String description;

    @Schema(description = "年度招生计划")
    private Integer enrollmentPlan;

    @Schema(description = "总学分要求")
    private Integer totalCredits;

    @Schema(description = "必修学分")
    private Integer requiredCredits;

    @Schema(description = "选修学分")
    private Integer electiveCredits;

    @Schema(description = "状态（1-启用，0-停用）")
    private Integer status;

    @Schema(description = "状态文本")
    private String statusText;

    @Schema(description = "排序号")
    private Integer sortOrder;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}

package com.smartcampus.edu.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 班级视图对象
 *
 * @author BaSui
 * @date 2025-10-10
 * @description 班级详情展示对象,包含关联的专业名称、班主任姓名等
 */
@Data
@Schema(description = "班级信息VO")
public class ClassVO {

    /**
     * 班级ID
     */
    @Schema(description = "班级ID")
    private Long id;

    /**
     * 班级名称
     */
    @Schema(description = "班级名称")
    private String className;

    /**
     * 班级编码
     */
    @Schema(description = "班级编码")
    private String classCode;

    /**
     * 所属专业ID
     */
    @Schema(description = "所属专业ID")
    private Long majorId;

    /**
     * 所属专业名称（关联查询）
     */
    @Schema(description = "所属专业名称")
    private String majorName;

    /**
     * 年级
     */
    @Schema(description = "年级")
    private Integer grade;

    /**
     * 班主任ID
     */
    @Schema(description = "班主任ID")
    private Long advisorId;

    /**
     * 班主任姓名（关联查询）
     */
    @Schema(description = "班主任姓名")
    private String advisorName;

    /**
     * 学生人数
     */
    @Schema(description = "学生人数")
    private Integer studentCount;

    /**
     * 班级容量上限
     */
    @Schema(description = "班级容量上限")
    private Integer maxCapacity;

    /**
     * 固定教室
     */
    @Schema(description = "固定教室")
    private String classroom;

    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer status;

    /**
     * 状态文本（启用/停用）
     */
    @Schema(description = "状态文本")
    private String statusText;

    /**
     * 排序号
     */
    @Schema(description = "排序号")
    private Integer sortOrder;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}

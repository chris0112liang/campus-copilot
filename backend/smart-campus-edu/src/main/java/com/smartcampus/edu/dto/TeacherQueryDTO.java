package com.smartcampus.edu.dto;

import lombok.Data;

/**
 * 教师查询DTO
 *
 * @author BaSui
 * @date 2025-10-09
 * @description 用于教师列表查询的条件封装
 */
@Data
public class TeacherQueryDTO {

    /**
     * 教师工号（模糊查询）
     */
    private String teacherNo;

    /**
     * 所属院系
     */
    private String department;

    /**
     * 职称
     */
    private Integer title;

    /**
     * 在职状态
     */
    private Integer status;

    /**
     * 关键词（姓名、工号、邮箱模糊查询）
     */
    private String keyword;
}

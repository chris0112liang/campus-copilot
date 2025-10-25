package com.smartcampus.file.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 用户批量导入DTO
 *
 * @author BaSui
 * @date 2025-10-09
 */
@Data
public class UserImportDTO {

    /**
     * 用户名
     */
    @ExcelProperty("用户名")
    private String username;

    /**
     * 真实姓名
     */
    @ExcelProperty("姓名")
    private String realName;

    /**
     * 性别（男/女）
     */
    @ExcelProperty("性别")
    private String gender;

    /**
     * 邮箱
     */
    @ExcelProperty("邮箱")
    private String email;

    /**
     * 手机号
     */
    @ExcelProperty("手机号")
    private String phone;

    /**
     * 角色编码（ADMIN/TEACHER/STUDENT）
     */
    @ExcelProperty("角色编码")
    private String roleCode;

    /**
     * 学号/工号（可选）
     */
    @ExcelProperty("学号/工号")
    private String studentNo;
}

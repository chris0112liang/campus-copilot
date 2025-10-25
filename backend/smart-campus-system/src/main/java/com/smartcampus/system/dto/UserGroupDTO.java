package com.smartcampus.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户组数据传输对象
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class UserGroupDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户组ID（更新时必填）
     */
    private Long id;

    /**
     * 用户组名称
     */
    @NotBlank(message = "用户组名称不能为空")
    private String groupName;

    /**
     * 用户组编码
     */
    @NotBlank(message = "用户组编码不能为空")
    private String groupCode;

    /**
     * 用户组描述
     */
    private String description;

    /**
     * 用户组类型
     */
    private String groupType;

    /**
     * 所属部门ID
     */
    private Long departmentId;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}

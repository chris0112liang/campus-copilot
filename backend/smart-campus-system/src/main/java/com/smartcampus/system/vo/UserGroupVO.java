package com.smartcampus.system.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户组视图对象
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class UserGroupVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户组ID
     */
    private Long id;

    /**
     * 用户组名称
     */
    private String groupName;

    /**
     * 用户组编码
     */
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
     * 所属部门名称
     */
    private String departmentName;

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

    /**
     * 用户数量
     */
    private Long userCount;

    /**
     * 角色数量
     */
    private Long roleCount;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}

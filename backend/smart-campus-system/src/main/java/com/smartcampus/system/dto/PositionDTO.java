package com.smartcampus.system.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 岗位数据传输对象
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Data
public class PositionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 岗位ID（更新时必填）
     */
    private Long id;

    /**
     * 岗位名称
     */
    private String name;

    /**
     * 岗位编码
     */
    private String code;

    /**
     * 岗位职责描述
     */
    private String description;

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
}

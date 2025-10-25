package com.smartcampus.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色VO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class RoleVO {
    
    /**
     * 角色ID
     */
    private Long id;
    
    /**
     * 角色名称
     */
    private String name;
    
    /**
     * 角色标识
     */
    private String roleKey;
    
    /**
     * 角色描述
     */
    private String description;
    
    /**
     * 排序
     */
    private Integer sortOrder;
    
    /**
     * 状态（1-启用，0-禁用）
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}

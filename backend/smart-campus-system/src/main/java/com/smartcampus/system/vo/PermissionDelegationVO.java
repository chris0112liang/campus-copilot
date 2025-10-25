package com.smartcampus.system.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 权限委派VO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 权限委派的视图对象，用于返回给前端
 */
@Data
public class PermissionDelegationVO {
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 委派人ID
     */
    private Long delegatorId;
    
    /**
     * 委派人姓名
     */
    private String delegatorName;
    
    /**
     * 受委派人ID
     */
    private Long delegateeId;
    
    /**
     * 受委派人姓名
     */
    private String delegateeName;
    
    /**
     * 委派类型：ALL-全权委派, PARTIAL-部分权限委派
     */
    private String delegationType;
    
    /**
     * 委派类型描述
     */
    private String delegationTypeDesc;
    
    /**
     * 委派的角色列表（仅PARTIAL类型有值）
     */
    private List<RoleVO> roles;
    
    /**
     * 委派开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 委派结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 委派状态：PENDING/ACTIVE/EXPIRED/REVOKED
     */
    private String status;
    
    /**
     * 委派状态描述
     */
    private String statusDesc;
    
    /**
     * 委派原因
     */
    private String reason;
    
    /**
     * 撤销时间
     */
    private LocalDateTime revokeTime;
    
    /**
     * 撤销原因
     */
    private String revokeReason;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}

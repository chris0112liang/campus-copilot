package com.smartcampus.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 权限委派实体
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 权限继承与委派功能 - 请假时权限临时转移
 */
@Data
@TableName("sys_permission_delegation")
public class PermissionDelegation {
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    
    /**
     * 委派人ID（将权限委派给别人的用户）
     */
    private Long delegatorId;
    
    /**
     * 受委派人ID（接受权限委派的用户）
     */
    private Long delegateeId;
    
    /**
     * 委派类型：ALL-全权委派, PARTIAL-部分权限委派
     */
    private String delegationType;
    
    /**
     * 委派的角色ID列表（JSON格式）
     * 仅在delegationType=PARTIAL时有值
     */
    private String roleIds;
    
    /**
     * 委派开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 委派结束时间
     */
    private LocalDateTime endTime;
    
    /**
     * 委派状态：PENDING-待生效, ACTIVE-生效中, EXPIRED-已过期, REVOKED-已撤销
     */
    private String status;
    
    /**
     * 委派原因（如：请假、外出、休假等）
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
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 逻辑删除标志（0-未删除，1-已删除）
     */
    @TableLogic
    private Integer deleted;
}

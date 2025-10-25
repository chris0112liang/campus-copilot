package com.smartcampus.system.dto;

import lombok.Data;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 权限委派DTO
 *
 * @author BaSui
 * @date 2025-10-17
 * @description 创建权限委派的请求参数
 */
@Data
public class PermissionDelegationDTO {
    
    /**
     * 受委派人ID（必填）
     */
    @NotNull(message = "受委派人ID不能为空")
    private Long delegateeId;
    
    /**
     * 委派类型（必填）：ALL-全权委派, PARTIAL-部分权限委派
     */
    @NotNull(message = "委派类型不能为空")
    private String delegationType;
    
    /**
     * 委派的角色ID列表（委派类型为PARTIAL时必填）
     */
    private List<Long> roleIds;
    
    /**
     * 委派开始时间（必填）
     */
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;
    
    /**
     * 委派结束时间（必填，且必须晚于开始时间）
     */
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
    
    /**
     * 委派原因（可选，最多500字符）
     */
    @Size(max = 500, message = "委派原因不能超过500字符")
    private String reason;
}

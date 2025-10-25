package com.smartcampus.system.dto;

import lombok.Data;

/**
 * 更新配置请求DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class UpdateConfigRequest {

    /**
     * 新的配置值
     */
    private String configValue;

    /**
     * 变更原因
     */
    private String changeReason = "更新配置";
}

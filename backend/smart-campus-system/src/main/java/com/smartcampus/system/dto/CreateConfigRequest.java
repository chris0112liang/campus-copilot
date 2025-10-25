package com.smartcampus.system.dto;

import lombok.Data;

/**
 * 创建配置请求DTO
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Data
public class CreateConfigRequest {

    /**
     * 配置键（如：db.connection.timeout）
     */
    private String configKey;

    /**
     * 配置值
     */
    private String configValue;

    /**
     * 配置描述
     */
    private String configDesc;

    /**
     * 环境：dev/test/prod
     */
    private String environment = "prod";

    /**
     * 是否加密存储
     */
    private Boolean isEncrypted = false;

    /**
     * 是否支持热更新
     */
    private Boolean isHotReload = true;

    /**
     * 配置类型：string/int/boolean/json
     */
    private String configType = "string";

    /**
     * 变更原因
     */
    private String changeReason;
}

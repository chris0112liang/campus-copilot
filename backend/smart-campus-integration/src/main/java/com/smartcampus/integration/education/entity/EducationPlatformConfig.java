package com.smartcampus.integration.education.entity;

import com.smartcampus.integration.education.enums.EducationPlatformType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 教育平台配置实体
 *
 * @author BaSui
 * @date 2025-10-18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EducationPlatformConfig implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;
    
    /**
     * 配置ID
     */
    private Long id;
    
    /**
     * 平台类型
     */
    private EducationPlatformType platformType;
    
    /**
     * 平台名称
     */
    private String platformName;
    
    /**
     * API地址
     */
    private String apiUrl;
    
    /**
     * AppKey（应用标识）
     */
    private String appKey;
    
    /**
     * AppSecret（应用密钥）
     */
    private String appSecret;
    
    /**
     * 是否启用Mock模式（开发/测试环境使用）
     */
    private Boolean mockMode;
    
    /**
     * 是否启用（是否激活该平台对接）
     */
    private Boolean enabled;
    
    /**
     * 请求超时时间（秒）
     */
    private Integer timeout;
    
    /**
     * 最大重试次数
     */
    private Integer maxRetries;
    
    /**
     * 备注说明
     */
    private String remark;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}

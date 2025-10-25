package com.smartcampus.card.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

/**
 * 一卡通模块安全配置，仅开启方法级别鉴权用于单测与模块化运行。
 *
 * <p>说明：主应用在 smart-campus-auth 中有完整安全配置，这里开启方法安全，
 * 以便模块独立测试时 @PreAuthorize 能够正常生效。</p>
 */
@Configuration
@EnableMethodSecurity
public class CardSecurityConfig {
}

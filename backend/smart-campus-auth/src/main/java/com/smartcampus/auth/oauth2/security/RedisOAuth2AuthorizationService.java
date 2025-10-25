package com.smartcampus.auth.oauth2.security;

import com.smartcampus.auth.service.TokenBlacklistService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;

import java.time.Duration;
import java.time.Instant;

/**
 * Redis集成的OAuth2授权服务（装饰器模式）
 * 
 * <p>包装JdbcOAuth2AuthorizationService，在移除授权时将Token加入黑名单</p>
 * <p>从 smart-campus-auth-center 迁移</p>
 * <p>仅在OAuth2模式下启用</p>
 * 
 * <p><b>注意</b>: 此类由 OAuth2AuthorizationServerConfig 手动创建，不是Spring Bean</p>
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@RequiredArgsConstructor
public class RedisOAuth2AuthorizationService implements OAuth2AuthorizationService {

    /**
     * 被包装的授权服务（通常是JdbcOAuth2AuthorizationService）
     */
    private final OAuth2AuthorizationService delegate;
    
    /**
     * Token黑名单服务
     */
    private final TokenBlacklistService tokenBlacklistService;

    /**
     * 保存OAuth2授权信息
     */
    @Override
    public void save(OAuth2Authorization authorization) {
        log.trace("保存OAuth2授权: {}", authorization.getId());
        delegate.save(authorization);
    }

    /**
     * 移除OAuth2授权（并将Access Token加入黑名单）
     * 
     * @param authorization 待移除的授权信息
     */
    @Override
    public void remove(OAuth2Authorization authorization) {
        if (authorization == null) {
            log.warn("尝试移除null授权");
            return;
        }

        log.debug("移除OAuth2授权: {}", authorization.getId());

        // 提取Access Token并加入黑名单
        OAuth2Authorization.Token<OAuth2AccessToken> accessToken = authorization.getAccessToken();
        if (accessToken != null && accessToken.getToken() != null) {
            OAuth2AccessToken token = accessToken.getToken();
            Instant expiresAt = token.getExpiresAt();
            
            if (expiresAt != null) {
                Duration ttl = Duration.between(Instant.now(), expiresAt);
                
                if (!ttl.isNegative() && !ttl.isZero()) {
                    String tokenValue = token.getTokenValue();
                    tokenBlacklistService.add(tokenValue, ttl);
                    log.debug("Access Token已加入黑名单，TTL: {}s", ttl.getSeconds());
                } else {
                    log.trace("Token已过期，无需加入黑名单");
                }
            } else {
                log.warn("Token没有过期时间，无法加入黑名单");
            }
        }

        delegate.remove(authorization);
    }

    /**
     * 根据ID查找授权信息
     */
    @Override
    public OAuth2Authorization findById(String id) {
        log.trace("根据ID查找授权: {}", id);
        return delegate.findById(id);
    }

    /**
     * 根据Token查找授权信息
     */
    @Override
    public OAuth2Authorization findByToken(String token, OAuth2TokenType tokenType) {
        log.trace("根据Token查找授权，类型: {}", tokenType);
        
        // 检查Token是否在黑名单中
        if (tokenBlacklistService.contains(token)) {
            log.warn("Token在黑名单中，拒绝访问");
            return null;
        }
        
        return delegate.findByToken(token, tokenType);
    }
}

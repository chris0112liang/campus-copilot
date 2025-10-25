package com.smartcampus.auth.oauth2.config;

import com.smartcampus.auth.oauth2.security.RedisOAuth2AuthorizationService;
import com.smartcampus.auth.oauth2.util.Jwks;
import com.smartcampus.auth.service.TokenBlacklistService;
import com.smartcampus.system.entity.User;
import com.smartcampus.system.service.UserService;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.web.SecurityFilterChain;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * OAuth2 Authorization Server配置
 * 
 * <p>提供标准OAuth2授权服务器功能</p>
 * <p>从 smart-campus-auth-center 迁移</p>
 * <p>仅在 auth.mode=oauth2 时启用</p>
 * 
 * <h3>支持的功能</h3>
 * <ul>
 *   <li>授权码模式 (Authorization Code)</li>
 *   <li>PKCE (Proof Key for Code Exchange)</li>
 *   <li>OpenID Connect 1.0</li>
 *   <li>Token刷新 (Refresh Token)</li>
 *   <li>Token自定义 (添加用户信息到JWT)</li>
 * </ul>
 * 
 * <h3>预配置的客户端</h3>
 * <ul>
 *   <li>smart-campus-admin - 管理后台</li>
 *   <li>smart-campus-mobile - 移动端App</li>
 * </ul>
 *
 * @author BaSui
 * @date 2025-10-16
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
@ConditionalOnProperty(name = "auth.mode", havingValue = "oauth2")
public class OAuth2AuthorizationServerConfig {

    private final JdbcTemplate jdbcTemplate;
    private final UserService userService;
    private final TokenBlacklistService tokenBlacklistService;

    @Value("${auth.oauth2.issuer:http://localhost:8100}")
    private String issuer;

    /**
     * OAuth2授权服务器安全过滤链
     * 
     * <p>Order=1 确保优先于默认的Security配置</p>
     */
    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
        log.info("配置OAuth2 Authorization Server安全过滤链");
        
        OAuth2AuthorizationServerConfiguration.applyDefaultSecurity(http);
        http.getConfigurer(OAuth2AuthorizationServerConfigurer.class)
                .oidc(withDefaults()); // 启用OpenID Connect 1.0
        http.oauth2ResourceServer(resourceServer -> resourceServer.jwt(withDefaults()));
        
        return http.build();
    }

    /**
     * 注册客户端仓库
     * 
     * <p>使用JDBC存储客户端信息</p>
     * <p>预配置admin和mobile两个客户端</p>
     */
    @Bean
    public RegisteredClientRepository registeredClientRepository(PasswordEncoder passwordEncoder) {
        log.info("初始化RegisteredClientRepository");
        
        JdbcRegisteredClientRepository repository = new JdbcRegisteredClientRepository(jdbcTemplate);

        // 管理后台客户端
        RegisteredClient adminClient = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId("smart-campus-admin")
                .clientSecret(passwordEncoder.encode("admin-secret"))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUri("http://localhost:5173/login/oauth2/code/smart-campus")
                .redirectUri("http://localhost:5174/login/oauth2/code/smart-campus")
                .redirectUri("http://localhost:5175/login/oauth2/code/smart-campus")
                .redirectUri("https://oauth.pstmn.io/v1/callback") // Postman测试
                .postLogoutRedirectUri("http://localhost:5173")
                .scope("openid")
                .scope("profile")
                .scope("offline_access") // 支持refresh token
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(Duration.ofMinutes(15))
                        .refreshTokenTimeToLive(Duration.ofDays(7))
                        .reuseRefreshTokens(false) // Token旋转
                        .build())
                .clientSettings(ClientSettings.builder()
                        .requireAuthorizationConsent(false) // 不需要用户确认授权
                        .requireProofKey(true) // 强制使用PKCE
                        .build())
                .build();

        // 移动端客户端
        RegisteredClient mobileClient = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId("smart-campus-mobile")
                .clientSecret(passwordEncoder.encode("mobile-secret"))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUri("smartcampus://auth/callback") // App深链接
                .postLogoutRedirectUri("smartcampus://auth/logout")
                .scope("openid")
                .scope("profile")
                .scope("offline_access")
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(Duration.ofMinutes(15))
                        .refreshTokenTimeToLive(Duration.ofDays(7))
                        .reuseRefreshTokens(false)
                        .build())
                .clientSettings(ClientSettings.builder()
                        .requireAuthorizationConsent(false)
                        .requireProofKey(true)
                        .build())
                .build();

        saveRegisteredClient(repository, adminClient);
        saveRegisteredClient(repository, mobileClient);
        
        log.info("已注册2个OAuth2客户端: admin, mobile");

        return repository;
    }

    /**
     * 保存客户端（如果不存在）
     */
    private void saveRegisteredClient(JdbcRegisteredClientRepository repository, RegisteredClient client) {
        RegisteredClient existing = repository.findByClientId(client.getClientId());
        if (existing == null) {
            repository.save(client);
            log.debug("保存OAuth2客户端: {}", client.getClientId());
        } else {
            log.debug("OAuth2客户端已存在: {}", client.getClientId());
        }
    }

    /**
     * OAuth2授权服务（集成Redis黑名单）
     */
    @Bean
    public OAuth2AuthorizationService authorizationService(RegisteredClientRepository registeredClientRepository) {
        log.info("初始化OAuth2AuthorizationService (Redis集成)");
        
        JdbcOAuth2AuthorizationService jdbcService = new JdbcOAuth2AuthorizationService(
                jdbcTemplate, 
                registeredClientRepository
        );
        
        return new RedisOAuth2AuthorizationService(jdbcService, tokenBlacklistService);
    }

    /**
     * OAuth2授权同意服务
     */
    @Bean
    public OAuth2AuthorizationConsentService authorizationConsentService(RegisteredClientRepository registeredClientRepository) {
        log.info("初始化OAuth2AuthorizationConsentService");
        return new JdbcOAuth2AuthorizationConsentService(jdbcTemplate, registeredClientRepository);
    }

    /**
     * JWK密钥源（用于JWT签名）
     */
    @Bean
    public JWKSource<SecurityContext> jwkSource() {
        log.info("生成RSA密钥对用于JWT签名");
        
        RSAKey rsaKey = Jwks.generateRsa();
        JWKSet jwkSet = new JWKSet(rsaKey);
        
        return (selector, securityContext) -> selector.select(jwkSet);
    }

    /**
     * JWT解码器
     */
    @Bean
    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
    }

    /**
     * 授权服务器设置
     */
    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        log.info("配置Authorization Server issuer: {}", issuer);
        return AuthorizationServerSettings.builder().issuer(issuer).build();
    }

    /**
     * JWT Token自定义器
     * 
     * <p>在Access Token中添加用户信息</p>
     */
    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> jwtTokenCustomizer() {
        return context -> {
            // 只处理Access Token
            if (!OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
                return;
            }
            
            Authentication principal = context.getPrincipal();
            if (principal == null) {
                return;
            }

            // 获取用户名
            String username;
            Object source = principal.getPrincipal();
            if (source instanceof org.springframework.security.core.userdetails.User userDetails) {
                username = userDetails.getUsername();
            } else {
                username = principal.getName();
            }

            // 查询用户信息
            User user = userService.getUserByUsername(username);
            if (user == null) {
                log.warn("JWT自定义: 用户不存在 {}", username);
                return;
            }

            // 提取权限
            Set<String> authorities = new HashSet<>();
            principal.getAuthorities().forEach(authority -> 
                authorities.add(authority.getAuthority())
            );

            // 添加自定义Claims
            context.getClaims().claim("user_id", user.getId());
            context.getClaims().claim("username", user.getUsername());
            context.getClaims().claim("real_name", user.getRealName());
            context.getClaims().claim("authorities", authorities);
            
            log.trace("JWT自定义: 为用户 {} 添加Claims", username);
        };
    }
}

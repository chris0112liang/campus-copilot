package com.smartcampus.auth.service.impl;

import com.smartcampus.auth.service.LdapService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.query.LdapQuery;
import org.springframework.ldap.query.LdapQueryBuilder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * LDAP集成服务实现
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 基于Spring LDAP实现LDAP/AD集成
 */
@Service
@Slf4j
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "spring.ldap", name = "urls")
public class LdapServiceImpl implements LdapService {

    private final LdapTemplate ldapTemplate;

    @Override
    public boolean authenticate(String username, String password) {
        try {
            // 构建LDAP查询
            LdapQuery query = LdapQueryBuilder.query()
                .where("uid").is(username); // 或使用cn/sAMAccountName，根据LDAP schema决定

            String base = query.base() != null ? query.base().toString() : "";
            String filter = query.filter().encode();

            // Spring LDAP的authenticate方法返回布尔值，表示认证是否成功
            boolean authenticated = ldapTemplate.authenticate(base, filter, password);

            if (authenticated) {
                log.info("LDAP认证成功: username={}", username);
            } else {
                log.warn("LDAP认证失败: username={}", username);
            }

            return authenticated;
        } catch (Exception e) {
            log.warn("LDAP认证失败: username={}, error={}", username, e.getMessage());
            return false;
        }
    }

    @Override
    public LdapUserInfo findUserByUsername(String username) {
        try {
            LdapQuery query = LdapQueryBuilder.query()
                .where("uid").is(username);

            LdapUserInfo user = ldapTemplate.findOne(query, LdapUserInfo.class);
            
            if (user != null) {
                log.debug("找到LDAP用户: username={}", username);
            } else {
                log.debug("LDAP用户不存在: username={}", username);
            }
            
            return user;
        } catch (Exception e) {
            log.error("查询LDAP用户异常: username={}", username, e);
            return null;
        }
    }

    @Override
    public List<String> getUserGroups(String username) {
        try {
            // 查询用户所属的组
            // 具体实现根据LDAP schema决定，这里是示例
            LdapQuery query = LdapQueryBuilder.query()
                .where("member").is("uid=" + username);

            List<String> groups = ldapTemplate.search(query, 
                (javax.naming.directory.Attributes attrs) -> {
                    javax.naming.directory.Attribute cn = attrs.get("cn");
                    return cn != null ? (String) cn.get() : null;
                });

            log.debug("用户{}所属组: {}", username, groups);
            return groups;
        } catch (Exception e) {
            log.error("查询用户组异常: username={}", username, e);
            return Collections.emptyList();
        }
    }

    @Override
    public boolean testConnection() {
        try {
            // 执行一个简单的查询测试连接
            LdapQuery query = LdapQueryBuilder.query()
                .countLimit(1)
                .where("objectclass").is("*");

            ldapTemplate.search(query, (javax.naming.directory.Attributes attrs) -> null);
            
            log.info("LDAP连接测试成功");
            return true;
        } catch (Exception e) {
            log.error("LDAP连接测试失败", e);
            return false;
        }
    }
}

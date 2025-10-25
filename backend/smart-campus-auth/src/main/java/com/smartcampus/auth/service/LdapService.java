package com.smartcampus.auth.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * LDAP集成服务
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 提供LDAP/AD认证和用户信息查询功能
 */
public interface LdapService {

    /**
     * LDAP认证
     *
     * @param username 用户名
     * @param password 密码
     * @return 是否认证成功
     */
    boolean authenticate(String username, String password);

    /**
     * 根据用户名查询LDAP用户信息
     *
     * @param username 用户名
     * @return 用户信息，不存在返回null
     */
    LdapUserInfo findUserByUsername(String username);

    /**
     * 获取用户所属的LDAP组
     *
     * @param username 用户名
     * @return 组名列表
     */
    List<String> getUserGroups(String username);

    /**
     * 测试LDAP连接
     *
     * @return 是否连接成功
     */
    boolean testConnection();

    /**
     * LDAP用户信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    class LdapUserInfo {
        private String username;
        private String displayName;
        private String email;
        private String department;
        private String phone;
        private String title;
    }
}

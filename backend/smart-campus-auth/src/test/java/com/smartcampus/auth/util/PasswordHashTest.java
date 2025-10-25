package com.smartcampus.auth.util;

import cn.hutool.crypto.digest.BCrypt;
import com.smartcampus.auth.BaseTest;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 密码哈希测试 - 验证 BCrypt 加密
 *
 * @author BaSui
 * @date 2025-10-10
 */
@Slf4j
public class PasswordHashTest extends BaseTest {

    @Test
    void testGeneratePasswordHash() {
        String rawPassword = "password123";

        // 生成5个不同的哈希值
        log.info("=== 为 'password123' 生成BCrypt哈希 ===");
        for (int i = 1; i <= 5; i++) {
            String hash = BCrypt.hashpw(rawPassword);
            log.info("{}. {}", i, hash);

            // 验证生成的哈希是否可以验证原密码
            boolean matches = BCrypt.checkpw(rawPassword, hash);
            log.info("   验证结果: {}", matches);
            assertThat(matches).isTrue();
        }

        // 生成一个新的哈希值用于后续验证
        log.info("=== 生成固定密码的哈希值 ===");
        String testPassword = "test123";
        String testHash = BCrypt.hashpw(testPassword);
        log.info("密码: '{}', 哈希值: {}", testPassword, testHash);
        
        // 验证这个哈希值
        boolean verifyResult = BCrypt.checkpw(testPassword, testHash);
        log.info("验证结果: {}", verifyResult);
        assertThat(verifyResult).isTrue();
        
        // 验证错误的密码应该返回 false
        boolean wrongPasswordResult = BCrypt.checkpw("wrongpassword", testHash);
        log.info("错误密码验证结果: {}", wrongPasswordResult);
        assertThat(wrongPasswordResult).isFalse();
    }
}

package com.smartcampus.common.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * 统一单元测试基类
 * <p>
 * 所有Service/Mapper单元测试继承此类
 * 提供：
 * 1. Mockito扩展支持
 * 2. 统一的测试初始化钩子
 * 3. 常用测试工具方法
 * </p>
 *
 * @author BaSui
 * @date 2025-10-20
 */
@ExtendWith(MockitoExtension.class)
public abstract class BaseUnitTest {

    /**
     * 测试初始化方法
     * 子类可以覆盖此方法进行自定义初始化
     */
    @BeforeEach
    public void setUp() {
        // 子类可覆盖
    }

    /**
     * 获取固定时间戳（用于测试）
     * 固定时间：2025-10-20 00:00:00
     *
     * @return 固定时间戳（毫秒）
     */
    protected long getFixedTimestamp() {
        return 1737331200000L; // 2025-10-20 00:00:00
    }

    /**
     * 获取固定LocalDateTime（用于测试）
     * 固定时间：2025-10-20 00:00:00
     *
     * @return 固定LocalDateTime
     */
    protected LocalDateTime getFixedDateTime() {
        return LocalDateTime.ofInstant(
            java.time.Instant.ofEpochMilli(getFixedTimestamp()),
            ZoneId.systemDefault()
        );
    }

    /**
     * 等待指定毫秒数（用于异步测试）
     *
     * @param millis 等待的毫秒数
     */
    protected void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Sleep interrupted", e);
        }
    }
}

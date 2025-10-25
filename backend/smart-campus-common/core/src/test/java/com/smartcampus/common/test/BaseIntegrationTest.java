package com.smartcampus.common.test;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * 统一集成测试基类
 * <p>
 * 需要完整Spring容器的测试继承此类
 * 提供：
 * 1. Spring Boot测试环境
 * 2. test profile激活
 * 3. 统一的测试初始化钩子
 * </p>
 * 
 * <p>
 * 使用方式：
 * <pre>
 * {@code
 * @SpringBootTest(classes = XxxTestApplication.class)
 * class XxxIntegrationTest extends BaseIntegrationTest {
 *     // 测试代码
 * }
 * }
 * </pre>
 * </p>
 *
 * @author BaSui
 * @date 2025-10-20
 */
@SpringBootTest
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {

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
}

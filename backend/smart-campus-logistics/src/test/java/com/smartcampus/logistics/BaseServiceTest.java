package com.smartcampus.logistics;

import com.smartcampus.common.test.BaseIntegrationTest;
import com.smartcampus.logistics.config.TestConfig;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

/**
 * 后勤管理模块集成测试基础类
 *
 * 继承统一测试基础设施，提供Spring Boot集成测试环境
 *
 * @author BaSui
 * @date 2025-10-19
 */
@SpringBootTest(classes = LogisticsTestApplication.class)
@Import(TestConfig.class)
@Transactional
public abstract class BaseServiceTest extends BaseIntegrationTest {
    
    @Override
    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        // 模块特定的初始化代码
    }
}

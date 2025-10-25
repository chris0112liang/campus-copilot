package com.smartcampus.card;

import com.smartcampus.common.test.BaseUnitTest;
import com.smartcampus.common.util.security.SecurityUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.test.context.ActiveProfiles;

/**
 * 一卡通模块测试基础类
 *
 * 继承统一测试基础设施，并提供SecurityUtils的Mock支持
 *
 * @author BaSui
 * @date 2025-10-12
 */
@ActiveProfiles("test")
public abstract class BaseTest extends BaseUnitTest {

    protected MockedStatic<SecurityUtils> securityUtilMock;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp(); // 调用父类初始化
        
        // Mock SecurityUtils（模块特定需求）
        securityUtilMock = Mockito.mockStatic(SecurityUtils.class);
        securityUtilMock.when(SecurityUtils::getCurrentUserId).thenReturn(1L);
        securityUtilMock.when(SecurityUtils::getCurrentUsername).thenReturn("test_user");
    }

    @AfterEach
    public void tearDown() {
        if (securityUtilMock != null) {
            securityUtilMock.close();
        }
    }
}
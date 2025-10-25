package com.smartcampus.notice;
import com.smartcampus.notice.BaseTest;

import com.smartcampus.common.test.BaseUnitTest;

/**
 * 消息通知模块测试基础类
 *
 * 继承统一测试基础设施，提供Mock配置和通用工具方法
 * 纯Mock测试，不依赖Spring Boot上下文，速度快
 *
 * @author BaSui
 * @date 2025-10-20
 */
public abstract class BaseTest extends BaseUnitTest {
    // 继承BaseUnitTest，获得统一的测试基础设施：
    // - setUp()方法
    // - getFixedTimestamp()方法
    // - getFixedDateTime()方法
    // - sleep()方法
    
    // 如需模块特定初始化，可覆盖setUp()方法：
    // @Override
    // public void setUp() {
    //     super.setUp();
    //     // 模块特定的初始化代码
    // }
}

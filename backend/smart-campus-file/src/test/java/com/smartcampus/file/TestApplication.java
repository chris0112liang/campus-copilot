package com.smartcampus.file;

import com.smartcampus.system.service.UserService;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Configuration;

/**
 * 测试配置类
 * <p>
 * 艹！为Controller测试提供SpringBoot配置
 * 解决 "Unable to find a @SpringBootConfiguration" 问题
 *
 * 注意：用@SpringBootApplication让@WebMvcTest能正确扫描Controller
 * @WebMvcTest配合@MockBean可以避免加载Service层
 *
 * @author BaSui
 * @date 2025-10-12
 */
@SpringBootApplication
public class TestApplication {
    // 这个SB类专门为测试准备，不需要main方法
    // @SpringBootApplication = @SpringBootConfiguration + @EnableAutoConfiguration + @ComponentScan
    // @WebMvcTest会自动禁用大部分自动配置，只加载Web层

    /**
     * 艹！Mock外部模块依赖，解决AvatarController依赖UserService的问题
     * 避免@SpringBootTest加载完整Context时找不到UserService导致Context启动失败
     */
    @Configuration
    static class TestConfig {
        @MockBean
        private UserService userService;
    }
}

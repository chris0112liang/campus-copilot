package com.smartcampus.dorm;

import org.springframework.boot.autoconfigure.SpringBootApplication;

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
 * @date 2025-10-11
 */
@SpringBootApplication
public class TestApplication {
    // 这个SB类专门为测试准备，不需要main方法
    // @SpringBootApplication = @SpringBootConfiguration + @EnableAutoConfiguration + @ComponentScan
    // @WebMvcTest会自动禁用大部分自动配置，只加载Web层
}

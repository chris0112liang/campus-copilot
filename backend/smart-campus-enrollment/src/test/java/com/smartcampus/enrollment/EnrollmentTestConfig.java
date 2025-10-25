package com.smartcampus.enrollment;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.smartcampus.edu.mapper.ClassMapper;
import com.smartcampus.edu.mapper.MajorMapper;
import com.smartcampus.system.mapper.UserMapper;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import static org.mockito.Mockito.mock;

/**
 * 迎新与离校模块测试配置类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan(basePackages = "com.smartcampus.enrollment")
public class EnrollmentTestConfig {

    /**
     * 配置MyBatis-Plus分页插件
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // H2数据库使用H2方言
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.H2);
        // 单页分页条数限制
        paginationInterceptor.setMaxLimit(500L);
        // 溢出总页数后是否继续查询
        paginationInterceptor.setOverflow(false);
        interceptor.addInnerInterceptor(paginationInterceptor);
        return interceptor;
    }

    /**
     * Mock UserMapper for testing
     * FreshmanInfoService/GreenChannelService依赖UserMapper（来自system模块）
     * 测试环境中Mock掉这个Mapper
     */
    @Bean
    public UserMapper userMapper() {
        return mock(UserMapper.class);
    }

    /**
     * Mock MajorMapper for testing
     * FreshmanInfoService依赖MajorMapper（来自edu模块）
     * 测试环境中Mock掉这个Mapper
     */
    @Bean
    public MajorMapper majorMapper() {
        return mock(MajorMapper.class);
    }

    /**
     * Mock ClassMapper for testing
     * FreshmanInfoService依赖ClassMapper（来自edu模块）
     * 测试环境中Mock掉这个Mapper
     */
    @Bean
    public ClassMapper classMapper() {
        return mock(ClassMapper.class);
    }
}

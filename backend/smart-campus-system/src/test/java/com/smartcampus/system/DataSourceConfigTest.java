package com.smartcampus.system;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DataSource 配置测试
 * 
 * @author TDD
 * @date 2025-10-20
 */
@SpringBootTest(classes = SpringBootTestConfig.class)
@ActiveProfiles("test")
@DisplayName("DataSource配置测试")
class DataSourceConfigTest {

    @Autowired(required = false)
    private DataSource dataSource;
    
    @Autowired
    private ApplicationContext applicationContext;

    @Test
    @DisplayName("应该成功创建DataSource")
    void should_CreateDataSource() {
        // 打印所有bean名称
        String[] beanNames = applicationContext.getBeanDefinitionNames();
        System.out.println("=== All Beans ===");
        for (String beanName : beanNames) {
            System.out.println(beanName);
        }
        
        // 检查DataSource是否存在
        assertNotNull(dataSource, "DataSource应该被自动配置");
        System.out.println("DataSource class: " + dataSource.getClass().getName());
    }
}

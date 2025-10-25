package com.smartcampus.data;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import com.alibaba.druid.spring.boot3.autoconfigure.DruidDataSourceAutoConfigure;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;

/**
 * 数据中台模块测试启动类
 *
 * @author BaSui
 * @date 2025-10-17
 */
@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class,
        DruidDataSourceAutoConfigure.class
}, scanBasePackages = {
        "com.smartcampus.common",
        "com.smartcampus.system",
        "com.smartcampus.edu",
        "com.smartcampus.finance",
        "com.smartcampus.data"
})
@MapperScan(basePackages = {
        "com.smartcampus.common.persistence.mapper",
        "com.smartcampus.system.mapper",
        "com.smartcampus.edu.mapper",
        "com.smartcampus.finance.mapper",
        "com.smartcampus.data.mapper"
}, nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
public class DataTestApplication {
    public static void main(String[] args) {
        SpringApplication.run(DataTestApplication.class, args);
    }
}

package com.smartcampus.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.FilterType;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootConfiguration
@EnableAutoConfiguration(excludeName = {
    "org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration",
    "org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration",
    "org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration",
    "org.springframework.boot.actuate.autoconfigure.security.servlet.ManagementWebSecurityAutoConfiguration",
    "org.flowable.spring.boot.process.ProcessEngineAutoConfiguration",
    "org.flowable.spring.boot.process.ProcessEngineServicesAutoConfiguration",
    "org.flowable.spring.boot.app.AppEngineAutoConfiguration",
    "org.flowable.spring.boot.app.AppEngineServicesAutoConfiguration",
    "org.flowable.spring.boot.idm.IdmEngineAutoConfiguration",
    "org.flowable.spring.boot.idm.IdmEngineServicesAutoConfiguration",
    "org.flowable.spring.boot.cmmn.CmmnEngineAutoConfiguration",
    "org.flowable.spring.boot.cmmn.CmmnEngineServicesAutoConfiguration",
    "org.flowable.spring.boot.dmn.DmnEngineAutoConfiguration",
    "org.flowable.spring.boot.dmn.DmnEngineServicesAutoConfiguration",
    "org.flowable.spring.boot.content.ContentEngineAutoConfiguration",
    "org.flowable.spring.boot.content.ContentEngineServicesAutoConfiguration",
    "org.flowable.spring.boot.form.FormEngineAutoConfiguration",
    "org.flowable.spring.boot.form.FormEngineServicesAutoConfiguration",
    "org.flowable.spring.boot.EndpointAutoConfiguration"
})
@ComponentScan(
    basePackages = {"com.smartcampus.app", "com.smartcampus.common", "com.smartcampus.system", "com.smartcampus.auth"},
    excludeFilters = {
        @Filter(type = FilterType.REGEX, pattern = "com.smartcampus.workflow.*"),
        @Filter(type = FilterType.ASSIGNABLE_TYPE, classes = com.smartcampus.common.CommonTestApplication.class),
        @Filter(type = FilterType.ASSIGNABLE_TYPE, classes = com.smartcampus.app.SmartCampusApplication.class),
        @Filter(type = FilterType.ASSIGNABLE_TYPE, classes = com.smartcampus.auth.config.SecurityConfig.class),
        // 避免在集成测试中加载完整认证控制器（减少外部依赖导致的上下文装配问题）
        @Filter(type = FilterType.REGEX, pattern = "com.smartcampus.auth.controller.*")
    }
)
@MapperScan(basePackages = {
        "com.smartcampus.common.persistence.mapper",
        "com.smartcampus.system.mapper",
        "com.smartcampus.auth.mapper",
        "com.smartcampus.auth.gateway.mapper"
}, nameGenerator = org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator.class)
@EnableAsync
@EnableCaching
@EnableScheduling
public class TestSmartCampusApplication {
}

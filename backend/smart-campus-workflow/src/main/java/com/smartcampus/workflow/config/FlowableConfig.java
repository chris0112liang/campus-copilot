package com.smartcampus.workflow.config;

import org.flowable.spring.SpringProcessEngineConfiguration;
import org.flowable.spring.boot.EngineConfigurationConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Flowable 工作流引擎配置
 *
 * @author BaSui
 * @date 2025-10-17
 */
@Configuration
public class FlowableConfig {

    /**
     * 自定义流程引擎配置
     */
    @Bean
    public EngineConfigurationConfigurer<SpringProcessEngineConfiguration> customFlowableConfigurer() {
        return engineConfiguration -> {
            // 禁用定时任务自动启动
            engineConfiguration.setAsyncExecutorActivate(false);

            // 设置字体以支持中文
            engineConfiguration.setActivityFontName("宋体");
            engineConfiguration.setLabelFontName("宋体");
            engineConfiguration.setAnnotationFontName("宋体");

            // 设置数据库相关配置
            engineConfiguration.setDatabaseSchemaUpdate("true");

            // 关闭历史清理
            engineConfiguration.setEnableHistoryCleaning(false);
        };
    }
}

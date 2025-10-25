package com.smartcampus.app.config;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.HistoryService;
import org.flowable.engine.ManagementService;
import org.flowable.engine.IdentityService;
import org.flowable.engine.FormService;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;

/**
 * 提供最小化的 Flowable 依赖桩以便测试环境加载上下文
 */
@TestConfiguration
public class TestFlowableStubs {

    @Bean
    @ConditionalOnMissingBean(RepositoryService.class)
    public RepositoryService repositoryService() {
        return Mockito.mock(RepositoryService.class);
    }

    @Bean
    @ConditionalOnMissingBean(RuntimeService.class)
    public RuntimeService runtimeService() {
        return Mockito.mock(RuntimeService.class);
    }

    @Bean
    @ConditionalOnMissingBean(TaskService.class)
    public TaskService taskService() {
        return Mockito.mock(TaskService.class);
    }

    @Bean
    @ConditionalOnMissingBean(HistoryService.class)
    public HistoryService historyService() {
        return Mockito.mock(HistoryService.class);
    }

    @Bean
    @ConditionalOnMissingBean(ManagementService.class)
    public ManagementService managementService() {
        return Mockito.mock(ManagementService.class);
    }

    @Bean
    @ConditionalOnMissingBean(IdentityService.class)
    public IdentityService identityService() {
        return Mockito.mock(IdentityService.class);
    }

    @Bean
    @ConditionalOnMissingBean(FormService.class)
    public FormService formService() {
        return Mockito.mock(FormService.class);
    }
}

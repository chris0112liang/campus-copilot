package com.smartcampus.app.config;

import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ApplicationStartupListener {

    @Slf4j
    @Component
    public static class ContextRefreshListener implements ApplicationListener<ContextRefreshedEvent> {
        @Override
        public void onApplicationEvent(ContextRefreshedEvent event) {
            log.info("========== Context Refreshed Event ==========");
            log.info("Bean count: {}", event.getApplicationContext().getBeanDefinitionCount());
            String[] beanNames = event.getApplicationContext().getBeanDefinitionNames();
            log.info("First 10 beans:");
            for (int i = 0; i < Math.min(10, beanNames.length); i++) {
                log.info("  - {}", beanNames[i]);
            }
        }
    }

    @Slf4j
    @Component
    public static class ApplicationReadyListener implements ApplicationListener<ApplicationReadyEvent> {
        @Override
        public void onApplicationEvent(ApplicationReadyEvent event) {
            log.info("========== Application Ready Event ==========");
            log.info("Application is ready to serve requests!");
        }
    }

    @Slf4j
    @Component  
    public static class ApplicationFailedListener implements ApplicationListener<ApplicationFailedEvent> {
        @Override
        public void onApplicationEvent(ApplicationFailedEvent event) {
            log.error("========== Application Failed Event ==========");
            Throwable exception = event.getException();
            log.error("Application failed to start:", exception);
            // 异常已通过log.error记录，无需printStackTrace
        }
    }
}
package com.smartcampus.monitoring.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;
import java.util.List;

@Configuration
public class AlertPolicyConfig {

    @Bean
    @ConfigurationProperties(prefix = "dingtalk.policy")
    public AlertPolicyProperties alertPolicyProperties() { return new AlertPolicyProperties(); }

    @Data
    public static class AlertPolicyProperties {
        private List<Rule> rules = Collections.emptyList();

        @Data
        public static class Rule {
            private When when = new When();
            private boolean atAll = false;
            private List<String> atMobiles = Collections.emptyList();
        }

        @Data
        public static class When {
            private String environment; // regex or exact, null means ignore
            private String application;
            private String uri;
            private String alertname;
        }
    }
}

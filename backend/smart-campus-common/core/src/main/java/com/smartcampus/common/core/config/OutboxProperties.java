package com.smartcampus.common.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Outbox配置
 */
@Data
@ConfigurationProperties(prefix = "outbox")
public class OutboxProperties {

    private int relayBatchSize = 100;

    private int retryBatchSize = 100;

    private int maxRetry = 5;

    private long retryBackoffSeconds = 60;

    private String relayCron = "0/30 * * * * ?";

    private String retryCron = "0 */2 * * * ?";

    private String reconciliationCron = "0 0 2 * * ?";
}

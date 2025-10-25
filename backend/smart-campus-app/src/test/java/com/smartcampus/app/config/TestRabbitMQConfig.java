package com.smartcampus.app.config;

import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * 测试环境 RabbitMQ 配置
 *
 * @author BaSui
 * @date 2025-10-16
 * @description 为测试环境提供 RabbitMQ beans，当真实 RabbitMQ 不可用时作为后备
 */
@TestConfiguration
public class TestRabbitMQConfig {

    /**
     * 创建测试用的 ConnectionFactory
     * 只在没有其他 ConnectionFactory 存在时创建
     *
     * @return ConnectionFactory
     */
    @Bean
    @ConditionalOnMissingBean(ConnectionFactory.class)
    public ConnectionFactory connectionFactory() {
        // 尝试连接到本地 RabbitMQ
        CachingConnectionFactory factory = new CachingConnectionFactory("localhost", 5672);
        factory.setUsername("admin");
        factory.setPassword("admin123");
        factory.setConnectionTimeout(5000); // 5秒超时
        factory.setRequestedHeartBeat(30);
        
        // 如果连接失败，仍然返回 factory（延迟连接）
        return factory;
    }

    /**
     * 创建测试用的 RabbitTemplate
     *
     * @param connectionFactory 连接工厂
     * @return RabbitTemplate
     */
    @Bean
    @ConditionalOnMissingBean(RabbitTemplate.class)
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(new Jackson2JsonMessageConverter());
        return template;
    }

    /**
     * 提供空的 RabbitListenerEndpointRegistry，满足依赖但不实际启动监听
     */
    @Bean
    @ConditionalOnMissingBean(RabbitListenerEndpointRegistry.class)
    public RabbitListenerEndpointRegistry rabbitListenerEndpointRegistry() {
        return new RabbitListenerEndpointRegistry();
    }
}

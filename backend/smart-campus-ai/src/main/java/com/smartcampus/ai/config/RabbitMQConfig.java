package com.smartcampus.ai.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ配置类
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 配置RabbitMQ队列、交换机、绑定关系和消息转换器
 */
@Configuration
@ConditionalOnClass(ConnectionFactory.class)
@ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
public class RabbitMQConfig {

    /**
     * 作业批改队列名称
     */
    public static final String HOMEWORK_QUEUE = "ai.homework.queue";

    /**
     * 作业批改交换机名称
     */
    public static final String HOMEWORK_EXCHANGE = "ai.homework.exchange";

    /**
     * 作业批改路由键
     */
    public static final String HOMEWORK_ROUTING_KEY = "ai.homework.grading";

    /**
     * 死信队列名称
     */
    public static final String HOMEWORK_DLX_QUEUE = "ai.homework.dlx.queue";

    /**
     * 死信交换机名称
     */
    public static final String HOMEWORK_DLX_EXCHANGE = "ai.homework.dlx";

    /**
     * 创建作业批改队列
     *
     * @return Queue对象
     */
    @Bean
    public Queue homeworkQueue() {
        return QueueBuilder.durable(HOMEWORK_QUEUE)
            .deadLetterExchange(HOMEWORK_DLX_EXCHANGE)
            .build();
    }

    /**
     * 创建死信队列
     *
     * @return Queue对象
     */
    @Bean
    public Queue homeworkDlxQueue() {
        return QueueBuilder.durable(HOMEWORK_DLX_QUEUE).build();
    }

    /**
     * 创建作业批改交换机
     *
     * @return DirectExchange对象
     */
    @Bean
    public DirectExchange homeworkExchange() {
        return new DirectExchange(HOMEWORK_EXCHANGE);
    }

    /**
     * 创建死信交换机
     *
     * @return DirectExchange对象
     */
    @Bean
    public DirectExchange homeworkDlxExchange() {
        return new DirectExchange(HOMEWORK_DLX_EXCHANGE);
    }

    /**
     * 绑定队列到交换机
     *
     * @param homeworkQueue    作业队列
     * @param homeworkExchange 作业交换机
     * @return Binding对象
     */
    @Bean
    public Binding binding(Queue homeworkQueue, DirectExchange homeworkExchange) {
        return BindingBuilder.bind(homeworkQueue)
            .to(homeworkExchange)
            .with(HOMEWORK_ROUTING_KEY);
    }

    /**
     * 绑定死信队列到死信交换机
     *
     * @param homeworkDlxQueue    死信队列
     * @param homeworkDlxExchange 死信交换机
     * @return Binding对象
     */
    @Bean
    public Binding dlxBinding(Queue homeworkDlxQueue, DirectExchange homeworkDlxExchange) {
        return BindingBuilder.bind(homeworkDlxQueue)
            .to(homeworkDlxExchange)
            .with(HOMEWORK_ROUTING_KEY);
    }

    /**
     * 配置消息转换器（使用JSON格式）
     *
     * @return Jackson2JsonMessageConverter对象
     */
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * 配置RabbitTemplate
     *
     * @param connectionFactory 连接工厂
     * @param messageConverter  消息转换器
     * @return RabbitTemplate对象
     */
    @Bean
    public RabbitTemplate rabbitTemplate(
        ConnectionFactory connectionFactory,
        Jackson2JsonMessageConverter messageConverter
    ) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}

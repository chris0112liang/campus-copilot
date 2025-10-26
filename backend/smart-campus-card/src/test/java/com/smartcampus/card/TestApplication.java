package com.smartcampus.card;

import com.smartcampus.card.config.TestConfig;
import com.smartcampus.card.config.TestMybatisPlusConfig;
import com.smartcampus.common.core.config.MybatisPlusConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration;
import org.springframework.context.annotation.Import;

/**
 * 测试应用启动类
 *
 * @author BaSui
 * @date 2025-10-12
 * @description 仅用于单元测试的应用启动类，排除不必要的自动配置
 */
@SpringBootApplication(exclude = {
    RedisAutoConfiguration.class,
    RedisRepositoriesAutoConfiguration.class,
    RabbitAutoConfiguration.class
})
@Import({MybatisPlusConfig.class, TestConfig.class, TestMybatisPlusConfig.class})
public class TestApplication {
    public static void main(String[] args) {
        SpringApplication.run(TestApplication.class, args);
    }
}

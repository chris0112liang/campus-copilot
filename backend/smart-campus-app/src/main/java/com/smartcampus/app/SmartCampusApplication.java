package com.smartcampus.app;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.mail.MailSenderAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * 智慧校园系统启动类
 *
 * @author BaSui
 * @date 2025-10-08
 * @description 模块化单体架构的唯一启动入口，所有代码在同一模块内通过包结构划分
 */
@SpringBootApplication(scanBasePackages = "com.smartcampus", exclude = {
    MailSenderAutoConfiguration.class,
    org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration.class
})
@MapperScan(basePackages = {
        "com.smartcampus.common.persistence.mapper",
        "com.smartcampus.system.mapper",
        "com.smartcampus.auth.mapper",
        "com.smartcampus.edu.mapper",
        "com.smartcampus.dorm.mapper",
        "com.smartcampus.notice.mapper",
        "com.smartcampus.card.mapper",
        "com.smartcampus.file.mapper",
        "com.smartcampus.file.repository",
        "com.smartcampus.finance.mapper",
        "com.smartcampus.attendance.mapper",
        "com.smartcampus.hr.mapper",
        "com.smartcampus.library.mapper",
        "com.smartcampus.asset.mapper",
        "com.smartcampus.logistics.mapper",
        "com.smartcampus.club.mapper",
        "com.smartcampus.workflow.mapper",
        "com.smartcampus.enrollment.mapper",
        "com.smartcampus.feedback.mapper",
        "com.smartcampus.data.mapper",
        "com.smartcampus.sfa.mapper",
        "com.smartcampus.integration.education.mapper",
        "com.smartcampus.auth.gateway.mapper",
        "com.smartcampus.ai.mapper",
        "com.smartcampus.publicinfo.mapper"
}, nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
@EnableAsync
@EnableCaching
@EnableScheduling
public class SmartCampusApplication {

    private static final Logger log = LoggerFactory.getLogger(SmartCampusApplication.class);

    /**
     * 主方法
     *
     * @param args 命令行参数
     * @throws UnknownHostException if the local host name could not be resolved into an address.
     */
    public static void main(String[] args) throws UnknownHostException {
        ConfigurableApplicationContext context = SpringApplication.run(SmartCampusApplication.class, args);
        Environment env = context.getEnvironment();
        String contextPath = env.getProperty("server.servlet.context-path", "/");
        String port = env.getProperty("server.port", "8100");
        String host = InetAddress.getLocalHost().getHostAddress();
        String appName = env.getProperty("spring.application.name");

        // 优化contextPath：如果是"/"则为空字符串，避免双斜杠
        String path = "/".equals(contextPath) ? "" : contextPath;

        // 优化profile显示：空时显示"default"
        String[] profiles = env.getActiveProfiles();
        String activeProfiles = profiles.length > 0 ? String.join(", ", profiles) : "default";

        log.info("""

                ------------------------------------------------------------------------------------
                                       ( (
                                        ) )
                                      .........
                                      |       |]
                                      |       |]
                                      |       |]
                                      |_______|]
                                         | |
                                        /   \\
                                       /     \\

                    🚀🚀🚀  {} is ready to launch! 🚀🚀🚀

                    🔗 Access URLs:
                    - 🏠 Local:        http://localhost:{}{}
                    - 🌍 External:     http://{}:{}{}
                    - 📚 API Doc:      http://{}:{}{}/doc.html

                    💡 Active Profile: {}

                ------------------------------------------------------------------------------------
                """,
                appName,
                port, path,
                host, port, path,
                host, port, path,
                activeProfiles
        );
    }
}

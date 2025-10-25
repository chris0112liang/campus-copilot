package com.smartcampus.app.config;

import com.smartcampus.app.job.OutboxRelayJob;
import com.smartcampus.app.job.OutboxRetryJob;
import com.smartcampus.app.job.ReconciliationJob;
import com.smartcampus.common.core.config.OutboxProperties;
import lombok.RequiredArgsConstructor;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.context.ApplicationContext;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.scheduling.quartz.SpringBeanJobFactory;
import org.quartz.spi.TriggerFiredBundle;

/**
 * Quartz调度配置
 */
@Configuration(proxyBeanMethods = false)  // 禁用CGLIB代理，避免字节码增强时的类加载问题
@RequiredArgsConstructor
public class QuartzSchedulerConfig {

    private final OutboxProperties outboxProperties;

    @Bean
    public SchedulerFactoryBean schedulerFactoryBean(ApplicationContext applicationContext) {
        SchedulerFactoryBean factoryBean = new SchedulerFactoryBean();
        AutowiringJobFactory jobFactory = new AutowiringJobFactory();
        jobFactory.setApplicationContext(applicationContext);
        factoryBean.setJobFactory(jobFactory);
        factoryBean.setOverwriteExistingJobs(true);
        factoryBean.setAutoStartup(true);
        return factoryBean;
    }

    @Bean
    public JobDetail outboxRelayJobDetail() {
        return JobBuilder.newJob(OutboxRelayJob.class)
            .withIdentity("outboxRelayJob")
            .storeDurably()
            .build();
    }

    @Bean
    public Trigger outboxRelayTrigger(JobDetail outboxRelayJobDetail) {
        return TriggerBuilder.newTrigger()
            .forJob(outboxRelayJobDetail)
            .withIdentity("outboxRelayTrigger")
            .withSchedule(CronScheduleBuilder.cronSchedule(outboxProperties.getRelayCron()))
            .build();
    }

    @Bean
    public JobDetail outboxRetryJobDetail() {
        return JobBuilder.newJob(OutboxRetryJob.class)
            .withIdentity("outboxRetryJob")
            .storeDurably()
            .build();
    }

    @Bean
    public Trigger outboxRetryTrigger(JobDetail outboxRetryJobDetail) {
        return TriggerBuilder.newTrigger()
            .forJob(outboxRetryJobDetail)
            .withIdentity("outboxRetryTrigger")
            .withSchedule(CronScheduleBuilder.cronSchedule(outboxProperties.getRetryCron()))
            .build();
    }

    @Bean
    public JobDetail reconciliationJobDetail() {
        return JobBuilder.newJob(ReconciliationJob.class)
            .withIdentity("reconciliationJob")
            .storeDurably()
            .build();
    }

    @Bean
    public Trigger reconciliationTrigger(JobDetail reconciliationJobDetail) {
        return TriggerBuilder.newTrigger()
            .forJob(reconciliationJobDetail)
            .withIdentity("reconciliationTrigger")
            .withSchedule(CronScheduleBuilder.cronSchedule(outboxProperties.getReconciliationCron()))
            .build();
    }

    static class AutowiringJobFactory extends SpringBeanJobFactory {

        private AutowireCapableBeanFactory beanFactory;

        @Override
        public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
            this.beanFactory = applicationContext.getAutowireCapableBeanFactory();
        }

        @Override
        protected Object createJobInstance(TriggerFiredBundle bundle) throws Exception {
            Object job = super.createJobInstance(bundle);
            beanFactory.autowireBean(job);
            return job;
        }
    }
}



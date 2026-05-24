package com.community.groupbuy.config;

import com.community.groupbuy.job.CommissionSettlementJob;
import org.quartz.JobDetail;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.CronTriggerFactoryBean;
import org.springframework.scheduling.quartz.MethodInvokingJobDetailFactoryBean;

@Configuration
@ConditionalOnProperty(prefix = "group-buy.commission-settlement", name = "enabled", havingValue = "true", matchIfMissing = true)
public class QuartzConfig {

    @Bean
    public MethodInvokingJobDetailFactoryBean commissionSettlementJobDetail(
            CommissionSettlementJob commissionSettlementJob
    ) {
        MethodInvokingJobDetailFactoryBean factoryBean = new MethodInvokingJobDetailFactoryBean();
        factoryBean.setTargetObject(commissionSettlementJob);
        factoryBean.setTargetMethod("settleCommissionRecords");
        factoryBean.setName("commissionSettlementJob");
        factoryBean.setGroup("commission");
        factoryBean.setConcurrent(false);
        return factoryBean;
    }

    @Bean
    public CronTriggerFactoryBean commissionSettlementTrigger(
            JobDetail commissionSettlementJobDetail,
            @Value("${group-buy.commission-settlement.cron}") String cronExpression
    ) {
        CronTriggerFactoryBean factoryBean = new CronTriggerFactoryBean();
        factoryBean.setJobDetail(commissionSettlementJobDetail);
        factoryBean.setName("commissionSettlementTrigger");
        factoryBean.setGroup("commission");
        factoryBean.setCronExpression(cronExpression);
        return factoryBean;
    }
}

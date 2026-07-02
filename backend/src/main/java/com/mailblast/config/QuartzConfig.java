package com.mailblast.config;

import com.mailblast.module.engine.job.CampaignProcessingJob;
import org.quartz.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QuartzConfig {

    @Bean
    public JobDetail campaignProcessingJobDetail() {
        return JobBuilder.newJob(CampaignProcessingJob.class)
                .withIdentity("campaignProcessingJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger campaignProcessingJobTrigger(JobDetail campaignProcessingJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(campaignProcessingJobDetail)
                .withIdentity("campaignProcessingTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 * * * * ?")) // Every minute at second 0
                .build();
    }

    @Bean
    public JobDetail replySyncJobDetail() {
        return JobBuilder.newJob(com.mailblast.module.engine.job.ReplySyncJob.class)
                .withIdentity("replySyncJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger replySyncJobTrigger(JobDetail replySyncJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(replySyncJobDetail)
                .withIdentity("replySyncTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0/15 * * * ?")) // Every 15 minutes
                .build();
    }
}

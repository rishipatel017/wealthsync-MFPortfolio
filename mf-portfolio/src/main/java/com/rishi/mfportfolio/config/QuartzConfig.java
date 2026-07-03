package com.rishi.mfportfolio.config;

import com.rishi.mfportfolio.job.NavUpdateJob;
import com.rishi.mfportfolio.job.SIPProcessingJob;
import org.quartz.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class QuartzConfig {

    public JobDetail navUpdateJobDetail() {
        return JobBuilder.newJob(NavUpdateJob.class)
                .withIdentity("navUpdateJob", "navUpdateGroup")
                .storeDurably()
                .build();
    }

    public Trigger navUpdateTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(navUpdateJobDetail())
                .withIdentity("navUpdateTrigger", "navUpdateGroup")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0 18 * * ?"))
                .build();
    }

    public JobDetail sipProcessingJobDetail() {
        return JobBuilder.newJob(SIPProcessingJob.class)
                .withIdentity("sipProcessingJob", "sipProcessingGroup")
                .storeDurably()
                .build();
    }

    public Trigger sipProcessingTrigger() {
        return TriggerBuilder.newTrigger()
                .forJob(sipProcessingJobDetail())
                .withIdentity("sipProcessingTrigger", "sipProcessingGroup")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0 9 * * ?"))
                .build();
    }
}

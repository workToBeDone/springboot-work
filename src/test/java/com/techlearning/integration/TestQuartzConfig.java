package com.techlearning.integration;

import com.techlearning.job.VersionJob;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import java.util.Date;

@TestConfiguration
@Profile("test")
public class TestQuartzConfig {

    public static final String TEST_JOB_NAME = "versioniJob";
    public static final String TEST_TRIGGER_NAME = "versioniJobTrigger";
    public static final String TEST_GROUP = "versioniJobGroup";

    @Bean
    @Primary
    public JobDetail testDataValidationJobDetail() {
        return JobBuilder.newJob(VersionJob.class)
                .withIdentity(TEST_JOB_NAME, TEST_GROUP)
                .withDescription("Test: Monthly data validation job")
                .storeDurably()
                .build();
    }

    /**
     * In tests, we DON'T register an auto-firing trigger.
     * Tests manually trigger the job using the Scheduler API.
     * This prevents flaky timing-based test failures.
     */
    @Bean(name = "testManualTrigger")
    public Trigger testManualTrigger(JobDetail testDataValidationJobDetail) {
        // Fire once 5 seconds after startup, then never again
        // Tests use scheduler.triggerJob() for precise control
        return TriggerBuilder.newTrigger()
                .forJob(testDataValidationJobDetail)
                .withIdentity(TEST_TRIGGER_NAME, TEST_GROUP)
                .startAt(new Date(System.currentTimeMillis() + 60_000L * 60)) // 1hr from now (won't auto-fire)
                .build();
    }

}

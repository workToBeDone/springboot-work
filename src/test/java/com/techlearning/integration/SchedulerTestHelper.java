package com.techlearning.integration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerKey;
import org.quartz.listeners.JobListenerSupport;
import org.springframework.stereotype.Component;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Component
@RequiredArgsConstructor
public class SchedulerTestHelper {

    private final Scheduler scheduler;


    public JobExecutionResult triggerAndWait(String jobName, String groupName, long timeoutSeconds)
            throws SchedulerException, InterruptedException {

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> jobResult = new AtomicReference<>("UNKNOWN");
        AtomicReference<Exception> jobException = new AtomicReference<>();

        // Register a one-time listener
        String listenerName = "testListener_" + System.currentTimeMillis();
        scheduler.getListenerManager().addJobListener(new JobListenerSupport() {
            @Override
            public String getName() {
                return listenerName;
            }

            @Override
            public void jobWasExecuted(JobExecutionContext context, JobExecutionException jobException_) {
                if (context.getJobDetail().getKey().equals(new JobKey(jobName, groupName))) {
                    if (jobException_ != null) {
                        jobException.set(jobException_);
                        jobResult.set("FAILED");
                    } else {
                        jobResult.set(context.getResult() != null ? context.getResult().toString() : "SUCCESS");
                    }
                    latch.countDown();
                    // Remove listener after use
                    try {
                        scheduler.getListenerManager().removeJobListener(listenerName);
                    } catch (SchedulerException e) {
                        log.warn("Failed to remove listener", e);
                    }
                }
            }
        });

        // Trigger the job manually
        scheduler.triggerJob(new JobKey(jobName, groupName));
        log.info("Job triggered: {}.{}", groupName, jobName);

        // Wait for completion
        boolean completed = latch.await(timeoutSeconds, TimeUnit.SECONDS);

        return JobExecutionResult.builder()
                .completed(completed)
                .result(jobResult.get())
                .exception(jobException.get())
                .timedOut(!completed)
                .build();
    }

    /**
     * Pauses the scheduler to prevent auto-firing during test setup.
     */
    public void pauseScheduler() throws SchedulerException {
        scheduler.standby();
        log.info("Scheduler paused (standby mode)");
    }

    /**
     * Resumes scheduler after pause.
     */
    public void resumeScheduler() throws SchedulerException {
        scheduler.start();
        log.info("Scheduler resumed");
    }

    /**
     * Returns the last execution time of a trigger.
     */
    public java.util.Date getLastFireTime(String triggerName, String groupName) throws SchedulerException {
        Trigger trigger = scheduler.getTrigger(new TriggerKey(triggerName, groupName));
        return trigger != null ? trigger.getPreviousFireTime() : null;
    }

    /**
     * Returns the next scheduled execution time.
     */
    public java.util.Date getNextFireTime(String triggerName, String groupName) throws SchedulerException {
        Trigger trigger = scheduler.getTrigger(new TriggerKey(triggerName, groupName));
        return trigger != null ? trigger.getNextFireTime() : null;
    }

    @lombok.Builder
    @lombok.Data
    public static class JobExecutionResult {
        private boolean completed;
        private String result;
        private Exception exception;
        private boolean timedOut;

        public boolean isSuccessful() {
            return completed && "SUCCESS".equals(result) && exception == null;
        }
    }

}

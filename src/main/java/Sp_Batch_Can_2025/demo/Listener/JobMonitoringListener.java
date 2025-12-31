package Sp_Batch_Can_2025.demo.Listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Component
public class JobMonitoringListener implements JobExecutionListener {

    private Instant start;

    @Override
    public void beforeJob(JobExecution jobExecution) {
        start = Instant.now();
        log.info("JOB START: {} params={}",
                jobExecution.getJobInstance().getJobName(),
                jobExecution.getJobParameters());
    }

    @Override
    public void afterJob(JobExecution jobExecution) {
        Duration d = Duration.between(start, Instant.now());
        log.info("JOB END: {} status={} duration={}s",
                jobExecution.getJobInstance().getJobName(),
                jobExecution.getStatus(),
                d.toSeconds());
    }
}

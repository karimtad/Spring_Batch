package Sp_Batch_Can_2025.demo.Config;


import Sp_Batch_Can_2025.demo.Dto.SpectatorEntryRaw;
import Sp_Batch_Can_2025.demo.Entities.ProcessedRecord;
import Sp_Batch_Can_2025.demo.Listener.JobMonitoringListener;
import Sp_Batch_Can_2025.demo.Listener.SkipLoggingListener;
import Sp_Batch_Can_2025.demo.Processor.SpectatorEntryProcessor;
import Sp_Batch_Can_2025.demo.Service.StatisticsService;
import Sp_Batch_Can_2025.demo.Writer.SpectatorEntryWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.item.file.MultiResourceItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.transaction.PlatformTransactionManager;
@Configuration
public class BatchJobConfig {

    @Value("${app.chunkSize:200}")
    private int chunkSize;

    @Bean
    public Step jsonIngestStep(JobRepository jobRepository,
                               PlatformTransactionManager tx,
                               MultiResourceItemReader<SpectatorEntryRaw> jsonMultiReader,
                               SpectatorEntryWriter writer,
                               SkipLoggingListener skipListener) {

        return new StepBuilder("stepJsonIngest", jobRepository)
                .<SpectatorEntryRaw, ProcessedRecord>chunk(chunkSize, tx)
                .reader(jsonMultiReader)
                .processor(new SpectatorEntryProcessor("JSON"))
                .writer(writer)
                .faultTolerant()
                .skip(Exception.class)
                .skipLimit(1000)
                .listener(skipListener)
                .build();
    }

    @Bean
    public Step xmlIngestStep(JobRepository jobRepository,
                              PlatformTransactionManager tx,
                              MultiResourceItemReader<SpectatorEntryRaw> xmlMultiReader,
                              SpectatorEntryWriter writer,
                              SkipLoggingListener skipListener) {

        return new StepBuilder("stepXmlIngest", jobRepository)
                .<SpectatorEntryRaw, ProcessedRecord>chunk(chunkSize, tx)
                .reader(xmlMultiReader)
                .processor(new SpectatorEntryProcessor("XML"))
                .writer(writer)
                .faultTolerant()
                .skip(Exception.class)
                .skipLimit(1000)
                .listener(skipListener)
                .build();
    }

    @Bean
    public Step totalsAndCategoryStep(JobRepository jobRepository,
                                      PlatformTransactionManager tx,
                                      StatisticsService statisticsService) {
        return new StepBuilder("stepTotalsCategory", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    statisticsService.computeTotalsAndCategory();
                    return RepeatStatus.FINISHED;
                }, tx)
                .build();
    }

    @Bean
    public Step statisticsStep(JobRepository jobRepository,
                               PlatformTransactionManager tx,
                               StatisticsService statisticsService) {
        return new StepBuilder("stepStatistics", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    statisticsService.computeStatistics();
                    return RepeatStatus.FINISHED;
                }, tx)
                .build();
    }

    @Bean
    public Job can2025Job(JobRepository jobRepository,
                          Step jsonIngestStep,
                          Step xmlIngestStep,
                          Step totalsAndCategoryStep,
                          Step statisticsStep,
                          JobMonitoringListener monitoringListener) {

        return new JobBuilder("jobCan2025", jobRepository)
                .incrementer(new RunIdIncrementer())
                .listener(monitoringListener)
                .start(jsonIngestStep)
                .next(xmlIngestStep)
                .next(totalsAndCategoryStep)
                .next(statisticsStep)
                .build();
    }
}

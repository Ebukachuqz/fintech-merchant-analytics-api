package com.fintech.fintechmerchantanalyticsapi.batch;

import com.fintech.fintechmerchantanalyticsapi.model.MerchantActivityEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.MultiResourceItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
@EnableBatchProcessing
@RequiredArgsConstructor
public class BatchConfig {

    private final DataSource dataSource;
    private final MerchantActivityProcessor processor;

    @Value("file:data/activities_*.csv")
    private Resource[] inputResources;

    // ======================
    // JOB
    // ======================

    @Bean
    public Job merchantActivityImportJob(JobRepository jobRepository,
                                         Step importStep) {
        return new JobBuilder("merchantActivityImportJob", jobRepository)
                .start(importStep)
                .build();
    }

    // ======================
    // STEP
    // ======================

    @Bean
    public Step importStep(JobRepository jobRepository,
                           PlatformTransactionManager transactionManager,
                           MultiResourceItemReader<MerchantActivityCsvRow> reader,
                           JdbcBatchItemWriter<MerchantActivityEntity> writer) {

        return new StepBuilder("importStep", jobRepository)
                .<MerchantActivityCsvRow, MerchantActivityEntity>chunk(1000, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skip(Exception.class)
                .skipLimit(Integer.MAX_VALUE)
                .build();
    }

    // ======================
    // MULTI RESOURCE READER
    // ======================

    @Bean
    public MultiResourceItemReader<MerchantActivityCsvRow> multiResourceReader() {

        MultiResourceItemReader<MerchantActivityCsvRow> reader =
                new MultiResourceItemReader<>();

        reader.setResources(inputResources);
        reader.setDelegate(flatFileItemReader());

        return reader;
    }

    // ======================
    // SINGLE FILE READER
    // ======================

    @Bean
    public FlatFileItemReader<MerchantActivityCsvRow> flatFileItemReader() {

        return new FlatFileItemReaderBuilder<MerchantActivityCsvRow>()
                .name("merchantActivityReader")
                .linesToSkip(1) // skip header
                .delimited()
                .delimiter(",")
                .names("eventId", "merchantId", "eventTimestamp",
                        "product", "eventType", "amount",
                        "status", "channel", "region", "merchantTier")
                .targetType(MerchantActivityCsvRow.class)
                .build();
    }

    // ======================
    // WRITER
    // ======================

    @Bean
    public JdbcBatchItemWriter<MerchantActivityEntity> jdbcWriter() {
        return new JdbcBatchItemWriterBuilder<MerchantActivityEntity>()
                .dataSource(dataSource)
                .sql("""
                        INSERT INTO merchant_activity
                        (event_id, merchant_id, event_timestamp, product,
                         event_type, amount, status, channel, region, merchant_tier)
                        VALUES
                        (:eventId, :merchantId, :eventTimestamp, :product,
                         :eventType, :amount, :status, :channel, :region, :merchantTier)
                        """)
                .beanMapped()
                .build();
    }
}
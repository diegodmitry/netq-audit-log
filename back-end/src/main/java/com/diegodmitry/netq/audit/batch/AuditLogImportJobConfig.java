package com.diegodmitry.netq.audit.batch;

import javax.sql.DataSource;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

/** Importa os registos do CSV ao arrancar a aplicação. */
@Configuration
public class AuditLogImportJobConfig {
    @Bean
    public FlatFileItemReader<AuditLogImportRow> auditLogReader() {
        return new FlatFileItemReaderBuilder<AuditLogImportRow>()
                .name("auditLogReader")
                .resource(new ClassPathResource("sample-audit-logs.csv"))
                .linesToSkip(1)
                .delimited()
                .names("id", "sourceSystem", "payload")
                .fieldSetMapper(fields -> new AuditLogImportRow(
                        fields.readString("id"),
                        fields.readString("sourceSystem"),
                        fields.readString("payload")
                ))
                .build();
    }

    @Bean
    public ItemProcessor<AuditLogImportRow, AuditLogImportRow> auditLogProcessor() {
        return row -> {
            String id = row.id().trim();
            String sourceSystem = row.sourceSystem().trim();
            if (id.isEmpty() || id.length() > 64) {
                throw new InvalidAuditLogRowException("O ID do Audit Log é obrigatório e deve ter até 64 caracteres");
            }
            if (sourceSystem.isEmpty() || sourceSystem.length() > 50) {
                throw new InvalidAuditLogRowException("O sistema de origem é obrigatório e deve ter até 50 caracteres");
            }
            if (row.payload().isBlank() || row.payload().length() > 4000) {
                throw new InvalidAuditLogRowException("O payload é obrigatório e deve ter até 4000 caracteres");
            }
            return new AuditLogImportRow(id, sourceSystem, row.payload());
        };
    }

    @Bean
    public JdbcBatchItemWriter<AuditLogImportRow> auditLogWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<AuditLogImportRow>()
                .dataSource(dataSource)
                .sql("INSERT INTO audit_logs (id, source_system, payload) VALUES (?, ?, ?)")
                .itemPreparedStatementSetter((row, statement) -> {
                    statement.setString(1, row.id());
                    statement.setString(2, row.sourceSystem());
                    statement.setString(3, row.payload());
                })
                .build();
    }

    @Bean
    public Step importAuditLogsStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<AuditLogImportRow> auditLogReader,
            ItemProcessor<AuditLogImportRow, AuditLogImportRow> auditLogProcessor,
            JdbcBatchItemWriter<AuditLogImportRow> auditLogWriter,
            AuditLogImportSkipListener skipListener
    ) {
        // Duas linhas são gravadas juntas numa transação para tornar o chunk observável.
        return new StepBuilder("importAuditLogsStep", jobRepository)
                .<AuditLogImportRow, AuditLogImportRow>chunk(2, transactionManager)
                .reader(auditLogReader)
                .processor(auditLogProcessor)
                .writer(auditLogWriter)
                // Só erros de validação conhecidos podem rejeitar uma linha.
                .faultTolerant()
                .skipLimit(1)
                .skip(InvalidAuditLogRowException.class)
                .listener(skipListener)
                .build();
    }

    @Bean
    public Job importAuditLogsJob(JobRepository jobRepository, Step importAuditLogsStep) {
        return new JobBuilder("importAuditLogsJob", jobRepository)
                .start(importAuditLogsStep)
                .build();
    }
}

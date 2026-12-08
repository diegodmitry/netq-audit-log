package com.diegodmitry.netq.audit.batch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** Confirma que uma segunda chamada não volta a gravar os registos importados. */
// Outro contexto Spring precisa de uma H2 própria: a base principal vive até a JVM de testes terminar.
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:netq-restart-test;DB_CLOSE_DELAY=-1")
class AuditLogImportJobRestartTest {
    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job importAuditLogsJob;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void doesNotInsertAgainWithSameJobParameters() throws Exception {
        int before = countImportedLogs();

        JobExecution secondRun = jobLauncher.run(
                importAuditLogsJob,
                new JobParametersBuilder().toJobParameters()
        );

        assertEquals(2, before);
        assertEquals(BatchStatus.COMPLETED, secondRun.getStatus());
        assertEquals(before, countImportedLogs());
    }

    private int countImportedLogs() {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM audit_logs WHERE id LIKE 'BATCH-%'",
                Integer.class
        );
    }
}

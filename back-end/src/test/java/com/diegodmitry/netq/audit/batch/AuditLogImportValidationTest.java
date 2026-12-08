package com.diegodmitry.netq.audit.batch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.batch.item.ItemProcessor;

class AuditLogImportValidationTest {
    private final ItemProcessor<AuditLogImportRow, AuditLogImportRow> processor =
            new AuditLogImportJobConfig().auditLogProcessor();

    @Test
    void rejectsMissingIdBeforeWritingToDatabase() {
        AuditLogImportRow invalid = new AuditLogImportRow(" ", "NETQ", "<audit />");

        assertThrows(InvalidAuditLogRowException.class, () -> processor.process(invalid));
    }

    @Test
    void trimsIdAndSourceSystemBeforeWriting() throws Exception {
        AuditLogImportRow input = new AuditLogImportRow(" BATCH-003 ", " NETQ ", "<audit />");

        AuditLogImportRow result = processor.process(input);

        assertEquals("BATCH-003", result.id());
        assertEquals("NETQ", result.sourceSystem());
    }
}

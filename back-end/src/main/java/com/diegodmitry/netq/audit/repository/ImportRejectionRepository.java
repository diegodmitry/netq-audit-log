package com.diegodmitry.netq.audit.repository;

import com.diegodmitry.netq.audit.batch.AuditLogImportRow;
import com.diegodmitry.netq.audit.model.ImportRejection;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Grava rejeições em H2; o payload não é devolvido pela API. */
@Repository
public class ImportRejectionRepository {
    private final JdbcTemplate jdbcTemplate;

    public ImportRejectionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(AuditLogImportRow row, String reason) {
        jdbcTemplate.update(
                "INSERT INTO audit_log_import_rejections (raw_id, raw_source_system, raw_payload, reason) VALUES (?, ?, ?, ?)",
                row.id(), row.sourceSystem(), row.payload(), reason
        );
    }

    public List<ImportRejection> findAll() {
        return jdbcTemplate.query(
                "SELECT rejection_id, raw_id, raw_source_system, reason FROM audit_log_import_rejections ORDER BY rejection_id",
                (result, rowNumber) -> new ImportRejection(
                        result.getLong("rejection_id"),
                        result.getString("raw_id"),
                        result.getString("raw_source_system"),
                        result.getString("reason")
                )
        );
    }
}

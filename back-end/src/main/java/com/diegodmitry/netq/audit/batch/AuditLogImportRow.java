package com.diegodmitry.netq.audit.batch;

/** Uma linha do ficheiro de importação, antes de ser gravada na base de dados. */
public record AuditLogImportRow(String id, String sourceSystem, String payload) {
}

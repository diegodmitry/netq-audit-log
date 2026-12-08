package com.diegodmitry.netq.audit.model;

/** Dados devolvidos na consulta de um registo de auditoria. Autor: Diego Dmitry Silva Santos. */
public record AuditLog(String id, String sourceSystem, String payload) {
}

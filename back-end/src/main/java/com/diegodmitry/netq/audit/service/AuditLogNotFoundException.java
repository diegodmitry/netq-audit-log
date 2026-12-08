package com.diegodmitry.netq.audit.service;

/** Indica que não existe um registo para o identificador pedido. */
public class AuditLogNotFoundException extends RuntimeException {
    public AuditLogNotFoundException(String id) {
        super("Audit Log não encontrado para o ID: " + id);
    }
}

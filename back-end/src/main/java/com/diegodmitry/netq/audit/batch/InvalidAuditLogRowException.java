package com.diegodmitry.netq.audit.batch;

/** Assinala apenas dados inválidos que a política de importação permite rejeitar. */
public class InvalidAuditLogRowException extends RuntimeException {
    public InvalidAuditLogRowException(String message) {
        super(message);
    }
}

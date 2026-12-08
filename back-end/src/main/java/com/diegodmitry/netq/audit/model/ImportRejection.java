package com.diegodmitry.netq.audit.model;

/** Resposta da API: mostra o motivo sem expor o payload da linha rejeitada. */
public record ImportRejection(long rejectionId, String id, String sourceSystem, String reason) {
}

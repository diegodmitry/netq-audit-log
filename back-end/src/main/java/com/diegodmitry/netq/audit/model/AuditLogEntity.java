package com.diegodmitry.netq.audit.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Representa uma linha da tabela audit_logs; não é a resposta pública da API. */
@Entity
@Table(name = "audit_logs")
public class AuditLogEntity {
    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "source_system", nullable = false, length = 50)
    private String sourceSystem;

    @Column(nullable = false, length = 4000)
    private String payload;

    // O JPA precisa de um construtor sem argumentos para criar a entidade ao ler a tabela.
    protected AuditLogEntity() {
    }

    public String getId() {
        return id;
    }

    public String getSourceSystem() {
        return sourceSystem;
    }

    public String getPayload() {
        return payload;
    }
}

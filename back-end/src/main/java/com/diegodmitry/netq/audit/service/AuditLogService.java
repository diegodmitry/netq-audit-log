package com.diegodmitry.netq.audit.service;

import com.diegodmitry.netq.audit.model.AuditLog;
import com.diegodmitry.netq.audit.repository.AuditLogJpaRepository;
import org.springframework.stereotype.Service;

/** Coordena a consulta sem conhecer detalhes de HTTP. */
@Service
public class AuditLogService {
    private final AuditLogJpaRepository repository;

    public AuditLogService(AuditLogJpaRepository repository) {
        this.repository = repository;
    }

    public AuditLog findById(String id) {
        // A ausência é um resultado de negócio esperado; o handler decide o status HTTP.
        return repository.findById(id)
                .map(entity -> new AuditLog(
                        entity.getId(),
                        entity.getSourceSystem(),
                        entity.getPayload()
                ))
                .orElseThrow(() -> new AuditLogNotFoundException(id));
    }
}

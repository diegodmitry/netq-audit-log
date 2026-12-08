package com.diegodmitry.netq.audit.repository;

import com.diegodmitry.netq.audit.model.AuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data fornece a implementação de findById a partir desta interface. */
public interface AuditLogJpaRepository extends JpaRepository<AuditLogEntity, String> {
}

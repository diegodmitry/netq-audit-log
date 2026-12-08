package com.diegodmitry.netq.audit.batch;

import com.diegodmitry.netq.audit.repository.ImportRejectionRepository;
import org.springframework.batch.core.SkipListener;
import org.springframework.stereotype.Component;

/** Guarda a linha rejeitada e o motivo para posterior investigação. */
@Component
public class AuditLogImportSkipListener implements SkipListener<AuditLogImportRow, AuditLogImportRow> {
    private final ImportRejectionRepository repository;

    public AuditLogImportSkipListener(ImportRejectionRepository repository) {
        this.repository = repository;
    }

    @Override
    public void onSkipInRead(Throwable cause) {
        // Erros de leitura não estão na lista de erros que podemos ignorar.
    }

    @Override
    public void onSkipInProcess(AuditLogImportRow row, Throwable cause) {
        repository.save(row, cause.getMessage());
    }

    @Override
    public void onSkipInWrite(AuditLogImportRow row, Throwable cause) {
        // Erros de escrita na base de dados fazem o Job falhar.
    }
}

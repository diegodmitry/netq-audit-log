package com.diegodmitry.netq.audit.service;

import com.diegodmitry.netq.audit.model.ImportRejection;
import com.diegodmitry.netq.audit.repository.ImportRejectionRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** Coordena a consulta das rejeições para o Controller. */
@Service
public class ImportRejectionService {
    private final ImportRejectionRepository repository;

    public ImportRejectionService(ImportRejectionRepository repository) {
        this.repository = repository;
    }

    public List<ImportRejection> findAll() {
        return repository.findAll();
    }
}

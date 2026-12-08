package com.diegodmitry.netq.audit.controller;

import com.diegodmitry.netq.audit.model.ImportRejection;
import com.diegodmitry.netq.audit.service.ImportRejectionService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Expõe as linhas rejeitadas para investigação e para a futura interface. */
@RestController
public class ImportRejectionController {
    private final ImportRejectionService service;

    public ImportRejectionController(ImportRejectionService service) {
        this.service = service;
    }

    @GetMapping("/api/v1/audit-log-import/rejections")
    public List<ImportRejection> getRejections() {
        return service.findAll();
    }
}

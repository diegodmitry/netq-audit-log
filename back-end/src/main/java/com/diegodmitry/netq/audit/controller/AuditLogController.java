package com.diegodmitry.netq.audit.controller;

import com.diegodmitry.netq.audit.model.AuditLog;
import com.diegodmitry.netq.audit.service.AuditLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Traduz o resultado da consulta em respostas HTTP. */
@RestController
public class AuditLogController {
    private final AuditLogService service;

    public AuditLogController(AuditLogService service) {
        this.service = service;
    }

    @GetMapping("/api/v1/audit-logs/{id}")
    public AuditLog getById(@PathVariable String id) {
        // O Controller delega a pesquisa; só o handler de erros trata a ausência.
        return service.findById(id);
    }
}

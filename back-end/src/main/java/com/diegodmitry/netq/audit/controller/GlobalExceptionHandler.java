package com.diegodmitry.netq.audit.controller;

import com.diegodmitry.netq.audit.service.AuditLogNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Centraliza a tradução de erros conhecidos em respostas HTTP. */
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AuditLogNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(AuditLogNotFoundException exception) {
        // Não encontrado é um caso previsto, não uma falha interna do servidor.
        ApiError body = new ApiError("AUDIT_LOG_NOT_FOUND", exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }
}

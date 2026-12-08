package com.diegodmitry.netq.audit.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** Verifica o contrato HTTP sem depender de sistemas internos. */
@SpringBootTest
@AutoConfigureMockMvc
class AuditLogControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsSeededAuditLogWhenIdExists() throws Exception {
        mockMvc.perform(get("/api/v1/audit-logs/DEMO-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("DEMO-001"))
                .andExpect(jsonPath("$.sourceSystem").value("NETQ"));
    }

    @Test
    void returnsAuditLogImportedByBatchJob() throws Exception {
        mockMvc.perform(get("/api/v1/audit-logs/BATCH-002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("BATCH-002"))
                .andExpect(jsonPath("$.sourceSystem").value("TIBCO"))
                .andExpect(jsonPath("$.payload").value("<audit><event>processed</event></audit>"));
    }

    @Test
    void returnsNotFoundWhenIdDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/v1/audit-logs/UNKNOWN"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("AUDIT_LOG_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Audit Log não encontrado para o ID: UNKNOWN"));
    }

    @Test
    void showsRejectedCsvRowWithoutItsPayload() throws Exception {
        mockMvc.perform(get("/api/v1/audit-log-import/rejections"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("BATCH-INVALID"))
                .andExpect(jsonPath("$[0].reason").value("O sistema de origem é obrigatório e deve ter até 50 caracteres"))
                .andExpect(jsonPath("$[0].payload").doesNotExist())
                .andExpect(jsonPath("$[1]").doesNotExist());

        mockMvc.perform(get("/api/v1/audit-logs/BATCH-INVALID"))
                .andExpect(status().isNotFound());
    }
}

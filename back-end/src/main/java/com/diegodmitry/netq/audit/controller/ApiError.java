package com.diegodmitry.netq.audit.controller;

/** Corpo estável para erros que o cliente pode tratar pelo código. */
public record ApiError(String code, String message) {
}

package com.cauerast.api_service.dto;

import java.math.BigDecimal;

public record ModelSummary(
        String model,
        long total,
        long succeeded,
        double avgLatencyMs,
        long inputTokens,
        long outputTokens,
        BigDecimal costUsd,
        long evaluated,
        Double avgScore) {
}
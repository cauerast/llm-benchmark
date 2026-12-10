package com.cauerast.api_service.dto;

public record ModelSummary(
        String model,
        long total,
        long succeeded,
        double avgLatencyMs,
        long inputTokens,
        long outputTokens) {
}
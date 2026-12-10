package com.cauerast.api_service.gateway;

public record GatewayModelResult(
        String model,
        boolean success,
        String text,
        int inputTokens,
        int outputTokens,
        long latencyMs,
        String error) {
}
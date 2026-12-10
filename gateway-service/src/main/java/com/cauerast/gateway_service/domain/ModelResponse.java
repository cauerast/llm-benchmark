package com.cauerast.gateway_service.domain;

public record ModelResponse(
        String text,
        int inputTokens,
        int outputTokens,
        long latencyMs) {
}
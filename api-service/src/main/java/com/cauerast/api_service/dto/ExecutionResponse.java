package com.cauerast.api_service.dto;

import com.cauerast.api_service.domain.Execution;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ExecutionResponse(
        UUID id,
        UUID taskId,
        String model,
        boolean success,
        String responseText,
        int inputTokens,
        int outputTokens,
        long latencyMs,
        BigDecimal costUsd,
        String error,
        Instant createdAt) {

  public static ExecutionResponse from(Execution e) {
    return new ExecutionResponse(
            e.getId(), e.getTaskId(), e.getModel(), e.isSuccess(), e.getResponseText(),
            e.getInputTokens(), e.getOutputTokens(), e.getLatencyMs(), e.getCostUsd(),
            e.getError(), e.getCreatedAt());
  }
}
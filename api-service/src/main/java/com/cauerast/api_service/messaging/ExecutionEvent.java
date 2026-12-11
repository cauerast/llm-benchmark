package com.cauerast.api_service.messaging;

import java.time.Instant;
import java.util.UUID;

public record ExecutionEvent(
        UUID eventId,
        UUID benchmarkId,
        UUID taskId,
        String model,
        boolean success,
        String text,
        int inputTokens,
        int outputTokens,
        long latencyMs,
        String error,
        Instant occurredAt) {

  public static ExecutionEvent failure(UUID benchmarkId, UUID taskId, String model, String error) {
    return new ExecutionEvent(UUID.randomUUID(), benchmarkId, taskId, model, false, null,
            0, 0, 0, error, Instant.now());
  }
}
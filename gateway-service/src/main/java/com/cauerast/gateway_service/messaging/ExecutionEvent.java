package com.cauerast.gateway_service.messaging;

import com.cauerast.gateway_service.domain.ModelResult;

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

  public static ExecutionEvent from(UUID benchmarkId, UUID taskId, ModelResult r) {
    return new ExecutionEvent(
            UUID.randomUUID(), benchmarkId, taskId, r.model(), r.success(), r.text(),
            r.inputTokens(), r.outputTokens(), r.latencyMs(), r.error(), Instant.now());
  }
}
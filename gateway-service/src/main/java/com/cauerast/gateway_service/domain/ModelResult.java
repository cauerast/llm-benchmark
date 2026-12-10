package com.cauerast.gateway_service.domain;

public record ModelResult(
        String model,
        boolean success,
        String text,
        int inputTokens,
        int outputTokens,
        long latencyMs,
        String error) {

  public static ModelResult success(String model, ModelResponse r) {
    return new ModelResult(
            model, true, r.text(), r.inputTokens(), r.outputTokens(), r.latencyMs(), null);
  }

  public static ModelResult failure(String model, String error, long latencyMs) {
    return new ModelResult(model, false, null, 0, 0, latencyMs, error);
  }
}